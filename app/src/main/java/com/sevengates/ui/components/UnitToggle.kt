package com.sevengates.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.sevengates.data.UnitSystem

/**
 * UnitToggle is a segmented button component for selecting between kg and lbs weight units.
 * It provides a clear, accessible way to switch between metric and imperial weight units.
 *
 * This component follows the Seven Design System patterns and ensures proper accessibility
 * with 48dp minimum touch targets and meaningful content descriptions.
 *
 * @param selectedUnit The currently selected unit system (METRIC or IMPERIAL)
 * @param onUnitSelected Callback invoked when a unit is selected
 * @param modifier Optional modifier for the component
 */
@Suppress("FunctionName")
@Composable
fun UnitToggle(
    selectedUnit: UnitSystem,
    onUnitSelected: (UnitSystem) -> Unit,
    modifier: Modifier = Modifier,
) {
    SingleChoiceSegmentedButtonRow(
        modifier =
            modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Weight unit selector" },
    ) {
        SegmentedButton(
            selected = selectedUnit == UnitSystem.Metric,
            onClick = { onUnitSelected(UnitSystem.Metric) },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            modifier = Modifier.testTag("UnitToggle-Kg"),
        ) {
            Text("kg")
        }
        SegmentedButton(
            selected = selectedUnit == UnitSystem.Imperial,
            onClick = { onUnitSelected(UnitSystem.Imperial) },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            modifier = Modifier.testTag("UnitToggle-Lbs"),
        ) {
            Text("lbs")
        }
    }
}
