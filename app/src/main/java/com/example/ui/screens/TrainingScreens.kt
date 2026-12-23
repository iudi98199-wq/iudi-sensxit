package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TrainingRecordEntity
import com.example.data.model.SensixPresets
import com.example.ui.components.NeonBadge
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.LocalSensixExtras
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonRed
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.random.Random

@Composable
fun TrainingsHubScreen(
    records: List<TrainingRecordEntity>,
    onNavigate: (String) -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val tools = SensixPresets.toolCatalog.filter { it.category == "Treinos" || it.route == "gamer_timer" }
    val recMap = remember(records) { records.associateBy { it.trainingType } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("TREINOS GAMER", "Evolua capa, reflexo, precisão e movimentação")
        }
        items(tools) { tool ->
            val recText = when (tool.route) {
                "train_capa" -> "Recorde: ${recMap["capa"]?.bestScore ?: 0} capas"
                "train_reflex" -> {
                    val ms = recMap["reflex"]?.bestScore ?: 0
                    if (ms > 0) "Melhor: $ms ms" else "Sem recorde ainda"
                }
                "train_precision" -> "Recorde: ${recMap["precision"]?.bestScore ?: 0} pts"
                "train_movement" -> "Recorde: ${recMap["movement"]?.bestScore ?: 0} seq."
                else -> "Temporizador de partidas"
            }
            NeonCard(onClick = { onNavigate(tool.route) }) {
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
                        Spacer(Modifier.height(4.dp))
                        NeonBadge(recText, NeonCyan)
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = primary)
                }
            }
        }
    }
}

// 11. Treino de Capa
@Composable
fun TrainCapaScreen(onRecordScore: (String, Int) -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = LocalSensixExtras.current.accentSecondary

    var hits by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var attempts by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("Arraste o dedo para cima dentro da arena para simular a puxada de capa!") }
    var feedbackColor by remember { mutableStateOf(TextSecondary) }
    var trailPoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var targetXFrac by remember { mutableFloatStateOf(0.5f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("TREINO DE CAPA", "Puxada vertical ou em J até a linha da cabeça")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NeonBadge("Capas: $hits", NeonEmerald, Modifier.weight(1f))
            NeonBadge("Sequência: $streak", NeonAmber, Modifier.weight(1f))
            NeonBadge("Tentativas: $attempts", primary, Modifier.weight(1f))
        }
        NeonCard(modifier = Modifier.weight(1f), contentPadding = 8.dp) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(VoidBlack)
                    .pointerInput(Unit) {
                        var startOffset = Offset.Zero
                        val pts = mutableListOf<Offset>()
                        detectDragGestures(
                            onDragStart = { start ->
                                startOffset = start
                                pts.clear()
                                pts.add(start)
                                trailPoints = pts.toList()
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                pts.add(change.position)
                                trailPoints = pts.toList()
                            },
                            onDragEnd = {
                                val end = pts.lastOrNull() ?: startOffset
                                val dy = startOffset.y - end.y
                                val dx = abs(end.x - startOffset.x)
                                attempts++
                                when {
                                    dy in 90f..560f && dx < 240f -> {
                                        hits++
                                        streak++
                                        feedback = "CAPA PERFEITO! Puxada de ${dy.toInt()}px • desvio ${dx.toInt()}px"
                                        feedbackColor = NeonEmerald
                                        targetXFrac = Random.nextFloat() * 0.56f + 0.22f
                                        onRecordScore("capa", hits)
                                    }
                                    dy > 560f -> {
                                        streak = 0
                                        feedback = "PASSOU DA CABEÇA! Puxada muito forte (${dy.toInt()}px)."
                                        feedbackColor = NeonAmber
                                    }
                                    else -> {
                                        streak = 0
                                        feedback = "Ficou no peito! Puxe mais firme para cima."
                                        feedbackColor = NeonRed
                                    }
                                }
                            }
                        )
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Head target silhouette
                    val tx = size.width * targetXFrac
                    val headY = size.height * 0.24f
                    drawCircle(NeonRed.copy(alpha = 0.25f), radius = 42.dp.toPx(), center = Offset(tx, headY))
                    drawCircle(NeonRed, radius = 26.dp.toPx(), center = Offset(tx, headY), style = Stroke(3.dp.toPx()))
                    drawCircle(NeonAmber, radius = 6.dp.toPx(), center = Offset(tx, headY))

                    // Body hint
                    drawLine(TextSecondary.copy(alpha = 0.35f), Offset(tx, headY + 28.dp.toPx()), Offset(tx, headY + 120.dp.toPx()), strokeWidth = 10.dp.toPx(), cap = StrokeCap.Round)

                    // Head line guide
                    drawLine(NeonEmerald.copy(alpha = 0.25f), Offset(0f, headY), Offset(size.width, headY), strokeWidth = 2f)

                    // Fire button zone
                    val fireCenter = Offset(size.width * 0.5f, size.height * 0.80f)
                    drawCircle(primary.copy(alpha = 0.18f), radius = 38.dp.toPx(), center = fireCenter)
                    drawCircle(primary, radius = 38.dp.toPx(), center = fireCenter, style = Stroke(2.dp.toPx()))

                    // Draw swipe trail
                    if (trailPoints.size > 1) {
                        val path = Path().apply {
                            moveTo(trailPoints.first().x, trailPoints.first().y)
                            trailPoints.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(
                            path = path,
                            brush = Brush.verticalGradient(listOf(secondary, primary)),
                            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
                Text(
                    text = feedback,
                    style = MaterialTheme.typography.bodyMedium,
                    color = feedbackColor,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(12.dp)
                )
            }
        }
        NeonGradientButton(
            text = "REINICIAR SESSÃO",
            icon = Icons.Filled.Refresh,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                hits = 0
                streak = 0
                attempts = 0
                trailPoints = emptyList()
                feedback = "Pronto! Arraste do círculo inferior até a altura da cabeça."
                feedbackColor = TextSecondary
            }
        )
    }
}

