package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundPlayer
import com.example.data.GamePreferencesRepository
import com.example.model.GameMode
import com.example.model.GameState
import com.example.model.Daily5Progress
import com.example.model.PerfectRunState
import com.example.model.ThemePalette
import com.example.ui.theme.GameThemes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val prefsRepo = GamePreferencesRepository(application)
    private val soundPlayer = SoundPlayer { soundEnabled.value }

    private val _currentMode = MutableStateFlow(GameMode.QUICK_PLAY)
    val currentMode: StateFlow<GameMode> = _currentMode.asStateFlow()

    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private val _themeIndex = MutableStateFlow(0)
    val themeIndex: StateFlow<Int> = _themeIndex.asStateFlow()

    private val _soundEnabled = MutableStateFlow(true)
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    private val _hapticsEnabled = MutableStateFlow(true)
    val hapticsEnabled: StateFlow<Boolean> = _hapticsEnabled.asStateFlow()

    private val _colorblindMode = MutableStateFlow(false)
    val colorblindMode: StateFlow<Boolean> = _colorblindMode.asStateFlow()

    private val _daily5Progress = MutableStateFlow(Daily5Progress())
    val daily5Progress: StateFlow<Daily5Progress> = _daily5Progress.asStateFlow()

    private val _perfectRunState = MutableStateFlow(PerfectRunState())
    val perfectRunState: StateFlow<PerfectRunState> = _perfectRunState.asStateFlow()

    private val _collectionUnlocked = MutableStateFlow<Set<Int>>(emptySet())
    val collectionUnlocked: StateFlow<Set<Int>> = _collectionUnlocked.asStateFlow()

    private val _unlockedThemes = MutableStateFlow<Set<String>>(emptySet())
    val unlockedThemes: StateFlow<Set<String>> = _unlockedThemes.asStateFlow()

    private val _customBgPath = MutableStateFlow<String?>(null)
    val customBgPath: StateFlow<String?> = _customBgPath.asStateFlow()

    private val _customTileOnPath = MutableStateFlow<String?>(null)
    val customTileOnPath: StateFlow<String?> = _customTileOnPath.asStateFlow()

    private val _customTileOffPath = MutableStateFlow<String?>(null)
    val customTileOffPath: StateFlow<String?> = _customTileOffPath.asStateFlow()

    init {
        viewModelScope.launch {
            launch { prefsRepo.themeIndex.collectLatest { _themeIndex.value = it } }
            launch { prefsRepo.soundEnabled.collectLatest { _soundEnabled.value = it } }
            launch { prefsRepo.hapticsEnabled.collectLatest { _hapticsEnabled.value = it } }
            launch { prefsRepo.colorblindMode.collectLatest { _colorblindMode.value = it } }
            launch { prefsRepo.bestStreak.collectLatest { streak ->
                _perfectRunState.value = _perfectRunState.value.copy(bestStreak = streak)
            } }
            launch { prefsRepo.currentStreak.collectLatest { streak ->
                _perfectRunState.value = _perfectRunState.value.copy(streak = streak)
            } }
            launch { prefsRepo.dailyDayIndex.collectLatest { day ->
                _daily5Progress.value = _daily5Progress.value.copy(currentDayIndex = day)
            } }
            launch { prefsRepo.dailyCompletedCount.collectLatest { count ->
                _daily5Progress.value = _daily5Progress.value.copy(completedCount = count, isCompletedToday = count >= 5)
            } }
            launch { prefsRepo.collectionUnlocked.collectLatest { _collectionUnlocked.value = it } }
            launch { prefsRepo.unlockedThemes.collectLatest { _unlockedThemes.value = it } }
            launch { prefsRepo.customBgPath.collectLatest { _customBgPath.value = it } }
            launch { prefsRepo.customTileOnPath.collectLatest { _customTileOnPath.value = it } }
            launch { prefsRepo.customTileOffPath.collectLatest { _customTileOffPath.value = it } }
        }
        startNewGame(GameMode.QUICK_PLAY)
    }

    fun getActiveTheme(): ThemePalette {
        val index = _themeIndex.value
        val base = GameThemes.getOrElse(index) { GameThemes[0] }
        return if (base.isCustom) {
            base.copy(
                customBackgroundPath = _customBgPath.value,
                customTileOnPath = _customTileOnPath.value,
                customTileOffPath = _customTileOffPath.value
            )
        } else {
            base
        }
    }

    fun setMode(mode: GameMode) {
        _currentMode.value = mode
        startNewGame(mode)
    }

    fun startNewGame(mode: GameMode) {
        when (mode) {
            GameMode.QUICK_PLAY -> generatePuzzle(gridSize = 4, par = 4)
            GameMode.DAILY_5 -> loadDaily5Puzzle(_daily5Progress.value.currentDayIndex)
            GameMode.PERFECT_RUN -> {
                _perfectRunState.value = _perfectRunState.value.copy(isActive = true, streak = 0)
                val gs = getPerfectRunGridSize(0)
                generatePuzzle(gridSize = gs, par = 3)
            }
        }
    }

    private fun getPerfectRunGridSize(streak: Int): Int {
        return when {
            streak <= 1 -> 3
            streak <= 3 -> 4
            streak <= 5 -> 5
            else -> 6
        }
    }

    private fun generatePuzzle(gridSize: Int = 4, par: Int = 4) {
        val totalTiles = gridSize * gridSize
        val board = MutableList(totalTiles) { true }
        val random = Random()
        val tappedSet = mutableSetOf<Int>()

        repeat(par) {
            var idx = random.nextInt(totalTiles)
            while (tappedSet.contains(idx)) {
                idx = random.nextInt(totalTiles)
            }
            tappedSet.add(idx)
            toggleTileWithoutHistory(board, idx, gridSize)
        }

        if (board.all { it } || board.all { !it }) {
            generatePuzzle(gridSize, par)
            return
        }

        _gameState.value = GameState(
            board = board,
            gridSize = gridSize,
            taps = 0,
            par = par,
            isWon = false,
            isGameOver = false,
            undoHistory = emptyList()
        )
    }

    private fun loadDaily5Puzzle(puzzleIndex: Int) {
        val gridSize = 4
        val totalTiles = gridSize * gridSize
        val dateStr = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        val seed = dateStr.toLong() + puzzleIndex * 131L
        val random = Random(seed)

        val board = MutableList(totalTiles) { true }
        val par = 4 + (puzzleIndex % 3)

        repeat(par) {
            val idx = random.nextInt(totalTiles)
            toggleTileWithoutHistory(board, idx, gridSize)
        }

        _gameState.value = GameState(
            board = board,
            gridSize = gridSize,
            taps = 0,
            par = par,
            isWon = false,
            isGameOver = false,
            undoHistory = emptyList()
        )
    }

    private fun toggleTileWithoutHistory(board: MutableList<Boolean>, index: Int, gridSize: Int) {
        val row = index / gridSize
        val col = index % gridSize
        if (index in board.indices) board[index] = !board[index]
        if (row > 0) {
            val neighbor = index - gridSize
            if (neighbor in board.indices) board[neighbor] = !board[neighbor]
        }
        if (row < gridSize - 1) {
            val neighbor = index + gridSize
            if (neighbor in board.indices) board[neighbor] = !board[neighbor]
        }
        if (col > 0) {
            val neighbor = index - 1
            if (neighbor in board.indices) board[neighbor] = !board[neighbor]
        }
        if (col < gridSize - 1) {
            val neighbor = index + 1
            if (neighbor in board.indices) board[neighbor] = !board[neighbor]
        }
    }

    fun tapTile(index: Int) {
        val state = _gameState.value
        if (state.isWon || state.isGameOver) return

        soundPlayer.playTapSound(index)

        val newHistory = state.undoHistory + listOf(state.board.toList())
        val newBoard = state.board.toMutableList()
        toggleTileWithoutHistory(newBoard, index, state.gridSize)

        val newTaps = state.taps + 1
        val isWon = newBoard.all { it }
        val isGameOver = false

        if (isWon) {
            soundPlayer.playWinChord()
            handleWinState()
        }

        _gameState.value = state.copy(
            board = newBoard,
            taps = newTaps,
            isWon = isWon,
            isGameOver = isGameOver,
            undoHistory = newHistory,
            hintIndex = null
        )
    }

    private fun handleWinState() {
        val mode = _currentMode.value
        if (mode == GameMode.DAILY_5) {
            val progress = _daily5Progress.value
            val nextIndex = progress.currentDayIndex + 1
            val newCompletedCount = progress.completedCount + 1
            val completedToday = newCompletedCount >= 5
            val updated = progress.copy(
                completedCount = newCompletedCount,
                currentDayIndex = if (nextIndex <= 5) nextIndex else 5,
                isCompletedToday = completedToday
            )
            _daily5Progress.value = updated
            viewModelScope.launch {
                prefsRepo.setDailyProgress(updated.currentDayIndex, updated.completedCount, updated.isCompletedToday)
                if (newCompletedCount >= 5) {
                    val dayPieceId = (SimpleDateFormat("d", Locale.US).format(Date()).toInt() % 7)
                    prefsRepo.unlockCollectionPiece(dayPieceId)
                }
            }
        } else if (mode == GameMode.PERFECT_RUN) {
            val runState = _perfectRunState.value
            val newStreak = runState.streak + 1
            val newBest = maxOf(newStreak, runState.bestStreak)
            _perfectRunState.value = runState.copy(streak = newStreak, bestStreak = newBest)
            viewModelScope.launch {
                prefsRepo.setBestStreak(newBest)
                prefsRepo.setCurrentStreak(newStreak)
            }
        }
    }

    fun undo() {
        val state = _gameState.value
        if (state.undoHistory.isEmpty() || state.isWon || state.isGameOver) return
        val previousBoard = state.undoHistory.last()
        val newHistory = state.undoHistory.dropLast(1)
        _gameState.value = state.copy(
            board = previousBoard,
            taps = maxOf(0, state.taps - 1),
            undoHistory = newHistory,
            hintIndex = null
        )
    }

    fun resetPuzzle() {
        val state = _gameState.value
        if (state.undoHistory.isEmpty()) return
        val initialBoard = state.undoHistory.first()
        _gameState.value = state.copy(
            board = initialBoard,
            taps = 0,
            isWon = false,
            isGameOver = false,
            undoHistory = emptyList(),
            hintIndex = null
        )
    }

    fun provideHint() {
        val state = _gameState.value
        if (state.isWon || state.isGameOver) return
        val offIndices = state.board.indices.filter { !state.board[it] }
        if (offIndices.isNotEmpty()) {
            val hint = offIndices.random()
            _gameState.value = state.copy(hintIndex = hint)
        }
    }

    fun setTouchPreview(index: Int?, isPressed: Boolean) {
        val state = _gameState.value
        if (index == null || !isPressed) {
            _gameState.value = state.copy(previewIndices = emptySet())
            return
        }
        val gridSize = state.gridSize
        val row = index / gridSize
        val col = index % gridSize
        val preview = mutableSetOf(index)
        if (row > 0) preview.add(index - gridSize)
        if (row < gridSize - 1) preview.add(index + gridSize)
        if (col > 0) preview.add(index - 1)
        if (col < gridSize - 1) preview.add(index + 1)
        _gameState.value = state.copy(previewIndices = preview)
    }

    fun nextDailyPuzzle() {
        val progress = _daily5Progress.value
        val state = _gameState.value
        if (progress.currentDayIndex < 5) {
            loadDaily5Puzzle(progress.currentDayIndex)
        } else if (state.isWon && _currentMode.value == GameMode.PERFECT_RUN) {
            val newStreak = _perfectRunState.value.streak
            val newGridSize = getPerfectRunGridSize(newStreak)
            val par = minOf(6, 3 + newStreak / 2)
            generatePuzzle(newGridSize, par)
        }
    }

    fun setTheme(index: Int) {
        viewModelScope.launch { prefsRepo.setThemeIndex(index) }
    }

    fun purchaseTheme(themeId: String, targetThemeIndex: Int) {
        viewModelScope.launch {
            prefsRepo.unlockTheme(themeId)
            prefsRepo.setThemeIndex(targetThemeIndex)
        }
    }

    fun saveCustomImage(uri: Uri, type: String): String? {
        val context = getApplication<Application>()
        return try {
            val fileName = "custom_${type}_${System.currentTimeMillis()}.jpg"
            val destFile = File(context.filesDir, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            destFile.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    fun updateCustomTheme(bgPath: String?, tileOnPath: String?, tileOffPath: String?) {
        viewModelScope.launch {
            prefsRepo.setCustomThemePaths(bgPath, tileOnPath, tileOffPath)
        }
    }

    fun setSound(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setSoundEnabled(enabled) }
    }

    fun setHaptics(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setHapticsEnabled(enabled) }
    }

    fun setColorblind(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setColorblindMode(enabled) }
    }

    fun unlockCollectionPieceSimulated(pieceId: Int) {
        viewModelScope.launch {
            prefsRepo.unlockCollectionPiece(pieceId)
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundPlayer.release()
    }
}
