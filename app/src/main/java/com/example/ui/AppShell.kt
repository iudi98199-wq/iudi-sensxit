package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.AmbientNeonBackground
import com.example.ui.components.AnimatedSplashOverlay
import com.example.ui.components.NeonBadge
import com.example.ui.components.NeonGradientButton
import com.example.ui.navigation.Routes
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.AiChatScreen
import com.example.ui.screens.BackupExportScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.ComparatorProScreen
import com.example.ui.screens.DpiCalculatorScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.GameBoosterScreen
import com.example.ui.screens.GamerTimerScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HudAiScreen
import com.example.ui.screens.HudAnalyzerScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.MassinhaGraphicsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PerformanceMonitorScreen
import com.example.ui.screens.ProfileGeneratorScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SensiAiProScreen
import com.example.ui.screens.SensiCharacterScreen
import com.example.ui.screens.SensiCustomScreen
import com.example.ui.screens.SensiHubScreen
import com.example.ui.screens.SensiRandomScreen
import com.example.ui.screens.SensiWeaponScreen
import com.example.ui.screens.TrainCapaScreen
import com.example.ui.screens.TrainMovementScreen
import com.example.ui.screens.TrainPrecisionScreen
import com.example.ui.screens.TrainReflexScreen
import com.example.ui.screens.TrainingsHubScreen
import com.example.ui.screens.TutorialScreen
import com.example.ui.screens.UltraCustomizeScreen
import com.example.ui.screens.UpdatesScreen
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DeepSurface
import com.example.ui.theme.IudiSensixTheme
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

