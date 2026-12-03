package com.example.battle

import com.example.data.DuelBoardSlotDoc
import com.example.data.DuelRoomDoc
import com.example.data.SeedCatalog
import com.example.model.AdventureCitySpec
import com.example.model.AdventureSeason
import com.example.model.AttackEffectKind
import com.example.model.CardRarity
import com.example.model.ElementType
import com.example.model.MonsterAbility
import com.example.model.MonsterCard
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

object BattleEngine {

    private data class AiChampion(
        val name: String,
        val avatarId: String,
        val frame: com.example.model.AvatarFrameStyle
    )

    private val aiOpponents = listOf(
        AiChampion("Archimage Kael", "pyro", com.example.model.AvatarFrameStyle.INFERNO_RING),
        AiChampion("Valkyrie Lyra", "valkyrie", com.example.model.AvatarFrameStyle.SOLAR_CROWN),
        AiChampion("Seigneur Malakor", "cursed", com.example.model.AvatarFrameStyle.CURSED_THORN),
        AiChampion("Impératrice Sylia", "cryo", com.example.model.AvatarFrameStyle.FROST_HALO),
        AiChampion("Gardien Thorne", "terra", com.example.model.AvatarFrameStyle.VOID_SIGIL)
    )

    fun createAiBattle(
        playerName: String,
        playerDeck: List<MonsterCard>,
        playerElement: ElementType = ElementType.FEU,
        arenaTheme: com.example.model.ArenaTheme = com.example.model.ArenaTheme.VOLCANO,
        playerAvatarId: String = "pyro",
        playerFrame: com.example.model.AvatarFrameStyle = com.example.model.AvatarFrameStyle.SOLAR_CROWN
    ): BattleState {
        val shuffledPlayerDeck = (playerDeck + playerDeck).shuffled(Random(System.currentTimeMillis()))
        val playerHand = shuffledPlayerDeck.take(4)
        val playerDraw = shuffledPlayerDeck.drop(4)

        val aiPool = SeedCatalog.aiAvailablePool.shuffled(Random(System.nanoTime())).take(6)
        val shuffledAiDeck = (aiPool + aiPool).shuffled()
        val aiHand = shuffledAiDeck.take(4)
        val aiDraw = shuffledAiDeck.drop(4)

        val champ = aiOpponents.random()

        return BattleState(
            mode = BattleMode.AI_TACTICAL,
            arenaTheme = arenaTheme,
            playerAvatarId = playerAvatarId,
            playerFrame = playerFrame,
            opponentAvatarId = champ.avatarId,
            opponentFrame = champ.frame,
            turnNumber = 1,
            isPlayerTurn = true,
            turnSecondsRemaining = 30,
            playerElement = playerElement,
            heroPowerUsed = false,
            player = CombatantState(
                uid = "local_player",
                name = playerName,
                hp = 25,
                maxHp = 25,
                mana = 3,
                maxMana = 3,
                board = listOf(null, null, null),
                hand = playerHand,
                drawPile = playerDraw,
                graveyard = emptyList()
            ),
            opponent = CombatantState(
                uid = "ai_champion",
                name = champ.name,
                hp = 25,
                maxHp = 25,
                mana = 3,
                maxMana = 3,
                board = listOf(null, null, null),
                hand = aiHand,
                drawPile = aiDraw,
                graveyard = emptyList()
            ),
            combatLog = listOf("$playerName vs ${champ.name} · Duel 1")
        )
    }

    fun createAdventureBattle(
        playerName: String,
        playerDeck: List<MonsterCard>,
        playerElement: ElementType,
        playerAvatarId: String,
        playerFrame: com.example.model.AvatarFrameStyle,
        city: AdventureCitySpec,
        wildCard: MonsterCard?,
        season: AdventureSeason? = null
    ): BattleState {
        val shuffledPlayerDeck = (playerDeck + playerDeck).shuffled(Random(System.currentTimeMillis()))
        val playerHand = shuffledPlayerDeck.take(4)
        val playerDraw = shuffledPlayerDeck.drop(4)

        val isWild = wildCard != null
        val order = city.cityId.orderIndex
        val wildBoard: List<BoardMonster?>
        val aiHand: List<MonsterCard>
        val aiDraw: List<MonsterCard>
        val oppHp: Int
        val oppMaxMana: Int

        if (isWild) {
            val wild = wildCard!!
            val wildAtk = wild.effectiveAttack + (order - 1) / 3
            val wildDef = wild.effectiveDefense + 3 + (order - 1)
            val soloWild = BoardMonster(
                instanceId = "wild_solo_${wild.id}",
                cardId = wild.id,
                name = wild.name,
                element = wild.element,
                attack = wildAtk,
                defense = wildDef,
                maxDefense = wildDef,
                ability = wild.ability,
                canAttack = true,
                artKey = wild.artKey
            )
            wildBoard = listOf(null, soloWild, null)
            aiHand = emptyList()
            aiDraw = emptyList()
            oppHp = wildDef + 6 + order
            oppMaxMana = (3 + order / 4).coerceAtMost(6)
        } else {
            val bossDeck = city.bossDeckCardIds.mapNotNull { SeedCatalog.cardById(it) }
                .ifEmpty { SeedCatalog.aiAvailablePool.take(6) }
            val scaledLevel = (order * 3).coerceAtMost(25)
            val leveledBossDeck = bossDeck.map { it.copy(level = scaledLevel) }
            val shuffled = (leveledBossDeck + leveledBossDeck).shuffled()
            wildBoard = listOf(null, null, null)
            aiHand = shuffled.take(4)
            aiDraw = shuffled.drop(4)
            oppHp = 22 + (order * 3)
            oppMaxMana = 3
        }

        val oppName = if (isWild) "${wildCard!!.name} (Sauvage)" else city.bossName
        val oppAvatarId = if (isWild) when (wildCard!!.element) {
            ElementType.FEU -> "pyro"
            ElementType.GLACE -> "cryo"
            ElementType.TERRE -> "terra"
            ElementType.OMBRE -> "shadow"
        } else city.bossAvatarId
        val oppFrame = if (isWild) com.example.model.AvatarFrameStyle.VOID_SIGIL else city.bossFrame

        return BattleState(
            mode = BattleMode.AI_TACTICAL,
            arenaTheme = city.arenaTheme,
            playerAvatarId = playerAvatarId,
            playerFrame = playerFrame,
            opponentAvatarId = oppAvatarId,
            opponentFrame = oppFrame,
            turnNumber = 1,
            isPlayerTurn = true,
            turnSecondsRemaining = 30,
            playerElement = playerElement,
            heroPowerUsed = false,
            player = CombatantState(
                uid = "local_player",
                name = playerName,
                hp = 25,
                maxHp = 25,
                mana = 3,
                maxMana = 3,
                board = listOf(null, null, null),
                hand = playerHand,
                drawPile = playerDraw,
                graveyard = emptyList()
            ),
            opponent = CombatantState(
                uid = if (isWild) "wild_${wildCard!!.id}" else "boss_${city.cityId.id}",
                name = oppName,
                hp = oppHp,
                maxHp = oppHp,
                mana = oppMaxMana,
                maxMana = oppMaxMana,
                board = wildBoard,
                hand = aiHand,
                drawPile = aiDraw,
                graveyard = emptyList()
            ),
            combatLog = listOf(
                if (isWild) "${city.name} · Combat 1v1 contre ${wildCard!!.name} !"
                else "${city.name} · $playerName vs $oppName"
            ),
            adventureCityId = city.cityId.id,
            adventureEncounterKind = if (isWild) "WILD" else "BOSS",
            adventureTargetCardId = wildCard?.id ?: "",
            adventureSeason = season
        )
    }

