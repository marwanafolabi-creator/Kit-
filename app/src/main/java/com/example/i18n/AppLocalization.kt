package com.example.i18n

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.model.ArenaTheme
import com.example.model.AvatarFrameStyle
import com.example.model.AvatarPreset
import com.example.model.CardRarity
import com.example.model.ElementType
import com.example.model.MonsterAbility
import com.example.model.PassTier

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val shortCode: String
) {
    FR("fr", "Français", "FR"),
    EN("en", "English", "EN"),
    ES("es", "Español", "ES"),
    DE("de", "Deutsch", "DE"),
    PT("pt", "Português", "PT");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: FR
    }
}

object LanguagePrefs {
    private const val PREFS_NAME = "apex_monstres_prefs"
    private const val KEY_LANG = "app_language"

    fun load(context: Context): AppLanguage {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AppLanguage.fromCode(prefs.getString(KEY_LANG, AppLanguage.FR.code))
    }

    fun save(context: Context, language: AppLanguage) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANG, language.code)
            .apply()
    }
}

data class AppStrings(
    val language: AppLanguage,
    // Auth & Offline
    val appTitle: String,
    val authSubtitle: String,
    val authFeatureMultiTitle: String,
    val authFeatureMultiSub: String,
    val authFeaturePassTitle: String,
    val authFeaturePassSub: String,
    val authFeatureCardsTitle: String,
    val authFeatureCardsSub: String,
    val authSignInGoogle: String,
    val authSigningIn: String,
    val authPlayOffline: String,
    val offlineBadge: String,
    val connectGoogleBtn: String,
    val offlineMultiNotice: String,
    // Navigation
    val navArena: String,
    val navMultiplayer: String,
    val navCommunity: String,
    val navGrimoire: String,
    val navPass: String,
    // Home / Arena
    val arenaColiseumTitle: String,
    val arenaColiseumSub: String,
    val arenaDuelAi: String,
    val arenaMultiplayer: String,
    val arenaPassLevel: (Int) -> String,
    val arenaActiveDeck: (Int) -> String,
    val arenaTapInspect: String,
    val arenaRecentDuels: String,
    val arenaNoDuels: String,
    val arenaVictoryVs: (String) -> String,
    val arenaDefeatVs: (String) -> String,
    val arenaTurns: (Int) -> String,
    val arenaWinsSummary: (Int, Int) -> String,
    val shardsLabel: String,
    val languageLabel: String,
    val arenaSelectLabel: String,
    val customizeAvatarBtn: String,
    // History
    val historyButton: String,
    val historyTitle: String,
    val historyFilterAll: String,
    val historyFilterWins: String,
    val historyFilterLosses: String,
    val historyStreakLabel: (Int) -> String,
    val historyTotalLabel: (Int) -> String,
    // Avatar Studio
    val avatarStudioTitle: String,
    val avatarPortraitLabel: String,
    val avatarFrameLabel: String,
    val avatarTitleLabel: String,
    // Multiplayer
    val multiTitle: String,
    val multiSubtitle: String,
    val multiWaitingTitle: String,
    val multiShareCodeHint: String,
    val multiCloseRoom: String,
    val multiCreateTitle: String,
    val multiCreateSub: String,
    val multiHostButton: String,
    val multiJoinCodeTitle: String,
    val multiJoinCodeHint: String,
    val multiOpenRoomsTitle: String,
    val multiNoRooms: String,
    val multiPlayersCount: (String) -> String,
    val multiChallengeBtn: String,
    // Grimoire & Paid Collections & Dialogs
    val grimoireTitle: String,
    val grimoireSubtitle: (Int, Int) -> String,
    val grimoireFilterAll: String,
    val grimoireFilterDeck: String,
    val deckLabel: String,
    val lockedLabel: String,
    val paidBadge: String,
    val paidCollectionNotice: String,
    val shopButton: String,
    val shopTitle: String,
    val shopSubtitle: String,
    val shopGetPack: (Int, String) -> String,
    val levelShort: (Int) -> String,
    val cardLevelOf5: (Int) -> String,
    val abilityPrefix: String,
    val removeFromDeck: String,
    val addToDeck: String,
    val unlockCardCost: (Int) -> String,
    val unlockPaidCardCost: (Int, String) -> String,
    val upgradeCardCost: (Int, Int) -> String,
    val close: String,
    val profileTitle: String,
    val profileNameLabel: String,
    val profileSignatureElement: String,
    val cancel: String,
    val save: String,
    // Game Pass
    val passTitle: String,
    val passSubtitle: String,
    val passTierOf12: (Int) -> String,
    val passStatusLabel: (String) -> String,
    val passActiveBadge: String,
    val passRewardsHeading: String,
    val passTierLabel: (Int) -> String,
    val passXpRequired: (Int) -> String,
    val passTrackFree: String,
    val passTrackPremium: String,
    val passClaimed: String,
    val passClaimBtn: String,
    val passLocked: String,
    // Battle Arena
    val battleTurn: (Int) -> String,
    val battleLiveRoom: (String) -> String,
    val battleAiChampion: String,
    val battleTapHeroDirect: String,
    val battleEndTurn: (Int) -> String,
    val battleOpponentTurn: String,
    val battlePrepareSummon: String,
    val battleSummonHere: String,
    val battleEmptySlot: String,
    val battleFrozen: String,
    val battleDeckLeft: (Int) -> String,
    val battleGraveyardCount: (Int) -> String,
    val battleHeroPowerTitle: String,
    val battleHeroPowerUsed: String,
    val battleSurrenderTitle: String,
    val battleSurrenderDesc: String,
    val battleSurrenderConfirm: String,
    val battleContinue: String,
    val battleVictoryTitle: String,
    val battleDefeatTitle: String,
    val battleVictoryDesc: (String) -> String,
    val battleDefeatDesc: (String) -> String,
    val battleRewardsTitle: String,
    val battleNewPassLevel: (Int) -> String,
    val battleBackToArena: String,
    val battleEmotes: List<String>,
    val battleLogReady: String,
    val battleGuardWarning: String,
    val battleGuardSlotWarning: String,
    val battleInsufficientMana: (Int) -> String,
    val battleExhaustedWarning: (String) -> String,
    val battleHeroPowerCostWarning: String,
    // Helpers
    val elementName: (ElementType) -> String,
    val rarityName: (CardRarity) -> String,
    val abilityName: (MonsterAbility) -> String,
    val abilityDesc: (MonsterAbility) -> String,
    val passTierName: (PassTier) -> String,
    val passTierDesc: (PassTier) -> String,
    val heroPowerName: (ElementType) -> String,
    val heroPowerDesc: (ElementType) -> String,
    val arenaName: (ArenaTheme) -> String,
    val frameName: (AvatarFrameStyle) -> String,
    val avatarPresetName: (AvatarPreset) -> String,
    // Sound, Intro & Notifications
    val soundOnLabel: String,
    val soundOffLabel: String,
    val replayIntroLabel: String,
    val notifPassTitle: String,
    val notifPassBody: (Int) -> String,
    val notifDuelTitle: String,
    val notifDuelBody: (String, String) -> String,
    // Evolutions & Level 50
    val cardLevelOf50: (Int) -> String,
    val evolutionStageLabel: (Int) -> String,
    val modiNoEvolutionLabel: String,
    val evolutionRoadmapTitle: String,
    val upgradeFiveLevelsCost: (Int, Int) -> String,
    // Player Level & Card Gate
    val playerLevelLabel: (Int) -> String,
    val playerGateBlocked: (Int, Int, Int, Int) -> String,
    val playerGateReady: (Int, Int, Int, Int) -> String,
    val playerGuildUnlocked: String,
    val playerGuildLockedHint: String,
    // Community: Search & Level-20 Guilds/Guides
    val communityTitle: String,
    val communitySubtitle: String,
    val communitySearchTab: String,
    val communityGuidesTab: String,
    val searchPlayerHint: String,
    val searchNoPlayers: String,
    val searchAllFilter: String,
    val searchLv20Filter: String,
    val playerWinsLabel: (Int) -> String,
    val createGuideTitle: String,
    val createGuildOption: String,
    val createGuideOption: String,
    val guideTitleLabel: String,
    val guideContentLabel: String,
    val guidePublishBtn: String,
    val guildMembersCount: (Int) -> String,
    val joinBtn: String,
    val leaveBtn: String,
    val lv20GateTitle: String,
    val lv20GateBody: (Int) -> String,
    // Intro Slides
    val introSkip: String,
    val introNext: String,
    val introStart: String,
    val introSlide1Title: String,
    val introSlide1Body: String,
    val introSlide2Title: String,
    val introSlide2Body: String,
    val introSlide3Title: String,
    val introSlide3Body: String,
    val introSlide4Title: String,
    val introSlide4Body: String,
    // Wave Mobile Money (0150604314)
    val wavePayTitle: String,
    val waveMerchantLabel: String,
    val waveCopyNumberBtn: String,
    val waveCopiedMsg: String,
    val waveOpenAppBtn: String,
    val waveProtectedBadge: String,
    val waveSenderLabel: String,
    val waveTxRefLabel: String,
    val waveSubmitConfirmBtn: String,
    val waveVerifyNowBtn: String,
    val waveOrdersTitle: String,
    val wavePendingBadge: String,
    val waveVerifiedBadge: String,
    val waveRejectedBadge: String,
    val waveMerchantConsoleTitle: String,
    val waveApproveBtn: String,
    val waveRejectBtn: String,
    val waveNoPendingOrders: String,
    val waveOfflineNotice: String,
    val waveInstructions: (String, String) -> String,
    // Online Player Search & Grimoire Search
    val multiTabSearch: String,
    val multiTabRooms: String,
    val multiQuickMatchBtn: String,
    val multiPlayerOnlineRoomTag: String,
    val grimoireSearchHint: String,
    // 7-City Online Adventure & Wild Cards
    val navAdventure: String,
    val adventureTitle: String,
    val adventureWalkHint: String,
    val adventureWorldMapBtn: String,
    val adventureOnlineHere: (Int) -> String,
    val adventureWildTag: String,
    val adventureWildEncounterTitle: String,
    val adventureWildFightCapture: String,
    val adventureBossLabel: String,
    val adventureBossChallengeBtn: String,
    val adventureChestLabel: String,
    val adventureChestOpenBtn: String,
    val adventureChestOpened: String,
    val adventureGuideLabel: String,
    val adventureCityClearedBadge: String,
    val adventureCityLockedHint: (String) -> String,
    val adventureTravelBtn: String,
    val adventureChallengePlayerBtn: String,
    // 2D Duel & 3 Attacks & Card Details
    val battleAttacksHeader: String,
    val battleAttackManaCost: (Int) -> String,
    val battleInspectCard: String,
    val battleAttackInsufficientMana: (Int) -> String,
    val cardThreeAttacksTitle: String,
    // 2D Character Creation
    val characterCreatorTitle: String,
    val characterBtnLabel: String,
    val characterRandomizeBtn: String,
    val characterSkinLabel: String,
    val characterHairLabel: String,
    val characterOutfitLabel: String,
    val characterWeaponLabel: String,
    val characterCapeLabel: String,
    val characterClassLabel: String
)

