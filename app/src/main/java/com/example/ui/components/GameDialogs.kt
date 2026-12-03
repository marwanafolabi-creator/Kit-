package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import com.example.battle.BattleWinner
import com.example.data.MatchRewardSummary
import com.example.data.SeedCatalog
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.model.ElementType
import com.example.model.MatchRecord
import com.example.model.MonsterCard
import com.example.model.WaveOrderInfo
import com.example.model.WaveShopPack
import com.example.model.formatFcfa
import com.example.payments.WavePaymentService
import com.example.ui.theme.ArcaneCyan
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
import java.text.DateFormat
import java.util.Date

@Composable
fun CardDetailDialog(
    card: MonsterCard,
    playerShards: Int,
    onDismiss: () -> Unit,
    onToggleDeck: () -> Unit,
    onUnlockOrUpgrade: () -> Unit,
    onUpgradeFive: (() -> Unit)? = null,
    onPayCardWithWave: (() -> Unit)? = null,
    onOpenShop: (() -> Unit)? = null
) {
    val s = LocalAppStrings.current
    val elemColor = elementColor(card.element)
    val isPaidUnlock = !card.unlocked && card.isPaidTier
    val actionCost = if (!card.unlocked) card.unlockCostShards else card.upgradeCostShards
    val canAfford = if (isPaidUnlock) true else playerShards >= actionCost

    val targetFive = (card.level + 5).coerceAtMost(card.maxLevel)
    val costFive = remember(card.level, card.maxLevel) {
        var total = 0
        for (lvl in card.level until targetFive) {
            total += 15 + (lvl * 6)
        }
        total
    }
    val canAffordFive = card.unlocked && card.canUpgrade && targetFive > card.level && playerShards >= costFive

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ObsidianCard,
            border = BorderStroke(1.5.dp, elemColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(144.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    Image(
                        painter = painterResource(id = artDrawableRes(card.artKey)),
                        contentDescription = card.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Surface(
                        color = ObsidianAbyss.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "${card.manaCost} MANA · ${s.rarityName(card.rarity).uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ArcaneCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = elemColor.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = s.elementName(card.element).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ObsidianAbyss,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = card.displayName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = FrostWhite
                )
                val evoInfo = if (card.canEvolve && card.evolutionStage > 0) {
                    " · ${s.evolutionStageLabel(card.evolutionStage)} ${"★".repeat(card.evolutionStage)}"
                } else ""
                Text(
                    text = "${card.title} · ${s.cardLevelOf50(card.level)}$evoInfo",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SolarGold
                )

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatBadge(
                        icon = Icons.Rounded.Whatshot,
                        value = "ATK ${card.effectiveAttack}",
                        color = CrimsonPyro,
                        modifier = Modifier.weight(1f)
                    )
                    StatBadge(
                        icon = Icons.Rounded.Shield,
                        value = "DEF ${card.effectiveDefense}",
                        color = EarthColor,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "${s.abilityPrefix} : ${s.abilityName(card.ability)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = ArcaneCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = s.abilityDesc(card.ability),
                            style = MaterialTheme.typography.bodyMedium,
                            color = FrostWhite
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "\"${card.lore}\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistSlate
                        )
                    }
                }

                // 3 Monster Attacks Breakdown
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianElevated,
                    border = BorderStroke(1.dp, elemColor.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = s.cardThreeAttacksTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = elemColor,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        card.attacks.forEachIndexed { idx, atk ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${idx + 1}. ${atk.name}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = FrostWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = atk.description,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MistSlate
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "⚔ ${card.effectiveAttack + atk.damageBonus}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SolarGold,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                // 3-Evolution Roadmap (or Modi no-evolution notice)
                Spacer(Modifier.height(10.dp))
                if (!card.canEvolve) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RarityModi.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, RarityModi),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = s.modiNoEvolutionLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = FrostWhite,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianElevated,
                        border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = s.evolutionRoadmapTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = SolarGold,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            card.evolutionNames.forEachIndexed { idx, evoName ->
                                val reqLv = (idx + 1) * 10
                                val unlockedStage = card.level >= reqLv
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${"★".repeat(idx + 1)} Nv.$reqLv · $evoName",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (unlockedStage) EarthColor else MistSlate,
                                        fontWeight = if (unlockedStage) FontWeight.Bold else FontWeight.Normal
                                    )
                                    Text(
                                        text = if (unlockedStage) "✓" else "+${when (idx) { 0 -> 2; 1 -> 5; else -> 9 }}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (unlockedStage) EarthColor else ArcaneCyan
                                    )
                                }
                            }
                        }
                    }
                }

                if (card.isPaidTier && !card.unlocked) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RarityModi.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, RarityModi.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${s.paidBadge} · ${s.paidCollectionNotice}",
                            style = MaterialTheme.typography.bodySmall,
                            color = FrostWhite,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                if (card.unlocked) {
                    Button(
                        onClick = onToggleDeck,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (card.inDeck) ObsidianElevated else SolarGold,
                            contentColor = if (card.inDeck) FrostWhite else ObsidianAbyss
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("toggle_deck_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (card.inDeck) s.removeFromDeck else s.addToDeck,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }

                if (!card.unlocked || card.canUpgrade) {
                    Button(
                        onClick = {
                            if (isPaidUnlock && onPayCardWithWave != null) {
                                onPayCardWithWave()
                            } else {
                                onUnlockOrUpgrade()
                            }
                        },
                        enabled = canAfford,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPaidUnlock) SolarGold else ArcaneCyan,
                            contentColor = ObsidianAbyss
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("upgrade_or_unlock_card_button")
                    ) {
                        Icon(
                            imageVector = if (!card.unlocked) Icons.Rounded.LockOpen else Icons.Rounded.Upgrade,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (!card.unlocked) {
                                if (card.isPaidTier) {
                                    s.unlockPaidCardCost(actionCost, card.formattedPriceFcfa)
                                } else {
                                    s.unlockCardCost(actionCost)
                                }
                            } else {
                                s.upgradeCardCost(card.level + 1, actionCost)
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    if (card.unlocked && card.canUpgrade && onUpgradeFive != null && targetFive > card.level + 1) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onUpgradeFive,
                            enabled = canAffordFive,
                            border = BorderStroke(1.dp, if (canAffordFive) SolarGold else ObsidianBorder),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("upgrade_five_card_button")
                        ) {
                            Text(
                                text = s.upgradeFiveLevelsCost(targetFive, costFive),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (canAffordFive) SolarGold else MistSlate
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }

                if (!card.unlocked && !canAfford && onOpenShop != null) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenShop()
                        },
                        border = BorderStroke(1.dp, SolarGold),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.ShoppingBag, contentDescription = null, tint = SolarGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(s.shopButton, color = SolarGold)
                    }
                    Spacer(Modifier.height(8.dp))
                }

                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, ObsidianBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(s.close, color = MistSlate)
                }
            }
        }
    }
}

