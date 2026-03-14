@file:Suppress("TooManyFunctions")

package com.sevengates

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sevengates.data.EquipmentInventory
import com.sevengates.data.PreferencesRepository
import com.sevengates.data.microdose.MicrodoseRulesLoader
import com.sevengates.db.DatabaseProvider
import com.sevengates.domain.microdose.EffortBucket
import com.sevengates.domain.microdose.EnergyLevel
import com.sevengates.domain.microdose.PainLevel
import com.sevengates.domain.microdose.PainRegion
import com.sevengates.health.StubHealthConnectAdapter
import com.sevengates.metrics.RoomEventLogger
import com.sevengates.progress.ProgressRepository
import com.sevengates.repository.DefaultHealthIntegrationRepository
import com.sevengates.repository.EquipmentRepository
import com.sevengates.repository.LessonRepository
import com.sevengates.repository.RoomHealthSnapshotStore
import com.sevengates.repository.SessionRepository
import com.sevengates.snacks.AlarmRecoveryManager
import com.sevengates.snacks.AndroidMovementSnackWorkController
import com.sevengates.snacks.MovementSnackAlarmScheduler
import com.sevengates.ui.AppBottomNavigation
import com.sevengates.ui.AppRoute
import com.sevengates.ui.AppTab
import com.sevengates.ui.AppUiState
import com.sevengates.ui.AppViewModel
import com.sevengates.ui.AppViewModelDependencies
import com.sevengates.ui.AppViewModelFactory
import com.sevengates.ui.DailyLogEntry
import com.sevengates.ui.HistoryDetailScreen
import com.sevengates.ui.HistoryScreen
import com.sevengates.ui.LogSessionScreen
import com.sevengates.ui.MobilitySessionScreen
import com.sevengates.ui.OnboardingScreen
import com.sevengates.ui.OnboardingUiState
import com.sevengates.ui.PowerPrimerScreen
import com.sevengates.ui.ProfileScreenCallbacks
import com.sevengates.ui.SessionSummaryScreen
import com.sevengates.ui.SnackScheduleInfo
import com.sevengates.ui.UserProfile
import com.sevengates.ui.WeekTargetsScreen
import com.sevengates.ui.Zone2SessionScreen
import com.sevengates.ui.Zone5SessionScreen
import com.sevengates.ui.components.BackTopAppBar
import com.sevengates.ui.derivedEquipmentOption
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val requestNotifPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* no-op */ }

    @Suppress("LongMethod")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ensureNotificationPermission()
        ensureAlarmRecovery()

        val db = DatabaseProvider.get(this)
        val sessionRepository = SessionRepository(db)
        val preferencesRepository = PreferencesRepository(this)
        val eventLogger = RoomEventLogger(this, "analytics_prefs", db.analyticsEventDao())
        val equipmentRepository = EquipmentRepository(db.equipmentProfileDao())
        val lessonRepository = LessonRepository(db.lessonProgressDao(), eventLogger = eventLogger)
        val progressRepository = ProgressRepository(db.sessionDao(), db.strengthSetDao())
        val healthSnapshotStore = RoomHealthSnapshotStore(db.healthSnapshotDao())
        val healthAdapter = StubHealthConnectAdapter()
        val healthIntegrationRepository =
            DefaultHealthIntegrationRepository(
                preferences = preferencesRepository,
                snapshotStore = healthSnapshotStore,
                adapter = healthAdapter,
                eventLogger = eventLogger,
            )
        val microdoseRulesConfig = MicrodoseRulesLoader().loadFromAssets(this)
        val viewModelDependencies =
            AppViewModelDependencies(
                preferencesRepository = preferencesRepository,
                sessionRepository = sessionRepository,
                dayLogDao = db.dayLogDao(),
                movementSnackDao = db.movementSnackDao(),
                eventLogger = eventLogger,
                equipmentRepository = equipmentRepository,
                lessonRepository = lessonRepository,
                progressRepository = progressRepository,
                healthIntegrationRepository = healthIntegrationRepository,
                balanceLogDao = db.balanceLogDao(),
                carryLogDao = db.carryLogDao(),
                sessionDao = db.sessionDao(),
                microdoseReadinessDao = db.microdoseReadinessDao(),
                microdoseRecommendationDao = db.microdoseRecommendationDao(),
                zone5SessionLogDao = db.zone5SessionLogDao(),
                microdoseRulesConfig = microdoseRulesConfig,
                snackWorkController = AndroidMovementSnackWorkController(applicationContext),
            )

        setContent {
            val viewModel: AppViewModel =
                viewModel(
                    factory =
                        AppViewModelFactory(
                            dependencies = viewModelDependencies,
                        ),
                )

            val uiState by viewModel.uiState.collectAsState()
            var onboardingState by rememberSaveable { mutableStateOf(OnboardingUiState()) }

            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val profileCallbacks =
                        ProfileScreenCallbacks(
                            onSelectUnitSystem = { viewModel.onUnitSystemSelected(it) },
                            onSelectTheme = { viewModel.onThemeSelected(it) },
                            onSelectTextScale = { viewModel.onTextScaleSelected(it) },
                            onToggleReduceMotion = { viewModel.onReduceMotionToggled(it) },
                            onToggleHighContrast = { viewModel.onHighContrastToggled(it) },
                            onToggleHaptics = { viewModel.onHapticsToggled(it) },
                            onToggleAutoStartRest = { viewModel.onAutoStartRestToggled(it) },
                            onSelectRestPreset = { viewModel.onRestPresetSelected(it) },
                            onToggleHealthIntegration = { viewModel.onHealthIntegrationToggled(it) },
                            onToggleHealthSleep = { viewModel.onHealthSleepScopeToggled(it) },
                            onToggleHealthRestingHeartRate = { viewModel.onHealthRestingHeartRateToggled(it) },
                            onRequestHealthSync = { viewModel.onHealthSyncRequested() },
                            onToggleMovementSnacks = { viewModel.onToggleMovementSnacks(it) },
                            onSelectSnackDaysMask = { viewModel.onMovementSnacksDaysMaskSelected(it) },
                            onSelectSnackWindow = { start, end ->
                                viewModel.onMovementSnacksWindowSelected(start, end)
                            },
                            onSelectSnackSound = { viewModel.onMovementSnackSoundSelected(it) },
                            onSelectAlarmMode = { viewModel.onMovementSnackAlarmModeSelected(it) },
                            onSelectPlanEquipment = { viewModel.onPlanEquipmentSelected(it) },
                            onToggleConstraintRegion = { viewModel.onConstraintRegionToggled(it) },
                            onToggleAdvancedLogging = { viewModel.onAdvancedLoggingToggled(it) },
                            onToggleAdvancedMode = { viewModel.onAdvancedModeToggled(it) },
                            onResetPlan = { viewModel.onResetPlanRequested() },
                        )

                    renderAppState(
                        uiState = uiState,
                        onboardingState = onboardingState,
                        onUpdateOnboarding = { onboardingState = it },
                        onCompleteOnboarding = {
                            viewModel.completeOnboarding(
                                profile =
                                    UserProfile(
                                        sessionMinutes = onboardingState.defaultSessionMinutes,
                                        caution = onboardingState.caution,
                                        equipment = onboardingState.equipment,
                                    ),
                                unitSystem = onboardingState.weightUnitSystem,
                                equipmentInventory = onboardingState.equipmentInventory,
                            )
                        },
                        onToggleAdvancedEquipment = { expanded ->
                            onboardingState =
                                onboardingState.copy(showAdvancedEquipment = expanded)
                        },
                        onStartSession = {
                            viewModel.startSession { pausedSnacks ->
                                pausedSnacks.forEach { info ->
                                    handleSnackScheduling(info)
                                }
                            }
                        },
                        onDailyLogChange = { viewModel.onDailyLogChange(it) },
                        onMicrodoseReadinessSubmitted = { painLevel, painRegion, energy ->
                            viewModel.onMicrodoseReadinessSubmitted(painLevel, painRegion, energy)
                        },
                        onSaveSession = {
                            viewModel.saveSession(
                                onSnacksPaused = { pausedSnacks ->
                                    pausedSnacks.forEach { info ->
                                        handleSnackScheduling(info)
                                    }
                                },
                            )
                            Toast.makeText(this, "Session saved", Toast.LENGTH_SHORT).show()
                        },
                        onDismissSummary = { viewModel.dismissSummary() },
                        onScheduleSnack = {
                            viewModel.scheduleSnack { info ->
                                handleSnackScheduling(info)
                                Toast
                                    .makeText(this, "Snack scheduled", Toast.LENGTH_SHORT)
                                    .show()
                            }
                        },
                        onUpdateReps = { id, reps -> viewModel.updateSetReps(id, reps) },
                        onUpdateWeight = { id, weight -> viewModel.updateSetWeight(id, weight) },
                        onUpdateRir = { id, rir -> viewModel.updateSetRir(id, rir) },
                        onUpdateSeconds = { id, seconds -> viewModel.updateSetSeconds(id, seconds) },
                        onToggleSide = { id -> viewModel.toggleSetSide(id) },
                        onAddSet = { exercise -> viewModel.addSet(exercise) },
                        onCompleteExercise = { exercise -> viewModel.completeExercise(exercise) },
                        onSelectTab = { viewModel.selectTab(it) },
                        onOpenHistory = { viewModel.openHistory() },
                        onOpenHistoryDetail = { viewModel.openHistoryDetail(it) },
                        onDismissHistory = { viewModel.dismissHistory() },
                        onDismissHistoryDetail = { viewModel.dismissHistoryDetail() },
                        onViewWeek = { viewModel.openWeekTargets() },
                        onCompleteLesson = { viewModel.completeLesson(it) },
                        profileCallbacks = profileCallbacks,
                        onNavigateBack = { onBackPressedDispatcher.onBackPressed() },
                        onCancelSession = { viewModel.cancelSession() },
                        onZone5ModalitySelected = { viewModel.onZone5ModalitySelected(it) },
                        onZone5EffortSelected = { viewModel.onZone5EffortSelected(it) },
                        onZone5PainLevelSelected = { viewModel.onZone5PainLevelSelected(it) },
                        onZone5PainRegionSelected = { viewModel.onZone5PainRegionSelected(it) },
                        onCompleteZone5Session = { viewModel.completeZone5Session() },
                        onCancelZone5Session = { viewModel.cancelZone5Session() },
                        onZone2MinutesLoggedChanged = { viewModel.onZone2MinutesLoggedChanged(it) },
                        onCompleteZone2Session = { viewModel.completeZone2Session() },
                        onCancelZone2Session = { viewModel.cancelZone2Session() },
                        onMobilityMinutesLoggedChanged = { viewModel.onMobilityMinutesLoggedChanged(it) },
                        onCompleteMobilitySession = { viewModel.completeMobilitySession() },
                        onCancelMobilitySession = { viewModel.cancelMobilitySession() },
                        onPowerPrimerCompletedChanged = { viewModel.onPowerPrimerCompletedChanged(it) },
                        onPowerPrimerQuietLandingsChanged = { viewModel.onPowerPrimerQuietLandingsChanged(it) },
                        onPowerPrimerPainLevelChanged = { viewModel.onPowerPrimerPainLevelChanged(it) },
                        onPowerPrimerPainRegionChanged = { viewModel.onPowerPrimerPainRegionChanged(it) },
                        onContinueFromPowerPrimer = { viewModel.completePowerPrimerAndStartStrength() },
                        onSkipPowerPrimer = { viewModel.skipPowerPrimerAndStartStrength() },
                        onCancelPowerPrimer = { viewModel.cancelPowerPrimer() },
                        onDismissWeekTargets = { viewModel.dismissWeekTargets() },
                        onFoundationDrillClick = { viewModel.onFoundationDrillClick(it) },
                        onFoundationComplete = { viewModel.onFoundationComplete() },
                        onFoundationBalanceLog = { left, right ->
                            viewModel.onFoundationBalanceLog(left, right)
                        },
                        onFoundationCarryLog = { weightLbs ->
                            viewModel.onFoundationCarryLog(weightLbs)
                        },
                        onFoundationRegress = { category ->
                            viewModel.onFoundationRegress(category)
                        },
                        onToggleSnacksExpanded = { viewModel.toggleSnacksExpanded() },
                    )
                }
            }
        }
    }

    private fun canPostNotifications(): Boolean {
        return if (Build.VERSION.SDK_INT >= 33) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (!canPostNotifications()) {
                requestNotifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun handleSnackScheduling(info: SnackScheduleInfo) {
        if (info.snackId <= 0L) return
        MovementSnackAlarmScheduler.scheduleAlarm(
            context = this,
            snackId = info.snackId,
            triggerAtMillis = info.showAtEpochMillis,
        )
    }

    /**
     * Ensures that movement snack alarms are recovered on app start.
     * This handles cases where:
     * - The app was killed and restarted
     * - The device was rebooted (though BootCompletedReceiver also handles this)
     * - Alarms were cleared for any reason
     */
    private fun ensureAlarmRecovery() {
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            AlarmRecoveryManager.ensureAlarmScheduled(applicationContext)
        }
    }
}

