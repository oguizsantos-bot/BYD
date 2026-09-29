package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.ServiceOrder
import com.example.ui.BydPatioViewModel
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.*
import kotlinx.coroutines.flow.collectLatest

enum class AppTab(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    KANBAN("Kanban", Icons.Default.ViewKanban),
    PATIO("Pátio 4 Vagas", Icons.Default.LocalParking),
    RANKING("Ranking", Icons.Default.EmojiEvents),
    DASHBOARD("Painel", Icons.Default.Insights)
}

class MainActivity : ComponentActivity() {

    private val viewModel: BydPatioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                BydPatioApp(
                    viewModel = viewModel,
                    onShowToast = { msg ->
                        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

@Composable
fun BydPatioApp(
    viewModel: BydPatioViewModel,
    onShowToast: (String) -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allUsers by viewModel.users.collectAsStateWithLifecycle()
    val serviceOrders by viewModel.serviceOrders.collectAsStateWithLifecycle()
    val parkingSpots by viewModel.parkingSpots.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filterTech by viewModel.filterTechnicianId.collectAsStateWithLifecycle()
    val filterCon by viewModel.filterConsultantId.collectAsStateWithLifecycle()
    val filterPri by viewModel.filterPriority.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(AppTab.KANBAN) }
    var isTvMode by remember { mutableStateOf(false) }

    var showNewOrderDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var selectedOrderForDetails by remember { mutableStateOf<ServiceOrder?>(null) }
    var celebrationMessage by remember { mutableStateOf<String?>(null) }

    // Listen for celebration events
    LaunchedEffect(Unit) {
        viewModel.celebrationEvent.collectLatest { msg ->
            celebrationMessage = msg
            onShowToast(msg)
        }
    }

    // Back handler
    BackHandler(enabled = isTvMode || selectedOrderForDetails != null || activeTab != AppTab.KANBAN) {
        when {
            selectedOrderForDetails != null -> selectedOrderForDetails = null
            isTvMode -> isTvMode = false
            activeTab != AppTab.KANBAN -> activeTab = AppTab.KANBAN
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BydDarkBg,
        topBar = {
            if (!isTvMode) {
                BydHeader(
                    currentUser = currentUser,
                    allUsers = allUsers,
                    onSwitchUser = { viewModel.switchUser(it) },
                    onOpenTvMode = { isTvMode = true },
                    onCopyChatSummary = { viewModel.generateChatSummary() },
                    onOpenImport = { showImportDialog = true },
                    onShowToast = onShowToast
                )
            }
        },
        bottomBar = {
            if (!isTvMode) {
                NavigationBar(
                    containerColor = BydSurface,
                    tonalElevation = 8.dp
                ) {
                    AppTab.values().forEach { tab ->
                        val isSelected = activeTab == tab
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { activeTab = tab },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.title,
                                    tint = if (isSelected) BydCyan else BydTextSecondary
                                )
                            },
                            label = {
                                Text(
                                    tab.title,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) BydCyan else BydTextSecondary
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = BydCyan.copy(alpha = 0.15f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isTvMode) {
                TvModeScreen(
                    orders = serviceOrders,
                    parkingSpots = parkingSpots,
                    users = allUsers,
                    onExitTvMode = { isTvMode = false }
                )
            } else {
                when (activeTab) {
                    AppTab.KANBAN -> {
                        KanbanScreen(
                            serviceOrders = serviceOrders,
                            currentUser = currentUser,
                            users = allUsers,
                            onAdvanceStage = { osId, directToReady ->
                                viewModel.advanceStage(osId, directToReady)
                            },
                            onOpenOrderDetails = { order ->
                                selectedOrderForDetails = order
                            },
                            onOpenChat = { order ->
                                selectedOrderForDetails = order
                            },
                            onOpenNewOrder = { showNewOrderDialog = true },
                            searchQuery = searchQuery,
                            onSearchChange = { viewModel.setSearchQuery(it) },
                            selectedTechnicianId = filterTech,
                            onTechnicianFilterChange = { viewModel.setFilterTechnician(it) },
                            selectedConsultantId = filterCon,
                            onConsultantFilterChange = { viewModel.setFilterConsultant(it) },
                            selectedPriority = filterPri,
                            onPriorityFilterChange = { viewModel.setFilterPriority(it) },
                            parkingSpots = parkingSpots,
                            onViewAllPatio = { activeTab = AppTab.PATIO },
                            onSelectSpot = { _ -> activeTab = AppTab.PATIO }
                        )
                    }

                    AppTab.PATIO -> {
                        PatioMapScreen(
                            parkingSpots = parkingSpots,
                            allOrders = serviceOrders,
                            onAssignSpot = { spot, osId -> viewModel.assignSpot(spot, osId) },
                            onReleaseSpot = { spot -> viewModel.releaseSpot(spot) },
                            onSwapSpots = { spotA, spotB -> viewModel.swapSpots(spotA, spotB) },
                            onOpenOrderDetails = { order -> selectedOrderForDetails = order },
                            onAdvanceOrder = { order -> viewModel.advanceStage(order.id, false) }
                        )
                    }

                    AppTab.RANKING -> {
                        RankingScreen(users = allUsers)
                    }

                    AppTab.DASHBOARD -> {
                        DashboardScreen(
                            orders = serviceOrders,
                            users = allUsers,
                            auditLogs = auditLogs,
                            parkingSpots = parkingSpots,
                            onNavigateToPatio = { activeTab = AppTab.PATIO }
                        )
                    }
                }
            }

            // Celebration Toast Card
            AnimatedVisibility(
                visible = celebrationMessage != null,
                enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(16.dp)
            ) {
                celebrationMessage?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BydCyan,
                        shadowElevation = 8.dp,
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = msg,
                                color = BydDarkBg,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { celebrationMessage = null },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Fechar", tint = BydDarkBg, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal: New Order
    if (showNewOrderDialog) {
        NewOrderDialog(
            users = allUsers,
            onDismiss = { showNewOrderDialog = false },
            onCreate = { plate, model, color, service, description, priority, con, tec, spot, targetMinutes ->
                viewModel.createOrder(
                    plate = plate,
                    vehicleModel = model,
                    color = color,
                    serviceType = service,
                    description = description,
                    priority = priority,
                    consultant = con,
                    technician = tec,
                    spotNumber = spot,
                    targetMinutes = targetMinutes
                )
                onShowToast("OS criada com sucesso para $plate ($model)")
            }
        )
    }

    // Modal: Import Chat
    if (showImportDialog) {
        ChatImportDialog(
            onDismiss = { showImportDialog = false },
            onParseText = { text -> viewModel.parseChatText(text) },
            onApplyOrders = { orders ->
                viewModel.applyImportedOrders(orders)
                onShowToast("${orders.size} carros sincronizados com o pátio!")
            }
        )
    }

    // Modal: Order Details & Chat
    if (selectedOrderForDetails != null) {
        val currentSelected = serviceOrders.firstOrNull { it.id == selectedOrderForDetails!!.id } ?: selectedOrderForDetails!!
        OrderDetailsAndChatSheet(
            order = currentSelected,
            currentUser = currentUser,
            messages = chatMessages,
            onDismiss = { selectedOrderForDetails = null },
            onSendMessage = { text, isQuick ->
                viewModel.sendChatMessage(currentSelected.id, text, isQuick)
            },
            onReopenOrder = { reason ->
                viewModel.reopenOrder(currentSelected.id, reason)
                selectedOrderForDetails = null
            }
        )
    }
}
