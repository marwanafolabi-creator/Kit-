package com.example.model

import com.example.data.SeedCatalog

enum class CityId(val id: String, val orderIndex: Int) {
    SOLARA("solara", 1),
    PYROFORGE("pyroforge", 2),
    CRYOVALE("cryovale", 3),
    SYLVALIS("sylvalis", 4),
    THALASSIA("thalassia", 5),
    UMBRAHAL("umbrahal", 6),
    APEXIA("apexia", 7),
    ZEPHYRIA("zephyria", 8),
    FOUDREMONT("foudremont", 9),
    VERDANCIA("verdancia", 10),
    OBSIDIANA("obsidiana", 11),
    CORALLIA("corallia", 12),
    AURELIA("aurelia", 13),
    CHRONOPOLIS("chronopolis", 14),
    ELYSIA("elysia", 15);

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

enum class AdventureSeason(
    val id: String,
    val labelFr: String,
    val iconEmoji: String,
    val accentHex: Long,
    val effectHintFr: String
) {
    ETE(
        id = "ete",
        labelFr = "Été",
        iconEmoji = "☀️",
        accentHex = 0xFFF4B942,
        effectHintFr = "Soleil d'Été · Fleurs & éclats dorés"
    ),
    PLUIE(
        id = "pluie",
        labelFr = "Pluie",
        iconEmoji = "🌧️",
        accentHex = 0xFF47CFFF,
        effectHintFr = "Saison des Pluies · Averses & flaques"
    ),
    HIVER(
        id = "hiver",
        labelFr = "Hiver",
        iconEmoji = "❄️",
        accentHex = 0xFFE6FAFF,
        effectHintFr = "Saison d'Hiver · Neige & givre boréal"
    );

    fun next(): AdventureSeason = when (this) {
        ETE -> PLUIE
        PLUIE -> HIVER
        HIVER -> ETE
    }

    companion object {
        fun fromId(raw: String?): AdventureSeason =
            entries.firstOrNull { it.id == raw || it.name == raw } ?: ETE
    }
}

enum class NatureZoneKind(val labelFr: String) {
    TALL_GRASS("Hautes Herbes"),
    FOREST("Forêt")
}

data class NatureZoneSpec(
    val normX: Float,
    val normY: Float,
    val radiusNorm: Float,
    val kind: NatureZoneKind,
    val labelFr: String
)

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
    val shopPos: Pair<Float, Float> = 0.20f to 0.45f,
    val healCenterPos: Pair<Float, Float> = 0.80f to 0.47f,
    val natureZones: List<NatureZoneSpec> = defaultNatureZones,
    val wildSpawns: List<WildCardSpawn>,
    val groundDarkHex: Long,
    val groundMidHex: Long,
    val roadHex: Long,
    val accentHex: Long,
    val roofHex: Long
) {
    val previousCityId: CityId?
        get() = CityId.allOrdered.firstOrNull { it.orderIndex == cityId.orderIndex - 1 }

    val wildRewardXp: Int
        get() = 45 + cityId.orderIndex * 10

    val rivalTrainerPos: Pair<Float, Float>
        get() = if (cityId.orderIndex % 2 == 0) 0.36f to 0.54f else 0.62f to 0.54f

    val rivalTrainerName: String
        get() = "Évocateur ${
            listOf(
                "Kael", "Nora", "Soren", "Lyna", "Tarek",
                "Iris", "Darius", "Maya", "Zane", "Cléa",
                "Ronan", "Éva", "Vex", "Yuna", "Ares"
            )[(cityId.orderIndex - 1).coerceIn(0, 14)]
        }"

    val rivalTrainerAvatarId: String
        get() = when (element) {
            ElementType.FEU -> "pyro"
            ElementType.GLACE -> "cryo"
            ElementType.TERRE -> "terra"
            ElementType.OMBRE -> "shadow"
        }

    val rivalRewardShards: Int
        get() = 45 + cityId.orderIndex * 5

    val rivalRewardXp: Int
        get() = 70 + cityId.orderIndex * 12

    companion object {
        val defaultNatureZones: List<NatureZoneSpec> = listOf(
            NatureZoneSpec(0.28f, 0.28f, 0.095f, NatureZoneKind.FOREST, "Forêt Nord"),
            NatureZoneSpec(0.24f, 0.67f, 0.095f, NatureZoneKind.TALL_GRASS, "Hautes Herbes"),
            NatureZoneSpec(0.66f, 0.66f, 0.095f, NatureZoneKind.FOREST, "Bois Est"),
            NatureZoneSpec(0.64f, 0.30f, 0.085f, NatureZoneKind.TALL_GRASS, "Clairière")
        )
    }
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
            shopPos = 0.20f to 0.44f,
            healCenterPos = 0.80f to 0.46f,
            wildSpawns = listOf(
                WildCardSpawn("solara_w1", "solar_griffin_cub", 0.24f, 0.67f, 0.048f, 0.040f, 0.55f, 0.0f),
                WildCardSpawn("solara_w2", "ember_hound", 0.66f, 0.66f, 0.048f, 0.040f, 0.48f, 2.1f),
                WildCardSpawn("solara_w3", "arcane_djinn_novice", 0.28f, 0.28f, 0.045f, 0.038f, 0.42f, 4.0f)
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
            shopPos = 0.20f to 0.44f,
            healCenterPos = 0.80f to 0.48f,
            wildSpawns = listOf(
                WildCardSpawn("pyro_w1", "magma_hound", 0.24f, 0.67f, 0.048f, 0.040f, 0.58f, 0.6f),
                WildCardSpawn("pyro_w2", "minotaur_raider", 0.66f, 0.66f, 0.048f, 0.040f, 0.50f, 2.5f),
                WildCardSpawn("pyro_w3", "pyro_drake", 0.64f, 0.30f, 0.044f, 0.036f, 0.46f, 4.4f)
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
            shopPos = 0.20f to 0.46f,
            healCenterPos = 0.80f to 0.46f,
            wildSpawns = listOf(
                WildCardSpawn("cryo_w1", "glacier_crab", 0.24f, 0.67f, 0.048f, 0.040f, 0.52f, 1.0f),
                WildCardSpawn("cryo_w2", "frost_seal", 0.66f, 0.66f, 0.048f, 0.040f, 0.47f, 3.1f),
                WildCardSpawn("cryo_w3", "crystal_crab", 0.28f, 0.28f, 0.045f, 0.038f, 0.44f, 5.0f)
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
            shopPos = 0.20f to 0.44f,
            healCenterPos = 0.80f to 0.46f,
            wildSpawns = listOf(
                WildCardSpawn("sylv_w1", "stone_beetle", 0.24f, 0.67f, 0.048f, 0.040f, 0.50f, 0.2f),
                WildCardSpawn("sylv_w2", "emerald_scorpion", 0.66f, 0.66f, 0.048f, 0.040f, 0.55f, 2.4f),
                WildCardSpawn("sylv_w3", "thorn_hydra", 0.64f, 0.30f, 0.044f, 0.036f, 0.42f, 4.2f)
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
            bossRewardShards = 165,
            bossRewardXp = 240,
            chestShards = 135,
            bossPos = 0.80f to 0.24f,
            chestPos = 0.22f to 0.22f,
            guidePos = 0.50f to 0.34f,
            portalPos = 0.84f to 0.80f,
            shopPos = 0.20f to 0.46f,
            healCenterPos = 0.80f to 0.48f,
            wildSpawns = listOf(
                WildCardSpawn("thal_w1", "frost_kraken_spawn", 0.24f, 0.67f, 0.048f, 0.040f, 0.48f, 0.8f),
                WildCardSpawn("thal_w2", "jade_arachnid", 0.66f, 0.66f, 0.048f, 0.040f, 0.53f, 2.7f),
                WildCardSpawn("thal_w3", "terra_golem", 0.28f, 0.28f, 0.045f, 0.038f, 0.45f, 4.9f)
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
            bossRewardShards = 185,
            bossRewardXp = 270,
            chestShards = 150,
            bossPos = 0.78f to 0.20f,
            chestPos = 0.18f to 0.74f,
            guidePos = 0.34f to 0.36f,
            portalPos = 0.84f to 0.82f,
            shopPos = 0.20f to 0.44f,
            healCenterPos = 0.78f to 0.48f,
            wildSpawns = listOf(
                WildCardSpawn("umbr_w1", "cinder_owl", 0.24f, 0.67f, 0.048f, 0.040f, 0.56f, 0.4f),
                WildCardSpawn("umbr_w2", "obsidian_raven", 0.66f, 0.66f, 0.048f, 0.040f, 0.52f, 2.2f),
                WildCardSpawn("umbr_w3", "void_djinn", 0.64f, 0.30f, 0.044f, 0.036f, 0.49f, 4.1f)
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
            subtitleFr = "Sanctuaire Céleste · Porte des Nuées",
            element = ElementType.OMBRE,
            arenaTheme = ArenaTheme.ABYSS,
            bossName = "Souverain Apex",
            bossAvatarId = "cursed",
            bossFrame = AvatarFrameStyle.CURSED_THORN,
            bossDeckCardIds = listOf("ignis_rex", "leviathan_cryo", "void_djinn", "terra_golem", "minotaur_raider", "obsidian_raven"),
            bossRewardShards = 210,
            bossRewardXp = 300,
            chestShards = 165,
            bossPos = 0.76f to 0.20f,
            chestPos = 0.18f to 0.24f,
            guidePos = 0.50f to 0.36f,
            portalPos = 0.84f to 0.80f,
            shopPos = 0.20f to 0.45f,
            healCenterPos = 0.80f to 0.47f,
            wildSpawns = listOf(
                WildCardSpawn("apex_w1", "void_djinn", 0.24f, 0.67f, 0.048f, 0.040f, 0.58f, 0.5f),
                WildCardSpawn("apex_w2", "minotaur_raider", 0.66f, 0.66f, 0.048f, 0.040f, 0.54f, 2.6f),
                WildCardSpawn("apex_w3", "frost_kraken_spawn", 0.28f, 0.28f, 0.045f, 0.038f, 0.50f, 4.7f),
                WildCardSpawn("apex_w4", "obsidian_raven", 0.64f, 0.30f, 0.044f, 0.036f, 0.60f, 1.5f)
            ),
            groundDarkHex = 0xFF161328,
            groundMidHex = 0xFF251E42,
            roadHex = 0xFF4C3C78,
            accentHex = 0xFFFFD166,
            roofHex = 0xFF35285C
        ),
        AdventureCitySpec(
            cityId = CityId.ZEPHYRIA,
            name = "Zéphyria",
            subtitleFr = "Citadelle des Vents · Ponts Aériens",
            element = ElementType.GLACE,
            arenaTheme = ArenaTheme.COLISEUM,
            bossName = "Valkyrie Zéphyr",
            bossAvatarId = "valkyrie",
            bossFrame = AvatarFrameStyle.FROST_HALO,
            bossDeckCardIds = listOf("solar_griffin_cub", "cryo_lynx", "frost_seal", "obsidian_raven", "crystal_crab", "arcane_djinn_novice"),
            bossRewardShards = 230,
            bossRewardXp = 325,
            chestShards = 180,
            bossPos = 0.78f to 0.22f,
            chestPos = 0.18f to 0.74f,
            guidePos = 0.48f to 0.34f,
            portalPos = 0.84f to 0.80f,
            shopPos = 0.20f to 0.44f,
            healCenterPos = 0.78f to 0.46f,
            wildSpawns = listOf(
                WildCardSpawn("zeph_w1", "solar_griffin_cub", 0.24f, 0.67f, 0.048f, 0.040f, 0.58f, 0.3f),
                WildCardSpawn("zeph_w2", "cryo_lynx", 0.66f, 0.66f, 0.048f, 0.040f, 0.52f, 2.0f),
                WildCardSpawn("zeph_w3", "cinder_owl", 0.64f, 0.30f, 0.044f, 0.036f, 0.55f, 4.2f)
            ),
            groundDarkHex = 0xFF102432,
            groundMidHex = 0xFF18384D,
            roadHex = 0xFF2D5E7E,
            accentHex = 0xFF7BE0FF,
            roofHex = 0xFF1E4966
        ),
        AdventureCitySpec(
            cityId = CityId.FOUDREMONT,
            name = "Foudremont",
            subtitleFr = "Pics Orageux · Paratonnerres",
            element = ElementType.FEU,
            arenaTheme = ArenaTheme.VOLCANO,
            bossName = "Titan Tonnerre",
            bossAvatarId = "pyro",
            bossFrame = AvatarFrameStyle.INFERNO_RING,
            bossDeckCardIds = listOf("minotaur_raider", "magma_hound", "pyro_drake", "void_djinn", "ember_hound", "solar_griffin_cub"),
            bossRewardShards = 250,
            bossRewardXp = 350,
            chestShards = 195,
            bossPos = 0.76f to 0.20f,
            chestPos = 0.20f to 0.24f,
            guidePos = 0.36f to 0.36f,
            portalPos = 0.84f to 0.82f,
            shopPos = 0.20f to 0.46f,
            healCenterPos = 0.80f to 0.46f,
            wildSpawns = listOf(
                WildCardSpawn("foud_w1", "minotaur_raider", 0.24f, 0.67f, 0.048f, 0.040f, 0.56f, 0.7f),
                WildCardSpawn("foud_w2", "magma_hound", 0.66f, 0.66f, 0.048f, 0.040f, 0.54f, 2.8f),
                WildCardSpawn("foud_w3", "arcane_djinn_novice", 0.28f, 0.28f, 0.045f, 0.038f, 0.50f, 4.9f)
            ),
            groundDarkHex = 0xFF1B162C,
            groundMidHex = 0xFF292145,
            roadHex = 0xFF4B3D7A,
            accentHex = 0xFFFFD93D,
            roofHex = 0xFF3A2D5C
        ),
        AdventureCitySpec(
            cityId = CityId.VERDANCIA,
            name = "Verdancia",
            subtitleFr = "Sanctuaire Jungle · Lierres Runiques",
            element = ElementType.TERRE,
            arenaTheme = ArenaTheme.FOREST,
            bossName = "Druide Verdant",
            bossAvatarId = "terra",
            bossFrame = AvatarFrameStyle.SOLAR_CROWN,
            bossDeckCardIds = listOf("thorn_hydra", "terra_golem", "emerald_scorpion", "jade_arachnid", "stone_beetle", "terra_sprout"),
            bossRewardShards = 270,
            bossRewardXp = 375,
            chestShards = 210,
            bossPos = 0.78f to 0.22f,
            chestPos = 0.18f to 0.76f,
            guidePos = 0.50f to 0.36f,
            portalPos = 0.84f to 0.80f,
            shopPos = 0.20f to 0.44f,
            healCenterPos = 0.78f to 0.48f,
            wildSpawns = listOf(
                WildCardSpawn("verd_w1", "thorn_hydra", 0.24f, 0.67f, 0.048f, 0.040f, 0.52f, 0.9f),
                WildCardSpawn("verd_w2", "jade_arachnid", 0.66f, 0.66f, 0.048f, 0.040f, 0.50f, 2.5f),
                WildCardSpawn("verd_w3", "terra_golem", 0.64f, 0.30f, 0.044f, 0.036f, 0.46f, 4.4f)
            ),
            groundDarkHex = 0xFF0E2318,
            groundMidHex = 0xFF163B27,
            roadHex = 0xFF2E5C3E,
            accentHex = 0xFF38E54D,
            roofHex = 0xFF1E4F2F
        ),
        AdventureCitySpec(
            cityId = CityId.OBSIDIANA,
            name = "Obsidiana",
            subtitleFr = "Cratère Noir · Basalte Brûlant",
            element = ElementType.OMBRE,
            arenaTheme = ArenaTheme.ABYSS,
            bossName = "Seigneur Basalte",
            bossAvatarId = "cursed",
            bossFrame = AvatarFrameStyle.CURSED_THORN,
            bossDeckCardIds = listOf("void_djinn", "obsidian_raven", "magma_hound", "shadow_stalker", "cinder_owl", "minotaur_raider"),
            bossRewardShards = 295,
            bossRewardXp = 400,
            chestShards = 225,
            bossPos = 0.78f to 0.20f,
            chestPos = 0.18f to 0.22f,
            guidePos = 0.36f to 0.34f,
            portalPos = 0.84f to 0.82f,
            shopPos = 0.20f to 0.45f,
            healCenterPos = 0.80f to 0.46f,
            wildSpawns = listOf(
                WildCardSpawn("obsi_w1", "obsidian_raven", 0.24f, 0.67f, 0.048f, 0.040f, 0.59f, 0.4f),
                WildCardSpawn("obsi_w2", "void_djinn", 0.66f, 0.66f, 0.048f, 0.040f, 0.55f, 2.3f),
                WildCardSpawn("obsi_w3", "shadow_stalker", 0.28f, 0.28f, 0.045f, 0.038f, 0.52f, 4.1f)
            ),
            groundDarkHex = 0xFF17121E,
            groundMidHex = 0xFF261C30,
            roadHex = 0xFF473159,
            accentHex = 0xFFFF5D8F,
            roofHex = 0xFF381F42
        ),
        AdventureCitySpec(
            cityId = CityId.CORALLIA,
            name = "Corallia",
            subtitleFr = "Lagons Éternels · Récifs Luminis",
            element = ElementType.GLACE,
            arenaTheme = ArenaTheme.GLACIER,
            bossName = "Sirène Corail",
            bossAvatarId = "cryo",
            bossFrame = AvatarFrameStyle.FROST_HALO,
            bossDeckCardIds = listOf("frost_kraken_spawn", "crystal_crab", "glacier_crab", "frost_seal", "cryo_lynx", "cryo_wisp"),
            bossRewardShards = 320,
            bossRewardXp = 430,
            chestShards = 240,
            bossPos = 0.76f to 0.22f,
            chestPos = 0.20f to 0.76f,
            guidePos = 0.50f to 0.36f,
            portalPos = 0.84f to 0.80f,
            shopPos = 0.20f to 0.44f,
            healCenterPos = 0.78f to 0.48f,
            wildSpawns = listOf(
                WildCardSpawn("cora_w1", "crystal_crab", 0.24f, 0.67f, 0.048f, 0.040f, 0.52f, 0.5f),
                WildCardSpawn("cora_w2", "frost_kraken_spawn", 0.66f, 0.66f, 0.048f, 0.040f, 0.50f, 2.7f),
                WildCardSpawn("cora_w3", "frost_seal", 0.64f, 0.30f, 0.044f, 0.036f, 0.48f, 4.6f)
            ),
            groundDarkHex = 0xFF0B242B,
            groundMidHex = 0xFF123B45,
            roadHex = 0xFF236675,
            accentHex = 0xFF00F5D4,
            roofHex = 0xFF165260
        ),
        AdventureCitySpec(
            cityId = CityId.AURELIA,
            name = "Aurélia",
            subtitleFr = "Dunes Dorées · Pyramides Solaires",
            element = ElementType.FEU,
            arenaTheme = ArenaTheme.COLISEUM,
            bossName = "Pharaon Auréus",
            bossAvatarId = "valkyrie",
            bossFrame = AvatarFrameStyle.SOLAR_CROWN,
            bossDeckCardIds = listOf("ignis_rex", "pyro_drake", "solar_griffin_cub", "minotaur_raider", "emerald_scorpion", "terra_golem"),
            bossRewardShards = 350,
            bossRewardXp = 460,
            chestShards = 260,
            bossPos = 0.78f to 0.20f,
            chestPos = 0.18f to 0.24f,
            guidePos = 0.48f to 0.36f,
            portalPos = 0.84f to 0.80f,
            shopPos = 0.20f to 0.45f,
            healCenterPos = 0.80f to 0.47f,
            wildSpawns = listOf(
                WildCardSpawn("aure_w1", "emerald_scorpion", 0.24f, 0.67f, 0.048f, 0.040f, 0.55f, 0.2f),
                WildCardSpawn("aure_w2", "pyro_drake", 0.66f, 0.66f, 0.048f, 0.040f, 0.54f, 2.4f),
                WildCardSpawn("aure_w3", "minotaur_raider", 0.28f, 0.28f, 0.045f, 0.038f, 0.52f, 4.5f)
            ),
            groundDarkHex = 0xFF241B10,
            groundMidHex = 0xFF382A16,
            roadHex = 0xFF6B4F24,
            accentHex = 0xFFFFB703,
            roofHex = 0xFF523B18
        ),
        AdventureCitySpec(
            cityId = CityId.CHRONOPOLIS,
            name = "Chronopolis",
            subtitleFr = "Cité des Horloges · Rouages d'Éther",
            element = ElementType.OMBRE,
            arenaTheme = ArenaTheme.ABYSS,
            bossName = "Archimage Chronos",
            bossAvatarId = "shadow",
            bossFrame = AvatarFrameStyle.VOID_SIGIL,
            bossDeckCardIds = listOf("nox_archon", "leviathan_cryo", "void_djinn", "crystal_crab", "obsidian_raven", "terra_golem"),
            bossRewardShards = 380,
            bossRewardXp = 500,
            chestShards = 285,
            bossPos = 0.78f to 0.20f,
            chestPos = 0.20f to 0.74f,
            guidePos = 0.36f to 0.36f,
            portalPos = 0.84f to 0.82f,
            shopPos = 0.20f to 0.44f,
            healCenterPos = 0.78f to 0.46f,
            wildSpawns = listOf(
                WildCardSpawn("chro_w1", "void_djinn", 0.24f, 0.67f, 0.048f, 0.040f, 0.60f, 0.6f),
                WildCardSpawn("chro_w2", "crystal_crab", 0.66f, 0.66f, 0.048f, 0.040f, 0.56f, 2.5f),
                WildCardSpawn("chro_w3", "arcane_djinn_novice", 0.64f, 0.30f, 0.044f, 0.036f, 0.54f, 4.3f)
            ),
            groundDarkHex = 0xFF121829,
            groundMidHex = 0xFF1E2845,
            roadHex = 0xFF36487A,
            accentHex = 0xFF72EFDD,
            roofHex = 0xFF293860
        ),
        AdventureCitySpec(
            cityId = CityId.ELYSIA,
            name = "Élysia",
            subtitleFr = "Palais des 15 Couronnes · Zénith Ultime",
            element = ElementType.FEU,
            arenaTheme = ArenaTheme.COLISEUM,
            bossName = "Empereur Élysion",
            bossAvatarId = "valkyrie",
            bossFrame = AvatarFrameStyle.SOLAR_CROWN,
            bossDeckCardIds = listOf("solaris_wyrm", "glacier_emperor", "aether_behemoth", "kronos_obsidian", "void_djinn", "thorn_hydra"),
            bossRewardShards = 500,
            bossRewardXp = 650,
            chestShards = 350,
            bossPos = 0.76f to 0.20f,
            chestPos = 0.18f to 0.24f,
            guidePos = 0.50f to 0.36f,
            portalPos = 0.84f to 0.80f,
            shopPos = 0.20f to 0.45f,
            healCenterPos = 0.80f to 0.47f,
            wildSpawns = listOf(
                WildCardSpawn("elys_w1", "void_djinn", 0.24f, 0.67f, 0.048f, 0.040f, 0.62f, 0.5f),
                WildCardSpawn("elys_w2", "thorn_hydra", 0.66f, 0.66f, 0.048f, 0.040f, 0.58f, 2.6f),
                WildCardSpawn("elys_w3", "frost_kraken_spawn", 0.28f, 0.28f, 0.045f, 0.038f, 0.54f, 4.7f),
                WildCardSpawn("elys_w4", "magma_hound", 0.64f, 0.30f, 0.044f, 0.036f, 0.64f, 1.5f)
            ),
            groundDarkHex = 0xFF1E1433,
            groundMidHex = 0xFF2F2052,
            roadHex = 0xFF593D94,
            accentHex = 0xFFFFEA70,
            roofHex = 0xFF442E73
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
