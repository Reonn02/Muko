package org.example.project

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color

/**
 * Custom color palette for the Muko app, beyond Material3's built-in roles.
 */
data class AppColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val primary: Color,
    val secondary: Color,
    val text: Color,
    val textSecondary: Color,
    val border: Color,
    val hover: Color,
    val accent: Color,
    val accentDark: Color,
    val error: Color,
    val errorDark: Color,
    val link: Color,
    val cardBackground: Color,
    val buttonText: Color,
    val darkBackground: Color,
    val iconButtonBg: Color,
    val iconButtonStroke: Color,
    val iconButtonIcon: Color,
    val outlinedButtonBg: Color,
    val outlinedButtonText: Color,
    val outlinedButtonBorder: Color
)

val LightAppColors = AppColors(
    isDark = false,
    background = White,
    surface = White,
    primary = DarkGreen,
    secondary = MidGray,
    text = DarkFont,
    textSecondary = DarkGray,
    border = LightGray,
    hover = GrayHover,
    accent = LightYellow,
    accentDark = DarkYellow,
    error = LightRed,
    errorDark = DarkRed,
    link = LinkBlue,
    cardBackground = White,
    buttonText = White,
    darkBackground = DarkBg,
    iconButtonBg = White,
    iconButtonStroke = LightGray,
    iconButtonIcon = DarkGray, // Or whatever light mode uses
    outlinedButtonBg = White,
    outlinedButtonText = DarkGreen,
    outlinedButtonBorder = LightGray
)

val DarkAppColors = AppColors(
    isDark = true,
    background = DarkBg,
    surface = Color(0xFF1A1A1A),
    primary = DarkGreen,
    secondary = MidGray,
    text = White,
    textSecondary = LightGray,
    border = DarkGray,
    hover = HoverGray,
    accent = LightYellow,
    accentDark = DarkYellow,
    error = LightRed,
    errorDark = DarkRed,
    link = LinkBlue,
    cardBackground = Color(0xFF1E1E1E),
    buttonText = DarkFont, // DarkFont on White button
    darkBackground = DarkBg,
    iconButtonBg = MidGray,
    iconButtonStroke = DarkGray,
    iconButtonIcon = White,
    outlinedButtonBg = White,
    outlinedButtonText = DarkFont,
    outlinedButtonBorder = White
)

val LocalAppColors = staticCompositionLocalOf { LightAppColors }

private val LightMaterialColorScheme = lightColorScheme(
    primary = DarkGreen,
    onPrimary = White,
    primaryContainer = Color(0xFFB8F5C5),
    onPrimaryContainer = DarkGreen,
    secondary = MidGray,
    onSecondary = White,
    background = White,
    onBackground = DarkFont,
    surface = White,
    onSurface = DarkFont,
    error = LightRed,
    onError = White,
    outline = LightGray
)

private val DarkMaterialColorScheme = darkColorScheme(
    primary = DarkGreen,
    onPrimary = White,
    primaryContainer = Color(0xFF0D4A1A),
    onPrimaryContainer = Color(0xFFB8F5C5),
    secondary = MidGray,
    onSecondary = White,
    background = DarkBg,
    onBackground = White,
    surface = Color(0xFF1A1A1A),
    onSurface = White,
    error = LightRed,
    onError = White,
    outline = DarkGray
)

object MukoTheme {
    val colors: AppColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAppColors.current
}

@Composable
fun MukoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val appColors = if (darkTheme) DarkAppColors else LightAppColors
    val materialColorScheme = if (darkTheme) DarkMaterialColorScheme else LightMaterialColorScheme

    CompositionLocalProvider(
        LocalAppColors provides appColors
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            content = content
        )
    }
}