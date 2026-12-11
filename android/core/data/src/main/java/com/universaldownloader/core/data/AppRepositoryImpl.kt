package com.universaldownloader.core.data

import com.universaldownloader.core.domain.model.AppReadiness
import com.universaldownloader.core.domain.repository.AppRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class AppRepositoryImpl @Inject constructor() : AppRepository {
    override fun readiness(): Flow<AppReadiness> = flowOf(AppReadiness)
}

