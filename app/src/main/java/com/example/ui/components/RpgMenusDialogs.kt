package com.example.ui.components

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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.geometry.Size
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
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.AdventureCitySpec
import com.example.model.AdventureQuest
import com.example.model.AdventureWorldCatalog
import com.example.model.AvatarFrameStyle
import com.example.model.CityHouseSpec
import com.example.model.HeroFacing
import com.example.model.MonsterCard
import com.example.model.MountCard
import com.example.model.PotionTier
import com.example.model.RpgCatalog
import com.example.model.RpgInventoryState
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

enum class ObjectMenuTab(val labelFr: String) {
    POTIONS("Potions"),
    MOUNTS("Montures"),
    NPC_CARDS("PNJ"),
    QUESTS("Quêtes")
}

@Composable
fun MountVisualBadge(
    mount: MountCard,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val primary = Color(mount.primaryHex)
    val accent = Color(mount.accentHex)
    Canvas(modifier = modifier.size(width = size, height = size * 0.52f)) {
        val w = this.size.width
        val h = this.size.height
        // Ground aura under mount hooves/wings
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = 0.72f), accent.copy(alpha = 0.25f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.65f),
                radius = w * 0.55f
            ),
            topLeft = Offset(0f, h * 0.28f),
            size = Size(w, h * 0.68f)
        )
        // Stylized Mount Silhouette (winged/horned beast crest)
        val bodyPath = Path().apply {
            moveTo(w * 0.14f, h * 0.62f)
            quadraticTo(w * 0.30f, h * 0.18f, w * 0.52f, h * 0.36f)
            lineTo(w * 0.76f, h * 0.20f)
            quadraticTo(w * 0.88f, h * 0.42f, w * 0.82f, h * 0.66f)
            lineTo(w * 0.64f, h * 0.78f)
            lineTo(w * 0.32f, h * 0.78f)
            close()
        }
        drawPath(bodyPath, color = primary.copy(alpha = 0.92f))
        drawPath(bodyPath, color = accent, style = Stroke(width = 2.2f))
        drawCircle(color = Color.White, radius = w * 0.045f, center = Offset(w * 0.72f, h * 0.40f))
    }
}

