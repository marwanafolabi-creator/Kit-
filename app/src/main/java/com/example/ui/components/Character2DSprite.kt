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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.PlayerCosmetics
import com.example.i18n.LocalAppStrings
import com.example.model.ArenaTheme
import com.example.model.AvatarFrameStyle
import com.example.model.AvatarPreset
import com.example.model.CharacterAppearance
import com.example.model.ElementType
import com.example.model.HeroFacing
import com.example.model.HeroHairColor
import com.example.model.HeroHairStyle
import com.example.model.HeroOutfitStyle
import com.example.model.HeroWeapon
import com.example.model.SkinTone
import com.example.ui.theme.ArcaneCyan
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.MistSlate
import com.example.ui.theme.ObsidianAbyss
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.SolarGold
import kotlin.math.PI
import kotlin.math.sin

fun defaultAppearanceForAvatar(avatarId: String): CharacterAppearance = when (avatarId) {
    "pyro" -> CharacterAppearance(
        skinTone = SkinTone.AMBER,
        hairStyle = HeroHairStyle.SPIKY,
        hairColor = HeroHairColor.CRIMSON,
        outfitStyle = HeroOutfitStyle.PYRO_CLOAK,
        weapon = HeroWeapon.SOLAR_BLADE,
        hasCape = true
    )
    "cryo" -> CharacterAppearance(
        skinTone = SkinTone.FROST,
        hairStyle = HeroHairStyle.VALKYRIE,
        hairColor = HeroHairColor.CYAN,
        outfitStyle = HeroOutfitStyle.FROST_ROBE,
        weapon = HeroWeapon.FROST_LANCE,
        hasCape = true
    )
    "terra" -> CharacterAppearance(
        skinTone = SkinTone.GOLDEN,
        hairStyle = HeroHairStyle.WARRIOR,
        hairColor = HeroHairColor.EMERALD,
        outfitStyle = HeroOutfitStyle.TERRA_PLATE,
        weapon = HeroWeapon.TERRA_HAMMER,
        hasCape = false
    )
    "shadow" -> CharacterAppearance(
        skinTone = SkinTone.UMBRA,
        hairStyle = HeroHairStyle.HOOD,
        hairColor = HeroHairColor.OBSIDIAN,
        outfitStyle = HeroOutfitStyle.SHADOW_GARB,
        weapon = HeroWeapon.VOID_SCYTHE,
        hasCape = true
    )
    "valkyrie" -> CharacterAppearance(
        skinTone = SkinTone.FAIR,
        hairStyle = HeroHairStyle.CROWN,
        hairColor = HeroHairColor.GOLD,
        outfitStyle = HeroOutfitStyle.SOLAR_ARMOR,
        weapon = HeroWeapon.SOLAR_BLADE,
        hasCape = true
    )
    else -> CharacterAppearance(
        skinTone = SkinTone.DEEP,
        hairStyle = HeroHairStyle.SAGE,
        hairColor = HeroHairColor.SILVER,
        outfitStyle = HeroOutfitStyle.APEX_ROYAL,
        weapon = HeroWeapon.ARCANE_STAFF,
        hasCape = true
    )
}

