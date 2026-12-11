package com.universaldownloader.feature.library

import android.graphics.Bitmap
import android.os.Build
import android.util.Size
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.compose.ui.viewinterop.AndroidView
import com.universaldownloader.core.designsystem.EmptyState
import com.universaldownloader.core.designsystem.SectionHeader
import com.universaldownloader.core.domain.model.LibraryMedia
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibraryScreen(viewModel: LibraryViewModel = hiltViewModel()) {
    val media by viewModel.media.collectAsStateWithLifecycle()
    val query by viewModel.queryText.collectAsStateWithLifecycle()
    val sort by viewModel.sortKey.collectAsStateWithLifecycle()
    var grid by remember { mutableStateOf(false) }
    var sortMenu by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<LibraryMedia?>(null) }
    if (selected != null) {
        VideoPlayerScreen(selected!!, onBack = { selected = null }, onSavePosition = viewModel::savePosition)
        return
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Library", style = MaterialTheme.typography.headlineLarge)
            Text("Local videos remain available independently from download history.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        OutlinedTextField(query, viewModel::setQuery, Modifier.fillMaxWidth(), placeholder = { Text("Search videos") }, leadingIcon = { Icon(Icons.Outlined.Search, null) }, singleLine = true)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SectionHeader("Downloaded videos", Modifier.weight(1f))
            IconButton(onClick = { grid = !grid }) { Icon(if (grid) Icons.Outlined.List else Icons.Outlined.GridView, "Toggle layout") }
            Box {
                IconButton(onClick = { sortMenu = true }) { Icon(Icons.Outlined.MoreVert, "Sort library") }
                DropdownMenu(sortMenu, { sortMenu = false }) {
                    listOf("recent" to "Recent", "name" to "Name", "size" to "Size").forEach { (key, label) -> DropdownMenuItem({ Text(label) }, { viewModel.setSort(key); sortMenu = false }) }
                }
            }
        }
        if (media.isEmpty()) EmptyState("Your library is empty", if (query.isBlank()) "Completed downloads will appear here." else "No videos match \"$query\".", Icons.Outlined.VideoLibrary)
        else if (grid) LazyVerticalGrid(GridCells.Adaptive(160.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) { items(media, key = { it.id }) { item -> MediaCard(item, true, { selected = item }, { viewModel.removeFromLibrary(item.id) }) } }
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) { items(media, key = { it.id }) { item -> MediaCard(item, false, { selected = item }, { viewModel.removeFromLibrary(item.id) }) } }
    }
}

@Composable
private fun MediaCard(item: LibraryMedia, grid: Boolean, onPlay: () -> Unit, onRemove: () -> Unit) {
    var menuOpen by remember { mutableStateOf(false) }
    Card(onClick = { if (item.available) onPlay() }, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            VideoThumbnail(item.uri, Modifier.fillMaxWidth().height(if (grid) 100.dp else 72.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(item.fileName, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                    Text(
                        if (item.available) "${formatBytes(item.sizeBytes)} • ${DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(item.downloadedAt))}"
                        else "File unavailable • ${DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(item.downloadedAt))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (item.available) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                    )
                }
                if (item.available) IconButton(onClick = onPlay) { Icon(Icons.Outlined.PlayArrow, "Play") }
                Box {
                    IconButton(onClick = { menuOpen = true }) { Icon(Icons.Outlined.MoreVert, "More actions") }
                    DropdownMenu(menuOpen, { menuOpen = false }) {
                        DropdownMenuItem(text = { Text("Remove from library") }, onClick = { menuOpen = false; onRemove() })
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoThumbnail(uri: String, modifier: Modifier) {
    val context = LocalContext.current
    var bitmap by remember(uri) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(uri) { if (Build.VERSION.SDK_INT >= 29) bitmap = runCatching { context.contentResolver.loadThumbnail(android.net.Uri.parse(uri), Size(480, 270), null) }.getOrNull() }
    if (bitmap != null) androidx.compose.foundation.Image(bitmap!!.asImageBitmap(), null, modifier, contentScale = ContentScale.Crop)
    else Box(modifier, contentAlignment = Alignment.Center) { Icon(Icons.Outlined.VideoLibrary, null) }
}

@Composable
private fun VideoPlayerScreen(item: LibraryMedia, onBack: () -> Unit, onSavePosition: (String, Long) -> Unit) {
    val context = LocalContext.current
    val player = remember(item.uri) { ExoPlayer.Builder(context).build().apply { setMediaItem(MediaItem.fromUri(item.uri)); seekTo(item.playbackPositionMs); prepare() } }
    var fullscreen by remember { mutableStateOf(false) }
    DisposableEffect(player) { onDispose { onSavePosition(item.id, player.currentPosition); player.release() } }
    if (fullscreen) {
        Box(Modifier.fillMaxSize()) {
            AndroidView({ PlayerView(it).apply { this.player = player; useController = true } }, Modifier.fillMaxSize())
            IconButton(onClick = { fullscreen = false }, modifier = Modifier.align(Alignment.TopStart)) { Text("×") }
        }
    } else {
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onBack) { Text("‹") }; Text(item.fileName, style = MaterialTheme.typography.titleMedium) }
            AndroidView({ PlayerView(it).apply { this.player = player; useController = true } }, Modifier.fillMaxWidth().height(240.dp))
            IconButton(onClick = { fullscreen = true }) { Text("Fullscreen") }
        }
    }
}

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1_000_000_000 -> "%.1f GB".format(bytes / 1_000_000_000.0)
    bytes >= 1_000_000 -> "%.1f MB".format(bytes / 1_000_000.0)
    else -> "%.1f KB".format(bytes / 1_000.0)
}
