package com.sevengates.ui

import com.sevengates.data.EquipmentInventory
import com.sevengates.data.EquipmentItem
import com.sevengates.data.FoundationPlanMode
import com.sevengates.data.MovementSnackConfig
import com.sevengates.data.PreferencesRepository
import com.sevengates.data.RestPreset
import com.sevengates.data.TextScalePreference
import com.sevengates.data.ThemePreference
import com.sevengates.data.UnitSystem
import com.sevengates.data.UserSettings
import com.sevengates.data.microdose.MicrodoseRulesLoader
import com.sevengates.db.DayLog
import com.sevengates.db.DayLogDao
import com.sevengates.db.EquipmentProfileDao
import com.sevengates.db.EquipmentProfileEntity
import com.sevengates.db.LessonProgressDao
import com.sevengates.db.LessonProgressEntity
import com.sevengates.db.MicrodoseDailyRecommendationEntity
import com.sevengates.db.MicrodoseReadinessCheckEntity
import com.sevengates.db.MicrodoseReadinessDao
import com.sevengates.db.MicrodoseRecommendationDao
import com.sevengates.db.MovementSnack
import com.sevengates.db.MovementSnackDao
import com.sevengates.db.Session
import com.sevengates.db.SessionDao
import com.sevengates.db.SessionType
import com.sevengates.db.StrengthSet
import com.sevengates.db.StrengthSetDao
import com.sevengates.db.Zone5SessionLogDao
import com.sevengates.domain.microdose.EnergyLevel
import com.sevengates.domain.microdose.MicrodoseSessionType
import com.sevengates.domain.microdose.MicrodoseTrainingAge
import com.sevengates.domain.microdose.PainLevel
import com.sevengates.domain.microdose.PainRegion
import com.sevengates.fixtures.FixtureLoader
import com.sevengates.health.HealthDataScopes
import com.sevengates.health.HealthIntegrationState
import com.sevengates.health.HealthSyncState
import com.sevengates.health.HealthSyncStatus
import com.sevengates.metrics.EventLogger
import com.sevengates.metrics.SetLogEvent
import com.sevengates.progress.ProgressKpiSummary
import com.sevengates.progress.ProgressRepository
import com.sevengates.recommendation.TimeBoxedSessionPlanner
import com.sevengates.repository.EquipmentRepository
import com.sevengates.repository.HealthIntegrationRepository
import com.sevengates.repository.LessonRepository
import com.sevengates.repository.SessionRepository
import com.sevengates.repository.StrengthSetInput
import com.sevengates.snacks.MovementSnackWorkController
import com.sevengates.testing.MainDispatcherExtension
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.mockk
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.jvm.JvmField

@OptIn(ExperimentalCoroutinesApi::class)
@Suppress("LargeClass")
class AppViewModelTest {
    @RelaxedMockK
    private lateinit var preferencesRepository: PreferencesRepository

    @RelaxedMockK
    private lateinit var sessionRepository: SessionRepository

    @RelaxedMockK
    private lateinit var snackWorkController: MovementSnackWorkController

    private lateinit var movementSnackDao: FakeMovementSnackDao
    private lateinit var dayLogDao: FakeDayLogDao
    private lateinit var eventLogger: RecordingEventLogger
    private lateinit var healthIntegrationRepository: FakeHealthIntegrationRepository

    @JvmField
    @RegisterExtension
    val dispatcherExtension = MainDispatcherExtension()

    private val dispatcher get() = dispatcherExtension.dispatcher

    private lateinit var profileFlow: MutableStateFlow<UserProfile?>
    private lateinit var settingsFlow: MutableStateFlow<UserSettings>
    private lateinit var snackConfigFlow: MutableStateFlow<MovementSnackConfig>
    private lateinit var snackPauseUntilFlow: MutableStateFlow<Long?>
    private lateinit var equipmentInventoryFlow: MutableStateFlow<EquipmentInventory>
    private lateinit var microdoseTrainingAgeFlow: MutableStateFlow<MicrodoseTrainingAge>
    private lateinit var symptomFlagsAnyFlow: MutableStateFlow<Boolean>
    private lateinit var zone5PausedUntilEpochDayFlow: MutableStateFlow<Long?>
    private lateinit var plyoPausedUntilEpochDayFlow: MutableStateFlow<Long?>
    private lateinit var advancedLoggingEnabledFlow: MutableStateFlow<Boolean>
    private lateinit var advancedModeEnabledFlow: MutableStateFlow<Boolean>
    private lateinit var constraintRegionsFlow: MutableStateFlow<Set<PainRegion>>
    private val microdoseRulesConfig =
        MicrodoseRulesLoader().parse(
            FixtureLoader().loadText("microdose/mvp_rules_v2.json"),
        )
    private val clock = Clock.fixed(Instant.parse("2024-10-01T12:00:00Z"), ZoneOffset.UTC)

    @BeforeEach
    @Suppress("LongMethod")
    fun setUp() {
        MockKAnnotations.init(this, relaxUnitFun = true)

        movementSnackDao = FakeMovementSnackDao()
        dayLogDao = FakeDayLogDao()
        eventLogger = RecordingEventLogger()
        healthIntegrationRepository = FakeHealthIntegrationRepository()

        profileFlow = MutableStateFlow(null)
        settingsFlow =
            MutableStateFlow(
                UserSettings(
                    unitSystem = UnitSystem.Metric,
                    theme = ThemePreference.System,
                    textScale = TextScalePreference.Normal,
                    reduceMotion = false,
                    highContrast = false,
                    hapticsEnabled = true,
                    restPreset = RestPreset(mainSeconds = 120, accessorySeconds = 60),
                    autoStartRest = false,
                ),
            )
        snackConfigFlow =
            MutableStateFlow(
                MovementSnackConfig(
                    enabled = true,
                    activeDaysBitmask = 0b1111111,
                    startHour = 9,
                    endHour = 18,
                ),
            )
        snackPauseUntilFlow = MutableStateFlow(null)
        equipmentInventoryFlow = MutableStateFlow(EquipmentInventory.BODYWEIGHT_ONLY)
        microdoseTrainingAgeFlow = MutableStateFlow(MicrodoseTrainingAge.INTERMEDIATE)
        symptomFlagsAnyFlow = MutableStateFlow(false)
        zone5PausedUntilEpochDayFlow = MutableStateFlow(null)
        plyoPausedUntilEpochDayFlow = MutableStateFlow(null)
        advancedLoggingEnabledFlow = MutableStateFlow(false)
        advancedModeEnabledFlow = MutableStateFlow(false)
        constraintRegionsFlow = MutableStateFlow(emptySet())
        every { preferencesRepository.profileFlow } returns profileFlow
        every { preferencesRepository.settingsFlow } returns settingsFlow
        every { preferencesRepository.movementSnackConfigFlow } returns snackConfigFlow
        every { preferencesRepository.movementSnackPauseUntilFlow } returns snackPauseUntilFlow
        every { preferencesRepository.equipmentInventoryFlow } returns equipmentInventoryFlow
        every { preferencesRepository.microdoseTrainingAgeFlow } returns microdoseTrainingAgeFlow
        every { preferencesRepository.symptomFlagsAnyFlow } returns symptomFlagsAnyFlow
        every { preferencesRepository.zone5PausedUntilEpochDayFlow } returns zone5PausedUntilEpochDayFlow
        every { preferencesRepository.plyoPausedUntilEpochDayFlow } returns plyoPausedUntilEpochDayFlow
        every { preferencesRepository.advancedLoggingEnabledFlow } returns advancedLoggingEnabledFlow
        every { preferencesRepository.advancedModeEnabledFlow } returns advancedModeEnabledFlow
        every { preferencesRepository.constraintRegionsFlow } returns constraintRegionsFlow
        coEvery { preferencesRepository.saveProfile(any()) } coAnswers {
            profileFlow.value = arg(0)
            Unit
        }
        coEvery { preferencesRepository.saveEquipmentInventory(any()) } coAnswers {
            equipmentInventoryFlow.value = arg(0)
            Unit
        }
        coEvery { preferencesRepository.updateUnitSystem(any()) } returns Unit
        coEvery { preferencesRepository.updateTheme(any()) } returns Unit
        coEvery { preferencesRepository.updateTextScale(any()) } returns Unit
        coEvery { preferencesRepository.setReduceMotion(any()) } returns Unit
        coEvery { preferencesRepository.setHighContrast(any()) } returns Unit
        coEvery { preferencesRepository.setHapticsEnabled(any()) } returns Unit
        coEvery { preferencesRepository.updateRestPreset(any()) } returns Unit
        coEvery { preferencesRepository.setAutoStartRest(any()) } returns Unit
        coEvery { preferencesRepository.setZone5PausedUntilEpochDay(any()) } returns Unit
        coEvery { preferencesRepository.setPlyoPausedUntilEpochDay(any()) } returns Unit
        coEvery { preferencesRepository.setAdvancedLoggingEnabled(any()) } returns Unit
        coEvery { preferencesRepository.setAdvancedModeEnabled(any()) } returns Unit
        coEvery { preferencesRepository.setConstraintRegions(any()) } returns Unit
        every { sessionRepository.latestSetForExercise(any()) } returns null
        every { sessionRepository.pendingDraftEntries(any()) } returns emptyList()
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun profileEmissionPopulatesTodayAndTrainState() =
        runTest {
            val todayEpochDay = LocalDate.now(clock).toEpochDay()
            dayLogDao.upsert(
                DayLog(
                    dateEpochDay = todayEpochDay,
                    workload = 12.0,
                    proteinMet = true,
                    creatineTaken = false,
                    sleepHours = 7.5f,
                ),
            )
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = true,
                    equipment = EquipmentOption.BODYWEIGHT,
                )
            val viewModel = buildViewModel()

            drainPendingTasks()

            val uiState = viewModel.uiState.value
            assertEquals(AppRoute.Tab(AppTab.Daily), uiState.route)
            assertNotNull(uiState.today)
            assertNotNull(uiState.train)
            assertNotNull(uiState.profileUi)
            assertTrue(eventLogger.tabViews.contains("daily"))
            assertTrue(eventLogger.activationCount > 0)
            assertTrue(uiState.train!!.safetyFlags.contains("NO_STACK_L4_L5_MAXSPEED"))
            assertEquals("Low-impact strength - 30 min", uiState.today!!.sessionPreview.headline)
        }

