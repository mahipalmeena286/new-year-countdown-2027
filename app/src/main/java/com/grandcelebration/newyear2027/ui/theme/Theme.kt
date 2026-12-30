package com.grandcelebration.newyear2027.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.grandcelebration.newyear2027.R

@OptIn(ExperimentalTextApi::class)
val ScriptFontFamily: FontFamily = FontFamily(
    Font(resId = R.font.great_vibes, weight = FontWeight.Normal)
)

@OptIn(ExperimentalTextApi::class)
val RoyalDisplayFontFamily: FontFamily = FontFamily(
    Font(
        resId = R.font.cinzel_var,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    ),
    Font(
        resId = R.font.cinzel_var,
        weight = FontWeight.ExtraBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(800))
    ),
    Font(
        resId = R.font.cinzel_var,
        weight = FontWeight.Black,
        variationSettings = FontVariation.Settings(FontVariation.weight(900))
    )
)

@OptIn(ExperimentalTextApi::class)
val CleanUiFontFamily: FontFamily = FontFamily(
    Font(
        resId = R.font.montserrat_var,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        resId = R.font.montserrat_var,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        resId = R.font.montserrat_var,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
    Font(
        resId = R.font.montserrat_var,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    ),
    Font(
        resId = R.font.montserrat_var,
        weight = FontWeight.ExtraBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(800))
    )
)

private val BlackGoldColorScheme = darkColorScheme(
    primary = Color(0xFFFFD54F),
    onPrimary = Color(0xFF140D00),
    secondary = Color(0xFFF5A623),
    onSecondary = Color(0xFF1A1000),
    background = Color(0xFF05060C),
    onBackground = Color(0xFFFFF8E1),
    surface = Color(0xFF0A0D18),
    onSurface = Color(0xFFFFF4D2),
    surfaceVariant = Color(0xFF141827),
    onSurfaceVariant = Color(0xFFC7CDDF),
    outline = Color(0x66FFD54F)
)

private val GrandTypography = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = RoyalDisplayFontFamily),
        displayMedium = displayMedium.copy(fontFamily = RoyalDisplayFontFamily),
        headlineLarge = headlineLarge.copy(fontFamily = RoyalDisplayFontFamily),
        headlineMedium = headlineMedium.copy(fontFamily = RoyalDisplayFontFamily),
        titleLarge = titleLarge.copy(fontFamily = CleanUiFontFamily),
        titleMedium = titleMedium.copy(fontFamily = CleanUiFontFamily),
        bodyLarge = bodyLarge.copy(fontFamily = CleanUiFontFamily),
        bodyMedium = bodyMedium.copy(fontFamily = CleanUiFontFamily),
        labelLarge = labelLarge.copy(fontFamily = CleanUiFontFamily),
        labelMedium = labelMedium.copy(fontFamily = CleanUiFontFamily),
        labelSmall = labelSmall.copy(fontFamily = CleanUiFontFamily)
    )
}

@Composable
fun NewYearCountdownTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BlackGoldColorScheme,
        typography = GrandTypography,
        content = content
    )
}
