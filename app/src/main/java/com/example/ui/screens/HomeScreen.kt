package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppPreferences
import com.example.data.model.FreeFireStatus
import com.example.data.model.SensixPresets
import com.example.ui.components.NeonBadge
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.SectionHeader
import com.example.ui.navigation.Routes
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.LocalSensixExtras
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonRed
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

@Composable
fun HomeScreen(
    freeFireStatus: FreeFireStatus,
    preferences: AppPreferences,
    profilesCount: Int,
    favoritesCount: Int,
    unlockedAchievements: Int,
    totalAchievements: Int,
    unreadNotifications: Int,
    onNavigate: (String) -> Unit,
    onOpenFreeFire: (Boolean) -> Unit,
    onToggleAutoOpen: (Boolean) -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = LocalSensixExtras.current.accentSecondary

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(198.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(
                        1.dp,
                        Brush.linearGradient(listOf(primary, secondary.copy(alpha = 0.6f))),
                        RoundedCornerShape(24.dp)
                    )
            ) {
                Image(
                    painter = painterResource(R.drawable.img_hero_sensix_1797976284812),
                    contentDescription = "Banner Iudi Sensix Ultra AI 2.0",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    VoidBlack.copy(alpha = 0.92f),
                                    VoidBlack.copy(alpha = 0.62f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NeonBadge("ULTRA AI 2.0", primary)
                        if (unreadNotifications > 0) {
                            NeonBadge("$unreadNotifications aviso(s)", NeonAmber)
                        }
                    }
                    Column {
                        Text(
                            text = "IUDI SENSIX",
                            style = MaterialTheme.typography.displaySmall,
                            color = Color.White
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Sensibilidade, HUD, treinos gamer e IA em um só lugar.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.fillMaxWidth(0.75f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = primary.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, primary),
                            modifier = Modifier
                                .clickable { onNavigate(Routes.SENSI_AI_PRO) }
                                .testTag("hero_sensi_ai_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Sensi AI Pro", style = MaterialTheme.typography.labelLarge, color = Color.White)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CardSurface.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, primary.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .clickable { onNavigate(Routes.SEARCH) }
                                .testTag("hero_search_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Search, null, tint = primary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Buscar", style = MaterialTheme.typography.labelLarge, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // Free Fire Launcher Card
        item {
            NeonCard(borderColor = if (freeFireStatus.isAnyInstalled) NeonEmerald.copy(alpha = 0.65f) else NeonRed.copy(alpha = 0.55f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(
                                        if (freeFireStatus.isAnyInstalled) listOf(NeonEmerald, NeonCyan)
                                        else listOf(NeonRed, secondary)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.SportsEsports, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("FREE FIRE LAUNCHER", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text(
                                text = when {
                                    freeFireStatus.freeFireInstalled && freeFireStatus.freeFireMaxInstalled -> "FF e FF MAX detectados"
                                    freeFireStatus.freeFireInstalled -> "Free Fire instalado"
                                    freeFireStatus.freeFireMaxInstalled -> "Free Fire MAX instalado"
                                    else -> "Jogo não instalado neste aparelho"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (freeFireStatus.isAnyInstalled) NeonEmerald else NeonRed
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeonGradientButton(
                        text = "ABRIR FREE FIRE",
                        icon = Icons.Filled.PlayArrow,
                        onClick = { onOpenFreeFire(false) },
                        modifier = Modifier.weight(1f),
                        testTag = "open_free_fire_button"
                    )
                    if (freeFireStatus.freeFireMaxInstalled) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = ElevatedSurface,
                            border = BorderStroke(1.dp, primary.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .height(52.dp)
                                .clickable { onOpenFreeFire(true) }
                                .testTag("open_free_fire_max_button")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                                Text("MAX", style = MaterialTheme.typography.labelLarge, color = primary)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Abrir Free Fire ao iniciar o app",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                        Text(
                            "Opcional e visível (respeita restrições do Android)",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = preferences.autoOpenFreeFire,
                        onCheckedChange = onToggleAutoOpen,
                        modifier = Modifier.testTag("auto_open_ff_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = primary
                        )
                    )
                }
            }
        }

        // Stats Row
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickStatTile(
                    icon = Icons.Filled.History,
                    label = "Perfis",
                    value = "$profilesCount",
                    color = primary,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(Routes.HISTORY) }
                )
                QuickStatTile(
                    icon = Icons.Filled.Star,
                    label = "Favoritos",
                    value = "$favoritesCount",
                    color = NeonAmber,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(Routes.FAVORITES) }
                )
                QuickStatTile(
                    icon = Icons.Filled.EmojiEvents,
                    label = "Medalhas",
                    value = "$unlockedAchievements/$totalAchievements",
                    color = NeonCyan,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(Routes.ACHIEVEMENTS) }
                )
            }
        }

        // IA IUDI ULTRA Spotlight
        item {
            NeonCard(onClick = { onNavigate(Routes.AI_CHAT) }, modifier = Modifier.testTag("home_ai_card")) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.img_ai_core_1797976283045),
                        contentDescription = "Núcleo IA IUDI ULTRA",
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, primary, CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("IA IUDI ULTRA", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            NeonBadge("DEMO", NeonAmber)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Converse sobre Free Fire, tecnologia, jogos e estudos. Ative o Firebase para respostas ao vivo com Gemini.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = primary)
                }
            }
        }

        // Quick Access Carousel
        item {
            SectionHeader(
                title = "ATALHOS RÁPIDOS",
                subtitle = "Acesse suas funções favoritas",
                actionLabel = "Ver 20",
                onAction = { onNavigate(Routes.CATALOG) }
            )
            Spacer(Modifier.height(8.dp))
            val quickTools = listOf(
                Triple("Sensi AI Pro", Icons.Filled.AutoAwesome, Routes.SENSI_AI_PRO),
                Triple("HUD AI", Icons.Filled.Gamepad, Routes.HUD_AI),
                Triple("Calc. DPI", Icons.Filled.Tune, Routes.DPI_CALCULATOR),
                Triple("Treino Capa", Icons.Filled.Bolt, Routes.TRAIN_CAPA),
                Triple("Monitor", Icons.Filled.Memory, Routes.PERFORMANCE_MONITOR),
                Triple("Favoritos", Icons.Filled.Favorite, Routes.FAVORITES)
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(quickTools) { (label, icon, route) ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, primary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .width(114.dp)
                            .clickable { onNavigate(route) }
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(primary.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, null, tint = primary, modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                label,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Featured 20 options preview
        item {
            SectionHeader(
                title = "DESTAQUES 2.0",
                subtitle = "Todas as 20 opções prontas para uso"
            )
        }
        items(SensixPresets.toolCatalog.take(6)) { tool ->
            NeonCard(onClick = { onNavigate(tool.route) }, contentPadding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "%02d".format(tool.number),
                            style = MaterialTheme.typography.labelMedium,
                            color = primary
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(tool.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            if (tool.requiresInternet) {
                                NeonBadge("Internet*", NeonCyan)
                            }
                        }
                        Text(tool.subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                }
            }
        }
        item {
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun QuickStatTile(
    icon: ImageVector,
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    NeonCard(modifier = modifier, contentPadding = 12.dp, onClick = onClick) {
        Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(6.dp))
        Text(value, style = MaterialTheme.typography.titleLarge, color = Color.White)
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, maxLines = 1)
    }
}