    @Test
    fun settingsEmissionUpdatesProfileUi() =
        runTest {
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = true,
                    equipment = EquipmentOption.BODYWEIGHT,
                )
            val viewModel = buildViewModel()
            drainPendingTasks()

            val initial = requireNotNull(viewModel.uiState.value.profileUi)
            assertEquals("standard", initial.settings.selectedRestPresetId)

            settingsFlow.value =
                settingsFlow.value.copy(
                    restPreset = RestPreset(mainSeconds = 180, accessorySeconds = 90),
                    highContrast = true,
                )

            drainPendingTasks()

            val updated = requireNotNull(viewModel.uiState.value.profileUi)
            assertEquals("power", updated.settings.selectedRestPresetId)
            assertTrue(updated.settings.highContrast)
        }

    @Test
    fun healthIntegrationStateUpdatesProfileUi() =
        runTest {
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.BODYWEIGHT,
                )
            val viewModel = buildViewModel()
            drainPendingTasks()

            launch {
                healthIntegrationRepository.emit(
                    HealthIntegrationState(
                        connected = true,
                        scopes = HealthDataScopes(sleep = true, restingHeartRate = true),
                        syncStatus = HealthSyncStatus(state = HealthSyncState.Success, lastSyncEpochMillis = 1_000L),
                    ),
                )
            }

            drainPendingTasks()

            val integration = requireNotNull(viewModel.uiState.value.profileUi).settings.healthIntegration
            assertTrue(integration.connected)
            assertTrue(integration.sleepGranted)
            assertTrue(integration.restingHeartRateGranted)
        }

    @Test
    fun healthIntegrationToggleDelegatesToRepository() =
        runTest {
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.BODYWEIGHT,
                )
            val viewModel = buildViewModel()
            drainPendingTasks()

            viewModel.onHealthIntegrationToggled(true)
            drainPendingTasks()
            assertEquals(1, healthIntegrationRepository.enableCalls.size)

            viewModel.onHealthIntegrationToggled(false)
            drainPendingTasks()
            assertEquals(1, healthIntegrationRepository.disableCount)

            viewModel.onHealthSleepScopeToggled(true)
            drainPendingTasks()
            viewModel.onHealthRestingHeartRateToggled(true)
            drainPendingTasks()
            assertEquals(2, healthIntegrationRepository.optionalScopeCalls.size)
        }

    @Test
    fun manualHealthSyncDelegatesToRepository() =
        runTest {
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.BODYWEIGHT,
                )
            val viewModel = buildViewModel()
            drainPendingTasks()

            viewModel.onHealthSyncRequested()
            drainPendingTasks()

            assertEquals(1, healthIntegrationRepository.requestSyncCount)
        }

    @Test
    fun startSessionBuildsDraftWithRecommendedExercises() =
        runTest {
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = true,
                    equipment = EquipmentOption.BODYWEIGHT,
                )
            val viewModel = buildViewModel()
            drainPendingTasks()

            viewModel.startSession()
            drainPendingTasks()

            val state = viewModel.uiState.value
            val draft = requireNotNull(state.sessionDraft)
            assertEquals(AppRoute.LogSession, state.route)
            assertTrue(draft.sets.isNotEmpty())
            // For bodyweight equipment, exercises should be bodyweight-appropriate
            val exercises = draft.sets.map { it.exercise }.distinct()
            assertTrue(exercises.isNotEmpty())
        }

    @Test
    fun foundationModeForExercisesUsesDailyPrimerForFullBodySessions() =
        runTest {
            val viewModel = buildViewModel()

            val mode =
                viewModel.foundationModeForExercisesForTest(
                    exercises = listOf("Back Squat", "Bench Press", "Barbell Row"),
                )

            assertEquals(FoundationPlanMode.DAILY_PRIMER, mode)
        }

    @Test
    fun startSessionUsesSavedEquipmentInventoryForExerciseSelection() =
        runTest {
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.BODYWEIGHT,
                )
            equipmentInventoryFlow.value =
                EquipmentInventory(
                    selectedItems = setOf(EquipmentItem.DUMBBELLS_ADJUSTABLE),
                )
            val viewModel = buildViewModel()
            drainPendingTasks()

            viewModel.startSession()
            drainPendingTasks()

            val exercises = requireNotNull(viewModel.uiState.value.sessionDraft).sets.map { it.exercise }.distinct()
            assertTrue(exercises.contains("Incline DB Press"))
            assertFalse(exercises.contains("Push-up"))
        }

    @Test
    fun startSessionRoutesToZone5WhenRecommendationIsZone5() =
        runTest {
            val todayEpochDay = LocalDate.now(clock).toEpochDay()
            val readinessDao = mockk<MicrodoseReadinessDao>()
            val recommendationDao = mockk<MicrodoseRecommendationDao>(relaxed = true)
            val zone5LogDao = mockk<Zone5SessionLogDao>(relaxed = true)

            every { readinessDao.getByDate(todayEpochDay) } returns
                MicrodoseReadinessCheckEntity(
                    dateEpochDay = todayEpochDay,
                    painLevel = "NONE",
                    painRegion = null,
                    energy = "OK",
                    createdAtEpochMillis = 1_000L,
                    updatedAtEpochMillis = 1_000L,
                )
            every { readinessDao.findSince(any()) } returns emptyList()
            every { recommendationDao.getByDate(todayEpochDay) } returns
                MicrodoseDailyRecommendationEntity(
                    dateEpochDay = todayEpochDay,
                    readinessState = "GREEN",
                    sessionType = MicrodoseSessionType.ZONE5.name,
                    reasonKey = "green_zone5_needed",
                    reasonText = "Zone 5 is due today.",
                    configVersion = "mvp_rules_v2",
                    computedAtEpochMillis = 1_000L,
                )

            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.BODYWEIGHT,
                )
            val viewModel =
                buildViewModel(
                    microdoseReadinessDao = readinessDao,
                    microdoseRecommendationDao = recommendationDao,
                    zone5SessionLogDao = zone5LogDao,
                    sessionDao = FakeInMemorySessionDao(),
                )
            drainPendingTasks()

            viewModel.startSession()
            drainPendingTasks()

            val state = viewModel.uiState.value
            assertEquals(AppRoute.Zone5Session, state.route)
            assertNotNull(state.zone5Session)
            assertNull(state.sessionDraft)
        }

    @Test
    fun startSessionRoutesToZone2WhenRecommendationIsZone2OrMobility() =
        runTest {
            val todayEpochDay = LocalDate.now(clock).toEpochDay()
            val recommendationDao = mockk<MicrodoseRecommendationDao>()
            every { recommendationDao.getByDate(todayEpochDay) } returns
                MicrodoseDailyRecommendationEntity(
                    dateEpochDay = todayEpochDay,
                    readinessState = "YELLOW",
                    sessionType = MicrodoseSessionType.ZONE2_OR_MOBILITY.name,
                    reasonKey = "yellow_readiness_targets_met",
                    reasonText = "Low intensity day recommended because targets are on track.",
                    configVersion = microdoseRulesConfig.appVersion,
                    computedAtEpochMillis = 1_000L,
                )

            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.BODYWEIGHT,
                )
            val viewModel = buildViewModel(microdoseRecommendationDao = recommendationDao)
            drainPendingTasks()

            viewModel.startSession()
            drainPendingTasks()

            val state = viewModel.uiState.value
            assertEquals(AppRoute.Zone2Session, state.route)
            assertNotNull(state.zone2Session)
            assertNull(state.mobilitySession)
            assertNull(state.sessionDraft)
        }

    @Test
    fun onMicrodoseReadinessSubmittedRecomputesRecommendationWhenReadinessChanges() =
        runTest {
            val todayEpochDay = LocalDate.now(clock).toEpochDay()
            val readinessDao = mockk<MicrodoseReadinessDao>()
            val recommendationDao = mockk<MicrodoseRecommendationDao>(relaxed = true)
            val zone5LogDao = mockk<Zone5SessionLogDao>(relaxed = true)

            var readinessEntity =
                MicrodoseReadinessCheckEntity(
                    dateEpochDay = todayEpochDay,
                    painLevel = PainLevel.NONE.name,
                    painRegion = null,
                    energy = EnergyLevel.OK.name,
                    createdAtEpochMillis = 1_000L,
                    updatedAtEpochMillis = 1_000L,
                )
            var recommendationEntity =
                MicrodoseDailyRecommendationEntity(
                    dateEpochDay = todayEpochDay,
                    readinessState = "GREEN",
                    sessionType = MicrodoseSessionType.ZONE5.name,
                    reasonKey = "green_zone5_needed",
                    reasonText = "Zone 5 is due today.",
                    configVersion = microdoseRulesConfig.appVersion,
                    computedAtEpochMillis = 1_000L,
                )

            every { readinessDao.getByDate(todayEpochDay) } answers { readinessEntity }
            every { readinessDao.upsert(any()) } answers {
                readinessEntity = firstArg()
                Unit
            }
            every { recommendationDao.getByDate(todayEpochDay) } answers { recommendationEntity }
            every { recommendationDao.upsert(any()) } answers {
                recommendationEntity = firstArg()
                Unit
            }

            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.BODYWEIGHT,
                )
            val viewModel =
                buildViewModel(
                    microdoseReadinessDao = readinessDao,
                    microdoseRecommendationDao = recommendationDao,
                    zone5SessionLogDao = zone5LogDao,
                    sessionDao = FakeInMemorySessionDao(),
                )
            drainPendingTasks()

            viewModel.onMicrodoseReadinessSubmitted(
                painLevel = PainLevel.SIGNIFICANT,
                painRegion = PainRegion.LOW_BACK,
                energy = EnergyLevel.LOW,
            )
            drainPendingTasks()

            assertEquals(MicrodoseSessionType.MOBILITY_RECOVERY.name, recommendationEntity.sessionType)
            assertEquals("red_readiness", recommendationEntity.reasonKey)
        }

    @Test
    fun microdosePreferenceChangesForceRecommendationRecomputeForCurrentConfigVersion() =
        runTest {
            val todayEpochDay = LocalDate.now(clock).toEpochDay()
            val readinessDao = mockk<MicrodoseReadinessDao>()
            val recommendationDao = mockk<MicrodoseRecommendationDao>(relaxed = true)
            val zone5LogDao = mockk<Zone5SessionLogDao>(relaxed = true)
            val upserts = mutableListOf<MicrodoseDailyRecommendationEntity>()

            every { readinessDao.getByDate(todayEpochDay) } returns
                MicrodoseReadinessCheckEntity(
                    dateEpochDay = todayEpochDay,
                    painLevel = PainLevel.NONE.name,
                    painRegion = null,
                    energy = EnergyLevel.OK.name,
                    createdAtEpochMillis = 1_000L,
                    updatedAtEpochMillis = 1_000L,
                )
            var recommendationEntity =
                MicrodoseDailyRecommendationEntity(
                    dateEpochDay = todayEpochDay,
                    readinessState = "GREEN",
                    sessionType = MicrodoseSessionType.ZONE5.name,
                    reasonKey = "green_zone5_needed",
                    reasonText = "Zone 5 is due today.",
                    configVersion = microdoseRulesConfig.appVersion,
                    computedAtEpochMillis = 1_000L,
                )
            every { recommendationDao.getByDate(todayEpochDay) } answers { recommendationEntity }
            every { recommendationDao.upsert(any()) } answers {
                recommendationEntity = firstArg()
                upserts += recommendationEntity
                Unit
            }

            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.BODYWEIGHT,
                )
            buildViewModel(
                microdoseReadinessDao = readinessDao,
                microdoseRecommendationDao = recommendationDao,
                zone5SessionLogDao = zone5LogDao,
                sessionDao = FakeInMemorySessionDao(),
            )
            drainPendingTasks()
            val upsertsBeforePreferenceChange = upserts.size

            microdoseTrainingAgeFlow.value = MicrodoseTrainingAge.BEGINNER
            drainPendingTasks()

            assertTrue(upserts.size > upsertsBeforePreferenceChange)
        }

    @Test
    fun completePowerPrimerUsesLandingFeedbackToReduceStrengthMode() =
        runTest {
            val todayEpochDay = LocalDate.now(clock).toEpochDay()
            val readinessDao = mockk<MicrodoseReadinessDao>()
            val recommendationDao = mockk<MicrodoseRecommendationDao>(relaxed = true)
            val zone5LogDao = mockk<Zone5SessionLogDao>(relaxed = true)

            every { readinessDao.getByDate(todayEpochDay) } returns
                MicrodoseReadinessCheckEntity(
                    dateEpochDay = todayEpochDay,
                    painLevel = PainLevel.NONE.name,
                    painRegion = null,
                    energy = EnergyLevel.OK.name,
                    createdAtEpochMillis = 1_000L,
                    updatedAtEpochMillis = 1_000L,
                )
            every { readinessDao.findSince(any()) } returns emptyList()
            every { recommendationDao.getByDate(todayEpochDay) } returns
                MicrodoseDailyRecommendationEntity(
                    dateEpochDay = todayEpochDay,
                    readinessState = "GREEN",
                    sessionType = MicrodoseSessionType.STRENGTH_PLANNED.name,
                    reasonKey = "green_strength_planned",
                    reasonText = "Strength planned today.",
                    configVersion = microdoseRulesConfig.appVersion,
                    computedAtEpochMillis = 1_000L,
                )

            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.BODYWEIGHT,
                )
            val viewModel =
                buildViewModel(
                    microdoseReadinessDao = readinessDao,
                    microdoseRecommendationDao = recommendationDao,
                    zone5SessionLogDao = zone5LogDao,
                    sessionDao = FakeInMemorySessionDao(),
                )
            drainPendingTasks()

            viewModel.startSession()
            drainPendingTasks()
            assertEquals(AppRoute.PowerPrimer, viewModel.uiState.value.route)

            viewModel.onPowerPrimerQuietLandingsChanged(false)
            viewModel.completePowerPrimerAndStartStrength()
            drainPendingTasks()

            val draft = requireNotNull(viewModel.uiState.value.sessionDraft)
            assertEquals(AppRoute.LogSession, viewModel.uiState.value.route)
            assertEquals(StrengthSessionMode.MODIFIED, draft.mode)
            assertTrue(requireNotNull(draft.modeReason).contains("Landing quality"))
        }

    @Test
    fun onConstraintRegionToggledPreservesRapidSequentialSelections() =
        runTest {
            val persisted = mutableListOf<Set<PainRegion>>()
            coEvery { preferencesRepository.setConstraintRegions(any()) } coAnswers {
                val updated = firstArg<Set<PainRegion>>()
                persisted += updated
                constraintRegionsFlow.value = updated
                Unit
            }
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.BODYWEIGHT,
                )
            val viewModel = buildViewModel()
            drainPendingTasks()

            viewModel.onConstraintRegionToggled(PainRegion.KNEE)
            viewModel.onConstraintRegionToggled(PainRegion.ANKLE_FOOT)
            drainPendingTasks()

            assertEquals(2, persisted.size)
            assertEquals(setOf(PainRegion.KNEE, PainRegion.ANKLE_FOOT), persisted.last())
            assertEquals(setOf(PainRegion.KNEE, PainRegion.ANKLE_FOOT), constraintRegionsFlow.value)
        }

    @Test
    fun saveSessionPersistsAndShowsSummary() =
        runTest {
            val todayEpochDay = LocalDate.now(clock).toEpochDay()
            dayLogDao.upsert(
                DayLog(
                    dateEpochDay = todayEpochDay,
                    workload = 10.0,
                    proteinMet = false,
                    creatineTaken = true,
                    sleepHours = 6.0f,
                ),
            )
            var capturedSession: Session? = null
            lateinit var capturedSetInputs: List<StrengthSetInput>
            var capturedDraftId: String? = null
            every { sessionRepository.saveSessionWithSets(any(), any(), any()) } answers {
                capturedSession = firstArg()
                @Suppress("UNCHECKED_CAST")
                capturedSetInputs = secondArg<List<StrengthSetInput>>()
                capturedDraftId = thirdArg()
                99L
            }

            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.DUMBBELLS,
                )
            val viewModel = buildViewModel()
            drainPendingTasks()

            viewModel.startSession()
            drainPendingTasks()
            val draftAfterStart = requireNotNull(viewModel.uiState.value.sessionDraft)
            val draftId = draftAfterStart.draftId
            draftAfterStart.sets.filter { it.rirRequired }.forEach { set ->
                viewModel.updateSetRir(set.id, 3)
            }
            drainPendingTasks()

            var savedSessionId: Long? = null
            viewModel.saveSession(onSaved = { savedSessionId = it })
            drainPendingTasks()

            verify(exactly = 1) { sessionRepository.saveSessionWithSets(any(), any(), any()) }
            assertEquals(99L, savedSessionId)
            assertEquals(LocalDate.now(clock), capturedSession?.date)
            assertFalse(capturedSetInputs.isEmpty())
            assertEquals(draftId, capturedDraftId)
            assertTrue(eventLogger.sessionDurations.contains(30))

            val state = viewModel.uiState.value
            assertEquals(AppRoute.SessionSummary, state.route)
            val summary = requireNotNull(state.summary)
            assertEquals(30, summary.durationMinutes)
            assertTrue(summary.accomplishments.any { it.contains("Logged strength session") })
            assertTrue(summary.accomplishments.any { it.contains("Sleep 6.0 h") })
        }

    @Test
    fun scheduleSnackReturnsPreparedInfo() =
        runTest {
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 45,
                    caution = false,
                    equipment = EquipmentOption.FULL_GYM,
                )
            val viewModel = buildViewModel()
            drainPendingTasks()

            var preparedInfo: SnackScheduleInfo? = null
            viewModel.scheduleSnack { info -> preparedInfo = info }
            drainPendingTasks()

            val info = requireNotNull(preparedInfo)
            val now = clock.instant().toEpochMilli()
            assertEquals(1L, info.snackId)
            assertEquals(now + THIRTY_MINUTES_MILLIS, info.showAtEpochMillis)
            assertEquals(THIRTY_MINUTES_MILLIS, info.followUpDelayMillis)
        }

    @Test
    fun scheduleSnackRespectsPauseWithinWindow() =
        runTest {
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.BODYWEIGHT,
                )
            val viewModel = buildViewModel()
            drainPendingTasks()

            val now = clock.instant().toEpochMilli()
            snackPauseUntilFlow.value = now + 45 * 60 * 1000L

            var preparedInfo: SnackScheduleInfo? = null
            viewModel.scheduleSnack { info -> preparedInfo = info }
            drainPendingTasks()

            val info = requireNotNull(preparedInfo)
            assertEquals(now + 75 * 60 * 1000L, info.showAtEpochMillis)
        }

    @Test
    fun scheduleSnackPauseAfterEndGoesNextDayStart() =
        runTest {
            val lateClock = Clock.fixed(Instant.parse("2024-10-01T17:40:00Z"), ZoneOffset.UTC)
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.BODYWEIGHT,
                )
            val viewModel = buildViewModel(customClock = lateClock)
            drainPendingTasks()

            snackPauseUntilFlow.value = lateClock.instant().toEpochMilli() + 30 * 60 * 1000L

            var preparedInfo: SnackScheduleInfo? = null
            viewModel.scheduleSnack { info -> preparedInfo = info }
            drainPendingTasks()

            val info = requireNotNull(preparedInfo)
            val expected = Instant.parse("2024-10-02T09:00:00Z").toEpochMilli()
            assertEquals(expected, info.showAtEpochMillis)
        }

    @Test
    fun startSessionSetsPauseUntil() =
        runTest {
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.BODYWEIGHT,
                )
            coEvery { preferencesRepository.updateMovementSnackPauseUntil(any()) } returns Unit
            val viewModel = buildViewModel()
            drainPendingTasks()

            viewModel.startSession()
            drainPendingTasks()

            coVerify {
                preferencesRepository.updateMovementSnackPauseUntil(
                    match {
                        it >= clock.instant().toEpochMilli() + 90 * 60 * 1000L - 1000
                    },
                )
            }
        }

    @Test
    fun startSessionReschedulesPendingSnacksBeforePause() =
        runTest {
            val now = clock.instant().toEpochMilli()
            val pendingId =
                movementSnackDao.insert(
                    MovementSnack(scheduledAtEpochMillis = now + 15 * 60 * 1000L),
                )
            val untouchedId =
                movementSnackDao.insert(
                    MovementSnack(scheduledAtEpochMillis = now + 4 * 60 * 60 * 1000L),
                )
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.BODYWEIGHT,
                )
            val viewModel = buildViewModel()
            drainPendingTasks()

            var paused: List<SnackScheduleInfo>? = null
            viewModel.startSession { paused = it }
            drainPendingTasks()

            val pausedInfos = requireNotNull(paused)
            val expectedEpoch = now + 120 * 60 * 1000L
            val rescheduled = pausedInfos.firstOrNull { it.snackId == pendingId }
            assertNotNull(rescheduled)
            assertEquals(expectedEpoch, rescheduled!!.showAtEpochMillis)
            val updatedSnack = movementSnackDao.getById(pendingId)
            assertNotNull(updatedSnack)
            assertEquals(expectedEpoch, updatedSnack!!.scheduledAtEpochMillis)
            val untouchedSnack = movementSnackDao.getById(untouchedId)
            assertNotNull(untouchedSnack)
            assertEquals(now + 4 * 60 * 60 * 1000L, untouchedSnack!!.scheduledAtEpochMillis)
            verify(exactly = 1) {
                snackWorkController.rescheduleSnack(
                    pendingId,
                    expectedEpoch,
                    THIRTY_MINUTES_MILLIS,
                )
            }
        }

    @Test
    fun startSessionReschedulesAllPendingSnacksBeforePause() =
        runTest {
            val now = clock.instant().toEpochMilli()
            val earlySnackId =
                movementSnackDao.insert(
                    MovementSnack(scheduledAtEpochMillis = now + 5 * 60 * 1000L),
                )
            val secondSnackId =
                movementSnackDao.insert(
                    MovementSnack(scheduledAtEpochMillis = now + 20 * 60 * 1000L),
                )
            val untouchedId =
                movementSnackDao.insert(
                    MovementSnack(scheduledAtEpochMillis = now + 3 * 60 * 60 * 1000L),
                )

            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.BODYWEIGHT,
                )
            val viewModel = buildViewModel()
            drainPendingTasks()

            viewModel.startSession()
            drainPendingTasks()

            val expectedEpoch = now + 120 * 60 * 1000L
            verify(exactly = 1) {
                snackWorkController.rescheduleSnack(
                    earlySnackId,
                    expectedEpoch,
                    THIRTY_MINUTES_MILLIS,
                )
            }
            verify(exactly = 1) {
                snackWorkController.rescheduleSnack(
                    secondSnackId,
                    expectedEpoch,
                    THIRTY_MINUTES_MILLIS,
                )
            }
            verify(exactly = 0) {
                snackWorkController.rescheduleSnack(untouchedId, any(), any())
            }
        }

    @Test
    fun scheduleSnackOutsideHoursBumpsToNextStart() =
        runTest {
            // 2024-10-01 is Tuesday; set time to 20:05 UTC, outside 9-18 window
            val lateClock = Clock.fixed(Instant.parse("2024-10-01T20:05:00Z"), ZoneOffset.UTC)
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.BODYWEIGHT,
                )
            val viewModel = buildViewModel(customClock = lateClock)
            drainPendingTasks()

            var preparedInfo: SnackScheduleInfo? = null
            viewModel.scheduleSnack { info -> preparedInfo = info }
            drainPendingTasks()

            val info = requireNotNull(preparedInfo)
            val expected = Instant.parse("2024-10-02T09:00:00Z").toEpochMilli()
            assertEquals(expected, info.showAtEpochMillis)
        }

    @Test
    fun scheduleSnackOnInactiveDaySkipsToNextActiveDay() =
        runTest {
            // Make Sunday inactive; set clock to Sunday 2024-09-29 12:00 UTC
            snackConfigFlow.value = snackConfigFlow.value.copy(activeDaysBitmask = 0b0111111)
            val sundayClock = Clock.fixed(Instant.parse("2024-09-29T12:00:00Z"), ZoneOffset.UTC)
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.BODYWEIGHT,
                )
            val viewModel = buildViewModel(customClock = sundayClock)
            drainPendingTasks()

            var preparedInfo: SnackScheduleInfo? = null
            viewModel.scheduleSnack { info -> preparedInfo = info }
            drainPendingTasks()

            val info = requireNotNull(preparedInfo)
            val expected = Instant.parse("2024-09-30T09:00:00Z").toEpochMilli() // Monday 9am UTC
            assertEquals(expected, info.showAtEpochMillis)
        }

    @Test
    fun movementSnackSoundSelectionUsesStoredConfigWhenCacheNotReady() =
        runTest {
            val storedConfig =
                MovementSnackConfig(
                    enabled = false,
                    activeDaysBitmask = 0b0101010,
                    startHour = 7,
                    endHour = 12,
                )
            snackConfigFlow.value = storedConfig
            val viewModel = buildViewModel(drainAfterBuild = false)

            viewModel.onMovementSnackSoundSelected("content://sound/custom")
            drainPendingTasks()

            coVerify {
                preferencesRepository.updateMovementSnackConfig(
                    storedConfig.copy(soundUri = "content://sound/custom"),
                )
            }
        }

    @Test
    fun completeOnboardingSavesProfileInventoryAndNavigatesToDaily() =
        runTest {
            val viewModel = buildViewModel()
            drainPendingTasks()
            val onboardingProfile =
                UserProfile(
                    sessionMinutes = 25,
                    caution = false,
                    equipment = EquipmentOption.DUMBBELLS,
                )
            val onboardingInventory =
                EquipmentInventory(
                    selectedItems = setOf(EquipmentItem.DUMBBELLS_ADJUSTABLE),
                )

            viewModel.completeOnboarding(
                onboardingProfile,
                UnitSystem.Metric,
                onboardingInventory,
            )
            drainPendingTasks()

            coVerify(exactly = 1) { preferencesRepository.saveEquipmentInventory(onboardingInventory) }
            coVerify(exactly = 1) { preferencesRepository.saveProfile(onboardingProfile) }
            coVerify(exactly = 1) { preferencesRepository.updateUnitSystem(UnitSystem.Metric) }
            val uiState = viewModel.uiState.value
            assertEquals(AppRoute.Tab(AppTab.Daily), uiState.route)
            assertEquals(onboardingProfile, uiState.profile)
        }

    @Test
    fun onDailyLogChangePersistsNewEntryAndUpdatesUi() =
        runTest {
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 40,
                    caution = false,
                    equipment = EquipmentOption.FULL_GYM,
                )
            val viewModel = buildViewModel()
            drainPendingTasks()
            val entry =
                DailyLogEntry(
                    proteinMet = true,
                    creatineTaken = true,
                    sleepHours = 8.5f,
                )

            viewModel.onDailyLogChange(entry)
            drainPendingTasks()

            val stored = dayLogDao.getByDate(LocalDate.now(clock).toEpochDay())
            assertNotNull(stored)
            assertTrue(stored!!.proteinMet)
            assertTrue(stored.creatineTaken)
            assertEquals(8.5f, stored.sleepHours!!, 0.001f)
            val today = requireNotNull(viewModel.uiState.value.today)
            assertEquals(entry.proteinMet, today.dailyLog.proteinMet)
            assertEquals(entry.creatineTaken, today.dailyLog.creatineTaken)
            assertEquals(entry.sleepHours, today.dailyLog.sleepHours)
        }

    @Test
    fun onDailyLogChangeMergesExistingEntry() =
        runTest {
            val todayEpochDay = LocalDate.now(clock).toEpochDay()
            dayLogDao.upsert(
                DayLog(
                    dateEpochDay = todayEpochDay,
                    workload = 7.0,
                    proteinMet = false,
                    creatineTaken = false,
                    sleepHours = 5.5f,
                ),
            )
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 35,
                    caution = true,
                    equipment = EquipmentOption.BARBELLS,
                )
            val viewModel = buildViewModel()
            drainPendingTasks()
            val entry =
                DailyLogEntry(
                    proteinMet = true,
                    creatineTaken = true,
                    sleepHours = 9.0f,
                )

            viewModel.onDailyLogChange(entry)
            drainPendingTasks()

            val stored = dayLogDao.getByDate(todayEpochDay)
            assertNotNull(stored)
            assertEquals(7.0, stored!!.workload, 0.001)
            assertTrue(stored.proteinMet)
            assertTrue(stored.creatineTaken)
            assertEquals(9.0f, stored.sleepHours!!, 0.001f)
            val today = requireNotNull(viewModel.uiState.value.today)
            assertEquals(entry.proteinMet, today.dailyLog.proteinMet)
            assertEquals(entry.creatineTaken, today.dailyLog.creatineTaken)
            assertEquals(entry.sleepHours, today.dailyLog.sleepHours)
        }

    @Test
    fun sessionUpdatesClampInvalidInputs() =
        runTest {
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 45,
                    caution = false,
                    equipment = EquipmentOption.FULL_GYM,
                )
            val viewModel = buildViewModel()
            drainPendingTasks()

            viewModel.startSession()
            drainPendingTasks()
            val initialDraft = requireNotNull(viewModel.uiState.value.sessionDraft)
            val firstSetId = initialDraft.sets.first().id

            viewModel.updateSetReps(firstSetId, -3)
            viewModel.updateSetWeight(firstSetId, -12f)
            drainPendingTasks()

            val updatedDraft = requireNotNull(viewModel.uiState.value.sessionDraft)
            val updatedSet = updatedDraft.sets.first { it.id == firstSetId }
            assertEquals(0, updatedSet.completedReps)
            assertEquals(0f, updatedSet.weightKg, 0.001f)
        }

    @Test
    fun updateSetRirLogsAndClearsMissingState() =
        runTest {
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 45,
                    caution = false,
                    equipment = EquipmentOption.FULL_GYM,
                )
            val viewModel = buildViewModel()
            drainPendingTasks()

            viewModel.startSession()
            drainPendingTasks()
            val draft = requireNotNull(viewModel.uiState.value.sessionDraft)
            val targetSet = draft.sets.first { it.rirRequired }

            viewModel.updateSetRir(targetSet.id, 3)
            drainPendingTasks()

            val updated = requireNotNull(viewModel.uiState.value.sessionDraft).sets.first { it.id == targetSet.id }
            assertEquals(3, updated.rir)
            assertFalse(requireNotNull(viewModel.uiState.value.sessionDraft).missingRirSetIds.contains(targetSet.id))
            assertTrue(
                eventLogger.setLogs.any { log ->
                    log.exercise == targetSet.exercise &&
                        log.setNumber == targetSet.setNumber &&
                        log.rir == 3
                },
            )
        }

    @Test
    fun updateSetRirInModifiedModeKeepsFloorWhenDecrementingBelowOne() =
        runTest {
            val todayEpochDay = LocalDate.now(clock).toEpochDay()
            val readinessDao = mockk<MicrodoseReadinessDao>()
            val recommendationDao = mockk<MicrodoseRecommendationDao>(relaxed = true)
            val zone5LogDao = mockk<Zone5SessionLogDao>(relaxed = true)

            every { readinessDao.getByDate(todayEpochDay) } returns
                MicrodoseReadinessCheckEntity(
                    dateEpochDay = todayEpochDay,
                    painLevel = "NONE",
                    painRegion = null,
                    energy = "OK",
                    createdAtEpochMillis = 1_000L,
                    updatedAtEpochMillis = 1_000L,
                )
            every { readinessDao.findSince(any()) } returns emptyList()
            every { recommendationDao.getByDate(todayEpochDay) } returns
                MicrodoseDailyRecommendationEntity(
                    dateEpochDay = todayEpochDay,
                    readinessState = "YELLOW",
                    sessionType = MicrodoseSessionType.STRENGTH_MODIFIED.name,
                    reasonKey = "yellow_strength_modified",
                    reasonText = "Use modified strength today.",
                    configVersion = microdoseRulesConfig.appVersion,
                    computedAtEpochMillis = 1_000L,
                )

            profileFlow.value =
                UserProfile(
                    sessionMinutes = 45,
                    caution = false,
                    equipment = EquipmentOption.FULL_GYM,
                )
            val viewModel =
                buildViewModel(
                    microdoseReadinessDao = readinessDao,
                    microdoseRecommendationDao = recommendationDao,
                    zone5SessionLogDao = zone5LogDao,
                    sessionDao = FakeInMemorySessionDao(),
                )
            drainPendingTasks()

            viewModel.startSession()
            drainPendingTasks()
            val draft = requireNotNull(viewModel.uiState.value.sessionDraft)
            assertEquals(StrengthSessionMode.MODIFIED, draft.mode)
            val targetSet = draft.sets.first { it.rirRequired }

            viewModel.updateSetRir(targetSet.id, 1)
            viewModel.updateSetRir(targetSet.id, 0)
            drainPendingTasks()

            val updated = requireNotNull(viewModel.uiState.value.sessionDraft).sets.first { it.id == targetSet.id }
            assertEquals(1, updated.rir)
            assertFalse(requireNotNull(viewModel.uiState.value.sessionDraft).missingRirSetIds.contains(targetSet.id))
        }

    @Test
    fun saveSessionNoOpWhenRirMissing() =
        runTest {
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 45,
                    caution = false,
                    equipment = EquipmentOption.FULL_GYM,
                )
            val viewModel = buildViewModel()
            drainPendingTasks()

            viewModel.startSession()
            drainPendingTasks()

            viewModel.saveSession()
            drainPendingTasks()

            verify(exactly = 0) { sessionRepository.saveSessionWithSets(any(), any(), any()) }
            assertNotNull(viewModel.uiState.value.sessionDraft?.activeToast)
        }

    @Test
    fun updateSetWeightRecordsWalUpdate() =
        runTest {
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.DUMBBELLS,
                )
            val viewModel = buildViewModel()
            drainPendingTasks()

            viewModel.startSession()
            drainPendingTasks()
            val draft = requireNotNull(viewModel.uiState.value.sessionDraft)
            val targetSet = draft.sets.first()

            viewModel.updateSetWeight(targetSet.id, 50f)
            drainPendingTasks()

            verify { sessionRepository.recordDraftUpdate(draft.draftId, targetSet.id, "weightKg", "50.0", any()) }
        }

    @Test
    fun selectTabSkipsWorkForSameTabAndLogsOnSwitch() =
        runTest {
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.DUMBBELLS,
                )
            val viewModel = buildViewModel()
            drainPendingTasks()
            val initialRoute = viewModel.uiState.value.route
            val initialLogs = eventLogger.tabViews.toList()

            viewModel.selectTab(AppTab.Daily)
            drainPendingTasks()

            assertEquals(initialRoute, viewModel.uiState.value.route)
            assertEquals(initialLogs, eventLogger.tabViews)

            viewModel.selectTab(AppTab.Train)
            drainPendingTasks()

            val uiState = viewModel.uiState.value
            assertEquals(AppRoute.Tab(AppTab.Train), uiState.route)
            assertEquals(AppTab.Train, uiState.currentTab)
            assertEquals(initialLogs.size + 1, eventLogger.tabViews.size)
            assertTrue(eventLogger.tabViews.contains("train"))
        }

    @Test
    fun dismissHistoryClearsLoadedHistoryItems() =
        runTest {
            val sessionDao =
                FakeInMemorySessionDao().apply {
                    insert(
                        Session(
                            date = LocalDate.now(clock),
                            type = SessionType.STRENGTH,
                            durationMinutes = 30,
                        ),
                    )
                }
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.BODYWEIGHT,
                )
            val viewModel = buildViewModel(sessionDao = sessionDao)
            drainPendingTasks()

            viewModel.openHistory()
            drainPendingTasks()
            assertTrue(viewModel.uiState.value.historyItems.isNotEmpty())
            assertEquals(AppRoute.History, viewModel.uiState.value.route)

            viewModel.dismissHistory()
            drainPendingTasks()

            val updatedState = viewModel.uiState.value
            assertEquals(AppRoute.Tab(updatedState.currentTab), updatedState.route)
            assertTrue(updatedState.historyItems.isEmpty())
            assertNull(updatedState.historyDetail)
        }

    @Test
    fun scheduleSnackRefreshesSnackCountAndProvidesTimingInfo() =
        runTest {
            val now = clock.instant().toEpochMilli()
            val dueSnackId =
                movementSnackDao.insert(
                    MovementSnack(scheduledAtEpochMillis = now - THIRTY_MINUTES_MILLIS),
                )
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.BODYWEIGHT,
                )
            val viewModel = buildViewModel()
            drainPendingTasks()
            assertEquals(1, requireNotNull(viewModel.uiState.value.today).snackDueCount)

            movementSnackDao.markDone(dueSnackId, doneAtEpochMillis = now)

            var preparedInfo: SnackScheduleInfo? = null
            viewModel.scheduleSnack { info -> preparedInfo = info }
            drainPendingTasks()

            val snackInfo = requireNotNull(preparedInfo)
            val state = viewModel.uiState.value
            assertEquals(0, requireNotNull(state.today).snackDueCount)
            assertEquals(dueSnackId + 1, snackInfo.snackId)
            assertEquals(now + THIRTY_MINUTES_MILLIS, snackInfo.showAtEpochMillis)
            assertEquals(THIRTY_MINUTES_MILLIS, snackInfo.followUpDelayMillis)
        }

    @Test
    fun cancelSessionClearsDraftAndReturnsToCurrentTab() =
        runTest {
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.DUMBBELLS,
                )
            val viewModel = buildViewModel()
            drainPendingTasks()

            viewModel.startSession()
            drainPendingTasks()
            val draftBeforeCancel = requireNotNull(viewModel.uiState.value.sessionDraft)
            assertNotNull(draftBeforeCancel)
            assertEquals(AppRoute.LogSession, viewModel.uiState.value.route)
            assertEquals(AppTab.Daily, viewModel.uiState.value.currentTab)

            viewModel.cancelSession()
            drainPendingTasks()

            val stateAfterCancel = viewModel.uiState.value
            assertEquals(AppRoute.Tab(AppTab.Daily), stateAfterCancel.route)
            assertNull(stateAfterCancel.sessionDraft)
            assertEquals(AppTab.Daily, stateAfterCancel.currentTab)
        }

    @Test
    fun cancelSessionPreservesCurrentTabState() =
        runTest {
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.DUMBBELLS,
                )
            val viewModel = buildViewModel()
            drainPendingTasks()

            viewModel.selectTab(AppTab.Train)
            drainPendingTasks()
            assertEquals(AppTab.Train, viewModel.uiState.value.currentTab)

            viewModel.startSession()
            drainPendingTasks()

            viewModel.cancelSession()
            drainPendingTasks()

            val stateAfterCancel = viewModel.uiState.value
            assertEquals(AppRoute.Tab(AppTab.Train), stateAfterCancel.route)
            assertEquals(AppTab.Train, stateAfterCancel.currentTab)
        }

    @Test
    fun cancelSessionWhenProfileNullIsNoOp() =
        runTest {
            val viewModel = buildViewModel()
            drainPendingTasks()
            val initialState = viewModel.uiState.value

            viewModel.cancelSession()
            drainPendingTasks()

            assertEquals(initialState.route, viewModel.uiState.value.route)
            assertEquals(initialState.currentTab, viewModel.uiState.value.currentTab)
        }

    @Test
    fun onUnitSystemSelectedPersistsSetting() =
        runTest {
            profileFlow.value =
                UserProfile(
                    sessionMinutes = 30,
                    caution = false,
                    equipment = EquipmentOption.DUMBBELLS,
                )
            val viewModel = buildViewModel()
            drainPendingTasks()

            viewModel.onUnitSystemSelected(UnitSystem.Imperial)
            drainPendingTasks()

            coVerify { preferencesRepository.updateUnitSystem(UnitSystem.Imperial) }
        }

    @Test
    fun buildingViewModelDoesNotSeedUnusedEquipmentProfiles() =
        runTest {
            val dao = NonEmittingEquipmentProfileDao()
            val equipmentRepository = EquipmentRepository(dao, clock)
            buildViewModel(equipmentRepository = equipmentRepository)
            drainPendingTasks()

            assertTrue(dao.upserts.isEmpty())
        }

    @Suppress("LongParameterList")
    private fun buildViewModel(
        equipmentRepository: EquipmentRepository = EquipmentRepository(FakeEquipmentProfileDao()),
        customClock: Clock = clock,
        sessionDao: SessionDao = FakeInMemorySessionDao(),
        microdoseReadinessDao: MicrodoseReadinessDao = FakeInMemoryMicrodoseReadinessDao(),
        microdoseRecommendationDao: MicrodoseRecommendationDao = FakeInMemoryMicrodoseRecommendationDao(),
        zone5SessionLogDao: Zone5SessionLogDao = mockk(relaxed = true),
        drainAfterBuild: Boolean = true,
    ): AppViewModel {
        val lessonRepository =
            LessonRepository(
                FakeLessonProgressDao(),
                clock = customClock,
                eventLogger = eventLogger,
            )
        val progressRepository =
            ProgressRepository(
                FakeProgressSessionDao(),
                FakeProgressStrengthSetDao(),
                customClock,
            )
        val viewModel =
            AppViewModel(
                preferencesRepository = preferencesRepository,
                sessionRepository = sessionRepository,
                dayLogDao = dayLogDao,
                movementSnackDao = movementSnackDao,
                eventLogger = eventLogger,
                equipmentRepository = equipmentRepository,
                lessonRepository = lessonRepository,
                progressRepository = progressRepository,
                healthIntegrationRepository = healthIntegrationRepository,
                balanceLogDao = mockk(relaxed = true),
                carryLogDao = mockk(relaxed = true),
                sessionDao = sessionDao,
                microdoseReadinessDao = microdoseReadinessDao,
                microdoseRecommendationDao = microdoseRecommendationDao,
                zone5SessionLogDao = zone5SessionLogDao,
                microdoseRulesConfig = microdoseRulesConfig,
                planner = TimeBoxedSessionPlanner(),
                clock = customClock,
                ioDispatcher = dispatcher,
                snackWorkController = snackWorkController,
            )
        if (drainAfterBuild) {
            drainPendingTasks()
        }
        return viewModel
    }

    private companion object {
        private const val THIRTY_MINUTES_MILLIS = 30 * 60 * 1000L
    }

    private fun drainPendingTasks() {
        dispatcher.scheduler.advanceUntilIdle()
    }
}

