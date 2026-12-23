package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ai.AiRepository
import com.example.data.model.HudPreset
import com.example.data.model.SensixPresets
import com.example.ui.components.NeonBadge
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.NeonSliderRow
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.LocalSensixExtras
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonRed
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import kotlinx.coroutines.launch

// 4. HUD AI
@Composable
fun HudAiScreen(aiRepository: AiRepository) {
    val scope = rememberCoroutineScope()
    var selectedPreset by remember { mutableStateOf(SensixPresets.hudPresets.first()) }
    var aiTip by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader("HUD AI", "Visualize layouts otimizados para 2, 3 e 4 dedos")
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SensixPresets.hudPresets.forEach { preset ->
                    NeonChip("${preset.fingers} Dedos", selectedPreset.id == preset.id) {
                        selectedPreset = preset
                        aiTip = null
                    }
                }
            }
        }
        item {
            NeonCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(selectedPreset.title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    NeonBadge(selectedPreset.style, NeonCyan)
                }
                Spacer(Modifier.height(6.dp))
                Text(selectedPreset.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Spacer(Modifier.height(12.dp))
                HudPreviewCanvas(selectedPreset)
                Spacer(Modifier.height(12.dp))
                Text(
                    "Botão de tiro recomendado: ${selectedPreset.fireButtonSize}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(10.dp))
                NeonGradientButton(
                    text = "GERAR DICA DA IA PARA ESTE HUD",
                    icon = Icons.Filled.AutoAwesome,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        scope.launch {
                            aiTip = aiRepository.suggestHudAdvice(
                                fingers = selectedPreset.fingers,
                                fireButtonSize = selectedPreset.fireButtonSize,
                                style = selectedPreset.style
                            ).text
                        }
                    }
                )
                aiTip?.let { tip ->
                    Spacer(Modifier.height(12.dp))
                    Surface(shape = RoundedCornerShape(12.dp), color = ElevatedSurface) {
                        Text(tip, style = MaterialTheme.typography.bodyMedium, color = Color.White, modifier = Modifier.padding(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun HudPreviewCanvas(preset: HudPreset) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = LocalSensixExtras.current.accentSecondary

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(VoidBlack)
            .border(1.dp, primary.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle tactical grid
            val step = 28.dp.toPx()
            var x = step
            while (x < size.width) {
                drawLine(primary.copy(alpha = 0.08f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                x += step
            }
            var y = step
            while (y < size.height) {
                drawLine(primary.copy(alpha = 0.08f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                y += step
            }

            // Draw controls
            preset.controls.forEach { ctrl ->
                val cx = ctrl.xFraction * size.width
                val cy = ctrl.yFraction * size.height
                val radius = (ctrl.sizeDp * 0.55f).dp.toPx()
                val tint = if (ctrl.label.contains("TIRO")) secondary else primary

                drawCircle(
                    color = tint.copy(alpha = 0.22f),
                    radius = radius,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = tint.copy(alpha = 0.9f),
                    radius = radius,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }
        // Overlay crisp labels at exact fraction coordinates
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
            val w = maxWidth
            val h = maxHeight
            preset.controls.forEach { ctrl ->
                Box(
                    modifier = Modifier
                        .padding(
                            start = (w * ctrl.xFraction - 22.dp).coerceAtLeast(0.dp),
                            top = (h * ctrl.yFraction - 9.dp).coerceAtLeast(0.dp)
                        )
                ) {
                    Text(
                        text = ctrl.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }
    }
}

// 5. Analisador de HUD
@Composable
fun HudAnalyzerScreen(onMarkAnalyzed: () -> Unit) {
    var fingers by remember { mutableIntStateOf(3) }
    var fireButton by remember { mutableIntStateOf(50) }
    var transparency by remember { mutableIntStateOf(45) }
    var separateIceWall by remember { mutableStateOf(true) }
    var thumbComfortable by remember { mutableStateOf(true) }

    var analysis by remember { mutableStateOf<Pair<Int, List<String>>?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { SectionHeader("ANALISADOR DE HUD", "Avalie sua configuração atual de 0 a 100") }
        item {
            NeonCard {
                Text("Quantidade de dedos", style = MaterialTheme.typography.labelLarge, color = Color.White)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf(2, 3, 4, 5)) { f ->
                        NeonChip("$f dedos", fingers == f) { fingers = f }
                    }
                }
                Spacer(Modifier.height(10.dp))
                NeonSliderRow("Tamanho do botão de tiro", fireButton, 20..95, { fireButton = it }, "%")
                NeonSliderRow("Transparência dos botões", transparency, 10..100, { transparency = it }, "%")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Gelo longe de botões acidentais", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                    Switch(
                        checked = separateIceWall,
                        onCheckedChange = { separateIceWall = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Posição confortável para os polegares", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                    Switch(
                        checked = thumbComfortable,
                        onCheckedChange = { thumbComfortable = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }
                Spacer(Modifier.height(10.dp))
                NeonGradientButton(
                    text = "ANALISAR MEU HUD",
                    icon = Icons.Filled.Analytics,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        var score = 50
                        val tips = mutableListOf<String>()
                        score += when (fingers) {
                            2 -> 10
                            3 -> 16
                            else -> 20
                        }
                        if (fireButton in 44..56) {
                            score += 15
                            tips.add("Botão de tiro em $fireButton%: excelente equilíbrio para puxada de capa.")
                        } else if (fireButton < 44) {
                            score += 6
                            tips.add("Botão de tiro pequeno ($fireButton%): considere subir para 46–52% para evitar falhas de toque.")
                        } else {
                            score += 7
                            tips.add("Botão de tiro grande ($fireButton%): pode limitar o curso vertical da puxada.")
                        }
                        if (transparency in 25..65) {
                            score += 5
                            tips.add("Boa transparência ($transparency%): melhora a visão do mapa sem perder referência.")
                        } else {
                            tips.add("Ajuste a transparência entre 30% e 60% para enxergar inimigos atrás dos botões.")
                        }
                        if (separateIceWall) score += 5 else tips.add("Afaste o botão de gelo de agachar/pular para evitar toques duplos.")
                        if (thumbComfortable) score += 5 else tips.add("Priorize conforto: dor nos dedos reduz sua velocidade em X1 e campeonatos.")
                        analysis = score.coerceIn(0, 100) to tips
                        onMarkAnalyzed()
                    }
                )
            }
        }
        analysis?.let { (score, tips) ->
            val scoreColor = when {
                score >= 85 -> NeonEmerald
                score >= 65 -> NeonAmber
                else -> NeonRed
            }
            item {
                NeonCard(borderColor = scoreColor) {
                    Text("PONTUAÇÃO DO HUD", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Text("$score / 100", style = MaterialTheme.typography.displaySmall, color = scoreColor)
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { score / 100f },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(6.dp)),
                        color = scoreColor,
                        trackColor = VoidBlack
                    )
                    Spacer(Modifier.height(12.dp))
                    tips.forEach { tip ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Filled.CheckCircle, null, tint = scoreColor, modifier = Modifier.padding(top = 2.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(tip, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
