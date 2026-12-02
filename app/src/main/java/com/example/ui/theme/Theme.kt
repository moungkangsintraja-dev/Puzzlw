package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.PageColorMode
import com.example.data.model.SintraverseThemeMode

private val DarkAcademiaColorScheme = darkColorScheme(
    primary = MutedGold,
    onPrimary = DeepEspresso,
    primaryContainer = GoldWash,
    onPrimaryContainer = IvoryInk,
    secondary = BurgundyBright,
    onSecondary = WarmIvory,
    secondaryContainer = BurgundySoft,
    onSecondaryContainer = IvoryInk,
    tertiary = AntiqueParchment,
    onTertiary = EspressoInk,
    background = DarkCharcoal,
    onBackground = IvoryInk,
    surface = DeepEspresso,
    onSurface = IvoryInk,
    surfaceVariant = EspressoSurface,
    onSurfaceVariant = MutedIvoryInk,
    surfaceContainerLow = EspressoSurface,
    surfaceContainer = EspressoElevated,
    surfaceContainerHigh = Color(0xFF3A2B23),
    outline = Color(0xFF5D4B3E),
    outlineVariant = Color(0xFF3B2E26),
    error = Color(0xFFE57373),
    onError = DeepEspresso
)

private val ClassicParchmentColorScheme = lightColorScheme(
    primary = Burgundy,
    onPrimary = WarmIvory,
    primaryContainer = Color(0xFFECD3D6),
    onPrimaryContainer = Color(0xFF440F18),
    secondary = BurnishedGold,
    onSecondary = WarmIvory,
    secondaryContainer = ParchmentHigh,
    onSecondaryContainer = EspressoInk,
    tertiary = EspressoElevated,
    onTertiary = WarmIvory,
    background = AntiqueParchment,
    onBackground = EspressoInk,
    surface = WarmIvory,
    onSurface = EspressoInk,
    surfaceVariant = ParchmentContainer,
    onSurfaceVariant = SepiaInk,
    surfaceContainerLow = ParchmentContainer,
    surfaceContainer = Color(0xFFE4D3B6),
    surfaceContainerHigh = ParchmentHigh,
    outline = Color(0xFFA99276),
    outlineVariant = Color(0xFFD0BE9F),
    error = CrimsonError,
    onError = WarmIvory
)

private val CleanMinimalistColorScheme = lightColorScheme(
    primary = Color(0xFF5D242E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF2E2E4),
    onPrimaryContainer = Color(0xFF3D141C),
    secondary = Color(0xFFA6803B),
    onSecondary = Color.White,
    secondaryContainer = AlabasterHigh,
    onSecondaryContainer = CharcoalInk,
    tertiary = Color(0xFF3A3530),
    onTertiary = Color.White,
    background = Color(0xFFFDFBF7),
    onBackground = CharcoalInk,
    surface = Color.White,
    onSurface = CharcoalInk,
    surfaceVariant = AlabasterSurface,
    onSurfaceVariant = SlateMutedInk,
    surfaceContainerLow = AlabasterSurface,
    surfaceContainer = Color(0xFFEEEAE1),
    surfaceContainerHigh = AlabasterHigh,
    outline = Color(0xFFC2BBB0),
    outlineVariant = Color(0xFFE0DAD0),
    error = CrimsonError,
    onError = Color.White
)

data class ManuscriptPalette(
    val pageBackground: Color,
    val pageText: Color,
    val pageBorder: Color,
    val accentGold: Color,
    val accentBurgundy: Color,
    val isDark: Boolean
)

val LocalManuscriptPalette = staticCompositionLocalOf {
    ManuscriptPalette(
        pageBackground = EspressoSurface,
        pageText = IvoryInk,
        pageBorder = Color(0xFF4A3B30),
        accentGold = MutedGold,
        accentBurgundy = BurgundyBright,
        isDark = true
    )
}

val SintraverseShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SintraverseTheme(
    themeMode: SintraverseThemeMode = SintraverseThemeMode.DARK_ACADEMIA,
    pageColorMode: PageColorMode = PageColorMode.THEME_DEFAULT,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        SintraverseThemeMode.DARK_ACADEMIA -> DarkAcademiaColorScheme
        SintraverseThemeMode.CLASSIC_PARCHMENT -> ClassicParchmentColorScheme
        SintraverseThemeMode.CLEAN_MINIMALIST -> CleanMinimalistColorScheme
    }

    val manuscriptPalette = when (pageColorMode) {
        PageColorMode.ANTIQUE_PARCHMENT -> ManuscriptPalette(
            pageBackground = AntiqueParchment,
            pageText = EspressoInk,
            pageBorder = Color(0xFFCBB694),
            accentGold = BurnishedGold,
            accentBurgundy = Burgundy,
            isDark = false
        )
        PageColorMode.WARM_IVORY -> ManuscriptPalette(
            pageBackground = WarmIvory,
            pageText = EspressoInk,
            pageBorder = Color(0xFFD9CBB3),
            accentGold = BurnishedGold,
            accentBurgundy = Burgundy,
            isDark = false
        )
        PageColorMode.AGED_VELLUM -> ManuscriptPalette(
            pageBackground = AgedVellum,
            pageText = Color(0xFF2B1D14),
            pageBorder = Color(0xFFBFA882),
            accentGold = BurnishedGold,
            accentBurgundy = Burgundy,
            isDark = false
        )
        PageColorMode.OBSIDIAN_INK -> ManuscriptPalette(
            pageBackground = Color(0xFF1B1512),
            pageText = IvoryInk,
            pageBorder = Color(0xFF493A2E),
            accentGold = MutedGold,
            accentBurgundy = BurgundyBright,
            isDark = true
        )
        PageColorMode.CRISP_ALABASTER -> ManuscriptPalette(
            pageBackground = Color(0xFFFFFFFF),
            pageText = CharcoalInk,
            pageBorder = Color(0xFFDCD6CC),
            accentGold = Color(0xFFA6803B),
            accentBurgundy = Color(0xFF5D242E),
            isDark = false
        )
        PageColorMode.THEME_DEFAULT -> when (themeMode) {
            SintraverseThemeMode.DARK_ACADEMIA -> ManuscriptPalette(
                pageBackground = Color(0xFF1F1713),
                pageText = IvoryInk,
                pageBorder = Color(0xFF4C3C30),
                accentGold = MutedGold,
                accentBurgundy = BurgundyBright,
                isDark = true
            )
            SintraverseThemeMode.CLASSIC_PARCHMENT -> ManuscriptPalette(
                pageBackground = WarmIvory,
                pageText = EspressoInk,
                pageBorder = Color(0xFFCBB694),
                accentGold = BurnishedGold,
                accentBurgundy = Burgundy,
                isDark = false
            )
            SintraverseThemeMode.CLEAN_MINIMALIST -> ManuscriptPalette(
                pageBackground = Color.White,
                pageText = CharcoalInk,
                pageBorder = Color(0xFFE0DAD0),
                accentGold = Color(0xFFA6803B),
                accentBurgundy = Color(0xFF5D242E),
                isDark = false
            )
        }
    }

    CompositionLocalProvider(LocalManuscriptPalette provides manuscriptPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SintraverseTypography,
            shapes = SintraverseShapes,
            content = content
        )
    }
}
