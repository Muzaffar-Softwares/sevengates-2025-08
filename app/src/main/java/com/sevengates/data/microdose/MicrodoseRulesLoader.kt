package com.sevengates.data.microdose

import android.content.Context
import com.sevengates.domain.microdose.BaseTargets
import com.sevengates.domain.microdose.ExplainabilityConfig
import com.sevengates.domain.microdose.MicrodoseRulesConfig
import com.sevengates.domain.microdose.MicrodoseTrainingAge
import com.sevengates.domain.microdose.PainRegion
import com.sevengates.domain.microdose.PatternsConfig
import com.sevengates.domain.microdose.ReadinessCondition
import com.sevengates.domain.microdose.ReadinessConfig
import com.sevengates.domain.microdose.ReadinessState
import com.sevengates.domain.microdose.ReadinessStateRule
import com.sevengates.domain.microdose.SessionSelectionConfig
import com.sevengates.domain.microdose.SpacingRules
import com.sevengates.domain.microdose.WeeklyTargetsConfig
import com.sevengates.domain.microdose.Zone5Caps
import com.sevengates.domain.microdose.Zone5Config
import com.sevengates.domain.microdose.Zone5Eligibility
import com.sevengates.domain.microdose.Zone5PatternConfig
import com.sevengates.domain.microdose.Zone5StackingBlocks
import com.sevengates.domain.microdose.Zone5Template
import org.json.JSONArray
import org.json.JSONObject

@Suppress("TooManyFunctions")
class MicrodoseRulesLoader {
    fun loadFromAssets(
        context: Context,
        assetPath: String = DEFAULT_ASSET_PATH,
    ): MicrodoseRulesConfig {
        val json = context.assets.open(assetPath).bufferedReader(Charsets.UTF_8).use { it.readText() }
        return parse(json)
    }

    fun parse(json: String): MicrodoseRulesConfig {
        val root = JSONObject(json)
        val appVersion = root.getString("app_version")
        val readiness = parseReadiness(root.getJSONObject("readiness"))
        val weeklyTargets = parseWeeklyTargets(root.getJSONObject("weekly_targets"))
        val patterns = parsePatterns(root.getJSONObject("patterns"))
        val zone5 = parseZone5(root.getJSONObject("zone5"))
        val sessionSelection = parseSessionSelection(root.getJSONObject("session_selection"))
        val explainability = parseExplainability(root.getJSONObject("explainability"))
        return MicrodoseRulesConfig(
            appVersion = appVersion,
            readiness = readiness,
            weeklyTargets = weeklyTargets,
            patterns = patterns,
            zone5 = zone5,
            sessionSelection = sessionSelection,
            explainability = explainability,
        )
    }

    private fun parseReadiness(obj: JSONObject): ReadinessConfig {
        val stateRules =
            obj.getJSONArray("state_rules").mapObjects { rule ->
                val state = rule.getString("state").toReadinessState()
                val otherwise = rule.optBoolean("otherwise", false)
                val ifAny =
                    rule.optJSONArray("if_any")?.mapObjects { condition ->
                        ReadinessCondition(
                            field = condition.getString("field"),
                            equals = condition.getString("equals"),
                        )
                    } ?: emptyList()
                ReadinessStateRule(
                    state = state,
                    ifAny = ifAny,
                    otherwise = otherwise,
                )
            }
        return ReadinessConfig(stateRules = stateRules)
    }

    private fun parseWeeklyTargets(obj: JSONObject): WeeklyTargetsConfig {
        val byAge =
            obj.getJSONObject("by_training_age")
                .keys()
                .asSequence()
                .associate { key ->
                    val age = key.toTrainingAge()
                    val t = obj.getJSONObject("by_training_age").getJSONObject(key)
                    age to
                        BaseTargets(
                            strength = t.getInt("strength"),
                            zone2 = t.getInt("zone2"),
                            mobility = t.getInt("mobility"),
                        )
                }

        val zone5Defaults =
            obj.getJSONObject("zone5_defaults")
                .keys()
                .asSequence()
                .associate { key ->
                    val age = key.toTrainingAge()
                    age to obj.getJSONObject("zone5_defaults").getInt(key)
                }

        return WeeklyTargetsConfig(
            byTrainingAge = byAge,
            zone5Defaults = zone5Defaults,
            zone5MaxPerWeek = obj.getInt("zone5_max_per_week"),
            rollingWindowDays = obj.getInt("rolling_window_days"),
            minStrengthFloor = obj.optInt("min_strength_floor", 0),
        )
    }

    private fun parsePatterns(obj: JSONObject): PatternsConfig {
        val zone2Range = obj.getJSONObject("zone2").getJSONArray("duration_range").toIntRange()
        val mobilityRange = obj.getJSONObject("mobility_recovery").getJSONArray("duration_range").toIntRange()
        val zone5Pattern = parseZone5Pattern(obj.getJSONObject("zone5"))
        return PatternsConfig(
            zone2DurationRangeMinutes = zone2Range,
            mobilityDurationRangeMinutes = mobilityRange,
            zone5 = zone5Pattern,
        )
    }

