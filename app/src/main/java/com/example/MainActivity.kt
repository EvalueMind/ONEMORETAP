package com.example

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.GameMode
import com.example.model.ThemePalette
import com.example.ui.components.*
import com.example.ui.theme.GameThemes
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val configuration = LocalConfiguration.current
            val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

            val themeIndex by viewModel.themeIndex.collectAsState()
            val unlockedThemes by viewModel.unlockedThemes.collectAsState()
            val customBgPath by viewModel.customBgPath.collectAsState()
            val customTileOnPath by viewModel.customTileOnPath.collectAsState()
            val customTileOffPath by viewModel.customTileOffPath.collectAsState()

            val baseTheme = GameThemes.getOrElse(themeIndex) { GameThemes[0] }
            val theme = remember(baseTheme, customBgPath, customTileOnPath, customTileOffPath) {
                if (baseTheme.isCustom) {
                    baseTheme.copy(
                        customBackgroundPath = customBgPath,
                        customTileOnPath = customTileOnPath,
                        customTileOffPath = customTileOffPath
                    )
                } else {
                    baseTheme
                }
            }

            MyApplicationTheme {
                var showCollectionModal by remember { mutableStateOf(false) }
                var showInfoDialog by remember { mutableStateOf(false) }
                var showCustomStudio by remember { mutableStateOf(false) }
                var themeToBuy by remember { mutableStateOf<Pair<ThemePalette, Int>?>(null) }

                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()

                val currentMode by viewModel.currentMode.collectAsState()
                val gameState by viewModel.gameState.collectAsState()
                val soundEnabled by viewModel.soundEnabled.collectAsState()
                val hapticsEnabled by viewModel.hapticsEnabled.collectAsState()
                val colorblindMode by viewModel.colorblindMode.collectAsState()
                val collectionUnlocked by viewModel.collectionUnlocked.collectAsState()
                val perfectRunState by viewModel.perfectRunState.collectAsState()

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        SettingsDrawer(
                            currentThemeIndex = themeIndex,
                            soundEnabled = soundEnabled,
                            hapticsEnabled = hapticsEnabled,
                            colorblindMode = colorblindMode,
                            unlockedThemeIds = unlockedThemes,
                            onThemeSelected = { index ->
                                val selectedTheme = GameThemes.getOrElse(index) { GameThemes[0] }
                                viewModel.setTheme(index)
                                if (selectedTheme.isCustom) {
                                    showCustomStudio = true
                                }
                            },
                            onBuyThemeClicked = { palette, index ->
                                themeToBuy = Pair(palette, index)
                            },
                            onOpenCustomStudio = {
                                showCustomStudio = true
                            },
                            onSoundChanged = { viewModel.setSound(it) },
                            onHapticsChanged = { viewModel.setHaptics(it) },
                            onColorblindChanged = { viewModel.setColorblind(it) },
                            onClose = {
                                scope.launch { drawerState.close() }
                            }
                        )
                    }
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Full Screen Background Image for themes with background artwork or custom photos
                        if (theme.isCustom && !theme.customBackgroundPath.isNullOrEmpty()) {
                            val bgFile = remember(theme.customBackgroundPath) { File(theme.customBackgroundPath) }
                            AsyncImage(
                                model = bgFile,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)))
                        } else if (theme.backgroundImageRes != null) {
                            Image(
                                painter = painterResource(id = theme.backgroundImageRes),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)))
                        }

                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            containerColor = if (theme.backgroundImageRes != null || (theme.isCustom && !theme.customBackgroundPath.isNullOrEmpty())) Color.Transparent else theme.background
                        ) { innerPadding ->
                            if (isLandscape) {
                                // Landscape layout: info & stats on sides, large tiles in middle
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Left side panel: Interactive mode buttons top to bottom & stats
                                    LandscapeSidePanel(
                                        currentMode = currentMode,
                                        theme = theme,
                                        taps = gameState.taps,
                                        par = gameState.par,
                                        streak = perfectRunState.streak,
                                        bestStreak = perfectRunState.bestStreak,
                                        onModeSelected = { viewModel.setMode(it) },
                                        onOpenSettings = { scope.launch { drawerState.open() } },
                                        onOpenCollection = { showCollectionModal = true },
                                        onOpenInfo = { showInfoDialog = true },
                                        modifier = Modifier.weight(1f)
                                    )

                                    // Center: Large Puzzle Board filling height
                                    Box(
                                        modifier = Modifier
                                            .weight(1.5f)
                                            .fillMaxHeight(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        PuzzleBoard(
                                            board = gameState.board,
                                            gridSize = gameState.gridSize,
                                            previewIndices = gameState.previewIndices,
                                            hintIndex = gameState.hintIndex,
                                            colorblindMode = colorblindMode,
                                            theme = theme,
                                            onTileClicked = { viewModel.tapTile(it) },
                                            onTileTouch = { idx, press -> viewModel.setTouchPreview(idx, press) }
                                        )
                                    }

                                    // Right side panel: Controls (Undo, Reset, Hint)
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        ControlsBar(
                                            theme = theme,
                                            isVertical = true,
                                            onUndo = { viewModel.undo() },
                                            onReset = { viewModel.resetPuzzle() },
                                            onHint = { viewModel.provideHint() }
                                        )
                                    }
                                }
                            } else {
                                // Portrait layout
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    TopBar(
                                        currentMode = currentMode,
                                        theme = theme,
                                        taps = gameState.taps,
                                        par = gameState.par,
                                        onModeSelected = { viewModel.setMode(it) },
                                        onOpenSettings = {
                                            scope.launch { drawerState.open() }
                                        },
                                        onOpenCollection = {
                                            showCollectionModal = true
                                        },
                                        onOpenInfo = {
                                            showInfoDialog = true
                                        }
                                    )

                                    if (currentMode == GameMode.PERFECT_RUN) {
                                        Text(
                                            text = "Streak: ${perfectRunState.streak} (Best: ${perfectRunState.bestStreak})",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = theme.accentColor
                                        )
                                    }

                                    PuzzleBoard(
                                        board = gameState.board,
                                        gridSize = gameState.gridSize,
                                        previewIndices = gameState.previewIndices,
                                        hintIndex = gameState.hintIndex,
                                        colorblindMode = colorblindMode,
                                        theme = theme,
                                        onTileClicked = { index ->
                                            viewModel.tapTile(index)
                                        },
                                        onTileTouch = { index, isPressed ->
                                            viewModel.setTouchPreview(index, isPressed)
                                        }
                                    )

                                    ControlsBar(
                                        theme = theme,
                                        isVertical = false,
                                        onUndo = { viewModel.undo() },
                                        onReset = { viewModel.resetPuzzle() },
                                        onHint = { viewModel.provideHint() }
                                    )
                                }
                            }

                            // Victory Dialog
                            if (gameState.isWon) {
                                VictoryDialog(
                                    taps = gameState.taps,
                                    par = gameState.par,
                                    theme = theme,
                                    onNextPuzzle = {
                                        if (currentMode == GameMode.DAILY_5) {
                                            viewModel.nextDailyPuzzle()
                                        } else {
                                            viewModel.startNewGame(currentMode)
                                        }
                                    },
                                    onShare = {
                                        val sendIntent = Intent().apply {
                                            action = Intent.ACTION_SEND
                                            putExtra(Intent.EXTRA_TEXT, "✨ I solved 'ONE MORE TAP' in ${gameState.taps} taps (Par ${gameState.par})! Can you beat my score?")
                                            type = "text/plain"
                                        }
                                        val shareIntent = Intent.createChooser(sendIntent, null)
                                        context.startActivity(shareIntent)
                                    }
                                )
                            }

                            // Collection Modal
                            if (showCollectionModal) {
                                CollectionModal(
                                    unlockedPieces = collectionUnlocked,
                                    theme = theme,
                                    onCatchUpClicked = { pieceId ->
                                        viewModel.unlockCollectionPieceSimulated(pieceId)
                                    },
                                    onClose = { showCollectionModal = false }
                                )
                            }

                            // Info Dialog
                            if (showInfoDialog) {
                                InfoDialog(
                                    theme = theme,
                                    onClose = { showInfoDialog = false }
                                )
                            }

                            // In-App Purchase Dialog
                            themeToBuy?.let { (palette, index) ->
                                PurchaseDialog(
                                    themeToBuy = palette,
                                    currentTheme = theme,
                                    onConfirmPurchase = {
                                        viewModel.purchaseTheme(palette.id, index)
                                        if (palette.isCustom) {
                                            showCustomStudio = true
                                        }
                                    },
                                    onDismiss = {
                                        themeToBuy = null
                                    }
                                )
                            }

                            // Custom Theme Studio Dialog
                            if (showCustomStudio) {
                                CustomThemeStudioDialog(
                                    theme = theme,
                                    initialBgPath = customBgPath,
                                    initialTileOnPath = customTileOnPath,
                                    initialTileOffPath = customTileOffPath,
                                    onSaveImage = { uri, type ->
                                        viewModel.saveCustomImage(uri, type)
                                    },
                                    onApplyCustomTheme = { bg, on, off ->
                                        viewModel.updateCustomTheme(bg, on, off)
                                        viewModel.setTheme(10) // 10 is Custom Theme Studio index
                                    },
                                    onClose = { showCustomStudio = false }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
