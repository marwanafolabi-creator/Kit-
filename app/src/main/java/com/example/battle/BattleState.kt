package com.example.battle

import com.example.data.MatchRewardSummary
import com.example.model.AdventureSeason
import com.example.model.ArenaTheme
import com.example.model.AttackEffectKind
import com.example.model.AvatarFrameStyle
import com.example.model.ElementType
import com.example.model.MonsterAbility
import com.example.model.MonsterAttack
import com.example.model.MonsterCard
import com.example.model.buildThreeAttacksForMonster

enum class BattleMode {
    AI_TACTICAL,
    CLOUD_MULTIPLAYER
}

enum class BattleWinner {
    NONE,
    PLAYER,
    OPPONENT
}

data class AttackPreview(
    val totalDamage: Int,
    val hasElementalBonus: Boolean,
    val willKill: Boolean,
    val pierceDamage: Int,
    val blockedByGuard: Boolean
)

data class DamageEvent(
    val id: Long,
    val label: String,
    val isHeal: Boolean,
    val targetIsOpponentHero: Boolean = false,
    val targetIsPlayerHero: Boolean = false,
    val targetSlot: Int? = null,
    val targetIsOpponentBoard: Boolean = false
)

data class AttackVfxEvent(
    val id: Long,
    val element: ElementType,
    val effectKind: AttackEffectKind,
    val attackerIsPlayer: Boolean,
    val attackerSlot: Int, // 0..2, or -1 for Hero Power
    val defenderSlot: Int?, // 0..2, or null for direct Hero strike
    val damageLabel: String
)

data class BoardMonster(
    val instanceId: String,
    val cardId: String,
    val name: String,
    val element: ElementType,
    val attack: Int,
    val defense: Int,
    val maxDefense: Int,
    val ability: MonsterAbility,
    val canAttack: Boolean,
    val frozen: Boolean = false,
    val artKey: String
) {
    val attacks: List<MonsterAttack>
        get() = buildThreeAttacksForMonster(artKey, element, ability)
}

data class CombatantState(
    val uid: String = "",
    val name: String = "",
    val hp: Int = 25,
    val maxHp: Int = 25,
    val mana: Int = 3,
    val maxMana: Int = 3,
    val board: List<BoardMonster?> = listOf(null, null, null),
    val hand: List<MonsterCard> = emptyList(),
    val drawPile: List<MonsterCard> = emptyList(),
    val graveyard: List<MonsterCard> = emptyList()
)

data class BattleState(
    val duelId: String? = null,
    val roomCode: String? = null,
    val isHostInCloud: Boolean = true,
    val mode: BattleMode = BattleMode.AI_TACTICAL,
    val arenaTheme: ArenaTheme = ArenaTheme.VOLCANO,
    val playerAvatarId: String = "pyro",
    val playerFrame: AvatarFrameStyle = AvatarFrameStyle.SOLAR_CROWN,
    val opponentAvatarId: String = "cursed",
    val opponentFrame: AvatarFrameStyle = AvatarFrameStyle.CURSED_THORN,
    val turnNumber: Int = 1,
    val isPlayerTurn: Boolean = true,
    val turnSecondsRemaining: Int = 30,
    val playerElement: ElementType = ElementType.FEU,
    val heroPowerUsed: Boolean = false,
    val player: CombatantState = CombatantState(),
    val opponent: CombatantState = CombatantState(),
    val selectedHandIndex: Int? = null,
    val selectedPlayerSlot: Int? = null,
    val selectedAttackIndex: Int = 0,
    val combatLog: List<String> = emptyList(),
    val damageEvents: List<DamageEvent> = emptyList(),
    val attackVfxList: List<AttackVfxEvent> = emptyList(),
    val latestEmote: String? = null,
    val winner: BattleWinner = BattleWinner.NONE,
    val rewardSummary: MatchRewardSummary? = null,
    val statusMessage: String? = null,
    val adventureCityId: String = "",
    val adventureEncounterKind: String = "",
    val adventureTargetCardId: String = "",
    val adventureRewardNote: String = "",
    val adventureSeason: AdventureSeason? = null
)
