package com.sevengates.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.sevengates.data.PreferencesRepository
import com.sevengates.db.BalanceLogDao
import com.sevengates.db.CarryLogDao
import com.sevengates.db.DayLogDao
import com.sevengates.db.MicrodoseReadinessDao
import com.sevengates.db.MicrodoseRecommendationDao
import com.sevengates.db.MovementSnackDao
import com.sevengates.db.SessionDao
import com.sevengates.db.Zone5SessionLogDao
import com.sevengates.domain.microdose.MicrodoseRulesConfig
import com.sevengates.metrics.EventLogger
import com.sevengates.progress.ProgressRepository
import com.sevengates.recommendation.RecommendationService
import com.sevengates.repository.EquipmentRepository
import com.sevengates.repository.HealthIntegrationRepository
import com.sevengates.repository.LessonRepository
import com.sevengates.repository.SessionRepository
import com.sevengates.snacks.MovementSnackWorkController

data class AppViewModelDependencies(
    val preferencesRepository: PreferencesRepository,
    val sessionRepository: SessionRepository,
    val dayLogDao: DayLogDao,
    val movementSnackDao: MovementSnackDao,
    val eventLogger: EventLogger,
    val equipmentRepository: EquipmentRepository,
    val lessonRepository: LessonRepository,
    val progressRepository: ProgressRepository,
    val healthIntegrationRepository: HealthIntegrationRepository,
    val balanceLogDao: BalanceLogDao,
    val carryLogDao: CarryLogDao,
    val sessionDao: SessionDao,
    val microdoseReadinessDao: MicrodoseReadinessDao,
    val microdoseRecommendationDao: MicrodoseRecommendationDao,
    val zone5SessionLogDao: Zone5SessionLogDao,
    val microdoseRulesConfig: MicrodoseRulesConfig,
    val snackWorkController: MovementSnackWorkController,
    val recommendationService: RecommendationService = RecommendationService(),
)

class AppViewModelFactory(
    private val dependencies: AppViewModelDependencies,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AppViewModel::class.java)) {
            return with(dependencies) {
                AppViewModel(
                    preferencesRepository = preferencesRepository,
                    sessionRepository = sessionRepository,
                    dayLogDao = dayLogDao,
                    movementSnackDao = movementSnackDao,
                    eventLogger = eventLogger,
                    equipmentRepository = equipmentRepository,
                    lessonRepository = lessonRepository,
                    progressRepository = progressRepository,
                    healthIntegrationRepository = healthIntegrationRepository,
                    balanceLogDao = balanceLogDao,
                    carryLogDao = carryLogDao,
                    sessionDao = sessionDao,
                    microdoseReadinessDao = microdoseReadinessDao,
                    microdoseRecommendationDao = microdoseRecommendationDao,
                    zone5SessionLogDao = zone5SessionLogDao,
                    microdoseRulesConfig = microdoseRulesConfig,
                    snackWorkController = snackWorkController,
                    recommendationService = recommendationService,
                )
            } as T
        }
        throw IllegalArgumentException("Unknown ViewModel class ${modelClass.name}")
    }
}
