package sark.tools.sys.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

enum class SysThemeMode(val label: String) {
    System("System"),
    Light("Light"),
    Dark("Dark"),
}

enum class SysPalette(val label: String, val swatch: Color) {
    Dynamic("Dynamic", Color(0xFF006A6A)),
    Ocean("Ocean", Color(0xFF0284C7)),
    Forest("Forest", Color(0xFF15803D)),
    Sunset("Sunset", Color(0xFFD97706)),
    Lavender("Lavender", Color(0xFF7C3AED)),
    Blossom("Blossom", Color(0xFFDB2777)),
}

val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

private fun oceanLight() = lightColorScheme(
    primary = Color(0xFF0369A1),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFBAE6FD),
    onPrimaryContainer = Color(0xFF082F49),
    secondary = Color(0xFF0F766E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF99F6E4),
    onSecondaryContainer = Color(0xFF042F2E),
    tertiary = Color(0xFF4F46E5),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0E7FF),
    onTertiaryContainer = Color(0xFF1E1B4B),
    background = Color(0xFFF3F8FC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFF3F8FC),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFDAE6F2),
    onSurfaceVariant = Color(0xFF334155),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFEBF3FA),
    surfaceContainer = Color(0xFFE2EDF7),
    surfaceContainerHigh = Color(0xFFD8E6F3),
    surfaceContainerHighest = Color(0xFFCEE0EF),
)

private fun oceanDark() = darkColorScheme(
    primary = Color(0xFF7DD3FC),
    onPrimary = Color(0xFF082F49),
    primaryContainer = Color(0xFF075985),
    onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = Color(0xFF5EEAD4),
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = Color(0xFF115E59),
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = Color(0xFFA5B4FC),
    onTertiary = Color(0xFF1E1B4B),
    tertiaryContainer = Color(0xFF3730A3),
    onTertiaryContainer = Color(0xFFE0E7FF),
    background = Color(0xFF08131E),
    onBackground = Color(0xFFE2E8F0),
    surface = Color(0xFF08131E),
    onSurface = Color(0xFFE2E8F0),
    surfaceVariant = Color(0xFF16283B),
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceContainerLowest = Color(0xFF050D15),
    surfaceContainerLow = Color(0xFF0C1B2A),
    surfaceContainer = Color(0xFF112336),
    surfaceContainerHigh = Color(0xFF172D44),
    surfaceContainerHighest = Color(0xFF1F3853),
)

private fun forestLight() = lightColorScheme(
    primary = Color(0xFF15803D),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFBBF7D0),
    onPrimaryContainer = Color(0xFF052E16),
    secondary = Color(0xFF0F766E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF99F6E4),
    onSecondaryContainer = Color(0xFF042F2E),
    tertiary = Color(0xFFCA8A04),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF08A),
    onTertiaryContainer = Color(0xFF422006),
    background = Color(0xFFF3FAF5),
    onBackground = Color(0xFF0F1F15),
    surface = Color(0xFFF3FAF5),
    onSurface = Color(0xFF0F1F15),
    surfaceVariant = Color(0xFFD8EBDD),
    onSurfaceVariant = Color(0xFF2D4735),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFEBF6EE),
    surfaceContainer = Color(0xFFE0F0E4),
    surfaceContainerHigh = Color(0xFFD4E9DA),
    surfaceContainerHighest = Color(0xFFC8E2CF),
)

private fun forestDark() = darkColorScheme(
    primary = Color(0xFF86EFAC),
    onPrimary = Color(0xFF052E16),
    primaryContainer = Color(0xFF166534),
    onPrimaryContainer = Color(0xFFDCFCE7),
    secondary = Color(0xFF5EEAD4),
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = Color(0xFF115E59),
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = Color(0xFFFDE047),
    onTertiary = Color(0xFF422006),
    tertiaryContainer = Color(0xFF854D0E),
    onTertiaryContainer = Color(0xFFFEF9C3),
    background = Color(0xFF08160E),
    onBackground = Color(0xFFE3F2E8),
    surface = Color(0xFF08160E),
    onSurface = Color(0xFFE3F2E8),
    surfaceVariant = Color(0xFF142A1D),
    onSurfaceVariant = Color(0xFF9AB7A3),
    surfaceContainerLowest = Color(0xFF050F09),
    surfaceContainerLow = Color(0xFF0C1F14),
    surfaceContainer = Color(0xFF12281B),
    surfaceContainerHigh = Color(0xFF183323),
    surfaceContainerHighest = Color(0xFF203F2C),
)

