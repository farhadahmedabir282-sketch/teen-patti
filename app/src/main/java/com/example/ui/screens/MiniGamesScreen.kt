package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.CardEngine
import com.example.engine.PlayingCard
import com.example.engine.Rank
import com.example.engine.Suit
import com.example.model.GameCategory
import com.example.model.GameModeItem
import com.example.ui.theme.CasinoBackground
import com.example.ui.theme.CasinoGlossButton
import com.example.ui.theme.CrimsonCard
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonSurface
import com.example.ui.theme.CyanTop
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCoinBadge
import com.example.ui.theme.GoldCream
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldRich
import com.example.ui.theme.OrangeTop
import com.example.ui.theme.PlayingCardView
import com.example.ui.theme.PurpleTop
import com.example.ui.theme.RoyalBlueBottom
import com.example.ui.theme.RoyalBlueTop
import com.example.ui.theme.RubyBottom
import com.example.ui.theme.RubyTop
import com.example.ui.theme.TextMutedGold
import com.example.ui.theme.TextWarmWhite
import com.example.ui.theme.formatCoins
import kotlin.random.Random

@Composable
fun MiniGameScreen(
    game: GameModeItem,
    userBalance: Long,
    onBack: () -> Unit,
    onApplyResult: (coinDelta: Long, xpGain: Long, won: Boolean) -> Unit
) {
    CasinoBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(CrimsonCard)
                            .border(1.dp, GoldRich, CircleShape)
                            .testTag("minigame_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = GoldBright)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(game.title, style = MaterialTheme.typography.titleLarge.copy(color = GoldBright))
                        Text("${game.subtitle} • Virtual Points Only", style = MaterialTheme.typography.labelSmall.copy(color = TextMutedGold))
                    }
                }
                Surface(
                    color = CrimsonDeep,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.2.dp, GoldRich)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        GoldCoinBadge(size = 18.dp)
                        Spacer(Modifier.width(5.dp))
                        Text(formatCoins(userBalance), color = GoldBright, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.TopCenter
            ) {
                when (game.category) {
                    GameCategory.PLUS_SLOTS, GameCategory.WILD_GEMS -> WildGemsBoard(userBalance, game.defaultBoot, onApplyResult)
                    GameCategory.VIDEO_POKER -> VideoPokerBoard(userBalance, game.defaultBoot, onApplyResult)
                    GameCategory.COLOR_PREDICTION -> ColorPredictionBoard(userBalance, game.defaultBoot, onApplyResult)
                    GameCategory.HUNT_ACE -> HuntAceBoard(userBalance, game.defaultBoot, onApplyResult)
                    GameCategory.FOUR_VS_ONE -> FourVsOneBoard(userBalance, game.defaultBoot, onApplyResult)
                    GameCategory.GOLDEN_LAND -> GoldenLandBoard(userBalance, game.defaultBoot, onApplyResult)
                    GameCategory.FORTUNE, GameCategory.SUPER_ACE -> LuckyCardsMultiplierBoard(game.title, userBalance, game.defaultBoot, onApplyResult)
                    GameCategory.TEEN_PATTI_TABLE -> Unit
                }
            }
        }
    }
}