@Composable
fun ProfileEditDialog(
    initialName: String,
    initialElement: ElementType,
    currentLanguage: AppLanguage,
    onChangeLanguage: (AppLanguage) -> Unit,
    onDismiss: () -> Unit,
    onSave: (String, ElementType) -> Unit
) {
    val s = LocalAppStrings.current
    var name by remember { mutableStateOf(initialName) }
    var selectedElement by remember { mutableStateOf(initialElement) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ObsidianCard,
            border = BorderStroke(1.dp, ObsidianBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = s.profileTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = SolarGold
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 20) name = it },
                    label = { Text(s.profileNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "${s.profileSignatureElement} · ${s.heroPowerName(selectedElement)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = FrostWhite
                )
                Text(
                    text = s.heroPowerDesc(selectedElement),
                    style = MaterialTheme.typography.bodySmall,
                    color = ArcaneCyan
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ElementType.entries.forEach { elem ->
                        val isSel = elem == selectedElement
                        Surface(
                            onClick = { selectedElement = elem },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSel) elementColor(elem) else ObsidianElevated,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = s.elementName(elem),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSel) ObsidianAbyss else FrostWhite,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = s.languageLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = FrostWhite
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        val isSel = lang == currentLanguage
                        Surface(
                            onClick = { onChangeLanguage(lang) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSel) ArcaneCyan else ObsidianElevated,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = lang.shortCode,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSel) ObsidianAbyss else FrostWhite,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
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
                        onClick = { onSave(name, selectedElement) },
                        colors = ButtonDefaults.buttonColors(containerColor = SolarGold, contentColor = ObsidianAbyss),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(s.save)
                    }
                }
            }
        }
    }
}

