package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Royal Player",
    val photoUrl: String = "",
    val email: String = "",
    val boundEmail: String = "",
    val friendCode: String = "TP0000",
    val agentCode: String = "",
    val coins: Long = 100000L,
    val xp: Long = 0L,
    val level: Long = 1L,
    val gamesPlayed: Long = 0L,
    val gamesWon: Long = 0L,
    @ServerTimestamp val lastFreeSpinAt: Timestamp? = null,
    @ServerTimestamp val lastDailyBonusAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val friendCode: String = "",
    val coins: Long = 0L,
    val level: Long = 1L,
    val gamesWon: Long = 0L,
    val publicVisible: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FriendEntry(
    @DocumentId val id: String = "",
    val friendUid: String = "",
    val displayName: String = "",
    val friendCode: String = "",
    val level: Long = 1L,
    val coins: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserMessage(
    @DocumentId val id: String = "",
    val sender: String = "Royal Club",
    val subject: String = "",
    val body: String = "",
    val category: String = "inbox",
    val readStatus: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoomSeat(
    val uid: String = "",
    val name: String = "",
    val coins: Long = 0L,
    val cards: List<String> = emptyList(),
    val seen: Boolean = false,
    val folded: Boolean = false,
    val currentBet: Long = 0L,
    val handRank: String = ""
) {
    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "uid" to uid,
        "name" to name,
        "coins" to coins,
        "cards" to cards,
        "seen" to seen,
        "folded" to folded,
        "currentBet" to currentBet,
        "handRank" to handRank
    )

    companion object {
        fun fromRawMap(raw: Map<*, *>): RoomSeat {
            val rawCards = (raw["cards"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            return RoomSeat(
                uid = raw["uid"] as? String ?: "",
                name = raw["name"] as? String ?: "Player",
                coins = (raw["coins"] as? Number)?.toLong() ?: 0L,
                cards = rawCards,
                seen = raw["seen"] as? Boolean ?: false,
                folded = raw["folded"] as? Boolean ?: false,
                currentBet = (raw["currentBet"] as? Number)?.toLong() ?: 0L,
                handRank = raw["handRank"] as? String ?: ""
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class MultiplayerRoom(
    @DocumentId val id: String = "",
    val roomCode: String = "",
    val hostId: String = "",
    val gameMode: String = "3 Patti Poker",
    val status: String = "waiting",
    val bootAmount: Long = 500L,
    val pot: Long = 0L,
    val currentStake: Long = 500L,
    val roundNumber: Long = 0L,
    val turnUid: String = "",
    val winnerUid: String = "",
    val winnerName: String = "",
    val winnerHand: String = "",
    val memberUids: List<String> = emptyList(),
    val seats: List<Map<String, Any>> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedSeats(): List<RoomSeat> = seats.map { RoomSeat.fromRawMap(it) }
}

enum class GameCategory {
    TEEN_PATTI_TABLE,
    PLUS_SLOTS,
    VIDEO_POKER,
    COLOR_PREDICTION,
    WILD_GEMS,
    FORTUNE,
    HUNT_ACE,
    FOUR_VS_ONE,
    GOLDEN_LAND,
    SUPER_ACE
}

data class GameModeItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val category: GameCategory,
    val supportsMultiplayer: Boolean,
    val defaultBoot: Long,
    val row: Int
)

val ALL_GAME_MODES: List<GameModeItem> = listOf(
    // Row 1 (7 tiles matching screenshot)
    GameModeItem("plus_slots", "PLUS SLOTS", "Royal Spin", "NEW", GameCategory.PLUS_SLOTS, false, 300L, 0),
    GameModeItem("t10", "T10", "10s Blitz Patti", "NEW", GameCategory.TEEN_PATTI_TABLE, true, 300L, 0),
    GameModeItem("poker", "POKER", "3-Card Showdown", "", GameCategory.TEEN_PATTI_TABLE, true, 1000L, 0),
    GameModeItem("wild_gems", "WILD GEMS", "3x3 Gem Match", "", GameCategory.WILD_GEMS, false, 200L, 0),
    GameModeItem("fortune", "FORTUNE", "Lucky Card Bonus", "", GameCategory.FORTUNE, false, 500L, 0),
    GameModeItem("color_prediction", "PREDICTION", "Color Practice", "", GameCategory.COLOR_PREDICTION, false, 250L, 0),
    GameModeItem("video_poker", "VIDEO POKER", "Jacks or Better", "", GameCategory.VIDEO_POKER, false, 500L, 0),
    // Row 2 (7 tiles matching screenshot)
    GameModeItem("all_in_poker", "ALL IN POKER", "Practice Only", "HOT", GameCategory.TEEN_PATTI_TABLE, false, 2000L, 1),
    GameModeItem("sd_deluxe_poker", "SD DELUXE POKER", "Heads-Up Deluxe", "HOT", GameCategory.TEEN_PATTI_TABLE, true, 1500L, 1),
    GameModeItem("hunt_ace", "HUNT ACE", "Find Golden Ace", "", GameCategory.HUNT_ACE, false, 300L, 1),
    GameModeItem("3_patti_poker", "3 PATTI POKER", "Classic 3-Card", "", GameCategory.TEEN_PATTI_TABLE, true, 500L, 1),
    GameModeItem("4_vs_1_poker", "4 VS 1 POKER", "4 Hands vs House", "", GameCategory.FOUR_VS_ONE, false, 500L, 1),
    GameModeItem("golden_land", "GOLDEN LAND", "Treasure Wheel", "", GameCategory.GOLDEN_LAND, false, 400L, 1),
    GameModeItem("super_ace", "SUPER ACE", "Ace Multiplier", "", GameCategory.SUPER_ACE, false, 500L, 1)
)