@Composable
fun ObjectMenuDialog(
    initialTab: ObjectMenuTab = ObjectMenuTab.POTIONS,
    rpgState: RpgInventoryState,
    playerShards: Int,
    deckCards: List<MonsterCard>,
    clearedCitiesCount: Int,
    onUsePotionOutside: (PotionTier) -> Unit,
    onEquipMount: (String) -> Unit,
    onOpenShop: () -> Unit,
    onOpenHealCenter: () -> Unit,
    onClaimQuest: (AdventureQuest) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ObsidianCard,
            border = BorderStroke(1.5.dp, SolarGold.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("object_menu_dialog")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Backpack, contentDescription = null, tint = SolarGold, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "MENU OBJET & SAC",
                                style = MaterialTheme.typography.titleMedium,
                                color = SolarGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$playerShards ✦ · ${rpgState.totalPotions} Potions · ${rpgState.ownedMountIds.size}/6 Montures",
                                style = MaterialTheme.typography.labelSmall,
                                color = MistSlate
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Fermer", tint = MistSlate)
                    }
                }

                Spacer(Modifier.height(8.dp))

                // 4 Category Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ObjectMenuTab.entries.forEach { tab ->
                        val active = selectedTab == tab
                        val badgeCount = when (tab) {
                            ObjectMenuTab.POTIONS -> rpgState.totalPotions
                            ObjectMenuTab.MOUNTS -> rpgState.ownedMountIds.size
                            ObjectMenuTab.NPC_CARDS -> rpgState.unlockedNpcCardIds.size
                            ObjectMenuTab.QUESTS -> rpgState.activeQuests.count { q ->
                                q.id !in rpgState.claimedQuestIds &&
                                    rpgState.questProgress(q, clearedCitiesCount) >= q.targetCount
                            }
                        }
                        Surface(
                            onClick = { selectedTab = tab },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) SolarGold else ObsidianElevated,
                            border = BorderStroke(1.dp, if (active) SolarGold else ObsidianBorder),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("obj_tab_${tab.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = tab.labelFr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) ObsidianAbyss else FrostWhite,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (tab == ObjectMenuTab.QUESTS && badgeCount > 0) "$badgeCount prête(s)" else "$badgeCount",
                                    fontSize = 9.sp,
                                    color = if (active) ObsidianAbyss else ArcaneCyan,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                when (selectedTab) {
                    ObjectMenuTab.POTIONS -> {
                        val injuredCount = rpgState.injuredCardIds.size
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (injuredCount > 0) CrimsonPyro.copy(alpha = 0.14f) else EarthColor.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, if (injuredCount > 0) CrimsonPyro else EarthColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (injuredCount > 0) "$injuredCount carte(s) blessée(s)" else "Équipe en pleine forme",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (injuredCount > 0) CrimsonPyro else EarthColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (injuredCount > 0) "Utilisez une potion ou allez au Centre de Soins." else "Les potions servent aussi en duel (+PV Héros).",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MistSlate
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        onDismiss()
                                        onOpenHealCenter()
                                    },
                                    border = BorderStroke(1.dp, EarthColor),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Text("Centre", fontSize = 11.sp, color = EarthColor)
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .heightIn(max = 320.dp)
                        ) {
                            items(PotionTier.entries, key = { it.id }) { tier ->
                                val count = rpgState.potionCount(tier)
                                val pColor = Color(tier.colorHex)
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = ObsidianElevated,
                                    border = BorderStroke(1.dp, pColor.copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = pColor.copy(alpha = 0.18f),
                                            border = BorderStroke(1.5.dp, pColor),
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Rounded.Science, contentDescription = tier.labelFr, tint = pColor, modifier = Modifier.size(22.dp))
                                            }
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = tier.labelFr,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = FrostWhite,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Surface(shape = RoundedCornerShape(6.dp), color = pColor.copy(alpha = 0.2f)) {
                                                    Text(
                                                        text = "x$count",
                                                        fontSize = 10.sp,
                                                        color = pColor,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = tier.descriptionFr,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MistSlate
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Button(
                                            onClick = { onUsePotionOutside(tier) },
                                            enabled = count > 0 && injuredCount > 0,
                                            colors = ButtonDefaults.buttonColors(containerColor = pColor, contentColor = ObsidianAbyss),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.height(36.dp)
                                        ) {
                                            Text("Soigner", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                            item {
                                Button(
                                    onClick = {
                                        onDismiss()
                                        onOpenShop()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SolarGold, contentColor = ObsidianAbyss),
                                    modifier = Modifier.fillMaxWidth().height(44.dp)
                                ) {
                                    Icon(Icons.Rounded.Storefront, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Acheter des Potions au Magasin", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    ObjectMenuTab.MOUNTS -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .heightIn(max = 360.dp)
                        ) {
                            items(RpgCatalog.mountCards, key = { it.id }) { mount ->
                                val owned = mount.id in rpgState.ownedMountIds
                                val equipped = rpgState.equippedMountId == mount.id
                                val tierColor = Color(mount.tier.colorHex)
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (equipped) tierColor.copy(alpha = 0.14f) else ObsidianElevated,
                                    border = BorderStroke(
                                        width = if (equipped) 2.dp else 1.dp,
                                        color = if (equipped) tierColor else if (owned) tierColor.copy(alpha = 0.5f) else ObsidianBorder
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        MountVisualBadge(mount = mount, size = 48.dp)
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = mount.name,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = FrostWhite,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Surface(shape = RoundedCornerShape(6.dp), color = tierColor.copy(alpha = 0.22f)) {
                                                    Text(
                                                        text = mount.tier.labelFr,
                                                        fontSize = 9.sp,
                                                        color = tierColor,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "${mount.bonusLabelFr} · ${mount.title}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ArcaneCyan
                                            )
                                            Text(
                                                text = mount.lore,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MistSlate,
                                                maxLines = 2
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        if (owned) {
                                            Button(
                                                onClick = { onEquipMount(mount.id) },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (equipped) EarthColor else tierColor,
                                                    contentColor = ObsidianAbyss
                                                ),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                modifier = Modifier.height(44.dp)
                                            ) {
                                                Text(if (equipped) "Équipée" else "Équiper", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                                            }
                                        } else if (mount.isPassExclusive) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = ObsidianCard,
                                                border = BorderStroke(1.dp, tierColor)
                                            ) {
                                                Text(
                                                    text = "Pass S1",
                                                    fontSize = 12.sp,
                                                    color = tierColor,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                                )
                                            }
                                        } else {
                                            OutlinedButton(
                                                onClick = {
                                                    onDismiss()
                                                    onOpenShop()
                                                },
                                                border = BorderStroke(1.2.dp, SolarGold),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                modifier = Modifier.height(44.dp)
                                            ) {
                                                Text("${mount.priceShards} ✦", fontSize = 13.sp, color = SolarGold, fontWeight = FontWeight.ExtraBold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    ObjectMenuTab.NPC_CARDS -> {
                        val collected = rpgState.unlockedNpcCardIds.size
                        LinearProgressIndicator(
                            progress = { (collected / 15f).coerceIn(0f, 1f) },
                            color = ArcaneCyan,
                            trackColor = ObsidianElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Cartes de PNJ collectées : $collected/15 (parlez aux PNJ dans les villes)",
                            style = MaterialTheme.typography.labelSmall,
                            color = ArcaneCyan
                        )
                        Spacer(Modifier.height(8.dp))

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .heightIn(max = 330.dp)
                        ) {
                            items(RpgCatalog.npcCards, key = { it.id }) { npc ->
                                val unlocked = npc.id in rpgState.unlockedNpcCardIds
                                val citySpec = AdventureWorldCatalog.cityById(npc.cityId.id)
                                val tierColor = Color(npc.tier.colorHex)
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (unlocked) ObsidianElevated else ObsidianAbyss.copy(alpha = 0.7f),
                                    border = BorderStroke(1.dp, if (unlocked) tierColor.copy(alpha = 0.7f) else ObsidianBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (unlocked) {
                                            PlayerAvatarPortrait(
                                                avatarId = npc.avatarId,
                                                frameStyle = AvatarFrameStyle.SOLAR_CROWN,
                                                size = 42.dp
                                            )
                                        } else {
                                            Surface(
                                                shape = CircleShape,
                                                color = ObsidianCard,
                                                border = BorderStroke(1.dp, ObsidianBorder),
                                                modifier = Modifier.size(42.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = MistSlate, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = if (unlocked) npc.name else "PNJ de ${citySpec.name}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = if (unlocked) FrostWhite else MistSlate,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Surface(shape = RoundedCornerShape(6.dp), color = tierColor.copy(alpha = 0.18f)) {
                                                    Text(
                                                        text = "${citySpec.cityId.orderIndex}. ${citySpec.name}",
                                                        fontSize = 9.sp,
                                                        color = tierColor,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = if (unlocked) "${npc.roleFr} · ${npc.passivePerkFr}" else "Parlez à l'Érudit ou au Marchand à ${citySpec.name}.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (unlocked) ArcaneCyan else MistSlate
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    ObjectMenuTab.QUESTS -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .heightIn(max = 360.dp)
                        ) {
                            items(rpgState.activeQuests, key = { it.id }) { quest ->
                                val progress = rpgState.questProgress(quest, clearedCitiesCount).coerceAtMost(quest.targetCount)
                                val claimed = quest.id in rpgState.claimedQuestIds
                                val completed = progress >= quest.targetCount
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (completed && !claimed) SolarGold.copy(alpha = 0.12f) else ObsidianElevated,
                                    border = BorderStroke(
                                        width = if (completed && !claimed) 1.5.dp else 1.dp,
                                        color = when {
                                            claimed -> EarthColor.copy(alpha = 0.55f)
                                            completed -> SolarGold
                                            else -> ObsidianBorder
                                        }
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "[${quest.category.labelFr}] ${quest.titleFr}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = FrostWhite,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = quest.descriptionFr,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MistSlate
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            if (claimed) {
                                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Réclamée", tint = EarthColor)
                                            } else if (completed) {
                                                Button(
                                                    onClick = { onClaimQuest(quest) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = SolarGold, contentColor = ObsidianAbyss),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    modifier = Modifier.height(36.dp)
                                                ) {
                                                    Text("Réclamer", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            } else {
                                                Text(
                                                    text = "$progress/${quest.targetCount}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = ArcaneCyan,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        LinearProgressIndicator(
                                            progress = { (progress.toFloat() / quest.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                            color = if (claimed) EarthColor else SolarGold,
                                            trackColor = ObsidianAbyss,
                                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(4.dp))
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        val bonusLabel = buildString {
                                            append("+${quest.rewardShards} ✦")
                                            if (quest.rewardXp > 0) {
                                                append("  ·  +${quest.rewardXp} XP")
                                            }
                                            quest.rewardPotionTier?.let { pt ->
                                                append("  ·  +${quest.rewardPotionCount}x ${pt.labelFr}")
                                            }
                                            quest.rewardMountId?.let { mid ->
                                                RpgCatalog.mountById(mid)?.let { m ->
                                                    append("  ·  Monture ${m.name}")
                                                }
                                            }
                                        }
                                        Text(
                                            text = "Récompense : $bonusLabel",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SolarGold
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

@Composable
fun CityShopDialog(
    city: AdventureCitySpec,
    playerShards: Int,
    rpgState: RpgInventoryState,
    onBuyPotion: (PotionTier, Int) -> Unit,
    onBuyMount: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val accent = Color(city.accentHex)
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ObsidianCard,
            border = BorderStroke(1.5.dp, SolarGold.copy(alpha = 0.75f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("city_shop_dialog")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Storefront, contentDescription = null, tint = SolarGold, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "MAGASIN · ${city.name.uppercase()}",
                                style = MaterialTheme.typography.titleMedium,
                                color = SolarGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Solde : $playerShards Éclats ✦",
                                style = MaterialTheme.typography.labelSmall,
                                color = ArcaneCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Fermer", tint = MistSlate)
                    }
                }

                Spacer(Modifier.height(8.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .heightIn(max = 380.dp)
                ) {
                    item {
                        Text(
                            text = "POTIONS DE SOINS (NORMALE · RARE · LÉGENDE)",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    items(PotionTier.entries, key = { it.id }) { tier ->
                        val pColor = Color(tier.colorHex)
                        val owned = rpgState.potionCount(tier)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ObsidianElevated,
                            border = BorderStroke(1.dp, pColor.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = CircleShape,
                                        color = pColor.copy(alpha = 0.18f),
                                        border = BorderStroke(1.5.dp, pColor),
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.Science, contentDescription = null, tint = pColor, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${tier.labelFr} (${tier.rarityLabelFr}) · Sac: x$owned",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = FrostWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = tier.descriptionFr,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MistSlate
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onBuyPotion(tier, 1) },
                                        enabled = playerShards >= tier.priceShards,
                                        colors = ButtonDefaults.buttonColors(containerColor = pColor, contentColor = ObsidianAbyss),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.weight(1f).height(36.dp)
                                    ) {
                                        Text("x1 · ${tier.priceShards} ✦", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { onBuyPotion(tier, 3) },
                                        enabled = playerShards >= tier.priceShards * 3,
                                        border = BorderStroke(1.dp, pColor),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.weight(1f).height(36.dp)
                                    ) {
                                        Text("x3 · ${tier.priceShards * 3} ✦", fontSize = 11.sp, color = pColor, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "CARTES MONTURES (VITESSE 3D)",
                            style = MaterialTheme.typography.labelMedium,
                            color = SolarGold,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    items(RpgCatalog.mountCards, key = { it.id }) { mount ->
                        val owned = mount.id in rpgState.ownedMountIds
                        val equipped = rpgState.equippedMountId == mount.id
                        val tierColor = Color(mount.tier.colorHex)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ObsidianElevated,
                            border = BorderStroke(1.dp, tierColor.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MountVisualBadge(mount = mount, size = 44.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${mount.name} (${mount.tier.labelFr})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = FrostWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = mount.bonusLabelFr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ArcaneCyan
                                    )
                                }
                                Button(
                                    onClick = { onBuyMount(mount.id) },
                                    enabled = owned || (!mount.isPassExclusive && playerShards >= mount.priceShards),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (equipped) EarthColor else tierColor,
                                        contentColor = ObsidianAbyss
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.height(44.dp)
                                ) {
                                    Text(
                                        text = when {
                                            equipped -> "Équipée"
                                            owned -> "Équiper"
                                            mount.isPassExclusive -> "Pass S1"
                                            else -> "${mount.priceShards} ✦"
                                        },
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold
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

@Composable
fun HealCenterDialog(
    city: AdventureCitySpec,
    deckCards: List<MonsterCard>,
    rpgState: RpgInventoryState,
    onHealAllAtCenter: () -> Unit,
    onUsePotionOutside: (PotionTier) -> Unit,
    onDismiss: () -> Unit
) {
    val injuredSet = rpgState.injuredCardIds
    val injuredDeckCards = deckCards.filter { it.id in injuredSet }
    val totalInjured = injuredSet.size

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ObsidianCard,
            border = BorderStroke(1.5.dp, EarthColor.copy(alpha = 0.8f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("heal_center_dialog")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocalHospital, contentDescription = null, tint = EarthColor, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "CENTRE DE SOINS · ${city.name.uppercase()}",
                                style = MaterialTheme.typography.titleMedium,
                                color = EarthColor,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (totalInjured > 0) "$totalInjured carte(s) fatiguée(s) après combat" else "Toutes vos chimères sont soignées !",
                                style = MaterialTheme.typography.labelSmall,
                                color = FrostWhite
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Fermer", tint = MistSlate)
                    }
                }

                Spacer(Modifier.height(10.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .heightIn(max = 230.dp)
                ) {
                    items(deckCards, key = { it.id }) { card ->
                        val isInjured = card.id in injuredSet
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isInjured) CrimsonPyro.copy(alpha = 0.14f) else ObsidianElevated,
                            border = BorderStroke(1.dp, if (isInjured) CrimsonPyro else EarthColor.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = artDrawableRes(card.artKey)),
                                    contentDescription = card.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = card.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = FrostWhite,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "ATK ${card.effectiveAttack} · DEF ${card.effectiveDefense}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MistSlate
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isInjured) CrimsonPyro.copy(alpha = 0.25f) else EarthColor.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = if (isInjured) "Blessée" else "100% PV",
                                        fontSize = 10.sp,
                                        color = if (isInjured) CrimsonPyro else EarthColor,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                    if (injuredDeckCards.size < totalInjured) {
                        item {
                            Text(
                                text = "+ ${totalInjured - injuredDeckCards.size} autre(s) carte(s) du Grimoire blessée(s)",
                                style = MaterialTheme.typography.labelSmall,
                                color = CrimsonPyro
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = onHealAllAtCenter,
                    colors = ButtonDefaults.buttonColors(containerColor = EarthColor, contentColor = ObsidianAbyss),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.Healing, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Soigner toutes les cartes (Gratuit)", fontWeight = FontWeight.Bold)
                }

                if (totalInjured > 0 && rpgState.totalPotions > 0) {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PotionTier.entries.forEach { tier ->
                            val cnt = rpgState.potionCount(tier)
                            if (cnt > 0) {
                                OutlinedButton(
                                    onClick = { onUsePotionOutside(tier) },
                                    border = BorderStroke(1.dp, Color(tier.colorHex)),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                    modifier = Modifier.weight(1f).height(36.dp)
                                ) {
                                    Text("${tier.rarityLabelFr} ($cnt)", fontSize = 10.sp, color = Color(tier.colorHex))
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
fun HouseInteriorDialog(
    city: AdventureCitySpec,
    house: CityHouseSpec,
    rpgState: RpgInventoryState,
    clearedCitiesCount: Int,
    onAcceptQuest: (CityHouseSpec) -> Unit,
    onClaimQuest: (AdventureQuest) -> Unit,
    onDismiss: () -> Unit
) {
    val accent = Color(city.accentHex)
    val wallDark = Color(city.groundDarkHex)
    val wallMid = Color(city.groundMidHex)
    val residentAppearance = remember(house.npcAvatarId) { defaultAppearanceForAvatar(house.npcAvatarId) }
    val quest = remember(house.questId) { RpgCatalog.questById(house.questId) }
    val isAccepted = quest != null && (quest.id in rpgState.acceptedHouseQuestIds || quest.id in rpgState.claimedQuestIds)
    val isClaimed = quest != null && quest.id in rpgState.claimedQuestIds
    val progress = quest?.let { rpgState.questProgress(it, clearedCitiesCount).coerceAtMost(it.targetCount) } ?: 0
    val isCompleted = quest != null && progress >= quest.targetCount

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ObsidianCard,
            border = BorderStroke(1.8.dp, Color(0xFFFFB74D).copy(alpha = 0.85f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("house_interior_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(14.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = house.houseTitleFr,
                            tint = Color(0xFFFFB74D),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = house.houseTitleFr,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFFFB74D),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Intérieur de maison · Habitant PNJ",
                                style = MaterialTheme.typography.labelSmall,
                                color = MistSlate
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Sortir", tint = MistSlate)
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Illustrated Cozy House Interior Scene + Resident NPC
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val wallBottom = h * 0.64f

                        // Back interior wall tinted with city palette
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(wallDark, wallMid),
                                startY = 0f,
                                endY = wallBottom
                            ),
                            topLeft = Offset.Zero,
                            size = Size(w, wallBottom)
                        )
                        // Wooden floor planks
                        drawRect(
                            color = Color(0xFF3A2417),
                            topLeft = Offset(0f, wallBottom),
                            size = Size(w, h - wallBottom)
                        )
                        for (row in 1..4) {
                            val fy = wallBottom + (h - wallBottom) * (row / 4f)
                            drawLine(
                                color = Color(0xFF24150D),
                                start = Offset(0f, fy),
                                end = Offset(w, fy),
                                strokeWidth = 1.6f
                            )
                        }

                        // Exposed wooden roof beam
                        drawRect(
                            color = Color(0xFF4F3120),
                            topLeft = Offset(0f, 0f),
                            size = Size(w, h * 0.09f)
                        )

                        // Glowing Window (left) looking out to the city sky
                        drawRect(
                            color = accent.copy(alpha = 0.30f),
                            topLeft = Offset(w * 0.08f, h * 0.16f),
                            size = Size(w * 0.19f, h * 0.30f)
                        )
                        drawRect(
                            color = Color(0xFF5D3A24),
                            topLeft = Offset(w * 0.08f, h * 0.16f),
                            size = Size(w * 0.19f, h * 0.30f),
                            style = Stroke(width = 3f)
                        )

                        // Warm Stone Fireplace & Hearth (right)
                        val fpLeft = w * 0.72f
                        val fpWidth = w * 0.21f
                        drawRect(
                            color = Color(0xFF2F3443),
                            topLeft = Offset(fpLeft, h * 0.18f),
                            size = Size(fpWidth, wallBottom - h * 0.18f)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFFFEA70), Color(0xFFFF6D00), Color.Transparent),
                                center = Offset(fpLeft + fpWidth * 0.5f, wallBottom - h * 0.08f),
                                radius = fpWidth * 0.45f
                            ),
                            radius = fpWidth * 0.45f,
                            center = Offset(fpLeft + fpWidth * 0.5f, wallBottom - h * 0.08f)
                        )

                        // Woven center carpet
                        drawOval(
                            color = accent.copy(alpha = 0.28f),
                            topLeft = Offset(w * 0.26f, h * 0.68f),
                            size = Size(w * 0.48f, h * 0.26f)
                        )
                        drawOval(
                            color = SolarGold.copy(alpha = 0.65f),
                            topLeft = Offset(w * 0.26f, h * 0.68f),
                            size = Size(w * 0.48f, h * 0.26f),
                            style = Stroke(width = 2f)
                        )
                    }

                    // Resident NPC standing inside the house
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp)
                    ) {
                        Character2DSprite(
                            appearance = residentAppearance,
                            facing = HeroFacing.DOWN,
                            isWalking = false,
                            auraColor = Color(0xFFFFB74D),
                            size = 64.dp
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ObsidianAbyss.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, Color(0xFFFFB74D).copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = "${house.npcName} · ${house.npcRoleFr}",
                                style = MaterialTheme.typography.labelSmall,
                                color = FrostWhite,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Resident NPC Speech Bubble
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianElevated,
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "« ${house.greetingFr} »",
                        style = MaterialTheme.typography.bodySmall,
                        color = FrostWhite,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                if (quest != null) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isCompleted && !isClaimed) SolarGold.copy(alpha = 0.14f) else ObsidianElevated,
                        border = BorderStroke(
                            width = 1.4.dp,
                            color = when {
                                isClaimed -> EarthColor
                                isCompleted -> SolarGold
                                isAccepted -> ArcaneCyan
                                else -> Color(0xFFFFB74D)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Quête : ${quest.titleFr}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SolarGold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "$progress/${quest.targetCount}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isCompleted) EarthColor else ArcaneCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = quest.descriptionFr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MistSlate
                            )
                            Spacer(Modifier.height(6.dp))
                            if (isAccepted) {
                                LinearProgressIndicator(
                                    progress = { (progress.toFloat() / quest.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                    color = if (isClaimed) EarthColor else SolarGold,
                                    trackColor = ObsidianAbyss,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                                Spacer(Modifier.height(6.dp))
                            }
                            val rewardText = buildString {
                                append("+${quest.rewardShards} ✦")
                                if (quest.rewardXp > 0) append(" · +${quest.rewardXp} XP")
                                quest.rewardPotionTier?.let { pt ->
                                    append(" · +${quest.rewardPotionCount}x ${pt.labelFr}")
                                }
                            }
                            Text(
                                text = "Récompense : $rewardText",
                                style = MaterialTheme.typography.labelSmall,
                                color = EarthColor,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(10.dp))

                            when {
                                isClaimed -> {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EarthColor, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Quête terminée et récompense réclamée !", style = MaterialTheme.typography.labelMedium, color = EarthColor, fontWeight = FontWeight.Bold)
                                    }
                                }
                                !isAccepted -> {
                                    Button(
                                        onClick = { onAcceptQuest(house) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB74D), contentColor = ObsidianAbyss),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(46.dp)
                                            .testTag("accept_house_quest_button")
                                    ) {
                                        Text("Accepter la Quête", fontWeight = FontWeight.Bold)
                                    }
                                }
                                isCompleted -> {
                                    Button(
                                        onClick = { onClaimQuest(quest) },
                                        colors = ButtonDefaults.buttonColors(containerColor = SolarGold, contentColor = ObsidianAbyss),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(46.dp)
                                            .testTag("claim_house_quest_button")
                                    ) {
                                        Text("Réclamer la Récompense", fontWeight = FontWeight.Bold)
                                    }
                                }
                                else -> {
                                    Text(
                                        text = "Quête suivie dans Menu Objet → Quêtes ($progress/${quest.targetCount}).",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ArcaneCyan
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, MistSlate),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Text("Sortir de la maison", color = FrostWhite, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
