package com.sevengates

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.sevengates.domain.microdose.EnergyLevel
import com.sevengates.domain.microdose.PainLevel
import com.sevengates.domain.microdose.PainRegion
import com.sevengates.ui.AppTab
import com.sevengates.ui.AppUiState
import com.sevengates.ui.DailyLogEntry
import com.sevengates.ui.LearnScreen
import com.sevengates.ui.ProfileScreen
import com.sevengates.ui.ProfileScreenCallbacks
import com.sevengates.ui.ProgressScreen
import com.sevengates.ui.TodayScreen
import com.sevengates.ui.TrainScreen
import kotlinx.coroutines.launch

@Suppress("FunctionName", "LongParameterList")
@Composable
fun DailyTabContent(
    uiState: AppUiState,
    onDailyLogChange: (DailyLogEntry) -> Unit,
    onMicrodoseReadinessSubmitted: (PainLevel, PainRegion?, EnergyLevel) -> Unit,
    onStartSession: () -> Unit,
    onScheduleSnack: () -> Unit,
    onToggleSnacksExpanded: () -> Unit = {},
    onViewSession: () -> Unit = onStartSession,
    onStartTest: () -> Unit = {},
    onViewWeek: () -> Unit = {},
    onFoundationDrillClick: (com.sevengates.data.FoundationDrill) -> Unit = {},
    onFoundationComplete: () -> Unit = {},
    onFoundationBalanceLog: (leftSeconds: Int, rightSeconds: Int) -> Unit = { _, _ -> },
    onFoundationCarryLog: (weightLbs: Int) -> Unit = {},
    onFoundationRegress: (com.sevengates.data.FoundationCategory) -> Unit = {},
) {
    val today = uiState.today
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    if (today != null) {
        TodayScreen(
            state = today,
            onDailyLogChange = onDailyLogChange,
            onMicrodoseReadinessSubmitted = onMicrodoseReadinessSubmitted,
            onStartSession = onStartSession,
            onScheduleSnack = onScheduleSnack,
            onToggleSnacksExpanded = onToggleSnacksExpanded,
            onViewSession = onViewSession,
            onStartTest = onStartTest,
            onViewWeek = onViewWeek,
            onFoundationDrillClick = onFoundationDrillClick,
            onFoundationComplete = onFoundationComplete,
            onFoundationBalanceLog = onFoundationBalanceLog,
            onFoundationCarryLog = onFoundationCarryLog,
            onFoundationRegress = onFoundationRegress,
            scrollState = scrollState,
            dailyLogOffsetProvider = { offset ->
                coroutineScope.launch {
                    scrollState.animateScrollTo(offset)
                }
            },
        )
    } else {
        loadingScreen()
    }
}

@Suppress("FunctionName")
@Composable
fun TrainTabContent(uiState: AppUiState) {
    val train = uiState.train
    if (train != null) {
        TrainScreen(state = train)
    } else {
        loadingScreen()
    }
}

@Suppress("FunctionName")
@Composable
fun ProgressTabContent(
    uiState: AppUiState,
    currentTab: AppTab,
) {
    val progress = uiState.progress
    if (progress != null) {
        ProgressScreen(state = progress)
    } else {
        TabPlaceholder(name = currentTab.label)
    }
}

@Suppress("FunctionName")
@Composable
fun LearnTabContent(
    uiState: AppUiState,
    onCompleteLesson: (String) -> Unit,
    currentTab: AppTab,
) {
    val learn = uiState.learn
    if (learn != null) {
        LearnScreen(state = learn, onCompleteLesson = onCompleteLesson)
    } else {
        TabPlaceholder(name = currentTab.label)
    }
}

@Suppress("FunctionName")
@Composable
fun ProfileTabContent(
    uiState: AppUiState,
    profileCallbacks: ProfileScreenCallbacks,
) {
    val profileUi = uiState.profileUi
    if (profileUi != null) {
        ProfileScreen(state = profileUi, callbacks = profileCallbacks)
    } else {
        loadingScreen()
    }
}

@Suppress("FunctionName")
@Composable
fun TabPlaceholder(name: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "$name surface coming soon")
    }
}

@Composable
fun loadingScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "Loading...")
    }
}
