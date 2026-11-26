package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.CardEngine
import com.example.engine.PlayingCard
import com.example.model.MultiplayerRoom
import com.example.model.RoomSeat
import com.example.model.UiState
import com.example.ui.theme.CasinoBackground
import com.example.ui.theme.CasinoGlossButton
import com.example.ui.theme.CrimsonCard
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonSurface
import com.example.ui.theme.CyanTop
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.FeltGreenCenter
import com.example.ui.theme.FeltGreenEdge
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCream
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldRich
import com.example.ui.theme.GoldCoinBadge
import com.example.ui.theme.OrangeTop
import com.example.ui.theme.PlayingCardView
import com.example.ui.theme.RoyalBlueBottom
import com.example.ui.theme.RoyalBlueTop
import com.example.ui.theme.RubyBottom
import com.example.ui.theme.RubyTop
import com.example.ui.theme.TextMutedGold
import com.example.ui.theme.TextWarmWhite
import com.example.ui.theme.formatCoins
import com.example.viewmodel.PracticeSeat
import com.example.viewmodel.PracticeTableState

@Composable
fun PracticeTeenPattiScreen(
    tableState: PracticeTableState,
    userBalance: Long,
    onBack: () -> Unit,
    onDealNext: () -> Unit,
    onSeeCards: () -> Unit,
    onAction: (String) -> Unit
) {
    val userSeat = tableState.seats.firstOrNull { it.isUser }
    val opponents = tableState.seats.filter { !it.isUser }
    val isUserTurn = !tableState.isDealing && !tableState.isShowdown && tableState.activeTurnIndex == 0 && userSeat?.folded == false

    CasinoBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar
            TableHeaderBar(
                title = tableState.gameTitle,
                subtitle = "Practice Table • Boot ${formatCoins(tableState.bootAmount)}",
                balance = userBalance,
                roomCode = null,
                onBack = onBack
            )

            // Opponents row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                opponents.forEachIndexed { idx, opp ->
                    val seatIndex = idx + 1
                    OpponentSeatCard(
                        name = opp.name,
                        coins = opp.coins,
                        cards = opp.cards,
                        dealtCount = tableState.dealtCount,
                        faceUp = tableState.isShowdown && !opp.folded,
                        seen = opp.seen,
                        folded = opp.folded,
                        isTurn = !tableState.isShowdown && !tableState.isDealing && tableState.activeTurnIndex == seatIndex,
                        isWinner = tableState.winnerId == opp.id,
                        statusLabel = opp.lastAction.ifBlank { if (opp.seen) "SEEN" else "BLIND" },
                        modifier = Modifier.weight(1f).padding(horizontal = 3.dp)
                    )
                }
            }

            // Center Felt Casino Table & Pot
            CasinoFeltCenter(
                pot = tableState.pot,
                currentStake = tableState.currentStake,
                statusBanner = tableState.statusBanner,
                isShowdown = tableState.isShowdown,
                winnerName = tableState.winnerName,
                winnerHand = tableState.winnerHand
            )

            // Player's own seat + 3 Cards
            if (userSeat != null) {
                val userEval = if (userSeat.cards.size == 3) {
                    CardEngine.evaluateTeenPatti(userSeat.cards).tier.label
                } else ""
                PlayerSeatArea(
                    name = userSeat.name,
                    cards = userSeat.cards,
                    dealtCount = tableState.dealtCount,
                    seen = userSeat.seen,
                    folded = userSeat.folded,
                    isTurn = isUserTurn,
                    isWinner = tableState.winnerId == userSeat.id,
                    handRank = if (userSeat.seen || tableState.isShowdown) userEval else "Blind Hand",
                    onSeeCards = onSeeCards
                )
            }

            // Action Bar
            if (tableState.isShowdown) {
                CasinoGlossButton(
                    text = "DEAL NEXT HAND",
                    testTag = "deal_next_hand_button",
                    topColor = EmeraldBright,
                    bottomColor = EmeraldDeep,
                    textColor = TextWarmWhite,
                    height = 52.dp,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onDealNext
                )
            } else {
                val betCost = if (userSeat?.seen == true) tableState.currentStake * 2 else tableState.currentStake
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CasinoGlossButton(
                        text = "Pack",
                        testTag = "pack_button",
                        topColor = RubyTop,
                        bottomColor = RubyBottom,
                        textColor = TextWarmWhite,
                        enabled = isUserTurn,
                        modifier = Modifier.weight(1f),
                        onClick = { onAction("PACK") }
                    )
                    CasinoGlossButton(
                        text = if (userSeat?.seen == true) "Chaal $betCost" else "Blind $betCost",
                        testTag = "chaal_button",
                        topColor = EmeraldBright,
                        bottomColor = EmeraldDeep,
                        textColor = TextWarmWhite,
                        enabled = isUserTurn,
                        modifier = Modifier.weight(1.3f),
                        onClick = { onAction("CHAAL") }
                    )
                    CasinoGlossButton(
                        text = "2x Raise",
                        testTag = "raise_button",
                        topColor = OrangeTop,
                        bottomColor = GoldDeep,
                        textColor = CrimsonDeep,
                        enabled = isUserTurn,
                        modifier = Modifier.weight(1.1f),
                        onClick = { onAction("RAISE") }
                    )
                    CasinoGlossButton(
                        text = "Show",
                        testTag = "show_button",
                        topColor = GoldBright,
                        bottomColor = GoldRich,
                        textColor = CrimsonDeep,
                        enabled = isUserTurn,
                        modifier = Modifier.weight(1f),
                        onClick = { onAction("SHOW") }
                    )
                }
            }
        }
    }
}

