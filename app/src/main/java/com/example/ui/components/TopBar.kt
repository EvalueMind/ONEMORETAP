package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.example.model.GameMode
import com.example.model.ThemePalette

@Composable
fun TopBar(
    currentMode: GameMode,
    theme: ThemePalette,
    taps: Int,
    par: Int,
    onModeSelected: (GameMode) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCollection: () -> Unit,
    onOpenInfo: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // App title & icons header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onOpenCollection) {
                    Icon(Icons.Default.GridView, contentDescription = "Collection", tint = theme.textColor)
                }
                Text(
                    text = "ONE MORE TAP",
                    style = MaterialTheme.typography.titleLarge,
                    color = theme.textColor
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onOpenInfo) {
                    Icon(Icons.Default.Info, contentDescription = "How To Play", tint = theme.textColor)
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = theme.textColor)
                }
            }
        }

        // Mode switcher tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(theme.surface, RoundedCornerShape(12.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ModeTab(
                title = "Quick Play",
                isSelected = currentMode == GameMode.QUICK_PLAY,
                theme = theme,
                onClick = { onModeSelected(GameMode.QUICK_PLAY) }
            )
            ModeTab(
                title = "Daily 5",
                isSelected = currentMode == GameMode.DAILY_5,
                theme = theme,
                onClick = { onModeSelected(GameMode.DAILY_5) }
            )
            ModeTab(
                title = "Perfect Run",
                isSelected = currentMode == GameMode.PERFECT_RUN,
                theme = theme,
                onClick = { onModeSelected(GameMode.PERFECT_RUN) }
            )
        }

        // Stats bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Taps: $taps",
                style = MaterialTheme.typography.titleMedium,
                color = theme.textColor
            )
            Text(
                text = "Par: $par",
                style = MaterialTheme.typography.titleMedium,
                color = theme.accentColor
            )
        }
    }
}

@Composable
fun ModeTab(
    title: String,
    isSelected: Boolean,
    theme: ThemePalette,
    onClick: () -> Unit
) {
    val bg = if (isSelected) theme.tileOn else Color.Transparent
    val fg = if (isSelected) theme.background else theme.textColor

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = fg
        )
    }
}
