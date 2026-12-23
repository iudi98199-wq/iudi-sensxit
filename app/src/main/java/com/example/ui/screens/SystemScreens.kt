package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.AchievementEntity
import com.example.data.local.NotificationEntity
import com.example.data.model.AppPreferences
import com.example.data.model.DeviceSnapshot
import com.example.data.model.NeonPalette
import com.example.ui.components.NeonBadge
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// 16. Monitor de Desempenho (Real Android Telemetry)
@Composable
fun PerformanceMonitorScreen(
    snapshot: DeviceSnapshot,
    onRefresh: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val ramUsedPct = if (snapshot.ramTotalMb > 0) {
        ((snapshot.ramTotalMb - snapshot.ramAvailableMb).toFloat() / snapshot.ramTotalMb).coerceIn(0f, 1f)
    } else 0f
    val storageUsedPct = if (snapshot.storageTotalGb > 0) {
        ((snapshot.storageTotalGb - snapshot.storageFreeGb) / snapshot.storageTotalGb).toFloat().coerceIn(0f, 1f)
    } else 0f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "MONITOR DE DESEMPENHO",
                subtitle = "Dados reais lidos do sistema Android",
                actionLabel = "Atualizar",
                onAction = onRefresh
            )
        }
        item {
            NeonCard {
                Text("${snapshot.manufacturer} ${snapshot.model}", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NeonBadge("Android ${snapshot.androidVersion} (API ${snapshot.apiLevel})", primary)
                    NeonBadge(snapshot.networkType, NeonCyan)
                }
            }
        }
        item {
            TelemetryBarCard(
                icon = Icons.Filled.Memory,
                title = "Memória RAM",
                valueLabel = "${snapshot.ramAvailableMb} MB livre de ${snapshot.ramTotalMb} MB",
                progress = ramUsedPct,
                color = primary
            )
        }
        item {
            TelemetryBarCard(
                icon = Icons.Filled.Storage,
                title = "Armazenamento Interno",
                valueLabel = "%.1f GB livre de %.1f GB".format(snapshot.storageFreeGb, snapshot.storageTotalGb),
                progress = storageUsedPct,
                color = NeonCyan
            )
        }
        item {
            TelemetryBarCard(
                icon = Icons.Filled.BatteryChargingFull,
                title = if (snapshot.batteryCharging) "Bateria (Carregando)" else "Bateria",
                valueLabel = "${snapshot.batteryPercent}% • %.1f°C".format(snapshot.batteryTempC),
                progress = snapshot.batteryPercent / 100f,
                color = if (snapshot.batteryPercent < 25) NeonAmber else NeonEmerald
            )
        }
        item {
            NeonCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Speed, null, tint = primary)
                    Spacer(Modifier.width(8.dp))
                    Text("TELA & PROCESSADOR", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
                Spacer(Modifier.height(10.dp))
                TelemetryRow("Resolução", "${snapshot.screenWidthPx} × ${snapshot.screenHeightPx} px")
                TelemetryRow("Taxa de atualização", "%.0f Hz".format(snapshot.refreshRateHz))
                TelemetryRow("Densidade", "${snapshot.densityDpi} dpi")
                TelemetryRow("Núcleos de CPU", "${snapshot.cpuCores} núcleos")
                TelemetryRow("Arquiteturas (ABI)", snapshot.abis)
            }
        }
        item {
            NeonGradientButton(
                text = "ATUALIZAR LEITURA",
                icon = Icons.Filled.Refresh,
                modifier = Modifier.fillMaxWidth(),
                onClick = onRefresh
            )
        }
    }
}

@Composable
private fun TelemetryBarCard(
    icon: ImageVector,
    title: String,
    valueLabel: String,
    progress: Float,
    color: Color
) {
    NeonCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = color)
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = color)
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(6.dp)),
            color = color,
            trackColor = VoidBlack
        )
        Spacer(Modifier.height(6.dp))
        Text(valueLabel, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    }
}

@Composable
private fun TelemetryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.labelMedium, color = Color.White)
    }
}

// 17. Game Booster Informativo
@Composable
fun GameBoosterScreen(onOpenFreeFire: () -> Unit) {
    val tips = listOf(
        "apps" to ("Fechar apps pesados em segundo plano" to "Libera RAM manualmente pela tela de Recentes do Android."),
        "dnd" to ("Ativar modo Não Perturbe" to "Evita notificações e ligações no meio da trocação."),
        "battery" to ("Desativar Economia de Bateria" to "Garante que o processador não reduza o clock durante a partida."),
        "temp" to ("Não jogar carregando" to "Reduz aquecimento e quedas bruscas de FPS (thermal throttling)."),
        "storage" to ("Manter ao menos 15% livre" to "Melhora leitura de mapas e carregamento de texturas."),
        "hz" to ("Usar maior taxa de atualização disponível" to "Em telas 90Hz/120Hz, verifique nas configurações do Android."),
        "net" to ("Preferir Wi-Fi 5GHz ou sinal forte" to "Diminui oscilação de ping e perda de pacotes.")
    )
    val checked = remember { mutableStateMapOf<String, Boolean>() }
    val doneCount = checked.values.count { it }
    val readiness = (doneCount.toFloat() / tips.size * 100).toInt()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("GAME BOOSTER INFORMATIVO", "Checklist seguro — sem hacks ou modificações ilegais")
        }
        item {
            NeonCard(borderColor = if (readiness >= 80) NeonEmerald else MaterialTheme.colorScheme.primary) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("PRONTIDÃO PARA JOGAR", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Text("$readiness%", style = MaterialTheme.typography.titleLarge, color = if (readiness >= 80) NeonEmerald else MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { readiness / 100f },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(6.dp)),
                    color = if (readiness >= 80) NeonEmerald else MaterialTheme.colorScheme.primary,
                    trackColor = VoidBlack
                )
            }
        }
        items(tips) { (key, pair) ->
            val isChecked = checked[key] == true
            NeonCard(
                contentPadding = 12.dp,
                onClick = { checked[key] = !isChecked },
                borderColor = if (isChecked) NeonEmerald.copy(alpha = 0.6f) else null
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isChecked,
                        onCheckedChange = { checked[key] = it },
                        colors = CheckboxDefaults.colors(checkedColor = NeonEmerald, checkmarkColor = Color.Black)
                    )
                    Spacer(Modifier.width(6.dp))
                    Column {
                        Text(pair.first, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text(pair.second, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }
            }
        }
        item {
            NeonGradientButton(
                text = "PRONTO! ABRIR FREE FIRE",
                modifier = Modifier.fillMaxWidth(),
                onClick = onOpenFreeFire
            )
        }
    }
}

