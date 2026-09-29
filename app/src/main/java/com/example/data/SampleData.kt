package com.example.data

import com.example.model.*

object SampleData {

    val users = listOf(
        User("usr_admin", "Carlos Pátio", Role.ADMIN, "Gerente Geral", 1250, 8, "Mestre"),
        User("usr_tec_junior", "Júnior", Role.TECHNICIAN, "Téc. Especialista Blade", 940, 6, "Pro"),
        User("usr_tec_tiago", "Tiago", Role.TECHNICIAN, "Téc. Eletromecânico", 880, 5, "Pro"),
        User("usr_tec_peterson", "Peterson", Role.TECHNICIAN, "Téc. Diagnóstico EV", 1120, 7, "Mestre"),
        User("usr_con_eduarda", "Eduarda", Role.CONSULTANT, "Consultora Técnica", 1050, 9, "Mestre"),
        User("usr_con_enidja", "Enidja Santos", Role.CONSULTANT, "Consultora de Atendimento", 910, 6, "Pro"),
        User("usr_con_gustavo", "Luiz Gustavo", Role.CONSULTANT, "Consultor Pós-Venda", 820, 4, "Pro"),
        User("usr_lav_marcos", "Marcos Lavador", Role.WASHER, "Estética & Lavagem", 650, 3, "Aprendiz")
    )

    val bydModels = listOf(
        BydModelInfo("BYD Dolphin Mini", "Hatch Elétrico", "Blade Battery 38 kWh"),
        BydModelInfo("BYD Dolphin", "Hatch Elétrico", "Blade Battery 44.9 kWh"),
        BydModelInfo("BYD Song Plus", "SUV Híbrido DM-i", "Super Híbrido 18.3 kWh"),
        BydModelInfo("BYD Yuan Plus", "SUV Elétrico", "Blade Battery 60.5 kWh"),
        BydModelInfo("BYD Seal", "Sedan Esportivo", "Blade Battery 82.5 kWh"),
        BydModelInfo("BYD Han EV", "Sedan Executivo", "Blade Battery 85.4 kWh")
    )

    val serviceTypes = listOf(
        ServiceTypeItem("srv_rev20k", "Revisão Periódica 20.000 km", 45),
        ServiceTypeItem("srv_diag", "Diagnóstico Bateria Blade", 60),
        ServiceTypeItem("srv_alinh", "Alinhamento & Balanceamento 3D", 40),
        ServiceTypeItem("srv_dilink", "Atualização DiLink & OTA", 30),
        ServiceTypeItem("srv_lav", "Lavagem Ecológica Premium", 30),
        ServiceTypeItem("srv_rec", "Recall Técnico BYD", 75)
    )

    val quickReplies = listOf(
        "Peça chegou no estoque ✅",
        "Aguardando aprovação do cliente ⏳",
        "Pronto para lavagem 🧼",
        "Precisa de orçamento adicional 📝",
        "Bateria Blade carregada em 100% ⚡",
        "Veículo liberado para retirada 🚗"
    )

