package com.sevengates.ui

import com.sevengates.fixtures.FixtureLoader
import com.sevengates.gates.GateEngine

internal fun buildWeekScorecardStatesFromFixture(path: String): List<GateTileState> {
    val unlocked = unlockedGatesFrom(path)
    return gateTileNames.map { name -> gateTileStateFor(name, unlocked) }
}

private fun unlockedGatesFrom(path: String): Set<String> {
    val loader = FixtureLoader()
    val json = loader.loadText(path)
    val daily =
        json
            .trim()
            .trimStart('[')
            .trimEnd(']')
            .split(',')
            .map { it.trim().toDouble() }
    val engine = GateEngine()
    return engine.evaluate(daily).toSet()
}

private fun gateTileStateFor(
    name: String,
    unlocked: Set<String>,
): GateTileState =
    when (name) {
        "VO2" -> {
            val isUnlocked = name in unlocked
            GateTileState(
                gateName = name,
                status = if (isUnlocked) GateStatus.Unlocked else GateStatus.Locked,
                progress = if (isUnlocked) 0.7f else 0.3f,
                reason =
                    if (isUnlocked) {
                        "ACWR moderate; adequate load"
                    } else {
                        "ACWR not in range or load too low"
                    },
                recommendedSession =
                    if (isUnlocked) {
                        "VO2 intervals"
                    } else {
                        "Hypertrophy base"
                    },
                unlockCriteria = "ACWR between 0.8 and 1.5 and adequate load",
            )
        }
        "Hypertrophy" -> {
            val isSuggested = name in unlocked
            GateTileState(
                gateName = name,
                status = if (isSuggested) GateStatus.Suggested else GateStatus.Unlocked,
                progress = 0.5f,
                reason =
                    if (isSuggested) {
                        "Low ACWR suggests Hypertrophy"
                    } else {
                        "On track"
                    },
                recommendedSession = "Upper body hypertrophy",
                unlockCriteria = "N/A",
            )
        }
        else -> {
            GateTileState(
                gateName = name,
                status = GateStatus.Unlocked,
                progress = 0.5f,
                reason = "On track",
                recommendedSession = "$name session",
                unlockCriteria = "N/A",
            )
        }
    }

private val gateTileNames =
    listOf(
        "Strength",
        "Hypertrophy",
        "Power",
        "Zone 2",
        "VO2",
        "Max Speed",
        "Speed Endurance",
    )
