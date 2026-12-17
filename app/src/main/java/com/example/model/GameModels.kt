package com.example.model

import androidx.compose.ui.graphics.Color

enum class GameMode {
    QUICK_PLAY,
    DAILY_5,
    PERFECT_RUN
}

data class ThemePalette(
    val id: String = "",
    val name: String,
    val background: Color,
    val surface: Color,
    val tileOff: Color,
    val tileOn: Color,
    val textColor: Color,
    val accentColor: Color,
    val previewGlow: Color,
    val hasShimmer: Boolean = false,
    val price: String? = null, // e.g. "$0.50", "$1.00", or null if free
    val backgroundImageRes: Int? = null,
    val isCustom: Boolean = false,
    val customBackgroundPath: String? = null,
    val customTileOnPath: String? = null,
    val customTileOffPath: String? = null
)

data class GameState(
    val board: List<Boolean> = List(16) { false },
    val gridSize: Int = 4, // 3x3 up to 6x6
    val taps: Int = 0,
    val par: Int = 3,
    val isWon: Boolean = false,
    val isGameOver: Boolean = false,
    val hintIndex: Int? = null,
    val previewIndices: Set<Int> = emptySet(),
    val undoHistory: List<List<Boolean>> = emptyList()
)

data class Daily5Progress(
    val currentDayIndex: Int = 1, // 1 to 5
    val completedCount: Int = 0,
    val totalParSum: Int = 0,
    val totalTapsSum: Int = 0,
    val isCompletedToday: Boolean = false
)

data class PerfectRunState(
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val isActive: Boolean = false
)
