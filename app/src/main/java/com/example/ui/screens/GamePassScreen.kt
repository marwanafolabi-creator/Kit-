package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SeedCatalog
import com.example.i18n.LocalAppStrings
import com.example.model.GamePassReward
import com.example.model.PassTier
import com.example.model.PotionTier
import com.example.model.RewardType
import com.example.model.RpgCatalog
import com.example.ui.components.MountVisualBadge
import com.example.ui.components.artDrawableRes
import com.example.ui.theme.ArcaneCyan
import com.example.ui.theme.ArcaneViolet
import com.example.ui.theme.EarthColor
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.MistSlate
import com.example.ui.theme.ObsidianAbyss
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.SolarGold
import com.example.viewmodel.HomeDashboardData
import kotlinx.coroutines.launch

@Composable
fun GamePassScreen(
    data: HomeDashboardData,
    onUpgradePass: (PassTier) -> Unit,
    onClaimReward: (Int, Boolean) -> Unit,
    onClaimAllRewards: () -> Unit = {}
) {
    val s = LocalAppStrings.current
    val profile = data.profile
    val currentLevel = profile.currentPassLevel
    val currentTier = profile.passTier
    val hasPremium = currentTier != PassTier.GRATUIT
    val maxSeasonXp = data.passRewards.lastOrNull()?.xpRequired ?: 1800
    val nextTierReward = data.passRewards.firstOrNull { it.xpRequired > profile.xp }
    val xpRemainingNext = nextTierReward?.let { (it.xpRequired - profile.xp).coerceAtLeast(0) } ?: 0
    val overallProgress = (profile.xp.toFloat() / maxSeasonXp.coerceAtLeast(1)).coerceIn(0f, 1f)

    val claimableCount = data.passRewards.sumOf { reward ->
        val reached = profile.xp >= reward.xpRequired
        val freeReady = if (reached && !reward.freeClaimed) 1 else 0
        val premReady = if (reached && hasPremium && !reward.premiumClaimed) 1 else 0
        freeReady + premReady
    }

    val nextExclusiveReward = data.passRewards.firstOrNull { reward ->
        (reward.premiumIsExclusive || reward.freeIsExclusive) && profile.xp < reward.xpRequired
    } ?: data.passRewards.lastOrNull()

    val horizontalTrackState = rememberLazyListState()
    val verticalTrackState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianAbyss)
    ) {
        val isLandscape = maxWidth > maxHeight

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Seasonal Progression Banner + 12-Tier Stepper Rail
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ObsidianCard,
                border = BorderStroke(1.5.dp, SolarGold.copy(alpha = 0.8f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = CircleShape,
                                color = SolarGold.copy(alpha = 0.18f),
                                border = BorderStroke(1.5.dp, SolarGold),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.MilitaryTech,
                                        contentDescription = null,
                                        tint = SolarGold,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = s.passTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = SolarGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${s.passTierOf12(currentLevel)} · ${s.passStatusLabel(s.passTierName(currentTier))}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = FrostWhite,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ArcaneCyan.copy(alpha = 0.16f),
                                border = BorderStroke(1.2.dp, ArcaneCyan)
                            ) {
                                Text(
                                    text = "${profile.xp} / $maxSeasonXp XP",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ArcaneCyan,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SolarGold.copy(alpha = 0.16f),
                                border = BorderStroke(1.2.dp, SolarGold)
                            ) {
                                Text(
                                    text = "${profile.shards} ✦",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SolarGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            if (claimableCount > 0) {
                                Button(
                                    onClick = onClaimAllRewards,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EarthColor,
                                        contentColor = ObsidianAbyss
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .height(44.dp)
                                        .testTag("claim_all_pass_rewards_button")
                                ) {
                                    Text(
                                        text = "Tout Réclamer ($claimableCount)",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { overallProgress },
                            color = SolarGold,
                            trackColor = ObsidianElevated,
                            modifier = Modifier
                                .weight(1f)
                                .height(12.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Text(
                            text = if (nextTierReward != null) {
                                "Encore $xpRemainingNext XP → Palier ${nextTierReward.tierLevel}"
                            } else {
                                "Saison terminée !"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (nextTierReward != null) ArcaneCyan else EarthColor
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    // Interactive 12-Milestone Stepper Nodes
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        data.passRewards.forEachIndexed { idx, r ->
                            val reached = profile.xp >= r.xpRequired
                            val hasPending = reached && (!r.freeClaimed || (hasPremium && !r.premiumClaimed))
                            val bg = when {
                                hasPending -> SolarGold
                                reached -> EarthColor.copy(alpha = 0.24f)
                                else -> ObsidianElevated
                            }
                            val border = when {
                                hasPending -> SolarGold
                                reached -> EarthColor
                                else -> ObsidianBorder
                            }
                            val txtColor = when {
                                hasPending -> ObsidianAbyss
                                reached -> EarthColor
                                else -> MistSlate
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = bg,
                                border = BorderStroke(1.2.dp, border),
                                modifier = Modifier.clickable {
                                    scope.launch {
                                        if (isLandscape) horizontalTrackState.animateScrollToItem(idx)
                                        else verticalTrackState.animateScrollToItem(idx)
                                    }
                                }
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "P.${r.tierLevel}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = txtColor
                                    )
                                    Text(
                                        text = "${r.xpRequired} XP",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = txtColor
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (isLandscape) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // LEFT PANE: Next Exclusive Object + Pass Upgrades
                    Column(
                        modifier = Modifier
                            .width(305.dp)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (nextExclusiveReward != null) {
                            ExclusiveSpotlightCard(
                                reward = nextExclusiveReward,
                                playerXp = profile.xp
                            )
                        }

                        PassTierCard(
                            tier = PassTier.ELITE,
                            activeTier = currentTier,
                            playerShards = profile.shards,
                            accent = ArcaneCyan,
                            onActivate = { onUpgradePass(PassTier.ELITE) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        PassTierCard(
                            tier = PassTier.LEGENDE,
                            activeTier = currentTier,
                            playerShards = profile.shards,
                            accent = ArcaneViolet,
                            onActivate = { onUpgradePass(PassTier.LEGENDE) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // RIGHT PANE: Horizontal Progression Track across 12 Tiers
                    LazyRow(
                        state = horizontalTrackState,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(end = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        items(data.passRewards, key = { it.tierLevel }) { reward ->
                            LandscapeTierColumnCard(
                                reward = reward,
                                playerXp = profile.xp,
                                passTier = currentTier,
                                onClaimFree = { onClaimReward(reward.tierLevel, false) },
                                onClaimPremium = { onClaimReward(reward.tierLevel, true) }
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = verticalTrackState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (nextExclusiveReward != null) {
                        item {
                            ExclusiveSpotlightCard(
                                reward = nextExclusiveReward,
                                playerXp = profile.xp
                            )
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PassTierCard(
                                tier = PassTier.ELITE,
                                activeTier = currentTier,
                                playerShards = profile.shards,
                                accent = ArcaneCyan,
                                onActivate = { onUpgradePass(PassTier.ELITE) },
                                modifier = Modifier.weight(1f)
                            )
                            PassTierCard(
                                tier = PassTier.LEGENDE,
                                activeTier = currentTier,
                                playerShards = profile.shards,
                                accent = ArcaneViolet,
                                onActivate = { onUpgradePass(PassTier.LEGENDE) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    items(data.passRewards, key = { it.tierLevel }) { reward ->
                        GamePassTierRow(
                            reward = reward,
                            playerXp = profile.xp,
                            passTier = currentTier,
                            onClaimFree = { onClaimReward(reward.tierLevel, false) },
                            onClaimPremium = { onClaimReward(reward.tierLevel, true) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExclusiveSpotlightCard(
    reward: GamePassReward,
    playerXp: Int
) {
    val missingXp = (reward.xpRequired - playerXp).coerceAtLeast(0)
    val itemTitle = if (reward.premiumIsExclusive) reward.premiumTitle else reward.freeTitle
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianCard,
        border = BorderStroke(1.5.dp, ArcaneViolet.copy(alpha = 0.8f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(ArcaneViolet.copy(alpha = 0.16f), SolarGold.copy(alpha = 0.08f))
                    )
                )
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = SolarGold, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "PROCHAIN OBJET EXCLUSIF S1",
                    fontSize = 12.sp,
                    color = SolarGold,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = itemTitle,
                fontSize = 17.sp,
                color = FrostWhite,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (missingXp == 0) {
                    "Palier ${reward.tierLevel} débloqué ! Réclamez votre récompense."
                } else {
                    "Palier ${reward.tierLevel} (${reward.xpRequired} XP) · Manque $missingXp XP"
                },
                fontSize = 13.sp,
                color = if (missingXp == 0) EarthColor else ArcaneCyan,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PassTierCard(
    tier: PassTier,
    activeTier: PassTier,
    playerShards: Int,
    accent: Color,
    onActivate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val isUnlocked = activeTier.ordinal >= tier.ordinal
    val cost = if (activeTier == PassTier.ELITE && tier == PassTier.LEGENDE) {
        tier.costShards - PassTier.ELITE.costShards
    } else {
        tier.costShards
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ObsidianCard,
        border = BorderStroke(if (isUnlocked) 2.dp else 1.2.dp, if (isUnlocked) EarthColor else accent),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = s.passTierName(tier),
                    fontSize = 17.sp,
                    color = accent,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = s.passTierDesc(tier),
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = MistSlate
            )
            Spacer(Modifier.height(10.dp))
            if (isUnlocked) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EarthColor.copy(alpha = 0.22f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "✓ ${s.passActiveBadge}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EarthColor,
                        modifier = Modifier.padding(vertical = 12.dp),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Button(
                    onClick = onActivate,
                    enabled = playerShards >= cost,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = ObsidianAbyss
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("activate_pass_${tier.name.lowercase()}")
                ) {
                    Text("Activer · $cost ✦", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun LandscapeTierColumnCard(
    reward: GamePassReward,
    playerXp: Int,
    passTier: PassTier,
    onClaimFree: () -> Unit,
    onClaimPremium: () -> Unit
) {
    val s = LocalAppStrings.current
    val tierReached = playerXp >= reward.xpRequired
    val missingXp = (reward.xpRequired - playerXp).coerceAtLeast(0)
    val hasPremium = passTier != PassTier.GRATUIT

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ObsidianCard,
        border = BorderStroke(
            width = if (tierReached) 2.dp else 1.2.dp,
            color = if (tierReached) SolarGold else ObsidianBorder
        ),
        modifier = Modifier
            .width(268.dp)
            .fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Tier Milestone Checkpoint Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.passTierLabel(reward.tierLevel).uppercase(),
                    fontSize = 17.sp,
                    color = if (tierReached) SolarGold else FrostWhite,
                    fontWeight = FontWeight.ExtraBold
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (tierReached) EarthColor.copy(alpha = 0.22f) else ObsidianElevated,
                    border = BorderStroke(1.dp, if (tierReached) EarthColor else ObsidianBorder)
                ) {
                    Text(
                        text = if (tierReached) "✓ ${reward.xpRequired} XP" else "${reward.xpRequired} XP",
                        fontSize = 12.sp,
                        color = if (tierReached) EarthColor else ArcaneCyan,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            if (!tierReached) {
                Text(
                    text = "Encore $missingXp XP requis pour débloquer",
                    fontSize = 12.sp,
                    color = MistSlate,
                    fontWeight = FontWeight.SemiBold
                )
            }

            RewardTrackCell(
                trackLabel = s.passTrackFree,
                rewardTitle = resolveLocalizedTitle(reward, isPremium = false, shardsLabel = s.shardsLabel),
                rewardType = reward.freeType,
                cardId = reward.freeCardId,
                mountId = reward.freeMountId,
                potionTier = reward.freePotionTier,
                isExclusive = reward.freeIsExclusive,
                unlocked = tierReached,
                claimed = reward.freeClaimed,
                accent = ArcaneCyan,
                onClaim = onClaimFree,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("claim_free_${reward.tierLevel}")
            )

            RewardTrackCell(
                trackLabel = s.passTrackPremium,
                rewardTitle = resolveLocalizedTitle(reward, isPremium = true, shardsLabel = s.shardsLabel),
                rewardType = reward.premiumType,
                cardId = reward.premiumCardId,
                mountId = reward.premiumMountId,
                potionTier = reward.premiumPotionTier,
                isExclusive = reward.premiumIsExclusive,
                unlocked = tierReached && hasPremium,
                claimed = reward.premiumClaimed,
                accent = SolarGold,
                onClaim = onClaimPremium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("claim_premium_${reward.tierLevel}")
            )
        }
    }
}

@Composable
private fun GamePassTierRow(
    reward: GamePassReward,
    playerXp: Int,
    passTier: PassTier,
    onClaimFree: () -> Unit,
    onClaimPremium: () -> Unit
) {
    val s = LocalAppStrings.current
    val tierReached = playerXp >= reward.xpRequired
    val missingXp = (reward.xpRequired - playerXp).coerceAtLeast(0)
    val hasPremium = passTier != PassTier.GRATUIT

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ObsidianCard,
        border = BorderStroke(1.2.dp, if (tierReached) SolarGold.copy(alpha = 0.7f) else ObsidianBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.passTierLabel(reward.tierLevel),
                    fontSize = 17.sp,
                    color = if (tierReached) SolarGold else FrostWhite,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = if (tierReached) "${reward.xpRequired} XP · Débloqué" else "${reward.xpRequired} XP (Manque $missingXp XP)",
                    fontSize = 13.sp,
                    color = if (tierReached) EarthColor else ArcaneCyan,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RewardTrackCell(
                    trackLabel = s.passTrackFree,
                    rewardTitle = resolveLocalizedTitle(reward, isPremium = false, shardsLabel = s.shardsLabel),
                    rewardType = reward.freeType,
                    cardId = reward.freeCardId,
                    mountId = reward.freeMountId,
                    potionTier = reward.freePotionTier,
                    isExclusive = reward.freeIsExclusive,
                    unlocked = tierReached,
                    claimed = reward.freeClaimed,
                    accent = ArcaneCyan,
                    onClaim = onClaimFree,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("claim_free_${reward.tierLevel}")
                )
                RewardTrackCell(
                    trackLabel = s.passTrackPremium,
                    rewardTitle = resolveLocalizedTitle(reward, isPremium = true, shardsLabel = s.shardsLabel),
                    rewardType = reward.premiumType,
                    cardId = reward.premiumCardId,
                    mountId = reward.premiumMountId,
                    potionTier = reward.premiumPotionTier,
                    isExclusive = reward.premiumIsExclusive,
                    unlocked = tierReached && hasPremium,
                    claimed = reward.premiumClaimed,
                    accent = SolarGold,
                    onClaim = onClaimPremium,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("claim_premium_${reward.tierLevel}")
                )
            }
        }
    }
}

private fun resolveLocalizedTitle(
    reward: GamePassReward,
    isPremium: Boolean,
    shardsLabel: String
): String {
    val type = if (isPremium) reward.premiumType else reward.freeType
    val shards = if (isPremium) reward.premiumShards else reward.freeShards
    val cardId = if (isPremium) reward.premiumCardId else reward.freeCardId
    val fallback = if (isPremium) reward.premiumTitle else reward.freeTitle
    return when (type) {
        RewardType.SHARDS -> "$shards $shardsLabel"
        RewardType.CARD -> cardId?.let { SeedCatalog.cardById(it)?.name } ?: fallback
        else -> fallback
    }
}

@Composable
private fun RewardTrackCell(
    trackLabel: String,
    rewardTitle: String,
    rewardType: RewardType,
    cardId: String?,
    mountId: String?,
    potionTier: PotionTier?,
    isExclusive: Boolean,
    unlocked: Boolean,
    claimed: Boolean,
    accent: Color,
    onClaim: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ObsidianElevated,
        border = BorderStroke(1.2.dp, if (unlocked && !claimed) accent else ObsidianBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = trackLabel,
                    fontSize = 12.sp,
                    color = accent,
                    fontWeight = FontWeight.ExtraBold
                )
                if (isExclusive) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ArcaneViolet.copy(alpha = 0.24f),
                        border = BorderStroke(1.dp, ArcaneViolet)
                    ) {
                        Text(
                            text = "EXCLUSIF S1",
                            fontSize = 10.sp,
                            color = FrostWhite,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                RewardItemIconPreview(
                    rewardType = rewardType,
                    cardId = cardId,
                    mountId = mountId,
                    potionTier = potionTier,
                    accent = accent
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = rewardTitle,
                    fontSize = 15.sp,
                    lineHeight = 19.sp,
                    color = FrostWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(10.dp))
            when {
                claimed -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EarthColor, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = s.passClaimed,
                            fontSize = 13.sp,
                            color = EarthColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                unlocked -> {
                    Button(
                        onClick = onClaim,
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = ObsidianAbyss),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = s.passClaimBtn.uppercase(),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                else -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = MistSlate, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = s.passLocked,
                            fontSize = 13.sp,
                            color = MistSlate,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RewardItemIconPreview(
    rewardType: RewardType,
    cardId: String?,
    mountId: String?,
    potionTier: PotionTier?,
    accent: Color
) {
    when (rewardType) {
        RewardType.CARD -> {
            val seed = cardId?.let { SeedCatalog.cardById(it) }
            if (seed != null) {
                Image(
                    painter = painterResource(id = artDrawableRes(seed.artKey)),
                    contentDescription = seed.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.2.dp, accent, RoundedCornerShape(10.dp))
                )
            }
        }
        RewardType.MOUNT -> {
            val mount = mountId?.let { RpgCatalog.mountById(it) }
            if (mount != null) {
                MountVisualBadge(mount = mount, size = 46.dp)
            }
        }
        RewardType.POTION_BUNDLE -> {
            val pColor = potionTier?.let { Color(it.colorHex) } ?: accent
            Surface(
                shape = CircleShape,
                color = pColor.copy(alpha = 0.2f),
                border = BorderStroke(1.4.dp, pColor),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Science, contentDescription = null, tint = pColor, modifier = Modifier.size(22.dp))
                }
            }
        }
        RewardType.EXCLUSIVE_TITLE -> {
            Surface(
                shape = CircleShape,
                color = SolarGold.copy(alpha = 0.2f),
                border = BorderStroke(1.4.dp, SolarGold),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = SolarGold, modifier = Modifier.size(22.dp))
                }
            }
        }
        RewardType.SHARDS -> {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.18f),
                border = BorderStroke(1.4.dp, accent),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}
