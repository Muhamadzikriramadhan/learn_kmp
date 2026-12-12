package id.co.androdevjik.learningkmp.uiux

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * =========================================================================
 * INTERACTIVE UI/UX PATTERNS: SLIDE-TO-CONFIRM, SWIPE DECK & MORPHING UI
 * =========================================================================
 */

@Composable
fun SlideToConfirmPill(
    dampingRatio: Float = Spring.DampingRatioMediumBouncy,
    stiffness: Float = Spring.StiffnessMedium
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    var isConfirmed by remember { mutableStateOf(false) }
    val thumbOffsetPx = remember { Animatable(0f) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2230))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Slide-to-Confirm Gesture",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Mencegah aksi tidak sengaja (checkout / hapus)",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                }
                if (isConfirmed) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0F172A))
                            .clickable {
                                isConfirmed = false
                                scope.launch {
                                    thumbOffsetPx.animateTo(0f, spring(dampingRatio, stiffness))
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "↻ Reset",
                            color = Color(0xFF38BDF8),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(if (isConfirmed) Color(0xFF065F46) else Color(0xFF0B0F19))
                    .border(
                        1.dp,
                        if (isConfirmed) Color(0xFF34D399) else Color(0xFF334155),
                        RoundedCornerShape(28.dp)
                    )
            ) {
                val thumbSize = 48.dp
                val paddingDp = 4.dp
                val maxWidthPx = with(density) { maxWidth.toPx() }
                val thumbSizePx = with(density) { thumbSize.toPx() }
                val paddingPx = with(density) { paddingDp.toPx() }
                val maxDragPx = (maxWidthPx - thumbSizePx - paddingPx * 2f).coerceAtLeast(1f)
                val progress = (thumbOffsetPx.value / maxDragPx).coerceIn(0f, 1f)

                val fillWidthDp = with(density) {
                    if (isConfirmed) maxWidth
                    else (thumbSizePx + paddingPx * 2f + thumbOffsetPx.value).toDp()
                }

                // Progressive fill track that hugs the thumb cleanly
                Box(
                    modifier = Modifier
                        .width(fillWidthDp)
                        .height(56.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = if (isConfirmed) {
                                    listOf(Color(0xFF10B981), Color(0xFF059669))
                                } else {
                                    listOf(Color(0xFF4F46E5), Color(0xFF0EA5E9))
                                }
                            )
                        )
                )

                // Label with clearance from the thumb at rest
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            start = if (isConfirmed) 16.dp else 56.dp,
                            end = 16.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isConfirmed) "✓  Terkonfirmasi!" else "Geser untuk Konfirmasi  →",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.alpha(
                            if (isConfirmed) 1f else (1f - progress * 1.2f).coerceIn(0f, 1f)
                        )
                    )
                }

                // Draggable Thumb
                if (!isConfirmed) {
                    Box(
                        modifier = Modifier
                            .padding(paddingDp)
                            .offset { IntOffset(thumbOffsetPx.value.roundToInt(), 0) }
                            .size(thumbSize)
                            .clip(CircleShape)
                            .background(Color.White)
                            .pointerInput(maxDragPx, dampingRatio, stiffness) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        scope.launch {
                                            if (thumbOffsetPx.value >= maxDragPx * 0.80f) {
                                                thumbOffsetPx.animateTo(
                                                    maxDragPx,
                                                    spring(dampingRatio, stiffness)
                                                )
                                                isConfirmed = true
                                            } else {
                                                thumbOffsetPx.animateTo(
                                                    0f,
                                                    spring(dampingRatio, stiffness)
                                                )
                                            }
                                        }
                                    },
                                    onDragCancel = {
                                        scope.launch {
                                            thumbOffsetPx.animateTo(
                                                0f,
                                                spring(dampingRatio, stiffness)
                                            )
                                        }
                                    }
                                ) { change, dragAmount ->
                                    change.consume()
                                    scope.launch {
                                        val next = (thumbOffsetPx.value + dragAmount)
                                            .coerceIn(0f, maxDragPx)
                                        thumbOffsetPx.snapTo(next)
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "➜",
                            color = Color(0xFF0F172A),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

private data class DeckTip(
    val tag: String,
    val title: String,
    val body: String,
    val accent: Color
)

@Composable
fun SwipeableCardDeck(
    dampingRatio: Float = Spring.DampingRatioMediumBouncy,
    stiffness: Float = Spring.StiffnessMedium
) {
    val tips = remember {
        listOf(
            DeckTip(
                tag = "UI/UX RULE #1",
                title = "8pt Grid System",
                body = "Gunakan kelipatan 4dp atau 8dp (8, 16, 24, 32) untuk padding & jarak agar layout terasa rapi dan konsisten.",
                accent = Color(0xFF6366F1)
            ),
            DeckTip(
                tag = "MOTION RULE #2",
                title = "Interruptible Springs",
                body = "Animasi berbasis Spring bisa dibatalkan di tengah jalan saat user menyentuh layar lagi tanpa patah.",
                accent = Color(0xFF38BDF8)
            ),
            DeckTip(
                tag = "VISUAL RULE #3",
                title = "Hirarki Kontras",
                body = "Gunakan 3 level penekanan teks: Putih terang untuk judul, abu-abu lembut untuk deskripsi, dan aksen untuk CTA.",
                accent = Color(0xFFEC4899)
            ),
            DeckTip(
                tag = "TOUCH RULE #4",
                title = "48dp Touch Target",
                body = "Pastikan elemen interaktif memiliki area sentuh minimal 48x48dp agar nyaman ditekan ibu jari.",
                accent = Color(0xFF34D399)
            )
        )
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var savedCount by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }

    fun triggerSwipe(isRight: Boolean) {
        scope.launch {
            val targetX = if (isRight) 1100f else -1100f
            offsetX.animateTo(targetX, tween(220))
            if (isRight) savedCount++
            currentIndex = (currentIndex + 1) % tips.size
            offsetX.snapTo(0f)
            offsetY.snapTo(0f)
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2230))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Swipeable Card Stack",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Geser kartu ke kiri/kanan atau gunakan tombol di bawah",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF064E3B))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "Disimpan: $savedCount",
                        color = Color(0xFF34D399),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(206.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                val nextTip = tips[(currentIndex + 1) % tips.size]
                val dragProgress = (abs(offsetX.value) / 340f).coerceIn(0f, 1f)
                val backScale by animateFloatAsState(
                    targetValue = 0.93f + (0.07f * dragProgress),
                    label = "BackCardScale"
                )
                val backTranslateY = (1f - dragProgress) * 14f

                // Background stacked card peeking underneath
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(186.dp)
                        .graphicsLayer {
                            scaleX = backScale
                            scaleY = backScale
                            translationY = backTranslateY
                            alpha = 0.65f + 0.35f * dragProgress
                        }
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF111827))
                        .border(1.dp, nextTip.accent.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        .padding(18.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = nextTip.tag,
                            color = nextTip.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Column {
                            Text(
                                text = nextTip.title,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = nextTip.body,
                                color = Color(0xFF94A3B8),
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                // Active top card
                val activeTip = tips[currentIndex % tips.size]
                val likeAlpha = (offsetX.value / 170f).coerceIn(0f, 1f)
                val skipAlpha = (-offsetX.value / 170f).coerceIn(0f, 1f)
                val badgeVisible = maxOf(likeAlpha, skipAlpha)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(186.dp)
                        .graphicsLayer {
                            translationX = offsetX.value
                            translationY = offsetY.value
                            rotationZ = offsetX.value * 0.04f
                        }
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                            )
                        )
                        .border(
                            1.5.dp,
                            activeTip.accent.copy(alpha = 0.65f),
                            RoundedCornerShape(20.dp)
                        )
                        .pointerInput(currentIndex, dampingRatio, stiffness) {
                            detectDragGestures(
                                onDragEnd = {
                                    scope.launch {
                                        if (abs(offsetX.value) > 200f) {
                                            triggerSwipe(offsetX.value > 0f)
                                        } else {
                                            launch {
                                                offsetX.animateTo(
                                                    0f,
                                                    spring(dampingRatio, stiffness)
                                                )
                                            }
                                            launch {
                                                offsetY.animateTo(
                                                    0f,
                                                    spring(dampingRatio, stiffness)
                                                )
                                            }
                                        }
                                    }
                                },
                                onDragCancel = {
                                    scope.launch {
                                        launch {
                                            offsetX.animateTo(0f, spring(dampingRatio, stiffness))
                                        }
                                        launch {
                                            offsetY.animateTo(0f, spring(dampingRatio, stiffness))
                                        }
                                    }
                                }
                            ) { change, dragAmount ->
                                change.consume()
                                scope.launch {
                                    offsetX.snapTo(offsetX.value + dragAmount.x)
                                    offsetY.snapTo(offsetY.value + dragAmount.y * 0.3f)
                                }
                            }
                        }
                        .padding(18.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top row fades out cleanly when stamp appears so nothing overlaps
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(1f - badgeVisible),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(activeTip.accent.copy(alpha = 0.18f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = activeTip.tag,
                                    color = activeTip.accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "${(currentIndex % tips.size) + 1} / ${tips.size}",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Column {
                            Text(
                                text = activeTip.title,
                                color = Color.White,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = activeTip.body,
                                color = Color(0xFFCBD5E1),
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                        }
                    }

                    // Dynamic LIKE / SKIP stamps
                    if (likeAlpha > 0.05f) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .graphicsLayer {
                                    alpha = likeAlpha
                                    rotationZ = -8f
                                }
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF10B981))
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "SIMPAN ✓",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                        }
                    }
                    if (skipAlpha > 0.05f) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .graphicsLayer {
                                    alpha = skipAlpha
                                    rotationZ = 8f
                                }
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFEF4444))
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "SKIP ✕",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Action buttons row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF2B1722))
                        .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .clickable { triggerSwipe(isRight = false) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✕  Skip",
                        color = Color(0xFFFCA5A5),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF064E3B))
                        .border(1.dp, Color(0xFF34D399).copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .clickable { triggerSwipe(isRight = true) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✓  Simpan",
                        color = Color(0xFF6EE7B7),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun MorphingSearchPill(
    dampingRatio: Float = Spring.DampingRatioMediumBouncy,
    stiffness: Float = Spring.StiffnessMedium
) {
    var expanded by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    val widthFraction by animateFloatAsState(
        targetValue = if (expanded) 1f else 0.56f,
        animationSpec = spring(dampingRatio, stiffness),
        label = "MorphWidthFraction"
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (expanded) 16.dp else 28.dp,
        animationSpec = spring(dampingRatio, stiffness),
        label = "MorphRadius"
    )
    val containerColor by animateColorAsState(
        targetValue = if (expanded) Color(0xFF0F172A) else Color(0xFF4F46E5),
        animationSpec = tween(250),
        label = "MorphColor"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2230))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Morphing Search / Action Pill",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Animasi transisi lebar, sudut, warna, dan konten secara mulus",
                color = Color(0xFF94A3B8),
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(widthFraction)
                        .height(50.dp)
                        .clip(RoundedCornerShape(cornerRadius))
                        .background(containerColor)
                        .border(
                            1.dp,
                            if (expanded) Color(0xFF38BDF8).copy(alpha = 0.55f) else Color.Transparent,
                            RoundedCornerShape(cornerRadius)
                        )
                        .clickable(enabled = !expanded) { expanded = true }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    AnimatedContent(
                        targetState = expanded,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                        label = "MorphContent"
                    ) { isOpen ->
                        if (isOpen) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("🔍", fontSize = 15.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Box(modifier = Modifier.weight(1f)) {
                                        if (query.isEmpty()) {
                                            Text(
                                                text = "Cari materi animasi...",
                                                color = Color(0xFF64748B),
                                                fontSize = 13.sp
                                            )
                                        }
                                        BasicTextField(
                                            value = query,
                                            onValueChange = { query = it },
                                            singleLine = true,
                                            textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                                            cursorBrush = SolidColor(Color(0xFF38BDF8)),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                                Text(
                                    text = "Tutup",
                                    color = Color(0xFF38BDF8),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            query = ""
                                            expanded = false
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("🔍", fontSize = 15.sp)
                                Text(
                                    text = "Cari Materi...",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