@Composable
private fun VideoPokerBoard(
    balance: Long,
    stake: Long,
    onResult: (Long, Long, Boolean) -> Unit
) {
    var deck by remember { mutableStateOf(CardEngine.createShuffledDeck()) }
    var hand by remember { mutableStateOf<List<PlayingCard>>(emptyList()) }
    val held = remember { mutableStateListOf(false, false, false, false, false) }
    var phase by remember { mutableIntStateOf(0) } // 0 = ready, 1 = dealt (hold), 2 = finished
    var statusText by remember { mutableStateOf("Tap Deal 5 Cards to play Jacks or Better (Virtual Stake: $stake)") }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            color = CrimsonSurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, GoldRich),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(statusText, color = GoldCream, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (i in 0 until 5) {
                        val card = hand.getOrNull(i)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            PlayingCardView(
                                card = card,
                                faceUp = card != null,
                                cardWidth = 54.dp,
                                cardHeight = 78.dp,
                                isHighlighted = held[i],
                                modifier = Modifier.clickable(enabled = phase == 1) {
                                    held[i] = !held[i]
                                }
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (held[i]) "HELD" else if (phase == 1) "TAP HOLD" else "",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (held[i]) EmeraldBright else TextMutedGold,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                    }
                }
            }
        }

        if (phase != 1) {
            CasinoGlossButton(
                text = "DEAL 5 CARDS ($stake pts)",
                testTag = "vp_deal_button",
                topColor = EmeraldBright,
                bottomColor = EmeraldDeep,
                textColor = TextWarmWhite,
                enabled = balance >= stake,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val freshDeck = CardEngine.createShuffledDeck()
                    deck = freshDeck.drop(5)
                    hand = freshDeck.take(5)
                    for (i in 0 until 5) held[i] = false
                    phase = 1
                    onResult(-stake, 10L, false)
                    statusText = "Tap cards to HOLD, then press DRAW!"
                }
            )
        } else {
            CasinoGlossButton(
                text = "DRAW REPLACEMENTS",
                testTag = "vp_draw_button",
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    var nextIdx = 0
                    val updated = hand.mapIndexed { idx, card ->
                        if (held[idx]) card else deck[nextIdx++]
                    }
                    hand = updated
                    phase = 2
                    val (label, mult) = CardEngine.evaluateVideoPoker(updated)
                    val payout = stake * mult
                    if (payout > 0) {
                        onResult(payout, 60L, true)
                        statusText = "$label! Won +${formatCoins(payout)} Virtual Points!"
                    } else {
                        statusText = "$label — Deal again!"
                    }
                }
            )
        }
    }
}

@Composable
private fun ColorPredictionBoard(
    balance: Long,
    stake: Long,
    onResult: (Long, Long, Boolean) -> Unit
) {
    var selectedColor by remember { mutableStateOf("RED") }
    var lastResult by remember { mutableStateOf("Pick Red (2x), Green (2x), or Violet (4x) for practice!") }
    var winningColor by remember { mutableStateOf<String?>(null) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            color = CrimsonSurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, GoldRich),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Practice Only • Color Prediction", color = GoldBright, style = MaterialTheme.typography.titleMedium)
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(
                            when (winningColor) {
                                "RED" -> RubyTop
                                "GREEN" -> EmeraldBright
                                "VIOLET" -> PurpleTop
                                else -> CrimsonDeep
                            }
                        )
                        .border(3.dp, GoldBright, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(winningColor ?: "?", color = TextWarmWhite, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                }
                Text(lastResult, color = GoldCream, textAlign = TextAlign.Center)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("RED" to RubyTop, "GREEN" to EmeraldBright, "VIOLET" to PurpleTop).forEach { (name, col) ->
                        Surface(
                            color = col.copy(alpha = if (selectedColor == name) 1f else 0.45f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(2.dp, if (selectedColor == name) GoldBright else GoldDeep),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clickable { selectedColor = name }
                                .testTag("color_pick_$name")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(name, color = TextWarmWhite, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }
        CasinoGlossButton(
            text = "PREDICT & SPIN ($stake pts)",
            testTag = "color_spin_button",
            enabled = balance >= stake,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val roll = Random.nextInt(100)
                val outcome = when {
                    roll < 42 -> "RED"
                    roll < 84 -> "GREEN"
                    else -> "VIOLET"
                }
                winningColor = outcome
                if (outcome == selectedColor) {
                    val mult = if (outcome == "VIOLET") 4L else 2L
                    val net = stake * (mult - 1L)
                    onResult(net, 45L, true)
                    lastResult = "Hit $outcome! Won +${formatCoins(stake * mult)} Virtual Points!"
                } else {
                    onResult(-stake, 15L, false)
                    lastResult = "Result was $outcome. Try again!"
                }
            }
        )
    }
}

@Composable
private fun WildGemsBoard(
    balance: Long,
    stake: Long,
    onResult: (Long, Long, Boolean) -> Unit
) {
    val gems = remember { listOf("💎", "👑", "🔥", "🍀", "⭐") }
    var grid by remember { mutableStateOf(List(9) { gems[it % gems.size] }) }
    var message by remember { mutableStateOf("Match 3 gems in any row to win up to 5x virtual points!") }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            color = CrimsonSurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(2.dp, GoldBright),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(message, color = GoldCream, textAlign = TextAlign.Center)
                for (r in 0 until 3) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (c in 0 until 3) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CrimsonDeep)
                                    .border(1.5.dp, GoldRich, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(grid[r * 3 + c], fontSize = 32.sp)
                            }
                        }
                    }
                }
            }
        }
        CasinoGlossButton(
            text = "SPIN WILD GEMS ($stake pts)",
            testTag = "wild_gems_spin_button",
            enabled = balance >= stake,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val next = List(9) { gems[Random.nextInt(gems.size)] }
                grid = next
                val rowWin = (0 until 3).any { r ->
                    next[r * 3] == next[r * 3 + 1] && next[r * 3 + 1] == next[r * 3 + 2]
                }
                val hasTwoDiamonds = next.count { it == "💎" } >= 3
                if (rowWin || hasTwoDiamonds) {
                    val mult = if (rowWin) 4L else 2L
                    onResult(stake * mult, 50L, true)
                    message = "Gem Match! Won +${formatCoins(stake * (mult + 1L))} Virtual Points!"
                } else {
                    onResult(-stake, 15L, false)
                    message = "No row match yet — spin again!"
                }
            }
        )
    }
}

