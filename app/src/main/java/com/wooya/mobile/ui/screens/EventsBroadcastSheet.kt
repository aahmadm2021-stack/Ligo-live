package com.wooya.mobile.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wooya.mobile.R
import com.wooya.mobile.data.model.BroadcastItem
import com.wooya.mobile.data.model.EventActivityItem

@Composable
fun BroadcastsSheetContent(
    broadcasts: List<BroadcastItem>,
    onPostBroadcast: (category: String, message: String) -> Unit
) {
    var message by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("All") }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Full-Server Broadcasts", style = MaterialTheme.typography.headlineSmall)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(listOf("All", "Big Gift", "Blessing", "Beans")) { cat ->
                FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = { Text("Shoutout (200 Coins)") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("broadcast_message_input")
            )
            Button(
                onClick = {
                    if (message.isNotBlank()) {
                        onPostBroadcast(category, message)
                        message = ""
                    }
                },
                modifier = Modifier.testTag("send_broadcast_button")
            ) {
                Text("Send")
            }
        }
        LazyColumn(modifier = Modifier.height(230.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(broadcasts, key = { it.id }) { bc ->
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${bc.senderName} • VIP${bc.senderVip}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.tertiary)
                            Text("${bc.category} • ${bc.timeLabel}", style = MaterialTheme.typography.labelSmall)
                        }
                        Text(bc.message, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun EventsHubSheetContent(
    events: List<EventActivityItem>,
    onToggleJoin: (String) -> Unit,
    onCreateEvent: (title: String, schedule: String, reward: String, rules: String) -> Unit
) {
    var showCreate by remember { mutableStateOf(false) }
    var activeDetail by remember { mutableStateOf<EventActivityItem?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Community Events", style = MaterialTheme.typography.headlineSmall)
            OutlinedButton(onClick = { showCreate = true }, modifier = Modifier.testTag("create_event_button")) {
                Text("Host Event")
            }
        }
        LazyColumn(modifier = Modifier.height(270.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(events, key = { it.id }) { ev ->
                Surface(
                    onClick = { activeDetail = ev },
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(ev.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("${ev.scheduleLabel} • Host: ${ev.hostName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(ev.rewardText, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary)
                        }
                        Button(onClick = { onToggleJoin(ev.id) }) {
                            Text(if (ev.isJoined) "Joined" else "RSVP")
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }

    activeDetail?.let { ev ->
        AlertDialog(
            onDismissRequest = { activeDetail = null },
            title = { Text(ev.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Host: ${ev.hostName} • ${ev.participantsCount} attending", style = MaterialTheme.typography.titleSmall)
                    Text("Schedule: ${ev.scheduleLabel}", style = MaterialTheme.typography.bodyMedium)
                    Text("Reward: ${ev.rewardText}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.tertiary)
                    Text("Rules: ${ev.rulesText}", style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = { Button(onClick = { activeDetail = null }) { Text(stringResource(R.string.common_close)) } }
        )
    }

    if (showCreate) {
        var title by remember { mutableStateOf("") }
        var schedule by remember { mutableStateOf("Tonight • 22:00") }
        var reward by remember { mutableStateOf("2,000 Gold Coins") }
        var rules by remember { mutableStateOf("Open mic party & gift battle.") }
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Create Party Event") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Event Title") }, singleLine = true)
                    OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text("Schedule") }, singleLine = true)
                    OutlinedTextField(value = reward, onValueChange = { reward = it }, label = { Text("Reward") }, singleLine = true)
                    OutlinedTextField(value = rules, onValueChange = { rules = it }, label = { Text("Event Rules") }, maxLines = 2)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onCreateEvent(title, schedule, reward, rules)
                    showCreate = false
                }) { Text(stringResource(R.string.common_save)) }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text(stringResource(R.string.common_cancel)) } }
        )
    }
}
