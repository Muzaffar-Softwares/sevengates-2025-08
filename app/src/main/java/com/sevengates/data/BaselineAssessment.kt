package com.sevengates.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * VO2 max proxy level based on self-reported walking/jogging capability.
 */
enum class Vo2ProxyLevel(val storageValue: String, val displayName: String) {
    LOW("low", "I struggle with a 1-mile walk"),
    MODERATE("moderate", "I can walk 1 mile comfortably"),
    HIGH("high", "I can jog 1 mile without stopping"),
    ;

    companion object {
        fun fromStorageValue(value: String?): Vo2ProxyLevel? = values().firstOrNull { it.storageValue == value }
    }
}

/**
 * Self-reported baseline fitness assessment.
 * Used to calculate Fitness Age and inform Decathlon gap analysis.
 */
@Parcelize
data class BaselineAssessment(
    val vo2Proxy: Vo2ProxyLevel? = null,
    val balanceCapable: Boolean? = null,
    val gripCapable: Boolean? = null,
    val floorRiseCapable: Boolean? = null,
    val assessedAt: Long = 0L,
) : Parcelable {
    val isComplete: Boolean
        get() = vo2Proxy != null

    val isPartiallyComplete: Boolean
        get() = vo2Proxy != null || balanceCapable != null || gripCapable != null || floorRiseCapable != null

    val passedAssessments: Int
        get() =
            listOfNotNull(
                if (vo2Proxy == Vo2ProxyLevel.HIGH) true else null,
                if (balanceCapable == true) true else null,
                if (gripCapable == true) true else null,
                if (floorRiseCapable == true) true else null,
            ).size

    val totalAssessments: Int
        get() = listOfNotNull(vo2Proxy, balanceCapable, gripCapable, floorRiseCapable).size

    fun toStorageString(): String {
        val parts =
            listOf(
                vo2Proxy?.storageValue ?: "",
                balanceCapable?.toString() ?: "",
                gripCapable?.toString() ?: "",
                floorRiseCapable?.toString() ?: "",
                assessedAt.toString(),
            )
        return parts.joinToString(",")
    }

    companion object {
        val EMPTY = BaselineAssessment()

        fun fromStorageString(value: String?): BaselineAssessment {
            if (value.isNullOrBlank()) return EMPTY
            val parts = value.split(",")
            return BaselineAssessment(
                vo2Proxy = parts.getOrNull(0)?.let { Vo2ProxyLevel.fromStorageValue(it) },
                balanceCapable = parts.getOrNull(1)?.toBooleanStrictOrNull(),
                gripCapable = parts.getOrNull(2)?.toBooleanStrictOrNull(),
                floorRiseCapable = parts.getOrNull(3)?.toBooleanStrictOrNull(),
                assessedAt = parts.getOrNull(4)?.toLongOrNull() ?: 0L,
            )
        }
    }
}
