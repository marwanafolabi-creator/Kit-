package com.example.model

enum class PotionTier(
    val id: String,
    val labelFr: String,
    val rarityLabelFr: String,
    val priceShards: Int,
    val battleHealHp: Int,
    val cardsHealedCount: Int,
    val colorHex: Long,
    val descriptionFr: String
) {
    NORMAL(
        id = "potion_normal",
        labelFr = "Potion Normale",
        rarityLabelFr = "Normale",
        priceShards = 35,
        battleHealHp = 6,
        cardsHealedCount = 1,
        colorHex = 0xFF3FD0A4,
        descriptionFr = "Restaure +6 PV au Héros en duel ou soigne 1 carte blessée."
    ),
    RARE(
        id = "potion_rare",
        labelFr = "Potion Rare",
        rarityLabelFr = "Rare",
        priceShards = 85,
        battleHealHp = 12,
        cardsHealedCount = 3,
        colorHex = 0xFF47CFFF,
        descriptionFr = "Restaure +12 PV au Héros en duel ou soigne 3 cartes blessées."
    ),
    LEGEND(
        id = "potion_legend",
        labelFr = "Élixir Légende",
        rarityLabelFr = "Légende",
        priceShards = 180,
        battleHealHp = 22,
        cardsHealedCount = 99,
        colorHex = 0xFFF4B942,
        descriptionFr = "Restaure +22 PV au Héros en duel ou soigne toute votre équipe."
    );

    companion object {
        fun fromId(raw: String?): PotionTier =
            entries.firstOrNull { it.id == raw || it.name == raw } ?: NORMAL
    }
}

enum class RpgCardTier(val labelFr: String, val colorHex: Long) {
    NORMALE("Normale", 0xFF3FD0A4),
    RARE("Rare", 0xFF47CFFF),
    LEGENDE("Légende", 0xFFF4B942)
}

data class MountCard(
    val id: String,
    val name: String,
    val title: String,
    val tier: RpgCardTier,
    val element: ElementType,
    val speedMultiplier: Float,
    val priceShards: Int,
    val primaryHex: Long,
    val accentHex: Long,
    val bonusLabelFr: String,
    val lore: String,
    val isPassExclusive: Boolean = false
) {
    val speedPercentBonus: Int
        get() = ((speedMultiplier - 1f) * 100f).toInt()
}

data class NpcCard(
    val id: String,
    val cityId: CityId,
    val name: String,
    val roleFr: String,
    val tier: RpgCardTier,
    val element: ElementType,
    val avatarId: String,
    val passivePerkFr: String,
    val lore: String
)

enum class QuestCategory(val labelFr: String) {
    HEAL("Soins"),
    SHOP("Magasin"),
    COMBAT("Chasse"),
    MOUNT("Monture"),
    NPC("PNJ"),
    CITIES("Villes"),
    HOUSE("Maison")
}

data class AdventureQuest(
    val id: String,
    val titleFr: String,
    val descriptionFr: String,
    val category: QuestCategory,
    val targetCount: Int,
    val rewardShards: Int,
    val rewardXp: Int = 0,
    val rewardPotionTier: PotionTier? = null,
    val rewardPotionCount: Int = 0,
    val rewardMountId: String? = null,
    val isHouseQuest: Boolean = false
)

data class CityHouseSpec(
    val id: String,
    val cityId: CityId,
    val houseTitleFr: String,
    val doorNormX: Float,
    val doorNormY: Float,
    val buildingWorldX: Float,
    val buildingWorldZ: Float,
    val npcName: String,
    val npcRoleFr: String,
    val npcAvatarId: String,
    val greetingFr: String,
    val questId: String
)

