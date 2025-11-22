package com.sevengates.repository

import com.sevengates.domain.Persona

/**
 * Onboarding flow steps for persona-aware copy selection.
 */
enum class OnboardingStep {
    HERO,
    PERSONA_SELECTION,
    SESSION_LENGTH,
    EQUIPMENT,
    SAFETY_BASELINE,
    CALIBRATION,
    TODAY_PREVIEW,
}

/**
 * Safety flags that trigger warnings and alternative recommendations.
 */
enum class SafetyFlag {
    PLYO_BUDGET_EXCEEDED,
    HIGH_ACWR,
    INSUFFICIENT_SLEEP,
    PAIN_REPORTED,
    CONSECUTIVE_HIGH_RPE,
}

/**
 * Context for generating personalized coach notes.
 */
data class CoachNoteContext(
    val weeklyCompliance: Float,
    val readinessStreak: Int,
    val recentDeviations: Int,
    val plyoBudgetUtilization: Float,
)

/**
 * Alternative action recommendation for safety warnings.
 */
data class Alternative(
    val name: String,
    val description: String,
)

/**
 * Safety message with warning, rationale, and alternatives.
 */
data class SafetyMessage(
    val warning: String,
    val rationale: String,
    val alternatives: List<Alternative>,
)

/**
 * Repository for persona-aware copy and contextual guidance.
 * Requirements: 8.1, 8.2, 8.3, 8.4, 8.5
 */
@Suppress("TooManyFunctions", "LongMethod")
class ContentRepository {
    /**
     * Returns persona-specific copy for onboarding steps.
     * Requirement 8.1: Persona-Aware Copy Infrastructure
     * Requirement 8.4: Surface credibility signals for Performance Seeker
     * Requirement 8.5: Use reassurance-first copy for Active Older Adult
     */
    fun getOnboardingCopy(
        persona: Persona,
        step: OnboardingStep,
    ): String =
        when (persona) {
            Persona.PERFORMANCE_SEEKER -> getPerformanceSeekerOnboardingCopy(step)
            Persona.ACTIVE_OLDER_ADULT -> getActiveOlderAdultOnboardingCopy(step)
            Persona.LONGEVITY_ENTHUSIAST -> getLongevityEnthusiastOnboardingCopy(step)
        }

    /**
     * Returns persona-specific safety messages with alternatives.
     * Requirement 8.3: Provide Copy variant system
     * Requirement 8.4: Surface credibility signals for Performance Seeker
     * Requirement 8.5: Use reassurance-first copy for Active Older Adult
     */
    fun getSafetyMessage(
        flag: SafetyFlag,
        persona: Persona,
    ): SafetyMessage =
        when (persona) {
            Persona.PERFORMANCE_SEEKER -> getPerformanceSeekerSafetyMessage(flag)
            Persona.ACTIVE_OLDER_ADULT -> getActiveOlderAdultSafetyMessage(flag)
            Persona.LONGEVITY_ENTHUSIAST -> getLongevityEnthusiastSafetyMessage(flag)
        }

    /**
     * Returns context-appropriate coach notes based on user behavior.
     * Requirement 8.1: Persona-Aware Copy Infrastructure
     * Requirement 8.3: Provide Copy variant system
     */
    fun getCoachNote(
        context: CoachNoteContext,
        persona: Persona,
    ): String =
        when (persona) {
            Persona.PERFORMANCE_SEEKER -> getPerformanceSeekerCoachNote(context)
            Persona.ACTIVE_OLDER_ADULT -> getActiveOlderAdultCoachNote(context)
            Persona.LONGEVITY_ENTHUSIAST -> getLongevityEnthusiastCoachNote(context)
        }

