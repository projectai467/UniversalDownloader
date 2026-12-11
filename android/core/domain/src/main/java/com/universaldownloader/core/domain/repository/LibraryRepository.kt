package com.universaldownloader.core.domain.repository

import com.universaldownloader.core.domain.model.LibraryMedia
import kotlinx.coroutines.flow.Flow

interface LibraryRepository {
    fun observeMedia(query: String, sort: String): Flow<List<LibraryMedia>>
    suspend fun syncAvailability()
    suspend fun savePlaybackPosition(id: String, positionMs: Long)
    suspend fun removeFromLibrary(id: String)
    suspend fun clearHistory()
}
