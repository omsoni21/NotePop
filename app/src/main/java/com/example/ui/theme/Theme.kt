package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class NotezyExtendedColors(
    val backdrop: Color,
    val screenBackground: Color,
    val cardSurface: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val bodySoftText: Color,
    val accent: Color,
    val onAccent: Color,
    val softBorder: Color,
    val activePillBg: Color,
    val shadowTint: Color,
    val isDark: Boolean
)

val LocalNotezyColors = staticCompositionLocalOf {
    NotezyExtendedColors(
        backdrop = LavenderBackdrop,
        screenBackground = LavenderScreenBg,
        cardSurface = CardWhite,
        primaryText = PrimaryInk,
        secondaryText = SecondaryMuted,
        bodySoftText = BodyTextSoft,
        accent = AccentLavender,
        onAccent = Color.White,
        softBorder = SoftBorder,
        activePillBg = ActivePillBg,
        shadowTint = SoftShadowTint,
        isDark = false
    )
}

private val NotezyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun NotezyTheme(
    darkTheme: Boolean = false,
    textScale: Float = 1.0f,
    palette: NotezyPalette = NotezyPalette.LAVENDER,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.darkAccent,
            onPrimary = DarkOnAccent,
            primaryContainer = DarkActivePillBg,
            onPrimaryContainer = DarkPrimaryText,
            secondary = DarkActivePillBg,
            onSecondary = DarkPrimaryText,
            background = DarkScreenBg,
            onBackground = DarkPrimaryText,
            surface = DarkCardSurface,
            onSurface = DarkPrimaryText,
            surfaceVariant = DarkCardSurface,
            onSurfaceVariant = DarkSecondaryText,
            outline = DarkBorder,
            outlineVariant = DarkBorder
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = Color.White,
            primaryContainer = palette.activePill,
            onPrimaryContainer = PrimaryInk,
            secondary = palette.backdrop,
            onSecondary = PrimaryInk,
            background = palette.screenBg,
            onBackground = PrimaryInk,
            surface = CardWhite,
            onSurface = PrimaryInk,
            surfaceVariant = palette.screenBg,
            onSurfaceVariant = SecondaryMuted,
            outline = palette.softBorder,
            outlineVariant = palette.softBorder
        )
    }

    val extendedColors = if (darkTheme) {
        NotezyExtendedColors(
            backdrop = DarkBackdrop,
            screenBackground = DarkScreenBg,
            cardSurface = DarkCardSurface,
            primaryText = DarkPrimaryText,
            secondaryText = DarkSecondaryText,
            bodySoftText = DarkBodySoftText,
            accent = palette.darkAccent,
            onAccent = DarkOnAccent,
            softBorder = DarkBorder,
            activePillBg = DarkActivePillBg,
            shadowTint = Color(0x20000000),
            isDark = true
        )
    } else {
        NotezyExtendedColors(
            backdrop = palette.backdrop,
            screenBackground = palette.screenBg,
            cardSurface = CardWhite,
            primaryText = PrimaryInk,
            secondaryText = SecondaryMuted,
            bodySoftText = BodyTextSoft,
            accent = palette.accent,
            onAccent = Color.White,
            softBorder = palette.softBorder,
            activePillBg = palette.activePill,
            shadowTint = SoftShadowTint,
            isDark = false
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalNotezyColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = notezyTypography(textScale),
            shapes = NotezyShapes,
            content = content
        )
    }
}