@Composable
fun BattleResultDialog(
    winner: BattleWinner,
    opponentName: String,
    rewardSummary: MatchRewardSummary?,
    adventureRewardNote: String = "",
    isAdventure: Boolean = false,
    onBackToArena: () -> Unit
) {
    val s = LocalAppStrings.current
    val isVictory = winner == BattleWinner.PLAYER
    val returnLabel = if (isAdventure) "Revenir à l'Aventure" else s.battleBackToArena

    Dialog(
        onDismissRequest = onBackToArena,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            val maxDialogHeight = (maxHeight - 8.dp).coerceAtLeast(240.dp)
            val isCompactLandscape = maxWidth > maxHeight || maxHeight < 480.dp
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ObsidianCard,
                border = BorderStroke(2.dp, if (isVictory) SolarGold else CrimsonPyro),
                modifier = Modifier
                    .widthIn(max = if (isCompactLandscape) 540.dp else 440.dp)
                    .fillMaxWidth()
                    .heightIn(max = maxDialogHeight)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = if (isCompactLandscape) 12.dp else 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (isCompactLandscape) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (isVictory) Icons.Rounded.EmojiEvents else Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (isVictory) SolarGold else CrimsonPyro,
                                    modifier = Modifier.size(38.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isVictory) s.battleVictoryTitle else s.battleDefeatTitle,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = if (isVictory) SolarGold else CrimsonPyro,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = if (isVictory) s.battleVictoryDesc(opponentName) else s.battleDefeatDesc(opponentName),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MistSlate
                                    )
                                }
                            }
                        } else {
                            Icon(
                                imageVector = if (isVictory) Icons.Rounded.EmojiEvents else Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = if (isVictory) SolarGold else CrimsonPyro,
                                modifier = Modifier.size(46.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = if (isVictory) s.battleVictoryTitle else s.battleDefeatTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (isVictory) SolarGold else CrimsonPyro,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (isVictory) s.battleVictoryDesc(opponentName) else s.battleDefeatDesc(opponentName),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MistSlate,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(Modifier.height(if (isCompactLandscape) 10.dp else 14.dp))

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ObsidianElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = if (isCompactLandscape) 10.dp else 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = s.battleRewardsTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ArcaneCyan
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "+${rewardSummary?.xpEarned ?: if (isVictory) 140 else 65} XP",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = ArcaneCyan,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(s.navPass, style = MaterialTheme.typography.bodySmall, color = MistSlate)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "+${rewardSummary?.shardsEarned ?: if (isVictory) 95 else 40}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = SolarGold,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(s.shardsLabel, style = MaterialTheme.typography.bodySmall, color = MistSlate)
                                    }
                                }
                                if (rewardSummary != null && rewardSummary.newLevel > rewardSummary.previousLevel) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = s.battleNewPassLevel(rewardSummary.newLevel),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EarthColor
                                    )
                                }
                                if (adventureRewardNote.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = EarthColor.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, EarthColor.copy(alpha = 0.7f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = adventureRewardNote,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = EarthColor,
                                            textAlign = TextAlign.Center,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(if (isCompactLandscape) 10.dp else 14.dp))
                    Button(
                        onClick = onBackToArena,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isVictory) SolarGold else CrimsonPyro,
                            contentColor = if (isVictory) ObsidianAbyss else FrostWhite
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("battle_finish_return_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = returnLabel,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = returnLabel,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BoutiqueShopDialog(
    playerShards: Int,
    waveOrders: List<WaveOrderInfo> = emptyList(),
    isMerchantAdmin: Boolean = false,
    pendingAdminOrders: List<WaveOrderInfo> = emptyList(),
    onBuyPackWithWave: (WaveShopPack) -> Unit,
    onVerifyOrder: ((WaveOrderInfo) -> Unit)? = null,
    onApproveWaveOrder: ((WaveOrderInfo) -> Unit)? = null,
    onRejectWaveOrder: ((WaveOrderInfo) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val packs = remember { SeedCatalog.waveShopPacks }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ObsidianCard,
            border = BorderStroke(1.5.dp, SolarGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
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
                        Icon(Icons.Rounded.Storefront, contentDescription = null, tint = SolarGold, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(s.shopTitle, style = MaterialTheme.typography.titleMedium, color = SolarGold)
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ObsidianElevated
                    ) {
                        Text(
                            text = "$playerShards ✦",
                            style = MaterialTheme.typography.labelMedium,
                            color = SolarGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(s.shopSubtitle, style = MaterialTheme.typography.bodySmall, color = MistSlate)
                Spacer(Modifier.height(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    packs.forEachIndexed { idx, pack ->
                        val accent = when (idx) {
                            0 -> ArcaneCyan
                            1 -> SolarGold
                            else -> RarityModi
                        }
                        val fcfaLabel = "${formatFcfa(pack.priceFcfa)} FCFA"
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = ObsidianElevated,
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = pack.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = FrostWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Carte · Wave · Orange Money (≈ ${WavePaymentService.estimateEurLabel(pack.priceFcfa)})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent
                                    )
                                }
                                Button(
                                    onClick = { onBuyPackWithWave(pack) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = accent,
                                        contentColor = ObsidianAbyss
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(44.dp)
                                        .testTag("shop_pack_$idx")
                                ) {
                                    Text(s.shopGetPack(pack.shardAmount, fcfaLabel), style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                if (waveOrders.isNotEmpty() && onVerifyOrder != null) {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = s.waveOrdersTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = ArcaneCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        waveOrders.take(4).forEach { order ->
                            val verified = order.status == "verified"
                            val rejected = order.status == "rejected"
                            val statusColor = when {
                                verified -> EarthColor
                                rejected -> CrimsonPyro
                                else -> SolarGold
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ObsidianElevated,
                                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${order.itemTitle} (${formatFcfa(order.amountFcfa)} FCFA)",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = FrostWhite
                                        )
                                        Text(
                                            text = when {
                                                verified -> s.waveVerifiedBadge
                                                rejected -> s.waveRejectedBadge
                                                else -> s.wavePendingBadge
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = statusColor
                                        )
                                    }
                                    if (!order.fulfilled && !rejected) {
                                        OutlinedButton(
                                            onClick = { onVerifyOrder(order) },
                                            border = BorderStroke(1.dp, ArcaneCyan),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.height(36.dp)
                                        ) {
                                            Text(s.waveVerifyNowBtn, style = MaterialTheme.typography.labelSmall, color = ArcaneCyan)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (isMerchantAdmin) {
                    Spacer(Modifier.height(16.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = EarthColor.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, EarthColor.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = EarthColor, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = s.waveMerchantConsoleTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EarthColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            if (pendingAdminOrders.isEmpty()) {
                                Text(
                                    text = s.waveNoPendingOrders,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MistSlate
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    pendingAdminOrders.forEach { order ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = ObsidianElevated,
                                            border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.55f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text(
                                                    text = "${order.playerName} · ${order.itemTitle} (${formatFcfa(order.amountFcfa)} FCFA)",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = FrostWhite,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = when {
                                                        order.senderWaveNumber.startsWith("CB_") -> "Carte: ${order.senderWaveNumber} · Réf: ${order.waveTransactionRef}"
                                                        order.recipientWaveNumber == WavePaymentService.MERCHANT_ORANGE_NUMBER -> "Orange (07 12 60 70 92): ${order.senderWaveNumber} · Réf: ${order.waveTransactionRef}"
                                                        else -> "Wave: ${order.senderWaveNumber} · Réf: ${order.waveTransactionRef}"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ArcaneCyan
                                                )
                                                Spacer(Modifier.height(8.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Button(
                                                        onClick = { onApproveWaveOrder?.invoke(order) },
                                                        colors = ButtonDefaults.buttonColors(containerColor = EarthColor, contentColor = ObsidianAbyss),
                                                        shape = RoundedCornerShape(10.dp),
                                                        modifier = Modifier.weight(1f).height(40.dp)
                                                    ) {
                                                        Text(s.waveApproveBtn, style = MaterialTheme.typography.labelMedium)
                                                    }
                                                    OutlinedButton(
                                                        onClick = { onRejectWaveOrder?.invoke(order) },
                                                        border = BorderStroke(1.dp, CrimsonPyro),
                                                        shape = RoundedCornerShape(10.dp),
                                                        modifier = Modifier.weight(1f).height(40.dp)
                                                    ) {
                                                        Text(s.waveRejectBtn, style = MaterialTheme.typography.labelMedium, color = CrimsonPyro)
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

                Spacer(Modifier.height(16.dp))
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, ObsidianBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(s.close, color = MistSlate)
                }
            }
        }
    }
}

@Composable
fun BattleHistoryDialog(
    matches: List<MatchRecord>,
    wins: Int,
    matchesPlayed: Int,
    winStreak: Int,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var filterMode by remember { mutableStateOf(0) } // 0=All, 1=Wins, 2=Losses
    val filtered = remember(matches, filterMode) {
        when (filterMode) {
            1 -> matches.filter { it.won }
            2 -> matches.filter { !it.won }
            else -> matches
        }
    }
    val winRate = if (matchesPlayed == 0) 0 else ((wins * 100f) / matchesPlayed).toInt()
    val dateFmt = remember { DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ObsidianCard,
            border = BorderStroke(1.5.dp, ArcaneCyan),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.History, contentDescription = null, tint = ArcaneCyan, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.historyTitle, style = MaterialTheme.typography.titleLarge, color = SolarGold)
                }
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianElevated,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("$matchesPlayed", style = MaterialTheme.typography.titleMedium, color = FrostWhite)
                            Text(s.historyTotalLabel(matchesPlayed), style = MaterialTheme.typography.labelSmall, color = MistSlate)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianElevated,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("$winRate%", style = MaterialTheme.typography.titleMedium, color = EarthColor)
                            Text("$wins V", style = MaterialTheme.typography.labelSmall, color = MistSlate)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianElevated,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("$winStreak", style = MaterialTheme.typography.titleMedium, color = SolarGold)
                            Text(s.historyStreakLabel(winStreak), style = MaterialTheme.typography.labelSmall, color = MistSlate)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        0 to s.historyFilterAll,
                        1 to s.historyFilterWins,
                        2 to s.historyFilterLosses
                    ).forEach { (idx, label) ->
                        FilterChip(
                            selected = filterMode == idx,
                            onClick = { filterMode = idx },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ArcaneCyan,
                                selectedLabelColor = ObsidianAbyss
                            )
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                if (filtered.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = s.arenaNoDuels,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistSlate,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filtered, key = { "${it.id}_${it.timestamp}" }) { match ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ObsidianElevated,
                                border = BorderStroke(
                                    1.dp,
                                    (if (match.won) EarthColor else CrimsonPyro).copy(alpha = 0.45f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (match.won) s.arenaVictoryVs(match.opponentName) else s.arenaDefeatVs(match.opponentName),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (match.won) EarthColor else CrimsonPyro,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${match.modeLabel} · ${s.arenaTurns(match.turns)} · ${dateFmt.format(Date(match.timestamp))}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MistSlate
                                        )
                                    }
                                    Text(
                                        text = "+${match.xpEarned} XP\n+${match.shardsEarned} ✦",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SolarGold,
                                        textAlign = TextAlign.End
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, ObsidianBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(s.close, color = MistSlate)
                }
            }
        }
    }
}
