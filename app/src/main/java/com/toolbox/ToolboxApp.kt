package com.toolbox

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.toolbox.core.persistence.ThemeMode
import com.toolbox.core.ui.theme.ToolboxTheme
import com.toolbox.dashboard.DashboardScreen
import com.toolbox.favorites.FavoritesScreen
import com.toolbox.nav.Dashboard
import com.toolbox.nav.aiHubNavGraph
import com.toolbox.nav.conversionNavGraph
import com.toolbox.nav.everydayNavGraph
import com.toolbox.nav.measurementNavGraph
import com.toolbox.nav.mediaDocsNavGraph
import com.toolbox.nav.toolDestination
import com.toolbox.nav.utilitiesNavGraph
import com.toolbox.settings.SettingsScreen

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ToolboxApp(
    themeMode: ThemeMode,
    natureTheme: com.toolbox.core.persistence.NatureTheme = com.toolbox.core.persistence.NatureTheme.Default,
    launchToolId: String? = null,
    defaultScreenId: String = "dashboard",
) {
    ToolboxTheme(themeMode = themeMode, natureTheme = natureTheme) {
        Surface(modifier = Modifier.fillMaxSize()) {
            val navController = rememberNavController()

            // Root-hosted "Rate us" prompt disabled per request
            // Startup is always Dashboard
            val isDefaultTool = false
            val startDest: Any = Dashboard
            val initialTab = 0
            // Handle deep-link from Quick Settings tile
            androidx.compose.runtime.LaunchedEffect(launchToolId) {
                if (launchToolId != null) {
                    val destination = toolDestination(launchToolId)
                    if (destination != null) {
                        navController.navigate(destination)
                    }
                }
            }

            SharedTransitionLayout {
                NavHost(
                    navController = navController,
                    startDestination = startDest,
                    enterTransition = { fadeIn(tween(220, easing = EaseOutCubic)) + slideInHorizontally(tween(220, easing = EaseOutCubic)) { it / 4 } },
                    exitTransition = { fadeOut(tween(220, easing = EaseOutCubic)) },
                    popEnterTransition = { fadeIn(tween(220, easing = EaseOutCubic)) },
                    popExitTransition = { fadeOut(tween(220, easing = EaseOutCubic)) + slideOutHorizontally(tween(220, easing = EaseOutCubic)) { it / 4 } },
                ) {
                    composable<Dashboard> {
                        var selectedTab by rememberSaveable { mutableIntStateOf(initialTab) }

                        Scaffold(
                            topBar = {
                                Column(
                                    modifier = Modifier
                                        .statusBarsPadding()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                ) {
                                    Text(
                                        text = when (selectedTab) {
                                            1 -> "Favorites"
                                            2 -> "Settings"
                                            else -> "Sark Tools"
                                        },
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    if (selectedTab == 1) {
                                        Text(
                                            text = "Your pinned tools for quick access.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            },
                            bottomBar = {
                                NavigationBar {
                                    NavigationBarItem(
                                        selected = selectedTab == 0,
                                        onClick = { selectedTab = 0 },
                                        icon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
                                        label = { Text("Dashboard") },
                                    )
                                    NavigationBarItem(
                                        selected = selectedTab == 1,
                                        onClick = { selectedTab = 1 },
                                        icon = { Icon(Icons.Default.FavoriteBorder, contentDescription = null) },
                                        label = { Text("Favorites") },
                                    )
                                    NavigationBarItem(
                                        selected = selectedTab == 2,
                                        onClick = { selectedTab = 2 },
                                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                                        label = { Text("Settings") },
                                    )
                                }
                            },
                        ) { padding ->
                            Box(modifier = Modifier.padding(padding)) {
                                when (selectedTab) {
                                    0 -> DashboardScreen(
                                        onToolClick = { tool ->
                                            val destination = toolDestination(tool.id)
                                            if (destination != null) {
                                                navController.navigate(destination)
                                            }
                                        },
                                        sharedTransitionScope = this@SharedTransitionLayout,
                                        animatedVisibilityScope = this@composable,
                                    )
                                    1 -> FavoritesScreen(
                                        onToolClick = { tool ->
                                            val destination = toolDestination(tool.id)
                                            if (destination != null) {
                                                navController.navigate(destination)
                                            }
                                        },
                                        onBrowseAll = { selectedTab = 0 },
                                    )
                                    2 -> SettingsScreen()
                                }
                            }
                        }
                    }


                    everydayNavGraph(navController, this@SharedTransitionLayout, startDest, isDefaultTool)
                    conversionNavGraph(navController, this@SharedTransitionLayout, startDest, isDefaultTool)
                    measurementNavGraph(navController, this@SharedTransitionLayout, startDest, isDefaultTool)
                    mediaDocsNavGraph(navController, this@SharedTransitionLayout, startDest, isDefaultTool)
                    aiHubNavGraph(navController, this@SharedTransitionLayout, startDest, isDefaultTool)
                    utilitiesNavGraph(navController, this@SharedTransitionLayout, startDest, isDefaultTool)
                }
            }
        }
    }
}
