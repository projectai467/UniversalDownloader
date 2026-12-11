package com.universaldownloader.core.domain.usecase

import com.universaldownloader.core.domain.repository.LibraryRepository
import javax.inject.Inject

class ObserveLibraryUseCase @Inject constructor(private val repository: LibraryRepository) {
    operator fun invoke(query: String, sort: String) = repository.observeMedia(query, sort)
}
