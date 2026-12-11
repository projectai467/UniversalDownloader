package com.universaldownloader.core.domain.repository

import com.universaldownloader.core.domain.model.AppReadiness
import kotlinx.coroutines.flow.Flow

interface AppRepository {
    fun readiness(): Flow<AppReadiness>
}

