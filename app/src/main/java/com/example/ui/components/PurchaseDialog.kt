package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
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

@Composable
fun PurchaseDialog(
    themeToBuy: ThemePalette,
    currentTheme: ThemePalette,
    onConfirmPurchase: () -> Unit,
    onDismiss: () -> Unit
) {
    var isProcessing by remember { mutableStateOf(false) }
    var isSuccess by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = {
            if (!isProcessing) onDismiss()
        },
        containerColor = currentTheme.surface,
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
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = currentTheme.accentColor
                    )
                    Text(
                        text = "Unlock Premium Theme",
                        style = MaterialTheme.typography.titleLarge,
                        color = currentTheme.textColor
                    )
                }
                IconButton(onClick = onDismiss, enabled = !isProcessing) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = currentTheme.textColor)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isSuccess) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "Purchase Successful!",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = currentTheme.textColor
                    )
                    Text(
                        text = "${themeToBuy.name} is now permanently unlocked on your account.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = currentTheme.textColor.copy(alpha = 0.8f)
                    )
                } else {
                    // Preview card of the item
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = themeToBuy.background)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (themeToBuy.backgroundImageRes != null) {
                                Image(
                                    painter = painterResource(id = themeToBuy.backgroundImageRes),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = themeToBuy.name,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = themeToBuy.textColor
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = themeToBuy.accentColor
                                    ) {
                                        Text(
                                            text = themeToBuy.price ?: "$0.50",
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                    }
                                }

                                Text(
                                    text = if (themeToBuy.isCustom) {
                                        "🎨 Full Customization: Pick your own images for the background, lit tiles, and unlit tiles!"
                                    } else {
                                        "✨ High-definition visual artwork with glowing theme tiles and ambient sound!"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = themeToBuy.textColor.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }

                    // Google Play Billing Simulated Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = currentTheme.background)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Payment, contentDescription = null, tint = currentTheme.accentColor, modifier = Modifier.size(18.dp))
                                    Text("Google Play Billing", style = MaterialTheme.typography.labelMedium, color = currentTheme.textColor)
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Security, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(14.dp))
                                    Text("Verified", style = MaterialTheme.typography.labelSmall, color = Color(0xFF10B981))
                                }
                            }

                            HorizontalDivider(color = currentTheme.surface)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Payment Method", style = MaterialTheme.typography.bodySmall, color = currentTheme.textColor.copy(alpha = 0.7f))
                                Text("Google Pay •••• 1234", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = currentTheme.textColor)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (isSuccess) {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = currentTheme.accentColor)
                ) {
                    Text("Apply & Enjoy")
                }
            } else {
                Button(
                    onClick = {
                        isProcessing = true
                        // Simulate billing authorization delay
                        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                            isProcessing = false
                            isSuccess = true
                            onConfirmPurchase()
                        }, 900)
                    },
                    enabled = !isProcessing,
                    colors = ButtonDefaults.buttonColors(containerColor = currentTheme.accentColor)
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Authorizing...")
                    } else {
                        Text("Buy with 1-Tap (${themeToBuy.price ?: "$0.50"})")
                    }
                }
            }
        },
        dismissButton = {
            if (!isSuccess && !isProcessing) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = currentTheme.textColor)
                }
            }
        }
    )
}
