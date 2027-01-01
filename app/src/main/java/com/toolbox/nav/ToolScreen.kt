package com.toolbox.nav

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.toolbox.core.ui.components.ToolScaffold
import com.toolbox.dashboard.allTools
import kotlinx.coroutines.launch

/** Shared chrome wrapper for every tool destination (top bar, help, favorites, accent theme). */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun ToolScreen(
    title: String,
    toolId: String,
    navController: NavController,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    isDefaultRoot: Boolean = false,
    accent: androidx.compose.ui.graphics.Color? = null,
    content: @Composable () -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val repository = remember { com.toolbox.core.persistence.UserPreferencesRepository(context) }
    val favoriteIds by repository.favoriteToolIds.collectAsState(initial = emptySet())
    val isFavorite = toolId in favoriteIds
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    // When this tool IS the default root and has no previous back stack entry (i.e. the user
    // launched the app directly into this tool), intercept BOTH the system back gesture and the
    // scaffold back button so they navigate to Dashboard instead of exiting the app.
    val isAtRoot = isDefaultRoot && navController.previousBackStackEntry == null
    BackHandler(enabled = isAtRoot) {
        navController.navigate(Dashboard) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }
    val onBack: () -> Unit = if (isAtRoot) {
        {
            navController.navigate(Dashboard) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    } else {
        { navController.popBackStack() }
    }

    val toolMeta = remember(toolId) { allTools.find { it.id == toolId } }
    val helpText = toolMeta?.description?.takeIf { it.isNotBlank() }

    val sharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                rememberSharedContentState(key = "tool_$toolId"),
                animatedVisibilityScope = animatedVisibilityScope,
                resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
                enter = fadeIn(),
                exit = fadeOut(),
            )
        }
    } else {
        Modifier
    }

    ToolScaffold(
        title = title,
        onBack = onBack,
        modifier = sharedModifier,
        helpText = helpText,
        actions = {
            IconButton(onClick = { scope.launch { repository.toggleFavorite(toolId) } }) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                    tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (accent != null) {
                androidx.compose.runtime.CompositionLocalProvider(
                    com.toolbox.core.ui.LocalAccent provides accent,
                ) {
                    // Recolor the tool's content so buttons, result numbers, chips and sliders
                    // pick up the tool's vivid accent automatically.
                    MaterialTheme(
                        colorScheme = MaterialTheme.colorScheme.copy(
                            primary = accent,
                            onPrimary = androidx.compose.ui.graphics.Color.White,
                            outline = accent,
                            outlineVariant = accent.copy(alpha = 0.5f),
                        ),
                        typography = MaterialTheme.typography,
                        shapes = MaterialTheme.shapes,
                    ) {
                        com.toolbox.core.ui.PlayfulEntrance {
                            Column(modifier = Modifier.fillMaxSize()) {
                                val toolIcon = toolMeta?.icon
                                if (toolIcon != null) {
                                    com.toolbox.core.ui.ToolIntro(icon = toolIcon, title = title, subtitle = helpText)
                                }
                                Box(modifier = Modifier.weight(1f).fillMaxWidth()) { content() }
                            }
                        }
                    }
                }
            } else {
                content()
            }
        }
    }
}
