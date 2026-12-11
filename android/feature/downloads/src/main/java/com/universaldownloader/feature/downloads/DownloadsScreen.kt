package com.universaldownloader.feature.downloads

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.universaldownloader.core.designsystem.EmptyState
import com.universaldownloader.core.designsystem.SectionHeader
import com.universaldownloader.core.designsystem.StatusPill
import com.universaldownloader.core.domain.model.DownloadItem
import com.universaldownloader.core.domain.model.DownloadStatus

@Composable
fun DownloadsScreen(viewModel: DownloadsViewModel = hiltViewModel()) {
    val downloads by viewModel.downloads.collectAsStateWithLifecycle()
    Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Downloads", style = MaterialTheme.typography.headlineLarge)
            Text("Transfers are validated, queued, and saved to your device.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        SectionHeader("Queue")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Button(onClick = viewModel::clearHistory) { Icon(Icons.Outlined.DeleteSweep, null); Text("Clear history") }
        }
        if (downloads.isEmpty()) EmptyState("Nothing here yet", "Approved direct media downloads will appear here.", Icons.Outlined.CloudDownload)
        downloads.forEach { item -> DownloadRow(item, viewModel::cancel, viewModel::retry) }
        Text("Pause and resume are not advertised; this engine supports cancellation and retry from the beginning.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DownloadRow(item: DownloadItem, onCancel: (String) -> Unit, onRetry: (String) -> Unit) {
    val totalBytes = item.totalBytes
    val progress = if (totalBytes != null && totalBytes > 0) item.downloadedBytes.toFloat() / totalBytes else 0f
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = MaterialTheme.shapes.large) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Outlined.CloudDownload, contentDescription = null, modifier = Modifier.size(28.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(item.fileName, style = MaterialTheme.typography.titleMedium)
                    Text(item.error ?: item.status.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                StatusPill(item.status.name, Icons.Outlined.CloudDownload)
            }
            if (item.status == DownloadStatus.Downloading || item.status == DownloadStatus.Preparing || item.status == DownloadStatus.Pending) LinearProgressIndicator(progress = { progress }, Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                if (item.status in setOf(DownloadStatus.Pending, DownloadStatus.Preparing, DownloadStatus.Downloading)) IconButton(onClick = { onCancel(item.id) }) { Icon(Icons.Outlined.StopCircle, "Cancel") }
                if (item.status == DownloadStatus.Failed || item.status == DownloadStatus.Cancelled) Button(onClick = { onRetry(item.id) }) { Icon(Icons.Outlined.Refresh, null); Text("Retry") }
            }
        }
    }
}