private val frenchStrings = AppStrings(
    language = AppLanguage.FR,
    appTitle = "APEX MONSTRES",
    authSubtitle = "Invoquez vos chimères, personnalisez votre avatar et combattez en ligne ou hors ligne.",
    authFeatureMultiTitle = "Duels Multijoueurs & Mode Hors Ligne",
    authFeatureMultiSub = "Affrontez des joueurs en direct ou jouez en solo sans connexion.",
    authFeaturePassTitle = "Game Pass & 5 Collections",
    authFeaturePassSub = "Cartes Normales, Rares, Épiques, Légendes et Modi.",
    authFeatureCardsTitle = "Avatars Physiques & 5 Arènes Réalistes",
    authFeatureCardsSub = "36 monstres distincts, créateur d'avatar, historique de bataille.",
    authSignInGoogle = "Se connecter avec Google",
    authSigningIn = "Connexion en cours...",
    authPlayOffline = "Jouer Hors Ligne (Mode Solo)",
    offlineBadge = "HORS LIGNE",
    connectGoogleBtn = "Connecter Google",
    offlineMultiNotice = "Vous jouez actuellement en Mode Hors Ligne. Connectez votre compte Google pour héberger ou rejoindre des duels multijoueurs en ligne.",
    navArena = "Arène",
    navMultiplayer = "Multijoueur",
    navCommunity = "Communauté",
    navGrimoire = "Grimoire",
    navPass = "Game Pass",
    arenaColiseumTitle = "COLISÉE DES CHIMÈRES",
    arenaColiseumSub = "Choisissez votre arène réaliste et testez vos decks contre l'IA ou en ligne.",
    arenaDuelAi = "Duel IA",
    arenaMultiplayer = "Multijoueur",
    arenaPassLevel = { "Game Pass · Niveau $it/12" },
    arenaActiveDeck = { "Deck de Combat ($it/6)" },
    arenaTapInspect = "Touchez une carte",
    arenaRecentDuels = "Historique des Batailles",
    arenaNoDuels = "Aucun duel disputé pour le moment. Lancez un Duel IA ou rejoignez un salon !",
    arenaVictoryVs = { "Victoire vs $it" },
    arenaDefeatVs = { "Défaite vs $it" },
    arenaTurns = { "$it tours" },
    arenaWinsSummary = { w, r -> "$w Victoires · $r% Taux" },
    shardsLabel = "Éclats",
    languageLabel = "Langue",
    arenaSelectLabel = "Arène de Combat",
    customizeAvatarBtn = "Avatar & Arène",
    historyButton = "Tout voir",
    historyTitle = "HISTORIQUE DES BATAILLES",
    historyFilterAll = "Tous",
    historyFilterWins = "Victoires",
    historyFilterLosses = "Défaites",
    historyStreakLabel = { "Série : $it" },
    historyTotalLabel = { "$it Duels" },
    avatarStudioTitle = "Créateur d'Avatar & Arène",
    avatarPortraitLabel = "Portrait du Dompteur",
    avatarFrameLabel = "Design d'Aura & Cadre",
    avatarTitleLabel = "Titre de Combattant",
    multiTitle = "ARÈNE MULTIJOUEUR",
    multiSubtitle = "Duels synchronisés en temps réel via Cloud Firestore (+45% XP & +35 Éclats bonus).",
    multiWaitingTitle = "En attente d'un adversaire...",
    multiShareCodeHint = "Partagez ce code à un autre joueur. Le duel démarrera instantanément dès son arrivée.",
    multiCloseRoom = "Fermer le Salon",
    multiCreateTitle = "Créer un Salon Temps Réel",
    multiCreateSub = "Ouvrez une salle publique visible instantanément et recevez un code d'invitation.",
    multiHostButton = "Héberger un Duel",
    multiJoinCodeTitle = "Rejoindre par Code",
    multiJoinCodeHint = "Ex : AM-4829",
    multiOpenRoomsTitle = "Salons Ouverts en Ligne",
    multiNoRooms = "Aucun autre dompteur en attente pour l'instant. Créez un salon ou invitez un ami !",
    multiPlayersCount = { "Code : $it · 1/2 Joueurs" },
    multiChallengeBtn = "Défier",
    grimoireTitle = "GRIMOIRE & COLLECTIONS",
    grimoireSubtitle = { u, t -> "$u/$t Monstres · Normale, Rare, Épique, Légende, Modi" },
    grimoireFilterAll = "Toutes",
    grimoireFilterDeck = "Mon Deck",
    deckLabel = "DECK",
    lockedLabel = "Verrouillé",
    paidBadge = "PAYANT",
    paidCollectionNotice = "Collection Payante : paiement réel par Wave Mobile Money au 0150604314.",
    shopButton = "Boutique Wave",
    shopTitle = "BOUTIQUE WAVE MOBILE MONEY",
    shopSubtitle = "Achetez des Éclats ou cartes premium en argent réel via Wave vers le 0150604314.",
    shopGetPack = { shards, price -> "+$shards ✦ · $price" },
    levelShort = { "NV.$it" },
    cardLevelOf5 = { "Niveau $it/5" },
    abilityPrefix = "Capacité",
    removeFromDeck = "Retirer du Deck Actif",
    addToDeck = "Ajouter au Deck Actif",
    unlockCardCost = { "Débloquer ($it Éclats)" },
    unlockPaidCardCost = { _, price -> "Payer par Wave · $price" },
    upgradeCardCost = { lvl, cost -> "Améliorer Nv.$lvl ($cost Éclats)" },
    close = "Fermer",
    profileTitle = "Profil & Avatar",
    profileNameLabel = "Nom en arène",
    profileSignatureElement = "Élément Signature",
    cancel = "Annuler",
    save = "Enregistrer",
    passTitle = "GAME PASS · SAISON 1",
    passSubtitle = "L'Éveil des Chimères · Gagnez de l'XP en duel pour accumuler des Éclats.",
    passTierOf12 = { "Palier $it / 12" },
    passStatusLabel = { "Statut : $it" },
    passActiveBadge = "ACTIF",
    passRewardsHeading = "Paliers de Récompenses",
    passTierLabel = { "Palier $it" },
    passXpRequired = { "$it XP requis" },
    passTrackFree = "GRATUIT",
    passTrackPremium = "ÉLITE / LÉGENDE",
    passClaimed = "Réclamé",
    passClaimBtn = "Réclamer",
    passLocked = "Verrouillé",
    battleTurn = { "Tour $it" },
    battleLiveRoom = { "Salon $it · En direct" },
    battleAiChampion = "Champion IA",
    battleTapHeroDirect = "Touchez pour attaquer directement !",
    battleEndTurn = { "Fin Tour (${it}s)" },
    battleOpponentTurn = "Tour Adverse",
    battlePrepareSummon = "Préparez votre invocation !",
    battleSummonHere = "INVOQUER",
    battleEmptySlot = "VIDE",
    battleFrozen = "GELÉ",
    battleDeckLeft = { "Pioche : $it" },
    battleGraveyardCount = { "Cimetière : $it" },
    battleHeroPowerTitle = "Pouvoir (2 Mana)",
    battleHeroPowerUsed = "Utilisé",
    battleSurrenderTitle = "Abandonner le duel ?",
    battleSurrenderDesc = "L'adversaire remportera la victoire immédiatement.",
    battleSurrenderConfirm = "Abandonner",
    battleContinue = "Continuer",
    battleVictoryTitle = "VICTOIRE !",
    battleDefeatTitle = "DÉFAITE",
    battleVictoryDesc = { "Vous avez vaincu $it !" },
    battleDefeatDesc = { "$it remporte cette manche." },
    battleRewardsTitle = "Récompenses du Duel",
    battleNewPassLevel = { "Nouveau palier Game Pass : Niveau $it !" },
    battleBackToArena = "Retour à l'Arène",
    battleEmotes = listOf("Bien joué !", "Attention !", "Impressionnant", "Bonne chance"),
    battleLogReady = "Combat engagé !",
    battleGuardWarning = "Un monstre avec Bouclier protège le Héros adverse !",
    battleGuardSlotWarning = "Vous devez d'abord attaquer le monstre avec Bouclier !",
    battleInsufficientMana = { "Mana insuffisant ($it requis)" },
    battleExhaustedWarning = { "$it est gelé ou vient d'être invoqué." },
    battleHeroPowerCostWarning = "2 Mana requis pour votre Pouvoir de Héros.",
    elementName = {
        when (it) {
            ElementType.FEU -> "Feu"
            ElementType.GLACE -> "Glace"
            ElementType.TERRE -> "Terre"
            ElementType.OMBRE -> "Ombre"
        }
    },
    rarityName = {
        when (it) {
            CardRarity.COMMUNE -> "Normale"
            CardRarity.RARE -> "Rare"
            CardRarity.EPIQUE -> "Épique"
            CardRarity.LEGENDAIRE -> "Légende"
            CardRarity.MAUDITE -> "Modi"
        }
    },
    abilityName = {
        when (it) {
            MonsterAbility.AUCUNE -> "Frappe Pure"
            MonsterAbility.BOUCLIER -> "Bouclier"
            MonsterAbility.BRULURE -> "Brûlure"
            MonsterAbility.GEL -> "Gel"
            MonsterAbility.FURIE -> "Furie"
            MonsterAbility.VOL_DE_VIE -> "Vol de Vie"
            MonsterAbility.PERCEE -> "Percée"
            MonsterAbility.MALEDICTION -> "Malédiction"
        }
    },
    abilityDesc = {
        when (it) {
            MonsterAbility.AUCUNE -> "Attaque directe sans effet spécial."
            MonsterAbility.BOUCLIER -> "Protège votre Héros tant que ce monstre est en jeu."
            MonsterAbility.BRULURE -> "Inflige 2 dégâts directs au Héros adverse à l'invocation."
            MonsterAbility.GEL -> "Gèle la cible pour 1 tour et réduit son ATQ de 1."
            MonsterAbility.FURIE -> "Peut attaquer immédiatement dès le tour où il est invoqué."
            MonsterAbility.VOL_DE_VIE -> "Soigne votre Héros jusqu'à 3 PV à chaque attaque."
            MonsterAbility.PERCEE -> "Les dégâts excédentaires traversent vers le Héros adverse."
            MonsterAbility.MALEDICTION -> "Réduit l'ATQ de tous les ennemis (-1) et inflige 2 dégâts au Héros."
        }
    },
    passTierName = {
        when (it) {
            PassTier.GRATUIT -> "Voie Gratuite"
            PassTier.ELITE -> "Pass Élite"
            PassTier.LEGENDE -> "Pass Légende"
        }
    },
    passTierDesc = {
        when (it) {
            PassTier.GRATUIT -> "Accès aux récompenses de base de la Saison 1."
            PassTier.ELITE -> "Débloque les 12 récompenses Premium +15% XP de duel."
            PassTier.LEGENDE -> "Tout Élite +420 XP +800 Éclats & +35% XP de duel."
        }
    },
    heroPowerName = {
        when (it) {
            ElementType.FEU -> "Salve Pyro"
            ElementType.GLACE -> "Armure Cryo"
            ElementType.TERRE -> "Sève Vitale"
            ElementType.OMBRE -> "Pacte d'Ombre"
        }
    },
    heroPowerDesc = {
        when (it) {
            ElementType.FEU -> "Inflige 2 dégâts au Héros adverse."
            ElementType.GLACE -> "Donne +2 DEF à un allié (ou +2 PV)."
            ElementType.TERRE -> "Soigne votre Héros de +3 PV."
            ElementType.OMBRE -> "Pioche 1 carte et inflige 1 dégât."
        }
    },
    arenaName = {
        when (it) {
            ArenaTheme.COLISEUM -> "Colisée Antique"
            ArenaTheme.VOLCANO -> "Caldeira Volcanique"
            ArenaTheme.GLACIER -> "Citadelle de Glace"
            ArenaTheme.FOREST -> "Sanctuaire d'Émeraude"
            ArenaTheme.ABYSS -> "Abîme Maudit"
        }
    },
    frameName = {
        when (it) {
            AvatarFrameStyle.SOLAR_CROWN -> "Couronne Solaire"
            AvatarFrameStyle.FROST_HALO -> "Halo de Givre"
            AvatarFrameStyle.INFERNO_RING -> "Anneau Infernal"
            AvatarFrameStyle.VOID_SIGIL -> "Sceau du Néant"
            AvatarFrameStyle.CURSED_THORN -> "Épines Modi"
        }
    },
    avatarPresetName = {
        when (it) {
            AvatarPreset.PYRO -> "Pyro-Seigneur"
            AvatarPreset.CRYO -> "Impératrice Cryo"
            AvatarPreset.TERRA -> "Gardien Jade"
            AvatarPreset.SHADOW -> "Assassin Ombre"
            AvatarPreset.VALKYRIE -> "Valkyrie Solaire"
            AvatarPreset.CURSED -> "Roi Modi"
        }
    },
    soundOnLabel = "Son activé",
    soundOffLabel = "Son coupé",
    replayIntroLabel = "Intro",
    notifPassTitle = "Récompense Game Pass prête !",
    notifPassBody = { lvl -> "Palier $lvl débloqué ! Réclamez vos Éclats et cartes dans le Game Pass." },
    notifDuelTitle = "Duel en ligne prêt !",
    notifDuelBody = { opp, code -> "$opp a rejoint votre salon $code. À vous de jouer !" },
    cardLevelOf50 = { "Niveau $it/50" },
    evolutionStageLabel = { st -> "Évolution $st/3" },
    modiNoEvolutionLabel = "Carte Modi · Aucune Évolution",
    evolutionRoadmapTitle = "Voie des 3 Évolutions",
    upgradeFiveLevelsCost = { target, cost -> "+5 Nv (Nv.$target · $cost ✦)" },
    playerLevelLabel = { "Dompteur Nv.$it" },
    playerGateBlocked = { nextGate, cur, reqCards, reqCardLvl -> "Bloqué avant Nv.$nextGate : $cur/$reqCards cartes Nv.$reqCardLvl+" },
    playerGateReady = { nextGate, cur, reqCards, reqCardLvl -> "Palier Nv.$nextGate : $cur/$reqCards cartes Nv.$reqCardLvl+" },
    playerGuildUnlocked = "Guildes & Guides débloqués (Nv.20+)",
    playerGuildLockedHint = "3 cartes Nv.10/20/30/40 requises pour Nv.5/10/15/20",
    communityTitle = "COMMUNAUTÉ & GUILDES",
    communitySubtitle = "Trouvez d'autres dompteurs en ligne et partagez des guides (création au Niveau 20).",
    communitySearchTab = "Joueurs en Ligne",
    communityGuidesTab = "Guildes & Guides (Nv.20)",
    searchPlayerHint = "Rechercher un joueur ou une guilde...",
    searchNoPlayers = "Aucun autre dompteur en ligne trouvé pour cette recherche.",
    searchAllFilter = "Tous",
    searchLv20Filter = "Niveau 20+",
    playerWinsLabel = { "$it V" },
    createGuideTitle = "Créer une Guilde ou un Guide",
    createGuildOption = "Guilde",
    createGuideOption = "Guide Stratégique",
    guideTitleLabel = "Titre de la Guilde ou du Guide",
    guideContentLabel = "Stratégie, deck conseillé ou devise...",
    guidePublishBtn = "Publier",
    guildMembersCount = { "$it membres" },
    joinBtn = "Rejoindre",
    leaveBtn = "Quitter",
    lv20GateTitle = "Création réservée au Niveau 20",
    lv20GateBody = { lvl -> "Vous êtes Niveau $lvl/20. Montez 3 cartes au Nv.10 (→ Nv.5), Nv.20 (→ Nv.10), Nv.30 (→ Nv.15) puis Nv.40 (→ Nv.20)." },
    introSkip = "Passer",
    introNext = "Suivant",
    introStart = "Entrer dans l'Arène",
    introSlide1Title = "BIENVENUE DANS APEX MONSTRES",
    introSlide1Body = "Collectionnez 36 créatures uniques (Normale, Rare, Épique, Légende et Modi) et personnalisez votre avatar physique.",
    introSlide2Title = "3 ÉVOLUTIONS PAR CARTE (SAUF MODI)",
    introSlide2Body = "Faites évoluer vos monstres aux niveaux 10, 20 et 30 pour débloquer de nouveaux noms et des bonus +ATQ/+DEF. Les cartes Modi restent maudites sans évolution.",
    introSlide3Title = "PROGRESSION LIÉE AUX CARTES",
    introSlide3Body = "Pour franchir les paliers Joueur (Nv.5, 10, 15, 20...), il faut au moins 3 cartes de niveau 10, puis 20, puis 30, puis 40 !",
    introSlide4Title = "RECHERCHE EN LIGNE, GUIDES & DUELS",
    introSlide4Body = "Défiez des joueurs en temps réel avec alertes FCM, cherchez d'autres dompteurs et créez des Guildes & Guides dès le Niveau 20.",
    wavePayTitle = "PAIEMENT WAVE MOBILE MONEY",
    waveMerchantLabel = "Numéro Wave Bénéficiaire (Côte d'Ivoire)",
    waveCopyNumberBtn = "Copier 0150604314",
    waveCopiedMsg = "Numéro Wave 0150604314 copié !",
    waveOpenAppBtn = "Ouvrir Wave pour payer",
    waveProtectedBadge = "Compte Wave protégé · Aucune clé secrète stockée dans l'app",
    waveSenderLabel = "Votre numéro Wave (ex: 07...)",
    waveTxRefLabel = "ID / Référence de transaction Wave",
    waveSubmitConfirmBtn = "Envoyer la preuve Wave",
    waveVerifyNowBtn = "Vérifier statut",
    waveOrdersTitle = "Mes paiements Wave (0150604314)",
    wavePendingBadge = "En attente de validation marchande",
    waveVerifiedBadge = "Vérifié & Débloqué",
    waveRejectedBadge = "Refusé · Vérifiez votre référence",
    waveMerchantConsoleTitle = "Console Marchand Wave (0150604314)",
    waveApproveBtn = "Valider",
    waveRejectBtn = "Refuser",
    waveNoPendingOrders = "Aucun paiement Wave en attente.",
    waveOfflineNotice = "Connectez votre compte Google et Internet pour effectuer un paiement réel via Wave vers le 0150604314.",
    waveInstructions = { amount, num -> "1. Envoyez exactement $amount par Wave au $num.\n2. Saisissez votre numéro et l'ID de transaction reçu par SMS/Wave." },
    multiTabSearch = "Recherche Joueurs",
    multiTabRooms = "Salons & Codes",
    multiQuickMatchBtn = "Matchmaking Rapide (En Ligne)",
    multiPlayerOnlineRoomTag = "Salon prêt · Rejoindre",
    grimoireSearchHint = "Rechercher une carte, capacité...",
    navAdventure = "15 Villes",
    adventureTitle = "AVENTURE EN LIGNE · 15 VILLES",
    adventureWalkHint = "Touchez la ville ou utilisez le joystick pour marcher et croiser des cartes sauvages.",
    adventureWorldMapBtn = "15 Villes",
    adventureOnlineHere = { "$it en ligne ici" },
    adventureWildTag = "SAUVAGE",
    adventureWildEncounterTitle = "Carte Sauvage Croisée !",
    adventureWildFightCapture = "Combattre & Capturer",
    adventureBossLabel = "Champion de Ville",
    adventureBossChallengeBtn = "Défier le Champion",
    adventureChestLabel = "Coffre d'Éclats",
    adventureChestOpenBtn = "Ouvrir le Coffre",
    adventureChestOpened = "Coffre récupéré",
    adventureGuideLabel = "Érudit Local",
    adventureCityClearedBadge = "Conquise",
    adventureCityLockedHint = { "Vainquez le Champion de $it" },
    adventureTravelBtn = "Explorer cette ville",
    adventureChallengePlayerBtn = "Défier en Ligne",
    battleAttacksHeader = "3 Attaques",
    battleAttackManaCost = { if (it == 0) "Gratuit" else "$it Mana" },
    battleInspectCard = "Détails de la carte",
    battleAttackInsufficientMana = { "Cette attaque nécessite $it Mana." },
    cardThreeAttacksTitle = "3 Attaques du Monstre",
    characterCreatorTitle = "CRÉATION DE PERSONNAGE 3D",
    characterBtnLabel = "Personnage",
    characterRandomizeBtn = "Aléatoire",
    characterSkinLabel = "Teint",
    characterHairLabel = "Coiffure & Couleur",
    characterOutfitLabel = "Tenue & Armure",
    characterWeaponLabel = "Arme",
    characterCapeLabel = "Cape Héroïque",
    characterClassLabel = "Classe Élémentaire"
)

