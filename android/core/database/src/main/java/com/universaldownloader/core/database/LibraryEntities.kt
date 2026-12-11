package com.universaldownloader.core.database

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "download_history")
data class DownloadHistoryEntity(
    @androidx.room.PrimaryKey val id: String,
    val downloadId: String?,
    val url: String,
    val fileName: String,
    val mimeType: String,
    val status: String,
    val bytes: Long?,
    val localUri: String?,
    val error: String?,
    val downloadedAt: Long,
)

@Entity(tableName = "media")
data class MediaEntity(
    @androidx.room.PrimaryKey val id: String,
    val uri: String,
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val downloadedAt: Long,
    val available: Boolean = true,
    val playbackPositionMs: Long = 0,
    val lastPlayedAt: Long? = null,
)

data class MediaWithHistory(
    val id: String,
    val uri: String,
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val downloadedAt: Long,
    val available: Boolean,
    val playbackPositionMs: Long,
)

@Dao
interface LibraryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertHistory(history: DownloadHistoryEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertMedia(media: MediaEntity)
    @Query("SELECT * FROM media WHERE (:query = '' OR fileName LIKE '%' || :query || '%') ORDER BY CASE WHEN :sort = 'name' THEN fileName END COLLATE NOCASE ASC, CASE WHEN :sort = 'size' THEN sizeBytes END DESC, downloadedAt DESC")
    fun observeMedia(query: String, sort: String): Flow<List<MediaWithHistory>>
    @Query("SELECT * FROM media WHERE id = :id") suspend fun getMedia(id: String): MediaEntity?
    @Query("UPDATE media SET available = :available WHERE id = :id") suspend fun setAvailable(id: String, available: Boolean)
    @Query("UPDATE media SET playbackPositionMs = :position, lastPlayedAt = :playedAt WHERE id = :id") suspend fun savePosition(id: String, position: Long, playedAt: Long)
    @Query("UPDATE download_history SET status = :status, bytes = :bytes, localUri = :uri, error = :error WHERE id = :id") suspend fun updateHistory(id: String, status: String, bytes: Long?, uri: String?, error: String?)
    @Query("DELETE FROM download_history") suspend fun clearHistory()
    @Query("DELETE FROM media WHERE id = :id") suspend fun deleteMedia(id: String)
    @Query("SELECT * FROM media") suspend fun allMedia(): List<MediaEntity>
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = 0") fun observe(): Flow<AppSettingsEntity?>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun save(settings: AppSettingsEntity)
}
