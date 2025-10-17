package com.sevengates.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle
import com.sevengates.domain.logger.SetAdvice
import java.util.Locale
import kotlin.math.abs

@Suppress("FunctionName")
@Composable
internal fun SetEditorHeader(
    set: SetLogDraft,
    missingRir: Boolean,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        SevenText(
            text = "Set ${set.setNumber}",
            sevenStyle = SevenTextStyle.TitleSmall,
        )
        if (missingRir && set.rirRequired) {
            SevenText(
                text = "RIR required",
                sevenStyle = SevenTextStyle.LabelSmall,
                color = SevenTheme.colors.error,
                modifier =
                    Modifier
                        .padding(start = SevenTheme.spacing.xs)
                        .background(SevenTheme.colors.error.copy(alpha = 0.08f), shape = CircleShape)
                        .padding(horizontal = SevenTheme.spacing.xs, vertical = 2.dp),
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
internal fun SetTargetSummary(set: SetLogDraft) {
    SevenText(
        text =
            if (set.isTimed) {
                "Target hold ${set.targetSeconds ?: 0}s"
            } else {
                val low = set.targetRepsLow.takeIf { it > 0 } ?: set.targetRepsHigh
                "Target $low-${set.targetRepsHigh} reps @ ${formatWeight(set.targetWeightKg)}"
            },
        sevenStyle = SevenTextStyle.BodySmall,
        color = SevenTheme.colors.onSurfaceVariant,
    )
}

@Suppress("FunctionName")
@Composable
internal fun SetFeedback(set: SetLogDraft) {
    if (!set.isTimed) {
        val repDelta = abs(set.completedReps - set.targetRepsHigh)
        if (repDelta > 2) {
            val message =
                if (set.completedReps > set.targetRepsHigh) {
                    "Over target by $repDelta reps. Consider trimming to stay fresh."
                } else {
                    "Under target by $repDelta reps. Logging it helps adjust next time."
                }
            SevenText(
                text = message,
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.error,
            )
        }
    }

    set.advice?.let {
        SevenText(
            text = adviceLabel(it),
            sevenStyle = SevenTextStyle.LabelSmall,
            color = SevenTheme.colors.secondary,
            modifier = Modifier.testTag("LogSession-Advice-${set.id}"),
        )
    }
}

internal fun formatWeight(weightKg: Float): String =
    if (weightKg <= 0f) "Bodyweight" else String.format(Locale.US, "%.1f kg", weightKg)

internal fun adviceLabel(advice: SetAdvice): String =
    when (advice) {
        SetAdvice.AddWeightNow -> "Coach: Add weight now"
        SetAdvice.ScheduleUp -> "Coach: Schedule heavier load next time"
        SetAdvice.KeepWeightAddReps -> "Coach: Keep weight, add reps"
        SetAdvice.ReduceWeight -> "Coach: Reduce weight a bit"
        SetAdvice.Maintain -> "Coach: Hold steady"
    }
