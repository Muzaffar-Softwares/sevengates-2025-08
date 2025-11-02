package com.sevengates.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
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
        title = { SevenText(text = title, sevenStyle = SevenTextStyle.HeadlineMedium) },
        navigationIcon = {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag(navigationTestTag),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                )
            }
        },
    )
}
