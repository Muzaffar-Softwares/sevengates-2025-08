package com.sevengates.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Biological sex for physiological calculations (VO2 max percentiles, strength baselines).
 */
@Parcelize
enum class Sex(val storageValue: String) : Parcelable {
    MALE("male"),
    FEMALE("female"),
    ;

    companion object {
        fun fromStorageValue(value: String?): Sex? = values().firstOrNull { it.storageValue == value }
    }
}

/**
 * User's physical details for personalized recommendations.
 * Used for: VO2 max percentile calculations, load scaling, decline curves.
 */
@Parcelize
data class PersonalDetails(
    val age: Int,
    val sex: Sex,
    val heightCm: Float,
    val weightKg: Float,
) : Parcelable {
    val heightM: Float
        get() = heightCm / 100f

    val bmi: Float
        get() = weightKg / (heightM * heightM)

    companion object {
        const val MIN_AGE = 18
        const val MAX_AGE = 120
        const val MIN_HEIGHT_CM = 100f
        const val MAX_HEIGHT_CM = 250f
        const val MIN_WEIGHT_KG = 30f
        const val MAX_WEIGHT_KG = 300f
    }
}
