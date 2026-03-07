package com.sevengates.ui

import com.sevengates.data.EquipmentInventory
import com.sevengates.data.EquipmentItem
import com.sevengates.recommendation.EquipmentConfig
import com.sevengates.repository.EquipmentTag

internal fun EquipmentInventory.derivedEquipmentOption(): EquipmentOption {
    if (!hasAnyEquipment) return EquipmentOption.BODYWEIGHT

    val hasBarbellSetup =
        selectedItems.any { item ->
            item == EquipmentItem.BARBELL_PLATES || item == EquipmentItem.TRAP_HEX_BAR
        }
    val hasDumbbells =
        selectedItems.any { item ->
            item in DUMBBELL_ITEMS
        }
    val hasMachineAccess =
        selectedItems.any { item ->
            item in CABLE_ITEMS || item in MACHINE_ITEMS
        }

    return when {
        hasFullGym || (hasBarbellSetup && hasMachineAccess) -> EquipmentOption.FULL_GYM
        hasBarbellSetup -> EquipmentOption.BARBELLS
        hasDumbbells -> EquipmentOption.DUMBBELLS
        else -> EquipmentOption.BODYWEIGHT
    }
}

internal fun EquipmentInventory.toRecommendationConfig(fallback: EquipmentOption): EquipmentConfig {
    if (!hasAnyEquipment) return fallback.toRecommendationConfig()

    val hasBarbell =
        selectedItems.any { item ->
            item == EquipmentItem.BARBELL_PLATES || item == EquipmentItem.TRAP_HEX_BAR
        }
    val hasDumbbells =
        selectedItems.any { item ->
            item in DUMBBELL_ITEMS
        }
    val hasPulldownOrPullup =
        hasPullUpBar ||
            selectedItems.any { item ->
                item in CABLE_ITEMS || item == EquipmentItem.ASSISTED_PULLUP_DIP
            }

    return EquipmentConfig(
        hasBarbell = hasBarbell,
        hasDumbbells = hasDumbbells,
        hasPulldownOrPullup = hasPulldownOrPullup,
    )
}

internal fun EquipmentInventory.toEquipmentTags(): Set<EquipmentTag> {
    if (!hasAnyEquipment) return setOf(EquipmentTag.BODYWEIGHT)

    val tags = mutableSetOf<EquipmentTag>()
    var includeBodyweight = false

    selectedItems.forEach { item ->
        when (item) {
            EquipmentItem.RESISTANCE_BANDS -> {
                tags += EquipmentTag.BANDS
                includeBodyweight = true
            }

            EquipmentItem.SUSPENSION_TRAINER,
            EquipmentItem.JUMP_ROPE,
            EquipmentItem.PULL_UP_BAR,
            -> includeBodyweight = true

            EquipmentItem.DUMBBELLS_FIXED,
            EquipmentItem.DUMBBELLS_ADJUSTABLE,
            -> {
                tags += EquipmentTag.DUMBBELLS
                includeBodyweight = true
            }

            EquipmentItem.KETTLEBELLS -> {
                tags += EquipmentTag.KETTLEBELLS
                includeBodyweight = true
            }

            EquipmentItem.BARBELL_PLATES,
            EquipmentItem.TRAP_HEX_BAR,
            EquipmentItem.EZ_CURL_BAR,
            -> tags += EquipmentTag.BARBELL

            EquipmentItem.FLAT_BENCH,
            EquipmentItem.ADJUSTABLE_BENCH,
            EquipmentItem.PREACHER_BENCH,
            EquipmentItem.UTILITY_BENCH,
            -> tags += EquipmentTag.ADJUSTABLE_BENCH

            EquipmentItem.CABLE_CROSSOVER,
            EquipmentItem.SINGLE_CABLE,
            EquipmentItem.LAT_PULLDOWN_STATION,
            EquipmentItem.SEATED_ROW_STATION,
            EquipmentItem.ASSISTED_PULLUP_DIP,
            -> tags += EquipmentTag.CABLE_MACHINE

            else -> Unit
        }
    }

    if (includeBodyweight || tags.isEmpty()) {
        tags += EquipmentTag.BODYWEIGHT
    }

    return tags
}

internal fun EquipmentOption.toRecommendationConfig(): EquipmentConfig =
    when (this) {
        EquipmentOption.BODYWEIGHT -> EquipmentConfig.noEquipment()
        EquipmentOption.DUMBBELLS ->
            EquipmentConfig(
                hasBarbell = false,
                hasDumbbells = true,
                hasPulldownOrPullup = true,
            )

        EquipmentOption.BARBELLS ->
            EquipmentConfig(
                hasBarbell = true,
                hasDumbbells = true,
                hasPulldownOrPullup = true,
            )

        EquipmentOption.FULL_GYM ->
            EquipmentConfig(
                hasBarbell = true,
                hasDumbbells = true,
                hasPulldownOrPullup = true,
            )
    }

private val DUMBBELL_ITEMS =
    setOf(
        EquipmentItem.DUMBBELLS_FIXED,
        EquipmentItem.DUMBBELLS_ADJUSTABLE,
    )

private val CABLE_ITEMS =
    setOf(
        EquipmentItem.CABLE_CROSSOVER,
        EquipmentItem.SINGLE_CABLE,
        EquipmentItem.LAT_PULLDOWN_STATION,
        EquipmentItem.SEATED_ROW_STATION,
    )

private val MACHINE_ITEMS =
    setOf(
        EquipmentItem.LEG_PRESS,
        EquipmentItem.HACK_SQUAT,
        EquipmentItem.CHEST_PRESS_MACHINE,
        EquipmentItem.SHOULDER_PRESS_MACHINE,
        EquipmentItem.T_BAR_ROW,
        EquipmentItem.LEG_EXTENSION,
        EquipmentItem.LEG_CURL,
        EquipmentItem.HIP_ABDUCTOR_ADDUCTOR,
        EquipmentItem.CALF_RAISE_MACHINE,
        EquipmentItem.CHEST_FLY_MACHINE,
        EquipmentItem.ASSISTED_PULLUP_DIP,
    )
