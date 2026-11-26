package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.FriendEntry
import com.example.model.LeaderboardEntry
import com.example.model.UiState
import com.example.model.UserMessage
import com.example.model.UserProfile
import com.example.ui.theme.CasinoGlossButton
import com.example.ui.theme.CrimsonCard
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonSurface
import com.example.ui.theme.CyanBottom
import com.example.ui.theme.CyanTop
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCream
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldRich
import com.example.ui.theme.GoldShimmerBorderBox
import com.example.ui.theme.OrangeTop
import com.example.ui.theme.PurpleTop
import com.example.ui.theme.RoyalBlueTop
import com.example.ui.theme.RubyTop
import com.example.ui.theme.TextMutedGold
import com.example.ui.theme.TextWarmWhite
import com.example.ui.theme.formatCoins
import com.example.viewmodel.AppSettingsState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun LobbyModalHost(
    modal: LobbyModal,
    profile: UserProfile?,
    leaderboardState: UiState<List<LeaderboardEntry>>,
    friendsState: UiState<List<FriendEntry>>,
    messagesState: UiState<List<UserMessage>>,
    settings: AppSettingsState,
    onDismiss: () -> Unit,
    onClaimBonusChips: (Long) -> Unit,
    onClaimFreeSpin: (Long) -> Unit,
    onBindEmail: (String, () -> Unit) -> Unit,
    onBindAgentCode: (String, () -> Unit) -> Unit,
    onAddFriend: (String) -> Unit,
    onMarkMessageRead: (String) -> Unit,
    onSubmitSupport: (String, String, () -> Unit) -> Unit,
    onCreateOnlineRoom: () -> Unit,
    onJoinOnlineRoom: (String) -> Unit,
    onUpdateSettings: (Boolean?, Boolean?, Boolean?) -> Unit,
    onSignOut: () -> Unit
) {
    if (modal == LobbyModal.NONE) return

    Dialog(onDismissRequest = onDismiss) {
        GoldShimmerBorderBox(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp),
            cornerRadius = 22.dp,
            backgroundColor = CrimsonSurface
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = modalTitle(modal),
                        style = MaterialTheme.typography.titleLarge.copy(color = GoldBright)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("modal_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close dialog",
                            tint = GoldCream
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))

                when (modal) {
                    LobbyModal.FREE_SPIN -> FreeSpinContent(onClaimFreeSpin = onClaimFreeSpin)
                    LobbyModal.RANKING -> RankingContent(leaderboardState = leaderboardState)
                    LobbyModal.FRIENDS -> FriendsContent(
                        profile = profile,
                        friendsState = friendsState,
                        onAddFriend = onAddFriend
                    )
                    LobbyModal.INVITE -> InviteContent(
                        profile = profile,
                        onCreateOnlineRoom = onCreateOnlineRoom
                    )
                    LobbyModal.ADD_COINS -> AddCoinsContent(
                        onClaim = { amt ->
                            onClaimBonusChips(amt)
                            onDismiss()
                        }
                    )
                    LobbyModal.AGENT_BIND -> AgentBindContent(
                        currentCode = profile?.agentCode.orEmpty(),
                        onBind = { code -> onBindAgentCode(code, onDismiss) }
                    )
                    LobbyModal.BIND_EMAIL -> BindEmailContent(
                        currentEmail = profile?.boundEmail.orEmpty(),
                        googleEmail = profile?.email.orEmpty(),
                        onBind = { email -> onBindEmail(email, onDismiss) }
                    )
                    LobbyModal.EMAIL -> MessagesContent(
                        messagesState = messagesState,
                        filterCategory = "inbox",
                        onMarkRead = onMarkMessageRead
                    )
                    LobbyModal.NOTICE -> NoticeContent(messagesState = messagesState)
                    LobbyModal.SUPPORT -> SupportContent(
                        onSubmit = { sub, body -> onSubmitSupport(sub, body, onDismiss) }
                    )
                    LobbyModal.SIGN_IN_ACCOUNT -> AccountContent(
                        profile = profile,
                        onSignOut = onSignOut
                    )
                    LobbyModal.SETTINGS -> SettingsContent(
                        settings = settings,
                        onUpdateSettings = onUpdateSettings
                    )
                    LobbyModal.CREATE_OR_JOIN_ROOM -> JoinRoomContent(
                        onCreateRoom = onCreateOnlineRoom,
                        onJoinRoom = onJoinOnlineRoom
                    )
                    LobbyModal.NONE -> Unit
                }
            }
        }
    }
}

