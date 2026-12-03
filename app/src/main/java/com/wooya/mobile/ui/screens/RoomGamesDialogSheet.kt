package com.wooya.mobile.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import com.wooya.mobile.data.model.GameRecord
import kotlin.random.Random

@Composable
fun RoomGamesSheet(
    lastResult: String?,
    records: List<GameRecord>,
    beanGrowthStage: Int,
    onPlay: (String, Int, Boolean?, Int?) -> Unit
) {
    var selectedGameTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(stringResource(R.string.room_games), style = MaterialTheme.typography.headlineSmall)

        if (!lastResult.isNullOrBlank()) {
            Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Text(text = lastResult, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.padding(10.dp))
            }
        }

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            listOf("Crystal", "Beans", "Box", "Ludo", "Log").forEachIndexed { idx, label ->
                SegmentedButton(selected = selectedGameTab == idx, onClick = { selectedGameTab = idx }, shape = SegmentedButtonDefaults.itemShape(idx, 5)) {
                    Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        when (selectedGameTab) {
            0 -> CrystalBombInteractivePanel(onPlay = onPlay)
            1 -> PlantBeanInteractivePanel(growthStage = beanGrowthStage, onPlay = onPlay)
            2 -> BlindBoxInteractivePanel(onPlay = onPlay)
            3 -> SudLudoInteractivePanel(onPlay = onPlay)
            else -> GameRecordsPanel(records = records)
        }
        Spacer(Modifier.height(14.dp))
    }
}

private fun randomBombSet(): Set<Int> = (0..8).shuffled().take(2).toSet()

@Composable
private fun CrystalBombInteractivePanel(onPlay: (String, Int, Boolean?, Int?) -> Unit) {
    var bombTiles by remember { mutableStateOf(randomBombSet()) }
    val revealedTiles = remember { mutableStateListOf<Int>() }
    var roundBusted by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Crystal & Bomb • 2 hidden bombs randomized every board! (80 Coins/pick)", style = MaterialTheme.typography.bodyMedium)
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.height(196.dp)
        ) {
            items(9) { idx ->
                val isRevealed = idx in revealedTiles
                val isBomb = idx in bombTiles
                Surface(
                    onClick = {
                        if (!isRevealed && !roundBusted) {
                            revealedTiles.add(idx)
                            if (isBomb) {
                                roundBusted = true
                                onPlay("BOMB", 80, false, 0)
                            } else {
                                val streakReward = 90 + (revealedTiles.size * 35)
                                onPlay("CRYSTAL", 80, true, streakReward)
                            }
                        }
                    },
                    color = when {
                        isRevealed && isBomb -> MaterialTheme.colorScheme.errorContainer
                        isRevealed -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(58.dp).testTag("crystal_tile_$idx")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (isRevealed) (if (isBomb) "💣" else "💎") else "✨ #${idx + 1}",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
        OutlinedButton(
            onClick = {
                revealedTiles.clear()
                bombTiles = randomBombSet()
                roundBusted = false
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (roundBusted) "Boom! New Randomized Board" else "Shuffle New Board")
        }
    }
}

@Composable
private fun PlantBeanInteractivePanel(growthStage: Int, onPlay: (String, Int, Boolean?, Int?) -> Unit) {
    val stageEmoji = when (growthStage) {
        1 -> "🌱 Stage 1/4: Seed"
        2 -> "🌿 Stage 2/4: Sprout"
        3 -> "🪴 Stage 3/4: Flowering"
        else -> "✨ Stage 4/4: Golden Pod Ready!"
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Plant Bean Garden • $stageEmoji", style = MaterialTheme.typography.titleMedium)
                LinearProgressIndicator(progress = { growthStage / 4f }, modifier = Modifier.fillMaxWidth())
                Text("Stage 4 guarantees a 240-coin Golden Harvest.", style = MaterialTheme.typography.bodyMedium)
            }
        }
        Button(
            onClick = { onPlay("PLANT_BEAN", 50, null, null) },
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("room_play_PLANT_BEAN")
        ) {
            Text(if (growthStage == 4) "Harvest Golden Bean (50 Coins -> +240)" else stringResource(R.string.room_plant_bean))
        }
    }
}

@Composable
private fun BlindBoxInteractivePanel(onPlay: (String, Int, Boolean?, Int?) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("🎁 Star Blind Box Prize Pool", style = MaterialTheme.typography.titleMedium)
                Text("• Mythic Drop: 500 Coins (15%)\n• Rare Drop: 260 Coins (25%)\n• Classic Drop: 40–100 Coins (60%)", style = MaterialTheme.typography.bodyMedium)
            }
        }
        Button(
            onClick = { onPlay("BLIND_BOX", 120, null, null) },
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("room_play_BLIND_BOX")
        ) {
            Text(stringResource(R.string.room_blind_box))
        }
    }
}

@Composable
private fun SudLudoInteractivePanel(onPlay: (String, Int, Boolean?, Int?) -> Unit) {
    var diceValue by remember { mutableIntStateOf(6) }
    var p1Pos by remember { mutableIntStateOf(4) }
    var p2Pos by remember { mutableIntStateOf(3) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("🎲 Sud Ludo Arena", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Last Roll: [$diceValue]", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.tertiary)
                }
                Text("You (Red): Step $p1Pos / 24", style = MaterialTheme.typography.bodyMedium)
                LinearProgressIndicator(progress = { p1Pos / 24f }, modifier = Modifier.fillMaxWidth())
                Text("Rival Bot (Blue): Step $p2Pos / 24", style = MaterialTheme.typography.bodyMedium)
                LinearProgressIndicator(progress = { p2Pos / 24f }, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.fillMaxWidth())
            }
        }
        Button(
            onClick = {
                diceValue = Random.nextInt(1, 7)
                val nextP1 = p1Pos + diceValue
                val nextP2 = p2Pos + Random.nextInt(1, 6)
                val won = nextP1 >= 24 && nextP1 >= nextP2
                p1Pos = if (nextP1 >= 24) 0 else nextP1
                p2Pos = if (nextP2 >= 24) 0 else nextP2
                onPlay("LUDO", 60, won, null)
            },
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("room_play_LUDO")
        ) {
            Text("Roll Dice & Advance (60 Coins)")
        }
    }
}

@Composable
private fun GameRecordsPanel(records: List<GameRecord>) {
    LazyColumn(modifier = Modifier.height(210.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items(records, key = { it.id }) { rec ->
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("${rec.gameName} • ${rec.outcomeLabel}", style = MaterialTheme.typography.titleSmall)
                        Text(rec.timeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("+${rec.rewardCoins} 🪙", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.tertiary)
                }
            }
        }
    }
}