private fun sunsetLight() = lightColorScheme(
    primary = Color(0xFFC2410C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFED7AA),
    onPrimaryContainer = Color(0xFF431407),
    secondary = Color(0xFFB45309),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFDE68A),
    onSecondaryContainer = Color(0xFF451A03),
    tertiary = Color(0xFFBE123C),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFECDD3),
    onTertiaryContainer = Color(0xFF4C0519),
    background = Color(0xFFFFF8F3),
    onBackground = Color(0xFF23130A),
    surface = Color(0xFFFFF8F3),
    onSurface = Color(0xFF23130A),
    surfaceVariant = Color(0xFFF6E1D2),
    onSurfaceVariant = Color(0xFF5A3925),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFF1E7),
    surfaceContainer = Color(0xFFFCE8DA),
    surfaceContainerHigh = Color(0xFFF6DFCE),
    surfaceContainerHighest = Color(0xFFEED5C2),
)

private fun sunsetDark() = darkColorScheme(
    primary = Color(0xFFFDBA74),
    onPrimary = Color(0xFF431407),
    primaryContainer = Color(0xFF9A3412),
    onPrimaryContainer = Color(0xFFFFEDD5),
    secondary = Color(0xFFFCD34D),
    onSecondary = Color(0xFF451A03),
    secondaryContainer = Color(0xFF92400E),
    onSecondaryContainer = Color(0xFFFEF3C7),
    tertiary = Color(0xFFFDA4AF),
    onTertiary = Color(0xFF4C0519),
    tertiaryContainer = Color(0xFF9F1239),
    onTertiaryContainer = Color(0xFFFFE4E6),
    background = Color(0xFF1B0E07),
    onBackground = Color(0xFFFDECE0),
    surface = Color(0xFF1B0E07),
    onSurface = Color(0xFFFDECE0),
    surfaceVariant = Color(0xFF331D11),
    onSurfaceVariant = Color(0xFFD1B09B),
    surfaceContainerLowest = Color(0xFF120904),
    surfaceContainerLow = Color(0xFF23130B),
    surfaceContainer = Color(0xFF2B180E),
    surfaceContainerHigh = Color(0xFF352014),
    surfaceContainerHighest = Color(0xFF40281A),
)

private fun lavenderLight() = lightColorScheme(
    primary = Color(0xFF6D28D9),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDD6FE),
    onPrimaryContainer = Color(0xFF2E1065),
    secondary = Color(0xFF4F46E5),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E7FF),
    onSecondaryContainer = Color(0xFF1E1B4B),
    tertiary = Color(0xFFBE185D),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFCE7F3),
    onTertiaryContainer = Color(0xFF500724),
    background = Color(0xFFF8F5FF),
    onBackground = Color(0xFF1B1230),
    surface = Color(0xFFF8F5FF),
    onSurface = Color(0xFF1B1230),
    surfaceVariant = Color(0xFFE8E0FA),
    onSurfaceVariant = Color(0xFF473768),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF2EDFF),
    surfaceContainer = Color(0xFFECE5FC),
    surfaceContainerHigh = Color(0xFFE4DAF8),
    surfaceContainerHighest = Color(0xFFDBCEF4),
)

