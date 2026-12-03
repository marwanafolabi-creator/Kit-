package com.example

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOut
import com.example.data.GameRepository
import com.example.data.OfflineStore
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.i18n.LanguagePrefs
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor
import com.example.model.AdventureWorldCatalog
import com.example.model.MonsterCard
import com.example.model.WaveCheckoutTarget
import com.example.notifications.NotificationHelper
import com.example.payments.WavePaymentService
import com.example.ui.components.BattleHistoryDialog
import com.example.ui.components.BoutiqueShopDialog
import com.example.ui.components.CardDetailDialog
import com.example.ui.components.CharacterCreationDialog
import com.example.ui.components.CityShopDialog
import com.example.ui.components.HealCenterDialog
import com.example.ui.components.ObjectMenuDialog
import com.example.ui.components.ObjectMenuTab
import com.example.ui.components.WavePaymentDialog
import com.example.ui.screens.AdventureScreen
import com.example.ui.screens.ArenaHomeScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BattleArenaScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.GamePassScreen
import com.example.ui.screens.GrimoireScreen
import com.example.ui.screens.IntroPrefs
import com.example.ui.screens.IntroScreen
import com.example.ui.screens.MultiplayerHubScreen
import com.example.ui.OrientationPrefs
import com.example.ui.ScreenOrientationMode
import com.example.ui.theme.ApexMonstresTheme
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.MistSlate
import com.example.ui.theme.ObsidianAbyss
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SolarGold
import com.example.viewmodel.GameViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ApexMonstresTheme {
                AppContent()
            }
        }
    }
}

