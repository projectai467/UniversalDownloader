package com.universaldownloader.core.database

import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.RoomDatabase

@Database(
    entities = [AppSettingsEntity::class, DownloadEntity::class, DownloadHistoryEntity::class, MediaEntity::class],
    version = 3,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun downloads(): DownloadDao
    abstract fun library(): LibraryDao
    abstract fun settings(): SettingsDao
}

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 0,
    val darkTheme: Boolean = false,
    val storageLocation: String? = null,
    val preferredQuality: String? = null,
    val allowMobileNetwork: Boolean = false,
    val libraryGrid: Boolean = false,
    val lastPlayerUri: String? = null,
)
