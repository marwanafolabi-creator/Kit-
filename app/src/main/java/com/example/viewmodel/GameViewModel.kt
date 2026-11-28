package com.example.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffectsManager
import com.example.audio.SoundPrefs
import com.example.battle.BattleEngine
import com.example.battle.BattleMode
import com.example.battle.BattleState
import com.example.battle.BattleWinner
import com.example.data.DuelRoomDoc
import com.example.data.GameRepository
import com.example.data.MatchRewardSummary
import com.example.data.OfflineStore
import com.example.data.PlayerCosmeticPrefs
import com.example.data.PlayerCosmetics
import com.example.data.SeedCatalog
import com.example.data.UserProfileDoc
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.i18n.LanguagePrefs
import com.example.i18n.stringsFor
import com.example.model.AdventureCitySpec
import com.example.model.AdventureWorldCatalog
import com.example.model.CityId
import com.example.model.ElementType
import com.example.model.GamePassReward
import com.example.model.GuideKind
import com.example.model.GuildGuideInfo
import com.example.model.MatchRecord
import com.example.model.MonsterAbility
import com.example.model.MonsterCard
import com.example.model.OnlineCityPlayer
import com.example.model.PassTier
import com.example.model.PlayerLevelProgress
import com.example.model.PlayerProfile
import com.example.model.PublicPlayerInfo
import com.example.model.RewardType
import com.example.model.WaveCheckoutTarget
import com.example.model.WaveOrderInfo
import com.example.notifications.NotificationHelper
import com.example.payments.WavePaymentService
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class HomeDashboardData(
    val profile: PlayerProfile,
    val cards: List<MonsterCard>,
    val deck: List<MonsterCard>,
    val passRewards: List<GamePassReward>,
    val levelProgress: PlayerLevelProgress
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class GameViewModel(
    private val repository: GameRepository?,
    private val offlineStore: OfflineStore,
    appContext: Context,
    val currentUserId: String,
    val isOfflineMode: Boolean,
    initialDisplayName: String?
) : ViewModel() {

    private val context = appContext.applicationContext

    private val _cosmetics = MutableStateFlow(PlayerCosmeticPrefs.load(context))
    val cosmetics: StateFlow<PlayerCosmetics> = _cosmetics.asStateFlow()

    private val _soundEnabled = MutableStateFlow(SoundPrefs.isEnabled(context))
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    private val _offlineProfileFlow = MutableStateFlow(offlineStore.loadProfileDoc())
    private val _offlineMatchesFlow = MutableStateFlow(offlineStore.loadMatches())
    private val _offlineGuidesFlow = MutableStateFlow(offlineStore.loadOfflineGuides())

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _activeCloudDuelId = MutableStateFlow<String?>(null)
    val activeCloudDuelId: StateFlow<String?> = _activeCloudDuelId.asStateFlow()

    private val _battleState = MutableStateFlow<BattleState?>(null)
    val battleState: StateFlow<BattleState?> = _battleState.asStateFlow()

    private val _waveCheckoutBusy = MutableStateFlow(false)
    val waveCheckoutBusy: StateFlow<Boolean> = _waveCheckoutBusy.asStateFlow()

    private val _currentCityId = MutableStateFlow(CityId.SOLARA.id)
    val currentCityId: StateFlow<String> = _currentCityId.asStateFlow()

    private val _playerAdventurePos = MutableStateFlow(0.48f to 0.62f)
    val playerAdventurePos: StateFlow<Pair<Float, Float>> = _playerAdventurePos.asStateFlow()

    private val _adventureEmote = MutableStateFlow("")
    val adventureEmote: StateFlow<String> = _adventureEmote.asStateFlow()

    private var timerJob: Job? = null
    private var aiTurnJob: Job? = null
    private var emoteClearJob: Job? = null
    private var lastPresenceSyncMs: Long = 0L
    private var recordedDuelKeys = mutableSetOf<String>()
    private var currentMatchSessionKey: String = ""
    private var lastObservedPassLevel: Int? = null
    private var lastRoomStatusByDuelId = mutableMapOf<String, String>()
    private var lastSyncedPlayerSignature: String = ""
    private val fulfillingOrderIds = mutableSetOf<String>()

    init {
        SoundEffectsManager.init(context)
        NotificationHelper.ensureChannels(context)
        if (!isOfflineMode && repository != null) {
            viewModelScope.launch {
                repository.ensureUserInitialized(currentUserId, initialDisplayName)
                val cachedToken = NotificationHelper.getSavedToken(context)
                if (!cachedToken.isNullOrBlank()) {
                    repository.syncFcmToken(currentUserId, cachedToken)
                }
            }
        }
    }

    private fun currentStrings(): AppStrings = stringsFor(LanguagePrefs.load(context))

    private fun hydrateCards(profileDoc: UserProfileDoc): List<MonsterCard> {
        val unlockedSet = profileDoc.unlockedCardIds.toSet()
        val deckSet = profileDoc.deckCardIds.toSet()
        return SeedCatalog.allBaseCards.map { base ->
            val level = (profileDoc.cardLevels[base.id] ?: 1L).toInt().coerceIn(1, base.maxLevel)
            val isUnlocked = base.id in unlockedSet
            base.copy(
                unlocked = isUnlocked,
                inDeck = isUnlocked && base.id in deckSet,
                level = level,
                copies = if (isUnlocked) 1 else 0
            )
        }
    }

    private fun hydratePassRewards(profileDoc: UserProfileDoc): List<GamePassReward> {
        val freeSet = profileDoc.claimedFreeTiers.map { it.toInt() }.toSet()
        val premiumSet = profileDoc.claimedPremiumTiers.map { it.toInt() }.toSet()
        return SeedCatalog.baseGamePassRewards.map { reward ->
            reward.copy(
                freeClaimed = reward.tierLevel in freeSet,
                premiumClaimed = reward.tierLevel in premiumSet
            )
        }
    }

    val dashboardState: StateFlow<UiState<HomeDashboardData>> =
        (if (isOfflineMode || repository == null) {
            _offlineProfileFlow
        } else {
            repository.observeProfileDoc(currentUserId)
        })
            .map<UserProfileDoc, UiState<HomeDashboardData>> { doc ->
                val profile = doc.toDomainProfile()
                val cards = hydrateCards(doc)
                val deck = cards.filter { it.inDeck }
                val rewards = hydratePassRewards(doc)
                val levelProgress = profile.computeLevelProgress(cards)
                UiState.Success(HomeDashboardData(profile, cards, deck, rewards, levelProgress))
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing user profile", rootError)
                emit(UiState.Error(rootError.message ?: "Impossible de charger votre profil."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val matchHistoryState: StateFlow<UiState<List<MatchRecord>>> =
        (if (isOfflineMode || repository == null) {
            _offlineMatchesFlow
        } else {
            repository.observeMatchHistory(currentUserId)
        })
            .map<List<MatchRecord>, UiState<List<MatchRecord>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing match history", rootError)
                emit(UiState.Error(rootError.message ?: "Impossible de charger l'historique."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val waitingDuelsState: StateFlow<UiState<List<DuelRoomDoc>>> =
        (if (isOfflineMode || repository == null) {
            flowOf(emptyList())
        } else {
            repository.observeWaitingDuels()
        })
            .map<List<DuelRoomDoc>, UiState<List<DuelRoomDoc>>> { list ->
                UiState.Success(list.filter { it.hostUid != currentUserId })
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing waiting duels", rootError)
                emit(UiState.Error(rootError.message ?: "Impossible de charger les salons."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val publicPlayersState: StateFlow<UiState<List<PublicPlayerInfo>>> =
        (if (isOfflineMode || repository == null) {
            flowOf(emptyList())
        } else {
            repository.observePublicPlayers()
        })
            .map<List<PublicPlayerInfo>, UiState<List<PublicPlayerInfo>>> { list ->
                UiState.Success(list.filter { it.userId != currentUserId })
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing public players", rootError)
                emit(UiState.Error(rootError.message ?: "Impossible de charger la liste des joueurs."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val guildGuidesState: StateFlow<UiState<List<GuildGuideInfo>>> =
        (if (isOfflineMode || repository == null) {
            _offlineGuidesFlow
        } else {
            repository.observeGuildGuides()
        })
            .map<List<GuildGuideInfo>, UiState<List<GuildGuideInfo>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing guilds and guides", rootError)
                emit(UiState.Error(rootError.message ?: "Impossible de charger les guides et guildes."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val activeCloudRoom: StateFlow<DuelRoomDoc?> =
        _activeCloudDuelId
            .flatMapLatest { duelId ->
                if (isOfflineMode || repository == null || duelId.isNullOrBlank()) flowOf(null)
                else repository.observeDuelRoom(duelId).catch { emit(null) }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = null
            )

    val isMerchantAdmin: Boolean
        get() = !isOfflineMode && WavePaymentService.isMerchantAdmin(Firebase.auth.currentUser)

    val waveOrdersState: StateFlow<List<WaveOrderInfo>> =
        (if (isOfflineMode || repository == null) {
            flowOf(emptyList())
        } else {
            repository.observeWaveOrders(currentUserId).catch { emit(emptyList()) }
        })
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyList()
            )

    val pendingAdminWaveOrdersState: StateFlow<List<WaveOrderInfo>> =
        (if (isOfflineMode || repository == null || !isMerchantAdmin) {
            flowOf(emptyList())
        } else {
            repository.observeAllPendingWaveOrders().catch { emit(emptyList()) }
        })
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyList()
            )

    val onlineCityPlayersState: StateFlow<List<OnlineCityPlayer>> =
        _currentCityId
            .flatMapLatest { cityId ->
                if (isOfflineMode || repository == null) {
                    flowOf(emptyList())
                } else {
                    repository.observeCityPlayers(cityId)
                        .map { list -> list.filter { it.userId != currentUserId } }
                        .catch { emit(emptyList()) }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyList()
            )

    init {
        // Auto-fulfill any Wave order marked verified by Wave API / Merchant 0150604314
        if (!isOfflineMode && repository != null) {
            viewModelScope.launch {
                waveOrdersState.collect { orders ->
                    orders.filter { it.status == "verified" && !it.fulfilled }.forEach { order ->
                        if (fulfillingOrderIds.add(order.id)) {
                            repository.fulfillVerifiedOrder(currentUserId, order)
                                .onSuccess { msg ->
                                    if (msg.isNotBlank()) {
                                        SoundEffectsManager.playReward()
                                        showMessage(msg)
                                    }
                                }
                                .onFailure { fulfillingOrderIds.remove(order.id) }
                        }
                    }
                }
            }
        }

        // Observe dashboard for Game Pass tier notifications & public directory sync
        viewModelScope.launch {
            combine(dashboardState, cosmetics) { dash, cos -> dash to cos }
                .collect { (dash, cos) ->
                    if (dash is UiState.Success) {
                        val profile = dash.data.profile
                        val lvl = profile.currentPassLevel
                        val prev = lastObservedPassLevel
                        if (prev != null && lvl > prev) {
                            val s = currentStrings()
                            SoundEffectsManager.playReward()
                            NotificationHelper.notifyGamePassReward(
                                context = context,
                                title = s.notifPassTitle,
                                body = s.notifPassBody(lvl)
                            )
                        }
                        lastObservedPassLevel = lvl

                        if (!isOfflineMode && repository != null) {
                            val sig = "${profile.playerName}|${profile.avatarElement}|${cos.avatarPreset.id}|${cos.frameStyle}|${cos.titleTag}|${dash.data.levelProgress.currentLevel}|${profile.wins}|${profile.guildName}"
                            if (sig != lastSyncedPlayerSignature) {
                                lastSyncedPlayerSignature = sig
                                repository.syncPublicPlayer(
                                    userId = currentUserId,
                                    playerName = profile.playerName,
                                    avatarElement = profile.avatarElement,
                                    avatarId = cos.avatarPreset.id,
                                    frameStyle = cos.frameStyle,
                                    titleTag = cos.titleTag,
                                    playerLevel = dash.data.levelProgress.currentLevel,
                                    wins = profile.wins,
                                    guildName = profile.guildName
                                )
                            }
                        }
                    }
                }
        }

        if (!isOfflineMode && repository != null) {
            viewModelScope.launch {
                combine(activeCloudRoom, dashboardState) { room, dash ->
                    room to dash
                }.collect { (room, dash) ->
                    if (room != null) {
                        val prevStatus = lastRoomStatusByDuelId[room.id]
                        if (prevStatus == "waiting" && room.status == "active" && room.hostUid == currentUserId) {
                            val s = currentStrings()
                            SoundEffectsManager.playHeroPower()
                            NotificationHelper.notifyDuelReady(
                                context = context,
                                title = s.notifDuelTitle,
                                body = s.notifDuelBody(room.guestName.ifBlank { "Challenger" }, room.roomCode)
                            )
                        }
                        lastRoomStatusByDuelId[room.id] = room.status
                    }
                    if (room != null && room.status != "waiting" && dash is UiState.Success) {
                        val current = _battleState.value
                        val cos = _cosmetics.value
                        val updated = if (current == null || current.duelId != room.id) {
                            currentMatchSessionKey = "cloud_${room.id}"
                            BattleEngine.initCloudBattleFromRoom(
                                room = room,
                                myUid = currentUserId,
                                myDeck = dash.data.deck,
                                playerElement = dash.data.profile.avatarElement,
                                arenaTheme = cos.arenaTheme,
                                playerAvatarId = cos.avatarPreset.id,
                                playerFrame = cos.frameStyle
                            )
                        } else {
                            BattleEngine.syncFromCloudRoom(current, room, currentUserId)
                        }
                        _battleState.value = updated
                        if (updated.winner != BattleWinner.NONE) {
                            timerJob?.cancel()
                            if (updated.rewardSummary == null) {
                                finalizeMatchRewards(updated)
                            }
                        } else if (updated.isPlayerTurn && (current == null || !current.isPlayerTurn || current.duelId != room.id)) {
                            startTurnTimer()
                        }
                    }
                }
            }
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    private fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun toggleSound() {
        val next = !_soundEnabled.value
        _soundEnabled.value = next
        SoundEffectsManager.setSoundEnabled(context, next)
    }

    fun syncFcmToken(token: String) {
        NotificationHelper.saveTokenLocally(context, token)
        if (!isOfflineMode && repository != null) {
            viewModelScope.launch {
                repository.syncFcmToken(currentUserId, token)
            }
        }
    }

    fun updateCosmetics(newCosmetics: PlayerCosmetics) {
        SoundEffectsManager.playTap()
        _cosmetics.value = newCosmetics
        PlayerCosmeticPrefs.save(context, newCosmetics)
        showMessage("Avatar & Arène enregistrés !")
    }

    fun updateProfile(name: String, element: ElementType) {
        SoundEffectsManager.playTap()
        if (isOfflineMode || repository == null) {
            val trimmed = name.trim().take(20)
            if (trimmed.isEmpty()) {
                showMessage("Le nom ne peut pas être vide.")
                return
            }
            val updated = _offlineProfileFlow.value.copy(
                playerName = trimmed,
                avatarElement = element.name
            )
            offlineStore.saveProfileDoc(updated)
            _offlineProfileFlow.value = updated
            showMessage("Profil mis à jour !")
            return
        }
        viewModelScope.launch {
            repository.updatePlayerName(currentUserId, name, element)
                .onSuccess { showMessage("Profil mis à jour !") }
                .onFailure { showMessage(it.message ?: "Erreur lors de la mise à jour") }
        }
    }

    fun toggleCardInDeck(cardId: String) {
        SoundEffectsManager.playTap()
        if (isOfflineMode || repository == null) {
            val doc = _offlineProfileFlow.value
            if (cardId !in doc.unlockedCardIds) {
                showMessage("Débloquez cette carte d'abord")
                return
            }
            val deck = doc.deckCardIds.toMutableList()
            val added: Boolean
            if (cardId in deck) {
                if (deck.size <= 3) {
                    showMessage("Minimum 3 cartes requises dans le deck")
                    return
                }
                deck.remove(cardId)
                added = false
            } else {
                if (deck.size >= 6) {
                    showMessage("Votre deck est plein (6/6 cartes)")
                    return
                }
                deck.add(cardId)
                added = true
            }
            val updated = doc.copy(deckCardIds = deck)
            offlineStore.saveProfileDoc(updated)
            _offlineProfileFlow.value = updated
            showMessage(if (added) "Carte ajoutée au deck actif." else "Carte retirée du deck actif.")
            return
        }
        viewModelScope.launch {
            repository.toggleCardInDeck(currentUserId, cardId)
                .onSuccess { added ->
                    showMessage(if (added) "Carte ajoutée au deck actif." else "Carte retirée du deck actif.")
                }
                .onFailure { showMessage(it.message ?: "Action impossible") }
        }
    }

    fun unlockOrUpgradeCard(cardId: String, levelsToAdd: Int = 1) {
        if (isOfflineMode || repository == null) {
            val baseCard = SeedCatalog.cardById(cardId) ?: return
            val doc = _offlineProfileFlow.value
            val unlocked = doc.unlockedCardIds.toMutableList()
            val levels = doc.cardLevels.toMutableMap()
            val currentShards = doc.shards.toInt()
            if (cardId !in unlocked) {
                if (baseCard.isPaidTier) {
                    showMessage(currentStrings().waveOfflineNotice)
                    return
                }
                if (currentShards < baseCard.unlockCostShards) {
                    showMessage("Éclats insuffisants (${baseCard.unlockCostShards} requis)")
                    return
                }
                unlocked.add(cardId)
                levels[cardId] = 1L
                val updated = doc.copy(
                    shards = (currentShards - baseCard.unlockCostShards).toLong(),
                    unlockedCardIds = unlocked,
                    cardLevels = levels
                )
                offlineStore.saveProfileDoc(updated)
                _offlineProfileFlow.value = updated
                SoundEffectsManager.playReward()
                showMessage("${baseCard.name} rejoint votre Grimoire !")
            } else {
                val startLevel = (levels[cardId] ?: 1L).toInt().coerceIn(1, baseCard.maxLevel)
                if (startLevel >= baseCard.maxLevel) {
                    showMessage("${baseCard.displayName} est déjà au niveau maximum (${baseCard.maxLevel}).")
                    return
                }
                val targetLevel = (startLevel + levelsToAdd).coerceAtMost(baseCard.maxLevel)
                var totalCost = 0
                for (lvl in startLevel until targetLevel) {
                    totalCost += 15 + (lvl * 6)
                }
                if (currentShards < totalCost) {
                    showMessage("Éclats insuffisants ($totalCost requis)")
                    return
                }
                val prevStage = baseCard.copy(level = startLevel).evolutionStage
                val nextCard = baseCard.copy(level = targetLevel)
                val nextStage = nextCard.evolutionStage
                val didEvolve = baseCard.canEvolve && nextStage > prevStage

                levels[cardId] = targetLevel.toLong()
                val updated = doc.copy(
                    shards = (currentShards - totalCost).toLong(),
                    cardLevels = levels
                )
                offlineStore.saveProfileDoc(updated)
                _offlineProfileFlow.value = updated
                if (didEvolve) {
                    SoundEffectsManager.playEvolution()
                    showMessage("ÉVOLUTION ${nextStage}/3 : ${nextCard.displayName} (Nv.$targetLevel) !")
                } else {
                    SoundEffectsManager.playTap()
                    showMessage("${nextCard.displayName} passe au Niveau $targetLevel !")
                }
            }
            return
        }
        viewModelScope.launch {
            repository.unlockOrUpgradeCard(currentUserId, cardId, levelsToAdd)
                .onSuccess { res ->
                    if (res.evolved) SoundEffectsManager.playEvolution() else SoundEffectsManager.playReward()
                    showMessage(res.message)
                }
                .onFailure { showMessage(it.message ?: "Action impossible") }
        }
    }

    fun submitManualWavePayment(
        target: WaveCheckoutTarget,
        senderNumber: String,
        transactionRef: String
    ) {
        if (isOfflineMode || repository == null) {
            showMessage(currentStrings().waveOfflineNotice)
            return
        }
        val dash = (dashboardState.value as? UiState.Success)?.data ?: return
        if (!WavePaymentService.isValidWaveSenderNumber(senderNumber)) {
            showMessage("Saisissez votre numéro Wave valide (8 à 15 chiffres).")
            return
        }
        val cleanRef = WavePaymentService.sanitizeTransactionRef(transactionRef)
        if (!WavePaymentService.isValidTransactionRef(cleanRef)) {
            showMessage("Saisissez une référence / ID de transaction Wave valide (4 à 64 caractères).")
            return
        }
        if (_waveCheckoutBusy.value) return
        viewModelScope.launch {
            _waveCheckoutBusy.value = true
            try {
                repository.createPendingWaveOrder(
                    userId = currentUserId,
                    playerName = dash.profile.playerName,
                    target = target,
                    senderWaveNumber = senderNumber,
                    transactionRef = cleanRef
                ).onSuccess {
                    SoundEffectsManager.playTap()
                    showMessage("Preuve Wave ($cleanRef) envoyée pour validation vers le ${WavePaymentService.MERCHANT_WAVE_NUMBER}.")
                }.onFailure { err ->
                    showMessage(err.message ?: "Erreur d'enregistrement Wave")
                }
            } finally {
                _waveCheckoutBusy.value = false
            }
        }
    }

    fun verifyWaveOrderStatus(order: WaveOrderInfo) {
        if (isOfflineMode || repository == null) {
            showMessage(currentStrings().waveOfflineNotice)
            return
        }
        if (_waveCheckoutBusy.value) return
        viewModelScope.launch {
            _waveCheckoutBusy.value = true
            try {
                if (order.status == "verified" && !order.fulfilled) {
                    repository.fulfillVerifiedOrder(currentUserId, order)
                        .onSuccess { msg ->
                            if (msg.isNotBlank()) {
                                SoundEffectsManager.playReward()
                                showMessage(msg)
                            }
                        }
                        .onFailure { showMessage(it.message ?: "Validation impossible") }
                } else if (order.status == "rejected") {
                    showMessage("Paiement refusé pour ${order.itemTitle}. Vérifiez votre référence Wave.")
                } else {
                    showMessage("Paiement vers ${WavePaymentService.MERCHANT_WAVE_NUMBER} en attente de validation marchande (Réf: ${order.waveTransactionRef.ifBlank { order.id }}).")
                }
            } finally {
                _waveCheckoutBusy.value = false
            }
        }
    }

    fun adminApproveWaveOrder(order: WaveOrderInfo) {
        if (isOfflineMode || repository == null || !isMerchantAdmin) return
        viewModelScope.launch {
            repository.adminSetWaveOrderStatus(order.id, "verified")
                .onSuccess {
                    SoundEffectsManager.playReward()
                    showMessage("Commande ${order.itemTitle} (${order.amountFcfa} FCFA) validée !")
                }
                .onFailure { showMessage(it.message ?: "Erreur lors de la validation") }
        }
    }

    fun adminRejectWaveOrder(order: WaveOrderInfo) {
        if (isOfflineMode || repository == null || !isMerchantAdmin) return
        viewModelScope.launch {
            repository.adminSetWaveOrderStatus(order.id, "rejected")
                .onSuccess {
                    SoundEffectsManager.playTap()
                    showMessage("Commande ${order.itemTitle} refusée.")
                }
                .onFailure { showMessage(it.message ?: "Erreur lors du refus") }
        }
    }

    fun upgradeGamePass(tier: PassTier) {
        if (isOfflineMode || repository == null) {
            val doc = _offlineProfileFlow.value
            val currentTier = PassTier.safeValueOf(doc.passTier)
            if (tier.ordinal <= currentTier.ordinal) {
                showMessage("Vous possédez déjà ce palier ou supérieur.")
                return
            }
            val effectiveCost = if (currentTier == PassTier.ELITE && tier == PassTier.LEGENDE) {
                tier.costShards - PassTier.ELITE.costShards
            } else {
                tier.costShards
            }
            if (doc.shards < effectiveCost) {
                showMessage("Il vous faut $effectiveCost Éclats pour ${tier.labelFr}.")
                return
            }
            val bonusXp = if (tier == PassTier.LEGENDE) 420L else 0L
            val bonusShards = if (tier == PassTier.LEGENDE) 800L else 0L
            val updated = doc.copy(
                shards = doc.shards - effectiveCost + bonusShards,
                passTier = tier.name,
                xp = doc.xp + bonusXp
            )
            offlineStore.saveProfileDoc(updated)
            _offlineProfileFlow.value = updated
            SoundEffectsManager.playReward()
            showMessage("${tier.labelFr} activé avec succès !")
            return
        }
        viewModelScope.launch {
            repository.upgradeGamePass(currentUserId, tier)
                .onSuccess {
                    SoundEffectsManager.playReward()
                    showMessage(it)
                }
                .onFailure { showMessage(it.message ?: "Impossible d'activer le Game Pass") }
        }
    }

    fun claimPassReward(tierLevel: Int, isPremiumTrack: Boolean) {
        if (isOfflineMode || repository == null) {
            val reward = SeedCatalog.baseGamePassRewards.firstOrNull { it.tierLevel == tierLevel } ?: return
            val doc = _offlineProfileFlow.value
            val domain = doc.toDomainProfile()
            if (domain.xp < reward.xpRequired) {
                showMessage("Atteignez ${reward.xpRequired} XP pour ce palier.")
                return
            }
            if (isPremiumTrack && domain.passTier == PassTier.GRATUIT) {
                showMessage("Nécessite le Pass Élite ou Légende.")
                return
            }
            val claimedFree = doc.claimedFreeTiers.map { it.toInt() }.toMutableList()
            val claimedPremium = doc.claimedPremiumTiers.map { it.toInt() }.toMutableList()
            if ((isPremiumTrack && tierLevel in claimedPremium) || (!isPremiumTrack && tierLevel in claimedFree)) {
                showMessage("Récompense déjà réclamée.")
                return
            }
            var newShards = doc.shards
            val unlocked = doc.unlockedCardIds.toMutableList()
            val levels = doc.cardLevels.toMutableMap()
            val rewardType = if (isPremiumTrack) reward.premiumType else reward.freeType
            val shardsToAdd = if (isPremiumTrack) reward.premiumShards else reward.freeShards
            val cardIdToGrant = if (isPremiumTrack) reward.premiumCardId else reward.freeCardId
            val title = if (isPremiumTrack) reward.premiumTitle else reward.freeTitle

            if (rewardType == RewardType.SHARDS && shardsToAdd > 0) {
                newShards += shardsToAdd
            } else if (rewardType == RewardType.CARD && cardIdToGrant != null) {
                if (cardIdToGrant !in unlocked) {
                    unlocked.add(cardIdToGrant)
                    levels[cardIdToGrant] = 1L
                } else {
                    newShards += 100L
                }
            }
            if (isPremiumTrack) claimedPremium.add(tierLevel) else claimedFree.add(tierLevel)
            val updated = doc.copy(
                shards = newShards,
                unlockedCardIds = unlocked,
                cardLevels = levels,
                claimedFreeTiers = claimedFree.map { it.toLong() },
                claimedPremiumTiers = claimedPremium.map { it.toLong() }
            )
            offlineStore.saveProfileDoc(updated)
            _offlineProfileFlow.value = updated
            SoundEffectsManager.playReward()
            showMessage("Récompense obtenue : $title !")
            return
        }
        viewModelScope.launch {
            repository.claimPassReward(currentUserId, tierLevel, isPremiumTrack)
                .onSuccess {
                    SoundEffectsManager.playReward()
                    showMessage(it)
                }
                .onFailure { showMessage(it.message ?: "Récompense verrouillée") }
        }
    }

    // --- Level 20 Guilds & Strategy Guides ---

    fun createGuildGuide(kind: GuideKind, title: String, element: ElementType, content: String) {
        val dash = (dashboardState.value as? UiState.Success)?.data ?: return
        val level = dash.levelProgress.currentLevel
        if (level < 20) {
            showMessage(currentStrings().lv20GateBody(level))
            return
        }
        if (isOfflineMode || repository == null) {
            val safeTitle = title.trim().take(48)
            val safeContent = content.trim().take(500)
            if (safeTitle.length < 2 || safeContent.length < 4) {
                showMessage("Titre ou contenu trop court.")
                return
            }
            val newGuide = GuildGuideInfo(
                id = "local_${System.currentTimeMillis()}",
                authorUid = currentUserId,
                authorName = dash.profile.playerName,
                authorLevel = level,
                kind = kind,
                title = safeTitle,
                element = element,
                content = safeContent,
                memberUids = listOf(currentUserId)
            )
            val updatedList = listOf(newGuide) + _offlineGuidesFlow.value
            offlineStore.saveOfflineGuides(updatedList)
            _offlineGuidesFlow.value = updatedList
            if (kind == GuideKind.GUILDE) {
                val updatedDoc = _offlineProfileFlow.value.copy(guildName = safeTitle.take(40))
                offlineStore.saveProfileDoc(updatedDoc)
                _offlineProfileFlow.value = updatedDoc
            }
            SoundEffectsManager.playReward()
            showMessage("$safeTitle publié !")
            return
        }
        viewModelScope.launch {
            repository.createGuildGuide(
                authorUid = currentUserId,
                authorName = dash.profile.playerName,
                authorLevel = level,
                kind = kind,
                title = title,
                element = element,
                content = content
            ).onSuccess {
                SoundEffectsManager.playReward()
                showMessage("${title.trim()} publié !")
            }.onFailure {
                showMessage(it.message ?: "Publication impossible")
            }
        }
    }

    fun toggleJoinGuide(guide: GuildGuideInfo) {
        if (isOfflineMode || repository == null) {
            val list = _offlineGuidesFlow.value.map { item ->
                if (item.id != guide.id) item
                else {
                    val members = item.memberUids.toMutableList()
                    if (currentUserId in members) members.remove(currentUserId) else members.add(currentUserId)
                    item.copy(memberUids = members)
                }
            }
            offlineStore.saveOfflineGuides(list)
            _offlineGuidesFlow.value = list
            SoundEffectsManager.playTap()
            return
        }
        viewModelScope.launch {
            repository.toggleJoinGuide(
                guideId = guide.id,
                userId = currentUserId,
                guideTitle = guide.title,
                isGuild = guide.kind == GuideKind.GUILDE
            ).onSuccess { joined ->
                SoundEffectsManager.playTap()
                showMessage(if (joined) "Rejoint : ${guide.title}" else "Quitté : ${guide.title}")
            }.onFailure {
                showMessage(it.message ?: "Action impossible")
            }
        }
    }

    // --- Battle & Multiplayer Controls ---

    fun startAiBattle() {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val cos = _cosmetics.value
        _activeCloudDuelId.value = null
        currentMatchSessionKey = "ai_${System.currentTimeMillis()}"
        SoundEffectsManager.playSummon()
        val battle = BattleEngine.createAiBattle(
            playerName = data.profile.playerName,
            playerDeck = data.deck,
            playerElement = data.profile.avatarElement,
            arenaTheme = cos.arenaTheme,
            playerAvatarId = cos.avatarPreset.id,
            playerFrame = cos.frameStyle
        )
        _battleState.value = battle
        startTurnTimer()
    }

    fun quickMatchOnline() {
        if (isOfflineMode || repository == null) {
            showMessage("Connexion Google requise pour le multijoueur.")
            return
        }
        val openRooms = (waitingDuelsState.value as? UiState.Success)?.data.orEmpty()
        val firstAvailable = openRooms.firstOrNull { it.hostUid != currentUserId && it.status == "waiting" }
        if (firstAvailable != null) {
            joinCloudDuel(firstAvailable.id)
        } else {
            hostCloudDuel()
        }
    }

    fun challengeOnlinePlayer(target: PublicPlayerInfo) {
        if (isOfflineMode || repository == null) {
            showMessage("Connexion Google requise pour le multijoueur.")
            return
        }
        val openRooms = (waitingDuelsState.value as? UiState.Success)?.data.orEmpty()
        val targetRoom = openRooms.firstOrNull { it.hostUid == target.userId && it.status == "waiting" }
        if (targetRoom != null) {
            joinCloudDuel(targetRoom.id)
        } else {
            hostCloudDuel(target.playerName)
        }
    }

    // --- 7-City Online Adventure Controls ---

    fun enterAdventureCity(cityId: String) {
        val dash = (dashboardState.value as? UiState.Success)?.data ?: return
        val targetCity = AdventureWorldCatalog.cityById(cityId)
        val unlocked = AdventureWorldCatalog.isCityUnlocked(
            targetCity.cityId,
            dash.profile.clearedCities.toSet()
        )
        if (!unlocked) {
            val prevName = targetCity.previousCityId?.let { AdventureWorldCatalog.cityById(it.id).name } ?: ""
            showMessage("Vainquez d'abord le Champion de $prevName pour débloquer ${targetCity.name} !")
            return
        }
        SoundEffectsManager.playTap()
        _currentCityId.value = targetCity.cityId.id
        _playerAdventurePos.value = 0.48f to 0.62f
        pushAdventurePresence(force = true)
    }

    fun movePlayerInCity(targetX: Float, targetY: Float) {
        val clampedX = targetX.coerceIn(0.06f, 0.94f)
        val clampedY = targetY.coerceIn(0.08f, 0.90f)
        _playerAdventurePos.value = clampedX to clampedY
        pushAdventurePresence(force = false)
    }

    fun sendAdventureEmote(emote: String) {
        SoundEffectsManager.playTap()
        _adventureEmote.value = emote.take(16)
        pushAdventurePresence(force = true)
        emoteClearJob?.cancel()
        emoteClearJob = viewModelScope.launch {
            delay(4000L)
            _adventureEmote.value = ""
            pushAdventurePresence(force = true)
        }
    }

    fun pushAdventurePresence(force: Boolean = false) {
        if (isOfflineMode || repository == null) return
        val dash = (dashboardState.value as? UiState.Success)?.data ?: return
        val now = System.currentTimeMillis()
        if (!force && now - lastPresenceSyncMs < 1100L) return
        lastPresenceSyncMs = now
        val cos = _cosmetics.value
        val pos = _playerAdventurePos.value
        val cityId = _currentCityId.value
        val emote = _adventureEmote.value
        viewModelScope.launch {
            repository.syncAdventurePresence(
                userId = currentUserId,
                playerName = dash.profile.playerName,
                cityId = cityId,
                posX = pos.first,
                posY = pos.second,
                avatarId = cos.avatarPreset.id,
                frameStyle = cos.frameStyle,
                avatarElement = dash.profile.avatarElement,
                playerLevel = dash.levelProgress.currentLevel,
                emote = emote
            )
        }
    }

    fun collectCurrentCityChest() {
        val dash = (dashboardState.value as? UiState.Success)?.data ?: return
        val city = AdventureWorldCatalog.cityById(_currentCityId.value)
        if (city.cityId.id in dash.profile.collectedChestCities) {
            showMessage("Coffre de ${city.name} déjà récupéré !")
            return
        }
        SoundEffectsManager.playReward()
        if (isOfflineMode || repository == null) {
            val doc = _offlineProfileFlow.value
            val updated = doc.copy(
                shards = doc.shards + city.chestShards,
                collectedChestCities = (doc.collectedChestCities + city.cityId.id).distinct()
            )
            offlineStore.saveProfileDoc(updated)
            _offlineProfileFlow.value = updated
            showMessage("Coffre de ${city.name} ouvert : +${city.chestShards} ✦ !")
            return
        }
        viewModelScope.launch {
            repository.collectCityChest(currentUserId, city)
                .onSuccess { showMessage(it) }
                .onFailure { showMessage(it.message ?: "Erreur coffre") }
        }
    }

    fun startWildCardBattle(wildCard: MonsterCard) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val city = AdventureWorldCatalog.cityById(_currentCityId.value)
        val cos = _cosmetics.value
        _activeCloudDuelId.value = null
        currentMatchSessionKey = "adv_wild_${city.cityId.id}_${wildCard.id}_${System.currentTimeMillis()}"
        SoundEffectsManager.playSummon()
        val battle = BattleEngine.createAdventureBattle(
            playerName = data.profile.playerName,
            playerDeck = data.deck,
            playerElement = data.profile.avatarElement,
            playerAvatarId = cos.avatarPreset.id,
            playerFrame = cos.frameStyle,
            city = city,
            wildCard = wildCard
        )
        _battleState.value = battle
        startTurnTimer()
    }

    fun startCityBossBattle(city: AdventureCitySpec) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val cos = _cosmetics.value
        _activeCloudDuelId.value = null
        currentMatchSessionKey = "adv_boss_${city.cityId.id}_${System.currentTimeMillis()}"
        SoundEffectsManager.playSummon()
        val battle = BattleEngine.createAdventureBattle(
            playerName = data.profile.playerName,
            playerDeck = data.deck,
            playerElement = data.profile.avatarElement,
            playerAvatarId = cos.avatarPreset.id,
            playerFrame = cos.frameStyle,
            city = city,
            wildCard = null
        )
        _battleState.value = battle
        startTurnTimer()
    }

    fun challengeCityOnlinePlayer(target: OnlineCityPlayer) {
        challengeOnlinePlayer(
            PublicPlayerInfo(
                userId = target.userId,
                playerName = target.playerName,
                avatarElement = target.avatarElement,
                avatarId = target.avatarId,
                frameStyle = target.frameStyle,
                titleTag = AdventureWorldCatalog.cityById(target.cityId).name,
                playerLevel = target.playerLevel,
                wins = 0,
                guildName = ""
            )
        )
    }

    fun hostCloudDuel(targetPlayerName: String? = null) {
        if (isOfflineMode || repository == null) {
            showMessage("Connexion Google requise pour le multijoueur.")
            return
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        SoundEffectsManager.playTap()
        viewModelScope.launch {
            val deckIds = data.deck.map { it.id }
            repository.createDuelRoom(data.profile.playerName, deckIds)
                .onSuccess { room ->
                    _activeCloudDuelId.value = room.id
                    if (!targetPlayerName.isNullOrBlank()) {
                        showMessage("Défi prêt pour $targetPlayerName · Code ${room.roomCode}")
                    } else {
                        showMessage("Salon ${room.roomCode} · 1/2")
                    }
                }
                .onFailure { showMessage(it.message ?: "Error") }
        }
    }

    fun joinCloudDuel(codeOrId: String) {
        if (isOfflineMode || repository == null) {
            showMessage("Connexion Google requise pour le multijoueur.")
            return
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        if (codeOrId.isBlank()) {
            showMessage("Code AM-XXXX")
            return
        }
        SoundEffectsManager.playTap()
        viewModelScope.launch {
            val deckIds = data.deck.map { it.id }
            repository.joinDuelRoomByCodeOrId(codeOrId, data.profile.playerName, deckIds)
                .onSuccess { room ->
                    _activeCloudDuelId.value = room.id
                }
                .onFailure { showMessage(it.message ?: "Error") }
        }
    }

    fun cancelWaitingCloudDuel() {
        val duelId = _activeCloudDuelId.value ?: return
        if (isOfflineMode || repository == null) {
            _activeCloudDuelId.value = null
            return
        }
        viewModelScope.launch {
            repository.cancelWaitingDuel(duelId)
            _activeCloudDuelId.value = null
        }
    }

    fun selectHandCard(index: Int, strings: AppStrings = stringsFor(AppLanguage.FR)) {
        val current = _battleState.value ?: return
        if (!current.isPlayerTurn || current.winner != BattleWinner.NONE) return
        val card = current.player.hand.getOrNull(index) ?: return
        if (current.player.mana < card.manaCost) {
            showMessage(strings.battleInsufficientMana(card.manaCost))
            return
        }
        SoundEffectsManager.playTap()
        val toggled = if (current.selectedHandIndex == index) null else index
        _battleState.value = current.copy(
            selectedHandIndex = toggled,
            selectedPlayerSlot = null,
            selectedAttackIndex = 0
        )
    }

    fun selectBoardAttack(attackIndex: Int, strings: AppStrings = stringsFor(AppLanguage.FR)) {
        val current = _battleState.value ?: return
        if (!current.isPlayerTurn || current.winner != BattleWinner.NONE) return
        val slot = current.selectedPlayerSlot ?: return
        val monster = current.player.board[slot] ?: return
        val chosen = monster.attacks.getOrNull(attackIndex) ?: return
        if (current.player.mana < chosen.manaCost) {
            showMessage(strings.battleAttackInsufficientMana(chosen.manaCost))
            return
        }
        SoundEffectsManager.playTap()
        _battleState.value = current.copy(selectedAttackIndex = attackIndex)
    }

    fun onPlayerSlotClicked(slotIndex: Int, strings: AppStrings = stringsFor(AppLanguage.FR)) {
        val current = _battleState.value ?: return
        if (!current.isPlayerTurn || current.winner != BattleWinner.NONE) return

        val selectedHand = current.selectedHandIndex
        if (selectedHand != null && current.player.board[slotIndex] == null) {
            val result = BattleEngine.summonMonster(current, isPlayerActor = true, handIndex = selectedHand, targetSlot = slotIndex)
                ?: return
            SoundEffectsManager.playSummon()
            applyLocalOrCloudState(result.first, result.second)
            return
        }

        val monster = current.player.board[slotIndex]
        if (monster != null && monster.canAttack && !monster.frozen) {
            SoundEffectsManager.playTap()
            val toggled = if (current.selectedPlayerSlot == slotIndex) null else slotIndex
            _battleState.value = current.copy(
                selectedPlayerSlot = toggled,
                selectedHandIndex = null,
                selectedAttackIndex = 0
            )
        } else if (monster != null) {
            showMessage(strings.battleExhaustedWarning(monster.name))
        }
    }

    fun onOpponentSlotClicked(slotIndex: Int, strings: AppStrings = stringsFor(AppLanguage.FR)) {
        val current = _battleState.value ?: return
        if (!current.isPlayerTurn || current.winner != BattleWinner.NONE) return
        val attackerSlot = current.selectedPlayerSlot ?: return
        val attacker = current.player.board[attackerSlot] ?: return
        if (current.opponent.board[slotIndex] == null) return

        val chosenAttack = attacker.attacks.getOrElse(current.selectedAttackIndex) { attacker.attacks.first() }
        if (current.player.mana < chosenAttack.manaCost) {
            showMessage(strings.battleAttackInsufficientMana(chosenAttack.manaCost))
            return
        }

        val hasGuard = BattleEngine.hasGuardOnBoard(current.opponent)
        val targetMonster = current.opponent.board[slotIndex]
        if (hasGuard && targetMonster?.ability != MonsterAbility.BOUCLIER) {
            showMessage(strings.battleGuardSlotWarning)
            return
        }

        val result = BattleEngine.attackTarget(
            current,
            isPlayerActor = true,
            attackerSlot = attackerSlot,
            defenderSlot = slotIndex,
            attackIndex = current.selectedAttackIndex
        ) ?: return
        SoundEffectsManager.playElementalAttack(attacker.element, chosenAttack.effectKind)
        applyLocalOrCloudState(result.first, result.second)
    }

    fun onOpponentHeroClicked(strings: AppStrings = stringsFor(AppLanguage.FR)) {
        val current = _battleState.value ?: return
        if (!current.isPlayerTurn || current.winner != BattleWinner.NONE) return
        val attackerSlot = current.selectedPlayerSlot ?: return
        val attacker = current.player.board[attackerSlot] ?: return

        val chosenAttack = attacker.attacks.getOrElse(current.selectedAttackIndex) { attacker.attacks.first() }
        if (current.player.mana < chosenAttack.manaCost) {
            showMessage(strings.battleAttackInsufficientMana(chosenAttack.manaCost))
            return
        }

        if (BattleEngine.hasGuardOnBoard(current.opponent)) {
            showMessage(strings.battleGuardWarning)
            return
        }

        val result = BattleEngine.attackTarget(
            current,
            isPlayerActor = true,
            attackerSlot = attackerSlot,
            defenderSlot = null,
            attackIndex = current.selectedAttackIndex
        ) ?: return
        SoundEffectsManager.playElementalAttack(attacker.element, chosenAttack.effectKind)
        applyLocalOrCloudState(result.first, result.second)
    }

    fun activateHeroPower(strings: AppStrings = stringsFor(AppLanguage.FR)) {
        val current = _battleState.value ?: return
        if (!current.isPlayerTurn || current.winner != BattleWinner.NONE || current.heroPowerUsed) return
        if (current.player.mana < 2) {
            showMessage(strings.battleHeroPowerCostWarning)
            return
        }
        val result = BattleEngine.useHeroPower(current, current.playerElement) ?: return
        SoundEffectsManager.playHeroPower()
        applyLocalOrCloudState(result.first, result.second)
    }

    fun endPlayerTurn() {
        val current = _battleState.value ?: return
        if (!current.isPlayerTurn || current.winner != BattleWinner.NONE) return
        SoundEffectsManager.playTap()
        val next = BattleEngine.endTurn(current)
        if (next.mode == BattleMode.CLOUD_MULTIPLAYER) {
            pushCloudUpdate(next, "T${next.turnNumber} · ${next.opponent.name}")
        } else {
            _battleState.value = next
            runAiTurnWithDelay()
        }
    }

    fun sendEmote(emote: String) {
        SoundEffectsManager.playTap()
        val current = _battleState.value ?: return
        if (current.mode == BattleMode.CLOUD_MULTIPLAYER && current.duelId != null && repository != null) {
            viewModelScope.launch {
                repository.updateDuelState(
                    current.duelId,
                    mapOf(
                        "lastEmote" to emote.take(40),
                        "lastEmoteSenderUid" to currentUserId
                    )
                )
            }
        } else {
            _battleState.value = current.copy(latestEmote = "Vous : $emote")
        }
    }

    fun surrenderBattle() {
        val current = _battleState.value ?: return
        if (current.winner != BattleWinner.NONE) return
        val surrendered = current.copy(
            winner = BattleWinner.OPPONENT,
            combatLog = (listOf("${current.player.name} abandonne le duel.") + current.combatLog).take(6)
        )
        if (surrendered.mode == BattleMode.CLOUD_MULTIPLAYER && surrendered.duelId != null && repository != null) {
            viewModelScope.launch {
                repository.updateDuelState(
                    surrendered.duelId,
                    mapOf(
                        "status" to "finished",
                        "winnerUid" to surrendered.opponent.uid,
                        "lastActionLog" to "${surrendered.player.name} abandonne le duel."
                    )
                )
            }
        }
        _battleState.value = surrendered
        finalizeMatchRewards(surrendered)
    }

    fun exitBattle() {
        timerJob?.cancel()
        aiTurnJob?.cancel()
        _battleState.value = null
        _activeCloudDuelId.value = null
    }

    private fun applyLocalOrCloudState(next: BattleState, logMsg: String) {
        _battleState.value = next
        if (next.mode == BattleMode.CLOUD_MULTIPLAYER) {
            pushCloudUpdate(next, logMsg)
        }
        if (next.winner != BattleWinner.NONE) {
            timerJob?.cancel()
            finalizeMatchRewards(next)
        }
    }

    private fun pushCloudUpdate(state: BattleState, logMsg: String) {
        val repo = repository ?: return
        val duelId = state.duelId ?: return
        val isHost = state.isHostInCloud
        val hostBoardMaps = BattleEngine.boardToSlotMaps(if (isHost) state.player.board else state.opponent.board)
        val guestBoardMaps = BattleEngine.boardToSlotMaps(if (isHost) state.opponent.board else state.player.board)

        val hostHp = if (isHost) state.player.hp else state.opponent.hp
        val guestHp = if (isHost) state.opponent.hp else state.player.hp
        val hostMana = if (isHost) state.player.mana else state.opponent.mana
        val guestMana = if (isHost) state.opponent.mana else state.player.mana
        val hostMaxMana = if (isHost) state.player.maxMana else state.opponent.maxMana
        val guestMaxMana = if (isHost) state.opponent.maxMana else state.player.maxMana

        val nextTurnUid = if (state.isPlayerTurn) state.player.uid else state.opponent.uid
        val status = if (state.winner != BattleWinner.NONE) "finished" else "active"
        val winnerUid = when (state.winner) {
            BattleWinner.PLAYER -> state.player.uid
            BattleWinner.OPPONENT -> state.opponent.uid
            BattleWinner.NONE -> ""
        }

        viewModelScope.launch {
            repo.updateDuelState(
                duelId,
                mapOf(
                    "hostHp" to hostHp.toLong(),
                    "guestHp" to guestHp.toLong(),
                    "hostMana" to hostMana.toLong(),
                    "guestMana" to guestMana.toLong(),
                    "hostMaxMana" to hostMaxMana.toLong(),
                    "guestMaxMana" to guestMaxMana.toLong(),
                    "hostBoard" to hostBoardMaps,
                    "guestBoard" to guestBoardMaps,
                    "turnUid" to nextTurnUid,
                    "turnNumber" to state.turnNumber.toLong(),
                    "status" to status,
                    "winnerUid" to winnerUid,
                    "lastActionLog" to logMsg.take(150)
                )
            )
        }
    }

    private fun runAiTurnWithDelay() {
        aiTurnJob?.cancel()
        aiTurnJob = viewModelScope.launch {
            delay(850L)
            val current = _battleState.value ?: return@launch
            if (current.isPlayerTurn || current.winner != BattleWinner.NONE) return@launch
            val afterAi = BattleEngine.runAiTurnStep(current)
            afterAi.attackVfxList.lastOrNull()?.let { vfx ->
                SoundEffectsManager.playElementalAttack(vfx.element, vfx.effectKind)
            }
            _battleState.value = afterAi
            if (afterAi.winner != BattleWinner.NONE) {
                timerJob?.cancel()
                finalizeMatchRewards(afterAi)
            } else {
                startTurnTimer()
            }
        }
    }

    private fun startTurnTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _battleState.value ?: break
                if (current.winner != BattleWinner.NONE) break
                if (!current.isPlayerTurn) continue
                val nextSeconds = current.turnSecondsRemaining - 1
                if (nextSeconds <= 0) {
                    endPlayerTurn()
                } else {
                    _battleState.value = current.copy(turnSecondsRemaining = nextSeconds)
                }
            }
        }
    }

    private fun finalizeMatchRewards(finished: BattleState) {
        val key = currentMatchSessionKey.ifBlank { "${finished.mode}_${finished.turnNumber}" }
        if (!recordedDuelKeys.add(key)) return
        val won = finished.winner == BattleWinner.PLAYER
        if (won) SoundEffectsManager.playVictory() else SoundEffectsManager.playDefeat()

        val isMultiplayer = finished.mode == BattleMode.CLOUD_MULTIPLAYER
        val arenaLabel = finished.arenaTheme.name.lowercase().replaceFirstChar { it.uppercase() }
        val modeLabel = when {
            isMultiplayer -> "Cloud · $arenaLabel"
            isOfflineMode -> "Solo · $arenaLabel"
            else -> "IA · $arenaLabel"
        }

        if (isOfflineMode || repository == null) {
            val doc = _offlineProfileFlow.value
            val domain = doc.toDomainProfile()
            val passTier = domain.passTier
            val baseXp = if (won) 140 else 65
            val earnedXp = (baseXp * passTier.xpMultiplier).toInt()
            val earnedShards = if (won) 95 else 40
            val newStreak = if (won) doc.winStreak + 1 else 0L
            var newXp = doc.xp + earnedXp
            var newShards = doc.shards + earnedShards
            val unlocked = doc.unlockedCardIds.toMutableList()
            val levels = doc.cardLevels.toMutableMap()
            val cleared = doc.clearedCities.toMutableList()
            var adventureNote = ""

            if (won && finished.adventureEncounterKind == "WILD" && finished.adventureTargetCardId.isNotBlank()) {
                val base = SeedCatalog.cardById(finished.adventureTargetCardId)
                if (base != null && !base.isPaidTier && base.id !in unlocked) {
                    unlocked.add(base.id)
                    levels[base.id] = 1L
                    adventureNote = "Carte sauvage capturée : ${base.name} !"
                } else if (base != null) {
                    newShards += 45L
                    adventureNote = "Prime sauvage ${base.name} : +45 ✦ !"
                }
            } else if (won && finished.adventureEncounterKind == "BOSS" && finished.adventureCityId.isNotBlank()) {
                val city = AdventureWorldCatalog.cityById(finished.adventureCityId)
                if (city.cityId.id !in cleared) {
                    cleared.add(city.cityId.id)
                    newShards += city.bossRewardShards
                    newXp += city.bossRewardXp
                    adventureNote = "${city.name} conquise ! +${city.bossRewardShards} ✦ & +${city.bossRewardXp} XP !"
                } else {
                    newShards += 50L
                    adventureNote = "Champion de ${city.name} vaincu : +50 ✦ !"
                }
            }

            val updatedDoc = doc.copy(
                xp = newXp,
                shards = newShards,
                wins = doc.wins + if (won) 1L else 0L,
                matchesPlayed = doc.matchesPlayed + 1L,
                winStreak = newStreak,
                unlockedCardIds = unlocked.distinct(),
                cardLevels = levels,
                clearedCities = cleared.distinct()
            )
            offlineStore.saveProfileDoc(updatedDoc)
            _offlineProfileFlow.value = updatedDoc

            val record = MatchRecord(
                id = System.currentTimeMillis(),
                opponentName = finished.opponent.name,
                modeLabel = modeLabel,
                won = won,
                xpEarned = earnedXp,
                shardsEarned = earnedShards,
                turns = finished.turnNumber,
                timestamp = System.currentTimeMillis()
            )
            offlineStore.appendMatch(record)
            _offlineMatchesFlow.value = offlineStore.loadMatches()

            val newLevel = domain.copy(xp = newXp.toInt()).currentPassLevel
            val summary = MatchRewardSummary(
                won = won,
                xpEarned = earnedXp,
                shardsEarned = earnedShards,
                previousLevel = domain.currentPassLevel,
                newLevel = newLevel
            )
            _battleState.value = _battleState.value?.copy(
                rewardSummary = summary,
                adventureRewardNote = adventureNote
            )
            if (adventureNote.isNotBlank()) showMessage(adventureNote)
            return
        }

        viewModelScope.launch {
            var adventureNote = ""
            if (won && finished.adventureEncounterKind.isNotBlank()) {
                repository.recordAdventureVictory(
                    userId = currentUserId,
                    cityId = finished.adventureCityId,
                    encounterKind = finished.adventureEncounterKind,
                    targetCardId = finished.adventureTargetCardId
                ).onSuccess { note ->
                    adventureNote = note
                    if (note.isNotBlank()) showMessage(note)
                }
            }
            repository.recordMatchResult(
                userId = currentUserId,
                opponentName = finished.opponent.name,
                modeLabel = modeLabel,
                won = won,
                turns = finished.turnNumber,
                isMultiplayer = isMultiplayer
            ).onSuccess { summary ->
                _battleState.value = _battleState.value?.copy(
                    rewardSummary = summary,
                    adventureRewardNote = adventureNote
                )
            }
        }
    }

    private companion object {
        const val TAG = "GameViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
