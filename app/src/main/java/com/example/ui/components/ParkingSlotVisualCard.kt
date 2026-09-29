package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.OSStatus
import com.example.model.ParkingSpot
import com.example.model.ServiceOrder
import com.example.ui.theme.*

@Composable
fun ParkingSlotVisualCard(
    spot: ParkingSpot,
    order: ServiceOrder?,
    onAssign: (Int) -> Unit,
    onRelease: (Int) -> Unit,
    onSwap: (Int) -> Unit,
    onAdvance: ((ServiceOrder) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isOccupied = order != null
    val now = System.currentTimeMillis()

    val elapsedMinutes = if (order?.serviceStartedAt != null) {
        ((now - order.serviceStartedAt) / 60000).toInt()
    } else if (order?.createdAt != null) {
        ((now - order.createdAt) / 60000).toInt()
    } else 0

    val targetMinutes = order?.targetMinutes ?: 60
    val progressFraction = if (isOccupied && targetMinutes > 0) {
        (elapsedMinutes.toFloat() / targetMinutes).coerceIn(0f, 1.5f)
    } else 0f

    val isDelayed = isOccupied && elapsedMinutes > targetMinutes && order?.status != OSStatus.ENTREGUE
    val progressPercent = (progressFraction * 100).toInt().coerceAtMost(100)

    // Pulsing animation for occupied spot beacon
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = isOccupied && onClick != null) { onClick?.invoke() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isOccupied) BydSurfaceVariant else BydSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isOccupied) 4.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (isOccupied) 1.5.dp else 1.dp,
                    brush = if (isOccupied) {
                        Brush.horizontalGradient(
                            listOf(
                                if (isDelayed) BydRose else BydCyan,
                                if (isDelayed) BydRose.copy(alpha = 0.3f) else BydCyan.copy(alpha = 0.2f)
                            )
                        )
                    } else {
                        Brush.linearGradient(listOf(BydBorder, BydBorder.copy(alpha = 0.5f)))
                    },
                    shape = RoundedCornerShape(14.dp)
                )
                .padding(14.dp)
        ) {
            // Bay Stencil Header & Badges Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Box / Slot Number Stencil
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isOccupied) {
                                    if (isDelayed) BydRose else BydCyan
                                } else BydSurfaceHighlight
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "0${spot.number}",
                            color = if (isOccupied) BydDarkBg else BydTextSecondary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Column {
                        Text(
                            text = "BOX ${spot.number}",
                            color = BydTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = if (spot.number <= 2) "Rampa Elétrica" else "Elevador Blade",
                            color = BydTextMuted,
                            fontSize = 10.sp
                        )
                    }
                }

                // Badges: Occupancy Status + Vehicle Stage
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Occupancy Badge (LIVRE vs OCUPADA)
                    if (isOccupied) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = (if (isDelayed) BydRose else BydCyan).copy(alpha = 0.15f),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                (if (isDelayed) BydRose else BydCyan).copy(alpha = 0.4f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            (if (isDelayed) BydRose else BydCyan).copy(alpha = pulseAlpha)
                                        )
                                )
                                Text(
                                    text = "OCUPADA",
                                    color = if (isDelayed) BydRose else BydCyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }

                        // Current Vehicle Stage Badge
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = order.status.color.copy(alpha = 0.2f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, order.status.color.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "${order.status.emoji} ${order.status.title}",
                                color = order.status.color,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    } else {
                        // Spot Available Badge
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = BydEmerald.copy(alpha = 0.15f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BydEmerald.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(BydEmerald)
                                )
                                Text(
                                    text = "DISPONÍVEL",
                                    color = BydEmerald,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            if (isOccupied) {
                // Vehicle Details Box
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MercosulPlateView(plate = order.plate, compact = true)

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = order.vehicleModel,
                            color = BydTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = order.color,
                                color = BydTextSecondary,
                                fontSize = 11.sp
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "• Téc. ${order.technicianName}",
                                color = BydCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Progress Indicator Section (Status & Occupancy Time)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(BydDarkBg)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isDelayed) Icons.Default.Warning else Icons.Default.Timer,
                                contentDescription = null,
                                tint = if (isDelayed) BydRose else BydCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isDelayed) "ATRASO: ${elapsedMinutes}m decorridos" else "${elapsedMinutes} min no box",
                                color = if (isDelayed) BydRose else BydTextPrimary,
                                fontSize = 11.sp,
                                fontWeight = if (isDelayed) FontWeight.Black else FontWeight.SemiBold
                            )
                        }

                        Text(
                            text = "$progressPercent% (Meta: ${targetMinutes}m)",
                            color = if (isDelayed) BydRose else BydTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(6.dp))

                    // Progress Bar Indicator
                    LinearProgressIndicator(
                        progress = { (elapsedMinutes.toFloat() / targetMinutes).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = when {
                            isDelayed -> BydRose
                            progressFraction > 0.8f -> BydAmber
                            else -> BydCyan
                        },
                        trackColor = BydSurfaceHighlight
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Quick Slot Actions (Swap, Release, Advance)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { onSwap(spot.number) },
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BydCyan)
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Trocar", fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = { onRelease(spot.number) },
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BydRose)
                    ) {
                        Icon(Icons.Default.ExitToApp, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Liberar", fontSize = 11.sp)
                    }

                    if (onAdvance != null && order.status.nextStatus() != null) {
                        Button(
                            onClick = { onAdvance(order) },
                            modifier = Modifier
                                .weight(1.3f)
                                .height(38.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = order.status.color)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Avançar", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                // Free Bay State
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Vaga desocupada",
                            color = BydTextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Pronta para receber veículo da fila",
                            color = BydTextMuted,
                            fontSize = 11.sp
                        )
                    }

                    Button(
                        onClick = { onAssign(spot.number) },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BydEmerald),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = BydDarkBg, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Alocar Carro",
                            color = BydDarkBg,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