    fun createAdventureTrainerBattle(
        playerName: String,
        playerDeck: List<MonsterCard>,
        playerElement: ElementType,
        playerAvatarId: String,
        playerFrame: com.example.model.AvatarFrameStyle,
        city: AdventureCitySpec,
        season: AdventureSeason? = null
    ): BattleState {
        val shuffledPlayerDeck = (playerDeck + playerDeck).shuffled(Random(System.currentTimeMillis()))
        val playerHand = shuffledPlayerDeck.take(4)
        val playerDraw = shuffledPlayerDeck.drop(4)

        val order = city.cityId.orderIndex
        val trainerDeck = city.bossDeckCardIds.take(4).mapNotNull { SeedCatalog.cardById(it) }
            .ifEmpty { SeedCatalog.aiAvailablePool.take(4) }
        val scaledLevel = (order * 2).coerceIn(1, 18)
        val leveledDeck = trainerDeck.map { it.copy(level = scaledLevel) }
        val shuffledOpp = (leveledDeck + leveledDeck).shuffled()

        return BattleState(
            mode = BattleMode.AI_TACTICAL,
            arenaTheme = city.arenaTheme,
            playerAvatarId = playerAvatarId,
            playerFrame = playerFrame,
            opponentAvatarId = city.rivalTrainerAvatarId,
            opponentFrame = com.example.model.AvatarFrameStyle.SOLAR_CROWN,
            turnNumber = 1,
            isPlayerTurn = true,
            turnSecondsRemaining = 30,
            playerElement = playerElement,
            heroPowerUsed = false,
            player = CombatantState(
                uid = "local_player",
                name = playerName,
                hp = 25,
                maxHp = 25,
                mana = 3,
                maxMana = 3,
                board = listOf(null, null, null),
                hand = playerHand,
                drawPile = playerDraw,
                graveyard = emptyList()
            ),
            opponent = CombatantState(
                uid = "trainer_${city.cityId.id}",
                name = city.rivalTrainerName,
                hp = 18 + order * 2,
                maxHp = 18 + order * 2,
                mana = 3,
                maxMana = 3,
                board = listOf(null, null, null),
                hand = shuffledOpp.take(4),
                drawPile = shuffledOpp.drop(4),
                graveyard = emptyList()
            ),
            combatLog = listOf("Défi Évocateur · ${city.rivalTrainerName} (${city.name}) !"),
            adventureCityId = city.cityId.id,
            adventureEncounterKind = "TRAINER",
            adventureTargetCardId = "",
            adventureSeason = season
        )
    }

    fun initCloudBattleFromRoom(
        room: DuelRoomDoc,
        myUid: String,
        myDeck: List<MonsterCard>,
        playerElement: ElementType = ElementType.FEU,
        arenaTheme: com.example.model.ArenaTheme = com.example.model.ArenaTheme.COLISEUM,
        playerAvatarId: String = "pyro",
        playerFrame: com.example.model.AvatarFrameStyle = com.example.model.AvatarFrameStyle.SOLAR_CROWN
    ): BattleState {
        val isHost = room.hostUid == myUid
        val shuffledDeck = (myDeck + myDeck).shuffled(Random(System.currentTimeMillis()))
        val initialHand = shuffledDeck.take(4)
        val initialDraw = shuffledDeck.drop(4)
        val oppPreset = if (isHost) "shadow" else "valkyrie"

        return syncFromCloudRoom(
            current = BattleState(
                duelId = room.id,
                roomCode = room.roomCode,
                isHostInCloud = isHost,
                mode = BattleMode.CLOUD_MULTIPLAYER,
                arenaTheme = arenaTheme,
                playerAvatarId = playerAvatarId,
                playerFrame = playerFrame,
                opponentAvatarId = oppPreset,
                opponentFrame = com.example.model.AvatarFrameStyle.VOID_SIGIL,
                playerElement = playerElement,
                heroPowerUsed = false,
                player = CombatantState(
                    uid = myUid,
                    name = if (isHost) room.hostName else room.guestName,
                    hand = initialHand,
                    drawPile = initialDraw,
                    graveyard = emptyList()
                ),
                opponent = CombatantState(
                    uid = if (isHost) room.guestUid else room.hostUid,
                    name = if (isHost) room.guestName else room.hostName
                )
            ),
            room = room,
            myUid = myUid
        )
    }

