package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonPin
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.model.ALL_GAME_MODES
import com.example.model.FriendEntry
import com.example.model.GameModeItem
import com.example.model.LeaderboardEntry
import com.example.model.MultiplayerRoom
import com.example.model.UiState
import com.example.model.UserMessage
import com.example.model.UserProfile
import com.example.ui.theme.CasinoBackground
import com.example.ui.theme.CasinoGlossButton
import com.example.ui.theme.CrimsonCard
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonRich
import com.example.ui.theme.CrimsonSurface
import com.example.ui.theme.CyanTop
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCoinBadge
import com.example.ui.theme.GoldCream
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldRich
import com.example.ui.theme.GoldShimmerBorderBox
import com.example.ui.theme.MagentaTop
import com.example.ui.theme.OrangeBottom
import com.example.ui.theme.OrangeTop
import com.example.ui.theme.PurpleBottom
import com.example.ui.theme.PurpleTop
import com.example.ui.theme.RoyalBlueBottom
import com.example.ui.theme.RoyalBlueTop
import com.example.ui.theme.RubyBottom
import com.example.ui.theme.RubyTop
import com.example.ui.theme.TextMutedGold
import com.example.ui.theme.TextWarmWhite
import com.example.ui.theme.formatCoins
import com.example.viewmodel.AppSettingsState

enum class LobbyModal {
    NONE,
    INVITE,
    FREE_SPIN,
    RANKING,
    FRIENDS,
    ADD_COINS,
    AGENT_BIND,
    SUPPORT,
    EMAIL,
    SIGN_IN_ACCOUNT,
    NOTICE,
    SETTINGS,
    BIND_EMAIL,
    CREATE_OR_JOIN_ROOM
}

