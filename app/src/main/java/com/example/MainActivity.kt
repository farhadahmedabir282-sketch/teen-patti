package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.CasinoRepository
import com.example.data.signOutUser
import com.example.model.ALL_GAME_MODES
import com.example.model.GameCategory
import com.example.model.UiState
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.LobbyHomeScreen
import com.example.ui.screens.MiniGameScreen
import com.example.ui.screens.OnlineTeenPattiScreen
import com.example.ui.screens.PracticeTeenPattiScreen
import com.example.ui.theme.CrimsonCard
import com.example.ui.theme.GoldBright
import com.example.ui.theme.TeenPattiTheme
import com.example.viewmodel.CasinoViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_LOBBY = "lobby"
const val ROUTE_PRACTICE_TABLE = "practice_table/{gameId}"
const val ROUTE_ONLINE_TABLE = "online_table/{roomCode}"
const val ROUTE_MINI_GAME = "mini_game/{gameId}"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TeenPattiTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        val uid = user.uid
        key(uid) {
            AuthenticatedAppHost(currentUserId = uid)
        }
    }
}

@Composable
private fun AuthenticatedAppHost(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: CasinoViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                CasinoViewModel(CasinoRepository(db), currentUserId)
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val friendsState by viewModel.friendsState.collectAsStateWithLifecycle()
    val messagesState by viewModel.messagesState.collectAsStateWithLifecycle()
    val myRoomsState by viewModel.myRoomsState.collectAsStateWithLifecycle()
    val activeRoomState by viewModel.activeRoomState.collectAsStateWithLifecycle()
    val practiceTable by viewModel.practiceTable.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val navController = rememberNavController()
    val userBalance = (profileState as? UiState.Success)?.data?.coins ?: 100000L

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = CrimsonCard,
                    contentColor = GoldBright,
                    modifier = Modifier.statusBarsPadding()
                )
            }
        }
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = ROUTE_LOBBY
            ) {
                composable(ROUTE_LOBBY) {
                    LobbyHomeScreen(
                        profileState = profileState,
                        messagesState = messagesState,
                        myRoomsState = myRoomsState,
                        settings = settings,
                        leaderboardState = leaderboardState,
                        friendsState = friendsState,
                        onSelectGameMode = { game ->
                            if (game.category == GameCategory.TEEN_PATTI_TABLE) {
                                viewModel.startPracticeTable(game)
                                navController.navigate("practice_table/${game.id}")
                            } else {
                                navController.navigate("mini_game/${game.id}")
                            }
                        },
                        onCreateOnlineRoom = { mode ->
                            viewModel.createAndEnterRoom(mode) { code ->
                                navController.navigate("online_table/$code")
                            }
                        },
                        onJoinOnlineRoom = { code ->
                            viewModel.joinRoom(code) { joinedCode ->
                                navController.navigate("online_table/$joinedCode")
                            }
                        },
                        onOpenActiveRoom = { code ->
                            viewModel.watchRoom(code)
                            navController.navigate("online_table/$code")
                        },
                        onClaimBonusChips = { amt -> viewModel.claimFreeBonusChips(amt) },
                        onClaimFreeSpin = { reward -> viewModel.claimFreeSpin(reward) },
                        onBindEmail = { email, done -> viewModel.bindEmail(email, done) },
                        onBindAgentCode = { code, done -> viewModel.bindAgentCode(code, done) },
                        onAddFriend = { code -> viewModel.addFriend(code) },
                        onMarkMessageRead = { id -> viewModel.markMessageRead(id) },
                        onSubmitSupport = { sub, body, done -> viewModel.submitSupport(sub, body, done) },
                        onUpdateSettings = { s, v, f -> viewModel.updateSettings(s, v, f) },
                        onSignOut = {
                            signOutUser(credentialManager, scope)
                        }
                    )
                }

                composable(
                    route = ROUTE_PRACTICE_TABLE,
                    arguments = listOf(navArgument("gameId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val gameId = backStackEntry.arguments?.getString("gameId") ?: "3_patti_poker"
                    val game = ALL_GAME_MODES.firstOrNull { it.id == gameId } ?: ALL_GAME_MODES.first()
                    LaunchedEffect(gameId) {
                        if (practiceTable.seats.isEmpty() || practiceTable.gameTitle != game.title) {
                            viewModel.startPracticeTable(game)
                        }
                    }
                    PracticeTeenPattiScreen(
                        tableState = practiceTable,
                        userBalance = userBalance,
                        onBack = { navController.popBackStack() },
                        onDealNext = { viewModel.dealPracticeRound() },
                        onSeeCards = { viewModel.seePracticeCards() },
                        onAction = { action -> viewModel.userPracticeAction(action) }
                    )
                }

                composable(
                    route = ROUTE_ONLINE_TABLE,
                    arguments = listOf(navArgument("roomCode") { type = NavType.StringType })
                ) { backStackEntry ->
                    val roomCode = backStackEntry.arguments?.getString("roomCode") ?: ""
                    LaunchedEffect(roomCode) {
                        if (roomCode.isNotBlank()) {
                            viewModel.watchRoom(roomCode)
                        }
                    }
                    OnlineTeenPattiScreen(
                        roomState = activeRoomState,
                        currentUserId = currentUserId,
                        userBalance = userBalance,
                        onBack = { navController.popBackStack() },
                        onStartRound = { room -> viewModel.startOnlineRound(room) },
                        onPerformAction = { room, action -> viewModel.performOnlineAction(room, action) },
                        onCloseRoom = { code -> viewModel.closeOnlineRoom(code) },
                        onCopiedRoomCode = { code -> viewModel.showToast("Room code $code copied!") }
                    )
                }

                composable(
                    route = ROUTE_MINI_GAME,
                    arguments = listOf(navArgument("gameId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val gameId = backStackEntry.arguments?.getString("gameId") ?: "video_poker"
                    val game = ALL_GAME_MODES.firstOrNull { it.id == gameId } ?: ALL_GAME_MODES.first()
                    MiniGameScreen(
                        game = game,
                        userBalance = userBalance,
                        onBack = { navController.popBackStack() },
                        onApplyResult = { delta, xp, won ->
                            viewModel.applyMiniGameResult(delta, xp, won)
                        }
                    )
                }
            }
        }
    }
}
