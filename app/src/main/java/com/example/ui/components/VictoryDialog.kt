package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.model.ThemePalette

@Composable
fun VictoryDialog(
    taps: Int,
    par: Int,
    theme: ThemePalette,
    onNextPuzzle: () -> Unit,
    onShare: () -> Unit
) {
    val isPerfect = taps <= par

    AlertDialog(
        onDismissRequest = {},
        containerColor = theme.surface,
        title = {
            Text(
                text = if (isPerfect) "🌟 Perfect! 🌟" else "Puzzle Solved!",
                color = theme.accentColor,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "You solved the puzzle in $taps taps (Par: $par).",
                    color = theme.textColor,
                    style = MaterialTheme.typography.bodyLarge
                )
                if (isPerfect) {
                    Text(
                        text = "Outstanding efficiency! No extra moves wasted.",
                        color = theme.accentColor,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = onShare,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = theme.textColor)
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share")
                }
                Button(
                    onClick = onNextPuzzle,
                    colors = ButtonDefaults.buttonColors(containerColor = theme.accentColor)
                ) {
                    Text("Next Puzzle")
                }
            }
        }
    )
}
