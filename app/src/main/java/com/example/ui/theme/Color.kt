package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Accessible, High-Contrast Soft Lavender Light Palette
val LavenderBackdrop = Color(0xFFD6D4FA)
val LavenderScreenBg = Color(0xFFF2F1FA)
val CardWhite = Color(0xFFFFFFFF)
val PrimaryInk = Color(0xFF17162B)
val BodyTextSoft = Color(0xFF2D2B47)
val SecondaryMuted = Color(0xFF4F4D6D)
val AccentLavender = Color(0xFF584CC8)

// Crisp Borders & Subtle Surfaces
val SoftBorder = Color(0xFFD6D3EB)
val SubtleDivider = Color(0xFFE3E0F4)
val SoftShadowTint = Color(0x1617162B)
val ActivePillBg = Color(0xFFE5E1FA)

// Accessible, Low-Glare Lavender Slate Dark Palette
val DarkBackdrop = Color(0xFF141420)
val DarkScreenBg = Color(0xFF1B1B29)
val DarkCardSurface = Color(0xFF242436)
val DarkPrimaryText = Color(0xFFE5E3F5)
val DarkBodySoftText = Color(0xFFC8C5DF)
val DarkSecondaryText = Color(0xFFA4A1C2)
val DarkBorder = Color(0xFF3E3D59)
val DarkActivePillBg = Color(0xFF312F4D)
val DarkOnAccent = Color(0xFF171628)

// Selectable Color Themes (WCAG AA+ Contrast in Light & Dark Modes)
enum class NotezyPalette(
    val displayName: String,
    val backdrop: Color,
    val screenBg: Color,
    val accent: Color,
    val darkAccent: Color,
    val activePill: Color,
    val softBorder: Color
) {
    LAVENDER(
        displayName = "Lavender",
        backdrop = Color(0xFFD6D4FA),
        screenBg = Color(0xFFF2F1FA),
        accent = Color(0xFF584CC8),
        darkAccent = Color(0xFFA8A1F2),
        activePill = Color(0xFFE5E1FA),
        softBorder = Color(0xFFD6D3EB)
    ),
    OCEAN(
        displayName = "Sky Blue",
        backdrop = Color(0xFFCBE1F9),
        screenBg = Color(0xFFF1F6FC),
        accent = Color(0xFF2561BF),
        darkAccent = Color(0xFF8AB8F0),
        activePill = Color(0xFFE0ECFC),
        softBorder = Color(0xFFD0DEF0)
    ),
    MINT(
        displayName = "Mint",
        backdrop = Color(0xFFC5ECE0),
        screenBg = Color(0xFFF0F9F5),
        accent = Color(0xFF1C7E56),
        darkAccent = Color(0xFF7FD1AE),
        activePill = Color(0xFFDBF3E8),
        softBorder = Color(0xFFCEE6DB)
    ),
    ROSE(
        displayName = "Blush",
        backdrop = Color(0xFFF8D3DB),
        screenBg = Color(0xFFFCF3F5),
        accent = Color(0xFFB83951),
        darkAccent = Color(0xFFE893A3),
        activePill = Color(0xFFFCE3E9),
        softBorder = Color(0xFFECD6DC)
    )
}
