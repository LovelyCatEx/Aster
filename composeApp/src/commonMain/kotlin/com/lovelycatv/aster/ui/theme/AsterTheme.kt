package com.lovelycatv.aster.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// 设计稿色值映射到 Material 标准颜色角色，界面只使用 MaterialTheme.colorScheme
private val LightColors = lightColorScheme(
    primary = Color(0xFF191919),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF575754),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFF7F7F5),
    onBackground = Color(0xFF191919),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF191919),
    surfaceVariant = Color(0xFFEEEEEA),
    onSurfaceVariant = Color(0xFF72726F),
    surfaceContainerLow = Color(0xFFF1F1EE),
    outline = Color(0xFFDDDDD7),
    outlineVariant = Color(0xFFE3E3DD),
)

private val AsterShapes = Shapes(
    extraSmall = RoundedCornerShape(AsterRadius.xs),
    small = RoundedCornerShape(AsterRadius.sm),
    medium = RoundedCornerShape(AsterRadius.md),
    large = RoundedCornerShape(AsterRadius.lg),
    extraLarge = RoundedCornerShape(AsterRadius.xl),
)

private val AsterMaterialTypography = Typography(
    displayLarge = AsterTypography.style(AsterFontSize.xl, AsterFontWeight.semiBold),
    displayMedium = AsterTypography.style(
        AsterFontSize.lg,
        AsterFontWeight.medium,
        AsterLetterSpacing.spaced,
    ),
    displaySmall = AsterTypography.style(AsterFontSize.lg, AsterFontWeight.medium),
    headlineLarge = AsterTypography.style(AsterFontSize.lg, AsterFontWeight.semiBold),
    headlineMedium = AsterTypography.style(AsterFontSize.md, AsterFontWeight.semiBold),
    headlineSmall = AsterTypography.style(AsterFontSize.md, AsterFontWeight.semiBold),
    titleLarge = AsterTypography.style(AsterFontSize.sm, AsterFontWeight.semiBold),
    titleMedium = AsterTypography.style(AsterFontSize.sm, AsterFontWeight.medium),
    titleSmall = AsterTypography.style(AsterFontSize.sm, AsterFontWeight.medium),
    bodyLarge = AsterTypography.style(AsterFontSize.sm),
    bodyMedium = AsterTypography.style(AsterFontSize.sm),
    bodySmall = AsterTypography.style(AsterFontSize.xs),
    labelLarge = AsterTypography.style(AsterFontSize.sm, AsterFontWeight.medium),
    labelMedium = AsterTypography.style(AsterFontSize.xs, AsterFontWeight.medium),
    labelSmall = AsterTypography.style(AsterFontSize.xs, AsterFontWeight.medium),
)

@Composable
fun AsterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        shapes = AsterShapes,
        typography = AsterMaterialTypography,
        content = content,
    )
}
