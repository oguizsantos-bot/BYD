package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SampleData
import com.example.model.Role
import com.example.model.User
import com.example.ui.theme.*

@Composable
fun RankingScreen(
    users: List<User>,
    modifier: Modifier = Modifier
) {
    var selectedRoleTab by remember { mutableStateOf(Role.TECHNICIAN) }
    var selectedPeriod by remember { mutableStateOf("Semana") }

    val rankedUsers = remember(users, selectedRoleTab) {
        users
            .filter { it.role == selectedRoleTab }
            .sortedByDescending { it.points }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BydDarkBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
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
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = BydAmber, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "RANKING & GAMIFICAÇÃO",
                                    color = BydTextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                )
                            }
                            Text(
                                "Pontuação por agilidade na entrega e precisão sem retrabalho",
                                color = BydTextSecondary,
                                fontSize = 11.sp
                            )
                        }

                        // Period Pills
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("Hoje", "Semana", "Mês").forEach { period ->
                                val isSelected = selectedPeriod == period
                                Surface(
                                    onClick = { selectedPeriod = period },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) BydCyan else BydSurfaceVariant
                                ) {
                                    Text(
                                        text = period,
                                        color = if (isSelected) BydDarkBg else BydTextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Role Tabs: Técnicos vs Consultores
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { selectedRoleTab = Role.TECHNICIAN },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedRoleTab == Role.TECHNICIAN) BydBlue else BydSurfaceVariant,
                                contentColor = if (selectedRoleTab == Role.TECHNICIAN) Color.White else BydTextSecondary
                            )
                        ) {
                            Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Técnicos (${users.count { it.role == Role.TECHNICIAN }})", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { selectedRoleTab = Role.CONSULTANT },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedRoleTab == Role.CONSULTANT) BydEmerald else BydSurfaceVariant,
                                contentColor = if (selectedRoleTab == Role.CONSULTANT) Color.White else BydTextSecondary
                            )
                        ) {
                            Icon(Icons.Default.People, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Consultores (${users.count { it.role == Role.CONSULTANT }})", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Top 3 Podium
        if (rankedUsers.size >= 3) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    // 2nd Place (Silver)
                    PodiumColumn(
                        user = rankedUsers[1],
                        place = 2,
                        color = Color(0xFF94A3B8),
                        height = 110.dp,
                        modifier = Modifier.weight(1f)
                    )

                    // 1st Place (Gold)
                    PodiumColumn(
                        user = rankedUsers[0],
                        place = 1,
                        color = Color(0xFFFBBF24),
                        height = 140.dp,
                        modifier = Modifier.weight(1.1f)
                    )

                    // 3rd Place (Bronze)
                    PodiumColumn(
                        user = rankedUsers[2],
                        place = 3,
                        color = Color(0xFFD97706),
                        height = 90.dp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Leaderboard List
        item {
            Text(
                "CLASSIFICAÇÃO GERAL",
                color = BydTextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        itemsIndexed(rankedUsers) { index, user ->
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
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Position badge
                        Text(
                            text = "#${index + 1}",
                            color = when (index) {
                                0 -> Color(0xFFFBBF24)
                                1 -> Color(0xFF94A3B8)
                                2 -> Color(0xFFD97706)
                                else -> BydTextSecondary
                            },
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )

                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (user.role == Role.TECHNICIAN) BydBlue else BydEmerald
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(user.avatarInitials, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = user.name,
                                    color = BydTextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = BydSurfaceVariant
                                ) {
                                    Text(
                                        text = user.level,
                                        color = BydCyan,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${user.title} • 🔥 Sequência: ${user.streak}",
                                color = BydTextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    // Points pill
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${user.points} pts",
                            color = BydCyan,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "+120 pts hoje",
                            color = BydEmerald,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Achievements Section
        item {
            Spacer(Modifier.height(8.dp))
            Text(
                "MEDALHAS & CONQUISTAS DA EQUIPE",
                color = BydTextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        itemsIndexed(SampleData.achievements) { _, ach ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = BydSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (ach.unlocked) BydCyan.copy(alpha = 0.2f) else BydSurfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(ach.iconEmoji, fontSize = 20.sp)
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            ach.title,
                            color = if (ach.unlocked) BydTextPrimary else BydTextMuted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(ach.description, color = BydTextSecondary, fontSize = 11.sp)
                    }

                    if (ach.unlocked) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BydEmerald, modifier = Modifier.size(18.dp))
                    } else {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = BydTextMuted, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun PodiumColumn(
    user: User,
    place: Int,
    color: Color,
    height: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = user.name,
            color = BydTextPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Text(
            text = "${user.points} pts",
            color = BydCyan,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(color.copy(alpha = 0.4f), color.copy(alpha = 0.15f))
                    )
                )
                .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = when (place) {
                        1 -> "🥇 1º"
                        2 -> "🥈 2º"
                        else -> "🥉 3º"
                    },
                    color = color,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Nível ${user.level}",
                    color = BydTextSecondary,
                    fontSize = 9.sp
                )
            }
        }
    }
}
