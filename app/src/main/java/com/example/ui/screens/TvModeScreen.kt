package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import com.example.model.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TvModeScreen(
    orders: List<ServiceOrder>,
    parkingSpots: List<ParkingSpot>,
    users: List<User>,
    onExitTvMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentTime by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = System.currentTimeMillis()
            delay(1000)
        }
    }

    val timeFormatter = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    val dateFormatter = remember { SimpleDateFormat("EEEE, dd 'de' MMMM", Locale("pt", "BR")) }

    val activeOrders = orders.filter { it.status != OSStatus.ENTREGUE }
    val proximoCount = activeOrders.count { it.status == OSStatus.PROXIMO }
    val emServicoCount = activeOrders.count { it.status == OSStatus.EM_SERVICO }
    val aguardandoLavagemCount = activeOrders.count { it.status == OSStatus.AGUARDANDO_LAVAGEM || it.status == OSStatus.EM_LAVAGEM }
    val prontoCount = activeOrders.count { it.status == OSStatus.PRONTO }

    val topTechs = users
        .filter { it.role == Role.TECHNICIAN }
        .sortedByDescending { it.points }
        .take(3)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BydDarkBg)
            .padding(16.dp)
    ) {
        // TV Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(BydSurface)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(BydCyan)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        "BYD",
                        color = BydDarkBg,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif,
                        letterSpacing = 2.sp
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "PAINEL DA OFICINA",
                            color = BydTextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(BydRose.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("AO VIVO", color = BydRose, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(
                        dateFormatter.format(Date(currentTime)).replaceFirstChar { it.uppercase() },
                        color = BydTextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            // Digital Clock & Exit
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = timeFormatter.format(Date(currentTime)),
                    color = BydCyan,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 2.sp
                )

                Button(
                    onClick = onExitTvMode,
                    colors = ButtonDefaults.buttonColors(containerColor = BydSurfaceVariant),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.FullscreenExit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Sair da TV", fontSize = 12.sp)
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Main Content (2 Columns: Left = 4 Spots, Right = Status Summary & Top 3)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Left Column: 4 Parking Bays
            Column(
                modifier = Modifier
                    .weight(1.2f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "STATUS DAS 4 VAGAS DE BOX",
                    color = BydTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                parkingSpots.forEach { spot ->
                    val order = orders.firstOrNull { it.id == spot.occupiedOsId }
                    // Mask plate for TV privacy (as required by security guidelines)
                    val maskedPlate = order?.plate?.let { plate ->
                        if (plate.length >= 4) "***" + plate.takeLast(4) else plate
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (order != null) BydSurfaceVariant else BydSurface
                        ),
                        border = if (order != null) androidx.compose.foundation.BorderStroke(1.dp, BydCyan.copy(alpha = 0.4f)) else null
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (order != null) BydCyan else BydBorder),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "${spot.number}",
                                        color = if (order != null) BydDarkBg else BydTextSecondary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }

                                if (order != null) {
                                    val now = System.currentTimeMillis()
                                    val elapsed = ((now - (order.serviceStartedAt ?: order.createdAt)) / 60000).toInt()
                                    val progressRatio = (elapsed.toFloat() / order.targetMinutes).coerceIn(0f, 1f)
                                    val isDelayed = elapsed > order.targetMinutes

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                maskedPlate ?: "",
                                                color = if (isDelayed) BydRose else BydCyan,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.Monospace
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = (if (isDelayed) BydRose else BydCyan).copy(alpha = 0.2f)
                                            ) {
                                                Text(
                                                    if (isDelayed) "ATRASO" else "OCUPADA",
                                                    color = if (isDelayed) BydRose else BydCyan,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            "${order.vehicleModel} • Téc. ${order.technicianName}",
                                            color = BydTextPrimary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(0.9f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            LinearProgressIndicator(
                                                progress = { progressRatio },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(4.dp)
                                                    .clip(RoundedCornerShape(2.dp)),
                                                color = if (isDelayed) BydRose else BydCyan,
                                                trackColor = BydDarkBg
                                            )
                                            Text(
                                                "${elapsed}/${order.targetMinutes}m",
                                                color = BydTextSecondary,
                                                fontSize = 9.sp
                                            )
                                        }
                                    }
                                } else {
                                    Column {
                                        Text(
                                            "🟢 VAGA LIVRE",
                                            color = BydEmerald,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                        Text(
                                            "Box disponível para alocação",
                                            color = BydTextSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }

                            if (order != null) {
                                Surface(
                                    color = order.status.color.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        "${order.status.emoji} ${order.status.title}",
                                        color = order.status.color,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Right Column: Summary Counters + Top 3 Podium
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "FLUXO EM TEMPO REAL",
                    color = BydTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                // 4 Stage Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TvCounter(label = "Próximo", count = proximoCount, color = BydEmerald, modifier = Modifier.weight(1f))
                    TvCounter(label = "Em Serviço", count = emServicoCount, color = BydBlue, modifier = Modifier.weight(1f))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TvCounter(label = "Lavagem", count = aguardandoLavagemCount, color = BydAmber, modifier = Modifier.weight(1f))
                    TvCounter(label = "Prontos", count = prontoCount, color = BydTeal, modifier = Modifier.weight(1f))
                }

                Spacer(Modifier.height(4.dp))

                Text(
                    "TOP 3 TÉCNICOS DA SEMANA",
                    color = BydTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                topTechs.forEachIndexed { idx, tech ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = BydSurface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    when (idx) {
                                        0 -> "🥇"
                                        1 -> "🥈"
                                        else -> "🥉"
                                    },
                                    fontSize = 20.sp
                                )

                                Column {
                                    Text(
                                        "Téc. ${tech.name}",
                                        color = BydTextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "🔥 ${tech.streak} entregas no prazo",
                                        color = BydAmber,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Text(
                                "${tech.points} pts",
                                color = BydCyan,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TvCounter(
    label: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = BydSurface
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, color = BydTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text("$count", color = color, fontSize = 24.sp, fontWeight = FontWeight.Black)
        }
    }
}
