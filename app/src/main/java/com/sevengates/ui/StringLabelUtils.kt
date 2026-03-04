package com.sevengates.ui

internal fun String.toReadableLabel(): String {
    val isEnumStyleToken =
        contains('_') || (none { it.isLowerCase() } && any { it.isLetter() })
    return when {
        isBlank() -> this
        !isEnumStyleToken -> this
        else -> {
            val normalized = lowercase().replace('_', ' ')
            normalized.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }
    }
}
