package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.model.ThemePalette

val GameThemes = listOf(
    // 0. Nudes & Neutrals (Default as requested)
    ThemePalette(
        id = "theme_nudes",
        name = "Nudes & Neutrals",
        background = Color(0xFFF7F4EF),
        surface = Color(0xFFEFECE6),
        tileOff = Color(0xFFDFDBD0),
        tileOn = Color(0xFFF9F6F0),
        textColor = Color(0xFF4A453B),
        accentColor = Color(0xFFC29B38),
        previewGlow = Color(0xFFE8DFC9)
    ),
    // 1. Soft Pastels
    ThemePalette(
        id = "theme_pastels",
        name = "Soft Pastels",
        background = Color(0xFFF0F4F8),
        surface = Color(0xFFE2E8F0),
        tileOff = Color(0xFFCBD5E1),
        tileOn = Color(0xFF93C5FD),
        textColor = Color(0xFF1E293B),
        accentColor = Color(0xFF60A5FA),
        previewGlow = Color(0xFFBFDBFE)
    ),
    // 2. Deep Forest Green
    ThemePalette(
        id = "theme_forest",
        name = "Deep Forest Green",
        background = Color(0xFF12231D),
        surface = Color(0xFF1B3029),
        tileOff = Color(0xFF28473D),
        tileOn = Color(0xFFE2C044),
        textColor = Color(0xFFE8ECE9),
        accentColor = Color(0xFF52B788),
        previewGlow = Color(0xFF386657)
    ),
    // 3. Deep Navy Blue
    ThemePalette(
        id = "theme_navy",
        name = "Deep Navy Blue",
        background = Color(0xFF0F172A),
        surface = Color(0xFF1E293B),
        tileOff = Color(0xFF334155),
        tileOn = Color(0xFF38BDF8),
        textColor = Color(0xFFF1F5F9),
        accentColor = Color(0xFF818CF8),
        previewGlow = Color(0xFF1E3A8A)
    ),
    // 4. Neon & Vibrant
    ThemePalette(
        id = "theme_neon",
        name = "Neon & Vibrant",
        background = Color(0xFF09090B),
        surface = Color(0xFF18181B),
        tileOff = Color(0xFF27272A),
        tileOn = Color(0xFF22D3EE),
        textColor = Color(0xFFFAFAFA),
        accentColor = Color(0xFFEC4899),
        previewGlow = Color(0xFF0E7490)
    ),
    // 5. Greyscale
    ThemePalette(
        id = "theme_greyscale",
        name = "Greyscale",
        background = Color(0xFFFAFAFA),
        surface = Color(0xFFF4F4F5),
        tileOff = Color(0xFFE4E4E7),
        tileOn = Color(0xFF18181B),
        textColor = Color(0xFF27272A),
        accentColor = Color(0xFF52525B),
        previewGlow = Color(0xFFD4D4D8)
    ),
    // 6. Pink / Girly / Glittery
    ThemePalette(
        id = "theme_pink",
        name = "Pink / Glittery ✨",
        background = Color(0xFFFFF0F5),
        surface = Color(0xFFFFE4E9),
        tileOff = Color(0xFFFFC0CB),
        tileOn = Color(0xFFFF69B4),
        textColor = Color(0xFF8B008B),
        accentColor = Color(0xFFFF1493),
        previewGlow = Color(0xFFFFB6C1),
        hasShimmer = true
    ),
    // 7. Shaded Accent (Monochrome Teal)
    ThemePalette(
        id = "theme_teal",
        name = "Shaded Accent Teal",
        background = Color(0xFFE6FFFA),
        surface = Color(0xFFB2F5EA),
        tileOff = Color(0xFF81E6D9),
        tileOn = Color(0xFF00A3C4),
        textColor = Color(0xFF0D9488),
        accentColor = Color(0xFF0F766E),
        previewGlow = Color(0xFF4FD1C5)
    ),
    // 8. Premium Image Theme: Cosmic Nebula ($0.50)
    ThemePalette(
        id = "theme_cosmic",
        name = "Cosmic Nebula 🌌",
        price = "$0.50",
        backgroundImageRes = R.drawable.img_cosmic_nebula_1797507586279,
        background = Color(0xFF130924),
        surface = Color(0xCC2A1448),
        tileOff = Color(0x884C1D95),
        tileOn = Color(0xFFC084FC),
        textColor = Color(0xFFFAF5FF),
        accentColor = Color(0xFFA855F7),
        previewGlow = Color(0xFF7E22CE)
    ),
    // 9. Premium Image Theme: Zen River Garden ($0.50)
    ThemePalette(
        id = "theme_zen",
        name = "Zen River Garden 🍃",
        price = "$0.50",
        backgroundImageRes = R.drawable.img_zen_garden_1797507598701,
        background = Color(0xFF0D1814),
        surface = Color(0xCC182B24),
        tileOff = Color(0x881F3C32),
        tileOn = Color(0xFF34D399),
        textColor = Color(0xFFECFDF5),
        accentColor = Color(0xFF10B981),
        previewGlow = Color(0xFF059669)
    ),
    // 10. Premium Custom Theme Studio ($1.00)
    ThemePalette(
        id = "theme_custom",
        name = "Custom Theme Studio 🎨",
        price = "$1.00",
        isCustom = true,
        background = Color(0xFF18181B),
        surface = Color(0xFF27272A),
        tileOff = Color(0xFF3F3F46),
        tileOn = Color(0xFFFBBF24),
        textColor = Color(0xFFFAFAFA),
        accentColor = Color(0xFFF59E0B),
        previewGlow = Color(0x66F59E0B)
    )
)
