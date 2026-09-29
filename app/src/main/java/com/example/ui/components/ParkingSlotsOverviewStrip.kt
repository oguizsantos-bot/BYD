package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
fun ParkingSlotsOverviewStrip(
    parkingSpots: List<ParkingSpot>,
    orders: List<ServiceOrder>,
    onSelectSpot: (Int) -> Unit,
    onViewAllPatio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val occupiedCount = parkingSpots.count { it.occupiedOsId != null }
    val isFull = occupiedCount >= 4
    val now = System.currentTimeMillis()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BydSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header Row: Title & Overall Occupancy Badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onViewAllPatio() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.LocalParking,
                        contentDescription = null,
                        tint = if (isFull) BydAmber else BydCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "VAGAS DO PÁTIO",
                        color = BydTextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isFull) BydAmber.copy(alpha = 0.2f) else BydEmerald.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "$occupiedCount/4 OCUPADAS",
                            color = if (isFull) BydAmber else BydEmerald,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Ver Pátio",
                        color = BydCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = BydCyan,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // 4 Mini Slots Side by Side
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (1..4).forEach { spotNum ->
                    val spot = parkingSpots.firstOrNull { it.number == spotNum }
                    val order = orders.firstOrNull { it.spotNumber == spotNum && it.status != OSStatus.ENTREGUE }
                    val isOccupied = order != null

                    val elapsedMinutes = if (order?.serviceStartedAt != null) {
                        ((now - order.serviceStartedAt) / 60000).toInt()
                    } else 0
                    val targetMinutes = order?.targetMinutes ?: 60
                    val progressFraction = if (isOccupied && targetMinutes > 0) {
                        (elapsedMinutes.toFloat() / targetMinutes).coerceIn(0f, 1f)
                    } else 0f
                    val isDelayed = isOccupied && elapsedMinutes > targetMinutes && order?.status != OSStatus.ENTREGUE

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelectSpot(spotNum) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isOccupied) BydSurfaceVariant else BydSurfaceHighlight,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isOccupied) {
                                if (isDelayed) BydRose else BydCyan.copy(alpha = 0.5f)
                            } else BydBorder
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Top Row: Box # and status dot
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "BOX $spotNum",
                                    color = BydTextSecondary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isOccupied) {
                                                if (isDelayed) BydRose else order.status.color
                                            } else BydEmerald
                                        )
                                )
                            }

                            Spacer(Modifier.height(4.dp))

                            // Plate or "LIVRE"
                            if (isOccupied) {
                                Text(
                                    text = order.plate,
                                    color = BydTextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 1
                                )
                                Text(
                                    text = order.status.title.take(8) + "..",
                                    color = order.status.color,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                                Spacer(Modifier.height(4.dp))
                                // Micro Progress Indicator
                                LinearProgressIndicator(
                                    progress = { progressFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(1.5.dp)),
                                    color = if (isDelayed) BydRose else BydCyan,
                                    trackColor = BydDarkBg
                                )
                            } else {
                                Text(
                                    text = "LIVRE",
                                    color = BydEmerald,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = "Disponível",
                                    color = BydTextMuted,
                                    fontSize = 9.sp
                                )
                                Spacer(Modifier.height(7.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
