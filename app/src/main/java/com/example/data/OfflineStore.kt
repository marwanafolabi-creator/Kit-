package com.example.data

import android.content.Context
import com.example.model.ElementType
import com.example.model.GuideKind
import com.example.model.GuildGuideInfo
import com.example.model.MatchRecord
import com.example.model.PassTier
import org.json.JSONArray
import org.json.JSONObject

class OfflineStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadProfileDoc(): UserProfileDoc {
        val raw = prefs.getString(KEY_PROFILE, null)
        if (raw.isNullOrBlank()) {
            val starter = UserProfileDoc(
                userId = OFFLINE_UID,
                playerName = "Dompteur Solo",
                avatarElement = ElementType.FEU.name,
                xp = 150L,
                shards = 550L,
                passTier = PassTier.GRATUIT.name,
                wins = 0L,
                matchesPlayed = 0L,
                winStreak = 0L,
                unlockedCardIds = SeedCatalog.starterUnlockedIds,
                deckCardIds = SeedCatalog.starterDeckIds,
                cardLevels = SeedCatalog.starterUnlockedIds.associateWith { 1L },
                claimedFreeTiers = emptyList(),
                claimedPremiumTiers = emptyList(),
                guildName = "",
                clearedCities = emptyList(),
                collectedChestCities = emptyList()
            )
            saveProfileDoc(starter)
            return starter
        }
        return runCatching {
            val json = JSONObject(raw)
            val unlocked = jsonArrayToStrings(json.optJSONArray("unlockedCardIds")).ifEmpty { SeedCatalog.starterUnlockedIds }
            val deck = jsonArrayToStrings(json.optJSONArray("deckCardIds")).ifEmpty { SeedCatalog.starterDeckIds }
            val levelsObj = json.optJSONObject("cardLevels")
            val levels = mutableMapOf<String, Long>()
            if (levelsObj != null) {
                levelsObj.keys().forEach { k -> levels[k] = levelsObj.optLong(k, 1L) }
            }
            UserProfileDoc(
                id = OFFLINE_UID,
                userId = OFFLINE_UID,
                playerName = json.optString("playerName", "Dompteur Solo"),
                avatarElement = json.optString("avatarElement", ElementType.FEU.name),
                xp = json.optLong("xp", 150L),
                shards = json.optLong("shards", 550L),
                passTier = json.optString("passTier", PassTier.GRATUIT.name),
                wins = json.optLong("wins", 0L),
                matchesPlayed = json.optLong("matchesPlayed", 0L),
                winStreak = json.optLong("winStreak", 0L),
                unlockedCardIds = unlocked,
                deckCardIds = deck,
                cardLevels = levels.ifEmpty { unlocked.associateWith { 1L } },
                claimedFreeTiers = jsonArrayToLongs(json.optJSONArray("claimedFreeTiers")),
                claimedPremiumTiers = jsonArrayToLongs(json.optJSONArray("claimedPremiumTiers")),
                guildName = json.optString("guildName", ""),
                clearedCities = jsonArrayToStrings(json.optJSONArray("clearedCities")),
                collectedChestCities = jsonArrayToStrings(json.optJSONArray("collectedChestCities"))
            )
        }.getOrElse {
            UserProfileDoc(userId = OFFLINE_UID, playerName = "Dompteur Solo")
        }
    }

    fun saveProfileDoc(doc: UserProfileDoc) {
        val json = JSONObject().apply {
            put("playerName", doc.playerName)
            put("avatarElement", doc.avatarElement)
            put("xp", doc.xp)
            put("shards", doc.shards)
            put("passTier", doc.passTier)
            put("wins", doc.wins)
            put("matchesPlayed", doc.matchesPlayed)
            put("winStreak", doc.winStreak)
            put("unlockedCardIds", JSONArray(doc.unlockedCardIds))
            put("deckCardIds", JSONArray(doc.deckCardIds))
            put("cardLevels", JSONObject(doc.cardLevels.mapValues { it.value }))
            put("claimedFreeTiers", JSONArray(doc.claimedFreeTiers))
            put("claimedPremiumTiers", JSONArray(doc.claimedPremiumTiers))
            put("guildName", doc.guildName)
            put("clearedCities", JSONArray(doc.clearedCities))
            put("collectedChestCities", JSONArray(doc.collectedChestCities))
        }
        prefs.edit().putString(KEY_PROFILE, json.toString()).apply()
    }

    fun loadMatches(): List<MatchRecord> {
        val raw = prefs.getString(KEY_MATCHES, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        MatchRecord(
                            id = o.optLong("id", i.toLong()),
                            opponentName = o.optString("opponentName", "IA"),
                            modeLabel = o.optString("modeLabel", "Hors Ligne"),
                            won = o.optBoolean("won", false),
                            xpEarned = o.optInt("xpEarned", 0),
                            shardsEarned = o.optInt("shardsEarned", 0),
                            turns = o.optInt("turns", 1),
                            timestamp = o.optLong("timestamp", System.currentTimeMillis())
                        )
                    )
                }
            }
        }.getOrElse { emptyList() }
    }

    fun appendMatch(record: MatchRecord) {
        val updated = (listOf(record) + loadMatches()).take(50)
        val arr = JSONArray()
        updated.forEach { m ->
            arr.put(
                JSONObject().apply {
                    put("id", m.id)
                    put("opponentName", m.opponentName)
                    put("modeLabel", m.modeLabel)
                    put("won", m.won)
                    put("xpEarned", m.xpEarned)
                    put("shardsEarned", m.shardsEarned)
                    put("turns", m.turns)
                    put("timestamp", m.timestamp)
                }
            )
        }
        prefs.edit().putString(KEY_MATCHES, arr.toString()).apply()
    }

    fun loadOfflineGuides(): List<GuildGuideInfo> {
        val raw = prefs.getString(KEY_GUIDES, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        GuildGuideInfo(
                            id = o.optString("id", "local_$i"),
                            authorUid = o.optString("authorUid", OFFLINE_UID),
                            authorName = o.optString("authorName", "Dompteur Solo"),
                            authorLevel = o.optInt("authorLevel", 20),
                            kind = GuideKind.safeValueOf(o.optString("kind", GuideKind.GUIDE.name)),
                            title = o.optString("title", ""),
                            element = ElementType.safeValueOf(o.optString("element", ElementType.FEU.name)),
                            content = o.optString("content", ""),
                            memberUids = jsonArrayToStrings(o.optJSONArray("memberUids"))
                        )
                    )
                }
            }
        }.getOrElse { emptyList() }
    }

    fun saveOfflineGuides(guides: List<GuildGuideInfo>) {
        val arr = JSONArray()
        guides.forEach { g ->
            arr.put(
                JSONObject().apply {
                    put("id", g.id)
                    put("authorUid", g.authorUid)
                    put("authorName", g.authorName)
                    put("authorLevel", g.authorLevel)
                    put("kind", g.kind.name)
                    put("title", g.title)
                    put("element", g.element.name)
                    put("content", g.content)
                    put("memberUids", JSONArray(g.memberUids))
                }
            )
        }
        prefs.edit().putString(KEY_GUIDES, arr.toString()).apply()
    }

    private fun jsonArrayToStrings(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val v = arr.optString(i)
                if (v.isNotBlank()) add(v)
            }
        }
    }

    private fun jsonArrayToLongs(arr: JSONArray?): List<Long> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                add(arr.optLong(i))
            }
        }
    }

    companion object {
        const val OFFLINE_UID = "offline_local_player"
        private const val PREFS_NAME = "apex_monstres_offline_v1"
        private const val KEY_PROFILE = "offline_profile_json"
        private const val KEY_MATCHES = "offline_matches_json"
        private const val KEY_GUIDES = "offline_guides_json"
    }
}