private class FakeHealthIntegrationRepository : HealthIntegrationRepository {
    private val stateFlow = MutableStateFlow(HealthIntegrationState())
    val enableCalls = mutableListOf<Pair<Boolean, Boolean>>()
    val optionalScopeCalls = mutableListOf<Pair<Boolean, Boolean>>()
    var disableCount = 0
    var requestSyncCount = 0
    var refreshCount = 0

    override val state = stateFlow

    override suspend fun enableIntegration(
        sleepScopeGranted: Boolean,
        restingHeartRateScopeGranted: Boolean,
    ) {
        enableCalls += sleepScopeGranted to restingHeartRateScopeGranted
        stateFlow.value =
            stateFlow.value.copy(
                connected = true,
                scopes =
                    HealthDataScopes(
                        steps = true,
                        sleep = sleepScopeGranted,
                        restingHeartRate = restingHeartRateScopeGranted,
                    ),
            )
    }

    override suspend fun disableIntegration() {
        disableCount++
        stateFlow.value = stateFlow.value.copy(connected = false)
    }

    override suspend fun updateOptionalScopes(
        sleepScopeGranted: Boolean,
        restingHeartRateScopeGranted: Boolean,
    ) {
        optionalScopeCalls += sleepScopeGranted to restingHeartRateScopeGranted
        stateFlow.value =
            stateFlow.value.copy(
                scopes =
                    HealthDataScopes(
                        steps = true,
                        sleep = sleepScopeGranted,
                        restingHeartRate = restingHeartRateScopeGranted,
                    ),
            )
    }

