package com.sevengates.ui

internal fun String.toReadableLabel(): String {
    val normalized = lowercase().replace('_', ' ')
    return normalized.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
}
