package com.sevengates.ui

import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle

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
                    Icon(
                        painter = painterResource(id = tab.iconRes),
                        contentDescription = tab.label,
                    )
                },
                label = {
                    SevenText(
                        text = tab.label,
                        sevenStyle = SevenTextStyle.LabelSmall,
                        color = LocalContentColor.current,
                    )
                },
                modifier = Modifier.testTag("BottomNav-${tab.analyticsId}"),
                alwaysShowLabel = true,
            )
        }
    }
}

private val AppTab.iconRes: Int
    get() =
        when (this) {
            AppTab.Daily -> android.R.drawable.ic_menu_today
            AppTab.Train -> android.R.drawable.ic_menu_compass
            AppTab.Progress -> android.R.drawable.ic_menu_sort_by_size
            AppTab.Learn -> android.R.drawable.ic_menu_info_details
            AppTab.Profile -> android.R.drawable.ic_menu_myplaces
        }