@Suppress("LongParameterList", "LongMethod")
@Composable
private fun renderAppState(
    uiState: AppUiState,
    onboardingState: OnboardingUiState,
    onUpdateOnboarding: (OnboardingUiState) -> Unit,
    onCompleteOnboarding: () -> Unit,
    onToggleAdvancedEquipment: (Boolean) -> Unit,
    onStartSession: () -> Unit,
    onDailyLogChange: (DailyLogEntry) -> Unit,
    onMicrodoseReadinessSubmitted: (PainLevel, PainRegion?, EnergyLevel) -> Unit,
    onSaveSession: () -> Unit,
    onDismissSummary: () -> Unit,
    onScheduleSnack: () -> Unit,
    onUpdateReps: (String, Int) -> Unit,
    onUpdateWeight: (String, Float) -> Unit,
    onUpdateRir: (String, Int) -> Unit,
    onUpdateSeconds: (String, Int) -> Unit,
    onToggleSide: (String) -> Unit,
    onAddSet: (String) -> Unit,
    onCompleteExercise: (String) -> Unit,
    onSelectTab: (AppTab) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenHistoryDetail: (Long) -> Unit,
    onDismissHistory: () -> Unit,
    onDismissHistoryDetail: () -> Unit,
    onViewWeek: () -> Unit,
    onCompleteLesson: (String) -> Unit,
    profileCallbacks: ProfileScreenCallbacks,
    onNavigateBack: () -> Unit,
    onCancelSession: () -> Unit,
    onZone5ModalitySelected: (String) -> Unit,
    onZone5EffortSelected: (EffortBucket?) -> Unit,
    onZone5PainLevelSelected: (PainLevel) -> Unit,
    onZone5PainRegionSelected: (PainRegion?) -> Unit,
    onCompleteZone5Session: () -> Unit,
    onCancelZone5Session: () -> Unit,
    onZone2MinutesLoggedChanged: (Int?) -> Unit,
    onCompleteZone2Session: () -> Unit,
    onCancelZone2Session: () -> Unit,
    onMobilityMinutesLoggedChanged: (Int?) -> Unit,
    onCompleteMobilitySession: () -> Unit,
    onCancelMobilitySession: () -> Unit,
    onPowerPrimerCompletedChanged: (Boolean) -> Unit,
    onPowerPrimerQuietLandingsChanged: (Boolean) -> Unit,
    onPowerPrimerPainLevelChanged: (PainLevel) -> Unit,
    onPowerPrimerPainRegionChanged: (PainRegion?) -> Unit,
    onContinueFromPowerPrimer: () -> Unit,
    onSkipPowerPrimer: () -> Unit,
    onCancelPowerPrimer: () -> Unit,
    onDismissWeekTargets: () -> Unit,
    onFoundationDrillClick: (com.sevengates.data.FoundationDrill) -> Unit = {},
    onFoundationComplete: () -> Unit = {},
    onFoundationBalanceLog: (Int, Int) -> Unit = { _, _ -> },
    onFoundationCarryLog: (Int) -> Unit = {},
    onFoundationRegress: (com.sevengates.data.FoundationCategory) -> Unit = {},
    onToggleSnacksExpanded: () -> Unit = {},
) {
    when (val route = uiState.route) {
        AppRoute.Loading -> loadingScreen()
        AppRoute.Onboarding ->
            OnboardingRoute(
                onboardingState = onboardingState,
                onUpdateOnboarding = onUpdateOnboarding,
                onToggleAdvancedEquipment = onToggleAdvancedEquipment,
                onCompleteOnboarding = onCompleteOnboarding,
            )
        is AppRoute.Tab ->
            TabRoute(
                uiState = uiState,
                currentTab = route.tab,
                onSelectTab = onSelectTab,
                onOpenHistory = onOpenHistory,
                onDailyLogChange = onDailyLogChange,
                onMicrodoseReadinessSubmitted = onMicrodoseReadinessSubmitted,
                onStartSession = onStartSession,
                onViewWeek = onViewWeek,
                onScheduleSnack = onScheduleSnack,
                onCompleteLesson = onCompleteLesson,
                profileCallbacks = profileCallbacks,
                onBack = onNavigateBack,
                onFoundationDrillClick = onFoundationDrillClick,
                onFoundationComplete = onFoundationComplete,
                onFoundationBalanceLog = onFoundationBalanceLog,
                onFoundationCarryLog = onFoundationCarryLog,
                onFoundationRegress = onFoundationRegress,
                onToggleSnacksExpanded = onToggleSnacksExpanded,
            )
        AppRoute.LogSession ->
            LogSessionRoute(
                uiState = uiState,
                onUpdateReps = onUpdateReps,
                onUpdateWeight = onUpdateWeight,
                onUpdateRir = onUpdateRir,
                onUpdateSeconds = onUpdateSeconds,
                onToggleSide = onToggleSide,
                onAddSet = onAddSet,
                onCompleteExercise = onCompleteExercise,
                onSaveSession = onSaveSession,
                onScheduleSnack = onScheduleSnack,
                onBack = onCancelSession,
                onFoundationDrillClick = onFoundationDrillClick,
                onFoundationComplete = onFoundationComplete,
                onFoundationBalanceLog = onFoundationBalanceLog,
                onFoundationCarryLog = onFoundationCarryLog,
                onFoundationRegress = onFoundationRegress,
            )
        AppRoute.Zone5Session ->
            Zone5SessionRoute(
                uiState = uiState,
                onModalitySelected = onZone5ModalitySelected,
                onEffortSelected = onZone5EffortSelected,
                onPainLevelSelected = onZone5PainLevelSelected,
                onPainRegionSelected = onZone5PainRegionSelected,
                onComplete = onCompleteZone5Session,
                onBack = onCancelZone5Session,
            )
        AppRoute.Zone2Session ->
            Zone2SessionRoute(
                uiState = uiState,
                onMinutesLoggedChanged = onZone2MinutesLoggedChanged,
                onComplete = onCompleteZone2Session,
                onBack = onCancelZone2Session,
            )
        AppRoute.MobilitySession ->
            MobilitySessionRoute(
                uiState = uiState,
                onMinutesLoggedChanged = onMobilityMinutesLoggedChanged,
                onComplete = onCompleteMobilitySession,
                onBack = onCancelMobilitySession,
            )
        AppRoute.PowerPrimer ->
            PowerPrimerRoute(
                uiState = uiState,
                onCompletedChanged = onPowerPrimerCompletedChanged,
                onQuietLandingsChanged = onPowerPrimerQuietLandingsChanged,
                onPainLevelChanged = onPowerPrimerPainLevelChanged,
                onPainRegionChanged = onPowerPrimerPainRegionChanged,
                onContinue = onContinueFromPowerPrimer,
                onSkip = onSkipPowerPrimer,
                onBack = onCancelPowerPrimer,
            )
        AppRoute.WeekTargets ->
            WeekTargetsRoute(
                uiState = uiState,
                onBack = onDismissWeekTargets,
            )
        AppRoute.History ->
            HistoryRoute(
                uiState = uiState,
                onOpenSession = onOpenHistoryDetail,
                onBack = onDismissHistory,
            )
        AppRoute.HistoryDetail ->
            HistoryDetailRoute(
                uiState = uiState,
                onBack = onDismissHistoryDetail,
            )
        AppRoute.SessionSummary ->
            SessionSummaryRoute(
                uiState = uiState,
                onDismissSummary = onDismissSummary,
                onBack = onDismissSummary,
            )
    }
}

