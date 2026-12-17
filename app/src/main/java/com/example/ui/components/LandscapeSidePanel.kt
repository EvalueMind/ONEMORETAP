package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameMode
import com.example.model.ThemePalette

@Composable
fun LandscapeSidePanel(
    currentMode: GameMode,
    theme: ThemePalette,
    taps: Int,
    par: Int,
    streak: Int,
    bestStreak: Int,
    onModeSelected: (GameMode) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCollection: () -> Unit,
    onOpenInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxHeight()
            .verticalScroll(scrollState)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Title
        Text(
            text = "ONE MORE TAP",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = theme.textColor,
            letterSpacing = 1.sp
        )

        // Game Modes Header
        Text(
            text = "GAME MODES",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = theme.accentColor,
            modifier = Modifier.align(Alignment.Start).padding(start = 4.dp)
        )

        // Interactive Game Mode Buttons from Top to Bottom
        LandscapeModeButton(
            title = "Quick Play",
            subtitle = "Infinite relaxing puzzles",
            icon = Icons.Default.FlashOn,
            isSelected = currentMode == GameMode.QUICK_PLAY,
            theme = theme,
            onClick = { onModeSelected(GameMode.QUICK_PLAY) }
        )

        LandscapeModeButton(
            title = "Daily 5",
            subtitle = "5 daily deterministic boards",
            icon = Icons.Default.CalendarToday,
            isSelected = currentMode == GameMode.DAILY_5,
            theme = theme,
            onClick = { onModeSelected(GameMode.DAILY_5) }
        )

        LandscapeModeButton(
            title = "Perfect Run",
            subtitle = "Scaling 3x3 to 6x6 grid",
            icon = Icons.Default.Whatshot,
            isSelected = currentMode == GameMode.PERFECT_RUN,
            theme = theme,
            onClick = { onModeSelected(GameMode.PERFECT_RUN) }
        )

        // Stats Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = theme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Text(
                        text = "Taps: $taps",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = theme.textColor
                    )
                    Text(
                        text = "Par: $par",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = theme.accentColor
                    )
                }

                if (currentMode == GameMode.PERFECT_RUN) {
                    Text(
                        text = "Streak: $streak (Best: $bestStreak)",
                        style = MaterialTheme.typography.labelSmall,
                        color = theme.accentColor
                    )
                }
            }
        }

        // Quick Action Buttons stacked vertically
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton(
                onClick = onOpenCollection,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(theme.surface)
            ) {
                Icon(
                    Icons.Default.GridView,
                    contentDescription = "Collection",
                    tint = theme.textColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = onOpenInfo,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(theme.surface)
            ) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = "How To Play",
                    tint = theme.textColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(theme.surface)
            ) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = theme.textColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun LandscapeModeButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isSelected: Boolean,
    theme: ThemePalette,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) theme.tileOn else theme.surface,
        animationSpec = tween(180),
        label = "modeBg"
    )

    val textColor = if (isSelected) theme.background else theme.textColor
    val iconColor = if (isSelected) theme.background else theme.accentColor
    val borderColor = if (isSelected) theme.accentColor else theme.tileOff

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
        color = bgColor,
        tonalElevation = if (isSelected) 4.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(22.dp)
            )
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = textColor
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor.copy(alpha = 0.75f)
                )
            }
        }
    }
}
