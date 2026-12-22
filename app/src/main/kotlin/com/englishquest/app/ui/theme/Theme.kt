package com.englishquest.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val WarmCanvas = Color(0xFFFFFBF2)
val WarmCream = Color(0xFFFFF9EF)
val WarmSoft = Color(0xFFFFF2DF)
val CoralPrimary = Color(0xFFF06543)
val CoralSoft = Color(0xFFFFEFEA)
val MintSecondary = Color(0xFF249B76)
val MintSoft = Color(0xFFE8F8F2)
val HoneyTertiary = Color(0xFFF2A21B)
val HoneySoft = Color(0xFFFFF6DF)
val SkyAccent = Color(0xFF347FC4)
val SkySoft = Color(0xFFEAF4FD)
val InkPrimary = Color(0xFF2D2622)
val InkSecondary = Color(0xFF685B52)

private val EnglishQuestColorScheme = lightColorScheme(
    primary = CoralPrimary,
    onPrimary = Color.White,
    primaryContainer = CoralSoft,
    onPrimaryContainer = Color(0xFF7D2510),
    secondary = MintSecondary,
    onSecondary = Color.White,
    secondaryContainer = MintSoft,
    onSecondaryContainer = Color(0xFF104F3B),
    tertiary = HoneyTertiary,
    onTertiary = Color.White,
    tertiaryContainer = HoneySoft,
    onTertiaryContainer = Color(0xFF6B4300),
    background = WarmCanvas,
    onBackground = InkPrimary,
    surface = Color.White,
    onSurface = InkPrimary,
    surfaceVariant = WarmSoft,
    onSurfaceVariant = InkSecondary,
    outline = Color(0xFFE5D4BE),
)

private val EnglishQuestTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
    ),
)

@Composable
fun EnglishQuestTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EnglishQuestColorScheme,
        typography = EnglishQuestTypography,
        content = content,
    )
}
