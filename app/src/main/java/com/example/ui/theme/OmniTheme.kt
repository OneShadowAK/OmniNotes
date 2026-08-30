package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class AppThemeType(val displayName: String, val description: String) {
    SLEEK("Sleek Interface", "Cool slate canvas, electric blue accents, ultra-rounded cards & offline status pill"),
    MINIMAL("Minimal", "Clean, spacious, high contrast monochrome typography with subtle borders"),
    MATERIAL("Material M3", "Expressive rounded surfaces, vibrant dynamic tones, and floating accents"),
    SAMSUNG("Samsung-Inspired", "One-hand reachable layout, comfortable cards, and notebook usability"),
    CREATIVE("Creative Journal", "Warm terracotta & coral hues, asymmetric journal cards, and sticker badges")
}

data class ThemeProperties(
    val cardShape: Shape,
    val buttonShape: Shape,
    val fabShape: Shape,
    val cardElevation: Dp,
    val borderWidth: Dp,
    val borderColor: Color,
    val headerStyle: String,
    val noteCardAccents: List<Long>
)

val LocalThemeProperties = staticCompositionLocalOf {
    ThemeProperties(
        cardShape = RoundedCornerShape(24.dp),
        buttonShape = RoundedCornerShape(16.dp),
        fabShape = RoundedCornerShape(18.dp),
        cardElevation = 1.dp,
        borderWidth = 1.dp,
        borderColor = Color(0xFFF1F5F9),
        headerStyle = "SLEEK",
        noteCardAccents = listOf(0L)
    )
}

// -------------------------------------------------------------
// 0. SLEEK INTERFACE THEME (DEFAULT)
// -------------------------------------------------------------
private val SleekLightColors = lightColorScheme(
    primary = Color(0xFF2563EB), // Tailwind Blue 600
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDBEAFE), // Blue 100
    onPrimaryContainer = Color(0xFF1E40AF), // Blue 800
    secondary = Color(0xFF6366F1), // Indigo 500
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEEF2FF), // Indigo 50
    onSecondaryContainer = Color(0xFF312E81), // Indigo 900
    tertiary = Color(0xFF10B981), // Emerald 500
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF7F8FC), // Sleek Off-White
    onBackground = Color(0xFF1C1B1F),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFF1F5F9), // Slate 100
    onSurfaceVariant = Color(0xFF64748B), // Slate 500
    outline = Color(0xFFE2E8F0), // Slate 200
    outlineVariant = Color(0xFFF1F5F9)
)

private val SleekDarkColors = darkColorScheme(
    primary = Color(0xFF3B82F6), // Blue 500
    onPrimary = Color(0xFF0F172A),
    primaryContainer = Color(0xFF1E3A8A), // Blue 900
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF818CF8),
    onSecondary = Color(0xFF1E1B4B),
    secondaryContainer = Color(0xFF312E81),
    onSecondaryContainer = Color(0xFFEEF2FF),
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF064E3B),
    background = Color(0xFF0B0F17), // Deep Dark Slate
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF131B2E), // Rich Slate Card Surface
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1E293B), // Slate 800
    onSurfaceVariant = Color(0xFF94A3B8), // Slate 400
    outline = Color(0xFF334155),
    outlineVariant = Color(0xFF1E293B)
)

// -------------------------------------------------------------
// 1. MINIMAL THEME
// -------------------------------------------------------------
private val MinimalLightColors = lightColorScheme(
    primary = Color(0xFF18181B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE4E4E7),
    onPrimaryContainer = Color(0xFF18181B),
    secondary = Color(0xFF52525B),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF09090B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF09090B),
    surfaceVariant = Color(0xFFF4F4F5),
    onSurfaceVariant = Color(0xFF71717A),
    outline = Color(0xFFE4E4E7),
    outlineVariant = Color(0xFFF4F4F5)
)

private val MinimalDarkColors = darkColorScheme(
    primary = Color(0xFFFAFAFA),
    onPrimary = Color(0xFF18181B),
    primaryContainer = Color(0xFF27272A),
    onPrimaryContainer = Color(0xFFFAFAFA),
    secondary = Color(0xFFA1A1AA),
    onSecondary = Color(0xFF18181B),
    background = Color(0xFF09090B),
    onBackground = Color(0xFFFAFAFA),
    surface = Color(0xFF121215),
    onSurface = Color(0xFFFAFAFA),
    surfaceVariant = Color(0xFF1C1C21),
    onSurfaceVariant = Color(0xFFA1A1AA),
    outline = Color(0xFF27272A),
    outlineVariant = Color(0xFF18181B)
)

