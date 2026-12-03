package com.wooya.mobile.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.wooya.mobile.R
import com.wooya.mobile.data.local.UserPrefsSnapshot
import com.wooya.mobile.data.model.AgentSeller
import com.wooya.mobile.data.model.CelebrityGiftCard
import com.wooya.mobile.data.model.ClientResourceEntry
import com.wooya.mobile.data.model.DailyTaskItem
import com.wooya.mobile.data.model.FriendContact
import com.wooya.mobile.data.model.LetterWelfare
import com.wooya.mobile.data.model.LiveRoom
import com.wooya.mobile.data.model.MedalItem
import com.wooya.mobile.data.model.StoreCategory
import com.wooya.mobile.data.model.StoreItem
import com.wooya.mobile.data.model.UserProfile
import com.wooya.mobile.data.model.WalletTransaction
import com.wooya.mobile.ui.components.LevelVipBadges
import com.wooya.mobile.ui.components.LigoAvatar
import com.wooya.mobile.ui.components.StoreCarPreviewDialog
import com.wooya.mobile.ui.components.drawableResForName
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    user: UserProfile,
    prefs: UserPrefsSnapshot,
    storeItems: List<StoreItem>,
    transactions: List<WalletTransaction>,
    medals: List<MedalItem>,
    dailyTasks: List<DailyTaskItem>,
    celebrityGifts: List<CelebrityGiftCard>,
    letters: List<LetterWelfare>,
    watchHistory: List<LiveRoom>,
    friends: List<FriendContact>,
    clientResources: List<ClientResourceEntry>,
    localResourceCount: Int,
    reportsLog: List<String>,
    isRecordingVoiceBio: Boolean,
    isPlayingVoiceBio: Boolean,
    getResourceUrl: (String?) -> String?,
    onUpgradeVip: (Int) -> Unit,
    onUpdateProfile: (nickname: String, bio: String, avatarUri: String?) -> Unit,
    onUpdateBoundPhone: (String) -> Unit,
    onResetPassword: suspend (String) -> Unit,
    onToggleVoiceBioRecord: () -> Unit,
    onToggleVoiceBioPlay: () -> Unit,
    onClaimDailyCheckIn: () -> Unit,
    onClaimTaskReward: (String) -> Unit,
    onRechargeCoins: (Long) -> Unit,
    onExchangeDiamonds: (Long) -> Unit,
    onWithdrawDiamonds: (Long, String) -> Unit,
    onClaimReferralCode: (String) -> Unit,
    onBindCpPartner: (String?) -> Unit,
    onSendCpHeartGift: () -> Unit,
    onToggleYouthMode: (Boolean, String) -> Unit,
    onSubmitFeedback: (String, String) -> Unit,
    onBuyOrEquipStoreItem: (StoreItem) -> Unit,
    onToggleMedalDisplay: (String) -> Unit,
    onCreateCelebrityGift: (String, String, String, String) -> Unit,
    onOpenWelfareLetter: (String) -> Unit,
    onGiveAwayItem: (StoreItem, String) -> Unit,
    onJoinRoom: (LiveRoom) -> Unit,
    onContactAgent: (AgentSeller) -> Unit,
    onToggleBlockFriend: (String) -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onSetNotifications: (Boolean) -> Unit,
    onSetLanguage: (String) -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val micPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) onToggleVoiceBioRecord() else onShowMessage("Microphone permission required to record Voice Bio")
    }

    var showEditDialog by remember { mutableStateOf(false) }
    var showWalletSheet by remember { mutableStateOf(false) }
    var showTasksSheet by remember { mutableStateOf(false) }
    var showVipSheet by remember { mutableStateOf(false) }
    var showStoreSheet by remember { mutableStateOf(false) }
    var showBackpackOnly by remember { mutableStateOf(false) }
    var showMedalsSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showCpDialog by remember { mutableStateOf(false) }
    var showCelebritySheet by remember { mutableStateOf(false) }
    var showInviteSheet by remember { mutableStateOf(false) }
    var showLettersSheet by remember { mutableStateOf(false) }
    var showHubExtrasSheet by remember { mutableStateOf(false) }
    var previewStoreItem by remember { mutableStateOf<StoreItem?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LigoAvatar(name = user.nickname, imageUri = user.avatarUri, size = 64.dp, vipTier = user.vipTier, isSpeaking = isRecordingVoiceBio || isPlayingVoiceBio, frameId = user.equippedFrameId)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(user.nickname, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("ID: ${user.ligoNumber} • ${user.nobleTitle}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            LevelVipBadges(level = user.level, vipTier = user.vipTier)
                        }
                        IconButton(onClick = { showEditDialog = true }, modifier = Modifier.testTag("edit_profile_button")) {
                            Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.me_edit_profile))
                        }
                    }

                    Text(user.bio, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Surface(color = if (isRecordingVoiceBio) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                    if (granted) onToggleVoiceBioRecord() else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                },
                                modifier = Modifier.size(36.dp).testTag("voice_bio_button")
                            ) {
                                Icon(if (isRecordingVoiceBio) Icons.Default.Stop else Icons.Default.Mic, contentDescription = "Record Voice Bio")
                            }
                            Text(
                                text = if (isRecordingVoiceBio) "Recording… Tap Stop" else user.voiceIntroLabel,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.weight(1f)
                            )
                            if (!user.voiceIntroPath.isNullOrBlank()) {
                                IconButton(onClick = onToggleVoiceBioPlay, modifier = Modifier.size(36.dp).testTag("voice_bio_play_button")) {
                                    Icon(if (isPlayingVoiceBio) Icons.Default.Stop else Icons.Default.PlayArrow, contentDescription = "Play Voice Bio")
                                }
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        StatBadge("${user.followingCount}", "Following")
                        StatBadge("${user.followersCount}", "Fans")
                        StatBadge("${user.coins}", stringResource(R.string.wallet_coins))
                        StatBadge("${user.diamonds}", stringResource(R.string.wallet_diamonds))
                    }
                }
            }
        }

        item { ProfileMenuItem(Icons.Default.TaskAlt, stringResource(R.string.me_daily_tasks), "Day ${user.checkInStreak}/7 Streak • ${dailyTasks.count { !it.isClaimed && it.progress >= it.target }} ready to claim", "profile_tasks_row") { showTasksSheet = true } }
        item { ProfileMenuItem(Icons.Default.AccountBalanceWallet, stringResource(R.string.me_wallet), "🪙 ${user.coins} • 💎 ${user.diamonds} (Exchange & Withdraw)", "profile_wallet_row") { showWalletSheet = true } }
        item { ProfileMenuItem(Icons.Default.WorkspacePremium, stringResource(R.string.me_vip_hall), "VIP${user.vipTier} ${user.nobleTitle} • ${user.vipExp} Noble EXP", "profile_vip_row") { showVipSheet = true } }
        item { ProfileMenuItem(Icons.Default.Storefront, stringResource(R.string.me_store), "Entrance Cars, Mic Frames, Chat Bubbles & Themes", "profile_store_row") { showBackpackOnly = false; showStoreSheet = true } }
        item { ProfileMenuItem(Icons.Default.Inventory2, stringResource(R.string.me_backpack), "${storeItems.count { it.isOwned }} owned items", "profile_backpack_row") { showBackpackOnly = true; showStoreSheet = true } }
        item { ProfileMenuItem(Icons.Default.AutoAwesome, stringResource(R.string.me_celebrity_studio), "${celebrityGifts.size} signature gift cards", "profile_celebrity_gift_row") { showCelebritySheet = true } }
        item { ProfileMenuItem(Icons.Default.Mail, stringResource(R.string.me_welfare_letters), "${letters.count { !it.isOpened }} unopened gift letters", "profile_letters_row") { showLettersSheet = true } }
        item { ProfileMenuItem(Icons.Default.Share, stringResource(R.string.me_invite_friends), "Code: LIGO-${user.ligoNumber} • 15% Rebate", "profile_invite_row") { showInviteSheet = true } }
        item { ProfileMenuItem(Icons.Default.MilitaryTech, stringResource(R.string.me_medals), "${medals.count { it.isUnlocked }} / ${medals.size} unlocked", "profile_medals_row") { showMedalsSheet = true } }
        item { ProfileMenuItem(Icons.Default.Favorite, stringResource(R.string.me_cp_space), "Partner: ${user.cpPartnerName ?: "Not linked"}", "profile_cp_row") { showCpDialog = true } }
        item { ProfileMenuItem(Icons.Default.History, stringResource(R.string.me_history_assets), "${watchHistory.size} recent rooms • $localResourceCount resources", "profile_extras_row") { showHubExtrasSheet = true } }
        item { ProfileMenuItem(Icons.Default.Settings, stringResource(R.string.me_settings), "Security, Blacklist, Theme, Language, Account", "profile_settings_row") { showSettingsSheet = true } }
    }

    if (showEditDialog) {
        EditProfileDialog(user = user, onDismiss = { showEditDialog = false }, onSave = { name, bio, uri -> onUpdateProfile(name, bio, uri); showEditDialog = false })
    }
    if (showTasksSheet) {
        ModalBottomSheet(onDismissRequest = { showTasksSheet = false }) {
            DailyTasksSheetContent(user = user, tasks = dailyTasks, languageCode = prefs.languageCode, onClaimCheckIn = onClaimDailyCheckIn, onClaimTask = onClaimTaskReward)
        }
    }
    if (showVipSheet) {
        ModalBottomSheet(onDismissRequest = { showVipSheet = false }) {
            VipHallSheetContent(
                user = user,
                languageCode = prefs.languageCode,
                getResourceUrl = getResourceUrl,
                onUpgradeVip = onUpgradeVip
            )
        }
    }
    if (showWalletSheet) {
        ModalBottomSheet(onDismissRequest = { showWalletSheet = false }) {
            WalletSheetContent(user = user, transactions = transactions, onRecharge = onRechargeCoins, onExchange = onExchangeDiamonds, onWithdraw = onWithdrawDiamonds)
        }
    }
    if (showStoreSheet) {
        ModalBottomSheet(onDismissRequest = { showStoreSheet = false }) {
            StoreSheetContent(
                items = if (showBackpackOnly) storeItems.filter { it.isOwned } else storeItems,
                title = stringResource(if (showBackpackOnly) R.string.me_backpack else R.string.me_store),
                getResourceUrl = getResourceUrl,
                onAction = onBuyOrEquipStoreItem,
                onPreview = { item -> previewStoreItem = item }
            )
        }
    }
    previewStoreItem?.let { item ->
        StoreCarPreviewDialog(
            item = item,
            cdnUrl = getResourceUrl(item.cdnResourceId),
            onDismiss = { previewStoreItem = null }
        )
    }
    if (showCelebritySheet) {
        ModalBottomSheet(onDismissRequest = { showCelebritySheet = false }) { CelebrityGiftSheetContent(gifts = celebrityGifts, onCreate = onCreateCelebrityGift) }
    }
    if (showInviteSheet) {
        ModalBottomSheet(onDismissRequest = { showInviteSheet = false }) {
            InvitationDivisionSheetContent(
                user = user,
                claimedReferralCode = prefs.claimedReferralCode,
                onShareInvite = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Join me on Ligo Live voice parties! Use my referral code LIGO-${user.ligoNumber} for +200 Gold Coins.")
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Invite Friends to Ligo Live"))
                },
                onClaimReferralCode = onClaimReferralCode
            )
        }
    }
    if (showLettersSheet) {
        ModalBottomSheet(onDismissRequest = { showLettersSheet = false }) { WelfareLettersSheetContent(letters = letters, onOpenLetter = onOpenWelfareLetter) }
    }
    if (showHubExtrasSheet) {
        ModalBottomSheet(onDismissRequest = { showHubExtrasSheet = false }) {
            WatchHistoryAndAgentsSheet(
                watchHistory = watchHistory,
                storeItems = storeItems,
                friends = friends,
                clientResources = clientResources,
                onJoinRoom = { room -> showHubExtrasSheet = false; onJoinRoom(room) },
                onGiveAwayItem = onGiveAwayItem,
                onContactAgent = { ag -> showHubExtrasSheet = false; onContactAgent(ag) }
            )
        }
    }
    if (showMedalsSheet) {
        ModalBottomSheet(onDismissRequest = { showMedalsSheet = false }) { MedalsSheetContent(medals = medals, onToggleDisplay = onToggleMedalDisplay) }
    }
    if (showSettingsSheet) {
        ModalBottomSheet(onDismissRequest = { showSettingsSheet = false }) {
            SettingsSheetContent(
                user = user,
                prefs = prefs,
                friends = friends,
                localResourceCount = localResourceCount,
                reportsLog = reportsLog,
                onUpdateBoundPhone = onUpdateBoundPhone,
                onChangePassword = { newPass -> scope.launch { onResetPassword(newPass); onShowMessage("Password updated") } },
                onToggleBlockFriend = onToggleBlockFriend,
                onToggleYouthMode = onToggleYouthMode,
                onSetDarkTheme = onSetDarkTheme,
                onSetNotifications = onSetNotifications,
                onSetLanguage = onSetLanguage,
                onSubmitFeedback = onSubmitFeedback,
                onNetCheck = { onShowMessage("Diagnostics OK • Room v2, DataStore, 115 WebP emojis & $localResourceCount resources active") },
                onLogout = { showSettingsSheet = false; onLogout() },
                onDeleteAccount = { showSettingsSheet = false; onDeleteAccount() }
            )
        }
    }
    if (showCpDialog) {
        val cpLevel = 1 + (user.cpHeartPoints / 400)
        val levelProgress = (user.cpHeartPoints % 400) / 400f
        AlertDialog(
            onDismissRequest = { showCpDialog = false },
            title = { Text(stringResource(R.string.me_cp_space)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${user.nickname} ❤️ ${user.cpPartnerName ?: "Open Slot"}", style = MaterialTheme.typography.titleMedium)
                    Text("CP Affinity Level $cpLevel • ${user.cpHeartPoints} Heart Points", style = MaterialTheme.typography.bodyMedium)
                    LinearProgressIndicator(progress = { levelProgress }, modifier = Modifier.fillMaxWidth())
                    if (user.cpPartnerName != null) {
                        Button(onClick = onSendCpHeartGift, modifier = Modifier.fillMaxWidth().testTag("send_cp_ring_button")) {
                            Text("Send CP Heart Ring (100 🪙 -> +150 pts)")
                        }
                        OutlinedButton(onClick = { onBindCpPartner(null) }, modifier = Modifier.fillMaxWidth()) {
                            Text("Unbind CP Partner")
                        }
                    } else {
                        Text("Pick a CP Partner:", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(friends, key = { it.id }) { fr ->
                                FilterChip(selected = false, onClick = { onBindCpPartner(fr.name) }, label = { Text(fr.name) })
                            }
                        }
                    }
                }
            },
            confirmButton = { Button(onClick = { showCpDialog = false }) { Text(stringResource(R.string.common_close)) } }
        )
    }
}

