package top.cenmin.tailcontrol.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
@Suppress("UNUSED_PARAMETER")
fun TailControlTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val miuixColors = if (darkTheme) TailMiuixDarkColors else TailMiuixLightColors
    val materialColors = if (darkTheme) DarkColors else LightColors
    val statusColors = statusColorsFor(materialColors, darkTheme)

    MiuixTheme(colors = miuixColors) {
        CompositionLocalProvider(LocalStatusColors provides statusColors) {
            MaterialTheme(
                colorScheme = materialColors,
                typography = TailTypography,
                content = content,
            )
        }
    }
}
