package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val HoshDarkColorScheme = darkColorScheme(
    primary = BrandOrange,
    onPrimary = TextPrimary,
    primaryContainer = BrandOrangeSoft,
    onPrimaryContainer = BrandOrangeHover,
    secondary = StatusInfo,
    onSecondary = TextPrimary,
    secondaryContainer = StatusInfoSoft,
    onSecondaryContainer = TextPrimary,
    tertiary = SubjectEnglish,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSidebar,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextMuted,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSidebar,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianCardElevated,
    surfaceContainerHighest = ObsidianCardElevated,
    outline = ObsidianBorder,
    outlineVariant = ObsidianBorder,
    error = StatusDanger,
    onError = TextPrimary,
    errorContainer = StatusDangerSoft,
    onErrorContainer = StatusDanger
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = HoshDarkColorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
