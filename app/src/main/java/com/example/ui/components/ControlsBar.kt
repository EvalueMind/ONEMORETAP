package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.model.ThemePalette

@Composable
fun ControlsBar(
    theme: ThemePalette,
    isVertical: Boolean = false,
    onUndo: () -> Unit,
    onReset: () -> Unit,
    onHint: () -> Unit
) {
    var showHintDialog by remember { mutableStateOf(false) }

    val controlButtons: @Composable () -> Unit = {
        OutlinedButton(
            onClick = onUndo,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = theme.textColor)
        ) {
            Icon(Icons.Default.Undo, contentDescription = "Undo", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Undo")
        }

        OutlinedButton(
            onClick = onReset,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = theme.textColor)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = "Reset", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Reset")
        }

        Button(
            onClick = { showHintDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = theme.accentColor)
        ) {
            Icon(Icons.Default.Lightbulb, contentDescription = "Hint", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Hint")
        }
    }

    if (isVertical) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            controlButtons()
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            controlButtons()
        }
    }

    if (showHintDialog) {
        AlertDialog(
            onDismissRequest = { showHintDialog = false },
            containerColor = theme.surface,
            title = { Text("Watch Ad for Hint", color = theme.textColor) },
            text = { Text("Watch a brief simulated ad to highlight the next best move?", color = theme.textColor) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showHintDialog = false
                        onHint()
                    }
                ) {
                    Text("Watch Ad", color = theme.accentColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { showHintDialog = false }) {
                    Text("Cancel", color = theme.textColor)
                }
            }
        )
    }
}
