package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ServiceOrder
import com.example.ui.theme.*

@Composable
fun ChatImportDialog(
    onDismiss: () -> Unit,
    onParseText: (String) -> List<ServiceOrder>,
    onApplyOrders: (List<ServiceOrder>) -> Unit
) {
    var rawText by remember {
        mutableStateOf(
            """🚗 ATUALIZAÇÃO DOS CARROS
🟢 PRÓXIMO SERVIÇO
• UHV5A46 — Téc. Júnior — @Eduarda Consultora
• PLX7C45 — Téc. Peterson — @Luiz Gustavo Consultor
🔵 EM SERVIÇO
• UHM7E09 — Téc. Tiago — @Enidja Santos Consultora
• RNE8B21 — Téc. Júnior — @Eduarda Consultora
🟡 AGUARDANDO LAVAGEM
• UHV3H69 — Téc. Peterson — @Eduarda Consultora"""
        )
    }

    val parsedPreview = remember(rawText) {
        onParseText(rawText)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BydSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Download, contentDescription = null, tint = BydAmber)
                Spacer(Modifier.width(8.dp))
                Text("Importar Atualização do Chat", color = BydTextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Cole o texto padrão do WhatsApp/Telegram. O sistema identifica automaticamente estágios, placas e responsáveis:",
                    color = BydTextSecondary,
                    fontSize = 12.sp
                )

                OutlinedTextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp),
                    textStyle = LocalTextStyle.current.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = BydTextPrimary
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BydCyan,
                        unfocusedBorderColor = BydBorder,
                        focusedContainerColor = BydSurfaceVariant,
                        unfocusedContainerColor = BydSurfaceVariant
                    )
                )

                // Parsed Preview Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "PRÉ-VISUALIZAÇÃO (${parsedPreview.size} CARROS IDENTIFICADOS)",
                        color = BydCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (parsedPreview.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Nenhum carro detectado. Verifique a formatação do texto.",
                            color = BydTextMuted,
                            fontSize = 11.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .heightIn(max = 180.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(parsedPreview) { item ->
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = BydSurfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "${item.plate} • ${item.vehicleModel}",
                                            color = BydTextPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Téc. ${item.technicianName} • @${item.consultantName}",
                                            color = BydTextSecondary,
                                            fontSize = 11.sp
                                        )
                                    }

                                    Surface(
                                        color = item.status.color.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = item.status.title,
                                            color = item.status.color,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onApplyOrders(parsedPreview)
                    onDismiss()
                },
                enabled = parsedPreview.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = BydAmber)
            ) {
                Text("Confirmar e Sincronizar", color = BydDarkBg, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = BydTextSecondary)
            }
        }
    )
}