// 18. Central de Notificações
@Composable
fun NotificationsScreen(
    notifications: List<NotificationEntity>,
    onMarkRead: (Long) -> Unit,
    onMarkAllRead: () -> Unit,
    onClearAll: () -> Unit
) {
    val df = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("NOTIFICAÇÕES", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text("${notifications.count { !it.isRead }} não lida(s)", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
                Row {
                    IconButton(onClick = onMarkAllRead) {
                        Icon(Icons.Filled.DoneAll, "Marcar todas como lidas", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onClearAll) {
                        Icon(Icons.Filled.DeleteSweep, "Limpar notificações", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
        if (notifications.isEmpty()) {
            item {
                NeonCard {
                    Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Notifications, null, tint = TextMuted, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Tudo limpo por aqui!", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text("Novos avisos e conquistas aparecerão aqui.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }
            }
        } else {
            items(notifications, key = { it.id }) { n ->
                val accent = when (n.type) {
                    "achievement" -> NeonAmber
                    "tip" -> NeonCyan
                    else -> MaterialTheme.colorScheme.primary
                }
                NeonCard(
                    borderColor = if (!n.isRead) accent else null,
                    onClick = { onMarkRead(n.id) }
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        NeonBadge(n.type.uppercase(), accent)
                        Text(df.format(Date(n.timestamp)), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(n.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Spacer(Modifier.height(2.dp))
                    Text(n.message, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }
        }
    }
}

// 19. Sistema de Conquistas
@Composable
fun AchievementsScreen(achievements: List<AchievementEntity>) {
    val unlocked = achievements.count { it.unlocked }
    val total = achievements.size.coerceAtLeast(1)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("SISTEMA DE CONQUISTAS", "$unlocked de $total medalhas desbloqueadas")
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { unlocked.toFloat() / total },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(6.dp)),
                color = NeonAmber,
                trackColor = ElevatedSurface
            )
        }
        items(achievements, key = { it.code }) { item ->
            NeonCard(borderColor = if (item.unlocked) NeonAmber else null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(if (item.unlocked) NeonAmber.copy(alpha = 0.2f) else ElevatedSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (item.unlocked) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                            contentDescription = null,
                            tint = if (item.unlocked) NeonAmber else TextMuted
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium, color = if (item.unlocked) Color.White else TextSecondary)
                        Text(item.description, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                    }
                    if (item.unlocked) {
                        Icon(Icons.Filled.CheckCircle, "Desbloqueada", tint = NeonEmerald)
                    }
                }
            }
        }
    }
}

// 20. Personalização Ultra
@Composable
fun UltraCustomizeScreen(
    preferences: AppPreferences,
    onSelectPalette: (NeonPalette) -> Unit,
    onGlowChange: (Float) -> Unit,
    onAnimationsToggle: (Boolean) -> Unit,
    onCompactToggle: (Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { SectionHeader("PERSONALIZAÇÃO ULTRA", "Deixe o app com a sua identidade visual") }
        item {
            NeonCard {
                Text("Paleta Neon", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NeonPalette.entries.forEach { pal ->
                        val selected = preferences.palette == pal
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) Color(pal.primaryHex) else ElevatedSurface,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectPalette(pal) }
                                .testTag("palette_${pal.id}"),
                            color = ElevatedSurface
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(26.dp).clip(CircleShape).background(Color(pal.primaryHex)))
                                    Spacer(Modifier.width(8.dp))
                                    Box(Modifier.size(20.dp).clip(CircleShape).background(Color(pal.secondaryHex)))
                                    Spacer(Modifier.width(12.dp))
                                    Text(pal.label, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                }
                                if (selected) Icon(Icons.Filled.CheckCircle, "Ativa", tint = Color(pal.primaryHex))
                            }
                        }
                    }
                }
            }
        }
        item {
            NeonCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Intensidade do brilho neon", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text("${(preferences.glowIntensity * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = preferences.glowIntensity,
                    onValueChange = onGlowChange,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary
                    )
                )
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Animações suaves", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                        Text("Transições e efeitos visuais ativos", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Switch(
                        checked = preferences.animationsEnabled,
                        onCheckedChange = onAnimationsToggle,
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Modo compacto", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                        Text("Mais informações visíveis na tela", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Switch(
                        checked = preferences.compactUi,
                        onCheckedChange = onCompactToggle,
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }
    }
}
