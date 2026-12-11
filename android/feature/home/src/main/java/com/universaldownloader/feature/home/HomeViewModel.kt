package com.universaldownloader.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.universaldownloader.core.domain.model.AppReadiness
import com.universaldownloader.core.domain.usecase.ObserveAppReadinessUseCase
import com.universaldownloader.core.network.ApiService
import com.universaldownloader.core.network.InspectRequest
import com.universaldownloader.core.network.FormatDescriptor
import com.universaldownloader.core.domain.model.DownloadFormat
import com.universaldownloader.core.domain.usecase.EnqueueDownloadUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val url: String = "",
    val isReady: Boolean = false,
    val isLoading: Boolean = false,
    val contentState: HomeContentState = HomeContentState.Idle,
    val previewTitle: String = "Link ready to inspect",
    val platformName: String = "Unknown platform",
    val metadataStatus: String = "not_available",
    val downloadAvailable: Boolean = false,
    val message: String? = null,
    val normalizedUrl: String? = null,
    val downloadId: String? = null,
    val selectedFormat: FormatDescriptor? = null,
)

enum class HomeContentState { Idle, Loading, Preview, Error }

@HiltViewModel
class HomeViewModel @Inject constructor(
    observeAppReadiness: ObserveAppReadinessUseCase,
    private val apiService: ApiService,
    private val enqueueDownload: EnqueueDownloadUseCase,
) : ViewModel() {
    private val mutableUiState = kotlinx.coroutines.flow.MutableStateFlow(HomeUiState())
    private var inspectJob: kotlinx.coroutines.Job? = null
    val uiState: StateFlow<HomeUiState> = mutableUiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeAppReadiness().collect { readiness ->
                mutableUiState.value = mutableUiState.value.copy(isReady = readiness == AppReadiness)
            }
        }
    }

    fun onUrlChange(value: String) {
        inspectJob?.cancel()
        mutableUiState.value = mutableUiState.value.copy(url = value, isLoading = false, contentState = HomeContentState.Idle)
    }

    fun clearUrl() = onUrlChange("")

    fun inspectUrl() {
        val current = mutableUiState.value
        if (current.url.isBlank()) return
        inspectJob?.cancel()
        mutableUiState.value = current.copy(isLoading = true, contentState = HomeContentState.Loading)
        inspectJob = viewModelScope.launch {
            runCatching { apiService.inspect(InspectRequest(current.url)) }
                .onSuccess { response ->
                    mutableUiState.value = current.copy(
                        isLoading = false,
                        contentState = HomeContentState.Preview,
                        previewTitle = response.metadata.title ?: "Link recognized",
                        platformName = response.platformName,
                        metadataStatus = response.metadata.status,
                        downloadAvailable = response.downloadAvailable,
                        message = response.note,
                        normalizedUrl = response.normalizedUrl,
                        downloadId = null,
                        selectedFormat = response.formats.firstOrNull(),
                    )
                }
                .onFailure { error ->
                    mutableUiState.value = current.copy(
                        isLoading = false,
                        contentState = HomeContentState.Error,
                        message = error.message ?: "The link could not be inspected.",
                    )
                }
        }
    }

    fun download(onQueued: () -> Unit = {}) {
        val current = mutableUiState.value
        val url = current.normalizedUrl ?: return
        if (!current.downloadAvailable) return
        viewModelScope.launch {
            val format = current.selectedFormat ?: return@launch
            enqueueDownload(DownloadFormat(url, format.quality, format.mimeType, format.sizeBytes, format.quality)).onSuccess { id ->
                mutableUiState.value = mutableUiState.value.copy(downloadId = id, message = "Added to Downloads. The transfer will start when the network is available.")
                onQueued()
            }.onFailure { error ->
                mutableUiState.value = mutableUiState.value.copy(message = error.message ?: "This media URL is not eligible for download.")
            }
        }
    }
}
