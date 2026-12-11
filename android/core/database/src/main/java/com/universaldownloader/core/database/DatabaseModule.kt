package com.universaldownloader.core.database

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "universal-downloader.db")
            .addMigrations(object : Migration(1, 2) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("""CREATE TABLE IF NOT EXISTS downloads (id TEXT NOT NULL PRIMARY KEY, url TEXT NOT NULL, fileName TEXT NOT NULL, mimeType TEXT NOT NULL, expectedBytes INTEGER, status TEXT NOT NULL, downloadedBytes INTEGER NOT NULL, totalBytes INTEGER, localUri TEXT, error TEXT, createdAt INTEGER NOT NULL)""")
                }
            }, object : Migration(2, 3) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("CREATE TABLE IF NOT EXISTS app_settings (id INTEGER NOT NULL PRIMARY KEY, darkTheme INTEGER NOT NULL, storageLocation TEXT, preferredQuality TEXT, allowMobileNetwork INTEGER NOT NULL, libraryGrid INTEGER NOT NULL, lastPlayerUri TEXT)")
                    // Phase 1 used app_preferences. Older installs may not have that table.
                    val hasPreferences = db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='app_preferences'").use { it.moveToFirst() }
                    if (hasPreferences) db.execSQL("INSERT OR IGNORE INTO app_settings (id, darkTheme, storageLocation, preferredQuality, allowMobileNetwork, libraryGrid, lastPlayerUri) SELECT id, darkTheme, storageLocation, preferredQuality, allowMobileNetwork, 0, NULL FROM app_preferences")
                    db.execSQL("CREATE TABLE IF NOT EXISTS download_history (id TEXT NOT NULL PRIMARY KEY, downloadId TEXT, url TEXT NOT NULL, fileName TEXT NOT NULL, mimeType TEXT NOT NULL, status TEXT NOT NULL, bytes INTEGER, localUri TEXT, error TEXT, downloadedAt INTEGER NOT NULL)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS media (id TEXT NOT NULL PRIMARY KEY, uri TEXT NOT NULL, fileName TEXT NOT NULL, mimeType TEXT NOT NULL, sizeBytes INTEGER NOT NULL, downloadedAt INTEGER NOT NULL, available INTEGER NOT NULL, playbackPositionMs INTEGER NOT NULL, lastPlayedAt INTEGER)")
                    db.execSQL("DROP TABLE IF EXISTS app_preferences")
                }
            }).build()
}