    override suspend fun requestSync() {
        requestSyncCount++
    }

    override suspend fun refreshIfNeeded() {
        refreshCount++
    }

    suspend fun emit(state: HealthIntegrationState) {
        stateFlow.emit(state)
    }
}

private class RecordingEventLogger : EventLogger {
    override val deviceId: String = "test-device"
    var activationCount = 0
    val tabViews = mutableListOf<String>()
    val sessionDurations = mutableListOf<Int>()
    val setLogs = mutableListOf<SetLogEvent>()
    val lessonCompletions = mutableListOf<String>()
    val swapOpens = mutableListOf<List<String>>()
    val progressSummaries = mutableListOf<ProgressKpiSummary>()
    val settingsEvents = mutableListOf<Pair<String, Map<String, Any?>>>()

    override fun logActivation() {
        activationCount++
    }

    override fun logSession(durationMinutes: Int) {
        sessionDurations += durationMinutes
    }

    override fun logGreenWeek(
        weekIndex: Int,
        sustained: Boolean,
    ) {
        // no-op
    }

    override fun logTabView(tabId: String) {
        tabViews += tabId
    }

    override fun logSetLogged(event: SetLogEvent) {
        setLogs += event
    }

    override fun logLessonCompleted(lessonId: String) {
        lessonCompletions += lessonId
    }

