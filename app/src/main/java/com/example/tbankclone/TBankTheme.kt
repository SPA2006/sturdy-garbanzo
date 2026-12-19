package com.example.tbankclone

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import java.text.NumberFormat
import java.util.Locale

@Immutable
data class TBankColorPalette(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val searchBackground: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val yellow: Color,
    val blue: Color,
    val green: Color,
    val red: Color,
    val divider: Color,
    val navBar: Color,
    val limeBadge: Color,
    val limeBadgeContent: Color,
    val purpleContainer: Color,
    val purpleAccent: Color
)

val LightTBankColors = TBankColorPalette(
    background = Color(0xFFF6F7F8),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFF1F3F5),
    searchBackground = Color(0xFFEAECEF),
    textPrimary = Color(0xFF1C1C1E),
    textSecondary = Color(0xFF79818C),
    yellow = Color(0xFFFFDD2D),
    blue = Color(0xFF126DF7),
    green = Color(0xFF00B92D),
    red = Color(0xFFE01F19),
    divider = Color(0xFFECEEF1),
    navBar = Color(0xFFFFFFFF),
    limeBadge = Color(0xFFA7E92F),
    limeBadgeContent = Color(0xFF141416),
    purpleContainer = Color(0xFFEDE6FF),
    purpleAccent = Color(0xFF7C4DFF)
)

val DarkTBankColors = TBankColorPalette(
    background = Color(0xFF0E0E10),
    surface = Color(0xFF1C1C1E),
    surfaceElevated = Color(0xFF28282B),
    searchBackground = Color(0xFF2B2B2E),
    textPrimary = Color(0xFFF5F5F7),
    textSecondary = Color(0xFF8E8E93),
    yellow = Color(0xFFFFDD2D),
    blue = Color(0xFF428BF9),
    green = Color(0xFF24C94D),
    red = Color(0xFFFF453A),
    divider = Color(0xFF2A2A2E),
    navBar = Color(0xFF111113),
    limeBadge = Color(0xFFA7E92F),
    limeBadgeContent = Color(0xFF141416),
    purpleContainer = Color(0xFF3E2D63),
    purpleAccent = Color(0xFFB48EFF)
)

val LocalTBankColors = staticCompositionLocalOf { DarkTBankColors }

object TBankTheme {
    val colors: TBankColorPalette
        @Composable
        get() = LocalTBankColors.current
}

@Composable
fun TBankTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkTBankColors else LightTBankColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    val materialScheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.yellow,
            onPrimary = Color(0xFF1C1C1E),
            secondary = palette.blue,
            background = palette.background,
            surface = palette.surface,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary
        )
    } else {
        lightColorScheme(
            primary = palette.yellow,
            onPrimary = Color(0xFF1C1C1E),
            secondary = palette.blue,
            background = palette.background,
            surface = palette.surface,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary
        )
    }

    CompositionLocalProvider(LocalTBankColors provides palette) {
        MaterialTheme(
            colorScheme = materialScheme,
            content = content
        )
    }
}

fun formatRubles(amount: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale("ru", "RU")).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 0
    }
    return "${formatter.format(amount)} ₽"
}
