package com.sevengates.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Equipment categories for organized selection in onboarding.
 */
enum class EquipmentCategory(val displayName: String) {
    BODYWEIGHT_MINIMAL("Bodyweight & Minimal"),
    FREE_WEIGHTS("Free Weights"),
    BENCHES("Benches"),
    CABLE_MACHINES("Cable Machines"),
    PLATE_LOADED_MACHINES("Plate-Loaded Machines"),
    SELECTORIZED_MACHINES("Selectorized Machines"),
    CARDIO("Cardio Equipment"),
    SPECIALTY("Specialty Equipment"),
}

/**
 * Individual equipment items that can be selected during onboarding.
 * Each item maps to specific exercises that become available.
 */
@Parcelize
enum class EquipmentItem(
    val storageValue: String,
    val displayName: String,
    val category: EquipmentCategory,
    val description: String = "",
) : Parcelable {
    // Bodyweight & Minimal
    RESISTANCE_BANDS("resistance_bands", "Resistance bands", EquipmentCategory.BODYWEIGHT_MINIMAL),
    SUSPENSION_TRAINER("suspension_trainer", "Suspension trainer (TRX)", EquipmentCategory.BODYWEIGHT_MINIMAL),
    JUMP_ROPE("jump_rope", "Jump rope", EquipmentCategory.BODYWEIGHT_MINIMAL),
    PULL_UP_BAR("pull_up_bar", "Pull-up bar", EquipmentCategory.BODYWEIGHT_MINIMAL),

    // Free Weights
    DUMBBELLS_FIXED("dumbbells_fixed", "Dumbbells (fixed)", EquipmentCategory.FREE_WEIGHTS),
    DUMBBELLS_ADJUSTABLE("dumbbells_adjustable", "Dumbbells (adjustable)", EquipmentCategory.FREE_WEIGHTS),
    KETTLEBELLS("kettlebells", "Kettlebells", EquipmentCategory.FREE_WEIGHTS),
    BARBELL_PLATES("barbell_plates", "Barbell + plates", EquipmentCategory.FREE_WEIGHTS),
    TRAP_HEX_BAR("trap_hex_bar", "Trap/hex bar", EquipmentCategory.FREE_WEIGHTS),
    EZ_CURL_BAR("ez_curl_bar", "EZ curl bar", EquipmentCategory.FREE_WEIGHTS),
    MEDICINE_BALLS("medicine_balls", "Medicine balls", EquipmentCategory.FREE_WEIGHTS),

    // Benches
    FLAT_BENCH("flat_bench", "Flat bench", EquipmentCategory.BENCHES),
    ADJUSTABLE_BENCH("adjustable_bench", "Adjustable bench (incline/decline)", EquipmentCategory.BENCHES),
    PREACHER_BENCH("preacher_bench", "Preacher curl bench", EquipmentCategory.BENCHES),
    UTILITY_BENCH("utility_bench", "Utility bench with leg attachment", EquipmentCategory.BENCHES),

    // Cable Machines
    CABLE_CROSSOVER("cable_crossover", "Dual adjustable cable crossover", EquipmentCategory.CABLE_MACHINES),
    SINGLE_CABLE("single_cable", "Single cable column", EquipmentCategory.CABLE_MACHINES),
    LAT_PULLDOWN_STATION("lat_pulldown_station", "Lat pulldown station", EquipmentCategory.CABLE_MACHINES),
    SEATED_ROW_STATION("seated_row_station", "Seated cable row station", EquipmentCategory.CABLE_MACHINES),

    // Plate-Loaded Machines
    LEG_PRESS("leg_press", "Leg press", EquipmentCategory.PLATE_LOADED_MACHINES),
    HACK_SQUAT("hack_squat", "Hack squat", EquipmentCategory.PLATE_LOADED_MACHINES),
    CHEST_PRESS_MACHINE("chest_press_machine", "Chest press machine", EquipmentCategory.PLATE_LOADED_MACHINES),
    SHOULDER_PRESS_MACHINE("shoulder_press_machine", "Shoulder press machine", EquipmentCategory.PLATE_LOADED_MACHINES),
    T_BAR_ROW("t_bar_row", "T-bar row", EquipmentCategory.PLATE_LOADED_MACHINES),

    // Selectorized Machines
    LEG_EXTENSION("leg_extension", "Leg extension", EquipmentCategory.SELECTORIZED_MACHINES),
    LEG_CURL("leg_curl", "Leg curl (seated/lying)", EquipmentCategory.SELECTORIZED_MACHINES),
    HIP_ABDUCTOR_ADDUCTOR("hip_abductor_adductor", "Hip abductor/adductor", EquipmentCategory.SELECTORIZED_MACHINES),
    CALF_RAISE_MACHINE("calf_raise_machine", "Calf raise machine", EquipmentCategory.SELECTORIZED_MACHINES),
    CHEST_FLY_MACHINE("chest_fly_machine", "Chest fly / rear delt", EquipmentCategory.SELECTORIZED_MACHINES),
    ASSISTED_PULLUP_DIP("assisted_pullup_dip", "Assisted pull-up/dip", EquipmentCategory.SELECTORIZED_MACHINES),

    // Cardio Equipment
    TREADMILL("treadmill", "Treadmill", EquipmentCategory.CARDIO),
    STATIONARY_BIKE("stationary_bike", "Stationary bike", EquipmentCategory.CARDIO),
    ROWING_MACHINE("rowing_machine", "Rowing machine", EquipmentCategory.CARDIO),
    ELLIPTICAL("elliptical", "Elliptical", EquipmentCategory.CARDIO),
    STAIR_CLIMBER("stair_climber", "Stair climber", EquipmentCategory.CARDIO),
    SKI_ERG("ski_erg", "Ski erg", EquipmentCategory.CARDIO),
    ASSAULT_BIKE("assault_bike", "Assault/air bike", EquipmentCategory.CARDIO),

    // Specialty Equipment
    NORDIC_STRAPS(
        "nordic_straps",
        "Nordic straps",
        EquipmentCategory.SPECIALTY,
        "Eccentric hamstring curls, ACL prevention",
    ),
    PLYO_BOX(
        "plyo_box",
        "Plyo box",
        EquipmentCategory.SPECIALTY,
        "Box jumps, step-ups, depth drops",
    ),
    GHD(
        "ghd",
        "Glute-ham developer (GHD)",
        EquipmentCategory.SPECIALTY,
        "Hip extension, back extension",
    ),
    REVERSE_HYPER(
        "reverse_hyper",
        "Reverse hyper",
        EquipmentCategory.SPECIALTY,
        "Lower back, glute work",
    ),
    LANDMINE(
        "landmine",
        "Landmine attachment",
        EquipmentCategory.SPECIALTY,
        "Rotational pressing, rows",
    ),
    BATTLE_ROPES(
        "battle_ropes",
        "Battle ropes",
        EquipmentCategory.SPECIALTY,
        "Conditioning, grip endurance",
    ),
    FOAM_ROLLER(
        "foam_roller",
        "Foam roller / mobility tools",
        EquipmentCategory.SPECIALTY,
        "Recovery, soft tissue work",
    ),
    ;

    companion object {
        fun fromStorageValue(value: String): EquipmentItem? = values().firstOrNull { it.storageValue == value }

        fun byCategory(category: EquipmentCategory): List<EquipmentItem> = values().filter { it.category == category }
    }
}

