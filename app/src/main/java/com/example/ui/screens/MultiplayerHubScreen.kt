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
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.data.DuelRoomDoc
import com.example.i18n.LocalAppStrings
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
fun MultiplayerHubScreen(
    isOfflineMode: Boolean,
    waitingDuelsState: UiState<List<DuelRoomDoc>>,
    publicPlayersState: UiState<List<PublicPlayerInfo>>,
    activeCloudRoom: DuelRoomDoc?,
    onConnectGoogle: () -> Unit,
    onQuickMatch: () -> Unit,
    onChallengePlayer: (PublicPlayerInfo) -> Unit,
    onHostDuel: () -> Unit,
    onJoinDuel: (String) -> Unit,
    onCancelWaiting: () -> Unit
) {
    val s = LocalAppStrings.current
    var selectedMode by remember { mutableStateOf(0) } // 0 = Online Player Search, 1 = Rooms & Codes
    var playerQuery by remember { mutableStateOf("") }
    var onlyLv20Players by remember { mutableStateOf(false) }
    var codeInput by remember { mutableStateOf("") }

    val waitingRooms = (waitingDuelsState as? UiState.Success)?.data.orEmpty()
    val waitingHostIds = remember(waitingRooms) {
        waitingRooms.filter { it.status == "waiting" }.map { it.hostUid }.toSet()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = s.multiTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = SolarGold
                )
                Text(
                    text = s.multiSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistSlate
                )
            }
        }

        if (isOfflineMode) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.5.dp, ArcaneCyan),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WifiOff,
                            contentDescription = s.offlineBadge,
                            tint = ArcaneCyan,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = s.offlineBadge,
                            style = MaterialTheme.typography.titleMedium,
                            color = ArcaneCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = s.offlineMultiNotice,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistSlate
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onConnectGoogle,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SolarGold,
                                contentColor = ObsidianAbyss
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("multiplayer_connect_google_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(s.connectGoogleBtn, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
            return@LazyColumn
        }

        if (activeCloudRoom != null && activeCloudRoom.status == "waiting") {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ObsidianCard,
                    border = BorderStroke(2.dp, ArcaneCyan),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                color = ArcaneCyan,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = s.multiWaitingTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = ArcaneCyan
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ObsidianElevated
                        ) {
                            Text(
                                text = activeCloudRoom.roomCode,
                                style = MaterialTheme.typography.displaySmall,
                                color = SolarGold,
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = s.multiShareCodeHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MistSlate
                        )
                        Spacer(Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = onCancelWaiting,
                            border = BorderStroke(1.dp, CrimsonPyro),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = CrimsonPyro)
                            Spacer(Modifier.width(6.dp))
                            Text(s.multiCloseRoom, color = CrimsonPyro)
                        }
                    }
                }
            }
        } else {
            // Quick Matchmaking Action Banner
            item {
                Button(
                    onClick = onQuickMatch,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SolarGold,
                        contentColor = ObsidianAbyss
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("quick_match_button")
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = s.multiQuickMatchBtn,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Mode Toggle: Search Online Players vs Rooms & Codes
        item {
            val onlineCount = (publicPlayersState as? UiState.Success)?.data?.size ?: 0
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedMode == 0,
                    onClick = { selectedMode = 0 },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = {
                        Text(
                            text = if (onlineCount > 0) "${s.multiTabSearch} ($onlineCount)" else s.multiTabSearch,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ArcaneCyan,
                        selectedLabelColor = ObsidianAbyss,
                        selectedLeadingIconColor = ObsidianAbyss
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("multi_tab_search")
                )
                FilterChip(
                    selected = selectedMode == 1,
                    onClick = { selectedMode = 1 },
                    leadingIcon = {
                        Icon(Icons.Rounded.Groups, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = {
                        Text(
                            text = if (waitingRooms.isNotEmpty()) "${s.multiTabRooms} (${waitingRooms.size})" else s.multiTabRooms,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SolarGold,
                        selectedLabelColor = ObsidianAbyss,
                        selectedLeadingIconColor = ObsidianAbyss
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("multi_tab_rooms")
                )
            }
        }

        if (selectedMode == 0) {
            // Online Player Search Mode
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = playerQuery,
                        onValueChange = { playerQuery = it },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = ArcaneCyan)
                        },
                        trailingIcon = if (playerQuery.isNotEmpty()) {
                            {
                                IconButton(onClick = { playerQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = s.close, tint = MistSlate)
                                }
                            }
                        } else null,
                        placeholder = { Text(s.searchPlayerHint) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("multi_player_search_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !onlyLv20Players,
                            onClick = { onlyLv20Players = false },
                            label = { Text(s.searchAllFilter) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ArcaneCyan,
                                selectedLabelColor = ObsidianAbyss
                            )
                        )
                        FilterChip(
                            selected = onlyLv20Players,
                            onClick = { onlyLv20Players = true },
                            label = { Text(s.searchLv20Filter) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SolarGold,
                                selectedLabelColor = ObsidianAbyss
                            )
                        )
                    }
                }
            }

            when (publicPlayersState) {
                is UiState.Loading -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = ArcaneCyan)
                    }
                }
                is UiState.Error -> item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CrimsonPyro.copy(alpha = 0.16f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = publicPlayersState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = FrostWhite,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
                is UiState.Success -> {
                    val q = playerQuery.trim()
                    val filteredPlayers = publicPlayersState.data.filter { p ->
                        val matchesText = q.isEmpty() ||
                            p.playerName.contains(q, ignoreCase = true) ||
                            p.guildName.contains(q, ignoreCase = true) ||
                            p.titleTag.contains(q, ignoreCase = true)
                        val matchesLv = !onlyLv20Players || p.playerLevel >= 20
                        matchesText && matchesLv
                    }.sortedByDescending { waitingHostIds.contains(it.userId) }

                    if (filteredPlayers.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ObsidianCard,
                                border = BorderStroke(1.dp, ObsidianBorder),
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
                        items(filteredPlayers, key = { it.userId }) { player ->
                            val hasOpenRoom = waitingHostIds.contains(player.userId)
                            val accent = if (hasOpenRoom) EarthColor else elementColor(player.avatarElement)
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = ObsidianCard,
                                border = BorderStroke(if (hasOpenRoom) 1.5.dp else 1.dp, accent.copy(alpha = 0.7f)),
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
                                            size = 48.dp
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = player.playerName,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = FrostWhite,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (hasOpenRoom) {
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = EarthColor.copy(alpha = 0.2f),
                                                        border = BorderStroke(1.dp, EarthColor)
                                                    ) {
                                                        Text(
                                                            text = s.multiPlayerOnlineRoomTag,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = EarthColor,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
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
                                                    color = ArcaneCyan,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Button(
                                        onClick = { onChallengePlayer(player) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (hasOpenRoom) EarthColor else ArcaneCyan,
                                            contentColor = ObsidianAbyss
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text(s.multiChallengeBtn, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Rooms & Codes Mode
            if (activeCloudRoom == null || activeCloudRoom.status != "waiting") {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.WifiTethering,
                                    contentDescription = null,
                                    tint = SolarGold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = s.multiCreateTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = FrostWhite
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = s.multiCreateSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MistSlate
                            )
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = onHostDuel,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SolarGold,
                                    contentColor = ObsidianAbyss
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("host_cloud_duel_button")
                            ) {
                                Icon(Icons.Rounded.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(s.multiHostButton, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = s.multiJoinCodeTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = FrostWhite
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = codeInput,
                                    onValueChange = { if (it.length <= 14) codeInput = it.uppercase() },
                                    placeholder = { Text(s.multiJoinCodeHint) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("room_code_input")
                                )
                                Button(
                                    onClick = { onJoinDuel(codeInput) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ArcaneCyan,
                                        contentColor = ObsidianAbyss
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .height(54.dp)
                                        .testTag("join_by_code_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = s.multiJoinCodeTitle)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Groups, contentDescription = null, tint = ArcaneCyan, modifier = Modifier.size(20.dp))
                    Text(
                        text = s.multiOpenRoomsTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = FrostWhite
                    )
                }
            }

            when (waitingDuelsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = ArcaneCyan)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CrimsonPyro.copy(alpha = 0.16f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = waitingDuelsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = FrostWhite,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
                is UiState.Success -> {
                    val rooms = waitingDuelsState.data
                    if (rooms.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ObsidianCard,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = s.multiNoRooms,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MistSlate,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(rooms, key = { it.id }) { room ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ObsidianCard,
                                border = BorderStroke(1.dp, EarthColor.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = room.hostName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = FrostWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = s.multiPlayersCount(room.roomCode),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = EarthColor
                                        )
                                    }
                                    Button(
                                        onClick = { onJoinDuel(room.id) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EarthColor,
                                            contentColor = ObsidianAbyss
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text(s.multiChallengeBtn, style = MaterialTheme.typography.labelLarge)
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
