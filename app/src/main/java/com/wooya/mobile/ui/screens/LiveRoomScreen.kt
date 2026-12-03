package com.wooya.mobile.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.wooya.mobile.R
import com.wooya.mobile.data.ActiveRoomSession
import com.wooya.mobile.data.LigoSeedData
import com.wooya.mobile.data.model.CelebrityGiftCard
import com.wooya.mobile.data.model.EmojiAsset
import com.wooya.mobile.data.model.GameRecord
import com.wooya.mobile.data.model.GiftItem
import com.wooya.mobile.data.model.MicSeat
import com.wooya.mobile.data.model.RoomAudienceMember
import com.wooya.mobile.data.model.RoomChatMessage
import com.wooya.mobile.data.model.RoomThemeStyle
import com.wooya.mobile.data.model.UserProfile
import com.wooya.mobile.ui.components.AssetEmojiImage
import com.wooya.mobile.ui.components.EmojiPickerGrid
import com.wooya.mobile.ui.components.LevelVipBadges
import com.wooya.mobile.ui.components.LigoAvatar
import com.wooya.mobile.ui.components.LiveAudioWaveBars
import com.wooya.mobile.ui.components.StageEntranceCarOverlay
import com.wooya.mobile.ui.components.StageGiftEffectOverlay
import com.wooya.mobile.ui.components.bubbleContainerColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveRoomScreen(
    session: ActiveRoomSession,
    currentUser: UserProfile,
    gifts: List<GiftItem>,
    celebrityGifts: List<CelebrityGiftCard>,
    emojis: List<EmojiAsset>,
    gameRecords: List<GameRecord>,
    beanGrowthStage: Int,
    getResourceUrl: (String?) -> String?,
    onMinimize: () -> Unit,
    onLeave: () -> Unit,
    onToggleFollowHost: () -> Unit,
    onToggleSeat: (Int) -> Unit,
    onToggleSeatLock: (Int) -> Unit,
    onToggleOtherSeatMute: (Int) -> Unit,
    onKickUserFromSeat: (Int) -> Unit,
    onToggleSelfMute: (Boolean) -> Unit,
    onSendChat: (String, String?) -> Unit,
    onSendGift: (GiftItem, Int, String, Boolean) -> Unit,
    onSendCelebrityGift: (CelebrityGiftCard, String) -> Unit,
    onUpdateWishGoal: (GiftItem, Int) -> Unit,
    onDismissBanner: () -> Unit,
    onToggleMusic: () -> Unit,
    onSelectTrack: (Int) -> Unit,
    onSelectMovie: (String?) -> Unit,
    onToggleMoviePlay: () -> Unit,
    onPlayMiniGame: (String, Int, Boolean?, Int?) -> Unit,
    onLuckyBagAction: (Boolean) -> Unit,
    onUpdateRoomSettings: (String, String, RoomThemeStyle, Boolean, String?, Boolean) -> Unit,
    onInviteToMic: (RoomAudienceMember) -> Unit,
    onToggleManager: (String) -> Unit,
    onToggleBlacklist: (String) -> Unit,
    onRequestMicQueue: () -> Unit,
    onCancelMicQueue: (String) -> Unit,
    onApproveMicQueue: (String) -> Unit,
    onClaimHonorThrone: () -> Unit,
    onDismissCarBanner: () -> Unit,
    onDismissEntranceEffect: () -> Unit,
    onReplayEntrance: () -> Unit,
    onReportRoom: (String, String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler { onMinimize() }

    val context = LocalContext.current
    val micPermissionMessage = stringResource(R.string.room_mic_permission_needed)
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onToggleSelfMute(true) else onShowMessage(micPermissionMessage)
    }

    var chatText by remember { mutableStateOf("") }
    var showEmojiPicker by remember { mutableStateOf(false) }
    var showGiftSheet by remember { mutableStateOf(false) }
    var showGamesSheet by remember { mutableStateOf(false) }
    var showMusicSheet by remember { mutableStateOf(false) }
    var showAudienceSheet by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showLuckyBagDialog by remember { mutableStateOf(false) }
    var showHonorThroneDialog by remember { mutableStateOf(false) }
    var showWishEditorDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var selectedSeatForAction by remember { mutableStateOf<MicSeat?>(null) }

    val chatListState = rememberLazyListState()
    LaunchedEffect(session.chatMessages.size) {
        if (session.chatMessages.isNotEmpty()) chatListState.animateScrollToItem(session.chatMessages.lastIndex)
    }

    val stageDrawable = if (session.room.themeStyle == RoomThemeStyle.KTV_NEON) R.drawable.bg_room_ktv_stage else R.drawable.bg_room_party_stage
    val cdnBackdropId = when (session.room.themeStyle) {
        RoomThemeStyle.PARTY_STAGE -> "ic_room_mode_detail_bg_2"
        RoomThemeStyle.KTV_NEON -> "ic_room_mode_detail_bg_3"
        RoomThemeStyle.ROYAL_BIRTHDAY -> "ic_room_bg_throne"
        RoomThemeStyle.ROSE_WEDDING -> "ic_room_mode_detail_bg_4"
        RoomThemeStyle.STARLIGHT_DATING -> "ic_room_mode_detail_bg_5"
    }
    val cdnBackdropUrl = getResourceUrl(cdnBackdropId)
    val themeAccent = when (session.room.themeStyle) {
        RoomThemeStyle.PARTY_STAGE -> MaterialTheme.colorScheme.primary
        RoomThemeStyle.KTV_NEON -> Color(0xFF00E5FF)
        RoomThemeStyle.ROYAL_BIRTHDAY -> Color(0xFFFFC107)
        RoomThemeStyle.ROSE_WEDDING -> Color(0xFFFF4081)
        RoomThemeStyle.STARLIGHT_DATING -> Color(0xFFB388FF)
    }
    val totalStageCharm = session.micSeats.sumOf { it.charmValue }

    Box(modifier = Modifier.fillMaxSize()) {
        // Layered authentic backdrop: bundled stage + optional CDN theme art + vignette scrim
        Image(painter = painterResource(stageDrawable), contentDescription = session.room.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        if (!cdnBackdropUrl.isNullOrBlank()) {
            AsyncImage(model = cdnBackdropUrl, contentDescription = null, contentScale = ContentScale.Crop, alpha = 0.55f, modifier = Modifier.fillMaxSize())
        }
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xA60E091E),
                        themeAccent.copy(alpha = 0.16f),
                        Color(0xD90A0714)
                    )
                )
            )
        )

        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            // Top Authentic Host Capsule + Top Contributors + Room Actions
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(color = Color(0x7A16102B), shape = RoundedCornerShape(24.dp), modifier = Modifier.weight(1f)) {
                    Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        LigoAvatar(name = session.room.hostName, size = 34.dp, vipTier = session.room.hostVipTier, isSpeaking = true)
                        Spacer(Modifier.width(7.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(session.room.title, style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("ID:${session.room.id.takeLast(3)} • ${stringResource(R.string.room_online_count, session.room.onlineCount)}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFD7CFF5), maxLines = 1)
                        }
                        Button(onClick = onToggleFollowHost, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 0.dp), modifier = Modifier.height(30.dp).testTag("room_follow_button")) {
                            Text(stringResource(if (session.room.isFollowedHost) R.string.room_following else R.string.room_follow), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Row(
                    modifier = Modifier.clickable { showAudienceSheet = true }.testTag("room_audience_button"),
                    horizontalArrangement = Arrangement.spacedBy((-6).dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    session.audience.take(2).forEach { sup ->
                        LigoAvatar(name = sup.name, size = 28.dp, vipTier = sup.vipTier)
                    }
                    Surface(color = Color(0x7A16102B), shape = CircleShape, modifier = Modifier.size(34.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Groups, contentDescription = stringResource(R.string.room_audience_queue), tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                IconButton(onClick = { showSettingsDialog = true }, modifier = Modifier.size(34.dp).testTag("room_settings_button")) {
                    Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.room_settings), tint = Color.White, modifier = Modifier.size(19.dp))
                }
                IconButton(onClick = { showReportDialog = true }, modifier = Modifier.size(34.dp).testTag("room_report_button")) {
                    Icon(Icons.Default.Flag, contentDescription = "Report Room", tint = Color.White, modifier = Modifier.size(19.dp))
                }
                IconButton(onClick = onMinimize, modifier = Modifier.size(34.dp).testTag("room_minimize_button")) {
                    Icon(Icons.Default.ExpandMore, contentDescription = stringResource(R.string.room_minimize), tint = Color.White, modifier = Modifier.size(21.dp))
                }
                IconButton(onClick = onLeave, modifier = Modifier.size(34.dp).testTag("room_leave_button")) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.room_leave), tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }

            Spacer(Modifier.height(6.dp))

            // Floating Room Sub-Header Pills (Charm, Honor Throne, Wish Gift, Lucky Bag, Entrance Ride)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = Color(0x80241744), shape = RoundedCornerShape(14.dp)) {
                    Text("🔥 $totalStageCharm", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
                }
                Surface(
                    onClick = { showHonorThroneDialog = true },
                    color = Color(0x993E2723),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.border(1.dp, Color(0x66FFD54F), RoundedCornerShape(14.dp)).testTag("room_honor_throne_button")
                ) {
                    Text("👑 ${session.honorThrone.holderName}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFE082), maxLines = 1, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
                }
                Surface(
                    onClick = { showWishEditorDialog = true },
                    color = Color(0x801B1438),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("room_wish_gift_pill")
                ) {
                    val wishFrac = (session.wishGift.currentCount.toFloat() / session.wishGift.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)
                    Column(modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)) {
                        Text("${session.wishGift.giftEmoji} ${session.wishGift.currentCount}/${session.wishGift.targetCount}", style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1)
                        LinearProgressIndicator(progress = { wishFrac }, color = Color(0xFF00E5FF), trackColor = Color(0x44FFFFFF), modifier = Modifier.width(54.dp).height(2.5.dp).clip(RoundedCornerShape(2.dp)))
                    }
                }
                Surface(
                    onClick = { showLuckyBagDialog = true },
                    color = Color(0x99880E4F),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("room_lucky_bag_button")
                ) {
                    Row(modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Default.Redeem, contentDescription = stringResource(R.string.room_lucky_bag), tint = Color(0xFFFFD54F), modifier = Modifier.size(13.dp))
                        Text(if (session.room.luckyBagCoinsRemaining > 0) "${session.room.luckyBagCoinsRemaining}" else "Bag", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
                if (currentUser.equippedCarId != null) {
                    Surface(onClick = onReplayEntrance, color = Color(0x80112A3E), shape = RoundedCornerShape(14.dp)) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Icon(Icons.Default.DirectionsCar, contentDescription = "Replay Entrance", tint = Color(0xFF00E5FF), modifier = Modifier.size(13.dp))
                            Text("Ride", style = MaterialTheme.typography.labelSmall, color = Color(0xFF00E5FF))
                        }
                    }
                }
            }

            if (session.room.isVideoRoom) {
                Spacer(Modifier.height(4.dp))
                Surface(color = Color(0x7016102B), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Videocam, contentDescription = "Video Stage", tint = Color(0xFF00E5FF), modifier = Modifier.size(16.dp))
                        Text("Video Stage Active • ${session.room.themeStyle.title}", style = MaterialTheme.typography.labelMedium, color = Color.White)
                    }
                }
            }

            if (session.selectedMovieId != null) {
                val movie = LigoSeedData.watchPartyMovies.firstOrNull { it.id == session.selectedMovieId }
                if (movie != null) {
                    Spacer(Modifier.height(4.dp))
                    Surface(color = Color(0x9916102B), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Movie, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            val min = session.watchPartyElapsedSec / 60
                            val sec = session.watchPartyElapsedSec % 60
                            Text("${movie.title} • $min:${sec.toString().padStart(2, '0')}/${movie.durationLabel}", style = MaterialTheme.typography.labelMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            IconButton(onClick = onToggleMoviePlay, modifier = Modifier.size(28.dp)) {
                                Icon(if (session.isWatchPartyPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Watch Party Play/Pause", tint = Color.White)
                            }
                            IconButton(onClick = { onSelectMovie(null) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Exit Watch Party", tint = Color.White)
                            }
                        }
                    }
                }
            }

            if (session.room.isPkActive) {
                Spacer(Modifier.height(5.dp))
                val total = (session.room.pkLeftScore + session.room.pkRightScore).coerceAtLeast(1)
                val ratio = session.room.pkLeftScore.toFloat() / total.toFloat()
                Surface(color = Color(0x9919102E), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("🔥 ${session.room.pkLeftScore}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFF5252), fontWeight = FontWeight.Bold)
                            Text("⚔️ PK ${session.pkRemainingSec / 60}:${(session.pkRemainingSec % 60).toString().padStart(2, '0')}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold)
                            Text("${session.pkOpponentName} ${session.room.pkRightScore}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Spacer(Modifier.height(3.dp))
                        LinearProgressIndicator(progress = { ratio }, color = Color(0xFFFF4081), trackColor = Color(0xFF00E5FF), modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(4.dp)))
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Authentic Ligo Stage: 1 Prominent Center Host Throne + 8 Circular Guest Mic Seats (4x2)
            val hostSeat = session.micSeats.firstOrNull()
            val guestSeats = session.micSeats.drop(1)

            if (hostSeat != null) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    HostThroneSeatNode(
                        seat = hostSeat,
                        topic = session.room.topic,
                        onClick = { selectedSeatForAction = hostSeat }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                guestSeats.chunked(4).forEach { rowSeats ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        rowSeats.forEach { seat ->
                            CircularMicPedestal(
                                seat = seat,
                                isCurrentUser = seat.userId == currentUser.id,
                                accentColor = themeAccent,
                                onClick = {
                                    if (seat.userId == null && !seat.isLocked) onToggleSeat(seat.seatIndex)
                                    else selectedSeatForAction = seat
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Room Live Chat Stream
            LazyColumn(state = chatListState, verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.weight(1f).fillMaxWidth()) {
                items(session.chatMessages, key = { it.id }) { msg -> RoomChatBubble(msg = msg) }
            }

            AnimatedVisibility(visible = showEmojiPicker) {
                EmojiPickerGrid(emojis = emojis, onSelect = { emoji -> onSendChat("", emoji.fileName); showEmojiPicker = false })
            }

            Spacer(Modifier.height(6.dp))

            // Bottom Stage Controls
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = chatText,
                    onValueChange = { chatText = it },
                    placeholder = { Text(stringResource(R.string.room_chat_hint), maxLines = 1) },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    trailingIcon = {
                        IconButton(onClick = { if (chatText.isNotBlank()) { onSendChat(chatText, null); chatText = "" } }, modifier = Modifier.testTag("room_send_chat_button")) {
                            Icon(Icons.Default.Send, contentDescription = stringResource(R.string.room_send))
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("room_chat_input")
                )

                Surface(onClick = { showEmojiPicker = !showEmojiPicker }, shape = CircleShape, color = Color(0x991E1538), modifier = Modifier.size(48.dp).testTag("room_emoji_toggle_button")) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.EmojiEmotions, contentDescription = "Emoji", tint = Color.White) }
                }
                Surface(
                    onClick = {
                        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                        if (hasPerm) onToggleSelfMute(true) else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    shape = CircleShape,
                    color = if (session.isSelfMuted) Color(0x991E1538) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp).testTag("room_mic_toggle_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(if (session.isSelfMuted) Icons.Default.MicOff else Icons.Default.Mic, contentDescription = "Mic", tint = Color.White)
                    }
                }
                Surface(onClick = { showGamesSheet = true }, shape = CircleShape, color = Color(0x991E1538), modifier = Modifier.size(48.dp).testTag("room_games_button")) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Casino, contentDescription = stringResource(R.string.room_games), tint = Color(0xFFFFD54F)) }
                }
                Surface(onClick = { showMusicSheet = true }, shape = CircleShape, color = if (session.isMusicPlaying) MaterialTheme.colorScheme.primary else Color(0x991E1538), modifier = Modifier.size(48.dp).testTag("room_music_button")) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.MusicNote, contentDescription = stringResource(R.string.room_music), tint = Color.White) }
                }
                Surface(onClick = { showGiftSheet = true }, shape = CircleShape, color = Color(0xFFFF4081), modifier = Modifier.size(48.dp).testTag("room_gift_button")) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.CardGiftcard, contentDescription = stringResource(R.string.room_gifts), tint = Color.White) }
                }
            }
        }

        // Animated Sweeping Entrance Car Overlay
        session.activeEntranceEffect?.let { entrance ->
            StageEntranceCarOverlay(
                event = entrance,
                onDismiss = {
                    onDismissEntranceEffect()
                    onDismissCarBanner()
                }
            )
        }

        // Animated Full-Stage Gift & Combo Banner Overlay
        session.latestGiftBanner?.let { banner ->
            StageGiftEffectOverlay(
                banner = banner,
                onDismiss = onDismissBanner
            )
        }
    }

    if (showGiftSheet) {
        val recipients = session.micSeats.filter { it.userName != null }.mapNotNull { it.userName }.ifEmpty { listOf(session.room.hostName) }
        ModalBottomSheet(onDismissRequest = { showGiftSheet = false }) {
            RoomGiftSheet(
                coins = currentUser.coins,
                gifts = gifts,
                celebrityGifts = celebrityGifts,
                recipients = recipients,
                onSend = { gift, combo, recipient, fromBackpack -> onSendGift(gift, combo, recipient, fromBackpack); showGiftSheet = false },
                onSendCelebrity = { card, recipient -> onSendCelebrityGift(card, recipient); showGiftSheet = false }
            )
        }
    }
    if (showGamesSheet) {
        ModalBottomSheet(onDismissRequest = { showGamesSheet = false }) {
            RoomGamesSheet(lastResult = session.lastGameResult, records = gameRecords, beanGrowthStage = beanGrowthStage, onPlay = onPlayMiniGame)
        }
    }
    if (showMusicSheet) {
        ModalBottomSheet(onDismissRequest = { showMusicSheet = false }) {
            RoomMusicSheet(currentIndex = session.currentMusicIndex, isPlaying = session.isMusicPlaying, elapsedSec = session.musicElapsedSec, onTogglePlay = onToggleMusic, onSelectTrack = onSelectTrack)
        }
    }
    if (showAudienceSheet) {
        ModalBottomSheet(onDismissRequest = { showAudienceSheet = false }) {
            RoomAudienceAndQueueSheet(
                audience = session.audience,
                micQueue = session.micQueue,
                currentUserId = currentUser.id,
                selectedMovieId = session.selectedMovieId,
                onInviteToMic = onInviteToMic,
                onToggleManager = onToggleManager,
                onToggleBlacklist = onToggleBlacklist,
                onRequestMic = onRequestMicQueue,
                onCancelQueue = onCancelMicQueue,
                onApproveQueue = onApproveMicQueue,
                onSelectMovie = { onSelectMovie(it); showAudienceSheet = false }
            )
        }
    }
    if (showHonorThroneDialog) {
        HonorThroneDialog(throne = session.honorThrone, onDismiss = { showHonorThroneDialog = false }, onClaimThrone = { onClaimHonorThrone(); showHonorThroneDialog = false })
    }
    if (showWishEditorDialog) {
        WishGiftConfigDialog(
            currentGoal = session.wishGift,
            gifts = gifts,
            onDismiss = { showWishEditorDialog = false },
            onSave = { g, count -> onUpdateWishGoal(g, count); showWishEditorDialog = false },
            onSendNow = { showWishEditorDialog = false; showGiftSheet = true }
        )
    }
    if (showSettingsDialog) {
        RoomSettingsDialog(
            room = session.room,
            onDismiss = { showSettingsDialog = false },
            onSave = { title, topic, style, pk, pin, lockAll ->
                onUpdateRoomSettings(title, topic, style, pk, pin, lockAll)
                showSettingsDialog = false
            }
        )
    }
    if (showLuckyBagDialog) {
        RoomLuckyBagDialog(remainingCoins = session.room.luckyBagCoinsRemaining, onDismiss = { showLuckyBagDialog = false }, onDrop = { onLuckyBagAction(true); showLuckyBagDialog = false }, onClaim = { onLuckyBagAction(false); showLuckyBagDialog = false })
    }
    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Report ${session.room.title}") },
            text = { Text("Report inappropriate voice audio or room behavior to Ligo Safety Center?") },
            confirmButton = {
                Button(onClick = { onReportRoom(session.room.title, "Live Room Content"); showReportDialog = false }) { Text("Report") }
            },
            dismissButton = { TextButton(onClick = { showReportDialog = false }) { Text(stringResource(R.string.common_cancel)) } }
        )
    }
    selectedSeatForAction?.let { seat ->
        RoomSeatActionDialog(
            seat = seat,
            isCurrentUser = seat.userId == currentUser.id,
            onDismiss = { selectedSeatForAction = null },
            onToggleSeat = { onToggleSeat(seat.seatIndex); selectedSeatForAction = null },
            onToggleLock = { onToggleSeatLock(seat.seatIndex); selectedSeatForAction = null },
            onToggleMuteSeat = { onToggleOtherSeatMute(seat.seatIndex); selectedSeatForAction = null },
            onKickSeat = { onKickUserFromSeat(seat.seatIndex); selectedSeatForAction = null },
            onSendGift = { selectedSeatForAction = null; showGiftSheet = true }
        )
    }
}