enum class MainTab(
    val icon: ImageVector,
    val testTag: String
) {
    ARENA(Icons.Rounded.Shield, "tab_arena"),
    ADVENTURE(Icons.Rounded.Explore, "tab_adventure"),
    MULTIPLAYER(Icons.Rounded.Groups, "tab_multiplayer"),
    COMMUNITY(Icons.Rounded.Public, "tab_community"),
    GRIMOIRE(Icons.Rounded.AutoAwesomeMosaic, "tab_grimoire"),
    GAME_PASS(Icons.Rounded.MilitaryTech, "tab_game_pass");

    fun label(strings: AppStrings): String = when (this) {
        ARENA -> strings.navArena
        ADVENTURE -> strings.navAdventure
        MULTIPLAYER -> strings.navMultiplayer
        COMMUNITY -> strings.navCommunity
        GRIMOIRE -> strings.navGrimoire
        GAME_PASS -> strings.navPass
    }
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    var currentLanguage by remember { mutableStateOf(LanguagePrefs.load(context)) }
    val strings = remember(currentLanguage) { stringsFor(currentLanguage) }
    var showIntro by remember { mutableStateOf(!IntroPrefs.hasSeenIntro(context)) }
    var orientationMode by remember { mutableStateOf(OrientationPrefs.load(context)) }

    LaunchedEffect(orientationMode) {
        (context as? Activity)?.requestedOrientation = orientationMode.androidOrientation
    }

    val onCycleOrientation: () -> Unit = {
        val next = orientationMode.next()
        orientationMode = next
        OrientationPrefs.save(context, next)
    }

    val onChangeLanguage: (AppLanguage) -> Unit = { lang ->
        currentLanguage = lang
        LanguagePrefs.save(context, lang)
    }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var isOfflineMode by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                isOfflineMode = false
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    CompositionLocalProvider(LocalAppStrings provides strings) {
        val user = currentUser
        if (showIntro) {
            IntroScreen(
                currentLanguage = currentLanguage,
                onChangeLanguage = onChangeLanguage,
                onFinish = {
                    IntroPrefs.markSeen(context)
                    showIntro = false
                }
            )
        } else if (user == null && !isOfflineMode) {
            AuthScreen(
                currentLanguage = currentLanguage,
                onChangeLanguage = onChangeLanguage,
                onAuthSuccess = {
                    isOfflineMode = false
                    currentUser = Firebase.auth.currentUser
                },
                onPlayOffline = { isOfflineMode = true }
            )
        } else {
            val activeUid = if (isOfflineMode) OfflineStore.OFFLINE_UID else user!!.uid
            val activeName = if (isOfflineMode) "Dompteur Solo" else user?.displayName
            key("${activeUid}_$isOfflineMode") {
                AuthenticatedApp(
                    currentUserId = activeUid,
                    isOfflineMode = isOfflineMode,
                    displayName = activeName,
                    currentLanguage = currentLanguage,
                    orientationMode = orientationMode,
                    onCycleOrientation = onCycleOrientation,
                    onChangeLanguage = onChangeLanguage,
                    onReplayIntro = { showIntro = true },
                    onRequestCloudSignIn = { isOfflineMode = false }
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedApp(
    currentUserId: String,
    isOfflineMode: Boolean,
    displayName: String?,
    currentLanguage: AppLanguage,
    orientationMode: ScreenOrientationMode,
    onCycleOrientation: () -> Unit,
    onChangeLanguage: (AppLanguage) -> Unit,
    onReplayIntro: () -> Unit,
    onRequestCloudSignIn: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val strings = LocalAppStrings.current

    val viewModel: GameViewModel = viewModel(
        key = "${currentUserId}_$isOfflineMode",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val repo = if (isOfflineMode) {
                    null
                } else {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    GameRepository(FirebaseFirestore.getInstance(databaseId))
                }
                GameViewModel(
                    repository = repo,
                    offlineStore = OfflineStore(app),
                    appContext = app,
                    currentUserId = currentUserId,
                    isOfflineMode = isOfflineMode,
                    initialDisplayName = displayName
                )
            }
        }
    )

    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val matchHistoryState by viewModel.matchHistoryState.collectAsStateWithLifecycle()
    val waitingDuelsState by viewModel.waitingDuelsState.collectAsStateWithLifecycle()
    val publicPlayersState by viewModel.publicPlayersState.collectAsStateWithLifecycle()
    val guildGuidesState by viewModel.guildGuidesState.collectAsStateWithLifecycle()
    val activeCloudRoom by viewModel.activeCloudRoom.collectAsStateWithLifecycle()
    val waveOrders by viewModel.waveOrdersState.collectAsStateWithLifecycle()
    val pendingAdminWaveOrders by viewModel.pendingAdminWaveOrdersState.collectAsStateWithLifecycle()
    val waveCheckoutBusy by viewModel.waveCheckoutBusy.collectAsStateWithLifecycle()
    val battleState by viewModel.battleState.collectAsStateWithLifecycle()
    val cosmetics by viewModel.cosmetics.collectAsStateWithLifecycle()
    val soundEnabled by viewModel.soundEnabled.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val currentCityId by viewModel.currentCityId.collectAsStateWithLifecycle()
    val playerAdventurePos by viewModel.playerAdventurePos.collectAsStateWithLifecycle()
    val adventureEmote by viewModel.adventureEmote.collectAsStateWithLifecycle()
    val onlineCityPlayers by viewModel.onlineCityPlayersState.collectAsStateWithLifecycle()
    val allAdventurePlayers by viewModel.allAdventurePlayersState.collectAsStateWithLifecycle()
    val rpgState by viewModel.rpgState.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(MainTab.ARENA) }
    var inspectedCardId by remember { mutableStateOf<String?>(null) }
    var waveCheckoutTarget by remember { mutableStateOf<WaveCheckoutTarget?>(null) }
    var showAvatarStudio by remember { mutableStateOf(false) }
    var showShopDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var objectMenuTab by remember { mutableStateOf<ObjectMenuTab?>(null) }
    var showCityShop by remember { mutableStateOf(false) }
    var showHealCenter by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        NotificationHelper.ensureChannels(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(currentUserId, isOfflineMode) {
        if (!isOfflineMode) {
            FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                if (!token.isNullOrBlank()) {
                    viewModel.syncFcmToken(token)
                }
            }
        }
    }

    LaunchedEffect(currentTab, isOfflineMode) {
        if (currentTab == MainTab.ADVENTURE) {
            viewModel.pushAdventurePresence(force = true)
            if (!cosmetics.characterCreated) {
                showAvatarStudio = true
            }
        }
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val activeBattle = battleState
    if (activeBattle != null) {
        BattleArenaScreen(
            battle = activeBattle,
            snackbarHostState = snackbarHostState,
            rpgState = rpgState,
            onSelectHandCard = { idx -> viewModel.selectHandCard(idx, strings) },
            onPlayerSlotClick = { slot -> viewModel.onPlayerSlotClicked(slot, strings) },
            onSelectBoardAttack = { idx -> viewModel.selectBoardAttack(idx, strings) },
            onOpponentSlotClick = { slot -> viewModel.onOpponentSlotClicked(slot, strings) },
            onOpponentHeroClick = { viewModel.onOpponentHeroClicked(strings) },
            onUseHeroPower = { viewModel.activateHeroPower(strings) },
            onUsePotionInBattle = viewModel::usePotionInBattle,
            onEndTurn = viewModel::endPlayerTurn,
            onSendEmote = viewModel::sendEmote,
            onSurrender = viewModel::surrenderBattle,
            onExitBattle = viewModel::exitBattle
        )
        return
    }

    BackHandler(enabled = currentTab != MainTab.ARENA) {
        currentTab = MainTab.ARENA
    }

    val currentDash = (dashboardState as? UiState.Success)?.data
    val history = (matchHistoryState as? UiState.Success)?.data.orEmpty()

    val inspectedCard: MonsterCard? = inspectedCardId?.let { id ->
        currentDash?.cards?.firstOrNull { it.id == id }
    }
    if (inspectedCard != null && currentDash != null) {
        CardDetailDialog(
            card = inspectedCard,
            playerShards = currentDash.profile.shards,
            onDismiss = { inspectedCardId = null },
            onToggleDeck = { viewModel.toggleCardInDeck(inspectedCard.id) },
            onUnlockOrUpgrade = { viewModel.unlockOrUpgradeCard(inspectedCard.id, 1) },
            onUpgradeFive = { viewModel.unlockOrUpgradeCard(inspectedCard.id, 5) },
            onPayCardWithWave = {
                inspectedCardId = null
                waveCheckoutTarget = WaveCheckoutTarget.PaidCard(inspectedCard)
            },
            onOpenShop = { showShopDialog = true }
        )
    }

    if (showAvatarStudio && currentDash != null) {
        CharacterCreationDialog(
            initialName = currentDash.profile.playerName,
            initialElement = currentDash.profile.avatarElement,
            initialCosmetics = cosmetics,
            onDismiss = { showAvatarStudio = false },
            onSave = { name, elem, updatedCosmetics ->
                viewModel.updateCosmetics(updatedCosmetics, silent = true)
                viewModel.updateProfile(name, elem)
                showAvatarStudio = false
            }
        )
    }

    if (showShopDialog && currentDash != null) {
        BoutiqueShopDialog(
            playerShards = currentDash.profile.shards,
            waveOrders = waveOrders,
            isMerchantAdmin = viewModel.isMerchantAdmin,
            pendingAdminOrders = pendingAdminWaveOrders,
            onBuyPackWithWave = { pack ->
                showShopDialog = false
                waveCheckoutTarget = WaveCheckoutTarget.ShardPack(pack)
            },
            onVerifyOrder = { order -> viewModel.verifyWaveOrderStatus(order) },
            onApproveWaveOrder = { order -> viewModel.adminApproveWaveOrder(order) },
            onRejectWaveOrder = { order -> viewModel.adminRejectWaveOrder(order) },
            onDismiss = { showShopDialog = false }
        )
    }

    val activeWaveTarget = waveCheckoutTarget
    if (activeWaveTarget != null) {
        WavePaymentDialog(
            target = activeWaveTarget,
            isOfflineMode = isOfflineMode,
            isBusy = waveCheckoutBusy,
            orders = waveOrders,
            onConnectGoogle = onRequestCloudSignIn,
            onSubmitManualPayment = { sender, txRef ->
                viewModel.submitManualWavePayment(activeWaveTarget, sender, txRef)
            },
            onSubmitOrangePayment = { sender, txRef ->
                viewModel.submitOrangeMoneyPayment(activeWaveTarget, sender, txRef)
            },
            onSubmitCardPayment = { maskedSender, txRef ->
                viewModel.submitCardPayment(activeWaveTarget, maskedSender, txRef)
            },
            onVerifyOrder = { order -> viewModel.verifyWaveOrderStatus(order) },
            onDismiss = { waveCheckoutTarget = null }
        )
    }

    if (showHistoryDialog && currentDash != null) {
        BattleHistoryDialog(
            matches = history,
            wins = currentDash.profile.wins,
            matchesPlayed = currentDash.profile.matchesPlayed,
            winStreak = currentDash.profile.winStreak,
            onDismiss = { showHistoryDialog = false }
        )
    }

    val activeObjectTab = objectMenuTab
    if (activeObjectTab != null && currentDash != null) {
        ObjectMenuDialog(
            initialTab = activeObjectTab,
            playerShards = currentDash.profile.shards.toInt(),
            rpgState = rpgState,
            deckCards = currentDash.deck,
            clearedCitiesCount = currentDash.profile.clearedCities.size,
            onUsePotionOutside = viewModel::usePotionOutsideBattle,
            onEquipMount = viewModel::equipOrUnequipMount,
            onOpenShop = { showCityShop = true },
            onOpenHealCenter = { showHealCenter = true },
            onClaimQuest = viewModel::claimQuestReward,
            onDismiss = { objectMenuTab = null }
        )
    }

    if (showCityShop && currentDash != null) {
        CityShopDialog(
            city = AdventureWorldCatalog.cityById(currentCityId),
            playerShards = currentDash.profile.shards.toInt(),
            rpgState = rpgState,
            onBuyPotion = viewModel::buyPotion,
            onBuyMount = viewModel::buyMountCard,
            onDismiss = { showCityShop = false }
        )
    }

    if (showHealCenter && currentDash != null) {
        HealCenterDialog(
            city = AdventureWorldCatalog.cityById(currentCityId),
            deckCards = currentDash.deck,
            rpgState = rpgState,
            onHealAllAtCenter = viewModel::healAllCardsAtCenter,
            onUsePotionOutside = viewModel::usePotionOutsideBattle,
            onDismiss = { showHealCenter = false }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianAbyss,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail && currentTab != MainTab.ADVENTURE) {
                    val bottomBarTabs = remember {
                        listOf(
                            MainTab.ARENA,
                            MainTab.ADVENTURE,
                            MainTab.MULTIPLAYER,
                            MainTab.GRIMOIRE,
                            MainTab.GAME_PASS
                        )
                    }
                    NavigationBar(containerColor = ObsidianSurface) {
                        bottomBarTabs.forEach { tab ->
                            val label = tab.label(strings)
                            NavigationBarItem(
                                selected = currentTab == tab,
                                onClick = { currentTab = tab },
                                icon = { Icon(tab.icon, contentDescription = label) },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ObsidianAbyss,
                                    selectedTextColor = SolarGold,
                                    indicatorColor = SolarGold,
                                    unselectedIconColor = MistSlate,
                                    unselectedTextColor = MistSlate
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && currentTab != MainTab.ADVENTURE) {
                    NavigationRail(
                        containerColor = ObsidianSurface,
                        modifier = Modifier.width(88.dp)
                    ) {
                        Column(
                            modifier = Modifier.verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            MainTab.entries.forEach { tab ->
                                val label = tab.label(strings)
                                NavigationRailItem(
                                    selected = currentTab == tab,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = label,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ObsidianAbyss,
                                        selectedTextColor = SolarGold,
                                        indicatorColor = SolarGold,
                                        unselectedIconColor = MistSlate,
                                        unselectedTextColor = MistSlate
                                    ),
                                    modifier = Modifier
                                        .padding(vertical = 2.dp)
                                        .testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (val state = dashboardState) {
                        is UiState.Loading -> {
                            CircularProgressIndicator(
                                color = SolarGold,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                        is UiState.Error -> {
                            Text(
                                text = state.message,
                                color = FrostWhite,
                                modifier = Modifier.align(Alignment.Center).padding(24.dp)
                            )
                        }
                        is UiState.Success -> {
                            when (currentTab) {
                                MainTab.ARENA -> ArenaHomeScreen(
                                    data = state.data,
                                    matchHistory = history,
                                    cosmetics = cosmetics,
                                    rpgState = rpgState,
                                    isOfflineMode = isOfflineMode,
                                    soundEnabled = soundEnabled,
                                    currentLanguage = currentLanguage,
                                    orientationMode = orientationMode,
                                    onCycleOrientation = onCycleOrientation,
                                    onChangeLanguage = onChangeLanguage,
                                    onToggleSound = viewModel::toggleSound,
                                    onReplayIntro = onReplayIntro,
                                    onStartAiBattle = viewModel::startAiBattle,
                                    onOpenAdventure = { currentTab = MainTab.ADVENTURE },
                                    onOpenObjectMenu = { objectMenuTab = it },
                                    onOpenMultiplayer = { currentTab = MainTab.MULTIPLAYER },
                                    onOpenCommunity = { currentTab = MainTab.COMMUNITY },
                                    onOpenGamePass = { currentTab = MainTab.GAME_PASS },
                                    onOpenAvatarStudio = { showAvatarStudio = true },
                                    onOpenFullHistory = { showHistoryDialog = true },
                                    onConnectGoogle = onRequestCloudSignIn,
                                    onSelectCard = { inspectedCardId = it.id },
                                    onUpdateProfile = viewModel::updateProfile,
                                    onSignOut = {
                                        if (isOfflineMode) {
                                            onRequestCloudSignIn()
                                        } else {
                                            signOut(credentialManager, scope)
                                        }
                                    }
                                )
                                MainTab.ADVENTURE -> AdventureScreen(
                                    data = state.data,
                                    cosmetics = cosmetics,
                                    rpgState = rpgState,
                                    isOfflineMode = isOfflineMode,
                                    currentCityId = currentCityId,
                                    playerPos = playerAdventurePos,
                                    myEmote = adventureEmote,
                                    onlinePlayers = onlineCityPlayers,
                                    allAdventurePlayers = allAdventurePlayers,
                                    onMovePlayer = viewModel::movePlayerInCity,
                                    onEnterCity = viewModel::enterAdventureCity,
                                    onSendEmote = viewModel::sendAdventureEmote,
                                    onCollectChest = viewModel::collectCurrentCityChest,
                                    onFightWildCard = viewModel::startWildCardBattle,
                                    onFightBoss = viewModel::startCityBossBattle,
                                    onFightRouteTrainer = viewModel::startRouteTrainerBattle,
                                    onCycleSeason = viewModel::cycleAdventureSeason,
                                    onChallengeOnlinePlayer = { player ->
                                        viewModel.challengeCityOnlinePlayer(player)
                                        currentTab = MainTab.MULTIPLAYER
                                    },
                                    onOpenCharacterCreator = { showAvatarStudio = true },
                                    onOpenObjectMenu = { objectMenuTab = it },
                                    onOpenShop = { showCityShop = true },
                                    onOpenHealCenter = { showHealCenter = true },
                                    onDiscoverCityNpc = viewModel::discoverCityNpc,
                                    onEnterHouse = { house -> viewModel.markHouseEntered(house.id) },
                                    onAcceptHouseQuest = viewModel::acceptHouseQuest,
                                    onClaimQuest = viewModel::claimQuestReward,
                                    onConnectGoogle = onRequestCloudSignIn,
                                    orientationMode = orientationMode,
                                    onCycleOrientation = onCycleOrientation,
                                    onBackToMainMenu = { currentTab = MainTab.ARENA }
                                )
                                MainTab.MULTIPLAYER -> MultiplayerHubScreen(
                                    isOfflineMode = isOfflineMode,
                                    waitingDuelsState = waitingDuelsState,
                                    publicPlayersState = publicPlayersState,
                                    activeCloudRoom = activeCloudRoom,
                                    onConnectGoogle = onRequestCloudSignIn,
                                    onQuickMatch = viewModel::quickMatchOnline,
                                    onChallengePlayer = { player ->
                                        viewModel.challengeOnlinePlayer(player)
                                    },
                                    onHostDuel = viewModel::hostCloudDuel,
                                    onJoinDuel = viewModel::joinCloudDuel,
                                    onCancelWaiting = viewModel::cancelWaitingCloudDuel
                                )
                                MainTab.COMMUNITY -> CommunityScreen(
                                    isOfflineMode = isOfflineMode,
                                    currentUserId = currentUserId,
                                    levelProgress = state.data.levelProgress,
                                    publicPlayersState = publicPlayersState,
                                    guildGuidesState = guildGuidesState,
                                    onConnectGoogle = onRequestCloudSignIn,
                                    onChallengePlayer = { player ->
                                        viewModel.challengeOnlinePlayer(player)
                                        currentTab = MainTab.MULTIPLAYER
                                    },
                                    onCreateGuide = viewModel::createGuildGuide,
                                    onToggleJoinGuide = viewModel::toggleJoinGuide
                                )
                                MainTab.GRIMOIRE -> GrimoireScreen(
                                    data = state.data,
                                    onSelectCard = { inspectedCardId = it.id },
                                    onOpenShop = { showShopDialog = true }
                                )
                                MainTab.GAME_PASS -> GamePassScreen(
                                    data = state.data,
                                    onUpgradePass = viewModel::upgradeGamePass,
                                    onClaimReward = viewModel::claimPassReward,
                                    onClaimAllRewards = viewModel::claimAllAvailablePassRewards
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
