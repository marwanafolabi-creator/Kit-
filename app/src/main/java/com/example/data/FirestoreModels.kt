package com.example.data

import androidx.annotation.Keep
import com.example.model.AvatarFrameStyle
import com.example.model.ElementType
import com.example.model.GuideKind
import com.example.model.GuildGuideInfo
import com.example.model.MatchRecord
import com.example.model.MonsterAbility
import com.example.model.OnlineCityPlayer
import com.example.model.PassTier
import com.example.model.PlayerProfile
import com.example.model.PublicPlayerInfo
import com.example.model.WaveOrderInfo
import com.example.model.WaveOrderKind
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerName: String = "Dompteur Nova",
    val avatarElement: String = ElementType.FEU.name,
    val xp: Long = 120L,
    val shards: Long = 320L,
    val passTier: String = PassTier.GRATUIT.name,
    val wins: Long = 0L,
    val matchesPlayed: Long = 0L,
    val winStreak: Long = 0L,
    val unlockedCardIds: List<String> = SeedCatalog.starterUnlockedIds,
    val deckCardIds: List<String> = SeedCatalog.starterDeckIds,
    val cardLevels: Map<String, Long> = SeedCatalog.starterUnlockedIds.associateWith { 1L },
    val claimedFreeTiers: List<Long> = emptyList(),
    val claimedPremiumTiers: List<Long> = emptyList(),
    val fcmToken: String = "",
    val guildName: String = "",
    val clearedCities: List<String> = emptyList(),
    val collectedChestCities: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomainProfile(): PlayerProfile = PlayerProfile(
        playerName = playerName,
        avatarElement = ElementType.safeValueOf(avatarElement),
        xp = xp.toInt(),
        shards = shards.toInt(),
        passTier = PassTier.safeValueOf(passTier),
        wins = wins.toInt(),
        matchesPlayed = matchesPlayed.toInt(),
        winStreak = winStreak.toInt(),
        guildName = guildName,
        clearedCities = clearedCities,
        collectedChestCities = collectedChestCities
    )
}

@Keep
@IgnoreExtraProperties
data class MatchRecordDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val opponentName: String = "",
    val modeLabel: String = "",
    val won: Boolean = false,
    val xpEarned: Long = 0L,
    val shardsEarned: Long = 0L,
    val turns: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toDomain(): MatchRecord = MatchRecord(
        id = id.hashCode().toLong(),
        opponentName = opponentName,
        modeLabel = modeLabel,
        won = won,
        xpEarned = xpEarned.toInt(),
        shardsEarned = shardsEarned.toInt(),
        turns = turns.toInt(),
        timestamp = (createdAt ?: Timestamp.now()).toDate().time
    )
}

@Keep
@IgnoreExtraProperties
data class PublicPlayerDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerName: String = "",
    val avatarElement: String = ElementType.FEU.name,
    val avatarId: String = "pyro",
    val frameStyle: String = AvatarFrameStyle.SOLAR_CROWN.name,
    val titleTag: String = "Dompteur",
    val playerLevel: Long = 1L,
    val wins: Long = 0L,
    val guildName: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): PublicPlayerInfo = PublicPlayerInfo(
        userId = userId.ifBlank { id },
        playerName = playerName,
        avatarElement = ElementType.safeValueOf(avatarElement),
        avatarId = avatarId,
        frameStyle = AvatarFrameStyle.safeValueOf(frameStyle),
        titleTag = titleTag,
        playerLevel = playerLevel.toInt(),
        wins = wins.toInt(),
        guildName = guildName
    )
}

@Keep
@IgnoreExtraProperties
data class GuildGuideDoc(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorLevel: Long = 20L,
    val kind: String = GuideKind.GUIDE.name,
    val title: String = "",
    val element: String = ElementType.FEU.name,
    val content: String = "",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): GuildGuideInfo = GuildGuideInfo(
        id = id,
        authorUid = authorUid,
        authorName = authorName,
        authorLevel = authorLevel.toInt(),
        kind = GuideKind.safeValueOf(kind),
        title = title,
        element = ElementType.safeValueOf(element),
        content = content,
        memberUids = memberUids
    )
}

