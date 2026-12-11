package com.universaldownloader.core.data.download

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.universaldownloader.core.data.BuildConfig
import com.universaldownloader.core.database.AppDatabase
import com.universaldownloader.core.database.DownloadEntity
import com.universaldownloader.core.database.DownloadHistoryEntity
import com.universaldownloader.core.domain.model.DownloadFormat
import com.universaldownloader.core.domain.model.DownloadItem
import com.universaldownloader.core.domain.model.DownloadStatus
import com.universaldownloader.core.domain.repository.DownloadRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.map
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DownloadRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: AppDatabase,
) : DownloadRepository {
    private val dao get() = database.downloads()
    private val work get() = WorkManager.getInstance(context)
    private val policy = DownloadPolicy(BuildConfig.DOWNLOAD_ALLOWED_HOSTS.split(',').filter { it.isNotBlank() }.map { it.lowercase() }.toSet())

    override fun observeDownloads() = dao.observe().map { rows -> rows.map {
        DownloadItem(it.id, it.fileName, DownloadStatus.valueOf(it.status), it.downloadedBytes, it.totalBytes, it.localUri, it.error)
    } }

    override fun isAllowedDirectUrl(url: String): Boolean = runCatching { policy.validateUrl(url) }.isSuccess

    override suspend fun enqueue(format: DownloadFormat): String {
        val url = policy.validateUrl(format.url).toString()
        val mime = policy.validateMime(format.mimeType)
        format.sizeBytes?.let { policy.verifySize(it) }
        val id = UUID.randomUUID().toString()
        dao.insert(DownloadEntity(id, url, policy.fileName(url, mime), mime, format.sizeBytes))
        database.library().insertHistory(DownloadHistoryEntity(id, id, url, policy.fileName(url, mime), mime, "Pending", 0, null, null, System.currentTimeMillis()))
        schedule(id)
        return id
    }

    private fun schedule(id: String) {
        val request = OneTimeWorkRequestBuilder<MediaDownloadWorker>()
            .setInputData(workDataOf("downloadId" to id))
            .addTag(id)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.SECONDS)
            .build()
        work.enqueueUniqueWork("media-download-queue", ExistingWorkPolicy.APPEND_OR_REPLACE, request)
    }

    override suspend fun cancel(id: String) {
        dao.cancel(id)
        work.cancelAllWorkByTag(id)
        // The worker's finally block owns incomplete-file cleanup, including on constraint loss.
    }

    override suspend fun retry(id: String) {
        val row = dao.get(id) ?: return
        if (row.status !in setOf("Failed", "Cancelled")) return
        // A fresh attempt avoids racing cleanup from the previous cancelled worker.
        enqueue(DownloadFormat(row.url, row.fileName, row.mimeType, row.expectedBytes))
    }
}
