package com.example.data.repository

import com.example.data.local.AchievementEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatSessionEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.ProfileEntity
import com.example.data.local.SensixDao
import com.example.data.local.TrainingRecordEntity
import com.example.data.model.SensitivityProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SensixRepository(private val dao: SensixDao) {

    val profiles: Flow<List<SensitivityProfile>> =
        dao.observeProfiles().map { list -> list.map { it.toModel() } }

    val chatSessions: Flow<List<ChatSessionEntity>> = dao.observeChatSessions()
    val achievements: Flow<List<AchievementEntity>> = dao.observeAchievements()
    val notifications: Flow<List<NotificationEntity>> = dao.observeNotifications()
    val trainingRecords: Flow<List<TrainingRecordEntity>> = dao.observeTrainingRecords()

    fun observeMessages(sessionId: Long): Flow<List<ChatMessageEntity>> =
        dao.observeMessages(sessionId)

    suspend fun getMessagesOnce(sessionId: Long): List<ChatMessageEntity> =
        dao.getMessagesOnce(sessionId)

    suspend fun ensureSeedData() {
        val defaultAchievements = listOf(
            AchievementEntity("first_profile", "Primeiro Perfil", "Salve sua primeira sensibilidade personalizada.", "Sensi"),
            AchievementEntity("first_fav", "Estrela Neon", "Favorite um perfil de sensibilidade.", "Sensi"),
            AchievementEntity("ai_explorer", "Mente Ultra", "Envie sua primeira mensagem para a IA IUDI ULTRA.", "IA"),
            AchievementEntity("capa_rookie", "Mão Leve", "Complete uma sessão do Treino de Capa.", "Treino"),
            AchievementEntity("capa_master", "Rei do Capa", "Atinja 10 acertos ou mais no Treino de Capa.", "Treino"),
            AchievementEntity("reflex_fast", "Reflexo Relâmpago", "Reaja abaixo de 280 ms no Treino de Reflexo.", "Treino"),
            AchievementEntity("precision_sharp", "Mira Cirúrgica", "Faça 12 ou mais pontos no Treino de Precisão.", "Treino"),
            AchievementEntity("movement_pro", "Movimentação Insana", "Complete 5 sequências no Treino de Movimentação.", "Treino"),
            AchievementEntity("comparator_used", "Analista Pro", "Use o Comparador Pro para comparar dois perfis.", "Sensi"),
            AchievementEntity("hud_checked", "Arquiteto de HUD", "Avalie uma configuração no Analisador de HUD.", "HUD"),
            AchievementEntity("backup_saved", "Cofre Seguro", "Exporte ou salve um backup das suas configurações.", "Sistema"),
            AchievementEntity("custom_ultra", "Identidade Própria", "Personalize a paleta neon na Personalização Ultra.", "Sistema")
        )
        dao.insertAchievementsIgnore(defaultAchievements)

        val existingNotifs = dao.getAllProfilesOnce()
        if (existingNotifs.isEmpty()) {
            dao.insertProfile(
                ProfileEntity(
                    name = "IUDI Padrão Neon",
                    description = "Perfil equilibrado inicial para Rush e CS Rank.",
                    source = "AI Pro",
                    deviceType = "Intermediário",
                    playStyle = "Equilibrado",
                    general = 96,
                    redDot = 91,
                    scope2x = 83,
                    scope4x = 74,
                    awmScope = 54,
                    freeLook = 68,
                    dpi = 580,
                    fireButtonSize = 51,
                    isFavorite = true,
                    createdAt = System.currentTimeMillis() - 60000L
                )
            )
            dao.insertProfile(
                ProfileEntity(
                    name = "Full Rush SMG",
                    description = "Puxada rápida focada em MP40 e M1887.",
                    source = "Arma",
                    deviceType = "Avançado",
                    playStyle = "Rush",
                    general = 100,
                    redDot = 95,
                    scope2x = 85,
                    scope4x = 73,
                    awmScope = 50,
                    freeLook = 74,
                    dpi = 640,
                    fireButtonSize = 48,
                    isFavorite = false,
                    createdAt = System.currentTimeMillis() - 30000L
                )
            )
            dao.insertNotifications(
                listOf(
                    NotificationEntity(
                        title = "Bem-vindo ao IUDI SENSIX ULTRA AI 2.0",
                        message = "Todas as 20 ferramentas estão disponíveis localmente. Faça backup quando criar seus perfis!",
                        type = "update"
                    ),
                    NotificationEntity(
                        title = "Dica de DPI Segura",
                        message = "Sempre anote a menor largura (DPI) original do seu aparelho antes de testar valores novos.",
                        type = "tip"
                    ),
                    NotificationEntity(
                        title = "IA IUDI ULTRA — Status",
                        message = "A IA está em modo demonstração local. Ative o Firebase AI Logic no projeto para respostas Gemini ao vivo (requer internet).",
                        type = "update"
                    )
                )
            )
        }
    }

    suspend fun saveProfile(profile: SensitivityProfile): Long {
        val id = dao.insertProfile(ProfileEntity.fromModel(profile.copy(createdAt = System.currentTimeMillis())))
        unlockAchievementIfNeeded("first_profile")
        return id
    }

    suspend fun toggleFavorite(id: Long, favorite: Boolean) {
        dao.setFavorite(id, favorite)
        if (favorite) unlockAchievementIfNeeded("first_fav")
    }

    suspend fun deleteProfile(id: Long) = dao.deleteProfile(id)

    suspend fun createChatSession(title: String = "Nova conversa"): Long =
        dao.insertChatSession(ChatSessionEntity(title = title))

    suspend fun updateChatSession(id: Long, title: String) =
        dao.updateChatSession(id, title, System.currentTimeMillis())

    suspend fun deleteChatSession(id: Long) {
        dao.deleteMessagesForSession(id)
        dao.deleteChatSession(id)
    }

    suspend fun addChatMessage(
        sessionId: Long,
        role: String,
        content: String,
        isPlaceholder: Boolean = false
    ) {
        dao.insertChatMessage(
            ChatMessageEntity(
                sessionId = sessionId,
                role = role,
                content = content,
                isPlaceholder = isPlaceholder
            )
        )
        if (role == "user") unlockAchievementIfNeeded("ai_explorer")
    }

    suspend fun unlockAchievementIfNeeded(code: String): Boolean {
        val updated = dao.unlockAchievement(code, System.currentTimeMillis())
        if (updated > 0) {
            val item = dao.getAchievement(code)
            if (item != null) {
                dao.insertNotification(
                    NotificationEntity(
                        title = "Conquista Desbloqueada: ${item.title}",
                        message = item.description,
                        type = "achievement"
                    )
                )
            }
            return true
        }
        return false
    }

    suspend fun markNotificationRead(id: Long) = dao.markNotificationRead(id)
    suspend fun markAllNotificationsRead() = dao.markAllNotificationsRead()
    suspend fun clearNotifications() = dao.clearNotifications()

    suspend fun recordTrainingScore(type: String, score: Int, lowerIsBetter: Boolean = false) {
        val existing = dao.getTrainingRecord(type)
        val best = when {
            existing == null -> score
            existing.bestScore == 0 -> score
            lowerIsBetter -> minOf(existing.bestScore, score)
            else -> maxOf(existing.bestScore, score)
        }
        dao.upsertTrainingRecord(
            TrainingRecordEntity(
                trainingType = type,
                bestScore = best,
                totalSessions = (existing?.totalSessions ?: 0) + 1,
                updatedAt = System.currentTimeMillis()
            )
        )
        when (type) {
            "capa" -> {
                unlockAchievementIfNeeded("capa_rookie")
                if (score >= 10) unlockAchievementIfNeeded("capa_master")
            }
            "reflex" -> if (score in 1..280) unlockAchievementIfNeeded("reflex_fast")
            "precision" -> if (score >= 12) unlockAchievementIfNeeded("precision_sharp")
            "movement" -> if (score >= 5) unlockAchievementIfNeeded("movement_pro")
        }
    }

    fun formatProfileTxt(profile: SensitivityProfile): String {
        val df = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return buildString {
            appendLine("=== IUDI SENSIX ULTRA AI 2.0 ===")
            appendLine("Perfil: ${profile.name}")
            appendLine("Origem: ${profile.source} | Estilo: ${profile.playStyle}")
            appendLine("Aparelho: ${profile.deviceType}")
            appendLine("Descrição: ${profile.description}")
            appendLine("--------------------------------")
            appendLine("Geral: ${profile.general}")
            appendLine("Ponto Vermelho: ${profile.redDot}")
            appendLine("Mira 2x: ${profile.scope2x}")
            appendLine("Mira 4x: ${profile.scope4x}")
            appendLine("Mira AWM: ${profile.awmScope}")
            appendLine("Olhadinha: ${profile.freeLook}")
            appendLine("DPI de referência: ${profile.dpi}")
            appendLine("Botão de tiro: ${profile.fireButtonSize}%")
            appendLine("Data: ${df.format(Date(profile.createdAt))}")
            appendLine("================================")
        }
    }

    fun formatProfileJson(profile: SensitivityProfile): String {
        val obj = JSONObject()
        obj.put("app", "IUDI SENSIX ULTRA AI 2.0")
        obj.put("name", profile.name)
        obj.put("description", profile.description)
        obj.put("source", profile.source)
        obj.put("deviceType", profile.deviceType)
        obj.put("playStyle", profile.playStyle)
        obj.put("general", profile.general)
        obj.put("redDot", profile.redDot)
        obj.put("scope2x", profile.scope2x)
        obj.put("scope4x", profile.scope4x)
        obj.put("awmScope", profile.awmScope)
        obj.put("freeLook", profile.freeLook)
        obj.put("dpi", profile.dpi)
        obj.put("fireButtonSize", profile.fireButtonSize)
        obj.put("isFavorite", profile.isFavorite)
        obj.put("createdAt", profile.createdAt)
        return obj.toString(2)
    }

    suspend fun exportFullBackupJson(): String {
        val root = JSONObject()
        root.put("app", "IUDI SENSIX ULTRA AI 2.0")
        root.put("version", "2.0.0")
        root.put("exportedAt", System.currentTimeMillis())

        val profilesArr = JSONArray()
        dao.getAllProfilesOnce().forEach { p ->
            profilesArr.put(JSONObject().apply {
                put("name", p.name)
                put("description", p.description)
                put("source", p.source)
                put("deviceType", p.deviceType)
                put("playStyle", p.playStyle)
                put("general", p.general)
                put("redDot", p.redDot)
                put("scope2x", p.scope2x)
                put("scope4x", p.scope4x)
                put("awmScope", p.awmScope)
                put("freeLook", p.freeLook)
                put("dpi", p.dpi)
                put("fireButtonSize", p.fireButtonSize)
                put("isFavorite", p.isFavorite)
                put("createdAt", p.createdAt)
            })
        }
        root.put("profiles", profilesArr)
        unlockAchievementIfNeeded("backup_saved")
        return root.toString(2)
    }

    suspend fun importBackupJson(rawJson: String): Int {
        val root = JSONObject(rawJson)
        val arr = root.optJSONArray("profiles") ?: return 0
        var count = 0
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            dao.insertProfile(
                ProfileEntity(
                    name = obj.optString("name", "Perfil Importado ${i + 1}").take(60),
                    description = obj.optString("description", "Restaurado de backup JSON.").take(200),
                    source = obj.optString("source", "Backup").take(30),
                    deviceType = obj.optString("deviceType", "Intermediário").take(40),
                    playStyle = obj.optString("playStyle", "Equilibrado").take(30),
                    general = obj.optInt("general", 95).coerceIn(0, 100),
                    redDot = obj.optInt("redDot", 90).coerceIn(0, 100),
                    scope2x = obj.optInt("scope2x", 82).coerceIn(0, 100),
                    scope4x = obj.optInt("scope4x", 74).coerceIn(0, 100),
                    awmScope = obj.optInt("awmScope", 55).coerceIn(0, 100),
                    freeLook = obj.optInt("freeLook", 68).coerceIn(0, 100),
                    dpi = obj.optInt("dpi", 560).coerceIn(320, 1200),
                    fireButtonSize = obj.optInt("fireButtonSize", 52).coerceIn(10, 100),
                    isFavorite = obj.optBoolean("isFavorite", false),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            )
            count++
        }
        if (count > 0) {
            dao.insertNotification(
                NotificationEntity(
                    title = "Backup Restaurado",
                    message = "$count perfil(is) importado(s) com sucesso.",
                    type = "update"
                )
            )
        }
        return count
    }
}