private val englishStrings = AppStrings(
    language = AppLanguage.EN,
    appTitle = "APEX MONSTERS",
    authSubtitle = "Summon chimeras, customize your physical avatar, and battle online or offline.",
    authFeatureMultiTitle = "Real-Time Multiplayer & Offline Mode",
    authFeatureMultiSub = "Challenge online players live or play solo offline anytime.",
    authFeaturePassTitle = "Game Pass & 5 Collections",
    authFeaturePassSub = "Normal, Rare, Epic, Legend, and Modi cursed collections.",
    authFeatureCardsTitle = "Physical Avatars & 5 Realistic Arenas",
    authFeatureCardsSub = "36 distinct monsters, avatar designer, and full battle history.",
    authSignInGoogle = "Sign in with Google",
    authSigningIn = "Signing in...",
    authPlayOffline = "Play Offline (Solo Mode)",
    offlineBadge = "OFFLINE",
    connectGoogleBtn = "Connect Google",
    offlineMultiNotice = "You are currently in Offline Mode. Connect your Google account to host or join real-time multiplayer duels.",
    navArena = "Arena",
    navMultiplayer = "Multiplayer",
    navCommunity = "Community",
    navGrimoire = "Grimoire",
    navPass = "Game Pass",
    arenaColiseumTitle = "CHIMERA COLISEUM",
    arenaColiseumSub = "Pick your realistic arena and test your deck against AI or live opponents.",
    arenaDuelAi = "AI Duel",
    arenaMultiplayer = "Multiplayer",
    arenaPassLevel = { "Game Pass · Level $it/12" },
    arenaActiveDeck = { "Battle Deck ($it/6)" },
    arenaTapInspect = "Tap a card",
    arenaRecentDuels = "Battle History",
    arenaNoDuels = "No battles yet. Launch an AI Duel or join a Multiplayer room!",
    arenaVictoryVs = { "Victory vs $it" },
    arenaDefeatVs = { "Defeat vs $it" },
    arenaTurns = { "$it turns" },
    arenaWinsSummary = { w, r -> "$w Wins · $r% Rate" },
    shardsLabel = "Shards",
    languageLabel = "Language",
    arenaSelectLabel = "Battle Arena",
    customizeAvatarBtn = "Avatar & Arena",
    historyButton = "View all",
    historyTitle = "BATTLE HISTORY",
    historyFilterAll = "All",
    historyFilterWins = "Wins",
    historyFilterLosses = "Losses",
    historyStreakLabel = { "Streak: $it" },
    historyTotalLabel = { "$it Duels" },
    avatarStudioTitle = "Avatar & Arena Creator",
    avatarPortraitLabel = "Tamer Portrait",
    avatarFrameLabel = "Aura & Frame Design",
    avatarTitleLabel = "Fighter Title",
    multiTitle = "MULTIPLAYER ARENA",
    multiSubtitle = "Real-time duels synced via Cloud Firestore (+45% XP & +35 Shards bonus).",
    multiWaitingTitle = "Waiting for an opponent...",
    multiShareCodeHint = "Share this code with another player. The duel starts immediately when they join.",
    multiCloseRoom = "Close Room",
    multiCreateTitle = "Create Real-Time Room",
    multiCreateSub = "Open a public room visible immediately and get an invite code.",
    multiHostButton = "Host a Duel",
    multiJoinCodeTitle = "Join by Code",
    multiJoinCodeHint = "e.g. AM-4829",
    multiOpenRoomsTitle = "Open Online Rooms",
    multiNoRooms = "No tamers waiting right now. Create a room or invite a friend!",
    multiPlayersCount = { "Code: $it · 1/2 Players" },
    multiChallengeBtn = "Challenge",
    grimoireTitle = "GRIMOIRE & COLLECTIONS",
    grimoireSubtitle = { u, t -> "$u/$t Monsters · Normal, Rare, Epic, Legend, Modi" },
    grimoireFilterAll = "All",
    grimoireFilterDeck = "My Deck",
    deckLabel = "DECK",
    lockedLabel = "Locked",
    paidBadge = "PAID",
    paidCollectionNotice = "Paid Collection: real money payment via Wave Mobile Money to 0150604314.",
    shopButton = "Wave Shop",
    shopTitle = "WAVE MOBILE MONEY SHOP",
    shopSubtitle = "Buy Shards or paid cards with real money via Wave to 0150604314.",
    shopGetPack = { shards, price -> "+$shards ✦ · $price" },
    levelShort = { "LV.$it" },
    cardLevelOf5 = { "Level $it/5" },
    abilityPrefix = "Ability",
    removeFromDeck = "Remove from Active Deck",
    addToDeck = "Add to Active Deck",
    unlockCardCost = { "Unlock ($it Shards)" },
    unlockPaidCardCost = { _, price -> "Pay via Wave · $price" },
    upgradeCardCost = { lvl, cost -> "Upgrade Lv.$lvl ($cost Shards)" },
    close = "Close",
    profileTitle = "Profile & Avatar",
    profileNameLabel = "Arena Name",
    profileSignatureElement = "Signature Element",
    cancel = "Cancel",
    save = "Save",
    passTitle = "GAME PASS · SEASON 1",
    passSubtitle = "Awakening of Chimeras · Earn duel XP to stack Shards.",
    passTierOf12 = { "Tier $it / 12" },
    passStatusLabel = { "Status: $it" },
    passActiveBadge = "ACTIVE",
    passRewardsHeading = "Reward Tiers",
    passTierLabel = { "Tier $it" },
    passXpRequired = { "$it XP required" },
    passTrackFree = "FREE",
    passTrackPremium = "ELITE / LEGEND",
    passClaimed = "Claimed",
    passClaimBtn = "Claim",
    passLocked = "Locked",
    battleTurn = { "Turn $it" },
    battleLiveRoom = { "Room $it · Live" },
    battleAiChampion = "AI Champion",
    battleTapHeroDirect = "Tap to strike directly!",
    battleEndTurn = { "End Turn (${it}s)" },
    battleOpponentTurn = "Opponent Turn",
    battlePrepareSummon = "Prepare your summon!",
    battleSummonHere = "SUMMON",
    battleEmptySlot = "EMPTY",
    battleFrozen = "FROZEN",
    battleDeckLeft = { "Deck: $it" },
    battleGraveyardCount = { "Grave: $it" },
    battleHeroPowerTitle = "Power (2 Mana)",
    battleHeroPowerUsed = "Used",
    battleSurrenderTitle = "Surrender the duel?",
    battleSurrenderDesc = "Your opponent will claim victory immediately.",
    battleSurrenderConfirm = "Surrender",
    battleContinue = "Continue",
    battleVictoryTitle = "VICTORY!",
    battleDefeatTitle = "DEFEAT",
    battleVictoryDesc = { "You defeated $it!" },
    battleDefeatDesc = { "$it wins this round." },
    battleRewardsTitle = "Duel Rewards",
    battleNewPassLevel = { "New Game Pass tier: Level $it!" },
    battleBackToArena = "Back to Arena",
    battleEmotes = listOf("Well played!", "Watch out!", "Impressive", "Good luck"),
    battleLogReady = "Battle engaged!",
    battleGuardWarning = "A monster with Guard protects the enemy Hero!",
    battleGuardSlotWarning = "You must attack the Guard monster first!",
    battleInsufficientMana = { "Not enough Mana ($it required)" },
    battleExhaustedWarning = { "$it is frozen or just summoned." },
    battleHeroPowerCostWarning = "2 Mana required for your Hero Power.",
    elementName = {
        when (it) {
            ElementType.FEU -> "Fire"
            ElementType.GLACE -> "Frost"
            ElementType.TERRE -> "Earth"
            ElementType.OMBRE -> "Shadow"
        }
    },
    rarityName = {
        when (it) {
            CardRarity.COMMUNE -> "Normal"
            CardRarity.RARE -> "Rare"
            CardRarity.EPIQUE -> "Epic"
            CardRarity.LEGENDAIRE -> "Legend"
            CardRarity.MAUDITE -> "Modi"
        }
    },
    abilityName = {
        when (it) {
            MonsterAbility.AUCUNE -> "Pure Strike"
            MonsterAbility.BOUCLIER -> "Guard"
            MonsterAbility.BRULURE -> "Burn"
            MonsterAbility.GEL -> "Freeze"
            MonsterAbility.FURIE -> "Rush"
            MonsterAbility.VOL_DE_VIE -> "Lifesteal"
            MonsterAbility.PERCEE -> "Pierce"
            MonsterAbility.MALEDICTION -> "Curse"
        }
    },
    abilityDesc = {
        when (it) {
            MonsterAbility.AUCUNE -> "Direct attack without special effects."
            MonsterAbility.BOUCLIER -> "Protects your Hero while this monster stands."
            MonsterAbility.BRULURE -> "Deals 2 direct damage to the enemy Hero on summon."
            MonsterAbility.GEL -> "Freezes target for 1 turn and reduces its ATK by 1."
            MonsterAbility.FURIE -> "Can attack immediately on the turn it is summoned."
            MonsterAbility.VOL_DE_VIE -> "Heals your Hero up to 3 HP on every attack."
            MonsterAbility.PERCEE -> "Excess damage carries through to the enemy Hero."
            MonsterAbility.MALEDICTION -> "Weakens all enemy monsters (-1 ATK) and deals 2 Hero damage on summon."
        }
    },
    passTierName = {
        when (it) {
            PassTier.GRATUIT -> "Free Track"
            PassTier.ELITE -> "Elite Pass"
            PassTier.LEGENDE -> "Legend Pass"
        }
    },
    passTierDesc = {
        when (it) {
            PassTier.GRATUIT -> "Access to Season 1 base rewards."
            PassTier.ELITE -> "Unlocks all 12 Premium rewards +15% duel XP."
            PassTier.LEGENDE -> "All Elite perks +420 XP +800 Shards & +35% duel XP."
        }
    },
    heroPowerName = {
        when (it) {
            ElementType.FEU -> "Pyro Bolt"
            ElementType.GLACE -> "Cryo Ward"
            ElementType.TERRE -> "Vital Sap"
            ElementType.OMBRE -> "Shadow Pact"
        }
    },
    heroPowerDesc = {
        when (it) {
            ElementType.FEU -> "Deal 2 damage to the enemy Hero."
            ElementType.GLACE -> "Grant +2 DEF to an ally (or +2 HP)."
            ElementType.TERRE -> "Restore +3 HP to your Hero."
            ElementType.OMBRE -> "Draw 1 card and deal 1 damage."
        }
    },
    arenaName = {
        when (it) {
            ArenaTheme.COLISEUM -> "Ancient Coliseum"
            ArenaTheme.VOLCANO -> "Volcanic Caldera"
            ArenaTheme.GLACIER -> "Frost Citadel"
            ArenaTheme.FOREST -> "Emerald Sanctuary"
            ArenaTheme.ABYSS -> "Cursed Abyss"
        }
    },
    frameName = {
        when (it) {
            AvatarFrameStyle.SOLAR_CROWN -> "Solar Crown"
            AvatarFrameStyle.FROST_HALO -> "Frost Halo"
            AvatarFrameStyle.INFERNO_RING -> "Inferno Ring"
            AvatarFrameStyle.VOID_SIGIL -> "Void Sigil"
            AvatarFrameStyle.CURSED_THORN -> "Modi Thorns"
        }
    },
    avatarPresetName = {
        when (it) {
            AvatarPreset.PYRO -> "Pyro Warlord"
            AvatarPreset.CRYO -> "Frost Empress"
            AvatarPreset.TERRA -> "Jade Warden"
            AvatarPreset.SHADOW -> "Shadow Blade"
            AvatarPreset.VALKYRIE -> "Solar Valkyrie"
            AvatarPreset.CURSED -> "Modi Overlord"
        }
    },
    soundOnLabel = "Sound On",
    soundOffLabel = "Muted",
    replayIntroLabel = "Intro",
    notifPassTitle = "Game Pass Reward Ready!",
    notifPassBody = { lvl -> "Tier $lvl unlocked! Claim your Shards and cards in the Game Pass." },
    notifDuelTitle = "Online Duel Ready!",
    notifDuelBody = { opp, code -> "$opp joined room $code. Your turn!" },
    cardLevelOf50 = { "Level $it/50" },
    evolutionStageLabel = { st -> "Evolution $st/3" },
    modiNoEvolutionLabel = "Modi Card · No Evolution",
    evolutionRoadmapTitle = "3-Evolution Path",
    upgradeFiveLevelsCost = { target, cost -> "+5 Lv (Lv.$target · $cost ✦)" },
    playerLevelLabel = { "Tamer Lv.$it" },
    playerGateBlocked = { nextGate, cur, reqCards, reqCardLvl -> "Locked before Lv.$nextGate: $cur/$reqCards cards Lv.$reqCardLvl+" },
    playerGateReady = { nextGate, cur, reqCards, reqCardLvl -> "Gate Lv.$nextGate: $cur/$reqCards cards Lv.$reqCardLvl+" },
    playerGuildUnlocked = "Guilds & Guides unlocked (Lv.20+)",
    playerGuildLockedHint = "Need 3 cards Lv.10/20/30/40 for Lv.5/10/15/20",
    communityTitle = "COMMUNITY & GUILDS",
    communitySubtitle = "Find online players and create strategy Guides & Guilds at Player Level 20.",
    communitySearchTab = "Online Players",
    communityGuidesTab = "Guilds & Guides (Lv.20)",
    searchPlayerHint = "Search player or guild...",
    searchNoPlayers = "No online players match your search.",
    searchAllFilter = "All",
    searchLv20Filter = "Level 20+",
    playerWinsLabel = { "$it W" },
    createGuideTitle = "Create a Guild or Guide",
    createGuildOption = "Guild",
    createGuideOption = "Strategy Guide",
    guideTitleLabel = "Guild or Guide Title",
    guideContentLabel = "Strategy, recommended deck or motto...",
    guidePublishBtn = "Publish",
    guildMembersCount = { "$it members" },
    joinBtn = "Join",
    leaveBtn = "Leave",
    lv20GateTitle = "Creation Unlocked at Level 20",
    lv20GateBody = { lvl -> "You are Level $lvl/20. Raise 3 cards to Lv.10 (→ Lv.5), Lv.20 (→ Lv.10), Lv.30 (→ Lv.15), and Lv.40 (→ Lv.20)." },
    introSkip = "Skip",
    introNext = "Next",
    introStart = "Enter Arena",
    introSlide1Title = "WELCOME TO APEX MONSTERS",
    introSlide1Body = "Collect 36 distinct monsters across Normal, Rare, Epic, Legend and Modi tiers with custom physical avatars.",
    introSlide2Title = "3 EVOLUTIONS PER CARD (EXCEPT MODI)",
    introSlide2Body = "Evolve monsters at Lv.10, Lv.20 and Lv.30 for new evolved names and bonus ATK/DEF. Modi cards stay cursed with no evolution.",
    introSlide3Title = "CARD-GATED PLAYER LEVELS",
    introSlide3Body = "Reach Player Lv.5 with 3 Lv.10 cards, Lv.10 with 3 Lv.20 cards, Lv.15 with 3 Lv.30 cards, and Lv.20 with 3 Lv.40 cards.",
    introSlide4Title = "ONLINE SEARCH, GUIDES & FCM ALERTS",
    introSlide4Body = "Search online players, receive Game Pass & Duel Ready push alerts, and create Guilds & Guides at Level 20.",
    wavePayTitle = "WAVE MOBILE MONEY PAYMENT",
    waveMerchantLabel = "Recipient Wave Number (Côte d'Ivoire)",
    waveCopyNumberBtn = "Copy 0150604314",
    waveCopiedMsg = "Wave number 0150604314 copied!",
    waveOpenAppBtn = "Open Wave App to Pay",
    waveProtectedBadge = "Protected Wave Flow · No Wave API key stored in APK",
    waveSenderLabel = "Your Wave Phone Number",
    waveTxRefLabel = "Wave Transaction ID / Reference",
    waveSubmitConfirmBtn = "Submit Wave Payment",
    waveVerifyNowBtn = "Check Status",
    waveOrdersTitle = "My Wave Payments (0150604314)",
    wavePendingBadge = "Pending Merchant Verification",
    waveVerifiedBadge = "Verified & Unlocked",
    waveRejectedBadge = "Rejected · Check Reference",
    waveMerchantConsoleTitle = "Merchant Console (0150604314)",
    waveApproveBtn = "Approve",
    waveRejectBtn = "Reject",
    waveNoPendingOrders = "No pending Wave orders.",
    waveOfflineNotice = "Sign in with Google and connect to the internet to make a real Wave payment to 0150604314.",
    waveInstructions = { amount, num -> "1. Send exactly $amount via Wave to $num.\n2. Enter your Wave number and the Transaction ID from your receipt." },
    multiTabSearch = "Find Players",
    multiTabRooms = "Rooms & Codes",
    multiQuickMatchBtn = "Quick Match (Online)",
    multiPlayerOnlineRoomTag = "Room Ready · Join",
    grimoireSearchHint = "Search card, ability...",
    navAdventure = "15 Cities",
    adventureTitle = "ONLINE ADVENTURE · 15 CITIES",
    adventureWalkHint = "Tap the map or use the joystick to walk around and encounter wild cards.",
    adventureWorldMapBtn = "15 Cities",
    adventureOnlineHere = { "$it online here" },
    adventureWildTag = "WILD",
    adventureWildEncounterTitle = "Wild Card Encounter!",
    adventureWildFightCapture = "Battle & Capture",
    adventureBossLabel = "City Champion",
    adventureBossChallengeBtn = "Challenge Champion",
    adventureChestLabel = "Shard Chest",
    adventureChestOpenBtn = "Open Chest",
    adventureChestOpened = "Chest collected",
    adventureGuideLabel = "City Scholar",
    adventureCityClearedBadge = "Cleared",
    adventureCityLockedHint = { "Defeat $it's Champion" },
    adventureTravelBtn = "Travel Here",
    adventureChallengePlayerBtn = "Challenge Online",
    battleAttacksHeader = "3 Attacks",
    battleAttackManaCost = { if (it == 0) "Free" else "$it Mana" },
    battleInspectCard = "Card Details",
    battleAttackInsufficientMana = { "This attack requires $it Mana." },
    cardThreeAttacksTitle = "3 Monster Attacks",
    characterCreatorTitle = "3D CHARACTER CREATOR",
    characterBtnLabel = "Character",
    characterRandomizeBtn = "Randomize",
    characterSkinLabel = "Skin Tone",
    characterHairLabel = "Hair & Color",
    characterOutfitLabel = "Armor & Outfit",
    characterWeaponLabel = "Weapon",
    characterCapeLabel = "Hero Cape",
    characterClassLabel = "Element Class"
)

