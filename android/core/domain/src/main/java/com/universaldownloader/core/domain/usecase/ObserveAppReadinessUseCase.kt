package com.universaldownloader.core.domain.usecase

import com.universaldownloader.core.domain.model.AppReadiness
import com.universaldownloader.core.domain.repository.AppRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveAppReadinessUseCase @Inject constructor(
    private val repository: AppRepository,
) {
    operator fun invoke(): Flow<AppReadiness> = repository.readiness()
}

