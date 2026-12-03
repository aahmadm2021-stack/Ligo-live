package com.wooya.mobile.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Brush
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
import com.wooya.mobile.data.model.BroadcastItem
import com.wooya.mobile.data.model.EventActivityItem
import com.wooya.mobile.data.model.GameRecord
import com.wooya.mobile.data.model.LiveRoom
import com.wooya.mobile.data.model.RankEntry
import com.wooya.mobile.data.model.RoomCategory
import com.wooya.mobile.data.model.RoomThemeStyle
import com.wooya.mobile.ui.components.LevelVipBadges
import com.wooya.mobile.ui.components.LigoAvatar
import com.wooya.mobile.ui.components.LiveAudioWaveBars

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    rooms: List<LiveRoom>,
    broadcasts: List<BroadcastItem>,
    events: List<EventActivityItem>,
    gameRecords: List<GameRecord>,
    charmRankings: List<RankEntry>,
    wealthRankings: List<RankEntry>,
    beanGrowthStage: Int,
    selectedCategory: RoomCategory,
    searchQuery: String,
    languageCode: String,
    onSelectCategory: (RoomCategory) -> Unit,
    onSearchChange: (String) -> Unit,
    onJoinRoom: (LiveRoom) -> Unit,
    onCreateRoom: (title: String, topic: String, category: RoomCategory, themeStyle: RoomThemeStyle, isVideo: Boolean, pin: String?) -> Unit,
    onPlayQuickGame: (gameType: String, cost: Int, explicitWon: Boolean?, explicitReward: Int?) -> Unit,
    onPostBroadcast: (category: String, message: String) -> Unit,
    onToggleJoinEvent: (String) -> Unit,
    onCreateEvent: (title: String, schedule: String, reward: String, rules: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var showRankSheet by remember { mutableStateOf(false) }
    var showQuickGameSheet by remember { mutableStateOf(false) }
    var showBroadcastSheet by remember { mutableStateOf(false) }
    var showEventsSheet by remember { mutableStateOf(false) }
    var pinTargetRoom by remember { mutableStateOf<LiveRoom?>(null) }
    var pinError by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 166.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text(stringResource(R.string.home_search_hint)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = stringResource(R.string.home_search_hint)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.common_close))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("home_search_input")
                )
            }

            broadcasts.firstOrNull()?.let { topBc ->
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Surface(
                        onClick = { showBroadcastSheet = true },
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.75f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("home_broadcast_ticker")
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Campaign, contentDescription = stringResource(R.string.home_broadcasts), tint = MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.size(18.dp))
                            Text(
                                text = "${topBc.senderName}: ${topBc.message}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                HeroPartyBanner(
                    onRankingsClick = { showRankSheet = true },
                    onQuickGameClick = { showQuickGameSheet = true },
                    onEventsClick = { showEventsSheet = true },
                    onBroadcastClick = { showBroadcastSheet = true }
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(RoomCategory.entries) { cat ->
                        val label = if (languageCode == "ar") cat.labelAr else cat.labelEn
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { onSelectCategory(cat) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("category_chip_${cat.name.lowercase()}")
                        )
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.home_live_rooms), style = MaterialTheme.typography.titleLarge)
                    Text("${rooms.size}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
            }

            items(rooms, key = { it.id }) { room ->
                RoomCard(
                    room = room,
                    languageCode = languageCode,
                    onClick = {
                        if (!room.pinCode.isNullOrBlank()) {
                            pinError = false
                            pinTargetRoom = room
                        } else {
                            onJoinRoom(room)
                        }
                    }
                )
            }
        }

        FloatingActionButton(
            onClick = { showCreateDialog = true },
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).testTag("go_live_fab")
        ) {
            Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.home_go_live))
                Text(stringResource(R.string.home_go_live), style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    if (pinTargetRoom != null) {
        val target = pinTargetRoom!!
        var enteredPin by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { pinTargetRoom = null },
            title = { Text(stringResource(R.string.enter_room_pin)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(target.title, style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = enteredPin,
                        onValueChange = { enteredPin = it.take(4) },
                        label = { Text("PIN") },
                        singleLine = true,
                        isError = pinError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.testTag("room_pin_input")
                    )
                    if (pinError) Text(stringResource(R.string.invalid_pin), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (enteredPin == target.pinCode) {
                        pinTargetRoom = null
                        onJoinRoom(target)
                    } else {
                        pinError = true
                    }
                }, modifier = Modifier.testTag("unlock_room_button")) {
                    Text(stringResource(R.string.unlock_room))
                }
            },
            dismissButton = { TextButton(onClick = { pinTargetRoom = null }) { Text(stringResource(R.string.common_cancel)) } }
        )
    }

    if (showCreateDialog) {
        CreateRoomDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { title, topic, category, themeStyle, isVideo, pin ->
                showCreateDialog = false
                onCreateRoom(title, topic, category, themeStyle, isVideo, pin)
            }
        )
    }
    if (showRankSheet) {
        ModalBottomSheet(onDismissRequest = { showRankSheet = false }) { RankingsSheetContent(charmRankings = charmRankings, wealthRankings = wealthRankings) }
    }
    if (showQuickGameSheet) {
        ModalBottomSheet(onDismissRequest = { showQuickGameSheet = false }) {
            RoomGamesSheet(lastResult = null, records = gameRecords, beanGrowthStage = beanGrowthStage, onPlay = onPlayQuickGame)
        }
    }
    if (showBroadcastSheet) {
        ModalBottomSheet(onDismissRequest = { showBroadcastSheet = false }) {
            BroadcastsSheetContent(broadcasts = broadcasts, onPostBroadcast = onPostBroadcast)
        }
    }
    if (showEventsSheet) {
        ModalBottomSheet(onDismissRequest = { showEventsSheet = false }) {
            EventsHubSheetContent(events = events, onToggleJoin = onToggleJoinEvent, onCreateEvent = onCreateEvent)
        }
    }
}

