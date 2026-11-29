package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.PlayerCosmetics
import com.example.i18n.LocalAppStrings
import com.example.model.AdventureCitySpec
import com.example.model.ArenaTheme
import com.example.model.AvatarFrameStyle
import com.example.model.AvatarPreset
import com.example.model.CityId
import com.example.ui.theme.ArcaneCyan
import com.example.ui.theme.ArcaneViolet
import com.example.ui.theme.CrimsonPyro
import com.example.ui.theme.EarthColor
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.MistSlate
import com.example.ui.theme.ObsidianAbyss
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.RarityModi
import com.example.ui.theme.SolarGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun avatarDrawableRes(avatarId: String): Int = when (avatarId) {
    "pyro" -> R.drawable.img_avatar_pyro
    "cryo" -> R.drawable.img_avatar_cryo
    "terra" -> R.drawable.img_avatar_terra
    "shadow" -> R.drawable.img_avatar_shadow
    "valkyrie" -> R.drawable.img_avatar_valkyrie
    "cursed" -> R.drawable.img_avatar_cursed
    else -> R.drawable.img_avatar_pyro
}

fun arenaDrawableRes(theme: ArenaTheme): Int = when (theme) {
    ArenaTheme.COLISEUM -> R.drawable.img_arena_hero
    ArenaTheme.VOLCANO -> R.drawable.img_arena_volcano
    ArenaTheme.GLACIER -> R.drawable.img_arena_glacier
    ArenaTheme.FOREST -> R.drawable.img_arena_forest
    ArenaTheme.ABYSS -> R.drawable.img_arena_abyss
}

fun arenaAccentColor(theme: ArenaTheme): Color = when (theme) {
    ArenaTheme.COLISEUM -> SolarGold
    ArenaTheme.VOLCANO -> CrimsonPyro
    ArenaTheme.GLACIER -> ArcaneCyan
    ArenaTheme.FOREST -> EarthColor
    ArenaTheme.ABYSS -> RarityModi
}

fun frameAccentColors(style: AvatarFrameStyle): Pair<Color, Color> = when (style) {
    AvatarFrameStyle.SOLAR_CROWN -> SolarGold to Color(0xFFFFE082)
    AvatarFrameStyle.FROST_HALO -> ArcaneCyan to Color(0xFFB2EBF2)
    AvatarFrameStyle.INFERNO_RING -> CrimsonPyro to SolarGold
    AvatarFrameStyle.VOID_SIGIL -> ArcaneViolet to ArcaneCyan
    AvatarFrameStyle.CURSED_THORN -> RarityModi to ArcaneViolet
}