@Composable
private fun HuntAceBoard(
    balance: Long,
    stake: Long,
    onResult: (Long, Long, Boolean) -> Unit
) {
    var aceIndex by remember { mutableIntStateOf(Random.nextInt(3)) }
    var pickedIndex by remember { mutableStateOf<Int?>(null) }
    var message by remember { mutableStateOf("Pick the card hiding the Golden Ace of Spades for 3x points!") }

    val cards = remember(aceIndex) {
        List(3) { idx ->
            if (idx == aceIndex) PlayingCard(Rank.ACE, Suit.SPADES)
            else PlayingCard(Rank.SEVEN, if (idx == 0) Suit.CLUBS else Suit.DIAMONDS)
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            color = CrimsonSurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, GoldBright),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(message, color = GoldCream, textAlign = TextAlign.Center)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (i in 0 until 3) {
                        PlayingCardView(
                            card = cards[i],
                            faceUp = pickedIndex != null,
                            cardWidth = 74.dp,
                            cardHeight = 104.dp,
                            isHighlighted = pickedIndex == i,
                            modifier = Modifier
                                .testTag("hunt_ace_card_$i")
                                .clickable(enabled = pickedIndex == null && balance >= stake) {
                                    pickedIndex = i
                                    if (i == aceIndex) {
                                        onResult(stake * 2L, 50L, true)
                                        message = "Found the Ace! Won +${formatCoins(stake * 3L)} Virtual Points!"
                                    } else {
                                        onResult(-stake, 15L, false)
                                        message = "Not the Ace! Shuffle and try again."
                                    }
                                }
                        )
                    }
                }
            }
        }
        if (pickedIndex != null) {
            CasinoGlossButton(
                text = "SHUFFLE AGAIN",
                testTag = "hunt_ace_reset_button",
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    aceIndex = Random.nextInt(3)
                    pickedIndex = null
                    message = "Pick the card hiding the Golden Ace of Spades!"
                }
            )
        }
    }
}

