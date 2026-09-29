package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.OSStatus
import com.example.model.Priority
import com.example.model.ServiceOrder
import com.example.model.User
import com.example.ui.theme.*

@Composable
fun ServiceOrderCard(
    order: ServiceOrder,
    currentUser: User,
    canAdvance: Boolean,
    onAdvance: () -> Unit,
    onDirectToReady: () -> Unit,
    onClick: () -> Unit,
    onOpenChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val now = System.currentTimeMillis()
    val elapsedMinutes = if (order.serviceStartedAt != null) {
        ((now - order.serviceStartedAt) / 60000).toInt()
    } else {
        ((now - order.createdAt) / 60000).toInt()
    }

    val isDelayed = order.serviceStartedAt != null && elapsedMinutes > order.targetMinutes && order.status != OSStatus.ENTREGUE

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = BydSurfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Rework Alert Banner
            if (order.isRework) {
                Surface(
                    color = BydRose.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = BydRose,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "RETRABALHO: ${order.reworkReason ?: "Ajuste solicitado"}",
                            color = BydRose,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Top Row: Plate + Priority + Spot
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MercosulPlateView(plate = order.plate, compact = true)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Parking spot tag
                    if (order.spotNumber != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(BydCyan.copy(alpha = 0.2f))
                                .border(1.dp, BydCyan.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "VAGA ${order.spotNumber}",
                                color = BydCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(BydTextMuted.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "FORA DO PÁTIO",
                                color = BydTextSecondary,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Priority Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(order.priority.colorHex).copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = order.priority.label.uppercase(),
                            color = Color(order.priority.colorHex),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Vehicle Model and Color
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = order.vehicleModel,
                        color = BydTextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${order.color} • ${order.serviceType}",
                        color = BydTextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Responsibles (Technician & Consultant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = BydDarkBg,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Build,
                            contentDescription = null,
                            tint = BydBlue,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Téc. ${order.technicianName}",
                            color = BydTextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = BydDarkBg,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = BydEmerald,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "@${order.consultantName}",
                            color = BydTextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Timer & Target progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Timer,
                        contentDescription = null,
                        tint = if (isDelayed) BydRose else BydCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (order.serviceStartedAt != null) "${elapsedMinutes}m decorridos" else "Aguardando início",
                        color = if (isDelayed) BydRose else BydTextPrimary,
                        fontSize = 11.sp,
                        fontWeight = if (isDelayed) FontWeight.Bold else FontWeight.Normal
                    )
                }

                Text(
                    text = "Meta: ${order.targetMinutes}m",
                    color = BydTextSecondary,
                    fontSize = 11.sp
                )
            }

            // Progress bar
            val progress = if (order.targetMinutes > 0) {
                (elapsedMinutes.toFloat() / order.targetMinutes).coerceIn(0f, 1f)
            } else 0f

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = if (isDelayed) BydRose else if (progress > 0.8f) BydAmber else BydCyan,
                trackColor = BydDarkBg
            )

            Spacer(Modifier.height(8.dp))

            // Action Row: Large Advance Button + Chat button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Chat button
                IconButton(
                    onClick = onOpenChat,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(BydDarkBg)
                ) {
                    Icon(
                        Icons.Default.Chat,
                        contentDescription = "Chat da OS",
                        tint = BydCyan,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Skip wash direct to ready (when in Aguardando lavagem)
                if (order.status == OSStatus.AGUARDANDO_LAVAGEM && canAdvance) {
                    OutlinedButton(
                        onClick = onDirectToReady,
                        modifier = Modifier.height(44.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = BydTeal
                        )
                    ) {
                        Text("Pular Lavagem", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Primary Large "Avançar Etapa" Button (Accessible for workshop technicians)
                val nextStatus = order.status.nextStatus()
                val buttonLabel = when (order.status) {
                    OSStatus.PROXIMO -> "Iniciar Serviço"
                    OSStatus.EM_SERVICO -> "Concluir Serviço"
                    OSStatus.AGUARDANDO_LAVAGEM -> "Iniciar Lavagem"
                    OSStatus.EM_LAVAGEM -> "Finalizar Lavagem"
                    OSStatus.PRONTO -> "Marcar Entregue"
                    OSStatus.ENTREGUE -> "Concluído"
                }

                Button(
                    onClick = onAdvance,
                    enabled = canAdvance && nextStatus != null,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = order.status.color,
                        disabledContainerColor = BydSurfaceHighlight
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = buttonLabel,
                            color = if (canAdvance) Color.White else BydTextMuted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        if (canAdvance && nextStatus != null) {
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
