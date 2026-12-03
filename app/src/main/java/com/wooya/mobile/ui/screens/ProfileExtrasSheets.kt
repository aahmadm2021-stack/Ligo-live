package com.wooya.mobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.wooya.mobile.R
import com.wooya.mobile.data.LigoSeedData
import com.wooya.mobile.data.model.AgentSeller
import com.wooya.mobile.data.model.CelebrityGiftCard
import com.wooya.mobile.data.model.ClientResourceEntry
import com.wooya.mobile.data.model.DailyTaskItem
import com.wooya.mobile.data.model.FriendContact
import com.wooya.mobile.data.model.LetterWelfare
import com.wooya.mobile.data.model.LiveRoom
import com.wooya.mobile.data.model.StoreItem
import com.wooya.mobile.data.model.UserProfile

@Composable
fun DailyTasksSheetContent(
    user: UserProfile,
    tasks: List<DailyTaskItem>,
    languageCode: String,
    onClaimCheckIn: () -> Unit,
    onClaimTask: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.me_daily_tasks), style = MaterialTheme.typography.headlineSmall)
        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("7-Day Check-In Streak: Day ${user.checkInStreak}/7", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                LinearProgressIndicator(progress = { user.checkInStreak / 7f }, modifier = Modifier.fillMaxWidth())
                Button(onClick = onClaimCheckIn, enabled = !user.checkedInToday, modifier = Modifier.fillMaxWidth().testTag("claim_daily_checkin_button")) {
                    Text(if (user.checkedInToday) "Checked In Today ✓" else "Claim Day ${((user.checkInStreak % 7) + 1)} Bonus")
                }
            }
        }
        LazyColumn(modifier = Modifier.height(220.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tasks, key = { it.id }) { task ->
                val title = if (languageCode == "ar") task.titleAr else task.titleEn
                val done = task.progress >= task.target
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(title, style = MaterialTheme.typography.titleSmall)
                            Text("${task.progress}/${task.target} • +${task.rewardCoins} 🪙 +${task.rewardExp} VIP EXP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                        }
                        Button(onClick = { onClaimTask(task.id) }, enabled = done && !task.isClaimed) {
                            Text(if (task.isClaimed) "Claimed" else if (done) "Claim" else "${task.progress}/${task.target}")
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun VipHallSheetContent(
    user: UserProfile,
    languageCode: String,
    getResourceUrl: (String?) -> String?,
    onUpgradeVip: (Int) -> Unit
) {
    val currentSpec = LigoSeedData.vipTiers.firstOrNull { it.tier == user.vipTier } ?: LigoSeedData.vipTiers.first()
    val nextSpec = LigoSeedData.vipTiers.firstOrNull { it.tier == user.vipTier + 1 }
    val currentBadgeUrl = getResourceUrl(currentSpec.badgeResourceId)

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.me_vip_hall), style = MaterialTheme.typography.headlineSmall)
        Surface(
            color = Color(0xFF23133D),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, Color(0xFFFFD54F), RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!currentBadgeUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = currentBadgeUrl,
                            contentDescription = currentSpec.titleEn,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        val title = if (languageCode == "ar") currentSpec.titleAr else currentSpec.titleEn
                        Text("VIP${user.vipTier} • $title", style = MaterialTheme.typography.titleMedium, color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold)
                        Text("Noble EXP: ${user.vipExp} • Coins: 🪙 ${user.coins}", style = MaterialTheme.typography.labelMedium, color = Color.White)
                    }
                }
                if (nextSpec != null) {
                    val span = (nextSpec.minExp - currentSpec.minExp).coerceAtLeast(1)
                    val progress = ((user.vipExp - currentSpec.minExp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
                    LinearProgressIndicator(progress = { progress }, color = Color(0xFFFFD54F), trackColor = Color(0x44FFFFFF), modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)))
                    Text("Next: VIP${nextSpec.tier} (${nextSpec.minExp} EXP)", style = MaterialTheme.typography.labelSmall, color = Color(0xFFE1D5FF))
                } else {
                    Text("Max Noble Tier Achieved (SVIP10 Supreme Emperor)", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFD54F))
                }
            }
        }

        LazyColumn(modifier = Modifier.height(310.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(LigoSeedData.vipTiers, key = { it.tier }) { spec ->
                val isUnlocked = user.vipTier >= spec.tier
                val bgUrl = getResourceUrl(spec.bgResourceId)
                val badgeUrl = getResourceUrl(spec.badgeResourceId)
                val tierGradient = when {
                    spec.tier >= 9 -> listOf(Color(0xFF4A148C), Color(0xFF880E4F))
                    spec.tier >= 6 -> listOf(Color(0xFF2B1B54), Color(0xFF6A1B9A))
                    else -> listOf(Color(0xFF1C1635), Color(0xFF2F2557))
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isUnlocked) 1.5.dp else 0.5.dp,
                            color = if (isUnlocked) Color(0xFFFFD54F) else Color(0x44FFFFFF),
                            shape = RoundedCornerShape(16.dp)
                        )
                ) {
                    Box(modifier = Modifier.fillMaxWidth().background(Brush.horizontalGradient(tierGradient))) {
                        if (!bgUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = bgUrl,
                                contentDescription = spec.titleEn,
                                contentScale = ContentScale.Crop,
                                alpha = 0.28f,
                                modifier = Modifier.matchParentSize()
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (!badgeUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = badgeUrl,
                                    contentDescription = "VIP${spec.tier}",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(38.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                val title = if (languageCode == "ar") spec.titleAr else spec.titleEn
                                val perks = if (languageCode == "ar") spec.perksAr else spec.perksEn
                                Text("VIP${spec.tier} • $title (${spec.minExp} EXP)", style = MaterialTheme.typography.titleSmall, color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold)
                                Text(perks, style = MaterialTheme.typography.bodySmall, color = Color.White)
                                Text("🎁 ${spec.carRewardName}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF00E5FF))
                            }
                            Spacer(Modifier.width(8.dp))
                            if (isUnlocked) {
                                Surface(color = Color(0x4400E676), shape = RoundedCornerShape(10.dp)) {
                                    Text("Unlocked ✓", style = MaterialTheme.typography.labelMedium, color = Color(0xFF69F0AE), modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            } else {
                                Button(onClick = { onUpgradeVip(spec.tier) }, modifier = Modifier.testTag("upgrade_vip_${spec.tier}")) {
                                    Text("${spec.unlockCostCoins} 🪙")
                                }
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
fun CelebrityGiftSheetContent(
    gifts: List<CelebrityGiftCard>,
    onCreate: (title: String, dedication: String, emoji: String, musicTitle: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var dedication by remember { mutableStateOf("") }
    var emoji by remember { mutableStateOf("🌟") }
    var selectedTrack by remember { mutableStateOf(LigoSeedData.musicPlaylist.first().title) }

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.me_celebrity_studio), style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Gift Card Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = dedication, onValueChange = { dedication = it }, label = { Text("Dedication Message") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(listOf("🌟", "🎂", "💐", "👑", "💎")) { em ->
                FilterChip(selected = emoji == em, onClick = { emoji = em }, label = { Text(em) })
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(LigoSeedData.musicPlaylist) { tr ->
                FilterChip(selected = selectedTrack == tr.title, onClick = { selectedTrack = tr.title }, label = { Text(tr.title) })
            }
        }
        Button(
            onClick = { onCreate(title, dedication, emoji, selectedTrack); title = ""; dedication = "" },
            modifier = Modifier.fillMaxWidth().testTag("create_celebrity_gift_button")
        ) { Text("Create Signature Gift (300 Coins) • Usable in Room Gift Drawer") }

        LazyColumn(modifier = Modifier.height(150.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(gifts, key = { it.id }) { card ->
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(card.styleEmoji, style = MaterialTheme.typography.headlineMedium)
                        Column(modifier = Modifier.weight(1f).padding(horizontal = 10.dp)) {
                            Text(card.title, style = MaterialTheme.typography.titleSmall)
                            Text(card.dedication, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("🎵 ${card.musicTitle}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun InvitationDivisionSheetContent(
    user: UserProfile,
    claimedReferralCode: String?,
    onShareInvite: () -> Unit,
    onClaimReferralCode: (String) -> Unit
) {
    var codeInput by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.me_invite_friends), style = MaterialTheme.typography.headlineSmall)
        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Your Referral Code: LIGO-${user.ligoNumber}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Earn 15% Coin Rebate + Division Rank Points when friends join live rooms.", style = MaterialTheme.typography.bodyMedium)
                Button(onClick = onShareInvite, modifier = Modifier.fillMaxWidth().testTag("copy_invite_code_button")) { Text("Share Invite Link") }
            }
        }
        if (claimedReferralCode.isNullOrBlank()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = codeInput, onValueChange = { codeInput = it }, label = { Text("Enter Friend's Invite Code") }, singleLine = true, modifier = Modifier.weight(1f))
                Button(onClick = { onClaimReferralCode(codeInput) }) { Text("Redeem") }
            }
        } else {
            Text("Redeemed Referral Code: $claimedReferralCode ✓", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        Text("Division Tiers", style = MaterialTheme.typography.titleSmall)
        listOf(
            "Bronze Division (1–5 Invites) • +300 Coins/user",
            "Silver Division (6–20 Invites) • +500 Coins + Aurora Frame",
            "Royal Division (21+ Invites) • +1,200 Coins + VIP Upgrade"
        ).forEach { tier ->
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Text(tier, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun WelfareLettersSheetContent(
    letters: List<LetterWelfare>,
    onOpenLetter: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.me_welfare_letters), style = MaterialTheme.typography.headlineSmall)
        LazyColumn(modifier = Modifier.height(270.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(letters, key = { it.id }) { letter ->
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("✉️ ${letter.title}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("+${letter.rewardCoins} 🪙", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary)
                        }
                        Text("From: ${letter.sender}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(letter.body, style = MaterialTheme.typography.bodyMedium)
                        Button(onClick = { onOpenLetter(letter.id) }, enabled = !letter.isOpened, modifier = Modifier.fillMaxWidth().testTag("open_letter_${letter.id}")) {
                            Text(if (letter.isOpened) "Opened & Claimed" else "Open & Claim ${letter.rewardCoins} Coins")
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun WatchHistoryAndAgentsSheet(
    watchHistory: List<LiveRoom>,
    storeItems: List<StoreItem>,
    friends: List<FriendContact>,
    clientResources: List<ClientResourceEntry>,
    onJoinRoom: (LiveRoom) -> Unit,
    onGiveAwayItem: (StoreItem, String) -> Unit,
    onContactAgent: (AgentSeller) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) } // 0=WatchHistory, 1=Agents, 2=GiveAway, 3=Resources
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(listOf(0 to "Watch History", 1 to "Agents", 2 to "Give Away", 3 to "Resources (${clientResources.size})")) { (idx, title) ->
                FilterChip(selected = tab == idx, onClick = { tab = idx }, label = { Text(title) })
            }
        }
        when (tab) {
            0 -> LazyColumn(modifier = Modifier.height(260.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (watchHistory.isEmpty()) {
                    item { Text("No rooms visited yet in this session.", style = MaterialTheme.typography.bodyMedium) }
                } else {
                    items(watchHistory, key = { it.id }) { room ->
                        Surface(onClick = { onJoinRoom(room) }, color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text(room.title, style = MaterialTheme.typography.titleSmall)
                                    Text("Host: ${room.hostName}", style = MaterialTheme.typography.labelSmall)
                                }
                                Text("Rejoin", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
            1 -> LazyColumn(modifier = Modifier.height(260.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LigoSeedData.agents, key = { it.id }) { ag ->
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${ag.name} (${ag.verifiedBadge})", style = MaterialTheme.typography.titleSmall)
                                Text("${ag.region} • ${ag.rateLabel}", style = MaterialTheme.typography.bodyMedium)
                            }
                            OutlinedButton(onClick = { onContactAgent(ag) }) { Text("Chat") }
                        }
                    }
                }
            }
            2 -> {
                var chosenFriend by remember { mutableStateOf(friends.firstOrNull()?.name ?: "Layla ✨") }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(friends, key = { it.id }) { fr ->
                        FilterChip(selected = chosenFriend == fr.name, onClick = { chosenFriend = fr.name }, label = { Text(fr.name) })
                    }
                }
                LazyColumn(modifier = Modifier.height(210.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(storeItems, key = { it.id }) { item ->
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(item.badgeEmoji, style = MaterialTheme.typography.titleLarge)
                                Column(modifier = Modifier.weight(1f).padding(horizontal = 10.dp)) {
                                    Text(item.name, style = MaterialTheme.typography.titleSmall)
                                    Text("${item.priceCoins} Coins", style = MaterialTheme.typography.labelSmall)
                                }
                                Button(onClick = { onGiveAwayItem(item, chosenFriend) }) { Text("Gift") }
                            }
                        }
                    }
                }
            }
            else -> {
                var query by remember { mutableStateOf("") }
                var typeFilter by remember { mutableStateOf<Int?>(null) }
                val filteredRes = clientResources.filter { res ->
                    (typeFilter == null || res.type == typeFilter) &&
                        (query.isBlank() || res.name.contains(query, ignoreCase = true) || res.resourceId.contains(query, ignoreCase = true))
                }
                OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("Search ${clientResources.size} local_resource entries") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item { FilterChip(selected = typeFilter == null, onClick = { typeFilter = null }, label = { Text("All") }) }
                    items(listOf(1, 4, 5, 6)) { t ->
                        FilterChip(selected = typeFilter == t, onClick = { typeFilter = t }, label = { Text("Type $t") })
                    }
                }
                LazyColumn(modifier = Modifier.height(190.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(filteredRes.take(80), key = { "${it.type}_${it.resourceId}" }) { res ->
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (res.url.endsWith(".png", true) || res.url.endsWith(".webp", true) || res.url.endsWith(".jpg", true)) {
                                    AsyncImage(
                                        model = res.url,
                                        contentDescription = res.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp))
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${res.resourceId} • Type ${res.type}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    Text(res.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
