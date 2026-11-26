package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CasinoRepository
import com.example.engine.CardEngine
import com.example.engine.PlayingCard
import com.example.model.FriendEntry
import com.example.model.GameModeItem
import com.example.model.LeaderboardEntry
import com.example.model.MultiplayerRoom
import com.example.model.UiState
import com.example.model.UserMessage
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PracticeSeat(
    val id: String,
    val name: String,
    val isUser: Boolean,
    val coins: Long,
    val cards: List<PlayingCard>,
    val seen: Boolean,
    val folded: Boolean,
    val currentBet: Long,
    val handLabel: String = "",
    val lastAction: String = ""
)

data class PracticeTableState(
    val gameTitle: String = "3 Patti Poker",
    val bootAmount: Long = 500L,
    val pot: Long = 0L,
    val currentStake: Long = 500L,
    val roundNumber: Int = 0,
    val isDealing: Boolean = false,
    val dealtCount: Int = 0,
    val activeTurnIndex: Int = 0,
    val isShowdown: Boolean = false,
    val winnerId: String? = null,
    val winnerName: String = "",
    val winnerHand: String = "",
    val statusBanner: String = "Tap Deal to start a practice hand",
    val seats: List<PracticeSeat> = emptyList()
)

data class AppSettingsState(
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val fastAnimations: Boolean = false
)