// -------------------------------------------------------------
// 2. MATERIAL THEME
// -------------------------------------------------------------
private val MaterialLightColors = lightColorScheme(
    primary = Color(0xFF4F46E5), // Indigo
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEEF2FF),
    onPrimaryContainer = Color(0xFF312E81),
    secondary = Color(0xFF7C3AED), // Violet
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF5F3FF),
    onSecondaryContainer = Color(0xFF4C1D95),
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF64748B),
    outline = Color(0xFFE2E8F0)
)

private val MaterialDarkColors = darkColorScheme(
    primary = Color(0xFF818CF8),
    onPrimary = Color(0xFF1E1B4B),
    primaryContainer = Color(0xFF312E81),
    onPrimaryContainer = Color(0xFFEEF2FF),
    secondary = Color(0xFFA78BFA),
    onSecondary = Color(0xFF2E1065),
    secondaryContainer = Color(0xFF4C1D95),
    onSecondaryContainer = Color(0xFFF5F3FF),
    background = Color(0xFF0F172A),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF1E293B),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF334155),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF475569)
)

// -------------------------------------------------------------
// 3. SAMSUNG-INSPIRED THEME
// -------------------------------------------------------------
private val SamsungLightColors = lightColorScheme(
    primary = Color(0xFF0066FF), // Samsung Blue
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE5EFFF),
    onPrimaryContainer = Color(0xFF003080),
    secondary = Color(0xFF009688),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFF4F6F9),
    onBackground = Color(0xFF191C20),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF191C20),
    surfaceVariant = Color(0xFFE9EDF4),
    onSurfaceVariant = Color(0xFF5A606B),
    outline = Color(0xFFD3D8E2)
)

private val SamsungDarkColors = darkColorScheme(
    primary = Color(0xFF66A3FF),
    onPrimary = Color(0xFF002966),
    primaryContainer = Color(0xFF0044B3),
    onPrimaryContainer = Color(0xFFE5EFFF),
    secondary = Color(0xFF4DB6AC),
    onSecondary = Color(0xFF003730),
    background = Color(0xFF121417),
    onBackground = Color(0xFFE1E3E8),
    surface = Color(0xFF1E2228),
    onSurface = Color(0xFFE1E3E8),
    surfaceVariant = Color(0xFF2A3039),
    onSurfaceVariant = Color(0xFFA5ACB8),
    outline = Color(0xFF3E4653)
)

// -------------------------------------------------------------
// 4. CREATIVE JOURNAL THEME
// -------------------------------------------------------------
private val CreativeLightColors = lightColorScheme(
    primary = Color(0xFFD9532F), // Terracotta
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFDF0EC),
    onPrimaryContainer = Color(0xFF7C240E),
    secondary = Color(0xFFE07A5F), // Coral
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFFDFBF7), // Warm Parchment
    onBackground = Color(0xFF2B2623),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF2B2623),
    surfaceVariant = Color(0xFFF5EFE6),
    onSurfaceVariant = Color(0xFF7A6F68),
    outline = Color(0xFFE5DACD)
)

private val CreativeDarkColors = darkColorScheme(
    primary = Color(0xFFF28469),
    onPrimary = Color(0xFF471305),
    primaryContainer = Color(0xFF702714),
    onPrimaryContainer = Color(0xFFFDF0EC),
    secondary = Color(0xFFF6BD60),
    onSecondary = Color(0xFF422800),
    background = Color(0xFF1A1715),
    onBackground = Color(0xFFF3EDE7),
    surface = Color(0xFF26211E),
    onSurface = Color(0xFFF3EDE7),
    surfaceVariant = Color(0xFF38322D),
    onSurfaceVariant = Color(0xFFB5ABA2),
    outline = Color(0xFF50463F)
)

