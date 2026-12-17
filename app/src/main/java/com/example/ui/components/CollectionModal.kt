package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.model.ThemePalette

@Composable
fun CollectionModal(
    unlockedPieces: Set<Int>,
    theme: ThemePalette,
    onCatchUpClicked: (Int) -> Unit,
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
                Text(text = "7-Day Geometric Collection", color = theme.textColor)
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = theme.textColor)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Complete Daily 5 puzzles to reveal your weekly geometric masterpiece piece-by-piece.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.textColor
                )

                // Canvas showing the 7-piece artwork
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .background(theme.background, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val width = size.width
                        val height = size.height
                        val cx = width / 2f
                        val cy = height / 2f

                        // Draw 7 geometric petals/pieces
                        for (i in 0 until 7) {
                            val angle = i * (360f / 7f)
                            val isUnlocked = unlockedPieces.contains(i)
                            val pieceColor = if (isUnlocked) theme.tileOn else theme.tileOff.copy(alpha = 0.4f)
                            val strokeColor = if (isUnlocked) theme.accentColor else theme.textColor.copy(alpha = 0.2f)

                            drawCircle(
                                color = pieceColor,
                                radius = width * 0.18f,
                                center = Offset(
                                    cx + width * 0.28f * kotlin.math.cos(Math.toRadians(angle.toDouble())).toFloat(),
                                    cy + width * 0.28f * kotlin.math.sin(Math.toRadians(angle.toDouble())).toFloat()
                                )
                            )
                            drawCircle(
                                color = strokeColor,
                                radius = width * 0.18f,
                                center = Offset(
                                    cx + width * 0.28f * kotlin.math.cos(Math.toRadians(angle.toDouble())).toFloat(),
                                    cy + width * 0.28f * kotlin.math.sin(Math.toRadians(angle.toDouble())).toFloat()
                                ),
                                style = Stroke(width = 3f)
                            )
                        }

                        // Center core
                        drawCircle(
                            color = if (unlockedPieces.size >= 7) theme.accentColor else theme.tileOff,
                            radius = width * 0.12f,
                            center = Offset(cx, cy)
                        )
                    }
                }

                Text(
                    text = "Unlocked: ${unlockedPieces.size} / 7 pieces",
                    style = MaterialTheme.typography.titleMedium,
                    color = theme.accentColor
                )

                OutlinedButton(
                    onClick = {
                        // Find first locked piece to simulate catch up
                        for (i in 0 until 7) {
                            if (!unlockedPieces.contains(i)) {
                                onCatchUpClicked(i)
                                break
                            }
                        }
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = theme.accentColor)
                ) {
                    Text("Catch-Up Missed Piece (Simulated)")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) {
                Text("Awesome", color = theme.accentColor)
            }
        }
    )
}
