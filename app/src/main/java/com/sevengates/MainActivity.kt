package com.sevengates

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.work.ExistingWorkPolicy
import com.sevengates.data.PreferencesRepository
import com.sevengates.db.DatabaseProvider
import com.sevengates.metrics.RoomEventLogger
import com.sevengates.notifications.MovementSnackNotificationManager
import com.sevengates.repository.SessionRepository
import com.sevengates.snacks.MovementSnackScheduler
import com.sevengates.ui.AppBottomNavigation
import com.sevengates.ui.AppRoute
import com.sevengates.ui.AppTab
import com.sevengates.ui.AppUiState
import com.sevengates.ui.AppViewModel
import com.sevengates.ui.AppViewModelFactory
import com.sevengates.ui.DailyLogEntry
import com.sevengates.ui.EquipmentOption
import com.sevengates.ui.LogSessionScreen
import com.sevengates.ui.OnboardingScreen
import com.sevengates.ui.OnboardingUiState
import com.sevengates.ui.ProgramGoal
import com.sevengates.ui.ProgramSplit
import com.sevengates.ui.SessionSummaryScreen
import com.sevengates.ui.SnackScheduleInfo
import com.sevengates.ui.TodayScreen
import com.sevengates.ui.TrainScreen
import com.sevengates.ui.UserProfile

class MainActivity : ComponentActivity() {
    private val requestNotifPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* no-op */ }

    @Suppress("LongMethod")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ensureNotificationChannel()
        ensureNotificationPermission()

        val db = DatabaseProvider.get(this)
        val sessionRepository = SessionRepository(db)
        val preferencesRepository = PreferencesRepository(this)
        val eventLogger = RoomEventLogger(this, "analytics_prefs", db.analyticsEventDao())

        setContent {
            val viewModel: AppViewModel =
                viewModel(
                    factory =
                        AppViewModelFactory(
                            preferencesRepository = preferencesRepository,
                            sessionRepository = sessionRepository,
                            dayLogDao = db.dayLogDao(),
                            movementSnackDao = db.movementSnackDao(),
                            eventLogger = eventLogger,
                        ),
                )

            val uiState by viewModel.uiState.collectAsState()
            var onboardingState by rememberSaveable { mutableStateOf(OnboardingUiState()) }

            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    renderAppState(
                        uiState = uiState,
                        onboardingState = onboardingState,
                        onUpdateOnboarding = { onboardingState = it },
                        onCompleteOnboarding = {
                            viewModel.completeOnboarding(
                                UserProfile(
                                    sessionMinutes = onboardingState.sessionMinutes,
                                    caution = onboardingState.caution,
                                    equipment = onboardingState.equipment,
                                ),
                            )
                        },
                        onToggleAdvancedEquipment = { expanded ->
                            onboardingState = onboardingState.copy(showAdvancedEquipment = expanded)
                        },
                        onStartSession = { viewModel.startSession() },
                        onDailyLogChange = { viewModel.onDailyLogChange(it) },
                        onSaveSession = {
                            viewModel.saveSession()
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
                        onWeightQuickAdjust = { id, delta -> viewModel.adjustSetWeight(id, delta) },
                        onUpdateRir = { id, rir -> viewModel.updateSetRir(id, rir) },
                        onUpdateSeconds = { id, seconds -> viewModel.updateSetSeconds(id, seconds) },
                        onToggleSide = { id -> viewModel.toggleSetSide(id) },
                        onAddSet = { exercise -> viewModel.addSet(exercise) },
                        onCompleteExercise = { exercise -> viewModel.completeExercise(exercise) },
                        onUpdateRpe = { viewModel.updateSessionRpe(it) },
                        onSelectTab = { viewModel.selectTab(it) },
                        onProgramSplitChange = { viewModel.selectProgramSplit(it) },
                        onProgramGoalChange = { viewModel.selectProgramGoal(it) },
                        onProgramDurationChange = { viewModel.selectProgramDuration(it) },
                        onProgramEquipmentChange = { viewModel.selectProgramEquipment(it) },
                    )
                }
            }
        }
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = getSystemService(NotificationManager::class.java)
            val channel =
                NotificationChannel(
                    MovementSnackNotificationManager.CHANNEL_ID,
                    "Movement Snacks",
                    NotificationManager.IMPORTANCE_DEFAULT,
                )
            mgr.createNotificationChannel(channel)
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
        MovementSnackScheduler.enqueueSnack(
            context = this,
            snackId = info.snackId,
            showAtEpochMillis = info.showAtEpochMillis,
            followUpDelayMillis = info.followUpDelayMillis,
            existingPolicy = ExistingWorkPolicy.REPLACE,
        )
        if (canPostNotifications()) {
            val notification = MovementSnackNotificationManager.build(this, info.snackId)
            NotificationManagerCompat.from(this).notify(info.snackId.toInt(), notification)
        }
    }
}

