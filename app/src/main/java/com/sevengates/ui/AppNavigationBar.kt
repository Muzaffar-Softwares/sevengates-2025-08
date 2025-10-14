package com.sevengates.ui

import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag

@Suppress("FunctionName")
@Composable
fun AppBottomNavigation(
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
) {
    NavigationBar {
        AppTab.values().forEach { tab ->
            NavigationBarItem(
                selected = tab == currentTab,
                onClick = { onSelectTab(tab) },
                icon = {
                    Text(text = tab.label.first().toString())
                },
                label = { Text(text = tab.label) },
                modifier = Modifier.testTag("BottomNav-${tab.analyticsId}"),
                alwaysShowLabel = true,
            )
        }
    }
}
