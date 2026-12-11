package com.universaldownloader.core.domain.usecase

import com.universaldownloader.core.domain.repository.DownloadRepository
import javax.inject.Inject

class RetryDownloadUseCase @Inject constructor(private val repository: DownloadRepository) {
    suspend operator fun invoke(id: String) = repository.retry(id)
}