    // Performance Seeker Copy - Credibility-focused, data-driven
    private fun getPerformanceSeekerOnboardingCopy(step: OnboardingStep): String =
        when (step) {
            OnboardingStep.HERO ->
                "Evidence-based training for measurable performance gains. " +
                    "research shows that structured longevity training improves VO₂ max, " +
                    "strength, and mobility while reducing injury risk."
            OnboardingStep.PERSONA_SELECTION ->
                "Select your training focus to optimize your program based on proven protocols."
            OnboardingStep.SESSION_LENGTH ->
                "research indicates 30-minute sessions provide optimal stimulus-to-fatigue ratio. " +
                    "data from thousands of athletes shows this duration maximizes adaptation " +
                    "while minimizing overtraining risk."
            OnboardingStep.EQUIPMENT ->
                "Equipment selection impacts exercise variety and progressive overload potential. " +
                    "evidence supports minimal equipment for sustainable training."
            OnboardingStep.SAFETY_BASELINE ->
                "Safety protocols are based on injury prevention research and load management data. " +
                    "These guardrails protect your training capacity."
            OnboardingStep.CALIBRATION ->
                "Calibration establishes your baseline for data-driven progression. " +
                    "Accurate assessment enables precise load management."
            OnboardingStep.TODAY_PREVIEW ->
                "Your personalized dashboard integrates readiness data, " +
                    "workload metrics, and evidence-based recommendations."
        }

    private fun getPerformanceSeekerSafetyMessage(flag: SafetyFlag): SafetyMessage =
        when (flag) {
            SafetyFlag.PLYO_BUDGET_EXCEEDED ->
                SafetyMessage(
                    warning = "Plyometric volume cap reached for tendon protection",
                    rationale =
                        "Tendon load capacity research shows that exceeding weekly contact " +
                            "volume increases injury risk. Your current load approaches the safe threshold.",
                    alternatives =
                        listOf(
                            Alternative(
                                name = "Low-impact plyometrics",
                                description =
                                    "Reduced ground reaction force exercises that maintain " +
                                        "power development with lower tendon stress",
                            ),
                            Alternative(
                                name = "Strength-focused session",
                                description =
                                    "Heavy resistance training maintains power output " +
                                        "while allowing tendon recovery",
                            ),
                            Alternative(
                                name = "Mobility and recovery",
                                description =
                                    "Active recovery supports adaptation and prepares " +
                                        "for next training block",
                            ),
                        ),
                )
            SafetyFlag.HIGH_ACWR ->
                SafetyMessage(
                    warning = "Acute workload spike detected",
                    rationale =
                        "ACWR research demonstrates that ratios >1.5 correlate with " +
                            "increased injury risk. Your current ratio suggests load reduction.",
                    alternatives =
                        listOf(
                            Alternative(
                                name = "Reduced volume session",
                                description = "Maintain intensity while reducing total work to manage fatigue",
                            ),
                            Alternative(
                                name = "Active recovery",
                                description = "Low-intensity movement supports recovery while maintaining habit",
                            ),
                        ),
                )
            SafetyFlag.INSUFFICIENT_SLEEP ->
                SafetyMessage(
                    warning = "Sleep debt impacts recovery capacity",
                    rationale =
                        "Sleep research shows that <7 hours impairs adaptation and " +
                            "increases injury risk. Recovery is compromised.",
                    alternatives =
                        listOf(
                            Alternative(
                                name = "Reduced intensity",
                                description = "Lower RPE targets protect recovery while maintaining movement",
                            ),
                            Alternative(
                                name = "Skill practice",
                                description = "Technical work with minimal fatigue accumulation",
                            ),
                        ),
                )
            SafetyFlag.PAIN_REPORTED ->
                SafetyMessage(
                    warning = "Pain signal requires assessment",
                    rationale =
                        "Pain indicates tissue stress that requires evaluation. " +
                            "Training through pain increases injury severity.",
                    alternatives =
                        listOf(
                            Alternative(
                                name = "Pain-free alternatives",
                                description = "Modified exercises that avoid painful ranges",
                            ),
                            Alternative(
                                name = "Rest and assessment",
                                description = "Recovery day with professional evaluation if pain persists",
                            ),
                        ),
                )
            SafetyFlag.CONSECUTIVE_HIGH_RPE ->
                SafetyMessage(
                    warning = "Fatigue accumulation detected",
                    rationale =
                        "Consecutive high-RPE sessions indicate insufficient recovery. " +
                            "Data shows this pattern precedes overtraining.",
                    alternatives =
                        listOf(
                            Alternative(
                                name = "Deload week",
                                description = "Reduced volume and intensity to facilitate supercompensation",
                            ),
                            Alternative(
                                name = "Active recovery",
                                description = "Low-intensity movement to support recovery processes",
                            ),
                        ),
                )
        }

