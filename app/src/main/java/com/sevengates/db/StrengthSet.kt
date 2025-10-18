package com.sevengates.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.sevengates.domain.logger.SetAdvice
import com.sevengates.domain.logger.UnilateralSide

@Entity(
    tableName = "strength_sets",
    foreignKeys = [
        ForeignKey(
            entity = Session::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["sessionId"])],
)
data class StrengthSet(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val exercise: String,
    val reps: Int,
    val weightKg: Float,
    val rir: Int? = null,
    val unilateralSide: UnilateralSide? = null,
    val seconds: Int? = null,
    val advice: SetAdvice? = null,
    val updatedAtEpochMillis: Long = 0,
    val historyJson: String? = null,
)
