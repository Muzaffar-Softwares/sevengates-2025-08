package com.sevengates.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sevengates.data.FoundationDrill
import com.sevengates.data.FoundationPlanMode
import com.sevengates.data.FoundationDrillSelector
import com.sevengates.data.FoundationProgress
import com.sevengates.data.FoundationProgressService
import com.sevengates.data.MovementSnackConfig
import com.sevengates.data.PreferencesRepository
import com.sevengates.data.RestPreset
import com.sevengates.data.TextScalePreference
import com.sevengates.data.ThemePreference
import com.sevengates.data.UnitSystem
import com.sevengates.data.UserSettings
import com.sevengates.db.BalanceLogDao
import com.sevengates.db.DayLog
import com.sevengates.db.DayLogDao
import com.sevengates.db.MicrodoseDailyRecommendationEntity
import com.sevengates.db.MicrodoseReadinessCheckEntity
import com.sevengates.db.MicrodoseReadinessDao
import com.sevengates.db.MicrodoseRecommendationDao
import com.sevengates.db.MovementSnack
import com.sevengates.db.MovementSnackDao
import com.sevengates.db.Session
import com.sevengates.db.SessionDao
import com.sevengates.db.SessionType
import com.sevengates.db.SetLogWalEntry
import com.sevengates.db.Zone5SessionLogDao
import com.sevengates.db.Zone5SessionLogEntity
import com.sevengates.domain.logger.SetAdvice
import com.sevengates.domain.logger.SetAdviceCalculator
import com.sevengates.domain.logger.SetLogHistoryEntry
import com.sevengates.domain.logger.UnilateralSide
import com.sevengates.domain.microdose.EffortBucket
import com.sevengates.domain.microdose.EnergyLevel
import com.sevengates.domain.microdose.MicrodoseDecisionInput
import com.sevengates.domain.microdose.MicrodoseEngine
import com.sevengates.domain.microdose.MicrodoseReadinessCheck
import com.sevengates.domain.microdose.MicrodoseRulesConfig
import com.sevengates.domain.microdose.MicrodoseSessionType
import com.sevengates.domain.microdose.MicrodoseTrainingAge
import com.sevengates.domain.microdose.PainLevel
import com.sevengates.domain.microdose.PainRegion
import com.sevengates.domain.microdose.ReadinessState
import com.sevengates.domain.microdose.RollingDoneCounts
import com.sevengates.domain.microdose.RollingTargetCounts
import com.sevengates.domain.progression.DeloadHeuristic
import com.sevengates.domain.progression.DeloadSignals
import com.sevengates.domain.progression.DoubleProgressionRuleset
import com.sevengates.domain.progression.ProgressionSignals
import com.sevengates.domain.progression.ReadinessGate
import com.sevengates.domain.progression.SetPerformance
import com.sevengates.domain.progression.WeightedProgressionInput
import com.sevengates.domain.progression.WeightedProgressionResult
import com.sevengates.experiments.FeatureToggleRegistry
import com.sevengates.gates.GateTestEvent
import com.sevengates.gates.GateTestTracker
import com.sevengates.health.HealthIntegrationState
import com.sevengates.health.HealthSyncState
import com.sevengates.metrics.EventLogger
import com.sevengates.metrics.SetLogEvent
import com.sevengates.progress.ProgressDashboardData
import com.sevengates.progress.ProgressRepository
import com.sevengates.recommendation.Block
import com.sevengates.recommendation.EquipmentConfig
import com.sevengates.recommendation.RecommendationContext
import com.sevengates.recommendation.RecommendationService
import com.sevengates.recommendation.TimeBoxedSessionPlanner
import com.sevengates.recommendation.WarmupLadderGenerator
import com.sevengates.recommendation.WarmupSet
import com.sevengates.repository.EquipmentProfile
import com.sevengates.repository.EquipmentRepository
import com.sevengates.repository.EquipmentTag
import com.sevengates.repository.HealthIntegrationRepository
import com.sevengates.repository.LessonRepository
import com.sevengates.repository.LessonTrack
import com.sevengates.repository.LessonWithProgress
import com.sevengates.repository.SessionRepository
import com.sevengates.repository.StrengthSetInput
import com.sevengates.repository.SwapFilterCalculator
import com.sevengates.snacks.MovementSnackWorkController
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import kotlin.math.abs

private data class BlockRecipe(
    val block: Block,
    val exercise: String,
    val sets: Int,
    val repRange: IntRange?,
    val defaultWeightKg: Float,
    val rirRequired: Boolean = true,
    val isTimed: Boolean = false,
    val targetSeconds: Int? = null,
)