private fun modalTitle(modal: LobbyModal): String = when (modal) {
    LobbyModal.INVITE -> "INVITE & SHARE"
    LobbyModal.FREE_SPIN -> "DAILY FREE SPIN"
    LobbyModal.RANKING -> "ROYAL RANKING"
    LobbyModal.FRIENDS -> "FRIENDS & CLUB"
    LobbyModal.ADD_COINS -> "FREE VIRTUAL CHIPS"
    LobbyModal.AGENT_BIND -> "AGENT / CLUB BIND"
    LobbyModal.SUPPORT -> "PLAYER SUPPORT"
    LobbyModal.EMAIL -> "PLAYER INBOX"
    LobbyModal.SIGN_IN_ACCOUNT -> "GOOGLE ACCOUNT"
    LobbyModal.NOTICE -> "CLUB NOTICES"
    LobbyModal.SETTINGS -> "GAME SETTINGS"
    LobbyModal.BIND_EMAIL -> "BIND EMAIL"
    LobbyModal.CREATE_OR_JOIN_ROOM -> "ONLINE ROOM"
    LobbyModal.NONE -> ""
}

@Composable
private fun FreeSpinContent(onClaimFreeSpin: (Long) -> Unit) {
    val rewards = remember { listOf(1000L, 2500L, 5000L, 10000L, 1500L, 7500L, 3000L, 25000L) }
    val sliceColors = remember {
        listOf(RubyTop, RoyalBlueTop, EmeraldBright, GoldRich, PurpleTop, OrangeTop, CyanTop, GoldBright)
    }
    var targetRotation by remember { mutableFloatStateOf(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var lastPrize by remember { mutableStateOf<Long?>(null) }
    val scope = rememberCoroutineScope()

    val animatedRotation by animateFloatAsState(
        targetValue = targetRotation,
        animationSpec = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
        label = "wheel_spin"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(contentAlignment = Alignment.TopCenter) {
            Canvas(
                modifier = Modifier
                    .size(220.dp)
                    .padding(top = 12.dp)
                    .graphicsLayer { rotationZ = animatedRotation }
            ) {
                val sweep = 360f / rewards.size
                val radius = size.minDimension / 2f
                for (i in rewards.indices) {
                    drawArc(
                        color = sliceColors[i],
                        startAngle = i * sweep - 90f,
                        sweepAngle = sweep,
                        useCenter = true,
                        topLeft = Offset.Zero,
                        size = Size(size.width, size.height)
                    )
                    drawArc(
                        color = GoldCream,
                        startAngle = i * sweep - 90f,
                        sweepAngle = sweep,
                        useCenter = true,
                        style = Stroke(width = 2.5f),
                        topLeft = Offset.Zero,
                        size = Size(size.width, size.height)
                    )
                }
                drawCircle(color = CrimsonDeep, radius = radius * 0.24f)
                drawCircle(color = GoldBright, radius = radius * 0.24f, style = Stroke(width = 5f))
            }
            // Gold pointer triangle at top
            Canvas(modifier = Modifier.size(24.dp)) {
                val path = Path().apply {
                    moveTo(size.width / 2f, size.height)
                    lineTo(0f, 0f)
                    lineTo(size.width, 0f)
                    close()
                }
                drawPath(path, color = GoldBright)
            }
        }

        if (lastPrize != null) {
            Text(
                text = "Won +${formatCoins(lastPrize!!)} Virtual Points!",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = EmeraldBright,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        } else {
            Text(
                text = "Spin for up to 25,000 free virtual practice points!",
                style = MaterialTheme.typography.bodyMedium.copy(color = GoldCream),
                textAlign = TextAlign.Center
            )
        }

        CasinoGlossButton(
            text = if (isSpinning) "Spinning..." else "SPIN WHEEL",
            testTag = "spin_wheel_button",
            enabled = !isSpinning,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                isSpinning = true
                lastPrize = null
                val chosenIndex = Random.nextInt(rewards.size)
                val sweep = 360f / rewards.size
                val sliceCenter = chosenIndex * sweep + (sweep / 2f)
                val extraSpins = 360f * 5f
                val delta = extraSpins + (360f - (targetRotation % 360f)) + (360f - sliceCenter)
                targetRotation += delta
                scope.launch {
                    delay(2650L)
                    val prize = rewards[chosenIndex]
                    lastPrize = prize
                    isSpinning = false
                    onClaimFreeSpin(prize)
                }
            }
        )
    }
}

@Composable
private fun RankingContent(leaderboardState: UiState<List<LeaderboardEntry>>) {
    when (leaderboardState) {
        is UiState.Loading -> Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = GoldBright)
        }
        is UiState.Error -> Text(
            text = leaderboardState.message,
            color = RubyTop,
            style = MaterialTheme.typography.bodyMedium
        )
        is UiState.Success -> {
            val entries = leaderboardState.data
            if (entries.isEmpty()) {
                Text("No players ranked yet.", color = TextMutedGold)
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp)
                ) {
                    itemsIndexed(entries) { idx, entry ->
                        Surface(
                            color = CrimsonCard,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (idx < 3) GoldBright else GoldDeep.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "#${idx + 1}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = if (idx < 3) GoldBright else TextMutedGold
                                        ),
                                        modifier = Modifier.width(34.dp)
                                    )
                                    Column {
                                        Text(
                                            text = entry.displayName,
                                            style = MaterialTheme.typography.titleMedium.copy(color = TextWarmWhite)
                                        )
                                        Text(
                                            text = "LV.${entry.level} • ${entry.gamesWon} Wins",
                                            style = MaterialTheme.typography.labelSmall.copy(color = TextMutedGold)
                                        )
                                    }
                                }
                                Text(
                                    text = formatCoins(entry.coins),
                                    style = MaterialTheme.typography.titleMedium.copy(color = GoldBright)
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
private fun FriendsContent(
    profile: UserProfile?,
    friendsState: UiState<List<FriendEntry>>,
    onAddFriend: (String) -> Unit
) {
    var codeInput by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Your Friend Code: ${profile?.friendCode ?: "TP0000"}",
            style = MaterialTheme.typography.titleMedium.copy(color = GoldBright)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            CasinoTextField(
                value = codeInput,
                onValueChange = { codeInput = it.uppercase() },
                label = "Enter Friend Code",
                modifier = Modifier.weight(1f).testTag("friend_code_input")
            )
            CasinoGlossButton(
                text = "Add",
                testTag = "add_friend_submit_button",
                modifier = Modifier.width(86.dp),
                onClick = {
                    if (codeInput.isNotBlank()) {
                        onAddFriend(codeInput)
                        codeInput = ""
                    }
                }
            )
        }
        when (friendsState) {
            is UiState.Loading -> CircularProgressIndicator(color = GoldBright)
            is UiState.Error -> Text(friendsState.message, color = RubyTop)
            is UiState.Success -> {
                if (friendsState.data.isEmpty()) {
                    Text(
                        text = "No friends added yet. Share your friend code or enter a friend's code above!",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextMutedGold)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.heightIn(max = 220.dp)
                    ) {
                        itemsIndexed(friendsState.data) { _, f ->
                            Surface(
                                color = CrimsonCard,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, GoldDeep)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(f.displayName, color = TextWarmWhite, fontWeight = FontWeight.Bold)
                                        Text("${f.friendCode} • LV.${f.level}", color = TextMutedGold, style = MaterialTheme.typography.labelSmall)
                                    }
                                    Text(formatCoins(f.coins), color = GoldBright, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InviteContent(
    profile: UserProfile?,
    onCreateOnlineRoom: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    val code = profile?.friendCode ?: "TP0000"
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Invite friends to join your private Teen Patti table using your Friend Code or create a live Room Code.",
            style = MaterialTheme.typography.bodyMedium.copy(color = GoldCream)
        )
        Surface(
            color = CrimsonDeep,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, GoldBright),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("MY INVITE CODE", style = MaterialTheme.typography.labelSmall, color = TextMutedGold)
                    Text(code, style = MaterialTheme.typography.headlineMedium, color = GoldBright)
                }
                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(code))
                        copied = true
                    },
                    modifier = Modifier.testTag("copy_invite_code_button")
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy invite code", tint = GoldBright)
                }
            }
        }
        if (copied) {
            Text("Copied $code to clipboard!", color = EmeraldBright, style = MaterialTheme.typography.labelMedium)
        }
        CasinoGlossButton(
            text = "Create Private Table & Share Code",
            testTag = "invite_create_room_button",
            modifier = Modifier.fillMaxWidth(),
            onClick = onCreateOnlineRoom
        )
    }
}

