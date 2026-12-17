package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.ThemePalette
import java.io.File

@Composable
fun CustomThemeStudioDialog(
    theme: ThemePalette,
    initialBgPath: String?,
    initialTileOnPath: String?,
    initialTileOffPath: String?,
    onSaveImage: (Uri, String) -> String?,
    onApplyCustomTheme: (bgPath: String?, tileOnPath: String?, tileOffPath: String?) -> Unit,
    onClose: () -> Unit
) {
    var bgPath by remember { mutableStateOf(initialBgPath) }
    var tileOnPath by remember { mutableStateOf(initialTileOnPath) }
    var tileOffPath by remember { mutableStateOf(initialTileOffPath) }

    val pickBgLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                val saved = onSaveImage(uri, "bg")
                if (saved != null) bgPath = saved
            }
        }
    )

    val pickTileOnLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                val saved = onSaveImage(uri, "tile_on")
                if (saved != null) tileOnPath = saved
            }
        }
    )

    val pickTileOffLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                val saved = onSaveImage(uri, "tile_off")
                if (saved != null) tileOffPath = saved
            }
        }
    )

    AlertDialog(
        onDismissRequest = onClose,
        containerColor = theme.surface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Palette, contentDescription = null, tint = theme.accentColor)
                    Text("Custom Theme Studio", color = theme.textColor, style = MaterialTheme.typography.titleLarge)
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = theme.textColor)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Personalize your game with your own photos! Pick custom images for your background, lit tiles, and unlit tiles.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.textColor.copy(alpha = 0.85f)
                )

                // Live 2x2 Mini Preview
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = theme.background)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Live Theme Preview",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = theme.accentColor
                        )

                        Box(
                            modifier = Modifier
                                .size(130.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(theme.surface)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!bgPath.isNullOrEmpty()) {
                                AsyncImage(
                                    model = File(bgPath!!),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f)))
                            }

                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    PreviewTileItem(isLit = false, path = tileOffPath, theme = theme)
                                    PreviewTileItem(isLit = true, path = tileOnPath, theme = theme)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    PreviewTileItem(isLit = true, path = tileOnPath, theme = theme)
                                    PreviewTileItem(isLit = false, path = tileOffPath, theme = theme)
                                }
                            }
                        }
                    }
                }

                // 1. Background image selector
                ImagePickerSlot(
                    label = "1. Game & Board Background",
                    description = "Sets the immersive wallpaper",
                    imagePath = bgPath,
                    theme = theme,
                    onPick = {
                        pickBgLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onRemove = { bgPath = null }
                )

                // 2. Lit tile (ON) selector
                ImagePickerSlot(
                    label = "2. Tiles That Need To Be Lit (ON)",
                    description = "Photo shown on glowing solved tiles",
                    imagePath = tileOnPath,
                    theme = theme,
                    onPick = {
                        pickTileOnLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onRemove = { tileOnPath = null }
                )

                // 3. Unlit tile (OFF) selector
                ImagePickerSlot(
                    label = "3. Tiles That Need Not Be Lit (OFF)",
                    description = "Photo shown on unlit dark tiles",
                    imagePath = tileOffPath,
                    theme = theme,
                    onPick = {
                        pickTileOffLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onRemove = { tileOffPath = null }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onApplyCustomTheme(bgPath, tileOnPath, tileOffPath)
                    onClose()
                },
                colors = ButtonDefaults.buttonColors(containerColor = theme.accentColor)
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Apply Custom Theme")
            }
        },
        dismissButton = {
            TextButton(onClick = onClose) {
                Text("Cancel", color = theme.textColor)
            }
        }
    )
}

@Composable
private fun PreviewTileItem(
    isLit: Boolean,
    path: String?,
    theme: ThemePalette
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (isLit) theme.tileOn else theme.tileOff)
            .border(
                width = 1.dp,
                color = if (isLit) theme.accentColor else Color.Black.copy(alpha = 0.3f),
                shape = RoundedCornerShape(6.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!path.isNullOrEmpty()) {
            AsyncImage(
                model = File(path),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (!isLit) {
                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)))
            }
        } else {
            Text(
                text = if (isLit) "ON" else "OFF",
                style = MaterialTheme.typography.labelSmall,
                color = if (isLit) Color.White else Color.Black.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
private fun ImagePickerSlot(
    label: String,
    description: String,
    imagePath: String?,
    theme: ThemePalette,
    onPick: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = theme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = theme.textColor
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.labelSmall,
                    color = theme.textColor.copy(alpha = 0.7f)
                )
            }

            if (!imagePath.isNullOrEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AsyncImage(
                        model = File(imagePath),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, theme.accentColor, RoundedCornerShape(8.dp))
                    )
                    IconButton(onClick = onRemove) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                    }
                }
            } else {
                OutlinedButton(
                    onClick = onPick,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = theme.accentColor)
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Select Photo")
                }
            }
        }
    }
}
