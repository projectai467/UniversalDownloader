package com.universaldownloader.core.domain.repository

import com.universaldownloader.core.domain.model.DownloadFormat
import com.universaldownloader.core.domain.model.DownloadItem
import kotlinx.coroutines.flow.Flow

interface DownloadRepository {
    fun observeDownloads(): Flow<List<DownloadItem>>
    suspend fun enqueue(format: DownloadFormat): String
    suspend fun cancel(id: String)
    suspend fun retry(id: String)
    fun isAllowedDirectUrl(url: String): Boolean
}
