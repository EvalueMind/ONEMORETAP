package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.ThemePalette
import java.io.File

private fun Color.darken(fraction: Float = 0.2f): Color {
    return Color(
        red = (red * (1 - fraction)).coerceIn(0f, 1f),
        green = (green * (1 - fraction)).coerceIn(0f, 1f),
        blue = (blue * (1 - fraction)).coerceIn(0f, 1f),
        alpha = alpha
    )
}

private fun Color.lighten(fraction: Float = 0.2f): Color {
    return Color(
        red = (red + (1 - red) * fraction).coerceIn(0f, 1f),
        green = (green + (1 - green) * fraction).coerceIn(0f, 1f),
        blue = (blue + (1 - blue) * fraction).coerceIn(0f, 1f),
        alpha = alpha
    )
}

@Composable
fun PuzzleBoard(
    board: List<Boolean>,
    gridSize: Int,
    previewIndices: Set<Int>,
    hintIndex: Int?,
    colorblindMode: Boolean,
    theme: ThemePalette,
    onTileClicked: (Int) -> Unit,
    onTileTouch: (Int?, Boolean) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.65f),
        contentAlignment = Alignment.Center
    ) {
        val boardSize = minOf(maxWidth, maxHeight, 380.dp)

        Box(
            modifier = Modifier
                .size(boardSize)
                .clip(RoundedCornerShape(20.dp))
                .background(theme.surface)
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            // Optional Board Background Image (for theme with background or custom board image)
            if (theme.isCustom && !theme.customBackgroundPath.isNullOrEmpty()) {
                val customFile = remember(theme.customBackgroundPath) { File(theme.customBackgroundPath) }
                AsyncImage(
                    model = customFile,
                    contentDescription = "Custom board background",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))
                )
                // Scrim
                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
            } else if (theme.backgroundImageRes != null) {
                Image(
                    painter = painterResource(id = theme.backgroundImageRes),
                    contentDescription = "Theme background art",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))
                )
                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f)))
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (row in 0 until gridSize) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (col in 0 until gridSize) {
                            val index = row * gridSize + col
                            val isOn = if (index < board.size) board[index] else false
                            val isPreview = previewIndices.contains(index)
                            val isHint = hintIndex == index

                            val baseColor = if (isOn) theme.tileOn else theme.tileOff
                            val targetColor = if (isPreview) theme.previewGlow else baseColor

                            val tileColor by animateColorAsState(
                                targetValue = targetColor,
                                animationSpec = tween(durationMillis = 200),
                                label = "tileColor"
                            )

                            val borderColor = when {
                                isHint -> theme.accentColor
                                isOn -> tileColor.lighten(0.25f)
                                else -> tileColor.darken(0.22f)
                            }

                            // Pulsing scale for hint
                            val infiniteTransition = rememberInfiniteTransition(label = "hintPulse")
                            val hintScale by infiniteTransition.animateFloat(
                                initialValue = 1f,
                                targetValue = if (isHint) 1.08f else 1f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(500, easing = FastOutSlowInEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "hintScale"
                            )

                            // Custom image paths for ON and OFF tiles
                            val customTileImagePath = if (isOn) theme.customTileOnPath else theme.customTileOffPath
                            val hasCustomTileImage = theme.isCustom && !customTileImagePath.isNullOrEmpty()

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .scale(hintScale)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(tileColor)
                                    .border(
                                        width = if (isHint) 3.dp else 2.dp,
                                        color = borderColor,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable(
                                        onClick = { onTileClicked(index) }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (hasCustomTileImage && customTileImagePath != null) {
                                    val tileImgFile = remember(customTileImagePath) { File(customTileImagePath) }
                                    AsyncImage(
                                        model = tileImgFile,
                                        contentDescription = if (isOn) "Lit tile image" else "Unlit tile image",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp))
                                    )
                                    // Subtle overlay tint for states
                                    if (isPreview) {
                                        Box(modifier = Modifier.fillMaxSize().background(theme.previewGlow.copy(alpha = 0.4f)))
                                    } else if (!isOn) {
                                        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
                                    }
                                }

                                // Colorblind high-contrast inner indicator when ON
                                if (isOn && colorblindMode) {
                                    Box(
                                        modifier = Modifier
                                            .size(if (gridSize > 4) 8.dp else 12.dp)
                                            .background(theme.textColor, CircleShape)
                                    )
                                } else if (isOn && theme.hasShimmer) {
                                    val shimmerAlpha by infiniteTransition.animateFloat(
                                        initialValue = 0.3f,
                                        targetValue = 1f,
                                        animationSpec = infiniteRepeatable(
                                            animation = tween(400, easing = LinearEasing),
                                            repeatMode = RepeatMode.Reverse
                                        ),
                                        label = "glitter"
                                    )
                                    Text(
                                        text = "✨",
                                        modifier = Modifier.scale(shimmerAlpha),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
