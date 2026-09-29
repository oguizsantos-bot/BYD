package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SampleData
import com.example.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class BydPatioViewModel : ViewModel() {

    private val _users = MutableStateFlow(SampleData.users)
    val users: StateFlow<List<User>> = _users.asStateFlow()

    private val _currentUser = MutableStateFlow(SampleData.users.first { it.role == Role.ADMIN })
    val currentUser: StateFlow<User> = _currentUser.asStateFlow()

    private val _serviceOrders = MutableStateFlow(SampleData.initialServiceOrders())
    val serviceOrders: StateFlow<List<ServiceOrder>> = _serviceOrders.asStateFlow()

    private val _chatMessages = MutableStateFlow(SampleData.initialChatMessages())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _auditLogs = MutableStateFlow<List<AuditLog>>(emptyList())
    val auditLogs: StateFlow<List<AuditLog>> = _auditLogs.asStateFlow()

    private val _scoringRule = MutableStateFlow(ScoringRule())
    val scoringRule: StateFlow<ScoringRule> = _scoringRule.asStateFlow()

    private val _celebrationEvent = MutableSharedFlow<String>()
    val celebrationEvent: SharedFlow<String> = _celebrationEvent.asSharedFlow()

    // Filters
    val searchQuery = MutableStateFlow("")
    val filterTechnicianId = MutableStateFlow<String?>(null)
    val filterConsultantId = MutableStateFlow<String?>(null)
    val filterPriority = MutableStateFlow<Priority?>(null)

    // Derived Parking Spots 1..4
    val parkingSpots: StateFlow<List<ParkingSpot>> = _serviceOrders.map { orders ->
        (1..4).map { spotNum ->
            val orderInSpot = orders.firstOrNull { it.spotNumber == spotNum && it.status != OSStatus.ENTREGUE }
            ParkingSpot(
                number = spotNum,
                occupiedOsId = orderInSpot?.id,
                occupiedPlate = orderInSpot?.plate,
                occupiedModel = orderInSpot?.vehicleModel,
                technicianName = orderInSpot?.technicianName,
                status = orderInSpot?.status,
                assignedAt = orderInSpot?.serviceStartedAt ?: orderInSpot?.createdAt
            )
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, (1..4).map { ParkingSpot(it) })

    init {
        logAudit("Sistema", "Inicialização", "Pátio BYD iniciado com 10 OS ativas e 4 vagas monitoradas.")
    }

    fun switchUser(user: User) {
        _currentUser.value = user
        logAudit(user.name, "Troca de Sessão", "Perfil alternado para ${user.role.label}")
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setFilterTechnician(id: String?) {
        filterTechnicianId.value = id
    }

    fun setFilterConsultant(id: String?) {
        filterConsultantId.value = id
    }

    fun setFilterPriority(priority: Priority?) {
        filterPriority.value = priority
    }

    fun clearFilters() {
        searchQuery.value = ""
        filterTechnicianId.value = null
        filterConsultantId.value = null
        filterPriority.value = null
    }

    fun canUserAdvance(os: ServiceOrder, user: User): Boolean {
        if (user.role == Role.ADMIN) return true
        return when (os.status) {
            OSStatus.PROXIMO -> user.role == Role.TECHNICIAN && (user.id == os.technicianId || user.role == Role.ADMIN)
            OSStatus.EM_SERVICO -> user.role == Role.TECHNICIAN && (user.id == os.technicianId || user.role == Role.ADMIN)
            OSStatus.AGUARDANDO_LAVAGEM -> user.role == Role.WASHER || user.role == Role.TECHNICIAN || user.role == Role.ADMIN
            OSStatus.EM_LAVAGEM -> user.role == Role.WASHER || user.role == Role.TECHNICIAN || user.role == Role.ADMIN
            OSStatus.PRONTO -> user.role == Role.CONSULTANT || user.role == Role.ADMIN
            OSStatus.ENTREGUE -> false
        }
    }

    fun advanceStage(osId: String, directToReady: Boolean = false) {
        val currentOrders = _serviceOrders.value.toMutableList()
        val index = currentOrders.indexOfFirst { it.id == osId }
        if (index == -1) return

        val os = currentOrders[index]
        val user = _currentUser.value

        val next = if (directToReady && os.status == OSStatus.AGUARDANDO_LAVAGEM) {
            OSStatus.PRONTO
        } else {
            os.status.nextStatus() ?: return
        }

        val now = System.currentTimeMillis()
        var updatedSpot = os.spotNumber
        var washer = os.washerName

        if (next == OSStatus.EM_LAVAGEM && user.role == Role.WASHER) {
            washer = user.name
        }

        // If moving to delivered, free the parking spot
        if (next == OSStatus.ENTREGUE) {
            updatedSpot = null
        } else if (os.spotNumber == null && (next == OSStatus.EM_SERVICO || next == OSStatus.AGUARDANDO_LAVAGEM)) {
            // Try to assign next free spot if available
            val occupiedSpots = currentOrders.mapNotNull { it.spotNumber }.toSet()
            val freeSpot = (1..4).firstOrNull { it !in occupiedSpots }
            if (freeSpot != null) {
                updatedSpot = freeSpot
            }
        }

        val updatedOrder = os.copy(
            status = next,
            washerName = washer,
            spotNumber = updatedSpot,
            serviceStartedAt = if (next == OSStatus.EM_SERVICO && os.serviceStartedAt == null) now else os.serviceStartedAt,
            washStartedAt = if (next == OSStatus.EM_LAVAGEM && os.washStartedAt == null) now else os.washStartedAt,
            readyAt = if (next == OSStatus.PRONTO && os.readyAt == null) now else os.readyAt,
            deliveredAt = if (next == OSStatus.ENTREGUE && os.deliveredAt == null) now else os.deliveredAt
        )

        currentOrders[index] = updatedOrder
        _serviceOrders.value = currentOrders

        // Gamification awards
        awardPointsForTransition(updatedOrder, next, user)

        logAudit(
            user.name,
            "Transição de OS",
            "${os.plate} (${os.vehicleModel}) avançou de ${os.status.title} para ${next.title}"
        )
    }

    private fun awardPointsForTransition(order: ServiceOrder, newStatus: OSStatus, actor: User) {
        val rules = _scoringRule.value
        var earnedPoints = 0
        var celebrationMsg = ""

        if (newStatus == OSStatus.AGUARDANDO_LAVAGEM || newStatus == OSStatus.PRONTO) {
            // Reward technician
            earnedPoints += rules.basePointsTech
            val durationMinutes = if (order.serviceStartedAt != null) {
                ((System.currentTimeMillis() - order.serviceStartedAt) / 60000).toInt()
            } else 0

            if (durationMinutes > 0 && durationMinutes <= order.targetMinutes) {
                val earlyMinutes = order.targetMinutes - durationMinutes
                val earlyBonus = earlyMinutes * rules.bonusPerMinuteEarly
                earnedPoints += earlyBonus
                celebrationMsg = "+${earnedPoints} pts para ${order.technicianName}! Concluído em ${durationMinutes} min (Meta: ${order.targetMinutes} min) ⚡"
            } else {
                celebrationMsg = "+${earnedPoints} pts para ${order.technicianName}! Serviço concluído."
            }

            updateUserPoints(order.technicianId, earnedPoints, increaseStreak = true)
        } else if (newStatus == OSStatus.ENTREGUE) {
            // Reward consultant
            earnedPoints += rules.basePointsConsultant + rules.consultantOnTimeBonus
            celebrationMsg = "🎉 Veículo ${order.plate} ENTREGUE! +${earnedPoints} pts para ${order.consultantName}!"
            updateUserPoints(order.consultantId, earnedPoints, increaseStreak = true)
        }

        if (celebrationMsg.isNotEmpty()) {
            viewModelScope.launch {
                _celebrationEvent.emit(celebrationMsg)
            }
        }
    }

    private fun updateUserPoints(userId: String, pointsDelta: Int, increaseStreak: Boolean) {
        _users.value = _users.value.map { u ->
            if (u.id == userId) {
                val newPoints = (u.points + pointsDelta).coerceAtLeast(0)
                val newStreak = if (increaseStreak) u.streak + 1 else u.streak
                val newLevel = when {
                    newPoints >= 1000 -> "Mestre"
                    newPoints >= 600 -> "Pro"
                    else -> "Aprendiz"
                }
                u.copy(points = newPoints, streak = newStreak, level = newLevel)
            } else u
        }
    }

    fun reopenOrder(osId: String, reason: String) {
        val currentOrders = _serviceOrders.value.toMutableList()
        val index = currentOrders.indexOfFirst { it.id == osId }
        if (index == -1) return

        val os = currentOrders[index]
        val user = _currentUser.value

        val updated = os.copy(
            status = OSStatus.EM_SERVICO,
            isRework = true,
            reworkReason = reason,
            notes = if (os.notes.isEmpty()) "Retrabalho: $reason" else "${os.notes}\n[Retrabalho]: $reason"
        )
        currentOrders[index] = updated
        _serviceOrders.value = currentOrders

        // Penalty for rework
        val penalty = _scoringRule.value.reworkPenalty
        updateUserPoints(os.technicianId, penalty, increaseStreak = false)

        logAudit(user.name, "Reabertura / Retrabalho", "${os.plate} reaberto: $reason ($penalty pts)")
        viewModelScope.launch {
            _celebrationEvent.emit("⚠️ Retrabalho registrado para ${os.plate}: $reason")
        }
    }

    fun assignSpot(spotNumber: Int, osId: String) {
        val currentOrders = _serviceOrders.value.toMutableList()
        // If another order is in this spot, unassign it
        val previousInSpotIdx = currentOrders.indexOfFirst { it.spotNumber == spotNumber }
        if (previousInSpotIdx != -1) {
            currentOrders[previousInSpotIdx] = currentOrders[previousInSpotIdx].copy(spotNumber = null)
        }

        val targetIdx = currentOrders.indexOfFirst { it.id == osId }
        if (targetIdx != -1) {
            currentOrders[targetIdx] = currentOrders[targetIdx].copy(spotNumber = spotNumber)
        }
        _serviceOrders.value = currentOrders

        logAudit(_currentUser.value.name, "Alocação de Pátio", "Vaga $spotNumber atribuída para OS $osId")
    }

    fun releaseSpot(spotNumber: Int) {
        val currentOrders = _serviceOrders.value.toMutableList()
        val targetIdx = currentOrders.indexOfFirst { it.spotNumber == spotNumber }
        if (targetIdx != -1) {
            val plate = currentOrders[targetIdx].plate
            currentOrders[targetIdx] = currentOrders[targetIdx].copy(spotNumber = null)
            _serviceOrders.value = currentOrders
            logAudit(_currentUser.value.name, "Liberação de Vaga", "Vaga $spotNumber liberada ($plate foi para a fila)")
        }
    }

    fun swapSpots(spotA: Int, spotB: Int) {
        val currentOrders = _serviceOrders.value.toMutableList()
        val idxA = currentOrders.indexOfFirst { it.spotNumber == spotA }
        val idxB = currentOrders.indexOfFirst { it.spotNumber == spotB }

        if (idxA != -1) currentOrders[idxA] = currentOrders[idxA].copy(spotNumber = spotB)
        if (idxB != -1) currentOrders[idxB] = currentOrders[idxB].copy(spotNumber = spotA)

        _serviceOrders.value = currentOrders
        logAudit(_currentUser.value.name, "Troca de Vagas", "Vagas $spotA e $spotB trocadas")
    }

    fun createOrder(
        plate: String,
        vehicleModel: String,
        color: String,
        serviceType: String,
        description: String,
        priority: Priority,
        consultant: User,
        technician: User,
        spotNumber: Int?,
        targetMinutes: Int
    ) {
        val cleanPlate = plate.trim().uppercase()
        val newOrder = ServiceOrder(
            id = "OS-${(100..999).random()}",
            plate = cleanPlate,
            vehicleModel = vehicleModel,
            color = color,
            serviceType = serviceType,
            description = description,
            priority = priority,
            consultantId = consultant.id,
            consultantName = consultant.name,
            technicianId = technician.id,
            technicianName = technician.name,
            spotNumber = spotNumber,
            status = OSStatus.PROXIMO,
            targetMinutes = targetMinutes
        )

        _serviceOrders.value = listOf(newOrder) + _serviceOrders.value
        logAudit(_currentUser.value.name, "Nova OS", "Cadastrada OS ${newOrder.id} para $cleanPlate ($vehicleModel)")
    }

    fun sendChatMessage(osId: String, text: String, isQuickReply: Boolean = false) {
        val user = _currentUser.value
        val msg = ChatMessage(
            id = "msg_${UUID.randomUUID()}",
            osId = osId,
            senderId = user.id,
            senderName = user.name,
            senderRole = user.role,
            text = text,
            isQuickReply = isQuickReply
        )
        _chatMessages.value = _chatMessages.value + msg
    }

    // WhatsApp / Chat Summary Generator (Exact format required by prompt)
    fun generateChatSummary(): String {
        val orders = _serviceOrders.value.filter { it.status != OSStatus.ENTREGUE }
        val proximo = orders.filter { it.status == OSStatus.PROXIMO }
        val emServico = orders.filter { it.status == OSStatus.EM_SERVICO }
        val aguardandoLavagem = orders.filter { it.status == OSStatus.AGUARDANDO_LAVAGEM || it.status == OSStatus.EM_LAVAGEM }
        val pronto = orders.filter { it.status == OSStatus.PRONTO }

        val sb = StringBuilder()
        sb.appendLine("🚗 ATUALIZAÇÃO DOS CARROS")

        if (proximo.isNotEmpty()) {
            sb.appendLine("🟢 PRÓXIMO SERVIÇO")
            proximo.forEach { os ->
                sb.appendLine("• ${os.plate} — Téc. ${os.technicianName} — @${os.consultantName} Consultor(a)")
            }
        }

        if (emServico.isNotEmpty()) {
            sb.appendLine("🔵 EM SERVIÇO")
            emServico.forEach { os ->
                val spotTag = os.spotNumber?.let { " [Vaga $it]" } ?: ""
                sb.appendLine("• ${os.plate} — Téc. ${os.technicianName} — @${os.consultantName} Consultor(a)$spotTag")
            }
        }

        if (aguardandoLavagem.isNotEmpty()) {
            sb.appendLine("🟡 AGUARDANDO LAVAGEM")
            aguardandoLavagem.forEach { os ->
                sb.appendLine("• ${os.plate} — Téc. ${os.technicianName} — @${os.consultantName} Consultor(a)")
            }
        }

        if (pronto.isNotEmpty()) {
            sb.appendLine("✅ PRONTO")
            pronto.forEach { os ->
                sb.appendLine("• ${os.plate} — Téc. ${os.technicianName} — @${os.consultantName} Consultor(a)")
            }
        }

        sb.appendLine("Total: ${orders.size} carros")
        sb.append("🟢 Próximo serviço: ${proximo.size} | 🔵 Em serviço: ${emServico.size} | 🟡 Aguardando lavagem: ${aguardandoLavagem.size}")
        if (pronto.isNotEmpty()) {
            sb.append(" | ✅ Pronto: ${pronto.size}")
        }

        return sb.toString()
    }

    // Parser to import chat text update into active OS
    fun parseChatText(text: String): List<ServiceOrder> {
        val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
        var currentStage = OSStatus.PROXIMO
        val importedOrders = mutableListOf<ServiceOrder>()

        val techUsers = _users.value.filter { it.role == Role.TECHNICIAN }
        val conUsers = _users.value.filter { it.role == Role.CONSULTANT }

        lines.forEach { line ->
            val upper = line.uppercase()
            when {
                upper.contains("PRÓXIMO SERVIÇO") || upper.contains("PROXIMO SERVICO") -> currentStage = OSStatus.PROXIMO
                upper.contains("EM SERVIÇO") || upper.contains("EM SERVICO") -> currentStage = OSStatus.EM_SERVICO
                upper.contains("AGUARDANDO LAVAGEM") -> currentStage = OSStatus.AGUARDANDO_LAVAGEM
                upper.contains("EM LAVAGEM") -> currentStage = OSStatus.EM_LAVAGEM
                upper.contains("PRONTO") -> currentStage = OSStatus.PRONTO
                upper.contains("ENTREGUE") -> currentStage = OSStatus.ENTREGUE
                line.startsWith("•") || line.startsWith("-") || line.contains("—") -> {
                    // Example format: • UHV5A46 — Téc. Júnior — @Eduarda Consultora
                    val parts = line.replace("•", "").replace("-", "").split("—", "-")
                    if (parts.isNotEmpty()) {
                        val plate = parts[0].trim().filter { it.isLetterOrDigit() }.uppercase()
                        if (plate.length in 7..8) {
                            val techPart = parts.getOrNull(1)?.replace("Téc.", "")?.replace("Técnico", "")?.trim() ?: "Júnior"
                            val conPart = parts.getOrNull(2)?.replace("@", "")?.replace("Consultora", "")?.replace("Consultor", "")?.trim() ?: "Eduarda"

                            val matchedTech = techUsers.firstOrNull { it.name.contains(techPart, ignoreCase = true) } ?: techUsers.first()
                            val matchedCon = conUsers.firstOrNull { it.name.contains(conPart, ignoreCase = true) } ?: conUsers.first()

                            // Guess model if known or pick Dolphin Mini
                            val model = when {
                                plate.startsWith("UH") -> "BYD Dolphin Mini"
                                plate.startsWith("RN") -> "BYD Yuan Plus"
                                plate.startsWith("BY") -> "BYD Seal"
                                else -> "BYD Dolphin"
                            }

                            importedOrders.add(
                                ServiceOrder(
                                    id = "IMP-${(100..999).random()}",
                                    plate = plate,
                                    vehicleModel = model,
                                    color = "Branco Spindrift",
                                    serviceType = "Revisão Periódica 20.000 km",
                                    consultantId = matchedCon.id,
                                    consultantName = matchedCon.name,
                                    technicianId = matchedTech.id,
                                    technicianName = matchedTech.name,
                                    status = currentStage,
                                    targetMinutes = 45
                                )
                            )
                        }
                    }
                }
            }
        }
        return importedOrders
    }

    fun applyImportedOrders(orders: List<ServiceOrder>) {
        if (orders.isEmpty()) return
        val current = _serviceOrders.value.toMutableList()
        orders.forEach { imported ->
            val existingIdx = current.indexOfFirst { it.plate.equals(imported.plate, ignoreCase = true) }
            if (existingIdx != -1) {
                // Update stage
                current[existingIdx] = current[existingIdx].copy(
                    status = imported.status,
                    technicianName = imported.technicianName,
                    consultantName = imported.consultantName
                )
            } else {
                current.add(0, imported)
            }
        }
        _serviceOrders.value = current
        logAudit(_currentUser.value.name, "Importação de Chat", "${orders.size} carros sincronizados via importação.")
    }

    private fun logAudit(actor: String, action: String, details: String) {
        val log = AuditLog(
            id = "aud_${System.currentTimeMillis()}",
            timestamp = System.currentTimeMillis(),
            actorName = actor,
            action = action,
            details = details
        )
        _auditLogs.value = listOf(log) + _auditLogs.value.take(49)
    }
}
