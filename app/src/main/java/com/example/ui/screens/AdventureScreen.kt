package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.audio.SoundEffectsManager
import com.example.data.PlayerCosmetics
import com.example.i18n.LocalAppStrings
import com.example.model.AdventureCitySpec
import com.example.model.AdventureQuest
import com.example.model.AdventureSeason
import com.example.model.AdventureWorldCatalog
import com.example.model.CharacterAppearance
import com.example.model.CityHouseSpec
import com.example.model.HeroFacing
import com.example.model.HeroHairColor
import com.example.model.HeroHairStyle
import com.example.model.HeroOutfitStyle
import com.example.model.HeroWeapon
import com.example.model.MonsterCard
import com.example.model.NatureZoneKind
import com.example.model.OnlineCityPlayer
import com.example.model.RpgCatalog
import com.example.model.RpgInventoryState
import com.example.model.SkinTone
import com.example.model.WildCardSpawn
import com.example.ui.components.ActiveBuildingInterior
import com.example.ui.components.AdventureBuildingInteriorView
import com.example.ui.components.AdventureCamera3D
import com.example.ui.components.Character2DSprite
import com.example.ui.components.HouseInteriorDialog
import com.example.ui.components.MountVisualBadge
import com.example.ui.components.ObjectMenuTab
import com.example.ui.components.PlayerAvatarPortrait
import com.example.ui.components.Projected3D
import com.example.ui.components.artDrawableRes
import com.example.ui.components.defaultAppearanceForAvatar
import com.example.ui.components.draw3DCityWorld
import com.example.ui.ScreenOrientationMode
import com.example.ui.components.elementColor
import com.example.ui.components.rarityColor
import com.example.ui.theme.ArcaneCyan
import com.example.ui.theme.CrimsonPyro
import com.example.ui.theme.EarthColor
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.MistSlate
import com.example.ui.theme.ObsidianAbyss
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.SolarGold
import com.example.viewmodel.HomeDashboardData
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

private data class WildEncounterPrompt(
    val spawn: WildCardSpawn,
    val card: MonsterCard
)

private data class Entity3DRenderItem(
    val key: String,
    val proj: Projected3D,
    val content: @Composable (Float) -> Unit
)

