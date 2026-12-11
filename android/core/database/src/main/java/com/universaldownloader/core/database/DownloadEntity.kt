package com.universaldownloader.core.database

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import androidx.room.Update

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey val id: String,
    val url: String,
    val fileName: String,
    val mimeType: String,
    val expectedBytes: Long?,
    val status: String = "Pending",
    val downloadedBytes: Long = 0,
    val totalBytes: Long? = null,
    val localUri: String? = null,
    val error: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Dao
interface DownloadDao {
    @Insert suspend fun insert(item: DownloadEntity)
    @Query("SELECT * FROM downloads ORDER BY createdAt DESC")
    fun observe(): Flow<List<DownloadEntity>>
    @Query("SELECT * FROM downloads WHERE id = :id")
    suspend fun get(id: String): DownloadEntity?
    @Query("UPDATE downloads SET status = :status, downloadedBytes = :bytes, totalBytes = :total, error = :error WHERE id = :id AND status NOT IN ('Completed', 'Cancelled')")
    suspend fun progress(id: String, status: String, bytes: Long = 0, total: Long? = null, error: String? = null): Int
    @Query("UPDATE downloads SET localUri = :uri WHERE id = :id AND status NOT IN ('Completed', 'Cancelled')")
    suspend fun destination(id: String, uri: String?): Int
    @Query("UPDATE downloads SET status = 'Completed', downloadedBytes = :bytes, totalBytes = :bytes, error = NULL WHERE id = :id AND status NOT IN ('Completed', 'Cancelled')")
    suspend fun complete(id: String, bytes: Long): Int
    @Query("UPDATE downloads SET status = 'Cancelled', error = NULL WHERE id = :id AND status NOT IN ('Completed', 'Failed', 'Cancelled')")
    suspend fun cancel(id: String)
    @Query("SELECT * FROM downloads WHERE status = 'Completed' AND localUri IS NOT NULL")
    suspend fun completed(): List<DownloadEntity>
}