private val spanishStrings = AppStrings(
    language = AppLanguage.ES,
    appTitle = "APEX MONSTRUOS",
    authSubtitle = "Invoca quimeras, personaliza tu avatar y combate en línea o sin conexión.",
    authFeatureMultiTitle = "Duelos Multijugador y Modo Sin Conexión",
    authFeatureMultiSub = "Desafía jugadores en vivo o juega en solitario sin internet.",
    authFeaturePassTitle = "Game Pass y 5 Colecciones",
    authFeaturePassSub = "Cartas Normales, Raras, Épicas, Leyenda y Modi.",
    authFeatureCardsTitle = "Avatares Físicos y 5 Arenas Realistas",
    authFeatureCardsSub = "36 monstruos distintos, creador de avatar e historial de batalla.",
    authSignInGoogle = "Iniciar sesión con Google",
    authSigningIn = "Conectando...",
    authPlayOffline = "Jugar Sin Conexión (Solo)",
    offlineBadge = "SIN CONEXIÓN",
    connectGoogleBtn = "Conectar Google",
    offlineMultiNotice = "Estás en Modo Sin Conexión. Conecta tu cuenta de Google para crear o unirte a duelos multijugador.",
    navArena = "Arena",
    navMultiplayer = "Multijugador",
    navCommunity = "Comunidad",
    navGrimoire = "Grimorio",
    navPass = "Game Pass",
    arenaColiseumTitle = "COLISEO DE QUIMERAS",
    arenaColiseumSub = "Elige tu arena realista y prueba tus mazos contra la IA o en línea.",
    arenaDuelAi = "Duelo IA",
    arenaMultiplayer = "Multijugador",
    arenaPassLevel = { "Game Pass · Nivel $it/12" },
    arenaActiveDeck = { "Mazo de Combate ($it/6)" },
    arenaTapInspect = "Toca una carta",
    arenaRecentDuels = "Historial de Batallas",
    arenaNoDuels = "Aún no hay duelos. ¡Inicia un Duelo IA o únete a una sala!",
    arenaVictoryVs = { "Victoria vs $it" },
    arenaDefeatVs = { "Derrota vs $it" },
    arenaTurns = { "$it turnos" },
    arenaWinsSummary = { w, r -> "$w Victorias · $r% Tasa" },
    shardsLabel = "Fragmentos",
    languageLabel = "Idioma",
    arenaSelectLabel = "Arena de Combate",
    customizeAvatarBtn = "Avatar y Arena",
    historyButton = "Ver todo",
    historyTitle = "HISTORIAL DE BATALLAS",
    historyFilterAll = "Todos",
    historyFilterWins = "Victorias",
    historyFilterLosses = "Derrotas",
    historyStreakLabel = { "Racha: $it" },
    historyTotalLabel = { "$it Duelos" },
    avatarStudioTitle = "Creador de Avatar y Arena",
    avatarPortraitLabel = "Retrato del Domador",
    avatarFrameLabel = "Diseño de Aura y Marco",
    avatarTitleLabel = "Título de Combatiente",
    multiTitle = "ARENA MULTIJUGADOR",
    multiSubtitle = "Duelos sincronizados en tiempo real vía Cloud Firestore (+45% XP y +35 Fragmentos).",
    multiWaitingTitle = "Esperando a un rival...",
    multiShareCodeHint = "Comparte este código con otro jugador. El duelo comenzará al instante.",
    multiCloseRoom = "Cerrar Sala",
    multiCreateTitle = "Crear Sala en Tiempo Real",
    multiCreateSub = "Abre una sala pública visible al instante y obtén un código de invitación.",
    multiHostButton = "Crear un Duelo",
    multiJoinCodeTitle = "Unirse por Código",
    multiJoinCodeHint = "Ej: AM-4829",
    multiOpenRoomsTitle = "Salas Abiertas en Línea",
    multiNoRooms = "No hay domadores esperando ahora mismo. ¡Crea una sala o invita a un amigo!",
    multiPlayersCount = { "Código: $it · 1/2 Jugadores" },
    multiChallengeBtn = "Desafiar",
    grimoireTitle = "GRIMORIO Y COLECCIONES",
    grimoireSubtitle = { u, t -> "$u/$t Monstruos · Normal, Rara, Épica, Leyenda, Modi" },
    grimoireFilterAll = "Todas",
    grimoireFilterDeck = "Mi Mazo",
    deckLabel = "MAZO",
    lockedLabel = "Bloqueado",
    paidBadge = "DE PAGO",
    paidCollectionNotice = "Colección de Pago: pago real por Wave Mobile Money al 0150604314.",
    shopButton = "Tienda Wave",
    shopTitle = "TIENDA WAVE MOBILE MONEY",
    shopSubtitle = "Compra Fragmentos o cartas premium con dinero real por Wave al 0150604314.",
    shopGetPack = { shards, price -> "+$shards ✦ · $price" },
    levelShort = { "NV.$it" },
    cardLevelOf5 = { "Nivel $it/5" },
    abilityPrefix = "Habilidad",
    removeFromDeck = "Quitar del Mazo Activo",
    addToDeck = "Añadir al Mazo Activo",
    unlockCardCost = { "Desbloquear ($it Frag.)" },
    unlockPaidCardCost = { _, price -> "Pagar con Wave · $price" },
    upgradeCardCost = { lvl, cost -> "Mejorar Nv.$lvl ($cost Frag.)" },
    close = "Cerrar",
    profileTitle = "Perfil y Avatar",
    profileNameLabel = "Nombre en la arena",
    profileSignatureElement = "Elemento Insignia",
    cancel = "Cancelar",
    save = "Guardar",
    passTitle = "GAME PASS · TEMPORADA 1",
    passSubtitle = "El Despertar de las Quimeras · Gana XP para acumular Fragmentos.",
    passTierOf12 = { "Nivel $it / 12" },
    passStatusLabel = { "Estado: $it" },
    passActiveBadge = "ACTIVO",
    passRewardsHeading = "Niveles de Recompensa",
    passTierLabel = { "Nivel $it" },
    passXpRequired = { "$it XP requeridos" },
    passTrackFree = "GRATIS",
    passTrackPremium = "ÉLITE / LEYENDA",
    passClaimed = "Reclamado",
    passClaimBtn = "Reclamar",
    passLocked = "Bloqueado",
    battleTurn = { "Turno $it" },
    battleLiveRoom = { "Sala $it · En vivo" },
    battleAiChampion = "Campeón IA",
    battleTapHeroDirect = "¡Toca para atacar directo!",
    battleEndTurn = { "Fin Turno (${it}s)" },
    battleOpponentTurn = "Turno Rival",
    battlePrepareSummon = "¡Prepara tu invocación!",
    battleSummonHere = "INVOCAR",
    battleEmptySlot = "VACÍO",
    battleFrozen = "HELADO",
    battleDeckLeft = { "Mazo: $it" },
    battleGraveyardCount = { "Cementerio: $it" },
    battleHeroPowerTitle = "Poder (2 Maná)",
    battleHeroPowerUsed = "Usado",
    battleSurrenderTitle = "¿Rendirse en el duelo?",
    battleSurrenderDesc = "Tu rival ganará la partida inmediatamente.",
    battleSurrenderConfirm = "Rendirse",
    battleContinue = "Seguir",
    battleVictoryTitle = "¡VICTORIA!",
    battleDefeatTitle = "DERROTA",
    battleVictoryDesc = { "¡Has derrotado a $it!" },
    battleDefeatDesc = { "$it gana esta ronda." },
    battleRewardsTitle = "Recompensas del Duelo",
    battleNewPassLevel = { "¡Nuevo nivel Game Pass: Nivel $it!" },
    battleBackToArena = "Volver a la Arena",
    battleEmotes = listOf("¡Bien jugado!", "¡Cuidado!", "Impresionante", "Buena suerte"),
    battleLogReady = "¡Combate iniciado!",
    battleGuardWarning = "¡Un monstruo con Escudo protege al Héroe rival!",
    battleGuardSlotWarning = "¡Debes atacar primero al monstruo con Escudo!",
    battleInsufficientMana = { "Maná insuficiente ($it requerido)" },
    battleExhaustedWarning = { "$it está helado o recién invocado." },
    battleHeroPowerCostWarning = "Se requiere 2 de Maná para tu Poder de Héroe.",
    elementName = {
        when (it) {
            ElementType.FEU -> "Fuego"
            ElementType.GLACE -> "Hielo"
            ElementType.TERRE -> "Tierra"
            ElementType.OMBRE -> "Sombra"
        }
    },
    rarityName = {
        when (it) {
            CardRarity.COMMUNE -> "Normal"
            CardRarity.RARE -> "Rara"
            CardRarity.EPIQUE -> "Épica"
            CardRarity.LEGENDAIRE -> "Leyenda"
            CardRarity.MAUDITE -> "Modi"
        }
    },
    abilityName = {
        when (it) {
            MonsterAbility.AUCUNE -> "Golpe Puro"
            MonsterAbility.BOUCLIER -> "Escudo"
            MonsterAbility.BRULURE -> "Quemadura"
            MonsterAbility.GEL -> "Congelar"
            MonsterAbility.FURIE -> "Furia"
            MonsterAbility.VOL_DE_VIE -> "Robo de Vida"
            MonsterAbility.PERCEE -> "Perforación"
            MonsterAbility.MALEDICTION -> "Maldición"
        }
    },
    abilityDesc = {
        when (it) {
            MonsterAbility.AUCUNE -> "Ataque directo sin efectos especiales."
            MonsterAbility.BOUCLIER -> "Protege a tu Héroe mientras siga en juego."
            MonsterAbility.BRULURE -> "Inflige 2 de daño directo al Héroe rival al invocar."
            MonsterAbility.GEL -> "Congela al objetivo 1 turno y reduce su ATQ en 1."
            MonsterAbility.FURIE -> "Puede atacar inmediatamente al ser invocado."
            MonsterAbility.VOL_DE_VIE -> "Cura a tu Héroe hasta 3 PV en cada ataque."
            MonsterAbility.PERCEE -> "El daño sobrante atraviesa al Héroe rival."
            MonsterAbility.MALEDICTION -> "Debilita a los enemigos (-1 ATQ) e inflige 2 de daño al Héroe."
        }
    },
    passTierName = {
        when (it) {
            PassTier.GRATUIT -> "Vía Gratis"
            PassTier.ELITE -> "Pase Élite"
            PassTier.LEGENDE -> "Pase Leyenda"
        }
    },
    passTierDesc = {
        when (it) {
            PassTier.GRATUIT -> "Acceso a las recompensas base de la Temporada 1."
            PassTier.ELITE -> "Desbloquea 12 recompensas Premium +15% XP de duelo."
            PassTier.LEGENDE -> "Todo Élite +420 XP +800 Fragmentos y +35% XP."
        }
    },
    heroPowerName = {
        when (it) {
            ElementType.FEU -> "Descarga Ígnea"
            ElementType.GLACE -> "Égida Glacial"
            ElementType.TERRE -> "Savia Vital"
            ElementType.OMBRE -> "Pacto Sombrío"
        }
    },
    heroPowerDesc = {
        when (it) {
            ElementType.FEU -> "Inflige 2 de daño al Héroe rival."
            ElementType.GLACE -> "Otorga +2 DEF a un aliado (o +2 PV)."
            ElementType.TERRE -> "Restaura +3 PV a tu Héroe."
            ElementType.OMBRE -> "Roba 1 carta e inflige 1 de daño."
        }
    },
    arenaName = {
        when (it) {
            ArenaTheme.COLISEUM -> "Coliseo Antiguo"
            ArenaTheme.VOLCANO -> "Caldera Volcánica"
            ArenaTheme.GLACIER -> "Ciudadela Glacial"
            ArenaTheme.FOREST -> "Santuario Esmeralda"
            ArenaTheme.ABYSS -> "Abismo Maldito"
        }
    },
    frameName = {
        when (it) {
            AvatarFrameStyle.SOLAR_CROWN -> "Corona Solar"
            AvatarFrameStyle.FROST_HALO -> "Halo Glacial"
            AvatarFrameStyle.INFERNO_RING -> "Anillo Infernal"
            AvatarFrameStyle.VOID_SIGIL -> "Sello del Vacío"
            AvatarFrameStyle.CURSED_THORN -> "Espinas Modi"
        }
    },
    avatarPresetName = {
        when (it) {
            AvatarPreset.PYRO -> "Señor Ígneo"
            AvatarPreset.CRYO -> "Emperatriz Cryo"
            AvatarPreset.TERRA -> "Guardián Jade"
            AvatarPreset.SHADOW -> "Hoja Sombría"
            AvatarPreset.VALKYRIE -> "Valquiria Solar"
            AvatarPreset.CURSED -> "Señor Modi"
        }
    },
    soundOnLabel = "Sonido",
    soundOffLabel = "Silencio",
    replayIntroLabel = "Intro",
    notifPassTitle = "¡Recompensa Game Pass lista!",
    notifPassBody = { lvl -> "¡Nivel $lvl desbloqueado! Reclama tus Fragmentos y cartas." },
    notifDuelTitle = "¡Duelo en línea listo!",
    notifDuelBody = { opp, code -> "$opp se unió a la sala $code. ¡Es tu turno!" },
    cardLevelOf50 = { "Nivel $it/50" },
    evolutionStageLabel = { st -> "Evolución $st/3" },
    modiNoEvolutionLabel = "Carta Modi · Sin Evolución",
    evolutionRoadmapTitle = "Ruta de 3 Evoluciones",
    upgradeFiveLevelsCost = { target, cost -> "+5 Nv (Nv.$target · $cost ✦)" },
    playerLevelLabel = { "Domador Nv.$it" },
    playerGateBlocked = { nextGate, cur, reqCards, reqCardLvl -> "Bloqueado antes Nv.$nextGate: $cur/$reqCards cartas Nv.$reqCardLvl+" },
    playerGateReady = { nextGate, cur, reqCards, reqCardLvl -> "Meta Nv.$nextGate: $cur/$reqCards cartas Nv.$reqCardLvl+" },
    playerGuildUnlocked = "Gremios y Guías desbloqueados (Nv.20+)",
    playerGuildLockedHint = "3 cartas Nv.10/20/30/40 para Nv.5/10/15/20",
    communityTitle = "COMUNIDAD Y GREMIOS",
    communitySubtitle = "Busca jugadores en línea y crea Guías y Gremios desde Nivel 20.",
    communitySearchTab = "Jugadores Online",
    communityGuidesTab = "Gremios y Guías (Nv.20)",
    searchPlayerHint = "Buscar jugador o gremio...",
    searchNoPlayers = "No hay jugadores en línea para esa búsqueda.",
    searchAllFilter = "Todos",
    searchLv20Filter = "Nivel 20+",
    playerWinsLabel = { "$it V" },
    createGuideTitle = "Crear Gremio o Guía",
    createGuildOption = "Gremio",
    createGuideOption = "Guía Estratégica",
    guideTitleLabel = "Título del Gremio o Guía",
    guideContentLabel = "Estrategia, mazo recomendado o lema...",
    guidePublishBtn = "Publicar",
    guildMembersCount = { "$it miembros" },
    joinBtn = "Unirse",
    leaveBtn = "Salir",
    lv20GateTitle = "Creación exclusiva Nivel 20",
    lv20GateBody = { lvl -> "Eres Nivel $lvl/20. Sube 3 cartas a Nv.10 (→ Nv.5), Nv.20 (→ Nv.10), Nv.30 (→ Nv.15) y Nv.40 (→ Nv.20)." },
    introSkip = "Saltar",
    introNext = "Siguiente",
    introStart = "Entrar a la Arena",
    introSlide1Title = "BIENVENIDO A APEX MONSTRUOS",
    introSlide1Body = "Colecciona 36 monstruos distintos (Normal, Rara, Épica, Leyenda y Modi) con avatares físicos.",
    introSlide2Title = "3 EVOLUCIONES POR CARTA (SALVO MODI)",
    introSlide2Body = "Evoluciona en Nv.10, Nv.20 y Nv.30 para obtener nuevos nombres y bonos. Las cartas Modi nunca evolucionan.",
    introSlide3Title = "NIVEL DE JUGADOR LIGADO A CARTAS",
    introSlide3Body = "Para subir a Nv.5 necesitas 3 cartas Nv.10, a Nv.10 tres cartas Nv.20, a Nv.15 tres Nv.30 y a Nv.20 tres Nv.40.",
    introSlide4Title = "BÚSQUEDA ONLINE, GUÍAS Y ALERTAS FCM",
    introSlide4Body = "Busca jugadores, recibe alertas de Game Pass y duelos listos, y crea Gremios al Nivel 20.",
    wavePayTitle = "PAGO WAVE MOBILE MONEY",
    waveMerchantLabel = "Número Wave Beneficiario (Costa de Marfil)",
    waveCopyNumberBtn = "Copiar 0150604314",
    waveCopiedMsg = "¡Número Wave 0150604314 copiado!",
    waveOpenAppBtn = "Abrir App Wave para pagar",
    waveProtectedBadge = "Cuenta Wave protegida · Sin clave API en la APK",
    waveSenderLabel = "Tu número Wave",
    waveTxRefLabel = "ID / Referencia de transacción Wave",
    waveSubmitConfirmBtn = "Enviar comprobante Wave",
    waveVerifyNowBtn = "Comprobar estado",
    waveOrdersTitle = "Mis pagos Wave (0150604314)",
    wavePendingBadge = "Verificación pendiente",
    waveVerifiedBadge = "Verificado y Desbloqueado",
    waveRejectedBadge = "Rechazado · Revisa la referencia",
    waveMerchantConsoleTitle = "Consola Comercial Wave (0150604314)",
    waveApproveBtn = "Aprobar",
    waveRejectBtn = "Rechazar",
    waveNoPendingOrders = "No hay pagos Wave pendientes.",
    waveOfflineNotice = "Conéctate con Google e Internet para realizar un pago real por Wave al 0150604314.",
    waveInstructions = { amount, num -> "1. Envía exactamente $amount por Wave al $num.\n2. Introduce tu número y el ID de transacción del recibo." },
    multiTabSearch = "Buscar Jugadores",
    multiTabRooms = "Salas y Códigos",
    multiQuickMatchBtn = "Partida Rápida (Online)",
    multiPlayerOnlineRoomTag = "Sala lista · Unirse",
    grimoireSearchHint = "Buscar carta, habilidad...",
    navAdventure = "15 Ciudades",
    adventureTitle = "AVENTURA ONLINE · 15 CIUDADES",
    adventureWalkHint = "Toca el mapa o usa el joystick para caminar y encontrar cartas salvajes.",
    adventureWorldMapBtn = "15 Ciudades",
    adventureOnlineHere = { "$it en línea aquí" },
    adventureWildTag = "SALVAJE",
    adventureWildEncounterTitle = "¡Carta Salvaje Encontrada!",
    adventureWildFightCapture = "Luchar y Capturar",
    adventureBossLabel = "Campeón de Ciudad",
    adventureBossChallengeBtn = "Desafiar al Campeón",
    adventureChestLabel = "Cofre de Fragmentos",
    adventureChestOpenBtn = "Abrir Cofre",
    adventureChestOpened = "Cofre abierto",
    adventureGuideLabel = "Sabio Local",
    adventureCityClearedBadge = "Conquistada",
    adventureCityLockedHint = { "Vence al Campeón de $it" },
    adventureTravelBtn = "Viajar aquí",
    adventureChallengePlayerBtn = "Desafiar Online",
    battleAttacksHeader = "3 Ataques",
    battleAttackManaCost = { if (it == 0) "Gratis" else "$it Maná" },
    battleInspectCard = "Detalles de carta",
    battleAttackInsufficientMana = { "Este ataque requiere $it de Maná." },
    cardThreeAttacksTitle = "3 Ataques del Monstruo",
    characterCreatorTitle = "CREACIÓN DE PERSONAJE 3D",
    characterBtnLabel = "Personaje",
    characterRandomizeBtn = "Aleatorio",
    characterSkinLabel = "Tono de Piel",
    characterHairLabel = "Peinado y Color",
    characterOutfitLabel = "Armadura y Traje",
    characterWeaponLabel = "Arma",
    characterCapeLabel = "Capa Heroica",
    characterClassLabel = "Clase Elemental"
)