@Keep
@IgnoreExtraProperties
data class DuelBoardSlotDoc(
    val slotIndex: Long = 0L,
    val cardId: String = "",
    val name: String = "",
    val element: String = ElementType.FEU.name,
    val attack: Long = 1L,
    val defense: Long = 1L,
    val maxDefense: Long = 1L,
    val ability: String = MonsterAbility.AUCUNE.name,
    val readyToAttack: Boolean = false,
    val frozen: Boolean = false,
    val artKey: String = "pyro"
) {
    fun toMap(): Map<String, Any> = mapOf(
        "slotIndex" to slotIndex,
        "cardId" to cardId,
        "name" to name,
        "element" to element,
        "attack" to attack,
        "defense" to defense,
        "maxDefense" to maxDefense,
        "ability" to ability,
        "readyToAttack" to readyToAttack,
        "frozen" to frozen,
        "artKey" to artKey
    )

    companion object {
        fun fromMap(map: Map<String, Any?>): DuelBoardSlotDoc = DuelBoardSlotDoc(
            slotIndex = (map["slotIndex"] as? Number)?.toLong() ?: 0L,
            cardId = map["cardId"] as? String ?: "",
            name = map["name"] as? String ?: "",
            element = map["element"] as? String ?: ElementType.FEU.name,
            attack = (map["attack"] as? Number)?.toLong() ?: 1L,
            defense = (map["defense"] as? Number)?.toLong() ?: 1L,
            maxDefense = (map["maxDefense"] as? Number)?.toLong() ?: 1L,
            ability = map["ability"] as? String ?: MonsterAbility.AUCUNE.name,
            readyToAttack = map["readyToAttack"] as? Boolean ?: false,
            frozen = map["frozen"] as? Boolean ?: false,
            artKey = map["artKey"] as? String ?: "pyro"
        )
    }
}

@Keep
@IgnoreExtraProperties
data class DuelRoomDoc(
    @DocumentId val id: String = "",
    val roomCode: String = "",
    val hostUid: String = "",
    val hostName: String = "",
    val guestUid: String = "",
    val guestName: String = "",
    val participantUids: List<String> = emptyList(),
    val status: String = "waiting",
    val winnerUid: String = "",
    val turnUid: String = "",
    val turnNumber: Long = 1L,
    val hostHp: Long = 25L,
    val guestHp: Long = 25L,
    val hostMana: Long = 3L,
    val guestMana: Long = 3L,
    val hostMaxMana: Long = 3L,
    val guestMaxMana: Long = 3L,
    val hostBoard: List<Map<String, Any>> = emptyList(),
    val guestBoard: List<Map<String, Any>> = emptyList(),
    val hostDeckIds: List<String> = emptyList(),
    val guestDeckIds: List<String> = emptyList(),
    val lastActionLog: String = "",
    val lastEmote: String = "",
    val lastEmoteSenderUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun hostSlots(): List<DuelBoardSlotDoc> = hostBoard.map { DuelBoardSlotDoc.fromMap(it) }
    fun guestSlots(): List<DuelBoardSlotDoc> = guestBoard.map { DuelBoardSlotDoc.fromMap(it) }
}

@Keep
@IgnoreExtraProperties
data class WaveOrderDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerName: String = "",
    val kind: String = WaveOrderKind.CARD.name,
    val itemId: String = "",
    val itemTitle: String = "",
    val amountFcfa: Long = 0L,
    val shardAmount: Long = 0L,
    val recipientWaveNumber: String = "0150604314",
    val senderWaveNumber: String = "",
    val waveTransactionRef: String = "",
    val waveSessionId: String = "",
    val waveLaunchUrl: String = "",
    val status: String = "pending_verification",
    val fulfilled: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): WaveOrderInfo = WaveOrderInfo(
        id = id,
        userId = userId,
        playerName = playerName,
        kind = WaveOrderKind.safeValueOf(kind),
        itemId = itemId,
        itemTitle = itemTitle,
        amountFcfa = amountFcfa.toInt(),
        shardAmount = shardAmount.toInt(),
        recipientWaveNumber = recipientWaveNumber,
        senderWaveNumber = senderWaveNumber,
        waveTransactionRef = waveTransactionRef,
        waveSessionId = waveSessionId,
        waveLaunchUrl = waveLaunchUrl,
        status = status,
        fulfilled = fulfilled,
        createdAtMillis = (createdAt ?: Timestamp.now()).toDate().time
    )
}

@Keep
@IgnoreExtraProperties
data class AdventurePresenceDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerName: String = "",
    val cityId: String = "solara",
    val posX: Double = 0.5,
    val posY: Double = 0.6,
    val avatarId: String = "pyro",
    val frameStyle: String = AvatarFrameStyle.SOLAR_CROWN.name,
    val avatarElement: String = ElementType.FEU.name,
    val playerLevel: Long = 1L,
    val emote: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): OnlineCityPlayer = OnlineCityPlayer(
        userId = userId.ifBlank { id },
        playerName = playerName.ifBlank { "Dompteur" },
        cityId = cityId,
        posX = posX.toFloat().coerceIn(0.05f, 0.95f),
        posY = posY.toFloat().coerceIn(0.05f, 0.95f),
        avatarId = avatarId,
        frameStyle = AvatarFrameStyle.safeValueOf(frameStyle),
        avatarElement = ElementType.safeValueOf(avatarElement),
        playerLevel = playerLevel.toInt().coerceAtLeast(1),
        emote = emote
    )
}

