package com.example.data

import android.content.Context
import com.example.R
import com.example.engine.CardEngine
import com.example.engine.PlayingCard
import com.example.model.FriendEntry
import com.example.model.LeaderboardEntry
import com.example.model.MultiplayerRoom
import com.example.model.RoomSeat
import com.example.model.UserMessage
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class CasinoRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        if (uid != userId) return@flow
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "leaderboard"
        emitAll(
            db.collection(path)
                .whereEqualTo("publicVisible", true)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.coins }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeFriends(userId: String): Flow<List<FriendEntry>> = flow {
        val uid = requireUserId()
        if (uid != userId) return@flow
        val path = "users/$uid/friends"
        emitAll(
            db.collection("users").document(uid).collection("friends")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FriendEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.coins }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMessages(userId: String): Flow<List<UserMessage>> = flow {
        val uid = requireUserId()
        if (uid != userId) return@flow
        val path = "users/$uid/messages"
        emitAll(
            db.collection("users").document(uid).collection("messages")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(UserMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMyRooms(userId: String): Flow<List<MultiplayerRoom>> = flow {
        val uid = requireUserId()
        if (uid != userId) return@flow
        val path = "rooms"
        emitAll(
            db.collection("rooms")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MultiplayerRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.status != "finished" }
                        .sortedByDescending { it.updatedAt }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeRoom(roomCode: String): Flow<MultiplayerRoom?> = flow {
        val uid = requireUserId()
        val cleanCode = roomCode.trim().uppercase()
        val path = "rooms/$cleanCode"
        emitAll(
            db.collection("rooms").document(cleanCode)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(MultiplayerRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfileInitialized(): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val user = auth.currentUser!!
        val userPath = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            val rawName = (user.displayName ?: "Royal Player").trim().ifBlank { "Royal Player" }.take(50)
            val photo = (user.photoUrl?.toString() ?: "").take(500)
            val email = (user.email ?: "").take(120)
            val friendCode = "TP" + uid.replace(Regex("[^a-zA-Z0-9]"), "").take(6).uppercase().padEnd(6, '7')

            if (!snap.exists()) {
                val userPayload = mapOf(
                    "userId" to uid,
                    "displayName" to rawName,
                    "photoUrl" to photo,
                    "email" to email,
                    "friendCode" to friendCode,
                    "coins" to 100000L,
                    "xp" to 120L,
                    "level" to 1L,
                    "gamesPlayed" to 0L,
                    "gamesWon" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { value -> value != null }
                docRef.set(userPayload).await()

                val lbPayload = mapOf(
                    "userId" to uid,
                    "displayName" to rawName,
                    "photoUrl" to photo,
                    "friendCode" to friendCode,
                    "coins" to 100000L,
                    "level" to 1L,
                    "gamesWon" to 0L,
                    "publicVisible" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                db.collection("leaderboard").document(uid).set(lbPayload).await()

                // Seed welcome inbox & notice messages
                seedWelcomeMessages(uid)
            } else {
                // Ensure leaderboard document exists too
                val lbRef = db.collection("leaderboard").document(uid)
                val lbSnap = lbRef.get().await()
                if (!lbSnap.exists()) {
                    val coins = snap.getLong("coins") ?: 100000L
                    val level = snap.getLong("level") ?: 1L
                    val wins = snap.getLong("gamesWon") ?: 0L
                    lbRef.set(
                        mapOf(
                            "userId" to uid,
                            "displayName" to (snap.getString("displayName") ?: rawName),
                            "photoUrl" to (snap.getString("photoUrl") ?: photo),
                            "friendCode" to (snap.getString("friendCode") ?: friendCode),
                            "coins" to coins,
                            "level" to level,
                            "gamesWon" to wins,
                            "publicVisible" to true,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    private suspend fun seedWelcomeMessages(uid: String) {
        val msgCol = db.collection("users").document(uid).collection("messages")
        val existing = msgCol.limit(1).get().await()
        if (!existing.isEmpty) return

        val welcome = mapOf(
            "sender" to "Teen Patti Club",
            "subject" to "Welcome Bonus: 100,000 Virtual Points",
            "body" to "Welcome to Teen Patti Royal! Enjoy free-to-play 3-card tables, private friend rooms, and 13 practice casino games. Virtual points only—no real-money prizes.",
            "category" to "inbox",
            "readStatus" to false,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        val notice = mapOf(
            "sender" to "Fair Play Notice",
            "subject" to "Free-to-Play & Virtual Points Rules",
            "body" to "All tables and practice modes use free virtual points only. Use Free Spin and Daily Bonus (+) whenever you want extra practice chips.",
            "category" to "notice",
            "readStatus" to false,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        msgCol.document("welcome_bonus").set(welcome).await()
        msgCol.document("fair_play_notice").set(notice).await()
    }

    suspend fun updateWalletAndStats(
        coinDelta: Long,
        xpGain: Long,
        didPlay: Boolean = false,
        didWin: Boolean = false
    ): Result<UserProfile?> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            val currentCoins = snap.getLong("coins") ?: 100000L
            val currentXp = snap.getLong("xp") ?: 0L
            val currentPlayed = snap.getLong("gamesPlayed") ?: 0L
            val currentWon = snap.getLong("gamesWon") ?: 0L

            val newCoins = (currentCoins + coinDelta).coerceIn(0L, 1_000_000_000L)
            val newXp = (currentXp + xpGain).coerceAtLeast(0L)
            val newLevel = (1L + (newXp / 500L)).coerceIn(1L, 999L)
            val newPlayed = currentPlayed + if (didPlay) 1L else 0L
            val newWon = currentWon + if (didWin) 1L else 0L

            userRef.update(
                mapOf(
                    "coins" to newCoins,
                    "xp" to newXp,
                    "level" to newLevel,
                    "gamesPlayed" to newPlayed,
                    "gamesWon" to newWon,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            db.collection("leaderboard").document(uid).update(
                mapOf(
                    "coins" to newCoins,
                    "level" to newLevel,
                    "gamesWon" to newWon,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val updated = userRef.get().await().toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimFreeSpinReward(rewardCoins: Long): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            val currentCoins = snap.getLong("coins") ?: 100000L
            val currentXp = snap.getLong("xp") ?: 0L
            val newCoins = (currentCoins + rewardCoins).coerceIn(0L, 1_000_000_000L)
            val newXp = currentXp + 40L
            val newLevel = (1L + (newXp / 500L)).coerceIn(1L, 999L)

            userRef.update(
                mapOf(
                    "coins" to newCoins,
                    "xp" to newXp,
                    "level" to newLevel,
                    "lastFreeSpinAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("leaderboard").document(uid).update(
                mapOf(
                    "coins" to newCoins,
                    "level" to newLevel,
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

    suspend fun bindEmail(email: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val trimmed = email.trim().take(120)
        if (!trimmed.contains("@") || trimmed.length < 5) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "boundEmail" to trimmed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun bindAgentCode(code: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleaned = code.trim().uppercase().take(24)
        if (cleaned.length < 3) {
            return Result.failure(IllegalArgumentException("Club code must be at least 3 characters."))
        }
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "agentCode" to cleaned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun addFriendByCode(friendCode: String): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleaned = friendCode.trim().uppercase()
        if (cleaned.length < 4) return Result.failure(IllegalArgumentException("Enter a valid friend code."))
        return try {
            val matches = db.collection("leaderboard")
                .whereEqualTo("publicVisible", true)
                .limit(50)
                .get()
                .await()
                .toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .filter { it.friendCode.equals(cleaned, ignoreCase = true) && it.userId != uid }

            val target = matches.firstOrNull()
                ?: return Result.failure(IllegalStateException("No player found with friend code $cleaned."))

            db.collection("users").document(uid)
                .collection("friends").document(target.userId)
                .set(
                    mapOf(
                        "friendUid" to target.userId,
                        "displayName" to target.displayName.take(50),
                        "friendCode" to target.friendCode.take(16),
                        "level" to target.level.coerceIn(1L, 999L),
                        "coins" to target.coins.coerceAtLeast(0L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(target.displayName)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/friends")
            Result.failure(e)
        }
    }

    suspend fun markMessageRead(messageId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (messageId.isBlank()) return Result.success(Unit)
        return try {
            db.collection("users").document(uid)
                .collection("messages").document(messageId)
                .update(
                    mapOf(
                        "readStatus" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid/messages/$messageId")
            Result.failure(e)
        }
    }

    suspend fun submitSupportMessage(subject: String, body: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanSub = subject.trim().take(100)
        val cleanBody = body.trim().take(1000)
        if (cleanSub.isEmpty() || cleanBody.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter both a subject and message."))
        }
        return try {
            val docRef = db.collection("users").document(uid).collection("messages").document()
            docRef.set(
                mapOf(
                    "sender" to "Support Desk",
                    "subject" to cleanSub,
                    "body" to "Ticket logged: $cleanBody",
                    "category" to "support",
                    "readStatus" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/$uid/messages")
            Result.failure(e)
        }
    }

    // --- MULTIPLAYER ROOMS ---

    suspend fun createRoom(
        profile: UserProfile,
        gameMode: String,
        bootAmount: Long
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val code = "TP" + (1000 + Random.nextInt(9000))
        val path = "rooms/$code"
        return try {
            val hostSeat = RoomSeat(
                uid = uid,
                name = profile.displayName.take(30),
                coins = profile.coins,
                cards = emptyList(),
                seen = false,
                folded = false,
                currentBet = 0L,
                handRank = ""
            ).toFirestoreMap()

            val payload = mapOf(
                "roomCode" to code,
                "hostId" to uid,
                "gameMode" to gameMode.take(40),
                "status" to "waiting",
                "bootAmount" to bootAmount.coerceIn(10L, 100000L),
                "pot" to 0L,
                "currentStake" to bootAmount.coerceIn(10L, 100000L),
                "roundNumber" to 0L,
                "turnUid" to uid,
                "winnerUid" to "",
                "winnerName" to "",
                "winnerHand" to "",
                "memberUids" to listOf(uid),
                "seats" to listOf(hostSeat),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("rooms").document(code).set(payload).await()
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinRoomByCode(profile: UserProfile, roomCode: String): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanCode = roomCode.trim().uppercase()
        if (!cleanCode.matches(Regex("^[A-Z0-9]{4,12}$"))) {
            return Result.failure(IllegalArgumentException("Enter a valid room code (e.g. TP4829)."))
        }
        val path = "rooms/$cleanCode"
        return try {
            val docRef = db.collection("rooms").document(cleanCode)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalStateException("Room $cleanCode not found."))
            }
            val room = snap.toObject(MultiplayerRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Unable to read room data."))

            if (uid in room.memberUids) {
                return Result.success(cleanCode)
            }
            if (room.status != "waiting") {
                return Result.failure(IllegalStateException("Room $cleanCode is already in progress or finished."))
            }
            if (room.memberUids.size >= 4) {
                return Result.failure(IllegalStateException("Room $cleanCode is full (4/4 players)."))
            }

            val newSeat = RoomSeat(
                uid = uid,
                name = profile.displayName.take(30),
                coins = profile.coins,
                cards = emptyList(),
                seen = false,
                folded = false,
                currentBet = 0L,
                handRank = ""
            )
            val updatedSeats = (room.parsedSeats() + newSeat).map { it.toFirestoreMap() }
            val updatedMembers = room.memberUids + uid

            docRef.update(
                mapOf(
                    "memberUids" to updatedMembers,
                    "seats" to updatedSeats,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(cleanCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun startOnlineRound(room: MultiplayerRoom): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "rooms/${room.roomCode}"
        return try {
            val seats = room.parsedSeats()
            if (seats.isEmpty()) return Result.failure(IllegalStateException("No players at table."))
            val deck = CardEngine.createShuffledDeck()
            var cardIndex = 0
            val dealtSeats = seats.map { seat ->
                val hand = listOf(
                    deck[cardIndex++].encode(),
                    deck[cardIndex++].encode(),
                    deck[cardIndex++].encode()
                )
                val decoded = hand.mapNotNull { PlayingCard.decode(it) }
                val eval = CardEngine.evaluateTeenPatti(decoded)
                seat.copy(
                    cards = hand,
                    seen = false,
                    folded = false,
                    currentBet = room.bootAmount,
                    handRank = eval.tier.label
                )
            }
            val totalPot = room.bootAmount * dealtSeats.size
            val nextTurnUid = dealtSeats.first().uid

            db.collection("rooms").document(room.roomCode).update(
                mapOf(
                    "status" to "playing",
                    "pot" to totalPot,
                    "currentStake" to room.bootAmount,
                    "roundNumber" to (room.roundNumber + 1L),
                    "turnUid" to nextTurnUid,
                    "winnerUid" to "",
                    "winnerName" to "",
                    "winnerHand" to "",
                    "seats" to dealtSeats.map { it.toFirestoreMap() },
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

    suspend fun performOnlineAction(
        room: MultiplayerRoom,
        action: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "rooms/${room.roomCode}"
        return try {
            val seats = room.parsedSeats().toMutableList()
            val myIndex = seats.indexOfFirst { it.uid == uid }
            if (myIndex == -1) return Result.failure(IllegalStateException("You are not seated in this room."))

            var pot = room.pot
            var currentStake = room.currentStake
            var status = room.status
            var winnerUid = room.winnerUid
            var winnerName = room.winnerName
            var winnerHand = room.winnerHand

            val me = seats[myIndex]
            when (action) {
                "SEE" -> {
                    seats[myIndex] = me.copy(seen = true)
                }
                "PACK" -> {
                    seats[myIndex] = me.copy(folded = true)
                }
                "CHAAL", "RAISE" -> {
                    val base = if (action == "RAISE") currentStake * 2 else currentStake
                    if (action == "RAISE") currentStake = base
                    val betAmount = if (me.seen) base * 2 else base
                    pot += betAmount
                    seats[myIndex] = me.copy(
                        currentBet = me.currentBet + betAmount,
                        coins = (me.coins - betAmount).coerceAtLeast(0L)
                    )
                }
                "SHOW" -> {
                    val betAmount = if (me.seen) currentStake * 2 else currentStake
                    pot += betAmount
                    seats[myIndex] = me.copy(
                        seen = true,
                        currentBet = me.currentBet + betAmount,
                        coins = (me.coins - betAmount).coerceAtLeast(0L)
                    )
                    // Reveal all active hands and pick highest score
                    val activeSeats = seats.filter { !it.folded }
                    val best = activeSeats.maxByOrNull { seat ->
                        val cards = seat.cards.mapNotNull { PlayingCard.decode(it) }
                        CardEngine.evaluateTeenPatti(cards).score
                    }
                    if (best != null) {
                        status = "showdown"
                        winnerUid = best.uid
                        winnerName = best.name
                        winnerHand = best.handRank
                        val winIdx = seats.indexOfFirst { it.uid == best.uid }
                        if (winIdx >= 0) {
                            seats[winIdx] = seats[winIdx].copy(coins = seats[winIdx].coins + pot)
                        }
                        for (i in seats.indices) {
                            seats[i] = seats[i].copy(seen = true)
                        }
                    }
                }
            }

            // Check if only 1 non-folded player remains
            val remaining = seats.filter { !it.folded }
            if (status == "playing" && remaining.size == 1) {
                val solo = remaining.first()
                status = "showdown"
                winnerUid = solo.uid
                winnerName = solo.name
                winnerHand = "Last Player Standing"
                val winIdx = seats.indexOfFirst { it.uid == solo.uid }
                if (winIdx >= 0) {
                    seats[winIdx] = seats[winIdx].copy(coins = seats[winIdx].coins + pot)
                }
            }

            val nextTurnUid = if (action == "SEE") {
                room.turnUid
            } else {
                findNextActiveUid(seats, myIndex) ?: uid
            }

            db.collection("rooms").document(room.roomCode).update(
                mapOf(
                    "status" to status,
                    "pot" to pot,
                    "currentStake" to currentStake,
                    "turnUid" to nextTurnUid,
                    "winnerUid" to winnerUid,
                    "winnerName" to winnerName,
                    "winnerHand" to winnerHand,
                    "seats" to seats.map { it.toFirestoreMap() },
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

    suspend fun closeRoom(roomCode: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            db.collection("rooms").document(roomCode).update(
                mapOf(
                    "status" to "finished",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomCode")
            Result.failure(e)
        }
    }

    private fun findNextActiveUid(seats: List<RoomSeat>, currentIndex: Int): String? {
        if (seats.isEmpty()) return null
        for (offset in 1..seats.size) {
            val candidate = seats[(currentIndex + offset) % seats.size]
            if (!candidate.folded) return candidate.uid
        }
        return null
    }
}
