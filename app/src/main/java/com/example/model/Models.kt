package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BydAmber
import com.example.ui.theme.BydBlue
import com.example.ui.theme.BydCyan
import com.example.ui.theme.BydEmerald
import com.example.ui.theme.BydPurple
import com.example.ui.theme.BydTeal

enum class Role(val label: String) {
    ADMIN("Administrador"),
    CONSULTANT("Consultor(a)"),
    TECHNICIAN("Técnico(a)"),
    WASHER("Lavador(a)")
}

data class User(
    val id: String,
    val name: String,
    val role: Role,
    val title: String,
    val points: Int = 0,
    val streak: Int = 0,
    val level: String = "Aprendiz", // "Aprendiz", "Pro", "Mestre"
    val avatarInitials: String = name.take(2).uppercase()
)

enum class OSStatus(
    val title: String,
    val emoji: String,
    val color: Color
) {
    PROXIMO("Próximo serviço", "🟢", BydEmerald),
    EM_SERVICO("Em serviço", "🔵", BydBlue),
    AGUARDANDO_LAVAGEM("Aguardando lavagem", "🟡", BydAmber),
    EM_LAVAGEM("Em lavagem", "🧼", BydCyan),
    PRONTO("Pronto", "✅", BydTeal),
    ENTREGUE("Entregue", "📦", BydPurple);

    fun nextStatus(): OSStatus? = when (this) {
        PROXIMO -> EM_SERVICO
        EM_SERVICO -> AGUARDANDO_LAVAGEM
        AGUARDANDO_LAVAGEM -> EM_LAVAGEM
        EM_LAVAGEM -> PRONTO
        PRONTO -> ENTREGUE
        ENTREGUE -> null
    }

    fun canDirectFinish(): OSStatus = when (this) {
        AGUARDANDO_LAVAGEM -> PRONTO // direct skip wash if not needed
        else -> nextStatus() ?: this
    }
}

enum class Priority(val label: String, val colorHex: Long) {
    NORMAL("Normal", 0xFF10B981),
    ALTA("Alta", 0xFFF59E0B),
    URGENTE("Urgente", 0xFFEF4444)
}

data class BydModelInfo(
    val name: String,
    val category: String,
    val powertrain: String
)

data class ServiceTypeItem(
    val id: String,
    val name: String,
    val defaultMinutes: Int
)

data class ServiceOrder(
    val id: String,
    val plate: String,
    val vehicleModel: String,
    val color: String,
    val serviceType: String,
    val description: String = "",
    val priority: Priority = Priority.NORMAL,
    val consultantId: String,
    val consultantName: String,
    val technicianId: String,
    val technicianName: String,
    val washerName: String? = null,
    val spotNumber: Int? = null, // 1..4 or null for "Fila / Fora do pátio"
    val status: OSStatus = OSStatus.PROXIMO,
    val createdAt: Long = System.currentTimeMillis(),
    val serviceStartedAt: Long? = null,
    val washStartedAt: Long? = null,
    val readyAt: Long? = null,
    val deliveredAt: Long? = null,
    val targetMinutes: Int = 60,
    val isRework: Boolean = false,
    val reworkReason: String? = null,
    val notes: String = ""
)

data class OSStatusHistory(
    val id: String,
    val osId: String,
    val fromStatus: OSStatus,
    val toStatus: OSStatus,
    val timestamp: Long,
    val userId: String,
    val userName: String,
    val note: String = ""
)

data class ChatMessage(
    val id: String,
    val osId: String,
    val senderId: String,
    val senderName: String,
    val senderRole: Role,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isQuickReply: Boolean = false
)

data class ParkingSpot(
    val number: Int, // 1..4
    val occupiedOsId: String? = null,
    val occupiedPlate: String? = null,
    val occupiedModel: String? = null,
    val technicianName: String? = null,
    val status: OSStatus? = null,
    val assignedAt: Long? = null
)

data class AuditLog(
    val id: String,
    val timestamp: Long = System.currentTimeMillis(),
    val actorName: String,
    val action: String,
    val details: String
)

data class ScoringRule(
    val basePointsTech: Int = 100,
    val bonusPerMinuteEarly: Int = 2,
    val streakBonusMultiplier: Int = 20,
    val reworkPenalty: Int = -80,
    val basePointsConsultant: Int = 80,
    val consultantOnTimeBonus: Int = 30
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val iconEmoji: String,
    val unlocked: Boolean = false
)
