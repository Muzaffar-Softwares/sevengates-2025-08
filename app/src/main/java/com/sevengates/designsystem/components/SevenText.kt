@file:Suppress("MatchingDeclarationName")

package com.sevengates.designsystem.components

import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.sevengates.designsystem.SevenTheme

enum class SevenTextStyle {
    DisplayLarge,
    DisplayMedium,
    DisplaySmall,
    HeadlineLarge,
    HeadlineMedium,
    HeadlineSmall,
    TitleLarge,
    TitleMedium,
    TitleSmall,
    BodyLarge,
    BodyMedium,
    BodySmall,
    LabelLarge,
    LabelMedium,
    LabelSmall,
}

@Suppress("FunctionName", "LongParameterList")
@Composable
fun SevenText(
    text: String,
    modifier: Modifier = Modifier,
    sevenStyle: SevenTextStyle = SevenTextStyle.BodyLarge,
    color: Color = SevenTheme.colors.onSurface,
    style: TextStyle? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    val resolvedStyle = style ?: sevenStyle.resolve(SevenTheme.typography)
    Text(
        text = text,
        modifier = modifier,
        color = color,
        style = resolvedStyle,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = overflow,
    )
}

@Suppress("CyclomaticComplexMethod")
private fun SevenTextStyle.resolve(typography: Typography): TextStyle =
    when (this) {
        SevenTextStyle.DisplayLarge -> typography.displayLarge
        SevenTextStyle.DisplayMedium -> typography.displayMedium
        SevenTextStyle.DisplaySmall -> typography.displaySmall
        SevenTextStyle.HeadlineLarge -> typography.headlineLarge
        SevenTextStyle.HeadlineMedium -> typography.headlineMedium
        SevenTextStyle.HeadlineSmall -> typography.headlineSmall
        SevenTextStyle.TitleLarge -> typography.titleLarge
        SevenTextStyle.TitleMedium -> typography.titleMedium
        SevenTextStyle.TitleSmall -> typography.titleSmall
        SevenTextStyle.BodyLarge -> typography.bodyLarge
        SevenTextStyle.BodyMedium -> typography.bodyMedium
        SevenTextStyle.BodySmall -> typography.bodySmall
        SevenTextStyle.LabelLarge -> typography.labelLarge
        SevenTextStyle.LabelMedium -> typography.labelMedium
        SevenTextStyle.LabelSmall -> typography.labelSmall
    }