@Composable
fun LobbyHomeScreen(
    profileState: UiState<UserProfile?>,
    messagesState: UiState<List<UserMessage>>,
    myRoomsState: UiState<List<MultiplayerRoom>>,
    settings: AppSettingsState,
    onSelectGameMode: (GameModeItem) -> Unit,
    onCreateOnlineRoom: (GameModeItem) -> Unit,
    onJoinOnlineRoom: (String) -> Unit,
    onOpenActiveRoom: (String) -> Unit,
    onClaimBonusChips: (Long) -> Unit,
    onClaimFreeSpin: (Long) -> Unit,
    onBindEmail: (String, () -> Unit) -> Unit,
    onBindAgentCode: (String, () -> Unit) -> Unit,
    onAddFriend: (String) -> Unit,
    onMarkMessageRead: (String) -> Unit,
    onSubmitSupport: (String, String, () -> Unit) -> Unit,
    onUpdateSettings: (Boolean?, Boolean?, Boolean?) -> Unit,
    onSignOut: () -> Unit,
    leaderboardState: UiState<List<LeaderboardEntry>>,
    friendsState: UiState<List<FriendEntry>>
) {
    var activeModal by remember { mutableStateOf(LobbyModal.NONE) }
    var pendingMultiplayerChoice by remember { mutableStateOf<GameModeItem?>(null) }

    val profile = (profileState as? UiState.Success)?.data
    val messages = (messagesState as? UiState.Success)?.data ?: emptyList()
    val unreadCount = messages.count { !it.readStatus }
    val activeRooms = (myRoomsState as? UiState.Success)?.data ?: emptyList()

    val row1Games = remember { ALL_GAME_MODES.filter { it.row == 0 } }
    val row2Games = remember { ALL_GAME_MODES.filter { it.row == 1 } }
    val pairedColumns = remember(row1Games, row2Games) {
        val maxCols = maxOf(row1Games.size, row2Games.size)
        (0 until maxCols).map { idx -> row1Games.getOrNull(idx) to row2Games.getOrNull(idx) }
    }

    CasinoBackground {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            val isWide = maxWidth >= 640.dp
            val tileWidth = if (isWide) ((maxWidth - 96.dp) / 7f).coerceIn(96.dp, 132.dp) else 118.dp
            val tileHeight = if (isWide) ((maxHeight - 170.dp) / 2f).coerceIn(104.dp, 134.dp) else 128.dp

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 1. TOP HEADER BAR matching screenshot
                if (isWide) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        PlayerProfileAndLevel(
                            profile = profile,
                            onProfileClick = { activeModal = LobbyModal.SIGN_IN_ACCOUNT }
                        )
                        CoinBalanceAndRoomsPill(
                            coins = profile?.coins ?: 100000L,
                            onAddCoinsClick = { activeModal = LobbyModal.ADD_COINS },
                            onRoomsClick = { activeModal = LobbyModal.CREATE_OR_JOIN_ROOM }
                        )
                        TopFourActionIcons(
                            onInviteClick = { activeModal = LobbyModal.INVITE },
                            onFreeSpinClick = { activeModal = LobbyModal.FREE_SPIN },
                            onRankingClick = { activeModal = LobbyModal.RANKING },
                            onFriendsClick = { activeModal = LobbyModal.FRIENDS }
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            PlayerProfileAndLevel(
                                profile = profile,
                                onProfileClick = { activeModal = LobbyModal.SIGN_IN_ACCOUNT },
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(6.dp))
                            CoinBalanceAndRoomsPill(
                                coins = profile?.coins ?: 100000L,
                                onAddCoinsClick = { activeModal = LobbyModal.ADD_COINS },
                                onRoomsClick = { activeModal = LobbyModal.CREATE_OR_JOIN_ROOM }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Active room quick pill if any
                            if (activeRooms.isNotEmpty()) {
                                val firstRoom = activeRooms.first()
                                Surface(
                                    color = CrimsonCard,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, EmeraldBright),
                                    onClick = { onOpenActiveRoom(firstRoom.roomCode) }
                                ) {
                                    Text(
                                        text = "Room ${firstRoom.roomCode}",
                                        color = GoldBright,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                    )
                                }
                            } else {
                                Surface(
                                    color = CrimsonCard.copy(alpha = 0.75f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, GoldDeep),
                                    onClick = { activeModal = LobbyModal.CREATE_OR_JOIN_ROOM }
                                ) {
                                    Text(
                                        text = "Online Rooms",
                                        color = GoldCream,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            TopFourActionIcons(
                                onInviteClick = { activeModal = LobbyModal.INVITE },
                                onFreeSpinClick = { activeModal = LobbyModal.FREE_SPIN },
                                onRankingClick = { activeModal = LobbyModal.RANKING },
                                onFriendsClick = { activeModal = LobbyModal.FRIENDS }
                            )
                        }
                    }
                }

                // 2. CENTER TWO-ROW COLORFUL GAME TILES
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        itemsIndexed(pairedColumns) { _, (topGame, bottomGame) ->
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (topGame != null) {
                                    ScreenshotStyleGameTile(
                                        game = topGame,
                                        tileWidth = tileWidth,
                                        tileHeight = tileHeight,
                                        onClick = {
                                            if (topGame.supportsMultiplayer) {
                                                pendingMultiplayerChoice = topGame
                                            } else {
                                                onSelectGameMode(topGame)
                                            }
                                        }
                                    )
                                }
                                if (bottomGame != null) {
                                    ScreenshotStyleGameTile(
                                        game = bottomGame,
                                        tileWidth = tileWidth,
                                        tileHeight = tileHeight,
                                        onClick = {
                                            if (bottomGame.supportsMultiplayer) {
                                                pendingMultiplayerChoice = bottomGame
                                            } else {
                                                onSelectGameMode(bottomGame)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. BOTTOM MENU BAR + GREEN AGENT BIND BUTTON (Exact Screenshot Layout)
                ScreenshotBottomBar(
                    isWide = isWide,
                    unreadEmailCount = unreadCount,
                    isEmailBound = !profile?.boundEmail.isNullOrBlank(),
                    agentBound = !profile?.agentCode.isNullOrBlank(),
                    onSupportClick = { activeModal = LobbyModal.SUPPORT },
                    onEmailClick = { activeModal = LobbyModal.EMAIL },
                    onSignInClick = { activeModal = LobbyModal.SIGN_IN_ACCOUNT },
                    onNoticeClick = { activeModal = LobbyModal.NOTICE },
                    onSettingsClick = { activeModal = LobbyModal.SETTINGS },
                    onBindEmailClick = { activeModal = LobbyModal.BIND_EMAIL },
                    onAgentBindClick = { activeModal = LobbyModal.AGENT_BIND }
                )
            }
        }
    }

    // Multiplayer vs Practice choice dialog when tapping a Teen Patti / Poker table tile
    val choiceGame = pendingMultiplayerChoice
    if (choiceGame != null) {
        Dialog(onDismissRequest = { pendingMultiplayerChoice = null }) {
            GoldShimmerBorderBox(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                backgroundColor = CrimsonSurface
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = choiceGame.title,
                        style = MaterialTheme.typography.headlineMedium.copy(color = GoldBright)
                    )
                    Text(
                        text = "Choose Solo Practice Table or Online Private Room with Friends (Virtual Points Only).",
                        style = MaterialTheme.typography.bodyMedium.copy(color = GoldCream),
                        textAlign = TextAlign.Center
                    )
                    CasinoGlossButton(
                        text = "Play Practice Table",
                        testTag = "choose_practice_button",
                        topColor = EmeraldBright,
                        bottomColor = EmeraldDeep,
                        textColor = TextWarmWhite,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            pendingMultiplayerChoice = null
                            onSelectGameMode(choiceGame)
                        }
                    )
                    CasinoGlossButton(
                        text = "Create Private Online Room",
                        testTag = "choose_create_online_button",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            pendingMultiplayerChoice = null
                            onCreateOnlineRoom(choiceGame)
                        }
                    )
                    CasinoGlossButton(
                        text = "Join Room with Code",
                        testTag = "choose_join_online_button",
                        topColor = RoyalBlueTop,
                        bottomColor = RoyalBlueBottom,
                        textColor = TextWarmWhite,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            pendingMultiplayerChoice = null
                            activeModal = LobbyModal.CREATE_OR_JOIN_ROOM
                        }
                    )
                }
            }
        }
    }

    LobbyModalHost(
        modal = activeModal,
        profile = profile,
        leaderboardState = leaderboardState,
        friendsState = friendsState,
        messagesState = messagesState,
        settings = settings,
        onDismiss = { activeModal = LobbyModal.NONE },
        onClaimBonusChips = onClaimBonusChips,
        onClaimFreeSpin = onClaimFreeSpin,
        onBindEmail = onBindEmail,
        onBindAgentCode = onBindAgentCode,
        onAddFriend = onAddFriend,
        onMarkMessageRead = onMarkMessageRead,
        onSubmitSupport = onSubmitSupport,
        onCreateOnlineRoom = {
            activeModal = LobbyModal.NONE
            onCreateOnlineRoom(ALL_GAME_MODES.first { it.id == "3_patti_poker" })
        },
        onJoinOnlineRoom = { code ->
            activeModal = LobbyModal.NONE
            onJoinOnlineRoom(code)
        },
        onUpdateSettings = onUpdateSettings,
        onSignOut = {
            activeModal = LobbyModal.NONE
            onSignOut()
        }
    )
}

