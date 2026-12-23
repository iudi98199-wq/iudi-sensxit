package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ai.AiRepository
import com.example.data.model.SensixPresets
import com.example.data.model.SensitivityProfile
import com.example.ui.components.NeonBadge
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.NeonSliderRow
import com.example.ui.components.SectionHeader
import com.example.ui.components.SensiMetricsGrid
import com.example.ui.navigation.Routes
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.LocalSensixExtras
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun SensiHubScreen(onNavigate: (String) -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    val tools = SensixPresets.toolCatalog.filter { it.category == "Sensi" || it.category == "HUD" }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("SENSI & HUD PRO", "10 ferramentas de precisão e calibração")
        }
        items(tools) { tool ->
            NeonCard(onClick = { onNavigate(tool.route) }, contentPadding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("%02d".format(tool.number), style = MaterialTheme.typography.labelMedium, color = primary)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tool.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text(tool.subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = primary)
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NeonGradientButton(
                    text = "Favoritos",
                    onClick = { onNavigate(Routes.FAVORITES) },
                    modifier = Modifier.weight(1f)
                )
                NeonGradientButton(
                    text = "Histórico",
                    onClick = { onNavigate(Routes.HISTORY) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// 1. Sensi AI Pro
@Composable
fun SensiAiProScreen(
    aiRepository: AiRepository,
    onSaveProfile: (SensitivityProfile) -> Unit
) {
    val scope = rememberCoroutineScope()
    val deviceTypes = listOf("Entrada", "Intermediário", "Avançado", "Tablet")
    val refreshRates = listOf(60, 90, 120, 144)
    val styles = listOf("Rush", "Equilibrado", "Agressivo", "Suporte", "Sniper")

    var selectedDevice by remember { mutableStateOf("Intermediário") }
    var selectedHz by remember { mutableIntStateOf(90) }
    var selectedStyle by remember { mutableStateOf("Rush") }
    var dpiInput by remember { mutableIntStateOf(580) }

    var generated by remember { mutableStateOf<SensitivityProfile?>(null) }
    var explanation by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader("SENSI AI PRO", "Calibração inteligente para o seu aparelho")
        }
        if (!aiRepository.isLiveAiConnected) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NeonAmber.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, NeonAmber.copy(alpha = 0.45f))
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Info, null, tint = NeonAmber, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Cálculo local ativo. Explicações avançadas via Gemini requerem Firebase AI Logic.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }
                }
            }
        }
        item {
            NeonCard {
                Text("Categoria do aparelho", style = MaterialTheme.typography.labelLarge, color = Color.White)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(deviceTypes) { d ->
                        NeonChip(d, selectedDevice == d) { selectedDevice = d }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Taxa de atualização da tela", style = MaterialTheme.typography.labelLarge, color = Color.White)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(refreshRates) { hz ->
                        NeonChip("${hz}Hz", selectedHz == hz) { selectedHz = hz }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Estilo de jogo", style = MaterialTheme.typography.labelLarge, color = Color.White)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(styles) { s ->
                        NeonChip(s, selectedStyle == s) { selectedStyle = s }
                    }
                }
                Spacer(Modifier.height(12.dp))
                NeonSliderRow("DPI de referência", dpiInput, 360..900, { dpiInput = it })
                Spacer(Modifier.height(8.dp))
                NeonGradientButton(
                    text = if (loading) "ANALISANDO..." else "GERAR SENSI AI PRO",
                    icon = Icons.Filled.AutoAwesome,
                    enabled = !loading,
                    testTag = "generate_sensi_ai_btn",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        loading = true
                        scope.launch {
                            val profile = computeSmartSensi(selectedDevice, selectedHz, selectedStyle, dpiInput)
                            val ai = aiRepository.explainSensiRecommendation(
                                selectedDevice, selectedHz, selectedStyle, dpiInput, profile
                            )
                            generated = profile
                            explanation = ai.text
                            loading = false
                        }
                    }
                )
            }
        }
        if (loading) {
            item {
                Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        generated?.let { profile ->
            item {
                NeonCard {
                    Text(profile.name, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Spacer(Modifier.height(4.dp))
                    Text(profile.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Spacer(Modifier.height(12.dp))
                    SensiMetricsGrid(profile)
                    explanation?.let { text ->
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ElevatedSurface
                        ) {
                            Text(
                                text = text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    NeonGradientButton(
                        text = "SALVAR NO HISTÓRICO",
                        icon = Icons.Filled.Save,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onSaveProfile(profile) }
                    )
                }
            }
        }
    }
}

private fun computeSmartSensi(
    deviceType: String,
    hz: Int,
    style: String,
    dpi: Int
): SensitivityProfile {
    val deviceBoost = when (deviceType) {
        "Entrada" -> 4
        "Intermediário" -> 2
        "Avançado" -> 0
        else -> -4
    }
    val styleBoost = when (style) {
        "Rush" -> 4
        "Agressivo" -> 3
        "Equilibrado" -> 0
        "Suporte" -> -3
        else -> -6
    }
    val hzAdjust = when {
        hz >= 120 -> -2
        hz >= 90 -> 0
        else -> 2
    }
    val dpiAdjust = ((600 - dpi) / 60).coerceIn(-5, 5)
    val delta = deviceBoost + styleBoost + hzAdjust + dpiAdjust

    fun clamp(base: Int) = (base + delta).coerceIn(38, 100)

    return SensitivityProfile(
        name = "AI Pro • $style (${hz}Hz)",
        description = "Gerada para aparelho $deviceType com DPI $dpi.",
        source = "AI Pro",
        deviceType = deviceType,
        playStyle = style,
        general = clamp(94),
        redDot = clamp(89),
        scope2x = clamp(81),
        scope4x = clamp(72),
        awmScope = clamp(53),
        freeLook = clamp(68),
        dpi = dpi,
        fireButtonSize = (52 - (styleBoost / 2)).coerceIn(44, 60)
    )
}

// 2. Sensi por Personagem
@Composable
fun SensiCharacterScreen(onSaveProfile: (SensitivityProfile) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SectionHeader("SENSI POR PERSONAGEM", "Perfis afinados para cada habilidade") }
        items(SensixPresets.characters) { item ->
            NeonCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(item.name, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    NeonBadge(item.role, MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(6.dp))
                Text(item.tip, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Spacer(Modifier.height(10.dp))
                SensiMetricsGrid(item.profile)
                Spacer(Modifier.height(10.dp))
                NeonGradientButton(
                    text = "SALVAR PERFIL ${item.name.uppercase()}",
                    icon = Icons.Filled.Save,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onSaveProfile(item.profile) }
                )
            }
        }
    }
}

// 3. Sensi por Arma
@Composable
fun SensiWeaponScreen(onSaveProfile: (SensitivityProfile) -> Unit) {
    val categories = listOf("Todas", "SMG", "Shotgun", "AR", "Pistola", "Rifle Tático", "Sniper")
    var selected by remember { mutableStateOf("Todas") }
    val filtered = remember(selected) {
        if (selected == "Todas") SensixPresets.weapons
        else SensixPresets.weapons.filter { it.category == selected }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("SENSI POR ARMA", "Ajustes para cada categoria e estilo de puxada")
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    NeonChip(cat, selected == cat) { selected = cat }
                }
            }
        }
        items(filtered) { weapon ->
            NeonCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(weapon.name, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    NeonBadge(weapon.category, NeonCyan)
                }
                Spacer(Modifier.height(4.dp))
                Text("Técnica: ${weapon.dragStyle}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Spacer(Modifier.height(10.dp))
                SensiMetricsGrid(weapon.profile)
                Spacer(Modifier.height(10.dp))
                NeonGradientButton(
                    text = "SALVAR ${weapon.name.uppercase()}",
                    icon = Icons.Filled.Save,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onSaveProfile(weapon.profile) }
                )
            }
        }
    }
}