@Composable
fun OnlineTeenPattiScreen(
    roomState: UiState<MultiplayerRoom?>,
    currentUserId: String,
    userBalance: Long,
    onBack: () -> Unit,
    onStartRound: (MultiplayerRoom) -> Unit,
    onPerformAction: (MultiplayerRoom, String) -> Unit,
    onCloseRoom: (String) -> Unit,
    onCopiedRoomCode: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current

    CasinoBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            when (roomState) {
                is UiState.Loading -> {
                    TableHeaderBar("Online Room", "Connecting...", userBalance, null, onBack)
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = GoldBright)
                    }
                }
                is UiState.Error -> {
                    TableHeaderBar("Online Room", "Connection Error", userBalance, null, onBack)
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(roomState.message, color = RubyTop, textAlign = TextAlign.Center)
                    }
                }
                is UiState.Success -> {
                    val room = roomState.data
                    if (room == null) {
                        TableHeaderBar("Online Room", "Room Unavailable", userBalance, null, onBack)
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("This private room was closed or does not exist.", color = GoldCream)
                        }
                    } else {
                        val seats = room.parsedSeats()
                        val mySeat = seats.firstOrNull { it.uid == currentUserId }
                        val opponents = seats.filter { it.uid != currentUserId }
                        val isHost = room.hostId == currentUserId
                        val isMyTurn = room.status == "playing" && room.turnUid == currentUserId && mySeat?.folded == false

                        TableHeaderBar(
                            title = room.gameMode,
                            subtitle = "Private Room • ${seats.size}/4 Players",
                            balance = userBalance,
                            roomCode = room.roomCode,
                            onCopyCode = {
                                clipboard.setText(AnnotatedString(room.roomCode))
                                onCopiedRoomCode(room.roomCode)
                            },
                            onBack = onBack
                        )

                        // Opponents
                        if (opponents.isEmpty()) {
                            Surface(
                                color = CrimsonCard.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, GoldDeep),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Waiting for friends to join with code ${room.roomCode}...\nYou can also start a 1-player test round anytime.",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = GoldCream),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                opponents.forEach { opp ->
                                    val decoded = opp.cards.mapNotNull { PlayingCard.decode(it) }
                                    OpponentSeatCard(
                                        name = opp.name,
                                        coins = opp.coins,
                                        cards = decoded,
                                        dealtCount = decoded.size,
                                        faceUp = room.status == "showdown" && !opp.folded,
                                        seen = opp.seen,
                                        folded = opp.folded,
                                        isTurn = room.status == "playing" && room.turnUid == opp.uid,
                                        isWinner = room.winnerUid == opp.uid,
                                        statusLabel = if (opp.folded) "PACKED" else if (opp.seen) "SEEN" else "BLIND",
                                        modifier = Modifier.weight(1f).padding(horizontal = 3.dp)
                                    )
                                }
                            }
                        }

                        val banner = when (room.status) {
                            "waiting" -> "Lobby Open • Share code ${room.roomCode} with friends"
                            "showdown" -> "${room.winnerName} won ${formatCoins(room.pot)} pts (${room.winnerHand})!"
                            "finished" -> "Room closed"
                            else -> {
                                val turnName = seats.firstOrNull { it.uid == room.turnUid }?.name ?: "Player"
                                if (room.turnUid == currentUserId) "Your Turn • Choose Blind/See or Chaal" else "Waiting for $turnName..."
                            }
                        }

                        CasinoFeltCenter(
                            pot = room.pot,
                            currentStake = room.currentStake,
                            statusBanner = banner,
                            isShowdown = room.status == "showdown",
                            winnerName = room.winnerName,
                            winnerHand = room.winnerHand
                        )

                        if (mySeat != null) {
                            val myCards = mySeat.cards.mapNotNull { PlayingCard.decode(it) }
                            PlayerSeatArea(
                                name = mySeat.name,
                                cards = myCards,
                                dealtCount = myCards.size,
                                seen = mySeat.seen,
                                folded = mySeat.folded,
                                isTurn = isMyTurn,
                                isWinner = room.winnerUid == currentUserId,
                                handRank = if (mySeat.seen || room.status == "showdown") mySeat.handRank else "Blind Hand",
                                onSeeCards = {
                                    if (room.status == "playing" && !mySeat.seen && !mySeat.folded) {
                                        onPerformAction(room, "SEE")
                                    }
                                }
                            )
                        }

                        // Online Room Controls
                        when (room.status) {
                            "waiting", "showdown" -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (isHost) {
                                        CasinoGlossButton(
                                            text = if (room.status == "waiting") "START GAME" else "DEAL NEXT ROUND",
                                            testTag = "online_start_round_button",
                                            topColor = EmeraldBright,
                                            bottomColor = EmeraldDeep,
                                            textColor = TextWarmWhite,
                                            modifier = Modifier.weight(1.6f),
                                            onClick = { onStartRound(room) }
                                        )
                                        CasinoGlossButton(
                                            text = "Close",
                                            testTag = "online_close_room_button",
                                            topColor = RubyTop,
                                            bottomColor = RubyBottom,
                                            textColor = TextWarmWhite,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                onCloseRoom(room.roomCode)
                                                onBack()
                                            }
                                        )
                                    } else {
                                        Surface(
                                            color = CrimsonCard,
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, GoldRich),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "Waiting for host to deal the round...",
                                                color = GoldCream,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            "playing" -> {
                                val betCost = if (mySeat?.seen == true) room.currentStake * 2 else room.currentStake
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CasinoGlossButton(
                                        text = "Pack",
                                        testTag = "online_pack_button",
                                        topColor = RubyTop,
                                        bottomColor = RubyBottom,
                                        textColor = TextWarmWhite,
                                        enabled = isMyTurn,
                                        modifier = Modifier.weight(1f),
                                        onClick = { onPerformAction(room, "PACK") }
                                    )
                                    CasinoGlossButton(
                                        text = if (mySeat?.seen == true) "Chaal $betCost" else "Blind $betCost",
                                        testTag = "online_chaal_button",
                                        topColor = EmeraldBright,
                                        bottomColor = EmeraldDeep,
                                        textColor = TextWarmWhite,
                                        enabled = isMyTurn,
                                        modifier = Modifier.weight(1.3f),
                                        onClick = { onPerformAction(room, "CHAAL") }
                                    )
                                    CasinoGlossButton(
                                        text = "2x Raise",
                                        testTag = "online_raise_button",
                                        topColor = OrangeTop,
                                        bottomColor = GoldDeep,
                                        textColor = CrimsonDeep,
                                        enabled = isMyTurn,
                                        modifier = Modifier.weight(1.1f),
                                        onClick = { onPerformAction(room, "RAISE") }
                                    )
                                    CasinoGlossButton(
                                        text = "Show",
                                        testTag = "online_show_button",
                                        topColor = GoldBright,
                                        bottomColor = GoldRich,
                                        textColor = CrimsonDeep,
                                        enabled = isMyTurn,
                                        modifier = Modifier.weight(1f),
                                        onClick = { onPerformAction(room, "SHOW") }
                                    )
                                }
                            }
                            else -> {
                                CasinoGlossButton(
                                    text = "Back to Lobby",
                                    testTag = "online_back_lobby_button",
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = onBack
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TableHeaderBar(
    title: String,
    subtitle: String,
    balance: Long,
    roomCode: String?,
    onBack: () -> Unit,
    onCopyCode: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(CrimsonCard)
                    .border(1.dp, GoldRich, CircleShape)
                    .testTag("table_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to lobby",
                    tint = GoldBright
                )
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(color = GoldBright),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMutedGold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (roomCode != null && onCopyCode != null) {
            Surface(
                color = RoyalBlueBottom,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.2.dp, GoldBright),
                onClick = onCopyCode,
                modifier = Modifier.padding(end = 6.dp).testTag("room_code_copy_pill")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(roomCode, color = GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy room code", tint = GoldCream, modifier = Modifier.size(14.dp))
                }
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
                Text(
                    text = formatCoins(balance),
                    color = GoldBright,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun OpponentSeatCard(
    name: String,
    coins: Long,
    cards: List<PlayingCard>,
    dealtCount: Int,
    faceUp: Boolean,
    seen: Boolean,
    folded: Boolean,
    isTurn: Boolean,
    isWinner: Boolean,
    statusLabel: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = CrimsonCard.copy(alpha = if (folded) 0.55f else 0.92f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (isWinner || isTurn) 2.dp else 1.dp,
            color = when {
                isWinner -> GoldBright
                isTurn -> EmeraldBright
                else -> GoldDeep
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelMedium.copy(color = GoldCream),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(horizontalArrangement = Arrangement.spacedBy((-14).dp)) {
                for (i in 0 until 3) {
                    if (i < dealtCount) {
                        PlayingCardView(
                            card = cards.getOrNull(i),
                            faceUp = faceUp,
                            cardWidth = 34.dp,
                            cardHeight = 48.dp,
                            isHighlighted = isWinner
                        )
                    } else {
                        Spacer(Modifier.size(34.dp, 48.dp))
                    }
                }
            }
            Text(
                text = if (isWinner) "WINNER" else statusLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = when {
                        isWinner -> GoldBright
                        folded -> RubyTop
                        seen -> CyanTop
                        else -> EmeraldBright
                    },
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.sp
                ),
                maxLines = 1
            )
            Text(
                text = formatCoins(coins),
                style = MaterialTheme.typography.labelSmall.copy(color = TextMutedGold, fontSize = 9.sp),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CasinoFeltCenter(
    pot: Long,
    currentStake: Long,
    statusBanner: String,
    isShowdown: Boolean,
    winnerName: String,
    winnerHand: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .shadow(12.dp, RoundedCornerShape(74.dp), spotColor = GoldRich)
            .clip(RoundedCornerShape(74.dp))
            .background(
                Brush.radialGradient(listOf(FeltGreenCenter, FeltGreenEdge))
            )
            .border(
                width = 4.dp,
                brush = Brush.linearGradient(listOf(GoldBright, GoldDeep, GoldBright)),
                shape = RoundedCornerShape(74.dp)
            )
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = CrimsonDeep.copy(alpha = 0.85f),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, GoldBright)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                ) {
                    GoldCoinBadge(size = 20.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "POT: ${formatCoins(pot)}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = GoldBright,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
            }

            Text(
                text = "Current Stake: ${formatCoins(currentStake)} (Seen 2x)",
                style = MaterialTheme.typography.labelSmall.copy(color = GoldCream)
            )

            AnimatedVisibility(
                visible = isShowdown && winnerName.isNotBlank(),
                enter = fadeIn() + scaleIn()
            ) {
                Surface(
                    color = GoldBright,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "$winnerName • $winnerHand",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = CrimsonDeep,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            if (!isShowdown) {
                Text(
                    text = statusBanner,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextWarmWhite,
                        fontWeight = FontWeight.SemiBold
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun PlayerSeatArea(
    name: String,
    cards: List<PlayingCard>,
    dealtCount: Int,
    seen: Boolean,
    folded: Boolean,
    isTurn: Boolean,
    isWinner: Boolean,
    handRank: String,
    onSeeCards: () -> Unit
) {
    Surface(
        color = CrimsonSurface.copy(alpha = 0.92f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (isWinner || isTurn) 2.dp else 1.2.dp,
            color = if (isWinner) GoldBright else if (isTurn) EmeraldBright else GoldDeep
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$name (You)",
                    style = MaterialTheme.typography.titleMedium.copy(color = GoldBright)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (folded) "Packed" else handRank,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = if (seen) EmeraldBright else GoldCream,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(Modifier.height(6.dp))
                if (!seen && !folded && dealtCount == 3) {
                    CasinoGlossButton(
                        text = "SEE CARDS",
                        testTag = "see_cards_button",
                        topColor = RoyalBlueTop,
                        bottomColor = RoyalBlueBottom,
                        textColor = TextWarmWhite,
                        height = 40.dp,
                        leadingContent = {
                            Icon(Icons.Default.Visibility, contentDescription = null, tint = TextWarmWhite, modifier = Modifier.size(16.dp))
                        },
                        onClick = onSeeCards
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until 3) {
                    if (i < dealtCount) {
                        PlayingCardView(
                            card = cards.getOrNull(i),
                            faceUp = seen,
                            cardWidth = 56.dp,
                            cardHeight = 80.dp,
                            isHighlighted = isWinner
                        )
                    } else {
                        Spacer(Modifier.size(56.dp, 80.dp))
                    }
                }
            }
        }
    }
}
