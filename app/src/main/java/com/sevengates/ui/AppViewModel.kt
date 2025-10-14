package com.sevengates.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sevengates.data.PreferencesRepository
import com.sevengates.db.DayLog
import com.sevengates.db.DayLogDao
import com.sevengates.db.MovementSnack
import com.sevengates.db.MovementSnackDao
import com.sevengates.db.Session
import com.sevengates.db.SessionType
import com.sevengates.experiments.FeatureToggleRegistry
import com.sevengates.metrics.EventLogger
import com.sevengates.recommendation.Block
import com.sevengates.recommendation.TimeBoxedSessionPlanner
import com.sevengates.repository.SessionRepository
import com.sevengates.repository.StrengthSetInput
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Clock
import java.time.LocalDate
import java.util.Locale

private data class BlockRecipe(
    val block: Block,
    val exercise: String,
    val sets: Int,
    val reps: Int,
    val weightKg: Float,
)

@Suppress("LongParameterList", "TooManyFunctions")
class AppViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val sessionRepository: SessionRepository,
    private val dayLogDao: DayLogDao,
    private val movementSnackDao: MovementSnackDao,
    private val eventLogger: EventLogger,
    private val planner: TimeBoxedSessionPlanner = TimeBoxedSessionPlanner(),
    private val clock: Clock = Clock.systemUTC(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    private val stagedFlags: Map<String, String> = FeatureToggleRegistry.stagedFlags()
    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private val strengthTemplate: List<BlockRecipe> =
        listOf(
            BlockRecipe(
                block = Block.primary("Trap-bar deadlift 3Ã—5"),
                exercise = "Trap-bar Deadlift",
                sets = 3,
                reps = 5,
                weightKg = 60f,
            ),
            BlockRecipe(
                block = Block.secondary("Tempo push-up 3Ã—8"),
                exercise = "Tempo Push-up",
                sets = 3,
                reps = 8,
                weightKg = 0f,
            ),
            BlockRecipe(
                block = Block.secondary("Single-leg RDL 3Ã—8/side"),
                exercise = "Single-leg RDL",
                sets = 3,
                reps = 8,
                weightKg = 16f,
            ),
            BlockRecipe(
                block = Block.accessory("Split squat iso 2Ã—30s"),
                exercise = "Split Squat ISO",
                sets = 2,
                reps = 30,
                weightKg = 0f,
            ),
            BlockRecipe(
                block = Block.accessory("Dead bug 2Ã—10"),
                exercise = "Dead Bug",
                sets = 2,
                reps = 10,
                weightKg = 0f,
            ),
        )

    init {
        eventLogger.logActivation()
        _uiState.value = _uiState.value.copy(featureFlags = stagedFlags)
        observeProfile()
        refreshSnackCount()
    }

    private fun observeProfile() {
        viewModelScope.launch {
            preferencesRepository.profileFlow.collectLatest { profile ->
                val previousState = _uiState.value
                val targetTab = if (profile == null) previousState.currentTab else AppTab.Daily
                val route = if (profile == null) AppRoute.Onboarding else AppRoute.Tab(targetTab)
                val today = profile?.let { buildTodayState(it) }
                val train = profile?.let { buildTrainState(it) }
                val nextState =
                    previousState.copy(
                        profile = profile,
                        today = today,
                        train = train,
                        featureFlags = stagedFlags,
                        currentTab = targetTab,
                        route = route,
                        sessionDraft = null,
                        summary = null,
                    )
                _uiState.value = nextState
                if (
                    profile != null &&
                    (previousState.route !is AppRoute.Tab || previousState.currentTab != targetTab)
                ) {
                    eventLogger.logTabView(targetTab.analyticsId)
                }
            }
        }
    }

    fun completeOnboarding(profile: UserProfile) {
        viewModelScope.launch {
            preferencesRepository.saveProfile(profile)
        }
    }

    fun onDailyLogChange(dailyLogEntry: DailyLogEntry) {
        viewModelScope.launch(ioDispatcher) {
            val today = LocalDate.now(clock)
            val existing = dayLogDao.getByDate(today.toEpochDay())
            val updated =
                (existing ?: DayLog(dateEpochDay = today.toEpochDay(), workload = 0.0))
                    .copy(
                        proteinMet = dailyLogEntry.proteinMet,
                        creatineTaken = dailyLogEntry.creatineTaken,
                        sleepHours = dailyLogEntry.sleepHours,
                    )
            dayLogDao.upsert(updated)
            withContext(Dispatchers.Main) {
                val profile = _uiState.value.profile
                if (profile != null) {
                    _uiState.value =
                        _uiState.value.copy(
                            today = buildTodayState(profile, dailyLogEntry = dailyLogEntry),
                        )
                }
            }
        }
    }

    fun startSession() {
        val profile = _uiState.value.profile ?: return
        val today = _uiState.value.today ?: return
        val draft = buildSessionDraft(profile)
        _uiState.value =
            _uiState.value.copy(
                sessionDraft = draft,
                route = AppRoute.LogSession,
                today = today,
                summary = null,
            )
    }

    fun updateSetReps(
        setId: String,
        newReps: Int,
    ) {
        val draft = _uiState.value.sessionDraft ?: return
        val clamped = newReps.coerceAtLeast(0)
        val updatedSets = draft.sets.map { if (it.id == setId) it.copy(completedReps = clamped) else it }
        _uiState.value = _uiState.value.copy(sessionDraft = draft.copy(sets = updatedSets))
    }

    fun updateSetWeight(
        setId: String,
        newWeight: Float,
    ) {
        val draft = _uiState.value.sessionDraft ?: return
        val updatedSets = draft.sets.map { if (it.id == setId) it.copy(weightKg = newWeight.coerceAtLeast(0f)) else it }
        _uiState.value = _uiState.value.copy(sessionDraft = draft.copy(sets = updatedSets))
    }

    fun updateSessionRpe(newRpe: Int) {
        val draft = _uiState.value.sessionDraft ?: return
        _uiState.value = _uiState.value.copy(sessionDraft = draft.copy(perceivedExertion = newRpe.coerceIn(1, 10)))
    }

    fun saveSession(onSaved: (Long) -> Unit = {}) {
        val draft = _uiState.value.sessionDraft ?: return
        val profile = _uiState.value.profile ?: return
        viewModelScope.launch(ioDispatcher) {
            val todayDate = LocalDate.now(clock)
            val sessionId =
                sessionRepository.saveSessionWithSets(
                    session =
                        Session(
                            date = todayDate,
                            type = SessionType.STRENGTH,
                            durationMinutes = draft.durationMinutes,
                            perceivedExertion = draft.perceivedExertion,
                        ),
                    setInputs =
                        draft.sets.map { setDraft ->
                            StrengthSetInput(
                                exercise = setDraft.exercise,
                                reps = setDraft.completedReps,
                                weightKg = setDraft.weightKg,
                            )
                        },
                )

            eventLogger.logSession(draft.durationMinutes)

            val summary = createSummary(sessionId = sessionId, draft = draft)
            val updatedToday = buildTodayState(profile)
            withContext(Dispatchers.Main) {
                _uiState.value =
                    _uiState.value.copy(
                        summary = summary,
                        route = AppRoute.SessionSummary,
                        sessionDraft = null,
                        today = updatedToday,
                        train = buildTrainState(profile),
                    )
            }
            onSaved(sessionId)
        }
    }

    fun dismissSummary() {
        val profile = _uiState.value.profile ?: return
        _uiState.value =
            _uiState.value.copy(
                route = AppRoute.Tab(_uiState.value.currentTab),
                summary = null,
                today = buildTodayState(profile),
                train = buildTrainState(profile),
            )
    }

    fun selectTab(tab: AppTab) {
        val profile = _uiState.value.profile ?: return
        val previousState = _uiState.value
        if (previousState.currentTab == tab && previousState.route is AppRoute.Tab) return

        val today =
            if (tab == AppTab.Daily) {
                previousState.today ?: buildTodayState(profile)
            } else {
                previousState.today
            }
        val train =
            if (tab == AppTab.Train) {
                previousState.train ?: buildTrainState(profile)
            } else {
                previousState.train
            }

        _uiState.value =
            previousState.copy(
                currentTab = tab,
                route = AppRoute.Tab(tab),
                today = today,
                train = train,
            )
        eventLogger.logTabView(tab.analyticsId)
    }

    fun scheduleSnack(onPrepared: (SnackScheduleInfo) -> Unit) {
        val now = clock.instant().toEpochMilli()
        val showAt = now + TEN_MINUTES_MILLIS
        val followUp = TEN_MINUTES_MILLIS
        viewModelScope.launch(ioDispatcher) {
            val snackId = movementSnackDao.insert(MovementSnack(scheduledAtEpochMillis = showAt))
            refreshSnackCount()
            withContext(Dispatchers.Main) {
                onPrepared(
                    SnackScheduleInfo(
                        snackId = snackId,
                        showAtEpochMillis = showAt,
                        followUpDelayMillis = followUp,
                    ),
                )
            }
        }
    }

    private fun createSummary(
        sessionId: Long,
        draft: SessionLogDraft,
    ): SessionSummaryUi {
        val todayLog = _uiState.value.today?.dailyLog
        val accomplishments =
            buildList {
                add("Logged strength session")
                todayLog?.let {
                    add(if (it.proteinMet) "Protein target hit" else "Protein target pending")
                    add("Sleep ${String.format(Locale.US, "%.1f h", it.sleepHours)}")
                }
            }
        return SessionSummaryUi(
            sessionId = sessionId,
            durationMinutes = draft.durationMinutes,
            accomplishments = accomplishments,
        )
    }

    private fun buildSessionDraft(profile: UserProfile): SessionLogDraft {
        val plannedBlocks = planner.plan(strengthTemplate.map { it.block }, profile.sessionMinutes)
        val recipes =
            strengthTemplate.filter { recipe ->
                plannedBlocks.any { it.name == recipe.block.name }
            }
        val sets =
            recipes.flatMap { recipe ->
                (1..recipe.sets).map { index ->
                    SetLogDraft(
                        exercise = recipe.exercise,
                        setNumber = index,
                        targetReps = recipe.reps,
                        targetWeightKg = adjustedWeight(recipe.weightKg, profile.equipment),
                        completedReps = recipe.reps,
                        weightKg = adjustedWeight(recipe.weightKg, profile.equipment),
                    )
                }
            }
        return SessionLogDraft(
            sets = sets,
            durationMinutes = profile.sessionMinutes,
            perceivedExertion = 6,
        )
    }

    private fun buildTrainState(profile: UserProfile): TrainUiState {
        val plannerDays = buildPlannerDays(profile)
        val safetyFlags = if (profile.caution) setOf("NO_STACK_L4_L5_MAXSPEED") else emptySet()
        val gateStates =
            listOf(
                GateTileState(
                    gateName = "Gate 1 - Safety",
                    status = GateStatus.Unlocked,
                    progress = 1f,
                    reason = "Low-impact foundations locked in.",
                    recommendedSession = "Maintain low-impact base",
                    unlockCriteria = "Keep logging caution-friendly sessions.",
                ),
                GateTileState(
                    gateName = "Gate 2 - Strength",
                    status = GateStatus.Suggested,
                    progress = 0.65f,
                    reason = "Strength progression on track with steady RIR.",
                    recommendedSession = "Tempo strength session",
                    unlockCriteria = "Log 3 strength sessions at RIR >= 2.",
                ),
                GateTileState(
                    gateName = "Gate 3 - Plyo",
                    status = if (profile.caution) GateStatus.Locked else GateStatus.Suggested,
                    progress = if (profile.caution) 0.25f else 0.4f,
                    reason =
                        if (profile.caution) {
                            "Plyo exposures limited while caution flag is on."
                        } else {
                            "Warmups trending safe; prep for next plyo unlock."
                        },
                    recommendedSession = "Plyo prep warm-up",
                    unlockCriteria = "Pass tendon checks and balance drill this week.",
                ),
            )
        val plyoBudget =
            if (profile.caution) {
                PlyoBudgetUi(used = 0, target = 2)
            } else {
                PlyoBudgetUi(used = 1, target = 3)
            }
        val lessonTeaser =
            LessonTeaserUi(
                title = "Next lesson",
                description = "Gate warm-up primer tailored to your Train plan.",
                actionLabel = "Review lesson",
            )
        return TrainUiState(
            planner = plannerDays,
            gateStates = gateStates,
            safetyFlags = safetyFlags,
            plyoBudget = plyoBudget,
            lessonTeaser = lessonTeaser,
        )
    }

    private fun buildPlannerDays(profile: UserProfile): List<PlannerDayUi> {
        val dayLabels = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        return dayLabels.mapIndexed { index, label ->
            val status =
                when (index) {
                    0,
                    1,
                    -> PlannerDayStatus.Completed
                    5 -> PlannerDayStatus.Missed
                    else -> PlannerDayStatus.Upcoming
                }
            val gateBadges =
                when (index) {
                    0 -> listOf("G1")
                    2 -> listOf("G2", if (profile.caution) "Warmup" else "Gate Warmup")
                    3 ->
                        if (profile.caution) {
                            listOf("G2")
                        } else {
                            listOf("G3")
                        }
                    else -> emptyList()
                }
            PlannerDayUi(
                dayLabel = label,
                status = status,
                gateBadges = gateBadges,
            )
        }
    }

    private fun buildTodayState(
        profile: UserProfile,
        dailyLogEntry: DailyLogEntry? = null,
    ): TodayUiState {
        val log = dailyLogEntry ?: loadCurrentDayLog()
        val readiness = computeReadiness(log, profile)
        val sessionPreview = buildSessionPreview(profile)
        val snacks = _uiState.value.today?.snackDueCount ?: loadSnackCount()
        return TodayUiState(
            readiness = readiness,
            sessionPreview = sessionPreview,
            snackDueCount = snacks,
            dailyLog = log,
        )
    }

    private fun loadCurrentDayLog(): DailyLogEntry {
        val today = LocalDate.now(clock)
        val existing = dayLogDao.getByDate(today.toEpochDay())
        return existing?.let {
            DailyLogEntry(
                proteinMet = it.proteinMet,
                creatineTaken = it.creatineTaken,
                sleepHours = it.sleepHours ?: 7f,
            )
        } ?: DailyLogEntry()
    }

    private fun computeReadiness(
        log: DailyLogEntry,
        profile: UserProfile,
    ): ReadinessSummary {
        val details = mutableListOf<String>()
        if (log.proteinMet) details += "Protein on track"
        if (log.creatineTaken) details += "Creatine logged"
        details += "Sleep: ${String.format(Locale.US, "%.1f h", log.sleepHours)}"
        if (profile.caution) {
            details += Copy.Cards.Safety.lowImpactSwap
            details += Copy.Cards.Safety.reassurance
        }
        val headline =
            when {
                profile.caution -> "Safety mode on: keep it low impact"
                log.sleepHours < 6f -> "Advisory: trim accessories"
                else -> "Ready for strength"
            }
        return ReadinessSummary(headline = headline, details = details)
    }

    private fun buildSessionPreview(profile: UserProfile): SessionPlanPreview {
        val plannedBlocks = planner.plan(strengthTemplate.map { it.block }, profile.sessionMinutes)
        val baseLines = plannedBlocks.map { it.name }
        val lines =
            if (profile.caution) {
                listOf(Copy.Cards.Safety.lowImpactSwap) + baseLines
            } else {
                baseLines
            }
        val pathLabel = if (profile.caution) "Low-impact strength" else "Strength"
        val headline = "$pathLabel - ${profile.sessionMinutes} min"
        val primaryActionLabel = if (profile.caution) "Start low-impact session" else "Start strength session"
        return SessionPlanPreview(
            headline = headline,
            bulletPoints = lines,
            primaryActionLabel = primaryActionLabel,
        )
    }

    private fun refreshSnackCount() {
        viewModelScope.launch(ioDispatcher) {
            val now = clock.instant().toEpochMilli()
            val count = movementSnackDao.countDue(now)
            withContext(Dispatchers.Main) {
                val today = _uiState.value.today
                if (today != null) {
                    _uiState.value = _uiState.value.copy(today = today.copy(snackDueCount = count))
                }
            }
        }
    }

    private fun loadSnackCount(): Int {
        val now = clock.instant().toEpochMilli()
        return movementSnackDao.countDue(now)
    }

    companion object {
        private const val TEN_MINUTES_MILLIS = 10 * 60 * 1000L
    }
}

internal fun adjustedWeight(
    baseWeight: Float,
    equipmentOption: EquipmentOption,
): Float =
    when (equipmentOption) {
        EquipmentOption.BODYWEIGHT -> if (baseWeight <= 0f) 0f else (baseWeight * 0.6f)
        EquipmentOption.DUMBBELLS,
        EquipmentOption.BARBELLS,
        EquipmentOption.FULL_GYM,
        -> baseWeight
    }

data class SnackScheduleInfo(
    val snackId: Long,
    val showAtEpochMillis: Long,
    val followUpDelayMillis: Long,
)