    fun syncFromCloudRoom(
        current: BattleState,
        room: DuelRoomDoc,
        myUid: String
    ): BattleState {
        val isHost = room.hostUid == myUid
        val myHp = (if (isHost) room.hostHp else room.guestHp).toInt()
        val oppHp = (if (isHost) room.guestHp else room.hostHp).toInt()
        val myMana = (if (isHost) room.hostMana else room.guestMana).toInt()
        val oppMana = (if (isHost) room.guestMana else room.hostMana).toInt()
        val myMaxMana = (if (isHost) room.hostMaxMana else room.guestMaxMana).toInt()
        val oppMaxMana = (if (isHost) room.guestMaxMana else room.hostMaxMana).toInt()

        val myBoardSlots = slotListToBoard(if (isHost) room.hostSlots() else room.guestSlots())
        val oppBoardSlots = slotListToBoard(if (isHost) room.guestSlots() else room.hostSlots())

        val wasMyTurn = current.isPlayerTurn
        val nowMyTurn = room.turnUid == myUid && room.status == "active"
        val turnJustStartedForMe = !wasMyTurn && nowMyTurn && room.turnNumber.toInt() > current.turnNumber

        val events = mutableListOf<DamageEvent>()
        var fatigueDamage = 0
        val updatedPlayer = if (turnJustStartedForMe) {
            val (drawnPlayer, fatigued) = drawOneCard(
                current.player.copy(
                    hp = myHp,
                    mana = myMana,
                    maxMana = myMaxMana,
                    board = myBoardSlots
                )
            )
            if (fatigued) {
                fatigueDamage = 2
                events += DamageEvent(
                    id = System.nanoTime(),
                    label = "-2 PV (Fatigue)",
                    isHeal = false,
                    targetIsPlayerHero = true
                )
            }
            drawnPlayer
        } else {
            current.player.copy(
                hp = myHp,
                mana = myMana,
                maxMana = myMaxMana,
                board = myBoardSlots
            )
        }

        val finalMyHp = max(0, updatedPlayer.hp - fatigueDamage)
        val winner = when {
            room.status == "finished" && room.winnerUid == myUid -> BattleWinner.PLAYER
            room.status == "finished" && room.winnerUid.isNotEmpty() -> BattleWinner.OPPONENT
            finalMyHp <= 0 -> BattleWinner.OPPONENT
            oppHp <= 0 -> BattleWinner.PLAYER
            else -> BattleWinner.NONE
        }

        val logs = if (room.lastActionLog.isNotBlank() && current.combatLog.firstOrNull() != room.lastActionLog) {
            (listOf(room.lastActionLog) + current.combatLog).take(6)
        } else {
            current.combatLog
        }

        val emoteText = if (room.lastEmote.isNotBlank() && room.lastEmoteSenderUid != myUid) {
            "${if (isHost) room.guestName else room.hostName} : ${room.lastEmote}"
        } else {
            current.latestEmote
        }

        return current.copy(
            duelId = room.id,
            roomCode = room.roomCode,
            isHostInCloud = isHost,
            turnNumber = room.turnNumber.toInt(),
            isPlayerTurn = nowMyTurn,
            turnSecondsRemaining = if (nowMyTurn && !wasMyTurn) 30 else current.turnSecondsRemaining,
            heroPowerUsed = if (turnJustStartedForMe) false else current.heroPowerUsed,
            player = updatedPlayer.copy(hp = finalMyHp),
            opponent = current.opponent.copy(
                uid = if (isHost) room.guestUid else room.hostUid,
                name = if (isHost) room.guestName else room.hostName,
                hp = oppHp,
                mana = oppMana,
                maxMana = oppMaxMana,
                board = oppBoardSlots
            ),
            selectedHandIndex = if (!nowMyTurn) null else current.selectedHandIndex,
            selectedPlayerSlot = if (!nowMyTurn) null else current.selectedPlayerSlot,
            combatLog = logs,
            damageEvents = if (events.isNotEmpty()) events else current.damageEvents,
            latestEmote = emoteText,
            winner = winner
        )
    }

    private fun slotListToBoard(docs: List<DuelBoardSlotDoc>): List<BoardMonster?> {
        val result = MutableList<BoardMonster?>(3) { null }
        docs.forEach { slot ->
            val idx = slot.slotIndex.toInt()
            if (idx in 0..2 && slot.cardId.isNotBlank()) {
                result[idx] = BoardMonster(
                    instanceId = "${slot.cardId}_$idx",
                    cardId = slot.cardId,
                    name = slot.name,
                    element = ElementType.safeValueOf(slot.element),
                    attack = slot.attack.toInt(),
                    defense = slot.defense.toInt(),
                    maxDefense = slot.maxDefense.toInt(),
                    ability = MonsterAbility.safeValueOf(slot.ability),
                    canAttack = slot.readyToAttack && !slot.frozen,
                    frozen = slot.frozen,
                    artKey = slot.artKey
                )
            }
        }
        return result
    }

