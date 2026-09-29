package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.components.MercosulPlateView
import com.example.ui.components.ParkingSlotsOverviewStrip
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    orders: List<ServiceOrder>,
    users: List<User>,
    auditLogs: List<AuditLog>,
    parkingSpots: List<ParkingSpot> = emptyList(),
    onNavigateToPatio: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val totalActive = orders.count { it.status != OSStatus.ENTREGUE }
    val inService = orders.count { it.status == OSStatus.EM_SERVICO }
    val waitingWash = orders.count { it.status == OSStatus.AGUARDANDO_LAVAGEM || it.status == OSStatus.EM_LAVAGEM }
    val ready = orders.count { it.status == OSStatus.PRONTO }
    val delivered = orders.count { it.status == OSStatus.ENTREGUE }

    val occupiedSpots = orders.count { it.spotNumber != null && it.status != OSStatus.ENTREGUE }

    val delayedOrders = remember(orders) {
        val now = System.currentTimeMillis()
        orders.filter { order ->
            if (order.status != OSStatus.ENTREGUE && order.serviceStartedAt != null) {
                val elapsed = ((now - order.serviceStartedAt) / 60000).toInt()
                elapsed > order.targetMinutes
            } else false
        }
    }

    val timeFormatter = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BydDarkBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Dashboard Title
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = BydSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Speed, contentDescription = null, tint = BydCyan, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("PAINEL OPERACIONAL BYD", color = BydTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                            }
                            Text("Métricas de fluxo, ocupação e gargalos da oficina", color = BydTextSecondary, fontSize = 11.sp)
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(BydEmerald.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("● TEMPO REAL", color = BydEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 4 KPI Metric Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiCard(
                    title = "Ativos no Fluxo",
                    value = "$totalActive",
                    sub = "$delivered entregues",
                    color = BydCyan,
                    modifier = Modifier.weight(1f)
                )

                KpiCard(
                    title = "Em Serviço",
                    value = "$inService",
                    sub = "Nos elevadores",
                    color = BydBlue,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiCard(
                    title = "Aguard. Lavagem",
                    value = "$waitingWash",
                    sub = "Fila estética",
                    color = BydAmber,
                    modifier = Modifier.weight(1f)
                )

                KpiCard(
                    title = "Ocupação 4 Vagas",
                    value = "$occupiedSpots / 4",
                    sub = "${(occupiedSpots / 4f * 100).toInt()}% ocupado",
                    color = if (occupiedSpots >= 4) BydRose else BydEmerald,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Visual Representation of 4 Parking Slots
        if (parkingSpots.isNotEmpty()) {
            item {
                ParkingSlotsOverviewStrip(
                    parkingSpots = parkingSpots,
                    orders = orders,
                    onSelectSpot = { onNavigateToPatio() },
                    onViewAllPatio = onNavigateToPatio
                )
            }
        }

        // Bottlenecks & Delayed Cars Section
        item {
            Text("GARGALOS & CARROS ATRASADOS (${delayedOrders.size})", color = BydTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }

        if (delayedOrders.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BydSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BydEmerald, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Excelente! Todas as ordens de serviço estão dentro da meta de tempo.", color = BydEmerald, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        } else {
            items(delayedOrders) { delayed ->
                val now = System.currentTimeMillis()
                val elapsed = ((now - (delayed.serviceStartedAt ?: delayed.createdAt)) / 60000).toInt()

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BydSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MercosulPlateView(plate = delayed.plate, compact = true)
                            Column {
                                Text(delayed.vehicleModel, color = BydTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("Téc. ${delayed.technicianName} • @${delayed.consultantName}", color = BydTextSecondary, fontSize = 11.sp)
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("${elapsed}m decorridos", color = BydRose, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Meta: ${delayed.targetMinutes}m (+${elapsed - delayed.targetMinutes}m)", color = BydTextSecondary, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        // Production comparison by Technician
        item {
            Spacer(Modifier.height(8.dp))
            Text("PRODUÇÃO POR TÉCNICO", color = BydTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }

        items(users.filter { it.role == Role.TECHNICIAN }) { tech ->
            val techOrders = orders.filter { it.technicianId == tech.id }
            val completed = techOrders.count { it.status == OSStatus.PRONTO || it.status == OSStatus.ENTREGUE }
            val inProgress = techOrders.count { it.status == OSStatus.EM_SERVICO }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = BydSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Téc. ${tech.name}", color = BydTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("$completed concluídos • $inProgress em serviço", color = BydCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.height(6.dp))

                    val ratio = if (techOrders.isNotEmpty()) (completed.toFloat() / techOrders.size) else 0f
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = BydBlue,
                        trackColor = BydSurfaceVariant
                    )
                }
            }
        }

        // Production comparison by Consultant
        item {
            Spacer(Modifier.height(8.dp))
            Text("PRODUÇÃO POR CONSULTOR(A)", color = BydTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }

        items(users.filter { it.role == Role.CONSULTANT }) { con ->
            val conOrders = orders.filter { it.consultantId == con.id }
            val deliveredCount = conOrders.count { it.status == OSStatus.ENTREGUE }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = BydSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("@${con.name}", color = BydTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("$deliveredCount entregas realizadas", color = BydEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.height(6.dp))

                    val ratio = if (conOrders.isNotEmpty()) (deliveredCount.toFloat() / conOrders.size) else 0f
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = BydEmerald,
                        trackColor = BydSurfaceVariant
                    )
                }
            }
        }

        // Audit Logs (Trilha de Auditoria)
        item {
            Spacer(Modifier.height(8.dp))
            Text("REGISTROS DE AUDITORIA & SEGURANÇA", color = BydTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }

        items(auditLogs.take(8)) { log ->
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = BydSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(log.actorName, color = BydCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(6.dp))
                            Text("• ${log.action}", color = BydTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Text(log.details, color = BydTextSecondary, fontSize = 10.sp)
                    }

                    Text(
                        timeFormatter.format(Date(log.timestamp)),
                        color = BydTextMuted,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
fun KpiCard(
    title: String,
    value: String,
    sub: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BydSurface),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, color = BydTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(4.dp))
            Text(value, color = color, fontSize = 22.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(2.dp))
            Text(sub, color = BydTextMuted, fontSize = 10.sp)
        }
    }
}
