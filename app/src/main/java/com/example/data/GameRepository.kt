package com.example.data

import com.example.model.AdventureCitySpec
import com.example.model.AvatarFrameStyle
import com.example.model.ElementType
import com.example.model.GamePassReward
import com.example.model.GuideKind
import com.example.model.GuildGuideInfo
import com.example.model.MatchRecord
import com.example.model.MonsterCard
import com.example.model.OnlineCityPlayer
import com.example.model.PassTier
import com.example.model.PublicPlayerInfo
import com.example.model.RewardType
import com.example.model.WaveCheckoutTarget
import com.example.model.WaveOrderInfo
import com.example.model.WaveOrderKind
import com.example.payments.WavePaymentService
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

data class MatchRewardSummary(
    val won: Boolean,
    val xpEarned: Int,
    val shardsEarned: Int,
    val previousLevel: Int,
    val newLevel: Int
)

data class CardActionResult(
    val message: String,
    val evolved: Boolean
)

class GameRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Connexion Google requise pour accéder à Firestore.")
    }

    suspend fun ensureUserInitialized(userId: String, displayName: String?): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Session utilisateur modifiée." }
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = (displayName?.trim()?.take(20)).orEmpty().ifBlank { "Dompteur Nova" }
                val payload = mapOf(
                    "userId" to uid,
                    "playerName" to safeName,
                    "avatarElement" to ElementType.FEU.name,
                    "xp" to 120L,
                    "shards" to 320L,
                    "passTier" to PassTier.GRATUIT.name,
                    "wins" to 0L,
                    "matchesPlayed" to 0L,
                    "winStreak" to 0L,
                    "unlockedCardIds" to SeedCatalog.starterUnlockedIds,
                    "deckCardIds" to SeedCatalog.starterDeckIds,
                    "cardLevels" to SeedCatalog.starterUnlockedIds.associateWith { 1L },
                    "claimedFreeTiers" to emptyList<Long>(),
                    "claimedPremiumTiers" to emptyList<Long>(),
                    "guildName" to "",
                    "clearedCities" to emptyList<String>(),
                    "collectedChestCities" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeProfileDoc(userId: String): Flow<UserProfileDoc> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Accès inter-utilisateurs refusé." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: UserProfileDoc(userId = uid)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun hydrateCards(profileDoc: UserProfileDoc): List<MonsterCard> {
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

    fun hydratePassRewards(profileDoc: UserProfileDoc): List<GamePassReward> {
        val freeSet = profileDoc.claimedFreeTiers.map { it.toInt() }.toSet()
        val premiumSet = profileDoc.claimedPremiumTiers.map { it.toInt() }.toSet()
        return SeedCatalog.baseGamePassRewards.map { reward ->
            reward.copy(
                freeClaimed = reward.tierLevel in freeSet,
                premiumClaimed = reward.tierLevel in premiumSet
            )
        }
    }

    fun observeMatchHistory(userId: String): Flow<List<MatchRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Accès inter-utilisateurs refusé." }
        val path = "users/$uid/matches"
        emitAll(
            db.collection("users").document(uid).collection("matches")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(15)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MatchRecordDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.toDomain() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun syncFcmToken(userId: String, token: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safe = token.trim().take(512)
            if (safe.isEmpty()) return Result.success(Unit)
            db.collection("users").document(uid).update(
                mapOf(
                    "fcmToken" to safe,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun syncPublicPlayer(
        userId: String,
        playerName: String,
        avatarElement: ElementType,
        avatarId: String,
        frameStyle: AvatarFrameStyle,
        titleTag: String,
        playerLevel: Int,
        wins: Int,
        guildName: String
    ): Result<Unit> {
        val path = "players/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val payload = mapOf(
                "userId" to uid,
                "playerName" to playerName.trim().take(24).ifBlank { "Dompteur" },
                "avatarElement" to avatarElement.name,
                "avatarId" to avatarId.take(24).ifBlank { "pyro" },
                "frameStyle" to frameStyle.name,
                "titleTag" to titleTag.trim().take(24).ifBlank { "Dompteur" },
                "playerLevel" to playerLevel.coerceIn(1, 100).toLong(),
                "wins" to wins.coerceAtLeast(0).toLong(),
                "guildName" to guildName.trim().take(40),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("players").document(uid).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observePublicPlayers(): Flow<List<PublicPlayerInfo>> = flow {
        requireUserId()
        val path = "players"
        emitAll(
            db.collection("players")
                .orderBy("playerLevel", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PublicPlayerDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.toDomain() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeGuildGuides(): Flow<List<GuildGuideInfo>> = flow {
        requireUserId()
        val path = "guides"
        emitAll(
            db.collection("guides")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(40)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(GuildGuideDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.toDomain() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createGuildGuide(
        authorUid: String,
        authorName: String,
        authorLevel: Int,
        kind: GuideKind,
        title: String,
        element: ElementType,
        content: String
    ): Result<Unit> {
        val guideId = "guide_${System.currentTimeMillis()}_${(100..999).random()}"
        val path = "guides/$guideId"
        return try {
            val uid = requireUserId()
            check(uid == authorUid)
            if (authorLevel < 20) {
                return Result.failure(IllegalStateException("Niveau Joueur 20 requis pour créer une Guilde ou un Guide."))
            }
            val safeTitle = title.trim().take(48)
            val safeContent = content.trim().take(500)
            require(safeTitle.length >= 2) { "Titre trop court (min 2 caractères)." }
            require(safeContent.length >= 4) { "Contenu trop court (min 4 caractères)." }

            val payload = mapOf(
                "authorUid" to uid,
                "authorName" to authorName.trim().take(24).ifBlank { "Dompteur" },
                "authorLevel" to authorLevel.coerceIn(20, 100).toLong(),
                "kind" to kind.name,
                "title" to safeTitle,
                "element" to element.name,
                "content" to safeContent,
                "memberUids" to listOf(uid),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("guides").document(guideId).set(payload).await()
            if (kind == GuideKind.GUILDE) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "guildName" to safeTitle.take(40),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleJoinGuide(
        guideId: String,
        userId: String,
        guideTitle: String,
        isGuild: Boolean
    ): Result<Boolean> {
        val path = "guides/$guideId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val ref = db.collection("guides").document(guideId)
            val doc = ref.get().await().toObject(GuildGuideDoc::class.java)
                ?: return Result.failure(IllegalStateException("Guide ou guilde introuvable."))
            val members = doc.memberUids.toMutableList()
            val joined: Boolean
            if (uid in members) {
                if (doc.authorUid == uid && members.size == 1) {
                    return Result.failure(IllegalStateException("Le fondateur ne peut pas quitter seul."))
                }
                members.remove(uid)
                joined = false
            } else {
                if (members.size >= 50) {
                    return Result.failure(IllegalStateException("Capacité maximale atteinte (50)."))
                }
                members.add(uid)
                joined = true
            }
            ref.update(
                mapOf(
                    "memberUids" to members,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (isGuild) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "guildName" to if (joined) guideTitle.take(40) else "",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(joined)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePlayerName(userId: String, name: String, avatarElement: ElementType): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val trimmed = name.trim().take(20)
            require(trimmed.isNotEmpty()) { "Le nom ne peut pas être vide." }
            db.collection("users").document(uid).update(
                mapOf(
                    "playerName" to trimmed,
                    "avatarElement" to avatarElement.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleCardInDeck(userId: String, cardId: String): Result<Boolean> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(uid)
            val doc = docRef.get().await().toObject(UserProfileDoc::class.java)
                ?: return Result.failure(IllegalStateException("Profil introuvable"))

            if (cardId !in doc.unlockedCardIds) {
                return Result.failure(IllegalStateException("Débloquez cette carte d'abord"))
            }
            val currentDeck = doc.deckCardIds.toMutableList()
            val added: Boolean
            if (cardId in currentDeck) {
                if (currentDeck.size <= 3) {
                    return Result.failure(IllegalStateException("Minimum 3 cartes requises dans le deck"))
                }
                currentDeck.remove(cardId)
                added = false
            } else {
                if (currentDeck.size >= 6) {
                    return Result.failure(IllegalStateException("Votre deck est plein (6/6 cartes)"))
                }
                currentDeck.add(cardId)
                added = true
            }
            docRef.update(
                mapOf(
                    "deckCardIds" to currentDeck,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(added)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun unlockOrUpgradeCard(userId: String, cardId: String, levelsToAdd: Int = 1): Result<CardActionResult> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val baseCard = SeedCatalog.cardById(cardId)
                ?: return Result.failure(IllegalArgumentException("Carte introuvable"))
            val docRef = db.collection("users").document(uid)
            val doc = docRef.get().await().toObject(UserProfileDoc::class.java)
                ?: return Result.failure(IllegalStateException("Profil introuvable"))

            val unlocked = doc.unlockedCardIds.toMutableList()
            val levels = doc.cardLevels.toMutableMap()
            val currentShards = doc.shards.toInt()

            if (cardId !in unlocked) {
                if (baseCard.isPaidTier) {
                    return Result.failure(
                        IllegalStateException(
                            "Cette carte (${baseCard.formattedPriceFcfa}) s'achète par paiement réel Wave vers le ${WavePaymentService.MERCHANT_WAVE_NUMBER}."
                        )
                    )
                }
                if (currentShards < baseCard.unlockCostShards) {
                    return Result.failure(IllegalStateException("Éclats insuffisants (${baseCard.unlockCostShards} requis)"))
                }
                unlocked.add(cardId)
                levels[cardId] = 1L
                docRef.update(
                    mapOf(
                        "shards" to (currentShards - baseCard.unlockCostShards).toLong(),
                        "unlockedCardIds" to unlocked,
                        "cardLevels" to levels,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(CardActionResult("${baseCard.name} rejoint votre Grimoire !", evolved = false))
            } else {
                val startLevel = (levels[cardId] ?: 1L).toInt().coerceIn(1, baseCard.maxLevel)
                if (startLevel >= baseCard.maxLevel) {
                    return Result.failure(IllegalStateException("${baseCard.displayName} est déjà au niveau maximum (${baseCard.maxLevel})."))
                }
                val targetLevel = (startLevel + levelsToAdd).coerceAtMost(baseCard.maxLevel)
                var totalCost = 0
                for (lvl in startLevel until targetLevel) {
                    totalCost += 15 + (lvl * 6)
                }
                if (currentShards < totalCost) {
                    return Result.failure(IllegalStateException("Éclats insuffisants ($totalCost requis)"))
                }

                val prevStage = baseCard.copy(level = startLevel).evolutionStage
                val nextCard = baseCard.copy(level = targetLevel)
                val nextStage = nextCard.evolutionStage
                val didEvolve = baseCard.canEvolve && nextStage > prevStage

                levels[cardId] = targetLevel.toLong()
                docRef.update(
                    mapOf(
                        "shards" to (currentShards - totalCost).toLong(),
                        "cardLevels" to levels,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                val msg = if (didEvolve) {
                    "ÉVOLUTION ${nextStage}/3 : ${nextCard.displayName} (Nv.$targetLevel) !"
                } else {
                    "${nextCard.displayName} passe au Niveau $targetLevel !"
                }
                Result.success(CardActionResult(msg, evolved = didEvolve))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun upgradeGamePass(userId: String, targetTier: PassTier): Result<String> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(uid)
            val doc = docRef.get().await().toObject(UserProfileDoc::class.java)
                ?: return Result.failure(IllegalStateException("Profil introuvable"))
            val currentTier = PassTier.safeValueOf(doc.passTier)
            if (targetTier.ordinal <= currentTier.ordinal) {
                return Result.failure(IllegalStateException("Vous possédez déjà ce palier ou supérieur."))
            }
            val effectiveCost = if (currentTier == PassTier.ELITE && targetTier == PassTier.LEGENDE) {
                targetTier.costShards - PassTier.ELITE.costShards
            } else {
                targetTier.costShards
            }
            if (doc.shards < effectiveCost) {
                return Result.failure(IllegalStateException("Il vous faut $effectiveCost Éclats pour ${targetTier.labelFr}."))
            }

            val bonusXp = if (targetTier == PassTier.LEGENDE) 420L else 0L
            val bonusShards = if (targetTier == PassTier.LEGENDE) 800L else 0L

            docRef.update(
                mapOf(
                    "shards" to (doc.shards - effectiveCost + bonusShards),
                    "passTier" to targetTier.name,
                    "xp" to (doc.xp + bonusXp),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success("${targetTier.labelFr} activé avec succès !")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun purchaseShardPack(userId: String, amount: Int, packTitle: String): Result<String> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeAmount = amount.coerceIn(100, 5000)
            val docRef = db.collection("users").document(uid)
            val doc = docRef.get().await().toObject(UserProfileDoc::class.java)
                ?: return Result.failure(IllegalStateException("Profil introuvable"))
            val updatedShards = (doc.shards + safeAmount).coerceAtMost(1_000_000L)
            docRef.update(
                mapOf(
                    "shards" to updatedShards,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success("$packTitle (+$safeAmount ✦) !")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimPassReward(userId: String, tierLevel: Int, isPremiumTrack: Boolean): Result<String> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val reward = SeedCatalog.baseGamePassRewards.firstOrNull { it.tierLevel == tierLevel }
                ?: return Result.failure(IllegalArgumentException("Palier introuvable"))
            val docRef = db.collection("users").document(uid)
            val doc = docRef.get().await().toObject(UserProfileDoc::class.java)
                ?: return Result.failure(IllegalStateException("Profil introuvable"))

            val domainProfile = doc.toDomainProfile()
            if (domainProfile.xp < reward.xpRequired) {
                return Result.failure(IllegalStateException("Atteignez ${reward.xpRequired} XP pour ce palier."))
            }
            if (isPremiumTrack && domainProfile.passTier == PassTier.GRATUIT) {
                return Result.failure(IllegalStateException("Nécessite le Pass Élite ou Légende."))
            }
            val claimedFree = doc.claimedFreeTiers.map { it.toInt() }.toMutableList()
            val claimedPremium = doc.claimedPremiumTiers.map { it.toInt() }.toMutableList()
            if (isPremiumTrack && tierLevel in claimedPremium) {
                return Result.failure(IllegalStateException("Récompense déjà réclamée."))
            }
            if (!isPremiumTrack && tierLevel in claimedFree) {
                return Result.failure(IllegalStateException("Récompense déjà réclamée."))
            }

            var newShards = doc.shards
            val unlocked = doc.unlockedCardIds.toMutableList()
            val levels = doc.cardLevels.toMutableMap()

            val rewardType = if (isPremiumTrack) reward.premiumType else reward.freeType
            val shardsToAdd = if (isPremiumTrack) reward.premiumShards else reward.freeShards
            val cardIdToGrant = if (isPremiumTrack) reward.premiumCardId else reward.freeCardId
            val title = if (isPremiumTrack) reward.premiumTitle else reward.freeTitle

            if (shardsToAdd > 0) {
                newShards += shardsToAdd
            }
            if (rewardType == RewardType.CARD && cardIdToGrant != null) {
                if (cardIdToGrant !in unlocked) {
                    unlocked.add(cardIdToGrant)
                    levels[cardIdToGrant] = 1L
                } else {
                    newShards += 100L
                }
            }

            if (isPremiumTrack) claimedPremium.add(tierLevel) else claimedFree.add(tierLevel)

            docRef.update(
                mapOf(
                    "shards" to newShards,
                    "unlockedCardIds" to unlocked,
                    "cardLevels" to levels,
                    "claimedFreeTiers" to claimedFree.map { it.toLong() },
                    "claimedPremiumTiers" to claimedPremium.map { it.toLong() },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success("Récompense obtenue : $title !")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordMatchResult(
        userId: String,
        opponentName: String,
        modeLabel: String,
        won: Boolean,
        turns: Int,
        isMultiplayer: Boolean
    ): Result<MatchRewardSummary> {
        val userPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(uid)
            val doc = docRef.get().await().toObject(UserProfileDoc::class.java)
                ?: return Result.failure(IllegalStateException("Profil introuvable"))
            val domain = doc.toDomainProfile()
            val passTier = domain.passTier
            val baseXp = if (won) 140 else 65
            val multiBonus = if (isMultiplayer) 45 else 0
            val earnedXp = ((baseXp + multiBonus) * passTier.xpMultiplier).toInt()
            val earnedShards = (if (won) 95 else 40) + (if (isMultiplayer) 35 else 0)
            val newStreak = if (won) doc.winStreak + 1 else 0L
            val newXp = doc.xp + earnedXp

            docRef.update(
                mapOf(
                    "xp" to newXp,
                    "shards" to (doc.shards + earnedShards),
                    "wins" to (doc.wins + if (won) 1L else 0L),
                    "matchesPlayed" to (doc.matchesPlayed + 1L),
                    "winStreak" to newStreak,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val matchPayload = mapOf(
                "userId" to uid,
                "opponentName" to opponentName.take(40).ifBlank { "Adversaire" },
                "modeLabel" to modeLabel.take(30),
                "won" to won,
                "xpEarned" to earnedXp.toLong(),
                "shardsEarned" to earnedShards.toLong(),
                "turns" to turns.coerceAtLeast(1).toLong(),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.collection("matches").document().set(matchPayload).await()

            val newLevel = domain.copy(xp = newXp.toInt()).currentPassLevel
            Result.success(
                MatchRewardSummary(
                    won = won,
                    xpEarned = earnedXp,
                    shardsEarned = earnedShards,
                    previousLevel = domain.currentPassLevel,
                    newLevel = newLevel
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    // --- Real-Time Cloud Multiplayer Duels ---

    fun observeWaitingDuels(): Flow<List<DuelRoomDoc>> = flow {
        requireUserId()
        val path = "duels"
        emitAll(
            db.collection("duels")
                .whereEqualTo("status", "waiting")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(DuelRoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeDuelRoom(duelId: String): Flow<DuelRoomDoc?> = flow {
        requireUserId()
        val path = "duels/$duelId"
        emitAll(
            db.collection("duels").document(duelId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(DuelRoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createDuelRoom(hostName: String, deckCardIds: List<String>): Result<DuelRoomDoc> {
        val codeSuffix = (1000..9999).random(Random(System.currentTimeMillis()))
        val roomCode = "AM-$codeSuffix"
        val duelId = "duel_$codeSuffix${System.currentTimeMillis() % 1000}"
        val path = "duels/$duelId"
        return try {
            val uid = requireUserId()
            val safeDeck = deckCardIds.take(6).ifEmpty { SeedCatalog.starterDeckIds }
            val payload = mapOf(
                "roomCode" to roomCode,
                "hostUid" to uid,
                "hostName" to hostName.trim().take(24).ifBlank { "Dompteur" },
                "guestUid" to "",
                "guestName" to "",
                "participantUids" to listOf(uid),
                "status" to "waiting",
                "winnerUid" to "",
                "turnUid" to uid,
                "turnNumber" to 1L,
                "hostHp" to 25L,
                "guestHp" to 25L,
                "hostMana" to 3L,
                "guestMana" to 3L,
                "hostMaxMana" to 3L,
                "guestMaxMana" to 3L,
                "hostBoard" to emptyList<Map<String, Any>>(),
                "guestBoard" to emptyList<Map<String, Any>>(),
                "hostDeckIds" to safeDeck,
                "guestDeckIds" to emptyList<String>(),
                "lastActionLog" to "Salon $roomCode créé. En attente d'un adversaire...",
                "lastEmote" to "",
                "lastEmoteSenderUid" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("duels").document(duelId).set(payload).await()
            val created = db.collection("duels").document(duelId).get().await()
                .toObject(DuelRoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: DuelRoomDoc(id = duelId, roomCode = roomCode, hostUid = uid, hostName = hostName)
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinDuelRoomByCodeOrId(codeOrId: String, guestName: String, deckCardIds: List<String>): Result<DuelRoomDoc> {
        return try {
            val uid = requireUserId()
            val normalized = codeOrId.trim().uppercase()
            val snapshot = if (normalized.startsWith("DUEL_")) {
                val doc = db.collection("duels").document(codeOrId.trim()).get().await()
                if (doc.exists()) doc else null
            } else {
                val query = db.collection("duels")
                    .whereEqualTo("status", "waiting")
                    .get()
                    .await()
                query.documents.firstOrNull {
                    it.getString("roomCode")?.equals(normalized, ignoreCase = true) == true ||
                        it.id.equals(codeOrId.trim(), ignoreCase = true)
                }
            } ?: return Result.failure(IllegalStateException("Salon introuvable ou déjà commencé."))

            val room = snapshot.toObject(DuelRoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Données du salon invalides."))
            if (room.hostUid == uid) {
                return Result.success(room)
            }
            if (room.status != "waiting" || room.guestUid.isNotEmpty()) {
                return Result.failure(IllegalStateException("Ce salon est déjà complet."))
            }

            val safeGuestName = guestName.trim().take(24).ifBlank { "Challenger" }
            val safeDeck = deckCardIds.take(6).ifEmpty { SeedCatalog.starterDeckIds }
            db.collection("duels").document(room.id).update(
                mapOf(
                    "guestUid" to uid,
                    "guestName" to safeGuestName,
                    "guestBoard" to emptyList<Map<String, Any>>(),
                    "guestDeckIds" to safeDeck,
                    "guestHp" to 25L,
                    "guestMana" to 3L,
                    "guestMaxMana" to 3L,
                    "participantUids" to listOf(room.hostUid, uid),
                    "status" to "active",
                    "turnUid" to room.hostUid,
                    "turnNumber" to 1L,
                    "lastActionLog" to "$safeGuestName rejoint le duel ! À ${room.hostName} de jouer.",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val updated = db.collection("duels").document(room.id).get().await()
                .toObject(DuelRoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: room
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "duels")
            Result.failure(e)
        }
    }

    suspend fun cancelWaitingDuel(duelId: String): Result<Unit> {
        val path = "duels/$duelId"
        return try {
            requireUserId()
            db.collection("duels").document(duelId).update(
                mapOf(
                    "status" to "finished",
                    "lastActionLog" to "Salon fermé par l'hôte.",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDuelState(duelId: String, updates: Map<String, Any>): Result<Unit> {
        val path = "duels/$duelId"
        return try {
            requireUserId()
            val payload = updates.toMutableMap()
            payload["updatedAt"] = FieldValue.serverTimestamp()
            db.collection("duels").document(duelId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Wave Mobile Money Orders (Recipient: 0150604314) ---

    fun observeWaveOrders(userId: String): Flow<List<WaveOrderInfo>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Accès inter-utilisateurs refusé." }
        val path = "wave_orders"
        emitAll(
            db.collection("wave_orders")
                .whereEqualTo("userId", uid)
                .limit(25)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WaveOrderDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.toDomain() }
                        .sortedByDescending { it.createdAtMillis }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllPendingWaveOrders(): Flow<List<WaveOrderInfo>> = flow {
        val user = auth.currentUser
        if (!WavePaymentService.isMerchantAdmin(user)) {
            emit(emptyList())
            return@flow
        }
        val path = "wave_orders"
        emitAll(
            db.collection("wave_orders")
                .whereEqualTo("status", "pending_verification")
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WaveOrderDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.toDomain() }
                        .sortedByDescending { it.createdAtMillis }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && WavePaymentService.isMerchantAdmin(auth.currentUser)) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createPendingWaveOrder(
        userId: String,
        playerName: String,
        target: WaveCheckoutTarget,
        senderWaveNumber: String,
        transactionRef: String,
        recipientNumber: String = WavePaymentService.MERCHANT_WAVE_NUMBER
    ): Result<WaveOrderInfo> {
        val orderId = "wave_${System.currentTimeMillis()}_${(1000..9999).random()}"
        val path = "wave_orders/$orderId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeRecipient = if (recipientNumber.trim() in WavePaymentService.ALLOWED_RECIPIENT_NUMBERS) {
                recipientNumber.trim()
            } else {
                WavePaymentService.MERCHANT_WAVE_NUMBER
            }
            val trimmedSender = senderWaveNumber.trim()
            val safeSender = if (trimmedSender.startsWith("CB_")) {
                trimmedSender.take(20)
            } else {
                WavePaymentService.normalizeWaveSenderNumber(trimmedSender).take(20)
            }
            if (!WavePaymentService.isValidWaveOrCardSender(safeSender)) {
                return Result.failure(IllegalArgumentException("Numéro mobile ou carte masquée invalide."))
            }
            val safeRef = WavePaymentService.sanitizeTransactionRef(transactionRef)
            if (!WavePaymentService.isValidTransactionRef(safeRef)) {
                return Result.failure(IllegalArgumentException("Référence de transaction invalide (4-64 caractères alphanumériques)."))
            }
            if (target.amountFcfa !in WavePaymentService.ALLOWED_PRICES_FCFA) {
                return Result.failure(IllegalArgumentException("Tarif FCFA non autorisé."))
            }

            // Prevent duplicate submission of the exact same TX reference by the same user
            val existingUserOrders = db.collection("wave_orders")
                .whereEqualTo("userId", uid)
                .limit(25)
                .get()
                .await()
                .toObjects(WaveOrderDoc::class.java)
            if (existingUserOrders.any { it.waveTransactionRef.equals(safeRef, ignoreCase = true) && it.status != "rejected" }) {
                return Result.failure(IllegalStateException("Cette référence ($safeRef) a déjà été soumise."))
            }

            val safePlayer = playerName.trim().take(24).ifBlank { "Dompteur" }
            val safeTitle = target.title.trim().take(60).ifBlank { target.itemId }

            val payload = mapOf(
                "userId" to uid,
                "playerName" to safePlayer,
                "kind" to target.kind.name,
                "itemId" to target.itemId.take(64),
                "itemTitle" to safeTitle,
                "amountFcfa" to target.amountFcfa.toLong(),
                "shardAmount" to target.shardAmount.coerceIn(0, 10_000).toLong(),
                "recipientWaveNumber" to safeRecipient,
                "senderWaveNumber" to safeSender,
                "waveTransactionRef" to safeRef,
                "waveSessionId" to "",
                "waveLaunchUrl" to "",
                "status" to "pending_verification",
                "fulfilled" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("wave_orders").document(orderId).set(payload).await()
            Result.success(
                WaveOrderInfo(
                    id = orderId,
                    userId = uid,
                    playerName = safePlayer,
                    kind = target.kind,
                    itemId = target.itemId,
                    itemTitle = safeTitle,
                    amountFcfa = target.amountFcfa,
                    shardAmount = target.shardAmount,
                    recipientWaveNumber = safeRecipient,
                    senderWaveNumber = safeSender,
                    waveTransactionRef = safeRef,
                    waveSessionId = "",
                    waveLaunchUrl = "",
                    status = "pending_verification",
                    fulfilled = false,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSetWaveOrderStatus(orderId: String, newStatus: String): Result<Unit> {
        val path = "wave_orders/$orderId"
        return try {
            requireUserId()
            if (!WavePaymentService.isMerchantAdmin(auth.currentUser)) {
                return Result.failure(SecurityException("Accès réservé au compte marchand vérifié."))
            }
            if (newStatus != "verified" && newStatus != "rejected") {
                return Result.failure(IllegalArgumentException("Statut invalide"))
            }
            db.collection("wave_orders").document(orderId).update(
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun fulfillVerifiedOrder(userId: String, order: WaveOrderInfo): Result<String> {
        val path = "wave_orders/${order.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val orderRef = db.collection("wave_orders").document(order.id)
            val userRef = db.collection("users").document(uid)

            val msg = db.runTransaction { tx ->
                val orderSnap = tx.get(orderRef)
                val doc = orderSnap.toObject(WaveOrderDoc::class.java)
                    ?: throw IllegalStateException("Commande introuvable")
                if (doc.userId != uid || doc.status != "verified" || doc.fulfilled) {
                    return@runTransaction ""
                }
                val userSnap = tx.get(userRef)
                val profile = userSnap.toObject(UserProfileDoc::class.java)
                    ?: throw IllegalStateException("Profil introuvable")

                val unlocked = profile.unlockedCardIds.toMutableList()
                val levels = profile.cardLevels.toMutableMap()
                var newShards = profile.shards
                if (doc.kind == WaveOrderKind.CARD.name) {
                    if (doc.itemId !in unlocked) {
                        unlocked.add(doc.itemId)
                        levels[doc.itemId] = 1L
                    }
                } else {
                    newShards = (newShards + doc.shardAmount).coerceAtMost(1_000_000L)
                }

                tx.update(
                    userRef,
                    mapOf(
                        "shards" to newShards,
                        "unlockedCardIds" to unlocked,
                        "cardLevels" to levels,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    orderRef,
                    mapOf(
                        "fulfilled" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (doc.kind == WaveOrderKind.CARD.name) {
                    "Paiement Wave validé ! ${doc.itemTitle} ajoutée au Grimoire !"
                } else {
                    "Paiement Wave validé ! +${doc.shardAmount} ✦ ajoutés !"
                }
            }.await()
            Result.success(msg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- 7-City Online Adventure Mode ---

    suspend fun syncAdventurePresence(
        userId: String,
        playerName: String,
        cityId: String,
        posX: Float,
        posY: Float,
        avatarId: String,
        frameStyle: AvatarFrameStyle,
        avatarElement: ElementType,
        playerLevel: Int,
        emote: String
    ): Result<Unit> {
        val path = "adventure_presence/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val payload = mapOf(
                "userId" to uid,
                "playerName" to playerName.trim().take(24).ifBlank { "Dompteur" },
                "cityId" to cityId,
                "posX" to posX.toDouble().coerceIn(0.05, 0.95),
                "posY" to posY.toDouble().coerceIn(0.05, 0.95),
                "avatarId" to avatarId.take(24).ifBlank { "pyro" },
                "frameStyle" to frameStyle.name,
                "avatarElement" to avatarElement.name,
                "playerLevel" to playerLevel.coerceIn(1, 100).toLong(),
                "emote" to emote.take(16),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("adventure_presence").document(uid).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeCityPlayers(cityId: String): Flow<List<OnlineCityPlayer>> = flow {
        requireUserId()
        val path = "adventure_presence"
        emitAll(
            db.collection("adventure_presence")
                .whereEqualTo("cityId", cityId)
                .limit(30)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AdventurePresenceDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.toDomain() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllAdventurePlayers(): Flow<List<OnlineCityPlayer>> = flow {
        requireUserId()
        val path = "adventure_presence"
        emitAll(
            db.collection("adventure_presence")
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AdventurePresenceDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.toDomain() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun collectCityChest(userId: String, city: AdventureCitySpec): Result<String> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val userRef = db.collection("users").document(uid)
            val msg = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val profile = snap.toObject(UserProfileDoc::class.java)
                    ?: throw IllegalStateException("Profil introuvable")
                if (city.cityId.id in profile.collectedChestCities) {
                    throw IllegalStateException("Coffre de ${city.name} déjà ouvert.")
                }
                val updatedChests = (profile.collectedChestCities + city.cityId.id).distinct().take(20)
                val updatedShards = (profile.shards + city.chestShards).coerceAtMost(1_000_000L)
                tx.update(
                    userRef,
                    mapOf(
                        "shards" to updatedShards,
                        "collectedChestCities" to updatedChests,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                "Coffre de ${city.name} ouvert : +${city.chestShards} ✦ !"
            }.await()
            Result.success(msg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordAdventureVictory(
        userId: String,
        cityId: String,
        encounterKind: String,
        targetCardId: String
    ): Result<String> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val userRef = db.collection("users").document(uid)
            val msg = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val profile = snap.toObject(UserProfileDoc::class.java)
                    ?: throw IllegalStateException("Profil introuvable")
                val unlocked = profile.unlockedCardIds.toMutableList()
                val levels = profile.cardLevels.toMutableMap()
                val cleared = profile.clearedCities.toMutableList()
                var shards = profile.shards
                var xp = profile.xp
                val notes = mutableListOf<String>()

                if (encounterKind == "WILD" && targetCardId.isNotBlank()) {
                    val city = com.example.model.AdventureWorldCatalog.cityById(cityId)
                    val wildXp = city.wildRewardXp
                    xp = (xp + wildXp).coerceAtMost(1_000_000L)
                    val base = SeedCatalog.cardById(targetCardId)
                    if (base != null && !base.isPaidTier && base.id !in unlocked) {
                        unlocked.add(base.id)
                        levels[base.id] = 1L
                        notes.add("Carte sauvage capturée : ${base.name} (+$wildXp XP) !")
                    } else if (base != null) {
                        shards = (shards + 45L).coerceAtMost(1_000_000L)
                        notes.add("Victoire sauvage ${base.name} : +45 ✦ & +$wildXp XP !")
                    }
                } else if (encounterKind == "BOSS" && cityId.isNotBlank()) {
                    val city = com.example.model.AdventureWorldCatalog.cityById(cityId)
                    if (city.cityId.id !in cleared) {
                        cleared.add(city.cityId.id)
                        shards = (shards + city.bossRewardShards).coerceAtMost(1_000_000L)
                        xp = (xp + city.bossRewardXp).coerceAtMost(1_000_000L)
                        notes.add("${city.name} conquise ! +${city.bossRewardShards} ✦ & +${city.bossRewardXp} XP !")
                    } else {
                        shards = (shards + 50L).coerceAtMost(1_000_000L)
                        notes.add("Champion de ${city.name} vaincu : +50 ✦ !")
                    }
                } else if (encounterKind == "TRAINER" && cityId.isNotBlank()) {
                    val city = com.example.model.AdventureWorldCatalog.cityById(cityId)
                    shards = (shards + city.rivalRewardShards).coerceAtMost(1_000_000L)
                    xp = (xp + city.rivalRewardXp).coerceAtMost(1_000_000L)
                    notes.add("${city.rivalTrainerName} vaincu : +${city.rivalRewardShards} ✦ & +${city.rivalRewardXp} XP !")
                }

                tx.update(
                    userRef,
                    mapOf(
                        "shards" to shards,
                        "xp" to xp,
                        "unlockedCardIds" to unlocked.distinct().take(120),
                        "cardLevels" to levels,
                        "clearedCities" to cleared.distinct().take(20),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                notes.joinToString(" ")
            }.await()
            Result.success(msg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adjustPlayerShards(
        userId: String,
        deltaShards: Long,
        deltaXp: Long = 0L
    ): Result<Long> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val userRef = db.collection("users").document(uid)
            val nextBalance = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val profile = snap.toObject(UserProfileDoc::class.java)
                    ?: throw IllegalStateException("Profil introuvable")
                val updated = profile.shards + deltaShards
                if (updated < 0L) {
                    throw IllegalStateException("Éclats insuffisants (${-deltaShards} ✦ requis).")
                }
                val bounded = updated.coerceIn(0L, 1_000_000L)
                val boundedXp = (profile.xp + deltaXp).coerceIn(0L, 1_000_000L)
                tx.update(
                    userRef,
                    mapOf(
                        "shards" to bounded,
                        "xp" to boundedXp,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                bounded
            }.await()
            Result.success(nextBalance)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
