package com.sparkstart.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp

// Calm, low-glare palette: one accent colour, soft neutrals, no pure white or pure black.
private val LightColors = lightColorScheme(
    primary = Color(0xFF2B5C84),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE7F1),
    onPrimaryContainer = Color(0xFF0F2A40),
    secondary = Color(0xFF4F6475),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE3E8ED),
    onSecondaryContainer = Color(0xFF1C2833),
    background = Color(0xFFF4F5F7),
    onBackground = Color(0xFF1B1F24),
    surface = Color(0xFFFBFBFC),
    onSurface = Color(0xFF1B1F24),
    surfaceVariant = Color(0xFFE9ECEF),
    onSurfaceVariant = Color(0xFF4A525B),
    outline = Color(0xFFC3C9CF),
    outlineVariant = Color(0xFFDDE1E5),
    error = Color(0xFFB3261E)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9CC2E2),
    onPrimary = Color(0xFF0E2638),
    primaryContainer = Color(0xFF24435C),
    onPrimaryContainer = Color(0xFFD5E5F3),
    secondary = Color(0xFFB4C3CF),
    onSecondary = Color(0xFF1E2B35),
    secondaryContainer = Color(0xFF2C3740),
    onSecondaryContainer = Color(0xFFD7E1EA),
    background = Color(0xFF15181C),
    onBackground = Color(0xFFDDE1E5),
    surface = Color(0xFF1C2025),
    onSurface = Color(0xFFDDE1E5),
    surfaceVariant = Color(0xFF262B31),
    onSurfaceVariant = Color(0xFFB7BEC6),
    outline = Color(0xFF4A525B),
    outlineVariant = Color(0xFF353B42),
    error = Color(0xFFF2B8B5)
)

// Slightly roomier body text so lessons are easier to read.
private val ReadableType = Typography().let { t ->
    t.copy(
        bodyLarge = t.bodyLarge.copy(fontSize = 16.sp, lineHeight = 24.sp),
        bodyMedium = t.bodyMedium.copy(fontSize = 14.sp, lineHeight = 21.sp),
        titleMedium = t.titleMedium.copy(lineHeight = 24.sp)
    )
}

@Composable
fun SparkTheme(themeMode: Int = 0, largeText: Boolean = false, content: @Composable () -> Unit) {
    val dark = when (themeMode) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    val d = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(d.density, d.fontScale * (if (largeText) 1.15f else 1f))
    ) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            typography = ReadableType,
            content = content
        )
    }
}

/** Fixed colours used in lessons and diagrams (wire colours etc. must stay true to life). */
object Palette {
    val Active = Color(0xFFE53935)
    val Neutral = Color(0xFF1E88E5)
    val Earth = Color(0xFF43A047)
    val EarthStripe = Color(0xFFFDD835)
    val Current = Color(0xFFFFB300)
    val Good = Color(0xFF2E7D32)
    val Bad = Color(0xFFC62828)
    val Glow = Color(0xFFFFEB3B)
    val Water = Color(0xFF29B6F6)
}

/** Muted accents for callout boxes. */
object Accent {
    val Tip = Color(0xFF3D7A9E)
    val Hazard = Color(0xFFB3261E)
    val WhyNot = Color(0xFF7A5C99)
    val Standard = Color(0xFF2B5C84)
    val Site = Color(0xFF2F7D6D)
    val Fault = Color(0xFF8A6A4F)
}

