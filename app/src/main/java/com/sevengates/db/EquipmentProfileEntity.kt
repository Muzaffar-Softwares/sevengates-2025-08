package com.sevengates.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "equipment_profiles",
    indices = [Index(value = ["location"])],
)
data class EquipmentProfileEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val location: String? = null,
    val items: List<String> = emptyList(),
    val dumbbellMaxKg: Float? = null,
    val platesKg: List<Float> = emptyList(),
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)