    private fun getPerformanceSeekerCoachNote(context: CoachNoteContext): String =
        when {
            context.weeklyCompliance >= 0.9 && context.readinessStreak >= 7 ->
                "Outstanding consistency. Your performance metrics show strong adaptation. " +
                    "Data indicates you're in an optimal training state."
            context.weeklyCompliance >= 0.8 ->
                "Strong progress this week. Your compliance and readiness data suggest " +
                    "effective load management. Continue this trajectory for sustained improvement."
            context.weeklyCompliance >= 0.6 ->
                "Solid week with room for optimization. Your data shows good adherence. " +
                    "Focus on consistency to maximize adaptation."
            context.weeklyCompliance >= 0.4 ->
                "Moderate compliance this week. Research shows that 80%+ adherence " +
                    "drives measurable gains. Consider scheduling strategies to improve consistency."
            else ->
                "Low compliance detected. Data shows that returning to consistent training " +
                    "quickly restores adaptation. Focus on rebuilding your training rhythm."
        }

    // Active Older Adult Copy - Reassurance-first, supportive
    private fun getActiveOlderAdultOnboardingCopy(step: OnboardingStep): String =
        when (step) {
            OnboardingStep.HERO ->
                "Safe, gentle training designed for your comfort and independence. " +
                    "You'll build strength and mobility at a pace that feels right for you."
            OnboardingStep.PERSONA_SELECTION ->
                "We'll create a comfortable program that fits your lifestyle and goals."
            OnboardingStep.SESSION_LENGTH ->
                "We recommend 30-minute sessions that are safe and manageable. " +
                    "This duration is comfortable for most people and easy to fit into your day."
            OnboardingStep.EQUIPMENT ->
                "Choose equipment you're comfortable with. We'll keep things simple " +
                    "and safe with options that work in your home."
            OnboardingStep.SAFETY_BASELINE ->
                "Your safety is our priority. We'll set gentle limits to protect your joints " +
                    "and keep you comfortable throughout your training."
            OnboardingStep.CALIBRATION ->
                "We'll find your comfortable starting point. There's no pressure - " +
                    "we'll adjust everything to match your current abilities."
            OnboardingStep.TODAY_PREVIEW ->
                "Your daily plan shows safe, comfortable activities designed just for you. " +
                    "Everything is adjustable to how you feel each day."
        }

    private fun getActiveOlderAdultSafetyMessage(flag: SafetyFlag): SafetyMessage =
        when (flag) {
            SafetyFlag.PLYO_BUDGET_EXCEEDED ->
                SafetyMessage(
                    warning = "Let's protect your joints with gentler options today",
                    rationale =
                        "We want to keep you safe and comfortable. Your body has done enough " +
                            "jumping this week, so we'll choose easier movements that are still effective.",
                    alternatives =
                        listOf(
                            Alternative(
                                name = "Gentle stepping exercises",
                                description =
                                    "Safe, low-impact movements that build strength " +
                                        "without stressing your joints",
                            ),
                            Alternative(
                                name = "Comfortable strength work",
                                description =
                                    "Seated or supported exercises that are easy on your body " +
                                        "while building muscle",
                            ),
                            Alternative(
                                name = "Relaxing mobility",
                                description =
                                    "Gentle stretches and movements that feel good " +
                                        "and keep you flexible",
                            ),
                        ),
                )
            SafetyFlag.HIGH_ACWR ->
                SafetyMessage(
                    warning = "Let's take it easier today to keep you safe",
                    rationale =
                        "You've been working hard, and we want to protect you from overdoing it. " +
                            "A gentler session today will help you feel better tomorrow.",
                    alternatives =
                        listOf(
                            Alternative(
                                name = "Light activity",
                                description = "Easy movements that keep you active without tiring you out",
                            ),
                            Alternative(
                                name = "Gentle stretching",
                                description = "Comfortable movements that help you feel good and stay flexible",
                            ),
                        ),
                )
            SafetyFlag.INSUFFICIENT_SLEEP ->
                SafetyMessage(
                    warning = "Rest is important - let's keep things gentle today",
                    rationale =
                        "When you haven't slept well, your body needs extra care. " +
                            "We'll choose comfortable activities that won't tire you out.",
                    alternatives =
                        listOf(
                            Alternative(
                                name = "Very light movement",
                                description = "Easy activities that help you feel better without exhausting you",
                            ),
                            Alternative(
                                name = "Relaxing stretches",
                                description = "Gentle movements that are soothing and help you feel refreshed",
                            ),
                        ),
                )
            SafetyFlag.PAIN_REPORTED ->
                SafetyMessage(
                    warning = "Let's be careful with your comfort today",
                    rationale =
                        "Pain is your body's way of asking for care. We'll avoid anything " +
                            "that doesn't feel right and focus on what's comfortable.",
                    alternatives =
                        listOf(
                            Alternative(
                                name = "Pain-free movements",
                                description = "Only exercises that feel completely comfortable for you",
                            ),
                            Alternative(
                                name = "Rest day",
                                description =
                                    "Taking a day off is perfectly fine. Your body will thank you. " +
                                        "Consider seeing your doctor if pain continues.",
                            ),
                        ),
                )
            SafetyFlag.CONSECUTIVE_HIGH_RPE ->
                SafetyMessage(
                    warning = "You've been working hard - time for an easier week",
                    rationale =
                        "We want to keep you feeling good and prevent burnout. " +
                            "A gentler week will help you recover and come back stronger.",
                    alternatives =
                        listOf(
                            Alternative(
                                name = "Easy week",
                                description = "Light activities that keep you moving without tiring you out",
                            ),
                            Alternative(
                                name = "Gentle recovery",
                                description = "Comfortable movements that help your body rest and recover",
                            ),
                        ),
                )
        }

