@file:Suppress("ktlint:standard:property-naming", "ktlint:standard:function-signature")

package com.sevengates.ui

/** Minimal, user-facing copy for onboarding and core cards. */
object Copy {
    /** Copy for the Foundation stability routine block. */
    object Foundation {
        const val title: String = "TODAY'S PRIMER"

        val taglines: List<String> =
            listOf(
                "Three quick drills to help you move better today",
                "Low-friction prep for steadier, safer training",
                "Build confidence in the patterns that carry into real life",
                "Small prep now makes the main session feel smoother",
                "A little control work up front keeps training more sustainable",
                "Move well first, then load it",
                "Consistency beats intensity over time",
            )

        /**
         * Returns a tagline for the given epochDay using modulo rotation.
         * Ensures deterministic rotation through the pool.
         */
        fun taglineForDay(epochDay: Long): String = taglines[(epochDay % taglines.size).toInt()]

        const val completeButton: String = "Complete primer"
        const val streakLabel: String = "day streak"
        const val balancePromptTitle: String = "Log Balance Performance"
        const val balanceLeftLabel: String = "Left leg (seconds)"
        const val balanceRightLabel: String = "Right leg (seconds)"
        const val balanceSaveButton: String = "Save"
        const val balanceCancelButton: String = "Cancel"

        // Carry log dialog copy
        const val carryPromptTitle: String = "Log Carry Weight"
        const val carryWeightLabel: String = "Total weight (lbs)"
        const val carryGuidanceHint: String =
            "Foundation carries use lighter weights than workout carries. " +
                "Start with 10-15% of your body weight total."
        const val carrySaveButton: String = "Save"
        const val carryCancelButton: String = "Cancel"

        // Regress level dialog copy
        const val regressDialogTitle: String = "Regress Level"
        const val regressDialogConfirm: String = "Regress"
        const val regressDialogCancel: String = "Cancel"

        /**
         * Returns the regress dialog message for a given category and level.
         */
        fun regressDialogMessage(categoryName: String, currentLevel: Int): String =
            if (currentLevel > 1) {
                "Move $categoryName from Level $currentLevel to Level ${currentLevel - 1}? " +
                    "Your progress counter will reset."
            } else {
                "$categoryName is already at Level 1."
            }
    }

    object Onboarding {
        const val title: String = "Personalize your training"
        const val intro: String =
            "Three quick steps dial in your time, available gear, and how your body feels. " +
                "We will keep adapting as things change."

        /** Hero screen copy for value proposition and time commitment. */
        object Hero {
            const val valueProposition: String =
                "Most fitness apps train you for now. VitalArc trains you for the next several decades. " +
                    "Built on the Seven Domains Framework, it helps you imagine yourself at 100 - hiking with " +
                    "great-grandchildren, volunteering in your community, and rising from the floor with ease. " +
                    "Every session you do today is an investment in that future."
            const val timeCommitment: String =
                "Just 20-60 minutes, 3-4 times per week. That's less than 2% of your week " +
                    "invested in the next several decades of your life."
            const val whatsNext: String =
                "You'll tell us about yourself, choose your longevity goals, " +
                    "and set up your equipment. Then we'll show you a personalized plan before you begin."
            const val ctaStart: String = "Get started"
        }

        /** Decathlon goal selection screen copy. */
        object Decathlon {
            const val headline: String = "Your Centenarian Decathlon"
            const val subheadline: String =
                "What do you want to be able to do at age 100? Select at least 3 goals that matter to you. " +
                    "We'll build your training around these capabilities."
            const val minimumGoalsHint: String = "Select at least 3 goals to continue"
            const val addCustomLabel: String = "Add your own goal"
            const val addCustomPlaceholder: String = "e.g., Play basketball for an hour"
            const val ctaContinue: String = "Continue"
        }

        /** Baseline fitness assessment screen copy. */
        object Baseline {
            const val headline: String = "Quick Fitness Check"
            const val subheadline: String =
                "Answer a few questions so we can personalize your starting point. " +
                    "You can skip this and assess later."
            const val vo2Question: String = "How would you describe your walking/jogging ability?"
            const val balanceQuestion: String = "Can you stand on one leg for 30 seconds?"
            const val gripQuestion: String = "Can you open a jar without assistance?"
            const val floorRiseQuestion: String = "Can you get up from the floor without using your hands?"
            const val skipLabel: String = "Skip for now"
            const val ctaContinue: String = "Continue"
        }

