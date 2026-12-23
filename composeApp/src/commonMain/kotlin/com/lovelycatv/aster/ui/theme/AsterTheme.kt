package com.lovelycatv.aster.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// 完整 Material 3 色彩角色，主色 #3A9FFF，容器层级由 surfaceContainer* 表达
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF3A9FFF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD5E9FF),
    onPrimaryContainer = Color(0xFF001D36),
    secondary = Color(0xFF54647A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD7E3F7),
    onSecondaryContainer = Color(0xFF111D2B),
    tertiary = Color(0xFF4F6478),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD2E5FF),
    onTertiaryContainer = Color(0xFF091D2E),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF8F9FF),
    onBackground = Color(0xFF1A1C1E),
    surface = Color(0xFFF8F9FF),
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFE0E3E8),
    onSurfaceVariant = Color(0xFF43474E),
    surfaceTint = Color(0xFF3A9FFF),
    inverseSurface = Color(0xFF2F3033),
    inverseOnSurface = Color(0xFFF0F0F4),
    inversePrimary = Color(0xFF9CCAFF),
    outline = Color(0xFF73777F),
    outlineVariant = Color(0xFFC3C7CF),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFF8F9FF),
    surfaceDim = Color(0xFFD8DAE0),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F3FA),
    surfaceContainer = Color(0xFFECEEF4),
    surfaceContainerHigh = Color(0xFFE6E8EE),
    surfaceContainerHighest = Color(0xFFE0E2E8),
)

// 暗色角色与亮色同源，主色保持 #3A9FFF，容器按暗色背景重新分档
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF3A9FFF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF00497D),
    onPrimaryContainer = Color(0xFFD5E9FF),
    secondary = Color(0xFFBBC7DB),
    onSecondary = Color(0xFF253141),
    secondaryContainer = Color(0xFF3B4858),
    onSecondaryContainer = Color(0xFFD7E3F7),
    tertiary = Color(0xFFB6C8E1),
    onTertiary = Color(0xFF203245),
    tertiaryContainer = Color(0xFF37485D),
    onTertiaryContainer = Color(0xFFD2E5FF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF101418),
    onBackground = Color(0xFFE0E2E6),
    surface = Color(0xFF101418),
    onSurface = Color(0xFFE0E2E6),
    surfaceVariant = Color(0xFF43474E),
    onSurfaceVariant = Color(0xFFC3C7CF),
    surfaceTint = Color(0xFF3A9FFF),
    inverseSurface = Color(0xFFE0E2E6),
    inverseOnSurface = Color(0xFF2D3135),
    inversePrimary = Color(0xFF9CCAFF),
    outline = Color(0xFF8D9199),
    outlineVariant = Color(0xFF43474E),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF363A3F),
    surfaceDim = Color(0xFF101418),
    surfaceContainerLowest = Color(0xFF0B0E12),
    surfaceContainerLow = Color(0xFF171C20),
    surfaceContainer = Color(0xFF1B2024),
    surfaceContainerHigh = Color(0xFF252A2F),
    surfaceContainerHighest = Color(0xFF30353A),
)

@Composable
fun AsterTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        shapes = Shapes(),
        typography = Typography(),
        content = content,
    )
}
