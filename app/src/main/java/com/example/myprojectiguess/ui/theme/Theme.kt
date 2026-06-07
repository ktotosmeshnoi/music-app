package com.example.myprojectiguess.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val LightPastelColorScheme = lightColorScheme(
    primary = DeepPastelPurple,
    secondary = DeepPastelBlue,
    tertiary = PastelPurple,
    background = Color(0xFFFDFBFF),
    surface = Color(0xFFF3E5F5),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = SoftDark,
    onSurface = SoftDark,
    primaryContainer = PastelPurple,
    secondaryContainer = PastelBlue
)

val DarkPastelColorScheme = darkColorScheme(
    primary = PastelPurple,
    secondary = PastelBlue,
    tertiary = DeepPastelPurple,
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    onPrimary = Color(0xFF311B92),
    onSecondary = Color(0xFF01579B),
    onBackground = Color(0xFFE6E1E5),
    onSurface = Color(0xFFE6E1E5),
    primaryContainer = Color(0xFF4527A0),
    secondaryContainer = Color(0xFF0277BD)
)

@Composable
fun MyProjectTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkPastelColorScheme else LightPastelColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
