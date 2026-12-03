package com.wooya.mobile.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.wooya.mobile.data.model.EntranceEffectEvent
import com.wooya.mobile.data.model.GiftBannerEvent
import com.wooya.mobile.data.model.StoreItem
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun StageGiftEffectOverlay(
    banner: GiftBannerEvent,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary

    val effectPalette = when (banner.effectStyle) {
        "PHOENIX", "THRONE", "CROWN" -> listOf(Color(0xFFFFD54F), Color(0xFFFF6D00), Color(0xFFFF4081))
        "CASTLE", "YACHT", "CELEBRITY" -> listOf(Color(0xFF00E5FF), Color(0xFFFFD54F), Color(0xFFB388FF))
        "CP_HEART", "PETALS" -> listOf(Color(0xFFFF4081), Color(0xFFFF80AB), Color(0xFFFFD54F))
        "BOMB", "ROCKET" -> listOf(Color(0xFFFF5252), Color(0xFFFFAB40), Color(0xFF00E5FF))
        "REDPACKET", "LUCKY", "BLINDBOX" -> listOf(Color(0xFFFF1744), Color(0xFFFFD54F), Color(0xFF00E676))
        else -> listOf(primary, secondary, tertiary)
    }

    val stageProgress = remember(banner.id) { Animatable(0f) }
    val comboPop = remember(banner.id) { Animatable(0.55f) }

    LaunchedEffect(banner.id) {
        comboPop.animateTo(1.22f, animationSpec = tween(220, easing = FastOutSlowInEasing))
        comboPop.animateTo(1f, animationSpec = tween(180))
        stageProgress.animateTo(1f, animationSpec = tween(if (banner.isFullStage) 3200 else 1800, easing = LinearEasing))
        delay(450)
        onDismiss()
    }

    val giftDrawable = drawableResForName(banner.drawableResName)

    Box(modifier = modifier.fillMaxSize()) {
        if (banner.isFullStage || banner.comboCount >= 10) {
            val p = stageProgress.value
            val fadeAlpha = when {
                p < 0.12f -> p / 0.12f
                p > 0.85f -> (1f - p) / 0.15f
                else -> 1f
            }.coerceIn(0f, 1f)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(fadeAlpha)
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height * 0.44f
                    val maxR = size.minDimension * 0.48f

                    // Expanding shockwaves
                    for (ring in 0..2) {
                        val ringPhase = ((p * 2.2f) - ring * 0.28f).coerceIn(0f, 1f)
                        if (ringPhase > 0f && ringPhase < 1f) {
                            drawCircle(
                                color = effectPalette[ring % effectPalette.size].copy(alpha = (1f - ringPhase) * 0.65f),
                                radius = maxR * ringPhase,
                                center = Offset(cx, cy),
                                style = Stroke(width = 6f * (1f - ringPhase) + 2f)
                            )
                        }
                    }

                    // Orbiting & bursting particles
                    val particleCount = 28
                    for (i in 0 until particleCount) {
                        val angle = (i * (360f / particleCount) + p * 140f) * (Math.PI / 180.0)
                        val dist = maxR * (0.28f + 0.72f * ((p + (i % 4) * 0.12f) % 1f))
                        val px = cx + (cos(angle) * dist).toFloat()
                        val py = cy + (sin(angle) * dist).toFloat() - (p * 60f)
                        val radius = 4f + (i % 5) * 2.5f
                        drawCircle(
                            color = effectPalette[i % effectPalette.size].copy(alpha = 0.85f),
                            radius = radius,
                            center = Offset(px, py)
                        )
                    }

                    // Rocket / Phoenix upward arc trail
                    if (banner.effectStyle == "ROCKET" || banner.effectStyle == "PHOENIX") {
                        val arcY = size.height * (0.75f - p * 0.6f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(effectPalette.first().copy(alpha = 0.75f), Color.Transparent),
                                center = Offset(cx, arcY),
                                radius = maxR * 0.55f
                            ),
                            radius = maxR * 0.55f,
                            center = Offset(cx, arcY)
                        )
                    }
                }

                // Focal 3D Gift Showcase
                val heroScale = 0.85f + 0.22f * sin(p * Math.PI).toFloat()
                Surface(
                    color = Color(0xCC120E24),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .scale(heroScale)
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(effectPalette),
                            shape = RoundedCornerShape(28.dp)
                        )
                        .padding(4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (giftDrawable != null) {
                            Image(
                                painter = painterResource(giftDrawable),
                                contentDescription = banner.giftName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(136.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .border(2.dp, effectPalette.first(), RoundedCornerShape(22.dp))
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(CircleShape)
                                    .background(Brush.radialGradient(listOf(effectPalette.first().copy(alpha = 0.45f), Color.Transparent))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(banner.giftEmoji, style = MaterialTheme.typography.displayLarge)
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = banner.giftName,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(color = effectPalette.first(), shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    text = "x${banner.comboCount}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF1A0F00),
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "${banner.senderName} ➔ ${banner.receiverName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = effectPalette.first()
                        )
                    }
                }
            }
        }

        // Top Floating Gift Combo Strip
        Surface(
            color = Color(0xDE1B1336),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 114.dp, start = 14.dp, end = 14.dp)
                .border(1.5.dp, Brush.horizontalGradient(effectPalette), RoundedCornerShape(22.dp))
                .clickable(onClick = onDismiss)
                .testTag("gift_combo_banner")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (giftDrawable != null) {
                    Image(
                        painter = painterResource(giftDrawable),
                        contentDescription = banner.giftName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(38.dp).clip(CircleShape)
                    )
                } else {
                    Text(banner.giftEmoji, style = MaterialTheme.typography.headlineSmall)
                }
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = "${banner.senderName} ➔ ${banner.receiverName}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${banner.giftName} (${banner.totalCoins} 🪙)",
                        style = MaterialTheme.typography.labelSmall,
                        color = effectPalette.first(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    color = effectPalette.first(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.scale(comboPop.value)
                ) {
                    Text(
                        text = "x${banner.comboCount}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF1A0F00),
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun StageEntranceCarOverlay(
    event: EntranceEffectEvent,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val slideFraction = remember(event.id) { Animatable(-1.15f) }
    val glowTransition = rememberInfiniteTransition(label = "car_glow")
    val streakShift by glowTransition.animateFloat(0f, 1f, infiniteRepeatable(tween(550), RepeatMode.Restart), label = "streak")

    LaunchedEffect(event.id) {
        slideFraction.animateTo(0f, animationSpec = tween(680, easing = FastOutSlowInEasing))
        delay(2700)
        slideFraction.animateTo(1.25f, animationSpec = tween(480, easing = FastOutSlowInEasing))
        onDismiss()
    }

    val carDrawable = drawableResForName(event.drawableResName)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 122.dp, start = 14.dp, end = 14.dp)
            .offset { IntOffset((slideFraction.value * 900f).roundToInt(), 0) }
    ) {
        Surface(
            onClick = onDismiss,
            color = Color(0xE8130F29),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 2.dp,
                    brush = Brush.horizontalGradient(listOf(Color(0xFFFFD54F), Color(0xFF00E5FF), Color(0xFFFF4081))),
                    shape = RoundedCornerShape(22.dp)
                )
                .testTag("entrance_car_banner")
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Neon speed streaks behind the car
                Canvas(modifier = Modifier.matchParentSize()) {
                    for (i in 0..4) {
                        val y = size.height * (0.2f + i * 0.16f)
                        val startX = (size.width * ((streakShift + i * 0.2f) % 1f)) - 120f
                        drawLine(
                            color = if (i % 2 == 0) Color(0xFF00E5FF).copy(alpha = 0.45f) else Color(0xFFFFD54F).copy(alpha = 0.45f),
                            start = Offset(startX, y),
                            end = Offset(startX + 110f, y),
                            strokeWidth = 4f
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (carDrawable != null) {
                        Image(
                            painter = painterResource(carDrawable),
                            contentDescription = event.carName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(104.dp)
                                .height(62.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.5.dp, Color(0xFFFFD54F), RoundedCornerShape(14.dp))
                        )
                    } else {
                        Text(event.carEmoji, style = MaterialTheme.typography.displaySmall)
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Surface(color = Color(0xFFFFD54F), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = "VIP${event.vipTier} ENTRANCE RIDE",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF1A0F00),
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "${event.userName} arrived!",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${event.carEmoji} ${event.carName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF00E5FF),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StoreCarPreviewDialog(
    item: StoreItem,
    cdnUrl: String?,
    onDismiss: () -> Unit
) {
    val carDrawable = drawableResForName(item.drawableResName)
    val inf = rememberInfiniteTransition(label = "preview_drive")
    val driveOffset by inf.animateFloat(
        initialValue = -28f,
        targetValue = 28f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "drive"
    )
    val shimmer by inf.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "shimmer"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${item.badgeEmoji} ${item.name}") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF140B29), Color(0xFF28114B), Color(0xFF0D081B))
                            )
                        )
                        .border(1.5.dp, Color(0xFFFFD54F).copy(alpha = shimmer), RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        for (i in 0..10) {
                            val angle = i * 36.0 * Math.PI / 180.0
                            val cx = size.width / 2f + (cos(angle) * size.width * 0.34f).toFloat()
                            val cy = size.height / 2f + (sin(angle) * size.height * 0.32f).toFloat()
                            drawCircle(
                                color = if (i % 2 == 0) Color(0xFF00E5FF).copy(alpha = 0.55f * shimmer) else Color(0xFFFFD54F).copy(alpha = 0.55f * shimmer),
                                radius = 5f,
                                center = Offset(cx, cy)
                            )
                        }
                    }
                    when {
                        carDrawable != null -> {
                            Image(
                                painter = painterResource(carDrawable),
                                contentDescription = item.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .offset(x = driveOffset.dp)
                                    .width(210.dp)
                                    .height(118.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(2.dp, Color(0xFFFFD54F), RoundedCornerShape(16.dp))
                            )
                        }
                        !cdnUrl.isNullOrBlank() -> {
                            AsyncImage(
                                model = cdnUrl,
                                contentDescription = item.name,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(120.dp).offset(x = driveOffset.dp)
                            )
                        }
                        else -> Text(item.badgeEmoji, style = MaterialTheme.typography.displayLarge)
                    }
                }
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Done") }
        }
    )
}