@Suppress("FunctionName", "LongMethod")
@Composable
private fun OnboardingRoute(
    onboardingState: OnboardingUiState,
    onUpdateOnboarding: (OnboardingUiState) -> Unit,
    onToggleAdvancedEquipment: (Boolean) -> Unit,
    onCompleteOnboarding: () -> Unit,
) {
    OnboardingScreen(
        state = onboardingState,
        onAgeChanged = { age ->
            onUpdateOnboarding(onboardingState.copy(age = age))
        },
        onSexSelected = { sex ->
            onUpdateOnboarding(onboardingState.copy(sex = sex))
        },
        onHeightChanged = { height ->
            onUpdateOnboarding(onboardingState.copy(heightCm = height))
        },
        onHeightUnitChanged = { unitSystem ->
            onUpdateOnboarding(onboardingState.copy(heightUnitSystem = unitSystem))
        },
        onWeightChanged = { weight ->
            onUpdateOnboarding(onboardingState.copy(weightKg = weight))
        },
        onWeightUnitChanged = { unitSystem ->
            onUpdateOnboarding(onboardingState.copy(weightUnitSystem = unitSystem))
        },
        onDecathlonGoalsChanged = { goals ->
            onUpdateOnboarding(onboardingState.copy(decathlonGoals = goals))
        },
        onBaselineChanged = { baseline ->
            onUpdateOnboarding(onboardingState.copy(baseline = baseline))
        },
        onBaselineSkipped = {
            onUpdateOnboarding(onboardingState.copy(baselineSkipped = true))
        },
        onMinutesSelected = { minutes ->
            onUpdateOnboarding(onboardingState.copy(defaultSessionMinutes = minutes))
        },
        onCautionToggle = { flag ->
            onUpdateOnboarding(
                onboardingState.copy(
                    caution = flag,
                    cautionAcknowledged = true,
                ),
            )
        },
        onEquipmentSelected = { option ->
            onUpdateOnboarding(
                onboardingState.copy(
                    equipment = option,
                    equipmentInventory = EquipmentInventory.BODYWEIGHT_ONLY,
                    showAdvancedEquipment = false,
                ),
            )
        },
        onEquipmentItemToggled = { item, selected ->
            val currentItems = onboardingState.equipmentInventory.selectedItems
            val newItems =
                if (selected) {
                    currentItems + item
                } else {
                    currentItems - item
                }
            onUpdateOnboarding(
                onboardingState.copy(
                    equipmentInventory = EquipmentInventory(selectedItems = newItems),
                    equipment = EquipmentInventory(selectedItems = newItems).derivedEquipmentOption(),
                    showAdvancedEquipment = true,
                ),
            )
        },
        onToggleAdvancedEquipment = onToggleAdvancedEquipment,
        onSnackToggle = { enabled ->
            onUpdateOnboarding(onboardingState.copy(movementSnackEnabled = enabled))
        },
        onAdvanceStep = { step ->
            onUpdateOnboarding(onboardingState.copy(currentStep = step))
        },
        onCompleteOnboarding = onCompleteOnboarding,
    )
}

