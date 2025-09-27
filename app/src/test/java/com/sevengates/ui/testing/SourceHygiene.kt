package com.sevengates.ui.testing

import java.io.File

fun assertNoInlineDpOrColors(vararg relativePaths: String) {
    val moduleRoot = File(".").canonicalFile
    val repoRoot = moduleRoot.parentFile ?: moduleRoot
    val violations = mutableMapOf<String, MutableList<String>>()

    val patterns =
        listOf(
            """\.padding\s*\([^)]*\d+\s*\.dp""" to "Inline padding dp literal",
            """\.size(?:In)?\s*\([^)]*\d+\s*\.dp""" to "Inline size dp literal",
            """\.height\s*\([^)]*\d+\s*\.dp""" to "Inline height dp literal",
            """\.width\s*\([^)]*\d+\s*\.dp""" to "Inline width dp literal",
            """Color\s*\(""" to "Inline Color constructor",
            """#[0-9a-fA-F]{6,8}""" to "Inline hex color",
        )

    for (path in relativePaths) {
        val file = File(repoRoot, path)
        val content = file.readText()
        val issues = mutableListOf<String>()
        for ((pattern, message) in patterns) {
            val regex = Regex(pattern)
            if (regex.containsMatchIn(content)) {
                issues += message
            }
        }
        if (issues.isNotEmpty()) {
            violations[path] = issues
        }
    }

    check(violations.isEmpty()) {
        buildString {
            appendLine("Found inline dp or color usage:")
            violations.forEach { (path, issues) ->
                appendLine("- $path")
                issues.distinct().forEach { issue ->
                    appendLine("  * $issue")
                }
            }
        }
    }
}

fun assertIconsHaveContentDescriptions(vararg relativePaths: String) {
    val moduleRoot = File(".").canonicalFile
    val repoRoot = moduleRoot.parentFile ?: moduleRoot
    val violations = mutableMapOf<String, MutableList<String>>()

    val callRegex = Regex("""\b(IconButton|Icon|Image)\s*\(""")

    for (path in relativePaths) {
        val file = File(repoRoot, path)
        val content = file.readText()
        val issues = iconContentDescriptionIssues(content, callRegex)

        if (issues.isNotEmpty()) {
            violations[path] = issues
        }
    }

    check(violations.isEmpty()) {
        buildString {
            appendLine("Missing icon content descriptions:")
            violations.forEach { (path, issues) ->
                appendLine("- $path")
                issues.distinct().forEach { issue ->
                    appendLine("  * $issue")
                }
            }
        }
    }
}

private fun iconContentDescriptionIssues(
    content: String,
    callRegex: Regex,
): MutableList<String> {
    val issues = mutableListOf<String>()
    callRegex.findAll(content).forEach { match ->
        val callStart = match.range.last + 1
        val args = extractArguments(content, callStart)
        val hasContentDescription = Regex("""contentDescription\s*=""").containsMatchIn(args)
        if (!hasContentDescription) {
            issues += "Missing contentDescription in ${match.value.trim()} call"
        } else if (Regex("""contentDescription\s*=\s*[\"']\s*[\"']""").containsMatchIn(args)) {
            issues += "Blank contentDescription in ${match.value.trim()} call"
        }
    }
    return issues
}

private fun extractArguments(
    source: String,
    startIndex: Int,
): String {
    var depth = 1
    var index = startIndex
    while (index < source.length && depth > 0) {
        when (source[index]) {
            '(' -> depth += 1
            ')' -> depth -= 1
        }
        index += 1
    }
    val endIndex = (index - 1).coerceAtMost(source.length)
    return source.substring(startIndex, endIndex)
}
