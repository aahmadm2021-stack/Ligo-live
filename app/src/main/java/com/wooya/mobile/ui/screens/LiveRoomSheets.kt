package com.wooya.mobile.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wooya.mobile.R
import com.wooya.mobile.data.LigoSeedData
import com.wooya.mobile.data.model.CelebrityGiftCard
import com.wooya.mobile.data.model.GiftCategory
import com.wooya.mobile.data.model.GiftItem
import com.wooya.mobile.data.model.HonorThroneState
import com.wooya.mobile.data.model.LiveRoom
import com.wooya.mobile.data.model.MicQueueRequest
import com.wooya.mobile.data.model.MicSeat
import com.wooya.mobile.data.model.RoomAudienceMember
import com.wooya.mobile.data.model.RoomSessionSummary
import com.wooya.mobile.data.model.RoomThemeStyle
import com.wooya.mobile.data.model.WishGiftGoal
import com.wooya.mobile.ui.components.LigoAvatar
import com.wooya.mobile.ui.components.drawableResForName

@Composable
fun RoomGiftSheet(
    coins: Long,
    gifts: List<GiftItem>,
    celebrityGifts: List<CelebrityGiftCard>,
    recipients: List<String>,
    onSend: (GiftItem, Int, String, Boolean) -> Unit,
    onSendCelebrity: (CelebrityGiftCard, String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(GiftCategory.CLASSIC) }
    var showCelebrityTab by remember { mutableStateOf(false) }
    var selectedGift by remember { mutableStateOf(gifts.first()) }
    var selectedCombo by remember { mutableIntStateOf(1) }
    var selectedRecipient by remember { mutableStateOf(recipients.first()) }

    val filtered = gifts.filter {
        if (selectedCategory == GiftCategory.BACKPACK) it.quantityOwned > 0 else it.category == selectedCategory
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.room_gifts), style = MaterialTheme.typography.headlineSmall)
            Text("🪙 $coins", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.tertiary)
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(recipients) { name ->
                FilterChip(selected = selectedRecipient == name, onClick = { selectedRecipient = name }, label = { Text("To: $name") })
            }
        }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(GiftCategory.entries) { cat ->
                FilterChip(
                    selected = !showCelebrityTab && selectedCategory == cat,
                    onClick = {
                        showCelebrityTab = false
                        selectedCategory = cat
                        val catGifts = gifts.filter { if (cat == GiftCategory.BACKPACK) it.quantityOwned > 0 else it.category == cat }
                        if (catGifts.isNotEmpty() && catGifts.none { it.id == selectedGift.id }) {
                            selectedGift = catGifts.first()
                        }
                    },
                    label = { Text(cat.label) }
                )
            }
            item {
                FilterChip(selected = showCelebrityTab, onClick = { showCelebrityTab = true }, label = { Text("Celebrity") })
            }
        }

        if (showCelebrityTab) {
            LazyColumn(modifier = Modifier.height(220.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(celebrityGifts, key = { it.id }) { card ->
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(card.styleEmoji, style = MaterialTheme.typography.headlineSmall)
                            Column(modifier = Modifier.weight(1f).padding(horizontal = 10.dp)) {
                                Text(card.title, style = MaterialTheme.typography.titleSmall)
                                Text(card.dedication, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Button(onClick = { onSendCelebrity(card, selectedRecipient) }) {
                                Text("${card.priceCoins} 🪙")
                            }
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(200.dp)
            ) {
                items(filtered, key = { it.id }) { gift ->
                    val isSelected = selectedGift.id == gift.id
                    val giftImg = drawableResForName(gift.drawableResName)
                    Surface(
                        onClick = { selectedGift = gift },
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .border(
                                width = if (isSelected) 2.dp else 0.5.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .testTag("gift_item_${gift.id}")
                    ) {
                        Box(modifier = Modifier.padding(6.dp)) {
                            if (gift.isFullStage || gift.category == GiftCategory.LUCKY) {
                                Surface(
                                    color = if (gift.isFullStage) Color(0xFFFFD54F) else MaterialTheme.colorScheme.secondary,
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Text(
                                        text = if (gift.isFullStage) "FULL" else "LUCKY",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF1A0F00),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                if (giftImg != null) {
                                    Image(
                                        painter = painterResource(giftImg),
                                        contentDescription = gift.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp))
                                    )
                                } else {
                                    Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                                        Text(gift.emojiSymbol, style = MaterialTheme.typography.headlineSmall)
                                    }
                                }
                                Text(gift.name, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = if (selectedCategory == GiftCategory.BACKPACK || gift.quantityOwned > 0) "x${gift.quantityOwned} Free" else "${gift.priceCoins}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                LazyRow(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf(1, 10, 66, 99, 520)) { qty ->
                        FilterChip(selected = selectedCombo == qty, onClick = { selectedCombo = qty }, label = { Text("x$qty") })
                    }
                }
                Button(
                    onClick = { onSend(selectedGift, selectedCombo, selectedRecipient, selectedCategory == GiftCategory.BACKPACK) },
                    modifier = Modifier.testTag("confirm_send_gift_button")
                ) {
                    Text(stringResource(R.string.room_send_gift))
                }
            }
        }
    }
}

@Composable
fun RoomAudienceAndQueueSheet(
    audience: List<RoomAudienceMember>,
    micQueue: List<MicQueueRequest>,
    currentUserId: String,
    selectedMovieId: String?,
    onInviteToMic: (RoomAudienceMember) -> Unit,
    onToggleManager: (String) -> Unit,
    onToggleBlacklist: (String) -> Unit,
    onRequestMic: () -> Unit,
    onCancelQueue: (String) -> Unit,
    onApproveQueue: (String) -> Unit,
    onSelectMovie: (String) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            listOf(
                stringResource(R.string.room_tab_contribution),
                "${stringResource(R.string.room_tab_mic_queue)} (${micQueue.size})",
                stringResource(R.string.room_tab_watch_party)
            ).forEachIndexed { idx, label ->
                SegmentedButton(selected = tab == idx, onClick = { tab = idx }, shape = SegmentedButtonDefaults.itemShape(idx, 3)) {
                    Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        when (tab) {
            0 -> LazyColumn(modifier = Modifier.height(270.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(audience.sortedByDescending { it.contributionCoins }, key = { it.id }) { member ->
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            LigoAvatar(name = member.name, size = 38.dp, vipTier = member.vipTier)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(member.name + if (member.isManager) " (Admin)" else if (member.isBlacklisted) " (Banned)" else "", style = MaterialTheme.typography.titleSmall)
                                Text("🪙 ${member.contributionCoins} • Lv.${member.level}", style = MaterialTheme.typography.labelSmall)
                            }
                            TextButton(onClick = { onToggleManager(member.id) }) { Text(if (member.isManager) "Unmod" else "Mod") }
                            TextButton(onClick = { onToggleBlacklist(member.id) }) { Text(if (member.isBlacklisted) "Unban" else "Ban") }
                            Button(onClick = { onInviteToMic(member) }, enabled = !member.isBlacklisted) { Text("Mic") }
                        }
                    }
                }
            }
            1 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val alreadyInQueue = micQueue.any { it.userId == currentUserId }
                if (alreadyInQueue) {
                    OutlinedButton(onClick = { onCancelQueue(currentUserId) }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.room_cancel_mic_queue))
                    }
                } else {
                    Button(onClick = onRequestMic, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.room_apply_mic_queue))
                    }
                }
                LazyColumn(modifier = Modifier.height(210.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(micQueue, key = { it.userId }) { req ->
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(14.dp)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(req.userName, style = MaterialTheme.typography.titleSmall)
                                    Text("Lv.${req.level} • ${req.requestedAtLabel}", style = MaterialTheme.typography.labelSmall)
                                }
                                TextButton(onClick = { onCancelQueue(req.userId) }) { Text(stringResource(R.string.common_cancel)) }
                                Button(onClick = { onApproveQueue(req.userId) }) { Text("Approve") }
                            }
                        }
                    }
                }
            }
            else -> LazyColumn(modifier = Modifier.height(270.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LigoSeedData.watchPartyMovies, key = { it.id }) { movie ->
                    val active = selectedMovieId == movie.id
                    Surface(
                        color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().clickable { onSelectMovie(movie.id) }
                    ) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(movie.title, style = MaterialTheme.typography.titleSmall)
                                Text("${movie.category} • ${movie.durationLabel}", style = MaterialTheme.typography.labelSmall)
                            }
                            Text(if (active) "Playing" else "Watch", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun WishGiftConfigDialog(
    currentGoal: WishGiftGoal,
    gifts: List<GiftItem>,
    onDismiss: () -> Unit,
    onSave: (GiftItem, Int) -> Unit,
    onSendNow: () -> Unit
) {
    var selectedGift by remember { mutableStateOf(gifts.firstOrNull { it.id == currentGoal.giftId } ?: gifts.first()) }
    var targetCount by remember { mutableIntStateOf(currentGoal.targetCount) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.room_wish_gift)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${currentGoal.giftEmoji} ${currentGoal.giftName}: ${currentGoal.currentCount}/${currentGoal.targetCount} (+150 💎 completion bonus)", style = MaterialTheme.typography.bodyMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(gifts.take(6), key = { it.id }) { g ->
                        FilterChip(selected = selectedGift.id == g.id, onClick = { selectedGift = g }, label = { Text("${g.emojiSymbol} ${g.name}") })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(5, 10, 20, 50).forEach { count ->
                        FilterChip(selected = targetCount == count, onClick = { targetCount = count }, label = { Text("x$count") })
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onSendNow) { Text(stringResource(R.string.room_send_gift)) }
                Button(onClick = { onSave(selectedGift, targetCount) }) { Text(stringResource(R.string.common_save)) }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_close)) } }
    )
}