private fun lavenderDark() = darkColorScheme(
    primary = Color(0xFFC4B5FD),
    onPrimary = Color(0xFF2E1065),
    primaryContainer = Color(0xFF5B21B6),
    onPrimaryContainer = Color(0xFFEDE9FE),
    secondary = Color(0xFFA5B4FC),
    onSecondary = Color(0xFF1E1B4B),
    secondaryContainer = Color(0xFF3730A3),
    onSecondaryContainer = Color(0xFFE0E7FF),
    tertiary = Color(0xFFF9A8D4),
    onTertiary = Color(0xFF500724),
    tertiaryContainer = Color(0xFF9D174D),
    onTertiaryContainer = Color(0xFFFCE7F3),
    background = Color(0xFF120B21),
    onBackground = Color(0xFFEDE7FA),
    surface = Color(0xFF120B21),
    onSurface = Color(0xFFEDE7FA),
    surfaceVariant = Color(0xFF24183D),
    onSurfaceVariant = Color(0xFFB5A4D6),
    surfaceContainerLowest = Color(0xFF0C0717),
    surfaceContainerLow = Color(0xFF18102A),
    surfaceContainer = Color(0xFF201536),
    surfaceContainerHigh = Color(0xFF281B43),
    surfaceContainerHighest = Color(0xFF312251),
)

private fun blossomLight() = lightColorScheme(
    primary = Color(0xFFBE185D),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFBCFE8),
    onPrimaryContainer = Color(0xFF500724),
    secondary = Color(0xFF9333EA),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3E8FF),
    onSecondaryContainer = Color(0xFF3B0764),
    tertiary = Color(0xFF0369A1),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0F2FE),
    onTertiaryContainer = Color(0xFF082F49),
    background = Color(0xFFFFF5FA),
    onBackground = Color(0xFF29101D),
    surface = Color(0xFFFFF5FA),
    onSurface = Color(0xFF29101D),
    surfaceVariant = Color(0xFFF7DCEA),
    onSurfaceVariant = Color(0xFF5E3148),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFEDF6),
    surfaceContainer = Color(0xFFFCE3F0),
    surfaceContainerHigh = Color(0xFFF6D9E8),
    surfaceContainerHighest = Color(0xFFEFCFE0),
)

private fun blossomDark() = darkColorScheme(
    primary = Color(0xFFF9A8D4),
    onPrimary = Color(0xFF500724),
    primaryContainer = Color(0xFF9D174D),
    onPrimaryContainer = Color(0xFFFCE7F3),
    secondary = Color(0xFFD8B4FE),
    onSecondary = Color(0xFF3B0764),
    secondaryContainer = Color(0xFF6B21A8),
    onSecondaryContainer = Color(0xFFF3E8FF),
    tertiary = Color(0xFF7DD3FC),
    onTertiary = Color(0xFF082F49),
    tertiaryContainer = Color(0xFF075985),
    onTertiaryContainer = Color(0xFFE0F2FE),
    background = Color(0xFF1D0A14),
    onBackground = Color(0xFFFCE7F1),
    surface = Color(0xFF1D0A14),
    onSurface = Color(0xFFFCE7F1),
    surfaceVariant = Color(0xFF351626),
    onSurfaceVariant = Color(0xFFD3A1BA),
    surfaceContainerLowest = Color(0xFF14060D),
    surfaceContainerLow = Color(0xFF250E1B),
    surfaceContainer = Color(0xFF2E1322),
    surfaceContainerHigh = Color(0xFF38192A),
    surfaceContainerHighest = Color(0xFF431F33),
)

@Composable
fun SysExpressiveTheme(
    themeMode: SysThemeMode = SysThemeMode.System,
    palette: SysPalette = SysPalette.Dynamic,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        SysThemeMode.Light -> false
        SysThemeMode.Dark -> true
        SysThemeMode.System -> isSystemInDarkTheme()
    }
    val context = LocalContext.current
    val scheme: ColorScheme = when (palette) {
        SysPalette.Dynamic -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                if (isDark) oceanDark() else oceanLight()
            }
        }
        SysPalette.Ocean -> if (isDark) oceanDark() else oceanLight()
        SysPalette.Forest -> if (isDark) forestDark() else forestLight()
        SysPalette.Sunset -> if (isDark) sunsetDark() else sunsetLight()
        SysPalette.Lavender -> if (isDark) lavenderDark() else lavenderLight()
        SysPalette.Blossom -> if (isDark) blossomDark() else blossomLight()
    }

    MaterialTheme(
        colorScheme = scheme,
        shapes = ExpressiveShapes,
        content = content,
    )
}