    private fun getActiveOlderAdultCoachNote(context: CoachNoteContext): String =
        when {
            context.weeklyCompliance >= 0.9 ->
                "You're doing wonderfully! Your consistent effort is building strength " +
                    "and keeping you healthy. Great work!"
            context.weeklyCompliance >= 0.7 ->
                "Great job this week! You're staying active and taking care of yourself. " +
                    "Keep up this wonderful routine."
            context.weeklyCompliance >= 0.5 ->
                "Well done staying active this week. Every session helps you stay strong " +
                    "and independent. You're doing great!"
            context.weeklyCompliance >= 0.3 ->
                "It's okay if this week was challenging. What matters is that you're here " +
                    "and ready to continue. Let's keep moving forward together."
            else ->
                "Welcome back! It's never too late to restart. We'll take things at your pace " +
                    "and help you feel comfortable again. You've got this!"
        }

    // Longevity Enthusiast Copy - Insight-driven, data-informed
    private fun getLongevityEnthusiastOnboardingCopy(step: OnboardingStep): String =
        when (step) {
            OnboardingStep.HERO ->
                "Optimize your healthspan with evidence-based longevity training. " +
                    "Insights from longevity research show that multi-domain training " +
                    "extends functional capacity and reduces all-cause mortality."
            OnboardingStep.PERSONA_SELECTION ->
                "Personalize your program to align with your longevity optimization goals."
            OnboardingStep.SESSION_LENGTH ->
                "Longevity research suggests 30-minute sessions optimize time efficiency " +
                    "while providing sufficient stimulus across all health domains. " +
                    "This duration balances adherence with physiological adaptation."
            OnboardingStep.EQUIPMENT ->
                "Equipment choices impact training variety and long-term sustainability. " +
                    "Minimal equipment supports consistent practice over decades."
            OnboardingStep.SAFETY_BASELINE ->
                "Safety protocols protect your training longevity. These guardrails " +
                    "ensure sustainable practice that compounds over years."
            OnboardingStep.CALIBRATION ->
                "Calibration establishes your baseline for tracking long-term adaptation. " +
                    "Accurate measurement enables insight into your health trajectory."
            OnboardingStep.TODAY_PREVIEW ->
                "Your dashboard integrates readiness signals, workload patterns, " +
                    "and longevity-focused recommendations for optimal healthspan."
        }

