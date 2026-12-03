package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.TextButton
import com.example.data.PlayerCosmetics
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.model.ElementType
import com.example.model.MatchRecord
import com.example.model.MonsterCard
import com.example.model.RpgInventoryState
import com.example.ui.components.MonsterCardTile
import com.example.ui.components.ObjectMenuTab
import com.example.ui.components.PlayerAvatarPortrait
import com.example.ui.components.ProfileEditDialog
import com.example.ui.components.arenaAccentColor
import com.example.ui.components.arenaDrawableRes
import com.example.ui.components.elementColor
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

import com.example.ui.ScreenOrientationMode

@Composable
fun ArenaHomeScreen(
    data: HomeDashboardData,
    matchHistory: List<MatchRecord>,
    cosmetics: PlayerCosmetics,
    rpgState: RpgInventoryState = RpgInventoryState(),
    isOfflineMode: Boolean,
    soundEnabled: Boolean,
    currentLanguage: AppLanguage,
    orientationMode: ScreenOrientationMode = ScreenOrientationMode.AUTO,
    onCycleOrientation: () -> Unit = {},
    onChangeLanguage: (AppLanguage) -> Unit,
    onToggleSound: () -> Unit,
    onReplayIntro: () -> Unit,
    onStartAiBattle: () -> Unit,
    onOpenAdventure: () -> Unit,
    onOpenObjectMenu: (ObjectMenuTab) -> Unit = {},
    onOpenMultiplayer: () -> Unit,
    onOpenCommunity: () -> Unit,
    onOpenGamePass: () -> Unit,
    onOpenAvatarStudio: () -> Unit,
    onOpenFullHistory: () -> Unit,
    onConnectGoogle: () -> Unit,
    onSelectCard: (MonsterCard) -> Unit,
    onUpdateProfile: (String, ElementType) -> Unit,
    onSignOut: () -> Unit
) {
    val s = LocalAppStrings.current
    var showProfileDialog by remember { mutableStateOf(false) }
    var showLanguageMenu by remember { mutableStateOf(false) }
    val profile = data.profile
    val currentLevel = profile.currentPassLevel
    val nextXpTarget = data.passRewards.firstOrNull { it.tierLevel == (currentLevel + 1).coerceAtMost(12) }?.xpRequired ?: 1800
    val progressFraction = (profile.xp.toFloat() / nextXpTarget.coerceAtLeast(1)).coerceIn(0f, 1f)

    if (showProfileDialog) {
        ProfileEditDialog(
            initialName = profile.playerName,
            initialElement = profile.avatarElement,
            currentLanguage = currentLanguage,
            onChangeLanguage = onChangeLanguage,
            onDismiss = { showProfileDialog = false },
            onSave = { newName, elem ->
                onUpdateProfile(newName, elem)
                showProfileDialog = false
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header with Player Stats, Language Switcher & Sign Out
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showProfileDialog = true }
                ) {
                    PlayerAvatarPortrait(
                        avatarId = cosmetics.avatarPreset.id,
                        frameStyle = cosmetics.frameStyle,
                        size = 52.dp,
                        isActiveTurn = true,
                        modifier = Modifier.clickable { onOpenAvatarStudio() }
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = profile.playerName,
                                style = MaterialTheme.typography.titleMedium,
                                color = FrostWhite
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = s.profileTitle,
                                tint = MistSlate,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = "${cosmetics.titleTag} · ${s.arenaWinsSummary(profile.wins, profile.winRatePercent)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistSlate
                        )
                        if (isOfflineMode) {
                            Spacer(Modifier.height(3.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = ArcaneCyan.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, ArcaneCyan.copy(alpha = 0.6f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.WifiOff, contentDescription = null, tint = ArcaneCyan, modifier = Modifier.size(10.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text(
                                            text = s.offlineBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ArcaneCyan
                                        )
                                    }
                                }
                                Text(
                                    text = s.connectGoogleBtn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SolarGold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable { onConnectGoogle() }
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = s.shardsLabel,
                                tint = SolarGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "${profile.shards}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SolarGold
                            )
                        }
                    }
                    Spacer(Modifier.width(4.dp))
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Logout",
                            tint = MistSlate
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Quick Utility Strip: Language + Sound Effects + Replay Intro
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Surface(
                        onClick = { showLanguageMenu = true },
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, ArcaneCyan.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("home_language_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = s.languageLabel,
                                tint = ArcaneCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = currentLanguage.shortCode,
                                style = MaterialTheme.typography.labelMedium,
                                color = ArcaneCyan
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = showLanguageMenu,
                        onDismissRequest = { showLanguageMenu = false },
                        containerColor = ObsidianCard
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${lang.shortCode} · ${lang.nativeName}",
                                        color = if (lang == currentLanguage) SolarGold else FrostWhite
                                    )
                                },
                                onClick = {
                                    onChangeLanguage(lang)
                                    showLanguageMenu = false
                                }
                            )
                        }
                    }
                }

                Surface(
                    onClick = onToggleSound,
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianCard,
                    border = BorderStroke(
                        1.dp,
                        if (soundEnabled) EarthColor.copy(alpha = 0.7f) else MistSlate.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("toggle_sound_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = if (soundEnabled) s.soundOnLabel else s.soundOffLabel,
                            tint = if (soundEnabled) EarthColor else MistSlate,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (soundEnabled) s.soundOnLabel else s.soundOffLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (soundEnabled) EarthColor else MistSlate
                        )
                    }
                }

                Surface(
                    onClick = onCycleOrientation,
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, ArcaneCyan.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("arena_orientation_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ScreenRotation,
                            contentDescription = "Rotation Portrait / Paysage",
                            tint = ArcaneCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = orientationMode.labelFr,
                            style = MaterialTheme.typography.labelMedium,
                            color = ArcaneCyan
                        )
                    }
                }

                Surface(
                    onClick = onReplayIntro,
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("replay_intro_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = s.replayIntroLabel,
                            tint = SolarGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = s.replayIntroLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = SolarGold
                        )
                    }
                }
            }
        }

        // Hero Coliseum Card with Realistic Arena & Avatar Studio Trigger
        item {
            val arenaAccent = arenaAccentColor(cosmetics.arenaTheme)
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ObsidianCard,
                border = BorderStroke(1.dp, arenaAccent.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = arenaDrawableRes(cosmetics.arenaTheme)),
                        contentDescription = s.arenaName(cosmetics.arenaTheme),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(265.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(265.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        ObsidianAbyss.copy(alpha = 0.2f),
                                        ObsidianAbyss.copy(alpha = 0.85f),
                                        ObsidianAbyss
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianAbyss.copy(alpha = 0.82f),
                            border = BorderStroke(1.dp, arenaAccent.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = s.arenaName(cosmetics.arenaTheme),
                                style = MaterialTheme.typography.labelSmall,
                                color = arenaAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Surface(
                            onClick = onOpenAvatarStudio,
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianAbyss.copy(alpha = 0.86f),
                            border = BorderStroke(1.dp, SolarGold),
                            modifier = Modifier.testTag("open_avatar_studio_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Brush, contentDescription = null, tint = SolarGold, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = s.customizeAvatarBtn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SolarGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp)
                    ) {
                        Text(
                            text = s.arenaColiseumTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            color = SolarGold
                        )
                        Text(
                            text = s.arenaColiseumSub,
                            style = MaterialTheme.typography.bodyMedium,
                            color = FrostWhite
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onStartAiBattle,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SolarGold,
                                    contentColor = ObsidianAbyss
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("start_ai_battle_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(s.arenaDuelAi, style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = onOpenMultiplayer,
                                border = BorderStroke(1.5.dp, ArcaneCyan),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("open_multiplayer_button")
                            ) {
                                Icon(Icons.Rounded.Groups, contentDescription = null, tint = ArcaneCyan, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(s.arenaMultiplayer, color = ArcaneCyan, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = onOpenAdventure,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EarthColor,
                                contentColor = ObsidianAbyss
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_adventure_button")
                        ) {
                            Icon(Icons.Rounded.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = s.adventureTitle,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onOpenObjectMenu(ObjectMenuTab.POTIONS) },
                                border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.75f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_object_menu_button")
                            ) {
                                Icon(Icons.Rounded.Backpack, contentDescription = null, tint = SolarGold, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "Objet (${rpgState.totalPotions})",
                                    color = SolarGold,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedButton(
                                onClick = { onOpenObjectMenu(ObjectMenuTab.QUESTS) },
                                border = BorderStroke(1.dp, ArcaneCyan.copy(alpha = 0.75f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_quests_button")
                            ) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ArcaneCyan, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "Quêtes · ${rpgState.unlockedNpcCardIds.size}/15 PNJ",
                                    color = ArcaneCyan,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Game Pass Banner Card
        item {
            Surface(
                onClick = onOpenGamePass,
                shape = RoundedCornerShape(18.dp),
                color = ObsidianCard,
                border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_game_pass_banner")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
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
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = s.arenaPassLevel(currentLevel),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = FrostWhite
                                )
                                Text(
                                    text = s.passTierName(profile.passTier),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SolarGold
                                )
                            }
                        }
                        Text(
                            text = "${profile.xp} XP",
                            style = MaterialTheme.typography.labelMedium,
                            color = ArcaneCyan
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        color = SolarGold,
                        trackColor = ObsidianElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
            }
        }

        // Player Level & Card-Gate Progression Card (3 cards Lv.10/20/30/40 -> Player Lv.5/10/15/20)
        item {
            val lp = data.levelProgress
            val gateFraction = (lp.qualifyingCardsCount.toFloat() / lp.requiredCardsCount.coerceAtLeast(1)).coerceIn(0f, 1f)
            val gateAccent = when {
                lp.isGuildsUnlocked -> EarthColor
                lp.isBlockedByCardGate -> CrimsonPyro
                else -> ArcaneCyan
            }
            Surface(
                onClick = onOpenCommunity,
                shape = RoundedCornerShape(18.dp),
                color = ObsidianCard,
                border = BorderStroke(1.dp, gateAccent.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("player_level_gate_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = gateAccent,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = s.playerLevelLabel(lp.currentLevel),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = FrostWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (lp.isBlockedByCardGate) {
                                        s.playerGateBlocked(
                                            lp.nextGateLevel,
                                            lp.qualifyingCardsCount,
                                            lp.requiredCardsCount,
                                            lp.requiredCardLevelForGate
                                        )
                                    } else {
                                        s.playerGateReady(
                                            lp.nextGateLevel,
                                            lp.qualifyingCardsCount,
                                            lp.requiredCardsCount,
                                            lp.requiredCardLevelForGate
                                        )
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = gateAccent
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = gateAccent.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, gateAccent.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (lp.isGuildsUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = gateAccent,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Nv.20",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = gateAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { gateFraction },
                        color = gateAccent,
                        trackColor = ObsidianElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (lp.isGuildsUnlocked) s.playerGuildUnlocked else s.playerGuildLockedHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MistSlate
                    )
                }
            }
        }

        // Active 6-Card Deck Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.arenaActiveDeck(data.deck.size),
                    style = MaterialTheme.typography.titleMedium,
                    color = FrostWhite
                )
                Text(
                    text = s.arenaTapInspect,
                    style = MaterialTheme.typography.bodySmall,
                    color = MistSlate
                )
            }
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(data.deck, key = { it.id }) { card ->
                    MonsterCardTile(
                        card = card,
                        onClick = { onSelectCard(card) },
                        modifier = Modifier.width(138.dp)
                    )
                }
            }
        }

        // Match History
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.History, contentDescription = null, tint = ArcaneCyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = s.arenaRecentDuels,
                        style = MaterialTheme.typography.titleMedium,
                        color = FrostWhite
                    )
                }
                TextButton(
                    onClick = onOpenFullHistory,
                    modifier = Modifier.testTag("open_full_history_button")
                ) {
                    Text(s.historyButton, color = ArcaneCyan, style = MaterialTheme.typography.labelMedium)
                }
            }
            Spacer(Modifier.height(4.dp))
            if (matchHistory.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianCard,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = s.arenaNoDuels,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistSlate,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        items(matchHistory.take(5), key = { "${it.timestamp}_${it.opponentName}" }) { match ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ObsidianCard,
                border = BorderStroke(1.dp, ObsidianBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (match.won) s.arenaVictoryVs(match.opponentName) else s.arenaDefeatVs(match.opponentName),
                            style = MaterialTheme.typography.titleSmall,
                            color = if (match.won) EarthColor else CrimsonPyro,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${match.modeLabel} · ${s.arenaTurns(match.turns)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistSlate
                        )
                    }
                    Text(
                        text = "+${match.xpEarned} XP  +${match.shardsEarned} ✦",
                        style = MaterialTheme.typography.labelMedium,
                        color = SolarGold
                    )
                }
            }
        }
    }
}
