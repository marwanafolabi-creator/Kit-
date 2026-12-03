package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEffectsManager
import com.example.data.PlayerCosmetics
import com.example.model.AdventureCitySpec
import com.example.model.CharacterAppearance
import com.example.model.CityHouseSpec
import com.example.model.ElementType
import com.example.model.HeroFacing
import com.example.model.HeroHairColor
import com.example.model.HeroHairStyle
import com.example.model.HeroOutfitStyle
import com.example.model.HeroWeapon
import com.example.model.RpgInventoryState
import com.example.model.SkinTone
import com.example.ui.theme.ArcaneCyan
import com.example.ui.theme.CrimsonPyro
import com.example.ui.theme.EarthColor
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.MistSlate
import com.example.ui.theme.ObsidianAbyss
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.SolarGold
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

sealed interface ActiveBuildingInterior {
    data object Shop : ActiveBuildingInterior
    data object HealCenter : ActiveBuildingInterior
    data class House(val spec: CityHouseSpec) : ActiveBuildingInterior
}

/**
 * Walkable EvoCreo 2.5D RPG Building Interior:
 * Renders the hero inside the Shop, Heal Center, or NPC House with counter/NPC interaction and red exit doormat.
 */
@Composable
fun AdventureBuildingInteriorView(
    interior: ActiveBuildingInterior,
    city: AdventureCitySpec,
    playerName: String,
    avatarElement: ElementType,
    cosmetics: PlayerCosmetics,
    rpgState: RpgInventoryState,
    heldStickDir: Offset?,
    timeSeconds: Float,
    onOpenShopCounter: () -> Unit,
    onOpenHealCounter: () -> Unit,
    onOpenHouseQuest: (CityHouseSpec) -> Unit,
    onExitBuilding: () -> Unit,
    analogStickOverlay: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(city.accentHex)
    val density = LocalDensity.current

    // Hero indoor position (normalized [0..1] inside room bounds)
    var indoorX by remember(interior) { mutableFloatStateOf(0.50f) }
    var indoorY by remember(interior) { mutableFloatStateOf(0.76f) }
    var targetX by remember(interior) { mutableFloatStateOf(0.50f) }
    var targetY by remember(interior) { mutableFloatStateOf(0.76f) }
    var heroFacing by remember(interior) { mutableStateOf(HeroFacing.UP) }
    var entryElapsedSec by remember(interior) { mutableFloatStateOf(0f) }

    val interactX = 0.50f
    val interactY = when (interior) {
        ActiveBuildingInterior.Shop -> 0.42f
        ActiveBuildingInterior.HealCenter -> 0.42f
        is ActiveBuildingInterior.House -> 0.37f
    }

    val isWalking = heldStickDir != null || hypot(targetX - indoorX, targetY - indoorY) > 0.008f

    LaunchedEffect(interior) {
        while (true) {
            delay(33L)
            entryElapsedSec += 0.033f
            val hold = heldStickDir
            if (hold != null && hypot(hold.x, hold.y) > 0.08f) {
                val speed = 0.016f
                val dx = hold.x * speed
                val dy = -hold.y * speed
                indoorX = (indoorX + dx).coerceIn(0.14f, 0.86f)
                indoorY = (indoorY + dy).coerceIn(0.41f, 0.91f)
                targetX = indoorX
                targetY = indoorY
                heroFacing = if (abs(dx) > abs(dy)) {
                    if (dx >= 0f) HeroFacing.RIGHT else HeroFacing.LEFT
                } else {
                    if (dy <= 0f) HeroFacing.UP else HeroFacing.DOWN
                }
                SoundEffectsManager.playFootstep()
            } else {
                val dx = targetX - indoorX
                val dy = targetY - indoorY
                val dist = hypot(dx, dy)
                if (dist > 0.006f) {
                    val step = 0.015f
                    if (dist <= step) {
                        indoorX = targetX
                        indoorY = targetY
                    } else {
                        val sdx = (dx / dist) * step
                        val sdy = (dy / dist) * step
                        indoorX = (indoorX + sdx).coerceIn(0.14f, 0.86f)
                        indoorY = (indoorY + sdy).coerceIn(0.41f, 0.91f)
                        SoundEffectsManager.playFootstep()
                    }
                    heroFacing = if (abs(dx) > abs(dy)) {
                        if (dx >= 0f) HeroFacing.RIGHT else HeroFacing.LEFT
                    } else {
                        if (dy <= 0f) HeroFacing.UP else HeroFacing.DOWN
                    }
                }
            }

            // Walking back onto the red exit doormat after initial entry automatically exits outside
            if (entryElapsedSec > 0.9f && indoorY >= 0.875f && abs(indoorX - 0.50f) <= 0.13f) {
                onExitBuilding()
                break
            }
        }
    }

    val distToCounter = hypot(indoorX - interactX, indoorY - interactY)
    val nearCounter = distToCounter < 0.17f

    val npcAppearance = remember(interior) {
        when (interior) {
            ActiveBuildingInterior.Shop -> CharacterAppearance(
                skinTone = SkinTone.GOLDEN,
                hairStyle = HeroHairStyle.WARRIOR,
                hairColor = HeroHairColor.GOLD,
                outfitStyle = HeroOutfitStyle.SOLAR_ARMOR,
                weapon = HeroWeapon.SOLAR_BLADE,
                hasCape = false
            )
            ActiveBuildingInterior.HealCenter -> CharacterAppearance(
                skinTone = SkinTone.FAIR,
                hairStyle = HeroHairStyle.VALKYRIE,
                hairColor = HeroHairColor.CYAN,
                outfitStyle = HeroOutfitStyle.FROST_ROBE,
                weapon = HeroWeapon.ARCANE_STAFF,
                hasCape = false
            )
            is ActiveBuildingInterior.House -> defaultAppearanceForAvatar(interior.spec.npcAvatarId)
        }
    }

    val roomTitle = when (interior) {
        ActiveBuildingInterior.Shop -> "Magasin · ${city.name}"
        ActiveBuildingInterior.HealCenter -> "Centre de Soins · ${city.name}"
        is ActiveBuildingInterior.House -> interior.spec.houseTitleFr
    }
    val roomAccent = when (interior) {
        ActiveBuildingInterior.Shop -> SolarGold
        ActiveBuildingInterior.HealCenter -> EarthColor
        is ActiveBuildingInterior.House -> Color(0xFFFFB74D)
    }
    val npcName = when (interior) {
        ActiveBuildingInterior.Shop -> "Marchand"
        ActiveBuildingInterior.HealCenter -> "Infirmière"
        is ActiveBuildingInterior.House -> interior.spec.npcName
    }
    val interactLabel = when (interior) {
        ActiveBuildingInterior.Shop -> "Acheter / Équiper"
        ActiveBuildingInterior.HealCenter -> "Soigner l'équipe"
        is ActiveBuildingInterior.House -> "Parler · Quête"
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1A1E28))
            .testTag("adventure_building_interior")
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        // 1. EvoCreo 2.5D RPG Indoor Floor, Walls, Furniture & Exit Doormat
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(interior) {
                    detectTapGestures { tap ->
                        if (widthPx > 0f && heightPx > 0f) {
                            val nx = (tap.x / widthPx).coerceIn(0.14f, 0.86f)
                            val ny = (tap.y / heightPx).coerceIn(0.41f, 0.91f)
                            targetX = nx
                            targetY = ny
                        }
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            val wallH = h * 0.27f

            // Ambient shadow vignette behind room border
            drawRect(color = Color(0xFF141821), topLeft = Offset.Zero, size = Size(w, h))

            // Floor by building kind
            when (interior) {
                ActiveBuildingInterior.Shop -> {
                    // Warm golden parquet floorboards
                    drawRect(color = Color(0xFFD6A86E), topLeft = Offset(0f, wallH), size = Size(w, h - wallH))
                    val cols = 10
                    val rows = 8
                    val cw = w / cols
                    val ch = (h - wallH) / rows
                    for (r in 0 until rows) {
                        for (c in 0 until cols) {
                            val tint = if ((r + c) % 2 == 0) Color(0xFFE0B67D) else Color(0xFFC9985B)
                            drawRect(
                                color = tint,
                                topLeft = Offset(c * cw, wallH + r * ch),
                                size = Size(cw, ch)
                            )
                            drawRect(
                                color = Color(0xFF9C6D3B).copy(alpha = 0.35f),
                                topLeft = Offset(c * cw, wallH + r * ch),
                                size = Size(cw, ch),
                                style = Stroke(width = 1.2f)
                            )
                        }
                    }
                    // Back Wall
                    drawRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFF28559A), Color(0xFF3E78C9))),
                        topLeft = Offset.Zero,
                        size = Size(w, wallH)
                    )
                    drawRect(color = Color(0xFF1B3561), topLeft = Offset(0f, wallH - 8f), size = Size(w, 8f))

                    // Potion display shelves on left & right back walls
                    listOf(w * 0.12f, w * 0.66f).forEach { sx ->
                        drawRoundRect(
                            color = Color(0xFF6B4226),
                            topLeft = Offset(sx, wallH * 0.22f),
                            size = Size(w * 0.22f, wallH * 0.62f),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                        val bottleCols = listOf(Color(0xFF4CAF50), Color(0xFF29B6F6), Color(0xFFFFCA28), Color(0xFFEF5350))
                        bottleCols.forEachIndexed { bi, bCol ->
                            val bx = sx + w * 0.03f + bi * (w * 0.048f)
                            drawCircle(color = bCol, radius = 9f, center = Offset(bx, wallH * 0.42f))
                            drawCircle(color = Color.White.copy(alpha = 0.7f), radius = 3f, center = Offset(bx - 2f, wallH * 0.39f))
                        }
                    }

                    // Shopkeeper Reception Counter Desk
                    drawRoundRect(
                        color = Color(0xFF7D4B28),
                        topLeft = Offset(w * 0.30f, h * 0.32f),
                        size = Size(w * 0.40f, h * 0.08f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawRoundRect(
                        color = Color(0xFF4E2D15),
                        topLeft = Offset(w * 0.30f, h * 0.32f),
                        size = Size(w * 0.40f, h * 0.08f),
                        cornerRadius = CornerRadius(12f, 12f),
                        style = Stroke(width = 3f)
                    )
                }

                ActiveBuildingInterior.HealCenter -> {
                    // Clean clinical checkerboard tiles
                    val cols = 12
                    val rows = 8
                    val cw = w / cols
                    val ch = (h - wallH) / rows
                    for (r in 0 until rows) {
                        for (c in 0 until cols) {
                            val tile = if ((r + c) % 2 == 0) Color(0xFFF2F9FC) else Color(0xFFD9EEF5)
                            drawRect(color = tile, topLeft = Offset(c * cw, wallH + r * ch), size = Size(cw, ch))
                            drawRect(
                                color = Color(0xFFB5D6E3),
                                topLeft = Offset(c * cw, wallH + r * ch),
                                size = Size(cw, ch),
                                style = Stroke(width = 1f)
                            )
                        }
                    }
                    // Center EvoCreo clinic carpet ring
                    drawCircle(
                        color = Color(0xFF3FD0A4).copy(alpha = 0.22f),
                        radius = minOf(w, h) * 0.18f,
                        center = Offset(w * 0.50f, h * 0.60f)
                    )
                    drawCircle(
                        color = Color(0xFFE53935).copy(alpha = 0.55f),
                        radius = minOf(w, h) * 0.18f,
                        center = Offset(w * 0.50f, h * 0.60f),
                        style = Stroke(width = 3.5f)
                    )

                    // Clinical White/Red Back Wall
                    drawRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFFDCEBF2), Color(0xFFF6FBFE))),
                        topLeft = Offset.Zero,
                        size = Size(w, wallH)
                    )
                    drawRect(color = Color(0xFFE53935), topLeft = Offset(0f, wallH - 10f), size = Size(w, 10f))

                    // Healing machine pods (left & right of nurse desk)
                    val podGlow = 0.65f + 0.35f * sin((timeSeconds * 4f).toDouble()).toFloat()
                    listOf(w * 0.20f, w * 0.80f).forEach { px ->
                        drawRoundRect(
                            color = Color(0xFF364559),
                            topLeft = Offset(px - 34f, wallH * 0.35f),
                            size = Size(68f, wallH * 0.58f),
                            cornerRadius = CornerRadius(14f, 14f)
                        )
                        drawCircle(
                            color = Color(0xFF3FD0A4).copy(alpha = podGlow),
                            radius = 15f,
                            center = Offset(px, wallH * 0.62f)
                        )
                    }

                    // Medical Reception Counter Desk
                    drawRoundRect(
                        color = Color(0xFFFFFFFF),
                        topLeft = Offset(w * 0.30f, h * 0.32f),
                        size = Size(w * 0.40f, h * 0.08f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawRoundRect(
                        color = Color(0xFFE53935),
                        topLeft = Offset(w * 0.30f, h * 0.32f),
                        size = Size(w * 0.40f, h * 0.08f),
                        cornerRadius = CornerRadius(12f, 12f),
                        style = Stroke(width = 3f)
                    )
                }

                is ActiveBuildingInterior.House -> {
                    // Cozy cottage wooden planks
                    val cols = 10
                    val rows = 8
                    val cw = w / cols
                    val ch = (h - wallH) / rows
                    for (r in 0 until rows) {
                        for (c in 0 until cols) {
                            val plank = if ((r + c) % 2 == 0) Color(0xFFC48E5A) else Color(0xFFB37D4A)
                            drawRect(color = plank, topLeft = Offset(c * cw, wallH + r * ch), size = Size(cw, ch))
                            drawRect(
                                color = Color(0xFF7D5029).copy(alpha = 0.42f),
                                topLeft = Offset(c * cw, wallH + r * ch),
                                size = Size(cw, ch),
                                style = Stroke(width = 1.4f)
                            )
                        }
                    }
                    // Warm wallpaper back wall
                    drawRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFF7D563B), Color(0xFF9C7050))),
                        topLeft = Offset.Zero,
                        size = Size(w, wallH)
                    )
                    drawRect(color = Color(0xFF523420), topLeft = Offset(0f, wallH - 9f), size = Size(w, 9f))

                    // Sunny Left Window
                    drawRect(color = Color(0xFF9BE7FF), topLeft = Offset(w * 0.14f, wallH * 0.22f), size = Size(w * 0.14f, wallH * 0.48f))
                    drawRect(color = Color(0xFF4E301B), topLeft = Offset(w * 0.14f, wallH * 0.22f), size = Size(w * 0.14f, wallH * 0.48f), style = Stroke(width = 4f))

                    // Cozy Stone Fireplace Right
                    val fpX = w * 0.74f
                    drawRoundRect(
                        color = Color(0xFF50596B),
                        topLeft = Offset(fpX, wallH * 0.20f),
                        size = Size(w * 0.14f, wallH * 0.78f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    val ember = 0.75f + 0.25f * sin((timeSeconds * 6f).toDouble()).toFloat()
                    drawCircle(
                        color = Color(0xFFFF9100).copy(alpha = ember),
                        radius = 16f,
                        center = Offset(fpX + w * 0.07f, wallH * 0.80f)
                    )

                    // Center Woven Rug
                    drawRoundRect(
                        color = accent.copy(alpha = 0.34f),
                        topLeft = Offset(w * 0.27f, h * 0.48f),
                        size = Size(w * 0.46f, h * 0.28f),
                        cornerRadius = CornerRadius(18f, 18f)
                    )
                    drawRoundRect(
                        color = SolarGold.copy(alpha = 0.78f),
                        topLeft = Offset(w * 0.27f, h * 0.48f),
                        size = Size(w * 0.46f, h * 0.28f),
                        cornerRadius = CornerRadius(18f, 18f),
                        style = Stroke(width = 3f)
                    )
                }
            }

            // Corner Potted Plants inside all rooms
            listOf(w * 0.10f to (wallH + 28f), w * 0.90f to (wallH + 28f)).forEach { (px, py) ->
                drawCircle(color = Color(0xFF7D4829), radius = 15f, center = Offset(px, py + 8f))
                drawCircle(color = Color(0xFF2E7D32), radius = 18f, center = Offset(px, py - 4f))
                drawCircle(color = Color(0xFF66BB6A), radius = 11f, center = Offset(px - 3f, py - 8f))
            }

            // Tap-to-walk target indicator
            if (hypot(targetX - indoorX, targetY - indoorY) > 0.02f) {
                val tx = targetX * w
                val ty = targetY * h
                drawOval(
                    color = roomAccent.copy(alpha = 0.85f),
                    topLeft = Offset(tx - 18f, ty - 11f),
                    size = Size(36f, 22f),
                    style = Stroke(width = 2.5f)
                )
            }

            // Red EvoCreo Exit Doormat at bottom entrance
            val matW = w * 0.20f
            val matH = h * 0.085f
            val matLeft = w * 0.50f - matW * 0.5f
            val matTop = h * 0.875f
            drawRoundRect(
                color = Color(0xFFC62828),
                topLeft = Offset(matLeft, matTop),
                size = Size(matW, matH),
                cornerRadius = CornerRadius(8f, 8f)
            )
            drawRoundRect(
                color = SolarGold.copy(alpha = 0.88f),
                topLeft = Offset(matLeft, matTop),
                size = Size(matW, matH),
                cornerRadius = CornerRadius(8f, 8f),
                style = Stroke(width = 2.4f)
            )
        }

        // 2. Indoor NPC Sprite (standing behind counter or in house center)
        val npcPosX = widthPx * interactX
        val npcPosY = heightPx * when (interior) {
            ActiveBuildingInterior.Shop, ActiveBuildingInterior.HealCenter -> 0.28f
            is ActiveBuildingInterior.House -> 0.34f
        }
        val boxPx = with(density) { 80.dp.toPx() }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .size(80.dp)
                .offset {
                    IntOffset(
                        (npcPosX - boxPx * 0.5f).roundToInt(),
                        (npcPosY - boxPx * 0.72f).roundToInt()
                    )
                }
                .clickable {
                    when (interior) {
                        ActiveBuildingInterior.Shop -> onOpenShopCounter()
                        ActiveBuildingInterior.HealCenter -> onOpenHealCounter()
                        is ActiveBuildingInterior.House -> onOpenHouseQuest(interior.spec)
                    }
                }
                .testTag("interior_npc_sprite")
        ) {
            Character2DSprite(
                appearance = npcAppearance,
                facing = HeroFacing.DOWN,
                isWalking = false,
                auraColor = roomAccent,
                size = 56.dp
            )
            Text(
                text = npcName,
                fontSize = 10.sp,
                color = roomAccent,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .background(ObsidianAbyss.copy(alpha = 0.88f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 5.dp)
            )
        }

        // 3. Walkable Player Hero Sprite INSIDE the building!
        val heroPosX = widthPx * indoorX
        val heroPosY = heightPx * indoorY
        val equippedMount = rpgState.equippedMount
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .size(84.dp)
                .offset {
                    IntOffset(
                        (heroPosX - boxPx * 0.5f).roundToInt(),
                        (heroPosY - boxPx * 0.76f).roundToInt()
                    )
                }
                .testTag("interior_player_hero")
        ) {
            Character2DSprite(
                appearance = cosmetics.character,
                facing = heroFacing,
                isWalking = isWalking,
                auraColor = elementColor(avatarElement),
                size = 58.dp
            )
            if (equippedMount != null) {
                MountVisualBadge(
                    mount = equippedMount,
                    size = 24.dp
                )
            }
            Text(
                text = playerName,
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

        // 4. Red Doormat "SORTIE" Label
        Text(
            text = "SORTIE ▼",
            fontSize = 10.sp,
            color = FrostWhite,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
                .background(Color(0xFF8E1818).copy(alpha = 0.90f), RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 2.dp)
        )

        // 5. Top-Start Room Banner
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = ObsidianCard.copy(alpha = 0.92f),
            border = BorderStroke(1.4.dp, roomAccent),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = when (interior) {
                        ActiveBuildingInterior.Shop -> Icons.Rounded.Storefront
                        ActiveBuildingInterior.HealCenter -> Icons.Rounded.LocalHospital
                        is ActiveBuildingInterior.House -> Icons.Rounded.Home
                    },
                    contentDescription = roomTitle,
                    tint = roomAccent,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = roomTitle,
                        fontSize = 12.sp,
                        color = roomAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Marchez vers $npcName ou sortez par le tapis rouge",
                        fontSize = 10.sp,
                        color = MistSlate
                    )
                }
            }
        }

        // 6. Top-End "Sortir" Button (minimum 48dp touch height)
        Button(
            onClick = onExitBuilding,
            colors = ButtonDefaults.buttonColors(containerColor = CrimsonPyro, contentColor = FrostWhite),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .height(48.dp)
                .testTag("interior_exit_button")
        ) {
            Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = "Sortir", modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Sortir", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
        }

        // 7. Interactive Counter / Talk Prompt (Bottom-End, always visible, highlighted when hero walks up!)
        Button(
            onClick = {
                when (interior) {
                    ActiveBuildingInterior.Shop -> onOpenShopCounter()
                    ActiveBuildingInterior.HealCenter -> onOpenHealCounter()
                    is ActiveBuildingInterior.House -> onOpenHouseQuest(interior.spec)
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (nearCounter) roomAccent else ObsidianCard.copy(alpha = 0.94f),
                contentColor = if (nearCounter) ObsidianAbyss else roomAccent
            ),
            border = if (nearCounter) null else BorderStroke(1.5.dp, roomAccent),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
                .height(48.dp)
                .testTag("interior_interact_button")
        ) {
            Icon(
                imageVector = when (interior) {
                    ActiveBuildingInterior.Shop -> Icons.Rounded.Storefront
                    ActiveBuildingInterior.HealCenter -> Icons.Rounded.Healing
                    is ActiveBuildingInterior.House -> Icons.Rounded.ChatBubbleOutline
                },
                contentDescription = interactLabel,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(interactLabel, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
        }

        // 8. Analog Stick Overlay (Bottom-Start) so player can walk inside buildings seamlessly
        analogStickOverlay(
            Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
        )
    }
}
