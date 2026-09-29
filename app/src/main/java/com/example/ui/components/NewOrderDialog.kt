package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.data.SampleData
import com.example.model.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewOrderDialog(
    users: List<User>,
    onDismiss: () -> Unit,
    onCreate: (
        plate: String,
        model: String,
        color: String,
        service: String,
        description: String,
        priority: Priority,
        consultant: User,
        technician: User,
        spot: Int?,
        targetMinutes: Int
    ) -> Unit
) {
    val consultants = users.filter { it.role == Role.CONSULTANT }
    val technicians = users.filter { it.role == Role.TECHNICIAN }

    var plate by remember { mutableStateOf("") }
    var selectedModel by remember { mutableStateOf(SampleData.bydModels.first().name) }
    var selectedService by remember { mutableStateOf(SampleData.serviceTypes.first()) }
    var selectedConsultant by remember { mutableStateOf(consultants.firstOrNull() ?: users.first()) }
    var selectedTechnician by remember { mutableStateOf(technicians.firstOrNull() ?: users.first()) }

    // Extras
    var showExtras by remember { mutableStateOf(false) }
    var color by remember { mutableStateOf("Branco Spindrift") }
    var description by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf(Priority.NORMAL) }
    var selectedSpot by remember { mutableStateOf<Int?>(null) } // null = Auto/Fila

    var errorMessage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BydSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = BydCyan)
                Spacer(Modifier.width(8.dp))
                Text("Nova Ordem de Serviço (OS)", color = BydTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Placa (Obrigatório)
                OutlinedTextField(
                    value = plate,
                    onValueChange = {
                        if (it.length <= 8) plate = it.uppercase().filter { c -> c.isLetterOrDigit() }
                    },
                    label = { Text("1. Placa do Veículo *", color = BydTextSecondary) },
                    placeholder = { Text("Ex: UHV5A46 ou ABC1234", color = BydTextMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BydCyan,
                        unfocusedBorderColor = BydBorder,
                        focusedTextColor = BydTextPrimary,
                        unfocusedTextColor = BydTextPrimary
                    )
                )

                // 2. Modelo BYD (Obrigatório)
                Text("2. Modelo BYD *", color = BydTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SampleData.bydModels.forEach { model ->
                        val isSelected = selectedModel == model.name
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedModel = model.name },
                            label = { Text(model.name, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BydCyan,
                                selectedLabelColor = BydDarkBg,
                                containerColor = BydSurfaceVariant,
                                labelColor = BydTextPrimary
                            )
                        )
                    }
                }

                // 3. Tipo de Serviço (Obrigatório)
                Text("3. Tipo de Serviço & Meta *", color = BydTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SampleData.serviceTypes.forEach { srv ->
                        val isSelected = selectedService.id == srv.id
                        Surface(
                            onClick = { selectedService = srv },
                            shape = RoundedCornerShape(6.dp),
                            color = if (isSelected) BydCyan.copy(alpha = 0.2f) else BydSurfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = srv.name,
                                    color = if (isSelected) BydCyan else BydTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                                Text(
                                    text = "${srv.defaultMinutes} min",
                                    color = BydTextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                // 4. Consultor Responsável (Obrigatório)
                Text("4. Consultor(a) Responsável *", color = BydTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    consultants.forEach { con ->
                        val isSelected = selectedConsultant.id == con.id
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedConsultant = con },
                            label = { Text(con.name, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BydEmerald,
                                selectedLabelColor = Color.White,
                                containerColor = BydSurfaceVariant,
                                labelColor = BydTextPrimary
                            )
                        )
                    }
                }

                // 5. Técnico Responsável (Obrigatório)
                Text("5. Técnico Especialista *", color = BydTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    technicians.forEach { tec ->
                        val isSelected = selectedTechnician.id == tec.id
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedTechnician = tec },
                            label = { Text("Téc. ${tec.name}", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BydBlue,
                                selectedLabelColor = Color.White,
                                containerColor = BydSurfaceVariant,
                                labelColor = BydTextPrimary
                            )
                        )
                    }
                }

                // Collapsible Extras (Cor, Prioridade, Observação, Vaga inicial)
                TextButton(
                    onClick = { showExtras = !showExtras },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (showExtras) "▲ Recolher Campos Opcionais" else "▼ Mais Opções (Cor, Prioridade, Vaga...)",
                        color = BydCyan,
                        fontSize = 12.sp
                    )
                }

                AnimatedVisibility(visible = showExtras) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = color,
                            onValueChange = { color = it },
                            label = { Text("Cor do Veículo", color = BydTextSecondary) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BydCyan,
                                unfocusedBorderColor = BydBorder,
                                focusedTextColor = BydTextPrimary,
                                unfocusedTextColor = BydTextPrimary
                            )
                        )

                        Text("Prioridade", color = BydTextSecondary, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Priority.values().forEach { pri ->
                                FilterChip(
                                    selected = selectedPriority == pri,
                                    onClick = { selectedPriority = pri },
                                    label = { Text(pri.label, fontSize = 11.sp) }
                                )
                            }
                        }

                        Text("Vaga Inicial do Pátio", color = BydTextSecondary, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = selectedSpot == null,
                                onClick = { selectedSpot = null },
                                label = { Text("Fila / Fora", fontSize = 11.sp) }
                            )
                            (1..4).forEach { spotNum ->
                                FilterChip(
                                    selected = selectedSpot == spotNum,
                                    onClick = { selectedSpot = spotNum },
                                    label = { Text("Vaga $spotNum", fontSize = 11.sp) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Observações Técnicas", color = BydTextSecondary) },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BydCyan,
                                unfocusedBorderColor = BydBorder,
                                focusedTextColor = BydTextPrimary,
                                unfocusedTextColor = BydTextPrimary
                            )
                        )
                    }
                }

                if (errorMessage.isNotEmpty()) {
                    Text(errorMessage, color = BydRose, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (plate.length < 7) {
                        errorMessage = "Informe uma placa válida com 7 caracteres."
                        return@Button
                    }
                    onCreate(
                        plate,
                        selectedModel,
                        color,
                        selectedService.name,
                        description,
                        selectedPriority,
                        selectedConsultant,
                        selectedTechnician,
                        selectedSpot,
                        selectedService.defaultMinutes
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = BydCyan)
            ) {
                Text("Cadastrar OS", color = BydDarkBg, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = BydTextSecondary)
            }
        }
    )
}
