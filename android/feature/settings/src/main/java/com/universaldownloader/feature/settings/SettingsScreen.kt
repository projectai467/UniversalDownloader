package com.universaldownloader.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.universaldownloader.core.designsystem.InfoCard
import com.universaldownloader.core.designsystem.SectionHeader

@Composable
fun SettingsScreen(darkMode: Boolean, onDarkModeChange: (Boolean) -> Unit) {
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Settings", style = MaterialTheme.typography.headlineLarge)
            Text("Tune Universal Downloader to your workflow.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        SectionHeader("Appearance")
        ListItem(
            headlineContent = { Text("Dark theme") },
            supportingContent = { Text("Use a darker palette in low-light environments") },
            leadingContent = { Icon(Icons.Outlined.DarkMode, contentDescription = null) },
            trailingContent = { Switch(checked = darkMode, onCheckedChange = onDarkModeChange) },
        )
        HorizontalDivider()
        SectionHeader("Download preferences")
        SettingsRow(Icons.Outlined.Folder, "Storage location", "Choose where videos will be saved")
        SettingsRow(Icons.Outlined.Settings, "Quality preference", "Select a default quality when downloads are enabled")
        SettingsRow(Icons.Outlined.Wifi, "Network preferences", "Control downloads over mobile data")
        HorizontalDivider()
        SectionHeader("About")
        SettingsRow(Icons.Outlined.Info, "Universal Downloader", "Phase 2 UI foundation · Version 0.1.0")
        InfoCard("Preferences are local", "Download history, library records, and playback position are stored on this device.", Icons.Outlined.Language)
    }
}

@Composable
private fun SettingsRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, description: String) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(description) },
        leadingContent = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
    )
}