    override fun logSwapOpened(filterIds: List<String>) {
        swapOpens += filterIds
    }

    override fun logProgressViewed(summary: ProgressKpiSummary) {
        progressSummaries += summary
    }

    override fun logSettingsChanged(
        key: String,
        properties: Map<String, Any?>,
    ) {
        settingsEvents += key to properties
    }
}

private class NonEmittingEquipmentProfileDao : EquipmentProfileDao {
    val upserts = mutableListOf<EquipmentProfileEntity>()
    private var nextId = 1L

    override fun observeAll() = flow<List<EquipmentProfileEntity>> { }

    override fun observeByLocation(location: String?) = observeAll()

    override suspend fun findById(id: Long): EquipmentProfileEntity? = upserts.firstOrNull { it.id == id }

    override suspend fun upsert(profile: EquipmentProfileEntity): Long {
        val id = if (profile.id == 0L) nextId++ else profile.id
        val entity = profile.copy(id = id)
        upserts.removeAll { it.id == entity.id }
        upserts += entity
        return id
    }

    override suspend fun delete(profile: EquipmentProfileEntity) {
        upserts.removeAll { it.id == profile.id }
    }
}

private class FakeEquipmentProfileDao : EquipmentProfileDao {
    private val profiles = mutableListOf<EquipmentProfileEntity>()
    private val state = MutableStateFlow<List<EquipmentProfileEntity>>(emptyList())
    private var nextId = 1L

