package com.wooya.mobile.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wooya.mobile.R
import com.wooya.mobile.data.model.ChatThread
import com.wooya.mobile.data.model.DirectMessage
import com.wooya.mobile.data.model.EmojiAsset
import com.wooya.mobile.data.model.FamilyInfo
import com.wooya.mobile.data.model.FriendContact
import com.wooya.mobile.data.model.GiftItem
import com.wooya.mobile.ui.components.AssetEmojiImage
import com.wooya.mobile.ui.components.EmojiPickerGrid
import com.wooya.mobile.ui.components.LevelVipBadges
import com.wooya.mobile.ui.components.LigoAvatar
import com.wooya.mobile.ui.components.bubbleContainerColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagesScreen(
    threads: List<ChatThread>,
    allMessages: List<DirectMessage>,
    friends: List<FriendContact>,
    families: List<FamilyInfo>,
    gifts: List<GiftItem>,
    emojis: List<EmojiAsset>,
    equippedBubbleId: String?,
    externalThreadToOpen: ChatThread?,
    onClearExternalThread: () -> Unit,
    onOpenFriendChat: (FriendContact) -> ChatThread,
    onMarkThreadRead: (String) -> Unit,
    onSendDirectMessage: (threadId: String, text: String, emojiAsset: String?, giftLabel: String?) -> Unit,
    onSendDirectGift: (threadId: String, peerName: String, gift: GiftItem) -> Unit,
    onToggleFollowFriend: (String) -> Unit,
    onToggleBlockFriend: (String) -> Unit,
    onToggleJoinFamily: (String) -> Unit,
    onCheckInFamily: (String) -> Unit,
    onCreateFamily: (name: String, badge: String, motto: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) } // 0 = Chats, 1 = Friends, 2 = Family
    var activeThread by remember { mutableStateOf<ChatThread?>(null) }
    var activeFamilyDetail by remember { mutableStateOf<FamilyInfo?>(null) }
    var showCreateFamilyDialog by remember { mutableStateOf(false) }

    LaunchedEffect(externalThreadToOpen) {
        if (externalThreadToOpen != null) {
            onMarkThreadRead(externalThreadToOpen.threadId)
            activeThread = externalThreadToOpen
            onClearExternalThread()
        }
    }

    if (activeThread != null) {
        val thread = activeThread!!
        val isPeerBlocked = friends.firstOrNull { it.id == thread.peerId }?.isBlocked == true
        BackHandler { activeThread = null }
        PersonalChatDetail(
            thread = thread,
            messages = allMessages.filter { it.threadId == thread.threadId },
            gifts = gifts,
            emojis = emojis,
            equippedBubbleId = equippedBubbleId,
            isBlocked = isPeerBlocked,
            onUnblock = { onToggleBlockFriend(thread.peerId) },
            onBack = { activeThread = null },
            onSend = { text, emoji -> onSendDirectMessage(thread.threadId, text, emoji, null) },
            onSendGift = { gift -> onSendDirectGift(thread.threadId, thread.peerName, gift) },
            modifier = modifier
        )
        return
    }

    Column(modifier = modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
            listOf(stringResource(R.string.msg_chats), stringResource(R.string.msg_friends), stringResource(R.string.msg_family)).forEachIndexed { idx, label ->
                SegmentedButton(selected = selectedSubTab == idx, onClick = { selectedSubTab = idx }, shape = SegmentedButtonDefaults.itemShape(idx, 3), modifier = Modifier.testTag("messages_tab_$idx")) {
                    Text(label, maxLines = 1)
                }
            }
        }

        when (selectedSubTab) {
            0 -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                items(threads, key = { it.threadId }) { thread ->
                    ChatThreadCard(thread = thread, onClick = {
                        onMarkThreadRead(thread.threadId)
                        activeThread = thread
                    })
                }
            }

            1 -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                items(friends, key = { it.id }) { friend ->
                    FriendCard(
                        friend = friend,
                        onOpenChat = {
                            val opened = onOpenFriendChat(friend)
                            activeThread = opened
                        },
                        onToggleFollow = { onToggleFollowFriend(friend.id) },
                        onToggleBlock = { onToggleBlockFriend(friend.id) }
                    )
                }
            }

            2 -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                item {
                    OutlinedButton(onClick = { showCreateFamilyDialog = true }, modifier = Modifier.fillMaxWidth().height(48.dp).testTag("create_family_button")) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.family_create))
                    }
                }
                items(families, key = { it.id }) { family ->
                    FamilyCard(
                        family = family,
                        onOpen = { activeFamilyDetail = family },
                        onToggleJoin = { onToggleJoinFamily(family.id) }
                    )
                }
            }
        }
    }

    activeFamilyDetail?.let { fam ->
        val latest = families.firstOrNull { it.id == fam.id } ?: fam
        ModalBottomSheet(onDismissRequest = { activeFamilyDetail = null }) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("${latest.name} [${latest.badge}]", style = MaterialTheme.typography.headlineSmall)
                        Text("${stringResource(R.string.family_level, latest.level)} • ${latest.memberCount} members • Leader: ${latest.leaderName}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Button(onClick = { onToggleJoinFamily(latest.id) }) {
                        Text(stringResource(if (latest.isJoined) R.string.family_joined else R.string.family_join))
                    }
                }
                Text(latest.motto, style = MaterialTheme.typography.bodyMedium)
                Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("Weekly Family Glory: ${latest.weeklyPoints} pts", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.padding(12.dp))
                }
                if (latest.isJoined) {
                    Button(
                        onClick = { onCheckInFamily(latest.id) },
                        enabled = !latest.checkedInToday,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (latest.checkedInToday) "Family Checked In Today ✓" else "Family Daily Check-In (+80 Coins & +120 Glory)")
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showCreateFamilyDialog) {
        var name by remember { mutableStateOf("") }
        var badge by remember { mutableStateOf("LGO") }
        var motto by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateFamilyDialog = false },
            title = { Text(stringResource(R.string.family_create)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Family Name") }, singleLine = true)
                    OutlinedTextField(value = badge, onValueChange = { badge = it.take(3) }, label = { Text("3-Letter Badge") }, singleLine = true)
                    OutlinedTextField(value = motto, onValueChange = { motto = it }, label = { Text("Motto") }, maxLines = 2)
                }
            },
            confirmButton = { Button(onClick = { onCreateFamily(name, badge, motto); showCreateFamilyDialog = false }) { Text(stringResource(R.string.common_save)) } },
            dismissButton = { TextButton(onClick = { showCreateFamilyDialog = false }) { Text(stringResource(R.string.common_cancel)) } }
        )
    }
}

