package com.sevengates.db

import android.content.Context
import com.sevengates.data.PreferencesRepository
import com.sevengates.domain.Persona
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object PersonaProfileSeeder {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun launchIfNeeded(
        context: Context,
        database: AppDatabase,
        preferencesRepository: PreferencesRepository = PreferencesRepository(context.applicationContext),
    ) {
        scope.launch {
            runCatching {
                seedIfMissing(
                    preferencesRepository = preferencesRepository,
                    personaProfileDao = database.personaProfileDao(),
                )
            }
        }
    }

    suspend fun seedIfMissing(
        preferencesRepository: PreferencesRepository,
        personaProfileDao: PersonaProfileDao,
    ) {
        val existing = personaProfileDao.getCurrent().first()
        if (existing != null) return

        val persona = resolvePersona(preferencesRepository)
        val personaProfile = PersonaMigrationHelper.createPersonaProfile(persona)
        val entity = PersonaMigrationHelper.toEntity(personaProfile)

        personaProfileDao.insert(entity)
        preferencesRepository.savePersona(persona)
    }

    private suspend fun resolvePersona(preferencesRepository: PreferencesRepository): Persona {
        val storedPersona = preferencesRepository.personaFlow.first()
        if (storedPersona != null) return storedPersona

        val profile = preferencesRepository.profileFlow.first()
        val inferredPersona =
            profile?.let { existing ->
                PersonaMigrationHelper.inferPersonaFromProfile(existing)
            }

        val resolvedPersona = inferredPersona ?: Persona.LONGEVITY_ENTHUSIAST
        preferencesRepository.savePersona(resolvedPersona)
        return resolvedPersona
    }
}
