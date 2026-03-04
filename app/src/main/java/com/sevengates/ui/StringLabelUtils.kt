package com.sevengates.ui

internal fun String.toReadableLabel(): String {
    if (isBlank()) return this

    val isEnumStyleToken =
        contains('_') || (none { it.isLowerCase() } && any { it.isLetter() })

    if (!isEnumStyleToken) return this

    val normalized = lowercase().replace('_', ' ')
    return normalized.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
}