@Composable
private fun PlayerProfileAndLevel(
    profile: UserProfile?,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val level = profile?.level ?: 1L
    val xp = profile?.xp ?: 0L
    val xpProgress = ((xp % 500L).toFloat() / 500f).coerceIn(0.10f, 1f)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onProfileClick)
            .testTag("profile_header_button")
    ) {
        // Circular Avatar with glowing gold-white ring
        Box(
            modifier = Modifier
                .size(48.dp)
                .shadow(8.dp, CircleShape, spotColor = GoldBright)
                .clip(CircleShape)
                .border(2.2.dp, GoldCream, CircleShape)
        ) {
            if (!profile?.photoUrl.isNullOrBlank()) {
                AsyncImage(
                    model = profile?.photoUrl,
                    contentDescription = "Player profile picture",
                    placeholder = painterResource(id = R.drawable.img_player_avatar),
                    error = painterResource(id = R.drawable.img_player_avatar),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.img_player_avatar),
                    contentDescription = "Player profile picture",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(EmeraldBright)
                        .border(1.dp, GoldCream, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowUpward,
                        contentDescription = null,
                        tint = TextWarmWhite,
                        modifier = Modifier.size(12.dp)
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "Level $level",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = TextWarmWhite,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    ),
                    maxLines = 1
                )
            }

            // Green progress bar matching screenshot
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(9.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(CrimsonDeep)
                    .border(1.dp, GoldDeep, RoundedCornerShape(5.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(xpProgress)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Brush.horizontalGradient(listOf(EmeraldMid, EmeraldBright)))
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Lv.${level + 1} Get ${formatCoins((level + 1) * 2000L)}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = GoldCream,
                        fontSize = 9.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(3.dp))
                GoldCoinBadge(size = 11.dp)
            }
        }
    }
}