@Suppress("LongParameterList", "FunctionName")
@Composable
private fun TabRoute(
    uiState: AppUiState,
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    onOpenHistory: () -> Unit,
    onDailyLogChange: (DailyLogEntry) -> Unit,
    onMicrodoseReadinessSubmitted: (PainLevel, PainRegion?, EnergyLevel) -> Unit,
    onStartSession: () -> Unit,
    onViewWeek: () -> Unit,
    onScheduleSnack: () -> Unit,
    onCompleteLesson: (String) -> Unit,
    profileCallbacks: ProfileScreenCallbacks,
    onBack: () -> Unit,
    onFoundationDrillClick: (com.sevengates.data.FoundationDrill) -> Unit = {},
    onFoundationComplete: () -> Unit = {},
    onFoundationBalanceLog: (Int, Int) -> Unit = { _, _ -> },
    onFoundationCarryLog: (Int) -> Unit = {},
    onFoundationRegress: (com.sevengates.data.FoundationCategory) -> Unit = {},
    onToggleSnacksExpanded: () -> Unit = {},
) {
    MainScaffold(
        uiState = uiState,
        currentTab = currentTab,
        onSelectTab = onSelectTab,
        onOpenHistory = onOpenHistory,
        onDailyLogChange = onDailyLogChange,
        onMicrodoseReadinessSubmitted = onMicrodoseReadinessSubmitted,
        onStartSession = onStartSession,
        onViewWeek = onViewWeek,
        onScheduleSnack = onScheduleSnack,
        onCompleteLesson = onCompleteLesson,
        profileCallbacks = profileCallbacks,
        onBack = onBack,
        onFoundationDrillClick = onFoundationDrillClick,
        onFoundationComplete = onFoundationComplete,
        onFoundationBalanceLog = onFoundationBalanceLog,
        onFoundationCarryLog = onFoundationCarryLog,
        onFoundationRegress = onFoundationRegress,
        onToggleSnacksExpanded = onToggleSnacksExpanded,
    )
}