data class RpgInventoryState(
    val normalPotions: Int = 2,
    val rarePotions: Int = 1,
    val legendPotions: Int = 0,
    val currentSeason: AdventureSeason = AdventureSeason.ETE,
    val ownedMountIds: Set<String> = emptySet(),
    val equippedMountId: String? = null,
    val unlockedNpcCardIds: Set<String> = emptySet(),
    val injuredCardIds: Set<String> = emptySet(),
    val wildBattlesWon: Int = 0,
    val trainerBattlesWon: Int = 0,
    val shopPurchasesCount: Int = 0,
    val healCenterUsesCount: Int = 0,
    val visitedHouseIds: Set<String> = emptySet(),
    val acceptedHouseQuestIds: Set<String> = emptySet(),
    val claimedQuestIds: Set<String> = emptySet()
) {
    fun potionCount(tier: PotionTier): Int = when (tier) {
        PotionTier.NORMAL -> normalPotions
        PotionTier.RARE -> rarePotions
        PotionTier.LEGEND -> legendPotions
    }

    val totalPotions: Int
        get() = normalPotions + rarePotions + legendPotions

    val equippedMount: MountCard?
        get() = equippedMountId?.let { RpgCatalog.mountById(it) }

    val movementSpeedMultiplier: Float
        get() = equippedMount?.speedMultiplier ?: 1.0f

    val activeQuests: List<AdventureQuest>
        get() = RpgCatalog.quests.filter { !it.isHouseQuest || it.id in acceptedHouseQuestIds || it.id in claimedQuestIds }

    fun questProgress(quest: AdventureQuest, clearedCitiesCount: Int): Int = when (quest.id) {
        "q_first_heal" -> healCenterUsesCount
        "q_shop_regular" -> shopPurchasesCount
        "q_wild_hunter" -> wildBattlesWon
        "q_mount_rider" -> if (equippedMountId != null) 1 else 0
        "q_npc_collector" -> unlockedNpcCardIds.size
        "q_cities_5" -> clearedCitiesCount
        "q_cities_10" -> clearedCitiesCount
        "q_cities_15" -> clearedCitiesCount
        "q_house_explorer" -> visitedHouseIds.size
        "q_house_grass_hunt" -> wildBattlesWon
        "q_house_elixir" -> shopPurchasesCount
        "q_house_care" -> healCenterUsesCount
        "q_house_mounts" -> ownedMountIds.size
        "q_house_grand_hunt" -> wildBattlesWon
        else -> 0
    }
}

object RpgCatalog {

    val mountCards: List<MountCard> = listOf(
        MountCard(
            id = "mount_braise",
            name = "Poney de Braise",
            title = "Monture des Forges",
            tier = RpgCardTier.NORMALE,
            element = ElementType.FEU,
            speedMultiplier = 1.28f,
            priceShards = 110,
            primaryHex = 0xFFFF6E40,
            accentHex = 0xFFFFD166,
            bonusLabelFr = "+28% Vitesse 3D",
            lore = "Galope sur les pavés incandescents sans jamais se fatiguer."
        ),
        MountCard(
            id = "mount_loup_givre",
            name = "Loup Boréal",
            title = "Monture des Glaciers",
            tier = RpgCardTier.NORMALE,
            element = ElementType.GLACE,
            speedMultiplier = 1.38f,
            priceShards = 160,
            primaryHex = 0xFF47CFFF,
            accentHex = 0xFFE6FAFF,
            bonusLabelFr = "+38% Vitesse 3D",
            lore = "Fend la neige et les tempêtes boréales avec grâce."
        ),
        MountCard(
            id = "mount_cerf_jade",
            name = "Cerf d'Émeraude",
            title = "Gardien Sylvestre",
            tier = RpgCardTier.RARE,
            element = ElementType.TERRE,
            speedMultiplier = 1.52f,
            priceShards = 240,
            primaryHex = 0xFF3FD0A4,
            accentHex = 0xFFA7F3D0,
            bonusLabelFr = "+52% Vitesse 3D",
            lore = "Ses sabots font éclore des runes végétales sur les routes."
        ),
        MountCard(
            id = "mount_griffon_sol",
            name = "Griffon Solaire",
            title = "Courrier des Cimes",
            tier = RpgCardTier.RARE,
            element = ElementType.FEU,
            speedMultiplier = 1.68f,
            priceShards = 340,
            primaryHex = 0xFFF4B942,
            accentHex = 0xFFFFF3B0,
            bonusLabelFr = "+68% Vitesse 3D",
            lore = "Plane au ras des places citadines entre chaque quartier."
        ),
        MountCard(
            id = "mount_wyrm_astral",
            name = "Wyrm d'Obsidienne",
            title = "Ombre Rapide",
            tier = RpgCardTier.LEGENDE,
            element = ElementType.OMBRE,
            speedMultiplier = 1.88f,
            priceShards = 520,
            primaryHex = 0xFFB97BFF,
            accentHex = 0xFF64DFDF,
            bonusLabelFr = "+88% Vitesse 3D",
            lore = "Une chimère draconique apprivoisée pour la traversée des 15 cités."
        ),
        MountCard(
            id = "mount_pegase_elys",
            name = "Pégase Élyséen",
            title = "Souverain des Vents",
            tier = RpgCardTier.LEGENDE,
            element = ElementType.GLACE,
            speedMultiplier = 2.15f,
            priceShards = 720,
            primaryHex = 0xFFFFEA70,
            accentHex = 0xFF56E0FF,
            bonusLabelFr = "+115% Vitesse 3D",
            lore = "La monture légendaire du Palais Élysia, plus rapide que l'éclair."
        ),
        MountCard(
            id = "mount_aurore_s1",
            name = "Chimère d'Aurore S1",
            title = "Exclusivité Saison 1",
            tier = RpgCardTier.RARE,
            element = ElementType.GLACE,
            speedMultiplier = 1.60f,
            priceShards = 0,
            primaryHex = 0xFF47CFFF,
            accentHex = 0xFFB97BFF,
            bonusLabelFr = "+60% Vitesse 3D · Pass S1",
            lore = "Monture exclusive du Palier 6 du Game Pass Saison 1.",
            isPassExclusive = true
        ),
        MountCard(
            id = "mount_phenix_s1",
            name = "Phénix Solaire S1",
            title = "Joyau Ultime Saison 1",
            tier = RpgCardTier.LEGENDE,
            element = ElementType.FEU,
            speedMultiplier = 2.25f,
            priceShards = 0,
            primaryHex = 0xFFF4B942,
            accentHex = 0xFFFF5E5B,
            bonusLabelFr = "+125% Vitesse 3D · Pass S1",
            lore = "Monture ultime débloquée au Palier 12 du Game Pass Saison 1.",
            isPassExclusive = true
        )
    )