@Composable
fun Character2DSprite(
    appearance: CharacterAppearance,
    facing: HeroFacing = HeroFacing.DOWN,
    isWalking: Boolean = false,
    auraColor: Color = SolarGold,
    size: Dp = 54.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "hero2dAnim")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isWalking) 440 else 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "stride"
    )

    val stride = if (isWalking) sin(phase) else 0f
    val bob = if (isWalking) kotlin.math.abs(sin(phase)) * 0.06f else sin(phase) * 0.02f

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.50f
        val yLift = -h * bob

        val skin = Color(appearance.skinTone.baseHex)
        val skinShade = Color(appearance.skinTone.shadeHex)
        val outfitPrimary = Color(appearance.outfitStyle.primaryHex)
        val outfitTrim = Color(appearance.outfitStyle.trimHex)
        val capeColor = Color(appearance.outfitStyle.capeHex)
        val hairColor = Color(appearance.hairColor.colorHex)
        val weaponPrimary = Color(appearance.weapon.primaryHex)
        val weaponGlow = Color(appearance.weapon.glowHex)

        // 1. 2D Ground Shadow & Subtle Aura Ring
        drawOval(
            color = Color.Black.copy(alpha = 0.48f),
            topLeft = Offset(cx - w * 0.25f, h * 0.84f),
            size = Size(w * 0.50f, h * 0.13f)
        )
        drawOval(
            color = auraColor.copy(alpha = 0.28f),
            topLeft = Offset(cx - w * 0.29f, h * 0.82f),
            size = Size(w * 0.58f, h * 0.16f),
            style = Stroke(width = w * 0.025f)
        )

        // 2. Flowing Cape (drawn behind torso unless facing UP)
        if (appearance.hasCape && facing != HeroFacing.UP) {
            val swayX = stride * w * 0.06f
            val capePath = Path().apply {
                moveTo(cx - w * 0.16f, h * 0.44f + yLift)
                lineTo(cx + w * 0.16f, h * 0.44f + yLift)
                lineTo(cx + w * 0.24f + swayX, h * 0.78f + yLift * 0.4f)
                lineTo(cx - w * 0.22f + swayX, h * 0.78f + yLift * 0.4f)
                close()
            }
            drawPath(capePath, color = capeColor)
            drawPath(capePath, color = outfitTrim.copy(alpha = 0.55f), style = Stroke(width = w * 0.018f))
        }

        // 3. Animated Legs & Boots
        val legSwing = stride * h * 0.07f
        val leftLegY = h * 0.68f + legSwing + yLift * 0.5f
        val rightLegY = h * 0.68f - legSwing + yLift * 0.5f
        val legW = w * 0.11f
        val legH = h * 0.19f
        drawRoundRect(
            color = Color(0xFF212433),
            topLeft = Offset(cx - w * 0.14f, leftLegY),
            size = Size(legW, legH),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = Color(0xFF212433),
            topLeft = Offset(cx + w * 0.03f, rightLegY),
            size = Size(legW, legH),
            cornerRadius = CornerRadius(4f, 4f)
        )
        // Boots trim
        drawRoundRect(
            color = outfitTrim,
            topLeft = Offset(cx - w * 0.15f, leftLegY + legH * 0.64f),
            size = Size(legW * 1.15f, legH * 0.36f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = outfitTrim,
            topLeft = Offset(cx + w * 0.02f, rightLegY + legH * 0.64f),
            size = Size(legW * 1.15f, legH * 0.36f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // 4. Torso Armor / Tunic & Belt
        val torsoW = w * 0.36f
        val torsoH = h * 0.28f
        val torsoTop = h * 0.42f + yLift
        drawRoundRect(
            color = outfitPrimary,
            topLeft = Offset(cx - torsoW / 2f, torsoTop),
            size = Size(torsoW, torsoH),
            cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
        )
        drawRoundRect(
            color = outfitTrim,
            topLeft = Offset(cx - torsoW / 2f, torsoTop),
            size = Size(torsoW, torsoH),
            cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
            style = Stroke(width = w * 0.022f)
        )
        // Chest Belt & Emblem
        drawRect(
            color = Color(0xFF1A1423),
            topLeft = Offset(cx - torsoW * 0.48f, torsoTop + torsoH * 0.66f),
            size = Size(torsoW * 0.96f, torsoH * 0.16f)
        )
        drawCircle(
            color = outfitTrim,
            radius = w * 0.045f,
            center = Offset(cx, torsoTop + torsoH * 0.42f)
        )

        // 5. Left Arm + Right Arm + Equipped 2D Weapon
        val armSwing = stride * h * 0.05f
        val leftArmOffset = Offset(cx - torsoW * 0.62f, torsoTop + torsoH * 0.16f - armSwing)
        val rightArmX = if (facing == HeroFacing.LEFT) cx - torsoW * 0.56f else cx + torsoW * 0.44f
        val rightArmY = torsoTop + torsoH * 0.16f + armSwing

        drawRoundRect(
            color = outfitPrimary,
            topLeft = leftArmOffset,
            size = Size(w * 0.10f, h * 0.20f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawCircle(
            color = skin,
            radius = w * 0.05f,
            center = Offset(leftArmOffset.x + w * 0.05f, leftArmOffset.y + h * 0.20f)
        )

        // Weapon anchored to Right Hand
        val handCenter = Offset(rightArmX + w * 0.05f, rightArmY + h * 0.19f)
        val weaponDir = if (facing == HeroFacing.LEFT) -1f else 1f
        when (appearance.weapon) {
            HeroWeapon.SOLAR_BLADE -> {
                drawLine(
                    color = weaponPrimary,
                    start = handCenter,
                    end = Offset(handCenter.x + weaponDir * w * 0.20f, handCenter.y - h * 0.22f),
                    strokeWidth = w * 0.055f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = weaponGlow,
                    start = Offset(handCenter.x - weaponDir * w * 0.04f, handCenter.y - h * 0.04f),
                    end = Offset(handCenter.x + weaponDir * w * 0.08f, handCenter.y + h * 0.02f),
                    strokeWidth = w * 0.045f,
                    cap = StrokeCap.Round
                )
            }
            HeroWeapon.ARCANE_STAFF -> {
                val tip = Offset(handCenter.x + weaponDir * w * 0.10f, handCenter.y - h * 0.30f)
                drawLine(
                    color = weaponPrimary,
                    start = Offset(handCenter.x - weaponDir * w * 0.03f, handCenter.y + h * 0.12f),
                    end = tip,
                    strokeWidth = w * 0.045f,
                    cap = StrokeCap.Round
                )
                drawCircle(color = weaponGlow, radius = w * 0.065f, center = tip)
                drawCircle(color = Color.White, radius = w * 0.028f, center = tip)
            }
            HeroWeapon.FROST_LANCE -> {
                val tip = Offset(handCenter.x + weaponDir * w * 0.14f, handCenter.y - h * 0.32f)
                drawLine(
                    color = weaponPrimary,
                    start = Offset(handCenter.x - weaponDir * w * 0.04f, handCenter.y + h * 0.14f),
                    end = tip,
                    strokeWidth = w * 0.042f,
                    cap = StrokeCap.Round
                )
                drawCircle(color = weaponGlow, radius = w * 0.048f, center = tip)
            }
            HeroWeapon.TERRA_HAMMER -> {
                val headCenter = Offset(handCenter.x + weaponDir * w * 0.14f, handCenter.y - h * 0.22f)
                drawLine(
                    color = Color(0xFF6B4423),
                    start = handCenter,
                    end = headCenter,
                    strokeWidth = w * 0.045f,
                    cap = StrokeCap.Round
                )
                drawRoundRect(
                    color = weaponPrimary,
                    topLeft = Offset(headCenter.x - w * 0.09f, headCenter.y - h * 0.06f),
                    size = Size(w * 0.18f, h * 0.11f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawCircle(color = weaponGlow, radius = w * 0.03f, center = headCenter)
            }
            HeroWeapon.VOID_SCYTHE -> {
                val top = Offset(handCenter.x + weaponDir * w * 0.10f, handCenter.y - h * 0.30f)
                drawLine(
                    color = weaponPrimary,
                    start = Offset(handCenter.x - weaponDir * w * 0.04f, handCenter.y + h * 0.14f),
                    end = top,
                    strokeWidth = w * 0.045f,
                    cap = StrokeCap.Round
                )
                val bladePath = Path().apply {
                    moveTo(top.x, top.y)
                    quadraticTo(
                        top.x + weaponDir * w * 0.22f,
                        top.y - h * 0.02f,
                        top.x + weaponDir * w * 0.16f,
                        top.y + h * 0.14f
                    )
                }
                drawPath(bladePath, color = weaponGlow, style = Stroke(width = w * 0.05f, cap = StrokeCap.Round))
            }
        }

        drawRoundRect(
            color = outfitPrimary,
            topLeft = Offset(rightArmX, rightArmY),
            size = Size(w * 0.10f, h * 0.19f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawCircle(color = skin, radius = w * 0.05f, center = handCenter)

        // 6. Cape Drawn Over Back When Facing UP
        if (appearance.hasCape && facing == HeroFacing.UP) {
            val swayX = stride * w * 0.06f
            val capePath = Path().apply {
                moveTo(cx - w * 0.18f, h * 0.42f + yLift)
                lineTo(cx + w * 0.18f, h * 0.42f + yLift)
                lineTo(cx + w * 0.25f + swayX, h * 0.78f)
                lineTo(cx - w * 0.23f + swayX, h * 0.78f)
                close()
            }
            drawPath(capePath, color = capeColor)
            drawPath(capePath, color = outfitTrim.copy(alpha = 0.6f), style = Stroke(width = w * 0.02f))
        }

        // 7. Head & Face & Eyes
        val headR = w * 0.20f
        val headCenter = Offset(cx, h * 0.26f + yLift)
        drawCircle(color = skinShade, radius = headR * 1.04f, center = headCenter)
        drawCircle(color = skin, radius = headR, center = Offset(headCenter.x, headCenter.y - h * 0.01f))

        if (facing != HeroFacing.UP) {
            val eyeShiftX = when (facing) {
                HeroFacing.LEFT -> -headR * 0.24f
                HeroFacing.RIGHT -> headR * 0.24f
                else -> 0f
            }
            val eyeY = headCenter.y + headR * 0.08f
            drawCircle(color = Color(0xFF151722), radius = headR * 0.15f, center = Offset(cx - headR * 0.36f + eyeShiftX, eyeY))
            drawCircle(color = Color(0xFF151722), radius = headR * 0.15f, center = Offset(cx + headR * 0.36f + eyeShiftX, eyeY))
            drawCircle(color = Color.White, radius = headR * 0.055f, center = Offset(cx - headR * 0.38f + eyeShiftX, eyeY - headR * 0.05f))
            drawCircle(color = Color.White, radius = headR * 0.055f, center = Offset(cx + headR * 0.34f + eyeShiftX, eyeY - headR * 0.05f))
        }

        // 8. Hair Style / Helmet / Hood
        when (appearance.hairStyle) {
            HeroHairStyle.WARRIOR -> {
                drawArc(
                    color = hairColor,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(headCenter.x - headR * 1.05f, headCenter.y - headR * 1.08f),
                    size = Size(headR * 2.1f, headR * 1.5f)
                )
            }
            HeroHairStyle.SPIKY -> {
                val spikes = Path().apply {
                    moveTo(headCenter.x - headR * 1.05f, headCenter.y - headR * 0.2f)
                    lineTo(headCenter.x - headR * 0.9f, headCenter.y - headR * 1.25f)
                    lineTo(headCenter.x - headR * 0.3f, headCenter.y - headR * 0.95f)
                    lineTo(headCenter.x, headCenter.y - headR * 1.45f)
                    lineTo(headCenter.x + headR * 0.35f, headCenter.y - headR * 0.95f)
                    lineTo(headCenter.x + headR * 0.95f, headCenter.y - headR * 1.22f)
                    lineTo(headCenter.x + headR * 1.05f, headCenter.y - headR * 0.2f)
                    close()
                }
                drawPath(spikes, color = hairColor)
            }
            HeroHairStyle.VALKYRIE -> {
                drawArc(
                    color = hairColor,
                    startAngle = 175f,
                    sweepAngle = 190f,
                    useCenter = true,
                    topLeft = Offset(headCenter.x - headR * 1.12f, headCenter.y - headR * 1.12f),
                    size = Size(headR * 2.24f, headR * 1.8f)
                )
                // Winged circlet accents
                drawCircle(color = SolarGold, radius = headR * 0.22f, center = Offset(headCenter.x - headR * 1.0f, headCenter.y - headR * 0.3f))
                drawCircle(color = SolarGold, radius = headR * 0.22f, center = Offset(headCenter.x + headR * 1.0f, headCenter.y - headR * 0.3f))
            }
            HeroHairStyle.HOOD -> {
                drawCircle(
                    color = outfitPrimary,
                    radius = headR * 1.20f,
                    center = headCenter,
                    style = Stroke(width = headR * 0.42f)
                )
                drawArc(
                    color = capeColor,
                    startAngle = 185f,
                    sweepAngle = 170f,
                    useCenter = true,
                    topLeft = Offset(headCenter.x - headR * 1.22f, headCenter.y - headR * 1.24f),
                    size = Size(headR * 2.44f, headR * 1.7f)
                )
            }
            HeroHairStyle.CROWN -> {
                drawArc(
                    color = hairColor,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(headCenter.x - headR * 1.05f, headCenter.y - headR * 1.05f),
                    size = Size(headR * 2.1f, headR * 1.4f)
                )
                val crown = Path().apply {
                    moveTo(headCenter.x - headR * 0.72f, headCenter.y - headR * 0.75f)
                    lineTo(headCenter.x - headR * 0.52f, headCenter.y - headR * 1.38f)
                    lineTo(headCenter.x - headR * 0.18f, headCenter.y - headR * 0.96f)
                    lineTo(headCenter.x, headCenter.y - headR * 1.48f)
                    lineTo(headCenter.x + headR * 0.18f, headCenter.y - headR * 0.96f)
                    lineTo(headCenter.x + headR * 0.52f, headCenter.y - headR * 1.38f)
                    lineTo(headCenter.x + headR * 0.72f, headCenter.y - headR * 0.75f)
                    close()
                }
                drawPath(crown, color = SolarGold)
            }
            HeroHairStyle.SAGE -> {
                drawRoundRect(
                    color = hairColor,
                    topLeft = Offset(headCenter.x - headR * 1.15f, headCenter.y - headR * 1.0f),
                    size = Size(headR * 2.3f, headR * 2.0f),
                    cornerRadius = CornerRadius(headR * 0.9f, headR * 0.9f)
                )
                if (facing != HeroFacing.UP) {
                    drawCircle(color = skin, radius = headR * 0.92f, center = Offset(headCenter.x, headCenter.y + headR * 0.08f))
                    val eyeY = headCenter.y + headR * 0.10f
                    drawCircle(color = Color(0xFF151722), radius = headR * 0.14f, center = Offset(cx - headR * 0.34f, eyeY))
                    drawCircle(color = Color(0xFF151722), radius = headR * 0.14f, center = Offset(cx + headR * 0.34f, eyeY))
                }
            }
        }
    }
}

@Composable
fun CharacterCreationDialog(
    initialName: String,
    initialElement: ElementType,
    initialCosmetics: PlayerCosmetics,
    onDismiss: () -> Unit,
    onSave: (name: String, element: ElementType, cosmetics: PlayerCosmetics) -> Unit
) {
    val s = LocalAppStrings.current
    var heroName by remember { mutableStateOf(initialName) }
    var selectedElement by remember { mutableStateOf(initialElement) }
    var selectedAvatar by remember { mutableStateOf(initialCosmetics.avatarPreset) }
    var selectedFrame by remember { mutableStateOf(initialCosmetics.frameStyle) }
    var selectedArena by remember { mutableStateOf(initialCosmetics.arenaTheme) }
    var selectedTitle by remember { mutableStateOf(initialCosmetics.titleTag) }
    var appearance by remember { mutableStateOf(initialCosmetics.character) }
    val turntableOrder = remember {
        listOf(HeroFacing.DOWN, HeroFacing.RIGHT, HeroFacing.UP, HeroFacing.LEFT)
    }
    var facingIdx by remember { mutableStateOf(0) }
    val previewFacing = turntableOrder[facingIdx]

    val availableTitles = remember {
        listOf("Dompteur", "Champion", "Stratège", "Maître Modi", "Valkyrie", "Archimage")
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ObsidianCard,
            border = BorderStroke(1.5.dp, elementColor(selectedElement)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.characterCreatorTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = SolarGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        onClick = {
                            appearance = CharacterAppearance(
                                skinTone = SkinTone.entries.random(),
                                hairStyle = HeroHairStyle.entries.random(),
                                hairColor = HeroHairColor.entries.random(),
                                outfitStyle = HeroOutfitStyle.entries.random(),
                                weapon = HeroWeapon.entries.random(),
                                hasCape = listOf(true, true, false).random()
                            )
                            selectedAvatar = AvatarPreset.entries.random()
                            selectedFrame = AvatarFrameStyle.entries.random()
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = ObsidianElevated,
                        border = BorderStroke(1.dp, ArcaneCyan),
                        modifier = Modifier.testTag("randomize_character_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Casino, contentDescription = s.characterRandomizeBtn, tint = ArcaneCyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(s.characterRandomizeBtn, style = MaterialTheme.typography.labelSmall, color = ArcaneCyan)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                // Live 3D Turntable Character + Portrait + 3D Arena Preview Stage
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(158.dp)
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
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    onClick = { facingIdx = (facingIdx + 3) % 4 },
                                    shape = CircleShape,
                                    color = ObsidianAbyss.copy(alpha = 0.78f),
                                    border = BorderStroke(1.dp, ArcaneCyan.copy(alpha = 0.6f)),
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                            contentDescription = "Rotate Left",
                                            tint = ArcaneCyan,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Character2DSprite(
                                    appearance = appearance,
                                    facing = previewFacing,
                                    isWalking = true,
                                    auraColor = elementColor(selectedElement),
                                    size = 94.dp,
                                    modifier = Modifier.testTag("character_2d_preview")
                                )
                                Surface(
                                    onClick = { facingIdx = (facingIdx + 1) % 4 },
                                    shape = CircleShape,
                                    color = ObsidianAbyss.copy(alpha = 0.78f),
                                    border = BorderStroke(1.dp, ArcaneCyan.copy(alpha = 0.6f)),
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                            contentDescription = "Rotate Right",
                                            tint = ArcaneCyan,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = when (previewFacing) {
                                    HeroFacing.DOWN -> "Héros 3D · Face"
                                    HeroFacing.RIGHT -> "Héros 3D · Droite"
                                    HeroFacing.UP -> "Héros 3D · Dos"
                                    HeroFacing.LEFT -> "Héros 3D · Gauche"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = ArcaneCyan
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ObsidianAbyss.copy(alpha = 0.8f)
                            ) {
                                Text(
                                    text = selectedTitle.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SolarGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = heroName.ifBlank { "Dompteur" },
                                style = MaterialTheme.typography.titleMedium,
                                color = FrostWhite,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = s.elementName(selectedElement),
                                style = MaterialTheme.typography.labelMedium,
                                color = elementColor(selectedElement)
                            )
                            Text(
                                text = appearance.weapon.labelFr,
                                style = MaterialTheme.typography.labelSmall,
                                color = MistSlate,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        PlayerAvatarPortrait(
                            avatarId = selectedAvatar.id,
                            frameStyle = selectedFrame,
                            size = 68.dp,
                            isActiveTurn = true
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = heroName,
                    onValueChange = { if (it.length <= 20) heroName = it },
                    label = { Text(s.profileNameLabel) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SolarGold,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = FrostWhite,
                        unfocusedTextColor = FrostWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("character_name_input")
                )

                Spacer(Modifier.height(10.dp))
                Text(s.characterClassLabel, style = MaterialTheme.typography.titleSmall, color = FrostWhite)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ElementType.entries) { elem ->
                        val elemColor = elementColor(elem)
                        val isSel = elem == selectedElement
                        FilterChip(
                            selected = isSel,
                            onClick = { selectedElement = elem },
                            label = { Text(s.elementName(elem)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = elemColor.copy(alpha = 0.25f),
                                selectedLabelColor = elemColor
                            )
                        )
                    }
                }

                // Skin Tone
                Spacer(Modifier.height(10.dp))
                Text(s.characterSkinLabel, style = MaterialTheme.typography.titleSmall, color = FrostWhite)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SkinTone.entries) { tone ->
                        val isSel = tone == appearance.skinTone
                        Surface(
                            onClick = { appearance = appearance.copy(skinTone = tone) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSel) ObsidianElevated else ObsidianAbyss,
                            border = BorderStroke(if (isSel) 2.dp else 1.dp, if (isSel) SolarGold else ObsidianBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Color(tone.baseHex))
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(tone.labelFr, style = MaterialTheme.typography.labelSmall, color = FrostWhite)
                            }
                        }
                    }
                }

                // Hair Style + Color
                Spacer(Modifier.height(10.dp))
                Text(s.characterHairLabel, style = MaterialTheme.typography.titleSmall, color = FrostWhite)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HeroHairStyle.entries) { style ->
                        val isSel = style == appearance.hairStyle
                        Surface(
                            onClick = { appearance = appearance.copy(hairStyle = style) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSel) ArcaneCyan.copy(alpha = 0.22f) else ObsidianElevated,
                            border = BorderStroke(1.dp, if (isSel) ArcaneCyan else ObsidianBorder)
                        ) {
                            Text(
                                text = style.labelFr,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSel) ArcaneCyan else FrostWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HeroHairColor.entries) { hc ->
                        val isSel = hc == appearance.hairColor
                        Surface(
                            onClick = { appearance = appearance.copy(hairColor = hc) },
                            shape = CircleShape,
                            color = Color(hc.colorHex),
                            border = BorderStroke(if (isSel) 2.5.dp else 1.dp, if (isSel) SolarGold else FrostWhite.copy(alpha = 0.4f)),
                            modifier = Modifier.size(30.dp)
                        ) {}
                    }
                }

                // Outfit + Cape
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.characterOutfitLabel, style = MaterialTheme.typography.titleSmall, color = FrostWhite)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(s.characterCapeLabel, style = MaterialTheme.typography.labelSmall, color = MistSlate)
                        Spacer(Modifier.width(6.dp))
                        Switch(
                            checked = appearance.hasCape,
                            onCheckedChange = { appearance = appearance.copy(hasCape = it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianAbyss, checkedTrackColor = SolarGold)
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HeroOutfitStyle.entries) { outfit ->
                        val isSel = outfit == appearance.outfitStyle
                        val accent = Color(outfit.trimHex)
                        Surface(
                            onClick = { appearance = appearance.copy(outfitStyle = outfit) },
                            shape = RoundedCornerShape(10.dp),
                            color = Color(outfit.primaryHex),
                            border = BorderStroke(if (isSel) 2.dp else 1.dp, if (isSel) SolarGold else accent.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = outfit.labelFr,
                                style = MaterialTheme.typography.labelSmall,
                                color = FrostWhite,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                // Weapon
                Spacer(Modifier.height(10.dp))
                Text(s.characterWeaponLabel, style = MaterialTheme.typography.titleSmall, color = FrostWhite)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HeroWeapon.entries) { weapon ->
                        val isSel = weapon == appearance.weapon
                        val glow = Color(weapon.glowHex)
                        Surface(
                            onClick = { appearance = appearance.copy(weapon = weapon) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSel) glow.copy(alpha = 0.22f) else ObsidianElevated,
                            border = BorderStroke(1.dp, if (isSel) glow else ObsidianBorder)
                        ) {
                            Text(
                                text = weapon.labelFr,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSel) glow else FrostWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                // Portrait + Frame + Title + Arena
                Spacer(Modifier.height(12.dp))
                Text(s.avatarPortraitLabel, style = MaterialTheme.typography.titleSmall, color = FrostWhite)
                Spacer(Modifier.height(6.dp))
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
                                modifier = Modifier.padding(8.dp).width(74.dp)
                            ) {
                                PlayerAvatarPortrait(
                                    avatarId = preset.id,
                                    frameStyle = selectedFrame,
                                    size = 48.dp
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

                Spacer(Modifier.height(10.dp))
                Text(s.avatarFrameLabel, style = MaterialTheme.typography.titleSmall, color = FrostWhite)
                Spacer(Modifier.height(6.dp))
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
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSel) FrostWhite else MistSlate,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(s.avatarTitleLabel, style = MaterialTheme.typography.titleSmall, color = FrostWhite)
                Spacer(Modifier.height(6.dp))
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
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSel) ObsidianAbyss else FrostWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(s.arenaSelectLabel, style = MaterialTheme.typography.titleSmall, color = FrostWhite)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(ArenaTheme.entries) { arena ->
                        val isSel = arena == selectedArena
                        val accent = arenaAccentColor(arena)
                        Surface(
                            onClick = { selectedArena = arena },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(if (isSel) 2.dp else 1.dp, if (isSel) accent else ObsidianBorder),
                            modifier = Modifier
                                .width(120.dp)
                                .height(72.dp)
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
                                        .padding(6.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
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
                                heroName.trim().ifBlank { initialName }.take(20),
                                selectedElement,
                                PlayerCosmetics(
                                    avatarPreset = selectedAvatar,
                                    frameStyle = selectedFrame,
                                    arenaTheme = selectedArena,
                                    titleTag = selectedTitle,
                                    character = appearance,
                                    characterCreated = true
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SolarGold,
                            contentColor = ObsidianAbyss
                        ),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("save_avatar_studio_button")
                    ) {
                        Text(s.save, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
