@file:Suppress("ktlint:standard:property-naming", "ktlint:standard:function-signature")

package com.sevengates.ui

/** Minimal, user-facing copy for onboarding and core cards. */
object Copy {
    object Onboarding {
        const val title: String = "Personalize your training"
        const val subtitle: String = "Takes under a minute. You can skip anything and fill it later."

        const val ageBand: String = "Age band"
        const val sexAtBirthOptional: String = "Sex at birth (optional)"
        const val height: String = "Height"
        const val weight: String = "Weight"
        const val trainingAge: String = "Training age"
        const val daysPerWeek: String = "Days per week"
        const val equipment: String = "Equipment available"
        const val surfaces: String = "Surfaces you can use"
        const val goalsPriority: String = "Your goal priority"
        const val injuryFlags: String = "Any current irritation? (knee/Achilles/hamstring/back)"
        const val painScale: String = "Pain now and at 24h (0–10)"
        const val cameraConsent: String = "Allow quick camera tests (optional)"

        const val nextWeekPrompt: String = "In week 1 we’ll guide a 3‑min field test, 10‑s pogos, and balance."
        const val ctaContinue: String = "Continue"
    }

    object Cards {
        object PlyoBudget {
            const val title: String = "Plyo Contact Budget"
            const val subtitle: String = "Stay in the safe range; spread higher levels over 2+ days."

            fun tallyText(used: Int, target: Int): String = "$used / $target contacts"

            const val tip: String = "Short, springy contacts beat big jumps. Stop if pain rises."
        }

        object BoneDose {
            const val title: String = "Bone Dose"
            const val subtitle: String = "Light daily impacts support bone health."

            fun tallyText(impacts: Int, goal: Int): String = "$impacts / $goal light impacts today"

            const val tip: String = "Rope, walks, and gentle hops count. Avoid if contraindicated."
        }

        object TendonCheck {
            const val title: String = "Tendon Check"
            const val subtitle: String = "Report 0–10 now, then at 24h and 48h."
            const val now: String = "Pain now (0–10)"
            const val at24h: String = "Pain at 24h (0–10)"
            const val at48h: String = "Pain at 48h (0–10)"
            const val autoAdjust: String = "We’ll step down plyos if pain >3 now or >2 at 48h."
        }

        object Safety {
            const val noStack: String = "Don’t stack L4–L5 plyos with near‑max sprints on the same day."
            const val redFlags: String = "Stop for sharp pain, big asymmetry, or sloppy contacts."
        }

        object FieldTests {
            const val title: String = "Field Tests"
            const val subtitle: String = "Quick monthly checks for pace, strength-endurance, and spring quality."
            const val tip3MinPace: String = "3‑min submax pace: run at talk‑test effort; record avg pace."
            const val tipSitToStand: String = "30s sit‑to‑stand: count controlled reps; stop for knee pain."
            const val tipPogos: String = "10s ankle pogos: count light, quiet contacts; springy not heavy."
        }
    }
}