class CasinoViewModel(
    private val repository: CasinoRepository,
    val currentUserId: String
) : ViewModel() {

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            val root = fsErr ?: error
            Log.w(TAG, "Profile stream error", root)
            emit(UiState.Error(root.message ?: "Failed to load player profile"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> = repository.observeLeaderboard()
        .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            val root = fsErr ?: error
            Log.w(TAG, "Leaderboard stream error", root)
            emit(UiState.Error(root.message ?: "Failed to load rankings"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val friendsState: StateFlow<UiState<List<FriendEntry>>> = repository.observeFriends(currentUserId)
        .map<List<FriendEntry>, UiState<List<FriendEntry>>> { UiState.Success(it) }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            val root = fsErr ?: error
            Log.w(TAG, "Friends stream error", root)
            emit(UiState.Error(root.message ?: "Failed to load friends"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val messagesState: StateFlow<UiState<List<UserMessage>>> = repository.observeMessages(currentUserId)
        .map<List<UserMessage>, UiState<List<UserMessage>>> { UiState.Success(it) }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            val root = fsErr ?: error
            Log.w(TAG, "Messages stream error", root)
            emit(UiState.Error(root.message ?: "Failed to load messages"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val myRoomsState: StateFlow<UiState<List<MultiplayerRoom>>> = repository.observeMyRooms(currentUserId)
        .map<List<MultiplayerRoom>, UiState<List<MultiplayerRoom>>> { UiState.Success(it) }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            val root = fsErr ?: error
            Log.w(TAG, "Rooms stream error", root)
            emit(UiState.Error(root.message ?: "Failed to load active rooms"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    private val _activeRoomState = MutableStateFlow<UiState<MultiplayerRoom?>>(UiState.Loading)
    val activeRoomState: StateFlow<UiState<MultiplayerRoom?>> = _activeRoomState.asStateFlow()

    private val _practiceTable = MutableStateFlow(PracticeTableState())
    val practiceTable: StateFlow<PracticeTableState> = _practiceTable.asStateFlow()

    private val _settings = MutableStateFlow(AppSettingsState())
    val settings: StateFlow<AppSettingsState> = _settings.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private var roomJob: Job? = null
    private var practiceDealJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureProfileInitialized().onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Failed to initialize profile"
            }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun updateSettings(sound: Boolean? = null, vibration: Boolean? = null, fastAnim: Boolean? = null) {
        val current = _settings.value
        _settings.value = current.copy(
            soundEnabled = sound ?: current.soundEnabled,
            vibrationEnabled = vibration ?: current.vibrationEnabled,
            fastAnimations = fastAnim ?: current.fastAnimations
        )
    }

    fun claimFreeBonusChips(amount: Long = 10000L) {
        viewModelScope.launch {
            repository.updateWalletAndStats(coinDelta = amount, xpGain = 25L)
                .onSuccess { _toastMessage.value = "+${amount} Virtual Practice Chips added!" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Unable to claim chips" }
        }
    }

    fun claimFreeSpin(rewardCoins: Long) {
        viewModelScope.launch {
            repository.claimFreeSpinReward(rewardCoins)
                .onSuccess { _toastMessage.value = "Free Spin won +$rewardCoins Virtual Points!" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to record spin reward" }
        }
    }

    fun applyMiniGameResult(coinDelta: Long, xpGain: Long, won: Boolean) {
        viewModelScope.launch {
            repository.updateWalletAndStats(
                coinDelta = coinDelta,
                xpGain = xpGain,
                didPlay = true,
                didWin = won
            ).onFailure {
                _toastMessage.value = it.localizedMessage ?: "Sync failed"
            }
        }
    }

    fun bindEmail(email: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.bindEmail(email)
                .onSuccess {
                    _toastMessage.value = "Notification email bound!"
                    onSuccess()
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Invalid email" }
        }
    }

    fun bindAgentCode(code: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.bindAgentCode(code)
                .onSuccess {
                    _toastMessage.value = "Club code $code linked!"
                    onSuccess()
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Invalid code" }
        }
    }

    fun addFriend(friendCode: String) {
        viewModelScope.launch {
            repository.addFriendByCode(friendCode)
                .onSuccess { name -> _toastMessage.value = "Added $name to your Friends list!" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not add friend" }
        }
    }

    fun markMessageRead(id: String) {
        viewModelScope.launch {
            repository.markMessageRead(id)
        }
    }

    fun submitSupport(subject: String, body: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.submitSupportMessage(subject, body)
                .onSuccess {
                    _toastMessage.value = "Support message logged to your inbox."
                    onDone()
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to send support message" }
        }
    }

    // --- ONLINE MULTIPLAYER ---

    fun createAndEnterRoom(mode: GameModeItem, onRoomReady: (String) -> Unit) {
        val profile = (profileState.value as? UiState.Success)?.data ?: run {
            _toastMessage.value = "Profile still loading..."
            return
        }
        viewModelScope.launch {
            repository.createRoom(profile, mode.title, mode.defaultBoot)
                .onSuccess { code ->
                    watchRoom(code)
                    onRoomReady(code)
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to create room" }
        }
    }

    fun joinRoom(roomCode: String, onRoomReady: (String) -> Unit) {
        val profile = (profileState.value as? UiState.Success)?.data ?: run {
            _toastMessage.value = "Profile still loading..."
            return
        }
        viewModelScope.launch {
            repository.joinRoomByCode(profile, roomCode)
                .onSuccess { code ->
                    watchRoom(code)
                    onRoomReady(code)
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to join room" }
        }
    }

    fun watchRoom(roomCode: String) {
        roomJob?.cancel()
        _activeRoomState.value = UiState.Loading
        roomJob = viewModelScope.launch {
            repository.observeRoom(roomCode)
                .map<MultiplayerRoom?, UiState<MultiplayerRoom?>> { UiState.Success(it) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val root = fsErr ?: error
                    emit(UiState.Error(root.message ?: "Room sync error"))
                }
                .collect { _activeRoomState.value = it }
        }
    }

    fun startOnlineRound(room: MultiplayerRoom) {
        viewModelScope.launch {
            repository.startOnlineRound(room)
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not start round" }
        }
    }

    fun performOnlineAction(room: MultiplayerRoom, action: String) {
        viewModelScope.launch {
            val prevPot = room.pot
            repository.performOnlineAction(room, action)
                .onSuccess {
                    // Deduct local user's virtual wallet bet or reward on showdown if applicable
                    if (action == "CHAAL" || action == "RAISE" || action == "SHOW") {
                        val me = room.parsedSeats().firstOrNull { it.uid == currentUserId }
                        val stake = if (action == "RAISE") room.currentStake * 2 else room.currentStake
                        val cost = if (me?.seen == true) stake * 2 else stake
                        repository.updateWalletAndStats(coinDelta = -cost, xpGain = 15L)
                    }
                    if (action == "SHOW") {
                        val active = room.parsedSeats().filter { !it.folded }
                        val winner = active.maxByOrNull { seat ->
                            val cards = seat.cards.mapNotNull { PlayingCard.decode(it) }
                            CardEngine.evaluateTeenPatti(cards).score
                        }
                        if (winner?.uid == currentUserId) {
                            repository.updateWalletAndStats(
                                coinDelta = prevPot + room.currentStake,
                                xpGain = 80L,
                                didPlay = true,
                                didWin = true
                            )
                        } else {
                            repository.updateWalletAndStats(coinDelta = 0L, xpGain = 20L, didPlay = true, didWin = false)
                        }
                    }
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Action failed" }
        }
    }

    fun closeOnlineRoom(roomCode: String) {
        viewModelScope.launch {
            repository.closeRoom(roomCode)
        }
    }

    // --- OFFLINE PRACTICE TEEN PATTI TABLE ---

    fun startPracticeTable(mode: GameModeItem) {
        val profile = (profileState.value as? UiState.Success)?.data
        val userName = profile?.displayName ?: "You"
        val userCoins = profile?.coins ?: 100000L
        val isHeadsUp = mode.id == "sd_deluxe_poker"

        val initialSeats = buildList {
            add(PracticeSeat(currentUserId, userName, true, userCoins, emptyList(), false, false, 0L))
            add(PracticeSeat("bot_1", "Vikram Royal", false, 84500L, emptyList(), false, false, 0L))
            if (!isHeadsUp) {
                add(PracticeSeat("bot_2", "Ananya VIP", false, 112000L, emptyList(), false, false, 0L))
                add(PracticeSeat("bot_3", "Rohan Ace", false, 68200L, emptyList(), false, false, 0L))
            }
        }
        _practiceTable.value = PracticeTableState(
            gameTitle = mode.title,
            bootAmount = mode.defaultBoot,
            currentStake = mode.defaultBoot,
            seats = initialSeats,
            statusBanner = "Tap Deal Cards to begin ${mode.title}"
        )
        dealPracticeRound()
    }

    fun dealPracticeRound() {
        practiceDealJob?.cancel()
        val state = _practiceTable.value
        val profile = (profileState.value as? UiState.Success)?.data
        val currentCoins = profile?.coins ?: state.seats.firstOrNull { it.isUser }?.coins ?: 100000L
        val boot = state.bootAmount

        if (currentCoins < boot) {
            _toastMessage.value = "Low virtual points! Tap + to claim free practice chips."
            return
        }

        val deck = CardEngine.createShuffledDeck()
        var idx = 0
        val newSeats = state.seats.map { seat ->
            val hand = listOf(deck[idx++], deck[idx++], deck[idx++])
            val eval = CardEngine.evaluateTeenPatti(hand)
            seat.copy(
                coins = if (seat.isUser) (currentCoins - boot).coerceAtLeast(0L) else (seat.coins - boot).coerceAtLeast(1000L),
                cards = hand,
                seen = false,
                folded = false,
                currentBet = boot,
                handLabel = eval.tier.label,
                lastAction = "Boot $boot"
            )
        }

        viewModelScope.launch {
            repository.updateWalletAndStats(coinDelta = -boot, xpGain = 10L)
        }

        _practiceTable.value = state.copy(
            pot = boot * newSeats.size,
            currentStake = boot,
            roundNumber = state.roundNumber + 1,
            isDealing = true,
            dealtCount = 0,
            activeTurnIndex = 0,
            isShowdown = false,
            winnerId = null,
            winnerName = "",
            winnerHand = "",
            statusBanner = "Dealing 3 cards to each seat...",
            seats = newSeats
        )

        practiceDealJob = viewModelScope.launch {
            val stepDelay = if (_settings.value.fastAnimations) 90L else 170L
            for (count in 1..3) {
                delay(stepDelay)
                _practiceTable.value = _practiceTable.value.copy(dealtCount = count)
            }
            _practiceTable.value = _practiceTable.value.copy(
                isDealing = false,
                statusBanner = "Your Turn — Play Blind or See Cards!"
            )
        }
    }

    fun seePracticeCards() {
        val state = _practiceTable.value
        if (state.isDealing || state.isShowdown) return
        val seats = state.seats.map {
            if (it.isUser) it.copy(seen = true, lastAction = "Seen") else it
        }
        _practiceTable.value = state.copy(
            seats = seats,
            statusBanner = "Cards revealed! Stakes are now 2x for Seen play."
        )
    }

    fun userPracticeAction(action: String) {
        val state = _practiceTable.value
        if (state.isDealing || state.isShowdown || state.activeTurnIndex != 0) return
        val seats = state.seats.toMutableList()
        val userSeat = seats[0]

        when (action) {
            "PACK" -> {
                seats[0] = userSeat.copy(folded = true, lastAction = "Packed")
                // Bot wins immediately or bots play out and pick best remaining
                finishPracticeShowdown(seats, state.pot, packedByUser = true)
                return
            }
            "CHAAL", "RAISE" -> {
                val baseStake = if (action == "RAISE") state.currentStake * 2 else state.currentStake
                val cost = if (userSeat.seen) baseStake * 2 else baseStake
                if (userSeat.coins < cost) {
                    _toastMessage.value = "Not enough virtual points for this bet. Try Pack or Show, or claim free chips!"
                    return
                }
                seats[0] = userSeat.copy(
                    coins = userSeat.coins - cost,
                    currentBet = userSeat.currentBet + cost,
                    lastAction = if (action == "RAISE") "Raise $cost" else if (userSeat.seen) "Chaal $cost" else "Blind $cost"
                )
                viewModelScope.launch {
                    repository.updateWalletAndStats(coinDelta = -cost, xpGain = 15L)
                }
                val newPot = state.pot + cost
                _practiceTable.value = state.copy(
                    pot = newPot,
                    currentStake = baseStake,
                    seats = seats,
                    activeTurnIndex = 1,
                    statusBanner = "Opponents thinking..."
                )
                runBotTurns()
            }
            "SHOW" -> {
                val cost = if (userSeat.seen) state.currentStake * 2 else state.currentStake
                val actualCost = cost.coerceAtMost(userSeat.coins)
                seats[0] = userSeat.copy(
                    seen = true,
                    coins = userSeat.coins - actualCost,
                    currentBet = userSeat.currentBet + actualCost,
                    lastAction = "Show!"
                )
                if (actualCost > 0) {
                    viewModelScope.launch {
                        repository.updateWalletAndStats(coinDelta = -actualCost, xpGain = 15L)
                    }
                }
                finishPracticeShowdown(seats, state.pot + actualCost, packedByUser = false)
            }
        }
    }

    private fun runBotTurns() {
        practiceDealJob?.cancel()
        practiceDealJob = viewModelScope.launch {
            val pause = if (_settings.value.fastAnimations) 280L else 550L
            var state = _practiceTable.value
            val seats = state.seats.toMutableList()
            var pot = state.pot
            var stake = state.currentStake

            for (i in 1 until seats.size) {
                if (seats[i].folded) continue
                _practiceTable.value = state.copy(
                    activeTurnIndex = i,
                    statusBanner = "${seats[i].name} is playing..."
                )
                delay(pause)
                val bot = seats[i]
                val eval = CardEngine.evaluateTeenPatti(bot.cards)
                val activeCount = seats.count { !it.folded }

                val shouldSee = !bot.seen && (eval.tier.rankOrder >= 2 || kotlin.random.Random.nextFloat() < 0.45f)
                val isSeenNow = bot.seen || shouldSee
                val shouldFold = activeCount > 2 && eval.tier.rankOrder == 1 &&
                    bot.cards.maxOf { it.rank.value } < 10 &&
                    kotlin.random.Random.nextFloat() < 0.35f

                if (shouldFold) {
                    seats[i] = bot.copy(folded = true, seen = isSeenNow, lastAction = "Packed")
                } else {
                    val cost = if (isSeenNow) stake * 2 else stake
                    pot += cost
                    seats[i] = bot.copy(
                        seen = isSeenNow,
                        coins = (bot.coins - cost).coerceAtLeast(1000L),
                        currentBet = bot.currentBet + cost,
                        lastAction = if (isSeenNow) "Chaal $cost" else "Blind $cost"
                    )
                }
                state = _practiceTable.value.copy(pot = pot, seats = seats.toList())
                _practiceTable.value = state
            }

            val active = seats.filter { !it.folded }
            if (active.size <= 1) {
                finishPracticeShowdown(seats, pot, packedByUser = seats[0].folded)
            } else {
                _practiceTable.value = _practiceTable.value.copy(
                    activeTurnIndex = 0,
                    pot = pot,
                    seats = seats,
                    statusBanner = "Your Turn — Chaal, Raise, or Show!"
                )
            }
        }
    }

    private fun finishPracticeShowdown(
        seats: MutableList<PracticeSeat>,
        pot: Long,
        packedByUser: Boolean
    ) {
        val revealed = seats.map { it.copy(seen = true) }.toMutableList()
        val active = revealed.filter { !it.folded }
        val winner = active.maxByOrNull { CardEngine.evaluateTeenPatti(it.cards).score } ?: revealed.first()
        val winIdx = revealed.indexOfFirst { it.id == winner.id }
        if (winIdx >= 0) {
            revealed[winIdx] = revealed[winIdx].copy(coins = revealed[winIdx].coins + pot)
        }
        val userWon = winner.isUser
        viewModelScope.launch {
            repository.updateWalletAndStats(
                coinDelta = if (userWon) pot else 0L,
                xpGain = if (userWon) 90L else 25L,
                didPlay = true,
                didWin = userWon
            )
        }
        val banner = if (packedByUser) {
            "${winner.name} wins ${pot} pts (${winner.handLabel})"
        } else if (userWon) {
            "You Won +${pot} pts with ${winner.handLabel}!"
        } else {
            "${winner.name} wins ${pot} pts with ${winner.handLabel}"
        }
        _practiceTable.value = _practiceTable.value.copy(
            pot = pot,
            isDealing = false,
            isShowdown = true,
            winnerId = winner.id,
            winnerName = winner.name,
            winnerHand = winner.handLabel,
            statusBanner = banner,
            seats = revealed
        )
    }

    private companion object {
        const val TAG = "CasinoVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
