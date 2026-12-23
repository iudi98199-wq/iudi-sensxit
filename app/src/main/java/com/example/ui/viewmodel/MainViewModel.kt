package com.example.ui.viewmodel

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiChatTurn
import com.example.data.ai.AiRepository
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.AchievementEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatSessionEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.SensixDatabase
import com.example.data.local.TrainingRecordEntity
import com.example.data.model.AppPreferences
import com.example.data.model.DeviceSnapshot
import com.example.data.model.FreeFireStatus
import com.example.data.model.NeonPalette
import com.example.data.model.SensitivityProfile
import com.example.data.repository.SensixRepository
import com.example.util.DeviceMonitor
import com.example.util.FreeFireLauncher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val context: Context = application.applicationContext
    private val db = SensixDatabase.getInstance(context)
    val repository = SensixRepository(db.sensixDao())
    val preferencesRepository = PreferencesRepository(context)

    // Single AI interface (currently placeholder since Firebase setup was declined)
    val aiRepository: AiRepository = PlaceholderAiRepository()

    val preferences: StateFlow<AppPreferences> = preferencesRepository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppPreferences())

    val profiles: StateFlow<List<SensitivityProfile>> = repository.profiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatSessions: StateFlow<List<ChatSessionEntity>> = repository.chatSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val achievements: StateFlow<List<AchievementEntity>> = repository.achievements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = repository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trainingRecords: StateFlow<List<TrainingRecordEntity>> = repository.trainingRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentSessionId = MutableStateFlow<Long?>(null)
    val currentSessionId: StateFlow<Long?> = _currentSessionId.asStateFlow()

    val currentMessages: StateFlow<List<ChatMessageEntity>> = _currentSessionId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.observeMessages(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isAiTyping = MutableStateFlow(false)
    val isAiTyping: StateFlow<Boolean> = _isAiTyping.asStateFlow()

    private val _freeFireStatus = MutableStateFlow(FreeFireLauncher.checkStatus(context))
    val freeFireStatus: StateFlow<FreeFireStatus> = _freeFireStatus.asStateFlow()

    private val _showMissingFreeFireDialog = MutableStateFlow(false)
    val showMissingFreeFireDialog: StateFlow<Boolean> = _showMissingFreeFireDialog.asStateFlow()

    private val _deviceSnapshot = MutableStateFlow(DeviceMonitor.readSnapshot(context))
    val deviceSnapshot: StateFlow<DeviceSnapshot> = _deviceSnapshot.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private var autoLaunchAttempted = false

    init {
        viewModelScope.launch {
            repository.ensureSeedData()
            val sessions = repository.chatSessions
            // Keep session lazily selected on demand
        }
    }

    fun emitToast(message: String) {
        _toastMessage.tryEmit(message)
    }

    fun refreshDeviceAndGameStatus() {
        _freeFireStatus.value = FreeFireLauncher.checkStatus(context)
        _deviceSnapshot.value = DeviceMonitor.readSnapshot(context)
    }

    fun tryAutoLaunchFreeFireIfEnabled() {
        if (autoLaunchAttempted) return
        autoLaunchAttempted = true
        if (preferences.value.autoOpenFreeFire) {
            refreshDeviceAndGameStatus()
            val launched = FreeFireLauncher.launch(context)
            if (!launched) {
                _showMissingFreeFireDialog.value = true
            }
        }
    }

    fun openFreeFire(preferMax: Boolean = false) {
        refreshDeviceAndGameStatus()
        val launched = FreeFireLauncher.launch(context, preferMax = preferMax)
        if (!launched) {
            _showMissingFreeFireDialog.value = true
        }
    }

    fun dismissMissingFreeFireDialog() {
        _showMissingFreeFireDialog.value = false
    }

    fun openPlayStoreForFreeFire(packageName: String = FreeFireLauncher.PKG_FREE_FIRE) {
        _showMissingFreeFireDialog.value = false
        FreeFireLauncher.openPlayStore(context, packageName)
    }

    // Preferences
    fun setAutoOpenFreeFire(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoOpenFreeFire(enabled)
            emitToast(if (enabled) "Abertura automática do Free Fire ativada." else "Abertura automática desativada.")
        }
    }

    fun setPalette(palette: NeonPalette) {
        viewModelScope.launch {
            preferencesRepository.setPalette(palette)
            repository.unlockAchievementIfNeeded("custom_ultra")
        }
    }

    fun setGlowIntensity(intensity: Float) {
        viewModelScope.launch { preferencesRepository.setGlowIntensity(intensity) }
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setAnimationsEnabled(enabled) }
    }

    fun setCompactUi(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setCompactUi(enabled) }
    }

    fun setMassinhaModeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setMassinhaModeEnabled(enabled)
            emitToast(if (enabled) "Perfil MASSINHA FPS ativado. Aplique as opções no Free Fire." else "Perfil de gráficos padrão selecionado.")
        }
    }

    fun markTutorialSeen() {
        viewModelScope.launch { preferencesRepository.setTutorialSeen(true) }
    }

    // Profiles
    fun saveProfile(profile: SensitivityProfile, message: String = "Perfil salvo com sucesso!") {
        viewModelScope.launch {
            repository.saveProfile(profile)
            emitToast(message)
        }
    }

    fun toggleFavorite(profile: SensitivityProfile) {
        viewModelScope.launch {
            repository.toggleFavorite(profile.id, !profile.isFavorite)
            emitToast(if (!profile.isFavorite) "Adicionado aos Favoritos!" else "Removido dos Favoritos.")
        }
    }

    fun deleteProfile(profile: SensitivityProfile) {
        viewModelScope.launch {
            repository.deleteProfile(profile.id)
            emitToast("Perfil excluído.")
        }
    }

    fun copyProfileTxt(profile: SensitivityProfile) {
        val text = repository.formatProfileTxt(profile)
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("IUDI Sensix Perfil", text))
        emitToast("Perfil copiado em TXT!")
    }

    fun shareProfile(profile: SensitivityProfile, asJson: Boolean = false) {
        val content = if (asJson) repository.formatProfileJson(profile) else repository.formatProfileTxt(profile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "IUDI Sensix - ${profile.name}")
            putExtra(Intent.EXTRA_TEXT, content)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(
                Intent.createChooser(intent, "Compartilhar perfil").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            viewModelScope.launch { repository.unlockAchievementIfNeeded("backup_saved") }
        } catch (_: Exception) {
            emitToast("Não foi possível abrir o menu de compartilhamento.")
        }
    }

    // Achievements & Training
    fun unlockAchievement(code: String) {
        viewModelScope.launch { repository.unlockAchievementIfNeeded(code) }
    }

    fun recordTraining(type: String, score: Int, lowerIsBetter: Boolean = false) {
        viewModelScope.launch {
            repository.recordTrainingScore(type, score, lowerIsBetter)
        }
    }

    // Notifications
    fun markNotificationRead(id: Long) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
            emitToast("Todas as notificações marcadas como lidas.")
        }
    }

    fun clearNotifications() {
        viewModelScope.launch {
            repository.clearNotifications()
            emitToast("Central de notificações limpa.")
        }
    }

    // AI Chat
    fun startNewChatSession() {
        viewModelScope.launch {
            val id = repository.createChatSession("Nova conversa")
            _currentSessionId.value = id
        }
    }

    fun selectChatSession(id: Long) {
        _currentSessionId.value = id
    }

    fun deleteChatSession(id: Long) {
        viewModelScope.launch {
            repository.deleteChatSession(id)
            if (_currentSessionId.value == id) {
                _currentSessionId.value = null
            }
            emitToast("Conversa removida.")
        }
    }

    fun sendChatMessage(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty() || _isAiTyping.value) return
        viewModelScope.launch {
            val sessionId = _currentSessionId.value ?: repository.createChatSession(text.take(36)).also {
                _currentSessionId.value = it
            }
            val priorMessages = repository.getMessagesOnce(sessionId)
            val historyTurns = priorMessages.takeLast(12).map { AiChatTurn(it.role, it.content) }

            repository.addChatMessage(sessionId, "user", text, isPlaceholder = false)
            if (priorMessages.isEmpty()) {
                repository.updateChatSession(sessionId, text.take(36))
            } else {
                val existingTitle = chatSessions.value.find { it.id == sessionId }?.title ?: text.take(36)
                repository.updateChatSession(sessionId, existingTitle)
            }

            _isAiTyping.value = true
            try {
                val response = aiRepository.chat(text, historyTurns)
                repository.addChatMessage(
                    sessionId = sessionId,
                    role = "assistant",
                    content = response.text,
                    isPlaceholder = response.isPlaceholder
                )
            } finally {
                _isAiTyping.value = false
            }
        }
    }

    // Backup & Restore
    suspend fun generateBackupJson(): String = repository.exportFullBackupJson()

    fun restoreBackupJson(rawJson: String) {
        viewModelScope.launch {
            try {
                val count = repository.importBackupJson(rawJson)
                emitToast(if (count > 0) "$count perfil(is) restaurado(s) com sucesso!" else "Nenhum perfil encontrado no arquivo.")
            } catch (_: Exception) {
                emitToast("Arquivo JSON inválido. Verifique o backup.")
            }
        }
    }

    fun formatProfileForExport(profile: SensitivityProfile, asJson: Boolean): String =
        if (asJson) repository.formatProfileJson(profile) else repository.formatProfileTxt(profile)
}
