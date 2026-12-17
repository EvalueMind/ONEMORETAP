package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ThemePalette
import com.example.ui.theme.GameThemes

@Composable
fun SettingsDrawer(
    currentThemeIndex: Int,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    colorblindMode: Boolean,
    unlockedThemeIds: Set<String>,
    onThemeSelected: (Int) -> Unit,
    onBuyThemeClicked: (ThemePalette, Int) -> Unit,
    onOpenCustomStudio: () -> Unit,
    onSoundChanged: (Boolean) -> Unit,
    onHapticsChanged: (Boolean) -> Unit,
    onColorblindChanged: (Boolean) -> Unit,
    onClose: () -> Unit
) {
    val currentTheme = GameThemes.getOrElse(currentThemeIndex) { GameThemes[0] }

    Surface(
        modifier = Modifier
            .fillMaxHeight()
            .width(330.dp)
            .statusBarsPadding()
            .navigationBarsPadding(),
        color = currentTheme.background,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Settings & Themes",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = currentTheme.textColor
                )
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close Settings", tint = currentTheme.textColor)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Toggles section
                item {
                    Text(
                        text = "Preferences",
                        style = MaterialTheme.typography.titleMedium,
                        color = currentTheme.accentColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Sound Effects", color = currentTheme.textColor)
                        Switch(
                            checked = soundEnabled,
                            onCheckedChange = onSoundChanged
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Haptic Feedback", color = currentTheme.textColor)
                        Switch(
                            checked = hapticsEnabled,
                            onCheckedChange = onHapticsChanged
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Colorblind High-Contrast", color = currentTheme.textColor)
                        Switch(
                            checked = colorblindMode,
                            onCheckedChange = onColorblindChanged
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Color Themes & Art",
                            style = MaterialTheme.typography.titleMedium,
                            color = currentTheme.accentColor
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = currentTheme.accentColor.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "Premium & Custom",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = currentTheme.accentColor
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                // Themes list with live 2x2 mini-tile preview and in-app purchase tags
                itemsIndexed(GameThemes) { index, theme ->
                    val isSelected = index == currentThemeIndex
                    val isLocked = theme.price != null && !unlockedThemeIds.contains(theme.id)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (isLocked) {
                                    onBuyThemeClicked(theme, index)
                                } else {
                                    onThemeSelected(index)
                                }
                            }
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) theme.accentColor else theme.tileOff,
                                shape = RoundedCornerShape(12.dp)
                            ),
                        colors = CardDefaults.cardColors(containerColor = theme.surface)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = theme.name,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal),
                                            color = theme.textColor
                                        )
                                        if (isLocked) {
                                            Icon(
                                                Icons.Default.Lock,
                                                contentDescription = "Locked",
                                                tint = theme.accentColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }

                                    if (isLocked && theme.price != null) {
                                        Text(
                                            text = "Tap to unlock for ${theme.price}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = theme.accentColor
                                        )
                                    } else if (theme.backgroundImageRes != null) {
                                        Text(
                                            text = "HD Ambient Artwork",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = theme.accentColor
                                        )
                                    } else if (theme.isCustom) {
                                        Text(
                                            text = "Your Own Photos & Artwork",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = theme.accentColor
                                        )
                                    } else if (index == 0) {
                                        Text(
                                            text = "Neutral default for all ages",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = theme.accentColor
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                // Live 2x2 mini-tile preview or artwork thumbnail
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(theme.background)
                                        .padding(3.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (theme.backgroundImageRes != null) {
                                        Image(
                                            painter = painterResource(id = theme.backgroundImageRes),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(6.dp))
                                        )
                                        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.2f)))
                                    }

                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .background(theme.tileOff, RoundedCornerShape(3.dp))
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .background(theme.tileOn, RoundedCornerShape(3.dp))
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .background(theme.tileOn, RoundedCornerShape(3.dp))
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .background(theme.tileOff, RoundedCornerShape(3.dp))
                                            )
                                        }
                                    }
                                }
                            }

                            // If this is custom theme and unlocked, show button to customize images!
                            if (theme.isCustom && !isLocked) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenCustomStudio() },
                                    color = theme.accentColor.copy(alpha = 0.12f)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = null,
                                            tint = theme.accentColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Open Custom Photo Studio",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = theme.accentColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = {
                            // Quick purchase all premium themes bundle ($1.99)
                            val customTheme = GameThemes.firstOrNull { it.isCustom }
                            val cosmicTheme = GameThemes.firstOrNull { it.id == "theme_cosmic" }
                            val zenTheme = GameThemes.firstOrNull { it.id == "theme_zen" }
                            if (customTheme != null) onBuyThemeClicked(customTheme, 10)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = currentTheme.accentColor)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Unlock Custom Studio ($1.00)")
                    }
                    Spacer(modifier = Modifier.height(36.dp))
                }
            }
        }
    }
}