@Composable
private fun AddCoinsContent(onClaim: (Long) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Free-to-play practice chips! Claim virtual points anytime—no real-money purchases.",
            style = MaterialTheme.typography.bodyMedium.copy(color = GoldCream)
        )
        CasinoGlossButton(
            text = "Claim +10,000 Virtual Points",
            testTag = "claim_10k_coins_button",
            topColor = EmeraldBright,
            bottomColor = EmeraldDeep,
            textColor = TextWarmWhite,
            modifier = Modifier.fillMaxWidth(),
            onClick = { onClaim(10000L) }
        )
        CasinoGlossButton(
            text = "Claim +25,000 VIP Practice Boost",
            testTag = "claim_25k_coins_button",
            modifier = Modifier.fillMaxWidth(),
            onClick = { onClaim(25000L) }
        )
    }
}

@Composable
private fun AgentBindContent(
    currentCode: String,
    onBind: (String) -> Unit
) {
    var code by remember { mutableStateOf(currentCode) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Bind a Teen Patti Club / Host Code to join social friend leagues and unlock the VIP Agent badge.",
            style = MaterialTheme.typography.bodyMedium.copy(color = GoldCream)
        )
        if (currentCode.isNotBlank()) {
            Text("Currently bound: $currentCode", color = EmeraldBright, fontWeight = FontWeight.Bold)
        }
        CasinoTextField(
            value = code,
            onValueChange = { code = it.uppercase() },
            label = "Club Code (e.g. ROYAL88)",
            modifier = Modifier.fillMaxWidth().testTag("agent_code_input")
        )
        CasinoGlossButton(
            text = "Bind Club Code",
            testTag = "submit_agent_bind_button",
            topColor = EmeraldBright,
            bottomColor = EmeraldDeep,
            textColor = TextWarmWhite,
            modifier = Modifier.fillMaxWidth(),
            onClick = { onBind(code) }
        )
    }
}

