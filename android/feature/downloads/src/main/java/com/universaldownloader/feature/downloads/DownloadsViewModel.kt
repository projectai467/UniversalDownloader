package com.universaldownloader.feature.downloads

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.universaldownloader.core.domain.model.DownloadItem
import com.universaldownloader.core.domain.usecase.CancelDownloadUseCase
import com.universaldownloader.core.domain.usecase.ObserveDownloadsUseCase
import com.universaldownloader.core.domain.usecase.RetryDownloadUseCase
import com.universaldownloader.core.domain.repository.LibraryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DownloadsViewModel @Inject constructor(
    observeDownloads: ObserveDownloadsUseCase,
    private val cancel: CancelDownloadUseCase,
    private val retry: RetryDownloadUseCase,
    private val libraryRepository: LibraryRepository,
) : ViewModel() {
    val downloads: StateFlow<List<DownloadItem>> = observeDownloads()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun cancel(id: String) = viewModelScope.launch { cancel.invoke(id) }
    fun retry(id: String) = viewModelScope.launch { retry.invoke(id) }
    fun clearHistory() = viewModelScope.launch { libraryRepository.clearHistory() }
}