private data class BottomNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IudiSensixApp(viewModel: MainViewModel) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val sessions by viewModel.chatSessions.collectAsStateWithLifecycle()
    val currentSessionId by viewModel.currentSessionId.collectAsStateWithLifecycle()
    val messages by viewModel.currentMessages.collectAsStateWithLifecycle()
    val isAiTyping by viewModel.isAiTyping.collectAsStateWithLifecycle()
    val ffStatus by viewModel.freeFireStatus.collectAsStateWithLifecycle()
    val showMissingDialog by viewModel.showMissingFreeFireDialog.collectAsStateWithLifecycle()
    val deviceSnapshot by viewModel.deviceSnapshot.collectAsStateWithLifecycle()
    val achievements by viewModel.achievements.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val trainingRecords by viewModel.trainingRecords.collectAsStateWithLifecycle()

    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }
    val favoritesCount = remember(profiles) { profiles.count { it.isFavorite } }
    val unlockedCount = remember(achievements) { achievements.count { it.unlocked } }

    var showSplash by remember { mutableStateOf(true) }
    val backStack = remember { mutableStateListOf(Routes.HOME) }
    val currentRoute = backStack.last()

    val bottomTabs = remember {
        listOf(
            BottomNavTab(Routes.HOME, "Início", Icons.Filled.Home),
            BottomNavTab(Routes.SENSI_HUB, "Sensi", Icons.Filled.Tune),
            BottomNavTab(Routes.TRAININGS_HUB, "Treinos", Icons.Filled.Bolt),
            BottomNavTab(Routes.AI_CHAT, "IA Ultra", Icons.Filled.AutoAwesome),
            BottomNavTab(Routes.MORE_HUB, "Mais", Icons.Filled.Apps)
        )
    }
    val topLevelRoutes = remember { bottomTabs.map { it.route }.toSet() }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun navigateTo(route: String) {
        if (currentRoute == route) return
        if (route in topLevelRoutes) {
            backStack.clear()
            backStack.add(route)
        } else {
            backStack.add(route)
        }
    }

    fun navigateBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    // Toast / Snackbar collector
    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Refresh device & Free Fire status when returning to app
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshDeviceAndGameStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler(enabled = drawerState.isOpen || backStack.size > 1) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            navigateBack()
        }
    }

    IudiSensixTheme(preferences = prefs) {
        val primary = MaterialTheme.colorScheme.primary

        Box(modifier = Modifier.fillMaxSize()) {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = DeepSurface,
                        drawerContentColor = Color.White,
                        modifier = Modifier.width(296.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(R.drawable.ic_iudi_sensix_fg_1797976282973),
                                    contentDescription = "Iudi Sensix",
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .border(1.5.dp, primary, CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text("IUDI SENSIX", style = MaterialTheme.typography.titleLarge, color = Color.White)
                                    NeonBadge("ULTRA AI 2.0", primary)
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            NeonGradientButton(
                                text = "ABRIR FREE FIRE",
                                icon = Icons.Filled.SportsEsports,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    viewModel.openFreeFire(false)
                                }
                            )
                            Spacer(Modifier.height(14.dp))
                            HorizontalDivider(color = primary.copy(alpha = 0.2f))
                            Spacer(Modifier.height(8.dp))

                            val drawerEntries = listOf(
                                Triple(Routes.HOME, "Início", Icons.Filled.Home),
                                Triple(Routes.AI_CHAT, "IA IUDI ULTRA", Icons.Filled.AutoAwesome),
                                Triple(Routes.CATALOG, "Todas as 20 Opções", Icons.Filled.Apps),
                                Triple(Routes.FAVORITES, "Favoritos ($favoritesCount)", Icons.Filled.Favorite),
                                Triple(Routes.HISTORY, "Histórico", Icons.Filled.History),
                                Triple(Routes.SEARCH, "Pesquisar", Icons.Filled.Search),
                                Triple(Routes.PERFORMANCE_MONITOR, "Monitor de Desempenho", Icons.Filled.Memory),
                                Triple(Routes.MASSINHA_GRAPHICS, "Gráficos MASSINHA FPS", Icons.Filled.Tune),
                                Triple(Routes.ACHIEVEMENTS, "Conquistas ($unlockedCount/${achievements.size})", Icons.Filled.EmojiEvents),
                                Triple(Routes.NOTIFICATIONS, "Notificações ($unreadCount)", Icons.Filled.Notifications),
                                Triple(Routes.ULTRA_CUSTOMIZE, "Personalização Ultra", Icons.Filled.Palette),
                                Triple(Routes.BACKUP, "Backup & Exportar", Icons.Filled.Backup),
                                Triple(Routes.TUTORIAL, "Tutorial", Icons.AutoMirrored.Filled.HelpOutline),
                                Triple(Routes.UPDATES, "Atualizações (v2.0.0)", Icons.Filled.SystemUpdate)
                            )
                            drawerEntries.forEach { (route, label, icon) ->
                                NavigationDrawerItem(
                                    label = { Text(label) },
                                    icon = { Icon(icon, null) },
                                    selected = currentRoute == route,
                                    onClick = {
                                        scope.launch { drawerState.close() }
                                        navigateTo(route)
                                    },
                                    colors = NavigationDrawerItemDefaults.colors(
                                        selectedContainerColor = primary.copy(alpha = 0.22f),
                                        selectedIconColor = primary,
                                        selectedTextColor = Color.White,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    ),
                                    shape = RoundedCornerShape(14.dp)
                                )
                            }
                        }
                    }
                }
            ) {
                AmbientNeonBackground {
                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = Routes.titleFor(currentRoute),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White
                                    )
                                },
                                navigationIcon = {
                                    if (currentRoute in topLevelRoutes) {
                                        IconButton(
                                            onClick = { scope.launch { drawerState.open() } },
                                            modifier = Modifier.testTag("drawer_menu_button")
                                        ) {
                                            Icon(Icons.Filled.Menu, contentDescription = "Abrir menu lateral", tint = Color.White)
                                        }
                                    } else {
                                        IconButton(
                                            onClick = { navigateBack() },
                                            modifier = Modifier.testTag("back_button")
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                                        }
                                    }
                                },
                                actions = {
                                    IconButton(
                                        onClick = { navigateTo(Routes.SEARCH) },
                                        modifier = Modifier.testTag("topbar_search_button")
                                    ) {
                                        Icon(Icons.Filled.Search, contentDescription = "Pesquisar", tint = TextSecondary)
                                    }
                                    IconButton(
                                        onClick = { navigateTo(Routes.NOTIFICATIONS) },
                                        modifier = Modifier.testTag("topbar_notifications_button")
                                    ) {
                                        BadgedBox(
                                            badge = {
                                                if (unreadCount > 0) {
                                                    Badge(containerColor = primary) {
                                                        Text("$unreadCount", color = Color.White)
                                                    }
                                                }
                                            }
                                        ) {
                                            Icon(Icons.Filled.Notifications, contentDescription = "Notificações", tint = TextSecondary)
                                        }
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = VoidBlack.copy(alpha = 0.72f)
                                )
                            )
                        },
                        bottomBar = {
                            NavigationBar(
                                containerColor = DeepSurface.copy(alpha = 0.96f),
                                tonalElevation = 8.dp
                            ) {
                                bottomTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTo(tab.route) },
                                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                                        label = { Text(tab.label, maxLines = 1) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = Color.White,
                                            selectedTextColor = primary,
                                            indicatorColor = primary.copy(alpha = 0.28f),
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        )
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (currentRoute) {
                                Routes.HOME -> HomeScreen(
                                    freeFireStatus = ffStatus,
                                    preferences = prefs,
                                    profilesCount = profiles.size,
                                    favoritesCount = favoritesCount,
                                    unlockedAchievements = unlockedCount,
                                    totalAchievements = achievements.size,
                                    unreadNotifications = unreadCount,
                                    onNavigate = ::navigateTo,
                                    onOpenFreeFire = { preferMax -> viewModel.openFreeFire(preferMax) },
                                    onToggleAutoOpen = viewModel::setAutoOpenFreeFire
                                )
                                Routes.SENSI_HUB -> SensiHubScreen(::navigateTo)
                                Routes.TRAININGS_HUB -> TrainingsHubScreen(trainingRecords, ::navigateTo)
                                Routes.AI_CHAT -> AiChatScreen(
                                    sessions = sessions,
                                    currentSessionId = currentSessionId,
                                    messages = messages,
                                    isTyping = isAiTyping,
                                    isLiveAiConnected = viewModel.aiRepository.isLiveAiConnected,
                                    onSendMessage = viewModel::sendChatMessage,
                                    onNewChat = viewModel::startNewChatSession,
                                    onSelectSession = viewModel::selectChatSession,
                                    onDeleteSession = viewModel::deleteChatSession
                                )
                                Routes.MORE_HUB -> MoreHubScreen(unreadCount, ::navigateTo)
                                Routes.SENSI_AI_PRO -> SensiAiProScreen(viewModel.aiRepository) { viewModel.saveProfile(it) }
                                Routes.SENSI_CHARACTER -> SensiCharacterScreen { viewModel.saveProfile(it) }
                                Routes.SENSI_WEAPON -> SensiWeaponScreen { viewModel.saveProfile(it) }
                                Routes.HUD_AI -> HudAiScreen(viewModel.aiRepository)
                                Routes.HUD_ANALYZER -> HudAnalyzerScreen { viewModel.unlockAchievement("hud_checked") }
                                Routes.DPI_CALCULATOR -> DpiCalculatorScreen(deviceSnapshot.screenWidthPx, deviceSnapshot.densityDpi)
                                Routes.COMPARATOR -> ComparatorProScreen(profiles) { viewModel.unlockAchievement("comparator_used") }
                                Routes.SENSI_RANDOM -> SensiRandomScreen { viewModel.saveProfile(it) }
                                Routes.SENSI_CUSTOM -> SensiCustomScreen { viewModel.saveProfile(it) }
                                Routes.PROFILE_GENERATOR -> ProfileGeneratorScreen { viewModel.saveProfile(it) }
                                Routes.TRAIN_CAPA -> TrainCapaScreen { type, score -> viewModel.recordTraining(type, score, false) }
                                Routes.TRAIN_REFLEX -> TrainReflexScreen { type, ms -> viewModel.recordTraining(type, ms, true) }
                                Routes.TRAIN_PRECISION -> TrainPrecisionScreen { type, score -> viewModel.recordTraining(type, score, false) }
                                Routes.TRAIN_MOVEMENT -> TrainMovementScreen { type, score -> viewModel.recordTraining(type, score, false) }
                                Routes.GAMER_TIMER -> GamerTimerScreen()
                                Routes.PERFORMANCE_MONITOR -> PerformanceMonitorScreen(deviceSnapshot, viewModel::refreshDeviceAndGameStatus)
                                Routes.MASSINHA_GRAPHICS -> MassinhaGraphicsScreen(
                                    enabled = prefs.massinhaModeEnabled,
                                    onEnabledChange = viewModel::setMassinhaModeEnabled,
                                    onOpenFreeFire = { viewModel.openFreeFire(false) }
                                )
                                Routes.GAME_BOOSTER -> GameBoosterScreen { viewModel.openFreeFire(false) }
                                Routes.NOTIFICATIONS -> NotificationsScreen(
                                    notifications = notifications,
                                    onMarkRead = viewModel::markNotificationRead,
                                    onMarkAllRead = viewModel::markAllNotificationsRead,
                                    onClearAll = viewModel::clearNotifications
                                )
                                Routes.ACHIEVEMENTS -> AchievementsScreen(achievements)
                                Routes.ULTRA_CUSTOMIZE -> UltraCustomizeScreen(
                                    preferences = prefs,
                                    onSelectPalette = viewModel::setPalette,
                                    onGlowChange = viewModel::setGlowIntensity,
                                    onAnimationsToggle = viewModel::setAnimationsEnabled,
                                    onCompactToggle = viewModel::setCompactUi
                                )
                                Routes.FAVORITES -> FavoritesScreen(
                                    profiles = profiles,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onCopyTxt = viewModel::copyProfileTxt,
                                    onShareTxt = { viewModel.shareProfile(it, false) },
                                    onDelete = viewModel::deleteProfile
                                )
                                Routes.HISTORY -> HistoryScreen(
                                    profiles = profiles,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onCopyTxt = viewModel::copyProfileTxt,
                                    onShareTxt = { viewModel.shareProfile(it, false) },
                                    onDelete = viewModel::deleteProfile
                                )
                                Routes.SEARCH -> SearchScreen(
                                    profiles = profiles,
                                    sessions = sessions,
                                    onNavigate = ::navigateTo,
                                    onSelectSession = viewModel::selectChatSession
                                )
                                Routes.BACKUP -> BackupExportScreen(
                                    profiles = profiles,
                                    generateBackupJson = { viewModel.generateBackupJson() },
                                    onRestoreBackupJson = viewModel::restoreBackupJson,
                                    onShareProfile = viewModel::shareProfile,
                                    onToast = viewModel::emitToast
                                )
                                Routes.TUTORIAL -> TutorialScreen {
                                    viewModel.markTutorialSeen()
                                    navigateTo(Routes.HOME)
                                }
                                Routes.UPDATES -> UpdatesScreen(viewModel::emitToast)
                                Routes.CATALOG -> CatalogScreen(::navigateTo)
                            }
                        }
                    }
                }
            }

            if (showMissingDialog) {
                AlertDialog(
                    onDismissRequest = viewModel::dismissMissingFreeFireDialog,
                    containerColor = CardSurface,
                    title = { Text("Free Fire não encontrado", style = MaterialTheme.typography.titleLarge, color = Color.White) },
                    text = {
                        Text(
                            "Nem o Free Fire (com.dts.freefireth) nem o Free Fire MAX (com.dts.freefiremax) foram encontrados neste aparelho. Deseja abrir a Google Play Store?",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { viewModel.openPlayStoreForFreeFire() }) {
                            Text("Abrir Play Store", color = primary)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = viewModel::dismissMissingFreeFireDialog) {
                            Text("Agora não", color = TextSecondary)
                        }
                    }
                )
            }

            AnimatedVisibility(
                visible = showSplash,
                exit = fadeOut()
            ) {
                AnimatedSplashOverlay(
                    onFinished = {
                        showSplash = false
                        viewModel.tryAutoLaunchFreeFireIfEnabled()
                    }
                )
            }
        }
    }
}
