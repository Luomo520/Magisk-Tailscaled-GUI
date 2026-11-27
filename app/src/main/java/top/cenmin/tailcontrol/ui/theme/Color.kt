package top.cenmin.tailcontrol.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.theme.darkColorScheme as miuixDarkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme as miuixLightColorScheme

private val MiuixBlue = Color(0xFF3482FF)

/** TailControl's stable Miuix palette. */
val TailMiuixLightColors = miuixLightColorScheme(
    primary = MiuixBlue,
    primaryVariant = MiuixBlue,
    tertiaryContainer = Color(0xFFEAF2FF),
    onTertiaryContainer = MiuixBlue,
    surface = Color(0xFFF7F7F7),
    surfaceContainer = Color.White,
    outline = Color(0xFFD9D9D9),
)

val TailMiuixDarkColors = miuixDarkColorScheme(
    primary = Color(0xFF5DAAFF),
    primaryVariant = Color(0xFF277AF7),
    surface = Color.Black,
    surfaceVariant = Color(0xFF242424),
    surfaceContainer = Color(0xFF242424),
    outline = Color(0xFF404040),
)

val LightColors = lightColorScheme(
    primary = MiuixBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEAF2FF),
    onPrimaryContainer = Color(0xFF0B3D91),
    secondary = Color(0xFF6C6C6C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEFEFEF),
    onSecondaryContainer = Color(0xFF303030),
    tertiary = MiuixBlue,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEAF2FF),
    onTertiaryContainer = Color(0xFF0B3D91),
    error = Color(0xFFE94634),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color.White,
    onBackground = Color.Black,
    surface = Color(0xFFF7F7F7),
    onSurface = Color.Black,
    surfaceVariant = Color.White,
    onSurfaceVariant = Color(0xFF666666),
    outline = Color(0xFFD9D9D9),
    outlineVariant = Color(0xFFE0E0E0),
)

val DarkColors = darkColorScheme(
    primary = Color(0xFF5DAAFF),
    onPrimary = Color(0xFF00315F),
    primaryContainer = Color(0xFF145CB8),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFFBEBEBE),
    onSecondary = Color(0xFF303030),
    secondaryContainer = Color(0xFF3A3A3A),
    onSecondaryContainer = Color(0xFFE6E6E6),
    tertiary = Color(0xFF5DAAFF),
    onTertiary = Color(0xFF00315F),
    tertiaryContainer = Color(0xFF145CB8),
    onTertiaryContainer = Color.White,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color.Black,
    onBackground = Color(0xFFF2F2F2),
    surface = Color(0xFF181818),
    onSurface = Color(0xFFF2F2F2),
    surfaceVariant = Color(0xFF242424),
    onSurfaceVariant = Color(0xFFB8B8B8),
    outline = Color(0xFF404040),
    outlineVariant = Color(0xFF393939),
)