@Suppress("LongParameterList", "FunctionName")
@Composable
private fun Zone2SessionRoute(
    uiState: AppUiState,
    onMinutesLoggedChanged: (Int?) -> Unit,
    onComplete: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    uiState.zone2Session?.let { zone2State ->
        Zone2SessionScreen(
            state = zone2State,
            onMinutesLoggedChanged = onMinutesLoggedChanged,
            onComplete = onComplete,
            onBack = onBack,
        )
    } ?: loadingScreen()
}

@Suppress("LongParameterList", "FunctionName")
@Composable
private fun MobilitySessionRoute(
    uiState: AppUiState,
    onMinutesLoggedChanged: (Int?) -> Unit,
    onComplete: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    uiState.mobilitySession?.let { mobilityState ->
        MobilitySessionScreen(
            state = mobilityState,
            onMinutesLoggedChanged = onMinutesLoggedChanged,
            onComplete = onComplete,
            onBack = onBack,
        )
    } ?: loadingScreen()
}

@Suppress("LongParameterList", "FunctionName")
@Composable
private fun PowerPrimerRoute(
    uiState: AppUiState,
    onCompletedChanged: (Boolean) -> Unit,
    onQuietLandingsChanged: (Boolean) -> Unit,
    onPainLevelChanged: (PainLevel) -> Unit,
    onPainRegionChanged: (PainRegion?) -> Unit,
    onContinue: () -> Unit,
    onSkip: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    uiState.powerPrimerSession?.let { primerState ->
        PowerPrimerScreen(
            state = primerState,
            onCompletedChanged = onCompletedChanged,
            onQuietLandingsChanged = onQuietLandingsChanged,
            onPainLevelChanged = onPainLevelChanged,
            onPainRegionChanged = onPainRegionChanged,
            onContinueToStrength = onContinue,
            onSkip = onSkip,
            onBack = onBack,
        )
    } ?: loadingScreen()
}