@Composable
private fun BindEmailContent(
    currentEmail: String,
    googleEmail: String,
    onBind: (String) -> Unit
) {
    var email by remember { mutableStateOf(currentEmail.ifBlank { googleEmail }) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Bind an email for account recovery notices and club updates.",
            style = MaterialTheme.typography.bodyMedium.copy(color = GoldCream)
        )
        CasinoTextField(
            value = email,
            onValueChange = { email = it },
            label = "Email Address",
            modifier = Modifier.fillMaxWidth().testTag("bind_email_input")
        )
        CasinoGlossButton(
            text = "Save Bound Email",
            testTag = "submit_bind_email_button",
            modifier = Modifier.fillMaxWidth(),
            onClick = { onBind(email) }
        )
    }
}

@Composable
private fun MessagesContent(
    messagesState: UiState<List<UserMessage>>,
    filterCategory: String?,
    onMarkRead: (String) -> Unit
) {
    when (messagesState) {
        is UiState.Loading -> CircularProgressIndicator(color = GoldBright)
        is UiState.Error -> Text(messagesState.message, color = RubyTop)
        is UiState.Success -> {
            val list = if (filterCategory == null) messagesState.data
            else messagesState.data.filter { it.category == filterCategory || it.category == "support" }
            if (list.isEmpty()) {
                Text("Your inbox is empty.", color = TextMutedGold)
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 320.dp)
                ) {
                    itemsIndexed(list) { _, msg ->
                        Surface(
                            color = CrimsonCard,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (!msg.readStatus) GoldBright else GoldDeep),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onMarkRead(msg.id) }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(msg.subject, color = GoldBright, fontWeight = FontWeight.Bold)
                                    if (!msg.readStatus) {
                                        Text("NEW", color = EmeraldBright, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(msg.body, color = TextWarmWhite, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NoticeContent(messagesState: UiState<List<UserMessage>>) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.verticalScroll(rememberScrollState())
    ) {
        Surface(
            color = CrimsonCard,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, GoldBright)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Free-to-Play Policy", color = GoldBright, fontWeight = FontWeight.Bold)
                Text(
                    "Teen Patti Royal is strictly a free-to-play social card game. All chips, spins, and table stakes use virtual points with zero cash value.",
                    color = TextWarmWhite,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        MessagesContent(messagesState = messagesState, filterCategory = "notice", onMarkRead = {})
    }
}

@Composable
private fun SupportContent(onSubmit: (String, String) -> Unit) {
    var subject by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Need help with private rooms or gameplay rules? Send a support note below.",
            style = MaterialTheme.typography.bodyMedium.copy(color = GoldCream)
        )
        CasinoTextField(
            value = subject,
            onValueChange = { subject = it },
            label = "Subject",
            modifier = Modifier.fillMaxWidth().testTag("support_subject_input")
        )
        CasinoTextField(
            value = body,
            onValueChange = { body = it },
            label = "Describe your question",
            modifier = Modifier.fillMaxWidth().testTag("support_body_input")
        )
        CasinoGlossButton(
            text = "Submit Support Ticket",
            testTag = "submit_support_button",
            modifier = Modifier.fillMaxWidth(),
            onClick = { onSubmit(subject, body) }
        )
    }
}

@Composable
private fun AccountContent(
    profile: UserProfile?,
    onSignOut: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Player: ${profile?.displayName ?: "Royal Player"}", color = GoldBright, fontWeight = FontWeight.Bold)
        Text("Google Email: ${profile?.email?.ifBlank { "Connected" } ?: "Connected"}", color = TextWarmWhite)
        Text("Bound Email: ${profile?.boundEmail?.ifBlank { "Not bound yet" } ?: "Not bound yet"}", color = TextMutedGold)
        Text("Games Played: ${profile?.gamesPlayed ?: 0} • Wins: ${profile?.gamesWon ?: 0}", color = GoldCream)
        Spacer(Modifier.height(6.dp))
        CasinoGlossButton(
            text = "Sign Out & Switch Account",
            testTag = "sign_out_button",
            topColor = RubyTop,
            bottomColor = CrimsonDeep,
            textColor = TextWarmWhite,
            modifier = Modifier.fillMaxWidth(),
            onClick = onSignOut
        )
    }
}

@Composable
private fun SettingsContent(
    settings: AppSettingsState,
    onUpdateSettings: (Boolean?, Boolean?, Boolean?) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.verticalScroll(rememberScrollState())
    ) {
        SettingToggleRow("Table Sound Effects", settings.soundEnabled) {
            onUpdateSettings(it, null, null)
        }
        SettingToggleRow("Card Deal Vibration", settings.vibrationEnabled) {
            onUpdateSettings(null, it, null)
        }
        SettingToggleRow("Fast Dealing Animations", settings.fastAnimations) {
            onUpdateSettings(null, null, it)
        }
        Surface(
            color = CrimsonDeep,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, GoldDeep)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Android Build & APK Info", color = GoldBright, fontWeight = FontWeight.Bold)
                Text(
                    "Native Jetpack Compose + Firebase Firestore & Auth. Export or generate signed APK/AAB directly from the AI Studio Settings menu.",
                    color = TextMutedGold,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun SettingToggleRow(label: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TextWarmWhite, style = MaterialTheme.typography.bodyLarge)
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = GoldBright,
                checkedTrackColor = EmeraldDeep
            )
        )
    }
}