@Suppress("LongParameterList")
@Composable
private fun renderAppState(
    uiState: AppUiState,
    onboardingState: OnboardingUiState,
    onUpdateOnboarding: (OnboardingUiState) -> Unit,
    onCompleteOnboarding: () -> Unit,
    onToggleAdvancedEquipment: (Boolean) -> Unit,
    onStartSession: () -> Unit,
    onDailyLogChange: (DailyLogEntry) -> Unit,
    onSaveSession: () -> Unit,
    onDismissSummary: () -> Unit,
    onScheduleSnack: () -> Unit,
    onUpdateReps: (String, Int) -> Unit,
    onUpdateWeight: (String, Float) -> Unit,
    onWeightQuickAdjust: (String, Float) -> Unit,
    onUpdateRir: (String, Int) -> Unit,
    onUpdateSeconds: (String, Int) -> Unit,
    onToggleSide: (String) -> Unit,
    onAddSet: (String) -> Unit,
    onCompleteExercise: (String) -> Unit,
    onUpdateRpe: (Int) -> Unit,
    onSelectTab: (AppTab) -> Unit,
    onProgramSplitChange: (ProgramSplit) -> Unit,
    onProgramGoalChange: (ProgramGoal) -> Unit,
    onProgramDurationChange: (Int) -> Unit,
    onProgramEquipmentChange: (EquipmentOption) -> Unit,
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
                onDailyLogChange = onDailyLogChange,
                onStartSession = onStartSession,
                onScheduleSnack = onScheduleSnack,
                onProgramSplitChange = onProgramSplitChange,
                onProgramGoalChange = onProgramGoalChange,
                onProgramDurationChange = onProgramDurationChange,
                onProgramEquipmentChange = onProgramEquipmentChange,
            )
        AppRoute.LogSession ->
            LogSessionRoute(
                uiState = uiState,
                onUpdateReps = onUpdateReps,
                onUpdateWeight = onUpdateWeight,
                onWeightQuickAdjust = onWeightQuickAdjust,
                onUpdateRir = onUpdateRir,
                onUpdateSeconds = onUpdateSeconds,
                onToggleSide = onToggleSide,
                onAddSet = onAddSet,
                onCompleteExercise = onCompleteExercise,
                onUpdateRpe = onUpdateRpe,
                onSaveSession = onSaveSession,
                onScheduleSnack = onScheduleSnack,
            )
        AppRoute.SessionSummary ->
            SessionSummaryRoute(
                uiState = uiState,
                onDismissSummary = onDismissSummary,
            )
    }
}

@Suppress("FunctionName")
@Composable
private fun OnboardingRoute(
    onboardingState: OnboardingUiState,
    onUpdateOnboarding: (OnboardingUiState) -> Unit,
    onToggleAdvancedEquipment: (Boolean) -> Unit,
    onCompleteOnboarding: () -> Unit,
) {
    OnboardingScreen(
        state = onboardingState,
        onMinutesSelected = { minutes ->
            onUpdateOnboarding(onboardingState.copy(sessionMinutes = minutes))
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
                    equipmentConfirmed = true,
                ),
            )
        },
        onToggleAdvancedEquipment = onToggleAdvancedEquipment,
        onContinue = onCompleteOnboarding,
    )
}

