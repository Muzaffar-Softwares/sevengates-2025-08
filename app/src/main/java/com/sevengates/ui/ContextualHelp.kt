package com.sevengates.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle
import com.sevengates.designsystem.components.SevenTooltip

/**
 * Inline help icon for contextual help on technical terms.
 * Requirements: 12.1, 12.2, 12.3, 12.4, 12.5
 *
 * @param term The technical term this help icon explains
 * @param explanation Plain language explanation of the term
 * @param onLearnMore Optional callback for "Learn more" navigation to LearnScreen
 * @param onDismiss Optional callback invoked when tooltip is dismissed
 */
@Suppress("FunctionName")
@Composable
fun InlineHelpIcon(
    term: String,
    explanation: String,
    onLearnMore: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var showTooltip by remember { mutableStateOf(false) }
    val tagName = "InlineHelp-${term.replace(" ", "-")}"

    Box(modifier = modifier) {
        // Help icon button with >=48dp tap target per AGENTS.md accessibility guidance
        Box(
            modifier =
                Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable { showTooltip = true }
                    .semantics { contentDescription = "Help for $term" }
                    .testTag(tagName),
            contentAlignment = Alignment.Center,
        ) {
            // Visual indicator is 24dp but tap target is 48dp
            Box(
                modifier =
                    Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(SevenTheme.colors.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                SevenText(
                    text = "?",
                    sevenStyle = SevenTextStyle.LabelSmall,
                    color = SevenTheme.colors.primary,
                )
            }
        }

        // Show tooltip when tapped
        if (showTooltip) {
            Box(modifier = Modifier.fillMaxSize()) {
                SevenTooltip(
                    text = explanation,
                    onLearnMore = onLearnMore,
                    onDismiss = {
                        showTooltip = false
                        onDismiss?.invoke()
                    },
                )
            }
        }
    }
}

/**
 * Impact type for rationale factors.
 */
enum class FactorImpact {
    POSITIVE,
    NEUTRAL,
    NEGATIVE,
}

/**
 * A factor contributing to the Gate Engine rationale.
 *
 * @param name The factor name (e.g., "ACWR", "Sleep Debt")
 * @param explanation Plain language explanation of the factor's impact
 * @param impact Whether this factor positively, neutrally, or negatively affects readiness
 */
data class RationaleFactor(
    val name: String,
    val explanation: String,
    val impact: FactorImpact,
)

/**
 * State for the Gate Engine rationale drawer.
 */
data class GateRationaleState(
    val visible: Boolean,
    val rationaleTitle: String,
    val factors: List<RationaleFactor>,
    val safetyPolicies: List<String>,
)

/**
 * Gate Engine rationale drawer showing detailed explanation of recommendations.
 * Requirements: 15.1, 15.2, 15.3, 15.4, 15.5
 *
 * @param visible Whether the drawer is visible
 * @param rationaleTitle Title for the rationale section
 * @param factors List of factors contributing to the recommendation
 * @param safetyPolicies List of relevant safety policies and deload cadence
 * @param onDismiss Callback invoked when drawer is dismissed
 */
@Suppress("FunctionName", "LongParameterList")
@Composable
fun GateRationaleDrawer(
    visible: Boolean,
    rationaleTitle: String,
    factors: List<RationaleFactor>,
    safetyPolicies: List<String>,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!visible) return

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .testTag("GateRationale-Drawer"),
    ) {
        DrawerScrim(onDismiss = onDismiss)
        DrawerContent(
            rationaleTitle = rationaleTitle,
            factors = factors,
            safetyPolicies = safetyPolicies,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Suppress("FunctionName")
@Composable
private fun DrawerScrim(onDismiss: () -> Unit) {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(SevenTheme.colors.scrim.copy(alpha = 0.32f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .semantics { contentDescription = "Dismiss drawer" },
    )
}

@Suppress("FunctionName")
@Composable
private fun DrawerContent(
    rationaleTitle: String,
    factors: List<RationaleFactor>,
    safetyPolicies: List<String>,
    modifier: Modifier = Modifier,
) {
    SevenCard(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            SevenText(text = rationaleTitle, sevenStyle = SevenTextStyle.TitleMedium)
            if (factors.isNotEmpty()) {
                RationaleFactorsList(factors = factors)
            }
            if (safetyPolicies.isNotEmpty()) {
                SafetyPoliciesList(policies = safetyPolicies)
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun RationaleFactorsList(factors: List<RationaleFactor>) {
    Column(verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm)) {
        factors.forEach { factor -> RationaleFactorRow(factor = factor) }
    }
}

@Suppress("FunctionName")
@Composable
private fun SafetyPoliciesList(policies: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs)) {
        SevenText(
            text = "Safety policies",
            sevenStyle = SevenTextStyle.LabelMedium,
            color = SevenTheme.colors.onSurfaceVariant,
        )
        policies.forEach { policy ->
            SevenText(
                text = "• $policy",
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun RationaleFactorRow(factor: RationaleFactor) {
    val impactColor =
        when (factor.impact) {
            FactorImpact.POSITIVE -> SevenTheme.colors.secondary
            FactorImpact.NEUTRAL -> SevenTheme.colors.onSurfaceVariant
            FactorImpact.NEGATIVE -> SevenTheme.colors.error
        }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        verticalAlignment = Alignment.Top,
    ) {
        // Impact indicator
        Box(
            modifier =
                Modifier
                    .size(8.dp)
                    .padding(top = 6.dp)
                    .background(impactColor, CircleShape),
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs / 2),
        ) {
            SevenText(
                text = factor.name,
                sevenStyle = SevenTextStyle.LabelMedium,
            )
            SevenText(
                text = factor.explanation,
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
    }
}