    val npcCards: List<NpcCard> = listOf(
        NpcCard(
            id = "npc_solara",
            cityId = CityId.SOLARA,
            name = "Érudit Aldric",
            roleFr = "Archiviste du Colisée",
            tier = RpgCardTier.NORMALE,
            element = ElementType.FEU,
            avatarId = "valkyrie",
            passivePerkFr = "Guide des Débutants · +10 XP Lore",
            lore = "Accueille chaque nouveau dresseur aux portes dorées de Solara."
        ),
        NpcCard(
            id = "npc_pyroforge",
            cityId = CityId.PYROFORGE,
            name = "Maîtresse Kaela",
            roleFr = "Alchimiste des Forges",
            tier = RpgCardTier.NORMALE,
            element = ElementType.FEU,
            avatarId = "pyro",
            passivePerkFr = "Distillation Ignée · Potions de Braise",
            lore = "Prépare les flacons de soins les plus purs au cœur des volcans."
        ),
        NpcCard(
            id = "npc_cryovale",
            cityId = CityId.CRYOVALE,
            name = "Soigneuse Lyria",
            roleFr = "Prêtresse du Centre Boréal",
            tier = RpgCardTier.NORMALE,
            element = ElementType.GLACE,
            avatarId = "cryo",
            passivePerkFr = "Aura Cristalline · Soins Rapides",
            lore = "Veille sur la santé des chimères blessées dans la toundra."
        ),
        NpcCard(
            id = "npc_sylvalis",
            cityId = CityId.SYLVALIS,
            name = "Marchand Orin",
            roleFr = "Négociant de la Canopée",
            tier = RpgCardTier.NORMALE,
            element = ElementType.TERRE,
            avatarId = "terra",
            passivePerkFr = "Comptoir d'Émeraude · Équipement",
            lore = "Fournit montures sylvestres et potions aux voyageurs."
        ),
        NpcCard(
            id = "npc_thalassia",
            cityId = CityId.THALASSIA,
            name = "Amirale Néréa",
            roleFr = "Capitaine des Quais",
            tier = RpgCardTier.RARE,
            element = ElementType.GLACE,
            avatarId = "cryo",
            passivePerkFr = "Boussole Marine · Navigation",
            lore = "Connaît chaque courant reliant les îles des 15 cités."
        ),
        NpcCard(
            id = "npc_umbrahal",
            cityId = CityId.UMBRAHAL,
            name = "Oracle Nyx",
            roleFr = "Voyante d'Obsidienne",
            tier = RpgCardTier.RARE,
            element = ElementType.OMBRE,
            avatarId = "shadow",
            passivePerkFr = "Visions d'Éther · Détection Sauvage",
            lore = "Lit le destin des cartes rares dans les étoiles nocturnes."
        ),
        NpcCard(
            id = "npc_apexia",
            cityId = CityId.APEXIA,
            name = "Héraut Orion",
            roleFr = "Gardien du Sanctuaire",
            tier = RpgCardTier.RARE,
            element = ElementType.OMBRE,
            avatarId = "cursed",
            passivePerkFr = "Sceau des 7 Couronnes",
            lore = "Ouvre la route vers les 8 cités célestes supérieures."
        ),
        NpcCard(
            id = "npc_zephyria",
            cityId = CityId.ZEPHYRIA,
            name = "Aéronaute Caelum",
            roleFr = "Maître des Ponts Aériens",
            tier = RpgCardTier.RARE,
            element = ElementType.GLACE,
            avatarId = "valkyrie",
            passivePerkFr = "Souffle Ascendant · Montures",
            lore = "Dresse les griffons et pégases dans les nuages de Zéphyria."
        ),
        NpcCard(
            id = "npc_foudremont",
            cityId = CityId.FOUDREMONT,
            name = "Ingénieur Volta",
            roleFr = "Maître des Paratonnerres",
            tier = RpgCardTier.RARE,
            element = ElementType.FEU,
            avatarId = "pyro",
            passivePerkFr = "Charge Éclair · Éclats",
            lore = "Capte la foudre des sommets pour recharger les talismans."
        ),
        NpcCard(
            id = "npc_verdancia",
            cityId = CityId.VERDANCIA,
            name = "Herboriste Sylva",
            roleFr = "Druide des Lierres",
            tier = RpgCardTier.RARE,
            element = ElementType.TERRE,
            avatarId = "terra",
            passivePerkFr = "Sève Millénaire · Élixirs",
            lore = "Cultive les plantes médicinales des Élixirs Légende."
        ),
        NpcCard(
            id = "npc_obsidiana",
            cityId = CityId.OBSIDIANA,
            name = "Sentinelle Kaelen",
            roleFr = "Veilleur du Cratère",
            tier = RpgCardTier.LEGENDE,
            element = ElementType.OMBRE,
            avatarId = "cursed",
            passivePerkFr = "Écaille de Basalte",
            lore = "Surveille les failles volcaniques où rôdent les monstres d'élite."
        ),
        NpcCard(
            id = "npc_corallia",
            cityId = CityId.CORALLIA,
            name = "Prêtresse Ondine",
            roleFr = "Gardienne des Récifs",
            tier = RpgCardTier.LEGENDE,
            element = ElementType.GLACE,
            avatarId = "cryo",
            passivePerkFr = "Perle des Lagons · Soins Purs",
            lore = "Les eaux bioluminescentes de son temple régénèrent chaque deck."
        ),
        NpcCard(
            id = "npc_aurelia",
            cityId = CityId.AURELIA,
            name = "Scribe Méphrés",
            roleFr = "Gardien des Pyramides",
            tier = RpgCardTier.LEGENDE,
            element = ElementType.FEU,
            avatarId = "valkyrie",
            passivePerkFr = "Savoir Solaire · Trésors",
            lore = "Déchiffre les tablettes anciennes enfouies sous les dunes."
        ),
        NpcCard(
            id = "npc_chronopolis",
            cityId = CityId.CHRONOPOLIS,
            name = "Horloger Temporel",
            roleFr = "Maître des Rouages",
            tier = RpgCardTier.LEGENDE,
            element = ElementType.OMBRE,
            avatarId = "shadow",
            passivePerkFr = "Cadran d'Éther · Quêtes",
            lore = "Synchronise le passage du temps entre les 15 métropoles."
        ),
        NpcCard(
            id = "npc_elysia",
            cityId = CityId.ELYSIA,
            name = "Grand Archiviste Élysion",
            roleFr = "Doyen des 15 Villes",
            tier = RpgCardTier.LEGENDE,
            element = ElementType.FEU,
            avatarId = "valkyrie",
            passivePerkFr = "Couronne Ultime des Chimères",
            lore = "Remet le sceau suprême aux dresseurs ayant exploré tout le royaume."
        )
    )

