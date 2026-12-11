package com.universaldownloader.feature.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.universaldownloader.core.designsystem.ActionButton
import com.universaldownloader.core.designsystem.EmptyState
import com.universaldownloader.core.designsystem.InfoCard
import com.universaldownloader.core.designsystem.MediaThumbnail
import com.universaldownloader.core.designsystem.SectionHeader
import com.universaldownloader.core.designsystem.StatusPill

@Composable
fun HomeRoute(viewModel: HomeViewModel, onDownloadQueued: () -> Unit = {}) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current
    HomeScreen(
        state = state,
        onUrlChange = viewModel::onUrlChange,
        onPaste = { viewModel.onUrlChange(clipboard.getText()?.text.orEmpty()) },
        onClear = viewModel::clearUrl,
        onInspect = viewModel::inspectUrl,
        onDownload = { viewModel.download(onDownloadQueued) },
        onRetry = viewModel::inspectUrl,
    )
}

@Composable
private fun HomeScreen(
    state: HomeUiState,
    onUrlChange: (String) -> Unit,
    onPaste: () -> Unit,
    onClear: () -> Unit,
    onInspect: () -> Unit,
    onRetry: () -> Unit,
    onDownload: () -> Unit,
) {
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Download anything, simply.", style = MaterialTheme.typography.headlineLarge)
            Text(
                "Paste a link to inspect it. Only explicitly approved direct media sources can be downloaded.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        UrlInputCard(
            url = state.url,
            isLoading = state.isLoading,
            onUrlChange = onUrlChange,
            onPaste = onPaste,
            onClear = onClear,
            onInspect = onInspect,
        )

        AnimatedContent(
            targetState = state.contentState,
            transitionSpec = { fadeIn().togetherWith(fadeOut()) },
            label = "home-content-state",
        ) { contentState ->
            when (contentState) {
                HomeContentState.Idle -> RecentDownloads()
                HomeContentState.Loading -> LoadingPreview()
                HomeContentState.Error -> InfoCard(
                    title = "We couldn't inspect that link",
                    message = state.message ?: "Check the URL and try again.",
                    icon = Icons.Outlined.Link,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
                HomeContentState.Preview -> PreviewCard(state = state, onDownload = onDownload)
            }
        }

        if (state.contentState == HomeContentState.Error) {
            ActionButton("Try again", onRetry, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun UrlInputCard(
    url: String,
    isLoading: Boolean,
    onUrlChange: (String) -> Unit,
    onPaste: () -> Unit,
    onClear: () -> Unit,
    onInspect: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = url,
                onValueChange = onUrlChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Video or media URL") },
                placeholder = { Text("https://example.com/video") },
                leadingIcon = { Icon(Icons.Outlined.Link, contentDescription = null) },
                trailingIcon = {
                    if (url.isNotBlank()) IconButton(onClick = onClear) { Icon(Icons.Outlined.Clear, "Clear URL") }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { onInspect() }),
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                androidx.compose.material3.OutlinedButton(onClick = onPaste, modifier = Modifier.weight(1f), shape = MaterialTheme.shapes.medium) {
                    Icon(Icons.Outlined.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Paste")
                }
                ActionButton("Inspect link", onInspect, modifier = Modifier.weight(1f), enabled = url.isNotBlank(), loading = isLoading)
            }
        }
    }
}

@Composable
private fun PreviewCard(state: HomeUiState, onDownload: () -> Unit = {}) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader("Ready to review")
        Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    MediaThumbnail("VIDEO", Modifier.size(width = 96.dp, height = 72.dp), Icons.Outlined.PlayCircle)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(state.previewTitle, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text("Detected from ${state.platformName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    StatusPill(state.metadataStatus.replace('_', ' '), Icons.Outlined.CheckCircle)
                }
            Text("Available formats", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(if (state.downloadAvailable) "Ready to download" else "Inspection only", Icons.Outlined.Link)
                }
                if (state.downloadAvailable) {
                    ActionButton(
                        label = if (state.downloadId == null) "Add to Downloads" else "Added to Downloads",
                        onClick = onDownload,
                        enabled = state.downloadId == null,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(state.message ?: "The file will be checked and saved to your device.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    InfoCard(
                        title = "This link can’t be downloaded here",
                        message = "Downloads currently support direct MP4, WebM, or MOV links from approved hosts. You can still inspect this link, or try a direct media URL.",
                        icon = Icons.Outlined.Link,
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentDownloads() {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader("Recent downloads")
        EmptyState(
            title = "Your library is waiting",
            message = "Inspected media will appear here once downloads are available.",
            icon = Icons.Outlined.VideoLibrary,
        )
    }
}

@Composable
private fun LoadingPreview() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Inspecting link…", style = MaterialTheme.typography.titleMedium)
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
    }
}