    fun boardToSlotMaps(board: List<BoardMonster?>): List<Map<String, Any>> {
        return board.mapIndexedNotNull { index, monster ->
            monster?.let {
                DuelBoardSlotDoc(
                    slotIndex = index.toLong(),
                    cardId = it.cardId,
                    name = it.name,
                    element = it.element.name,
                    attack = it.attack.toLong(),
                    defense = it.defense.toLong(),
                    maxDefense = it.maxDefense.toLong(),
                    ability = it.ability.name,
                    readyToAttack = it.canAttack,
                    frozen = it.frozen,
                    artKey = it.artKey
                ).toMap()
            }
        }
    }

    fun computeAttackPreview(
        attacker: BoardMonster,
        target: BoardMonster?,
        opponentHasGuard: Boolean,
        attackIndex: Int = 0
    ): AttackPreview {
        val atk = attacker.attacks.getOrElse(attackIndex) { attacker.attacks.first() }
        val baseAttack = attacker.attack + atk.damageBonus
        if (target == null) {
            return AttackPreview(
                totalDamage = baseAttack,
                hasElementalBonus = false,
                willKill = false,
                pierceDamage = 0,
                blockedByGuard = opponentHasGuard
            )
        }
        val blocked = opponentHasGuard && target.ability != MonsterAbility.BOUCLIER
        val bonus = attacker.element.hasAdvantageOver(target.element)
        val totalDmg = baseAttack + if (bonus) 2 else 0
        val remaining = target.defense - totalDmg
        val hasPierce = attacker.ability == MonsterAbility.PERCEE || atk.effectKind == AttackEffectKind.PIERCE_LANCE
        val pierce = if (hasPierce && remaining < 0) -remaining else 0
        return AttackPreview(
            totalDamage = totalDmg,
            hasElementalBonus = bonus,
            willKill = remaining <= 0,
            pierceDamage = pierce,
            blockedByGuard = blocked
        )
    }

    fun summonMonster(
        state: BattleState,
        isPlayerActor: Boolean,
        handIndex: Int,
        targetSlot: Int
    ): Pair<BattleState, String>? {
        val actor = if (isPlayerActor) state.player else state.opponent
        val defender = if (isPlayerActor) state.opponent else state.player
        if (handIndex !in actor.hand.indices) return null
        if (targetSlot !in 0..2 || actor.board[targetSlot] != null) return null

        val card = actor.hand[handIndex]
        if (actor.mana < card.manaCost) return null

        val summoned = BoardMonster(
            instanceId = "${card.id}_${System.nanoTime()}",
            cardId = card.id,
            name = card.displayName,
            element = card.element,
            attack = card.effectiveAttack,
            defense = card.effectiveDefense,
            maxDefense = card.effectiveDefense,
            ability = card.ability,
            canAttack = card.ability == MonsterAbility.FURIE,
            frozen = false,
            artKey = card.artKey
        )

        val newBoard = actor.board.toMutableList().apply { this[targetSlot] = summoned }
        val newHand = actor.hand.toMutableList().apply { removeAt(handIndex) }
        val defenderBoard = defender.board.toMutableList()
        val defenderGraveyard = defender.graveyard.toMutableList()
        val events = mutableListOf<DamageEvent>()

        var newDefenderHp = defender.hp
        var logMsg = "${actor.name} ✦ ${card.displayName} (${card.effectiveAttack}/${card.effectiveDefense})"

        if (card.ability == MonsterAbility.BRULURE) {
            newDefenderHp = max(0, defender.hp - 2)
            events += DamageEvent(
                id = System.nanoTime(),
                label = "-2 PV",
                isHeal = false,
                targetIsOpponentHero = isPlayerActor,
                targetIsPlayerHero = !isPlayerActor
            )
            // Also scorch opposing lane monster for 1 damage if present
            val laneTarget = defenderBoard[targetSlot]
            if (laneTarget != null) {
                val remDef = laneTarget.defense - 1
                if (remDef <= 0) {
                    defenderBoard[targetSlot] = null
                    defenderGraveyard += toGraveyardCard(laneTarget)
                } else {
                    defenderBoard[targetSlot] = laneTarget.copy(defense = remDef)
                }
                events += DamageEvent(
                    id = System.nanoTime() + 1,
                    label = "-1",
                    isHeal = false,
                    targetSlot = targetSlot,
                    targetIsOpponentBoard = isPlayerActor
                )
            }
            logMsg += " · 🔥 -2"
        } else if (card.ability == MonsterAbility.MALEDICTION) {
            newDefenderHp = max(0, newDefenderHp - 2)
            for (i in defenderBoard.indices) {
                val enemy = defenderBoard[i]
                if (enemy != null) {
                    defenderBoard[i] = enemy.copy(attack = max(1, enemy.attack - 1))
                }
            }
            events += DamageEvent(
                id = System.nanoTime() + 2,
                label = "-2 PV · Malédiction",
                isHeal = false,
                targetIsOpponentHero = isPlayerActor,
                targetIsPlayerHero = !isPlayerActor
            )
            logMsg += " · 💀 -1/-2"
        }

        val updatedActor = actor.copy(mana = actor.mana - card.manaCost, board = newBoard, hand = newHand)
        val updatedDefender = defender.copy(hp = newDefenderHp, board = defenderBoard, graveyard = defenderGraveyard)

        val soloWildCleared = state.adventureEncounterKind == "WILD" && isPlayerActor && updatedDefender.board.all { it == null }
        val winner = when {
            isPlayerActor && (updatedDefender.hp <= 0 || soloWildCleared) -> BattleWinner.PLAYER
            !isPlayerActor && updatedDefender.hp <= 0 -> BattleWinner.OPPONENT
            else -> BattleWinner.NONE
        }

        val newState = if (isPlayerActor) {
            state.copy(
                player = updatedActor,
                opponent = updatedDefender,
                selectedHandIndex = null,
                selectedPlayerSlot = null,
                combatLog = (listOf(logMsg) + state.combatLog).take(6),
                damageEvents = events,
                winner = winner
            )
        } else {
            state.copy(
                player = updatedDefender,
                opponent = updatedActor,
                combatLog = (listOf(logMsg) + state.combatLog).take(6),
                damageEvents = events,
                winner = winner
            )
        }
        return newState to logMsg
    }