    val quests: List<AdventureQuest> = listOf(
        AdventureQuest(
            id = "q_first_heal",
            titleFr = "Premier Passage au Centre",
            descriptionFr = "Soignez vos cartes dans un Centre de Soins.",
            category = QuestCategory.HEAL,
            targetCount = 1,
            rewardShards = 60,
            rewardPotionTier = PotionTier.NORMAL,
            rewardPotionCount = 1
        ),
        AdventureQuest(
            id = "q_mount_rider",
            titleFr = "Cavalier d'Apex",
            descriptionFr = "Achetez et équipez une Carte Monture pour accélérer vos déplacements 3D.",
            category = QuestCategory.MOUNT,
            targetCount = 1,
            rewardShards = 90,
            rewardPotionTier = PotionTier.RARE,
            rewardPotionCount = 1
        ),
        AdventureQuest(
            id = "q_shop_regular",
            titleFr = "Client du Magasin",
            descriptionFr = "Effectuez 3 achats dans les Magasins des villes (Potions ou Montures).",
            category = QuestCategory.SHOP,
            targetCount = 3,
            rewardShards = 100,
            rewardPotionTier = PotionTier.RARE,
            rewardPotionCount = 1
        ),
        AdventureQuest(
            id = "q_wild_hunter",
            titleFr = "Chasseur de Chimères",
            descriptionFr = "Remportez 3 combats contre des monstres sauvages en Aventure.",
            category = QuestCategory.COMBAT,
            targetCount = 3,
            rewardShards = 120,
            rewardMountId = "mount_braise"
        ),
        AdventureQuest(
            id = "q_npc_collector",
            titleFr = "Chroniqueur des PNJ",
            descriptionFr = "Rencontrez 5 PNJ différents dans les villes pour obtenir leurs Cartes PNJ.",
            category = QuestCategory.NPC,
            targetCount = 5,
            rewardShards = 160,
            rewardPotionTier = PotionTier.LEGEND,
            rewardPotionCount = 1
        ),
        AdventureQuest(
            id = "q_cities_5",
            titleFr = "Conquérant des 5 Cités",
            descriptionFr = "Vainquez les Champions de 5 villes différentes.",
            category = QuestCategory.CITIES,
            targetCount = 5,
            rewardShards = 240,
            rewardPotionTier = PotionTier.LEGEND,
            rewardPotionCount = 1
        ),
        AdventureQuest(
            id = "q_cities_10",
            titleFr = "Maître des 10 Cités",
            descriptionFr = "Vainquez les Champions de 10 villes différentes.",
            category = QuestCategory.CITIES,
            targetCount = 10,
            rewardShards = 400,
            rewardPotionTier = PotionTier.LEGEND,
            rewardPotionCount = 2
        ),
        AdventureQuest(
            id = "q_cities_15",
            titleFr = "Légende des 15 Villes",
            descriptionFr = "Triomphez des 15 Champions pour régner sur tout le monde 3D.",
            category = QuestCategory.CITIES,
            targetCount = 15,
            rewardShards = 700,
            rewardXp = 350,
            rewardPotionTier = PotionTier.LEGEND,
            rewardPotionCount = 3
        ),
        AdventureQuest(
            id = "q_house_grass_hunt",
            titleFr = "Pisteur des Hautes Herbes",
            descriptionFr = "Affrontez 2 cartes sauvages en combat 1v1 dans les herbes ou forêts.",
            category = QuestCategory.HOUSE,
            targetCount = 2,
            rewardShards = 85,
            rewardXp = 90,
            rewardPotionTier = PotionTier.NORMAL,
            rewardPotionCount = 2,
            isHouseQuest = true
        ),
        AdventureQuest(
            id = "q_house_explorer",
            titleFr = "Hôte des Maisons",
            descriptionFr = "Entrez dans 3 maisons différentes pour parler aux habitants et aider les cités.",
            category = QuestCategory.HOUSE,
            targetCount = 3,
            rewardShards = 110,
            rewardXp = 120,
            rewardPotionTier = PotionTier.RARE,
            rewardPotionCount = 1,
            isHouseQuest = true
        ),
        AdventureQuest(
            id = "q_house_elixir",
            titleFr = "Provision d'Apothicaire",
            descriptionFr = "Achetez 2 articles au Magasin d'une ville pour soutenir les voyageurs.",
            category = QuestCategory.HOUSE,
            targetCount = 2,
            rewardShards = 95,
            rewardXp = 85,
            rewardPotionTier = PotionTier.RARE,
            rewardPotionCount = 1,
            isHouseQuest = true
        ),
        AdventureQuest(
            id = "q_house_care",
            titleFr = "Veilleur du Sanctuaire",
            descriptionFr = "Soignez votre équipe 2 fois au Centre de Soins.",
            category = QuestCategory.HOUSE,
            targetCount = 2,
            rewardShards = 90,
            rewardXp = 95,
            rewardPotionTier = PotionTier.NORMAL,
            rewardPotionCount = 2,
            isHouseQuest = true
        ),
        AdventureQuest(
            id = "q_house_mounts",
            titleFr = "Écurie des Dompteurs",
            descriptionFr = "Possédez 2 Cartes Montures différentes dans votre sac.",
            category = QuestCategory.HOUSE,
            targetCount = 2,
            rewardShards = 180,
            rewardXp = 150,
            rewardPotionTier = PotionTier.LEGEND,
            rewardPotionCount = 1,
            isHouseQuest = true
        ),
        AdventureQuest(
            id = "q_house_grand_hunt",
            titleFr = "Maître des Forêts Sauvages",
            descriptionFr = "Remportez 6 combats 1v1 contre les créatures des forêts.",
            category = QuestCategory.HOUSE,
            targetCount = 6,
            rewardShards = 220,
            rewardXp = 210,
            rewardPotionTier = PotionTier.LEGEND,
            rewardPotionCount = 1,
            isHouseQuest = true
        )
    )

