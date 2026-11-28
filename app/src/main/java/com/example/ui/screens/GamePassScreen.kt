package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.SeedCatalog
import com.example.i18n.LocalAppStrings
import com.example.model.GamePassReward
import com.example.model.PassTier
import com.example.model.RewardType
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

@Composable
fun GamePassScreen(
    data: HomeDashboardData,
    onUpgradePass: (PassTier) -> Unit,
    onClaimReward: (Int, Boolean) -> Unit
) {
    val s = LocalAppStrings.current
    val profile = data.profile
    val currentLevel = profile.currentPassLevel
    val currentTier = profile.passTier

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = s.passTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = SolarGold
                )
                Text(
                    text = s.passSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistSlate
                )
            }
        }

        item {
            val nextLevelXp = data.passRewards.firstOrNull { it.tierLevel == (currentLevel + 1).coerceAtMost(12) }?.xpRequired ?: 1800
            val progress = (profile.xp.toFloat() / nextLevelXp.coerceAtLeast(1)).coerceIn(0f, 1f)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ObsidianCard,
                border = BorderStroke(1.5.dp, SolarGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.MilitaryTech,
                                contentDescription = null,
                                tint = SolarGold,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = s.passTierOf12(currentLevel),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = FrostWhite
                                )
                                Text(
                                    text = s.passStatusLabel(s.passTierName(currentTier)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SolarGold
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${profile.xp} XP",
                                style = MaterialTheme.typography.titleMedium,
                                color = ArcaneCyan
                            )
                            Text(
                                text = "${profile.shards} ${s.shardsLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SolarGold
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        color = SolarGold,
                        trackColor = ObsidianElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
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

        item {
            Text(
                text = s.passRewardsHeading,
                style = MaterialTheme.typography.titleMedium,
                color = FrostWhite
            )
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
        border = BorderStroke(if (isUnlocked) 2.dp else 1.dp, if (isUnlocked) EarthColor else accent),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = s.passTierName(tier),
                    style = MaterialTheme.typography.titleSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = s.passTierDesc(tier),
                style = MaterialTheme.typography.bodySmall,
                color = MistSlate,
                minLines = 3
            )
            Spacer(Modifier.height(10.dp))
            if (isUnlocked) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EarthColor.copy(alpha = 0.2f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = s.passActiveBadge,
                        style = MaterialTheme.typography.labelMedium,
                        color = EarthColor,
                        modifier = Modifier.padding(vertical = 10.dp),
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
                        .height(48.dp)
                        .testTag("activate_pass_${tier.name.lowercase()}")
                ) {
                    Text("$cost ✦", style = MaterialTheme.typography.labelLarge)
                }
            }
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
    val hasPremium = passTier != PassTier.GRATUIT

    val freeLocalizedTitle = if (reward.freeType == RewardType.SHARDS) {
        "${reward.freeShards} ${s.shardsLabel}"
    } else {
        reward.freeCardId?.let { SeedCatalog.cardById(it)?.name } ?: reward.freeTitle
    }
    val premiumLocalizedTitle = if (reward.premiumType == RewardType.SHARDS) {
        "${reward.premiumShards} ${s.shardsLabel}"
    } else {
        reward.premiumCardId?.let { SeedCatalog.cardById(it)?.name } ?: reward.premiumTitle
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, if (tierReached) SolarGold.copy(alpha = 0.65f) else ObsidianBorder),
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
                    style = MaterialTheme.typography.titleSmall,
                    color = if (tierReached) SolarGold else FrostWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = s.passXpRequired(reward.xpRequired),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (tierReached) EarthColor else MistSlate
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RewardTrackCell(
                    trackLabel = s.passTrackFree,
                    rewardTitle = freeLocalizedTitle,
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
                    rewardTitle = premiumLocalizedTitle,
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

@Composable
private fun RewardTrackCell(
    trackLabel: String,
    rewardTitle: String,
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
        border = BorderStroke(1.dp, if (unlocked && !claimed) accent else Color.Transparent),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = trackLabel,
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = rewardTitle,
                style = MaterialTheme.typography.bodyMedium,
                color = FrostWhite,
                fontWeight = FontWeight.Medium,
                minLines = 2
            )
            Spacer(Modifier.height(8.dp))
            when {
                claimed -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EarthColor, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(s.passClaimed, style = MaterialTheme.typography.labelSmall, color = EarthColor)
                    }
                }
                unlocked -> {
                    Button(
                        onClick = onClaim,
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = ObsidianAbyss),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(s.passClaimBtn, style = MaterialTheme.typography.labelSmall)
                    }
                }
                else -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = MistSlate, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(s.passLocked, style = MaterialTheme.typography.labelSmall, color = MistSlate)
                    }
                }
            }
        }
    }
}