        /** Equipment and session length screen copy. */
        object Equipment {
            const val headline: String = "Your Equipment & Time"
            const val sessionHeader: String = "Default session length"
            const val sessionTip: String =
                "Choose your typical session length. You can adjust before each workout."
            const val equipmentHeader: String = "Available equipment"
            const val equipmentTip: String =
                "Select all equipment you have access to. We'll recommend exercises based on your gear."
            const val customOptionLabel: String = "Custom setup"
            const val customOptionDescription: String =
                "Pick the exact gear you have so recommendations match your setup."
            const val customSelectionSummary: String = "%d items selected"
            const val customSelectionCta: String = "Choose specific equipment"
            const val customSelectionHide: String = "Hide custom equipment"
            const val fullGymOption: String = "I have access to a full commercial gym"
            const val ctaContinue: String = "Continue"
        }

        /** Safety and movement snacks screen copy. */
        object Safety {
            const val headline: String = "Safety & Daily Movement"
            const val cautionHeader: String = "Safety mode"
            const val cautionDescription: String =
                "Enable if you have any current discomfort or concerns. " +
                    "We'll prioritize low-impact options."
            const val snackHeader: String = "Movement snacks"
            const val snackDescription: String =
                "Get gentle reminders throughout the day to stand up and move. " +
                    "Default hours: 9:00-18:00."
            const val ctaContinue: String = "Continue"
        }

        /** Plan preview screen copy. */
        object PlanPreview {
            const val headline: String = "Your Personalized Plan"
            const val subheadline: String =
                "Based on your goals and equipment, here's how we'll train you for your 100-year life."
            const val goalsSection: String = "Your Decathlon Goals"
            const val focusSection: String = "Training Focus"
            const val ctaStart: String = "Start Training"
        }

        /** Today preview screen copy (legacy, kept for compatibility). */
        object TodayPreview {
            const val headline: String = "Your personalized plan is ready"
            const val subheadline: String =
                "Here's what your first week looks like. Tap 'Commit & Continue' to begin your journey."
            const val milestoneLabel: String = "24-week milestone markers"
            const val milestoneDescription: String =
                "We'll track your progress across strength, mobility, and capacity. " +
                    "Expect noticeable improvements by week 8."
            const val ctaCommit: String = "Commit & Continue"
        }

        object Progress {
            const val totalSteps: Int = 4
            private val titles =
                mapOf(
                    0 to "Welcome",
                    1 to "Session length",
                    2 to "Gear setup",
                    3 to "Safety check",
                    4 to "Movement snacks",
                )
            const val completeLabel: String = "All steps complete"
            const val heroLabel: String = "Step 0 of 4 - Welcome"

            fun stepTitle(step: Int): String = titles[step] ?: ""

            fun stepLabel(
                step: Int,
                total: Int = totalSteps,
            ): String {
                val title = stepTitle(step)
                return if (title.isBlank()) {
                    "Step $step of $total"
                } else {
                    "Step $step of $total - $title"
                }
            }

            fun currentLabel(
                equipmentConfirmed: Boolean,
                cautionAcknowledged: Boolean,
                total: Int = totalSteps,
            ): String =
                when {
                    cautionAcknowledged -> completeLabel
                    equipmentConfirmed -> stepLabel(step = 3, total = total)
                    else -> stepLabel(step = 2, total = total)
                }
        }

