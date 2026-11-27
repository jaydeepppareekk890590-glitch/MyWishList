package com.example.mywishlist.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = Color(0xFF7550A0), onPrimary = Color.White,
    primaryContainer = Color(0xFFEEDFFB), onPrimaryContainer = Color(0xFF35204E),
    secondary = Color(0xFF7550A0), background = Color(0xFFFCF9FF), onBackground = Color(0xFF251F2C),
    surface = Color(0xFFFCF9FF), onSurface = Color(0xFF251F2C),
    surfaceVariant = Color(0xFFF0EAF5), onSurfaceVariant = Color(0xFF665D70), outline = Color(0xFF82778C)
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFFDDC0FA), onPrimary = Color(0xFF3E2457),
    primaryContainer = Color(0xFF503466), onPrimaryContainer = Color(0xFFF1DFFF),
    secondary = Color(0xFFDDC0FA), background = Color(0xFF1B171F), onBackground = Color(0xFFECE3F1),
    surface = Color(0xFF1B171F), onSurface = Color(0xFFECE3F1),
    surfaceVariant = Color(0xFF302936), onSurfaceVariant = Color(0xFFD0C4DA), outline = Color(0xFF9C8EA7)
)

@Composable
fun MyWishListTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (darkTheme) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) SideEffect {
        (view.context as? Activity)?.window?.let { window ->
            window.statusBarColor = colors.background.toArgb()
            window.navigationBarColor = colors.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }
    MaterialTheme(colorScheme = colors, typography = Typography, content = content)
}
