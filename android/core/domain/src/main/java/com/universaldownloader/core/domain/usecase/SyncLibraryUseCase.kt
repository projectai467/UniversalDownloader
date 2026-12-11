package com.universaldownloader.core.domain.usecase

import com.universaldownloader.core.domain.repository.LibraryRepository
import javax.inject.Inject

class SyncLibraryUseCase @Inject constructor(private val repository: LibraryRepository) {
    suspend operator fun invoke() = repository.syncAvailability()
}