@Composable
private fun ChatThreadCard(thread: ChatThread, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).testTag("chat_thread_${thread.threadId}"), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            LigoAvatar(name = thread.peerName, size = 46.dp, vipTier = thread.peerVip, isSpeaking = thread.isOnline)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(thread.peerName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    if (thread.isOfficial) {
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(6.dp)) {
                            Text("Official", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                        }
                    }
                }
                Text(thread.lastMessage, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(thread.lastTimeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (thread.unreadCount > 0) {
                    Surface(color = MaterialTheme.colorScheme.secondary, shape = CircleShape) {
                        Text("${thread.unreadCount}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondary, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PersonalChatDetail(
    thread: ChatThread,
    messages: List<DirectMessage>,
    gifts: List<GiftItem>,
    emojis: List<EmojiAsset>,
    equippedBubbleId: String?,
    isBlocked: Boolean,
    onUnblock: () -> Unit,
    onBack: () -> Unit,
    onSend: (text: String, emojiAsset: String?) -> Unit,
    onSendGift: (GiftItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var input by remember { mutableStateOf("") }
    var showEmoji by remember { mutableStateOf(false) }
    var showGiftPicker by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Column(modifier = modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back))
                }
                LigoAvatar(name = thread.peerName, size = 36.dp, vipTier = thread.peerVip)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(thread.peerName, style = MaterialTheme.typography.titleMedium)
                    LevelVipBadges(level = thread.peerLevel, vipTier = thread.peerVip)
                }
            }
        }

        if (isBlocked) {
            Surface(color = MaterialTheme.colorScheme.errorContainer, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("You blocked ${thread.peerName}. Messaging is paused.", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.weight(1f))
                    TextButton(onClick = onUnblock) { Text("Unblock") }
                }
            }
        }

        LazyColumn(state = listState, contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f).fillMaxWidth()) {
            items(messages, key = { it.id }) { msg ->
                val bgColor = if (msg.senderIsMe) bubbleContainerColor(equippedBubbleId, MaterialTheme.colorScheme.primaryContainer) else MaterialTheme.colorScheme.surfaceVariant
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = if (msg.senderIsMe) Arrangement.End else Arrangement.Start) {
                    Surface(color = bgColor, shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (msg.content.isNotBlank()) Text(msg.content, style = MaterialTheme.typography.bodyLarge)
                            if (!msg.emojiAssetName.isNullOrBlank()) AssetEmojiImage(fileName = msg.emojiAssetName, contentDescription = "Emoji", modifier = Modifier.size(44.dp))
                            if (!msg.giftLabel.isNullOrBlank()) Text(msg.giftLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary)
                            Text(msg.timestampLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = showEmoji && !isBlocked) {
            EmojiPickerGrid(emojis = emojis, onSelect = { emoji -> onSend("", emoji.fileName); showEmoji = false })
        }

        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            IconButton(onClick = { showEmoji = !showEmoji }, enabled = !isBlocked, modifier = Modifier.testTag("chat_emoji_button")) {
                Icon(Icons.Default.EmojiEmotions, contentDescription = "Emoji")
            }
            IconButton(onClick = { showGiftPicker = true }, enabled = !isBlocked, modifier = Modifier.testTag("chat_quick_gift_button")) {
                Icon(Icons.Default.CardGiftcard, contentDescription = stringResource(R.string.room_send_gift), tint = MaterialTheme.colorScheme.secondary)
            }
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                enabled = !isBlocked,
                placeholder = { Text(stringResource(R.string.msg_type_hint)) },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.weight(1f).testTag("chat_message_input")
            )
            IconButton(
                onClick = { if (input.isNotBlank()) { onSend(input, null); input = "" } },
                enabled = !isBlocked,
                modifier = Modifier.testTag("chat_send_button")
            ) {
                Icon(Icons.Default.Send, contentDescription = stringResource(R.string.room_send))
            }
        }
    }

    if (showGiftPicker) {
        ModalBottomSheet(onDismissRequest = { showGiftPicker = false }) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Send Gift to ${thread.peerName}", style = MaterialTheme.typography.titleLarge)
                LazyVerticalGrid(columns = GridCells.Fixed(4), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.height(180.dp)) {
                    items(gifts.take(8), key = { it.id }) { g ->
                        Surface(
                            onClick = { onSendGift(g); showGiftPicker = false },
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(g.emojiSymbol, style = MaterialTheme.typography.headlineSmall)
                                Text(g.name, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(if (g.quantityOwned > 0) "Free (${g.quantityOwned})" else "${g.priceCoins} 🪙", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun FriendCard(
    friend: FriendContact,
    onOpenChat: () -> Unit,
    onToggleFollow: () -> Unit,
    onToggleBlock: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenChat).testTag("friend_card_${friend.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            LigoAvatar(name = friend.name, size = 44.dp, vipTier = friend.vipTier)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(friend.name, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = if (friend.isBlocked) "Blocked • Tap to view chat" else "${friend.statusText} • Tap to message",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (friend.isBlocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onToggleBlock) {
                Icon(Icons.Default.Block, contentDescription = "Block/Unblock", tint = if (friend.isBlocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedButton(onClick = onToggleFollow) {
                Text(stringResource(if (friend.isFollowing) R.string.room_following else R.string.room_follow))
            }
        }
    }
}

@Composable
private fun FamilyCard(
    family: FamilyInfo,
    onOpen: () -> Unit,
    onToggleJoin: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(10.dp)) {
                    Text(family.badge, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(family.name, style = MaterialTheme.typography.titleMedium)
                    Text("${stringResource(R.string.family_level, family.level)} • ${family.memberCount} members • Leader: ${family.leaderName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(onClick = onToggleJoin, modifier = Modifier.testTag("join_family_${family.id}")) {
                    Text(stringResource(if (family.isJoined) R.string.family_joined else R.string.family_join))
                }
            }
            Text(family.motto, style = MaterialTheme.typography.bodyMedium)
            Text("Weekly Glory: ${family.weeklyPoints} pts", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}
