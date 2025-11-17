package com.sevengates.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.sevengates.designsystem.SevenTheme

typealias SliderValueLabel = @Composable (Float) -> String

@Immutable
data class SevenSliderConfig(
    val steps: Int = 0,
    val label: String? = null,
    val valueLabel: SliderValueLabel? = null,
    val anchorLabels: Map<Float, String> = emptyMap(),
)

/**
 * SevenSlider replaces Material Slider with labeled variant for RPE, sleep duration,
 * and other continuous inputs.
 *
 * @param value Current value of the slider
 * @param onValueChange Callback invoked when the value changes
 * @param valueRange The range of values the slider can take
 * @param modifier Optional modifier for the slider
 * @param config Encapsulates labels, steps, and anchor affordances
 */
@Suppress("FunctionName")
@Composable
fun SevenSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    config: SevenSliderConfig = SevenSliderConfig(),
) {
    Column(modifier = modifier) {
        sliderHeader(
            label = config.label,
            value = value,
            valueLabel = config.valueLabel,
        )
        sliderControl(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = config.steps,
        )
        sliderAnchors(
            anchorLabels = config.anchorLabels,
            valueRange = valueRange,
        )
    }
}

@Composable
private fun sliderHeader(
    label: String?,
    value: Float,
    valueLabel: SliderValueLabel?,
) {
    if (label == null && valueLabel == null) {
        return
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (label != null) {
            Text(
                text = label,
                style = SevenTheme.typography.labelLarge,
                color = SevenTheme.colors.onSurface,
                modifier = Modifier.weight(1f),
            )
        }
        if (valueLabel != null) {
            Text(
                text = valueLabel(value),
                style = SevenTheme.typography.titleMedium,
                color = SevenTheme.colors.primary,
            )
        }
    }
}

@Composable
private fun sliderControl(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        steps = steps,
        modifier = Modifier.fillMaxWidth(),
        colors =
            SliderDefaults.colors(
                thumbColor = SevenTheme.colors.primary,
                activeTrackColor = SevenTheme.colors.primary,
                inactiveTrackColor = SevenTheme.colors.surfaceVariant,
            ),
    )
}

@Composable
private fun sliderAnchors(
    anchorLabels: Map<Float, String>,
    valueRange: ClosedFloatingPointRange<Float>,
) {
    if (anchorLabels.isEmpty()) {
        return
    }

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = SevenTheme.spacing.sm),
    ) {
        val span = valueRange.endInclusive - valueRange.start
        anchorLabels.forEach { (anchorValue, anchorLabel) ->
            val position = (anchorValue - valueRange.start) / span
            Text(
                text = anchorLabel,
                style = SevenTheme.typography.labelSmall,
                color = SevenTheme.colors.onSurfaceVariant,
                textAlign =
                    when {
                        position < 0.1f -> TextAlign.Start
                        position > 0.9f -> TextAlign.End
                        else -> TextAlign.Center
                    },
                modifier =
                    Modifier
                        .align(
                            when {
                                position < 0.1f -> Alignment.CenterStart
                                position > 0.9f -> Alignment.CenterEnd
                                else -> Alignment.Center
                            },
                        ),
            )
        }
    }
}