    fun useHeroPower(
        state: BattleState,
        element: ElementType
    ): Pair<BattleState, String>? {
        if (!state.isPlayerTurn || state.winner != BattleWinner.NONE || state.heroPowerUsed) return null
        if (state.player.mana < 2) return null

        val actor = state.player
        val opp = state.opponent
        val events = mutableListOf<DamageEvent>()
        var updatedPlayer = actor.copy(mana = actor.mana - 2)
        var updatedOpponent = opp
        val logMsg: String

        when (element) {
            ElementType.FEU -> {
                val newHp = max(0, opp.hp - 2)
                updatedOpponent = opp.copy(hp = newHp)
                events += DamageEvent(
                    id = System.nanoTime(),
                    label = "-2 PV",
                    isHeal = false,
                    targetIsOpponentHero = true
                )
                logMsg = "${actor.name} · 🔥 -2 PV"
            }
            ElementType.GLACE -> {
                val targetIdx = actor.board.indexOfFirst { it != null }
                if (targetIdx != -1) {
                    val m = actor.board[targetIdx]!!
                    val buffed = m.copy(
                        defense = m.defense + 2,
                        maxDefense = m.maxDefense + 2,
                        attack = m.attack + 1
                    )
                    val nextBoard = actor.board.toMutableList().apply { this[targetIdx] = buffed }
                    updatedPlayer = updatedPlayer.copy(board = nextBoard)
                    events += DamageEvent(
                        id = System.nanoTime(),
                        label = "+1/+2",
                        isHeal = true,
                        targetSlot = targetIdx,
                        targetIsOpponentBoard = false
                    )
                    logMsg = "${actor.name} · ❄ ${m.name} (+1/+2)"
                } else {
                    val healed = min(actor.maxHp, actor.hp + 2)
                    updatedPlayer = updatedPlayer.copy(hp = healed)
                    events += DamageEvent(
                        id = System.nanoTime(),
                        label = "+2 PV",
                        isHeal = true,
                        targetIsPlayerHero = true
                    )
                    logMsg = "${actor.name} · ❄ +2 PV"
                }
            }
            ElementType.TERRE -> {
                val healed = min(actor.maxHp, actor.hp + 3)
                updatedPlayer = updatedPlayer.copy(hp = healed)
                events += DamageEvent(
                    id = System.nanoTime(),
                    label = "+3 PV",
                    isHeal = true,
                    targetIsPlayerHero = true
                )
                logMsg = "${actor.name} · 🌿 +3 PV"
            }
            ElementType.OMBRE -> {
                val (drawnPlayer, fatigued) = drawOneCard(updatedPlayer)
                val finalHp = if (fatigued) max(0, drawnPlayer.hp - 2) else drawnPlayer.hp
                updatedPlayer = drawnPlayer.copy(hp = finalHp)
                val oppHp = max(0, opp.hp - 1)
                updatedOpponent = opp.copy(hp = oppHp)
                events += DamageEvent(
                    id = System.nanoTime(),
                    label = "-1 PV",
                    isHeal = false,
                    targetIsOpponentHero = true
                )
                if (fatigued) {
                    events += DamageEvent(
                        id = System.nanoTime() + 1,
                        label = "-2 PV",
                        isHeal = false,
                        targetIsPlayerHero = true
                    )
                }
                logMsg = "${actor.name} · 🌑 +1 🃏 / -1 PV"
            }
        }

        val soloWildCleared = state.adventureEncounterKind == "WILD" && updatedOpponent.board.all { it == null }
        val winner = when {
            updatedOpponent.hp <= 0 || soloWildCleared -> BattleWinner.PLAYER
            updatedPlayer.hp <= 0 -> BattleWinner.OPPONENT
            else -> BattleWinner.NONE
        }

        val vfxList = listOf(
            AttackVfxEvent(
                id = System.nanoTime(),
                element = element,
                effectKind = when (element) {
                    ElementType.FEU -> AttackEffectKind.BURN_BLAST
                    ElementType.GLACE -> AttackEffectKind.FROST_BIND
                    ElementType.TERRE -> AttackEffectKind.SHIELD_WALL
                    ElementType.OMBRE -> AttackEffectKind.LIFE_DRAIN
                },
                attackerIsPlayer = true,
                attackerSlot = -1,
                defenderSlot = if (element == ElementType.GLACE && actor.board.any { it != null }) {
                    actor.board.indexOfFirst { it != null }
                } else null,
                damageLabel = logMsg.substringAfter("· ").take(12)
            )
        )

        val nextState = state.copy(
            heroPowerUsed = true,
            player = updatedPlayer,
            opponent = updatedOpponent,
            selectedHandIndex = null,
            selectedPlayerSlot = null,
            selectedAttackIndex = 0,
            combatLog = (listOf(logMsg) + state.combatLog).take(6),
            damageEvents = events,
            attackVfxList = vfxList,
            winner = winner
        )
        return nextState to logMsg
    }

