package com.universaldownloader.core.data.download

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.content.pm.ServiceInfo
import android.os.Environment
import java.io.File
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import androidx.hilt.work.HiltWorker
import com.universaldownloader.core.database.AppDatabase
import com.universaldownloader.core.database.MediaEntity
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.currentCoroutineContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

@HiltWorker
class MediaDownloadWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val database: AppDatabase,
) : CoroutineWorker(appContext, workerParams) {
    private val dao get() = database.downloads()
    private val policy = DownloadPolicy(
        com.universaldownloader.core.data.BuildConfig.DOWNLOAD_ALLOWED_HOSTS.split(',')
            .filter { it.isNotBlank() }.map { it.lowercase() }.toSet(),
    )
    private val client = OkHttpClient.Builder()
        .dns(PublicMediaDns())
        .followRedirects(false)
        .followSslRedirects(false)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    override suspend fun doWork(): Result {
        val id = inputData.getString("downloadId") ?: return Result.failure()
        val item = dao.get(id) ?: return Result.failure()
        var destination: Uri? = null
        try {
            setForeground(createForegroundInfo(item.fileName, 0))
            dao.progress(id, "Preparing", 0, item.expectedBytes)
            database.library().updateHistory(id, "Preparing", 0, item.localUri, null)
            val url = policy.validateUrl(item.url)
            val response = client.newCall(Request.Builder().url(url).header("Accept", "video/*").build()).execute()
            response.use { result ->
                if (!result.isSuccessful) throw DownloadRejected("Media server returned HTTP ${result.code}")
                val mime = policy.validateMime(result.headers["Content-Type"])
                if (mime != item.mimeType) throw DownloadRejected("Media type changed after inspection")
                val body = result.body ?: throw IOException("Media response did not include a body")
                val expected = body.contentLength().takeIf { it >= 0 }
                expected?.let { policy.verifySize(it, item.expectedBytes) }
                destination = insertPending(item.fileName, mime)
                dao.destination(id, destination.toString())
                body.byteStream().use { input ->
                    applicationContext.contentResolver.openOutputStream(destination!!, "w")!!.use { output ->
                        val prefix = ByteArray(12)
                        var prefixRead = 0
                        var copied = 0L
                        dao.progress(id, "Downloading", 0, expected ?: item.expectedBytes)
                        database.library().updateHistory(id, "Downloading", 0, item.localUri, null)
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        while (true) {
                            currentCoroutineContext().ensureActive()
                            val count = input.read(buffer)
                            if (count < 0) break
                            copied += count
                            if (prefixRead < prefix.size) {
                                val take = minOf(count, prefix.size - prefixRead)
                                buffer.copyInto(prefix, prefixRead, 0, take)
                                prefixRead += take
                            }
                            if (copied > policy.maxBytes) throw DownloadRejected("Media exceeds the 512 MiB limit")
                            output.write(buffer, 0, count)
                            dao.progress(id, "Downloading", copied, expected ?: item.expectedBytes)
                            setForeground(createForegroundInfo(item.fileName, percent(copied, expected ?: item.expectedBytes)))
                        }
                        policy.verifySize(copied, expected ?: item.expectedBytes)
                        policy.verifySignature(prefix.copyOf(prefixRead), mime)
                        output.flush()
                        markReady(destination!!)
                        if (dao.complete(id, copied) == 0) throw CancellationException("Download was cancelled")
                        val historyId = id
                        database.library().updateHistory(historyId, "Completed", copied, destination.toString(), null)
                        database.library().insertMedia(MediaEntity(historyId, destination.toString(), item.fileName, mime, copied, System.currentTimeMillis()))
                    }
                }
            }
            return Result.success()
        } catch (cancellation: CancellationException) {
            destination?.let { delete(it) }
            if (dao.get(id)?.status == "Cancelled") {
                database.library().updateHistory(id, "Cancelled", 0, null, null)
                throw cancellation
            }
            database.library().updateHistory(id, "Pending", 0, null, "Transfer interrupted; retrying when the connection is available")
            dao.progress(id, "Pending", 0, item.expectedBytes, "Transfer interrupted; retrying when the connection is available")
            return Result.retry()
        } catch (error: DownloadRejected) {
            destination?.let { delete(it) }
            dao.progress(id, "Failed", 0, item.expectedBytes, error.message)
            database.library().updateHistory(id, "Failed", 0, null, error.message)
            return Result.failure()
        } catch (error: IOException) {
            destination?.let { delete(it) }
            if (runAttemptCount >= 3) {
                dao.progress(id, "Failed", 0, item.expectedBytes, error.message ?: "Connection failed")
                database.library().updateHistory(id, "Failed", 0, null, error.message)
                return Result.failure()
            }
            dao.progress(id, "Pending", 0, item.expectedBytes, error.message ?: "Connection interrupted; retrying")
            return Result.retry()
        } catch (error: Exception) {
            destination?.let { delete(it) }
            dao.progress(id, "Failed", 0, item.expectedBytes, error.message ?: "Download failed")
            database.library().updateHistory(id, "Failed", 0, null, error.message)
            return Result.failure()
        }
    }

    private fun insertPending(name: String, mime: String): Uri {
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, name)
            put(MediaStore.Video.Media.MIME_TYPE, mime)
            if (Build.VERSION.SDK_INT >= 29) {
                put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/Universal Downloader")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            } else {
                val directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES)
                    .resolve("Universal Downloader").apply { mkdirs() }
                put(MediaStore.Video.Media.DATA, File(directory, name).absolutePath)
            }
        }
        return applicationContext.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
            ?: throw IOException("Could not create local media destination")
    }

    private fun markReady(uri: Uri) {
        if (Build.VERSION.SDK_INT >= 29) applicationContext.contentResolver.update(uri, ContentValues().apply {
            put(MediaStore.Video.Media.IS_PENDING, 0)
        }, null, null)
    }

    private fun delete(uri: Uri) { applicationContext.contentResolver.delete(uri, null, null) }

    private fun createForegroundInfo(name: String, progress: Int): ForegroundInfo {
        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Downloads", NotificationManager.IMPORTANCE_LOW),
        )
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle("Downloading $name")
            .setProgress(100, progress, progress == 0)
            .setOngoing(true)
            .build()
        return if (Build.VERSION.SDK_INT >= 29) {
            ForegroundInfo(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            ForegroundInfo(NOTIFICATION_ID, notification)
        }
    }

    private fun percent(bytes: Long, total: Long?): Int = if (total == null || total <= 0) 0 else ((bytes * 100 / total).coerceIn(0, 100)).toInt()

    companion object {
        private const val CHANNEL_ID = "media-downloads"
        private const val NOTIFICATION_ID = 4201
    }
}
