package com.cengizsutcu.sentinelai.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Figma'daki renklerimizi Android'in sistem renkleriyle eşleştiriyoruz
private val DarkColorScheme = darkColorScheme(
    primary = SentinelGreen,
    background = BackgroundDark,
    surface = CardSurface,
    error = SentinelRed
)

@Composable
fun SentinelAITheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Telefonun en üstteki bildirim çubuğunun rengini de arka planımızla aynı yapıyoruz
            window.statusBarColor = BackgroundDark.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}