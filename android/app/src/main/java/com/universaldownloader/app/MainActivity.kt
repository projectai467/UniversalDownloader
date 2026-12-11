package com.universaldownloader.app

import android.os.Bundle
import android.os.Build
import android.Manifest
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.hilt.navigation.compose.hiltViewModel
import dagger.hilt.android.AndroidEntryPoint
import com.universaldownloader.core.designsystem.UniversalDownloaderTheme
import com.universaldownloader.feature.downloads.DownloadsScreen
import com.universaldownloader.feature.home.HomeRoute
import com.universaldownloader.feature.library.LibraryScreen
import com.universaldownloader.feature.settings.SettingsScreen

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val permissions = buildList {
            if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
            if (Build.VERSION.SDK_INT <= 28) add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
        if (permissions.isNotEmpty()) requestPermissions(permissions.toTypedArray(), 7001)
        enableEdgeToEdge()
        setContent { UniversalDownloaderApp() }
    }
}

private data class AppDestination(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)

private val destinations = listOf(
    AppDestination("home", "Home", Icons.Outlined.Home),
    AppDestination("downloads", "Downloads", Icons.Outlined.Download),
    AppDestination("library", "Library", Icons.Outlined.VideoLibrary),
    AppDestination("settings", "Settings", Icons.Outlined.Settings),
)

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun UniversalDownloaderApp() {
    var darkTheme by rememberSaveable { mutableStateOf(false) }
    UniversalDownloaderTheme(darkTheme = darkTheme) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: "home"
        val currentDestination = destinations.firstOrNull { it.route == currentRoute } ?: destinations.first()
        val navigateTo: (String) -> Unit = { route ->
            navController.navigate(route) {
                popUpTo("home") { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(currentDestination.label, style = MaterialTheme.typography.titleLarge) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                )
            },
            containerColor = MaterialTheme.colorScheme.background,
        ) { contentPadding ->
            BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(contentPadding)) {
                val expanded = maxWidth >= 600.dp
                Row(modifier = Modifier.fillMaxSize()) {
                    if (expanded) {
                        AppNavigationRail(currentRoute, navigateTo)
                    }
                    Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                        NavHost(
                            navController = navController,
                            startDestination = "home",
                            modifier = Modifier.weight(1f),
                        ) {
                            composable(
                                route = "home",
                                enterTransition = { fadeIn(tween(220)) },
                                exitTransition = { fadeOut(tween(140)) },
                            ) {
                                HomeRoute(
                                    viewModel = hiltViewModel(),
                                    onDownloadQueued = { navigateTo("downloads") },
                                )
                            }
                            composable(
                                route = "downloads",
                                enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(260)) + fadeIn(tween(220)) },
                                exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(220)) + fadeOut(tween(140)) },
                            ) { DownloadsScreen() }
                            composable(
                                route = "library",
                                enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(260)) + fadeIn(tween(220)) },
                                exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(220)) + fadeOut(tween(140)) },
                            ) { LibraryScreen() }
                            composable(
                                route = "settings",
                                enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(260)) + fadeIn(tween(220)) },
                                exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(220)) + fadeOut(tween(140)) },
                            ) {
                                SettingsScreen(darkMode = darkTheme, onDarkModeChange = { darkTheme = it })
                            }
                        }
                        if (!expanded) AppNavigationBar(currentRoute, navigateTo)
                    }
                }
            }
        }
    }
}

@Composable
private fun AppNavigationBar(currentRoute: String, onNavigate: (String) -> Unit) {
    NavigationBar {
        destinations.forEach { destination ->
            NavigationBarItem(
                selected = currentRoute == destination.route,
                onClick = { onNavigate(destination.route) },
                icon = { Icon(destination.icon, contentDescription = null) },
                label = { Text(destination.label, fontSize = 12.sp) },
            )
        }
    }
}

@Composable
private fun AppNavigationRail(currentRoute: String, onNavigate: (String) -> Unit) {
    NavigationRail {
        destinations.forEach { destination ->
            NavigationRailItem(
                selected = currentRoute == destination.route,
                onClick = { onNavigate(destination.route) },
                icon = { Icon(destination.icon, contentDescription = null) },
                label = { Text(destination.label, fontSize = 12.sp) },
            )
        }
    }
}