    override fun observeAll() = state

    override fun observeByLocation(location: String?) =
        state.map { list ->
            list.filter { entity ->
                if (location == null) {
                    entity.location == null
                } else {
                    entity.location.equals(location, ignoreCase = true)
                }
            }
        }

    override suspend fun findById(id: Long): EquipmentProfileEntity? = profiles.firstOrNull { it.id == id }

    override suspend fun upsert(profile: EquipmentProfileEntity): Long {
        val id = if (profile.id == 0L) nextId++ else profile.id
        val entity = profile.copy(id = id)
        profiles.removeAll { it.id == id }
        profiles += entity
        state.value = profiles.sortedByDescending { it.updatedAtEpochMillis }
        return id
    }

    override suspend fun delete(profile: EquipmentProfileEntity) {
        profiles.removeAll { it.id == profile.id }
        state.value = profiles.sortedByDescending { it.updatedAtEpochMillis }
    }
}

private class FakeLessonProgressDao : LessonProgressDao {
    private val state = MutableStateFlow<List<LessonProgressEntity>>(emptyList())

    override fun observeAll() = state

    override suspend fun upsert(progress: LessonProgressEntity) {
        val updated = state.value.toMutableList()
        val index = updated.indexOfFirst { it.lessonId == progress.lessonId }
        if (index >= 0) {
            updated[index] = progress
        } else {
            updated += progress
        }
        state.value = updated
    }

