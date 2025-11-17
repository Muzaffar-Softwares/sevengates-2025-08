package com.sevengates.designsystem.components

import androidx.compose.runtime.Immutable

@Immutable
data class SevenAccordionState(
    val expanded: Boolean,
    val onExpandChange: (Boolean) -> Unit,
)
