package com.sevengates.ui.components

import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.sevengates.R
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("FunctionName")
@Composable
fun BackTopAppBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    navigationTestTag: String = "Screen-Back",
) {
    CenterAlignedTopAppBar(
        modifier = modifier,
        colors =
            TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = SevenTheme.colors.surface,
                navigationIconContentColor = SevenTheme.colors.onSurface,
                titleContentColor = SevenTheme.colors.onSurface,
            ),
        title = { SevenText(text = title, sevenStyle = SevenTextStyle.HeadlineMedium) },
        navigationIcon = {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag(navigationTestTag),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = "Back",
                    tint = SevenTheme.colors.onSurface,
                    modifier = Modifier.testTag("$navigationTestTag-Icon"),
                )
            }
        },
    )
}