@Composable
private fun FourVsOneBoard(
    balance: Long,
    stake: Long,
    onResult: (Long, Long, Boolean) -> Unit
) {
    var pickedSeat by remember { mutableIntStateOf(0) }
    var houseCards by remember { mutableStateOf<List<PlayingCard>>(emptyList()) }
    var seatHands by remember { mutableStateOf<List<List<PlayingCard>>>(emptyList()) }
    var summary by remember { mutableStateOf("Pick Seat 1–4 and challenge the House 3-Card hand!") }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            color = CrimsonSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, GoldBright),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(summary, color = GoldCream, textAlign = TextAlign.Center)
                Text("HOUSE HAND", color = RubyTop, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in 0 until 3) {
                        PlayingCardView(
                            card = houseCards.getOrNull(i),
                            faceUp = houseCards.isNotEmpty(),
                            cardWidth = 46.dp,
                            cardHeight = 64.dp
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (s in 0 until 4) {
                        val cards = seatHands.getOrNull(s) ?: emptyList()
                        Surface(
                            color = CrimsonCard,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(2.dp, if (pickedSeat == s) GoldBright else GoldDeep),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { pickedSeat = s }
                                .testTag("4v1_seat_$s")
                        ) {
                            Column(
                                modifier = Modifier.padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Seat ${s + 1}", color = GoldCream, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (cards.isEmpty()) "TAP" else CardEngine.evaluateTeenPatti(cards).tier.label.take(8),
                                    color = if (pickedSeat == s) EmeraldBright else TextMutedGold,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }
        CasinoGlossButton(
            text = "BATTLE HOUSE WITH SEAT ${pickedSeat + 1} ($stake pts)",
            testTag = "4v1_play_button",
            enabled = balance >= stake,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val deck = CardEngine.createShuffledDeck()
                val h = deck.take(3)
                val hands = (0 until 4).map { idx -> deck.drop(3 + idx * 3).take(3) }
                houseCards = h
                seatHands = hands
                val houseScore = CardEngine.evaluateTeenPatti(h).score
                val myScore = CardEngine.evaluateTeenPatti(hands[pickedSeat]).score
                if (myScore >= houseScore) {
                    onResult(stake, 45L, true)
                    summary = "Seat ${pickedSeat + 1} beat the House! +${formatCoins(stake * 2)} pts"
                } else {
                    onResult(-stake, 15L, false)
                    summary = "House won (${CardEngine.evaluateTeenPatti(h).tier.label}). Try another seat!"
                }
            }
        )
    }
}

@Composable
private fun GoldenLandBoard(
    balance: Long,
    stake: Long,
    onResult: (Long, Long, Boolean) -> Unit
) {
    val opened = remember { mutableStateListOf<Int>() }
    var values by remember { mutableStateOf(listOf(0L, 600L, 1200L, 0L, 2500L, 400L).shuffled()) }
    var msg by remember { mutableStateOf("Open a Golden Chest for instant virtual bonus points!") }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            color = CrimsonSurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, GoldBright),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(msg, color = GoldCream, textAlign = TextAlign.Center)
                for (r in 0 until 2) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        for (c in 0 until 3) {
                            val idx = r * 3 + c
                            val isOpen = idx in opened
                            Surface(
                                color = if (isOpen) GoldDeep else CrimsonCard,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.5.dp, GoldBright),
                                modifier = Modifier
                                    .size(86.dp)
                                    .clickable(enabled = !isOpen && balance >= stake) {
                                        opened.add(idx)
                                        val reward = values[idx]
                                        if (reward > 0L) {
                                            onResult(reward - stake, 40L, true)
                                            msg = "Treasure found: +${formatCoins(reward)} pts!"
                                        } else {
                                            onResult(-stake, 15L, false)
                                            msg = "Empty chest! Open another or reset."
                                        }
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isOpen) {
                                        Text(
                                            text = if (values[idx] > 0) "+${values[idx]}" else "EMPTY",
                                            color = TextWarmWhite,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    } else {
                                        Icon(Icons.Default.EmojiEvents, contentDescription = "Chest", tint = GoldBright, modifier = Modifier.size(34.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        CasinoGlossButton(
            text = "RESET TREASURE BOARD",
            testTag = "golden_land_reset_button",
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                opened.clear()
                values = listOf(0L, 600L, 1200L, 0L, 2500L, 400L).shuffled()
                msg = "Pick any chest ($stake pts per open)!"
            }
        )
    }
}

@Composable
private fun LuckyCardsMultiplierBoard(
    title: String,
    balance: Long,
    stake: Long,
    onResult: (Long, Long, Boolean) -> Unit
) {
    var drawn by remember { mutableStateOf<List<PlayingCard>>(emptyList()) }
    var msg by remember { mutableStateOf("Draw 3 Lucky Cards — Aces multiply your virtual points up to 5x!") }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            color = CrimsonSurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, GoldBright),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge.copy(color = GoldBright))
                Text(msg, color = GoldCream, textAlign = TextAlign.Center)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (i in 0 until 3) {
                        PlayingCardView(
                            card = drawn.getOrNull(i),
                            faceUp = drawn.isNotEmpty(),
                            cardWidth = 70.dp,
                            cardHeight = 98.dp
                        )
                    }
                }
            }
        }
        CasinoGlossButton(
            text = "DRAW LUCKY HAND ($stake pts)",
            testTag = "lucky_draw_button",
            enabled = balance >= stake,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val cards = CardEngine.createShuffledDeck().take(3)
                drawn = cards
                val aces = cards.count { it.rank == Rank.ACE }
                val eval = CardEngine.evaluateTeenPatti(cards)
                val mult = when {
                    aces >= 2 -> 5L
                    aces == 1 -> 2L
                    eval.tier.rankOrder >= 3 -> 3L
                    else -> 0L
                }
                if (mult > 0L) {
                    val net = stake * mult
                    onResult(net, 50L, true)
                    msg = "${eval.tier.label} ($aces Aces)! Won +${formatCoins(stake * (mult + 1L))} pts!"
                } else {
                    onResult(-stake, 15L, false)
                    msg = "${eval.tier.label} — Draw again for Aces!"
                }
            }
        )
    }
}
