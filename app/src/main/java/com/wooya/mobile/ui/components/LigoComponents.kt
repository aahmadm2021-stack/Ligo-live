package com.wooya.mobile.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.wooya.mobile.R
import com.wooya.mobile.data.ActiveRoomSession
import com.wooya.mobile.data.model.EmojiAsset

fun drawableResForName(name: String?): Int? = when (name) {
    "img_gift_aurora_phoenix_1796271507638" -> R.drawable.img_gift_aurora_phoenix_1796271507638
    "img_gift_skyline_castle_1796271507791" -> R.drawable.img_gift_skyline_castle_1796271507791
    "img_gift_royal_yacht_1796271519738" -> R.drawable.img_gift_royal_yacht_1796271519738
    "img_car_neon_phantom_1796271507294" -> R.drawable.img_car_neon_phantom_1796271507294
    "img_car_golden_pegasus_1796271507223" -> R.drawable.img_car_golden_pegasus_1796271507223
    "bg_room_party_stage" -> R.drawable.bg_room_party_stage
    "bg_room_ktv_stage" -> R.drawable.bg_room_ktv_stage
    "hero_ligo_banner" -> R.drawable.hero_ligo_banner
    else -> null
}

@Composable
fun LigoAvatar(
    name: String,
    imageUri: String? = null,
    size: Dp = 44.dp,
    vipTier: Int = 0,
    isSpeaking: Boolean = false,
    frameId: String? = null
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary

    val ringBrush = when {
        frameId == "frame_svip10" || vipTier >= 8 -> Brush.sweepGradient(listOf(Color(0xFFFFD54F), Color(0xFFFF4081), Color(0xFF9C27B0), Color(0xFFFFD54F)))
        frameId == "frame_royal" || vipTier >= 6 -> Brush.sweepGradient(listOf(Color(0xFFFFD54F), tertiary, secondary, Color(0xFFFFD54F)))
        frameId == "frame_aurora" -> Brush.sweepGradient(listOf(primary, secondary, Color(0xFF00E5FF), primary))
        else -> null
    }
    val ringColor = when {
        isSpeaking -> tertiary
        vipTier >= 5 -> tertiary
        vipTier >= 3 -> secondary
        else -> primary.copy(alpha = 0.7f)
    }

    val pulseTransition = rememberInfiniteTransition(label = "speak_pulse")
    val pulseFraction by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(950), RepeatMode.Restart),
        label = "pulse_ring"
    )

    Box(contentAlignment = Alignment.Center) {
        if (isSpeaking) {
            Box(
                modifier = Modifier
                    .size(size + (10f * pulseFraction).dp)
                    .clip(CircleShape)
                    .border(
                        width = 1.5.dp,
                        color = tertiary.copy(alpha = (1f - pulseFraction) * 0.7f),
                        shape = CircleShape
                    )
            )
        }
        val boxMod = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(colors = listOf(primary.copy(alpha = 0.85f), secondary.copy(alpha = 0.85f))))
            .let { m ->
                if (ringBrush != null) m.border(width = if (vipTier >= 6 || frameId == "frame_svip10") 3.dp else 2.5.dp, brush = ringBrush, shape = CircleShape)
                else m.border(width = if (isSpeaking || vipTier >= 3) 2.dp else 1.dp, color = ringColor, shape = CircleShape)
            }

        Box(modifier = boxMod, contentAlignment = Alignment.Center) {
            if (!imageUri.isNullOrBlank()) {
                AsyncImage(model = imageUri, contentDescription = name, contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
            } else {
                val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "L"
                Text(text = initial, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun bubbleContainerColor(bubbleId: String?, defaultColor: Color): Color {
    return when (bubbleId) {
        "bubble_neon" -> MaterialTheme.colorScheme.primaryContainer
        "bubble_velvet" -> MaterialTheme.colorScheme.secondaryContainer
        "bubble_emperor" -> MaterialTheme.colorScheme.tertiaryContainer
        else -> defaultColor
    }
}

@Composable
fun SketchPreviewCanvas(
    serializedPaths: String,
    modifier: Modifier = Modifier
) {
    val strokeColor = MaterialTheme.colorScheme.secondary
    val parsedStrokes = serializedPaths.split("|").mapNotNull { strokeStr ->
        val pts = strokeStr.split(";").mapNotNull { pair ->
            val xy = pair.split(",")
            val x = xy.getOrNull(0)?.toFloatOrNull()
            val y = xy.getOrNull(1)?.toFloatOrNull()
            if (x != null && y != null) Offset(x, y) else null
        }
        pts.takeIf { it.size >= 2 }
    }

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        parsedStrokes.forEach { pts ->
            val path = Path().apply {
                moveTo(pts.first().x * size.width, pts.first().y * size.height)
                pts.drop(1).forEach { lineTo(it.x * size.width, it.y * size.height) }
            }
            drawPath(path, color = strokeColor, style = Stroke(width = 6f, cap = StrokeCap.Round))
        }
    }
}

@Composable
fun LevelVipBadges(level: Int, vipTier: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(6.dp)) {
            Text("Lv.$level", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
        }
        if (vipTier > 0) {
            val badgeBg = when {
                vipTier >= 8 -> Color(0xFF4A148C)
                vipTier >= 6 -> Color(0xFF8E24AA)
                else -> MaterialTheme.colorScheme.tertiaryContainer
            }
            val badgeFg = if (vipTier >= 6) Color(0xFFFFD54F) else MaterialTheme.colorScheme.onTertiaryContainer
            val label = if (vipTier >= 6) "SVIP$vipTier" else "VIP$vipTier"
            Surface(color = badgeBg, shape = RoundedCornerShape(6.dp)) {
                Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = badgeFg, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
            }
        }
    }
}

@Composable
fun LiveAudioWaveBars(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "wave")
    val bar1 by transition.animateFloat(0.35f, 1f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "b1")
    val bar2 by transition.animateFloat(0.9f, 0.3f, infiniteRepeatable(tween(520), RepeatMode.Reverse), label = "b2")
    val bar3 by transition.animateFloat(0.45f, 0.95f, infiniteRepeatable(tween(360), RepeatMode.Reverse), label = "b3")

    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.Bottom) {
        listOf(bar1, bar2, bar3).forEach { fraction ->
            Box(modifier = Modifier.width(3.dp).height((14f * fraction).dp).clip(RoundedCornerShape(2.dp)).background(MaterialTheme.colorScheme.secondary))
        }
    }
}

