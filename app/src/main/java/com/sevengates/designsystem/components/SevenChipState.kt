package com.sevengates.designsystem.components

import androidx.compose.runtime.Immutable

@Immutable
data class SevenChipState(
    val selected: Boolean,
    val enabled: Boolean = true,
)