@Composable
fun AdventureScreen(
    data: HomeDashboardData,
    cosmetics: PlayerCosmetics,
    rpgState: RpgInventoryState,
    isOfflineMode: Boolean,
    currentCityId: String,
    playerPos: Pair<Float, Float>,
    myEmote: String,
    onlinePlayers: List<OnlineCityPlayer>,
    allAdventurePlayers: List<OnlineCityPlayer> = emptyList(),
    onMovePlayer: (Float, Float) -> Unit,
    onEnterCity: (String) -> Unit,
    onSendEmote: (String) -> Unit,
    onCollectChest: () -> Unit,
    onFightWildCard: (MonsterCard) -> Unit,
    onFightBoss: (AdventureCitySpec) -> Unit,
    onFightRouteTrainer: (AdventureCitySpec) -> Unit = {},
    onCycleSeason: () -> Unit = {},
    onChallengeOnlinePlayer: (OnlineCityPlayer) -> Unit,
    onOpenCharacterCreator: () -> Unit,
    onOpenObjectMenu: (ObjectMenuTab) -> Unit,
    onOpenShop: () -> Unit,
    onOpenHealCenter: () -> Unit,
    onDiscoverCityNpc: (String) -> Unit,
    onEnterHouse: (CityHouseSpec) -> Unit = {},
    onAcceptHouseQuest: (CityHouseSpec) -> Unit = {},
    onClaimQuest: (AdventureQuest) -> Unit = {},
    onConnectGoogle: () -> Unit,
    orientationMode: ScreenOrientationMode = ScreenOrientationMode.AUTO,
    onCycleOrientation: () -> Unit = {},
    onBackToMainMenu: () -> Unit = {}
) {
    val s = LocalAppStrings.current
    val city = remember(currentCityId) { AdventureWorldCatalog.cityById(currentCityId) }
    val cityHouses = remember(city.cityId) { RpgCatalog.housesForCity(city.cityId) }
    val clearedSet = remember(data.profile.clearedCities) { data.profile.clearedCities.toSet() }
    val chestCollected = city.cityId.id in data.profile.collectedChestCities
    val cityCleared = city.cityId.id in clearedSet
    val accentColor = remember(city) { Color(city.accentHex) }
    val season = rpgState.currentSeason
    val seasonColor = Color(season.accentHex)

    var displayX by remember(currentCityId) { mutableFloatStateOf(playerPos.first) }
    var displayY by remember(currentCityId) { mutableFloatStateOf(playerPos.second) }
    var targetX by remember(currentCityId) { mutableFloatStateOf(playerPos.first) }
    var targetY by remember(currentCityId) { mutableFloatStateOf(playerPos.second) }
    var camYawRad by remember(currentCityId) { mutableFloatStateOf(0f) }
    var heroFacing by remember(currentCityId) { mutableStateOf(HeroFacing.DOWN) }
    var heldCamDir by remember { mutableStateOf<Offset?>(null) }
    var wildTimeSeconds by remember { mutableFloatStateOf(0f) }

    var activeWildEncounter by remember { mutableStateOf<WildEncounterPrompt?>(null) }
    var activeInterior by remember(currentCityId) { mutableStateOf<ActiveBuildingInterior?>(null) }
    var pendingBuildingEntry by remember(currentCityId) { mutableStateOf<ActiveBuildingInterior?>(null) }
    var houseQuestDialogSpec by remember(currentCityId) { mutableStateOf<CityHouseSpec?>(null) }
    var doorReentryCooldownUntilMs by remember(currentCityId) { mutableLongStateOf(0L) }
    var showWorldMap by remember { mutableStateOf(false) }
    var showScholarDialog by remember { mutableStateOf(false) }
    var showOnlinePlayersDialog by remember { mutableStateOf(false) }
    var selectedOnlinePlayer by remember { mutableStateOf<OnlineCityPlayer?>(null) }
    val dismissedUntilMs = remember { mutableStateMapOf<String, Long>() }

    val cityOnlineCount = if (isOfflineMode) 0 else onlinePlayers.size + 1
    val totalOnlineCount = if (isOfflineMode) 0 else maxOf(allAdventurePlayers.size + 1, cityOnlineCount)

    val scholarAppearance = remember {
        CharacterAppearance(
            skinTone = SkinTone.FROST,
            hairStyle = HeroHairStyle.SAGE,
            hairColor = HeroHairColor.SILVER,
            outfitStyle = HeroOutfitStyle.APEX_ROYAL,
            weapon = HeroWeapon.ARCANE_STAFF,
            hasCape = true
        )
    }

    BackHandler(enabled = true) {
        when {
            activeWildEncounter != null -> {
                activeWildEncounter?.let { dismissedUntilMs[it.spawn.spawnId] = System.currentTimeMillis() + 6500L }
                activeWildEncounter = null
            }
            pendingBuildingEntry != null -> {
                doorReentryCooldownUntilMs = System.currentTimeMillis() + 3000L
                pendingBuildingEntry = null
            }
            houseQuestDialogSpec != null -> houseQuestDialogSpec = null
            activeInterior != null -> {
                doorReentryCooldownUntilMs = System.currentTimeMillis() + 2200L
                activeInterior = null
                heroFacing = HeroFacing.DOWN
            }
            showOnlinePlayersDialog -> showOnlinePlayersDialog = false
            showWorldMap -> showWorldMap = false
            showScholarDialog -> showScholarDialog = false
            selectedOnlinePlayer != null -> selectedOnlinePlayer = null
            else -> onBackToMainMenu()
        }
    }

    val isWalking = heldCamDir != null || hypot(targetX - displayX, targetY - displayY) > 0.006f

    // Smooth 3D movement loop, camera-relative hold-to-walk, and wild encounter check
    LaunchedEffect(city.cityId) {
        while (true) {
            delay(33L)
            wildTimeSeconds += 0.033f

            val mountSpeedMul = rpgState.movementSpeedMultiplier
            val hold = heldCamDir
            if (activeInterior == null && pendingBuildingEntry == null) {
                if (hold != null && hypot(hold.x, hold.y) > 0.08f) {
                    // Convert 360-degree camera-space analog stick (hold.x = right, hold.y = forward) to world norm deltas
                    val sinY = sin(camYawRad.toDouble()).toFloat()
                    val cosY = cos(camYawRad.toDouble()).toFloat()
                    val speed = 0.013f * mountSpeedMul
                    val worldDx = (hold.x * cosY - hold.y * sinY) * speed
                    val worldDy = (-hold.x * sinY - hold.y * cosY) * speed
                    val nx = (displayX + worldDx).coerceIn(0.06f, 0.94f)
                    val ny = (displayY + worldDy).coerceIn(0.08f, 0.90f)
                    displayX = nx
                    displayY = ny
                    targetX = nx
                    targetY = ny
                    val cam = AdventureCamera3D(displayX, displayY, camYawRad)
                    heroFacing = cam.facingFromNormalizedDelta(worldDx, worldDy)
                    SoundEffectsManager.playFootstep()
                    onMovePlayer(nx, ny)
                } else {
                    val dx = targetX - displayX
                    val dy = targetY - displayY
                    val distToTarget = hypot(dx, dy)
                    if (distToTarget > 0.004f) {
                        val step = 0.011f * mountSpeedMul
                        val stepDx: Float
                        val stepDy: Float
                        if (distToTarget <= step) {
                            stepDx = dx
                            stepDy = dy
                            displayX = targetX
                            displayY = targetY
                        } else {
                            stepDx = (dx / distToTarget) * step
                            stepDy = (dy / distToTarget) * step
                            displayX = (displayX + stepDx).coerceIn(0.06f, 0.94f)
                            displayY = (displayY + stepDy).coerceIn(0.08f, 0.90f)
                            SoundEffectsManager.playFootstep()
                        }
                        val cam = AdventureCamera3D(displayX, displayY, camYawRad)
                        heroFacing = cam.facingFromNormalizedDelta(stepDx, stepDy)
                        onMovePlayer(displayX, displayY)
                    }
                }
            }

            if (activeWildEncounter == null && activeInterior == null && pendingBuildingEntry == null && houseQuestDialogSpec == null && !showWorldMap && !showScholarDialog) {
                val now = System.currentTimeMillis()
                if (now >= doorReentryCooldownUntilMs) {
                    val atShopDoor = hypot(displayX - city.shopPos.first, displayY - city.shopPos.second) < 0.082f
                    val atHealDoor = hypot(displayX - city.healCenterPos.first, displayY - city.healCenterPos.second) < 0.082f
                    val enteredHouse = cityHouses.firstOrNull { h ->
                        hypot(displayX - h.doorNormX, displayY - h.doorNormY) < 0.082f
                    }
                    when {
                        atShopDoor -> {
                            targetX = displayX
                            targetY = displayY
                            heldCamDir = null
                            pendingBuildingEntry = ActiveBuildingInterior.Shop
                        }
                        atHealDoor -> {
                            targetX = displayX
                            targetY = displayY
                            heldCamDir = null
                            pendingBuildingEntry = ActiveBuildingInterior.HealCenter
                        }
                        enteredHouse != null -> {
                            targetX = displayX
                            targetY = displayY
                            heldCamDir = null
                            pendingBuildingEntry = ActiveBuildingInterior.House(enteredHouse)
                        }
                    }
                }
                if (activeInterior == null && pendingBuildingEntry == null) {
                    for (spawn in city.wildSpawns) {
                        val cooldownEnd = dismissedUntilMs[spawn.spawnId] ?: 0L
                        if (now < cooldownEnd) continue
                        val (wx, wy) = spawn.positionAt(wildTimeSeconds)
                        if (hypot(displayX - wx, displayY - wy) < 0.068f) {
                            val card = spawn.cardOrNull()
                            if (card != null) {
                                targetX = displayX
                                targetY = displayY
                                heldCamDir = null
                                SoundEffectsManager.playWildEncounter()
                                activeWildEncounter = WildEncounterPrompt(spawn = spawn, card = card)
                                break
                            }
                        }
                    }
                }
            }
        }
    }

    val distBoss = hypot(displayX - city.bossPos.first, displayY - city.bossPos.second)
    val distRival = hypot(displayX - city.rivalTrainerPos.first, displayY - city.rivalTrainerPos.second)
    val distChest = hypot(displayX - city.chestPos.first, displayY - city.chestPos.second)
    val distGuide = hypot(displayX - city.guidePos.first, displayY - city.guidePos.second)
    val distShop = hypot(displayX - city.shopPos.first, displayY - city.shopPos.second)
    val distHeal = hypot(displayX - city.healCenterPos.first, displayY - city.healCenterPos.second)
    val activeHabitatZone = city.natureZones.firstOrNull { z ->
        hypot(displayX - z.normX, displayY - z.normY) <= z.radiusNorm + 0.025f
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianAbyss)
    ) {
        val isLandscapeCompact = maxWidth > maxHeight || maxHeight < 520.dp
        val readyQuestsCount = rpgState.activeQuests.count { q ->
            q.id !in rpgState.claimedQuestIds &&
                rpgState.questProgress(q, clearedSet.size) >= q.targetCount
        }
        val injuredCount = rpgState.injuredCardIds.size

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (isLandscapeCompact) 8.dp else 12.dp, vertical = if (isLandscapeCompact) 4.dp else 8.dp),
            verticalArrangement = Arrangement.spacedBy(if (isLandscapeCompact) 4.dp else 8.dp)
        ) {
            if (isLandscapeCompact) {
                // Single Landscape Header + RPG Quick Dock (Big Words & Big Controls)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onBackToMainMenu,
                            shape = RoundedCornerShape(10.dp),
                            color = CrimsonPyro.copy(alpha = 0.22f),
                            border = BorderStroke(1.4.dp, CrimsonPyro),
                            modifier = Modifier.testTag("adventure_back_menu_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Menu Principal",
                                    tint = FrostWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Menu",
                                    fontSize = 13.sp,
                                    color = FrostWhite,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = accentColor.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.75f))
                        ) {
                            Text(
                                text = "${city.cityId.orderIndex}/15",
                                fontSize = 13.sp,
                                color = accentColor,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = city.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = FrostWhite,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                        if (cityCleared) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = s.adventureCityClearedBadge, tint = EarthColor, modifier = Modifier.size(18.dp))
                        }
                        Surface(
                            onClick = { if (isOfflineMode) onConnectGoogle() else showOnlinePlayersDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            color = (if (isOfflineMode) ArcaneCyan else EarthColor).copy(alpha = 0.18f),
                            border = BorderStroke(1.2.dp, (if (isOfflineMode) ArcaneCyan else EarthColor).copy(alpha = 0.75f)),
                            modifier = Modifier.testTag("adventure_online_count_badge")
                        ) {
                            Text(
                                text = if (isOfflineMode) "0 en ligne" else "● $totalOnlineCount ($cityOnlineCount)",
                                fontSize = 12.sp,
                                color = if (isOfflineMode) ArcaneCyan else EarthColor,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        Surface(
                            onClick = onCycleSeason,
                            shape = RoundedCornerShape(10.dp),
                            color = seasonColor.copy(alpha = 0.20f),
                            border = BorderStroke(1.2.dp, seasonColor),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("adventure_season_button")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                Text(
                                    text = "${season.iconEmoji} ${season.labelFr}",
                                    fontSize = 12.sp,
                                    color = seasonColor,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Surface(
                            onClick = onCycleOrientation,
                            shape = RoundedCornerShape(10.dp),
                            color = ArcaneCyan.copy(alpha = 0.18f),
                            border = BorderStroke(1.2.dp, ArcaneCyan),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("adventure_orientation_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ScreenRotation,
                                    contentDescription = "Rotation",
                                    tint = ArcaneCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = orientationMode.labelFr,
                                    fontSize = 12.sp,
                                    color = ArcaneCyan,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Surface(
                            onClick = { onOpenObjectMenu(ObjectMenuTab.POTIONS) },
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianElevated,
                            border = BorderStroke(1.2.dp, SolarGold.copy(alpha = 0.75f)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("adventure_object_menu_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                Text("🎒 Sac (${rpgState.totalPotions})", fontSize = 12.sp, color = SolarGold, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        Surface(
                            onClick = { pendingBuildingEntry = ActiveBuildingInterior.Shop },
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianElevated,
                            border = BorderStroke(1.2.dp, ArcaneCyan.copy(alpha = 0.75f)),
                            modifier = Modifier.testTag("adventure_shop_btn")
                        ) {
                            Text("🛒 Magasin", fontSize = 12.sp, color = ArcaneCyan, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                        Surface(
                            onClick = { pendingBuildingEntry = ActiveBuildingInterior.HealCenter },
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianElevated,
                            border = BorderStroke(1.2.dp, if (injuredCount > 0) CrimsonPyro else EarthColor.copy(alpha = 0.75f)),
                            modifier = Modifier.testTag("adventure_heal_center_btn")
                        ) {
                            Text(if (injuredCount > 0) "✚ Soin ($injuredCount)" else "✚ Soin", fontSize = 12.sp, color = if (injuredCount > 0) CrimsonPyro else EarthColor, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                        Surface(
                            onClick = { onOpenObjectMenu(ObjectMenuTab.QUESTS) },
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianElevated,
                            border = BorderStroke(1.2.dp, if (readyQuestsCount > 0) SolarGold else Color(0xFFB97BFF).copy(alpha = 0.75f)),
                            modifier = Modifier.testTag("adventure_quests_btn")
                        ) {
                            Text(if (readyQuestsCount > 0) "📜 Quêtes ($readyQuestsCount!)" else "📜 Quêtes", fontSize = 12.sp, color = if (readyQuestsCount > 0) SolarGold else Color(0xFFB97BFF), fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                        Surface(
                            onClick = onOpenCharacterCreator,
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianElevated,
                            border = BorderStroke(1.2.dp, ArcaneCyan),
                            modifier = Modifier.testTag("adventure_character_creator_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Face, contentDescription = s.characterBtnLabel, tint = ArcaneCyan, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(s.characterBtnLabel, fontSize = 12.sp, color = ArcaneCyan, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        Surface(
                            onClick = { showWorldMap = true },
                            shape = RoundedCornerShape(10.dp),
                            color = accentColor,
                            modifier = Modifier.testTag("adventure_world_map_button")
                        ) {
                            Text("🗺 15 Villes", fontSize = 12.sp, color = ObsidianAbyss, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                        }
                    }
                }
            } else {
                // Portrait City Header + Character Creator + 15-City World Map Triggers
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            onClick = onBackToMainMenu,
                            shape = RoundedCornerShape(10.dp),
                            color = CrimsonPyro.copy(alpha = 0.22f),
                            border = BorderStroke(1.2.dp, CrimsonPyro),
                            modifier = Modifier.testTag("adventure_back_menu_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Menu Principal",
                                    tint = FrostWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Menu",
                                    fontSize = 12.sp,
                                    color = FrostWhite,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = accentColor.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = "${city.cityId.orderIndex}/15 · 3D",
                                style = MaterialTheme.typography.labelSmall,
                                color = accentColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = city.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = FrostWhite,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (cityCleared) {
                            Spacer(Modifier.width(5.dp))
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = s.adventureCityClearedBadge,
                                tint = EarthColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(Modifier.width(6.dp))
                    if (isOfflineMode) {
                        Surface(
                            onClick = onConnectGoogle,
                            shape = RoundedCornerShape(10.dp),
                            color = ArcaneCyan.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, ArcaneCyan.copy(alpha = 0.65f)),
                            modifier = Modifier.testTag("adventure_online_count_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.WifiOff, contentDescription = null, tint = ArcaneCyan, modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "0 en ligne · ${s.offlineBadge}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ArcaneCyan,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    } else {
                        Surface(
                            onClick = { showOnlinePlayersDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            color = EarthColor.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, EarthColor.copy(alpha = 0.75f)),
                            modifier = Modifier.testTag("adventure_online_count_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(EarthColor)
                                )
                                Spacer(Modifier.width(5.dp))
                                Icon(Icons.Rounded.Groups, contentDescription = null, tint = EarthColor, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "$totalOnlineCount en ligne ($cityOnlineCount ici)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EarthColor,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = city.subtitleFr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MistSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = onOpenCharacterCreator,
                            border = BorderStroke(1.dp, ArcaneCyan),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(38.dp)
                                .testTag("adventure_character_creator_button")
                        ) {
                            Icon(Icons.Rounded.Face, contentDescription = s.characterBtnLabel, tint = ArcaneCyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = s.characterBtnLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = ArcaneCyan,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = { showWorldMap = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentColor,
                                contentColor = ObsidianAbyss
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(38.dp)
                                .testTag("adventure_world_map_button")
                        ) {
                            Icon(Icons.Rounded.Map, contentDescription = s.adventureWorldMapBtn, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "15 Villes",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                    }
                }
            }
            }

            if (!isLandscapeCompact) {
                // Quick RPG Dock: Saison, Rotation, Menu Objet, Magasin, Centre de Soins, Quêtes
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = onCycleSeason,
                        shape = RoundedCornerShape(10.dp),
                        color = seasonColor.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, seasonColor),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("adventure_season_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${season.iconEmoji} ${season.labelFr}", fontSize = 11.sp, color = seasonColor, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                    Surface(
                        onClick = onCycleOrientation,
                        shape = RoundedCornerShape(10.dp),
                        color = ArcaneCyan.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, ArcaneCyan),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("adventure_orientation_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.ScreenRotation, contentDescription = "Rotation", tint = ArcaneCyan, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(orientationMode.labelFr, fontSize = 11.sp, color = ArcaneCyan, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                    Surface(
                        onClick = { onOpenObjectMenu(ObjectMenuTab.POTIONS) },
                        shape = RoundedCornerShape(10.dp),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("adventure_object_menu_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Backpack, contentDescription = "Menu Objet", tint = SolarGold, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Sac (${rpgState.totalPotions})", fontSize = 11.sp, color = SolarGold, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                    Surface(
                        onClick = { pendingBuildingEntry = ActiveBuildingInterior.Shop },
                        shape = RoundedCornerShape(10.dp),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, ArcaneCyan.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("adventure_shop_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Storefront, contentDescription = "Magasin", tint = ArcaneCyan, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Magasin", fontSize = 11.sp, color = ArcaneCyan, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                    Surface(
                        onClick = { pendingBuildingEntry = ActiveBuildingInterior.HealCenter },
                        shape = RoundedCornerShape(10.dp),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, if (injuredCount > 0) CrimsonPyro else EarthColor.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("adventure_heal_center_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.LocalHospital, contentDescription = "Centre de Soins", tint = if (injuredCount > 0) CrimsonPyro else EarthColor, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (injuredCount > 0) "Soin ($injuredCount)" else "Soin",
                                fontSize = 11.sp,
                                color = if (injuredCount > 0) CrimsonPyro else EarthColor,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                    Surface(
                        onClick = { onOpenObjectMenu(ObjectMenuTab.QUESTS) },
                        shape = RoundedCornerShape(10.dp),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, if (readyQuestsCount > 0) SolarGold else Color(0xFFB97BFF).copy(alpha = 0.7f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("adventure_quests_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = "Quêtes", tint = if (readyQuestsCount > 0) SolarGold else Color(0xFFB97BFF), modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (readyQuestsCount > 0) "Quêtes ($readyQuestsCount!)" else "Quêtes",
                                fontSize = 11.sp,
                                color = if (readyQuestsCount > 0) SolarGold else Color(0xFFB97BFF),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // True 3D Perspective Walkable City Viewport
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ObsidianCard,
            border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("adventure_city_canvas")
            ) {
                val currentInterior = activeInterior
                if (currentInterior != null) {
                    AdventureBuildingInteriorView(
                        interior = currentInterior,
                        city = city,
                        playerName = data.profile.playerName,
                        avatarElement = data.profile.avatarElement,
                        cosmetics = cosmetics,
                        rpgState = rpgState,
                        heldStickDir = heldCamDir,
                        timeSeconds = wildTimeSeconds,
                        onOpenShopCounter = onOpenShop,
                        onOpenHealCounter = onOpenHealCenter,
                        onOpenHouseQuest = { spec -> houseQuestDialogSpec = spec },
                        onExitBuilding = {
                            doorReentryCooldownUntilMs = System.currentTimeMillis() + 1800L
                            activeInterior = null
                            heroFacing = HeroFacing.DOWN
                            heldCamDir = null
                            targetX = displayX
                            targetY = displayY
                        },
                        analogStickOverlay = { stickModifier ->
                            AnalogStick3D(
                                accentColor = accentColor,
                                onStickChanged = { vec -> heldCamDir = if (vec == Offset.Zero) null else vec },
                                modifier = stickModifier.testTag("adventure_analog_stick")
                            )
                        }
                    )
                } else {
                val density = LocalDensity.current
                val widthPx = with(density) { maxWidth.toPx() }
                val heightPx = with(density) { maxHeight.toPx() }
                val camera = remember(displayX, displayY, camYawRad) {
                    AdventureCamera3D(
                        playerNormX = displayX,
                        playerNormY = displayY,
                        yawRad = camYawRad
                    )
                }

                // 3D Terrain, Sky Dome, Extruded Buildings, Central Monument & Biome Props
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(city.cityId) {
                            detectTapGestures { offset ->
                                if (widthPx > 0f && heightPx > 0f) {
                                    val liveCam = AdventureCamera3D(displayX, displayY, camYawRad)
                                    val hit = liveCam.raycastGround(offset.x, offset.y, widthPx, heightPx)
                                    if (hit != null) {
                                        targetX = hit.first
                                        targetY = hit.second
                                        selectedOnlinePlayer = null
                                    }
                                }
                            }
                        }
                        .pointerInput(city.cityId) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                camYawRad -= dragAmount.x * 0.007f
                            }
                        }
                ) {
                    draw3DCityWorld(
                        city = city,
                        camera = camera,
                        playerNormX = displayX,
                        playerNormY = displayY,
                        targetNormX = targetX,
                        targetNormY = targetY,
                        timeSec = wildTimeSeconds,
                        season = season
                    )
                }

                // Collect & Depth-Sort All 3D World Entities (Back-to-Front Painter's Algorithm)
                val entities = mutableListOf<Entity3DRenderItem>()

                // 1. 3D Shard Chest
                camera.project(
                    AdventureCamera3D.normToWorldX(city.chestPos.first),
                    0.2f,
                    AdventureCamera3D.normToWorldZ(city.chestPos.second),
                    widthPx,
                    heightPx
                )?.let { proj ->
                    entities.add(Entity3DRenderItem("chest", proj) { sc ->
                        val boxSize = (42.dp * sc)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                if (distChest < 0.16f) onCollectChest()
                                else {
                                    targetX = city.chestPos.first
                                    targetY = city.chestPos.second
                                }
                            }
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ObsidianAbyss.copy(alpha = 0.90f),
                                border = BorderStroke(1.8.dp, if (chestCollected) MistSlate else SolarGold),
                                modifier = Modifier.size(boxSize.coerceIn(24.dp, 48.dp))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (chestCollected) Icons.Rounded.CheckCircle else Icons.Rounded.Inventory2,
                                        contentDescription = s.adventureChestLabel,
                                        tint = if (chestCollected) MistSlate else SolarGold,
                                        modifier = Modifier.size((20.dp * sc).coerceIn(12.dp, 24.dp))
                                    )
                                }
                            }
                            Text(
                                text = if (chestCollected) s.adventureChestOpened else "+${city.chestShards}✦",
                                fontSize = (9.sp * sc.coerceIn(0.75f, 1.1f)),
                                color = if (chestCollected) MistSlate else SolarGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .background(ObsidianAbyss.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 3.dp)
                            )
                        }
                    })
                }

                // 2. 3D Inter-City Portal
                camera.project(
                    AdventureCamera3D.normToWorldX(city.portalPos.first),
                    0.35f,
                    AdventureCamera3D.normToWorldZ(city.portalPos.second),
                    widthPx,
                    heightPx
                )?.let { proj ->
                    entities.add(Entity3DRenderItem("portal", proj) { sc ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { showWorldMap = true }
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = ObsidianAbyss.copy(alpha = 0.9f),
                                border = BorderStroke(2.dp, accentColor),
                                modifier = Modifier.size((38.dp * sc).coerceIn(24.dp, 46.dp))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Explore,
                                        contentDescription = s.adventureWorldMapBtn,
                                        tint = accentColor,
                                        modifier = Modifier.size((22.dp * sc).coerceIn(14.dp, 26.dp))
                                    )
                                }
                            }
                            Text(
                                text = s.adventureWorldMapBtn,
                                fontSize = 9.sp,
                                color = accentColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .background(ObsidianAbyss.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 3.dp)
                            )
                        }
                    })
                }

                // 3. 3D City Scholar / PNJ Card Giver
                val cityNpc = remember(city.cityId) { RpgCatalog.npcForCity(city.cityId) }
                val npcCollected = cityNpc.id in rpgState.unlockedNpcCardIds
                camera.project(
                    AdventureCamera3D.normToWorldX(city.guidePos.first),
                    0f,
                    AdventureCamera3D.normToWorldZ(city.guidePos.second),
                    widthPx,
                    heightPx
                )?.let { proj ->
                    entities.add(Entity3DRenderItem("guide", proj) { sc ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                if (distGuide < 0.18f) {
                                    onDiscoverCityNpc(city.cityId.id)
                                    showScholarDialog = true
                                } else {
                                    targetX = city.guidePos.first
                                    targetY = city.guidePos.second
                                }
                            }
                        ) {
                            Character2DSprite(
                                appearance = scholarAppearance,
                                facing = HeroFacing.DOWN,
                                isWalking = false,
                                auraColor = if (npcCollected) EarthColor else ArcaneCyan,
                                size = (46.dp * sc).coerceIn(28.dp, 58.dp)
                            )
                            Text(
                                text = if (npcCollected) cityNpc.name else "PNJ · ${cityNpc.name}",
                                fontSize = 9.sp,
                                color = if (npcCollected) EarthColor else ArcaneCyan,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .background(ObsidianAbyss.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp)
                            )
                        }
                    })
                }

                // 3b. 3D Magasin (Shop Stall)
                camera.project(
                    AdventureCamera3D.normToWorldX(city.shopPos.first),
                    0.22f,
                    AdventureCamera3D.normToWorldZ(city.shopPos.second),
                    widthPx,
                    heightPx
                )?.let { proj ->
                    entities.add(Entity3DRenderItem("shop", proj) { sc ->
                        val boxSize = (42.dp * sc).coerceIn(26.dp, 48.dp)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                if (distShop < 0.20f) {
                                    targetX = displayX
                                    targetY = displayY
                                    heldCamDir = null
                                    pendingBuildingEntry = ActiveBuildingInterior.Shop
                                } else {
                                    targetX = city.shopPos.first
                                    targetY = city.shopPos.second
                                }
                            }
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ObsidianAbyss.copy(alpha = 0.90f),
                                border = BorderStroke(1.8.dp, SolarGold),
                                modifier = Modifier.size(boxSize)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Storefront,
                                        contentDescription = "Magasin",
                                        tint = SolarGold,
                                        modifier = Modifier.size((22.dp * sc).coerceIn(14.dp, 26.dp))
                                    )
                                }
                            }
                            Text(
                                text = "Magasin",
                                fontSize = 9.sp,
                                color = SolarGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .background(ObsidianAbyss.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp)
                            )
                        }
                    })
                }

                // 3c. 3D Centre de Soins
                camera.project(
                    AdventureCamera3D.normToWorldX(city.healCenterPos.first),
                    0.22f,
                    AdventureCamera3D.normToWorldZ(city.healCenterPos.second),
                    widthPx,
                    heightPx
                )?.let { proj ->
                    entities.add(Entity3DRenderItem("heal_center", proj) { sc ->
                        val boxSize = (42.dp * sc).coerceIn(26.dp, 48.dp)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                if (distHeal < 0.20f) {
                                    targetX = displayX
                                    targetY = displayY
                                    heldCamDir = null
                                    pendingBuildingEntry = ActiveBuildingInterior.HealCenter
                                } else {
                                    targetX = city.healCenterPos.first
                                    targetY = city.healCenterPos.second
                                }
                            }
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ObsidianAbyss.copy(alpha = 0.90f),
                                border = BorderStroke(1.8.dp, EarthColor),
                                modifier = Modifier.size(boxSize)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalHospital,
                                        contentDescription = "Centre de Soins",
                                        tint = EarthColor,
                                        modifier = Modifier.size((22.dp * sc).coerceIn(14.dp, 26.dp))
                                    )
                                }
                            }
                            Text(
                                text = "Soins",
                                fontSize = 9.sp,
                                color = EarthColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .background(ObsidianAbyss.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp)
                            )
                        }
                    })
                }

                // 3d. 3D Enterable Houses (Doors inhabited by Quest-Giving NPCs)
                cityHouses.forEach { house ->
                    val doorWorldX = AdventureCamera3D.normToWorldX(house.doorNormX)
                    val doorWorldZ = AdventureCamera3D.normToWorldZ(house.doorNormY)
                    val distHouse = hypot(displayX - house.doorNormX, displayY - house.doorNormY)
                    val quest = RpgCatalog.questById(house.questId)
                    val questAccepted = quest != null && (quest.id in rpgState.acceptedHouseQuestIds || quest.id in rpgState.claimedQuestIds)
                    val questClaimed = quest != null && quest.id in rpgState.claimedQuestIds
                    camera.project(doorWorldX, 0.28f, doorWorldZ, widthPx, heightPx)?.let { proj ->
                        entities.add(Entity3DRenderItem("house_${house.id}", proj) { sc ->
                            val badgeSize = (38.dp * sc).coerceIn(24.dp, 46.dp)
                            val doorColor = when {
                                !questAccepted -> SolarGold
                                questClaimed -> EarthColor
                                else -> Color(0xFFFFB74D)
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable {
                                    if (distHouse < 0.16f) {
                                        targetX = displayX
                                        targetY = displayY
                                        heldCamDir = null
                                        pendingBuildingEntry = ActiveBuildingInterior.House(house)
                                    } else {
                                        targetX = house.doorNormX
                                        targetY = house.doorNormY
                                    }
                                }
                            ) {
                                Box(contentAlignment = Alignment.TopEnd) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = ObsidianAbyss.copy(alpha = 0.90f),
                                        border = BorderStroke(1.8.dp, doorColor),
                                        modifier = Modifier.size(badgeSize)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Home,
                                                contentDescription = house.houseTitleFr,
                                                tint = doorColor,
                                                modifier = Modifier.size((20.dp * sc).coerceIn(13.dp, 24.dp))
                                            )
                                        }
                                    }
                                    if (!questAccepted) {
                                        Surface(
                                            shape = CircleShape,
                                            color = SolarGold,
                                            modifier = Modifier.size(16.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text("!", fontSize = 10.sp, color = ObsidianAbyss, fontWeight = FontWeight.ExtraBold)
                                            }
                                        }
                                    }
                                }
                                Text(
                                    text = if (!questAccepted) "Entrer · !" else "Entrer",
                                    fontSize = 9.sp,
                                    color = doorColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .background(ObsidianAbyss.copy(alpha = 0.86f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp)
                                )
                            }
                        })
                    }
                }

                // 3e. Subtle Nature Zone Badges (Herbes & Forêts)
                city.natureZones.forEachIndexed { zIdx, zone ->
                    camera.project(
                        AdventureCamera3D.normToWorldX(zone.normX),
                        0.05f,
                        AdventureCamera3D.normToWorldZ(zone.normY),
                        widthPx,
                        heightPx
                    )?.let { proj ->
                        entities.add(Entity3DRenderItem("zone_${city.cityId.id}_$zIdx", proj) { _ ->
                            val icon = if (zone.kind == NatureZoneKind.FOREST) "🌲" else "🌿"
                            Text(
                                text = "$icon ${zone.labelFr}",
                                fontSize = 8.sp,
                                color = Color(0xFFA7F3D0),
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .background(ObsidianAbyss.copy(alpha = 0.65f), RoundedCornerShape(5.dp))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        })
                    }
                }

                // 4. 3D City Champion Boss
                camera.project(
                    AdventureCamera3D.normToWorldX(city.bossPos.first),
                    0f,
                    AdventureCamera3D.normToWorldZ(city.bossPos.second),
                    widthPx,
                    heightPx
                )?.let { proj ->
                    val bossAppearance = remember(city.bossAvatarId) { defaultAppearanceForAvatar(city.bossAvatarId) }
                    entities.add(Entity3DRenderItem("boss", proj) { sc ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                if (distBoss < 0.18f) onFightBoss(city)
                                else {
                                    targetX = city.bossPos.first
                                    targetY = city.bossPos.second
                                }
                            }
                        ) {
                            Character2DSprite(
                                appearance = bossAppearance,
                                facing = HeroFacing.DOWN,
                                isWalking = true,
                                auraColor = CrimsonPyro,
                                size = (54.dp * sc).coerceIn(32.dp, 68.dp)
                            )
                            Text(
                                text = "👑 ${city.bossName}",
                                fontSize = 9.sp,
                                color = CrimsonPyro,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .background(ObsidianAbyss.copy(alpha = 0.88f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp)
                            )
                        }
                    })
                }

                // 4b. 3D EvoCreo Route Rival Trainer ("!" Duel)
                camera.project(
                    AdventureCamera3D.normToWorldX(city.rivalTrainerPos.first),
                    0f,
                    AdventureCamera3D.normToWorldZ(city.rivalTrainerPos.second),
                    widthPx,
                    heightPx
                )?.let { proj ->
                    val rivalAppearance = remember(city.rivalTrainerAvatarId) { defaultAppearanceForAvatar(city.rivalTrainerAvatarId) }
                    entities.add(Entity3DRenderItem("rival_trainer", proj) { sc ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable {
                                    if (distRival < 0.18f) onFightRouteTrainer(city)
                                    else {
                                        targetX = city.rivalTrainerPos.first
                                        targetY = city.rivalTrainerPos.second
                                    }
                                }
                                .testTag("adventure_rival_trainer")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = CrimsonPyro,
                                border = BorderStroke(1.dp, SolarGold),
                                modifier = Modifier.size(18.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("!", fontSize = 11.sp, color = FrostWhite, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                            Character2DSprite(
                                appearance = rivalAppearance,
                                facing = HeroFacing.DOWN,
                                isWalking = false,
                                auraColor = SolarGold,
                                size = (48.dp * sc).coerceIn(30.dp, 60.dp)
                            )
                            Text(
                                text = "⚔️ ${city.rivalTrainerName}",
                                fontSize = 9.sp,
                                color = SolarGold,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .background(ObsidianAbyss.copy(alpha = 0.88f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp)
                            )
                        }
                    })
                }

                // 5. 3D Roaming Wild Monster Cards (levitating in 3D above ground)
                city.wildSpawns.forEach { spawn ->
                    val wildCard = spawn.cardOrNull()
                    if (wildCard != null) {
                        val (wx, wy) = spawn.positionAt(wildTimeSeconds)
                        val bobHeight = 0.25f + 0.14f * sin((wildTimeSeconds * 3.5f + spawn.phaseOffset).toDouble()).toFloat()
                        camera.project(
                            AdventureCamera3D.normToWorldX(wx),
                            bobHeight,
                            AdventureCamera3D.normToWorldZ(wy),
                            widthPx,
                            heightPx
                        )?.let { proj ->
                            val elemColor = elementColor(wildCard.element)
                            entities.add(Entity3DRenderItem("wild_${spawn.spawnId}", proj) { sc ->
                                val iconSz = (38.dp * sc).coerceIn(22.dp, 48.dp)
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clickable {
                                        if (hypot(displayX - wx, displayY - wy) < 0.18f) {
                                            activeWildEncounter = WildEncounterPrompt(spawn = spawn, card = wildCard)
                                        } else {
                                            targetX = wx
                                            targetY = wy
                                        }
                                    }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(iconSz)
                                            .clip(CircleShape)
                                            .border(2.dp, elemColor, CircleShape)
                                            .background(ObsidianAbyss)
                                    ) {
                                        Image(
                                            painter = painterResource(id = artDrawableRes(wildCard.artKey)),
                                            contentDescription = wildCard.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Text(
                                        text = "${s.adventureWildTag}!",
                                        fontSize = 8.sp,
                                        color = elemColor,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier
                                            .background(ObsidianAbyss.copy(alpha = 0.86f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 3.dp)
                                    )
                                }
                            })
                        }
                    }
                }

                // 6. 3D Live Online Players
                onlinePlayers.forEach { other ->
                    camera.project(
                        AdventureCamera3D.normToWorldX(other.posX),
                        0f,
                        AdventureCamera3D.normToWorldZ(other.posY),
                        widthPx,
                        heightPx
                    )?.let { proj ->
                        val otherApp = defaultAppearanceForAvatar(other.avatarId)
                        entities.add(Entity3DRenderItem("online_${other.userId}", proj) { sc ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable { selectedOnlinePlayer = other }
                            ) {
                                if (other.emote.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = ObsidianElevated,
                                        border = BorderStroke(1.dp, ArcaneCyan)
                                    ) {
                                        Text(
                                            text = other.emote,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Character2DSprite(
                                    appearance = otherApp,
                                    facing = HeroFacing.DOWN,
                                    isWalking = false,
                                    auraColor = elementColor(other.avatarElement),
                                    size = (46.dp * sc).coerceIn(28.dp, 58.dp)
                                )
                                Text(
                                    text = "${other.playerName} · Nv.${other.playerLevel}",
                                    fontSize = 8.sp,
                                    color = FrostWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .background(ObsidianAbyss.copy(alpha = 0.86f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 3.dp)
                                )
                            }
                        })
                    }
                }

                // 7. Your Custom 3D Hero + Equipped Mount Card
                val equippedMount = rpgState.equippedMount
                camera.project(
                    AdventureCamera3D.normToWorldX(displayX),
                    0f,
                    AdventureCamera3D.normToWorldZ(displayY),
                    widthPx,
                    heightPx
                )?.let { proj ->
                    entities.add(Entity3DRenderItem("hero", proj) { sc ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (myEmote.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = ObsidianElevated,
                                    border = BorderStroke(1.dp, SolarGold)
                                ) {
                                    Text(
                                        text = myEmote,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Character2DSprite(
                                appearance = cosmetics.character,
                                facing = heroFacing,
                                isWalking = isWalking,
                                auraColor = elementColor(data.profile.avatarElement),
                                size = (58.dp * sc).coerceIn(42.dp, 72.dp),
                                modifier = Modifier.graphicsLayer {
                                    rotationX = -6f
                                    cameraDistance = 12f * density.density
                                }
                            )
                            if (equippedMount != null) {
                                MountVisualBadge(
                                    mount = equippedMount,
                                    size = (56.dp * sc).coerceIn(36.dp, 68.dp)
                                )
                            }
                            Text(
                                text = if (equippedMount != null) "${data.profile.playerName} · +${equippedMount.speedPercentBonus}%" else data.profile.playerName,
                                fontSize = 9.sp,
                                color = SolarGold,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .background(ObsidianAbyss.copy(alpha = 0.88f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp)
                            )
                        }
                    })
                }

                // Render all 3D entities sorted back-to-front by camera depth!
                val boxSizePx = with(density) { 88.dp.toPx() }
                entities.sortedByDescending { it.proj.depth }.forEach { entity ->
                    val perspectiveScale = (entity.proj.scale / 500f).coerceIn(0.55f, 1.30f)
                    if (entity.proj.x in -60f..(widthPx + 60f) && entity.proj.y in -40f..(heightPx + 60f)) {
                        Box(
                            modifier = Modifier
                                .size(88.dp)
                                .offset {
                                    IntOffset(
                                        (entity.proj.x - boxSizePx * 0.5f).roundToInt(),
                                        (entity.proj.y - boxSizePx * 0.78f).roundToInt()
                                    )
                                },
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            entity.content(perspectiveScale)
                        }
                    }
                }

                // EvoCreo Live Minimap Radar + Compact Hint (Top-Start)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianAbyss.copy(alpha = 0.88f),
                        border = BorderStroke(1.3.dp, accentColor.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .size(width = 96.dp, height = 68.dp)
                            .testTag("adventure_minimap_radar")
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(5.dp)) {
                            val mw = size.width
                            val mh = size.height
                            // Nature habitats
                            city.natureZones.forEach { z ->
                                drawCircle(
                                    color = EarthColor.copy(alpha = 0.35f),
                                    radius = (z.radiusNorm * mw).coerceAtLeast(5f),
                                    center = Offset(z.normX * mw, z.normY * mh)
                                )
                            }
                            // Shop & Heal center markers
                            drawCircle(color = ArcaneCyan, radius = 3.2f, center = Offset(city.shopPos.first * mw, city.shopPos.second * mh))
                            drawCircle(color = EarthColor, radius = 3.2f, center = Offset(city.healCenterPos.first * mw, city.healCenterPos.second * mh))
                            // Rival Trainer & Boss markers
                            drawCircle(color = SolarGold, radius = 3.8f, center = Offset(city.rivalTrainerPos.first * mw, city.rivalTrainerPos.second * mh))
                            drawCircle(color = CrimsonPyro, radius = 4.4f, center = Offset(city.bossPos.first * mw, city.bossPos.second * mh))
                            // Chest marker if uncollected
                            if (!chestCollected) {
                                drawRect(
                                    color = SolarGold,
                                    topLeft = Offset(city.chestPos.first * mw - 3f, city.chestPos.second * mh - 3f),
                                    size = Size(6f, 6f)
                                )
                            }
                            // Pulsing Player Dot
                            val pulse = 4.2f + 1.4f * sin((wildTimeSeconds * 5f).toDouble()).toFloat()
                            drawCircle(
                                color = Color.White.copy(alpha = 0.45f),
                                radius = pulse,
                                center = Offset(displayX * mw, displayY * mh)
                            )
                            drawCircle(
                                color = FrostWhite,
                                radius = 3.2f,
                                center = Offset(displayX * mw, displayY * mh)
                            )
                        }
                    }

                    // Active EvoCreo Tall-Grass / Forest Habitat Radar Banner
                    if (activeHabitatZone != null) {
                        val zoneIcon = if (activeHabitatZone.kind == NatureZoneKind.FOREST) "🌲" else "🌿"
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianAbyss.copy(alpha = 0.90f),
                            border = BorderStroke(1.4.dp, EarthColor),
                            modifier = Modifier.testTag("adventure_habitat_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "$zoneIcon ${activeHabitatZone.labelFr}",
                                        fontSize = 11.sp,
                                        color = EarthColor,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "${city.wildSpawns.size} chimères",
                                        fontSize = 10.sp,
                                        color = MistSlate
                                    )
                                }
                                Button(
                                    onClick = {
                                        val pickedSpawn = city.wildSpawns.randomOrNull()
                                        val pickedCard = pickedSpawn?.cardOrNull()
                                        if (pickedSpawn != null && pickedCard != null) {
                                            targetX = displayX
                                            targetY = displayY
                                            heldCamDir = null
                                            SoundEffectsManager.playWildEncounter()
                                            activeWildEncounter = WildEncounterPrompt(spawn = pickedSpawn, card = pickedCard)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EarthColor, contentColor = ObsidianAbyss),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(48.dp).testTag("adventure_search_grass_btn")
                                ) {
                                    Text("Chercher !", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianAbyss.copy(alpha = 0.80f),
                            border = BorderStroke(1.dp, ObsidianBorder)
                        ) {
                            Text(
                                text = "${season.iconEmoji} ${season.labelFr} · ${s.adventureWalkHint}",
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = FrostWhite,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                                    .width(178.dp)
                            )
                        }
                    }
                }

                // 3D Camera Orbit Controls (Top-End - Enlarged)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianAbyss.copy(alpha = 0.86f),
                    border = BorderStroke(1.4.dp, accentColor.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        IconButton(
                            onClick = { camYawRad -= 0.42f },
                            modifier = Modifier.size(44.dp).testTag("adventure_cam_left")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Cam Left", tint = ArcaneCyan, modifier = Modifier.size(28.dp))
                        }
                        IconButton(
                            onClick = { camYawRad = 0f },
                            modifier = Modifier.size(40.dp).testTag("adventure_cam_reset")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Reset 3D Cam", tint = SolarGold, modifier = Modifier.size(22.dp))
                        }
                        IconButton(
                            onClick = { camYawRad += 0.42f },
                            modifier = Modifier.size(44.dp).testTag("adventure_cam_right")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Cam Right", tint = ArcaneCyan, modifier = Modifier.size(28.dp))
                        }
                    }
                }

                // Large 360° Touch Analog Stick (Bottom-Start)
                AnalogStick3D(
                    accentColor = accentColor,
                    onStickChanged = { vec -> heldCamDir = if (vec == Offset.Zero) null else vec },
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                        .testTag("adventure_analog_stick")
                )

                // Large Emote Strip (Bottom-End)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ObsidianAbyss.copy(alpha = 0.86f),
                    border = BorderStroke(1.2.dp, ObsidianBorder),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("👋", "⚔️", "🔥", "👑").forEach { emote ->
                            Surface(
                                onClick = { onSendEmote(emote) },
                                shape = CircleShape,
                                color = ObsidianElevated,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = emote, fontSize = 20.sp)
                                }
                            }
                        }
                    }
                }
                }
            }
        }

        // Contextual Quick Action Strip (Boss / Chest / Selected Online Player)
        val pickedOnline = selectedOnlinePlayer
        if (pickedOnline != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ObsidianCard,
                border = BorderStroke(1.5.dp, ArcaneCyan),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        PlayerAvatarPortrait(
                            avatarId = pickedOnline.avatarId,
                            frameStyle = pickedOnline.frameStyle,
                            size = 38.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = pickedOnline.playerName,
                                style = MaterialTheme.typography.titleSmall,
                                color = FrostWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Nv.${pickedOnline.playerLevel} · ${city.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ArcaneCyan
                            )
                        }
                    }
                    Button(
                        onClick = {
                            onChallengeOnlinePlayer(pickedOnline)
                            selectedOnlinePlayer = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ArcaneCyan, contentColor = ObsidianAbyss),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(42.dp)
                    ) {
                        Text(s.adventureChallengePlayerBtn, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { selectedOnlinePlayer = null }) {
                        Icon(Icons.Rounded.Close, contentDescription = s.close, tint = MistSlate)
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // EvoCreo Active Squad Strip ("Équipe")
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier.testTag("adventure_squad_strip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Équipe",
                            fontSize = 11.sp,
                            color = MistSlate,
                            fontWeight = FontWeight.Bold
                        )
                        data.deck.take(6).forEach { card ->
                            val injured = card.id in rpgState.injuredCardIds
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .border(1.8.dp, if (injured) CrimsonPyro else EarthColor, CircleShape)
                                    .background(ObsidianElevated)
                            ) {
                                Image(
                                    painter = painterResource(id = artDrawableRes(card.artKey)),
                                    contentDescription = card.name,
                                    contentScale = ContentScale.Crop,
                                    alpha = if (injured) 0.45f else 1f,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        if (distRival < 0.22f) onFightRouteTrainer(city)
                        else onFightBoss(city)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (distRival < 0.22f) SolarGold else CrimsonPyro,
                        contentColor = if (distRival < 0.22f) ObsidianAbyss else FrostWhite
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("adventure_boss_button")
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = when {
                            distRival < 0.22f -> "Défier ${city.rivalTrainerName}"
                            distBoss < 0.18f -> s.adventureBossChallengeBtn
                            else -> "${s.adventureBossLabel}: ${city.bossName}"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = {
                        if (!chestCollected) onCollectChest() else showScholarDialog = true
                    },
                    border = BorderStroke(1.4.dp, if (chestCollected) ArcaneCyan else SolarGold),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("adventure_chest_button")
                ) {
                    Icon(
                        imageVector = if (chestCollected) Icons.Rounded.AutoAwesome else Icons.Rounded.Inventory2,
                        contentDescription = null,
                        tint = if (chestCollected) ArcaneCyan else SolarGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (chestCollected) s.adventureGuideLabel else "+${city.chestShards} ✦",
                        color = if (chestCollected) ArcaneCyan else SolarGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }
        }
    }

    // Wild Card Encounter Modal
    val encounter = activeWildEncounter
    if (encounter != null) {
        val card = encounter.card
        val rareColor = rarityColor(card.rarity)
        val elemColor = elementColor(card.element)
        val alreadyOwned = data.cards.any { it.id == card.id && it.unlocked }
        Dialog(
            onDismissRequest = {
                dismissedUntilMs[encounter.spawn.spawnId] = System.currentTimeMillis() + 6500L
                activeWildEncounter = null
            }
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ObsidianCard,
                border = BorderStroke(2.dp, elemColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = elemColor.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, elemColor)
                    ) {
                        Text(
                            text = s.adventureWildEncounterTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = elemColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(2.dp, rareColor, RoundedCornerShape(18.dp))
                    ) {
                        Image(
                            painter = painterResource(id = artDrawableRes(card.artKey)),
                            contentDescription = card.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = card.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = FrostWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${s.rarityName(card.rarity)} · ${s.elementName(card.element)} · ${s.abilityName(card.ability)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = rareColor,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "ATK ${card.effectiveAttack}  ·  DEF ${card.effectiveDefense}  ·  ${card.manaCost} Mana · ${s.battleAttacksHeader}",
                        style = MaterialTheme.typography.labelLarge,
                        color = SolarGold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (alreadyOwned || card.isPaidTier) {
                            "Combat 1v1 · +45 ✦ · +${city.wildRewardXp} XP"
                        } else {
                            "Combat 1v1 · +${card.name} · +${city.wildRewardXp} XP"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = EarthColor,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                dismissedUntilMs[encounter.spawn.spawnId] = System.currentTimeMillis() + 6500L
                                activeWildEncounter = null
                            },
                            border = BorderStroke(1.dp, MistSlate),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(s.close, color = MistSlate)
                        }
                        Button(
                            onClick = {
                                dismissedUntilMs[encounter.spawn.spawnId] = System.currentTimeMillis() + 8000L
                                activeWildEncounter = null
                                onFightWildCard(card)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SolarGold,
                                contentColor = ObsidianAbyss
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.5f)
                                .height(48.dp)
                                .testTag("adventure_fight_wild_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = s.adventureWildFightCapture,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    // Confirmation Dialog before entering Shop, Heal Center, or NPC House
    val pendingEntry = pendingBuildingEntry
    if (pendingEntry != null) {
        val entryAccent = when (pendingEntry) {
            ActiveBuildingInterior.Shop -> SolarGold
            ActiveBuildingInterior.HealCenter -> EarthColor
            is ActiveBuildingInterior.House -> Color(0xFFFFB74D)
        }
        val entryTitle = when (pendingEntry) {
            ActiveBuildingInterior.Shop -> "Entrer dans le Magasin ?"
            ActiveBuildingInterior.HealCenter -> "Entrer au Centre de Soins ?"
            is ActiveBuildingInterior.House -> "Entrer dans ${pendingEntry.spec.houseTitleFr} ?"
        }
        val entryDesc = when (pendingEntry) {
            ActiveBuildingInterior.Shop -> "Le Marchand vous propose des potions de soin et des cartes montures à l'intérieur."
            ActiveBuildingInterior.HealCenter -> "L'Infirmière peut soigner gratuitement toutes vos chimères à l'intérieur."
            is ActiveBuildingInterior.House -> "${pendingEntry.spec.npcName} (${pendingEntry.spec.npcRoleFr}) vous accueille chez lui pour discuter."
        }
        val entryIcon = when (pendingEntry) {
            ActiveBuildingInterior.Shop -> Icons.Rounded.Storefront
            ActiveBuildingInterior.HealCenter -> Icons.Rounded.LocalHospital
            is ActiveBuildingInterior.House -> Icons.Rounded.Home
        }
        Dialog(
            onDismissRequest = {
                doorReentryCooldownUntilMs = System.currentTimeMillis() + 3000L
                pendingBuildingEntry = null
            }
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ObsidianCard,
                border = BorderStroke(1.8.dp, entryAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("building_entry_confirm_dialog")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = entryAccent.copy(alpha = 0.18f),
                        border = BorderStroke(1.5.dp, entryAccent),
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = entryIcon,
                                contentDescription = entryTitle,
                                tint = entryAccent,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = entryTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = entryAccent,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = entryDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = FrostWhite,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                doorReentryCooldownUntilMs = System.currentTimeMillis() + 3000L
                                pendingBuildingEntry = null
                            },
                            border = BorderStroke(1.2.dp, MistSlate),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("confirm_enter_no")
                        ) {
                            Text("Non", color = MistSlate, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                if (pendingEntry is ActiveBuildingInterior.House) {
                                    onEnterHouse(pendingEntry.spec)
                                }
                                activeInterior = pendingEntry
                                pendingBuildingEntry = null
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = entryAccent,
                                contentColor = ObsidianAbyss
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.4f)
                                .height(48.dp)
                                .testTag("confirm_enter_yes")
                        ) {
                            Text("Oui, entrer", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }

    // Enterable House Interior Dialog (Resident NPC + Quest)
    val openHouse = houseQuestDialogSpec
    if (openHouse != null) {
        HouseInteriorDialog(
            city = city,
            house = openHouse,
            rpgState = rpgState,
            clearedCitiesCount = clearedSet.size,
            onAcceptQuest = { h ->
                onAcceptHouseQuest(h)
            },
            onClaimQuest = onClaimQuest,
            onDismiss = { houseQuestDialogSpec = null }
        )
    }

    // Scholar / PNJ Card Info Dialog
    if (showScholarDialog) {
        val cityNpc = remember(city.cityId) { RpgCatalog.npcForCity(city.cityId) }
        Dialog(onDismissRequest = { showScholarDialog = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ObsidianCard,
                border = BorderStroke(1.5.dp, ArcaneCyan),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PlayerAvatarPortrait(
                            avatarId = cityNpc.avatarId,
                            frameStyle = com.example.model.AvatarFrameStyle.SOLAR_CROWN,
                            size = 46.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "${cityNpc.name} · ${city.name}",
                                style = MaterialTheme.typography.titleMedium,
                                color = ArcaneCyan,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${cityNpc.roleFr} (${cityNpc.tier.labelFr})",
                                style = MaterialTheme.typography.labelSmall,
                                color = SolarGold
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = cityNpc.lore,
                        style = MaterialTheme.typography.bodySmall,
                        color = FrostWhite
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "• Carte PNJ : ${cityNpc.passivePerkFr}\n" +
                            "• ${s.adventureBossLabel} : ${city.bossName} (+${city.bossRewardShards} ✦, +${city.bossRewardXp} XP)\n" +
                            "• ${s.adventureChestLabel} : +${city.chestShards} ✦\n" +
                            "• ${city.wildSpawns.size} ${s.adventureWildTag} : " +
                            city.wildSpawns.mapNotNull { it.cardOrNull()?.name }.joinToString(", "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MistSlate
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { showScholarDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = ArcaneCyan, contentColor = ObsidianAbyss),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(s.close, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // 15-City World Map Dialog
    if (showWorldMap) {
        Dialog(onDismissRequest = { showWorldMap = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ObsidianCard,
                border = BorderStroke(1.5.dp, SolarGold.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MONDE DES 15 VILLES",
                            style = MaterialTheme.typography.titleMedium,
                            color = SolarGold,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { showWorldMap = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = s.close, tint = MistSlate)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .heightIn(max = 400.dp)
                    ) {
                        items(AdventureWorldCatalog.cities, key = { it.cityId.id }) { spec ->
                            val unlocked = AdventureWorldCatalog.isCityUnlocked(spec.cityId, clearedSet)
                            val cleared = spec.cityId.id in clearedSet
                            val isCurrent = spec.cityId == city.cityId
                            val specAccent = Color(spec.accentHex)
                            val specOnlineCount = if (isOfflineMode) {
                                0
                            } else {
                                val othersInSpec = allAdventurePlayers.count { it.cityId == spec.cityId.id }
                                othersInSpec + if (isCurrent) 1 else 0
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isCurrent) specAccent.copy(alpha = 0.14f) else ObsidianElevated,
                                border = BorderStroke(
                                    width = if (isCurrent) 2.dp else 1.dp,
                                    color = when {
                                        isCurrent -> specAccent
                                        unlocked -> specAccent.copy(alpha = 0.45f)
                                        else -> ObsidianBorder
                                    }
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "${spec.cityId.orderIndex}. ${spec.name}",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = if (unlocked) FrostWhite else MistSlate,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (specOnlineCount > 0) {
                                                Spacer(Modifier.width(6.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = EarthColor.copy(alpha = 0.18f)
                                                ) {
                                                    Text(
                                                        text = "● $specOnlineCount",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = EarthColor,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                            if (cleared) {
                                                Spacer(Modifier.width(6.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = EarthColor.copy(alpha = 0.2f)
                                                ) {
                                                    Text(
                                                        text = s.adventureCityClearedBadge,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = EarthColor,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = if (unlocked) {
                                                spec.subtitleFr
                                            } else {
                                                val prevName = spec.previousCityId?.let { AdventureWorldCatalog.cityById(it.id).name } ?: ""
                                                s.adventureCityLockedHint(prevName)
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MistSlate,
                                            maxLines = 2
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    if (!unlocked) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = MistSlate,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    } else if (isCurrent) {
                                        Icon(
                                            imageVector = Icons.Rounded.MilitaryTech,
                                            contentDescription = null,
                                            tint = specAccent,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    } else {
                                        Button(
                                            onClick = {
                                                onEnterCity(spec.cityId.id)
                                                showWorldMap = false
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = specAccent,
                                                contentColor = ObsidianAbyss
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            modifier = Modifier
                                                .height(40.dp)
                                                .testTag("travel_city_${spec.cityId.id}")
                                        ) {
                                            Text(
                                                text = s.adventureTravelBtn,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Live Online Players Across All 7 Cities Dialog
    if (showOnlinePlayersDialog) {
        Dialog(onDismissRequest = { showOnlinePlayersDialog = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ObsidianCard,
                border = BorderStroke(1.5.dp, EarthColor.copy(alpha = 0.75f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Joueurs en ligne ($totalOnlineCount)",
                                style = MaterialTheme.typography.titleMedium,
                                color = EarthColor,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$cityOnlineCount dans ${city.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MistSlate
                            )
                        }
                        IconButton(onClick = { showOnlinePlayersDialog = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = s.close, tint = MistSlate)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .heightIn(max = 340.dp)
                    ) {
                        // Self Card
                        item(key = "self_online") {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SolarGold.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.7f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PlayerAvatarPortrait(
                                        avatarId = cosmetics.avatarPreset.id,
                                        frameStyle = cosmetics.frameStyle,
                                        size = 38.dp
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${data.profile.playerName} (Vous)",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = SolarGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Nv.${data.levelProgress.currentLevel} · ${city.name}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = FrostWhite
                                        )
                                    }
                                }
                            }
                        }

                        items(allAdventurePlayers, key = { it.userId }) { other ->
                            val otherCity = AdventureWorldCatalog.cityById(other.cityId)
                            val canTravelToOther = AdventureWorldCatalog.isCityUnlocked(otherCity.cityId, clearedSet)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ObsidianElevated,
                                border = BorderStroke(1.dp, ObsidianBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PlayerAvatarPortrait(
                                        avatarId = other.avatarId,
                                        frameStyle = other.frameStyle,
                                        size = 36.dp
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = other.playerName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = FrostWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Nv.${other.playerLevel} · ${otherCity.name}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ArcaneCyan
                                        )
                                    }
                                    if (other.cityId != city.cityId.id && canTravelToOther) {
                                        OutlinedButton(
                                            onClick = {
                                                onEnterCity(other.cityId)
                                                showOnlinePlayersDialog = false
                                            },
                                            border = BorderStroke(1.dp, Color(otherCity.accentHex)),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            modifier = Modifier.height(36.dp)
                                        ) {
                                            Text("Rejoindre", fontSize = 11.sp, color = Color(otherCity.accentHex))
                                        }
                                        Spacer(Modifier.width(6.dp))
                                    }
                                    Button(
                                        onClick = {
                                            showOnlinePlayersDialog = false
                                            onChallengeOnlinePlayer(other)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ArcaneCyan,
                                            contentColor = ObsidianAbyss
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(36.dp)
                                    ) {
                                        Text("Défier", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalogStick3D(
    accentColor: Color,
    onStickChanged: (Offset) -> Unit,
    modifier: Modifier = Modifier
) {
    var knobPx by remember { mutableStateOf(Offset.Zero) }
    var isPressed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(152.dp)
            .clip(CircleShape)
            .pointerInput(Unit) {
                val maxRadiusPx = size.width * 0.34f
                val center = Offset(size.width * 0.5f, size.height * 0.5f)
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    isPressed = true

                    fun updateStick(pointerPos: Offset) {
                        val delta = pointerPos - center
                        val dist = hypot(delta.x, delta.y)
                        val clamped = if (dist > maxRadiusPx && dist > 0f) {
                            delta * (maxRadiusPx / dist)
                        } else {
                            delta
                        }
                        knobPx = clamped
                        val nx = if (maxRadiusPx > 0f) (clamped.x / maxRadiusPx).coerceIn(-1f, 1f) else 0f
                        val ny = if (maxRadiusPx > 0f) (-clamped.y / maxRadiusPx).coerceIn(-1f, 1f) else 0f
                        onStickChanged(if (hypot(nx, ny) < 0.08f) Offset.Zero else Offset(nx, ny))
                    }

                    updateStick(down.position)
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change != null && change.pressed) {
                            change.consume()
                            updateStick(change.position)
                        } else {
                            break
                        }
                    }
                    knobPx = Offset.Zero
                    isPressed = false
                    onStickChanged(Offset.Zero)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width * 0.5f, size.height * 0.5f)
            val outerR = size.minDimension * 0.46f

            // Outer Analog Ring Base
            drawCircle(
                color = ObsidianAbyss.copy(alpha = 0.78f),
                radius = outerR,
                center = c
            )
            drawCircle(
                color = accentColor.copy(alpha = if (isPressed) 0.85f else 0.45f),
                radius = outerR,
                center = c,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = if (isPressed) 3f else 2f)
            )
            drawCircle(
                color = accentColor.copy(alpha = 0.16f),
                radius = outerR * 0.58f,
                center = c,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.4f)
            )

            // Cardinal directional ticks
            val tickDist = outerR * 0.78f
            listOf(
                Offset(c.x, c.y - tickDist),
                Offset(c.x, c.y + tickDist),
                Offset(c.x - tickDist, c.y),
                Offset(c.x + tickDist, c.y)
            ).forEach { pt ->
                drawCircle(color = SolarGold.copy(alpha = 0.55f), radius = 3.2f, center = pt)
            }

            // Draggable 3D Thumbstick Knob
            val knobCenter = c + knobPx
            val knobR = outerR * 0.42f
            drawCircle(
                color = Color.Black.copy(alpha = 0.45f),
                radius = knobR,
                center = Offset(knobCenter.x + 2f, knobCenter.y + 4f)
            )
            drawCircle(
                brush = androidx.compose.ui.graphics.Brush.radialGradient(
                    colors = listOf(Color.White, accentColor, ObsidianElevated),
                    center = Offset(knobCenter.x - knobR * 0.25f, knobCenter.y - knobR * 0.25f),
                    radius = knobR * 1.4f
                ),
                radius = knobR,
                center = knobCenter
            )
            drawCircle(
                color = SolarGold.copy(alpha = if (isPressed) 0.95f else 0.65f),
                radius = knobR,
                center = knobCenter,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
            )
        }
    }
}
