package com.example.engine

enum class Suit(val code: Char, val symbol: String, val order: Int) {
    SPADES('S', "♠", 4),
    HEARTS('H', "♥", 3),
    DIAMONDS('D', "♦", 2),
    CLUBS('C', "♣", 1);

    companion object {
        fun fromCode(c: Char): Suit = entries.firstOrNull { it.code == c } ?: SPADES
    }
}

enum class Rank(val value: Int, val symbol: String) {
    TWO(2, "2"),
    THREE(3, "3"),
    FOUR(4, "4"),
    FIVE(5, "5"),
    SIX(6, "6"),
    SEVEN(7, "7"),
    EIGHT(8, "8"),
    NINE(9, "9"),
    TEN(10, "10"),
    JACK(11, "J"),
    QUEEN(12, "Q"),
    KING(13, "K"),
    ACE(14, "A");

    companion object {
        fun fromSymbol(s: String): Rank = entries.firstOrNull { it.symbol == s } ?: TWO
    }
}

data class PlayingCard(val rank: Rank, val suit: Suit) {
    fun encode(): String = "${rank.symbol}${suit.code}"

    companion object {
        fun decode(code: String): PlayingCard? {
            if (code.length < 2) return null
            val suit = Suit.fromCode(code.last())
            val rankStr = code.dropLast(1)
            val rank = Rank.fromSymbol(rankStr)
            return PlayingCard(rank, suit)
        }
    }
}

enum class TeenPattiHandTier(val rankOrder: Int, val label: String) {
    HIGH_CARD(1, "High Card"),
    PAIR(2, "Pair"),
    COLOR(3, "Color (Flush)"),
    SEQUENCE(4, "Sequence"),
    PURE_SEQUENCE(5, "Pure Sequence"),
    TRAIL(6, "Trail (Trio)")
}

data class TeenPattiEval(
    val tier: TeenPattiHandTier,
    val score: Long
)

object CardEngine {
    fun createShuffledDeck(): List<PlayingCard> {
        val deck = mutableListOf<PlayingCard>()
        for (suit in Suit.entries) {
            for (rank in Rank.entries) {
                deck.add(PlayingCard(rank, suit))
            }
        }
        return deck.shuffled()
    }

    fun evaluateTeenPatti(cards: List<PlayingCard>): TeenPattiEval {
        if (cards.size != 3) {
            return TeenPattiEval(TeenPattiHandTier.HIGH_CARD, 0L)
        }
        val sorted = cards.sortedByDescending { it.rank.value }
        val r0 = sorted[0].rank.value
        val r1 = sorted[1].rank.value
        val r2 = sorted[2].rank.value

        val isSameSuit = cards[0].suit == cards[1].suit && cards[1].suit == cards[2].suit
        val isTrio = r0 == r1 && r1 == r2
        val isAceLowSeq = (r0 == 14 && r1 == 3 && r2 == 2)
        val isNormalSeq = (r0 - r1 == 1 && r1 - r2 == 1)
        val isSeq = isNormalSeq || isAceLowSeq

        // Standard Teen Patti sequence ranking: A-K-Q highest, A-2-3 second highest, then K-Q-J down to 4-3-2
        val seqHighScore = when {
            r0 == 14 && r1 == 13 && r2 == 12 -> 140L
            isAceLowSeq -> 139L
            else -> r0.toLong()
        }

        val tier: TeenPattiHandTier
        val tieBreaker: Long

        when {
            isTrio -> {
                tier = TeenPattiHandTier.TRAIL
                tieBreaker = r0.toLong() * 10000L
            }
            isSeq && isSameSuit -> {
                tier = TeenPattiHandTier.PURE_SEQUENCE
                tieBreaker = seqHighScore * 10000L
            }
            isSeq -> {
                tier = TeenPattiHandTier.SEQUENCE
                tieBreaker = seqHighScore * 10000L
            }
            isSameSuit -> {
                tier = TeenPattiHandTier.COLOR
                tieBreaker = (r0 * 400L) + (r1 * 20L) + r2
            }
            r0 == r1 || r1 == r2 -> {
                tier = TeenPattiHandTier.PAIR
                val pairRank = if (r0 == r1) r0 else r1
                val kicker = if (r0 == r1) r2 else r0
                tieBreaker = (pairRank * 100L) + kicker
            }
            else -> {
                tier = TeenPattiHandTier.HIGH_CARD
                tieBreaker = (r0 * 400L) + (r1 * 20L) + r2
            }
        }

        val totalScore = (tier.rankOrder.toLong() * 1_000_000L) + tieBreaker
        return TeenPattiEval(tier, totalScore)
    }

    fun evaluateVideoPoker(cards: List<PlayingCard>): Pair<String, Int> {
        if (cards.size != 5) return "No Hand" to 0
        val counts = cards.groupingBy { it.rank.value }.eachCount()
        val freqs = counts.values.sortedDescending()
        val isFlush = cards.all { it.suit == cards.first().suit }
        val sortedRanks = cards.map { it.rank.value }.distinct().sorted()
        val isWheel = sortedRanks == listOf(2, 3, 4, 5, 14)
        val isStraight = sortedRanks.size == 5 && ((sortedRanks.last() - sortedRanks.first() == 4) || isWheel)

        return when {
            isFlush && sortedRanks == listOf(10, 11, 12, 13, 14) -> "Royal Flush" to 250
            isFlush && isStraight -> "Straight Flush" to 50
            freqs == listOf(4, 1) -> "Four of a Kind" to 25
            freqs == listOf(3, 2) -> "Full House" to 9
            isFlush -> "Flush" to 6
            isStraight -> "Straight" to 4
            freqs == listOf(3, 1, 1) -> "Three of a Kind" to 3
            freqs == listOf(2, 2, 1) -> "Two Pair" to 2
            counts.any { (rank, count) -> count == 2 && rank >= 11 } -> "Jacks or Better" to 1
            else -> "No Prize" to 0
        }
    }
}
