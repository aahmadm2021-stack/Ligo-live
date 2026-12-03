package com.wooya.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.wooya.mobile.data.model.ChatThread
import com.wooya.mobile.ui.LigoViewModel
import com.wooya.mobile.ui.components.MinimizedRoomPill
import com.wooya.mobile.ui.screens.HomeScreen
import com.wooya.mobile.ui.screens.LiveRoomScreen
import com.wooya.mobile.ui.screens.LoginScreen
import com.wooya.mobile.ui.screens.MessagesScreen
import com.wooya.mobile.ui.screens.MomentsScreen
import com.wooya.mobile.ui.screens.ProfileScreen
import com.wooya.mobile.ui.screens.RoomFinishedSummaryDialog
import com.wooya.mobile.ui.screens.UserCompleteScreen
import com.wooya.mobile.ui.theme.LigoLiveTheme
import kotlinx.coroutines.launch

object LigoRoutes {
    const val ROUTE_HOME = "home"
    const val ROUTE_MOMENTS = "moments"
    const val ROUTE_MESSAGES = "messages"
    const val ROUTE_ME = "me"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as LigoLiveApplication
        setContent {
            val viewModel: LigoViewModel = viewModel(factory = LigoViewModel.Factory(app.repository))
            val prefs by viewModel.prefs.collectAsStateWithLifecycle()
            val layoutDirection = if (prefs.languageCode == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr
            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                LigoLiveTheme(darkTheme = prefs.darkTheme) {
                    LigoRootApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun LigoRootApp(viewModel: LigoViewModel) {
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val filteredRooms by viewModel.filteredRooms.collectAsStateWithLifecycle()
    val broadcasts by viewModel.broadcasts.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val gameRecords by viewModel.gameRecords.collectAsStateWithLifecycle()
    val beanGrowthStage by viewModel.beanGrowthStage.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val clubs by viewModel.clubs.collectAsStateWithLifecycle()
    val families by viewModel.families.collectAsStateWithLifecycle()
    val chatThreads by viewModel.chatThreads.collectAsStateWithLifecycle()
    val directMessages by viewModel.directMessages.collectAsStateWithLifecycle()
    val friends by viewModel.friends.collectAsStateWithLifecycle()
    val storeItems by viewModel.storeItems.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val medals by viewModel.medals.collectAsStateWithLifecycle()
    val dailyTasks by viewModel.dailyTasks.collectAsStateWithLifecycle()
    val celebrityGifts by viewModel.celebrityGifts.collectAsStateWithLifecycle()
    val letters by viewModel.letters.collectAsStateWithLifecycle()
    val watchHistory by viewModel.watchHistory.collectAsStateWithLifecycle()
    val lastRoomSummary by viewModel.lastRoomSummary.collectAsStateWithLifecycle()
    val gifts by viewModel.gifts.collectAsStateWithLifecycle()
    val activeRoomSession by viewModel.activeRoomSession.collectAsStateWithLifecycle()
    val charmRankings by viewModel.charmRankings.collectAsStateWithLifecycle()
    val wealthRankings by viewModel.wealthRankings.collectAsStateWithLifecycle()
    val dynamicNotifications by viewModel.dynamicNotifications.collectAsStateWithLifecycle()
    val reportsLog by viewModel.reportsLog.collectAsStateWithLifecycle()
    val isRecordingVoiceBio by viewModel.isRecordingVoiceBio.collectAsStateWithLifecycle()
    val isPlayingVoiceBio by viewModel.isPlayingVoiceBio.collectAsStateWithLifecycle()

    var externalThreadToOpen by remember { mutableStateOf<ChatThread?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { msg -> snackbarHostState.showSnackbar(msg) }
    }

    when {
        !prefs.isLoggedIn -> {
            LoginScreen(
                onVerifyPasswordLogin = viewModel::verifyPasswordLogin,
                onResetPassword = viewModel::resetPassword,
                onSignInSuccess = { countryCode, phone, isNew -> viewModel.signIn(countryCode, phone, isNew) }
            )
            return
        }
        prefs.needsProfileCompletion -> {
            UserCompleteScreen(
                initialNickname = userProfile.nickname,
                initialBio = userProfile.bio,
                onSaveAndContinue = { name, bio, uri, gender, bday, interests ->
                    viewModel.completeOnboarding(name, bio, uri, gender, bday, interests)
                }
            )
            return
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: LigoRoutes.ROUTE_HOME

    val navItems = listOf(
        Triple(LigoRoutes.ROUTE_HOME, R.string.nav_live, Icons.Default.Mic),
        Triple(LigoRoutes.ROUTE_MOMENTS, R.string.nav_moments, Icons.Default.DynamicFeed),
        Triple(LigoRoutes.ROUTE_MESSAGES, R.string.nav_messages, Icons.AutoMirrored.Filled.Chat),
        Triple(LigoRoutes.ROUTE_ME, R.string.nav_me, Icons.Default.Person)
    )

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        Column {
                            val session = activeRoomSession
                            if (session != null && session.isMinimized) {
                                MinimizedRoomPill(session = session, onExpand = { viewModel.enterRoom(session.room) }, onClose = { viewModel.leaveRoom() })
                            }
                            NavigationBar {
                                navItems.forEach { (route, labelRes, icon) ->
                                    val label = stringResource(labelRes)
                                    NavigationBarItem(
                                        selected = currentRoute == route,
                                        onClick = { navigateTab(route) },
                                        icon = { Icon(icon, contentDescription = label) },
                                        label = { Text(label) },
                                        modifier = Modifier.testTag("nav_tab_$route")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    if (useRail) {
                        NavigationRail {
                            navItems.forEach { (route, labelRes, icon) ->
                                val label = stringResource(labelRes)
                                NavigationRailItem(
                                    selected = currentRoute == route,
                                    onClick = { navigateTab(route) },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("nav_rail_$route")
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                        val session = activeRoomSession
                        if (useRail && session != null && session.isMinimized) {
                            MinimizedRoomPill(session = session, onExpand = { viewModel.enterRoom(session.room) }, onClose = { viewModel.leaveRoom() })
                        }

                        NavHost(navController = navController, startDestination = LigoRoutes.ROUTE_HOME, modifier = Modifier.weight(1f)) {
                            composable(LigoRoutes.ROUTE_HOME) {
                                HomeScreen(
                                    rooms = filteredRooms,
                                    broadcasts = broadcasts,
                                    events = events,
                                    gameRecords = gameRecords,
                                    charmRankings = charmRankings,
                                    wealthRankings = wealthRankings,
                                    beanGrowthStage = beanGrowthStage,
                                    selectedCategory = selectedCategory,
                                    searchQuery = searchQuery,
                                    languageCode = prefs.languageCode,
                                    onSelectCategory = viewModel::setCategory,
                                    onSearchChange = viewModel::setSearchQuery,
                                    onJoinRoom = viewModel::enterRoom,
                                    onCreateRoom = viewModel::createAndEnterRoom,
                                    onPlayQuickGame = viewModel::playMiniGame,
                                    onPostBroadcast = viewModel::postBroadcast,
                                    onToggleJoinEvent = viewModel::toggleJoinEvent,
                                    onCreateEvent = viewModel::createEvent
                                )
                            }
                            composable(LigoRoutes.ROUTE_MOMENTS) {
                                MomentsScreen(
                                    currentUserId = userProfile.id,
                                    posts = posts,
                                    clubs = clubs,
                                    friends = friends,
                                    notifications = dynamicNotifications,
                                    observeComments = viewModel::observeComments,
                                    onToggleLike = viewModel::toggleLikePost,
                                    onCreatePost = viewModel::createPost,
                                    onUpdateVisibility = viewModel::updatePostVisibility,
                                    onDeletePost = viewModel::deletePost,
                                    onReportPost = viewModel::submitReport,
                                    onAddComment = viewModel::addComment,
                                    onToggleJoinClub = viewModel::toggleJoinClub,
                                    onCheckInClub = viewModel::checkInClub,
                                    onCreateClub = viewModel::createClub
                                )
                            }
                            composable(LigoRoutes.ROUTE_MESSAGES) {
                                MessagesScreen(
                                    threads = chatThreads,
                                    allMessages = directMessages,
                                    friends = friends,
                                    families = families,
                                    gifts = gifts,
                                    emojis = viewModel.emojiAssets,
                                    equippedBubbleId = userProfile.equippedBubbleId,
                                    externalThreadToOpen = externalThreadToOpen,
                                    onClearExternalThread = { externalThreadToOpen = null },
                                    onOpenFriendChat = viewModel::openFriendChat,
                                    onMarkThreadRead = viewModel::markThreadRead,
                                    onSendDirectMessage = viewModel::sendDirectMessage,
                                    onSendDirectGift = viewModel::sendDirectGift,
                                    onToggleFollowFriend = viewModel::toggleFollowFriend,
                                    onToggleBlockFriend = viewModel::toggleBlockFriend,
                                    onToggleJoinFamily = viewModel::toggleJoinFamily,
                                    onCheckInFamily = viewModel::checkInFamily,
                                    onCreateFamily = viewModel::createFamily
                                )
                            }
                            composable(LigoRoutes.ROUTE_ME) {
                                ProfileScreen(
                                    user = userProfile,
                                    prefs = prefs,
                                    storeItems = storeItems,
                                    transactions = transactions,
                                    medals = medals,
                                    dailyTasks = dailyTasks,
                                    celebrityGifts = celebrityGifts,
                                    letters = letters,
                                    watchHistory = watchHistory,
                                    friends = friends,
                                    clientResources = viewModel.clientResources,
                                    localResourceCount = viewModel.localResourceCount,
                                    reportsLog = reportsLog,
                                    isRecordingVoiceBio = isRecordingVoiceBio,
                                    isPlayingVoiceBio = isPlayingVoiceBio,
                                    getResourceUrl = viewModel::getResourceUrl,
                                    onUpgradeVip = viewModel::upgradeVipTier,
                                    onUpdateProfile = viewModel::updateProfile,
                                    onUpdateBoundPhone = viewModel::updateBoundPhone,
                                    onResetPassword = viewModel::resetPassword,
                                    onToggleVoiceBioRecord = viewModel::toggleVoiceBioRecording,
                                    onToggleVoiceBioPlay = viewModel::togglePlayVoiceBio,
                                    onClaimDailyCheckIn = viewModel::claimDailyCheckIn,
                                    onClaimTaskReward = viewModel::claimTaskReward,
                                    onRechargeCoins = viewModel::rechargeCoins,
                                    onExchangeDiamonds = viewModel::exchangeDiamonds,
                                    onWithdrawDiamonds = viewModel::withdrawDiamonds,
                                    onClaimReferralCode = viewModel::claimReferralCode,
                                    onBindCpPartner = viewModel::bindCpPartner,
                                    onSendCpHeartGift = viewModel::sendCpHeartGift,
                                    onToggleYouthMode = viewModel::toggleYouthMode,
                                    onSubmitFeedback = viewModel::submitFeedback,
                                    onBuyOrEquipStoreItem = viewModel::buyOrEquipStoreItem,
                                    onToggleMedalDisplay = viewModel::toggleMedalDisplay,
                                    onCreateCelebrityGift = viewModel::createCelebrityGift,
                                    onOpenWelfareLetter = viewModel::openWelfareLetter,
                                    onGiveAwayItem = viewModel::giftStoreItemToFriend,
                                    onJoinRoom = viewModel::enterRoom,
                                    onContactAgent = { ag ->
                                        externalThreadToOpen = viewModel.openAgentChat(ag)
                                        navigateTab(LigoRoutes.ROUTE_MESSAGES)
                                    },
                                    onToggleBlockFriend = viewModel::toggleBlockFriend,
                                    onSetDarkTheme = viewModel::setDarkTheme,
                                    onSetNotifications = viewModel::setNotifications,
                                    onSetLanguage = viewModel::setLanguage,
                                    onLogout = viewModel::logout,
                                    onDeleteAccount = viewModel::deleteAccount,
                                    onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                                )
                            }
                        }
                    }
                }
            }
        }

        val roomSession = activeRoomSession
        if (roomSession != null && !roomSession.isMinimized) {
            LiveRoomScreen(
                session = roomSession,
                currentUser = userProfile,
                gifts = gifts,
                celebrityGifts = celebrityGifts,
                emojis = viewModel.emojiAssets,
                gameRecords = gameRecords,
                beanGrowthStage = beanGrowthStage,
                getResourceUrl = viewModel::getResourceUrl,
                onMinimize = viewModel::minimizeRoom,
                onLeave = viewModel::leaveRoom,
                onToggleFollowHost = viewModel::toggleFollowRoomHost,
                onToggleSeat = viewModel::toggleMicSeat,
                onToggleSeatLock = viewModel::toggleSeatLock,
                onToggleOtherSeatMute = viewModel::toggleOtherSeatMute,
                onKickUserFromSeat = viewModel::kickUserFromSeat,
                onToggleSelfMute = viewModel::toggleSelfMute,
                onSendChat = viewModel::sendRoomChat,
                onSendGift = viewModel::sendRoomGift,
                onSendCelebrityGift = viewModel::sendCelebrityGiftInRoom,
                onUpdateWishGoal = viewModel::updateWishGiftGoal,
                onDismissBanner = viewModel::dismissGiftBanner,
                onToggleMusic = viewModel::toggleMusicPlayback,
                onSelectTrack = viewModel::selectMusicTrack,
                onSelectMovie = viewModel::selectWatchPartyMovie,
                onToggleMoviePlay = viewModel::toggleWatchPartyPlayback,
                onPlayMiniGame = viewModel::playMiniGame,
                onLuckyBagAction = viewModel::triggerLuckyBag,
                onUpdateRoomSettings = viewModel::updateRoomSettings,
                onInviteToMic = viewModel::inviteAudienceToMic,
                onToggleManager = viewModel::toggleAudienceManager,
                onToggleBlacklist = viewModel::toggleAudienceBlacklist,
                onRequestMicQueue = viewModel::requestMicQueue,
                onCancelMicQueue = viewModel::cancelMicQueue,
                onApproveMicQueue = viewModel::approveMicQueue,
                onClaimHonorThrone = viewModel::claimHonorThrone,
                onDismissCarBanner = viewModel::dismissCarBanner,
                onDismissEntranceEffect = viewModel::dismissEntranceEffect,
                onReplayEntrance = viewModel::replayEquippedEntrance,
                onReportRoom = viewModel::submitReport,
                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
            )
        }

        lastRoomSummary?.let { summary ->
            RoomFinishedSummaryDialog(summary = summary, onDismiss = viewModel::dismissRoomSummary)
        }
    }
}