@Composable
private fun HeroPartyBanner(
    onRankingsClick: () -> Unit,
    onQuickGameClick: () -> Unit,
    onEventsClick: () -> Unit,
    onBroadcastClick: () -> Unit
) {
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(124.dp)) {
                Image(painter = painterResource(R.drawable.hero_ligo_banner), contentDescription = stringResource(R.string.home_featured_title), contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                Box(modifier = Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.background.copy(alpha = 0.85f), MaterialTheme.colorScheme.background.copy(alpha = 0.25f)))))
                Column(modifier = Modifier.align(Alignment.CenterStart).padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.home_featured_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.tagline), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BannerActionPill(Icons.Default.EmojiEvents, stringResource(R.string.home_rankings), "home_rankings_button", onRankingsClick, Modifier.weight(1f))
                BannerActionPill(Icons.Default.Casino, stringResource(R.string.home_quick_game), "home_quick_game_button", onQuickGameClick, Modifier.weight(1f))
                BannerActionPill(Icons.Default.Event, stringResource(R.string.home_events), "home_events_button", onEventsClick, Modifier.weight(1f))
                BannerActionPill(Icons.Default.Campaign, stringResource(R.string.home_broadcasts), "home_broadcast_button", onBroadcastClick, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun BannerActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(onClick = onClick, color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp), modifier = modifier.height(48.dp).testTag(tag)) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun RoomCard(room: LiveRoom, languageCode: String, onClick: () -> Unit) {
    val stageImg = if (room.themeStyle == RoomThemeStyle.KTV_NEON) R.drawable.bg_room_ktv_stage else R.drawable.bg_room_party_stage
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).testTag("room_card_${room.id}"), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(112.dp)) {
                Image(painter = painterResource(stageImg), contentDescription = room.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.background.copy(alpha = 0.25f), MaterialTheme.colorScheme.background.copy(alpha = 0.85f)))))
                Row(modifier = Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f), shape = RoundedCornerShape(8.dp)) {
                        val catText = if (languageCode == "ar") room.category.labelAr else room.category.labelEn
                        Text(catText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (!room.pinCode.isNullOrBlank()) Icon(Icons.Default.Lock, contentDescription = "Locked", tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(14.dp))
                        if (room.isVideoRoom) Icon(Icons.Default.Videocam, contentDescription = "Video", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                        else LiveAudioWaveBars()
                    }
                }
                Row(modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    LigoAvatar(name = room.hostName, size = 34.dp, vipTier = room.hostVipTier, isSpeaking = true)
                    Surface(color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f), shape = RoundedCornerShape(10.dp)) {
                        Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Icon(Icons.Default.People, contentDescription = null, modifier = Modifier.size(12.dp))
                            Text("${room.onlineCount}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(room.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(room.hostName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun CreateRoomDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, topic: String, category: RoomCategory, themeStyle: RoomThemeStyle, isVideo: Boolean, pin: String?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var isVideo by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(RoomCategory.PARTY) }
    var selectedTheme by remember { mutableStateOf(RoomThemeStyle.PARTY_STAGE) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.home_create_room_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(stringResource(R.string.home_room_title_hint)) }, singleLine = true, modifier = Modifier.testTag("create_room_title_input"))
                OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text(stringResource(R.string.home_room_topic_hint)) }, singleLine = true, modifier = Modifier.testTag("create_room_topic_input"))
                OutlinedTextField(value = pin, onValueChange = { pin = it.filter(Char::isDigit).take(4) }, label = { Text(stringResource(R.string.home_room_password_hint)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(RoomCategory.entries.filter { it != RoomCategory.ALL }) { cat ->
                        FilterChip(selected = selectedCategory == cat, onClick = { selectedCategory = cat; selectedTheme = if (cat == RoomCategory.KTV) RoomThemeStyle.KTV_NEON else RoomThemeStyle.PARTY_STAGE }, label = { Text(cat.labelEn) })
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Video Stage Mode", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isVideo, onCheckedChange = { isVideo = it })
                }
            }
        },
        confirmButton = { Button(onClick = { onConfirm(title, topic, selectedCategory, selectedTheme, isVideo, pin.ifBlank { null }) }, modifier = Modifier.testTag("confirm_create_room_button")) { Text(stringResource(R.string.home_start_room)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } }
    )
}

@Composable
private fun RankingsSheetContent(charmRankings: List<RankEntry>, wealthRankings: List<RankEntry>) {
    var tabIndex by remember { mutableIntStateOf(0) }
    val entries = if (tabIndex == 0) charmRankings else wealthRankings

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.home_rankings), style = MaterialTheme.typography.headlineSmall)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            listOf("Charm Stars", "Wealth Nobles").forEachIndexed { idx, label ->
                SegmentedButton(selected = tabIndex == idx, onClick = { tabIndex = idx }, shape = SegmentedButtonDefaults.itemShape(idx, 2)) { Text(label) }
            }
        }
        LazyColumn(modifier = Modifier.height(320.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(entries, key = { it.ligoNumber }) { entry ->
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("#${entry.rank}", style = MaterialTheme.typography.titleLarge, color = if (entry.rank <= 3) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(36.dp))
                        LigoAvatar(name = entry.userName, size = 40.dp, vipTier = entry.vipTier)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.userName, style = MaterialTheme.typography.titleSmall)
                            LevelVipBadges(level = entry.level, vipTier = entry.vipTier)
                        }
                        Text("${entry.score}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
