package com.syd.qcpocket.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Immutable
data class NotionColors(
    val isDark: Boolean,
    // Brand & Primary
    val primary: Color,
    val primaryPressed: Color,
    val primaryDeep: Color,
    val onPrimary: Color,
    val brandNavy: Color,
    val brandNavyDeep: Color,
    val brandNavyMid: Color,
    val linkBlue: Color,
    // Brand Spectrum
    val brandPink: Color,
    val brandOrange: Color,
    val brandOrangeDeep: Color,
    val brandPurple800: Color,
    val brandTeal: Color,
    val brandGreen: Color,
    val brandYellow: Color,
    val brandBrown: Color,
    // Card Tints (Pastel Feature Cards)
    val tintPeach: Color,
    val tintRose: Color,
    val tintMint: Color,
    val tintLavender: Color,
    val tintSky: Color,
    val tintYellow: Color,
    val tintYellowBold: Color,
    val tintCream: Color,
    val tintGray: Color,
    // Surfaces & Borders
    val canvas: Color,
    val surface: Color,
    val surfaceSoft: Color,
    val hairline: Color,
    val hairlineSoft: Color,
    val hairlineStrong: Color,
    // Text
    val inkDeep: Color,
    val ink: Color,
    val charcoal: Color,
    val slate: Color,
    val steel: Color,
    val stone: Color,
    val muted: Color,
    val onDark: Color,
    val onDarkMuted: Color,
    // Semantic
    val success: Color,
    val warning: Color,
    val error: Color
)

val LightNotionColors = NotionColors(
    isDark = false,
    primary = Color(0xFF6E44FF),
    primaryPressed = Color(0xFF5A2FE6),
    primaryDeep = Color(0xFF4C1D95),
    onPrimary = Color(0xFFFFFFFF),
    brandNavy = Color(0xFF111827),
    brandNavyDeep = Color(0xFF0B1120),
    brandNavyMid = Color(0xFF1E293B),
    linkBlue = Color(0xFF0B6E99),
    brandPink = Color(0xFFEC4899),
    brandOrange = Color(0xFFF97316),
    brandOrangeDeep = Color(0xFFC2410C),
    brandPurple800 = Color(0xFF5B21B6),
    brandTeal = Color(0xFF0D9488),
    brandGreen = Color(0xFF15803D),
    brandYellow = Color(0xFFFACC15),
    brandBrown = Color(0xFF78350F),
    tintPeach = Color(0xFFFFEDE0),
    tintRose = Color(0xFFFDE8F3),
    tintMint = Color(0xFFE3F9EC),
    tintLavender = Color(0xFFF1EBFF),
    tintSky = Color(0xFFE2F3FE),
    tintYellow = Color(0xFFFEF9D6),
    tintYellowBold = Color(0xFFFDE047),
    tintCream = Color(0xFFFAF6EE),
    tintGray = Color(0xFFF3F3F0),
    canvas = Color(0xFFFFFFFF),
    surface = Color(0xFFF7F7F5),
    surfaceSoft = Color(0xFFF1F1EE),
    hairline = Color(0xFFE5E5DF),
    hairlineSoft = Color(0xFFEEEEEC),
    hairlineStrong = Color(0xFFD0D0C8),
    inkDeep = Color(0xFF000000),
    ink = Color(0xFF191919),
    charcoal = Color(0xFF37352F),
    slate = Color(0xFF61605A),
    steel = Color(0xFF787774),
    stone = Color(0xFF9B9A97),
    muted = Color(0xFFB4B3AE),
    onDark = Color(0xFFFFFFFF),
    onDarkMuted = Color(0xB3FFFFFF),
    success = Color(0xFF15803D),
    warning = Color(0xFFD97706),
    error = Color(0xFFDC2626)
)