    fun initialServiceOrders(): List<ServiceOrder> {
        val now = System.currentTimeMillis()
        val min = 60 * 1000L

        return listOf(
            ServiceOrder(
                id = "OS-101",
                plate = "UHV5A46",
                vehicleModel = "BYD Dolphin Mini",
                color = "Branco Spindrift",
                serviceType = "Revisão Periódica 20.000 km",
                description = "Revisão padrão, inspeção de pastilhas e teste da Bateria Blade.",
                priority = Priority.NORMAL,
                consultantId = "usr_con_eduarda",
                consultantName = "Eduarda",
                technicianId = "usr_tec_junior",
                technicianName = "Júnior",
                spotNumber = null,
                status = OSStatus.PROXIMO,
                createdAt = now - 90 * min,
                targetMinutes = 45
            ),
            ServiceOrder(
                id = "OS-102",
                plate = "UHM7E09",
                vehicleModel = "BYD Dolphin",
                color = "Azul Surf",
                serviceType = "Diagnóstico Bateria Blade",
                description = "Checagem do software de gerenciamento BMS e balanceamento de células.",
                priority = Priority.ALTA,
                consultantId = "usr_con_enidja",
                consultantName = "Enidja Santos",
                technicianId = "usr_tec_tiago",
                technicianName = "Tiago",
                spotNumber = 1,
                status = OSStatus.EM_SERVICO,
                createdAt = now - 120 * min,
                serviceStartedAt = now - 25 * min,
                targetMinutes = 60
            ),
            ServiceOrder(
                id = "OS-103",
                plate = "UHV3H69",
                vehicleModel = "BYD Song Plus",
                color = "Cinza Time",
                serviceType = "Revisão Periódica 20.000 km",
                description = "Revisão motor elétrico + 1.5L DM-i, troca de fluídos e filtros.",
                priority = Priority.NORMAL,
                consultantId = "usr_con_eduarda",
                consultantName = "Eduarda",
                technicianId = "usr_tec_peterson",
                technicianName = "Peterson",
                spotNumber = 2,
                status = OSStatus.AGUARDANDO_LAVAGEM,
                createdAt = now - 180 * min,
                serviceStartedAt = now - 75 * min,
                targetMinutes = 45
            ),
            ServiceOrder(
                id = "OS-104",
                plate = "RNE8B21",
                vehicleModel = "BYD Yuan Plus",
                color = "Azul Sky",
                serviceType = "Alinhamento & Balanceamento 3D",
                description = "Cliente relatou leve vibração a 110 km/h na rodovia.",
                priority = Priority.NORMAL,
                consultantId = "usr_con_gustavo",
                consultantName = "Luiz Gustavo",
                technicianId = "usr_tec_tiago",
                technicianName = "Tiago",
                spotNumber = 3,
                status = OSStatus.EM_SERVICO,
                createdAt = now - 110 * min,
                serviceStartedAt = now - 35 * min,
                targetMinutes = 40
            ),
            ServiceOrder(
                id = "OS-105",
                plate = "BYD4E22",
                vehicleModel = "BYD Seal",
                color = "Preto Atlantis",
                serviceType = "Lavagem Ecológica Premium",
                description = "Lavagem detalhada com cera protetora e aspiração completa.",
                priority = Priority.NORMAL,
                consultantId = "usr_con_enidja",
                consultantName = "Enidja Santos",
                technicianId = "usr_tec_junior",
                technicianName = "Júnior",
                washerName = "Marcos Lavador",
                spotNumber = 4,
                status = OSStatus.EM_LAVAGEM,
                createdAt = now - 150 * min,
                serviceStartedAt = now - 90 * min,
                washStartedAt = now - 15 * min,
                targetMinutes = 30
            ),
            ServiceOrder(
                id = "OS-106",
                plate = "BRA2E19",
                vehicleModel = "BYD Dolphin Mini",
                color = "Amarelo Sprout",
                serviceType = "Atualização DiLink & OTA",
                description = "Upgrade da central multimídia para versão 2.4 com suporte nativo Waze.",
                priority = Priority.NORMAL,
                consultantId = "usr_con_gustavo",
                consultantName = "Luiz Gustavo",
                technicianId = "usr_tec_peterson",
                technicianName = "Peterson",
                spotNumber = null,
                status = OSStatus.PROXIMO,
                createdAt = now - 60 * min,
                targetMinutes = 30
            ),
            ServiceOrder(
                id = "OS-107",
                plate = "MER9A33",
                vehicleModel = "BYD Song Plus",
                color = "Prata Emperor",
                serviceType = "Revisão Periódica 20.000 km",
                description = "Checagem completa e calibração das câmeras 360 e radar ADAS.",
                priority = Priority.NORMAL,
                consultantId = "usr_con_eduarda",
                consultantName = "Eduarda",
                technicianId = "usr_tec_junior",
                technicianName = "Júnior",
                spotNumber = null,
                status = OSStatus.EM_SERVICO,
                createdAt = now - 95 * min,
                serviceStartedAt = now - 40 * min,
                targetMinutes = 45
            ),
            ServiceOrder(
                id = "OS-108",
                plate = "KXZ1F88",
                vehicleModel = "BYD Han EV",
                color = "Cinza Emperor",
                serviceType = "Recall Técnico BYD",
                description = "Substituição preventiva do chicote de alta tensão dianteiro.",
                priority = Priority.URGENTE,
                consultantId = "usr_con_gustavo",
                consultantName = "Luiz Gustavo",
                technicianId = "usr_tec_tiago",
                technicianName = "Tiago",
                washerName = "Marcos Lavador",
                spotNumber = null,
                status = OSStatus.PRONTO,
                createdAt = now - 240 * min,
                serviceStartedAt = now - 180 * min,
                washStartedAt = now - 50 * min,
                readyAt = now - 10 * min,
                targetMinutes = 75
            ),
            ServiceOrder(
                id = "OS-109",
                plate = "JHG4D12",
                vehicleModel = "BYD Dolphin",
                color = "Rosa Afterglow",
                serviceType = "Revisão Periódica 20.000 km",
                description = "Veículo já retirado e faturado pelo cliente.",
                priority = Priority.NORMAL,
                consultantId = "usr_con_enidja",
                consultantName = "Enidja Santos",
                technicianId = "usr_tec_peterson",
                technicianName = "Peterson",
                spotNumber = null,
                status = OSStatus.ENTREGUE,
                createdAt = now - 360 * min,
                serviceStartedAt = now - 300 * min,
                readyAt = now - 120 * min,
                deliveredAt = now - 30 * min,
                targetMinutes = 45
            ),
            ServiceOrder(
                id = "OS-110",
                plate = "PLX7C45",
                vehicleModel = "BYD Dolphin Mini",
                color = "Verde Apricot",
                serviceType = "Alinhamento & Balanceamento 3D",
                description = "Aguardando entrada no box após entrega do cliente.",
                priority = Priority.NORMAL,
                consultantId = "usr_con_eduarda",
                consultantName = "Eduarda",
                technicianId = "usr_tec_junior",
                technicianName = "Júnior",
                spotNumber = null,
                status = OSStatus.PROXIMO,
                createdAt = now - 20 * min,
                targetMinutes = 40
            )
        )
    }