    fun usePotionInBattle(
        state: BattleState,
        tier: com.example.model.PotionTier
    ): Pair<BattleState, String>? {
        if (!state.isPlayerTurn || state.winner != BattleWinner.NONE) return null
        val actor = state.player
        if (actor.hp >= actor.maxHp) return null
        val healedHp = min(actor.maxHp, actor.hp + tier.battleHealHp)
        val gained = healedHp - actor.hp
        val logMsg = "${actor.name} utilise ${tier.labelFr} (+$gained PV)"
        val nextState = state.copy(
            player = actor.copy(hp = healedHp),
            combatLog = (listOf(logMsg) + state.combatLog).take(6),
            damageEvents = listOf(
                DamageEvent(
                    id = System.nanoTime(),
                    label = "+$gained PV",
                    isHeal = true,
                    targetIsPlayerHero = true
                )
            ),
            attackVfxList = listOf(
                AttackVfxEvent(
                    id = System.nanoTime(),
                    element = ElementType.TERRE,
                    effectKind = AttackEffectKind.LIFE_DRAIN,
                    attackerIsPlayer = true,
                    attackerSlot = -1,
                    defenderSlot = null,
                    damageLabel = "+$gained PV"
                )
            )
        )
        return nextState to logMsg
    }

    fun hasGuardOnBoard(combatant: CombatantState): Boolean =
        combatant.board.any { it?.ability == MonsterAbility.BOUCLIER }

