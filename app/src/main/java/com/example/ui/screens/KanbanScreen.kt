package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import com.example.model.*
import com.example.ui.components.ParkingSlotsOverviewStrip
import com.example.ui.components.ServiceOrderCard
import com.example.ui.theme.*

@Composable
fun KanbanScreen(
    serviceOrders: List<ServiceOrder>,
    currentUser: User,
    users: List<User>,
    onAdvanceStage: (String, Boolean) -> Unit,
    onOpenOrderDetails: (ServiceOrder) -> Unit,
    onOpenChat: (ServiceOrder) -> Unit,
    onOpenNewOrder: () -> Unit,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedTechnicianId: String?,
    onTechnicianFilterChange: (String?) -> Unit,
    selectedConsultantId: String?,
    onConsultantFilterChange: (String?) -> Unit,
    selectedPriority: Priority?,
    onPriorityFilterChange: (Priority?) -> Unit,
    parkingSpots: List<ParkingSpot> = emptyList(),
    onViewAllPatio: () -> Unit = {},
    onSelectSpot: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedStatus by remember { mutableStateOf<OSStatus?>(null) } // null = show all or tabs

    // Apply Filters
    val filteredOrders = remember(
        serviceOrders,
        searchQuery,
        selectedTechnicianId,
        selectedConsultantId,
        selectedPriority,
        selectedStatus
    ) {
        serviceOrders.filter { order ->
            val matchesSearch = searchQuery.isEmpty() ||
                    order.plate.contains(searchQuery, ignoreCase = true) ||
                    order.vehicleModel.contains(searchQuery, ignoreCase = true) ||
                    order.serviceType.contains(searchQuery, ignoreCase = true)

            val matchesTech = selectedTechnicianId == null || order.technicianId == selectedTechnicianId
            val matchesCon = selectedConsultantId == null || order.consultantId == selectedConsultantId
            val matchesPri = selectedPriority == null || order.priority == selectedPriority
            val matchesStatus = selectedStatus == null || order.status == selectedStatus

            matchesSearch && matchesTech && matchesCon && matchesPri && matchesStatus
        }
    }

    Box(modifier = modifier.fillMaxSize().background(BydDarkBg)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Search and Filter Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BydSurface)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // Visual representation of the 4 parking slots
                if (parkingSpots.isNotEmpty()) {
                    ParkingSlotsOverviewStrip(
                        parkingSpots = parkingSpots,
                        orders = serviceOrders,
                        onSelectSpot = onSelectSpot,
                        onViewAllPatio = onViewAllPatio,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                // Search Input
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Buscar por placa (ex: UHV5A46), modelo ou serviço...", color = BydTextMuted, fontSize = 13.sp)
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = BydCyan, modifier = Modifier.size(20.dp))
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Limpar", tint = BydTextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BydCyan,
                        unfocusedBorderColor = BydBorder,
                        focusedContainerColor = BydSurfaceVariant,
                        unfocusedContainerColor = BydSurfaceVariant,
                        focusedTextColor = BydTextPrimary,
                        unfocusedTextColor = BydTextPrimary
                    )
                )

                Spacer(Modifier.height(8.dp))

                // Horizontal Filter Chips (Stage Filters)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedStatus == null,
                        onClick = { selectedStatus = null },
                        label = {
                            Text(
                                "Todos (${serviceOrders.count { it.status != OSStatus.ENTREGUE }})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BydCyan,
                            selectedLabelColor = BydDarkBg,
                            containerColor = BydSurfaceVariant,
                            labelColor = BydTextSecondary
                        )
                    )

                    OSStatus.values().forEach { status ->
                        val count = serviceOrders.count { it.status == status }
                        FilterChip(
                            selected = selectedStatus == status,
                            onClick = { selectedStatus = if (selectedStatus == status) null else status },
                            label = {
                                Text(
                                    "${status.emoji} ${status.title} ($count)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = status.color,
                                selectedLabelColor = Color.White,
                                containerColor = BydSurfaceVariant,
                                labelColor = BydTextSecondary
                            )
                        )
                    }
                }
            }

            // Quick Role/Responsibles Filter Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BydDarkBg)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Priority filter
                Priority.values().forEach { priority ->
                    val isSelected = selectedPriority == priority
                    AssistChip(
                        onClick = {
                            onPriorityFilterChange(if (isSelected) null else priority)
                        },
                        label = { Text(priority.label, fontSize = 10.sp) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (isSelected) Color(priority.colorHex) else BydSurfaceVariant,
                            labelColor = if (isSelected) Color.White else BydTextSecondary
                        )
                    )
                }

                Spacer(Modifier.width(4.dp))

                // Technicians filter
                users.filter { it.role == Role.TECHNICIAN }.forEach { tech ->
                    val isSelected = selectedTechnicianId == tech.id
                    AssistChip(
                        onClick = {
                            onTechnicianFilterChange(if (isSelected) null else tech.id)
                        },
                        label = { Text("Téc. ${tech.name}", fontSize = 10.sp) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (isSelected) BydBlue else BydSurfaceVariant,
                            labelColor = if (isSelected) Color.White else BydTextSecondary
                        )
                    )
                }
            }

            // Cards Stream
            if (filteredOrders.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.DirectionsCar,
                            contentDescription = null,
                            tint = BydTextMuted,
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Nenhuma OS encontrada neste filtro",
                            color = BydTextSecondary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Tente alterar os filtros ou cadastre uma nova ordem de serviço.",
                            color = BydTextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredOrders, key = { it.id }) { order ->
                        val canAdvance = when (currentUser.role) {
                            Role.ADMIN -> true
                            Role.TECHNICIAN -> (order.technicianId == currentUser.id || currentUser.role == Role.ADMIN) &&
                                    (order.status == OSStatus.PROXIMO || order.status == OSStatus.EM_SERVICO)
                            Role.WASHER -> order.status == OSStatus.AGUARDANDO_LAVAGEM || order.status == OSStatus.EM_LAVAGEM
                            Role.CONSULTANT -> order.status == OSStatus.PRONTO
                        }

                        ServiceOrderCard(
                            order = order,
                            currentUser = currentUser,
                            canAdvance = canAdvance,
                            onAdvance = { onAdvanceStage(order.id, false) },
                            onDirectToReady = { onAdvanceStage(order.id, true) },
                            onClick = { onOpenOrderDetails(order) },
                            onOpenChat = { onOpenChat(order) }
                        )
                    }
                }
            }
        }

        // Floating Action Button: Nova OS
        FloatingActionButton(
            onClick = onOpenNewOrder,
            containerColor = BydCyan,
            contentColor = BydDarkBg,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nova OS")
                Spacer(Modifier.width(6.dp))
                Text("Nova OS", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}