    fun initialChatMessages(): List<ChatMessage> {
        val now = System.currentTimeMillis()
        val min = 60 * 1000L

        return listOf(
            ChatMessage("msg_1", "OS-102", "usr_con_enidja", "Enidja Santos", Role.CONSULTANT, "Tiago, o cliente perguntou se o teste de autonomia da bateria já começou.", now - 20 * min),
            ChatMessage("msg_2", "OS-102", "usr_tec_tiago", "Tiago", Role.TECHNICIAN, "Sim, Enidja! Diagnóstico da Bateria Blade rodando. Células todas balanceadas a 100%.", now - 15 * min),
            ChatMessage("msg_3", "OS-103", "usr_tec_peterson", "Peterson", Role.TECHNICIAN, "Pronto para lavagem 🧼", now - 25 * min, true),
            ChatMessage("msg_4", "OS-103", "usr_con_eduarda", "Eduarda", Role.CONSULTANT, "Marcos já foi avisado para assumir o Song Plus na Vaga 2.", now - 20 * min),
            ChatMessage("msg_5", "OS-105", "usr_lav_marcos", "Marcos Lavador", Role.WASHER, "Seal preto entrando na lavagem com cera de carnaúba.", now - 10 * min)
        )
    }

    val achievements = listOf(
        Achievement("ach_1", "Guardião da Blade", "Concluiu 10 revisões elétricas no prazo", "⚡", true),
        Achievement("ach_2", "Velocidade Pura", "Entregou 5 carros antes do tempo estimado", "⏱️", true),
        Achievement("ach_3", "Zero Retrabalho", "30 dias sem reabertura de OS", "🛡️", true),
        Achievement("ach_4", "Pátio Impecável", "Manteve 100% de ocupação organizada", "🏆", false),
        Achievement("ach_5", "Mestre DiLink", "Completou 15 atualizações de software OTA", "📡", true)
    )
}