@Composable
private fun JoinRoomContent(
    onCreateRoom: () -> Unit,
    onJoinRoom: (String) -> Unit
) {
    var code by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Enter a 6-character room code shared by a friend, or create your own private room.",
            style = MaterialTheme.typography.bodyMedium.copy(color = GoldCream)
        )
        CasinoTextField(
            value = code,
            onValueChange = { code = it.uppercase() },
            label = "Room Code (e.g. TP4829)",
            modifier = Modifier.fillMaxWidth().testTag("join_room_code_input")
        )
        CasinoGlossButton(
            text = "Join Room",
            testTag = "confirm_join_room_button",
            topColor = RoyalBlueTop,
            bottomColor = CrimsonDeep,
            textColor = TextWarmWhite,
            modifier = Modifier.fillMaxWidth(),
            onClick = { onJoinRoom(code) }
        )
        CasinoGlossButton(
            text = "Create New Private Room",
            testTag = "modal_create_room_button",
            modifier = Modifier.fillMaxWidth(),
            onClick = onCreateRoom
        )
    }
}

@Composable
fun CasinoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = TextMutedGold) },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = TextWarmWhite,
            unfocusedTextColor = TextWarmWhite,
            focusedBorderColor = GoldBright,
            unfocusedBorderColor = GoldDeep,
            cursorColor = GoldBright
        ),
        modifier = modifier
    )
}
