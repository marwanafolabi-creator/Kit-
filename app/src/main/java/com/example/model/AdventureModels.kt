package com.example.model

import com.example.data.SeedCatalog

enum class CityId(val id: String, val orderIndex: Int) {
    SOLARA("solara", 1),
    PYROFORGE("pyroforge", 2),
    CRYOVALE("cryovale", 3),
    SYLVALIS("sylvalis", 4),
    THALASSIA("thalassia", 5),
    UMBRAHAL("umbrahal", 6),
    APEXIA("apexia", 7);

    companion object {
        fun fromId(raw: String?): CityId =
            entries.firstOrNull { it.id == raw } ?: SOLARA

        val allOrdered: List<CityId> = entries.sortedBy { it.orderIndex }
    }
}

data class WildCardSpawn(
    val spawnId: String,
    val cardId: String,
    val baseX: Float,
    val baseY: Float,
    val patrolRadiusX: Float,
    val patrolRadiusY: Float,
    val speedRad: Float,
    val phaseOffset: Float
) {
    fun cardOrNull(): MonsterCard? = SeedCatalog.cardById(cardId)

    fun positionAt(timeSeconds: Float): Pair<Float, Float> {
        val angle = timeSeconds * speedRad + phaseOffset
        val x = (baseX + kotlin.math.cos(angle.toDouble()).toFloat() * patrolRadiusX).coerceIn(0.08f, 0.92f)
        val y = (baseY + kotlin.math.sin((angle * 1.3f).toDouble()).toFloat() * patrolRadiusY).coerceIn(0.10f, 0.90f)
        return x to y
    }
}

data class AdventureCitySpec(
    val cityId: CityId,
    val name: String,
    val subtitleFr: String,
    val element: ElementType,
    val arenaTheme: ArenaTheme,
    val bossName: String,
    val bossAvatarId: String,
    val bossFrame: AvatarFrameStyle,
    val bossDeckCardIds: List<String>,
    val bossRewardShards: Int,
    val bossRewardXp: Int,
    val chestShards: Int,
    val bossPos: Pair<Float, Float>,
    val chestPos: Pair<Float, Float>,
    val guidePos: Pair<Float, Float>,
    val portalPos: Pair<Float, Float>,
    val wildSpawns: List<WildCardSpawn>,
    val groundDarkHex: Long,
    val groundMidHex: Long,
    val roadHex: Long,
    val accentHex: Long,
    val roofHex: Long
) {
    val previousCityId: CityId?
        get() = CityId.allOrdered.firstOrNull { it.orderIndex == cityId.orderIndex - 1 }
}

data class OnlineCityPlayer(
    val userId: String,
    val playerName: String,
    val cityId: String,
    val posX: Float,
    val posY: Float,
    val avatarId: String,
    val frameStyle: AvatarFrameStyle,
    val avatarElement: ElementType,
    val playerLevel: Int,
    val emote: String
)

object AdventureWorldCatalog {

