package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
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
import com.example.data.SampleData
import com.example.model.*
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailsAndChatSheet(
    order: ServiceOrder,
    currentUser: User,
    messages: List<ChatMessage>,
    onDismiss: () -> Unit,
    onSendMessage: (String, Boolean) -> Unit,
    onReopenOrder: (String) -> Unit
) {
    var chatInput by remember { mutableStateOf("") }
    var showReopenDialog by remember { mutableStateOf(false) }
    var reopenReason by remember { mutableStateOf("") }

    val listState = rememberLazyListState()
    val orderMessages = messages.filter { it.osId == order.id }

    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = BydSurface,
        dragHandle = { BottomSheetDefaults.DragHandle(color = BydBorder) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .padding(horizontal = 16.dp)
        ) {
            // Header: Plate + Model + Spot
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MercosulPlateView(plate = order.plate, compact = false)
                    Column {
                        Text(
                            text = order.vehicleModel,
                            color = BydTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${order.color} • ${order.serviceType}",
                            color = BydTextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                // Spot badge
                if (order.spotNumber != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(BydCyan.copy(alpha = 0.2f))
                            .border(1.dp, BydCyan, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "VAGA ${order.spotNumber}",
                            color = BydCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Responsibles & Timeline Summary
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = BydSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Técnico Responsável", color = BydTextSecondary, fontSize = 10.sp)
                            Text("Téc. ${order.technicianName}", color = BydTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Consultor(a) de Atendimento", color = BydTextSecondary, fontSize = 10.sp)
                            Text("@${order.consultantName}", color = BydTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Estágio Atual: ${order.status.emoji} ${order.status.title}",
                            color = order.status.color,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Meta: ${order.targetMinutes} min",
                            color = BydTextSecondary,
                            fontSize = 11.sp
                        )
                    }

                    if (order.description.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Obs: ${order.description}",
                            color = BydTextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Action: Reopen / Retrabalho button (if delivered or in late stage)
            if (order.status != OSStatus.PROXIMO) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = { showReopenDialog = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = BydRose)
                    ) {
                        Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Registrar Retrabalho / Reabrir", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            HorizontalDivider(color = BydBorder, modifier = Modifier.padding(vertical = 4.dp))

            // Chat Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Chat, contentDescription = null, tint = BydCyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Comunicação Direta da OS", color = BydTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                Text(
                    text = "${orderMessages.size} mensagens",
                    color = BydTextSecondary,
                    fontSize = 11.sp
                )
            }

            // Quick replies chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SampleData.quickReplies.forEach { qr ->
                    AssistChip(
                        onClick = { onSendMessage(qr, true) },
                        label = { Text(qr, fontSize = 10.sp) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = BydSurfaceHighlight,
                            labelColor = BydCyan
                        )
                    )
                }
            }

            // Chat Messages Thread
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (orderMessages.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Nenhuma mensagem ainda. Use as respostas rápidas acima.",
                                color = BydTextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                } else {
                    items(orderMessages, key = { it.id }) { msg ->
                        val isMe = msg.senderId == currentUser.id
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = msg.senderName,
                                    color = if (isMe) BydCyan else BydTextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "• ${timeFormatter.format(Date(msg.timestamp))}",
                                    color = BydTextMuted,
                                    fontSize = 9.sp
                                )
                            }

                            Spacer(Modifier.height(2.dp))

                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 10.dp,
                                    topEnd = 10.dp,
                                    bottomStart = if (isMe) 10.dp else 2.dp,
                                    bottomEnd = if (isMe) 2.dp else 10.dp
                                ),
                                color = if (isMe) BydCyan.copy(alpha = 0.2f) else BydSurfaceVariant,
                                border = if (isMe) androidx.compose.foundation.BorderStroke(1.dp, BydCyan.copy(alpha = 0.5f)) else null
                            ) {
                                Text(
                                    text = msg.text,
                                    color = BydTextPrimary,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Chat Input Box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = chatInput,
                    onValueChange = { chatInput = it },
                    placeholder = { Text("Digitar mensagem para ${order.technicianName}...", fontSize = 12.sp, color = BydTextMuted) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BydCyan,
                        unfocusedBorderColor = BydBorder,
                        focusedTextColor = BydTextPrimary,
                        unfocusedTextColor = BydTextPrimary
                    )
                )

                IconButton(
                    onClick = {
                        if (chatInput.isNotBlank()) {
                            onSendMessage(chatInput.trim(), false)
                            chatInput = ""
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(BydCyan)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Enviar",
                        tint = BydDarkBg,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }

    // Reopen / Retrabalho Dialog
    if (showReopenDialog) {
        AlertDialog(
            onDismissRequest = { showReopenDialog = false },
            containerColor = BydSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = BydRose)
                    Spacer(Modifier.width(8.dp))
                    Text("Registrar Retrabalho", color = BydTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "A reabertura de OS exige justificativa formal e deduz pontos na gamificação do técnico responsável:",
                        color = BydTextSecondary,
                        fontSize = 12.sp
                    )

                    OutlinedTextField(
                        value = reopenReason,
                        onValueChange = { reopenReason = it },
                        placeholder = { Text("Ex: Barulho persistente na coluna de direção...", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BydRose,
                            unfocusedBorderColor = BydBorder,
                            focusedTextColor = BydTextPrimary,
                            unfocusedTextColor = BydTextPrimary
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (reopenReason.isNotBlank()) {
                            onReopenOrder(reopenReason.trim())
                            showReopenDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BydRose)
                ) {
                    Text("Confirmar Retrabalho", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReopenDialog = false }) {
                    Text("Cancelar", color = BydTextSecondary)
                }
            }
        )
    }
}