@Composable
fun AssetEmojiImage(fileName: String, contentDescription: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    AsyncImage(
        model = ImageRequest.Builder(context).data("file:///android_asset/emoji/default/$fileName").crossfade(true).build(),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}

@Composable
fun EmojiPickerGrid(emojis: List<EmojiAsset>, onSelect: (EmojiAsset) -> Unit, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 52.dp),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.height(210.dp)
        ) {
            items(emojis, key = { it.fileName }) { emoji ->
                Box(
                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).clickable { onSelect(emoji) }.padding(6.dp).testTag("emoji_item_${emoji.fileName}"),
                    contentAlignment = Alignment.Center
                ) {
                    AssetEmojiImage(fileName = emoji.fileName, contentDescription = emoji.label, modifier = Modifier.size(34.dp))
                }
            }
        }
    }
}

@Composable
fun MinimizedRoomPill(session: ActiveRoomSession, onExpand: () -> Unit, onClose: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).clickable(onClick = onExpand).testTag("minimized_room_pill"),
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 6.dp,
        shadowElevation = 8.dp
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            LigoAvatar(name = session.room.hostName, size = 38.dp, vipTier = session.room.hostVipTier, isSpeaking = true)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(session.room.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(14.dp))
                    Text("${session.room.hostName} • ${session.room.onlineCount} online", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            LiveAudioWaveBars(modifier = Modifier.padding(horizontal = 6.dp))
            IconButton(onClick = onClose, modifier = Modifier.testTag("close_minimized_room_button")) {
                Icon(Icons.Default.Close, contentDescription = "Leave room", tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
    }
}
