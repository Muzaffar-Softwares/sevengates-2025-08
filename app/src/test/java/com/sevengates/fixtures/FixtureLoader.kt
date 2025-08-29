package com.sevengates.fixtures

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import kotlin.io.path.isRegularFile

class FixtureLoader {
    private val baseCandidates: List<Path> =
        listOf(
            Paths.get("app/tests/fixtures"),
            Paths.get("tests/fixtures"),
        )

    fun loadText(relativePath: String): String {
        val normalized = Paths.get(relativePath).normalize()
        require(!normalized.isAbsolute) { "relativePath must be relative" }

        val resolvedFile =
            baseCandidates
                .map { base -> base.resolve(normalized) }
                .firstOrNull { candidate -> candidate.isRegularFile() }
                ?: throw IllegalArgumentException("Fixture not found: $relativePath")

        val bytes = Files.readAllBytes(resolvedFile)
        return String(bytes, Charsets.UTF_8)
    }
}