val DarkNotionColors = NotionColors(
    isDark = true,
    primary = Color(0xFF8B6BFF),
    primaryPressed = Color(0xFF7552F5),
    primaryDeep = Color(0xFF5B35D5),
    onPrimary = Color(0xFFFFFFFF),
    brandNavy = Color(0xFF0F172A),
    brandNavyDeep = Color(0xFF090E1A),
    brandNavyMid = Color(0xFF1E293B),
    linkBlue = Color(0xFF58B4E3),
    brandPink = Color(0xFFF472B6),
    brandOrange = Color(0xFFFB923C),
    brandOrangeDeep = Color(0xFFFDBA74),
    brandPurple800 = Color(0xFFC4B5FD),
    brandTeal = Color(0xFF2DD4BF),
    brandGreen = Color(0xFF4ADE80),
    brandYellow = Color(0xFFFDE047),
    brandBrown = Color(0xFFD6A87C),
    tintPeach = Color(0xFF2E221A),
    tintRose = Color(0xFF2D1E27),
    tintMint = Color(0xFF1A2B22),
    tintLavender = Color(0xFF251F36),
    tintSky = Color(0xFF1A2834),
    tintYellow = Color(0xFF2C2819),
    tintYellowBold = Color(0xFFFACC15),
    tintCream = Color(0xFF27251F),
    tintGray = Color(0xFF262626),
    canvas = Color(0xFF191919),
    surface = Color(0xFF212121),
    surfaceSoft = Color(0xFF2A2A2A),
    hairline = Color(0xFF343434),
    hairlineSoft = Color(0xFF2B2B2B),
    hairlineStrong = Color(0xFF484848),
    inkDeep = Color(0xFFFFFFFF),
    ink = Color(0xFFF2F2F0),
    charcoal = Color(0xFFE3E2DE),
    slate = Color(0xFFB3B2AC),
    steel = Color(0xFF9B9A95),
    stone = Color(0xFF7E7D78),
    muted = Color(0xFF605F5B),
    onDark = Color(0xFFFFFFFF),
    onDarkMuted = Color(0xB3FFFFFF),
    success = Color(0xFF4ADE80),
    warning = Color(0xFFFBBF24),
    error = Color(0xFFF87171)
)

val LocalNotionColors = staticCompositionLocalOf { LightNotionColors }

object NotionRadius {
    val xs = RoundedCornerShape(4.dp)   // Tag chips
    val sm = RoundedCornerShape(6.dp)   // Type badges
    val md = RoundedCornerShape(8.dp)   // Rectangular buttons, inputs, search bar
    val lg = RoundedCornerShape(12.dp)  // Cards, workspace mockup, calculator tiles
    val xl = RoundedCornerShape(16.dp)  // Feature panels
    val full = RoundedCornerShape(999.dp) // Status badges & pill tabs ONLY
}

private val NotionFont = FontFamily.SansSerif

val NotionTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = NotionFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 34.sp,
        letterSpacing = (-1.0).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = NotionFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 29.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = NotionFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontFamily = NotionFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 23.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = NotionFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = NotionFont,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = NotionFont,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    ),
    labelLarge = TextStyle(
        fontFamily = NotionFont,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp
    ),
    labelMedium = TextStyle(
        fontFamily = NotionFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = NotionFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.1.sp
    )
)

val TabularNumberStyle = TextStyle(
    fontFamily = NotionFont,
    fontWeight = FontWeight.SemiBold,
    fontFeatureSettings = "tnum"
)

@Composable
fun NotionTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val notionColors = if (darkTheme) DarkNotionColors else LightNotionColors

    val materialScheme = if (darkTheme) {
        darkColorScheme(
            primary = notionColors.primary,
            onPrimary = notionColors.onPrimary,
            background = notionColors.canvas,
            onBackground = notionColors.ink,
            surface = notionColors.surface,
            onSurface = notionColors.ink,
            surfaceVariant = notionColors.surfaceSoft,
            onSurfaceVariant = notionColors.slate,
            outline = notionColors.hairline,
            error = notionColors.error
        )
    } else {
        lightColorScheme(
            primary = notionColors.primary,
            onPrimary = notionColors.onPrimary,
            background = notionColors.canvas,
            onBackground = notionColors.ink,
            surface = notionColors.surface,
            onSurface = notionColors.ink,
            surfaceVariant = notionColors.surfaceSoft,
            onSurfaceVariant = notionColors.slate,
            outline = notionColors.hairline,
            error = notionColors.error
        )
    }

    CompositionLocalProvider(LocalNotionColors provides notionColors) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = NotionTypography,
            shapes = Shapes(
                extraSmall = NotionRadius.xs,
                small = NotionRadius.sm,
                medium = NotionRadius.md,
                large = NotionRadius.lg,
                extraLarge = NotionRadius.xl
            ),
            content = content
        )
    }
}

object Notion {
    val colors: NotionColors
        @Composable get() = LocalNotionColors.current
}
