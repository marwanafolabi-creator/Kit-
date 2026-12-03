package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.battle.AttackVfxEvent
import com.example.battle.BattleEngine
import com.example.battle.BattleMode
import com.example.battle.BattleState
import com.example.battle.BattleWinner
import com.example.battle.BoardMonster
import com.example.data.SeedCatalog
import com.example.i18n.LocalAppStrings
import com.example.model.AdventureWorldCatalog
import com.example.model.AttackEffectKind
import com.example.model.MonsterAbility
import com.example.model.MonsterCard
import com.example.model.PotionTier
import com.example.model.RpgInventoryState
import com.example.ui.components.BattleResultDialog
import com.example.ui.components.BoardMonsterSlot
import com.example.ui.components.MonsterCardTile
import com.example.ui.components.PlayerAvatarPortrait
import com.example.ui.components.RealisticArenaBackdrop
import com.example.ui.components.arenaAccentColor
import com.example.ui.components.artDrawableRes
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BattleArenaScreen(
    battle: BattleState,
    snackbarHostState: SnackbarHostState,
    rpgState: RpgInventoryState = RpgInventoryState(),
    onSelectHandCard: (Int) -> Unit,
    onPlayerSlotClick: (Int) -> Unit,
    onSelectBoardAttack: (Int) -> Unit,
    onOpponentSlotClick: (Int) -> Unit,
    onOpponentHeroClick: () -> Unit,
    onUseHeroPower: () -> Unit,
    onUsePotionInBattle: (PotionTier) -> Unit = {},
    onEndTurn: () -> Unit,
    onSendEmote: (String) -> Unit,
    onSurrender: () -> Unit,
    onExitBattle: () -> Unit
) {
    val s = LocalAppStrings.current
    val haptics = LocalHapticFeedback.current
    var showSurrenderConfirm by remember { mutableStateOf(false) }
    var showEmotePicker by remember { mutableStateOf(false) }
    var showPotionPicker by remember { mutableStateOf(false) }
    var inspectedBattleCard by remember { mutableStateOf<MonsterCard?>(null) }
    var activeVfx by remember { mutableStateOf<AttackVfxEvent?>(null) }
    val vfxProgress = remember { Animatable(0f) }

    val latestVfx = battle.attackVfxList.lastOrNull()
    LaunchedEffect(latestVfx?.id) {
        if (latestVfx != null) {
            activeVfx = latestVfx
            vfxProgress.snapTo(0f)
            vfxProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)
            )
            activeVfx = null
        }
    }

    val animatedOpponentHp by animateIntAsState(targetValue = battle.opponent.hp, label = "oppHp")
    val animatedPlayerHp by animateIntAsState(targetValue = battle.player.hp, label = "playerHp")

    BackHandler(enabled = battle.winner == BattleWinner.NONE) {
        if (inspectedBattleCard != null) {
            inspectedBattleCard = null
        } else {
            showSurrenderConfirm = true
        }
    }

    BackHandler(enabled = battle.winner != BattleWinner.NONE) {
        onExitBattle()
    }

    if (battle.winner != BattleWinner.NONE) {
        BattleResultDialog(
            winner = battle.winner,
            opponentName = battle.opponent.name,
            rewardSummary = battle.rewardSummary,
            adventureRewardNote = battle.adventureRewardNote,
            isAdventure = battle.adventureCityId.isNotBlank(),
            onBackToArena = onExitBattle
        )
    }

    if (showSurrenderConfirm) {
        AlertDialog(
            onDismissRequest = { showSurrenderConfirm = false },
            containerColor = ObsidianCard,
            title = { Text(s.battleSurrenderTitle, color = FrostWhite) },
            text = { Text(s.battleSurrenderDesc, color = MistSlate) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSurrenderConfirm = false
                        onSurrender()
                    }
                ) {
                    Text(s.battleSurrenderConfirm, color = CrimsonPyro)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSurrenderConfirm = false }) {
                    Text(s.battleContinue, color = SolarGold)
                }
            }
        )
    }

    // In-Battle Card Details & 3-Attacks Inspect Modal
    val inspectCard = inspectedBattleCard
    if (inspectCard != null) {
        BattleInspectCardDialog(
            card = inspectCard,
            onDismiss = { inspectedBattleCard = null }
        )
    }

    val selectedAttacker = battle.selectedPlayerSlot?.let { battle.player.board.getOrNull(it) }
    val hasAttackerSelected = selectedAttacker != null && battle.isPlayerTurn
    val chosenAttack = selectedAttacker?.attacks?.getOrElse(battle.selectedAttackIndex) {
        selectedAttacker.attacks.first()
    }
    val opponentHasGuard = BattleEngine.hasGuardOnBoard(battle.opponent)
    val latestOppHeroEvent = battle.damageEvents.lastOrNull { it.targetIsOpponentHero }
    val latestPlayerHeroEvent = battle.damageEvents.lastOrNull { it.targetIsPlayerHero }
    val adventureCity = remember(battle.adventureCityId) {
        if (battle.adventureCityId.isNotBlank()) AdventureWorldCatalog.cityById(battle.adventureCityId) else null
    }
    val arenaAccent = adventureCity?.let { Color(it.accentHex) } ?: arenaAccentColor(battle.arenaTheme)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianAbyss)
    ) {
        val isLandscapeLayout = maxWidth > maxHeight || maxHeight < 520.dp
        RealisticArenaBackdrop(
            theme = battle.arenaTheme,
            citySpec = adventureCity,
            modifier = Modifier.fillMaxSize()
        )

        // 3D Perspective Arena Board Plinths & Central Clash Sigil
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val boardW = if (isLandscapeLayout) w * 0.60f else w
            val center = Offset(boardW * 0.5f, h * 0.44f)
            // Central 3D tilted arena seal
            drawOval(
                color = arenaAccent.copy(alpha = 0.10f),
                topLeft = Offset(boardW * 0.08f, h * 0.16f),
                size = Size(boardW * 0.84f, h * 0.54f)
            )
            drawOval(
                color = arenaAccent.copy(alpha = 0.30f),
                topLeft = Offset(boardW * 0.08f, h * 0.16f),
                size = Size(boardW * 0.84f, h * 0.54f),
                style = Stroke(width = 2.2f)
            )
            drawLine(
                color = arenaAccent.copy(alpha = 0.24f),
                start = Offset(boardW * 0.10f, center.y),
                end = Offset(boardW * 0.90f, center.y),
                strokeWidth = 2f
            )
            drawOval(
                color = arenaAccent.copy(alpha = 0.28f),
                topLeft = Offset(center.x - boardW * 0.14f, center.y - h * 0.045f),
                size = Size(boardW * 0.28f, h * 0.09f),
                style = Stroke(width = 2.2f)
            )

            // 3D Pedestals under Opponent Slots & Player Slots
            val slotCenters = listOf(0.20f, 0.50f, 0.80f)
            slotCenters.forEach { xFrac ->
                val oppCenter = Offset(boardW * xFrac, h * 0.33f)
                drawOval(
                    color = Color.Black.copy(alpha = 0.42f),
                    topLeft = Offset(oppCenter.x - boardW * 0.11f, oppCenter.y - h * 0.018f),
                    size = Size(boardW * 0.22f, h * 0.036f)
                )
                drawOval(
                    color = CrimsonPyro.copy(alpha = 0.28f),
                    topLeft = Offset(oppCenter.x - boardW * 0.11f, oppCenter.y - h * 0.022f),
                    size = Size(boardW * 0.22f, h * 0.036f),
                    style = Stroke(width = 1.6f)
                )

                val myCenter = Offset(boardW * xFrac, h * 0.63f)
                drawOval(
                    color = Color.Black.copy(alpha = 0.48f),
                    topLeft = Offset(myCenter.x - boardW * 0.13f, myCenter.y - h * 0.022f),
                    size = Size(boardW * 0.26f, h * 0.044f)
                )
                drawOval(
                    color = arenaAccent.copy(alpha = 0.34f),
                    topLeft = Offset(myCenter.x - boardW * 0.13f, myCenter.y - h * 0.026f),
                    size = Size(boardW * 0.26f, h * 0.044f),
                    style = Stroke(width = 1.8f)
                )
            }
        }

        if (isLandscapeLayout) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // LEFT: 3D Duel Board (Heroes + 3v3 Slots + Turn Log)
                Column(
                    modifier = Modifier
                        .weight(1.32f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Opponent Hero Header
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianCard.copy(alpha = 0.92f),
                        border = BorderStroke(
                            width = if (hasAttackerSelected && !opponentHasGuard) 2.dp else 1.dp,
                            color = if (hasAttackerSelected && !opponentHasGuard) CrimsonPyro else ObsidianBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = hasAttackerSelected && !opponentHasGuard) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpponentHeroClick()
                            }
                            .testTag("opponent_hero_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PlayerAvatarPortrait(
                                avatarId = battle.opponentAvatarId,
                                frameStyle = battle.opponentFrame,
                                size = 34.dp,
                                isActiveTurn = !battle.isPlayerTurn,
                                isDamaged = (latestOppHeroEvent != null && !latestOppHeroEvent.isHeal) ||
                                    (activeVfx != null && activeVfx?.attackerIsPlayer == true && activeVfx?.defenderSlot == null),
                                modifier = Modifier.testTag("opponent_physical_avatar")
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = battle.opponent.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = FrostWhite,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val directDmg = (selectedAttacker?.attack ?: 0) + (chosenAttack?.damageBonus ?: 0)
                                Text(
                                    text = if (hasAttackerSelected && !opponentHasGuard) {
                                        "${s.battleTapHeroDirect} (-$directDmg PV)"
                                    } else if (battle.mode == BattleMode.CLOUD_MULTIPLAYER) {
                                        s.battleLiveRoom(battle.roomCode ?: "")
                                    } else if (adventureCity != null) {
                                        val kindSuffix = when (battle.adventureEncounterKind) {
                                            "WILD" -> " · 1v1 Sauvage"
                                            "TRAINER" -> " · Duel Évocateur"
                                            else -> ""
                                        }
                                        val seasonBadge = battle.adventureSeason?.let { " ${it.iconEmoji} ${it.labelFr}" } ?: ""
                                        "Arène de ${adventureCity.name}$kindSuffix$seasonBadge · ${s.battleTurn(battle.turnNumber)}"
                                    } else {
                                        "${s.arenaName(battle.arenaTheme)} · ${s.battleTurn(battle.turnNumber)}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (hasAttackerSelected && !opponentHasGuard) CrimsonPyro else arenaAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                latestOppHeroEvent?.let { ev ->
                                    Surface(shape = RoundedCornerShape(6.dp), color = if (ev.isHeal) EarthColor else CrimsonPyro) {
                                        Text(ev.label, fontSize = 10.sp, color = ObsidianAbyss, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                    }
                                }
                                Icon(Icons.Rounded.Favorite, contentDescription = "Opponent HP", tint = CrimsonPyro, modifier = Modifier.size(15.dp))
                                Text("$animatedOpponentHp", style = MaterialTheme.typography.titleSmall, color = CrimsonPyro, fontWeight = FontWeight.Bold)
                                IconButton(
                                    onClick = { showSurrenderConfirm = true },
                                    modifier = Modifier.size(32.dp).testTag("surrender_battle_button")
                                ) {
                                    Icon(Icons.Rounded.Flag, contentDescription = s.battleSurrenderConfirm, tint = MistSlate, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    // Opponent 3D Slots
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .graphicsLayer {
                                scaleX = 0.96f
                                scaleY = 0.96f
                                rotationX = -5f
                                cameraDistance = 14f * density
                            },
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (slot in 0..2) {
                            val oppMonster = battle.opponent.board[slot]
                            val validTarget = hasAttackerSelected && oppMonster != null &&
                                (!opponentHasGuard || oppMonster.ability == MonsterAbility.BOUCLIER)
                            val preview = if (validTarget && selectedAttacker != null) {
                                BattleEngine.computeAttackPreview(
                                    attacker = selectedAttacker,
                                    target = oppMonster,
                                    opponentHasGuard = opponentHasGuard,
                                    attackIndex = battle.selectedAttackIndex
                                )
                            } else null
                            val vfx = activeVfx
                            val isAttacking = vfx != null && !vfx.attackerIsPlayer && vfx.attackerSlot == slot
                            val isHit = vfx != null && vfx.attackerIsPlayer && vfx.defenderSlot == slot

                            BoardMonsterSlot(
                                monster = oppMonster,
                                isSelected = false,
                                canTarget = validTarget,
                                isSummonTarget = false,
                                attackPreview = preview,
                                isAttacking = isAttacking,
                                isHit = isHit,
                                isPlayerSide = false,
                                onInspect = oppMonster?.let { m ->
                                    { inspectedBattleCard = boardMonsterToInspectCard(m) }
                                },
                                onClick = {
                                    if (validTarget) {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                    onOpponentSlotClick(slot)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("opponent_slot_$slot")
                            )
                        }
                    }

                    // Slim Center Combat Log + Timer Bar
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ObsidianElevated.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, if (battle.isPlayerTurn) SolarGold.copy(alpha = 0.55f) else ObsidianBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = battle.combatLog.firstOrNull() ?: s.battlePrepareSummon,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = FrostWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (battle.latestEmote != null) {
                                    Spacer(Modifier.width(6.dp))
                                    Text(text = battle.latestEmote, fontSize = 10.sp, color = ArcaneCyan, maxLines = 1)
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            LinearProgressIndicator(
                                progress = { (battle.turnSecondsRemaining / 30f).coerceIn(0f, 1f) },
                                color = if (battle.isPlayerTurn) SolarGold else ArcaneCyan,
                                trackColor = ObsidianAbyss,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                        }
                    }

                    // Player 3D Slots
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .graphicsLayer {
                                rotationX = 4f
                                cameraDistance = 14f * density
                            },
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val summonMode = battle.selectedHandIndex != null && battle.isPlayerTurn
                        for (slot in 0..2) {
                            val myMonster = battle.player.board[slot]
                            val vfx = activeVfx
                            val isAttacking = vfx != null && vfx.attackerIsPlayer && vfx.attackerSlot == slot
                            val isHit = vfx != null && !vfx.attackerIsPlayer && vfx.defenderSlot == slot

                            BoardMonsterSlot(
                                monster = myMonster,
                                isSelected = battle.selectedPlayerSlot == slot,
                                canTarget = false,
                                isSummonTarget = summonMode && myMonster == null,
                                isAttacking = isAttacking,
                                isHit = isHit,
                                isPlayerSide = true,
                                onInspect = myMonster?.let { m ->
                                    { inspectedBattleCard = boardMonsterToInspectCard(m) }
                                },
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onPlayerSlotClick(slot)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("player_slot_$slot")
                            )
                        }
                    }

                    // Bottom Player Hero Bar
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianCard.copy(alpha = 0.90f),
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                PlayerAvatarPortrait(
                                    avatarId = battle.playerAvatarId,
                                    frameStyle = battle.playerFrame,
                                    size = 32.dp,
                                    isActiveTurn = battle.isPlayerTurn,
                                    isDamaged = (latestPlayerHeroEvent != null && !latestPlayerHeroEvent.isHeal) ||
                                        (activeVfx != null && activeVfx?.attackerIsPlayer == false && activeVfx?.defenderSlot == null),
                                    modifier = Modifier.testTag("player_physical_avatar")
                                )
                                Spacer(Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = battle.player.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = FrostWhite,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${s.battleDeckLeft(battle.player.drawPile.size)} · ${s.battleGraveyardCount(battle.player.graveyard.size)}",
                                        fontSize = 10.sp,
                                        color = MistSlate,
                                        maxLines = 1
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                latestPlayerHeroEvent?.let { ev ->
                                    Surface(shape = RoundedCornerShape(6.dp), color = if (ev.isHeal) EarthColor else CrimsonPyro) {
                                        Text(ev.label, fontSize = 10.sp, color = ObsidianAbyss, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Favorite, contentDescription = "Player HP", tint = EarthColor, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("$animatedPlayerHp", style = MaterialTheme.typography.titleSmall, color = EarthColor, fontWeight = FontWeight.Bold)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.WaterDrop, contentDescription = "Player Mana", tint = ArcaneCyan, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("${battle.player.mana}/${battle.player.maxMana}", style = MaterialTheme.typography.titleSmall, color = ArcaneCyan, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // RIGHT: Tactical Command Bar, Potions, 3-Attacks & Hand Grid (Large Controls & Text)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianCard.copy(alpha = 0.90f),
                    border = BorderStroke(1.2.dp, arenaAccent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .weight(1.08f)
                        .widthIn(min = 270.dp, max = 420.dp)
                        .fillMaxHeight()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Top Controls: Large End Turn + Emote
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onEndTurn()
                                },
                                enabled = battle.isPlayerTurn,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SolarGold,
                                    contentColor = ObsidianAbyss
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("end_turn_button")
                            ) {
                                Text(
                                    text = if (battle.isPlayerTurn) s.battleEndTurn(battle.turnSecondsRemaining) else s.battleOpponentTurn,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                onClick = { showEmotePicker = !showEmotePicker },
                                shape = RoundedCornerShape(12.dp),
                                color = ObsidianElevated,
                                border = BorderStroke(1.dp, ArcaneCyan.copy(alpha = 0.6f)),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = "Emotes", tint = ArcaneCyan, modifier = Modifier.size(22.dp))
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val heroColor = elementColor(battle.playerElement)
                            val powerReady = battle.isPlayerTurn && !battle.heroPowerUsed && battle.player.mana >= 2
                            Surface(
                                onClick = {
                                    if (powerReady) {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                    onUseHeroPower()
                                },
                                enabled = battle.isPlayerTurn && !battle.heroPowerUsed,
                                shape = RoundedCornerShape(10.dp),
                                color = if (powerReady) heroColor.copy(alpha = 0.24f) else ObsidianElevated,
                                border = BorderStroke(1.dp, if (powerReady) heroColor else ObsidianBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("hero_power_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoFixHigh,
                                        contentDescription = s.heroPowerDesc(battle.playerElement),
                                        tint = if (powerReady) heroColor else MistSlate,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (battle.heroPowerUsed) s.battleHeroPowerUsed else "${s.heroPowerName(battle.playerElement)} (2)",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (powerReady) FrostWhite else MistSlate,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            val canUseAnyPotion = battle.isPlayerTurn &&
                                rpgState.totalPotions > 0 &&
                                battle.player.hp < battle.player.maxHp
                            Surface(
                                onClick = { showPotionPicker = !showPotionPicker },
                                enabled = battle.isPlayerTurn && rpgState.totalPotions > 0,
                                shape = RoundedCornerShape(10.dp),
                                color = if (canUseAnyPotion) EarthColor.copy(alpha = 0.22f) else ObsidianElevated,
                                border = BorderStroke(1.2.dp, if (canUseAnyPotion) EarthColor else ObsidianBorder),
                                modifier = Modifier.testTag("battle_potion_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Science,
                                        contentDescription = "Potions de soin",
                                        tint = if (canUseAnyPotion) EarthColor else MistSlate,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = "${rpgState.totalPotions}",
                                        fontSize = 13.sp,
                                        color = if (canUseAnyPotion) FrostWhite else MistSlate,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }

                        if (showEmotePicker) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                s.battleEmotes.forEach { msg ->
                                    Surface(
                                        onClick = {
                                            onSendEmote(msg)
                                            showEmotePicker = false
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = ObsidianElevated,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = msg,
                                            fontSize = 10.sp,
                                            color = FrostWhite,
                                            maxLines = 1,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(visible = showPotionPicker && battle.isPlayerTurn) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                PotionTier.entries.forEach { tier ->
                                    val count = rpgState.potionCount(tier)
                                    val tierColor = Color(tier.colorHex)
                                    val canDrink = count > 0 && battle.player.hp < battle.player.maxHp
                                    Surface(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onUsePotionInBattle(tier)
                                            showPotionPicker = false
                                        },
                                        enabled = canDrink,
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (canDrink) tierColor.copy(alpha = 0.2f) else ObsidianElevated,
                                        border = BorderStroke(1.dp, if (canDrink) tierColor else ObsidianBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("use_${tier.id}_button")
                                    ) {
                                        Text(
                                            text = "${tier.rarityLabelFr} +${tier.battleHealHp} ($count)",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (canDrink) tierColor else MistSlate,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Three-Attack Tactical Bar (when ready monster on board selected)
                        if (hasAttackerSelected && selectedAttacker != null) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ObsidianElevated,
                                border = BorderStroke(1.2.dp, elementColor(selectedAttacker.element)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("three_attacks_bar")
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        text = "${selectedAttacker.name} · ${s.battleAttacksHeader}",
                                        fontSize = 12.sp,
                                        color = elementColor(selectedAttacker.element),
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        selectedAttacker.attacks.forEachIndexed { idx, atk ->
                                            val isChosen = battle.selectedAttackIndex == idx
                                            val affordable = battle.player.mana >= atk.manaCost
                                            val dmgTotal = selectedAttacker.attack + atk.damageBonus
                                            Surface(
                                                onClick = { onSelectBoardAttack(idx) },
                                                shape = RoundedCornerShape(10.dp),
                                                color = when {
                                                    isChosen -> SolarGold.copy(alpha = 0.24f)
                                                    affordable -> ObsidianCard
                                                    else -> ObsidianAbyss.copy(alpha = 0.65f)
                                                },
                                                border = BorderStroke(
                                                    width = if (isChosen) 1.8.dp else 1.dp,
                                                    color = if (isChosen) SolarGold else if (affordable) ObsidianBorder else Color.White.copy(alpha = 0.12f)
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("attack_option_$idx")
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text(
                                                        text = atk.name,
                                                        fontSize = 12.sp,
                                                        color = if (isChosen) SolarGold else if (affordable) FrostWhite else MistSlate,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "⚔$dmgTotal · ${s.battleAttackManaCost(atk.manaCost)}",
                                                        fontSize = 11.sp,
                                                        color = if (affordable) ArcaneCyan else CrimsonPyro,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Hand Cards in 2-column grid for fast landscape play
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            gridItemsIndexed(battle.player.hand) { idx, card ->
                                MonsterCardTile(
                                    card = card,
                                    selected = battle.selectedHandIndex == idx,
                                    onInspect = { inspectedBattleCard = card },
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectHandCard(idx)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("hand_card_$idx")
                                )
                            }
                        }
                    }
                }
            }
        } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Opponent Hero Header (Targetable for direct attack!)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ObsidianCard.copy(alpha = 0.92f),
                border = BorderStroke(
                    width = if (hasAttackerSelected && !opponentHasGuard) 2.dp else 1.dp,
                    color = if (hasAttackerSelected && !opponentHasGuard) CrimsonPyro else ObsidianBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = hasAttackerSelected && !opponentHasGuard) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onOpponentHeroClick()
                    }
                    .testTag("opponent_hero_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PlayerAvatarPortrait(
                        avatarId = battle.opponentAvatarId,
                        frameStyle = battle.opponentFrame,
                        size = 46.dp,
                        isActiveTurn = !battle.isPlayerTurn,
                        isDamaged = (latestOppHeroEvent != null && !latestOppHeroEvent.isHeal) ||
                            (activeVfx != null && activeVfx?.attackerIsPlayer == true && activeVfx?.defenderSlot == null),
                        modifier = Modifier.testTag("opponent_physical_avatar")
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = battle.opponent.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = FrostWhite,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val directDmg = (selectedAttacker?.attack ?: 0) + (chosenAttack?.damageBonus ?: 0)
                        Text(
                            text = if (hasAttackerSelected && !opponentHasGuard) {
                                "${s.battleTapHeroDirect} (-$directDmg PV)"
                            } else if (battle.mode == BattleMode.CLOUD_MULTIPLAYER) {
                                s.battleLiveRoom(battle.roomCode ?: "")
                            } else if (adventureCity != null) {
                                val kindSuffix = when (battle.adventureEncounterKind) {
                                    "WILD" -> " · Combat 1v1"
                                    "TRAINER" -> " · Duel Évocateur"
                                    else -> ""
                                }
                                val seasonBadge = battle.adventureSeason?.let { " ${it.iconEmoji} ${it.labelFr}" } ?: ""
                                "Arène de ${adventureCity.name}$kindSuffix$seasonBadge · ${s.battleTurn(battle.turnNumber)}"
                            } else {
                                "${s.arenaName(battle.arenaTheme)} · ${s.battleTurn(battle.turnNumber)}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (hasAttackerSelected && !opponentHasGuard) CrimsonPyro else arenaAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedVisibility(
                            visible = latestOppHeroEvent != null,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            latestOppHeroEvent?.let { ev ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (ev.isHeal) EarthColor else CrimsonPyro
                                ) {
                                    Text(
                                        text = ev.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ObsidianAbyss,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Favorite, contentDescription = "Opponent HP", tint = CrimsonPyro, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("$animatedOpponentHp", style = MaterialTheme.typography.titleMedium, color = CrimsonPyro)
                        }
                        IconButton(
                            onClick = { showSurrenderConfirm = true },
                            modifier = Modifier.testTag("surrender_battle_button")
                        ) {
                            Icon(Icons.Rounded.Flag, contentDescription = s.battleSurrenderConfirm, tint = MistSlate)
                        }
                    }
                }
            }

            // 2. Opponent 3D Perspective Monster Standees Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = 0.95f
                        scaleY = 0.95f
                        rotationX = -6f
                        cameraDistance = 14f * density
                    },
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (slot in 0..2) {
                    val oppMonster = battle.opponent.board[slot]
                    val validTarget = hasAttackerSelected && oppMonster != null &&
                        (!opponentHasGuard || oppMonster.ability == MonsterAbility.BOUCLIER)
                    val preview = if (validTarget && selectedAttacker != null) {
                        BattleEngine.computeAttackPreview(
                            attacker = selectedAttacker,
                            target = oppMonster,
                            opponentHasGuard = opponentHasGuard,
                            attackIndex = battle.selectedAttackIndex
                        )
                    } else null
                    val vfx = activeVfx
                    val isAttacking = vfx != null && !vfx.attackerIsPlayer && vfx.attackerSlot == slot
                    val isHit = vfx != null && vfx.attackerIsPlayer && vfx.defenderSlot == slot

                    BoardMonsterSlot(
                        monster = oppMonster,
                        isSelected = false,
                        canTarget = validTarget,
                        isSummonTarget = false,
                        attackPreview = preview,
                        isAttacking = isAttacking,
                        isHit = isHit,
                        isPlayerSide = false,
                        onInspect = oppMonster?.let { m ->
                            { inspectedBattleCard = boardMonsterToInspectCard(m) }
                        },
                        onClick = {
                            if (validTarget) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            onOpponentSlotClick(slot)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("opponent_slot_$slot")
                    )
                }
            }

            // 3. Center Combat Log + Emote + Turn Timer + End Turn Button
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ObsidianElevated.copy(alpha = 0.90f),
                border = BorderStroke(1.dp, if (battle.isPlayerTurn) SolarGold.copy(alpha = 0.6f) else ObsidianBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = battle.combatLog.firstOrNull() ?: s.battlePrepareSummon,
                                style = MaterialTheme.typography.bodySmall,
                                color = FrostWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (battle.latestEmote != null) {
                                Text(
                                    text = battle.latestEmote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ArcaneCyan
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { showEmotePicker = !showEmotePicker },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = "Emotes", tint = ArcaneCyan, modifier = Modifier.size(18.dp))
                            }
                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onEndTurn()
                                },
                                enabled = battle.isPlayerTurn,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SolarGold,
                                    contentColor = ObsidianAbyss
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .height(42.dp)
                                    .testTag("end_turn_button")
                            ) {
                                Text(
                                    text = if (battle.isPlayerTurn) s.battleEndTurn(battle.turnSecondsRemaining) else s.battleOpponentTurn,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }

                    if (showEmotePicker) {
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            s.battleEmotes.forEach { msg ->
                                Surface(
                                    onClick = {
                                        onSendEmote(msg)
                                        showEmotePicker = false
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = ObsidianCard,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = FrostWhite,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(5.dp))
                    LinearProgressIndicator(
                        progress = { (battle.turnSecondsRemaining / 30f).coerceIn(0f, 1f) },
                        color = if (battle.isPlayerTurn) SolarGold else ArcaneCyan,
                        trackColor = ObsidianAbyss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }

            // 4. Player 3D Perspective Monster Standees Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        rotationX = 4f
                        cameraDistance = 14f * density
                    },
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val summonMode = battle.selectedHandIndex != null && battle.isPlayerTurn
                for (slot in 0..2) {
                    val myMonster = battle.player.board[slot]
                    val vfx = activeVfx
                    val isAttacking = vfx != null && vfx.attackerIsPlayer && vfx.attackerSlot == slot
                    val isHit = vfx != null && !vfx.attackerIsPlayer && vfx.defenderSlot == slot

                    BoardMonsterSlot(
                        monster = myMonster,
                        isSelected = battle.selectedPlayerSlot == slot,
                        canTarget = false,
                        isSummonTarget = summonMode && myMonster == null,
                        isAttacking = isAttacking,
                        isHit = isHit,
                        isPlayerSide = true,
                        onInspect = myMonster?.let { m ->
                            { inspectedBattleCard = boardMonsterToInspectCard(m) }
                        },
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPlayerSlotClick(slot)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("player_slot_$slot")
                    )
                }
            }

            // 5. Three-Attack Tactical Bar (visible when a ready monster on board is selected!)
            if (hasAttackerSelected && selectedAttacker != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianCard.copy(alpha = 0.94f),
                    border = BorderStroke(1.5.dp, elementColor(selectedAttacker.element)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("three_attacks_bar")
                ) {
                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                        Text(
                            text = "${selectedAttacker.name} · ${s.battleAttacksHeader}",
                            style = MaterialTheme.typography.labelSmall,
                            color = elementColor(selectedAttacker.element),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            selectedAttacker.attacks.forEachIndexed { idx, atk ->
                                val isChosen = battle.selectedAttackIndex == idx
                                val affordable = battle.player.mana >= atk.manaCost
                                val dmgTotal = selectedAttacker.attack + atk.damageBonus
                                Surface(
                                    onClick = { onSelectBoardAttack(idx) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = when {
                                        isChosen -> SolarGold.copy(alpha = 0.22f)
                                        affordable -> ObsidianElevated
                                        else -> ObsidianAbyss.copy(alpha = 0.65f)
                                    },
                                    border = BorderStroke(
                                        width = if (isChosen) 1.5.dp else 1.dp,
                                        color = if (isChosen) SolarGold else if (affordable) ObsidianBorder else Color.White.copy(alpha = 0.12f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("attack_option_$idx")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = atk.name,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = if (isChosen) SolarGold else if (affordable) FrostWhite else MistSlate,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "⚔$dmgTotal · ${s.battleAttackManaCost(atk.manaCost)}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            color = if (affordable) ArcaneCyan else CrimsonPyro,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. Player Stats, Elemental Hero Power & Hand
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        PlayerAvatarPortrait(
                            avatarId = battle.playerAvatarId,
                            frameStyle = battle.playerFrame,
                            size = 44.dp,
                            isActiveTurn = battle.isPlayerTurn,
                            isDamaged = (latestPlayerHeroEvent != null && !latestPlayerHeroEvent.isHeal) ||
                                (activeVfx != null && activeVfx?.attackerIsPlayer == false && activeVfx?.defenderSlot == null),
                            modifier = Modifier.testTag("player_physical_avatar")
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = battle.player.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = FrostWhite,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.width(6.dp))
                                AnimatedVisibility(visible = latestPlayerHeroEvent != null) {
                                    latestPlayerHeroEvent?.let { ev ->
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (ev.isHeal) EarthColor else CrimsonPyro
                                        ) {
                                            Text(
                                                text = ev.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ObsidianAbyss,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Layers, contentDescription = null, tint = MistSlate, modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = "${s.battleDeckLeft(battle.player.drawPile.size)} · ${s.battleGraveyardCount(battle.player.graveyard.size)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistSlate,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val heroColor = elementColor(battle.playerElement)
                        val powerReady = battle.isPlayerTurn && !battle.heroPowerUsed && battle.player.mana >= 2
                        Surface(
                            onClick = {
                                if (powerReady) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                onUseHeroPower()
                            },
                            enabled = battle.isPlayerTurn && !battle.heroPowerUsed,
                            shape = RoundedCornerShape(10.dp),
                            color = if (powerReady) heroColor.copy(alpha = 0.24f) else ObsidianElevated,
                            border = BorderStroke(
                                1.dp,
                                if (powerReady) heroColor else ObsidianBorder
                            ),
                            modifier = Modifier.testTag("hero_power_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoFixHigh,
                                    contentDescription = s.heroPowerDesc(battle.playerElement),
                                    tint = if (powerReady) heroColor else MistSlate,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (battle.heroPowerUsed) s.battleHeroPowerUsed else "${s.heroPowerName(battle.playerElement)} (2)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (powerReady) FrostWhite else MistSlate
                                )
                            }
                        }

                        val canUseAnyPotion = battle.isPlayerTurn &&
                            rpgState.totalPotions > 0 &&
                            battle.player.hp < battle.player.maxHp
                        Surface(
                            onClick = { showPotionPicker = !showPotionPicker },
                            enabled = battle.isPlayerTurn && rpgState.totalPotions > 0,
                            shape = RoundedCornerShape(10.dp),
                            color = if (canUseAnyPotion) EarthColor.copy(alpha = 0.22f) else ObsidianElevated,
                            border = BorderStroke(
                                1.dp,
                                if (canUseAnyPotion) EarthColor else ObsidianBorder
                            ),
                            modifier = Modifier.testTag("battle_potion_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Science,
                                    contentDescription = "Potions de soin",
                                    tint = if (canUseAnyPotion) EarthColor else MistSlate,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${rpgState.totalPotions}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (canUseAnyPotion) FrostWhite else MistSlate
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Favorite, contentDescription = "Player HP", tint = EarthColor, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("$animatedPlayerHp", style = MaterialTheme.typography.titleMedium, color = EarthColor)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.WaterDrop, contentDescription = "Player Mana", tint = ArcaneCyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("${battle.player.mana}/${battle.player.maxMana}", style = MaterialTheme.typography.titleMedium, color = ArcaneCyan)
                        }
                    }
                }

                AnimatedVisibility(visible = showPotionPicker && battle.isPlayerTurn) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PotionTier.entries.forEach { tier ->
                            val count = rpgState.potionCount(tier)
                            val tierColor = Color(tier.colorHex)
                            val canDrink = count > 0 && battle.player.hp < battle.player.maxHp
                            Surface(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onUsePotionInBattle(tier)
                                    showPotionPicker = false
                                },
                                enabled = canDrink,
                                shape = RoundedCornerShape(10.dp),
                                color = if (canDrink) tierColor.copy(alpha = 0.2f) else ObsidianElevated,
                                border = BorderStroke(1.dp, if (canDrink) tierColor else ObsidianBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("use_${tier.id}_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${tier.rarityLabelFr} +${tier.battleHealHp} ($count)",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (canDrink) tierColor else MistSlate,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 3.dp)
                ) {
                    itemsIndexed(battle.player.hand) { idx, card ->
                        MonsterCardTile(
                            card = card,
                            selected = battle.selectedHandIndex == idx,
                            onInspect = { inspectedBattleCard = card },
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectHandCard(idx)
                            },
                            modifier = Modifier
                                .width(126.dp)
                                .testTag("hand_card_$idx")
                        )
                    }
                }
            }
        }
        }

        // 2D Monster Attack VFX Overlay Canvas (Projectile Beam + Slash + Shockwave Burst)
        val playingVfx = activeVfx
        if (playingVfx != null) {
            BattleAttackVfxOverlay(
                vfx = playingVfx,
                progress = vfxProgress.value,
                modifier = Modifier.fillMaxSize()
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .safeDrawingPadding()
                .padding(top = 64.dp, start = 16.dp, end = 16.dp)
        )
    }
}

@Composable
private fun BattleAttackVfxOverlay(
    vfx: AttackVfxEvent,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val fxColor = elementColor(vfx.element)
    val slotXFrac = { slot: Int ->
        when (slot) {
            0 -> 0.20f
            1 -> 0.50f
            2 -> 0.80f
            else -> 0.50f
        }
    }
    val startYFrac = when {
        vfx.attackerSlot == -1 -> 0.72f
        vfx.attackerIsPlayer -> 0.55f
        else -> 0.26f
    }
    val endYFrac = when {
        vfx.defenderSlot == null && vfx.attackerIsPlayer -> 0.11f
        vfx.defenderSlot == null && !vfx.attackerIsPlayer -> 0.72f
        vfx.attackerIsPlayer -> 0.26f
        else -> 0.55f
    }
    val startXFrac = if (vfx.attackerSlot < 0) 0.50f else slotXFrac(vfx.attackerSlot)
    val endXFrac = if (vfx.defenderSlot == null) 0.50f else slotXFrac(vfx.defenderSlot)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val start = Offset(w * startXFrac, h * startYFrac)
        val end = Offset(w * endXFrac, h * endYFrac)

        val travelT = (progress / 0.55f).coerceIn(0f, 1f)
        val impactT = ((progress - 0.45f) / 0.55f).coerceIn(0f, 1f)
        val arcLift = sin(travelT * PI).toFloat() * h * 0.08f
        val groundPos = Offset(
            x = start.x + (end.x - start.x) * travelT,
            y = start.y + (end.y - start.y) * travelT
        )
        val curr = Offset(groundPos.x, groundPos.y - arcLift)
        val midCtrl = Offset(
            x = (start.x + end.x) * 0.5f,
            y = (start.y + end.y) * 0.5f - h * 0.09f
        )

        // Glowing 3D Parabolic Projectile Arc + Ground Shadow
        if (travelT < 1f) {
            drawOval(
                color = Color.Black.copy(alpha = 0.45f),
                topLeft = Offset(groundPos.x - 22f, groundPos.y - 8f),
                size = Size(44f, 16f)
            )
            val arcPath = Path().apply {
                moveTo(start.x, start.y)
                quadraticTo(
                    start.x + (midCtrl.x - start.x) * travelT,
                    start.y + (midCtrl.y - start.y) * travelT,
                    curr.x,
                    curr.y
                )
            }
            drawPath(
                path = arcPath,
                color = fxColor.copy(alpha = 0.85f),
                style = Stroke(width = 10f, cap = StrokeCap.Round)
            )
            drawPath(
                path = arcPath,
                color = Color.White.copy(alpha = 0.92f),
                style = Stroke(width = 4f, cap = StrokeCap.Round)
            )
            val projScale = 0.82f + 0.35f * sin(travelT * PI).toFloat()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, fxColor, Color.Transparent),
                    center = curr,
                    radius = 44f * projScale
                ),
                radius = 44f * projScale,
                center = curr
            )
        }

        // 3D Foreshortened Ground Impact Shockwave, Slash Arc & Radial Particles
        if (impactT > 0f) {
            val fadeAlpha = (1f - impactT).coerceIn(0f, 1f)
            val shockRadius = 26f + impactT * 115f

            drawOval(
                color = fxColor.copy(alpha = fadeAlpha * 0.85f),
                topLeft = Offset(end.x - shockRadius, end.y - shockRadius * 0.46f),
                size = Size(shockRadius * 2f, shockRadius * 0.92f),
                style = Stroke(width = 8f * fadeAlpha + 2f)
            )
            drawOval(
                color = Color.White.copy(alpha = fadeAlpha * 0.55f),
                topLeft = Offset(end.x - shockRadius * 0.65f, end.y - shockRadius * 0.30f),
                size = Size(shockRadius * 1.3f, shockRadius * 0.60f),
                style = Stroke(width = 3f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = fadeAlpha * 0.7f), fxColor.copy(alpha = fadeAlpha * 0.35f), Color.Transparent),
                    center = end,
                    radius = shockRadius * 0.85f
                ),
                radius = shockRadius * 0.85f,
                center = end
            )

            // Cross Slash Arc for strikes / blasts
            if (vfx.effectKind == AttackEffectKind.STRIKE ||
                vfx.effectKind == AttackEffectKind.PIERCE_LANCE ||
                vfx.effectKind == AttackEffectKind.VOID_NOVA
            ) {
                val slashSize = 58f + impactT * 24f
                val path = Path().apply {
                    moveTo(end.x - slashSize, end.y - slashSize * 0.5f)
                    quadraticTo(end.x, end.y - slashSize * 0.9f, end.x + slashSize, end.y + slashSize * 0.5f)
                }
                drawPath(
                    path = path,
                    color = Color.White.copy(alpha = fadeAlpha),
                    style = Stroke(width = 7f, cap = StrokeCap.Round)
                )
            }

            // 10 Elemental Burst Sparks
            for (i in 0 until 10) {
                val angle = (i * (2.0 * PI / 10.0)) + impactT * 0.6
                val dist = 24f + impactT * 95f
                val sparkPos = Offset(
                    x = end.x + (cos(angle) * dist).toFloat(),
                    y = end.y + (sin(angle) * dist).toFloat()
                )
                drawCircle(
                    color = if (i % 2 == 0) fxColor.copy(alpha = fadeAlpha) else SolarGold.copy(alpha = fadeAlpha),
                    radius = 7f * fadeAlpha + 2f,
                    center = sparkPos
                )
            }
        }
    }
}

@Composable
private fun BattleInspectCardDialog(
    card: MonsterCard,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val elemColor = elementColor(card.element)
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ObsidianCard,
            border = BorderStroke(1.5.dp, elemColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = artDrawableRes(card.artKey)),
                        contentDescription = card.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = card.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = FrostWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${s.elementName(card.element)} · ${s.rarityName(card.rarity)} · ${card.manaCost} Mana",
                            style = MaterialTheme.typography.bodySmall,
                            color = elemColor
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "⚔ ${card.effectiveAttack}   🛡 ${card.effectiveDefense}   ·   ${s.abilityName(card.ability)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SolarGold
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = s.abilityDesc(card.ability),
                    style = MaterialTheme.typography.bodySmall,
                    color = MistSlate
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = s.cardThreeAttacksTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = ArcaneCyan,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                card.attacks.forEachIndexed { idx, atk ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ObsidianElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${idx + 1}. ${atk.name}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = FrostWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = atk.description,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistSlate
                                )
                            }
                            Text(
                                text = "⚔${card.effectiveAttack + atk.damageBonus}",
                                style = MaterialTheme.typography.labelLarge,
                                color = SolarGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = elemColor, contentColor = ObsidianAbyss),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Text(s.close, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun boardMonsterToInspectCard(monster: BoardMonster): MonsterCard {
    val seed = SeedCatalog.cardById(monster.cardId)
    return (seed ?: MonsterCard(
        id = monster.cardId,
        name = monster.name,
        title = "",
        element = monster.element,
        rarity = com.example.model.CardRarity.COMMUNE,
        manaCost = 1,
        baseAttack = monster.attack,
        baseDefense = monster.maxDefense,
        ability = monster.ability,
        lore = "",
        artKey = monster.artKey,
        level = 1,
        copies = 1,
        unlocked = true,
        inDeck = true,
        unlockCostShards = 0
    )).copy(
        name = monster.name,
        baseAttack = monster.attack,
        baseDefense = monster.defense,
        level = 1,
        evolutionNames = emptyList()
    )
}
