package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import com.example.model.ParkingSpot
import com.example.model.ServiceOrder
import com.example.ui.components.MercosulPlateView
import com.example.ui.components.ParkingSlotVisualCard
import com.example.ui.theme.*

@Composable
fun PatioMapScreen(
    parkingSpots: List<ParkingSpot>,
    allOrders: List<ServiceOrder>,
    onAssignSpot: (Int, String) -> Unit,
    onReleaseSpot: (Int) -> Unit,
    onSwapSpots: (Int, Int) -> Unit,
    onOpenOrderDetails: (ServiceOrder) -> Unit,
    onAdvanceOrder: ((ServiceOrder) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val occupiedCount = parkingSpots.count { it.occupiedOsId != null }
    val isFull = occupiedCount >= 4
    val unassignedOrders = allOrders.filter { it.spotNumber == null && it.status != OSStatus.ENTREGUE }

    var spotToAssign by remember { mutableStateOf<Int?>(null) }
    var spotToSwapFrom by remember { mutableStateOf<Int?>(null) }
    var isGridView by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BydDarkBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Workshop Patio Header & Occupancy Banner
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
                                Icon(
                                    Icons.Default.LocalParking,
                                    contentDescription = null,
                                    tint = if (isFull) BydAmber else BydCyan,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "GESTÃO DAS 4 VAGAS",
                                    color = BydTextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                )
                            }
                            Text(
                                text = "Boxes de atendimento elétrico e diagnóstico",
                                color = BydTextSecondary,
                                fontSize = 12.sp
                            )
                        }

                        // Occupancy Pill with live percent
                        val occupancyPercent = (occupiedCount / 4f * 100).toInt()
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (isFull) BydAmber.copy(alpha = 0.2f) else BydEmerald.copy(alpha = 0.2f)
                                )
                                .border(
                                    1.dp,
                                    if (isFull) BydAmber else BydEmerald,
                                    RoundedCornerShape(20.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "$occupiedCount/4 OCUPADAS ($occupancyPercent%)",
                                color = if (isFull) BydAmber else BydEmerald,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { occupiedCount / 4f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (isFull) BydAmber else BydCyan,
                        trackColor = BydSurfaceVariant
                    )

                    if (isFull) {
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = BydAmber, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Pátio lotado! Novos carros entram automaticamente na fila de espera externa.",
                                color = BydAmber,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Section Title & View Toggle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REPRESENTAÇÃO VISUAL DOS 4 BOXES",
                    color = BydTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )

                // Layout Switcher (Lista vs Grade 2x2)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = { isGridView = false },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (!isGridView) BydCyan.copy(alpha = 0.2f) else BydSurfaceVariant)
                    ) {
                        Icon(
                            Icons.Default.ViewAgenda,
                            contentDescription = "Lista",
                            tint = if (!isGridView) BydCyan else BydTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    IconButton(
                        onClick = { isGridView = true },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isGridView) BydCyan.copy(alpha = 0.2f) else BydSurfaceVariant)
                    ) {
                        Icon(
                            Icons.Default.GridView,
                            contentDescription = "Grade 2x2",
                            tint = if (isGridView) BydCyan else BydTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // 4 Parking Spots Visual Representation
        if (!isGridView) {
            // Detailed Vertical List of Visual Cards
            items(parkingSpots) { spot ->
                val order = allOrders.firstOrNull { it.spotNumber == spot.number && it.status != OSStatus.ENTREGUE }

                ParkingSlotVisualCard(
                    spot = spot,
                    order = order,
                    onAssign = { spotNum -> spotToAssign = spotNum },
                    onRelease = { spotNum -> onReleaseSpot(spotNum) },
                    onSwap = { spotNum -> spotToSwapFrom = spotNum },
                    onAdvance = onAdvanceOrder,
                    onClick = { order?.let { onOpenOrderDetails(it) } }
                )
            }
        } else {
            // 2x2 Floor Plan Workshop Bay Layout
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Row 1: Box 1 and Box 2
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val spot1 = parkingSpots.firstOrNull { it.number == 1 } ?: ParkingSpot(1)
                        val order1 = allOrders.firstOrNull { it.spotNumber == 1 && it.status != OSStatus.ENTREGUE }
                        ParkingSlotVisualCard(
                            spot = spot1,
                            order = order1,
                            onAssign = { spotToAssign = 1 },
                            onRelease = { onReleaseSpot(1) },
                            onSwap = { spotToSwapFrom = 1 },
                            onAdvance = onAdvanceOrder,
                            onClick = { order1?.let { onOpenOrderDetails(it) } },
                            modifier = Modifier.weight(1f)
                        )

                        val spot2 = parkingSpots.firstOrNull { it.number == 2 } ?: ParkingSpot(2)
                        val order2 = allOrders.firstOrNull { it.spotNumber == 2 && it.status != OSStatus.ENTREGUE }
                        ParkingSlotVisualCard(
                            spot = spot2,
                            order = order2,
                            onAssign = { spotToAssign = 2 },
                            onRelease = { onReleaseSpot(2) },
                            onSwap = { spotToSwapFrom = 2 },
                            onAdvance = onAdvanceOrder,
                            onClick = { order2?.let { onOpenOrderDetails(it) } },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Corridor / Driveway Strip in the middle
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(BydSurfaceHighlight),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "▲ CORREDOR CENTRAL DE MANOBRA & ELEVADORES ▼",
                            color = BydTextMuted,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }

                    // Row 2: Box 3 and Box 4
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val spot3 = parkingSpots.firstOrNull { it.number == 3 } ?: ParkingSpot(3)
                        val order3 = allOrders.firstOrNull { it.spotNumber == 3 && it.status != OSStatus.ENTREGUE }
                        ParkingSlotVisualCard(
                            spot = spot3,
                            order = order3,
                            onAssign = { spotToAssign = 3 },
                            onRelease = { onReleaseSpot(3) },
                            onSwap = { spotToSwapFrom = 3 },
                            onAdvance = onAdvanceOrder,
                            onClick = { order3?.let { onOpenOrderDetails(it) } },
                            modifier = Modifier.weight(1f)
                        )

                        val spot4 = parkingSpots.firstOrNull { it.number == 4 } ?: ParkingSpot(4)
                        val order4 = allOrders.firstOrNull { it.spotNumber == 4 && it.status != OSStatus.ENTREGUE }
                        ParkingSlotVisualCard(
                            spot = spot4,
                            order = order4,
                            onAssign = { spotToAssign = 4 },
                            onRelease = { onReleaseSpot(4) },
                            onSwap = { spotToSwapFrom = 4 },
                            onAdvance = onAdvanceOrder,
                            onClick = { order4?.let { onOpenOrderDetails(it) } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Section Title: Fila de Espera Externa
        item {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CARROS FORA DO PÁTIO / EM FILA (${unassignedOrders.size})",
                    color = BydTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
            }
        }

        if (unassignedOrders.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nenhum carro na fila externa no momento.",
                        color = BydTextMuted,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(unassignedOrders) { waitingOrder ->
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = BydSurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MercosulPlateView(plate = waitingOrder.plate, compact = true)
                            Column {
                                Text(
                                    text = waitingOrder.vehicleModel,
                                    color = BydTextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Téc. ${waitingOrder.technicianName} • ${waitingOrder.status.title}",
                                    color = BydTextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // Quick assign to first free spot if available
                        val firstFreeSpot = (1..4).firstOrNull { spotNum ->
                            allOrders.none { it.spotNumber == spotNum && it.status != OSStatus.ENTREGUE }
                        }

                        if (firstFreeSpot != null) {
                            Button(
                                onClick = { onAssignSpot(firstFreeSpot, waitingOrder.id) },
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BydCyan),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "-> Vaga $firstFreeSpot",
                                    color = BydDarkBg,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        } else {
                            Text(
                                text = "Aguardando Vaga",
                                color = BydAmber,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal to Assign a car to a free spot
    if (spotToAssign != null) {
        val targetSpot = spotToAssign!!
        AlertDialog(
            onDismissRequest = { spotToAssign = null },
            containerColor = BydSurface,
            title = {
                Text("Alocar Carro na Vaga $targetSpot", color = BydTextPrimary, fontSize = 16.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Selecione um carro da fila de espera:", color = BydTextSecondary, fontSize = 12.sp)

                    if (unassignedOrders.isEmpty()) {
                        Text("Não há carros na fila aguardando vaga.", color = BydTextMuted, fontSize = 12.sp)
                    } else {
                        unassignedOrders.forEach { car ->
                            Surface(
                                onClick = {
                                    onAssignSpot(targetSpot, car.id)
                                    spotToAssign = null
                                },
                                shape = RoundedCornerShape(8.dp),
                                color = BydSurfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(car.plate, color = BydCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("${car.vehicleModel} (${car.status.title})", color = BydTextSecondary, fontSize = 11.sp)
                                    }
                                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = BydTextSecondary)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { spotToAssign = null }) {
                    Text("Cancelar", color = BydTextSecondary)
                }
            }
        )
    }

    // Modal to Swap Spots
    if (spotToSwapFrom != null) {
        val fromSpot = spotToSwapFrom!!
        AlertDialog(
            onDismissRequest = { spotToSwapFrom = null },
            containerColor = BydSurface,
            title = {
                Text("Trocar Vaga $fromSpot com outra vaga", color = BydTextPrimary, fontSize = 16.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Escolha a vaga de destino para a troca:", color = BydTextSecondary, fontSize = 12.sp)

                    (1..4).filter { it != fromSpot }.forEach { otherSpot ->
                        val otherOrder = allOrders.firstOrNull { it.spotNumber == otherSpot && it.status != OSStatus.ENTREGUE }?.plate
                        Surface(
                            onClick = {
                                onSwapSpots(fromSpot, otherSpot)
                                spotToSwapFrom = null
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = BydSurfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Vaga $otherSpot",
                                    color = BydTextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (otherOrder != null) "Ocupada por $otherOrder" else "Vazia",
                                    color = if (otherOrder != null) BydCyan else BydEmerald,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { spotToSwapFrom = null }) {
                    Text("Cancelar", color = BydTextSecondary)
                }
            }
        )
    }
}
