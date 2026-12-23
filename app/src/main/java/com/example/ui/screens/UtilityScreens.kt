package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.ChatSessionEntity
import com.example.data.model.SensixPresets
import com.example.data.model.SensitivityProfile
import com.example.ui.components.NeonBadge
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.ProfileCard
import com.example.ui.components.SectionHeader
import com.example.ui.navigation.Routes
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun MoreHubScreen(
    unreadNotifications: Int,
    onNavigate: (String) -> Unit
) {
    val entries = listOf(
        Triple("Todas as 20 Opções", "Catálogo completo do IUDI Sensix 2.0", Routes.CATALOG) to Icons.Filled.Apps,
        Triple("Favoritos", "Seus perfis marcados com estrela", Routes.FAVORITES) to Icons.Filled.Star,
        Triple("Histórico de Sensibilidade", "Todas as configurações salvas", Routes.HISTORY) to Icons.Filled.History,
        Triple("Pesquisar no App", "Busque ferramentas, perfis e conversas", Routes.SEARCH) to Icons.Filled.Search,
        Triple("Monitor de Desempenho", "RAM, bateria, Hz, CPU e armazenamento reais", Routes.PERFORMANCE_MONITOR) to Icons.Filled.Memory,
        Triple("Game Booster Informativo", "Checklist seguro para suas partidas", Routes.GAME_BOOSTER) to Icons.Filled.RocketLaunch,
        Triple("Central de Notificações", "$unreadNotifications não lida(s)", Routes.NOTIFICATIONS) to Icons.Filled.Notifications,
        Triple("Sistema de Conquistas", "Medalhas por concluir treinos", Routes.ACHIEVEMENTS) to Icons.Filled.EmojiEvents,
        Triple("Personalização Ultra", "Cores neon, brilho e animações", Routes.ULTRA_CUSTOMIZE) to Icons.Filled.Palette,
        Triple("Backup e Exportação", "Salvar/restaurar JSON e exportar TXT/JSON", Routes.BACKUP) to Icons.Filled.Backup,
        Triple("Tutorial para Iniciantes", "Aprenda a dominar todos os recursos", Routes.TUTORIAL) to Icons.AutoMirrored.Filled.HelpOutline,
        Triple("Tela de Atualização", "Versão 2.0.0 e novidades", Routes.UPDATES) to Icons.Filled.SystemUpdate
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionHeader("CENTRAL ULTRA", "Sistema, utilitários, backup e personalização") }
        items(entries) { (info, icon) ->
            NeonCard(onClick = { onNavigate(info.third) }, contentPadding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(info.first, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text(info.second, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun FavoritesScreen(
    profiles: List<SensitivityProfile>,
    onToggleFavorite: (SensitivityProfile) -> Unit,
    onCopyTxt: (SensitivityProfile) -> Unit,
    onShareTxt: (SensitivityProfile) -> Unit,
    onDelete: (SensitivityProfile) -> Unit
) {
    val favorites = remember(profiles) { profiles.filter { it.isFavorite } }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SectionHeader("FAVORITOS", "${favorites.size} perfil(is) favorito(s)") }
        if (favorites.isEmpty()) {
            item {
                NeonCard {
                    Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Star, null, tint = NeonAmber, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Nenhum favorito ainda", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text("Toque na estrela em qualquer perfil salvo para fixá-lo aqui.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }
            }
        } else {
            items(favorites, key = { it.id }) { p ->
                ProfileCard(
                    profile = p,
                    onToggleFavorite = { onToggleFavorite(p) },
                    onCopyTxt = { onCopyTxt(p) },
                    onShareTxt = { onShareTxt(p) },
                    onDelete = { onDelete(p) }
                )
            }
        }
    }
}

@Composable
fun HistoryScreen(
    profiles: List<SensitivityProfile>,
    onToggleFavorite: (SensitivityProfile) -> Unit,
    onCopyTxt: (SensitivityProfile) -> Unit,
    onShareTxt: (SensitivityProfile) -> Unit,
    onDelete: (SensitivityProfile) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SectionHeader("HISTÓRICO DE SENSIBILIDADE", "${profiles.size} perfil(is) salvo(s) automaticamente") }
        if (profiles.isEmpty()) {
            item {
                NeonCard {
                    Text("Seu histórico ainda está vazio. Gere ou salve uma sensibilidade para começar.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }
        } else {
            items(profiles, key = { it.id }) { p ->
                ProfileCard(
                    profile = p,
                    onToggleFavorite = { onToggleFavorite(p) },
                    onCopyTxt = { onCopyTxt(p) },
                    onShareTxt = { onShareTxt(p) },
                    onDelete = { onDelete(p) }
                )
            }
        }
    }
}

@Composable
fun SearchScreen(
    profiles: List<SensitivityProfile>,
    sessions: List<ChatSessionEntity>,
    onNavigate: (String) -> Unit,
    onSelectSession: (Long) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()

    val matchingTools = remember(q) {
        if (q.isEmpty()) SensixPresets.toolCatalog
        else SensixPresets.toolCatalog.filter {
            it.title.lowercase().contains(q) || it.subtitle.lowercase().contains(q) || it.category.lowercase().contains(q)
        }
    }
    val matchingProfiles = remember(q, profiles) {
        if (q.isEmpty()) emptyList()
        else profiles.filter {
            it.name.lowercase().contains(q) || it.playStyle.lowercase().contains(q) || it.source.lowercase().contains(q)
        }
    }
    val matchingSessions = remember(q, sessions) {
        if (q.isEmpty()) emptyList()
        else sessions.filter { it.title.lowercase().contains(q) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Buscar ferramentas, perfis ou conversas...", color = TextMuted) },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = MaterialTheme.colorScheme.primary) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("global_search_input"),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = ElevatedSurface,
                    unfocusedContainerColor = ElevatedSurface
                )
            )
        }
        if (matchingProfiles.isNotEmpty()) {
            item { Text("PERFIS ENCONTRADOS", style = MaterialTheme.typography.labelMedium, color = NeonCyan) }
            items(matchingProfiles, key = { it.id }) { p ->
                NeonCard(contentPadding = 12.dp, onClick = { onNavigate(Routes.HISTORY) }) {
                    Text(p.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text("${p.source} • Geral ${p.general} • DPI ${p.dpi}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }
        }
        if (matchingSessions.isNotEmpty()) {
            item { Text("CONVERSAS DA IA", style = MaterialTheme.typography.labelMedium, color = NeonAmber) }
            items(matchingSessions, key = { it.id }) { s ->
                NeonCard(
                    contentPadding = 12.dp,
                    onClick = {
                        onSelectSession(s.id)
                        onNavigate(Routes.AI_CHAT)
                    }
                ) {
                    Text(s.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
            }
        }
        item { Text("FERRAMENTAS (${matchingTools.size})", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary) }
        items(matchingTools, key = { it.id }) { tool ->
            NeonCard(contentPadding = 12.dp, onClick = { onNavigate(tool.route) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("%02d".format(tool.number), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(tool.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text(tool.subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    NeonBadge(tool.category, MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun BackupExportScreen(
    profiles: List<SensitivityProfile>,
    generateBackupJson: suspend () -> String,
    onRestoreBackupJson: (String) -> Unit,
    onShareProfile: (SensitivityProfile, Boolean) -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val saveBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val json = generateBackupJson()
                val ok = withContext(Dispatchers.IO) {
                    try {
                        context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                        true
                    } catch (_: Exception) {
                        false
                    }
                }
                onToast(if (ok) "Backup JSON salvo com sucesso!" else "Erro ao gravar arquivo de backup.")
            }
        }
    }

    val openBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val content = withContext(Dispatchers.IO) {
                    try {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    } catch (_: Exception) {
                        null
                    }
                }
                if (content != null) onRestoreBackupJson(content)
                else onToast("Não foi possível ler o arquivo selecionado.")
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SectionHeader("BACKUP & EXPORTAÇÃO", "Sem permissões invasivas • usa seletor nativo do Android") }
        item {
            NeonCard {
                Text("Backup Completo (JSON)", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Salve todos os ${profiles.size} perfis locais em um arquivo JSON ou restaure um backup anterior.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeonGradientButton(
                        text = "EXPORTAR JSON",
                        icon = Icons.Filled.Upload,
                        modifier = Modifier.weight(1f),
                        onClick = { saveBackupLauncher.launch("iudi_sensix_backup.json") }
                    )
                    NeonGradientButton(
                        text = "RESTAURAR",
                        icon = Icons.Filled.Download,
                        modifier = Modifier.weight(1f),
                        onClick = { openBackupLauncher.launch(arrayOf("application/json", "text/*")) }
                    )
                }
            }
        }
        item { Text("EXPORTAR PERFIL INDIVIDUAL (TXT / JSON)", style = MaterialTheme.typography.labelMedium, color = TextSecondary) }
        if (profiles.isEmpty()) {
            item {
                NeonCard { Text("Salve pelo menos um perfil para exportar.", color = TextSecondary) }
            }
        } else {
            items(profiles, key = { it.id }) { p ->
                NeonCard(contentPadding = 14.dp) {
                    Text(p.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text("${p.source} • Geral ${p.general} • DPI ${p.dpi}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeonGradientButton(
                            text = "TXT",
                            modifier = Modifier.weight(1f),
                            onClick = { onShareProfile(p, false) }
                        )
                        NeonGradientButton(
                            text = "JSON",
                            modifier = Modifier.weight(1f),
                            onClick = { onShareProfile(p, true) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TutorialScreen(onFinish: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SectionHeader("TUTORIAL PARA INICIANTES", "Domine o IUDI SENSIX ULTRA AI 2.0 passo a passo") }
        items(SensixPresets.tutorialSteps) { step ->
            NeonCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NeonBadge("PASSO ${step.stepNumber}", MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(step.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
                Spacer(Modifier.height(8.dp))
                Text(step.summary, style = MaterialTheme.typography.bodyLarge, color = Color.White)
                Spacer(Modifier.height(6.dp))
                Text("Dica: ${step.actionHint}", style = MaterialTheme.typography.bodyMedium, color = NeonCyan)
            }
        }
        item {
            NeonGradientButton(
                text = "ENTENDI, COMEÇAR AGORA!",
                modifier = Modifier.fillMaxWidth(),
                onClick = onFinish
            )
        }
    }
}

@Composable
fun UpdatesScreen(onToast: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NeonCard(borderColor = NeonEmerald) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("IUDI SENSIX ULTRA AI", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text("Versão instalada: 2.0.0", style = MaterialTheme.typography.bodyMedium, color = NeonEmerald)
                    }
                    NeonBadge("ATUALIZADO", NeonEmerald)
                }
                Spacer(Modifier.height(10.dp))
                NeonGradientButton(
                    text = "VERIFICAR ATUALIZAÇÃO",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onToast("Você já está na versão 2.0.0 mais recente deste pacote.") }
                )
            }
        }
        item {
            NeonCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Wifi, null, tint = NeonCyan)
                    Spacer(Modifier.width(8.dp))
                    Text("Recursos que usam Internet", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "• IA IUDI ULTRA ao vivo (quando Firebase AI Logic for ativado)\n" +
                    "• Abrir página do Free Fire na Google Play Store (se não estiver instalado)\n" +
                    "Todo o restante (20 ferramentas, treinos, histórico, favoritos, monitor de hardware e backup local) funciona 100% offline.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }
        items(SensixPresets.changelog) { (version, notes) ->
            NeonCard {
                Text(version, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Spacer(Modifier.height(6.dp))
                notes.forEach { n ->
                    Text("• $n", style = MaterialTheme.typography.bodyMedium, color = TextSecondary, modifier = Modifier.padding(vertical = 2.dp))
                }
            }
        }
    }
}

@Composable
fun CatalogScreen(onNavigate: (String) -> Unit) {
    val cats = listOf("Todas", "Sensi", "HUD", "Treinos", "Sistema")
    var selected by remember { mutableStateOf("Todas") }
    val list = remember(selected) {
        if (selected == "Todas") SensixPresets.toolCatalog
        else SensixPresets.toolCatalog.filter { it.category == selected }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader("TODAS AS 20 OPÇÕES", "Catálogo completo IUDI SENSIX 2.0")
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(cats) { c -> NeonChip(c, selected == c) { selected = c } }
            }
        }
        items(list, key = { it.id }) { tool ->
            NeonCard(onClick = { onNavigate(tool.route) }, contentPadding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("%02d".format(tool.number), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(tool.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            if (tool.requiresInternet) NeonBadge("Internet*", NeonCyan)
                        }
                        Text(tool.subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