@Suppress("LongParameterList", "FunctionName")
@Composable
private fun Zone5SessionRoute(
    uiState: AppUiState,
    onModalitySelected: (String) -> Unit,
    onEffortSelected: (EffortBucket?) -> Unit,
    onPainLevelSelected: (PainLevel) -> Unit,
    onPainRegionSelected: (PainRegion?) -> Unit,
    onComplete: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    uiState.zone5Session?.let { zone5State ->
        Zone5SessionScreen(
            state = zone5State,
            onModalitySelected = onModalitySelected,
            onEffortSelected = onEffortSelected,
            onPainLevelSelected = onPainLevelSelected,
            onPainRegionSelected = onPainRegionSelected,
            onComplete = onComplete,
            onBack = onBack,
        )
    } ?: loadingScreen()
}

@Suppress("LongParameterList", "FunctionName")
@Composable
private fun LogSessionRoute(
    uiState: AppUiState,
    onUpdateReps: (String, Int) -> Unit,
    onUpdateWeight: (String, Float) -> Unit,
    onUpdateRir: (String, Int) -> Unit,
    onUpdateSeconds: (String, Int) -> Unit,
    onToggleSide: (String) -> Unit,
    onAddSet: (String) -> Unit,
    onCompleteExercise: (String) -> Unit,
    onSaveSession: () -> Unit,
    onScheduleSnack: () -> Unit,
    onBack: () -> Unit,
    onFoundationDrillClick: (com.sevengates.data.FoundationDrill) -> Unit = {},
    onFoundationComplete: () -> Unit = {},
    onFoundationBalanceLog: (Int, Int) -> Unit = { _, _ -> },
    onFoundationCarryLog: (Int) -> Unit = {},
    onFoundationRegress: (com.sevengates.data.FoundationCategory) -> Unit = {},
) {
    BackHandler(onBack = onBack)
    uiState.sessionDraft?.let {
        LogSessionScreen(
            draft = it,
            foundationState = it.foundationState ?: uiState.today?.foundationState,
            onRepsChange = onUpdateReps,
            onWeightChange = onUpdateWeight,
            onRirChange = onUpdateRir,
            onSecondsChange = onUpdateSeconds,
            onToggleSide = onToggleSide,
            onAddSet = onAddSet,
            onCompleteExercise = onCompleteExercise,
            onSave = onSaveSession,
            onScheduleSnack = onScheduleSnack,
            onBack = onBack,
            onFoundationDrillClick = onFoundationDrillClick,
            onFoundationComplete = onFoundationComplete,
            onFoundationBalanceLog = onFoundationBalanceLog,
            onFoundationCarryLog = onFoundationCarryLog,
            onFoundationRegress = onFoundationRegress,
        )
    } ?: loadingScreen()
}

