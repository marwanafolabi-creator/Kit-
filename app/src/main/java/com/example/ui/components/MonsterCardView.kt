package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.battle.AttackPreview
import com.example.battle.BoardMonster
import com.example.i18n.LocalAppStrings
import com.example.model.CardRarity
import com.example.model.ElementType
import com.example.model.MonsterAbility
import com.example.model.MonsterCard
import com.example.ui.theme.ArcaneCyan
import com.example.ui.theme.CrimsonPyro
import com.example.ui.theme.EarthColor
import com.example.ui.theme.FireColor
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.IceColor
import com.example.ui.theme.ObsidianAbyss
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.RarityCommon
import com.example.ui.theme.RarityEpic
import com.example.ui.theme.RarityLegendary
import com.example.ui.theme.RarityModi
import com.example.ui.theme.RarityRare
import com.example.ui.theme.ShadowColor
import com.example.ui.theme.SolarGold

fun elementColor(element: ElementType): Color = when (element) {
    ElementType.FEU -> FireColor
    ElementType.GLACE -> IceColor
    ElementType.TERRE -> EarthColor
    ElementType.OMBRE -> ShadowColor
}

fun rarityColor(rarity: CardRarity): Color = when (rarity) {
    CardRarity.COMMUNE -> RarityCommon
    CardRarity.RARE -> RarityRare
    CardRarity.EPIQUE -> RarityEpic
    CardRarity.LEGENDAIRE -> RarityLegendary
    CardRarity.MAUDITE -> RarityModi
}

fun artDrawableRes(artKey: String): Int = when (artKey) {
    "pyro" -> R.drawable.img_monster_pyro
    "cryo" -> R.drawable.img_monster_cryo
    "shadow" -> R.drawable.img_monster_shadow
    "crab" -> R.drawable.img_monster_crab
    "dragon" -> R.drawable.img_monster_dragon
    "golem" -> R.drawable.img_monster_golem
    "hound" -> R.drawable.img_monster_hound
    "hydra" -> R.drawable.img_monster_hydra
    "leviathan" -> R.drawable.img_monster_leviathan
    "lich" -> R.drawable.img_monster_lich
    "phoenix" -> R.drawable.img_monster_phoenix
    "raven" -> R.drawable.img_monster_raven
    "valkyrie" -> R.drawable.img_monster_valkyrie
    "griffin" -> R.drawable.img_monster_griffin
    "kraken" -> R.drawable.img_monster_kraken
    "minotaur" -> R.drawable.img_monster_minotaur
    "djinn" -> R.drawable.img_monster_djinn
    "scorpion" -> R.drawable.img_monster_scorpion
    else -> R.drawable.img_monster_terra
}

