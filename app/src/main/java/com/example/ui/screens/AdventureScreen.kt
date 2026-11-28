package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.model.AdventureWorldCatalog
import com.example.model.CityId
import com.example.model.MonsterCard
import com.example.model.OnlineCityPlayer
import com.example.model.WildCardSpawn
import com.example.ui.components.PlayerAvatarPortrait
import com.example.ui.components.artDrawableRes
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
import kotlin.math.hypot
import kotlin.math.roundToInt

private data class WildEncounterPrompt(
    val spawn: WildCardSpawn,
    val card: MonsterCard
)

@Composable
fun AdventureScreen(
    data: HomeDashboardData,
    cosmetics: PlayerCosmetics,
    isOfflineMode: Boolean,
    currentCityId: String,
    playerPos: Pair<Float, Float>,
    myEmote: String,
    onlinePlayers: List<OnlineCityPlayer>,
    onMovePlayer: (Float, Float) -> Unit,
    onEnterCity: (String) -> Unit,
    onSendEmote: (String) -> Unit,
    onCollectChest: () -> Unit,
    onFightWildCard: (MonsterCard) -> Unit,
    onFightBoss: (AdventureCitySpec) -> Unit,
    onChallengeOnlinePlayer: (OnlineCityPlayer) -> Unit,
    onConnectGoogle: () -> Unit
) {
    val s = LocalAppStrings.current
    val city = remember(currentCityId) { AdventureWorldCatalog.cityById(currentCityId) }
    val clearedSet = remember(data.profile.clearedCities) { data.profile.clearedCities.toSet() }
    val chestCollected = city.cityId.id in data.profile.collectedChestCities
    val cityCleared = city.cityId.id in clearedSet
    val accentColor = remember(city) { Color(city.accentHex) }

    var displayX by remember(currentCityId) { mutableFloatStateOf(playerPos.first) }
    var displayY by remember(currentCityId) { mutableFloatStateOf(playerPos.second) }
    var targetX by remember(currentCityId) { mutableFloatStateOf(playerPos.first) }
    var targetY by remember(currentCityId) { mutableFloatStateOf(playerPos.second) }
    var wildTimeSeconds by remember { mutableFloatStateOf(0f) }

    var activeWildEncounter by remember { mutableStateOf<WildEncounterPrompt?>(null) }
    var showWorldMap by remember { mutableStateOf(false) }
    var showScholarDialog by remember { mutableStateOf(false) }
    var selectedOnlinePlayer by remember { mutableStateOf<OnlineCityPlayer?>(null) }
    val dismissedUntilMs = remember { mutableStateMapOf<String, Long>() }

    BackHandler(enabled = showWorldMap || activeWildEncounter != null || showScholarDialog || selectedOnlinePlayer != null) {
        when {
            activeWildEncounter != null -> {
                activeWildEncounter?.let { dismissedUntilMs[it.spawn.spawnId] = System.currentTimeMillis() + 6500L }
                activeWildEncounter = null
            }
            showWorldMap -> showWorldMap = false
            showScholarDialog -> showScholarDialog = false
            selectedOnlinePlayer != null -> selectedOnlinePlayer = null
        }
    }

    // Smooth walking animation + roaming wild card patrol + collision detection
    LaunchedEffect(city.cityId) {
        while (true) {
            delay(33L)
            wildTimeSeconds += 0.033f

            val dx = targetX - displayX
            val dy = targetY - displayY
            val distToTarget = hypot(dx, dy)
            if (distToTarget > 0.004f) {
                val step = 0.011f
                if (distToTarget <= step) {
                    displayX = targetX
                    displayY = targetY
                } else {
                    displayX = (displayX + (dx / distToTarget) * step).coerceIn(0.06f, 0.94f)
                    displayY = (displayY + (dy / distToTarget) * step).coerceIn(0.08f, 0.90f)
                    SoundEffectsManager.playFootstep()
                }
                onMovePlayer(displayX, displayY)
            }

            if (activeWildEncounter == null && !showWorldMap && !showScholarDialog) {
                val now = System.currentTimeMillis()
                for (spawn in city.wildSpawns) {
                    val cooldownEnd = dismissedUntilMs[spawn.spawnId] ?: 0L
                    if (now < cooldownEnd) continue
                    val (wx, wy) = spawn.positionAt(wildTimeSeconds)
                    if (hypot(displayX - wx, displayY - wy) < 0.068f) {
                        val card = spawn.cardOrNull()
                        if (card != null) {
                            targetX = displayX
                            targetY = displayY
                            SoundEffectsManager.playWildEncounter()
                            activeWildEncounter = WildEncounterPrompt(spawn = spawn, card = card)
                            break
                        }
                    }
                }
            }
        }
    }

    fun stepMove(dx: Float, dy: Float) {
        val nx = (displayX + dx).coerceIn(0.06f, 0.94f)
        val ny = (displayY + dy).coerceIn(0.08f, 0.90f)
        targetX = nx
        targetY = ny
        displayX = nx
        displayY = ny
        onMovePlayer(nx, ny)
    }

    val distBoss = hypot(displayX - city.bossPos.first, displayY - city.bossPos.second)
    val distChest = hypot(displayX - city.chestPos.first, displayY - city.chestPos.second)
    val distGuide = hypot(displayX - city.guidePos.first, displayY - city.guidePos.second)
    val distPortal = hypot(displayX - city.portalPos.first, displayY - city.portalPos.second)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianAbyss)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // City Header & World Map Trigger
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = ObsidianCard,
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = accentColor.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = "${city.cityId.orderIndex}/7",
                                style = MaterialTheme.typography.labelSmall,
                                color = accentColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = city.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = FrostWhite,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (cityCleared) {
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = s.adventureCityClearedBadge,
                                tint = EarthColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = city.subtitleFr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MistSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isOfflineMode) {
                            Surface(
                                onClick = onConnectGoogle,
                                shape = RoundedCornerShape(6.dp),
                                color = ArcaneCyan.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, ArcaneCyan.copy(alpha = 0.6f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.WifiOff, contentDescription = null, tint = ArcaneCyan, modifier = Modifier.size(11.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "${s.offlineBadge} · ${s.connectGoogleBtn}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ArcaneCyan
                                    )
                                }
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Groups, contentDescription = null, tint = EarthColor, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = s.adventureOnlineHere(onlinePlayers.size + 1),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EarthColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { showWorldMap = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = ObsidianAbyss
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("adventure_world_map_button")
                ) {
                    Icon(Icons.Rounded.Map, contentDescription = s.adventureWorldMapBtn, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = s.adventureWorldMapBtn,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Walkable 2D City World Map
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
                val density = LocalDensity.current
                val widthPx = with(density) { maxWidth.toPx() }
                val heightPx = with(density) { maxHeight.toPx() }

                // City Terrain & Architectural Scenery
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(city.cityId) {
                            detectTapGestures { offset ->
                                if (widthPx > 0f && heightPx > 0f) {
                                    targetX = (offset.x / widthPx).coerceIn(0.06f, 0.94f)
                                    targetY = (offset.y / heightPx).coerceIn(0.08f, 0.90f)
                                    selectedOnlinePlayer = null
                                }
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val groundDark = Color(city.groundDarkHex)
                    val groundMid = Color(city.groundMidHex)
                    val roadColor = Color(city.roadHex)
                    val roofColor = Color(city.roofHex)
                    val accent = Color(city.accentHex)

                    // Base terrain
                    drawRect(
                        brush = Brush.verticalGradient(listOf(groundDark, groundMid, groundDark)),
                        size = size
                    )

                    // Main Cross-Streets & Ring Boulevard
                    val hRoadTop = h * 0.45f
                    val hRoadHeight = h * 0.10f
                    drawRect(
                        color = roadColor.copy(alpha = 0.85f),
                        topLeft = Offset(w * 0.05f, hRoadTop),
                        size = Size(w * 0.90f, hRoadHeight)
                    )
                    val vRoadLeft = w * 0.45f
                    val vRoadWidth = w * 0.10f
                    drawRect(
                        color = roadColor.copy(alpha = 0.85f),
                        topLeft = Offset(vRoadLeft, h * 0.07f),
                        size = Size(vRoadWidth, h * 0.84f)
                    )
                    drawRoundRect(
                        color = roadColor.copy(alpha = 0.55f),
                        topLeft = Offset(w * 0.14f, h * 0.18f),
                        size = Size(w * 0.72f, h * 0.64f),
                        cornerRadius = CornerRadius(26f, 26f),
                        style = Stroke(width = w * 0.045f)
                    )

                    // Central Plaza & City Sigil
                    val plazaCenter = Offset(w * 0.50f, h * 0.50f)
                    val plazaRadius = minOf(w, h) * 0.14f
                    drawCircle(
                        color = roadColor,
                        radius = plazaRadius,
                        center = plazaCenter
                    )
                    drawCircle(
                        color = accent.copy(alpha = 0.55f),
                        radius = plazaRadius * 0.85f,
                        center = plazaCenter,
                        style = Stroke(width = 3f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accent.copy(alpha = 0.32f), Color.Transparent),
                            center = plazaCenter,
                            radius = plazaRadius * 0.7f
                        ),
                        radius = plazaRadius * 0.7f,
                        center = plazaCenter
                    )

                    // District Buildings (4 city blocks)
                    val buildingBlocks = listOf(
                        Offset(0.08f, 0.09f) to Size(0.14f, 0.08f),
                        Offset(0.28f, 0.09f) to Size(0.12f, 0.08f),
                        Offset(0.60f, 0.09f) to Size(0.13f, 0.08f),
                        Offset(0.08f, 0.83f) to Size(0.14f, 0.08f),
                        Offset(0.29f, 0.83f) to Size(0.12f, 0.08f),
                        Offset(0.60f, 0.83f) to Size(0.12f, 0.08f)
                    )
                    buildingBlocks.forEach { (posFrac, sizeFrac) ->
                        val bx = w * posFrac.x
                        val by = h * posFrac.y
                        val bw = w * sizeFrac.width
                        val bh = h * sizeFrac.height
                        // 2D wall extrusion below roof for RPG depth
                        drawRoundRect(
                            color = Color.Black.copy(alpha = 0.42f),
                            topLeft = Offset(bx + 4f, by + 7f),
                            size = Size(bw, bh),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                        drawRoundRect(
                            color = groundDark.copy(alpha = 0.95f),
                            topLeft = Offset(bx, by + bh * 0.45f),
                            size = Size(bw, bh * 0.68f),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                        // Roof
                        drawRoundRect(
                            color = roofColor,
                            topLeft = Offset(bx, by),
                            size = Size(bw, bh * 0.82f),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                        // Trim
                        drawRoundRect(
                            color = accent.copy(alpha = 0.55f),
                            topLeft = Offset(bx, by),
                            size = Size(bw, bh * 0.82f),
                            cornerRadius = CornerRadius(10f, 10f),
                            style = Stroke(width = 2f)
                        )
                        // Door & Glowing windows
                        drawRect(
                            color = Color(0xFF2B1B12),
                            topLeft = Offset(bx + bw * 0.44f, by + bh * 0.72f),
                            size = Size(bw * 0.14f, bh * 0.34f)
                        )
                        drawCircle(
                            color = accent.copy(alpha = 0.82f),
                            radius = 4f,
                            center = Offset(bx + bw * 0.28f, by + bh * 0.48f)
                        )
                        drawCircle(
                            color = accent.copy(alpha = 0.82f),
                            radius = 4f,
                            center = Offset(bx + bw * 0.72f, by + bh * 0.48f)
                        )
                    }

                    // 2D Cobblestone stepping stones along main roads
                    for (stepIdx in 1..8) {
                        val sx = w * (0.08f + stepIdx * 0.10f)
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = 5f,
                            center = Offset(sx, h * 0.50f)
                        )
                        val sy = h * (0.10f + stepIdx * 0.09f)
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = 5f,
                            center = Offset(w * 0.50f, sy)
                        )
                    }

                    // Biome landmarks
                    when (city.cityId) {
                        CityId.PYROFORGE -> {
                            drawCircle(Color(0xFFFF5E36).copy(alpha = 0.30f), radius = w * 0.06f, center = Offset(w * 0.15f, h * 0.50f))
                            drawCircle(Color(0xFFFFA726).copy(alpha = 0.35f), radius = w * 0.03f, center = Offset(w * 0.15f, h * 0.50f))
                        }
                        CityId.CRYOVALE -> {
                            drawCircle(Color(0xFF8CEBFF).copy(alpha = 0.25f), radius = w * 0.055f, center = Offset(w * 0.85f, h * 0.50f))
                        }
                        CityId.SYLVALIS -> {
                            listOf(Offset(0.11f, 0.36f), Offset(0.89f, 0.38f), Offset(0.12f, 0.65f)).forEach { p ->
                                drawCircle(Color(0xFF2E8B57).copy(alpha = 0.55f), radius = w * 0.042f, center = Offset(w * p.x, h * p.y))
                            }
                        }
                        CityId.THALASSIA -> {
                            drawRect(
                                color = Color(0xFF19647E).copy(alpha = 0.45f),
                                topLeft = Offset(0f, h * 0.92f),
                                size = Size(w, h * 0.08f)
                            )
                        }
                        else -> {
                            drawCircle(
                                color = accent.copy(alpha = 0.22f),
                                radius = minOf(w, h) * 0.35f,
                                center = plazaCenter,
                                style = Stroke(width = 1.5f)
                            )
                        }
                    }

                    // Walking target indicator
                    if (hypot(targetX - displayX, targetY - displayY) > 0.02f) {
                        val tx = w * targetX
                        val ty = h * targetY
                        drawCircle(
                            color = accent.copy(alpha = 0.85f),
                            radius = 12f,
                            center = Offset(tx, ty),
                            style = Stroke(width = 2.5f)
                        )
                        drawCircle(
                            color = accent.copy(alpha = 0.35f),
                            radius = 5f,
                            center = Offset(tx, ty)
                        )
                    }
                }

                // 1. Shard Treasure Chest
                val chestSizePx = with(density) { 44.dp.toPx() }
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (city.chestPos.first * widthPx - chestSizePx / 2f).roundToInt().coerceIn(0, (widthPx - chestSizePx).toInt().coerceAtLeast(0)),
                                (city.chestPos.second * heightPx - chestSizePx / 2f).roundToInt().coerceIn(0, (heightPx - chestSizePx).toInt().coerceAtLeast(0))
                            )
                        }
                        .clickable {
                            if (distChest < 0.16f) {
                                onCollectChest()
                            } else {
                                targetX = city.chestPos.first
                                targetY = city.chestPos.second
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = ObsidianAbyss.copy(alpha = 0.88f),
                            border = BorderStroke(1.5.dp, if (chestCollected) MistSlate else SolarGold),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (chestCollected) Icons.Rounded.CheckCircle else Icons.Rounded.Inventory2,
                                    contentDescription = s.adventureChestLabel,
                                    tint = if (chestCollected) MistSlate else SolarGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = if (chestCollected) s.adventureChestOpened else "+${city.chestShards}✦",
                            fontSize = 9.sp,
                            color = if (chestCollected) MistSlate else SolarGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(ObsidianAbyss.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 3.dp)
                        )
                    }
                }

                // 2. City Scholar NPC
                val npcSizePx = with(density) { 48.dp.toPx() }
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (city.guidePos.first * widthPx - npcSizePx / 2f).roundToInt().coerceIn(0, (widthPx - npcSizePx).toInt().coerceAtLeast(0)),
                                (city.guidePos.second * heightPx - npcSizePx / 2f).roundToInt().coerceIn(0, (heightPx - npcSizePx).toInt().coerceAtLeast(0))
                            )
                        }
                        .clickable {
                            if (distGuide < 0.18f) {
                                showScholarDialog = true
                            } else {
                                targetX = city.guidePos.first
                                targetY = city.guidePos.second
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = ObsidianAbyss.copy(alpha = 0.9f),
                            border = BorderStroke(1.5.dp, ArcaneCyan),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Public,
                                    contentDescription = s.adventureGuideLabel,
                                    tint = ArcaneCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = s.adventureGuideLabel,
                            fontSize = 9.sp,
                            color = ArcaneCyan,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(ObsidianAbyss.copy(alpha = 0.78f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 3.dp)
                        )
                    }
                }

                // 3. Inter-City Portal (opens 7-City World Map)
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (city.portalPos.first * widthPx - npcSizePx / 2f).roundToInt().coerceIn(0, (widthPx - npcSizePx).toInt().coerceAtLeast(0)),
                                (city.portalPos.second * heightPx - npcSizePx / 2f).roundToInt().coerceIn(0, (heightPx - npcSizePx).toInt().coerceAtLeast(0))
                            )
                        }
                        .clickable { showWorldMap = true },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = ObsidianAbyss.copy(alpha = 0.9f),
                            border = BorderStroke(2.dp, accentColor),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Explore,
                                    contentDescription = s.adventureWorldMapBtn,
                                    tint = accentColor,
                                    modifier = Modifier.size(20.dp)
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
                }

                // 4. City Champion Boss
                val bossWidthPx = with(density) { 64.dp.toPx() }
                val bossHeightPx = with(density) { 58.dp.toPx() }
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (city.bossPos.first * widthPx - bossWidthPx / 2f).roundToInt().coerceIn(0, (widthPx - bossWidthPx).toInt().coerceAtLeast(0)),
                                (city.bossPos.second * heightPx - bossHeightPx / 2f).roundToInt().coerceIn(0, (heightPx - bossHeightPx).toInt().coerceAtLeast(0))
                            )
                        }
                        .clickable {
                            if (distBoss < 0.18f) {
                                onFightBoss(city)
                            } else {
                                targetX = city.bossPos.first
                                targetY = city.bossPos.second
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        PlayerAvatarPortrait(
                            avatarId = city.bossAvatarId,
                            frameStyle = city.bossFrame,
                            size = 40.dp,
                            isActiveTurn = true
                        )
                        Text(
                            text = city.bossName,
                            fontSize = 9.sp,
                            color = CrimsonPyro,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .background(ObsidianAbyss.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp)
                        )
                    }
                }

                // 5. Roaming Wild Monster Cards (patrolling the streets)
                val wildItemPx = with(density) { 52.dp.toPx() }
                city.wildSpawns.forEach { spawn ->
                    val wildCard = spawn.cardOrNull()
                    if (wildCard != null) {
                        val (wx, wy) = spawn.positionAt(wildTimeSeconds)
                        val elemColor = elementColor(wildCard.element)
                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        (wx * widthPx - wildItemPx / 2f).roundToInt().coerceIn(0, (widthPx - wildItemPx).toInt().coerceAtLeast(0)),
                                        (wy * heightPx - wildItemPx / 2f).roundToInt().coerceIn(0, (heightPx - wildItemPx).toInt().coerceAtLeast(0))
                                    )
                                }
                                .clickable {
                                    if (hypot(displayX - wx, displayY - wy) < 0.18f) {
                                        activeWildEncounter = WildEncounterPrompt(spawn = spawn, card = wildCard)
                                    } else {
                                        targetX = wx
                                        targetY = wy
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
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
                                    text = s.adventureWildTag,
                                    fontSize = 8.sp,
                                    color = elemColor,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier
                                        .background(ObsidianAbyss.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 3.dp)
                                )
                            }
                        }
                    }
                }

                // 6. Live Online Players walking in the same city
                val onlineBoxPx = with(density) { 58.dp.toPx() }
                onlinePlayers.forEach { other ->
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (other.posX * widthPx - onlineBoxPx / 2f).roundToInt().coerceIn(0, (widthPx - onlineBoxPx).toInt().coerceAtLeast(0)),
                                    (other.posY * heightPx - onlineBoxPx / 2f).roundToInt().coerceIn(0, (heightPx - onlineBoxPx).toInt().coerceAtLeast(0))
                                )
                            }
                            .clickable { selectedOnlinePlayer = other },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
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
                            PlayerAvatarPortrait(
                                avatarId = other.avatarId,
                                frameStyle = other.frameStyle,
                                size = 34.dp,
                                isActiveTurn = false
                            )
                            Text(
                                text = "${other.playerName} · Nv.${other.playerLevel}",
                                fontSize = 8.sp,
                                color = FrostWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .background(ObsidianAbyss.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 3.dp)
                            )
                        }
                    }
                }

                // 7. Your Physical Avatar
                val meBoxPx = with(density) { 62.dp.toPx() }
                Box(
                    modifier = Modifier.offset {
                        IntOffset(
                            (displayX * widthPx - meBoxPx / 2f).roundToInt().coerceIn(0, (widthPx - meBoxPx).toInt().coerceAtLeast(0)),
                            (displayY * heightPx - meBoxPx / 2f).roundToInt().coerceIn(0, (heightPx - meBoxPx).toInt().coerceAtLeast(0))
                        )
                    },
                    contentAlignment = Alignment.Center
                ) {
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
                        PlayerAvatarPortrait(
                            avatarId = cosmetics.avatarPreset.id,
                            frameStyle = cosmetics.frameStyle,
                            size = 42.dp,
                            isActiveTurn = true
                        )
                        Text(
                            text = data.profile.playerName,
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
                }

                // Walk Instruction Overlay Chip (Top-Left)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ObsidianAbyss.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = s.adventureWalkHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = FrostWhite,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .width(210.dp)
                    )
                }

                // Virtual D-Pad Overlay (Bottom-Start)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ObsidianAbyss.copy(alpha = 0.80f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(4.dp)
                    ) {
                        IconButton(
                            onClick = { stepMove(0f, -0.06f) },
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("adventure_dpad_up")
                        ) {
                            Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Up", tint = SolarGold)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                            IconButton(
                                onClick = { stepMove(-0.06f, 0f) },
                                modifier = Modifier
                                    .size(38.dp)
                                    .testTag("adventure_dpad_left")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Left", tint = SolarGold)
                            }
                            IconButton(
                                onClick = { stepMove(0.06f, 0f) },
                                modifier = Modifier
                                    .size(38.dp)
                                    .testTag("adventure_dpad_right")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Right", tint = SolarGold)
                            }
                        }
                        IconButton(
                            onClick = { stepMove(0f, 0.06f) },
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("adventure_dpad_down")
                        ) {
                            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Down", tint = SolarGold)
                        }
                    }
                }

                // Emote Strip (Bottom-End)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianAbyss.copy(alpha = 0.82f),
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("👋", "⚔️", "🔥", "👑").forEach { emote ->
                            Surface(
                                onClick = { onSendEmote(emote) },
                                shape = CircleShape,
                                color = ObsidianElevated,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = emote, fontSize = 15.sp)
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
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onFightBoss(city) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonPyro,
                        contentColor = FrostWhite
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("adventure_boss_button")
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (distBoss < 0.18f) s.adventureBossChallengeBtn else "${s.adventureBossLabel}: ${city.bossName}",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = {
                        if (!chestCollected) onCollectChest() else showScholarDialog = true
                    },
                    border = BorderStroke(1.dp, if (chestCollected) ArcaneCyan else SolarGold),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("adventure_chest_button")
                ) {
                    Icon(
                        imageVector = if (chestCollected) Icons.Rounded.AutoAwesome else Icons.Rounded.Inventory2,
                        contentDescription = null,
                        tint = if (chestCollected) ArcaneCyan else SolarGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (chestCollected) s.adventureGuideLabel else "+${city.chestShards} ✦",
                        color = if (chestCollected) ArcaneCyan else SolarGold,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
            }
        }
    }

    // Wild Card Encounter Modal (when player crosses a patrolling wild card!)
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
                    modifier = Modifier.padding(18.dp),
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
                        text = if (alreadyOwned || card.isPaidTier) "+45 ✦" else "+ ${card.name}",
                        style = MaterialTheme.typography.labelMedium,
                        color = EarthColor,
                        fontWeight = FontWeight.Bold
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

    // Scholar NPC Info Dialog
    if (showScholarDialog) {
        Dialog(onDismissRequest = { showScholarDialog = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ObsidianCard,
                border = BorderStroke(1.5.dp, ArcaneCyan),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "${s.adventureGuideLabel} · ${city.name}",
                        style = MaterialTheme.typography.titleMedium,
                        color = ArcaneCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = city.subtitleFr,
                        style = MaterialTheme.typography.bodyMedium,
                        color = FrostWhite
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "• ${s.adventureBossLabel} : ${city.bossName} (+${city.bossRewardShards} ✦, +${city.bossRewardXp} XP)\n" +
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

    // 7-City World Map Dialog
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
                            text = s.adventureTitle,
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
                        modifier = Modifier.height(420.dp)
                    ) {
                        items(AdventureWorldCatalog.cities, key = { it.cityId.id }) { spec ->
                            val unlocked = AdventureWorldCatalog.isCityUnlocked(spec.cityId, clearedSet)
                            val cleared = spec.cityId.id in clearedSet
                            val isCurrent = spec.cityId == city.cityId
                            val specAccent = Color(spec.accentHex)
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
}