    fun attackTarget(
        state: BattleState,
        isPlayerActor: Boolean,
        attackerSlot: Int,
        defenderSlot: Int?, // null = direct Hero attack
        attackIndex: Int = 0
    ): Pair<BattleState, String>? {
        val actor = if (isPlayerActor) state.player else state.opponent
        val defender = if (isPlayerActor) state.opponent else state.player

        if (attackerSlot !in 0..2) return null
        val attacker = actor.board[attackerSlot] ?: return null
        if (!attacker.canAttack || attacker.frozen) return null

        val chosenAttack = attacker.attacks.getOrElse(attackIndex) { attacker.attacks.first() }
        if (actor.mana < chosenAttack.manaCost) return null

        val actorBoard = actor.board.toMutableList()
        val defenderBoard = defender.board.toMutableList()
        val actorGraveyard = actor.graveyard.toMutableList()
        val defenderGraveyard = defender.graveyard.toMutableList()
        val events = mutableListOf<DamageEvent>()
        val vfxList = mutableListOf<AttackVfxEvent>()

        var actorHp = actor.hp
        var defenderHp = defender.hp
        val actorMana = actor.mana - chosenAttack.manaCost
        val logMsg: String
        val attackPower = attacker.attack + chosenAttack.damageBonus

        if (defenderSlot == null) {
            if (hasGuardOnBoard(defender)) return null
            var heroDmg = attackPower
            if (chosenAttack.effectKind == AttackEffectKind.BURN_BLAST) {
                heroDmg += 2
            }
            defenderHp = max(0, defenderHp - heroDmg)
            events += DamageEvent(
                id = System.nanoTime(),
                label = "-$heroDmg PV",
                isHeal = false,
                targetIsOpponentHero = isPlayerActor,
                targetIsPlayerHero = !isPlayerActor
            )
            if (attacker.ability == MonsterAbility.VOL_DE_VIE || chosenAttack.effectKind == AttackEffectKind.LIFE_DRAIN) {
                val healAmt = min(3, heroDmg)
                actorHp = minOf(actor.maxHp, actorHp + healAmt)
                events += DamageEvent(
                    id = System.nanoTime() + 1,
                    label = "+$healAmt PV",
                    isHeal = true,
                    targetIsPlayerHero = isPlayerActor,
                    targetIsOpponentHero = !isPlayerActor
                )
            }
            val bonusDef = if (chosenAttack.effectKind == AttackEffectKind.SHIELD_WALL) 2 else 0
            actorBoard[attackerSlot] = attacker.copy(
                defense = attacker.defense + bonusDef,
                maxDefense = attacker.maxDefense + bonusDef,
                canAttack = false
            )
            vfxList += AttackVfxEvent(
                id = System.nanoTime() + 5,
                element = attacker.element,
                effectKind = chosenAttack.effectKind,
                attackerIsPlayer = isPlayerActor,
                attackerSlot = attackerSlot,
                defenderSlot = null,
                damageLabel = "-$heroDmg PV"
            )
            logMsg = "${attacker.name} [${chosenAttack.name}] ⚔ ${defender.name} (-$heroDmg PV)"
        } else {
            if (defenderSlot !in 0..2) return null
            val target = defender.board[defenderSlot] ?: return null
            if (hasGuardOnBoard(defender) && target.ability != MonsterAbility.BOUCLIER) return null

            val bonusAtk = if (attacker.element.hasAdvantageOver(target.element)) 2 else 0
            val totalAtk = attackPower + bonusAtk

            val remainingTargetDef = target.defense - totalAtk
            val remainingAttackerDef = attacker.defense - target.attack

            events += DamageEvent(
                id = System.nanoTime(),
                label = if (remainingTargetDef <= 0) "KO!" else "-$totalAtk",
                isHeal = false,
                targetSlot = defenderSlot,
                targetIsOpponentBoard = isPlayerActor
            )

            if ((attacker.ability == MonsterAbility.PERCEE || chosenAttack.effectKind == AttackEffectKind.PIERCE_LANCE) && remainingTargetDef < 0) {
                val pierce = -remainingTargetDef
                defenderHp = max(0, defenderHp - pierce)
                events += DamageEvent(
                    id = System.nanoTime() + 1,
                    label = "-$pierce PV",
                    isHeal = false,
                    targetIsOpponentHero = isPlayerActor,
                    targetIsPlayerHero = !isPlayerActor
                )
            }
            if (chosenAttack.effectKind == AttackEffectKind.BURN_BLAST) {
                defenderHp = max(0, defenderHp - 2)
                events += DamageEvent(
                    id = System.nanoTime() + 2,
                    label = "-2 PV 🔥",
                    isHeal = false,
                    targetIsOpponentHero = isPlayerActor,
                    targetIsPlayerHero = !isPlayerActor
                )
            }
            if (attacker.ability == MonsterAbility.VOL_DE_VIE || chosenAttack.effectKind == AttackEffectKind.LIFE_DRAIN) {
                val healAmt = min(3, totalAtk)
                actorHp = minOf(actor.maxHp, actorHp + healAmt)
                events += DamageEvent(
                    id = System.nanoTime() + 3,
                    label = "+$healAmt PV",
                    isHeal = true,
                    targetIsPlayerHero = isPlayerActor,
                    targetIsOpponentHero = !isPlayerActor
                )
            }

            if (remainingTargetDef <= 0) {
                defenderBoard[defenderSlot] = null
                defenderGraveyard += toGraveyardCard(target)
            } else {
                val isFreezeHit = attacker.ability == MonsterAbility.GEL || chosenAttack.effectKind == AttackEffectKind.FROST_BIND
                val debuffedAtk = if (isFreezeHit) max(1, target.attack - 1) else target.attack
                defenderBoard[defenderSlot] = target.copy(
                    defense = remainingTargetDef,
                    attack = debuffedAtk,
                    frozen = target.frozen || isFreezeHit,
                    canAttack = if (isFreezeHit) false else target.canAttack
                )
            }

            // Splash adjacent enemies on VOID_NOVA
            if (chosenAttack.effectKind == AttackEffectKind.VOID_NOVA) {
                listOf(defenderSlot - 1, defenderSlot + 1).filter { it in 0..2 }.forEach { adjIdx ->
                    val adj = defenderBoard[adjIdx]
                    if (adj != null) {
                        val rem = adj.defense - 2
                        if (rem <= 0) {
                            defenderBoard[adjIdx] = null
                            defenderGraveyard += toGraveyardCard(adj)
                        } else {
                            defenderBoard[adjIdx] = adj.copy(defense = rem)
                        }
                        events += DamageEvent(
                            id = System.nanoTime() + 10 + adjIdx,
                            label = if (rem <= 0) "KO!" else "-2",
                            isHeal = false,
                            targetSlot = adjIdx,
                            targetIsOpponentBoard = isPlayerActor
                        )
                    }
                }
            }

            val bonusDef = if (chosenAttack.effectKind == AttackEffectKind.SHIELD_WALL) 2 else 0
            if (remainingAttackerDef + bonusDef <= 0) {
                actorBoard[attackerSlot] = null
                actorGraveyard += toGraveyardCard(attacker)
            } else {
                actorBoard[attackerSlot] = attacker.copy(
                    defense = remainingAttackerDef + bonusDef,
                    maxDefense = attacker.maxDefense + bonusDef,
                    canAttack = false
                )
            }

            vfxList += AttackVfxEvent(
                id = System.nanoTime() + 6,
                element = attacker.element,
                effectKind = chosenAttack.effectKind,
                attackerIsPlayer = isPlayerActor,
                attackerSlot = attackerSlot,
                defenderSlot = defenderSlot,
                damageLabel = if (remainingTargetDef <= 0) "-$totalAtk KO!" else "-$totalAtk"
            )

            val bonusLabel = if (bonusAtk > 0) " (+2⚡)" else ""
            logMsg = "${attacker.name} [${chosenAttack.name}] ⚔ ${target.name} (-$totalAtk$bonusLabel)"
        }

        val updatedActor = actor.copy(hp = actorHp, mana = actorMana, board = actorBoard, graveyard = actorGraveyard)
        val updatedDefender = defender.copy(hp = defenderHp, board = defenderBoard, graveyard = defenderGraveyard)

        val soloWildDefeatedByPlayer = isPlayerActor && state.adventureEncounterKind == "WILD" && updatedDefender.board.all { it == null }
        val soloWildDiedOnCounter = !isPlayerActor && state.adventureEncounterKind == "WILD" && updatedActor.board.all { it == null }
        val winner = when {
            isPlayerActor && (updatedDefender.hp <= 0 || soloWildDefeatedByPlayer) -> BattleWinner.PLAYER
            soloWildDiedOnCounter -> BattleWinner.PLAYER
            !isPlayerActor && updatedDefender.hp <= 0 -> BattleWinner.OPPONENT
            else -> BattleWinner.NONE
        }

        val newState = if (isPlayerActor) {
            state.copy(
                player = updatedActor,
                opponent = updatedDefender,
                selectedPlayerSlot = null,
                selectedAttackIndex = 0,
                combatLog = (listOf(logMsg) + state.combatLog).take(6),
                damageEvents = events,
                attackVfxList = vfxList,
                winner = winner
            )
        } else {
            state.copy(
                player = updatedDefender,
                opponent = updatedActor,
                combatLog = (listOf(logMsg) + state.combatLog).take(6),
                damageEvents = events,
                attackVfxList = vfxList,
                winner = winner
            )
        }
        return newState to logMsg
    }