    val cities: List<AdventureCitySpec> = listOf(
        AdventureCitySpec(
            cityId = CityId.SOLARA,
            name = "Solara",
            subtitleFr = "Cité de l'Aube · Colisée Doré",
            element = ElementType.FEU,
            arenaTheme = ArenaTheme.COLISEUM,
            bossName = "Capitaine Solaris",
            bossAvatarId = "valkyrie",
            bossFrame = AvatarFrameStyle.SOLAR_CROWN,
            bossDeckCardIds = listOf("pyro_imp", "solar_griffin_cub", "ember_hound", "pyro_drake", "terra_sprout", "cryo_wisp"),
            bossRewardShards = 75,
            bossRewardXp = 110,
            chestShards = 60,
            bossPos = 0.78f to 0.22f,
            chestPos = 0.18f to 0.22f,
            guidePos = 0.48f to 0.36f,
            portalPos = 0.84f to 0.80f,
            wildSpawns = listOf(
                WildCardSpawn("solara_w1", "solar_griffin_cub", 0.26f, 0.56f, 0.11f, 0.08f, 0.55f, 0.0f),
                WildCardSpawn("solara_w2", "ember_hound", 0.66f, 0.62f, 0.10f, 0.09f, 0.48f, 2.1f),
                WildCardSpawn("solara_w3", "arcane_djinn_novice", 0.42f, 0.76f, 0.12f, 0.06f, 0.42f, 4.0f)
            ),
            groundDarkHex = 0xFF1D1A26,
            groundMidHex = 0xFF2B2535,
            roadHex = 0xFF473C52,
            accentHex = 0xFFF4B942,
            roofHex = 0xFF6B4E37
        ),
        AdventureCitySpec(
            cityId = CityId.PYROFORGE,
            name = "Pyroforge",
            subtitleFr = "Bastion Magmatique · Forges Vives",
            element = ElementType.FEU,
            arenaTheme = ArenaTheme.VOLCANO,
            bossName = "Forgeron Ignis",
            bossAvatarId = "pyro",
            bossFrame = AvatarFrameStyle.INFERNO_RING,
            bossDeckCardIds = listOf("pyro_drake", "magma_hound", "minotaur_raider", "pyro_imp", "solar_griffin_cub", "ember_hound"),
            bossRewardShards = 95,
            bossRewardXp = 140,
            chestShards = 80,
            bossPos = 0.76f to 0.20f,
            chestPos = 0.20f to 0.78f,
            guidePos = 0.34f to 0.34f,
            portalPos = 0.84f to 0.82f,
            wildSpawns = listOf(
                WildCardSpawn("pyro_w1", "magma_hound", 0.28f, 0.52f, 0.10f, 0.09f, 0.58f, 0.6f),
                WildCardSpawn("pyro_w2", "minotaur_raider", 0.64f, 0.55f, 0.11f, 0.08f, 0.50f, 2.5f),
                WildCardSpawn("pyro_w3", "pyro_drake", 0.50f, 0.26f, 0.09f, 0.07f, 0.46f, 4.4f)
            ),
            groundDarkHex = 0xFF221314,
            groundMidHex = 0xFF341A18,
            roadHex = 0xFF542822,
            accentHex = 0xFFFF5E36,
            roofHex = 0xFF632119
        ),
        AdventureCitySpec(
            cityId = CityId.CRYOVALE,
            name = "Cryovale",
            subtitleFr = "Citadelle Boréale · Palais de Givre",
            element = ElementType.GLACE,
            arenaTheme = ArenaTheme.GLACIER,
            bossName = "Prêtresse Freya",
            bossAvatarId = "cryo",
            bossFrame = AvatarFrameStyle.FROST_HALO,
            bossDeckCardIds = listOf("glacier_crab", "frost_seal", "crystal_crab", "frost_kraken_spawn", "cryo_lynx", "cryo_wisp"),
            bossRewardShards = 120,
            bossRewardXp = 175,
            chestShards = 100,
            bossPos = 0.78f to 0.24f,
            chestPos = 0.16f to 0.26f,
            guidePos = 0.50f to 0.42f,
            portalPos = 0.84f to 0.80f,
            wildSpawns = listOf(
                WildCardSpawn("cryo_w1", "glacier_crab", 0.26f, 0.60f, 0.10f, 0.08f, 0.52f, 1.0f),
                WildCardSpawn("cryo_w2", "frost_seal", 0.64f, 0.62f, 0.12f, 0.07f, 0.47f, 3.1f),
                WildCardSpawn("cryo_w3", "crystal_crab", 0.44f, 0.78f, 0.11f, 0.07f, 0.44f, 5.0f)
            ),
            groundDarkHex = 0xFF0E1F2E,
            groundMidHex = 0xFF173248,
            roadHex = 0xFF2B5674,
            accentHex = 0xFF56E0FF,
            roofHex = 0xFF1E4C6B
        ),
        AdventureCitySpec(
            cityId = CityId.SYLVALIS,
            name = "Sylvalis",
            subtitleFr = "Canopée Émeraude · Jardins Anciens",
            element = ElementType.TERRE,
            arenaTheme = ArenaTheme.FOREST,
            bossName = "Gardien Sylvestre",
            bossAvatarId = "terra",
            bossFrame = AvatarFrameStyle.SOLAR_CROWN,
            bossDeckCardIds = listOf("stone_beetle", "emerald_scorpion", "terra_golem", "thorn_hydra", "jade_arachnid", "terra_sprout"),
            bossRewardShards = 145,
            bossRewardXp = 210,
            chestShards = 120,
            bossPos = 0.76f to 0.22f,
            chestPos = 0.18f to 0.76f,
            guidePos = 0.36f to 0.38f,
            portalPos = 0.84f to 0.80f,
            wildSpawns = listOf(
                WildCardSpawn("sylv_w1", "stone_beetle", 0.28f, 0.52f, 0.11f, 0.09f, 0.50f, 0.2f),
                WildCardSpawn("sylv_w2", "emerald_scorpion", 0.66f, 0.54f, 0.10f, 0.08f, 0.55f, 2.4f),
                WildCardSpawn("sylv_w3", "thorn_hydra", 0.48f, 0.76f, 0.12f, 0.07f, 0.42f, 4.2f)
            ),
            groundDarkHex = 0xFF102117,
            groundMidHex = 0xFF193524,
            roadHex = 0xFF39583D,
            accentHex = 0xFF52D17C,
            roofHex = 0xFF284F33
        ),
        AdventureCitySpec(
            cityId = CityId.THALASSIA,
            name = "Thalassia",
            subtitleFr = "Port des Abysses · Quais Saphir",
            element = ElementType.GLACE,
            arenaTheme = ArenaTheme.COLISEUM,
            bossName = "Amiral Abyssal",
            bossAvatarId = "cryo",
            bossFrame = AvatarFrameStyle.VOID_SIGIL,
            bossDeckCardIds = listOf("frost_kraken_spawn", "crystal_crab", "frost_seal", "cryo_lynx", "jade_arachnid", "glacier_crab"),
            bossRewardShards = 175,
            bossRewardXp = 250,
            chestShards = 145,
            bossPos = 0.80f to 0.24f,
            chestPos = 0.22f to 0.22f,
            guidePos = 0.50f to 0.34f,
            portalPos = 0.84f to 0.80f,
            wildSpawns = listOf(
                WildCardSpawn("thal_w1", "frost_kraken_spawn", 0.30f, 0.58f, 0.12f, 0.09f, 0.48f, 0.8f),
                WildCardSpawn("thal_w2", "jade_arachnid", 0.64f, 0.56f, 0.11f, 0.08f, 0.53f, 2.7f),
                WildCardSpawn("thal_w3", "terra_golem", 0.48f, 0.78f, 0.10f, 0.07f, 0.45f, 4.9f)
            ),
            groundDarkHex = 0xFF0E1D2B,
            groundMidHex = 0xFF162E44,
            roadHex = 0xFF3A5B7A,
            accentHex = 0xFF3ED5C4,
            roofHex = 0xFF204863
        ),
        AdventureCitySpec(
            cityId = CityId.UMBRAHAL,
            name = "Umbrahal",
            subtitleFr = "Métropole d'Obsidienne · Rues Astrales",
            element = ElementType.OMBRE,
            arenaTheme = ArenaTheme.ABYSS,
            bossName = "Maître Nocturne",
            bossAvatarId = "shadow",
            bossFrame = AvatarFrameStyle.VOID_SIGIL,
            bossDeckCardIds = listOf("cinder_owl", "obsidian_raven", "void_djinn", "shadow_stalker", "void_banshee", "arcane_djinn_novice"),
            bossRewardShards = 210,
            bossRewardXp = 300,
            chestShards = 175,
            bossPos = 0.78f to 0.20f,
            chestPos = 0.18f to 0.74f,
            guidePos = 0.34f to 0.36f,
            portalPos = 0.84f to 0.82f,
            wildSpawns = listOf(
                WildCardSpawn("umbr_w1", "cinder_owl", 0.28f, 0.50f, 0.12f, 0.09f, 0.56f, 0.4f),
                WildCardSpawn("umbr_w2", "obsidian_raven", 0.62f, 0.58f, 0.12f, 0.08f, 0.52f, 2.2f),
                WildCardSpawn("umbr_w3", "void_djinn", 0.46f, 0.76f, 0.11f, 0.07f, 0.49f, 4.1f)
            ),
            groundDarkHex = 0xFF150E24,
            groundMidHex = 0xFF23163B,
            roadHex = 0xFF3F2B63,
            accentHex = 0xFFB97BFF,
            roofHex = 0xFF2D1C4D
        ),
        AdventureCitySpec(
            cityId = CityId.APEXIA,
            name = "Apexia",
            subtitleFr = "Sanctuaire Céleste · Trône des 7 Villes",
            element = ElementType.OMBRE,
            arenaTheme = ArenaTheme.ABYSS,
            bossName = "Souverain Apex",
            bossAvatarId = "cursed",
            bossFrame = AvatarFrameStyle.CURSED_THORN,
            bossDeckCardIds = listOf("ignis_rex", "leviathan_cryo", "void_djinn", "terra_golem", "minotaur_raider", "obsidian_raven"),
            bossRewardShards = 300,
            bossRewardXp = 420,
            chestShards = 240,
            bossPos = 0.76f to 0.20f,
            chestPos = 0.18f to 0.24f,
            guidePos = 0.50f to 0.36f,
            portalPos = 0.84f to 0.80f,
            wildSpawns = listOf(
                WildCardSpawn("apex_w1", "void_djinn", 0.28f, 0.58f, 0.12f, 0.08f, 0.58f, 0.5f),
                WildCardSpawn("apex_w2", "minotaur_raider", 0.64f, 0.56f, 0.12f, 0.09f, 0.54f, 2.6f),
                WildCardSpawn("apex_w3", "frost_kraken_spawn", 0.46f, 0.76f, 0.12f, 0.07f, 0.50f, 4.7f),
                WildCardSpawn("apex_w4", "obsidian_raven", 0.36f, 0.30f, 0.10f, 0.07f, 0.60f, 1.5f)
            ),
            groundDarkHex = 0xFF161328,
            groundMidHex = 0xFF251E42,
            roadHex = 0xFF4C3C78,
            accentHex = 0xFFFFD166,
            roofHex = 0xFF35285C
        )
    )

    fun cityById(cityId: String?): AdventureCitySpec {
        val target = CityId.fromId(cityId)
        return cities.first { it.cityId == target }
    }

    fun isCityUnlocked(cityId: CityId, clearedCities: Set<String>): Boolean {
        if (cityId == CityId.SOLARA) return true
        val prev = cityById(cityId.id).previousCityId ?: return true
        return clearedCities.contains(prev.id)
    }
}