@Composable
private fun HostThroneSeatNode(
    seat: MicSeat,
    topic: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .testTag("mic_seat_${seat.seatIndex}")
    ) {
        Box(contentAlignment = Alignment.BottomCenter) {
            LigoAvatar(
                name = seat.userName ?: "Host",
                size = 64.dp,
                vipTier = seat.vipTier,
                isSpeaking = seat.isSpeaking && !seat.isMuted,
                frameId = seat.frameId
            )
            Surface(color = Color(0xFFFFD54F), shape = RoundedCornerShape(8.dp)) {
                Text(
                    text = "👑 HOST • 🔥${seat.charmValue}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF1A0F00),
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                )
            }
        }
        Spacer(Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(seat.userName ?: "Host", style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
            if (seat.isSpeaking && !seat.isMuted) LiveAudioWaveBars()
        }
        Text(
            text = topic,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFD0C6EE),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CircularMicPedestal(
    seat: MicSeat,
    isCurrentUser: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("mic_seat_${seat.seatIndex}")
    ) {
        if (seat.userName != null) {
            Box(contentAlignment = Alignment.BottomEnd) {
                LigoAvatar(
                    name = seat.userName,
                    size = 50.dp,
                    vipTier = seat.vipTier,
                    isSpeaking = seat.isSpeaking && !seat.isMuted,
                    frameId = seat.frameId
                )
                if (seat.isMuted) {
                    Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(MaterialTheme.colorScheme.error), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.MicOff, contentDescription = "Muted", tint = Color.White, modifier = Modifier.size(10.dp))
                    }
                } else if (seat.isSpeaking) {
                    LiveAudioWaveBars()
                }
            }
            Text(
                text = seat.userName,
                style = MaterialTheme.typography.labelSmall,
                color = if (isCurrentUser) Color(0xFFFFD54F) else Color.White,
                fontWeight = if (isCurrentUser) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Surface(color = Color(0x66FFFFFF), shape = RoundedCornerShape(8.dp)) {
                Text("🔥 ${seat.charmValue}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFE082), modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
            }
        } else {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color(0x52181130))
                    .border(
                        width = 1.dp,
                        color = if (seat.isLocked) Color(0x88FFAB40) else accentColor.copy(alpha = 0.5f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (seat.isLocked) Icons.Default.Lock else Icons.Default.Mic,
                    contentDescription = "Seat ${seat.seatIndex + 1}",
                    tint = if (seat.isLocked) Color(0xFFFFAB40) else Color(0xB3FFFFFF),
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = if (seat.isLocked) stringResource(R.string.room_seat_locked) else "Mic ${seat.seatIndex}",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xB3FFFFFF),
                maxLines = 1
            )
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun RoomChatBubble(msg: RoomChatMessage) {
    val defaultBg = when {
        msg.isGiftNotice -> Color(0xAA4A148C)
        msg.isSystem -> Color(0x801A237E)
        else -> Color(0x78141028)
    }
    val bubbleBg = if (!msg.isSystem && !msg.isGiftNotice) bubbleContainerColor(msg.bubbleId, defaultBg).copy(alpha = 0.82f) else defaultBg

    Surface(color = bubbleBg, shape = RoundedCornerShape(14.dp)) {
        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (!msg.isSystem) {
                LevelVipBadges(level = msg.senderLevel, vipTier = msg.vipTier)
                Text("${msg.senderName}:", style = MaterialTheme.typography.labelMedium, color = Color(0xFFFFD54F), fontWeight = FontWeight.SemiBold)
            }
            if (msg.content.isNotBlank()) Text(msg.content, style = MaterialTheme.typography.bodyMedium, color = Color.White)
            if (!msg.emojiAssetName.isNullOrBlank()) AssetEmojiImage(fileName = msg.emojiAssetName, contentDescription = "Emoji", modifier = Modifier.size(28.dp))
        }
    }
}