    fun endTurn(state: BattleState): BattleState {
        val nextTurnNumber = state.turnNumber + 1
        val nextIsPlayerTurn = !state.isPlayerTurn
        val events = mutableListOf<DamageEvent>()

        val nextPlayer = if (nextIsPlayerTurn) {
            val newMax = minOf(8, state.player.maxMana + 1)
            val refreshed = state.player.board.map { monster ->
                monster?.copy(canAttack = !monster.frozen)
            }
            val (drawn, fatigued) = drawOneCard(
                state.player.copy(mana = newMax, maxMana = newMax, board = refreshed)
            )
            if (fatigued) {
                events += DamageEvent(
                    id = System.nanoTime(),
                    label = "-2 PV (Fatigue)",
                    isHeal = false,
                    targetIsPlayerHero = true
                )
                drawn.copy(hp = max(0, drawn.hp - 2))
            } else {
                drawn
            }
        } else {
            // Player's turn just ended -> any frozen player monsters thaw for next turn
            state.player.copy(
                board = state.player.board.map { it?.copy(canAttack = false, frozen = false) }
            )
        }

        val nextOpponent = if (!nextIsPlayerTurn) {
            val newMax = minOf(8, state.opponent.maxMana + 1)
            val refreshed = state.opponent.board.map { monster ->
                monster?.copy(canAttack = !monster.frozen)
            }
            if (state.adventureEncounterKind == "WILD") {
                state.opponent.copy(mana = newMax, maxMana = newMax, board = refreshed)
            } else {
                val (drawn, fatigued) = drawOneCard(
                    state.opponent.copy(mana = newMax, maxMana = newMax, board = refreshed)
                )
                if (fatigued) {
                    events += DamageEvent(
                        id = System.nanoTime() + 1,
                        label = "-2 PV (Fatigue)",
                        isHeal = false,
                        targetIsOpponentHero = true
                    )
                    drawn.copy(hp = max(0, drawn.hp - 2))
                } else {
                    drawn
                }
            }
        } else {
            // Opponent's turn just ended -> any frozen opponent monsters thaw for their next turn
            state.opponent.copy(
                board = state.opponent.board.map { it?.copy(canAttack = false, frozen = false) }
            )
        }

        val winner = when {
            nextPlayer.hp <= 0 -> BattleWinner.OPPONENT
            nextOpponent.hp <= 0 -> BattleWinner.PLAYER
            else -> BattleWinner.NONE
        }

        val turnMsg = "T$nextTurnNumber · ${if (nextIsPlayerTurn) nextPlayer.name else nextOpponent.name}"
        return state.copy(
            turnNumber = nextTurnNumber,
            isPlayerTurn = nextIsPlayerTurn,
            turnSecondsRemaining = 30,
            heroPowerUsed = false,
            player = nextPlayer,
            opponent = nextOpponent,
            selectedHandIndex = null,
            selectedPlayerSlot = null,
            combatLog = (listOf(turnMsg) + state.combatLog).take(6),
            damageEvents = events,
            winner = winner
        )
    }

    private fun drawOneCard(combatant: CombatantState): Pair<CombatantState, Boolean> {
        if (combatant.hand.size >= 5) return combatant to false
        if (combatant.drawPile.isEmpty()) {
            return combatant to true // Fatigue!
        }
        val drawn = combatant.drawPile.first()
        return combatant.copy(
            hand = combatant.hand + drawn,
            drawPile = combatant.drawPile.drop(1)
        ) to false
    }

    private fun toGraveyardCard(monster: BoardMonster): MonsterCard {
        return SeedCatalog.cardById(monster.cardId) ?: MonsterCard(
            id = monster.cardId,
            name = monster.name,
            title = "",
            element = monster.element,
            rarity = CardRarity.COMMUNE,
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
        )
    }

    fun runAiTurnStep(state: BattleState): BattleState {
        var working = state
        // 1. Summon affordable monsters intelligently (skipped in solo 1v1 Wild encounters)
        if (working.adventureEncounterKind != "WILD") {
            for (attempt in 0 until 2) {
                val emptySlot = working.opponent.board.indexOfFirst { it == null }
                if (emptySlot == -1) break
                val affordableIndex = working.opponent.hand
                    .mapIndexed { idx, card -> idx to card }
                    .filter { it.second.manaCost <= working.opponent.mana }
                    .maxByOrNull { (_, card) ->
                        var score = card.effectiveAttack * 2 + card.effectiveDefense
                        if (working.opponent.hp <= 12 && card.ability == MonsterAbility.BOUCLIER) score += 5
                        if (card.ability == MonsterAbility.BRULURE) score += 3
                        score
                    }
                    ?.first ?: break
                val summoned = summonMonster(working, isPlayerActor = false, handIndex = affordableIndex, targetSlot = emptySlot)
                    ?: break
                working = summoned.first
                if (working.winner != BattleWinner.NONE) return working
            }
        }

        // 2. Attack with ready, unfrozen monsters using smart tactical priority
        for (slot in 0..2) {
            val monster = working.opponent.board[slot] ?: continue
            if (!monster.canAttack || monster.frozen) continue
            val playerGuardSlot = working.player.board.indexOfFirst { it?.ability == MonsterAbility.BOUCLIER }

            val targetSlot: Int? = when {
                playerGuardSlot != -1 -> playerGuardSlot
                // Take lethal direct Hero strike if unobstructed
                working.player.hp <= monster.attack -> null
                // Prefer favorable elemental trade or clean kill
                else -> {
                    val favorableTrade = working.player.board
                        .mapIndexedNotNull { idx, enemy ->
                            if (enemy == null) null else {
                                val bonus = if (monster.element.hasAdvantageOver(enemy.element)) 2 else 0
                                val kills = monster.attack + bonus >= enemy.defense
                                val survives = monster.defense > enemy.attack
                                val score = (if (kills) 10 else 0) + (if (survives) 6 else 0) + bonus * 2 + enemy.attack
                                Triple(idx, kills || bonus > 0, score)
                            }
                        }
                        .filter { it.second }
                        .maxByOrNull { it.third }
                        ?.first
                    favorableTrade // if null, goes face!
                }
            }

            val chosenAtkIdx = when {
                working.opponent.mana >= 2 && targetSlot != null -> 2
                working.opponent.mana >= 1 -> 1
                else -> 0
            }

            val attacked = attackTarget(
                working,
                isPlayerActor = false,
                attackerSlot = slot,
                defenderSlot = targetSlot,
                attackIndex = chosenAtkIdx
            )
            if (attacked != null) {
                working = attacked.first
                if (working.winner != BattleWinner.NONE) return working
            }
        }
        return endTurn(working)
    }
}
