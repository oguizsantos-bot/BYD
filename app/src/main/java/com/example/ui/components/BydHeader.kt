package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Role
import com.example.model.User
import com.example.ui.theme.*

@Composable
fun BydHeader(
    currentUser: User,
    allUsers: List<User>,
    onSwitchUser: (User) -> Unit,
    onOpenTvMode: () -> Unit,
    onCopyChatSummary: () -> String,
    onOpenImport: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboardManager = LocalClipboardManager.current
    var showUserPicker by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(BydSurface, BydDarkBg)
                )
            )
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Brand & App Title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // BYD Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                            )
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "BYD",
                        color = BydCyan,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif,
                        letterSpacing = 2.sp
                    )
                }

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "PÁTIO",
                            color = BydTextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(BydEmerald.copy(alpha = 0.2f))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "4 VAGAS",
                                color = BydEmerald,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Text(
                        text = "Oficina & Lavagem Inteligente",
                        color = BydTextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            // Actions & Profile
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // TV Mode button
                IconButton(
                    onClick = onOpenTvMode,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(BydSurfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tv,
                        contentDescription = "Modo TV",
                        tint = BydCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Copy Chat Summary Button
                IconButton(
                    onClick = {
                        val text = onCopyChatSummary()
                        clipboardManager.setText(AnnotatedString(text))
                        onShowToast("📋 Atualização do pátio copiada para o WhatsApp!")
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(BydSurfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Copiar resumo do chat",
                        tint = BydEmerald,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Import Chat Button
                IconButton(
                    onClick = onOpenImport,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(BydSurfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "Importar texto do chat",
                        tint = BydAmber,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Profile Selector Chip
                Surface(
                    onClick = { showUserPicker = true },
                    shape = RoundedCornerShape(20.dp),
                    color = BydSurfaceVariant,
                    modifier = Modifier.height(36.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(
                                    when (currentUser.role) {
                                        Role.ADMIN -> BydPurple
                                        Role.TECHNICIAN -> BydBlue
                                        Role.CONSULTANT -> BydEmerald
                                        Role.WASHER -> BydCyan
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentUser.avatarInitials,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = currentUser.name,
                            color = BydTextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "🔥 ${currentUser.streak}",
                            fontSize = 11.sp,
                            color = BydAmber
                        )
                    }
                }
            }
        }
    }

    // Role / User Switcher Dialog
    if (showUserPicker) {
        AlertDialog(
            onDismissRequest = { showUserPicker = false },
            containerColor = BydSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SwitchAccount, contentDescription = null, tint = BydCyan)
                    Spacer(Modifier.width(8.dp))
                    Text("Alternar Perfil (Simular RBAC)", color = BydTextPrimary, fontSize = 17.sp)
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Alterne entre consultores, técnicos e lavadores para testar permissões:",
                        color = BydTextSecondary,
                        fontSize = 12.sp
                    )

                    allUsers.forEach { user ->
                        val isSelected = user.id == currentUser.id
                        Surface(
                            onClick = {
                                onSwitchUser(user)
                                showUserPicker = false
                                onShowToast("Perfil ativo: ${user.name} (${user.role.label})")
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) BydCyan.copy(alpha = 0.15f) else BydSurfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when (user.role) {
                                                    Role.ADMIN -> BydPurple
                                                    Role.TECHNICIAN -> BydBlue
                                                    Role.CONSULTANT -> BydEmerald
                                                    Role.WASHER -> BydCyan
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            user.avatarInitials,
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Column {
                                        Text(
                                            user.name,
                                            color = if (isSelected) BydCyan else BydTextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            "${user.role.label} • ${user.level}",
                                            color = BydTextSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        "${user.points} pts",
                                        color = BydCyan,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    if (isSelected) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = BydCyan,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showUserPicker = false }) {
                    Text("Fechar", color = BydCyan)
                }
            }
        )
    }
}
