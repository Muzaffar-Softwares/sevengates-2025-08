package com.sevengates.gates

import com.sevengates.domain.AcwrCalculator
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/**
 * Plans tendon/ligament exposure blocks for the upcoming week.
 */
internal class TendonExposurePlanner(
    private val library: TendonExposureLibrary = TendonExposureLibrary.default(),
) {
    fun planWeek(context: TendonExposureContext): TendonExposurePlan {
        val gatingFlags = mutableSetOf<TendonGateFlag>()
        val ratio = AcwrCalculator.compute(context.acwrWindow28)
        val baseline = context.lastProgression ?: library.defaultProgression(context.profile)
        var progression = baseline
        var exposuresTarget = library.weeklyExposureTarget(context.profile).coerceIn(2, 3)

        if (context.targetDeload) {
            exposuresTarget = 2
            gatingFlags.add(TendonGateFlag.DELOAD)
        }

        if (ratio > 1.3) {
            exposuresTarget = minOf(exposuresTarget, 2)
            gatingFlags.add(TendonGateFlag.ACWR_HIGH)
        }

        when (context.readiness) {
            TendonReadiness.GREEN -> {
                // Nothing
            }
            TendonReadiness.YELLOW -> {
                exposuresTarget = minOf(exposuresTarget, 2)
            }
            TendonReadiness.RED -> {
                exposuresTarget = minOf(exposuresTarget, 2)
                gatingFlags.add(TendonGateFlag.READINESS_RED)
            }
        }

        val painHigh = context.painNow > 3 || context.pain48h > 2
        val shouldAdvanceProgression =
            context.readiness == TendonReadiness.GREEN &&
                !context.targetDeload &&
                ratio <= 1.2 &&
                context.lastProgression != null
        if (painHigh) {
            exposuresTarget = minOf(exposuresTarget, 2)
            gatingFlags.add(TendonGateFlag.PAIN_HIGH)
            progression = library.regressPhase(progression)
        } else if (shouldAdvanceProgression) {
            progression = library.advance(progression) ?: progression
        }

        val template = library.templateFor(progression)
        val exposures =
            scheduleExposures(context.weekStart, exposuresTarget)
                .map { date ->
                    ScheduledTendonExposure(
                        date = date,
                        templateId = template.id,
                        drillName = template.name,
                        focus = template.focus,
                        prescription = template.prescription,
                        coachingNotes = template.coachingNotes,
                    )
                }

        return TendonExposurePlan(
            exposures = exposures,
            gatingFlags = gatingFlags,
            activeProgression = progression,
        )
    }

    private fun scheduleExposures(
        weekStart: LocalDate,
        count: Int,
    ): List<LocalDate> {
        val offsets =
            when (count) {
                3 -> listOf(0L, 3L, 5L)
                else -> listOf(0L, 3L)
            }
        return offsets.take(count).map { offset -> weekStart.plusDays(offset) }
    }
}

enum class TendonPhase { ISOMETRICS, SLOW_ECCENTRICS, LOW_IMPACT_PLYOS }

enum class TendonReadiness { GREEN, YELLOW, RED }

enum class TendonGateFlag { PAIN_HIGH, READINESS_RED, ACWR_HIGH, DELOAD }

data class TendonProgression(
    val phase: TendonPhase,
    val step: Int,
)

data class TendonExposureContext(
    val weekStart: LocalDate,
    val profile: UserProfile,
    val acwrWindow28: List<Double>,
    val readiness: TendonReadiness,
    val painNow: Int,
    val pain48h: Int,
    val targetDeload: Boolean,
    val lastProgression: TendonProgression?,
)

data class ScheduledTendonExposure(
    val date: LocalDate,
    val templateId: String,
    val drillName: String,
    val focus: String,
    val prescription: String,
    val coachingNotes: String,
)

data class TendonExposurePlan(
    val exposures: List<ScheduledTendonExposure>,
    val gatingFlags: Set<TendonGateFlag>,
    val activeProgression: TendonProgression,
)