@Suppress("FunctionName")
@Composable
private fun SessionSummaryRoute(
    uiState: AppUiState,
    onDismissSummary: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onDismissSummary)
    uiState.summary?.let {
        SessionSummaryScreen(summary = it, onDone = onDismissSummary, onBack = onBack)
    } ?: loadingScreen()
}

@Suppress("LongParameterList", "FunctionName")
@Composable
private fun MainScaffold(
    uiState: AppUiState,
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    onOpenHistory: () -> Unit,
    onDailyLogChange: (DailyLogEntry) -> Unit,
    onMicrodoseReadinessSubmitted: (PainLevel, PainRegion?, EnergyLevel) -> Unit,
    onStartSession: () -> Unit,
    onViewWeek: () -> Unit,
    onScheduleSnack: () -> Unit,
    onCompleteLesson: (String) -> Unit,
    profileCallbacks: ProfileScreenCallbacks,
    onBack: () -> Unit,
    onFoundationDrillClick: (com.sevengates.data.FoundationDrill) -> Unit = {},
    onFoundationComplete: () -> Unit = {},
    onFoundationBalanceLog: (Int, Int) -> Unit = { _, _ -> },
    onFoundationCarryLog: (Int) -> Unit = {},
    onFoundationRegress: (com.sevengates.data.FoundationCategory) -> Unit = {},
    onToggleSnacksExpanded: () -> Unit = {},
) {
    Scaffold(
        topBar = {
            BackTopAppBar(title = currentTab.label, onBack = onBack)
        },
        bottomBar = {
            AppBottomNavigation(currentTab = currentTab, onSelectTab = onSelectTab)
        },
    ) { paddingValues ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
        ) {
            when (currentTab) {
                AppTab.Daily ->
                    DailyTabContent(
                        uiState = uiState,
                        onDailyLogChange = onDailyLogChange,
                        onMicrodoseReadinessSubmitted = onMicrodoseReadinessSubmitted,
                        onStartSession = onStartSession,
                        onViewSession = onOpenHistory,
                        onViewWeek = onViewWeek,
                        onScheduleSnack = onScheduleSnack,
                        onToggleSnacksExpanded = onToggleSnacksExpanded,
                        onFoundationDrillClick = onFoundationDrillClick,
                        onFoundationComplete = onFoundationComplete,
                        onFoundationBalanceLog = onFoundationBalanceLog,
                        onFoundationCarryLog = onFoundationCarryLog,
                        onFoundationRegress = onFoundationRegress,
                    )
                AppTab.Train -> TrainTabContent(uiState)
                AppTab.Progress -> ProgressTabContent(uiState, currentTab)
                AppTab.Learn -> LearnTabContent(uiState, onCompleteLesson, currentTab)
                AppTab.Profile -> ProfileTabContent(uiState, profileCallbacks)
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun WeekTargetsRoute(
    uiState: AppUiState,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    uiState.weekTargets?.let { state ->
        WeekTargetsScreen(state = state, onBack = onBack)
    } ?: loadingScreen()
}

@Suppress("FunctionName")
@Composable
private fun HistoryRoute(
    uiState: AppUiState,
    onOpenSession: (Long) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    HistoryScreen(
        items = uiState.historyItems,
        onOpenSession = onOpenSession,
        onBack = onBack,
    )
}

@Suppress("FunctionName")
@Composable
private fun HistoryDetailRoute(
    uiState: AppUiState,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    uiState.historyDetail?.let { detail ->
        HistoryDetailScreen(detail = detail, onBack = onBack)
    } ?: loadingScreen()
}
