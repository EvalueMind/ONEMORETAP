package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.model.ThemePalette

@Composable
fun InfoDialog(
    theme: ThemePalette,
    onClose: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = theme.surface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "How To Play", color = theme.textColor)
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = theme.textColor)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "🎯 Objective",
                    style = MaterialTheme.typography.titleMedium,
                    color = theme.accentColor
                )
                Text(
                    text = "Make every tile glow ('ON') using as few taps as possible (Par).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.textColor
                )

                Text(
                    text = "🔄 The Twist",
                    style = MaterialTheme.typography.titleMedium,
                    color = theme.accentColor
                )
                Text(
                    text = "Tapping a tile toggles its state AND the states of its orthogonally adjacent neighbors (up, down, left, right).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.textColor
                )

                Text(
                    text = "🎮 Game Modes",
                    style = MaterialTheme.typography.titleMedium,
                    color = theme.accentColor
                )
                Text(
                    text = "• Quick Play: Infinite relaxing random puzzles.\n• Daily 5: 5 daily date-seeded puzzles with emoji sharing.\n• Perfect Run: Scaling grid size from 3×3 up to 6×6 as your streak grows!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.textColor
                )

                Text(
                    text = "✨ Take Your Time",
                    style = MaterialTheme.typography.titleMedium,
                    color = theme.accentColor
                )
                Text(
                    text = "Every level features unlimited taps. There's no rush or pressure—feel free to experiment, find your flow, and enjoy beating your own personal best at your own pace.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.textColor
                )

                Spacer(modifier = Modifier.height(4.dp))
                Divider(color = theme.tileOff)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "© 2026 EvalueMind. All rights reserved. Protected against unauthorized copying or distribution.",
                    style = MaterialTheme.typography.labelSmall,
                    color = theme.textColor.copy(alpha = 0.7f)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) {
                Text("Got It", color = theme.accentColor)
            }
        }
    )
}