// 6. Calculadora de DPI
@Composable
fun DpiCalculatorScreen(deviceWidthPx: Int, deviceDensityDpi: Int) {
    var baseDpi by remember { mutableIntStateOf(392) }
    var targetSens by remember { mutableIntStateOf(2) } // 1=Suave, 2=Equilibrada, 3=Rápida, 4=Extrema
    val modes = listOf(1 to "Suave", 2 to "Equilibrada", 3 to "Rápida", 4 to "Alta")

    val multiplier = when (targetSens) {
        1 -> 1.15f
        2 -> 1.38f
        3 -> 1.62f
        else -> 1.85f
    }
    val recommended = (baseDpi * multiplier).toInt().coerceIn(360, 960)
    val safeMin = (baseDpi * 1.10f).toInt()
    val safeMax = (baseDpi * 1.90f).toInt().coerceAtMost(960)
    val warningHigh = recommended > 780

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { SectionHeader("CALCULADORA DE DPI", "Referências seguras de menor largura (dp)") }
        item {
            NeonCard {
                Text(
                    "Tela detectada: ${deviceWidthPx}px • Densidade: $deviceDensityDpi dpi",
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonCyan
                )
                Spacer(Modifier.height(12.dp))
                NeonSliderRow("Menor largura original (sw)", baseDpi, 320..520, { baseDpi = it }, " dp")
                Spacer(Modifier.height(8.dp))
                Text("Sensação desejada", style = MaterialTheme.typography.labelLarge, color = Color.White)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    modes.forEach { (id, label) ->
                        NeonChip(label, targetSens == id) { targetSens = id }
                    }
                }
            }
        }
        item {
            NeonCard(borderColor = if (warningHigh) NeonAmber else NeonEmerald) {
                Text("DPI DE REFERÊNCIA SUGERIDA", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Spacer(Modifier.height(4.dp))
                Text(
                    "$recommended",
                    style = MaterialTheme.typography.displaySmall,
                    color = if (warningHigh) NeonAmber else NeonEmerald
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Faixa segura estimada: $safeMin a $safeMax dp",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (warningHigh) Icons.Filled.Warning else Icons.Filled.Info,
                        contentDescription = null,
                        tint = if (warningHigh) NeonAmber else NeonCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (warningHigh)
                            "Atenção: valores muito altos deixam ícones e textos bem pequenos. Teste gradualmente!"
                        else
                            "Sempre anote o valor original nas Opções do Desenvolvedor antes de alterar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

// 7. Comparador Pro
@Composable
fun ComparatorProScreen(
    profiles: List<SensitivityProfile>,
    onMarkUsed: () -> Unit
) {
    val allOptions = remember(profiles) {
        if (profiles.size >= 2) profiles
        else (profiles + SensixPresets.characters.take(2).map { it.profile }).distinctBy { it.name }
    }
    var indexA by remember { mutableIntStateOf(0) }
    var indexB by remember { mutableIntStateOf(if (allOptions.size > 1) 1 else 0) }
    val pA = allOptions.getOrElse(indexA) { SensixPresets.characters.first().profile }
    val pB = allOptions.getOrElse(indexB) { SensixPresets.weapons.first().profile }

    val primary = MaterialTheme.colorScheme.primary
    val secondary = LocalSensixExtras.current.accentSecondary

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { SectionHeader("COMPARADOR PRO", "Compare dois perfis lado a lado") }
        item {
            NeonCard {
                Text("Perfil A", style = MaterialTheme.typography.labelMedium, color = primary)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(allOptions.size) { i ->
                        NeonChip(allOptions[i].name.take(18), indexA == i) {
                            indexA = i
                            onMarkUsed()
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Perfil B", style = MaterialTheme.typography.labelMedium, color = secondary)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(allOptions.size) { i ->
                        NeonChip(allOptions[i].name.take(18), indexB == i) {
                            indexB = i
                            onMarkUsed()
                        }
                    }
                }
            }
        }
        item {
            val metrics = listOf(
                Triple("Geral", pA.general, pB.general),
                Triple("Red Dot", pA.redDot, pB.redDot),
                Triple("Mira 2x", pA.scope2x, pB.scope2x),
                Triple("Mira 4x", pA.scope4x, pB.scope4x),
                Triple("AWM", pA.awmScope, pB.awmScope),
                Triple("Olhadinha", pA.freeLook, pB.freeLook),
                Triple("Botão Tiro %", pA.fireButtonSize, pB.fireButtonSize)
            )
            NeonCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(pA.name.take(16), style = MaterialTheme.typography.titleMedium, color = primary)
                    Icon(Icons.Filled.CompareArrows, null, tint = TextSecondary)
                    Text(pB.name.take(16), style = MaterialTheme.typography.titleMedium, color = secondary)
                }
                Spacer(Modifier.height(12.dp))
                metrics.forEach { (label, a, b) ->
                    val diff = a - b
                    Column(Modifier.padding(vertical = 5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("$a", style = MaterialTheme.typography.labelMedium, color = primary)
                            Text(
                                "$label (${if (diff >= 0) "+$diff" else "$diff"})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White
                            )
                            Text("$b", style = MaterialTheme.typography.labelMedium, color = secondary)
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            LinearProgressIndicator(
                                progress = { (a / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(4.dp)),
                                color = primary,
                                trackColor = VoidBlack
                            )
                            LinearProgressIndicator(
                                progress = { (b / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(4.dp)),
                                color = secondary,
                                trackColor = VoidBlack
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    NeonBadge("DPI A: ${pA.dpi}", primary)
                    NeonBadge("DPI B: ${pB.dpi}", secondary)
                }
            }
        }
    }
}

// 8. Sensi Aleatória
@Composable
fun SensiRandomScreen(onSaveProfile: (SensitivityProfile) -> Unit) {
    var current by remember { mutableStateOf(generateRandomProfile()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { SectionHeader("SENSI ALEATÓRIA", "Gere combinações balanceadas com um toque") }
        item {
            NeonCard {
                Text(current.name, style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(current.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Spacer(Modifier.height(12.dp))
                SensiMetricsGrid(current)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeonGradientButton(
                        text = "SORTEAR NOVA",
                        icon = Icons.Filled.Casino,
                        modifier = Modifier.weight(1f),
                        testTag = "random_sensi_btn",
                        onClick = { current = generateRandomProfile() }
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ElevatedSurface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .height(52.dp)
                            .clickable { onSaveProfile(current) }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                            Icon(Icons.Filled.Save, "Salvar", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

private fun generateRandomProfile(): SensitivityProfile {
    val styles = listOf("Rush", "Equilibrado", "Agressivo", "X1", "Sniper")
    val style = styles.random()
    val gen = Random.nextInt(86, 101)
    return SensitivityProfile(
        name = "Aleatória $style #${Random.nextInt(100, 999)}",
        description = "Combinação balanceada gerada automaticamente.",
        source = "Aleatória",
        playStyle = style,
        general = gen,
        redDot = (gen - Random.nextInt(2, 9)).coerceIn(60, 100),
        scope2x = Random.nextInt(72, 94),
        scope4x = Random.nextInt(62, 85),
        awmScope = Random.nextInt(38, 65),
        freeLook = Random.nextInt(55, 86),
        dpi = listOf(440, 480, 520, 560, 600, 640, 720).random(),
        fireButtonSize = Random.nextInt(44, 59)
    )
}

// 9. Sensi Personalizada
@Composable
fun SensiCustomScreen(onSaveProfile: (SensitivityProfile) -> Unit) {
    var name by remember { mutableStateOf("Minha Sensi Ultra") }
    var general by remember { mutableIntStateOf(96) }
    var redDot by remember { mutableIntStateOf(91) }
    var scope2x by remember { mutableIntStateOf(82) }
    var scope4x by remember { mutableIntStateOf(74) }
    var awm by remember { mutableIntStateOf(52) }
    var freeLook by remember { mutableIntStateOf(68) }
    var dpi by remember { mutableIntStateOf(580) }
    var fireBtn by remember { mutableIntStateOf(52) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SectionHeader("SENSI PERSONALIZADA", "Ajuste cada controle do seu jeito") }
        item {
            NeonCard {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome da configuração") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                Spacer(Modifier.height(10.dp))
                NeonSliderRow("Geral", general, 0..100, { general = it })
                NeonSliderRow("Ponto Vermelho (Red Dot)", redDot, 0..100, { redDot = it })
                NeonSliderRow("Mira 2x", scope2x, 0..100, { scope2x = it })
                NeonSliderRow("Mira 4x", scope4x, 0..100, { scope4x = it })
                NeonSliderRow("Mira AWM", awm, 0..100, { awm = it })
                NeonSliderRow("Olhadinha", freeLook, 0..100, { freeLook = it })
                NeonSliderRow("DPI de referência", dpi, 360..960, { dpi = it })
                NeonSliderRow("Tamanho do botão de tiro", fireBtn, 15..100, { fireBtn = it }, "%")
                Spacer(Modifier.height(8.dp))
                NeonGradientButton(
                    text = "SALVAR SENSI PERSONALIZADA",
                    icon = Icons.Filled.Save,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onSaveProfile(
                            SensitivityProfile(
                                name = name.ifBlank { "Personalizada" },
                                description = "Configuração ajustada manualmente.",
                                source = "Personalizada",
                                general = general,
                                redDot = redDot,
                                scope2x = scope2x,
                                scope4x = scope4x,
                                awmScope = awm,
                                freeLook = freeLook,
                                dpi = dpi,
                                fireButtonSize = fireBtn
                            )
                        )
                    }
                )
            }
        }
    }
}

// 10. Gerador de Perfil
@Composable
fun ProfileGeneratorScreen(onSaveProfile: (SensitivityProfile) -> Unit) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var device by remember { mutableStateOf("Android 13 • 90Hz") }
    var style by remember { mutableStateOf("Rush") }
    val styles = listOf("Rush", "Equilibrado", "Agressivo", "Suporte", "Sniper")

    var preview by remember { mutableStateOf<SensitivityProfile?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SectionHeader("GERADOR DE PERFIL", "Crie perfis completos com nome e descrição") }
        item {
            NeonCard {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do perfil (ex: Rei do CS)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descrição / observações") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = device,
                    onValueChange = { device = it },
                    label = { Text("Modelo / aparelho") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                Spacer(Modifier.height(12.dp))
                Text("Estilo", style = MaterialTheme.typography.labelLarge, color = Color.White)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(styles) { s -> NeonChip(s, style == s) { style = s } }
                }
                Spacer(Modifier.height(14.dp))
                NeonGradientButton(
                    text = "GERAR E SALVAR PERFIL",
                    icon = Icons.Filled.Save,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "save_generated_profile_btn",
                    onClick = {
                        val base = computeSmartSensi(
                            deviceType = "Intermediário",
                            hz = 90,
                            style = style,
                            dpi = 580
                        )
                        val finalProfile = base.copy(
                            name = name.ifBlank { "Perfil $style Ultra" },
                            description = description.ifBlank { "Criado no Gerador de Perfil IUDI SENSIX." },
                            deviceType = device.ifBlank { "Android" },
                            source = "Gerador"
                        )
                        preview = finalProfile
                        onSaveProfile(finalProfile)
                    }
                )
            }
        }
        preview?.let { p ->
            item {
                NeonCard(borderColor = NeonEmerald) {
                    Text("Perfil criado: ${p.name}", style = MaterialTheme.typography.titleMedium, color = NeonEmerald)
                    Spacer(Modifier.height(8.dp))
                    SensiMetricsGrid(p)
                }
            }
        }
    }
}

@Composable
fun NeonChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = primary.copy(alpha = 0.25f),
            selectedLabelColor = Color.White,
            containerColor = CardSurface,
            labelColor = TextSecondary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            selectedBorderColor = primary,
            borderColor = primary.copy(alpha = 0.3f)
        )
    )
}