    override suspend fun delete(lessonId: String) {
        state.value = state.value.filterNot { it.lessonId == lessonId }
    }
}

private class FakeProgressSessionDao : SessionDao {
    override fun insert(session: Session): Long = 0

    override fun getById(id: Long): Session? = null

    override fun findSince(sinceEpochDay: Long): List<Session> = emptyList()

    override fun countByType(type: SessionType): Int = 0

    override fun latestDateByType(type: SessionType): LocalDate? = null

    override fun latestSessionDateEpochDayByType(type: SessionType): Long? = null
}

private class FakeInMemorySessionDao : SessionDao {
    private var nextId = 1L
    private val sessions = mutableListOf<Session>()

    override fun insert(session: Session): Long {
        val id = nextId++
        sessions += session.copy(id = id)
        return id
    }

    override fun getById(id: Long): Session? = sessions.firstOrNull { it.id == id }

    override fun findSince(sinceEpochDay: Long): List<Session> =
        sessions
            .filter { it.date.toEpochDay() >= sinceEpochDay }
            .sortedByDescending { it.date.toEpochDay() }

    override fun countByType(type: SessionType): Int = sessions.count { it.type == type }

    override fun latestDateByType(type: SessionType): LocalDate? =
        sessions
            .filter { it.type == type }
            .maxByOrNull { it.date.toEpochDay() }
            ?.date