val NoteAccentColors = listOf(
    0x00000000L, // Default surface
    0xFFFFF9C4L, // Soft Pastel Yellow
    0xFFE1F5FEL, // Soft Sky Blue
    0xFFE8F5E9L, // Soft Mint Green
    0xFFFCE4ECL, // Soft Rose Pink
    0xFFEDE7F6L, // Soft Lavender
    0xFFFFF3E0L, // Soft Peach
    0xFFE0F2F1L, // Soft Seafoam
    0xFFFFEBEEFFL // Soft Coral / Cream
)

@Composable
fun OmniNotesTheme(
    themeId: String = "SLEEK",
    appearanceMode: String = "SYSTEM",
    content: @Composable () -> Unit
) {
    val isSystemDark = isSystemInDarkTheme()
    val isDark = when (appearanceMode.uppercase()) {
        "DARK" -> true
        "LIGHT" -> false
        else -> isSystemDark
    }

    val themeType = try {
        AppThemeType.valueOf(themeId.uppercase())
    } catch (e: Exception) {
        AppThemeType.SLEEK
    }

    val colorScheme: ColorScheme
    val themeProps: ThemeProperties

    when (themeType) {
        AppThemeType.SLEEK -> {
            colorScheme = if (isDark) SleekDarkColors else SleekLightColors
            themeProps = ThemeProperties(
                cardShape = RoundedCornerShape(24.dp),
                buttonShape = RoundedCornerShape(16.dp),
                fabShape = RoundedCornerShape(18.dp),
                cardElevation = 1.dp,
                borderWidth = 1.dp,
                borderColor = if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9),
                headerStyle = "SLEEK",
                noteCardAccents = NoteAccentColors
            )
        }
        AppThemeType.MINIMAL -> {
            colorScheme = if (isDark) MinimalDarkColors else MinimalLightColors
            themeProps = ThemeProperties(
                cardShape = RoundedCornerShape(6.dp),
                buttonShape = RoundedCornerShape(6.dp),
                fabShape = RoundedCornerShape(8.dp),
                cardElevation = 0.dp,
                borderWidth = 1.dp,
                borderColor = if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7),
                headerStyle = "MINIMAL",
                noteCardAccents = NoteAccentColors
            )
        }
        AppThemeType.MATERIAL -> {
            colorScheme = if (isDark) MaterialDarkColors else MaterialLightColors
            themeProps = ThemeProperties(
                cardShape = RoundedCornerShape(24.dp),
                buttonShape = RoundedCornerShape(20.dp),
                fabShape = RoundedCornerShape(20.dp),
                cardElevation = 3.dp,
                borderWidth = 0.dp,
                borderColor = Color.Transparent,
                headerStyle = "MATERIAL",
                noteCardAccents = NoteAccentColors
            )
        }
        AppThemeType.SAMSUNG -> {
            colorScheme = if (isDark) SamsungDarkColors else SamsungLightColors
            themeProps = ThemeProperties(
                cardShape = RoundedCornerShape(18.dp),
                buttonShape = RoundedCornerShape(16.dp),
                fabShape = RoundedCornerShape(18.dp),
                cardElevation = 1.5.dp,
                borderWidth = 0.5.dp,
                borderColor = if (isDark) Color(0xFF2E3540) else Color(0xFFE2E7F0),
                headerStyle = "SAMSUNG",
                noteCardAccents = NoteAccentColors
            )
        }
        AppThemeType.CREATIVE -> {
            colorScheme = if (isDark) CreativeDarkColors else CreativeLightColors
            themeProps = ThemeProperties(
                cardShape = RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomEnd = 16.dp, bottomStart = 4.dp),
                buttonShape = RoundedCornerShape(topStart = 14.dp, topEnd = 4.dp, bottomEnd = 14.dp, bottomStart = 4.dp),
                fabShape = RoundedCornerShape(topStart = 18.dp, topEnd = 6.dp, bottomEnd = 18.dp, bottomStart = 6.dp),
                cardElevation = 2.dp,
                borderWidth = 1.dp,
                borderColor = if (isDark) Color(0xFF453D37) else Color(0xFFEADFCF),
                headerStyle = "CREATIVE",
                noteCardAccents = NoteAccentColors
            )
        }
    }

    CompositionLocalProvider(LocalThemeProperties provides themeProps) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
