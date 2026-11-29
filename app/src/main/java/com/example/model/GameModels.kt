package com.example.model

enum class ElementType(val labelFr: String) {
    FEU("Feu"),
    GLACE("Glace"),
    TERRE("Terre"),
    OMBRE("Ombre");

    fun hasAdvantageOver(other: ElementType): Boolean = when (this) {
        FEU -> other == TERRE
        TERRE -> other == GLACE
        GLACE -> other == FEU
        OMBRE -> other == OMBRE
    }

    companion object {
        fun safeValueOf(raw: String): ElementType =
            entries.firstOrNull { it.name == raw } ?: FEU
    }
}

enum class CardRarity(
    val labelFr: String,
    val isPaidCollection: Boolean
) {
    COMMUNE("Normale", false),
    RARE("Rare", false),
    EPIQUE("Épique", true),
    LEGENDAIRE("Légende", true),
    MAUDITE("Modi", true);

    companion object {
        fun safeValueOf(raw: String): CardRarity =
            entries.firstOrNull { it.name == raw } ?: COMMUNE
    }
}

enum class MonsterAbility(val labelFr: String, val descriptionFr: String) {
    AUCUNE("Frappe Pure", "Attaque directe sans effet spécial."),
    BOUCLIER("Bouclier", "Protège votre Héros tant que ce monstre est en jeu."),
    BRULURE("Brûlure", "Inflige 2 dégâts directs au Héros adverse à l'invocation."),
    GEL("Gel", "Gèle la cible pour 1 tour et réduit son ATQ de 1."),
    FURIE("Furie", "Peut attaquer immédiatement dès le tour où il est invoqué."),
    VOL_DE_VIE("Vol de Vie", "Soigne votre Héros jusqu'à 3 PV à chaque attaque."),
    PERCEE("Percée", "Les dégâts excédentaires traversent vers le Héros adverse."),
    MALEDICTION("Malédiction", "Affaiblit tous les monstres adverses (-1 ATQ) et inflige 2 dégâts au Héros à l'invocation.");

    companion object {
        fun safeValueOf(raw: String): MonsterAbility =
            entries.firstOrNull { it.name == raw } ?: AUCUNE
    }
}

enum class AttackEffectKind {
    STRIKE,
    BURN_BLAST,
    FROST_BIND,
    SHIELD_WALL,
    LIFE_DRAIN,
    PIERCE_LANCE,
    VOID_NOVA
}

data class MonsterAttack(
    val slotIndex: Int,
    val name: String,
    val manaCost: Int,
    val damageBonus: Int,
    val effectKind: AttackEffectKind,
    val description: String
)