    override fun latestSessionDateEpochDayByType(type: SessionType): Long? = latestDateByType(type)?.toEpochDay()
}

private class FakeInMemoryMicrodoseReadinessDao : MicrodoseReadinessDao {
    private val entries = linkedMapOf<Long, MicrodoseReadinessCheckEntity>()

    override fun upsert(entity: MicrodoseReadinessCheckEntity) {
        entries[entity.dateEpochDay] = entity
    }

    override fun getByDate(dateEpochDay: Long): MicrodoseReadinessCheckEntity? = entries[dateEpochDay]

    override fun findSince(sinceEpochDay: Long): List<MicrodoseReadinessCheckEntity> =
        entries
            .values
            .filter { it.dateEpochDay >= sinceEpochDay }
            .sortedByDescending { it.dateEpochDay }
}

private class FakeInMemoryMicrodoseRecommendationDao : MicrodoseRecommendationDao {
    private val entries = linkedMapOf<Long, MicrodoseDailyRecommendationEntity>()

    override fun upsert(entity: MicrodoseDailyRecommendationEntity) {
        entries[entity.dateEpochDay] = entity
    }

    override fun getByDate(dateEpochDay: Long): MicrodoseDailyRecommendationEntity? = entries[dateEpochDay]
}

private class FakeProgressStrengthSetDao : StrengthSetDao {
    override fun insertAll(sets: List<StrengthSet>): List<Long> = emptyList()

    override fun getBySession(sessionId: Long): List<StrengthSet> = emptyList()

    override fun deleteBySession(sessionId: Long) {
        // no-op
    }

    override fun latestForExercise(exercise: String): StrengthSet? = null

    override fun getBySessionIds(sessionIds: List<Long>): List<StrengthSet> = emptyList()
}

private class FakeDayLogDao : DayLogDao {
    private val logs = mutableMapOf<Long, DayLog>()

    override fun upsert(dayLog: DayLog) {
        logs[dayLog.dateEpochDay] = dayLog
    }

    override fun getByDate(dateEpochDay: Long): DayLog? = logs[dateEpochDay]

    override fun getLastNDays(numDays: Int): List<DayLog> =
        logs.values
            .sortedByDescending { it.dateEpochDay }
            .take(numDays)

    override fun sumWorkloadBetween(
        fromEpochDay: Long,
        toEpochDay: Long,
    ): Double =
        logs.values
            .filter { it.dateEpochDay in fromEpochDay..toEpochDay }
            .sumOf { it.workload }
}

private class FakeMovementSnackDao : MovementSnackDao {
    private val snacks = linkedMapOf<Long, MovementSnack>()
    private var nextId = 1L

    override fun insert(snack: MovementSnack): Long {
        val id = nextId++
        snacks[id] = snack.copy(id = id)
        return id
    }

    override fun getById(id: Long): MovementSnack? = snacks[id]

    override fun getLatest(): MovementSnack? = snacks.values.lastOrNull()

    override fun countDue(now: Long): Int =
        snacks.values.count { it.doneAtEpochMillis == null && it.scheduledAtEpochMillis <= now }

    override fun getActiveScheduledBefore(threshold: Long): List<MovementSnack> =
        snacks
            .values
            .filter {
                it.doneAtEpochMillis == null &&
                    it.missedAtEpochMillis == null &&
                    it.dismissedAtEpochMillis == null &&
                    it.scheduledAtEpochMillis < threshold
            }

    override fun markDone(
        id: Long,
        doneAtEpochMillis: Long,
    ) {
        snacks[id] = snacks[id]?.copy(doneAtEpochMillis = doneAtEpochMillis) ?: return
    }

    override fun markSnoozed(
        id: Long,
        newScheduledAtEpochMillis: Long,
    ) {
        snacks[id] = snacks[id]?.copy(scheduledAtEpochMillis = newScheduledAtEpochMillis) ?: return
    }

    override fun markMissed(
        id: Long,
        missedAtEpochMillis: Long,
    ) {
        snacks[id] = snacks[id]?.copy(missedAtEpochMillis = missedAtEpochMillis) ?: return
    }

    override fun markDismissed(
        id: Long,
        dismissedAtEpochMillis: Long,
    ) {
        snacks[id] = snacks[id]?.copy(dismissedAtEpochMillis = dismissedAtEpochMillis) ?: return
    }

    override fun getSnacksForDay(
        startOfDayMillis: Long,
        endOfDayMillis: Long,
    ): List<MovementSnack> =
        snacks
            .values
            .filter {
                it.scheduledAtEpochMillis >= startOfDayMillis &&
                    it.scheduledAtEpochMillis < endOfDayMillis
            }
            .sortedBy { it.scheduledAtEpochMillis }
}

private fun AppViewModel.foundationModeForExercisesForTest(exercises: List<String>): FoundationPlanMode {
    val method =
        AppViewModel::class.java.getDeclaredMethod(
            "foundationModeForExercises",
            List::class.java,
        )
    method.isAccessible = true
    return method.invoke(this, exercises) as FoundationPlanMode
}