// 12. Treino de Reflexo
@Composable
fun TrainReflexScreen(onRecordBestMs: (String, Int) -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    // 0=idle, 1=waiting, 2=go, 3=result, 4=tooEarly
    var phase by remember { mutableIntStateOf(0) }
    var goTimestamp by remember { mutableLongStateOf(0L) }
    var lastMs by remember { mutableIntStateOf(0) }
    val history = remember { mutableStateListOf<Int>() }

    LaunchedEffect(phase) {
        if (phase == 1) {
            delay(Random.nextLong(1400L, 4200L))
            goTimestamp = System.currentTimeMillis()
            phase = 2
        }
    }

    val boxColor = when (phase) {
        1 -> NeonRed.copy(alpha = 0.25f)
        2 -> NeonEmerald.copy(alpha = 0.35f)
        4 -> NeonAmber.copy(alpha = 0.25f)
        else -> CardSurface
    }
    val borderCol = when (phase) {
        1 -> NeonRed
        2 -> NeonEmerald
        4 -> NeonAmber
        else -> primary
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader("TREINO DE REFLEXO", "Toque assim que o painel ficar VERDE")
        if (history.isNotEmpty()) {
            val avg = history.average().toInt()
            val best = history.minOrNull() ?: 0
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NeonBadge("Último: ${lastMs}ms", NeonCyan, Modifier.weight(1f))
                NeonBadge("Média: ${avg}ms", primary, Modifier.weight(1f))
                NeonBadge("Melhor: ${best}ms", NeonEmerald, Modifier.weight(1f))
            }
        }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .border(2.dp, borderCol, RoundedCornerShape(24.dp))
                .clickable {
                    when (phase) {
                        0, 3, 4 -> phase = 1
                        1 -> phase = 4
                        2 -> {
                            val reaction = (System.currentTimeMillis() - goTimestamp).toInt().coerceAtLeast(1)
                            lastMs = reaction
                            history.add(0, reaction)
                            if (history.size > 10) history.removeAt(history.lastIndex)
                            phase = 3
                            onRecordBestMs("reflex", reaction)
                        }
                    }
                }
                .testTag("reflex_pad"),
            color = boxColor
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(24.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = when (phase) {
                            0 -> "TOQUE PARA INICIAR"
                            1 -> "AGUARDE..."
                            2 -> "TOQUE AGORA!"
                            3 -> "$lastMs ms"
                            else -> "CEDO DEMAIS!"
                        },
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = when (phase) {
                            0 -> "Meça sua reação em milissegundos."
                            1 -> "Não toque ainda, espere ficar verde."
                            2 -> "Reação imediata!"
                            3 -> "Toque novamente para repetir."
                            else -> "Espere o sinal verde. Toque para tentar de novo."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

// 13. Treino de Precisão
@Composable
fun TrainPrecisionScreen(onRecordScore: (String, Int) -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    var running by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(20) }
    var score by remember { mutableIntStateOf(0) }
    var targetX by remember { mutableFloatStateOf(0.5f) }
    var targetY by remember { mutableFloatStateOf(0.5f) }

    LaunchedEffect(running) {
        if (running) {
            timeLeft = 20
            score = 0
            while (timeLeft > 0 && running) {
                delay(1000)
                timeLeft--
            }
            running = false
            onRecordScore("precision", score)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("TREINO DE PRECISÃO", "Acerte o máximo de alvos em 20 segundos")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NeonBadge("Pontos: $score", NeonEmerald, Modifier.weight(1f))
            NeonBadge("Tempo: ${timeLeft}s", if (timeLeft <= 5 && running) NeonRed else NeonCyan, Modifier.weight(1f))
        }
        NeonCard(modifier = Modifier.weight(1f), contentPadding = 8.dp) {
            androidx.compose.foundation.layout.BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(VoidBlack)
            ) {
                val w = maxWidth
                val h = maxHeight
                if (running) {
                    val targetSize = 56.dp
                    Box(
                        modifier = Modifier
                            .padding(
                                start = ((w - targetSize) * targetX).coerceAtLeast(0.dp),
                                top = ((h - targetSize) * targetY).coerceAtLeast(0.dp)
                            )
                            .size(targetSize)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(NeonRed, primary)))
                            .border(2.dp, Color.White, CircleShape)
                            .clickable {
                                score++
                                targetX = Random.nextFloat().coerceIn(0.05f, 0.95f)
                                targetY = Random.nextFloat().coerceIn(0.05f, 0.95f)
                            }
                            .testTag("precision_target"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(Modifier.size(14.dp).clip(CircleShape).background(Color.White))
                    }
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                if (score > 0) "Fim de treino: $score acertos!" else "Desafio de 20s pronto",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Toque nos alvos assim que aparecerem.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
        NeonGradientButton(
            text = if (running) "EM ANDAMENTO..." else "INICIAR DESAFIO (20s)",
            icon = Icons.Filled.PlayArrow,
            enabled = !running,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                targetX = Random.nextFloat().coerceIn(0.1f, 0.9f)
                targetY = Random.nextFloat().coerceIn(0.1f, 0.9f)
                running = true
            }
        )
    }
}

// 14. Treino de Movimentação
@Composable
fun TrainMovementScreen(onRecordScore: (String, Int) -> Unit) {
    val actions = listOf("TIRO", "AGACHAR", "GELO", "PULAR", "CORRER")
    var sequence by remember { mutableStateOf(List(3) { actions.random() }) }
    var stepIndex by remember { mutableIntStateOf(0) }
    var completed by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("Toque nos botões na ordem exibida!") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader("TREINO DE MOVIMENTAÇÃO", "Coordenação de dedos para gelo agachado e rush")
        NeonBadge("Sequências completas: $completed", NeonEmerald)
        NeonCard {
            Text("SEQUÊNCIA ATUAL", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                sequence.forEachIndexed { idx, action ->
                    val done = idx < stepIndex
                    val current = idx == stepIndex
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            done -> NeonEmerald.copy(alpha = 0.25f)
                            current -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                            else -> ElevatedSurface
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                done -> NeonEmerald
                                current -> MaterialTheme.colorScheme.primary
                                else -> Color.Transparent
                            }
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                            Text(action, style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(status, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        Spacer(Modifier.weight(1f))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            actions.chunked(3).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { action ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(68.dp)
                                .clickable {
                                    if (action == sequence[stepIndex]) {
                                        stepIndex++
                                        if (stepIndex >= sequence.size) {
                                            completed++
                                            onRecordScore("movement", completed)
                                            sequence = List(minOf(3 + (completed / 3), 5)) { actions.random() }
                                            stepIndex = 0
                                            status = "Perfeito! Nova sequência gerada."
                                        } else {
                                            status = "Acertou $action! Continue..."
                                        }
                                    } else {
                                        stepIndex = 0
                                        status = "Errou! Comece novamente por ${sequence.first()}."
                                    }
                                },
                            shape = RoundedCornerShape(18.dp),
                            color = CardSurface,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(action, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 15. Cronômetro Gamer
@Composable
fun GamerTimerScreen() {
    val primary = MaterialTheme.colorScheme.primary
    var isCountdown by remember { mutableStateOf(false) }
    var running by remember { mutableStateOf(false) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    var countdownTotalSec by remember { mutableIntStateOf(180) }
    val laps = remember { mutableStateListOf<String>() }

    LaunchedEffect(running, isCountdown) {
        while (running) {
            delay(100)
            if (isCountdown) {
                elapsedMs = (elapsedMs + 100).coerceAtMost(countdownTotalSec * 1000L)
                if (elapsedMs >= countdownTotalSec * 1000L) {
                    running = false
                }
            } else {
                elapsedMs += 100
            }
        }
    }

    val displayMs = if (isCountdown) (countdownTotalSec * 1000L - elapsedMs).coerceAtLeast(0L) else elapsedMs
    val minutes = (displayMs / 60000L)
    val seconds = (displayMs % 60000L) / 1000L
    val tenths = (displayMs % 1000L) / 100L
    val formatted = "%02d:%02d.%d".format(minutes, seconds, tenths)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader("CRONÔMETRO GAMER", "Controle de rounds, safe zones e treinos")
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NeonChip("Livre", !isCountdown) {
                    running = false; elapsedMs = 0L; isCountdown = false
                }
                NeonChip("Safe 3m", isCountdown && countdownTotalSec == 180) {
                    running = false; elapsedMs = 0L; isCountdown = true; countdownTotalSec = 180
                }
                NeonChip("Round 90s", isCountdown && countdownTotalSec == 90) {
                    running = false; elapsedMs = 0L; isCountdown = true; countdownTotalSec = 90
                }
                NeonChip("Pomodoro 25m", isCountdown && countdownTotalSec == 1500) {
                    running = false; elapsedMs = 0L; isCountdown = true; countdownTotalSec = 1500
                }
            }
        }
        item {
            NeonCard {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 26.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        formatted,
                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 42.sp, fontWeight = FontWeight.Bold),
                        color = if (isCountdown && displayMs < 10000L) NeonRed else Color.White
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeonGradientButton(
                        text = if (running) "PAUSAR" else "INICIAR",
                        icon = if (running) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        modifier = Modifier.weight(1f),
                        onClick = { running = !running }
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ElevatedSurface,
                        border = BorderStroke(1.dp, primary),
                        modifier = Modifier
                            .height(52.dp)
                            .clickable {
                                if (running) laps.add(0, formatted)
                                else { elapsedMs = 0L; laps.clear() }
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                            Icon(
                                if (running) Icons.Filled.Flag else Icons.Filled.Refresh,
                                contentDescription = if (running) "Marcar volta" else "Zerar",
                                tint = primary
                            )
                        }
                    }
                }
            }
        }
        if (laps.isNotEmpty()) {
            item { Text("MARCAÇÕES / VOLTAS", style = MaterialTheme.typography.labelMedium, color = TextSecondary) }
            items(laps.size) { idx ->
                NeonCard(contentPadding = 12.dp) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Marcação #${laps.size - idx}", style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
                        Text(laps[idx], style = MaterialTheme.typography.labelMedium, color = primary)
                    }
                }
            }
        }
    }
}