        const val sessionHeader: String = "Choose your session length"
        const val sessionTip: String =
            "30 minutes balances strength, capacity, and recovery. Adjust it to match your week."
        const val equipmentHeader: String =
            "Let us know the gear you can reach"
        const val equipmentTip: String =
            "Pick the option you can rely on most days. We bias unilateral or tempo work " +
                "when equipment is limited."
        const val equipmentAdvancedCta: String = "Show more gear"
        const val equipmentAdvancedDismiss: String = "Hide advanced gear"
        const val cautionHeader: String = "Safety check"
        private const val cautionBodyOff: String =
            "Toggle safety mode if anything feels cranky. We will dial back plyos for 48 hours " +
                "and spotlight low-impact options."
        private const val cautionBodyOn: String =
            "Safety mode is on. Today's plan swaps in low-impact plyos, isometrics, and extra warm-up " +
                "so you can keep momentum without flare ups."
        private const val cautionHelpOff: String =
            "Not sure? Leave it off for now - you can adjust any day from the Today screen."
        private const val cautionHelpOn: String =
            "We will check back tomorrow. Turn safety mode off once things feel calm again."

        const val cautionAlternativesTitle: String = "Try these while safety mode is on:"
        val cautionAlternatives: List<String> =
            listOf(
                "Choose the low-impact session path on the Today screen.",
                "Swap jump contacts for slow tempo or isometric holds.",
                "Add a 10-minute walk or Zone 2 ride in place of max-speed work.",
            )

        fun cautionBody(enabled: Boolean): String = if (enabled) cautionBodyOn else cautionBodyOff

        fun cautionHelp(enabled: Boolean): String = if (enabled) cautionHelpOn else cautionHelpOff

        const val ctaContinue: String = "Continue"

        // Movement snack onboarding
        const val snackHeader: String = "Movement snacks"
        const val snackBody: String =
            "Get a gentle nudge to stand up and move. We’ll remind you during the day; " +
                "you can fine‑tune hours later in Settings."
        const val snackTip: String = "Default active hours: 9:00–18:00"
    }

    object Cards {
        object PlyoBudget {
            const val title: String = "Plyo Contact Budget"
            const val subtitle: String = "Stay in the safe range; spread higher levels over two or more days."

            fun tallyText(used: Int, target: Int): String = "$used / $target contacts"

            const val tip: String =
                "Short, springy contacts beat big jumps. Stop if pain rises " +
                    "and we will suggest swaps."
            const val whyItMatters: String = "Why it matters"
            const val safetyTooltip: String =
                "Staying inside the budget keeps tendons fresh. When you run out " +
                    "we cue more Zone 2 or isometrics until you reset."
        }

        object BoneDose {
            const val title: String = "Bone Dose"
            const val subtitle: String = "Light daily impacts support bone health."

            fun tallyText(impacts: Int, goal: Int): String = "$impacts / $goal light impacts today"

            const val tip: String = "Rope, walks, and gentle hops count. Avoid if contraindicated."
        }

        object TendonCheck {
            const val title: String = "Tendon Check"
            const val subtitle: String = "Report 0-10 now, then at 24h and 48h."
            const val now: String = "Pain now (0-10)"
            const val at24h: String = "Pain at 24h (0-10)"
            const val at48h: String = "Pain at 48h (0-10)"
            const val autoAdjust: String = "We will step down plyos if pain is above 3 now or above 2 at 48h."
        }

        object Safety {
            const val noStack: String =
                "Skip stacking Level 4-5 plyos with near-max sprints today. Safety mode will cue swaps to " +
                    "low-impact plyos or isometrics so you keep the streak alive."
            const val redFlags: String =
                "Stop for sharp pain, big asymmetry, or sloppy contacts. Trade today's jumps for low-impact " +
                    "plyos, isometrics, or a relaxed Zone 2 session instead."
            const val reassurance: String =
                "Need to move? Pick the low-impact or Zone 2 option - " +
                    "we will bring back higher impact once you are ready."
            const val lowImpactSwap: String =
                "Today's plan emphasises slow-tempo strength, isometric holds, and Zone 2 " +
                    "so you stay moving without flare ups."
        }

        object FieldTests {
            const val title: String = "Field Tests"
            const val subtitle: String = "Quick monthly checks for pace, strength-endurance, and spring quality."
            const val tip3MinPace: String = "3-min submax pace: run at talk-test effort; record average pace."
            const val tipSitToStand: String = "30s sit-to-stand: count controlled reps; stop for knee pain."
            const val tipPogos: String = "10s ankle pogos: count light, quiet contacts; stay springy, not heavy."
        }
    }
}
