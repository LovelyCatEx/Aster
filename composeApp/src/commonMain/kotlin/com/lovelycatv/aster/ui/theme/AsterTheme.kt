package com.lovelycatv.aster.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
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

@Composable
fun AsterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        shapes = Shapes(),
        typography = Typography(),
        content = content,
    )
}
