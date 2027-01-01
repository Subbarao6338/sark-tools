package com.toolbox.core.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.toolbox.core.persistence.NatureTheme
import com.toolbox.core.persistence.ThemeMode

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    secondary = Secondary,
    onSecondary = OnSecondary,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,
    tertiary = Tertiary,
    onTertiary = OnTertiary,
    tertiaryContainer = TertiaryContainer,
    onTertiaryContainer = OnTertiaryContainer,
    error = Error,
    onError = OnError,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,
    outline = Outline,
    outlineVariant = OutlineVariant,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
)

@Composable
fun ToolboxTheme(
    themeMode: ThemeMode = ThemeMode.System,
    natureTheme: NatureTheme = NatureTheme.Default,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
        ThemeMode.System -> isSystemInDarkTheme()
    }

    val context = LocalContext.current
    val colorScheme = when (natureTheme) {
        NatureTheme.Default -> {
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                    if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
                }
                isDark -> DarkColorScheme
                else -> LightColorScheme
            }
        }
        NatureTheme.Forest -> if (isDark) {
            DarkColorScheme.copy(
                primary = DarkForestPrimary,
                onPrimary = DarkForestOnPrimary,
                primaryContainer = DarkForestPrimaryContainer,
                onPrimaryContainer = DarkForestOnPrimaryContainer,
                secondary = DarkForestSecondary,
                tertiary = DarkForestTertiary,
                background = DarkForestBackground,
                surface = DarkForestSurface,
                surfaceContainerLowest = androidx.compose.ui.graphics.Color(0xFF050F09),
                surfaceContainerLow = androidx.compose.ui.graphics.Color(0xFF0C1F14),
                surfaceContainer = androidx.compose.ui.graphics.Color(0xFF12281B),
                surfaceContainerHigh = androidx.compose.ui.graphics.Color(0xFF183323),
                surfaceContainerHighest = androidx.compose.ui.graphics.Color(0xFF203F2C),
            )
        } else {
            LightColorScheme.copy(
                primary = ForestPrimary,
                onPrimary = ForestOnPrimary,
                primaryContainer = ForestPrimaryContainer,
                onPrimaryContainer = ForestOnPrimaryContainer,
                secondary = ForestSecondary,
                tertiary = ForestTertiary,
                background = ForestBackground,
                surface = ForestSurface,
                surfaceContainerLowest = androidx.compose.ui.graphics.Color.White,
                surfaceContainerLow = androidx.compose.ui.graphics.Color(0xFFEBF6EE),
                surfaceContainer = androidx.compose.ui.graphics.Color(0xFFE0F0E4),
                surfaceContainerHigh = androidx.compose.ui.graphics.Color(0xFFD4E9DA),
                surfaceContainerHighest = androidx.compose.ui.graphics.Color(0xFFC8E2CF),
            )
        }
        NatureTheme.Ocean -> if (isDark) {
            DarkColorScheme.copy(
                primary = DarkOceanPrimary,
                onPrimary = DarkOceanOnPrimary,
                primaryContainer = DarkOceanPrimaryContainer,
                onPrimaryContainer = DarkOceanOnPrimaryContainer,
                secondary = DarkOceanSecondary,
                tertiary = DarkOceanTertiary,
                background = DarkOceanBackground,
                surface = DarkOceanSurface,
                surfaceContainerLowest = androidx.compose.ui.graphics.Color(0xFF050D15),
                surfaceContainerLow = androidx.compose.ui.graphics.Color(0xFF0C1B2A),
                surfaceContainer = androidx.compose.ui.graphics.Color(0xFF112336),
                surfaceContainerHigh = androidx.compose.ui.graphics.Color(0xFF172D44),
                surfaceContainerHighest = androidx.compose.ui.graphics.Color(0xFF1F3853),
            )
        } else {
            LightColorScheme.copy(
                primary = OceanPrimary,
                onPrimary = OceanOnPrimary,
                primaryContainer = OceanPrimaryContainer,
                onPrimaryContainer = OceanOnPrimaryContainer,
                secondary = OceanSecondary,
                tertiary = OceanTertiary,
                background = OceanBackground,
                surface = OceanSurface,
                surfaceContainerLowest = androidx.compose.ui.graphics.Color.White,
                surfaceContainerLow = androidx.compose.ui.graphics.Color(0xFFEBF3FA),
                surfaceContainer = androidx.compose.ui.graphics.Color(0xFFE2EDF7),
                surfaceContainerHigh = androidx.compose.ui.graphics.Color(0xFFD8E6F3),
                surfaceContainerHighest = androidx.compose.ui.graphics.Color(0xFFCEE0EF),
            )
        }
        NatureTheme.Sunset -> if (isDark) {
            DarkColorScheme.copy(
                primary = DarkSunsetPrimary,
                onPrimary = DarkSunsetOnPrimary,
                primaryContainer = DarkSunsetPrimaryContainer,
                onPrimaryContainer = DarkSunsetOnPrimaryContainer,
                secondary = DarkSunsetSecondary,
                tertiary = DarkSunsetTertiary,
                background = DarkSunsetBackground,
                surface = DarkSunsetSurface,
                surfaceContainerLowest = androidx.compose.ui.graphics.Color(0xFF120904),
                surfaceContainerLow = androidx.compose.ui.graphics.Color(0xFF23130B),
                surfaceContainer = androidx.compose.ui.graphics.Color(0xFF2B180E),
                surfaceContainerHigh = androidx.compose.ui.graphics.Color(0xFF352014),
                surfaceContainerHighest = androidx.compose.ui.graphics.Color(0xFF40281A),
            )
        } else {
            LightColorScheme.copy(
                primary = SunsetPrimary,
                onPrimary = SunsetOnPrimary,
                primaryContainer = SunsetPrimaryContainer,
                onPrimaryContainer = SunsetOnPrimaryContainer,
                secondary = SunsetSecondary,
                tertiary = SunsetTertiary,
                background = SunsetBackground,
                surface = SunsetSurface,
                surfaceContainerLowest = androidx.compose.ui.graphics.Color.White,
                surfaceContainerLow = androidx.compose.ui.graphics.Color(0xFFFFF1E7),
                surfaceContainer = androidx.compose.ui.graphics.Color(0xFFFCE8DA),
                surfaceContainerHigh = androidx.compose.ui.graphics.Color(0xFFF6DFCE),
                surfaceContainerHighest = androidx.compose.ui.graphics.Color(0xFFEED5C2),
            )
        }
        NatureTheme.CherryBlossom -> if (isDark) {
            DarkColorScheme.copy(
                primary = DarkBlossomPrimary,
                onPrimary = DarkBlossomOnPrimary,
                primaryContainer = DarkBlossomPrimaryContainer,
                onPrimaryContainer = DarkBlossomOnPrimaryContainer,
                secondary = DarkBlossomSecondary,
                tertiary = DarkBlossomTertiary,
                background = DarkBlossomBackground,
                surface = DarkBlossomSurface,
                surfaceContainerLowest = androidx.compose.ui.graphics.Color(0xFF14060D),
                surfaceContainerLow = androidx.compose.ui.graphics.Color(0xFF250E1B),
                surfaceContainer = androidx.compose.ui.graphics.Color(0xFF2E1322),
                surfaceContainerHigh = androidx.compose.ui.graphics.Color(0xFF38192A),
                surfaceContainerHighest = androidx.compose.ui.graphics.Color(0xFF431F33),
            )
        } else {
            LightColorScheme.copy(
                primary = BlossomPrimary,
                onPrimary = BlossomOnPrimary,
                primaryContainer = BlossomPrimaryContainer,
                onPrimaryContainer = BlossomOnPrimaryContainer,
                secondary = BlossomSecondary,
                tertiary = BlossomTertiary,
                background = BlossomBackground,
                surface = BlossomSurface,
                surfaceContainerLowest = androidx.compose.ui.graphics.Color.White,
                surfaceContainerLow = androidx.compose.ui.graphics.Color(0xFFFFEDF6),
                surfaceContainer = androidx.compose.ui.graphics.Color(0xFFFCE3F0),
                surfaceContainerHigh = androidx.compose.ui.graphics.Color(0xFFF6D9E8),
                surfaceContainerHighest = androidx.compose.ui.graphics.Color(0xFFEFCFE0),
            )
        }
        NatureTheme.Lavender -> if (isDark) {
            DarkColorScheme.copy(
                primary = DarkLavenderPrimary,
                onPrimary = DarkLavenderOnPrimary,
                primaryContainer = DarkLavenderPrimaryContainer,
                onPrimaryContainer = DarkLavenderOnPrimaryContainer,
                secondary = DarkLavenderSecondary,
                tertiary = DarkLavenderTertiary,
                background = DarkLavenderBackground,
                surface = DarkLavenderSurface,
                surfaceContainerLowest = androidx.compose.ui.graphics.Color(0xFF0C0717),
                surfaceContainerLow = androidx.compose.ui.graphics.Color(0xFF18102A),
                surfaceContainer = androidx.compose.ui.graphics.Color(0xFF201536),
                surfaceContainerHigh = androidx.compose.ui.graphics.Color(0xFF281B43),
                surfaceContainerHighest = androidx.compose.ui.graphics.Color(0xFF312251),
            )
        } else {
            LightColorScheme.copy(
                primary = LavenderPrimary,
                onPrimary = LavenderOnPrimary,
                primaryContainer = LavenderPrimaryContainer,
                onPrimaryContainer = LavenderOnPrimaryContainer,
                secondary = LavenderSecondary,
                tertiary = LavenderTertiary,
                background = LavenderBackground,
                surface = LavenderSurface,
                surfaceContainerLowest = androidx.compose.ui.graphics.Color.White,
                surfaceContainerLow = androidx.compose.ui.graphics.Color(0xFFF2EDFF),
                surfaceContainer = androidx.compose.ui.graphics.Color(0xFFECE5FC),
                surfaceContainerHigh = androidx.compose.ui.graphics.Color(0xFFE4DAF8),
                surfaceContainerHighest = androidx.compose.ui.graphics.Color(0xFFDBCEF4),
            )
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ToolboxTypography,
        shapes = ToolboxShapes,
        content = content,
    )
}