fun buildThreeAttacksForMonster(
    artKey: String,
    element: ElementType,
    ability: MonsterAbility
): List<MonsterAttack> {
    val strikeName = when (artKey) {
        "dragon", "pyro" -> "Crocs Draconiques"
        "phoenix" -> "Serres Solaires"
        "kraken", "leviathan" -> "Frappe Abyssale"
        "crab" -> "Pince Broyeuse"
        "golem", "minotaur" -> "Poing Tellurique"
        "hydra", "scorpion" -> "Morsure Venimeuse"
        "lich", "shadow", "raven", "djinn" -> "Lame Spectrale"
        "valkyrie", "griffin" -> "Coup d'Aile Sacré"
        else -> "Charge Sauvage"
    }
    val atk1 = MonsterAttack(
        slotIndex = 0,
        name = strikeName,
        manaCost = 0,
        damageBonus = 0,
        effectKind = when (ability) {
            MonsterAbility.VOL_DE_VIE -> AttackEffectKind.LIFE_DRAIN
            MonsterAbility.GEL -> AttackEffectKind.FROST_BIND
            MonsterAbility.PERCEE -> AttackEffectKind.PIERCE_LANCE
            else -> AttackEffectKind.STRIKE
        },
        description = "0 Mana · Frappe de base (ATQ)"
    )

    val atk2 = when (element) {
        ElementType.FEU -> MonsterAttack(
            slotIndex = 1,
            name = if (artKey == "phoenix") "Plume Incendiaire" else "Souffle Ardent",
            manaCost = 1,
            damageBonus = 2,
            effectKind = AttackEffectKind.BURN_BLAST,
            description = "1 Mana · +2 Dégâts & brûle le Héros (-2 PV)"
        )
        ElementType.GLACE -> MonsterAttack(
            slotIndex = 1,
            name = if (artKey == "kraken" || artKey == "leviathan") "Jet Boréal" else "Lance de Givre",
            manaCost = 1,
            damageBonus = 1,
            effectKind = AttackEffectKind.FROST_BIND,
            description = "1 Mana · +1 Dégât & Gèle la cible (-1 ATQ)"
        )
        ElementType.TERRE -> MonsterAttack(
            slotIndex = 1,
            name = if (artKey == "golem") "Bastion de Roc" else "Écrasement Sismique",
            manaCost = 1,
            damageBonus = 1,
            effectKind = AttackEffectKind.SHIELD_WALL,
            description = "1 Mana · +1 Dégât & +2 DEF au lanceur"
        )
        ElementType.OMBRE -> MonsterAttack(
            slotIndex = 1,
            name = if (artKey == "lich") "Étreinte Morbide" else "Siphon d'Ombre",
            manaCost = 1,
            damageBonus = 1,
            effectKind = AttackEffectKind.LIFE_DRAIN,
            description = "1 Mana · +1 Dégât & Soigne le Héros (+3 PV)"
        )
    }

    val atk3 = when {
        ability == MonsterAbility.PERCEE || element == ElementType.TERRE -> MonsterAttack(
            slotIndex = 2,
            name = "Impact Titanesque",
            manaCost = 2,
            damageBonus = 4,
            effectKind = AttackEffectKind.PIERCE_LANCE,
            description = "2 Mana · +4 Dégâts & Percée vers le Héros"
        )
        element == ElementType.GLACE -> MonsterAttack(
            slotIndex = 2,
            name = "Blizzard Absolu",
            manaCost = 2,
            damageBonus = 4,
            effectKind = AttackEffectKind.FROST_BIND,
            description = "2 Mana · +4 Dégâts & Gèle l'ennemi"
        )
        element == ElementType.FEU -> MonsterAttack(
            slotIndex = 2,
            name = "Météore Solaire",
            manaCost = 2,
            damageBonus = 4,
            effectKind = AttackEffectKind.VOID_NOVA,
            description = "2 Mana · +4 Dégâts & Onde explosive (2 aux voisins)"
        )
        else -> MonsterAttack(
            slotIndex = 2,
            name = "Cataclysme Astral",
            manaCost = 2,
            damageBonus = 4,
            effectKind = AttackEffectKind.VOID_NOVA,
            description = "2 Mana · +4 Dégâts & Onde obscure (2 aux voisins)"
        )
    }

    return listOf(atk1, atk2, atk3)
}

enum class AvatarPreset(
    val id: String,
    val defaultElement: ElementType
) {
    PYRO("pyro", ElementType.FEU),
    CRYO("cryo", ElementType.GLACE),
    TERRA("terra", ElementType.TERRE),
    SHADOW("shadow", ElementType.OMBRE),
    VALKYRIE("valkyrie", ElementType.FEU),
    CURSED("cursed", ElementType.OMBRE);

    companion object {
        fun fromId(id: String?): AvatarPreset =
            entries.firstOrNull { it.id == id } ?: PYRO
    }
}

enum class AvatarFrameStyle {
    SOLAR_CROWN,
    FROST_HALO,
    INFERNO_RING,
    VOID_SIGIL,
    CURSED_THORN;

    companion object {
        fun safeValueOf(raw: String?): AvatarFrameStyle =
            entries.firstOrNull { it.name == raw } ?: SOLAR_CROWN
    }
}

enum class ArenaTheme(val id: String) {
    COLISEUM("coliseum"),
    VOLCANO("volcano"),
    GLACIER("glacier"),
    FOREST("forest"),
    ABYSS("abyss");

    companion object {
        fun fromId(id: String?): ArenaTheme =
            entries.firstOrNull { it.id == id } ?: COLISEUM
    }
}

enum class PassTier(
    val labelFr: String,
    val costShards: Int,
    val xpMultiplier: Float,
    val descriptionFr: String
) {
    GRATUIT(
        labelFr = "Voie Gratuite",
        costShards = 0,
        xpMultiplier = 1.0f,
        descriptionFr = "Accès aux récompenses de base de la Saison 1."
    ),
    ELITE(
        labelFr = "Pass Élite",
        costShards = 600,
        xpMultiplier = 1.15f,
        descriptionFr = "Débloque les 12 récompenses Premium +15% XP de duel."
    ),
    LEGENDE(
        labelFr = "Pass Légende",
        costShards = 1200,
        xpMultiplier = 1.35f,
        descriptionFr = "Tout le Pass Élite +420 XP +800 Éclats & +35% XP de duel."
    );

    companion object {
        fun safeValueOf(raw: String): PassTier =
            entries.firstOrNull { it.name == raw } ?: GRATUIT
    }
}