    private fun getLongevityEnthusiastSafetyMessage(flag: SafetyFlag): SafetyMessage =
        when (flag) {
            SafetyFlag.PLYO_BUDGET_EXCEEDED ->
                SafetyMessage(
                    warning = "Plyometric volume threshold reached for tendon longevity",
                    rationale =
                        "Longevity research emphasizes sustainable load management. " +
                            "Exceeding tendon capacity compromises long-term training consistency.",
                    alternatives =
                        listOf(
                            Alternative(
                                name = "Low-impact power work",
                                description =
                                    "Maintain power development while protecting tendon health " +
                                        "for long-term capacity",
                            ),
                            Alternative(
                                name = "Strength emphasis",
                                description =
                                    "Heavy resistance training supports power output " +
                                        "with lower injury risk",
                            ),
                            Alternative(
                                name = "Recovery optimization",
                                description =
                                    "Active recovery enhances adaptation and supports " +
                                        "sustainable training",
                            ),
                        ),
                )
            SafetyFlag.HIGH_ACWR ->
                SafetyMessage(
                    warning = "Workload ratio suggests injury risk elevation",
                    rationale =
                        "ACWR insights show that acute spikes compromise training longevity. " +
                            "Load management protects your long-term capacity.",
                    alternatives =
                        listOf(
                            Alternative(
                                name = "Volume reduction",
                                description = "Maintain intensity while managing total load for sustainability",
                            ),
                            Alternative(
                                name = "Recovery focus",
                                description = "Optimize adaptation through strategic recovery",
                            ),
                        ),
                )
            SafetyFlag.INSUFFICIENT_SLEEP ->
                SafetyMessage(
                    warning = "Sleep deficit impacts recovery optimization",
                    rationale =
                        "Sleep research shows that insufficient rest compromises adaptation " +
                            "and longevity outcomes. Recovery is the foundation of progress.",
                    alternatives =
                        listOf(
                            Alternative(
                                name = "Intensity modulation",
                                description = "Adjust training load to match recovery capacity",
                            ),
                            Alternative(
                                name = "Skill development",
                                description = "Technical practice with minimal fatigue cost",
                            ),
                        ),
                )
            SafetyFlag.PAIN_REPORTED ->
                SafetyMessage(
                    warning = "Pain signal requires evaluation for longevity",
                    rationale =
                        "Pain indicates tissue stress that threatens training sustainability. " +
                            "Long-term health requires addressing pain signals promptly.",
                    alternatives =
                        listOf(
                            Alternative(
                                name = "Pain-free alternatives",
                                description = "Modified movements that maintain capacity without aggravation",
                            ),
                            Alternative(
                                name = "Assessment and recovery",
                                description = "Professional evaluation supports long-term training sustainability",
                            ),
                        ),
                )
            SafetyFlag.CONSECUTIVE_HIGH_RPE ->
                SafetyMessage(
                    warning = "Fatigue accumulation threatens training sustainability",
                    rationale =
                        "Consecutive high-effort sessions indicate insufficient recovery. " +
                            "Longevity requires balancing stimulus with adaptation.",
                    alternatives =
                        listOf(
                            Alternative(
                                name = "Strategic deload",
                                description = "Planned recovery period optimizes long-term adaptation",
                            ),
                            Alternative(
                                name = "Active recovery",
                                description = "Low-intensity movement supports recovery processes",
                            ),
                        ),
                )
        }

    private fun getLongevityEnthusiastCoachNote(context: CoachNoteContext): String =
        when {
            context.weeklyCompliance >= 0.9 && context.readinessStreak >= 7 ->
                "Excellent consistency this week. Your adherence pattern and readiness data " +
                    "indicate optimal training sustainability. This is how longevity compounds."
            context.weeklyCompliance >= 0.8 ->
                "Strong week of training. Your compliance and recovery balance suggest " +
                    "effective load management. Sustainable progress toward longevity goals."
            context.weeklyCompliance >= 0.6 ->
                "Good adherence this week. Insights show that consistency in this range " +
                    "supports long-term adaptation. Focus on maintaining this rhythm."
            context.weeklyCompliance >= 0.4 ->
                "Moderate compliance this week. Longevity research emphasizes that " +
                    "80%+ adherence optimizes healthspan outcomes. Consider strategies " +
                    "to improve consistency."
            else ->
                "Low adherence detected. The insight here is that returning to consistent " +
                    "training quickly restores adaptation trajectory. Focus on rebuilding " +
                    "sustainable habits."
        }
}
