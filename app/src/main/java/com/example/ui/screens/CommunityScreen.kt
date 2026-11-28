package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.i18n.LocalAppStrings
import com.example.model.ElementType
import com.example.model.GuideKind
import com.example.model.GuildGuideInfo
import com.example.model.PlayerLevelProgress
import com.example.model.PublicPlayerInfo
import com.example.ui.components.PlayerAvatarPortrait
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
import com.example.viewmodel.UiState

@Composable
fun CommunityScreen(
    isOfflineMode: Boolean,
    currentUserId: String,
    levelProgress: PlayerLevelProgress,
    publicPlayersState: UiState<List<PublicPlayerInfo>>,
    guildGuidesState: UiState<List<GuildGuideInfo>>,
    onConnectGoogle: () -> Unit,
    onChallengePlayer: (PublicPlayerInfo) -> Unit,
    onCreateGuide: (GuideKind, String, ElementType, String) -> Unit,
    onToggleJoinGuide: (GuildGuideInfo) -> Unit
) {
    val s = LocalAppStrings.current
    var selectedSection by remember { mutableStateOf(0) } // 0 = Search Players, 1 = Guilds & Guides
    var query by remember { mutableStateOf("") }
    var onlyLv20Players by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }

    if (showCreateDialog) {
        CreateGuideOrGuildDialog(
            onDismiss = { showCreateDialog = false },
            onPublish = { kind, title, elem, content ->
                onCreateGuide(kind, title, elem, content)
                showCreateDialog = false
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = s.communityTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = SolarGold
                )
                Text(
                    text = s.communitySubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistSlate
                )
            }
        }

        // Section Switcher
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedSection == 0,
                    onClick = { selectedSection = 0 },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(s.communitySearchTab) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ArcaneCyan,
                        selectedLabelColor = ObsidianAbyss,
                        selectedLeadingIconColor = ObsidianAbyss
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("community_search_tab")
                )
                FilterChip(
                    selected = selectedSection == 1,
                    onClick = { selectedSection = 1 },
                    leadingIcon = { Icon(Icons.Rounded.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(s.communityGuidesTab) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SolarGold,
                        selectedLabelColor = ObsidianAbyss,
                        selectedLeadingIconColor = ObsidianAbyss
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("community_guides_tab")
                )
            }
        }

        if (selectedSection == 0) {
            if (isOfflineMode) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ObsidianCard,
                        border = BorderStroke(1.5.dp, ArcaneCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.WifiOff, contentDescription = null, tint = ArcaneCyan, modifier = Modifier.size(34.dp))
                            Spacer(Modifier.height(8.dp))
                            Text(s.offlineMultiNotice, style = MaterialTheme.typography.bodyMedium, color = MistSlate)
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = onConnectGoogle,
                                colors = ButtonDefaults.buttonColors(containerColor = SolarGold, contentColor = ObsidianAbyss),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text(s.connectGoogleBtn)
                            }
                        }
                    }
                }
            } else {
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ArcaneCyan) },
                        placeholder = { Text(s.searchPlayerHint) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_player_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !onlyLv20Players,
                            onClick = { onlyLv20Players = false },
                            label = { Text(s.searchAllFilter) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ArcaneCyan, selectedLabelColor = ObsidianAbyss)
                        )
                        FilterChip(
                            selected = onlyLv20Players,
                            onClick = { onlyLv20Players = true },
                            label = { Text(s.searchLv20Filter) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SolarGold, selectedLabelColor = ObsidianAbyss)
                        )
                    }
                }

                when (publicPlayersState) {
                    is UiState.Loading -> item {
                        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = ArcaneCyan)
                        }
                    }
                    is UiState.Error -> item {
                        Text(publicPlayersState.message, color = CrimsonPyro)
                    }
                    is UiState.Success -> {
                        val filtered = publicPlayersState.data.filter { p ->
                            val matchesText = query.isBlank() ||
                                p.playerName.contains(query, ignoreCase = true) ||
                                p.guildName.contains(query, ignoreCase = true) ||
                                p.titleTag.contains(query, ignoreCase = true)
                            val matchesLv = !onlyLv20Players || p.playerLevel >= 20
                            matchesText && matchesLv
                        }
                        if (filtered.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = ObsidianCard,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = s.searchNoPlayers,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MistSlate,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        } else {
                            items(filtered, key = { it.userId }) { player ->
                                val elemColor = elementColor(player.avatarElement)
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = ObsidianCard,
                                    border = BorderStroke(1.dp, elemColor.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            PlayerAvatarPortrait(
                                                avatarId = player.avatarId,
                                                frameStyle = player.frameStyle,
                                                size = 50.dp
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = player.playerName,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = FrostWhite,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${s.playerLevelLabel(player.playerLevel)} · ${s.playerWinsLabel(player.wins)} · ${player.titleTag}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = SolarGold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (player.guildName.isNotBlank()) {
                                                    Text(
                                                        text = "⚔ ${player.guildName}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = ArcaneCyan
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Button(
                                            onClick = { onChallengePlayer(player) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = EarthColor,
                                                contentColor = ObsidianAbyss
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.height(44.dp)
                                        ) {
                                            Text(s.multiChallengeBtn, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Level-20 Gate Status & Creation Card
            item {
                val unlocked = levelProgress.isGuildsUnlocked
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.5.dp, if (unlocked) EarthColor else SolarGold.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (unlocked) Icons.Rounded.Groups else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (unlocked) EarthColor else SolarGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (unlocked) s.playerGuildUnlocked else s.lv20GateTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (unlocked) EarthColor else SolarGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        if (unlocked) {
                            Button(
                                onClick = { showCreateDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = SolarGold, contentColor = ObsidianAbyss),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("open_create_guide_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(s.createGuideTitle, style = MaterialTheme.typography.labelLarge)
                            }
                        } else {
                            Text(
                                text = s.lv20GateBody(levelProgress.currentLevel),
                                style = MaterialTheme.typography.bodySmall,
                                color = FrostWhite
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (levelProgress.isBlockedByCardGate) {
                                    s.playerGateBlocked(
                                        levelProgress.nextGateLevel,
                                        levelProgress.qualifyingCardsCount,
                                        levelProgress.requiredCardsCount,
                                        levelProgress.requiredCardLevelForGate
                                    )
                                } else {
                                    s.playerGateReady(
                                        levelProgress.nextGateLevel,
                                        levelProgress.qualifyingCardsCount,
                                        levelProgress.requiredCardsCount,
                                        levelProgress.requiredCardLevelForGate
                                    )
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = ArcaneCyan
                            )
                        }
                    }
                }
            }

            when (guildGuidesState) {
                is UiState.Loading -> item {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = SolarGold)
                    }
                }
                is UiState.Error -> item {
                    Text(guildGuidesState.message, color = CrimsonPyro)
                }
                is UiState.Success -> {
                    val guides = guildGuidesState.data
                    if (guides.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ObsidianCard,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = s.lv20GateBody(levelProgress.currentLevel),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MistSlate,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(guides, key = { it.id }) { guide ->
                            val isMember = currentUserId in guide.memberUids
                            val elemColor = elementColor(guide.element)
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = ObsidianCard,
                                border = BorderStroke(1.dp, elemColor.copy(alpha = 0.65f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (guide.kind == GuideKind.GUILDE) SolarGold else ArcaneCyan
                                        ) {
                                            Text(
                                                text = if (guide.kind == GuideKind.GUILDE) s.createGuildOption.uppercase() else s.createGuideOption.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ObsidianAbyss,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        Text(
                                            text = s.guildMembersCount(guide.memberUids.size),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MistSlate
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = guide.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = FrostWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${guide.authorName} (${s.playerLevelLabel(guide.authorLevel)}) · ${s.elementName(guide.element)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = elemColor
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = guide.content,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = FrostWhite
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    OutlinedButton(
                                        onClick = { onToggleJoinGuide(guide) },
                                        border = BorderStroke(1.dp, if (isMember) CrimsonPyro else EarthColor),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth().height(44.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Shield,
                                            contentDescription = null,
                                            tint = if (isMember) CrimsonPyro else EarthColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (isMember) s.leaveBtn else s.joinBtn,
                                            color = if (isMember) CrimsonPyro else EarthColor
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
private fun CreateGuideOrGuildDialog(
    onDismiss: () -> Unit,
    onPublish: (GuideKind, String, ElementType, String) -> Unit
) {
    val s = LocalAppStrings.current
    var kind by remember { mutableStateOf(GuideKind.GUILDE) }
    var title by remember { mutableStateOf("") }
    var element by remember { mutableStateOf(ElementType.FEU) }
    var content by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ObsidianCard,
            border = BorderStroke(1.5.dp, SolarGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(s.createGuideTitle, style = MaterialTheme.typography.titleLarge, color = SolarGold)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = kind == GuideKind.GUILDE,
                        onClick = { kind = GuideKind.GUILDE },
                        label = { Text(s.createGuildOption) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SolarGold, selectedLabelColor = ObsidianAbyss),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = kind == GuideKind.GUIDE,
                        onClick = { kind = GuideKind.GUIDE },
                        label = { Text(s.createGuideOption) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ArcaneCyan, selectedLabelColor = ObsidianAbyss),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 48) title = it },
                    label = { Text(s.guideTitleLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ElementType.entries.forEach { elem ->
                        val sel = elem == element
                        Surface(
                            onClick = { element = elem },
                            shape = RoundedCornerShape(10.dp),
                            color = if (sel) elementColor(elem) else ObsidianElevated,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = s.elementName(elem),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (sel) ObsidianAbyss else FrostWhite,
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = content,
                    onValueChange = { if (it.length <= 480) content = it },
                    label = { Text(s.guideContentLabel) },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text(s.cancel, color = MistSlate)
                    }
                    Button(
                        onClick = { onPublish(kind, title, element, content) },
                        enabled = title.trim().length >= 2 && content.trim().length >= 4,
                        colors = ButtonDefaults.buttonColors(containerColor = SolarGold, contentColor = ObsidianAbyss),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(s.guidePublishBtn)
                    }
                }
            }
        }
    }
}
