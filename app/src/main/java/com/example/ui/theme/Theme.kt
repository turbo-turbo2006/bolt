package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.AppThemeKey
import com.example.data.DarkModeOption

private val BoltShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private fun buildLightScheme(
    primary: Color,
    primaryContainer: Color,
    well: Color,
    secondary: Color
): ColorScheme = lightColorScheme(
    primary = primary,
    onPrimary = Color.White,
    primaryContainer = primaryContainer,
    onPrimaryContainer = LightNavyText,
    secondary = secondary,
    onSecondary = Color.White,
    secondaryContainer = well,
    onSecondaryContainer = LightNavyText,
    tertiary = IncomeEmerald,
    onTertiary = Color.White,
    background = LightBg,
    onBackground = LightNavyText,
    surface = LightSurface,
    onSurface = LightNavyText,
    surfaceVariant = well,
    onSurfaceVariant = LightSlateText,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = Color(0xFFF6F8FE),
    surfaceContainer = well,
    surfaceContainerHigh = Color(0xFFE7ECF8),
    surfaceContainerHighest = Color(0xFFDDE4F4),
    outline = LightOutline,
    outlineVariant = Color(0xFFEDF0F7),
    error = ExpenseCoral,
    onError = Color.White
)

private fun buildDarkScheme(
    primary: Color,
    primaryContainer: Color,
    well: Color,
    secondary: Color
): ColorScheme = darkColorScheme(
    primary = primary,
    onPrimary = Color(0xFF0A1020),
    primaryContainer = primaryContainer,
    onPrimaryContainer = DarkIceText,
    secondary = secondary,
    onSecondary = Color(0xFF0A1020),
    secondaryContainer = well,
    onSecondaryContainer = DarkIceText,
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF052E16),
    background = DarkBg,
    onBackground = DarkIceText,
    surface = DarkSurface,
    onSurface = DarkIceText,
    surfaceVariant = well,
    onSurfaceVariant = DarkMutedText,
    surfaceContainerLowest = Color(0xFF0E1426),
    surfaceContainerLow = DarkSurface,
    surfaceContainer = well,
    surfaceContainerHigh = Color(0xFF232E4C),
    surfaceContainerHighest = Color(0xFF2B385B),
    outline = DarkOutline,
    outlineVariant = Color(0xFF1C253E),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A)
)

fun colorSchemeFor(themeKey: AppThemeKey, dark: Boolean): ColorScheme = when (themeKey) {
    AppThemeKey.LAVENDER -> if (dark) {
        buildDarkScheme(Color(0xFF7C93FF), Color(0xFF1F2B56), Color(0xFF1A2239), Color(0xFF9FB0FF))
    } else {
        buildLightScheme(Color(0xFF4B68FF), Color(0xFFE9EEFF), Color(0xFFF2F5FC), Color(0xFF6B81FF))
    }
    AppThemeKey.EMERALD -> if (dark) {
        buildDarkScheme(Color(0xFF2DD4BF), Color(0xFF0F3D34), Color(0xFF162426), Color(0xFF34D399))
    } else {
        buildLightScheme(Color(0xFF00B386), Color(0xFFDDF8F0), Color(0xFFF1FAF7), Color(0xFF0D9488))
    }
    AppThemeKey.OCEAN -> if (dark) {
        buildDarkScheme(Color(0xFF38BDF8), Color(0xFF123650), Color(0xFF152236), Color(0xFF60A5FA))
    } else {
        buildLightScheme(Color(0xFF0284C7), Color(0xFFE0F2FE), Color(0xFFF0F8FE), Color(0xFF2563EB))
    }
    AppThemeKey.SUNSET -> if (dark) {
        buildDarkScheme(Color(0xFFFB923C), Color(0xFF4A2511), Color(0xFF241B1E), Color(0xFFFBBF24))
    } else {
        buildLightScheme(Color(0xFFEA580C), Color(0xFFFFEDD5), Color(0xFFFFF7F0), Color(0xFFF97316))
    }
    AppThemeKey.ROSE -> if (dark) {
        buildDarkScheme(Color(0xFFFB7185), Color(0xFF4C1D2A), Color(0xFF231826), Color(0xFFF472B6))
    } else {
        buildLightScheme(Color(0xFFE11D48), Color(0xFFFFE4E6), Color(0xFFFFF1F3), Color(0xFFEC4899))
    }
    AppThemeKey.GRAPHITE -> if (dark) {
        buildDarkScheme(Color(0xFFCBD5E1), Color(0xFF273244), Color(0xFF1A202E), Color(0xFF94A3B8))
    } else {
        buildLightScheme(Color(0xFF334155), Color(0xFFE2E8F0), Color(0xFFF3F5F8), Color(0xFF475569))
    }
}

@Composable
fun BoltTheme(
    themeKey: AppThemeKey = AppThemeKey.LAVENDER,
    darkMode: DarkModeOption = DarkModeOption.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (darkMode) {
        DarkModeOption.SYSTEM -> isSystemInDarkTheme()
        DarkModeOption.LIGHT -> false
        DarkModeOption.DARK -> true
    }
    MaterialTheme(
        colorScheme = colorSchemeFor(themeKey, isDark),
        typography = BoltTypography,
        shapes = BoltShapes,
        content = content
    )
}