@Composable
fun MonsterCardTile(
    card: MonsterCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onInspect: (() -> Unit)? = null
) {
    val s = LocalAppStrings.current
    val elemColor = elementColor(card.element)
    val rareColor = rarityColor(card.rarity)
    val borderColor by animateColorAsState(
        targetValue = when {
            selected -> SolarGold
            card.rarity == CardRarity.MAUDITE -> RarityModi
            card.rarity == CardRarity.LEGENDAIRE -> SolarGold
            card.inDeck -> elemColor
            else -> rareColor.copy(alpha = 0.65f)
        },
        label = "cardBorder"
    )

    Card(
        modifier = modifier
            .alpha(if (card.unlocked) 1f else 0.72f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(
            if (selected || card.inDeck || card.rarity.isPaidCollection) 2.dp else 1.dp,
            borderColor
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 8.dp else 3.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            ) {
                Image(
                    painter = painterResource(id = artDrawableRes(card.artKey)),
                    contentDescription = card.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ObsidianCard.copy(alpha = 0.92f))
                            )
                        )
                )

                // Mana cost crystal top-left
                Box(
                    modifier = Modifier
                        .padding(8.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(ArcaneCyan)
                        .border(1.5.dp, FrostWhite, CircleShape)
                        .align(Alignment.TopStart),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = card.manaCost.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = ObsidianAbyss,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                // Deck / Lock badge top-right
                Surface(
                    modifier = Modifier
                        .padding(8.dp)
                        .align(Alignment.TopEnd),
                    shape = RoundedCornerShape(8.dp),
                    color = when {
                        !card.unlocked -> ObsidianAbyss.copy(alpha = 0.85f)
                        card.inDeck -> SolarGold
                        else -> ObsidianElevated.copy(alpha = 0.85f)
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!card.unlocked) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = s.lockedLabel,
                                tint = SolarGold,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = if (card.isPaidTier) "WAVE" else "${card.unlockCostShards}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SolarGold
                            )
                        } else if (card.inDeck) {
                            Text(
                                text = s.deckLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = ObsidianAbyss
                            )
                        } else {
                            Text(
                                text = s.levelShort(card.level),
                                style = MaterialTheme.typography.labelSmall,
                                color = FrostWhite
                            )
                        }
                    }
                }

                val stars = if (card.evolutionStage > 0) " " + "★".repeat(card.evolutionStage) else ""
                Text(
                    text = s.rarityName(card.rarity).uppercase() + stars,
                    style = MaterialTheme.typography.labelSmall,
                    color = rareColor,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )

                if (card.isPaidTier && !card.unlocked) {
                    Surface(
                        color = RarityModi.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = card.formattedPriceFcfa.ifBlank { s.paidBadge },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = FrostWhite,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
                if (onInspect != null) {
                    Surface(
                        onClick = onInspect,
                        shape = CircleShape,
                        color = ObsidianAbyss.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, ArcaneCyan.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                            .size(22.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = s.battleInspectCard,
                                tint = ArcaneCyan,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                Text(
                    text = card.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = FrostWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${s.elementName(card.element)} · ${s.abilityName(card.ability)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = elemColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "3 ⚔ ${card.attacks.first().name}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = ArcaneCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatBadge(
                        icon = Icons.Rounded.Whatshot,
                        value = card.effectiveAttack.toString(),
                        color = CrimsonPyro
                    )
                    StatBadge(
                        icon = Icons.Rounded.Shield,
                        value = card.effectiveDefense.toString(),
                        color = EarthColor
                    )
                }
            }
        }
    }
}

@Composable
fun StatBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(13.dp)
        )
        Spacer(Modifier.width(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = FrostWhite,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun BoardMonsterSlot(
    monster: BoardMonster?,
    isSelected: Boolean,
    canTarget: Boolean,
    isSummonTarget: Boolean,
    attackPreview: AttackPreview? = null,
    isAttacking: Boolean = false,
    isHit: Boolean = false,
    isPlayerSide: Boolean = true,
    onInspect: (() -> Unit)? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val borderColor by animateColorAsState(
        targetValue = when {
            isHit -> CrimsonPyro
            isSelected -> SolarGold
            canTarget -> CrimsonPyro
            isSummonTarget -> ArcaneCyan
            monster?.frozen == true -> IceColor
            monster?.canAttack == true -> EarthColor
            else -> ObsidianElevated
        },
        label = "slotBorder"
    )

    val idleTransition = rememberInfiniteTransition(label = "standeeBob")
    val idleBobDp by idleTransition.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bobY"
    )
    val lungeOffsetY by animateDpAsState(
        targetValue = when {
            isAttacking && isPlayerSide -> (-18).dp
            isAttacking && !isPlayerSide -> 18.dp
            isHit && isPlayerSide -> 6.dp
            isHit && !isPlayerSide -> (-6).dp
            else -> 0.dp
        },
        animationSpec = tween(durationMillis = 180),
        label = "lungeY"
    )

    Surface(
        modifier = modifier
            .height(122.dp)
            .offset(y = lungeOffsetY)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (monster == null) ObsidianAbyss.copy(alpha = 0.45f) else ObsidianCard.copy(alpha = 0.86f),
        border = BorderStroke(
            width = if (isSelected || canTarget || isSummonTarget || isHit) 2.dp else 1.dp,
            color = borderColor
        )
    ) {
        if (monster == null) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                if (isSummonTarget) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = s.battleSummonHere,
                            tint = ArcaneCyan,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = s.battleSummonHere,
                            style = MaterialTheme.typography.labelSmall,
                            color = ArcaneCyan
                        )
                    }
                } else {
                    Text(
                        text = s.battleEmptySlot,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.28f)
                    )
                }
            }
        } else {
            val elemColor = elementColor(monster.element)
            val hpFraction = (monster.defense.toFloat() / monster.maxDefense.coerceAtLeast(1)).coerceIn(0f, 1f)
            Box(modifier = Modifier.fillMaxSize()) {
                // 2D Ground Shadow & Elemental Pedestal Glow
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawOval(
                        color = Color.Black.copy(alpha = 0.55f),
                        topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.18f, size.height * 0.58f),
                        size = androidx.compose.ui.geometry.Size(size.width * 0.64f, size.height * 0.16f)
                    )
                    drawOval(
                        color = elemColor.copy(alpha = if (isSelected || isAttacking) 0.48f else 0.22f),
                        topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.15f, size.height * 0.57f),
                        size = androidx.compose.ui.geometry.Size(size.width * 0.70f, size.height * 0.18f)
                    )
                }

                // 2D Animated Monster Standee Portrait
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp)
                        .offset(y = idleBobDp.dp)
                        .size(64.dp)
                        .clip(CircleShape)
                        .border(2.dp, if (isSelected) SolarGold else elemColor, CircleShape)
                        .background(ObsidianAbyss)
                ) {
                    Image(
                        painter = painterResource(id = artDrawableRes(monster.artKey)),
                        contentDescription = monster.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(if (monster.frozen) 0.52f else 1f)
                    )
                }

                // Top-left Frozen / Passive badge
                if (monster.frozen) {
                    Surface(
                        color = IceColor.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AcUnit,
                                contentDescription = s.battleFrozen,
                                tint = ObsidianAbyss,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(Modifier.width(2.dp))
                            Text(
                                text = s.battleFrozen,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                color = ObsidianAbyss
                            )
                        }
                    }
                } else if (monster.ability != MonsterAbility.AUCUNE && monster.ability != MonsterAbility.BOUCLIER) {
                    Surface(
                        color = ObsidianAbyss.copy(alpha = 0.82f),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(4.dp)
                    ) {
                        Text(
                            text = s.abilityName(monster.ability).take(6).uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                            color = elemColor,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }

                // Top-right Ready/Guard + Inspect Icon
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (monster.ability == MonsterAbility.BOUCLIER) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = s.abilityName(MonsterAbility.BOUCLIER),
                            tint = SolarGold,
                            modifier = Modifier.size(14.dp)
                        )
                    } else if (monster.canAttack && !monster.frozen) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "Ready",
                            tint = EarthColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    if (onInspect != null) {
                        Surface(
                            onClick = onInspect,
                            shape = CircleShape,
                            color = ObsidianAbyss.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = s.battleInspectCard,
                                    tint = ArcaneCyan,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                    }
                }

                // Tactical Attack Preview Pill when targeting
                if (canTarget && attackPreview != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (attackPreview.willKill) CrimsonPyro else SolarGold,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(bottom = 10.dp)
                    ) {
                        val label = buildString {
                            append("⚔${attackPreview.totalDamage}")
                            if (attackPreview.hasElementalBonus) append("⚡")
                            if (attackPreview.willKill) append(" KO")
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (attackPreview.willKill) FrostWhite else ObsidianAbyss,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }

                // Bottom 2D Nameplate + Segmented HP Bar + ATK/DEF Stats
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(ObsidianAbyss.copy(alpha = 0.86f))
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = monster.name,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = elemColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(ObsidianElevated)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(hpFraction)
                                .height(4.dp)
                                .background(if (hpFraction > 0.4f) EarthColor else CrimsonPyro)
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "⚔${monster.attack}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = CrimsonPyro,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "3⚔",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = ArcaneCyan
                        )
                        Text(
                            text = "🛡${monster.defense}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = EarthColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