private val germanStrings = AppStrings(
    language = AppLanguage.DE,
    appTitle = "APEX MONSTER",
    authSubtitle = "Beschwöre Chimären, gestalte deinen Avatar und kämpfe online oder offline.",
    authFeatureMultiTitle = "Echtzeit-Multiplayer & Offline-Modus",
    authFeatureMultiSub = "Fordere Online-Spieler heraus oder spiele solo ohne Internet.",
    authFeaturePassTitle = "Game Pass & 5 Sammlungen",
    authFeaturePassSub = "Normal, Selten, Episch, Legende und verfluchte Modi-Karten.",
    authFeatureCardsTitle = "Physische Avatare & 5 Realistische Arenen",
    authFeatureCardsSub = "36 einzigartige Monster, Avatar-Designer und Kampfverlauf.",
    authSignInGoogle = "Mit Google anmelden",
    authSigningIn = "Anmeldung läuft...",
    authPlayOffline = "Offline spielen (Solo)",
    offlineBadge = "OFFLINE",
    connectGoogleBtn = "Google verbinden",
    offlineMultiNotice = "Du spielst im Offline-Modus. Verbinde dein Google-Konto für Echtzeit-Multiplayer-Duelle.",
    navArena = "Arena",
    navMultiplayer = "Mehrspieler",
    navCommunity = "Community",
    navGrimoire = "Grimoire",
    navPass = "Game Pass",
    arenaColiseumTitle = "KOLLOSSEUM DER CHIMÄREN",
    arenaColiseumSub = "Wähle deine realistische Arena und teste Strategien gegen KI oder Spieler.",
    arenaDuelAi = "KI-Duell",
    arenaMultiplayer = "Mehrspieler",
    arenaPassLevel = { "Game Pass · Stufe $it/12" },
    arenaActiveDeck = { "Kampfdeck ($it/6)" },
    arenaTapInspect = "Karte antippen",
    arenaRecentDuels = "Kampfverlauf",
    arenaNoDuels = "Noch keine Duelle. Starte ein KI-Duell oder tritt einem Raum bei!",
    arenaVictoryVs = { "Sieg gegen $it" },
    arenaDefeatVs = { "Niederlage gegen $it" },
    arenaTurns = { "$it Züge" },
    arenaWinsSummary = { w, r -> "$w Siege · $r% Quote" },
    shardsLabel = "Splitter",
    languageLabel = "Sprache",
    arenaSelectLabel = "Kampfarena",
    customizeAvatarBtn = "Avatar & Arena",
    historyButton = "Alle",
    historyTitle = "KAMPFVERLAUF",
    historyFilterAll = "Alle",
    historyFilterWins = "Siege",
    historyFilterLosses = "Niederlagen",
    historyStreakLabel = { "Serie: $it" },
    historyTotalLabel = { "$it Duelle" },
    avatarStudioTitle = "Avatar- & Arena-Designer",
    avatarPortraitLabel = "Bändiger-Porträt",
    avatarFrameLabel = "Aura- & Rahmendesign",
    avatarTitleLabel = "Kämpfer-Titel",
    multiTitle = "MEHRSPIELER-ARENA",
    multiSubtitle = "Echtzeit-Duelle über Cloud Firestore (+45% XP & +35 Splitter Bonus).",
    multiWaitingTitle = "Warte auf Gegner...",
    multiShareCodeHint = "Teile diesen Code. Das Duell startet sofort nach dem Beitritt.",
    multiCloseRoom = "Raum schließen",
    multiCreateTitle = "Echtzeit-Raum erstellen",
    multiCreateSub = "Öffne einen öffentlichen Raum und erhalte einen Einladungscode.",
    multiHostButton = "Duell hosten",
    multiJoinCodeTitle = "Per Code beitreten",
    multiJoinCodeHint = "z.B. AM-4829",
    multiOpenRoomsTitle = "Offene Online-Räume",
    multiNoRooms = "Derzeit wartet kein Spieler. Erstelle einen Raum oder lade Freunde ein!",
    multiPlayersCount = { "Code: $it · 1/2 Spieler" },
    multiChallengeBtn = "Fordern",
    grimoireTitle = "GRIMOIRE & SAMMLUNGEN",
    grimoireSubtitle = { u, t -> "$u/$t Monster · Normal, Selten, Episch, Legende, Modi" },
    grimoireFilterAll = "Alle",
    grimoireFilterDeck = "Mein Deck",
    deckLabel = "DECK",
    lockedLabel = "Gesperrt",
    paidBadge = "BEZAHLT",
    paidCollectionNotice = "Bezahlte Sammlung: Echtgeld-Zahlung per Wave Mobile Money an 0150604314.",
    shopButton = "Wave-Shop",
    shopTitle = "WAVE MOBILE MONEY SHOP",
    shopSubtitle = "Kaufe Splitter oder Premium-Karten mit Echtgeld per Wave an 0150604314.",
    shopGetPack = { shards, price -> "+$shards ✦ · $price" },
    levelShort = { "ST.$it" },
    cardLevelOf5 = { "Stufe $it/5" },
    abilityPrefix = "Fähigkeit",
    removeFromDeck = "Aus aktivem Deck entfernen",
    addToDeck = "Zum aktiven Deck hinzufügen",
    unlockCardCost = { "Freischalten ($it Spl.)" },
    unlockPaidCardCost = { _, price -> "Mit Wave zahlen · $price" },
    upgradeCardCost = { lvl, cost -> "Aufwerten St.$lvl ($cost Spl.)" },
    close = "Schließen",
    profileTitle = "Profil & Avatar",
    profileNameLabel = "Arenaname",
    profileSignatureElement = "Signatur-Element",
    cancel = "Abbrechen",
    save = "Speichern",
    passTitle = "GAME PASS · SAISON 1",
    passSubtitle = "Erwachen der Chimären · Sammle XP für Splitter-Belohnungen.",
    passTierOf12 = { "Stufe $it / 12" },
    passStatusLabel = { "Status: $it" },
    passActiveBadge = "AKTIV",
    passRewardsHeading = "Belohnungsstufen",
    passTierLabel = { "Stufe $it" },
    passXpRequired = { "$it XP benötigt" },
    passTrackFree = "GRATIS",
    passTrackPremium = "ELITE / LEGENDE",
    passClaimed = "Eingelöst",
    passClaimBtn = "Abholen",
    passLocked = "Gesperrt",
    battleTurn = { "Zug $it" },
    battleLiveRoom = { "Raum $it · Live" },
    battleAiChampion = "KI-Champion",
    battleTapHeroDirect = "Tippen für Direktangriff!",
    battleEndTurn = { "Zug Ende (${it}s)" },
    battleOpponentTurn = "Gegnerzug",
    battlePrepareSummon = "Bereite deine Beschwörung vor!",
    battleSummonHere = "BESCHWÖREN",
    battleEmptySlot = "LEER",
    battleFrozen = "GEFROREN",
    battleDeckLeft = { "Deck: $it" },
    battleGraveyardCount = { "Friedhof: $it" },
    battleHeroPowerTitle = "Kraft (2 Mana)",
    battleHeroPowerUsed = "Genutzt",
    battleSurrenderTitle = "Duell aufgeben?",
    battleSurrenderDesc = "Dein Gegner gewinnt sofort.",
    battleSurrenderConfirm = "Aufgeben",
    battleContinue = "Weiterspielen",
    battleVictoryTitle = "SIEG!",
    battleDefeatTitle = "NIEDERLAGE",
    battleVictoryDesc = { "Du hast $it besiegt!" },
    battleDefeatDesc = { "$it gewinnt diese Runde." },
    battleRewardsTitle = "Duell-Belohnungen",
    battleNewPassLevel = { "Neue Game Pass Stufe: Level $it!" },
    battleBackToArena = "Zurück zur Arena",
    battleEmotes = listOf("Gut gespielt!", "Achtung!", "Beeindruckend", "Viel Glück"),
    battleLogReady = "Kampf eröffnet!",
    battleGuardWarning = "Ein Monster mit Schild schützt den gegnerischen Helden!",
    battleGuardSlotWarning = "Greife zuerst das Monster mit Schild an!",
    battleInsufficientMana = { "Nicht genug Mana ($it benötigt)" },
    battleExhaustedWarning = { "$it ist gefroren oder frisch beschworen." },
    battleHeroPowerCostWarning = "2 Mana für Heldenkraft erforderlich.",
    elementName = {
        when (it) {
            ElementType.FEU -> "Feuer"
            ElementType.GLACE -> "Eis"
            ElementType.TERRE -> "Erde"
            ElementType.OMBRE -> "Schatten"
        }
    },
    rarityName = {
        when (it) {
            CardRarity.COMMUNE -> "Normal"
            CardRarity.RARE -> "Selten"
            CardRarity.EPIQUE -> "Episch"
            CardRarity.LEGENDAIRE -> "Legende"
            CardRarity.MAUDITE -> "Modi"
        }
    },
    abilityName = {
        when (it) {
            MonsterAbility.AUCUNE -> "Reiner Schlag"
            MonsterAbility.BOUCLIER -> "Schild"
            MonsterAbility.BRULURE -> "Brand"
            MonsterAbility.GEL -> "Frost"
            MonsterAbility.FURIE -> "Raserei"
            MonsterAbility.VOL_DE_VIE -> "Lebensraub"
            MonsterAbility.PERCEE -> "Durchbruch"
            MonsterAbility.MALEDICTION -> "Fluch"
        }
    },
    abilityDesc = {
        when (it) {
            MonsterAbility.AUCUNE -> "Direkter Angriff ohne Spezialeffekt."
            MonsterAbility.BOUCLIER -> "Schützt deinen Helden, solange es steht."
            MonsterAbility.BRULURE -> "Fügt dem gegnerischen Helden 2 Schaden beim Beschwören zu."
            MonsterAbility.GEL -> "Friert das Ziel 1 Zug ein und senkt ANG um 1."
            MonsterAbility.FURIE -> "Kann sofort im Beschwörungszug angreifen."
            MonsterAbility.VOL_DE_VIE -> "Heilt deinen Helden bei jedem Angriff um bis zu 3 LP."
            MonsterAbility.PERCEE -> "Überschüssiger Schaden trifft den gegnerischen Helden."
            MonsterAbility.MALEDICTION -> "Schwächt alle Feinde (-1 ANG) und fügt dem Helden 2 Schaden zu."
        }
    },
    passTierName = {
        when (it) {
            PassTier.GRATUIT -> "Gratis-Pfad"
            PassTier.ELITE -> "Elite Pass"
            PassTier.LEGENDE -> "Legenden Pass"
        }
    },
    passTierDesc = {
        when (it) {
            PassTier.GRATUIT -> "Zugang zu Saison-1-Basisbelohnungen."
            PassTier.ELITE -> "Schaltet alle 12 Premium-Belohnungen +15% XP frei."
            PassTier.LEGENDE -> "Alle Elite-Vorteile +420 XP +800 Splitter & +35% XP."
        }
    },
    heroPowerName = {
        when (it) {
            ElementType.FEU -> "Feuerblitz"
            ElementType.GLACE -> "Eispanzer"
            ElementType.TERRE -> "Lebenssaft"
            ElementType.OMBRE -> "Schattenpakt"
        }
    },
    heroPowerDesc = {
        when (it) {
            ElementType.FEU -> "Fügt dem gegnerischen Helden 2 Schaden zu."
            ElementType.GLACE -> "Verleiht einem Verbündeten +2 VER (oder +2 LP)."
            ElementType.TERRE -> "Heilt deinen Helden um +3 LP."
            ElementType.OMBRE -> "Zieht 1 Karte und fügt 1 Schaden zu."
        }
    },
    arenaName = {
        when (it) {
            ArenaTheme.COLISEUM -> "Antikes Kolosseum"
            ArenaTheme.VOLCANO -> "Vulkankrater"
            ArenaTheme.GLACIER -> "Eiszitadelle"
            ArenaTheme.FOREST -> "Smaragdschrein"
            ArenaTheme.ABYSS -> "Verfluchter Abgrund"
        }
    },
    frameName = {
        when (it) {
            AvatarFrameStyle.SOLAR_CROWN -> "Sonnenkrone"
            AvatarFrameStyle.FROST_HALO -> "Frosthalo"
            AvatarFrameStyle.INFERNO_RING -> "Infernoring"
            AvatarFrameStyle.VOID_SIGIL -> "Leerensiegel"
            AvatarFrameStyle.CURSED_THORN -> "Modi-Dornen"
        }
    },
    avatarPresetName = {
        when (it) {
            AvatarPreset.PYRO -> "Pyro-Kriegsherr"
            AvatarPreset.CRYO -> "Eiskaiserin"
            AvatarPreset.TERRA -> "Jade-Wächter"
            AvatarPreset.SHADOW -> "Schattenklinge"
            AvatarPreset.VALKYRIE -> "Sonnenwalküre"
            AvatarPreset.CURSED -> "Modi-Fürst"
        }
    },
    soundOnLabel = "Ton an",
    soundOffLabel = "Stumm",
    replayIntroLabel = "Intro",
    notifPassTitle = "Game-Pass-Belohnung bereit!",
    notifPassBody = { lvl -> "Stufe $lvl freigeschaltet! Hole deine Splitter und Karten ab." },
    notifDuelTitle = "Online-Duell bereit!",
    notifDuelBody = { opp, code -> "$opp ist Raum $code beigetreten. Du bist dran!" },
    cardLevelOf50 = { "Stufe $it/50" },
    evolutionStageLabel = { st -> "Evolution $st/3" },
    modiNoEvolutionLabel = "Modi-Karte · Keine Evolution",
    evolutionRoadmapTitle = "3-Stufen-Evolution",
    upgradeFiveLevelsCost = { target, cost -> "+5 St. (St.$target · $cost ✦)" },
    playerLevelLabel = { "Bändiger St.$it" },
    playerGateBlocked = { nextGate, cur, reqCards, reqCardLvl -> "Vor St.$nextGate gesperrt: $cur/$reqCards Karten St.$reqCardLvl+" },
    playerGateReady = { nextGate, cur, reqCards, reqCardLvl -> "Ziel St.$nextGate: $cur/$reqCards Karten St.$reqCardLvl+" },
    playerGuildUnlocked = "Gilden & Guides freigeschaltet (St.20+)",
    playerGuildLockedHint = "3 Karten St.10/20/30/40 für St.5/10/15/20 nötig",
    communityTitle = "COMMUNITY & GILDEN",
    communitySubtitle = "Finde Online-Spieler und erstelle Guides & Gilden ab Spieler-Stufe 20.",
    communitySearchTab = "Online-Spieler",
    communityGuidesTab = "Gilden & Guides (St.20)",
    searchPlayerHint = "Spieler oder Gilde suchen...",
    searchNoPlayers = "Keine passenden Online-Spieler gefunden.",
    searchAllFilter = "Alle",
    searchLv20Filter = "Stufe 20+",
    playerWinsLabel = { "$it S" },
    createGuideTitle = "Gilde oder Guide erstellen",
    createGuildOption = "Gilde",
    createGuideOption = "Strategie-Guide",
    guideTitleLabel = "Titel der Gilde oder des Guides",
    guideContentLabel = "Strategie, Deck-Tipp oder Motto...",
    guidePublishBtn = "Veröffentlichen",
    guildMembersCount = { "$it Mitglieder" },
    joinBtn = "Beitreten",
    leaveBtn = "Verlassen",
    lv20GateTitle = "Erstellung ab Stufe 20",
    lv20GateBody = { lvl -> "Du bist Stufe $lvl/20. Bringe 3 Karten auf St.10 (→ St.5), St.20 (→ St.10), St.30 (→ St.15) und St.40 (→ St.20)." },
    introSkip = "Überspringen",
    introNext = "Weiter",
    introStart = "Arena betreten",
    introSlide1Title = "WILLKOMMEN BEI APEX MONSTER",
    introSlide1Body = "Sammle 36 einzigartige Monster (Normal, Selten, Episch, Legende & Modi) mit eigenem Avatar.",
    introSlide2Title = "3 EVOLUTIONEN PRO KARTE (AUSSER MODI)",
    introSlide2Body = "Entwickle Karten auf St.10, 20 und 30 für neue Namen und Boni. Modi-Karten entwickeln sich nie.",
    introSlide3Title = "KARTEN-GEBUNDENER STUFENAUFSTIEG",
    introSlide3Body = "Für Spieler-Stufe 5 brauchst du 3 Karten auf St.10, für St.10 drei auf St.20 usw.",
    introSlide4Title = "ONLINE-SUCHE, GUIDES & FCM-ALARME",
    introSlide4Body = "Suche Spieler, erhalte Game-Pass- & Duell-Meldungen und gründe Gilden ab Stufe 20.",
    wavePayTitle = "WAVE MOBILE MONEY ZAHLUNG",
    waveMerchantLabel = "Wave-Empfängernummer (Elfenbeinküste)",
    waveCopyNumberBtn = "0150604314 kopieren",
    waveCopiedMsg = "Wave-Nummer 0150604314 kopiert!",
    waveOpenAppBtn = "Wave-App zum Zahlen öffnen",
    waveProtectedBadge = "Geschützter Wave-Flow · Kein API-Schlüssel in der APK",
    waveSenderLabel = "Deine Wave-Telefonnummer",
    waveTxRefLabel = "Wave-Transaktions-ID",
    waveSubmitConfirmBtn = "Wave-Zahlung senden",
    waveVerifyNowBtn = "Status prüfen",
    waveOrdersTitle = "Meine Wave-Zahlungen (0150604314)",
    wavePendingBadge = "Prüfung ausstehend",
    waveVerifiedBadge = "Bestätigt & Freigeschaltet",
    waveRejectedBadge = "Abgelehnt · Referenz prüfen",
    waveMerchantConsoleTitle = "Händler-Konsole Wave (0150604314)",
    waveApproveBtn = "Bestätigen",
    waveRejectBtn = "Ablehnen",
    waveNoPendingOrders = "Keine offenen Wave-Zahlungen.",
    waveOfflineNotice = "Melde dich online mit Google an, um eine echte Wave-Zahlung an 0150604314 zu senden.",
    waveInstructions = { amount, num -> "1. Sende genau $amount per Wave an $num.\n2. Gib deine Nummer und die Transaktions-ID ein." },
    multiTabSearch = "Spielersuche",
    multiTabRooms = "Räume & Codes",
    multiQuickMatchBtn = "Schnellsuche (Online)",
    multiPlayerOnlineRoomTag = "Raum bereit · Beitreten",
    grimoireSearchHint = "Karte oder Fähigkeit suchen...",
    navAdventure = "15 Städte",
    adventureTitle = "ONLINE-ABENTEUER · 15 STÄDTE",
    adventureWalkHint = "Tippe auf die Karte oder nutze den Joystick, um wilde Karten zu treffen.",
    adventureWorldMapBtn = "15 Städte",
    adventureOnlineHere = { "$it hier online" },
    adventureWildTag = "WILD",
    adventureWildEncounterTitle = "Wilde Karte entdeckt!",
    adventureWildFightCapture = "Kämpfen & Fangen",
    adventureBossLabel = "Stadt-Champion",
    adventureBossChallengeBtn = "Champion herausfordern",
    adventureChestLabel = "Splittertruhe",
    adventureChestOpenBtn = "Truhe öffnen",
    adventureChestOpened = "Truhe geöffnet",
    adventureGuideLabel = "Stadt-Gelehrter",
    adventureCityClearedBadge = "Erobert",
    adventureCityLockedHint = { "Besiege den Champion von $it" },
    adventureTravelBtn = "Hierhin reisen",
    adventureChallengePlayerBtn = "Online herausfordern",
    battleAttacksHeader = "3 Angriffe",
    battleAttackManaCost = { if (it == 0) "Frei" else "$it Mana" },
    battleInspectCard = "Kartendetails",
    battleAttackInsufficientMana = { "Dieser Angriff benötigt $it Mana." },
    cardThreeAttacksTitle = "3 Monster-Angriffe",
    characterCreatorTitle = "3D-CHARAKTERERSTELLUNG",
    characterBtnLabel = "Charakter",
    characterRandomizeBtn = "Zufällig",
    characterSkinLabel = "Hautton",
    characterHairLabel = "Frisur & Farbe",
    characterOutfitLabel = "Rüstung",
    characterWeaponLabel = "Waffe",
    characterCapeLabel = "Helden-Umhang",
    characterClassLabel = "Element-Klasse"
)