@Composable
fun HonorThroneDialog(
    throne: HonorThroneState,
    onDismiss: () -> Unit,
    onClaimThrone: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("👑 ${throne.throneTitle}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Current Monarch: ${throne.holderName} (VIP${throne.holderVipTier})", style = MaterialTheme.typography.titleSmall)
                Text("Blessing Power: ${throne.blessingPoints} pts", style = MaterialTheme.typography.bodyMedium)
                Text("Ascend the Golden Throne for 500 Gold Coins to announce your royal entrance across the stage.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = { Button(onClick = onClaimThrone) { Text(stringResource(R.string.room_ascend_throne)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_close)) } }
    )
}

@Composable
fun RoomFinishedSummaryDialog(
    summary: RoomSessionSummary,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.room_session_summary)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(summary.roomTitle, style = MaterialTheme.typography.titleMedium)
                Text("Host: ${summary.hostName}", style = MaterialTheme.typography.bodyMedium)
                Text("Time Spent: ${summary.durationLabel}", style = MaterialTheme.typography.bodyMedium)
                Text("Peak Viewers: ${summary.peakOnline}", style = MaterialTheme.typography.bodyMedium)
                Text("Gifts Sent: ${summary.giftsValueCoins} Coins • Messages: ${summary.messagesSent}", style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = { Button(onClick = onDismiss) { Text(stringResource(R.string.common_close)) } }
    )
}

