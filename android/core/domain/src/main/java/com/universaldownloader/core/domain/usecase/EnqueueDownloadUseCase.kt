package com.universaldownloader.core.domain.usecase

import com.universaldownloader.core.domain.model.DownloadFormat
import com.universaldownloader.core.domain.repository.DownloadRepository
import javax.inject.Inject

class EnqueueDownloadUseCase @Inject constructor(private val repository: DownloadRepository) {
    suspend operator fun invoke(format: DownloadFormat): Result<String> = runCatching { repository.enqueue(format) }
}