    private val houseResidentSpecs: List<Triple<String, String, String>> = listOf(
        Triple("Tante Mélodie", "Herboriste de la Maison", "valkyrie"),
        Triple("Vieux Balthazar", "Garde-Forêt à la retraite", "terra"),
        Triple("Sœur Cendrine", "Alchimiste du Foyer", "pyro"),
        Triple("Milo l'Éclaireur", "Chasseur des Herbes", "cryo"),
        Triple("Grand-Père Orlov", "Tisseur de Montures", "shadow"),
        Triple("Dame Éléonore", "Protectrice des Chimères", "valkyrie")
    )

    private val houseQuestCycle: List<String> = listOf(
        "q_house_grass_hunt",
        "q_house_explorer",
        "q_house_elixir",
        "q_house_care",
        "q_house_mounts",
        "q_house_grand_hunt"
    )

    fun housesForCity(cityId: CityId): List<CityHouseSpec> {
        val idx = (cityId.orderIndex - 1).coerceAtLeast(0)
        val resA = houseResidentSpecs[(idx * 2) % houseResidentSpecs.size]
        val resB = houseResidentSpecs[(idx * 2 + 1) % houseResidentSpecs.size]
        val qA = houseQuestCycle[(idx * 2) % houseQuestCycle.size]
        val qB = houseQuestCycle[(idx * 2 + 1) % houseQuestCycle.size]
        val cityName = AdventureWorldCatalog.cityById(cityId.id).name
        return listOf(
            CityHouseSpec(
                id = "house_${cityId.id}_north",
                cityId = cityId,
                houseTitleFr = "Maison Nord · $cityName",
                doorNormX = 0.33f,
                doorNormY = 0.17f,
                buildingWorldX = -3.4f,
                buildingWorldZ = 7.8f,
                npcName = resA.first,
                npcRoleFr = resA.second,
                npcAvatarId = resA.third,
                greetingFr = "Bienvenue sous mon toit à $cityName ! Les monstres sauvages se cachent dans les herbes et forêts alentour. Peux-tu remplir cette mission pour moi ?",
                questId = qA
            ),
            CityHouseSpec(
                id = "house_${cityId.id}_south",
                cityId = cityId,
                houseTitleFr = "Atelier Sud · $cityName",
                doorNormX = 0.68f,
                doorNormY = 0.83f,
                buildingWorldX = 3.6f,
                buildingWorldZ = -7.8f,
                npcName = resB.first,
                npcRoleFr = resB.second,
                npcAvatarId = resB.third,
                greetingFr = "Entre te réchauffer, jeune dompteur ! Si tu m'aides avec cette quête de $cityName, je te couvrirai d'XP et d'Éclats.",
                questId = qB
            )
        )
    }

    fun questById(id: String?): AdventureQuest? = quests.firstOrNull { it.id == id }
    fun mountById(id: String?): MountCard? = mountCards.firstOrNull { it.id == id }
    fun npcForCity(cityId: CityId): NpcCard = npcCards.firstOrNull { it.cityId == cityId } ?: npcCards.first()
}
