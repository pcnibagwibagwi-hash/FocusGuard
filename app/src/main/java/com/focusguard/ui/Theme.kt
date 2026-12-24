package com.focusguard.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object FocusColors {
    val Background = Color(0xFF050608)
    val Secondary = Color(0xFF0B1018)
    val Card = Color(0xFF101722)
    val Input = Color(0xFF111925)
    val Border = Color(0xFF28394B)
    val Cyan = Color(0xFF11C5F5)
    val Blue = Color(0xFF1675F5)
    val TextPrimary = Color(0xFFF5F8FC)
    val TextSecondary = Color(0xFFA0ADBC)
    val TextDisabled = Color(0xFF657487)
    val Danger = Color(0xFFE57B83)
    val TimerTrack = Color(0xFF263244)
    val PrimaryGradient = Brush.horizontalGradient(listOf(Cyan, Blue))
}

private val Scheme = darkColorScheme(
    primary = FocusColors.Cyan,
    secondary = FocusColors.Blue,
    background = FocusColors.Background,
    onBackground = FocusColors.TextPrimary,
    surface = FocusColors.Background,
    onSurface = FocusColors.TextPrimary,
    surfaceVariant = FocusColors.Card,
    onSurfaceVariant = FocusColors.TextSecondary,
    outline = FocusColors.Border,
    error = FocusColors.Danger,
)

private fun style(size: Int, weight: FontWeight) = TextStyle(fontSize = size.sp, fontWeight = weight)

private val Type = Typography(
    displayLarge = style(64, FontWeight.Bold).copy(fontFeatureSettings = "tnum"),
    titleLarge = style(24, FontWeight.SemiBold),
    headlineSmall = style(22, FontWeight.Bold),
    bodyLarge = style(16, FontWeight.Normal),
    bodyMedium = style(14, FontWeight.Normal),
    bodySmall = style(12, FontWeight.Normal),
    labelLarge = style(16, FontWeight.SemiBold),
)

@Composable
fun FocusTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = Scheme, typography = Type, content = content)