/**
 * User's complete equipment inventory with selected items.
 * Supports multiple equipment profiles (home, gym, travel).
 */
@Parcelize
data class EquipmentInventory(
    val selectedItems: Set<EquipmentItem> = emptySet(),
    val profileName: String = "Default",
) : Parcelable {
    val hasAnyEquipment: Boolean
        get() = selectedItems.isNotEmpty()

    val hasFreeWeights: Boolean
        get() = selectedItems.any { it.category == EquipmentCategory.FREE_WEIGHTS }

    val hasCableMachines: Boolean
        get() = selectedItems.any { it.category == EquipmentCategory.CABLE_MACHINES }

    val hasFullGym: Boolean
        get() =
            hasFreeWeights && hasCableMachines &&
                selectedItems.any { it.category == EquipmentCategory.SELECTORIZED_MACHINES }

    val hasNordicStraps: Boolean
        get() = selectedItems.contains(EquipmentItem.NORDIC_STRAPS)

    val hasPullUpBar: Boolean
        get() = selectedItems.contains(EquipmentItem.PULL_UP_BAR)

    fun toStorageString(): String = selectedItems.joinToString(",") { it.storageValue }

    companion object {
        val BODYWEIGHT_ONLY = EquipmentInventory(emptySet())

        fun fromStorageString(value: String?): EquipmentInventory {
            if (value.isNullOrBlank()) return BODYWEIGHT_ONLY
            val items =
                value.split(",")
                    .mapNotNull { EquipmentItem.fromStorageValue(it.trim()) }
                    .toSet()
            return EquipmentInventory(items)
        }

        val FULL_GYM_PRESET =
            EquipmentInventory(
                selectedItems = EquipmentItem.values().toSet(),
            )
    }
}