@Suppress("LongParameterList", "FunctionName")
@Composable
private fun TabRoute(
    uiState: AppUiState,
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    onDailyLogChange: (DailyLogEntry) -> Unit,
    onStartSession: () -> Unit,
    onScheduleSnack: () -> Unit,
    onProgramSplitChange: (ProgramSplit) -> Unit,
    onProgramGoalChange: (ProgramGoal) -> Unit,
    onProgramDurationChange: (Int) -> Unit,
    onProgramEquipmentChange: (EquipmentOption) -> Unit,
) {
    MainScaffold(
        uiState = uiState,
        currentTab = currentTab,
        onSelectTab = onSelectTab,
        onDailyLogChange = onDailyLogChange,
        onStartSession = onStartSession,
        onScheduleSnack = onScheduleSnack,
        onProgramSplitChange = onProgramSplitChange,
        onProgramGoalChange = onProgramGoalChange,
        onProgramDurationChange = onProgramDurationChange,
        onProgramEquipmentChange = onProgramEquipmentChange,
    )
}

@Suppress("LongParameterList", "FunctionName")
@Composable
private fun LogSessionRoute(
    uiState: AppUiState,
    onUpdateReps: (String, Int) -> Unit,
    onUpdateWeight: (String, Float) -> Unit,
    onWeightQuickAdjust: (String, Float) -> Unit,
    onUpdateRir: (String, Int) -> Unit,
    onUpdateSeconds: (String, Int) -> Unit,
    onToggleSide: (String) -> Unit,
    onAddSet: (String) -> Unit,
    onCompleteExercise: (String) -> Unit,
    onUpdateRpe: (Int) -> Unit,
    onSaveSession: () -> Unit,
    onScheduleSnack: () -> Unit,
) {
    uiState.sessionDraft?.let {
        LogSessionScreen(
            draft = it,
            onRepsChange = onUpdateReps,
            onWeightChange = onUpdateWeight,
            onWeightDelta = onWeightQuickAdjust,
            onRirChange = onUpdateRir,
            onSecondsChange = onUpdateSeconds,
            onToggleSide = onToggleSide,
            onAddSet = onAddSet,
            onCompleteExercise = onCompleteExercise,
            onRpeChange = onUpdateRpe,
            onSave = onSaveSession,
            onScheduleSnack = onScheduleSnack,
        )
    } ?: loadingScreen()
}

@Suppress("FunctionName")
@Composable
private fun SessionSummaryRoute(
    uiState: AppUiState,
    onDismissSummary: () -> Unit,
) {
    uiState.summary?.let {
        SessionSummaryScreen(summary = it, onDone = onDismissSummary)
    } ?: loadingScreen()
}

@Suppress("LongParameterList", "FunctionName")
@Composable
private fun MainScaffold(
    uiState: AppUiState,
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    onDailyLogChange: (DailyLogEntry) -> Unit,
    onStartSession: () -> Unit,
    onScheduleSnack: () -> Unit,
    onProgramSplitChange: (ProgramSplit) -> Unit,
    onProgramGoalChange: (ProgramGoal) -> Unit,
    onProgramDurationChange: (Int) -> Unit,
    onProgramEquipmentChange: (EquipmentOption) -> Unit,
) {
    Scaffold(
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
                    uiState.today?.let {
                        TodayScreen(
                            state = it,
                            onDailyLogChange = onDailyLogChange,
                            onStartSession = onStartSession,
                            onScheduleSnack = onScheduleSnack,
                        )
                    } ?: loadingScreen()
                AppTab.Train ->
                    uiState.train?.let {
                        TrainScreen(
                            state = it,
                            onProgramSplitChange = onProgramSplitChange,
                            onProgramGoalChange = onProgramGoalChange,
                            onProgramDurationChange = onProgramDurationChange,
                            onProgramEquipmentChange = onProgramEquipmentChange,
                        )
                    } ?: loadingScreen()
                AppTab.Progress,
                AppTab.Learn,
                AppTab.Profile,
                ->
                    TabPlaceholder(name = currentTab.label)
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun TabPlaceholder(name: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "$name surface coming soon")
    }
}

@Composable
private fun loadingScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "Loading...")
    }
}
