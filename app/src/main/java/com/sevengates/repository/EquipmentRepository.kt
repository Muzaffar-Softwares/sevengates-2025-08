package com.sevengates.repository

import com.sevengates.db.EquipmentProfileDao
import com.sevengates.db.EquipmentProfileEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock

enum class EquipmentTag(
    val storageValue: String,
    val displayName: String,
) {
    BARBELL("barbell", "Barbell"),
    POWER_RACK("power_rack", "Power rack"),
    ADJUSTABLE_BENCH("bench", "Adjustable bench"),
    DUMBBELLS("dumbbells", "Dumbbells"),
    KETTLEBELLS("kettlebells", "Kettlebells"),
    BANDS("bands", "Bands"),
    BODYWEIGHT("bodyweight", "Bodyweight"),
    CABLE_MACHINE("cable_machine", "Cable / pulley"),
}

data class EquipmentTemplate(
    val id: String,
    val name: String,
    val items: Set<EquipmentTag>,
    val dumbbellMaxKg: Float?,
    val platesKg: List<Float>,
)

data class EquipmentProfile(
    val id: Long = 0,
    val name: String,
    val location: String? = null,
    val items: Set<EquipmentTag>,
    val dumbbellMaxKg: Float?,
    val platesKg: List<Float>,
    val createdAtEpochMillis: Long = 0,
    val updatedAtEpochMillis: Long = 0,
)

class EquipmentRepository(
    private val dao: EquipmentProfileDao,
    private val clock: Clock = Clock.systemUTC(),
) {
    fun observeAll(): Flow<List<EquipmentProfile>> =
        dao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }

    fun observeByLocation(location: String?): Flow<List<EquipmentProfile>> =
        dao.observeByLocation(location).map { entities ->
            entities.map { it.toDomain() }
        }

    suspend fun upsert(profile: EquipmentProfile): Long {
        val now = clock.instant().toEpochMilli()
        val entity =
            if (profile.id == 0L) {
                profile.toEntity(
                    id = 0,
                    createdAt = now,
                    updatedAt = now,
                )
            } else {
                val existing = dao.findById(profile.id)
                profile.toEntity(
                    id = profile.id,
                    createdAt = existing?.createdAtEpochMillis ?: profile.createdAtEpochMillis.takeIf { it > 0 } ?: now,
                    updatedAt = now,
                )
            }
        return dao.upsert(entity)
    }

    suspend fun delete(profile: EquipmentProfile) {
        dao.findById(profile.id)?.let { dao.delete(it) }
    }

    fun templates(): List<EquipmentTemplate> = DEFAULT_TEMPLATES

    companion object {
        private val DEFAULT_TEMPLATES =
            listOf(
                EquipmentTemplate(
                    id = "full_gym",
                    name = "Full gym",
                    items =
                        setOf(
                            EquipmentTag.BARBELL,
                            EquipmentTag.POWER_RACK,
                            EquipmentTag.ADJUSTABLE_BENCH,
                            EquipmentTag.DUMBBELLS,
                            EquipmentTag.KETTLEBELLS,
                            EquipmentTag.BANDS,
                            EquipmentTag.CABLE_MACHINE,
                        ),
                    dumbbellMaxKg = 40f,
                    platesKg = listOf(25f, 20f, 15f, 10f, 5f, 2.5f),
                ),
                EquipmentTemplate(
                    id = "limited_gym",
                    name = "Limited gym",
                    items =
                        setOf(
                            EquipmentTag.BARBELL,
                            EquipmentTag.DUMBBELLS,
                            EquipmentTag.ADJUSTABLE_BENCH,
                            EquipmentTag.BANDS,
                        ),
                    dumbbellMaxKg = 32f,
                    platesKg = listOf(20f, 15f, 10f, 5f, 2.5f),
                ),
                EquipmentTemplate(
                    id = "home_gym",
                    name = "Home base",
                    items =
                        setOf(
                            EquipmentTag.DUMBBELLS,
                            EquipmentTag.ADJUSTABLE_BENCH,
                            EquipmentTag.BANDS,
                        ),
                    dumbbellMaxKg = 24f,
                    platesKg = emptyList(),
                ),
                EquipmentTemplate(
                    id = "dumbbells_only",
                    name = "Dumbbells only",
                    items =
                        setOf(
                            EquipmentTag.DUMBBELLS,
                            EquipmentTag.BODYWEIGHT,
                        ),
                    dumbbellMaxKg = 20f,
                    platesKg = emptyList(),
                ),
                EquipmentTemplate(
                    id = "bands_only",
                    name = "Bands only",
                    items =
                        setOf(
                            EquipmentTag.BANDS,
                            EquipmentTag.BODYWEIGHT,
                        ),
                    dumbbellMaxKg = null,
                    platesKg = emptyList(),
                ),
                EquipmentTemplate(
                    id = "bodyweight",
                    name = "Bodyweight",
                    items = setOf(EquipmentTag.BODYWEIGHT),
                    dumbbellMaxKg = null,
                    platesKg = emptyList(),
                ),
            )
    }
}

private fun EquipmentProfileEntity.toDomain(): EquipmentProfile =
    EquipmentProfile(
        id = id,
        name = name,
        location = location,
        items = items.mapNotNull { raw -> EquipmentTag.values().firstOrNull { it.storageValue == raw } }.toSet(),
        dumbbellMaxKg = dumbbellMaxKg,
        platesKg = platesKg,
        createdAtEpochMillis = createdAtEpochMillis,
        updatedAtEpochMillis = updatedAtEpochMillis,
    )

private fun EquipmentProfile.toEntity(
    id: Long,
    createdAt: Long,
    updatedAt: Long,
): EquipmentProfileEntity =
    EquipmentProfileEntity(
        id = id,
        name = name,
        location = location,
        items = items.map { it.storageValue }.sorted(),
        dumbbellMaxKg = dumbbellMaxKg,
        platesKg = platesKg.sorted(),
        createdAtEpochMillis = createdAt,
        updatedAtEpochMillis = updatedAt,
    )