@Composable
fun RoomMusicSheet(
    currentIndex: Int,
    isPlaying: Boolean,
    elapsedSec: Int,
    onTogglePlay: () -> Unit,
    onSelectTrack: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(stringResource(R.string.room_music), style = MaterialTheme.typography.headlineSmall)
                if (isPlaying) {
                    Text("Live Stage Synth • ${elapsedSec / 60}:${(elapsedSec % 60).toString().padStart(2, '0')}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
            IconButton(onClick = onTogglePlay, modifier = Modifier.testTag("music_play_pause_button")) {
                Icon(imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Play/Pause")
            }
        }
        LazyColumn(modifier = Modifier.height(220.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(LigoSeedData.musicPlaylist) { idx, track ->
                val active = idx == currentIndex
                Surface(
                    color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().clickable { onSelectTrack(idx) }
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(track.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(track.artist, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(track.durationLabel, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun RoomSettingsDialog(
    room: LiveRoom,
    onDismiss: () -> Unit,
    onSave: (String, String, RoomThemeStyle, Boolean, String?, Boolean) -> Unit
) {
    var title by remember { mutableStateOf(room.title) }
    var topic by remember { mutableStateOf(room.topic) }
    var pin by remember { mutableStateOf(room.pinCode.orEmpty()) }
    var theme by remember { mutableStateOf(room.themeStyle) }
    var pkEnabled by remember { mutableStateOf(room.isPkActive) }
    var lockAllEmpty by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.room_settings)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(stringResource(R.string.home_room_title_hint)) }, singleLine = true)
                OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text(stringResource(R.string.home_room_topic_hint)) }, maxLines = 2)
                OutlinedTextField(value = pin, onValueChange = { pin = it.filter(Char::isDigit).take(4) }, label = { Text(stringResource(R.string.home_room_password_hint)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(RoomThemeStyle.entries) { style ->
                        FilterChip(selected = theme == style, onClick = { theme = style }, label = { Text(style.title) })
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.room_pk_label))
                    Switch(checked = pkEnabled, onCheckedChange = { pkEnabled = it })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Lock Empty Mics")
                    Switch(checked = lockAllEmpty, onCheckedChange = { lockAllEmpty = it })
                }
            }
        },
        confirmButton = { Button(onClick = { onSave(title, topic, theme, pkEnabled, pin.ifBlank { null }, lockAllEmpty) }) { Text(stringResource(R.string.common_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } }
    )
}

@Composable
fun RoomLuckyBagDialog(
    remainingCoins: Int,
    onDismiss: () -> Unit,
    onDrop: () -> Unit,
    onClaim: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.room_lucky_bag)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (remainingCoins > 0) "Active Lucky Bag pool: $remainingCoins Gold Coins" else "No active Lucky Bag yet. Drop one for the room!")
                if (remainingCoins > 0) {
                    Button(onClick = onClaim, modifier = Modifier.fillMaxWidth().testTag("claim_lucky_bag_button")) {
                        Text(stringResource(R.string.room_claim_lucky_bag))
                    }
                }
                OutlinedButton(onClick = onDrop, modifier = Modifier.fillMaxWidth().testTag("drop_lucky_bag_button")) {
                    Text(stringResource(R.string.room_drop_lucky_bag))
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_close)) } }
    )
}