@Composable
private fun CoinBalanceAndRoomsPill(
    coins: Long,
    onAddCoinsClick: () -> Unit,
    onRoomsClick: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        // Overlapping Gold $ Coin + Dark Pill Balance + Green (+)
        Box(contentAlignment = Alignment.CenterStart) {
            Surface(
                color = CrimsonDeep.copy(alpha = 0.88f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.2.dp, GoldDeep),
                modifier = Modifier.padding(start = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 24.dp, end = 4.dp, top = 3.dp, bottom = 3.dp)
                ) {
                    Text(
                        text = formatCoins(coins),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = GoldBright,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        ),
                        modifier = Modifier.testTag("coin_balance_text")
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(EmeraldBright, EmeraldDeep)))
                            .border(1.2.dp, GoldCream, CircleShape)
                            .clickable(onClick = onAddCoinsClick)
                            .testTag("add_coins_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add virtual points",
                            tint = TextWarmWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Large Golden $ Coin on left overlapping pill
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .shadow(6.dp, CircleShape, spotColor = GoldBright)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(GoldBright, GoldRich, GoldDeep)))
                    .border(1.6.dp, GoldCream, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "★",
                    color = CrimsonDeep,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        // Orange/Gold Exchange-style Room Quick Button next to + button
        Box(
            modifier = Modifier
                .size(36.dp)
                .shadow(6.dp, CircleShape, spotColor = GoldRich)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(GoldBright, OrangeTop, OrangeBottom)))
                .border(1.4.dp, GoldCream, CircleShape)
                .clickable(onClick = onRoomsClick)
                .testTag("top_rooms_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.CompareArrows,
                contentDescription = "Online Multiplayer Rooms",
                tint = TextWarmWhite,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun TopFourActionIcons(
    onInviteClick: () -> Unit,
    onFreeSpinClick: () -> Unit,
    onRankingClick: () -> Unit,
    onFriendsClick: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RibbonIconButton(
            label = "Invite",
            icon = Icons.Default.CardGiftcard,
            iconBg = OrangeTop,
            testTag = "top_invite_button",
            onClick = onInviteClick
        )
        RibbonIconButton(
            label = "Free Spin",
            icon = Icons.Default.AutoAwesome,
            iconBg = MagentaTop,
            testTag = "top_free_spin_button",
            onClick = onFreeSpinClick
        )
        RibbonIconButton(
            label = "Ranking",
            icon = Icons.Default.EmojiEvents,
            iconBg = GoldRich,
            testTag = "top_ranking_button",
            onClick = onRankingClick
        )
        RibbonIconButton(
            label = "Friends",
            icon = Icons.Default.Groups,
            iconBg = CyanTop,
            testTag = "top_friends_button",
            onClick = onFriendsClick
        )
    }
}