@Suppress("LongParameterList", "TooManyFunctions", "LargeClass")
class AppViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val sessionRepository: SessionRepository,
    private val dayLogDao: DayLogDao,
    private val movementSnackDao: MovementSnackDao,
    private val eventLogger: EventLogger,
    private val equipmentRepository: EquipmentRepository,
    private val lessonRepository: LessonRepository,
    private val progressRepository: ProgressRepository,
    private val healthIntegrationRepository: HealthIntegrationRepository,
    private val balanceLogDao: BalanceLogDao,
    private val carryLogDao: com.sevengates.db.CarryLogDao,
    private val sessionDao: SessionDao,
    private val microdoseReadinessDao: MicrodoseReadinessDao,
    private val microdoseRecommendationDao: MicrodoseRecommendationDao,
    private val zone5SessionLogDao: Zone5SessionLogDao,
    private val microdoseRulesConfig: MicrodoseRulesConfig,
    private val planner: TimeBoxedSessionPlanner = TimeBoxedSessionPlanner(),
    private val clock: Clock = Clock.systemUTC(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val swapFilterCalculator: SwapFilterCalculator = SwapFilterCalculator(),
    private val snackWorkController: MovementSnackWorkController = MovementSnackWorkController.Noop,
    private val recommendationService: RecommendationService = RecommendationService(),
) : ViewModel() {
    private val stagedFlags: Map<String, String> = FeatureToggleRegistry.stagedFlags()
    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()
    private var activeDraftId: String? = null
    private val gateTestTracker = GateTestTracker()
    private val progressionRuleset = DoubleProgressionRuleset()
    private val warmupGenerator = WarmupLadderGenerator()
    private val deloadHeuristic = DeloadHeuristic()
    private val microdoseEngine = MicrodoseEngine(microdoseRulesConfig)
    private val equipmentProfiles = MutableStateFlow<List<EquipmentProfile>>(emptyList())
    private val lessonProgress = MutableStateFlow<List<LessonWithProgress>>(emptyList())
    private val foundationProgressService =
        FoundationProgressService(
            preferencesRepository = preferencesRepository,
            balanceLogDao = balanceLogDao,
            carryLogDao = carryLogDao,
            clock = clock,
        )
    private var expandedFoundationDrillId: String? = null
    private val restPresetBlueprints =
        listOf(
            RestPresetBlueprint(
                id = "standard",
                label = "Standard",
                preset = RestPreset(mainSeconds = 120, accessorySeconds = 60),
            ),
            RestPresetBlueprint(
                id = "power",
                label = "Power focus",
                preset = RestPreset(mainSeconds = 180, accessorySeconds = 90),
            ),
            RestPresetBlueprint(
                id = "density",
                label = "Density",
                preset = RestPreset(mainSeconds = 90, accessorySeconds = 45),
            ),
        )

    private val strengthTemplate: List<BlockRecipe> =
        listOf(
            BlockRecipe(
                block = Block.primary("Trap-bar deadlift 3Ã—5"),
                exercise = "Trap-bar Deadlift",
                sets = 3,
                repRange = 5..8,
                defaultWeightKg = 60f,
            ),
            BlockRecipe(
                block = Block.secondary("Tempo push-up 3Ã—8"),
                exercise = "Tempo Push-up",
                sets = 3,
                repRange = 8..12,
                defaultWeightKg = 0f,
            ),
            BlockRecipe(
                block = Block.secondary("Single-leg RDL 3Ã—8/side"),
                exercise = "Single-leg RDL",
                sets = 3,
                repRange = 8..12,
                defaultWeightKg = 16f,
                rirRequired = true,
            ),
            BlockRecipe(
                block = Block.accessory("Split squat iso 2Ã—30s"),
                exercise = "Split Squat ISO",
                sets = 2,
                repRange = null,
                defaultWeightKg = 0f,
                rirRequired = false,
                isTimed = true,
                targetSeconds = 30,
            ),
            BlockRecipe(
                block = Block.accessory("Dead bug 2Ã—10"),
                exercise = "Dead Bug",
                sets = 2,
                repRange = 10..15,
                defaultWeightKg = 0f,
                rirRequired = false,
            ),
        )

    private var lastUserSettings: UserSettings? = null
    private var lastHealthIntegration: HealthIntegrationState = HealthIntegrationState()
    private var lastSnackConfig: com.sevengates.data.MovementSnackConfig? = null
    private var lastMicrodoseTrainingAge: MicrodoseTrainingAge = MicrodoseTrainingAge.INTERMEDIATE
    private var lastSymptomFlagsAny: Boolean = false
    private var lastZone5PausedUntilEpochDay: Long? = null
    private var lastPlyoPausedUntilEpochDay: Long? = null
    private var lastAdvancedLoggingEnabled: Boolean = false
    private var lastAdvancedModeEnabled: Boolean = false
    private var lastConstraintRegions: Set<PainRegion> = emptySet()
    private val constraintRegionUpdateMutex = Mutex()
    private val syncStatusFormatter =
        DateTimeFormatter
            .ofPattern("MMM d, HH:mm")
            .withLocale(Locale.getDefault())
            .withZone(ZoneId.systemDefault())
    private val historyDateFormatter =
        DateTimeFormatter
            .ofPattern("MMM d, yyyy")
            .withLocale(Locale.getDefault())

    init {
        eventLogger.logActivation()
        _uiState.value = _uiState.value.copy(featureFlags = stagedFlags)
        observeProfile()
        observeSettings()
        observeSnackConfig()
        observeEquipmentProfiles()
        observeLessons()
        observeHealthIntegration()
        observeMicrodosePreferences()
        observeFoundationProgress()
        refreshSnackCount()
        refreshHealthSync()
    }

    private fun observeProfile() {
        viewModelScope.launch {
            preferencesRepository.profileFlow.collectLatest { profile ->
                val previousState = _uiState.value
                val targetTab = if (profile == null) previousState.currentTab else AppTab.Daily
                val route = if (profile == null) AppRoute.Onboarding else AppRoute.Tab(targetTab)
                val existingFoundationProgress = previousState.today?.foundationState?.progress
                if (profile != null) {
                    ensureTodayMicrodoseRecommendation(LocalDate.now(clock).toEpochDay())
                }
                val today = profile?.let { buildTodayState(it, foundationProgress = existingFoundationProgress) }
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
                        zone5Session = null,
                        zone2Session = null,
                        mobilitySession = null,
                        powerPrimerSession = null,
                        weekTargets = null,
                        historyItems = emptyList(),
                        historyDetail = null,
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

    private fun observeSettings() {
        viewModelScope.launch {
            preferencesRepository.settingsFlow.collectLatest { settings ->
                lastUserSettings = settings
                updateProfileUi()
            }
        }
    }

    private fun observeSnackConfig() {
        viewModelScope.launch {
            preferencesRepository.movementSnackConfigFlow.collectLatest { config ->
                lastSnackConfig = config
                updateProfileUi()
            }
        }
    }

    private fun observeMicrodosePreferences() {
        viewModelScope.launch {
            preferencesRepository.microdoseTrainingAgeFlow.collectLatest { trainingAge ->
                lastMicrodoseTrainingAge = trainingAge
                refreshTodayForCurrentProfile(forceRecomputeRecommendation = true)
            }
        }
        viewModelScope.launch {
            preferencesRepository.symptomFlagsAnyFlow.collectLatest { symptomFlagsAny ->
                lastSymptomFlagsAny = symptomFlagsAny
                refreshTodayForCurrentProfile(forceRecomputeRecommendation = true)
            }
        }
        viewModelScope.launch {
            preferencesRepository.zone5PausedUntilEpochDayFlow.collectLatest { pausedUntil ->
                lastZone5PausedUntilEpochDay = pausedUntil
                refreshTodayForCurrentProfile(forceRecomputeRecommendation = true)
            }
        }
        viewModelScope.launch {
            preferencesRepository.plyoPausedUntilEpochDayFlow.collectLatest { pausedUntil ->
                lastPlyoPausedUntilEpochDay = pausedUntil
                refreshTodayForCurrentProfile()
            }
        }
        viewModelScope.launch {
            preferencesRepository.advancedLoggingEnabledFlow.collectLatest { enabled ->
                lastAdvancedLoggingEnabled = enabled
                updateProfileUi()
            }
        }
        viewModelScope.launch {
            preferencesRepository.advancedModeEnabledFlow.collectLatest { enabled ->
                lastAdvancedModeEnabled = enabled
                updateProfileUi()
            }
        }
        viewModelScope.launch {
            preferencesRepository.constraintRegionsFlow.collectLatest { regions ->
                lastConstraintRegions = regions
                updateProfileUi()
            }
        }
    }

    /**
     * Observes Foundation progress changes and updates the UI.
     * Requirements: 1.1, 4.1
     */
    private fun observeFoundationProgress() {
        viewModelScope.launch {
            foundationProgressService.progressFlow.collectLatest { progress ->
                val profile = _uiState.value.profile ?: return@collectLatest
                _uiState.value =
                    _uiState.value.copy(
                        today = buildTodayState(profile, foundationProgress = progress),
                    )
            }
        }
    }

    private fun observeEquipmentProfiles() {
        viewModelScope.launch(ioDispatcher) {
            seedEquipmentProfilesIfEmpty()
            equipmentRepository.observeAll().collectLatest { profiles ->
                equipmentProfiles.value = profiles
                withContext(Dispatchers.Main) {
                    val current = _uiState.value
                    val profile = current.profile
                    if (profile != null && current.today != null) {
                        val existingFoundationProgress = current.today?.foundationState?.progress
                        _uiState.value =
                            current.copy(
                                today =
                                    buildTodayState(
                                        profile,
                                        foundationProgress = existingFoundationProgress,
                                    ),
                            )
                    }
                }
            }
        }
    }

    private fun observeLessons() {
        viewModelScope.launch(ioDispatcher) {
            lessonRepository.observeLessons().collectLatest { lessons ->
                lessonProgress.value = lessons
                val ui = buildLearnState(lessons)
                withContext(Dispatchers.Main) {
                    _uiState.value = _uiState.value.copy(learn = ui)
                }
            }
        }
    }

    private fun observeHealthIntegration() {
        viewModelScope.launch {
            healthIntegrationRepository.state.collectLatest { integration ->
                lastHealthIntegration = integration
                updateProfileUi()
            }
        }
    }

    private fun refreshHealthSync() {
        viewModelScope.launch(ioDispatcher) {
            healthIntegrationRepository.refreshIfNeeded()
        }
    }

    private fun updateProfileUi() {
        val settings = lastUserSettings ?: return
        _uiState.update { state ->
            state.copy(profileUi = buildProfileUi(settings, lastHealthIntegration, lastSnackConfig))
        }
    }

    private fun refreshTodayForCurrentProfile(forceRecomputeRecommendation: Boolean = false) {
        val profile = _uiState.value.profile ?: return
        val foundationProgress = _uiState.value.today?.foundationState?.progress
        if (forceRecomputeRecommendation) {
            ensureTodayMicrodoseRecommendation(
                dateEpochDay = LocalDate.now(clock).toEpochDay(),
                forceRecompute = true,
            )
        }
        _uiState.update { state ->
            state.copy(today = buildTodayState(profile, foundationProgress = foundationProgress))
        }
    }

    fun completeOnboarding(
        profile: UserProfile,
        unitSystem: UnitSystem,
    ) {
        viewModelScope.launch {
            preferencesRepository.saveProfile(profile)
            preferencesRepository.updateUnitSystem(unitSystem)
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

    /**
     * Toggles the expansion state of the snacks card.
     * Requirements: 2.1, 2.3
     */
    fun toggleSnacksExpanded() {
        _uiState.update { state ->
            state.copy(
                today =
                    state.today?.copy(
                        snacksCardExpanded = !state.today.snacksCardExpanded,
                    ),
            )
        }
    }

    /**
     * Handles drill card click to toggle expansion state.
     * Only one drill can be expanded at a time.
     * Requirements: 2.2
     */
    fun onFoundationDrillClick(drill: FoundationDrill) {
        expandedFoundationDrillId = if (expandedFoundationDrillId == drill.id) null else drill.id
        refreshFoundationState()
    }

    /**
     * Marks the Foundation as complete for today.
     * Requirements: 4.1, 4.2
     */
    fun onFoundationComplete() {
        viewModelScope.launch(ioDispatcher) {
            val epochDay = LocalDate.now(clock).toEpochDay()
            foundationProgressService.markComplete(epochDay)
            refreshFoundationState()
        }
    }

    /**
     * Logs balance performance for today.
     * Requirements: 3.1, 3.2, 3.3
     */
    fun onFoundationBalanceLog(
        leftSeconds: Int,
        rightSeconds: Int,
    ) {
        viewModelScope.launch(ioDispatcher) {
            val epochDay = LocalDate.now(clock).toEpochDay()
            foundationProgressService.logBalancePerformance(leftSeconds, rightSeconds, epochDay)
        }
    }

    /**
     * Logs carry performance for today.
     * Requirements: 5.3
     */
    fun onFoundationCarryLog(weightLbs: Int) {
        viewModelScope.launch(ioDispatcher) {
            val epochDay = LocalDate.now(clock).toEpochDay()
            foundationProgressService.logCarryPerformance(weightLbs, epochDay)
        }
    }

    /**
     * Regresses a Foundation category level by 1 (minimum level 1).
     * Requirements: 3.1, 3.2, 3.3
     */
    fun onFoundationRegress(category: com.sevengates.data.FoundationCategory) {
        viewModelScope.launch(ioDispatcher) {
            foundationProgressService.regressCategory(category)
            refreshFoundationState()
        }
    }

    /**
     * Refreshes the Foundation state in the UI.
     */
    private fun refreshFoundationState() {
        viewModelScope.launch(ioDispatcher) {
            val progress = foundationProgressService.progressFlow.first()
            withContext(Dispatchers.Main) {
                val profile = _uiState.value.profile ?: return@withContext
                _uiState.value =
                    _uiState.value.copy(
                        today = buildTodayState(profile, foundationProgress = progress),
                    )
            }
        }
    }

    @Suppress("LongMethod", "ReturnCount")
    fun startSession(onSnacksPaused: (List<SnackScheduleInfo>) -> Unit = {}) {
        val profile = _uiState.value.profile ?: return
        val today = _uiState.value.today ?: return
        viewModelScope.launch(ioDispatcher) {
            val todayEpochDay = LocalDate.now(clock).toEpochDay()
            val recommendation = microdoseRecommendationDao.getByDate(todayEpochDay)
            val recommendedType =
                parseSessionType(
                    recommendation?.sessionType ?: MicrodoseSessionType.STRENGTH_PLANNED.name,
                )
            when (recommendedType) {
                MicrodoseSessionType.ZONE5 -> {
                    val pauseUntil = clock.instant().toEpochMilli() + NINETY_MINUTES_MILLIS
                    val pausedSnacks = pauseMovementSnacks(pauseUntil)
                    val zone5State = buildZone5SessionState()
                    val snackCount = loadSnackCount()
                    withContext(Dispatchers.Main) {
                        _uiState.value =
                            _uiState.value.copy(
                                zone5Session = zone5State,
                                zone2Session = null,
                                mobilitySession = null,
                                powerPrimerSession = null,
                                route = AppRoute.Zone5Session,
                                today = today.copy(snackDueCount = snackCount),
                                sessionDraft = null,
                                summary = null,
                            )
                        onSnacksPaused(pausedSnacks)
                    }
                    return@launch
                }

                MicrodoseSessionType.ZONE2,
                MicrodoseSessionType.ZONE2_OR_MOBILITY,
                -> {
                    val pauseUntil = clock.instant().toEpochMilli() + NINETY_MINUTES_MILLIS
                    val pausedSnacks = pauseMovementSnacks(pauseUntil)
                    val snackCount = loadSnackCount()
                    withContext(Dispatchers.Main) {
                        _uiState.value =
                            _uiState.value.copy(
                                zone2Session = buildZone2SessionState(),
                                zone5Session = null,
                                mobilitySession = null,
                                powerPrimerSession = null,
                                route = AppRoute.Zone2Session,
                                today = today.copy(snackDueCount = snackCount),
                                sessionDraft = null,
                                summary = null,
                            )
                        onSnacksPaused(pausedSnacks)
                    }
                    return@launch
                }

                MicrodoseSessionType.MOBILITY_RECOVERY,
                MicrodoseSessionType.REST,
                -> {
                    val pauseUntil = clock.instant().toEpochMilli() + NINETY_MINUTES_MILLIS
                    val pausedSnacks = pauseMovementSnacks(pauseUntil)
                    val snackCount = loadSnackCount()
                    withContext(Dispatchers.Main) {
                        _uiState.value =
                            _uiState.value.copy(
                                mobilitySession = buildMobilitySessionState(),
                                zone5Session = null,
                                zone2Session = null,
                                powerPrimerSession = null,
                                route = AppRoute.MobilitySession,
                                today = today.copy(snackDueCount = snackCount),
                                sessionDraft = null,
                                summary = null,
                            )
                        onSnacksPaused(pausedSnacks)
                    }
                    return@launch
                }

                MicrodoseSessionType.STRENGTH_PLANNED,
                MicrodoseSessionType.STRENGTH_MODIFIED,
                -> Unit
            }

            val forceModifiedStrength = shouldForceModifiedStrength(todayEpochDay)
            if (!forceModifiedStrength && shouldStartPowerPrimer(todayEpochDay, recommendedType)) {
                val pauseUntil = clock.instant().toEpochMilli() + NINETY_MINUTES_MILLIS
                val pausedSnacks = pauseMovementSnacks(pauseUntil)
                val snackCount = loadSnackCount()
                withContext(Dispatchers.Main) {
                    _uiState.value =
                        _uiState.value.copy(
                            powerPrimerSession = PowerPrimerUiState(),
                            route = AppRoute.PowerPrimer,
                            today = today.copy(snackDueCount = snackCount),
                            sessionDraft = null,
                            zone5Session = null,
                            zone2Session = null,
                            mobilitySession = null,
                            summary = null,
                        )
                    onSnacksPaused(pausedSnacks)
                }
                return@launch
            }

            val pauseUntil = clock.instant().toEpochMilli() + NINETY_MINUTES_MILLIS
            val pausedSnacks = pauseMovementSnacks(pauseUntil)
            val mode =
                if (recommendedType == MicrodoseSessionType.STRENGTH_MODIFIED || forceModifiedStrength) {
                    StrengthSessionMode.MODIFIED
                } else {
                    StrengthSessionMode.PLANNED
                }
            val modeReason =
                if (forceModifiedStrength) {
                    "Safety deload active from recent red/significant pain signals."
                } else {
                    recommendation?.reasonText
                }
            openStrengthDraft(
                profile = profile,
                today = today,
                mode = mode,
                modeReason = modeReason,
            )
            withContext(Dispatchers.Main) {
                onSnacksPaused(pausedSnacks)
            }
        }
    }

    @Suppress("ReturnCount")
    private fun shouldStartPowerPrimer(
        todayEpochDay: Long,
        recommendationType: MicrodoseSessionType,
    ): Boolean {
        if (recommendationType != MicrodoseSessionType.STRENGTH_PLANNED) return false
        if (lastPlyoPausedUntilEpochDay != null && todayEpochDay <= lastPlyoPausedUntilEpochDay!!) return false
        if (
            sessionDao
                .findSince(todayEpochDay)
                .any { it.type == SessionType.OTHER && it.date.toEpochDay() == todayEpochDay }
        ) {
            return false
        }

        val readiness = microdoseReadinessDao.getByDate(todayEpochDay) ?: return false
        val readinessState =
            microdoseEngine.readinessStateFor(
                MicrodoseReadinessCheck(
                    painLevel = parsePainLevel(readiness.painLevel),
                    painRegion = parsePainRegion(readiness.painRegion) ?: PainRegion.NONE,
                    energy = parseEnergyLevel(readiness.energy),
                ),
            )
        if (readinessState != ReadinessState.GREEN) return false
        val region = parsePainRegion(readiness.painRegion)
        if (region in PRIMER_BLOCKED_REGIONS) return false
        if (lastMicrodoseTrainingAge == MicrodoseTrainingAge.BEGINNER) {
            val strengthCount = sessionDao.countByType(SessionType.STRENGTH)
            if (strengthCount < BEGINNER_PRIMER_STRENGTH_MILESTONE) return false
        }
        return true
    }

    private fun shouldForceModifiedStrength(todayEpochDay: Long): Boolean {
        val sinceEpochDay = todayEpochDay - 6L
        val recentReadiness = microdoseReadinessDao.findSince(sinceEpochDay)
        val redCount =
            recentReadiness.count { entity ->
                microdoseEngine.readinessStateFor(
                    MicrodoseReadinessCheck(
                        painLevel = parsePainLevel(entity.painLevel),
                        painRegion = parsePainRegion(entity.painRegion) ?: PainRegion.NONE,
                        energy = parseEnergyLevel(entity.energy),
                    ),
                ) == ReadinessState.RED
            }
        val hasSignificantPain = recentReadiness.any { parsePainLevel(it.painLevel) == PainLevel.SIGNIFICANT }
        return redCount >= 2 || hasSignificantPain
    }

    fun onPowerPrimerCompletedChanged(completed: Boolean) {
        _uiState.update { state ->
            state.copy(powerPrimerSession = state.powerPrimerSession?.copy(completed = completed))
        }
    }

    fun onPowerPrimerQuietLandingsChanged(quietLandings: Boolean) {
        _uiState.update { state ->
            state.copy(powerPrimerSession = state.powerPrimerSession?.copy(quietLandings = quietLandings))
        }
    }

    fun onPowerPrimerPainLevelChanged(painLevel: PainLevel) {
        _uiState.update { state ->
            val primer = state.powerPrimerSession
            state.copy(
                powerPrimerSession =
                    primer?.copy(
                        painLevel = painLevel,
                        painRegion = if (painLevel == PainLevel.NONE) null else primer.painRegion,
                    ),
            )
        }
    }

    fun onPowerPrimerPainRegionChanged(painRegion: PainRegion?) {
        _uiState.update { state ->
            state.copy(powerPrimerSession = state.powerPrimerSession?.copy(painRegion = painRegion))
        }
    }

    @Suppress("ReturnCount")
    fun completePowerPrimerAndStartStrength() {
        val primer = _uiState.value.powerPrimerSession ?: return
        val profile = _uiState.value.profile ?: return
        val today = _uiState.value.today ?: return
        viewModelScope.launch(ioDispatcher) {
            val todayDate = LocalDate.now(clock)
            val todayEpochDay = todayDate.toEpochDay()
            if (primer.completed) {
                sessionDao.insert(
                    Session(
                        date = todayDate,
                        type = SessionType.OTHER,
                        durationMinutes = primer.targetDurationMinutes,
                    ),
                )
            }
            val significantPainReported = primer.painLevel == PainLevel.SIGNIFICANT
            val landingQualityConcern = !primer.quietLandings
            val useModifiedStrength = significantPainReported || landingQualityConcern
            if (significantPainReported) {
                val pauseUntil = todayEpochDay + 7L
                preferencesRepository.setPlyoPausedUntilEpochDay(pauseUntil)
                lastPlyoPausedUntilEpochDay = pauseUntil
            }
            openStrengthDraft(
                profile = profile,
                today = today,
                mode = if (useModifiedStrength) StrengthSessionMode.MODIFIED else StrengthSessionMode.PLANNED,
                modeReason =
                    if (significantPainReported) {
                        "Significant pain reported during power primer; reduced volume for recovery."
                    } else if (landingQualityConcern) {
                        "Landing quality dropped during power primer; reduced volume for control and recovery."
                    } else {
                        "Power primer complete. Continue with planned strength."
                    },
            )
        }
    }

    fun skipPowerPrimerAndStartStrength() {
        val profile = _uiState.value.profile ?: return
        val today = _uiState.value.today ?: return
        viewModelScope.launch(ioDispatcher) {
            openStrengthDraft(
                profile = profile,
                today = today,
                mode = StrengthSessionMode.PLANNED,
                modeReason = "Power primer skipped.",
            )
        }
    }

    fun cancelPowerPrimer() {
        _uiState.update { state ->
            if (state.route != AppRoute.PowerPrimer) {
                state
            } else {
                state.copy(
                    route = AppRoute.Tab(state.currentTab),
                    powerPrimerSession = null,
                )
            }
        }
    }

    private suspend fun openStrengthDraft(
        profile: UserProfile,
        today: TodayUiState,
        mode: StrengthSessionMode,
        modeReason: String?,
    ) {
        val draftId = resolveDraftId()
        val existing = _uiState.value.sessionDraft
        if (existing != null && existing.draftId == draftId) {
            val updatedDraft = applyStrengthMode(existing, mode = mode, reason = modeReason)
            withContext(Dispatchers.Main) {
                _uiState.value =
                    _uiState.value.copy(
                        powerPrimerSession = null,
                        zone5Session = null,
                        zone2Session = null,
                        mobilitySession = null,
                        sessionDraft = updatedDraft,
                        route = AppRoute.LogSession,
                    )
            }
            return
        }
        val baseDraft = buildSessionDraft(profile, draftId)
        val draft = applyStrengthMode(baseDraft, mode = mode, reason = modeReason)
        val snackCount = loadSnackCount()
        withContext(Dispatchers.Main) {
            activeDraftId = draftId
            _uiState.value =
                _uiState.value.copy(
                    powerPrimerSession = null,
                    sessionDraft = draft,
                    zone5Session = null,
                    zone2Session = null,
                    mobilitySession = null,
                    route = AppRoute.LogSession,
                    today = today.copy(snackDueCount = snackCount),
                    summary = null,
                )
        }
    }

    private fun applyStrengthMode(
        draft: SessionLogDraft,
        mode: StrengthSessionMode,
        reason: String?,
    ): SessionLogDraft {
        if (mode != StrengthSessionMode.MODIFIED) {
            return draft.copy(mode = StrengthSessionMode.PLANNED, modeReason = reason)
        }
        val limitedExercises = draft.sets.map { it.exercise }.distinct().take(4).toSet()
        val limitedSets = draft.sets.filter { it.exercise in limitedExercises }
        val recalculatedSets = recomputeAdvice(limitedSets, mode = StrengthSessionMode.MODIFIED)
        val missing = computeMissingRir(recalculatedSets)
        return draft.copy(
            sets = recalculatedSets,
            mode = StrengthSessionMode.MODIFIED,
            modeReason = reason ?: "Reduced volume to support recovery.",
            missingRirSetIds = missing,
            activeToast = null,
        )
    }

    fun onMicrodoseReadinessSubmitted(
        painLevel: PainLevel,
        painRegion: PainRegion?,
        energy: EnergyLevel,
    ) {
        viewModelScope.launch(ioDispatcher) {
            val todayEpochDay = LocalDate.now(clock).toEpochDay()
            val now = nowMillis()
            val existing = microdoseReadinessDao.getByDate(todayEpochDay)
            microdoseReadinessDao.upsert(
                MicrodoseReadinessCheckEntity(
                    dateEpochDay = todayEpochDay,
                    painLevel = painLevel.name,
                    painRegion = painRegion?.name,
                    energy = energy.name,
                    createdAtEpochMillis = existing?.createdAtEpochMillis ?: now,
                    updatedAtEpochMillis = now,
                ),
            )
            ensureTodayMicrodoseRecommendation(todayEpochDay, forceRecompute = true)
            withContext(Dispatchers.Main) {
                refreshTodayForCurrentProfile()
            }
        }
    }

    fun onZone5ModalitySelected(modality: String) {
        _uiState.update { state ->
            state.copy(
                zone5Session = state.zone5Session?.copy(selectedModality = modality),
            )
        }
    }

    fun onZone5EffortSelected(effortBucket: EffortBucket?) {
        _uiState.update { state ->
            state.copy(
                zone5Session = state.zone5Session?.copy(effortBucket = effortBucket),
            )
        }
    }

    fun onZone5PainLevelSelected(painLevel: PainLevel) {
        _uiState.update { state ->
            val zone5State = state.zone5Session
            state.copy(
                zone5Session =
                    zone5State?.copy(
                        painLevel = painLevel,
                        painRegion = if (painLevel == PainLevel.NONE) null else zone5State.painRegion,
                    ),
            )
        }
    }

    fun onZone5PainRegionSelected(painRegion: PainRegion?) {
        _uiState.update { state ->
            state.copy(
                zone5Session = state.zone5Session?.copy(painRegion = painRegion),
            )
        }
    }

    fun onZone2MinutesLoggedChanged(minutes: Int?) {
        _uiState.update { state ->
            state.copy(
                zone2Session = state.zone2Session?.copy(optionalMinutesLogged = minutes),
            )
        }
    }

    fun onMobilityMinutesLoggedChanged(minutes: Int?) {
        _uiState.update { state ->
            state.copy(
                mobilitySession = state.mobilitySession?.copy(optionalMinutesLogged = minutes),
            )
        }
    }

    fun completeZone2Session(onSaved: (Long) -> Unit = {}) {
        val zone2State = _uiState.value.zone2Session ?: return
        val profile = _uiState.value.profile ?: return
        viewModelScope.launch(ioDispatcher) {
            val todayDate = LocalDate.now(clock)
            val todayEpochDay = todayDate.toEpochDay()
            val duration = zone2State.optionalMinutesLogged ?: zone2State.targetDurationMinutes
            val sessionId =
                sessionDao.insert(
                    Session(
                        date = todayDate,
                        type = SessionType.CARDIO,
                        durationMinutes = duration.coerceAtLeast(1),
                    ),
                )
            ensureTodayMicrodoseRecommendation(todayEpochDay, forceRecompute = true)
            val summary =
                SessionSummaryUi(
                    sessionId = sessionId,
                    durationMinutes = duration.coerceAtLeast(1),
                    accomplishments =
                        listOf(
                            "Logged Zone 2 session",
                            "Duration ${duration.coerceAtLeast(1)} min",
                            zone2State.cue,
                        ),
                )
            val foundationProgress = _uiState.value.today?.foundationState?.progress
            val updatedToday = buildTodayState(profile, foundationProgress = foundationProgress)
            withContext(Dispatchers.Main) {
                _uiState.value =
                    _uiState.value.copy(
                        summary = summary,
                        zone5Session = null,
                        zone2Session = null,
                        mobilitySession = null,
                        powerPrimerSession = null,
                        sessionDraft = null,
                        route = AppRoute.SessionSummary,
                        today = updatedToday,
                        train = buildTrainState(profile),
                    )
            }
            onSaved(sessionId)
        }
    }

    fun completeMobilitySession(onSaved: (Long) -> Unit = {}) {
        val mobilityState = _uiState.value.mobilitySession ?: return
        val profile = _uiState.value.profile ?: return
        viewModelScope.launch(ioDispatcher) {
            val todayDate = LocalDate.now(clock)
            val todayEpochDay = todayDate.toEpochDay()
            val duration = mobilityState.optionalMinutesLogged ?: mobilityState.targetDurationMinutes
            val sessionId =
                sessionDao.insert(
                    Session(
                        date = todayDate,
                        type = SessionType.MOBILITY,
                        durationMinutes = duration.coerceAtLeast(1),
                    ),
                )
            ensureTodayMicrodoseRecommendation(todayEpochDay, forceRecompute = true)
            val summary =
                SessionSummaryUi(
                    sessionId = sessionId,
                    durationMinutes = duration.coerceAtLeast(1),
                    accomplishments =
                        listOf(
                            "Logged mobility recovery session",
                            "Duration ${duration.coerceAtLeast(1)} min",
                            mobilityState.recipe,
                        ),
                )
            val foundationProgress = _uiState.value.today?.foundationState?.progress
            val updatedToday = buildTodayState(profile, foundationProgress = foundationProgress)
            withContext(Dispatchers.Main) {
                _uiState.value =
                    _uiState.value.copy(
                        summary = summary,
                        zone5Session = null,
                        zone2Session = null,
                        mobilitySession = null,
                        powerPrimerSession = null,
                        sessionDraft = null,
                        route = AppRoute.SessionSummary,
                        today = updatedToday,
                        train = buildTrainState(profile),
                    )
            }
            onSaved(sessionId)
        }
    }

    @Suppress("LongMethod")
    fun completeZone5Session(onSaved: (Long) -> Unit = {}) {
        val zone5State = _uiState.value.zone5Session ?: return
        val profile = _uiState.value.profile ?: return
        viewModelScope.launch(ioDispatcher) {
            val todayDate = LocalDate.now(clock)
            val todayEpochDay = todayDate.toEpochDay()
            val now = nowMillis()
            val sessionId =
                sessionDao.insert(
                    Session(
                        date = todayDate,
                        type = SessionType.ZONE5,
                        durationMinutes = zone5State.totalDurationMinutes,
                    ),
                )
            zone5SessionLogDao.insert(
                Zone5SessionLogEntity(
                    sessionId = sessionId,
                    templateId = zone5State.templateId,
                    modality = zone5State.selectedModality,
                    effortBucket = zone5State.effortBucket?.name,
                    painLevel = zone5State.painLevel.name,
                    painRegion = zone5State.painRegion?.name,
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now,
                ),
            )
            if (zone5State.painLevel == PainLevel.SIGNIFICANT) {
                val pauseUntil = todayEpochDay + 7L
                preferencesRepository.setZone5PausedUntilEpochDay(pauseUntil)
                lastZone5PausedUntilEpochDay = pauseUntil
            }
            ensureTodayMicrodoseRecommendation(todayEpochDay, forceRecompute = true)
            val summary =
                SessionSummaryUi(
                    sessionId = sessionId,
                    durationMinutes = zone5State.totalDurationMinutes,
                    accomplishments =
                        listOf(
                            "Logged Zone 5 interval session",
                            "Template ${zone5State.templateId}",
                            "Modality ${zone5State.selectedModality}",
                        ),
                )
            val foundationProgress = _uiState.value.today?.foundationState?.progress
            val updatedToday = buildTodayState(profile, foundationProgress = foundationProgress)
            withContext(Dispatchers.Main) {
                _uiState.value =
                    _uiState.value.copy(
                        summary = summary,
                        zone5Session = null,
                        zone2Session = null,
                        mobilitySession = null,
                        powerPrimerSession = null,
                        sessionDraft = null,
                        route = AppRoute.SessionSummary,
                        today = updatedToday,
                        train = buildTrainState(profile),
                    )
            }
            onSaved(sessionId)
        }
    }

    fun cancelZone5Session() {
        _uiState.update { state ->
            if (state.route != AppRoute.Zone5Session) {
                state
            } else {
                state.copy(
                    route = AppRoute.Tab(state.currentTab),
                    zone5Session = null,
                )
            }
        }
    }

    fun cancelZone2Session() {
        _uiState.update { state ->
            if (state.route != AppRoute.Zone2Session) {
                state
            } else {
                state.copy(
                    route = AppRoute.Tab(state.currentTab),
                    zone2Session = null,
                )
            }
        }
    }

    fun cancelMobilitySession() {
        _uiState.update { state ->
            if (state.route != AppRoute.MobilitySession) {
                state
            } else {
                state.copy(
                    route = AppRoute.Tab(state.currentTab),
                    mobilitySession = null,
                )
            }
        }
    }

    fun updateSetReps(
        setId: String,
        newReps: Int,
    ) {
        val clamped = newReps.coerceAtLeast(0)
        applySetUpdate(
            setId = setId,
            field = FIELD_COMPLETED_REPS,
            walValue = clamped.toString(),
        ) { set ->
            set.copy(completedReps = clamped)
        }
    }

    fun updateSetWeight(
        setId: String,
        newWeight: Float,
    ) {
        val clamped = newWeight.coerceAtLeast(0f)
        applySetUpdate(
            setId = setId,
            field = FIELD_WEIGHT_KG,
            walValue = clamped.toString(),
        ) { set ->
            set.copy(weightKg = clamped)
        }
    }

    fun updateSetRir(
        setId: String,
        rirValue: Int,
    ) {
        val draft = _uiState.value.sessionDraft ?: return
        val target = draft.sets.find { it.id == setId } ?: return
        val clamped =
            if (draft.mode == StrengthSessionMode.MODIFIED) {
                rirValue.coerceIn(1, 5)
            } else {
                rirValue.coerceIn(0, 5)
            }
        val isToggleOff = target.rir != null && rirValue == target.rir
        val finalRir = if (isToggleOff) null else clamped
        val walValue = finalRir?.toString() ?: NONE_TOKEN
        applySetUpdate(
            setId = setId,
            field = FIELD_RIR,
            walValue = walValue,
        ) { set ->
            set.copy(rir = finalRir)
        }
    }

    fun updateSetSeconds(
        setId: String,
        seconds: Int,
    ) {
        val clamped = seconds.coerceAtLeast(0)
        applySetUpdate(
            setId = setId,
            field = FIELD_COMPLETED_SECONDS,
            walValue = clamped.toString(),
        ) { set ->
            set.copy(completedSeconds = clamped)
        }
    }

    fun toggleSetSide(setId: String) {
        val draft = _uiState.value.sessionDraft ?: return
        val target = draft.sets.find { it.id == setId } ?: return
        val next =
            when (target.unilateralSide) {
                null -> UnilateralSide.Left
                UnilateralSide.Left -> UnilateralSide.Right
                UnilateralSide.Right -> null
            }
        val walValue = next?.name ?: NONE_TOKEN
        applySetUpdate(
            setId = setId,
            field = FIELD_UNILATERAL_SIDE,
            walValue = walValue,
        ) { set ->
            set.copy(unilateralSide = next)
        }
    }

    fun addSet(exercise: String) {
        val draft = _uiState.value.sessionDraft ?: return
        val exerciseSets = draft.sets.filter { it.exercise == exercise }
        if (exerciseSets.isEmpty()) return

        val template = exerciseSets.last()
        val now = nowMillis()
        val mutable = draft.sets.toMutableList()
        val insertIndex = mutable.indexOf(template) + 1
        val newSetNumber = exerciseSets.maxOf { it.setNumber } + 1
        val newSet =
            template.copy(
                id = UUID.randomUUID().toString(),
                setNumber = newSetNumber,
                completedReps = if (template.isTimed) template.completedReps else template.targetRepsHigh,
                completedSeconds = template.targetSeconds,
                rir = if (template.rirRequired) null else template.rir,
                advice = null,
                history = emptyList(),
                updatedAtEpochMillis = now,
            )
        mutable.add(insertIndex, newSet)
        val renumbered = renumberExerciseSets(mutable, exercise)
        val recalculated = recomputeAdvice(renumbered, mode = draft.mode)
        val missing = computeMissingRir(recalculated)
        _uiState.value =
            _uiState.value.copy(
                sessionDraft =
                    draft.copy(
                        sets = recalculated,
                        missingRirSetIds = missing,
                        activeToast = null,
                    ),
            )
    }

    fun completeExercise(exercise: String) {
        val draft = _uiState.value.sessionDraft ?: return
        val exerciseSets = draft.sets.filter { it.exercise == exercise }
        if (exerciseSets.isEmpty()) return
        val missing = exerciseSets.filter { it.rirRequired && it.rir == null }
        val toast =
            if (missing.isEmpty()) {
                val anchor = exerciseSets.last()
                CoachToastUi(
                    setId = anchor.id,
                    advice = anchor.advice ?: SetAdvice.Maintain,
                    headline = "$exercise logged",
                    detail = "Progression will factor this set into next session.",
                )
            } else {
                CoachToastUi(
                    setId = missing.first().id,
                    advice = SetAdvice.Maintain,
                    headline = "Finish logging",
                    detail = "Select RIR for ${missing.size} remaining ${if (missing.size == 1) "set" else "sets"}.",
                )
            }
        _uiState.value = _uiState.value.copy(sessionDraft = draft.copy(activeToast = toast))
    }

    fun saveSession(
        onSaved: (Long) -> Unit = {},
        onSnacksPaused: (List<SnackScheduleInfo>) -> Unit = {},
    ) {
        val draft = _uiState.value.sessionDraft ?: return
        val profile = _uiState.value.profile ?: return
        if (!showMissingRirToast(draft)) {
            viewModelScope.launch(ioDispatcher) {
                val sessionId = persistSession(draft)
                val pauseUntil = clock.instant().toEpochMilli() + NINETY_MINUTES_MILLIS
                val pausedSnacks = pauseMovementSnacks(pauseUntil)
                val summary = createSummary(sessionId = sessionId, draft = draft)
                val existingFoundationProgress = _uiState.value.today?.foundationState?.progress
                val updatedToday = buildTodayState(profile, foundationProgress = existingFoundationProgress)
                val updatedTrain = buildTrainState(profile)
                withContext(Dispatchers.Main) {
                    _uiState.value =
                        _uiState.value.copy(
                            summary = summary,
                            route = AppRoute.SessionSummary,
                            sessionDraft = null,
                            zone5Session = null,
                            zone2Session = null,
                            mobilitySession = null,
                            powerPrimerSession = null,
                            today = updatedToday,
                            train = updatedTrain,
                        )
                    activeDraftId = null
                    onSnacksPaused(pausedSnacks)
                }
                onSaved(sessionId)
            }
        }
    }

    private fun showMissingRirToast(draft: SessionLogDraft): Boolean {
        if (draft.missingRirSetIds.isEmpty()) return false
        val missingCount = draft.missingRirSetIds.size
        val toast =
            CoachToastUi(
                setId = draft.missingRirSetIds.first(),
                advice = SetAdvice.Maintain,
                headline = "Finish logging",
                detail = "Select RIR for $missingCount remaining ${if (missingCount == 1) "set" else "sets"}.",
            )
        _uiState.value = _uiState.value.copy(sessionDraft = draft.copy(activeToast = toast))
        return true
    }

    fun dismissSummary() {
        val profile = _uiState.value.profile ?: return
        val existingFoundationProgress = _uiState.value.today?.foundationState?.progress
        _uiState.value =
            _uiState.value.copy(
                route = AppRoute.Tab(_uiState.value.currentTab),
                summary = null,
                zone5Session = null,
                zone2Session = null,
                mobilitySession = null,
                powerPrimerSession = null,
                today = buildTodayState(profile, foundationProgress = existingFoundationProgress),
                train = buildTrainState(profile),
            )
    }

    fun openWeekTargets() {
        val today = _uiState.value.today ?: return
        val rollingTargets = today.rollingTargets ?: return
        val nextBest = today.microdoseRecommendation?.sessionTypeLabel ?: "Complete readiness check"
        _uiState.update { state ->
            state.copy(
                weekTargets =
                    WeekTargetsUiState(
                        rollingTargets = rollingTargets,
                        nextBestSessionLabel = nextBest,
                    ),
                route = AppRoute.WeekTargets,
            )
        }
    }

    fun dismissWeekTargets() {
        _uiState.update { state ->
            if (state.route != AppRoute.WeekTargets) {
                state
            } else {
                state.copy(
                    route = AppRoute.Tab(state.currentTab),
                    weekTargets = null,
                )
            }
        }
    }

    fun openHistory() {
        viewModelScope.launch(ioDispatcher) {
            val sinceEpochDay = LocalDate.now(clock).toEpochDay() - 30L
            val sessions = sessionDao.findSince(sinceEpochDay)
            val items =
                sessions.map { session ->
                    HistoryItemUi(
                        sessionId = session.id,
                        dateLabel = session.date.format(historyDateFormatter),
                        sessionTypeLabel = sessionTypeLabel(session.type),
                        durationLabel = "${session.durationMinutes} min",
                    )
                }
            withContext(Dispatchers.Main) {
                _uiState.update { state ->
                    state.copy(
                        historyItems = items,
                        historyDetail = null,
                        route = AppRoute.History,
                    )
                }
            }
        }
    }

    fun openHistoryDetail(sessionId: Long) {
        viewModelScope.launch(ioDispatcher) {
            val session = sessionDao.getById(sessionId) ?: return@launch
            val details =
                buildList {
                    add("Date ${session.date.format(historyDateFormatter)}")
                    add("Duration ${session.durationMinutes} min")
                    when (session.type) {
                        SessionType.STRENGTH -> {
                            val sets = sessionRepository.setsForSession(sessionId)
                            add("Strength sets ${sets.size}")
                            sets.take(8).forEach { set ->
                                val repsPart = if (set.seconds != null) "${set.seconds}s" else "${set.reps} reps"
                                val weightPart = if (set.weightKg > 0f) " @ ${set.weightKg} kg" else ""
                                add("${set.exercise}: $repsPart$weightPart")
                            }
                        }
                        SessionType.ZONE5 -> {
                            val z5 = zone5SessionLogDao.getBySessionId(sessionId)
                            if (z5 != null) {
                                add("Template ${z5.templateId}")
                                add("Modality ${z5.modality}")
                                z5.effortBucket?.let { add("Effort ${it.lowercase()}") }
                                add("Pain ${z5.painLevel.lowercase()}")
                            }
                        }
                        SessionType.CARDIO -> add("Zone 2 cardio session")
                        SessionType.MOBILITY -> add("Mobility / recovery session")
                        SessionType.OTHER -> add("Power primer / auxiliary session")
                    }
                }
            withContext(Dispatchers.Main) {
                _uiState.update { state ->
                    state.copy(
                        historyDetail =
                            HistoryDetailUi(
                                sessionId = sessionId,
                                headline = sessionTypeLabel(session.type),
                                details = details,
                            ),
                        route = AppRoute.HistoryDetail,
                    )
                }
            }
        }
    }

    fun dismissHistory() {
        _uiState.update { state ->
            if (state.route != AppRoute.History) {
                state
            } else {
                state.copy(
                    route = AppRoute.Tab(state.currentTab),
                    historyItems = emptyList(),
                    historyDetail = null,
                )
            }
        }
    }

    fun dismissHistoryDetail() {
        _uiState.update { state ->
            if (state.route != AppRoute.HistoryDetail) {
                state
            } else {
                state.copy(
                    route = AppRoute.History,
                    historyDetail = null,
                )
            }
        }
    }

    fun cancelSession() {
        val currentRoute = _uiState.value.route
        if (currentRoute !is AppRoute.LogSession) return
        _uiState.value =
            _uiState.value.copy(
                route = AppRoute.Tab(_uiState.value.currentTab),
                sessionDraft = null,
            )
    }

    fun onUnitSystemSelected(system: UnitSystem) {
        viewModelScope.launch(ioDispatcher) {
            preferencesRepository.updateUnitSystem(system)
            eventLogger.logSettingsChanged("unit_system", mapOf("value" to system.storageValue))
        }
    }

    fun onThemeSelected(theme: ThemePreference) {
        viewModelScope.launch(ioDispatcher) {
            preferencesRepository.updateTheme(theme)
            eventLogger.logSettingsChanged("theme", mapOf("value" to theme.storageValue))
        }
    }

    fun onTextScaleSelected(textScale: TextScalePreference) {
        viewModelScope.launch(ioDispatcher) {
            preferencesRepository.updateTextScale(textScale)
            eventLogger.logSettingsChanged("text_scale", mapOf("value" to textScale.storageValue))
        }
    }

    fun onReduceMotionToggled(enabled: Boolean) {
        viewModelScope.launch(ioDispatcher) {
            preferencesRepository.setReduceMotion(enabled)
            eventLogger.logSettingsChanged("reduce_motion", mapOf("enabled" to enabled))
        }
    }

    fun onHighContrastToggled(enabled: Boolean) {
        viewModelScope.launch(ioDispatcher) {
            preferencesRepository.setHighContrast(enabled)
            eventLogger.logSettingsChanged("high_contrast", mapOf("enabled" to enabled))
        }
    }

    fun onHapticsToggled(enabled: Boolean) {
        viewModelScope.launch(ioDispatcher) {
            preferencesRepository.setHapticsEnabled(enabled)
            eventLogger.logSettingsChanged("haptics", mapOf("enabled" to enabled))
        }
    }

    fun onToggleMovementSnacks(enabled: Boolean) = onMovementSnacksToggled(enabled)

    fun onMovementSnackSoundSelected(uri: String?) {
        viewModelScope.launch(ioDispatcher) {
            val current = loadMovementSnackConfig()
            preferencesRepository.updateMovementSnackConfig(current.copy(soundUri = uri))
            eventLogger.logSettingsChanged("movement_snacks_sound", mapOf("uri" to (uri ?: "null")))
        }
    }

    fun onMovementSnackAlarmModeSelected(alarmMode: com.sevengates.data.AlarmMode) {
        viewModelScope.launch(ioDispatcher) {
            val current = loadMovementSnackConfig()
            preferencesRepository.updateMovementSnackConfig(current.copy(alarmMode = alarmMode))
            eventLogger.logSettingsChanged("movement_snacks_alarm_mode", mapOf("mode" to alarmMode.storageValue))
        }
    }

    fun onPlanEquipmentSelected(option: EquipmentOption) {
        val profile = _uiState.value.profile ?: return
        viewModelScope.launch(ioDispatcher) {
            preferencesRepository.saveProfile(profile.copy(equipment = option))
            eventLogger.logSettingsChanged("plan_equipment", mapOf("value" to option.storageValue))
        }
    }

    fun onConstraintRegionToggled(region: PainRegion) {
        viewModelScope.launch(ioDispatcher) {
            constraintRegionUpdateMutex.withLock {
                val current = preferencesRepository.constraintRegionsFlow.first()
                val updated =
                    if (region in current) {
                        current - region
                    } else {
                        current + region
                    }
                preferencesRepository.setConstraintRegions(updated)
                eventLogger.logSettingsChanged(
                    "constraint_regions",
                    mapOf("count" to updated.size.toString()),
                )
            }
        }
    }

    fun onAdvancedLoggingToggled(enabled: Boolean) {
        viewModelScope.launch(ioDispatcher) {
            preferencesRepository.setAdvancedLoggingEnabled(enabled)
            eventLogger.logSettingsChanged("advanced_logging", mapOf("enabled" to enabled))
        }
    }

    fun onAdvancedModeToggled(enabled: Boolean) {
        viewModelScope.launch(ioDispatcher) {
            preferencesRepository.setAdvancedModeEnabled(enabled)
            eventLogger.logSettingsChanged("advanced_mode", mapOf("enabled" to enabled))
        }
    }

    fun onResetPlanRequested() {
        viewModelScope.launch(ioDispatcher) {
            preferencesRepository.setZone5PausedUntilEpochDay(null)
            preferencesRepository.setPlyoPausedUntilEpochDay(null)
            lastZone5PausedUntilEpochDay = null
            lastPlyoPausedUntilEpochDay = null
            ensureTodayMicrodoseRecommendation(LocalDate.now(clock).toEpochDay(), forceRecompute = true)
            withContext(Dispatchers.Main) {
                refreshTodayForCurrentProfile()
            }
            eventLogger.logSettingsChanged("plan_reset", emptyMap())
        }
    }

    fun onRestPresetSelected(option: RestPresetOption) {
        viewModelScope.launch(ioDispatcher) {
            preferencesRepository.updateRestPreset(option.preset)
            eventLogger.logSettingsChanged(
                key = "rest_preset",
                properties = mapOf("preset" to option.id),
            )
        }
    }

    fun onAutoStartRestToggled(enabled: Boolean) {
        viewModelScope.launch(ioDispatcher) {
            preferencesRepository.setAutoStartRest(enabled)
            eventLogger.logSettingsChanged("auto_start_rest", mapOf("enabled" to enabled))
        }
    }

    fun onHealthIntegrationToggled(enabled: Boolean) {
        viewModelScope.launch(ioDispatcher) {
            if (enabled) {
                val state = lastHealthIntegration
                healthIntegrationRepository.enableIntegration(
                    sleepScopeGranted = state.scopes.sleep,
                    restingHeartRateScopeGranted = state.scopes.restingHeartRate,
                )
            } else {
                healthIntegrationRepository.disableIntegration()
            }
        }
    }

    fun onHealthSleepScopeToggled(enabled: Boolean) {
        viewModelScope.launch(ioDispatcher) {
            val state = lastHealthIntegration
            healthIntegrationRepository.updateOptionalScopes(
                sleepScopeGranted = enabled,
                restingHeartRateScopeGranted = state.scopes.restingHeartRate,
            )
        }
    }

    fun onHealthRestingHeartRateToggled(enabled: Boolean) {
        viewModelScope.launch(ioDispatcher) {
            val state = lastHealthIntegration
            healthIntegrationRepository.updateOptionalScopes(
                sleepScopeGranted = state.scopes.sleep,
                restingHeartRateScopeGranted = enabled,
            )
        }
    }

    fun onHealthSyncRequested() {
        viewModelScope.launch(ioDispatcher) {
            healthIntegrationRepository.requestSync()
        }
    }

    fun selectTab(tab: AppTab) {
        val profile = _uiState.value.profile ?: return
        val previousState = _uiState.value
        if (previousState.currentTab == tab && previousState.route is AppRoute.Tab) return

        _uiState.value = previousState.copy(currentTab = tab, route = AppRoute.Tab(tab))
        eventLogger.logTabView(tab.analyticsId)

        when (tab) {
            AppTab.Daily ->
                _uiState.update { state ->
                    val existingFoundationProgress = state.today?.foundationState?.progress
                    state.copy(today = buildTodayState(profile, foundationProgress = existingFoundationProgress))
                }
            AppTab.Train ->
                _uiState.update { state ->
                    val trainState = state.train ?: buildTrainState(profile)
                    state.copy(train = trainState)
                }
            AppTab.Progress -> loadProgressState()
            AppTab.Learn ->
                _uiState.update { state ->
                    val learnState = buildLearnState(lessonProgress.value)
                    state.copy(learn = learnState)
                }
            AppTab.Profile -> Unit
        }
    }

    fun completeLesson(lessonId: String) {
        viewModelScope.launch(ioDispatcher) {
            lessonRepository.markComplete(lessonId)
        }
    }

    fun scheduleSnack(onPrepared: (SnackScheduleInfo) -> Unit) {
        val now = clock.instant()
        val followUp = THIRTY_MINUTES_MILLIS
        viewModelScope.launch(ioDispatcher) {
            val config = preferencesRepository.movementSnackConfigFlow.first()
            val pauseUntil = preferencesRepository.movementSnackPauseUntilFlow.first()
            val showAtInstant = computeNextSnackTime(now, config, pauseUntil)
            val snackId =
                movementSnackDao.insert(
                    MovementSnack(scheduledAtEpochMillis = showAtInstant.toEpochMilli()),
                )
            refreshSnackCount()
            withContext(Dispatchers.Main) {
                onPrepared(
                    SnackScheduleInfo(
                        snackId = snackId,
                        showAtEpochMillis = showAtInstant.toEpochMilli(),
                        followUpDelayMillis = followUp,
                    ),
                )
            }
        }
    }

    private fun computeNextSnackTime(
        now: java.time.Instant,
        config: MovementSnackConfig,
        pauseUntilEpochMillis: Long?,
    ): java.time.Instant {
        return com.sevengates.snacks.MovementSnackSchedulingLogic.computeNextSnackTime(
            now = now,
            config = config,
            pauseUntilEpochMillis = pauseUntilEpochMillis,
            zone = clock.zone,
        )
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

    private suspend fun persistSession(draft: SessionLogDraft): Long {
        val todayDate = LocalDate.now(clock)
        val sessionId =
            sessionRepository.saveSessionWithSets(
                session =
                    Session(
                        date = todayDate,
                        type = SessionType.STRENGTH,
                        durationMinutes = draft.durationMinutes,
                    ),
                setInputs = toStrengthSetInputs(draft),
                draftId = draft.draftId,
            )
        eventLogger.logSession(draft.durationMinutes)
        return sessionId
    }

    private fun toStrengthSetInputs(draft: SessionLogDraft): List<StrengthSetInput> =
        draft.sets.map { setDraft ->
            StrengthSetInput(
                exercise = setDraft.exercise,
                reps = setDraft.completedReps,
                weightKg = setDraft.weightKg,
                rir = setDraft.rir,
                unilateralSide = setDraft.unilateralSide,
                seconds = setDraft.completedSeconds,
                advice = setDraft.advice,
                updatedAtEpochMillis = setDraft.updatedAtEpochMillis,
                history = setDraft.history,
            )
        }

    @Suppress("LongMethod")
    private suspend fun buildSessionDraft(
        profile: UserProfile,
        draftId: String,
    ): SessionLogDraft {
        val equipmentConfig = profile.equipment.toEquipmentConfig()
        val recommendation =
            recommendationService.suggest(
                context = RecommendationContext(acwrWindow28 = List(28) { 0.8 }),
                equipment = equipmentConfig,
            )
        val recipes = parseRecommendedExercises(recommendation.exercises, profile.equipment)
        val plannedBlocks = planner.plan(recipes.map { it.block }, profile.sessionMinutes)
        val finalRecipes =
            recipes.filter { recipe ->
                plannedBlocks.any { it.name == recipe.block.name }
            }
        val previousByExercise =
            finalRecipes
                .map { it.exercise }
                .distinct()
                .associateWith { exercise -> sessionRepository.latestSetForExercise(exercise) }
        val baseSets = mutableListOf<SetLogDraft>()
        finalRecipes.forEach { recipe ->
            val baseWeight = adjustedWeight(recipe.defaultWeightKg, profile.equipment)
            val previous = previousByExercise[recipe.exercise]
            for (index in 1..recipe.sets) {
                val now = nowMillis()
                val initialReps = previous?.reps ?: recipe.repRange?.last ?: recipe.targetSeconds ?: 0
                val initialRir = if (recipe.rirRequired) null else 2
                baseSets +=
                    SetLogDraft(
                        id = UUID.randomUUID().toString(),
                        exercise = recipe.exercise,
                        setNumber = index,
                        targetRepsLow = recipe.repRange?.first ?: 0,
                        targetRepsHigh = recipe.repRange?.last ?: 0,
                        targetWeightKg = baseWeight,
                        completedReps = if (recipe.isTimed) 0 else initialReps,
                        weightKg = previous?.weightKg ?: baseWeight,
                        rir = initialRir,
                        rirRequired = recipe.rirRequired,
                        unilateralSide = null,
                        previousReps = previous?.reps,
                        previousWeightKg = previous?.weightKg,
                        advice = null,
                        updatedAtEpochMillis = now,
                        history = emptyList(),
                        isTimed = recipe.isTimed,
                        targetSeconds = recipe.targetSeconds,
                        completedSeconds = recipe.targetSeconds,
                    )
            }
        }
        val walEntries = sessionRepository.pendingDraftEntries(draftId)
        val mergedSets = applyWalEntries(baseSets, walEntries)
        val recalculatedSets = recomputeAdvice(mergedSets, mode = StrengthSessionMode.PLANNED)
        val missingRir = computeMissingRir(recalculatedSets)
        val foundationProgress =
            _uiState.value.today?.foundationState?.progress
                ?: foundationProgressService.progressFlow.firstOrNull()
        val foundationState =
            buildFoundationState(
                progress = foundationProgress,
                mode = foundationModeForExercises(finalRecipes.map { it.exercise }),
            )
        return SessionLogDraft(
            draftId = draftId,
            sets = recalculatedSets,
            durationMinutes = profile.sessionMinutes,
            activeToast = null,
            missingRirSetIds = missingRir,
            foundationState = foundationState,
        )
    }

    private fun parseRecommendedExercises(
        exercises: List<String>,
        equipment: EquipmentOption,
    ): List<BlockRecipe> {
        return exercises.mapIndexed { index, exerciseLine ->
            val parsedExercise = parseExerciseLine(exerciseLine)
            val blockType =
                when (index) {
                    0 -> Block.primary(exerciseLine)
                    in 1..2 -> Block.secondary(exerciseLine)
                    else -> Block.accessory(exerciseLine)
                }
            BlockRecipe(
                block = blockType,
                exercise = parsedExercise.name,
                sets = parsedExercise.sets,
                repRange = parsedExercise.repRange,
                defaultWeightKg = getDefaultWeight(parsedExercise.name, equipment),
                rirRequired = !parsedExercise.isTimed,
                isTimed = parsedExercise.isTimed,
                targetSeconds = parsedExercise.targetSeconds,
            )
        }
    }

    private data class ParsedExercise(
        val name: String,
        val sets: Int,
        val repRange: IntRange?,
        val isTimed: Boolean = false,
        val targetSeconds: Int? = null,
    )

    private fun parseExerciseLine(line: String): ParsedExercise {
        val setsRepsPattern = Regex("""(.+?)\s+(\d+)x(\d+)""")
        val setsTimePattern = Regex("""(.+?)\s+(\d+)x(\d+)s""")
        val amrapPattern = Regex("""(.+?)\s+(\d+)xAMRAP""")

        return when {
            setsTimePattern.containsMatchIn(line) -> {
                val match = setsTimePattern.find(line)!!
                ParsedExercise(
                    name = match.groupValues[1].trim(),
                    sets = match.groupValues[2].toInt(),
                    repRange = null,
                    isTimed = true,
                    targetSeconds = match.groupValues[3].toInt(),
                )
            }
            amrapPattern.containsMatchIn(line) -> {
                val match = amrapPattern.find(line)!!
                ParsedExercise(
                    name = match.groupValues[1].trim(),
                    sets = match.groupValues[2].toInt(),
                    repRange = 8..20,
                )
            }
            setsRepsPattern.containsMatchIn(line) -> {
                val match = setsRepsPattern.find(line)!!
                val reps = match.groupValues[3].toInt()
                ParsedExercise(
                    name = match.groupValues[1].trim(),
                    sets = match.groupValues[2].toInt(),
                    repRange = reps..reps,
                )
            }
            else ->
                ParsedExercise(
                    name = line.substringBefore(" ").trim().ifEmpty { line },
                    sets = 3,
                    repRange = 8..12,
                )
        }
    }

    private fun getDefaultWeight(
        exerciseName: String,
        equipment: EquipmentOption,
    ): Float {
        val name = exerciseName.lowercase()
        return when {
            name.contains("squat") && equipment != EquipmentOption.BODYWEIGHT -> 60f
            name.contains("deadlift") -> 80f
            name.contains("press") && equipment != EquipmentOption.BODYWEIGHT -> 40f
            name.contains("row") && equipment != EquipmentOption.BODYWEIGHT -> 40f
            name.contains("lunge") && equipment != EquipmentOption.BODYWEIGHT -> 20f
            name.contains("pulldown") -> 40f
            else -> 0f
        }
    }

    private fun EquipmentOption.toEquipmentConfig(): EquipmentConfig =
        when (this) {
            EquipmentOption.BODYWEIGHT -> EquipmentConfig.noEquipment()
            EquipmentOption.DUMBBELLS ->
                EquipmentConfig(
                    hasBarbell = false,
                    hasDumbbells = true,
                    hasPulldownOrPullup = true,
                )
            EquipmentOption.BARBELLS ->
                EquipmentConfig(
                    hasBarbell = true,
                    hasDumbbells = true,
                    hasPulldownOrPullup = true,
                )
            EquipmentOption.FULL_GYM ->
                EquipmentConfig(
                    hasBarbell = true,
                    hasDumbbells = true,
                    hasPulldownOrPullup = true,
                )
        }

    private fun applySetUpdate(
        setId: String,
        field: String,
        walValue: String,
        mutation: (SetLogDraft) -> SetLogDraft,
    ) {
        val currentState = _uiState.value
        val draft = currentState.sessionDraft ?: return
        val now = nowMillis()
        val updatedSets =
            draft.sets.map { set ->
                if (set.id != setId) {
                    set
                } else {
                    val mutated = mutation(set)
                    mutated.copy(
                        updatedAtEpochMillis = now,
                        history = set.history + SetLogHistoryEntry(field, walValue, now),
                    )
                }
            }
        val recalculated = recomputeAdvice(updatedSets, mode = draft.mode)
        val missing = computeMissingRir(recalculated)
        val activeToast =
            if (field == FIELD_RIR) {
                buildCoachToast(recalculated.find { it.id == setId })
            } else {
                draft.activeToast
            }
        val updatedDraft =
            draft.copy(
                sets = recalculated,
                missingRirSetIds = missing,
                activeToast = activeToast,
            )
        _uiState.value = currentState.copy(sessionDraft = updatedDraft)
        recordWalUpdate(setId, field, walValue, now)
        if (field == FIELD_RIR) {
            updatedDraft.sets.find { it.id == setId }?.let { logSetCompletion(it) }
        }
    }

    private fun recomputeAdvice(
        sets: List<SetLogDraft>,
        mode: StrengthSessionMode,
    ): List<SetLogDraft> {
        val grouped = sets.groupBy { it.exercise }
        return sets.map { set ->
            val advice = adviceForSet(set, grouped[set.exercise].orEmpty(), mode = mode)
            if (advice == set.advice) set else set.copy(advice = advice)
        }
    }

    @Suppress("ReturnCount")
    private fun adviceForSet(
        set: SetLogDraft,
        exerciseSets: List<SetLogDraft>,
        mode: StrengthSessionMode,
    ): SetAdvice? {
        if (shouldSkipAdvice(set)) return null
        val finalSetNumber = exerciseSets.maxOfOrNull { it.setNumber } ?: set.setNumber
        val baseAdvice =
            SetAdviceCalculator.evaluate(
                reps = set.completedReps,
                rir = set.rir,
                repRangeLow = set.targetRepsLow,
                repRangeHigh = set.targetRepsHigh,
                isFinalSet = set.setNumber == finalSetNumber,
            )
        if (mode != StrengthSessionMode.MODIFIED) return baseAdvice
        return when (baseAdvice) {
            SetAdvice.AddWeightNow,
            SetAdvice.ScheduleUp,
            -> SetAdvice.Maintain
            else -> baseAdvice
        }
    }

    private fun shouldSkipAdvice(set: SetLogDraft): Boolean =
        !set.rirRequired ||
            set.isTimed ||
            set.rir == null ||
            (set.targetRepsLow == 0 && set.targetRepsHigh == 0)

    private fun computeMissingRir(sets: List<SetLogDraft>): Set<String> =
        sets.filter { it.rirRequired && it.rir == null }.map { it.id }.toSet()

    private fun buildCoachToast(set: SetLogDraft?): CoachToastUi? =
        set
            ?.takeIf { it.advice != null && it.rir != null }
            ?.let { candidate ->
                val advice = candidate.advice!!
                val (headline, detail) = adviceMessages(candidate, advice)
                CoachToastUi(setId = candidate.id, advice = advice, headline = headline, detail = detail)
            }

    private fun adviceMessages(
        set: SetLogDraft,
        advice: SetAdvice,
    ): Pair<String, String> =
        when (advice) {
            SetAdvice.AddWeightNow ->
                "Add weight now" to (
                    "${set.exercise}: ${set.completedReps} reps @ RIR ${set.rir}. " +
                        "Add 2.5-5% this set."
                )
            SetAdvice.ScheduleUp ->
                "Schedule heavier load" to (
                    "Log ${set.exercise} +2.5-5% next session after ${set.completedReps} reps " +
                        "@ RIR ${set.rir}."
                )
            SetAdvice.KeepWeightAddReps ->
                "Keep weight, chase reps" to "Aim for ${set.targetRepsHigh} reps before adding load on ${set.exercise}."
            SetAdvice.ReduceWeight ->
                "Trim load" to (
                    "${set.exercise} felt too hot. Drop 2.5-5% and stay within " +
                        "${set.targetRepsLow}-${set.targetRepsHigh} reps."
                )
            SetAdvice.Maintain ->
                "Hold steady" to "Stay at this load and repeat the rep target for ${set.exercise}."
        }

    private fun recordWalUpdate(
        setId: String,
        field: String,
        walValue: String,
        updatedAt: Long,
    ) {
        val draftId = activeDraftId ?: _uiState.value.sessionDraft?.draftId ?: return
        viewModelScope.launch(ioDispatcher) {
            sessionRepository.recordDraftUpdate(draftId, setId, field, walValue, updatedAt)
        }
    }

    private fun logSetCompletion(set: SetLogDraft) {
        eventLogger.logSetLogged(
            SetLogEvent(
                exercise = set.exercise,
                setNumber = set.setNumber,
                reps = if (set.isTimed) null else set.completedReps,
                rir = set.rir,
                weightKg = if (set.weightKg <= 0f) null else set.weightKg,
                advice = set.advice,
            ),
        )
    }

    private fun applyWalEntries(
        baseSets: List<SetLogDraft>,
        entries: List<SetLogWalEntry>,
    ): List<SetLogDraft> {
        if (entries.isEmpty()) return baseSets
        val mutable = baseSets.associateBy { it.id }.toMutableMap()
        entries.sortedBy { it.updatedAtEpochMillis }.forEach { entry ->
            val current = mutable[entry.setId] ?: return@forEach
            val updated = updateSetFromWal(current, entry)
            mutable[entry.setId] =
                updated.copy(
                    history =
                        current.history +
                            SetLogHistoryEntry(entry.field, entry.value, entry.updatedAtEpochMillis),
                    updatedAtEpochMillis = entry.updatedAtEpochMillis,
                )
        }
        return baseSets.map { mutable[it.id] ?: it }
    }

    private fun updateSetFromWal(
        current: SetLogDraft,
        entry: SetLogWalEntry,
    ): SetLogDraft =
        when (entry.field) {
            FIELD_COMPLETED_REPS -> current.copy(completedReps = entry.value.toIntOrNull() ?: current.completedReps)
            FIELD_WEIGHT_KG -> current.copy(weightKg = entry.value.toFloatOrNull() ?: current.weightKg)
            FIELD_RIR -> current.copy(rir = parseRir(entry.value, current.rir))
            FIELD_UNILATERAL_SIDE ->
                current.copy(
                    unilateralSide = parseUnilateralSide(entry.value, current.unilateralSide),
                )
            FIELD_COMPLETED_SECONDS ->
                current.copy(
                    completedSeconds = entry.value.toIntOrNull() ?: current.completedSeconds,
                )
            else -> current
        }

    private fun parseRir(
        value: String,
        fallback: Int?,
    ): Int? =
        when (value.lowercase(Locale.US)) {
            NONE_TOKEN -> null
            else -> value.toIntOrNull() ?: fallback
        }

    private fun parseUnilateralSide(
        value: String,
        fallback: UnilateralSide?,
    ): UnilateralSide? =
        when (value) {
            NONE_TOKEN -> null
            UnilateralSide.Left.name -> UnilateralSide.Left
            UnilateralSide.Right.name -> UnilateralSide.Right
            else -> fallback
        }

    private fun renumberExerciseSets(
        sets: List<SetLogDraft>,
        exercise: String,
    ): List<SetLogDraft> {
        var counter = 1
        return sets.map { set ->
            if (set.exercise != exercise) {
                set
            } else {
                set.copy(setNumber = counter++)
            }
        }
    }

    private fun resolveDraftId(): String = "strength-${LocalDate.now(clock)}"

    private fun nowMillis(): Long = clock.instant().toEpochMilli()

    private fun buildTrainState(profile: UserProfile): TrainUiState =
        TrainUiState(
            planner = buildPlannerDays(profile),
            gateStates = gateStatesFor(profile),
            safetyFlags = safetyFlagsFor(profile),
            plyoBudget = plyoBudgetFor(profile),
            lessonTeaser = lessonTeaser(),
            programBuilder = programBuilderState(profile),
        )

    private fun gateStatesFor(profile: UserProfile): List<GateTileState> {
        val isCautious = profile.caution
        return listOf(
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
                status = if (isCautious) GateStatus.Locked else GateStatus.Suggested,
                progress = if (isCautious) 0.25f else 0.4f,
                reason =
                    if (isCautious) {
                        "Plyo exposures limited while caution flag is on."
                    } else {
                        "Warmups trending safe; prep for next plyo unlock."
                    },
                recommendedSession = "Plyo prep warm-up",
                unlockCriteria = "Pass tendon checks and balance drill this week.",
            ),
        )
    }

    private fun safetyFlagsFor(profile: UserProfile): Set<String> =
        if (profile.caution) {
            setOf("NO_STACK_L4_L5_MAXSPEED")
        } else {
            emptySet()
        }

    private fun plyoBudgetFor(profile: UserProfile): PlyoBudgetUi =
        if (profile.caution) {
            PlyoBudgetUi(used = 0, target = 2)
        } else {
            PlyoBudgetUi(used = 1, target = 3)
        }

    private fun lessonTeaser(): LessonTeaserUi =
        LessonTeaserUi(
            title = "Next lesson",
            description = "Gate warm-up primer tailored to your Train plan.",
            actionLabel = "Review lesson",
        )

    private fun programBuilderState(profile: UserProfile): ProgramBuilderUiState {
        val splitOptions = ProgramSplit.values().toList()
        val goalOptions = ProgramGoal.values().toList()
        val durationOptions = listOf(20, 30, 45, 60)
        val selectedSplit = if (profile.sessionMinutes >= 45) ProgramSplit.FOUR_DAY else ProgramSplit.THREE_DAY
        val selectedGoal =
            when {
                profile.caution -> ProgramGoal.LONGEVITY
                profile.sessionMinutes >= 45 -> ProgramGoal.STRENGTH
                else -> ProgramGoal.HYPERTROPHY
            }
        val gateProgress = computeGateProgress(profile, selectedGoal, profile.sessionMinutes)
        val lockedMessage =
            gateProgress.firstOrNull { !it.unlocked }?.lockedMessage
                ?.takeIf { it.isNotBlank() }
        val progressionResult = planProgression(profile)
        val warmupSets = makeWarmupUi(profile, progressionResult)
        return ProgramBuilderUiState(
            splitOptions = splitOptions,
            selectedSplit = selectedSplit,
            goalOptions = goalOptions,
            selectedGoal = selectedGoal,
            durationMinutesOptions = durationOptions,
            selectedDurationMinutes = profile.sessionMinutes,
            equipmentOptions = EquipmentOption.values().toList(),
            selectedEquipment = profile.equipment,
            gateProgress = gateProgress,
            lockedTemplatesMessage = lockedMessage,
            warmupSets = warmupSets,
        )
    }

    private fun computeGateProgress(
        profile: UserProfile,
        goal: ProgramGoal,
        durationMinutes: Int,
    ): List<GateProgressUi> {
        val baseHistory =
            mutableListOf(
                GateTestEvent("G1", passed = true),
                GateTestEvent("G1", passed = true),
            )
        if (profile.caution) {
            baseHistory += listOf(GateTestEvent("G2", passed = true), GateTestEvent("G2", passed = false))
        } else {
            baseHistory += listOf(GateTestEvent("G2", passed = true), GateTestEvent("G2", passed = true))
        }
        val states =
            gateTestTracker.compute(baseHistory)
                .entries
                .sortedBy { it.key }
        return states.map { (gateId, state) ->
            val lockedMessage =
                if (state.unlocked) {
                    ""
                } else {
                    "Pass $gateId to unlock ${goal.label} $durationMinutes min template."
                }
            GateProgressUi(
                gateId = gateId,
                unlocked = state.unlocked,
                consecutivePasses = state.consecutivePasses,
                badgeLabel = gateId,
                lockedMessage = lockedMessage,
            )
        }
    }

    private fun planProgression(profile: UserProfile): WeightedProgressionResult? =
        when {
            profile.equipment == EquipmentOption.BODYWEIGHT -> null
            else -> {
                val template = strengthTemplate.firstOrNull { it.repRange != null }
                val repRange = template?.repRange
                if (template == null || repRange == null) {
                    null
                } else {
                    val baseWeight = adjustedWeight(template.defaultWeightKg, profile.equipment)
                    val performance = samplePerformanceFor(profile, repRange)
                    val signals = computeProgressionSignals(profile, performance)
                    progressionRuleset.planWeighted(
                        input =
                            WeightedProgressionInput(
                                currentWeightKg = baseWeight,
                                repRange = repRange,
                                performance = performance,
                            ),
                        signals = signals,
                    )
                }
            }
        }

    private fun samplePerformanceFor(
        profile: UserProfile,
        repRange: IntRange,
    ): List<SetPerformance> =
        if (profile.caution) {
            listOf(
                SetPerformance(reps = repRange.first, rir = 0),
                SetPerformance(reps = repRange.first, rir = 1),
                SetPerformance(reps = repRange.first, rir = 1),
            )
        } else {
            listOf(
                SetPerformance(reps = repRange.last, rir = 3),
                SetPerformance(reps = repRange.last, rir = 2),
                SetPerformance(reps = repRange.last, rir = 2),
            )
        }

    private fun computeProgressionSignals(
        profile: UserProfile,
        performance: List<SetPerformance>,
    ): ProgressionSignals {
        val readiness = if (profile.caution) ReadinessGate.Yellow else ReadinessGate.Green
        val deloadSignals =
            DeloadSignals(
                zeroRirFirstSets = performance.count { (it.rir ?: 1) <= 0 },
                globalRepChangePercent = if (profile.caution) -12.0 else 0.0,
                poorSleepDays = if (profile.caution) 3 else 0,
            )
        val recommendDeload = deloadHeuristic.shouldDeload(deloadSignals)
        return ProgressionSignals(
            readiness = readiness,
            deloadRecommended = recommendDeload,
            forcedDeload = false,
        )
    }

    private fun makeWarmupUi(
        profile: UserProfile,
        progression: WeightedProgressionResult?,
    ): List<WarmupSetUi> {
        val emphasizeReps = progression?.emphasizeReps == true
        val warmupSets =
            if (profile.equipment == EquipmentOption.BODYWEIGHT) {
                val targetLeverage = if (profile.caution) 2 else 4
                val baseHold = if (profile.caution) 15 else 20
                warmupGenerator.generateBodyweight(
                    targetLeverage = targetLeverage,
                    baseHoldSeconds = baseHold,
                )
            } else {
                val targetWeight =
                    progression?.nextWeightKg
                        ?: adjustedWeight(
                            strengthTemplate.first().defaultWeightKg,
                            profile.equipment,
                        )
                val loads = availableLoadsFor(profile.equipment, targetWeight)
                warmupGenerator.generateWeighted(targetWeight, loads)
            }
        return warmupSets.map { it.toUi(emphasizeReps) }
    }

    private fun availableLoadsFor(
        equipment: EquipmentOption,
        target: Float,
    ): List<Float> {
        val base =
            when (equipment) {
                EquipmentOption.DUMBBELLS ->
                    listOf(
                        10f,
                        12.5f,
                        15f,
                        17.5f,
                        20f,
                        22.5f,
                        25f,
                        27.5f,
                        30f,
                        32.5f,
                        35f,
                        40f,
                        45f,
                        50f,
                        55f,
                        60f,
                        65f,
                        70f,
                        75f,
                        80f,
                        85f,
                        90f,
                        95f,
                        100f,
                        105f,
                    )
                EquipmentOption.BARBELLS -> (20..200 step 5).map { it.toFloat() }
                EquipmentOption.FULL_GYM -> (20..240 step 5).map { it.toFloat() }
                EquipmentOption.BODYWEIGHT -> emptyList()
            }
        return if (base.any { abs(it - target) < 0.1f }) {
            base
        } else {
            base + target
        }
    }

    private fun WarmupSet.toUi(emphasizeReps: Boolean): WarmupSetUi {
        val title =
            when {
                weightKg != null -> "${weightKg.formatWeight()} kg x $reps"
                leverageLevel != null -> "Level $leverageLevel x $reps"
                else -> "$reps reps"
            }
        val suffix = if (emphasizeReps) "$description — focus on reps" else description
        return WarmupSetUi(
            title = title,
            subtitle = suffix,
        )
    }

    private fun Float.formatWeight(): String =
        if (this % 1f == 0f) {
            toInt().toString()
        } else {
            String.format(Locale.US, "%.1f", this)
        }

    private fun buildPlannerDays(profile: UserProfile): List<PlannerDayUi> =
        PLANNER_DAY_LABELS.mapIndexed { index, label ->
            PlannerDayUi(
                dayLabel = label,
                status = plannerStatusFor(index),
                gateBadges = plannerBadgesFor(index, profile.caution),
            )
        }

    private fun plannerStatusFor(index: Int): PlannerDayStatus =
        when (index) {
            0,
            1,
            -> PlannerDayStatus.Completed
            5 -> PlannerDayStatus.Missed
            else -> PlannerDayStatus.Upcoming
        }

    private fun plannerBadgesFor(
        index: Int,
        caution: Boolean,
    ): List<String> =
        when (index) {
            0 -> listOf("G1")
            2 -> listOf("G2", if (caution) "Warmup" else "Gate Warmup")
            3 ->
                if (caution) {
                    listOf("G2")
                } else {
                    listOf("G3")
                }
            else -> emptyList()
        }

    private fun buildTodayState(
        profile: UserProfile,
        dailyLogEntry: DailyLogEntry? = null,
        foundationProgress: FoundationProgress? = null,
    ): TodayUiState {
        val todayEpochDay = LocalDate.now(clock).toEpochDay()
        ensureTodayMicrodoseRecommendation(todayEpochDay)
        val readinessEntity = microdoseReadinessDao.getByDate(todayEpochDay)
        val recommendationEntity = microdoseRecommendationDao.getByDate(todayEpochDay)
        val rollingDone = rollingDoneCounts(todayEpochDay)
        val rollingTargets = targetCountsFor(lastMicrodoseTrainingAge)
        val log = dailyLogEntry ?: loadCurrentDayLog()
        val streak = calculateWeeklyStreak()
        val logWithStreak = log.copy(weeklyStreak = streak)
        val readiness = computeReadiness(log, profile)
        val sessionPreview = buildSessionPreview(profile)
        val snacks = _uiState.value.today?.snackDueCount ?: loadSnackCount()
        val focusCard = calculateHeroFocus(log, profile)
        val signals = prioritizeReadinessSignals(log)
        val weekSummary = calculateWeekSummary()
        val foundationState =
            buildFoundationState(
                progress = foundationProgress,
                mode = foundationModeForToday(focusCard.type),
            )
        val timelineItems = loadSnackTimelineItems()
        val snacksExpanded = _uiState.value.today?.snacksCardExpanded ?: false
        return TodayUiState(
            readiness = readiness,
            sessionPreview = sessionPreview,
            snackDueCount = snacks,
            dailyLog = logWithStreak,
            focusCard = focusCard,
            readinessSignals = signals,
            weekSummary = weekSummary,
            foundationState = foundationState,
            snackTimelineItems = timelineItems,
            snacksCardExpanded = snacksExpanded,
            microdoseReadiness = microdoseReadinessUi(readinessEntity),
            microdoseRecommendation =
                recommendationEntity?.let { recommendation ->
                    MicrodoseRecommendationUiState(
                        sessionTypeLabel = recommendation.sessionType.toMicrodoseSessionTypeLabel(),
                        durationMinutes =
                            estimateDurationForRecommendation(
                                recommendation.sessionType,
                                profile,
                            ),
                        reasonText = recommendation.reasonText,
                    )
                },
            rollingTargets =
                RollingTargetsUiState(
                    strengthDone = rollingDone.strengthDone,
                    strengthTarget = rollingTargets.strengthTarget,
                    zone2Done = rollingDone.zone2Done,
                    zone2Target = rollingTargets.zone2Target,
                    mobilityDone = rollingDone.mobilityDone,
                    mobilityTarget = rollingTargets.mobilityTarget,
                    zone5Done = rollingDone.zone5Done,
                    zone5Target = rollingTargets.zone5Target,
                ),
        )
    }

    private fun microdoseReadinessUi(entity: MicrodoseReadinessCheckEntity?): MicrodoseReadinessUiState {
        if (entity == null) {
            return MicrodoseReadinessUiState(
                painLevel = PainLevel.NONE,
                painRegion = null,
                energy = EnergyLevel.OK,
                submittedForToday = false,
            )
        }
        val painLevel = parsePainLevel(entity.painLevel)
        return MicrodoseReadinessUiState(
            painLevel = painLevel,
            painRegion = parsePainRegion(entity.painRegion),
            energy = parseEnergyLevel(entity.energy),
            submittedForToday = true,
        )
    }

    private fun ensureTodayMicrodoseRecommendation(
        dateEpochDay: Long,
        forceRecompute: Boolean = false,
    ) {
        val readinessEntity = microdoseReadinessDao.getByDate(dateEpochDay) ?: return
        val existingRecommendation = microdoseRecommendationDao.getByDate(dateEpochDay)
        if (
            !forceRecompute &&
            existingRecommendation != null &&
            existingRecommendation.configVersion == microdoseRulesConfig.appVersion
        ) {
            return
        }
        val decisionInput = buildMicrodoseDecisionInput(dateEpochDay, readinessEntity)
        val decision = microdoseEngine.decide(decisionInput)
        microdoseRecommendationDao.upsert(
            MicrodoseDailyRecommendationEntity(
                dateEpochDay = dateEpochDay,
                readinessState = decision.readinessState.name,
                sessionType = decision.sessionType.name,
                reasonKey = decision.reasonKey,
                reasonText = decision.reasonText,
                configVersion = decision.configVersion,
                computedAtEpochMillis = nowMillis(),
                userOverrideSessionType = existingRecommendation?.userOverrideSessionType,
            ),
        )
    }

    private fun buildMicrodoseDecisionInput(
        dateEpochDay: Long,
        readinessEntity: MicrodoseReadinessCheckEntity,
    ): MicrodoseDecisionInput {
        val sessionsInRollingWindow = sessionDao.findSince(rollingWindowStartEpochDay(dateEpochDay))
        val rollingDone = rollingDoneCounts(sessionsInRollingWindow)
        val zone5DoneRolling7d = zone5DoneRolling7d(dateEpochDay)
        val targets = targetCountsFor(lastMicrodoseTrainingAge)
        return MicrodoseDecisionInput(
            dateEpochDay = dateEpochDay,
            readinessCheck =
                MicrodoseReadinessCheck(
                    painLevel = parsePainLevel(readinessEntity.painLevel),
                    painRegion = parsePainRegion(readinessEntity.painRegion) ?: PainRegion.NONE,
                    energy = parseEnergyLevel(readinessEntity.energy),
                ),
            rollingDone = rollingDone,
            zone5DoneRolling7d = zone5DoneRolling7d,
            targets = targets,
            lastStrengthEpochDay = sessionDao.latestSessionDateEpochDayByType(SessionType.STRENGTH),
            lastZone5EpochDay = sessionDao.latestSessionDateEpochDayByType(SessionType.ZONE5),
            zone2SessionsCompletedTotal = sessionDao.countByType(SessionType.CARDIO),
            symptomFlagsAny = lastSymptomFlagsAny,
            zone5PausedUntilEpochDay = lastZone5PausedUntilEpochDay,
            sameDayHasStrengthLogged =
                sessionsInRollingWindow.any { session ->
                    session.type == SessionType.STRENGTH && session.date.toEpochDay() == dateEpochDay
                },
            sameDayHasPlyometricsPrimerLogged =
                sessionsInRollingWindow.any { session ->
                    session.type == SessionType.OTHER && session.date.toEpochDay() == dateEpochDay
                },
        )
    }

    private fun rollingDoneCounts(dateEpochDay: Long): RollingDoneCounts {
        val sessions = sessionDao.findSince(rollingWindowStartEpochDay(dateEpochDay))
        return rollingDoneCounts(sessions)
    }

    private fun rollingDoneCounts(sessions: List<Session>): RollingDoneCounts {
        return RollingDoneCounts(
            strengthDone = sessions.count { it.type == SessionType.STRENGTH },
            zone2Done = sessions.count { it.type == SessionType.CARDIO },
            mobilityDone = sessions.count { it.type == SessionType.MOBILITY },
            zone5Done = sessions.count { it.type == SessionType.ZONE5 },
        )
    }

    private fun zone5DoneRolling7d(dateEpochDay: Long): Int {
        val sessions = sessionDao.findSince(dateEpochDay - 6L)
        return sessions.count { it.type == SessionType.ZONE5 }
    }

    private fun rollingWindowStartEpochDay(dateEpochDay: Long): Long {
        val rollingWindowDays = microdoseRulesConfig.weeklyTargets.rollingWindowDays.coerceAtLeast(1)
        return dateEpochDay - (rollingWindowDays - 1).toLong()
    }

    private fun targetCountsFor(trainingAge: MicrodoseTrainingAge): RollingTargetCounts {
        val baseTargets =
            microdoseRulesConfig.weeklyTargets.byTrainingAge[trainingAge]
                ?: microdoseRulesConfig.weeklyTargets.byTrainingAge[MicrodoseTrainingAge.INTERMEDIATE]
        val zone5Default =
            microdoseRulesConfig.weeklyTargets.zone5Defaults[trainingAge]
                ?: microdoseRulesConfig.weeklyTargets.zone5Defaults[MicrodoseTrainingAge.INTERMEDIATE]
                ?: 0
        val minStrengthFloor = microdoseRulesConfig.weeklyTargets.minStrengthFloor
        return RollingTargetCounts(
            strengthTarget = maxOf(baseTargets?.strength ?: 3, minStrengthFloor),
            zone2Target = baseTargets?.zone2 ?: 2,
            mobilityTarget = baseTargets?.mobility ?: 1,
            zone5Target = zone5Default.coerceAtMost(microdoseRulesConfig.weeklyTargets.zone5MaxPerWeek),
        )
    }

    private fun buildZone5SessionState(): Zone5SessionUiState {
        val template = microdoseEngine.zone5TemplateFor(lastMicrodoseTrainingAge)
        val modalities =
            microdoseRulesConfig.patterns.zone5.defaultModalityPriority
                .ifEmpty { listOf("bike") }
        val totalDurationSeconds = template.reps * (template.hardSeconds + template.easySeconds)
        return Zone5SessionUiState(
            templateId = template.id,
            hardSeconds = template.hardSeconds,
            easySeconds = template.easySeconds,
            reps = template.reps,
            totalDurationMinutes = ((totalDurationSeconds + 59) / 60).coerceAtLeast(1),
            modalityOptions = modalities,
            selectedModality = modalities.first(),
            effortBucket = null,
            painLevel = PainLevel.NONE,
            painRegion = null,
        )
    }

    private fun buildZone2SessionState(): Zone2SessionUiState {
        val target = midpoint(microdoseRulesConfig.patterns.zone2DurationRangeMinutes)
        return Zone2SessionUiState(
            targetDurationMinutes = target.coerceAtLeast(1),
            cue = "Conversational pace",
            optionalMinutesLogged = null,
        )
    }

    private fun buildMobilitySessionState(): MobilitySessionUiState {
        val target = midpoint(microdoseRulesConfig.patterns.mobilityDurationRangeMinutes)
        return MobilitySessionUiState(
            targetDurationMinutes = target.coerceAtLeast(1),
            recipe = "10-20 min easy walk + mobility blocks",
            optionalMinutesLogged = null,
        )
    }

    private fun estimateDurationForRecommendation(
        sessionType: String,
        profile: UserProfile,
    ): Int {
        val recommendationType = parseSessionType(sessionType)
        return when (recommendationType) {
            MicrodoseSessionType.ZONE5 -> buildZone5SessionState().totalDurationMinutes
            MicrodoseSessionType.ZONE2,
            MicrodoseSessionType.ZONE2_OR_MOBILITY,
            ->
                midpoint(
                    microdoseRulesConfig.patterns.zone2DurationRangeMinutes,
                )
            MicrodoseSessionType.MOBILITY_RECOVERY,
            MicrodoseSessionType.REST,
            ->
                midpoint(
                    microdoseRulesConfig.patterns.mobilityDurationRangeMinutes,
                )
            MicrodoseSessionType.STRENGTH_PLANNED,
            MicrodoseSessionType.STRENGTH_MODIFIED,
            -> profile.sessionMinutes
        }
    }

    private fun String.toMicrodoseSessionTypeLabel(): String =
        when (parseSessionType(this)) {
            MicrodoseSessionType.STRENGTH_PLANNED -> "Strength planned"
            MicrodoseSessionType.STRENGTH_MODIFIED -> "Strength modified"
            MicrodoseSessionType.ZONE2 -> "Zone 2"
            MicrodoseSessionType.ZONE2_OR_MOBILITY -> "Zone 2 or mobility"
            MicrodoseSessionType.MOBILITY_RECOVERY -> "Mobility"
            MicrodoseSessionType.REST -> "Rest"
            MicrodoseSessionType.ZONE5 -> "Zone 5"
        }

    private fun sessionTypeLabel(type: SessionType): String =
        when (type) {
            SessionType.STRENGTH -> "Strength"
            SessionType.CARDIO -> "Zone 2"
            SessionType.ZONE5 -> "Zone 5"
            SessionType.MOBILITY -> "Mobility"
            SessionType.OTHER -> "Other"
        }

    private fun parseSessionType(raw: String): MicrodoseSessionType =
        runCatching { MicrodoseSessionType.valueOf(raw) }.getOrDefault(MicrodoseSessionType.MOBILITY_RECOVERY)

    private fun parsePainLevel(raw: String): PainLevel =
        runCatching { PainLevel.valueOf(raw) }.getOrDefault(PainLevel.NONE)

    private fun parsePainRegion(raw: String?): PainRegion? {
        if (raw.isNullOrBlank()) return null
        val region = runCatching { PainRegion.valueOf(raw) }.getOrNull()
        return if (region == PainRegion.NONE) null else region
    }

    private fun parseEnergyLevel(raw: String): EnergyLevel =
        runCatching { EnergyLevel.valueOf(raw) }.getOrDefault(EnergyLevel.OK)

    private fun midpoint(range: IntRange): Int = (range.first + range.last) / 2

    /**
     * Builds the Foundation UI state from progress data.
     * Requirements: 1.1, 4.1
     */
    private fun buildFoundationState(progress: FoundationProgress?): FoundationUiState? {
        return buildFoundationState(progress = progress, mode = FoundationPlanMode.DAILY_PRIMER)
    }

    private fun buildFoundationState(
        progress: FoundationProgress?,
        mode: FoundationPlanMode,
    ): FoundationUiState? {
        val foundationProgress = progress ?: return null
        val epochDay = LocalDate.now(clock).toEpochDay()
        val drills =
            FoundationDrillSelector.selectDrillsForDay(
                levelByCategory = foundationProgress.levelByCategory,
                mode = mode,
            )
        val tagline = Copy.Foundation.taglineForDay(epochDay)
        val isCompleted = foundationProgress.lastCompletedDate == epochDay
        return FoundationUiState(
            drills = drills,
            progress = foundationProgress,
            tagline = tagline,
            isCompleted = isCompleted,
            expandedDrillId = expandedFoundationDrillId,
        )
    }

    private fun foundationModeForToday(focusType: FocusType): FoundationPlanMode =
        when (focusType) {
            FocusType.RECOVERY_FOCUS -> FoundationPlanMode.RECOVERY_SUPPORT
            else -> FoundationPlanMode.DAILY_PRIMER
        }

    private fun foundationModeForExercises(exercises: List<String>): FoundationPlanMode {
        val normalizedExercises = exercises.map { it.lowercase(Locale.US) }
        val hasLowerBodyWork =
            normalizedExercises.any { exercise ->
                listOf("squat", "deadlift", "hinge", "lunge", "step", "leg").any { keyword ->
                    exercise.contains(keyword)
                }
            }
        val hasUpperBodyWork =
            normalizedExercises.any { exercise ->
                listOf("press", "row", "pull", "bench", "pulldown", "shoulder").any { keyword ->
                    exercise.contains(keyword)
                }
            }
        return when {
            hasUpperBodyWork && !hasLowerBodyWork -> FoundationPlanMode.UPPER_BODY_PRIMER
            hasLowerBodyWork -> FoundationPlanMode.LOWER_BODY_PRIMER
            else -> FoundationPlanMode.DAILY_PRIMER
        }
    }

    private fun buildProfileUi(
        settings: UserSettings,
        integration: HealthIntegrationState,
        snack: com.sevengates.data.MovementSnackConfig?,
    ): ProfileUiState {
        val options =
            restPresetBlueprints
                .map { blueprint ->
                    RestPresetOption(
                        id = blueprint.id,
                        label = blueprint.label,
                        description = formatRestPresetDescription(blueprint.preset),
                        preset = blueprint.preset,
                    )
                }
                .toMutableList()
        val match = options.firstOrNull { it.preset == settings.restPreset }
        if (match == null) {
            options +=
                RestPresetOption(
                    id = "custom",
                    label = "Custom",
                    description = formatRestPresetDescription(settings.restPreset),
                    preset = settings.restPreset,
                )
        }
        val selectedOption =
            match ?: options.firstOrNull { it.preset == settings.restPreset } ?: options.first()

        val snackConfig =
            snack
                ?: com.sevengates.data.MovementSnackConfig(
                    enabled = true,
                    activeDaysBitmask = 0b1111111,
                    startHour = 9,
                    endHour = 18,
                )
        val selectedEquipment = _uiState.value.profile?.equipment ?: EquipmentOption.BODYWEIGHT
        return ProfileUiState(
            settings =
                SettingsUiState(
                    unitSystem = settings.unitSystem,
                    theme = settings.theme,
                    textScale = settings.textScale,
                    unitOptions = UnitSystem.values().toList(),
                    themeOptions = ThemePreference.values().toList(),
                    textScaleOptions = TextScalePreference.values().toList(),
                    reduceMotion = settings.reduceMotion,
                    highContrast = settings.highContrast,
                    hapticsEnabled = settings.hapticsEnabled,
                    restPresetOptions = options,
                    selectedRestPresetId = selectedOption.id,
                    autoStartRest = settings.autoStartRest,
                    healthIntegration = buildHealthIntegrationUi(integration),
                    movementSnackConfig = snackConfig,
                    selectedEquipment = selectedEquipment,
                    equipmentOptions = EquipmentOption.entries.toList(),
                    constraintRegions = lastConstraintRegions,
                    advancedLoggingEnabled = lastAdvancedLoggingEnabled,
                    advancedModeEnabled = lastAdvancedModeEnabled,
                ),
        )
    }

    private suspend fun loadMovementSnackConfig(): com.sevengates.data.MovementSnackConfig =
        lastSnackConfig ?: preferencesRepository.movementSnackConfigFlow.first()

    fun onMovementSnacksToggled(enabled: Boolean) {
        viewModelScope.launch(ioDispatcher) {
            val current = loadMovementSnackConfig()
            preferencesRepository.updateMovementSnackConfig(current.copy(enabled = enabled))
            eventLogger.logSettingsChanged("movement_snacks_enabled", mapOf("enabled" to enabled))
        }
    }

    fun onMovementSnacksDaysMaskSelected(mask: Int) {
        viewModelScope.launch(ioDispatcher) {
            val current = loadMovementSnackConfig()
            preferencesRepository.updateMovementSnackConfig(current.copy(activeDaysBitmask = mask))
            eventLogger.logSettingsChanged("movement_snacks_days", mapOf("mask" to mask))
        }
    }

    fun onMovementSnacksWindowSelected(
        startHour: Int,
        endHour: Int,
    ) {
        viewModelScope.launch(ioDispatcher) {
            val current = loadMovementSnackConfig()
            preferencesRepository.updateMovementSnackConfig(current.copy(startHour = startHour, endHour = endHour))
            eventLogger.logSettingsChanged(
                key = "movement_snacks_window",
                properties = mapOf("start" to startHour, "end" to endHour),
            )
        }
    }

    private fun buildHealthIntegrationUi(state: HealthIntegrationState): HealthIntegrationUi {
        val syncUi = buildSyncStatusUi(state.syncStatus)
        val manualSyncEnabled = state.connected && state.syncStatus.state != HealthSyncState.Pending
        val providerLabel =
            when (state.provider) {
                com.sevengates.health.HealthDataProvider.HealthConnect -> "Health Connect"
                com.sevengates.health.HealthDataProvider.HealthKit -> "HealthKit"
            }
        return HealthIntegrationUi(
            providerLabel = providerLabel,
            connected = state.connected,
            sleepGranted = state.scopes.sleep,
            restingHeartRateGranted = state.scopes.restingHeartRate,
            syncStatus = syncUi,
            manualSyncEnabled = manualSyncEnabled,
        )
    }

    private fun buildSyncStatusUi(status: com.sevengates.health.HealthSyncStatus): HealthSyncStatusUi {
        val label:
            String
        val detail: String?
        val isError = status.state == HealthSyncState.Error
        val isSyncing = status.state == HealthSyncState.Pending
        when (status.state) {
            HealthSyncState.Never -> {
                label = "Not synced"
                detail = "Connect to import steps and sleep."
            }
            HealthSyncState.Pending -> {
                label = "Syncing…"
                detail = "Fetching latest health data."
            }
            HealthSyncState.Success -> {
                label = "Up to date"
                detail = status.lastSyncEpochMillis?.let { "Last sync ${formatSyncTimestamp(it)}" }
            }
            HealthSyncState.Error -> {
                label = "Sync failed"
                detail = status.errorMessage ?: "Check permissions and retry."
            }
        }
        return HealthSyncStatusUi(label = label, detail = detail, isError = isError, isSyncing = isSyncing)
    }

    private fun formatSyncTimestamp(epochMillis: Long): String {
        val instant = Instant.ofEpochMilli(epochMillis)
        return syncStatusFormatter.format(instant)
    }

    private fun formatRestPresetDescription(preset: RestPreset): String {
        val mainLabel = formatDuration(preset.mainSeconds)
        val accessoryLabel = formatDuration(preset.accessorySeconds)
        return "Main $mainLabel / Accessory $accessoryLabel"
    }

    private fun formatDuration(seconds: Int): String {
        val minutes = seconds / 60
        val remainder = seconds % 60
        return when {
            remainder == 0 -> "$minutes min"
            minutes == 0 -> "${remainder}s"
            else -> "${minutes}m ${remainder}s"
        }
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

    private fun calculateHeroFocus(
        log: DailyLogEntry,
        profile: UserProfile,
    ): DailyFocusCard {
        val hasRecentLogs = log.proteinMet || log.creatineTaken
        val gateTestDue = false
        val today = LocalDate.now(clock)
        val isWeekend = today.dayOfWeek.value in 6..7

        return when {
            profile.caution || log.sleepHours < 6f ->
                DailyFocusCard(
                    type = FocusType.RECOVERY_FOCUS,
                    headline = "Your body needs recovery today",
                    description = "We've adjusted to gentle alternatives",
                    icon = "🛡️",
                    primaryCtaLabel = "View Plan",
                    primaryCtaAction = CtaAction.ViewSession,
                )

            gateTestDue ->
                DailyFocusCard(
                    type = FocusType.MILESTONE_READY,
                    headline = "Time to test your progress",
                    description = "Complete your gate test to unlock new training",
                    icon = "🎯",
                    primaryCtaLabel = "Take Test",
                    primaryCtaAction = CtaAction.StartTest,
                )

            !hasRecentLogs ->
                DailyFocusCard(
                    type = FocusType.HABIT_REMINDER,
                    headline = "Log your sleep and nutrition",
                    description = "Keep your plan accurate with daily habits",
                    icon = "✅",
                    primaryCtaLabel = "Quick Log",
                    primaryCtaAction = CtaAction.ScrollToLog,
                )

            isWeekend ->
                DailyFocusCard(
                    type = FocusType.WEEKLY_WIN,
                    headline = "Keep the momentum going",
                    description = "Another training day closer to your goals",
                    icon = "🎉",
                    primaryCtaLabel = "View Week",
                    primaryCtaAction = CtaAction.ViewWeek,
                )

            else ->
                DailyFocusCard(
                    type = FocusType.GREEN_DAY,
                    headline = "You're primed for training",
                    description = "Let's build on last week's gains",
                    icon = "💪",
                    primaryCtaLabel = "Start Session",
                    primaryCtaAction = CtaAction.StartSession,
                )
        }
    }

    private fun prioritizeReadinessSignals(log: DailyLogEntry): List<ReadinessSignal> {
        val signals = mutableListOf<ReadinessSignal>()

        signals.add(
            ReadinessSignal(
                id = "sleep",
                label = "Sleep",
                value = "${String.format(Locale.US, "%.1f", log.sleepHours)}h (target 7-9h)",
                status =
                    when {
                        log.sleepHours >= 7f -> SignalStatus.GREEN
                        log.sleepHours >= 6f -> SignalStatus.YELLOW
                        else -> SignalStatus.RED
                    },
                monogram = "Z",
                explanation = "Sleep impacts recovery and readiness",
            ),
        )

        signals.add(
            ReadinessSignal(
                id = "protein",
                label = "Protein",
                value = if (log.proteinMet) "Target met" else "Not logged",
                status = if (log.proteinMet) SignalStatus.GREEN else SignalStatus.YELLOW,
                monogram = "P",
                explanation = "Protein supports muscle recovery and growth",
            ),
        )

        signals.add(
            ReadinessSignal(
                id = "creatine",
                label = "Creatine",
                value = if (log.creatineTaken) "Taken" else "Not logged",
                status = if (log.creatineTaken) SignalStatus.GREEN else SignalStatus.YELLOW,
                monogram = "C",
                explanation = "Creatine enhances power and strength",
            ),
        )

        return signals
            .sortedWith(
                compareByDescending<ReadinessSignal> { it.status.ordinal }
                    .thenBy { it.id },
            )
            .take(4)
    }

    private fun calculateWeeklyStreak(): Int {
        val today = LocalDate.now(clock)
        val logs = dayLogDao.getLastNDays(14)
        if (logs.isEmpty()) return 0

        var streak = 0
        var currentDay = today

        while (streak < 7) {
            val expectedEpochDay = currentDay.toEpochDay()
            val hasLog = logs.any { it.dateEpochDay == expectedEpochDay }

            if (hasLog) {
                streak++
                currentDay = currentDay.minusDays(1)
            } else {
                break
            }
        }

        return streak
    }

    private fun calculateWeekSummary(): WeekSummary {
        val today = LocalDate.now(clock)
        val monday = today.with(java.time.DayOfWeek.MONDAY)
        val sunday = monday.plusDays(6)

        val logs = dayLogDao.getLastNDays(14)

        val days =
            (0..6).map { offset ->
                val date = monday.plusDays(offset.toLong())
                val hasTrained = logs.any { it.dateEpochDay == date.toEpochDay() }
                DaySummary(
                    dayOfWeek = date.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() },
                    dayOfMonth = date.dayOfMonth,
                    hasTrained = hasTrained,
                    isToday = date == today,
                )
            }

        val trainingDaysCount = days.count { it.hasTrained }

        val weekLabel = "${monday.monthValue}/${monday.dayOfMonth} - ${sunday.monthValue}/${sunday.dayOfMonth}"

        return WeekSummary(
            days = days,
            trainingDaysCount = trainingDaysCount,
            weekLabel = weekLabel,
        )
    }

    private fun buildSessionPreview(profile: UserProfile): SessionPlanPreview {
        val plannedBlocks = planner.plan(strengthTemplate.map { it.block }, profile.sessionMinutes)
        val exerciseCount = plannedBlocks.size
        val durationBullet = "${profile.sessionMinutes} min"
        val equipmentBullet = buildEquipmentBullet(profile)
        val baseLines = mutableListOf<String>()
        baseLines.add("$exerciseCount exercises")
        baseLines.add(durationBullet)
        baseLines.add(equipmentBullet)
        val lines =
            if (profile.caution) {
                listOf(Copy.Cards.Safety.lowImpactSwap) + baseLines
            } else {
                baseLines.toList()
            }
        val gateName = if (profile.caution) "Low-impact strength" else "Strength"
        val headline = "$gateName - ${profile.sessionMinutes} min"
        val primaryActionLabel = "Start $gateName"
        val swapFilters = swapFiltersFor(profile)
        return SessionPlanPreview(
            headline = headline,
            bulletPoints = lines,
            primaryActionLabel = primaryActionLabel,
            swapFilters = swapFilters,
        )
    }

    private fun buildEquipmentBullet(profile: UserProfile): String {
        val tags = activeEquipmentTags(profile)
        if (tags.isEmpty() || tags.all { it == EquipmentTag.BODYWEIGHT }) {
            return "No equipment needed"
        }
        val equipmentNames =
            tags
                .filter { it != EquipmentTag.BODYWEIGHT }
                .map { it.displayName }
                .sorted()
        return equipmentNames.joinToString(", ")
    }

    private fun swapFiltersFor(profile: UserProfile): List<SwapFilterUi> {
        val tags = activeEquipmentTags(profile)
        return swapFilterCalculator
            .summaries(tags)
            .map { summary ->
                SwapFilterUi(
                    id = summary.id,
                    label = summary.label,
                    count = summary.availableCount,
                )
            }
    }

    private fun activeEquipmentTags(profile: UserProfile): Set<EquipmentTag> {
        val fromProfile = activeEquipmentProfile(profile.equipment)?.items
        if (fromProfile != null && fromProfile.isNotEmpty()) return fromProfile
        return defaultTagsFor(profile.equipment)
    }

    private fun activeEquipmentProfile(option: EquipmentOption): EquipmentProfile? {
        val location = preferredLocationFor(option)
        val profiles = equipmentProfiles.value
        if (profiles.isEmpty()) return null
        return profiles.firstOrNull { profile ->
            location != null && profile.location.equals(location, ignoreCase = true)
        } ?: profiles.firstOrNull()
    }

    private fun preferredLocationFor(option: EquipmentOption): String? =
        when (option) {
            EquipmentOption.BODYWEIGHT,
            EquipmentOption.DUMBBELLS,
            -> "Home"
            EquipmentOption.BARBELLS,
            -> "Gym B"
            EquipmentOption.FULL_GYM -> "Gym A"
        }

    private fun defaultTagsFor(option: EquipmentOption): Set<EquipmentTag> {
        val templateId =
            when (option) {
                EquipmentOption.BODYWEIGHT -> "bodyweight"
                EquipmentOption.DUMBBELLS -> "dumbbells_only"
                EquipmentOption.BARBELLS -> "limited_gym"
                EquipmentOption.FULL_GYM -> "full_gym"
            }
        val template = equipmentRepository.templates().firstOrNull { it.id == templateId }
        if (template != null) return template.items
        return when (option) {
            EquipmentOption.BODYWEIGHT -> setOf(EquipmentTag.BODYWEIGHT)
            EquipmentOption.DUMBBELLS ->
                setOf(
                    EquipmentTag.DUMBBELLS,
                    EquipmentTag.BODYWEIGHT,
                )
            EquipmentOption.BARBELLS ->
                setOf(
                    EquipmentTag.BARBELL,
                    EquipmentTag.POWER_RACK,
                    EquipmentTag.ADJUSTABLE_BENCH,
                )
            EquipmentOption.FULL_GYM ->
                setOf(
                    EquipmentTag.BARBELL,
                    EquipmentTag.POWER_RACK,
                    EquipmentTag.ADJUSTABLE_BENCH,
                    EquipmentTag.DUMBBELLS,
                    EquipmentTag.BANDS,
                    EquipmentTag.BODYWEIGHT,
                    EquipmentTag.CABLE_MACHINE,
                )
        }
    }

    private fun buildLearnState(entries: List<LessonWithProgress>): LearnUiState {
        val tracks = lessonRepository.tracks()
        val grouped = entries.groupBy { it.lesson.track }
        val trackStates =
            tracks.map { track ->
                val lessonsForTrack = grouped[track].orEmpty()
                val lessonUi =
                    lessonsForTrack.map { lesson ->
                        LessonUi(
                            id = lesson.lesson.id,
                            title = lesson.lesson.title,
                            description = lesson.lesson.description,
                            durationLabel = "${lesson.lesson.durationMinutes} min",
                            isRequired = lesson.lesson.isRequired,
                            requiredGateLabel = lesson.lesson.requiredGate?.let { "Gate $it" },
                            completed = lesson.completed,
                        )
                    }
                val total = lessonsForTrack.size
                val completedCount = lessonsForTrack.count { it.completed }
                val fraction =
                    if (total == 0) {
                        0f
                    } else {
                        completedCount.toFloat() / total.toFloat()
                    }
                LessonTrackUi(
                    title = trackTitle(track),
                    progressFraction = fraction,
                    lessons = lessonUi,
                )
            }
        return LearnUiState(tracks = trackStates)
    }

    private fun trackTitle(track: LessonTrack): String =
        when (track) {
            LessonTrack.Foundation -> "Foundation"
            LessonTrack.Recovery -> "Recovery"
            LessonTrack.Programming -> "Programming"
        }

    private fun buildProgressState(data: ProgressDashboardData): ProgressUiState {
        val workoutsMetric =
            ProgressMetricUi(
                label = "Workouts/week",
                value = formatDecimal(data.workoutsPerWeek),
                targetLabel = ">= ${data.workoutsTarget.toInt()} / wk",
                onTrack = data.workoutsTargetMet,
            )
        val totalSetsRange = data.totalSetsTargetRange
        val totalSetsLabel = "${totalSetsRange.start.toInt()}-${totalSetsRange.endInclusive.toInt()}"
        val totalSetsMetric =
            ProgressMetricUi(
                label = "Sets/week",
                value = formatDecimal(data.totalSetsPerWeek),
                targetLabel = totalSetsLabel,
                onTrack = data.totalSetsTargetMet,
            )
        val meanRirRange = data.meanRirTargetRange
        val meanRirLabel = "${formatDecimal(meanRirRange.start)}-${formatDecimal(meanRirRange.endInclusive)}"
        val meanRirMetric =
            ProgressMetricUi(
                label = "Mean RIR",
                value = data.meanRir?.let { formatDecimal(it) } ?: "—",
                targetLabel = meanRirLabel,
                onTrack = data.meanRirTargetMet,
            )
        val bucketOrder = listOf("0", "1", "2", "3+")
        val buckets =
            bucketOrder.map { label ->
                RirBucketUi(
                    label = label,
                    count = data.rirBuckets[label] ?: 0,
                )
            }
        val estimates =
            data.oneRmEstimates.map { estimate ->
                OneRmEstimateUi(
                    exercise = estimate.exercise,
                    estimateLabel = "${formatDecimal(estimate.estimateKg)} kg",
                )
            }
        return ProgressUiState(
            workouts = workoutsMetric,
            totalSets = totalSetsMetric,
            meanRir = meanRirMetric,
            rirBuckets = buckets,
            oneRmEstimates = estimates,
        )
    }

    private fun formatDecimal(value: Float): String = String.format(Locale.US, "%.1f", value)

    private fun loadProgressState() {
        viewModelScope.launch(ioDispatcher) {
            val dashboard = progressRepository.loadDashboard()
            eventLogger.logProgressViewed(dashboard.kpiSummary)
            val ui = buildProgressState(dashboard)
            withContext(Dispatchers.Main) {
                _uiState.value = _uiState.value.copy(progress = ui)
            }
        }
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

    private suspend fun pauseMovementSnacks(pauseUntilEpochMillis: Long): List<SnackScheduleInfo> {
        preferencesRepository.updateMovementSnackPauseUntil(pauseUntilEpochMillis)
        val scheduledBeforePause = movementSnackDao.getActiveScheduledBefore(pauseUntilEpochMillis)
        if (scheduledBeforePause.isEmpty()) return emptyList()

        val config = preferencesRepository.movementSnackConfigFlow.first()
        val nextInstant =
            computeNextSnackTime(
                now = Instant.ofEpochMilli(pauseUntilEpochMillis),
                config = config,
                pauseUntilEpochMillis = pauseUntilEpochMillis,
            )
        val nextEpochMillis = nextInstant.toEpochMilli()
        val rescheduled =
            scheduledBeforePause.map { snack ->
                movementSnackDao.markSnoozed(snack.id, nextEpochMillis)
                snackWorkController.rescheduleSnack(
                    snackId = snack.id,
                    showAtEpochMillis = nextEpochMillis,
                    followUpDelayMillis = THIRTY_MINUTES_MILLIS,
                )
                SnackScheduleInfo(
                    snackId = snack.id,
                    showAtEpochMillis = nextEpochMillis,
                    followUpDelayMillis = THIRTY_MINUTES_MILLIS,
                )
            }
        return rescheduled
    }

    private fun loadSnackCount(): Int {
        val now = clock.instant().toEpochMilli()
        return movementSnackDao.countDue(now)
    }

    /**
     * Loads movement snacks for the current day and converts them to timeline items.
     * Requirements: 2.4, 2.5
     */
    private fun loadSnackTimelineItems(): List<SnackTimelineItem> {
        val today = LocalDate.now(clock)
        val zoneId = ZoneId.systemDefault()
        val startOfDay = today.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val endOfDay = today.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli()

        val snacks = movementSnackDao.getSnacksForDay(startOfDay, endOfDay)

        return snacks.map { snack ->
            val scheduledTime =
                Instant
                    .ofEpochMilli(snack.scheduledAtEpochMillis)
                    .atZone(zoneId)
                    .toLocalTime()

            val completedTime =
                snack.doneAtEpochMillis?.let {
                    Instant
                        .ofEpochMilli(it)
                        .atZone(zoneId)
                        .toLocalTime()
                }

            val status =
                when {
                    snack.doneAtEpochMillis != null -> SnackStatus.COMPLETED
                    snack.dismissedAtEpochMillis != null -> SnackStatus.DISMISSED
                    snack.missedAtEpochMillis != null -> SnackStatus.MISSED
                    else -> SnackStatus.PENDING
                }

            SnackTimelineItem(
                id = snack.id,
                scheduledTime = scheduledTime,
                completedTime = completedTime,
                status = status,
            )
        }
    }

    private suspend fun seedEquipmentProfilesIfEmpty() {
        val existing = equipmentRepository.observeAll().firstOrNull() ?: emptyList()
        if (existing.isNotEmpty()) return
        equipmentRepository.templates().forEach { template ->
            equipmentRepository.upsert(
                EquipmentProfile(
                    name = template.name,
                    location = defaultLocationFor(template.id),
                    items = template.items,
                    dumbbellMaxKg = template.dumbbellMaxKg,
                    platesKg = template.platesKg,
                ),
            )
        }
    }

    private fun defaultLocationFor(templateId: String): String? =
        when (templateId) {
            "full_gym" -> "Gym A"
            "limited_gym" -> "Gym B"
            "home_gym" -> "Home"
            "dumbbells_only" -> "Home"
            "bands_only" -> "Travel"
            "bodyweight" -> "Travel"
            else -> null
        }

    private data class RestPresetBlueprint(
        val id: String,
        val label: String,
        val preset: RestPreset,
    )

    companion object {
        private const val THIRTY_MINUTES_MILLIS = 30 * 60 * 1000L
        private const val NINETY_MINUTES_MILLIS = 90 * 60 * 1000L
        private const val BEGINNER_PRIMER_STRENGTH_MILESTONE = 4
        private const val FIELD_COMPLETED_REPS = "completedReps"
        private const val FIELD_WEIGHT_KG = "weightKg"
        private const val FIELD_RIR = "rir"
        private const val FIELD_UNILATERAL_SIDE = "unilateralSide"
        private const val FIELD_COMPLETED_SECONDS = "completedSeconds"
        private const val NONE_TOKEN = "none"
        private val PRIMER_BLOCKED_REGIONS =
            setOf(
                PainRegion.KNEE,
                PainRegion.ANKLE_FOOT,
                PainRegion.ACHILLES,
                PainRegion.HIP,
                PainRegion.LOW_BACK,
            )
        private val PLANNER_DAY_LABELS = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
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