data class MonsterCard(
    val id: String,
    val name: String,
    val title: String,
    val element: ElementType,
    val rarity: CardRarity,
    val manaCost: Int,
    val baseAttack: Int,
    val baseDefense: Int,
    val ability: MonsterAbility,
    val lore: String,
    val artKey: String,
    val level: Int,
    val copies: Int,
    val unlocked: Boolean,
    val inDeck: Boolean,
    val unlockCostShards: Int,
    val paidPackPriceEur: String? = null,
    val evolutionNames: List<String> = emptyList()
) {
    val maxLevel: Int get() = 50
    val canEvolve: Boolean get() = rarity != CardRarity.MAUDITE && evolutionNames.isNotEmpty()
    val evolutionStage: Int
        get() = if (!canEvolve) 0 else when {
            level >= 30 -> 3
            level >= 20 -> 2
            level >= 10 -> 1
            else -> 0
        }
    val displayName: String
        get() = if (evolutionStage > 0) evolutionNames.getOrNull(evolutionStage - 1) ?: name else name
    val evolutionBonus: Int
        get() = when (evolutionStage) {
            1 -> 2
            2 -> 5
            3 -> 9
            else -> 0
        }
    val nextEvolutionLevel: Int?
        get() = if (!canEvolve) null else when {
            level < 10 -> 10
            level < 20 -> 20
            level < 30 -> 30
            else -> null
        }
    val effectiveAttack: Int get() = baseAttack + ((level - 1) / 2) + evolutionBonus
    val effectiveDefense: Int get() = baseDefense + ((level - 1) / 2) + evolutionBonus
    val upgradeCostShards: Int get() = 15 + (level * 6)
    val canUpgrade: Boolean get() = unlocked && level < maxLevel
    val isPaidTier: Boolean get() = rarity.isPaidCollection
    val paidPriceFcfa: Int
        get() = when (rarity) {
            CardRarity.EPIQUE -> 300
            CardRarity.LEGENDAIRE -> 500
            CardRarity.MAUDITE -> 700
            else -> 0
        }
    val formattedPriceFcfa: String
        get() = if (paidPriceFcfa <= 0) "" else "${formatFcfa(paidPriceFcfa)} FCFA"
    val attacks: List<MonsterAttack>
        get() = buildThreeAttacksForMonster(artKey, element, ability)
}

data class PlayerLevelProgress(
    val currentLevel: Int,
    val xpPotentialLevel: Int,
    val nextGateLevel: Int,
    val requiredCardLevelForGate: Int,
    val qualifyingCardsCount: Int,
    val requiredCardsCount: Int,
    val isBlockedByCardGate: Boolean
) {
    val isGuildsUnlocked: Boolean get() = currentLevel >= 20
}

enum class RewardType {
    SHARDS,
    CARD,
    POTION_BUNDLE,
    MOUNT,
    EXCLUSIVE_TITLE
}

data class GamePassReward(
    val tierLevel: Int,
    val xpRequired: Int,
    val freeTitle: String,
    val freeType: RewardType,
    val freeShards: Int,
    val freeCardId: String?,
    val freeClaimed: Boolean,
    val premiumTitle: String,
    val premiumType: RewardType,
    val premiumShards: Int,
    val premiumCardId: String?,
    val premiumClaimed: Boolean,
    val freePotionTier: PotionTier? = null,
    val freePotionCount: Int = 0,
    val freeMountId: String? = null,
    val freeExclusiveTitle: String? = null,
    val freeIsExclusive: Boolean = false,
    val premiumPotionTier: PotionTier? = null,
    val premiumPotionCount: Int = 0,
    val premiumMountId: String? = null,
    val premiumExclusiveTitle: String? = null,
    val premiumIsExclusive: Boolean = false
)

