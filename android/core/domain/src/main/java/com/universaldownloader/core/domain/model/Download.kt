package com.universaldownloader.core.domain.model

enum class DownloadStatus { Pending, Preparing, Downloading, Completed, Failed, Cancelled }

data class DownloadItem(
    val id: String,
    val fileName: String,
    val status: DownloadStatus,
    val downloadedBytes: Long,
    val totalBytes: Long?,
    val localUri: String?,
    val error: String?,
)

data class DownloadFormat(
    val url: String,
    val label: String,
    val mimeType: String,
    val sizeBytes: Long? = null,
    val resolution: String? = null,
)

data class LibraryMedia(
    val id: String,
    val uri: String,
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val downloadedAt: Long,
    val available: Boolean,
    val playbackPositionMs: Long,
)
