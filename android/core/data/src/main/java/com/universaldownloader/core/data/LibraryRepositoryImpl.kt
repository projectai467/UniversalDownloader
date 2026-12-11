package com.universaldownloader.core.data

import android.content.Context
import android.net.Uri
import com.universaldownloader.core.database.AppDatabase
import com.universaldownloader.core.domain.model.LibraryMedia
import com.universaldownloader.core.domain.repository.LibraryRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LibraryRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: AppDatabase,
) : LibraryRepository {
    override fun observeMedia(query: String, sort: String) = database.library().observeMedia(query, sort).map { rows -> rows.map {
        LibraryMedia(it.id, it.uri, it.fileName, it.mimeType, it.sizeBytes, it.downloadedAt, it.available, it.playbackPositionMs)
    } }

    override suspend fun syncAvailability() {
        // Reconcile completed transfers from earlier app versions into the media index.
        database.downloads().completed().forEach { download ->
            val uri = download.localUri ?: return@forEach
            if (database.library().getMedia(download.id) == null) {
                val available = runCatching { context.contentResolver.openAssetFileDescriptor(Uri.parse(uri), "r")?.use { true } ?: false }.getOrDefault(false)
                database.library().insertMedia(com.universaldownloader.core.database.MediaEntity(
                    id = download.id,
                    uri = uri,
                    fileName = download.fileName,
                    mimeType = download.mimeType,
                    sizeBytes = download.downloadedBytes,
                    downloadedAt = download.createdAt,
                    available = available,
                ))
            }
        }
        database.library().allMedia().forEach { media ->
            val available = runCatching { context.contentResolver.openAssetFileDescriptor(Uri.parse(media.uri), "r")?.use { true } ?: false }.getOrDefault(false)
            if (available != media.available) database.library().setAvailable(media.id, available)
        }
    }

    override suspend fun savePlaybackPosition(id: String, positionMs: Long) = database.library().savePosition(id, positionMs, System.currentTimeMillis())
    override suspend fun removeFromLibrary(id: String) = database.library().deleteMedia(id)
    override suspend fun clearHistory() = database.library().clearHistory()
}
