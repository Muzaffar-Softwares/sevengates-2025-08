package com.sevengates.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.sevengates.designsystem.SevenTheme

/**
 * SevenBadge provides color-coded status indicators for readiness factors,
 * safety warnings, and progress markers.
 *
 * Variants:
 * - Green: Positive signals (good sleep, low ACWR)
 * - Yellow: Caution signals (moderate fatigue, approaching limits)
 * - Red: Warning signals (high ACWR, pain reported)
 *
 * @param text The label text displayed on the badge
 * @param icon The icon displayed on the badge
 * @param color The background color of the badge
 * @param modifier Optional modifier for the badge
 * @param onClick Optional callback invoked when the badge is clicked
 */
@Suppress("FunctionName")
@Composable
fun SevenBadge(
    text: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(16.dp)
    val minimumInteractiveModifier =
        if (onClick != null) {
            Modifier
                .minimumInteractiveComponentSize()
        } else {
            Modifier
        }
    val clickableModifier =
        if (onClick != null) {
            Modifier.clickable(onClick = onClick)
        } else {
            Modifier
        }
    val badgeModifier =
        modifier
            .then(minimumInteractiveModifier)
            .clip(shape)
            .background(color.copy(alpha = 0.12f))
            .then(clickableModifier)
            .padding(
                horizontal = SevenTheme.spacing.md,
                vertical = SevenTheme.spacing.sm,
            )

    Row(
        modifier = badgeModifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(SevenTheme.spacing.xs))
        Text(
            text = text,
            style = SevenTheme.typography.labelMedium,
            color = color,
        )
    }
}
