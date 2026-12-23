package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.components.NeonBadge
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextSecondary

@Composable
fun MassinhaGraphicsScreen(
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    onOpenFreeFire: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "MASSINHA FPS",
                subtitle = "Perfil visual simplificado para priorizar fluidez"
            )
        }
        item {
            NeonCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) {
                        Text("Ativar modo MASSINHA", color = Color.White, style = MaterialTheme.typography.titleMedium)
                        Text(if (enabled) "Perfil selecionado" else "Perfil padrão selecionado", color = TextSecondary)
                    }
                    Switch(checked = enabled, onCheckedChange = onEnabledChange)
                }
                Spacer(Modifier.height(10.dp))
                NeonBadge(if (enabled) "ATIVO NO IUDI" else "DESATIVADO", if (enabled) NeonEmerald else NeonCyan)
            }
        }
        item {
            NeonCard {
                Text("Configurações para aplicar no Free Fire", color = Color.White, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                SettingLine("Gráficos", "Suave")
                SettingLine("Sombras", "Desligadas")
                SettingLine("Alta resolução", "Desligada")
                SettingLine("Filtro", "Clássico / padrão")
                SettingLine("FPS", "Alto, se estiver estável")
            }
        }
        item {
            NeonCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.Icon(Icons.Filled.Info, contentDescription = null, tint = NeonCyan)
                    Text("O que este botão faz?", color = Color.White, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 8.dp))
                }
                Spacer(Modifier.height(6.dp))
                Text("O modo salva sua escolha dentro do IUDI SENSIX e mostra o preset recomendado. O Android não permite que este app altere diretamente as opções gráficas internas do Free Fire. Você precisa aplicar as opções manualmente no jogo.", color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                Text("Se houver aquecimento ou travamentos, teste FPS Normal e faça pausas para o aparelho esfriar.", color = TextSecondary)
            }
        }
        item {
            NeonGradientButton(
                text = "ABRIR FREE FIRE PARA APLICAR",
                icon = Icons.Filled.Gamepad,
                modifier = Modifier.fillMaxWidth(),
                onClick = onOpenFreeFire
            )
        }
    }
}

@Composable
private fun SettingLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = TextSecondary)
        Text(value, color = Color.White, style = MaterialTheme.typography.labelLarge)
    }
}