internal class TendonExposureLibrary private constructor(
    private val phases: List<Phase>,
    private val defaults: ProfileDefaults,
) {
    data class Template(
        val id: String,
        val name: String,
        val focus: String,
        val prescription: String,
        val coachingNotes: String,
    )

    data class Phase(
        val phase: TendonPhase,
        val label: String,
        val summary: String,
        val steps: List<Template>,
    )

    data class ProfileDefault(
        val progression: TendonProgression,
        val weeklyExposures: Int,
    )

    data class ProfileDefaults(
        val general: ProfileDefault,
        val menopauseOr50Plus: ProfileDefault,
        val returningFromLayoff: ProfileDefault,
    )

    fun defaultProgression(profile: UserProfile): TendonProgression = profileDefaultsFor(profile).progression

    fun weeklyExposureTarget(profile: UserProfile): Int = profileDefaultsFor(profile).weeklyExposures

    private fun profileDefaultsFor(profile: UserProfile): ProfileDefault =
        when {
            profile.menopauseOr50Plus -> defaults.menopauseOr50Plus
            profile.returningFromLayoff -> defaults.returningFromLayoff
            else -> defaults.general
        }

    fun templateFor(progression: TendonProgression): Template {
        val phase = phases.first { it.phase == progression.phase }
        return phase.steps.getOrElse(progression.step) { phase.steps.last() }
    }

    fun advance(current: TendonProgression): TendonProgression? {
        val phaseIndex = phases.indexOfFirst { it.phase == current.phase }
        if (phaseIndex == -1) return null

        val phase = phases[phaseIndex]
        val nextStep = current.step + 1
        return if (nextStep < phase.steps.size) {
            TendonProgression(phase.phase, nextStep)
        } else {
            phases.getOrNull(phaseIndex + 1)?.let { TendonProgression(it.phase, 0) }
        }
    }

    fun regressPhase(current: TendonProgression): TendonProgression {
        val phaseIndex = phases.indexOfFirst { it.phase == current.phase }
        if (phaseIndex <= 0) {
            return TendonProgression(TendonPhase.ISOMETRICS, 0)
        }
        val prevPhase = phases[phaseIndex - 1]
        return TendonProgression(prevPhase.phase, 0)
    }

    fun exportCatalog(): String {
        val phasesArray = JSONArray()
        phases.forEach { phase ->
            val stepsArray = JSONArray()
            phase.steps.forEach { template ->
                stepsArray.put(
                    JSONObject()
                        .put("id", template.id)
                        .put("name", template.name)
                        .put("focus", template.focus)
                        .put("prescription", template.prescription)
                        .put("coachingNotes", template.coachingNotes),
                )
            }
            phasesArray.put(
                JSONObject()
                    .put("id", phase.phase.name)
                    .put("label", phase.label)
                    .put("summary", phase.summary)
                    .put("steps", stepsArray),
            )
        }

        val defaultsObject =
            JSONObject()
                .put("general", profileDefaultToJson(defaults.general))
                .put("menopauseOr50Plus", profileDefaultToJson(defaults.menopauseOr50Plus))
                .put("returningFromLayoff", profileDefaultToJson(defaults.returningFromLayoff))

        val root =
            JSONObject()
                .put("phases", phasesArray)
                .put("profileDefaults", defaultsObject)
        return root.toString(2)
    }

    private fun profileDefaultToJson(default: ProfileDefault): JSONObject {
        return JSONObject()
            .put("phase", default.progression.phase.name)
            .put("step", default.progression.step)
            .put("weeklyExposures", default.weeklyExposures)
    }

    companion object {
        fun default(): TendonExposureLibrary =
            TendonExposureLibrary(
                phases = defaultPhases(),
                defaults = defaultProfileDefaults(),
            )

        private fun defaultPhases(): List<Phase> =
            listOf(
                isometricsPhase(),
                slowEccentricsPhase(),
                lowImpactPlyosPhase(),
            )

        private fun isometricsPhase(): Phase =
            Phase(
                phase = TendonPhase.ISOMETRICS,
                label = "Isometric Capacity",
                summary = "Build stiffness safely with long-lever holds before adding velocity.",
                steps =
                    listOf(
                        Template(
                            id = "iso_midfoot_hold",
                            name = "Midfoot Isometric Hold",
                            focus = "Long-lever holds to prime patellar and Achilles tendons.",
                            prescription = "3-5 x 45s per leg, 2 min rest",
                            coachingNotes = "Push into midfoot, stay tall, discomfort ≤3/10 is acceptable.",
                        ),
                        Template(
                            id = "iso_split_squat",
                            name = "Split Squat Iso",
                            focus = "45° knee angle to build shared quad/tendon tolerance.",
                            prescription = "3-4 x 40s per leg, add slight load only when pain-free",
                            coachingNotes = "Drive front heel, maintain pelvis level, stop for sharp pain.",
                        ),
                    ),
            )

        private fun slowEccentricsPhase(): Phase =
            Phase(
                phase = TendonPhase.SLOW_ECCENTRICS,
                label = "Slow Tempo Eccentrics",
                summary = "Increase tissue capacity with long tempo eccentrics before reactive work.",
                steps =
                    listOf(
                        Template(
                            id = "slow_split_squat",
                            name = "4-2 Split Squat",
                            focus = "Controlled descent, light concentric to bias tendon remodeling.",
                            prescription = "3 x 8 per leg @ 4-2-1 tempo, RPE 6-7",
                            coachingNotes = "Keep torso tall, weight midfoot, pain stops at 3/10.",
                        ),
                        Template(
                            id = "slow_calf_raise",
                            name = "5-1 Calf Raise",
                            focus = "Single-leg calf eccentrics with slow lowering.",
                            prescription = "3 x 10 per leg with top pause, hold load only when pain-free",
                            coachingNotes = "Lower for 5s, pause 1s top, avoid bouncing.",
                        ),
                    ),
            )

        private fun lowImpactPlyosPhase(): Phase =
            Phase(
                phase = TendonPhase.LOW_IMPACT_PLYOS,
                label = "Low-Impact Plyometrics",
                summary = "Reintroduce fast stretch-shortening with low contacts and long recovery.",
                steps =
                    listOf(
                        Template(
                            id = "ankle_line_hops",
                            name = "Low Line Hops",
                            focus = "Low amplitude, stiff contacts focusing on rhythm.",
                            prescription = "3 x 15 contacts per leg, rest ≥90s",
                            coachingNotes = "Quiet landings, hips stacked, stop if contacts feel heavy.",
                        ),
                        Template(
                            id = "ankle_pogos",
                            name = "Ankle Pogos",
                            focus = "Elastic pogo jumps staying under 40 contacts per leg.",
                            prescription = "3 x 12-15 contacts per leg, rest 2 min",
                            coachingNotes =
                                "Keep knees soft, bounce from ankles, avoid pairing with L4-L5 plyos.",
                        ),
                    ),
            )

        private fun defaultProfileDefaults(): ProfileDefaults =
            ProfileDefaults(
                general =
                    ProfileDefault(
                        progression = TendonProgression(TendonPhase.ISOMETRICS, step = 0),
                        weeklyExposures = 3,
                    ),
                menopauseOr50Plus =
                    ProfileDefault(
                        progression = TendonProgression(TendonPhase.ISOMETRICS, step = 0),
                        weeklyExposures = 2,
                    ),
                returningFromLayoff =
                    ProfileDefault(
                        progression = TendonProgression(TendonPhase.ISOMETRICS, step = 0),
                        weeklyExposures = 2,
                    ),
            )

        fun fromJson(json: String): TendonExposureLibrary {
            val root = JSONObject(json)
            val phasesArray = root.getJSONArray("phases")
            val phases =
                List(phasesArray.length()) { index ->
                    val phaseObject = phasesArray.getJSONObject(index)
                    val stepsArray = phaseObject.getJSONArray("steps")
                    val steps =
                        List(stepsArray.length()) { stepIndex ->
                            val step = stepsArray.getJSONObject(stepIndex)
                            Template(
                                id = step.getString("id"),
                                name = step.getString("name"),
                                focus = step.getString("focus"),
                                prescription = step.getString("prescription"),
                                coachingNotes = step.getString("coachingNotes"),
                            )
                        }
                    Phase(
                        phase = TendonPhase.valueOf(phaseObject.getString("id")),
                        label = phaseObject.getString("label"),
                        summary = phaseObject.getString("summary"),
                        steps = steps,
                    )
                }

            val defaultsObject = root.getJSONObject("profileDefaults")
            val defaults =
                ProfileDefaults(
                    general = profileDefaultFromJson(defaultsObject.getJSONObject("general")),
                    menopauseOr50Plus = profileDefaultFromJson(defaultsObject.getJSONObject("menopauseOr50Plus")),
                    returningFromLayoff = profileDefaultFromJson(defaultsObject.getJSONObject("returningFromLayoff")),
                )
            return TendonExposureLibrary(phases, defaults)
        }

        private fun profileDefaultFromJson(obj: JSONObject): ProfileDefault {
            val phase = TendonPhase.valueOf(obj.getString("phase"))
            val step = obj.getInt("step")
            val exposures = obj.optInt("weeklyExposures", 3)
            return ProfileDefault(TendonProgression(phase, step), exposures)
        }
    }
}