@Composable
fun RoomSeatActionDialog(
    seat: MicSeat,
    isCurrentUser: Boolean,
    onDismiss: () -> Unit,
    onToggleSeat: () -> Unit,
    onToggleLock: () -> Unit,
    onToggleMuteSeat: () -> Unit,
    onKickSeat: () -> Unit,
    onSendGift: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(seat.userName ?: "Mic Seat #${seat.seatIndex + 1}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (seat.userName != null) {
                    Text("Lv.${seat.level} • Charm ${seat.charmValue}", style = MaterialTheme.typography.bodyMedium)
                    Button(onClick = onSendGift, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.room_send_gift)) }
                    OutlinedButton(onClick = onToggleMuteSeat, modifier = Modifier.fillMaxWidth()) {
                        Text(if (seat.isMuted) stringResource(R.string.room_unmute_mic) else stringResource(R.string.room_mute_mic))
                    }
                    if (isCurrentUser) {
                        OutlinedButton(onClick = onToggleSeat, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.room_leave_mic)) }
                    } else if (seat.seatIndex > 0) {
                        OutlinedButton(onClick = onKickSeat, modifier = Modifier.fillMaxWidth()) { Text("Remove from Mic") }
                    }
                } else {
                    if (!seat.isLocked) {
                        Button(onClick = onToggleSeat, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.room_take_mic)) }
                    }
                    OutlinedButton(onClick = onToggleLock, modifier = Modifier.fillMaxWidth()) { Text(if (seat.isLocked) "Unlock Seat" else "Lock Seat") }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_close)) } }
    )
}
