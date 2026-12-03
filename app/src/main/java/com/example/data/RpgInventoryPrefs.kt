package com.example.data

import android.content.Context
import com.example.model.AdventureSeason
import com.example.model.RpgInventoryState

object RpgInventoryPrefs {
    private const val PREFS_NAME = "apex_monstres_rpg_inventory"

    private fun key(uid: String, field: String): String = "${uid}_$field"

    fun load(context: Context, userId: String): RpgInventoryState {
        val p = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val uid = userId.ifBlank { "default" }
        return RpgInventoryState(
            normalPotions = p.getInt(key(uid, "pot_normal"), 2).coerceAtLeast(0),
            rarePotions = p.getInt(key(uid, "pot_rare"), 1).coerceAtLeast(0),
            legendPotions = p.getInt(key(uid, "pot_legend"), 0).coerceAtLeast(0),
            currentSeason = AdventureSeason.fromId(p.getString(key(uid, "adv_season"), AdventureSeason.ETE.id)),
            ownedMountIds = p.getStringSet(key(uid, "mounts_owned"), emptySet())?.toSet() ?: emptySet(),
            equippedMountId = p.getString(key(uid, "mount_equipped"), null),
            unlockedNpcCardIds = p.getStringSet(key(uid, "npc_cards"), emptySet())?.toSet() ?: emptySet(),
            injuredCardIds = p.getStringSet(key(uid, "injured_cards"), emptySet())?.toSet() ?: emptySet(),
            wildBattlesWon = p.getInt(key(uid, "wild_won"), 0).coerceAtLeast(0),
            trainerBattlesWon = p.getInt(key(uid, "trainer_won"), 0).coerceAtLeast(0),
            shopPurchasesCount = p.getInt(key(uid, "shop_buys"), 0).coerceAtLeast(0),
            healCenterUsesCount = p.getInt(key(uid, "heal_uses"), 0).coerceAtLeast(0),
            visitedHouseIds = p.getStringSet(key(uid, "visited_houses"), emptySet())?.toSet() ?: emptySet(),
            acceptedHouseQuestIds = p.getStringSet(key(uid, "accepted_house_quests"), emptySet())?.toSet() ?: emptySet(),
            claimedQuestIds = p.getStringSet(key(uid, "claimed_quests"), emptySet())?.toSet() ?: emptySet()
        )
    }

    fun save(context: Context, userId: String, state: RpgInventoryState) {
        val uid = userId.ifBlank { "default" }
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(key(uid, "pot_normal"), state.normalPotions.coerceAtLeast(0))
            .putInt(key(uid, "pot_rare"), state.rarePotions.coerceAtLeast(0))
            .putInt(key(uid, "pot_legend"), state.legendPotions.coerceAtLeast(0))
            .putString(key(uid, "adv_season"), state.currentSeason.id)
            .putStringSet(key(uid, "mounts_owned"), state.ownedMountIds.toSet())
            .putString(key(uid, "mount_equipped"), state.equippedMountId)
            .putStringSet(key(uid, "npc_cards"), state.unlockedNpcCardIds.toSet())
            .putStringSet(key(uid, "injured_cards"), state.injuredCardIds.toSet())
            .putInt(key(uid, "wild_won"), state.wildBattlesWon.coerceAtLeast(0))
            .putInt(key(uid, "trainer_won"), state.trainerBattlesWon.coerceAtLeast(0))
            .putInt(key(uid, "shop_buys"), state.shopPurchasesCount.coerceAtLeast(0))
            .putInt(key(uid, "heal_uses"), state.healCenterUsesCount.coerceAtLeast(0))
            .putStringSet(key(uid, "visited_houses"), state.visitedHouseIds.toSet())
            .putStringSet(key(uid, "accepted_house_quests"), state.acceptedHouseQuestIds.toSet())
            .putStringSet(key(uid, "claimed_quests"), state.claimedQuestIds.toSet())
            .apply()
    }
}