@Composable
fun PlayerAvatarPortrait(
    avatarId: String,
    frameStyle: AvatarFrameStyle,
    size: Dp = 56.dp,
    isActiveTurn: Boolean = false,
    isDamaged: Boolean = false,
    modifier: Modifier = Modifier
) {
    val (primary, secondary) = frameAccentColors(frameStyle)
    val transition = rememberInfiniteTransition(label = "avatarAura")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val radius = this.size.minDimension / 2f
            val ringRadius = radius * 0.88f

            // Ambient radial glow behind portrait
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isDamaged) CrimsonPyro else primary).copy(alpha = if (isActiveTurn) 0.52f else 0.28f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )

            // Custom vector frame ornamentation per AvatarFrameStyle
            when (frameStyle) {
                AvatarFrameStyle.SOLAR_CROWN -> {
                    drawCircle(
                        color = primary,
                        radius = ringRadius,
                        center = center,
                        style = Stroke(width = radius * 0.1f)
                    )
                    val spikes = 12
                    for (i in 0 until spikes) {
                        val a = phase * 0.25f + i * (2f * PI.toFloat() / spikes)
                        val p1 = Offset(center.x + cos(a) * ringRadius * 0.94f, center.y + sin(a) * ringRadius * 0.94f)
                        val p2 = Offset(center.x + cos(a) * radius * 0.99f, center.y + sin(a) * radius * 0.99f)
                        drawLine(secondary, p1, p2, strokeWidth = radius * 0.07f)
                    }
                }
                AvatarFrameStyle.FROST_HALO -> {
                    drawCircle(
                        color = primary,
                        radius = ringRadius,
                        center = center,
                        style = Stroke(width = radius * 0.08f)
                    )
                    val crystals = 6
                    for (i in 0 until crystals) {
                        val a = -phase * 0.2f + i * (2f * PI.toFloat() / crystals)
                        val tip = Offset(center.x + cos(a) * radius * 0.98f, center.y + sin(a) * radius * 0.98f)
                        drawCircle(secondary, radius = radius * 0.08f, center = tip)
                    }
                }
                AvatarFrameStyle.INFERNO_RING -> {
                    drawCircle(
                        brush = Brush.sweepGradient(listOf(primary, secondary, primary), center),
                        radius = ringRadius,
                        center = center,
                        style = Stroke(width = radius * 0.12f)
                    )
                    for (i in 0 until 8) {
                        val a = phase * 0.6f + i * (2f * PI.toFloat() / 8f)
                        val ember = Offset(center.x + cos(a) * radius * 0.95f, center.y + sin(a) * radius * 0.95f)
                        drawCircle(secondary, radius = radius * 0.06f, center = ember)
                    }
                }
                AvatarFrameStyle.VOID_SIGIL -> {
                    val path = Path()
                    val sides = 6
                    for (i in 0 until sides) {
                        val a = phase * 0.25f + i * (2f * PI.toFloat() / sides)
                        val pt = Offset(center.x + cos(a) * radius * 0.95f, center.y + sin(a) * radius * 0.95f)
                        if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                    }
                    path.close()
                    drawPath(path, color = primary, style = Stroke(width = radius * 0.09f))
                    drawCircle(secondary, radius = ringRadius * 0.94f, center = center, style = Stroke(width = radius * 0.05f))
                }
                AvatarFrameStyle.CURSED_THORN -> {
                    drawCircle(
                        color = primary,
                        radius = ringRadius,
                        center = center,
                        style = Stroke(width = radius * 0.1f)
                    )
                    val thorns = 10
                    for (i in 0 until thorns) {
                        val a = phase * 0.3f + i * (2f * PI.toFloat() / thorns)
                        val base1 = Offset(center.x + cos(a - 0.14f) * ringRadius * 0.95f, center.y + sin(a - 0.14f) * ringRadius * 0.95f)
                        val base2 = Offset(center.x + cos(a + 0.14f) * ringRadius * 0.95f, center.y + sin(a + 0.14f) * ringRadius * 0.95f)
                        val tip = Offset(center.x + cos(a) * radius * 1.0f, center.y + sin(a) * radius * 1.0f)
                        val thorn = Path().apply {
                            moveTo(base1.x, base1.y)
                            lineTo(tip.x, tip.y)
                            lineTo(base2.x, base2.y)
                            close()
                        }
                        drawPath(thorn, color = if (i % 2 == 0) primary else secondary)
                    }
                }
            }
        }

        Image(
            painter = painterResource(id = avatarDrawableRes(avatarId)),
            contentDescription = avatarId,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size * 0.78f)
                .clip(CircleShape)
                .border(
                    width = 1.5.dp,
                    color = if (isDamaged) CrimsonPyro else secondary.copy(alpha = 0.9f),
                    shape = CircleShape
                )
        )
    }
}

