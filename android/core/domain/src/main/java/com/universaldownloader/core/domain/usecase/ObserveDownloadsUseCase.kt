package com.universaldownloader.core.domain.usecase

import com.universaldownloader.core.domain.repository.DownloadRepository
import javax.inject.Inject

class ObserveDownloadsUseCase @Inject constructor(private val repository: DownloadRepository) {
    operator fun invoke() = repository.observeDownloads()
}