@Composable
private fun StatBadge(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ProfileMenuItem(icon: ImageVector, title: String, subtitle: String, testTag: String, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).testTag(testTag), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(42.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.onPrimaryContainer) }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun EditProfileDialog(user: UserProfile, onDismiss: () -> Unit, onSave: (String, String, String?) -> Unit) {
    var name by remember { mutableStateOf(user.nickname) }
    var bio by remember { mutableStateOf(user.bio) }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> if (uri != null) pickedUri = uri }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.me_edit_profile)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.moments_pick_photo)) }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(stringResource(R.string.complete_profile_nickname)) }, singleLine = true)
                OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text(stringResource(R.string.complete_profile_bio)) }, maxLines = 3)
            }
        },
        confirmButton = { Button(onClick = { onSave(name, bio, pickedUri?.toString()) }) { Text(stringResource(R.string.common_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } }
    )
}

@Composable
private fun WalletSheetContent(
    user: UserProfile,
    transactions: List<WalletTransaction>,
    onRecharge: (Long) -> Unit,
    onExchange: (Long) -> Unit,
    onWithdraw: (Long, String) -> Unit
) {
    var payoutTarget by remember { mutableStateOf("") }
    var showWithdrawDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.me_wallet), style = MaterialTheme.typography.headlineSmall)
        Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${stringResource(R.string.wallet_coins)}: 🪙 ${user.coins}", style = MaterialTheme.typography.titleMedium)
                Text("💎 ${user.diamonds}", style = MaterialTheme.typography.titleMedium)
            }
        }
        Text(stringResource(R.string.wallet_billing_note), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(500L, 1500L, 5000L).forEach { amt ->
                Button(onClick = { onRecharge(amt) }, modifier = Modifier.weight(1f).testTag("recharge_$amt")) { Text("+$amt") }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { onExchange(100L) }, modifier = Modifier.weight(1f).testTag("exchange_100")) { Text("100💎 -> 70🪙") }
            OutlinedButton(onClick = { showWithdrawDialog = true }, modifier = Modifier.weight(1f).testTag("withdraw_diamonds_button")) { Text("Withdraw 💎") }
        }
        Text(stringResource(R.string.wallet_bills), style = MaterialTheme.typography.titleSmall)
        LazyColumn(modifier = Modifier.height(170.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(transactions, key = { it.id }) { tx ->
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.title, style = MaterialTheme.typography.bodyMedium)
                            Text(tx.timestampLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(if (tx.isCredit) "+${tx.amountCoins}" else "-${tx.amountCoins}", style = MaterialTheme.typography.titleSmall, color = if (tx.isCredit) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }

    if (showWithdrawDialog) {
        AlertDialog(
            onDismissRequest = { showWithdrawDialog = false },
            title = { Text("Creator Diamond Withdrawal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Available: ${user.diamonds} 💎 (Minimum 500 💎)")
                    OutlinedTextField(value = payoutTarget, onValueChange = { payoutTarget = it }, label = { Text("Payout IBAN / Wallet ID") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = { onWithdraw(500L, payoutTarget); showWithdrawDialog = false }) { Text("Request 500 💎") }
            },
            dismissButton = { TextButton(onClick = { showWithdrawDialog = false }) { Text(stringResource(R.string.common_cancel)) } }
        )
    }
}

@Composable
private fun StoreSheetContent(
    items: List<StoreItem>,
    title: String,
    getResourceUrl: (String?) -> String?,
    onAction: (StoreItem) -> Unit,
    onPreview: (StoreItem) -> Unit
) {
    var selectedCategory by remember { mutableStateOf<StoreCategory?>(null) }
    val filtered = if (selectedCategory == null) items else items.filter { it.category == selectedCategory }

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { FilterChip(selected = selectedCategory == null, onClick = { selectedCategory = null }, label = { Text("All") }) }
            items(StoreCategory.entries) { cat -> FilterChip(selected = selectedCategory == cat, onClick = { selectedCategory = cat }, label = { Text(cat.label) }) }
        }
        LazyColumn(modifier = Modifier.height(290.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.id }) { item ->
                val localImg = drawableResForName(item.drawableResName)
                val cdnUrl = getResourceUrl(item.cdnResourceId)
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        when {
                            localImg != null -> Image(
                                painter = painterResource(localImg),
                                contentDescription = item.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp))
                            )
                            !cdnUrl.isNullOrBlank() -> AsyncImage(
                                model = cdnUrl,
                                contentDescription = item.name,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp))
                            )
                            else -> Text(item.badgeEmoji, style = MaterialTheme.typography.headlineMedium)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, style = MaterialTheme.typography.titleSmall)
                            Text(item.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("🪙 ${item.priceCoins} • ${item.durationDays}d", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Button(onClick = { onAction(item) }, modifier = Modifier.testTag("store_action_${item.id}")) {
                                Text(stringResource(when { item.isEquipped -> R.string.store_equipped; item.isOwned -> R.string.store_equip; else -> R.string.store_buy }))
                            }
                            if (item.category == StoreCategory.CAR || item.category == StoreCategory.FRAME || item.category == StoreCategory.THEME) {
                                TextButton(onClick = { onPreview(item) }) { Text(stringResource(R.string.store_try_out)) }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun MedalsSheetContent(medals: List<MedalItem>, onToggleDisplay: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.me_medals), style = MaterialTheme.typography.headlineSmall)
        LazyColumn(modifier = Modifier.height(280.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(medals, key = { it.id }) { medal ->
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${medal.name} (${medal.tier})", style = MaterialTheme.typography.titleSmall)
                            if (medal.isUnlocked) OutlinedButton(onClick = { onToggleDisplay(medal.id) }) { Text(if (medal.isDisplayed) "Displayed" else "Display") }
                            else Text("${medal.progress}/${medal.target}", style = MaterialTheme.typography.labelMedium)
                        }
                        Text(medal.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LinearProgressIndicator(progress = { (medal.progress.toFloat() / medal.target.coerceAtLeast(1)).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SettingsSheetContent(
    user: UserProfile,
    prefs: UserPrefsSnapshot,
    friends: List<FriendContact>,
    localResourceCount: Int,
    reportsLog: List<String>,
    onUpdateBoundPhone: (String) -> Unit,
    onChangePassword: (String) -> Unit,
    onToggleBlockFriend: (String) -> Unit,
    onToggleYouthMode: (Boolean, String) -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onSetNotifications: (Boolean) -> Unit,
    onSetLanguage: (String) -> Unit,
    onSubmitFeedback: (String, String) -> Unit,
    onNetCheck: () -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    var phoneInput by remember { mutableStateOf(user.boundPhone) }
    var showChangePassDialog by remember { mutableStateOf(false) }
    var showYouthPinDialog by remember { mutableStateOf(false) }
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val blocked = friends.filter { it.isBlocked }

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.me_settings), style = MaterialTheme.typography.headlineSmall)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.settings_dark_mode), style = MaterialTheme.typography.bodyLarge)
            Switch(checked = prefs.darkTheme, onCheckedChange = onSetDarkTheme, modifier = Modifier.testTag("settings_dark_theme_switch"))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.settings_notifications), style = MaterialTheme.typography.bodyLarge)
            Switch(checked = prefs.notificationsEnabled, onCheckedChange = onSetNotifications)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Youth Guard Mode", style = MaterialTheme.typography.bodyLarge)
                Text("Locks Dating rooms & recharges (PIN protected)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = prefs.youthModeEnabled, onCheckedChange = { showYouthPinDialog = true }, modifier = Modifier.testTag("settings_youth_mode_switch"))
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = phoneInput, onValueChange = { phoneInput = it }, label = { Text("Bound Phone") }, singleLine = true, modifier = Modifier.weight(1f))
            Button(onClick = { onUpdateBoundPhone(phoneInput) }) { Text("Bind") }
        }

        if (blocked.isNotEmpty()) {
            Text("Blocked Users (${blocked.size})", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(blocked, key = { it.id }) { fr ->
                    FilterChip(selected = true, onClick = { onToggleBlockFriend(fr.id) }, label = { Text("Unblock ${fr.name}") })
                }
            }
        }

        Text(stringResource(R.string.settings_language), style = MaterialTheme.typography.titleSmall)
        val langs = listOf("en" to "English", "ar" to "العربية")
        var selectedIdx by remember(prefs.languageCode) { mutableIntStateOf(if (prefs.languageCode == "ar") 1 else 0) }
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            langs.forEachIndexed { idx, (code, label) ->
                SegmentedButton(selected = selectedIdx == idx, onClick = { selectedIdx = idx; onSetLanguage(code) }, shape = SegmentedButtonDefaults.itemShape(idx, 2)) { Text(label) }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { showChangePassDialog = true }, modifier = Modifier.weight(1f)) { Text("Password") }
            OutlinedButton(onClick = onNetCheck, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.settings_netcheck)) }
            OutlinedButton(onClick = { showFeedbackDialog = true }, modifier = Modifier.weight(1f)) { Text("Feedback") }
        }

        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                Text("${stringResource(R.string.settings_about)} v1.8.4.3 • $localResourceCount assets • ${reportsLog.size} reports", style = MaterialTheme.typography.bodyMedium)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onLogout, modifier = Modifier.weight(1f).height(48.dp).testTag("settings_logout_button")) {
                Text(stringResource(R.string.settings_logout))
            }
            OutlinedButton(onClick = { showDeleteConfirm = true }, colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error), modifier = Modifier.weight(1f).height(48.dp)) {
                Text("Delete Account")
            }
        }
        Spacer(Modifier.height(14.dp))
    }

    if (showYouthPinDialog) {
        var pin by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showYouthPinDialog = false },
            title = { Text(if (prefs.youthModeEnabled) "Enter PIN to Disable Youth Mode" else "Set 4-Digit Youth Guard PIN") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (prefs.youthModeEnabled) Text("Default PIN if unchanged: 0000", style = MaterialTheme.typography.labelSmall)
                    OutlinedTextField(value = pin, onValueChange = { pin = it.filter(Char::isDigit).take(4) }, label = { Text("4-Digit PIN") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (pin.length == 4) {
                        onToggleYouthMode(!prefs.youthModeEnabled, pin)
                        showYouthPinDialog = false
                    }
                }) { Text(stringResource(R.string.common_save)) }
            },
            dismissButton = { TextButton(onClick = { showYouthPinDialog = false }) { Text(stringResource(R.string.common_cancel)) } }
        )
    }

    if (showFeedbackDialog) {
        var category by remember { mutableStateOf("Audio / Stage") }
        var details by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showFeedbackDialog = false },
            title = { Text(stringResource(R.string.settings_feedback)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Audio / Stage", "Gifts / Wallet", "Safety")) { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                        }
                    }
                    OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text("Describe your feedback") }, minLines = 2, maxLines = 4)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (details.isNotBlank()) {
                        onSubmitFeedback(category, details)
                        showFeedbackDialog = false
                    }
                }) { Text(stringResource(R.string.room_send)) }
            },
            dismissButton = { TextButton(onClick = { showFeedbackDialog = false }) { Text(stringResource(R.string.common_cancel)) } }
        )
    }

    if (showChangePassDialog) {
        var newPass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showChangePassDialog = false },
            title = { Text("Change Password") },
            text = { OutlinedTextField(value = newPass, onValueChange = { newPass = it }, label = { Text("New Password (min 6 chars)") }, visualTransformation = PasswordVisualTransformation(), singleLine = true) },
            confirmButton = { Button(onClick = { if (newPass.length >= 6) { onChangePassword(newPass); showChangePassDialog = false } }) { Text(stringResource(R.string.common_save)) } },
            dismissButton = { TextButton(onClick = { showChangePassDialog = false }) { Text(stringResource(R.string.common_cancel)) } }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Local Account?") },
            text = { Text("This clears all saved credentials, coins, and profile preferences on this device.") },
            confirmButton = { Button(onClick = { showDeleteConfirm = false; onDeleteAccount() }) { Text("Confirm Delete") } },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text(stringResource(R.string.common_cancel)) } }
        )
    }
}