@Composable
private fun RibbonIconButton(
    label: String,
    icon: ImageVector,
    iconBg: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 2.dp, vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(iconBg, CrimsonDeep)))
                .border(1.2.dp, GoldBright, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = GoldCream,
                modifier = Modifier.size(18.dp)
            )
        }
        Surface(
            color = RubyBottom,
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(0.8.dp, GoldRich),
            modifier = Modifier.offset(y = (-3).dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = GoldCream,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
private fun ScreenshotBottomBar(
    isWide: Boolean,
    unreadEmailCount: Int,
    isEmailBound: Boolean,
    agentBound: Boolean,
    onSupportClick: () -> Unit,
    onEmailClick: () -> Unit,
    onSignInClick: () -> Unit,
    onNoticeClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onBindEmailClick: () -> Unit,
    onAgentBindClick: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "agent_pulse")
    val glow by infinite.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    if (isWide) {
        // Exact screenshot single bottom row: 6-icon shelf on left, curved green Agent Bind on right
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Surface(
                color = CrimsonDeep.copy(alpha = 0.92f),
                shape = RoundedCornerShape(topEnd = 24.dp),
                border = BorderStroke(1.dp, GoldDeep.copy(alpha = 0.8f)),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(0.68f)
                    .height(54.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomMenuIcon(Icons.Default.Handshake, "SUPPORT", "bottom_support_button", onSupportClick)
                    BottomMenuIcon(
                        Icons.Default.Email,
                        "EMAIL",
                        "bottom_email_button",
                        onEmailClick,
                        badge = if (unreadEmailCount > 0) unreadEmailCount.toString() else null
                    )
                    BottomMenuIcon(Icons.Default.AssignmentTurnedIn, "SIGN IN", "bottom_sign_in_button", onSignInClick)
                    BottomMenuIcon(Icons.Default.Notifications, "NOTICE", "bottom_notice_button", onNoticeClick)
                    BottomMenuIcon(Icons.Default.Settings, "SETTINGS", "bottom_settings_button", onSettingsClick)
                    BottomMenuIcon(
                        if (isEmailBound) Icons.Default.MarkEmailRead else Icons.Default.Email,
                        "BIND EMAIL",
                        "bottom_bind_email_button",
                        onBindEmailClick,
                        badge = if (isEmailBound) "✓" else null
                    )
                }
            }

            // Curved Green Agent Bind at bottom-right with floating purple pill above it
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.align(Alignment.BottomEnd)
            ) {
                Surface(
                    color = PurpleBottom,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GoldBright),
                    modifier = Modifier.padding(end = 12.dp, bottom = 3.dp)
                ) {
                    Text(
                        text = if (agentBound) "Club VIP Active" else "Club Bonus +40% XP",
                        color = GoldCream,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                AgentBindCornerButton(
                    agentBound = agentBound,
                    scale = glow,
                    onClick = onAgentBindClick
                )
            }
        }
    } else {
        // Portrait adaptive version preserving exact visual elements without clipping
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = PurpleBottom,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GoldBright),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = if (agentBound) "Club VIP Active" else "Club Bonus +40% XP",
                        color = GoldCream,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                AgentBindCornerButton(
                    agentBound = agentBound,
                    scale = glow,
                    onClick = onAgentBindClick
                )
            }

            Surface(
                color = CrimsonDeep.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, GoldDeep.copy(alpha = 0.85f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomMenuIcon(Icons.Default.Handshake, "SUPPORT", "bottom_support_button", onSupportClick)
                    BottomMenuIcon(
                        Icons.Default.Email,
                        "EMAIL",
                        "bottom_email_button",
                        onEmailClick,
                        badge = if (unreadEmailCount > 0) unreadEmailCount.toString() else null
                    )
                    BottomMenuIcon(Icons.Default.AssignmentTurnedIn, "SIGN IN", "bottom_sign_in_button", onSignInClick)
                    BottomMenuIcon(Icons.Default.Notifications, "NOTICE", "bottom_notice_button", onNoticeClick)
                    BottomMenuIcon(Icons.Default.Settings, "SETTINGS", "bottom_settings_button", onSettingsClick)
                    BottomMenuIcon(
                        if (isEmailBound) Icons.Default.MarkEmailRead else Icons.Default.Email,
                        "BIND EMAIL",
                        "bottom_bind_email_button",
                        onBindEmailClick,
                        badge = if (isEmailBound) "✓" else null
                    )
                }
            }
        }
    }
}

@Composable
private fun AgentBindCornerButton(
    agentBound: Boolean,
    scale: Float,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(topStart = 28.dp, bottomStart = 4.dp, topEnd = 4.dp, bottomEnd = 0.dp)
    Surface(
        modifier = Modifier
            .height(50.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(10.dp, shape, spotColor = EmeraldBright)
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag("agent_bind_button"),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(2.dp, GoldBright)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .background(Brush.verticalGradient(listOf(EmeraldBright, EmeraldMid, EmeraldDeep)))
                .padding(start = 16.dp, end = 14.dp)
        ) {
            Icon(
                imageVector = Icons.Default.PersonPin,
                contentDescription = "Agent Bind",
                tint = GoldBright,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (agentBound) "Club Bound" else "Agent Bind",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = TextWarmWhite,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            )
        }
    }
}

@Composable
private fun BottomMenuIcon(
    icon: ImageVector,
    label: String,
    testTag: String,
    onClick: () -> Unit,
    badge: String? = null
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .height(52.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 4.dp)
    ) {
        Box {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = GoldCream,
                modifier = Modifier.size(22.dp)
            )
            if (badge != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 5.dp, y = (-3).dp)
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(EmeraldBright),
                    contentAlignment = Alignment.Center
                ) {
                    Text(badge, color = CrimsonDeep, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = GoldCream,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )
    }
}