private val portugueseStrings = AppStrings(
    language = AppLanguage.PT,
    appTitle = "APEX MONSTROS",
    authSubtitle = "Invoque quimeras, personalize seu avatar e batalhe online ou offline.",
    authFeatureMultiTitle = "Multijogador e Modo Offline",
    authFeatureMultiSub = "Enfrente jogadores ao vivo ou jogue solo sem internet.",
    authFeaturePassTitle = "Game Pass e 5 Coleções",
    authFeaturePassSub = "Cartas Normais, Raras, Épicas, Lenda e Modi.",
    authFeatureCardsTitle = "Avatares Físicos e 5 Arenas Realistas",
    authFeatureCardsSub = "36 monstros distintos, criador de avatar e histórico de batalha.",
    authSignInGoogle = "Entrar com Google",
    authSigningIn = "Conectando...",
    authPlayOffline = "Jogar Offline (Modo Solo)",
    offlineBadge = "OFFLINE",
    connectGoogleBtn = "Conectar Google",
    offlineMultiNotice = "Você está no Modo Offline. Conecte sua conta Google para criar ou entrar em duelos multijogador.",
    navArena = "Arena",
    navMultiplayer = "Multijogador",
    navCommunity = "Comunidade",
    navGrimoire = "Grimório",
    navPass = "Game Pass",
    arenaColiseumTitle = "COLISEU DAS QUIMERAS",
    arenaColiseumSub = "Escolha sua arena realista e teste estratégias contra a IA ou online.",
    arenaDuelAi = "Duelo IA",
    arenaMultiplayer = "Multijogador",
    arenaPassLevel = { "Game Pass · Nível $it/12" },
    arenaActiveDeck = { "Deck de Batalha ($it/6)" },
    arenaTapInspect = "Toque em uma carta",
    arenaRecentDuels = "Histórico de Batalhas",
    arenaNoDuels = "Nenhum duelo ainda. Inicie um Duelo IA ou entre em uma sala!",
    arenaVictoryVs = { "Vitória vs $it" },
    arenaDefeatVs = { "Derrota vs $it" },
    arenaTurns = { "$it turnos" },
    arenaWinsSummary = { w, r -> "$w Vitórias · $r% Taxa" },
    shardsLabel = "Fragmentos",
    languageLabel = "Idioma",
    arenaSelectLabel = "Arena de Combate",
    customizeAvatarBtn = "Avatar e Arena",
    historyButton = "Ver tudo",
    historyTitle = "HISTÓRICO DE BATALHAS",
    historyFilterAll = "Todos",
    historyFilterWins = "Vitórias",
    historyFilterLosses = "Derrotas",
    historyStreakLabel = { "Sequência: $it" },
    historyTotalLabel = { "$it Duelos" },
    avatarStudioTitle = "Criador de Avatar e Arena",
    avatarPortraitLabel = "Retrato do Domador",
    avatarFrameLabel = "Design de Aura e Moldura",
    avatarTitleLabel = "Título de Combatente",
    multiTitle = "ARENA MULTIJOGADOR",
    multiSubtitle = "Duelos sincronizados em tempo real via Cloud Firestore (+45% XP e +35 Fragmentos).",
    multiWaitingTitle = "Aguardando oponente...",
    multiShareCodeHint = "Compartilhe este código com outro jogador. O duelo começa na hora.",
    multiCloseRoom = "Fechar Sala",
    multiCreateTitle = "Criar Sala em Tempo Real",
    multiCreateSub = "Abra uma sala pública visível na hora e receba um código de convite.",
    multiHostButton = "Hospedar Duelo",
    multiJoinCodeTitle = "Entrar por Código",
    multiJoinCodeHint = "Ex: AM-4829",
    multiOpenRoomsTitle = "Salas Abertas Online",
    multiNoRooms = "Nenhum domador aguardando no momento. Crie uma sala ou convide um amigo!",
    multiPlayersCount = { "Código: $it · 1/2 Jogadores" },
    multiChallengeBtn = "Desafiar",
    grimoireTitle = "GRIMÓRIO E COLEÇÕES",
    grimoireSubtitle = { u, t -> "$u/$t Monstros · Normal, Rara, Épica, Lenda, Modi" },
    grimoireFilterAll = "Todas",
    grimoireFilterDeck = "Meu Deck",
    deckLabel = "DECK",
    lockedLabel = "Bloqueado",
    paidBadge = "PAGO",
    paidCollectionNotice = "Coleção Paga: pagamento real via Wave Mobile Money para 0150604314.",
    shopButton = "Loja Wave",
    shopTitle = "LOJA WAVE MOBILE MONEY",
    shopSubtitle = "Compre Fragmentos ou cartas premium com dinheiro real via Wave para 0150604314.",
    shopGetPack = { shards, price -> "+$shards ✦ · $price" },
    levelShort = { "NV.$it" },
    cardLevelOf5 = { "Nível $it/5" },
    abilityPrefix = "Habilidade",
    removeFromDeck = "Remover do Deck Ativo",
    addToDeck = "Adicionar ao Deck Ativo",
    unlockCardCost = { "Desbloquear ($it Frag.)" },
    unlockPaidCardCost = { _, price -> "Pagar com Wave · $price" },
    upgradeCardCost = { lvl, cost -> "Evoluir Nv.$lvl ($cost Frag.)" },
    close = "Fechar",
    profileTitle = "Perfil e Avatar",
    profileNameLabel = "Nome na arena",
    profileSignatureElement = "Elemento Assinatura",
    cancel = "Cancelar",
    save = "Salvar",
    passTitle = "GAME PASS · TEMPORADA 1",
    passSubtitle = "O Despertar das Quimeras · Ganhe XP para acumular Fragmentos.",
    passTierOf12 = { "Nível $it / 12" },
    passStatusLabel = { "Status: $it" },
    passActiveBadge = "ATIVO",
    passRewardsHeading = "Níveis de Recompensa",
    passTierLabel = { "Nível $it" },
    passXpRequired = { "$it XP necessários" },
    passTrackFree = "GRÁTIS",
    passTrackPremium = "ELITE / LENDA",
    passClaimed = "Resgatado",
    passClaimBtn = "Resgatar",
    passLocked = "Bloqueado",
    battleTurn = { "Turno $it" },
    battleLiveRoom = { "Sala $it · Ao vivo" },
    battleAiChampion = "Campeão IA",
    battleTapHeroDirect = "Toque para atacar direto!",
    battleEndTurn = { "Fim Turno (${it}s)" },
    battleOpponentTurn = "Turno Oponente",
    battlePrepareSummon = "Prepare sua invocação!",
    battleSummonHere = "INVOCAR",
    battleEmptySlot = "VAZIO",
    battleFrozen = "GELADO",
    battleDeckLeft = { "Deck: $it" },
    battleGraveyardCount = { "Cemitério: $it" },
    battleHeroPowerTitle = "Poder (2 Mana)",
    battleHeroPowerUsed = "Usado",
    battleSurrenderTitle = "Render-se no duelo?",
    battleSurrenderDesc = "Seu oponente vencerá imediatamente.",
    battleSurrenderConfirm = "Render-se",
    battleContinue = "Continuar",
    battleVictoryTitle = "VITÓRIA!",
    battleDefeatTitle = "DERROTA",
    battleVictoryDesc = { "Você derrotou $it!" },
    battleDefeatDesc = { "$it venceu esta rodada." },
    battleRewardsTitle = "Recompensas do Duelo",
    battleNewPassLevel = { "Novo nível do Game Pass: Nível $it!" },
    battleBackToArena = "Voltar à Arena",
    battleEmotes = listOf("Bom jogo!", "Cuidado!", "Impressionante", "Boa sorte"),
    battleLogReady = "Combate iniciado!",
    battleGuardWarning = "Um monstro com Escudo protege o Herói inimigo!",
    battleGuardSlotWarning = "Você deve atacar o monstro com Escudo primeiro!",
    battleInsufficientMana = { "Mana insuficiente ($it necessário)" },
    battleExhaustedWarning = { "$it está gelado ou recém-invocado." },
    battleHeroPowerCostWarning = "2 de Mana necessários para seu Poder de Herói.",
    elementName = {
        when (it) {
            ElementType.FEU -> "Fogo"
            ElementType.GLACE -> "Gelo"
            ElementType.TERRE -> "Terra"
            ElementType.OMBRE -> "Sombra"
        }
    },
    rarityName = {
        when (it) {
            CardRarity.COMMUNE -> "Normal"
            CardRarity.RARE -> "Rara"
            CardRarity.EPIQUE -> "Épica"
            CardRarity.LEGENDAIRE -> "Lenda"
            CardRarity.MAUDITE -> "Modi"
        }
    },
    abilityName = {
        when (it) {
            MonsterAbility.AUCUNE -> "Golpe Puro"
            MonsterAbility.BOUCLIER -> "Escudo"
            MonsterAbility.BRULURE -> "Queimadura"
            MonsterAbility.GEL -> "Gelo"
            MonsterAbility.FURIE -> "Fúria"
            MonsterAbility.VOL_DE_VIE -> "Roubo de Vida"
            MonsterAbility.PERCEE -> "Perfuração"
            MonsterAbility.MALEDICTION -> "Maldição"
        }
    },
    abilityDesc = {
        when (it) {
            MonsterAbility.AUCUNE -> "Ataque direto sem efeitos especiais."
            MonsterAbility.BOUCLIER -> "Protege seu Herói enquanto estiver em jogo."
            MonsterAbility.BRULURE -> "Causa 2 de dano direto ao Herói inimigo ao invocar."
            MonsterAbility.GEL -> "Congela o alvo por 1 turno e reduz ATQ em 1."
            MonsterAbility.FURIE -> "Pode atacar imediatamente no turno em que é invocado."
            MonsterAbility.VOL_DE_VIE -> "Cura seu Herói até 3 PV em cada ataque."
            MonsterAbility.PERCEE -> "Dano excedente atravessa para o Herói inimigo."
            MonsterAbility.MALEDICTION -> "Enfraquece todos os inimigos (-1 ATQ) e causa 2 de dano ao Herói."
        }
    },
    passTierName = {
        when (it) {
            PassTier.GRATUIT -> "Trilha Grátis"
            PassTier.ELITE -> "Passe Elite"
            PassTier.LEGENDE -> "Passe Lenda"
        }
    },
    passTierDesc = {
        when (it) {
            PassTier.GRATUIT -> "Acesso às recompensas base da Temporada 1."
            PassTier.ELITE -> "Libera 12 recompensas Premium +15% XP de duelo."
            PassTier.LEGENDE -> "Tudo do Elite +420 XP +800 Fragmentos e +35% XP."
        }
    },
    heroPowerName = {
        when (it) {
            ElementType.FEU -> "Raio Ígneo"
            ElementType.GLACE -> "Égide Glacial"
            ElementType.TERRE -> "Seiva Vital"
            ElementType.OMBRE -> "Pacto Sombrio"
        }
    },
    heroPowerDesc = {
        when (it) {
            ElementType.FEU -> "Causa 2 de dano ao Herói inimigo."
            ElementType.GLACE -> "Concede +2 DEF a um aliado (ou +2 PV)."
            ElementType.TERRE -> "Restaura +3 PV ao seu Herói."
            ElementType.OMBRE -> "Compra 1 carta e causa 1 de dano."
        }
    },
    arenaName = {
        when (it) {
            ArenaTheme.COLISEUM -> "Coliseu Antigo"
            ArenaTheme.VOLCANO -> "Caldeira Vulcânica"
            ArenaTheme.GLACIER -> "Cidadela Glacial"
            ArenaTheme.FOREST -> "Santuário Esmeralda"
            ArenaTheme.ABYSS -> "Abismo Amaldiçoado"
        }
    },
    frameName = {
        when (it) {
            AvatarFrameStyle.SOLAR_CROWN -> "Coroa Solar"
            AvatarFrameStyle.FROST_HALO -> "Halo Glacial"
            AvatarFrameStyle.INFERNO_RING -> "Anel Infernal"
            AvatarFrameStyle.VOID_SIGIL -> "Selo do Vazio"
            AvatarFrameStyle.CURSED_THORN -> "Espinhos Modi"
        }
    },
    avatarPresetName = {
        when (it) {
            AvatarPreset.PYRO -> "Senhor Ígneo"
            AvatarPreset.CRYO -> "Imperatriz Cryo"
            AvatarPreset.TERRA -> "Guardião Jade"
            AvatarPreset.SHADOW -> "Lâmina Sombria"
            AvatarPreset.VALKYRIE -> "Valquíria Solar"
            AvatarPreset.CURSED -> "Lorde Modi"
        }
    },
    soundOnLabel = "Som ativo",
    soundOffLabel = "Mudo",
    replayIntroLabel = "Intro",
    notifPassTitle = "Recompensa do Game Pass pronta!",
    notifPassBody = { lvl -> "Nível $lvl desbloqueado! Resgate seus Fragmentos e cartas." },
    notifDuelTitle = "Duelo online pronto!",
    notifDuelBody = { opp, code -> "$opp entrou na sala $code. Sua vez!" },
    cardLevelOf50 = { "Nível $it/50" },
    evolutionStageLabel = { st -> "Evolução $st/3" },
    modiNoEvolutionLabel = "Carta Modi · Sem Evolução",
    evolutionRoadmapTitle = "Rota de 3 Evoluções",
    upgradeFiveLevelsCost = { target, cost -> "+5 Nv (Nv.$target · $cost ✦)" },
    playerLevelLabel = { "Domador Nv.$it" },
    playerGateBlocked = { nextGate, cur, reqCards, reqCardLvl -> "Bloqueado antes Nv.$nextGate: $cur/$reqCards cartas Nv.$reqCardLvl+" },
    playerGateReady = { nextGate, cur, reqCards, reqCardLvl -> "Meta Nv.$nextGate: $cur/$reqCards cartas Nv.$reqCardLvl+" },
    playerGuildUnlocked = "Guildas e Guias liberados (Nv.20+)",
    playerGuildLockedHint = "3 cartas Nv.10/20/30/40 para Nv.5/10/15/20",
    communityTitle = "COMUNIDADE E GUILDAS",
    communitySubtitle = "Encontre jogadores online e crie Guias e Guildas no Nível 20.",
    communitySearchTab = "Jogadores Online",
    communityGuidesTab = "Guildas e Guias (Nv.20)",
    searchPlayerHint = "Buscar jogador ou guilda...",
    searchNoPlayers = "Nenhum jogador online encontrado.",
    searchAllFilter = "Todos",
    searchLv20Filter = "Nível 20+",
    playerWinsLabel = { "$it V" },
    createGuideTitle = "Criar Guilda ou Guia",
    createGuildOption = "Guilda",
    createGuideOption = "Guia Estratégico",
    guideTitleLabel = "Título da Guilda ou Guia",
    guideContentLabel = "Estratégia, deck recomendado ou lema...",
    guidePublishBtn = "Publicar",
    guildMembersCount = { "$it membros" },
    joinBtn = "Entrar",
    leaveBtn = "Sair",
    lv20GateTitle = "Criação liberada no Nível 20",
    lv20GateBody = { lvl -> "Você está no Nível $lvl/20. Evolua 3 cartas ao Nv.10 (→ Nv.5), Nv.20 (→ Nv.10), Nv.30 (→ Nv.15) e Nv.40 (→ Nv.20)." },
    introSkip = "Pular",
    introNext = "Próximo",
    introStart = "Entrar na Arena",
    introSlide1Title = "BEM-VINDO AO APEX MONSTROS",
    introSlide1Body = "Colecione 36 monstros únicos (Normal, Rara, Épica, Lenda e Modi) com avatares físicos.",
    introSlide2Title = "3 EVOLUÇÕES POR CARTA (EXCETO MODI)",
    introSlide2Body = "Evolua nos níveis 10, 20 e 30 para ganhar novos nomes e bônus. Cartas Modi nunca evoluem.",
    introSlide3Title = "NÍVEL LIGADO ÀS CARTAS",
    introSlide3Body = "Alcance o Nível 5 com 3 cartas Nv.10, Nível 10 com 3 cartas Nv.20 e Nível 20 com 3 cartas Nv.40.",
    introSlide4Title = "BUSCA ONLINE, GUIAS E ALERTAS FCM",
    introSlide4Body = "Busque jogadores, receba alertas de Game Pass e duelos prontos, e crie Guildas no Nível 20.",
    wavePayTitle = "PAGAMENTO WAVE MOBILE MONEY",
    waveMerchantLabel = "Número Wave Beneficiário (Costa do Marfim)",
    waveCopyNumberBtn = "Copiar 0150604314",
    waveCopiedMsg = "Número Wave 0150604314 copiado!",
    waveOpenAppBtn = "Abrir App Wave para pagar",
    waveProtectedBadge = "Conta Wave protegida · Sem chave API no APK",
    waveSenderLabel = "Seu número Wave",
    waveTxRefLabel = "ID / Referência da transação Wave",
    waveSubmitConfirmBtn = "Enviar comprovante Wave",
    waveVerifyNowBtn = "Verificar status",
    waveOrdersTitle = "Meus pagamentos Wave (0150604314)",
    wavePendingBadge = "Aguardando verificação",
    waveVerifiedBadge = "Verificado e Desbloqueado",
    waveRejectedBadge = "Recusado · Verifique a referência",
    waveMerchantConsoleTitle = "Console Comerciante Wave (0150604314)",
    waveApproveBtn = "Aprovar",
    waveRejectBtn = "Recusar",
    waveNoPendingOrders = "Nenhum pagamento Wave pendente.",
    waveOfflineNotice = "Conecte sua conta Google e a internet para realizar um pagamento real via Wave para 0150604314.",
    waveInstructions = { amount, num -> "1. Envie exatamente $amount pelo Wave para $num.\n2. Informe seu número e o ID da transação do comprovante." },
    multiTabSearch = "Buscar Jogadores",
    multiTabRooms = "Salas e Códigos",
    multiQuickMatchBtn = "Partida Rápida (Online)",
    multiPlayerOnlineRoomTag = "Sala pronta · Entrar",
    grimoireSearchHint = "Buscar carta, habilidade...",
    navAdventure = "15 Cidades",
    adventureTitle = "AVENTURA ONLINE · 15 CIDADES",
    adventureWalkHint = "Toque no mapa ou use o joystick para caminhar e encontrar cartas selvagens.",
    adventureWorldMapBtn = "15 Cidades",
    adventureOnlineHere = { "$it online aqui" },
    adventureWildTag = "SELVAGEM",
    adventureWildEncounterTitle = "Carta Selvagem Encontrada!",
    adventureWildFightCapture = "Batalhar e Capturar",
    adventureBossLabel = "Campeão da Cidade",
    adventureBossChallengeBtn = "Desafiar Campeão",
    adventureChestLabel = "Baú de Fragmentos",
    adventureChestOpenBtn = "Abrir Baú",
    adventureChestOpened = "Baú coletado",
    adventureGuideLabel = "Sábio Local",
    adventureCityClearedBadge = "Conquistada",
    adventureCityLockedHint = { "Derrote o Campeão de $it" },
    adventureTravelBtn = "Viajar para cá",
    adventureChallengePlayerBtn = "Desafiar Online",
    battleAttacksHeader = "3 Ataques",
    battleAttackManaCost = { if (it == 0) "Grátis" else "$it Mana" },
    battleInspectCard = "Detalhes da carta",
    battleAttackInsufficientMana = { "Este ataque requer $it Mana." },
    cardThreeAttacksTitle = "3 Ataques do Monstro",
    characterCreatorTitle = "CRIAÇÃO DE PERSONAGEM 3D",
    characterBtnLabel = "Personagem",
    characterRandomizeBtn = "Aleatório",
    characterSkinLabel = "Tom de Pele",
    characterHairLabel = "Cabelo & Cor",
    characterOutfitLabel = "Armadura",
    characterWeaponLabel = "Arma",
    characterCapeLabel = "Capa Heroica",
    characterClassLabel = "Classe Elemental"
)

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.FR -> frenchStrings
    AppLanguage.EN -> englishStrings
    AppLanguage.ES -> spanishStrings
    AppLanguage.DE -> germanStrings
    AppLanguage.PT -> portugueseStrings
}

val LocalAppStrings = staticCompositionLocalOf { frenchStrings }