data class PlayerProfile(
    val playerName: String,
    val avatarElement: ElementType,
    val xp: Int,
    val shards: Int,
    val passTier: PassTier,
    val wins: Int,
    val matchesPlayed: Int,
    val winStreak: Int,
    val guildName: String = "",
    val clearedCities: List<String> = emptyList(),
    val collectedChestCities: List<String> = emptyList()
) {
    val currentPassLevel: Int
        get() = when {
            xp >= 1800 -> 12
            xp >= 1550 -> 11
            xp >= 1320 -> 10
            xp >= 1100 -> 9
            xp >= 900 -> 8
            xp >= 720 -> 7
            xp >= 560 -> 6
            xp >= 420 -> 5
            xp >= 300 -> 4
            xp >= 200 -> 3
            xp >= 100 -> 2
            else -> 1
        }

    fun computeLevelProgress(cards: List<MonsterCard>): PlayerLevelProgress {
        val xpPotential = (1 + (xp / 100)).coerceAtMost(50)
        var achieved = 1
        for (target in 2..xpPotential) {
            if (target % 5 == 0) {
                val reqCardLevel = (target / 5) * 10
                val count = cards.count { it.unlocked && it.level >= reqCardLevel }
                if (count < 3) break
            }
            achieved = target
        }
        val nextGate = ((achieved / 5) + 1) * 5
        val reqCardLvl = (nextGate / 5) * 10
        val qualifying = cards.count { it.unlocked && it.level >= reqCardLvl }
        val blocked = xpPotential >= nextGate && qualifying < 3
        return PlayerLevelProgress(
            currentLevel = achieved,
            xpPotentialLevel = xpPotential,
            nextGateLevel = nextGate,
            requiredCardLevelForGate = reqCardLvl,
            qualifyingCardsCount = qualifying,
            requiredCardsCount = 3,
            isBlockedByCardGate = blocked
        )
    }

    val winRatePercent: Int
        get() = if (matchesPlayed == 0) 0 else ((wins * 100f) / matchesPlayed).toInt()
}

data class MatchRecord(
    val id: Long,
    val opponentName: String,
    val modeLabel: String,
    val won: Boolean,
    val xpEarned: Int,
    val shardsEarned: Int,
    val turns: Int,
    val timestamp: Long
)

enum class GuideKind {
    GUILDE,
    GUIDE;

    companion object {
        fun safeValueOf(raw: String): GuideKind =
            entries.firstOrNull { it.name == raw } ?: GUIDE
    }
}

data class PublicPlayerInfo(
    val userId: String,
    val playerName: String,
    val avatarElement: ElementType,
    val avatarId: String,
    val frameStyle: AvatarFrameStyle,
    val titleTag: String,
    val playerLevel: Int,
    val wins: Int,
    val guildName: String
)

data class GuildGuideInfo(
    val id: String,
    val authorUid: String,
    val authorName: String,
    val authorLevel: Int,
    val kind: GuideKind,
    val title: String,
    val element: ElementType,
    val content: String,
    val memberUids: List<String>
)

enum class WaveOrderKind {
    CARD,
    SHARD_PACK;

    companion object {
        fun safeValueOf(raw: String): WaveOrderKind =
            entries.firstOrNull { it.name == raw } ?: CARD
    }
}

data class WaveOrderInfo(
    val id: String,
    val userId: String,
    val playerName: String,
    val kind: WaveOrderKind,
    val itemId: String,
    val itemTitle: String,
    val amountFcfa: Int,
    val shardAmount: Int,
    val recipientWaveNumber: String,
    val senderWaveNumber: String,
    val waveTransactionRef: String,
    val waveSessionId: String,
    val waveLaunchUrl: String,
    val status: String,
    val fulfilled: Boolean,
    val createdAtMillis: Long
)

data class WaveShopPack(
    val id: String,
    val title: String,
    val shardAmount: Int,
    val priceFcfa: Int
)

sealed interface WaveCheckoutTarget {
    val itemId: String
    val title: String
    val amountFcfa: Int
    val kind: WaveOrderKind
    val shardAmount: Int

    data class PaidCard(val card: MonsterCard) : WaveCheckoutTarget {
        override val itemId: String get() = card.id
        override val title: String get() = card.displayName
        override val amountFcfa: Int get() = card.paidPriceFcfa
        override val kind: WaveOrderKind get() = WaveOrderKind.CARD
        override val shardAmount: Int get() = 0
    }

    data class ShardPack(val pack: WaveShopPack) : WaveCheckoutTarget {
        override val itemId: String get() = pack.id
        override val title: String get() = pack.title
        override val amountFcfa: Int get() = pack.priceFcfa
        override val kind: WaveOrderKind get() = WaveOrderKind.SHARD_PACK
        override val shardAmount: Int get() = pack.shardAmount
    }
}

fun formatFcfa(amount: Int): String {
    val s = amount.coerceAtLeast(0).toString()
    return if (s.length <= 3) s
    else s.reversed().chunked(3).joinToString(" ").reversed()
}