    private fun parseZone5Pattern(obj: JSONObject): Zone5PatternConfig {
        val priority = obj.getJSONArray("default_modality_priority").mapStrings()
        val templates =
            obj.getJSONArray("templates").mapObjects { template ->
                val ages =
                    template.getJSONArray("training_age")
                        .mapStrings()
                        .map { it.toTrainingAge() }
                        .toSet()
                Zone5Template(
                    id = template.getString("id"),
                    trainingAges = ages,
                    hardSeconds = template.getInt("hard_seconds"),
                    easySeconds = template.getInt("easy_seconds"),
                    reps = template.getInt("reps"),
                    totalHardSeconds = template.getInt("total_hard_seconds"),
                )
            }
        return Zone5PatternConfig(
            defaultModalityPriority = priority,
            hardIntensityCue = obj.getString("hard_intensity_cue"),
            restIntensityCue = obj.getString("rest_intensity_cue"),
            templates = templates,
        )
    }

    private fun parseZone5(obj: JSONObject): Zone5Config {
        val eligibilityObj = obj.getJSONObject("eligibility")
        val eligibility =
            Zone5Eligibility(
                requireReadinessState = eligibilityObj.getString("require_readiness_state").toReadinessState(),
                minZone2SessionsCompleted = eligibilityObj.getInt("min_zone2_sessions_completed"),
                pauseIfSignificantPain = eligibilityObj.getBoolean("pause_if_significant_pain"),
                blockedIfPainRegionsAny =
                    eligibilityObj.getJSONArray("blocked_if_pain_regions_any")
                        .mapStrings()
                        .map { it.toPainRegion() }
                        .toSet(),
                blockedIfRecentSymptomFlagsAny =
                    eligibilityObj.getJSONArray("blocked_if_recent_symptom_flags_any")
                        .mapStrings()
                        .toSet(),
            )

        val capsObj = obj.getJSONObject("caps")
        val caps =
            Zone5Caps(
                maxSessionsPerRolling7d = capsObj.getInt("max_sessions_per_rolling_7d"),
                minHoursBetweenZone5 = capsObj.getInt("min_hours_between_zone5"),
            )

        val stackingObj = obj.getJSONObject("stacking_blocks")
        val stacking =
            Zone5StackingBlocks(
                blockIfSameDayHas =
                    stackingObj.getJSONArray("block_if_same_day_has")
                        .mapStrings()
                        .toSet(),
            )

        return Zone5Config(
            enabled = obj.getBoolean("enabled"),
            eligibility = eligibility,
            caps = caps,
            stackingBlocks = stacking,
        )
    }

    private fun parseSessionSelection(obj: JSONObject): SessionSelectionConfig {
        val spacing = obj.getJSONObject("spacing_rules")
        return SessionSelectionConfig(
            spacingRules =
                SpacingRules(
                    avoidConsecutiveStrength = spacing.getBoolean("avoid_consecutive_strength"),
                    minHoursBetweenStrength = spacing.getInt("min_hours_between_strength"),
                ),
        )
    }

    private fun parseExplainability(obj: JSONObject): ExplainabilityConfig {
        val templatesObj = obj.getJSONObject("reason_templates")
        val templates =
            templatesObj.keys()
                .asSequence()
                .associateWith { key -> templatesObj.getString(key) }
        return ExplainabilityConfig(reasonTemplates = templates)
    }

    private fun JSONArray.toIntRange(): IntRange {
        require(length() == 2) { "duration_range must have length 2" }
        return getInt(0)..getInt(1)
    }

    private fun String.toTrainingAge(): MicrodoseTrainingAge =
        when (lowercase()) {
            "beginner" -> MicrodoseTrainingAge.BEGINNER
            "intermediate" -> MicrodoseTrainingAge.INTERMEDIATE
            "advanced" -> MicrodoseTrainingAge.ADVANCED
            else -> MicrodoseTrainingAge.INTERMEDIATE
        }

    private fun String.toReadinessState(): ReadinessState =
        when (uppercase()) {
            "GREEN" -> ReadinessState.GREEN
            "YELLOW" -> ReadinessState.YELLOW
            "RED" -> ReadinessState.RED
            else -> ReadinessState.YELLOW
        }

    private fun String.toPainRegion(): PainRegion =
        when (lowercase()) {
            "none" -> PainRegion.NONE
            "knee" -> PainRegion.KNEE
            "ankle_foot" -> PainRegion.ANKLE_FOOT
            "achilles" -> PainRegion.ACHILLES
            "hip" -> PainRegion.HIP
            "low_back" -> PainRegion.LOW_BACK
            "shoulder" -> PainRegion.SHOULDER
            "wrist_elbow" -> PainRegion.WRIST_ELBOW
            "other" -> PainRegion.OTHER
            else -> PainRegion.OTHER
        }

    private inline fun <T> JSONArray.mapObjects(mapper: (JSONObject) -> T): List<T> =
        buildList {
            for (index in 0 until length()) {
                add(mapper(getJSONObject(index)))
            }
        }

    private fun JSONArray.mapStrings(): List<String> =
        buildList {
            for (index in 0 until length()) {
                add(getString(index))
            }
        }

    private companion object {
        private const val DEFAULT_ASSET_PATH = "rules/mvp_rules_v2.json"
    }
}