@Composable
fun RealisticArenaBackdrop(
    theme: ArenaTheme,
    citySpec: AdventureCitySpec? = null,
    modifier: Modifier = Modifier
) {
    val baseAccent = citySpec?.let { Color(it.accentHex) } ?: arenaAccentColor(theme)
    val cityDark = citySpec?.let { Color(it.groundDarkHex) } ?: ObsidianAbyss
    val cityMid = citySpec?.let { Color(it.groundMidHex) } ?: ObsidianElevated
    val cityRoad = citySpec?.let { Color(it.roadHex) } ?: Color(0xFF1A2030)
    val cityRoof = citySpec?.let { Color(it.roofHex) } ?: Color(0xFF2B354D)

    val transition = rememberInfiniteTransition(label = "arenaParticles")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift"
    )

    Box(modifier = modifier.background(cityDark)) {
        Image(
            painter = painterResource(id = arenaDrawableRes(theme)),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = if (citySpec != null) 0.28f else 0.42f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            cityDark.copy(alpha = 0.88f),
                            cityMid.copy(alpha = 0.46f),
                            cityDark.copy(alpha = 0.62f),
                            cityDark.copy(alpha = 0.92f)
                        )
                    )
                )
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val horizonY = h * 0.22f
            val vp = Offset(cx, horizonY - h * 0.14f)
            val accent = baseAccent

            // 1. 3D Arena Horizon Glow & City Celestial Sun/Moon
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.34f), cityMid.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(cx, horizonY),
                    radius = w * 0.60f
                ),
                radius = w * 0.60f,
                center = Offset(cx, horizonY)
            )
            if (citySpec != null) {
                val orbPulse = 0.88f + 0.12f * sin((drift * 2f * PI).toDouble()).toFloat()
                drawCircle(
                    color = accent.copy(alpha = 0.28f),
                    radius = w * 0.09f * orbPulse,
                    center = Offset(cx, horizonY * 0.62f)
                )
            }

            // 2. 3D Perspective Arena Floor Slab (trapezoid converging toward horizon)
            val topHalfW = w * 0.29f
            val botHalfW = w * 0.52f
            val floorTopY = horizonY + h * 0.04f
            val floorBotY = h * 0.95f
            val arenaFloorPath = Path().apply {
                moveTo(cx - topHalfW, floorTopY)
                lineTo(cx + topHalfW, floorTopY)
                lineTo(cx + botHalfW, floorBotY)
                lineTo(cx - botHalfW, floorBotY)
                close()
            }
            drawPath(
                path = arenaFloorPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        cityDark.copy(alpha = 0.72f),
                        cityRoad.copy(alpha = 0.48f),
                        accent.copy(alpha = 0.14f),
                        cityDark.copy(alpha = 0.78f)
                    ),
                    startY = floorTopY,
                    endY = floorBotY
                )
            )
            drawPath(
                path = arenaFloorPath,
                color = accent.copy(alpha = 0.42f),
                style = Stroke(width = 2.4f)
            )

            // Perspective radial floor lines converging to vanishing point
            for (col in -3..3) {
                val frac = col / 3f
                val topX = cx + topHalfW * frac
                val botX = cx + botHalfW * frac
                drawLine(
                    color = accent.copy(alpha = if (col == 0) 0.30f else 0.16f),
                    start = Offset(topX, floorTopY),
                    end = Offset(botX, floorBotY),
                    strokeWidth = if (col == 0) 2.5f else 1.4f
                )
            }
            // Perspective foreshortened horizontal rows (quadratically spaced for true 3D depth)
            for (row in 1..6) {
                val t = (row / 6f)
                val depthT = t * t * 0.65f + t * 0.35f
                val ry = floorTopY + (floorBotY - floorTopY) * depthT
                val halfRowW = topHalfW + (botHalfW - topHalfW) * depthT
                drawLine(
                    color = accent.copy(alpha = if (row == 3) 0.38f else 0.15f),
                    start = Offset(cx - halfRowW, ry),
                    end = Offset(cx + halfRowW, ry),
                    strokeWidth = if (row == 3) 2.5f else 1.3f
                )
            }

            // 3. 3D Stadium Pillars on Left & Right Perimeter (styled per city biome!)
            val cid = citySpec?.cityId
            listOf(0.18f, 0.45f, 0.76f).forEach { depthT ->
                val yBase = floorTopY + (floorBotY - floorTopY) * depthT
                val halfSpan = topHalfW + (botHalfW - topHalfW) * depthT
                val pWidth = w * (0.022f + depthT * 0.018f)
                val pHeight = h * (0.08f + depthT * 0.07f)

                listOf(-1f, 1f).forEach { side ->
                    val px = cx + side * (halfSpan * 0.94f)
                    val topY = yBase - pHeight
                    // Front pillar face tinted with city palette
                    drawRect(
                        color = cityMid.copy(alpha = 0.90f),
                        topLeft = Offset(px - pWidth * 0.5f, topY),
                        size = androidx.compose.ui.geometry.Size(pWidth, pHeight)
                    )
                    // 3D beveled side face facing arena center
                    val innerEdge = if (side < 0) px + pWidth * 0.5f else px - pWidth * 0.5f
                    val innerDepth = if (side < 0) pWidth * 0.35f else -pWidth * 0.35f
                    val sidePath = Path().apply {
                        moveTo(innerEdge, topY)
                        lineTo(innerEdge + innerDepth, topY + 6f)
                        lineTo(innerEdge + innerDepth, yBase + 4f)
                        lineTo(innerEdge, yBase)
                        close()
                    }
                    drawPath(sidePath, color = cityRoof.copy(alpha = 0.88f))

                    val pulse = 0.65f + 0.35f * sin((drift * 2f * PI + depthT * 4f).toDouble()).toFloat()
                    when (cid) {
                        CityId.SYLVALIS, CityId.VERDANCIA -> {
                            // Forest canopy & emerald lantern on pillar
                            drawCircle(
                                color = Color(0xFF1F7A3E).copy(alpha = 0.92f),
                                radius = pWidth * 0.95f,
                                center = Offset(px, topY - pWidth * 0.15f)
                            )
                            drawCircle(
                                color = accent.copy(alpha = 0.85f * pulse),
                                radius = pWidth * 0.45f,
                                center = Offset(px, topY - pWidth * 0.35f)
                            )
                        }
                        CityId.CRYOVALE, CityId.CORALLIA, CityId.ZEPHYRIA -> {
                            // Sharp crystal / ice spire topper
                            val spire = Path().apply {
                                moveTo(px, topY - pWidth * 1.15f)
                                lineTo(px + pWidth * 0.55f, topY)
                                lineTo(px - pWidth * 0.55f, topY)
                                close()
                            }
                            drawPath(spire, color = accent.copy(alpha = 0.88f * pulse))
                            drawPath(spire, color = Color.White.copy(alpha = 0.75f), style = Stroke(width = 1.4f))
                        }
                        CityId.PYROFORGE, CityId.FOUDREMONT, CityId.OBSIDIANA -> {
                            // Blazing magma / lightning brazier flame
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color.White, Color(0xFFFFD166), accent, Color.Transparent),
                                    center = Offset(px, topY - pWidth * 0.25f),
                                    radius = pWidth * 1.55f * pulse
                                ),
                                radius = pWidth * 1.55f * pulse,
                                center = Offset(px, topY - pWidth * 0.25f)
                            )
                        }
                        CityId.AURELIA, CityId.ELYSIA, CityId.SOLARA -> {
                            // Golden solar pyramid / obelisk cap
                            val cap = Path().apply {
                                moveTo(px, topY - pWidth * 0.95f)
                                lineTo(px + pWidth * 0.62f, topY)
                                lineTo(px - pWidth * 0.62f, topY)
                                close()
                            }
                            drawPath(cap, color = accent.copy(alpha = 0.92f))
                            drawCircle(
                                color = Color.White.copy(alpha = 0.78f * pulse),
                                radius = pWidth * 0.26f,
                                center = Offset(px, topY - pWidth * 0.95f)
                            )
                        }
                        else -> {
                            // Glowing crystal beacon on top of each 3D pillar
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color.White.copy(alpha = 0.85f * pulse), accent.copy(alpha = 0.45f * pulse), Color.Transparent),
                                    center = Offset(px, topY - 4f),
                                    radius = pWidth * 1.4f
                                ),
                                radius = pWidth * 1.4f,
                                center = Offset(px, topY - 4f)
                            )
                            drawCircle(
                                color = accent,
                                radius = pWidth * 0.32f,
                                center = Offset(px, topY - 3f)
                            )
                        }
                    }
                }
            }

            // 4. Central 3D Foreshortened Duel Ring
            val clashY = floorTopY + (floorBotY - floorTopY) * 0.48f
            val ringW = w * 0.54f
            val ringH = h * 0.16f
            drawOval(
                color = accent.copy(alpha = 0.26f),
                topLeft = Offset(cx - ringW / 2f, clashY - ringH / 2f),
                size = androidx.compose.ui.geometry.Size(ringW, ringH),
                style = Stroke(width = 3f)
            )
            drawOval(
                color = accent.copy(alpha = 0.14f),
                topLeft = Offset(cx - ringW * 0.66f / 2f, clashY - ringH * 0.66f / 2f),
                size = androidx.compose.ui.geometry.Size(ringW * 0.66f, ringH * 0.66f),
                style = Stroke(width = 1.8f)
            )

            // 5. Floating 3D Atmospheric Particles (embers / snow / fireflies / void sparks)
            val count = 22
            for (i in 0 until count) {
                val seedX = ((i * 73 + 19) % 100) / 100f
                val seedY = ((i * 41 + 11) % 100) / 100f
                val isSnowOrRain = theme == ArenaTheme.GLACIER || cid == CityId.CRYOVALE || cid == CityId.ZEPHYRIA || cid == CityId.THALASSIA
                val yOffset = if (isSnowOrRain) {
                    (seedY + drift) % 1f
                } else {
                    (seedY - drift + 1f) % 1f
                }
                val sway = sin((drift * 2f * PI + i).toDouble()).toFloat() * 14f
                val pos = Offset(w * seedX + sway, h * yOffset)
                val r = 2.2f + (i % 4) * 1.4f
                drawCircle(
                    color = accent.copy(alpha = 0.42f - (i % 3) * 0.08f),
                    radius = r,
                    center = pos
                )
            }
            if (vp.x < -9999f) Unit
        }
    }
}

@Composable
fun AvatarArenaStudioDialog(
    initialCosmetics: PlayerCosmetics,
    onDismiss: () -> Unit,
    onSave: (PlayerCosmetics) -> Unit
) {
    val s = LocalAppStrings.current
    var selectedAvatar by remember { mutableStateOf(initialCosmetics.avatarPreset) }
    var selectedFrame by remember { mutableStateOf(initialCosmetics.frameStyle) }
    var selectedArena by remember { mutableStateOf(initialCosmetics.arenaTheme) }
    var selectedTitle by remember { mutableStateOf(initialCosmetics.titleTag) }

    val availableTitles = remember {
        listOf("Dompteur", "Champion", "Stratège", "Maître Modi", "Valkyrie", "Archimage")
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ObsidianCard,
            border = BorderStroke(1.5.dp, arenaAccentColor(selectedArena)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                Text(
                    text = s.avatarStudioTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = SolarGold
                )

                Spacer(Modifier.height(12.dp))
                // Live Hero + Arena Preview Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
                ) {
                    RealisticArenaBackdrop(
                        theme = selectedArena,
                        modifier = Modifier.fillMaxSize()
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlayerAvatarPortrait(
                            avatarId = selectedAvatar.id,
                            frameStyle = selectedFrame,
                            size = 86.dp,
                            isActiveTurn = true
                        )
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ObsidianAbyss.copy(alpha = 0.8f)
                            ) {
                                Text(
                                    text = selectedTitle.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ArcaneCyan,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = s.avatarPresetName(selectedAvatar),
                                style = MaterialTheme.typography.titleMedium,
                                color = FrostWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${s.frameName(selectedFrame)} · ${s.arenaName(selectedArena)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SolarGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = s.avatarPortraitLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = FrostWhite
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(AvatarPreset.entries) { preset ->
                        val isSel = preset == selectedAvatar
                        Surface(
                            onClick = { selectedAvatar = preset },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSel) ObsidianElevated else ObsidianAbyss.copy(alpha = 0.7f),
                            border = BorderStroke(1.5.dp, if (isSel) SolarGold else ObsidianBorder),
                            modifier = Modifier.testTag("avatar_preset_${preset.id}")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(8.dp).width(78.dp)
                            ) {
                                PlayerAvatarPortrait(
                                    avatarId = preset.id,
                                    frameStyle = selectedFrame,
                                    size = 54.dp
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = s.avatarPresetName(preset),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSel) SolarGold else MistSlate,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = s.avatarFrameLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = FrostWhite
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AvatarFrameStyle.entries) { frame ->
                        val isSel = frame == selectedFrame
                        val (c1, _) = frameAccentColors(frame)
                        Surface(
                            onClick = { selectedFrame = frame },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSel) c1.copy(alpha = 0.25f) else ObsidianElevated,
                            border = BorderStroke(1.5.dp, if (isSel) c1 else ObsidianBorder)
                        ) {
                            Text(
                                text = s.frameName(frame),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSel) FrostWhite else MistSlate,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = s.avatarTitleLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = FrostWhite
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(availableTitles) { tag ->
                        val isSel = tag == selectedTitle
                        Surface(
                            onClick = { selectedTitle = tag },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSel) ArcaneCyan else ObsidianElevated
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSel) ObsidianAbyss else FrostWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = s.arenaSelectLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = FrostWhite
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(ArenaTheme.entries) { arena ->
                        val isSel = arena == selectedArena
                        val accent = arenaAccentColor(arena)
                        Surface(
                            onClick = { selectedArena = arena },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(if (isSel) 2.dp else 1.dp, if (isSel) accent else ObsidianBorder),
                            modifier = Modifier
                                .width(134.dp)
                                .height(84.dp)
                                .testTag("arena_theme_${arena.id}")
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                Image(
                                    painter = painterResource(id = arenaDrawableRes(arena)),
                                    contentDescription = s.arenaName(arena),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color.Transparent, ObsidianAbyss.copy(alpha = 0.92f))
                                            )
                                        )
                                )
                                if (isSel) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(16.dp)
                                    )
                                }
                                Text(
                                    text = s.arenaName(arena),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSel) accent else FrostWhite,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(8.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(s.cancel, color = MistSlate)
                    }
                    Button(
                        onClick = {
                            onSave(
                                PlayerCosmetics(
                                    avatarPreset = selectedAvatar,
                                    frameStyle = selectedFrame,
                                    arenaTheme = selectedArena,
                                    titleTag = selectedTitle
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SolarGold,
                            contentColor = ObsidianAbyss
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("save_avatar_studio_button")
                    ) {
                        Text(s.save)
                    }
                }
            }
        }
    }
}
