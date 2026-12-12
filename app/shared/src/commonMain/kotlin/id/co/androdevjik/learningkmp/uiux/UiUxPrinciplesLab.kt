package id.co.androdevjik.learningkmp.uiux

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

/**
 * =========================================================================
 * UI/UX PRINCIPLES LAB: MOTION CURVES, VISUAL HIERARCHY & COLOR HARMONY
 * =========================================================================
 */

private enum class MotionCurveType(val label: String, val desc: String) {
    LINEAR("Linear", "Kecepatan konstan — terasa kaku seperti robot"),
    FAST_OUT_SLOW_IN("EaseInOut", "Cepat di awal, mendarat lembut — standar UI modern"),
    EASE_OUT_BACK("Overshoot", "Melewati target sedikit lalu kembali — terasa hidup!"),
    SPRING_BOUNCE("Spring", "Fisika pegas alami — responsif dan organik")
}

private fun evaluateCurve(type: MotionCurveType, t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    return when (type) {
        MotionCurveType.LINEAR -> LinearEasing.transform(x)
        MotionCurveType.FAST_OUT_SLOW_IN -> FastOutSlowInEasing.transform(x)
        MotionCurveType.EASE_OUT_BACK -> EaseOutBack.transform(x)
        MotionCurveType.SPRING_BOUNCE -> {
            // Damped harmonic approximation for curve plotting
            val decay = kotlin.math.exp(-5.5 * x)
            (1.0 - decay * kotlin.math.cos(14.0 * x)).toFloat()
        }
    }
}

@Composable
fun MotionCurveVisualizer() {
    var selectedCurve by remember { mutableStateOf(MotionCurveType.FAST_OUT_SLOW_IN) }
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(selectedCurve) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 1200, easing = LinearEasing))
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
                Text(
                    text = "Motion Easing Curve Lab",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "↻ Replay",
                    color = Color(0xFF38BDF8),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            scope.launch {
                                progress.snapTo(0f)
                                progress.animateTo(1f, tween(1200, easing = LinearEasing))
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Curve selector chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MotionCurveType.entries.forEach { curve ->
                    val isSelected = curve == selectedCurve
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) Color(0xFF4F46E5) else Color(0xFF0F172A))
                            .clickable { selectedCurve = curve }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = curve.label,
                            color = if (isSelected) Color.White else Color(0xFF94A3B8),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = selectedCurve.desc,
                color = Color(0xFFCBD5E1),
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Graph Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0B0F19))
                    .padding(16.dp)
            ) {
                val w = size.width
                val h = size.height

                // Grid lines
                for (i in 0..4) {
                    val y = h * (i / 4f)
                    drawLine(
                        color = Color(0xFF1E293B),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Target reference line (y = 0 at top = 1.0 value)
                drawLine(
                    color = Color(0xFF334155),
                    start = Offset(0f, h * 0.15f),
                    end = Offset(w, h * 0.15f),
                    strokeWidth = 1.dp.toPx()
                )

                val path = Path()
                val steps = 80
                for (i in 0..steps) {
                    val t = i / steps.toFloat()
                    val v = evaluateCurve(selectedCurve, t)
                    val px = t * w
                    // Map v=0..1 to bottom(h*0.88)..top(h*0.15)
                    val py = h * 0.88f - (v * h * 0.73f)
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }

                drawPath(
                    path = path,
                    brush = Brush.horizontalGradient(listOf(Color(0xFF6366F1), Color(0xFF38BDF8))),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )

                // Current animated dot on curve
                val curT = progress.value
                val curV = evaluateCurve(selectedCurve, curT)
                val dotX = curT * w
                val dotY = h * 0.88f - (curV * h * 0.73f)
                drawCircle(
                    color = Color(0xFF38BDF8).copy(alpha = 0.3f),
                    radius = 12.dp.toPx(),
                    center = Offset(dotX, dotY)
                )
                drawCircle(
                    color = Color.White,
                    radius = 5.dp.toPx(),
                    center = Offset(dotX, dotY)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Live Motion Preview Track (with overshoot room so ball never clips)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(Color(0xFF0B0F19))
                    .padding(4.dp)
            ) {
                val trackW = maxWidth - 26.dp
                val targetX = trackW * 0.85f
                val curV = evaluateCurve(selectedCurve, progress.value)
                // Target marker at 85% so overshoot up to ~1.15 fits cleanly inside the track
                Box(
                    modifier = Modifier
                        .offset(x = targetX + 12.dp)
                        .width(2.dp)
                        .height(26.dp)
                        .background(Color(0xFF334155))
                )
                Box(
                    modifier = Modifier
                        .offset(x = (targetX * curV).coerceIn(0.dp, trackW))
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(Color(0xFF38BDF8), Color(0xFF4F46E5)))
                        )
                )
            }
        }
    }
}

@Composable
fun GoodVsBadUiComparison() {
    var isGoodUi by remember { mutableStateOf(true) }

    val cardPadding by animateDpAsState(if (isGoodUi) 18.dp else 6.dp, spring(stiffness = Spring.StiffnessMedium))
    val cardRadius by animateDpAsState(if (isGoodUi) 20.dp else 4.dp, spring(stiffness = Spring.StiffnessMedium))
    val bgColor by animateColorAsState(if (isGoodUi) Color(0xFF151B2B) else Color(0xFF2D2D2D))
    val titleColor by animateColorAsState(if (isGoodUi) Color.White else Color(0xFF9E9E9E))
    val ctaColor by animateColorAsState(if (isGoodUi) Color(0xFF4F46E5) else Color(0xFF7F1D1D))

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
                Column {
                    Text(
                        text = "Studi Kasus: Bad UI vs Good UI",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Bandingkan jarak, kontras, & hirarki visual",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isGoodUi) Color(0xFF065F46) else Color(0xFF7F1D1D))
                        .clickable { isGoodUi = !isGoodUi }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = if (isGoodUi) "Good UI ✓" else "Bad UI ✕",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Live transformed card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
                    .clip(RoundedCornerShape(cardRadius))
                    .background(bgColor)
                    .border(
                        width = 1.dp,
                        color = if (isGoodUi) Color(0xFF334155) else Color(0xFF555555),
                        shape = RoundedCornerShape(cardRadius)
                    )
                    .padding(cardPadding)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isGoodUi) "COMPOSE KMP COURSE" else "course promo!!",
                        color = if (isGoodUi) Color(0xFF38BDF8) else Color(0xFFFF5252),
                        fontSize = if (isGoodUi) 11.sp else 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = if (isGoodUi) 1.sp else 0.sp
                    )
                    if (isGoodUi) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF34D399).copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text("PRO", color = Color(0xFF34D399), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(if (isGoodUi) 8.dp else 2.dp))

                Text(
                    text = "Mastering Motion & UI/UX",
                    color = titleColor,
                    fontSize = if (isGoodUi) 18.sp else 14.sp,
                    fontWeight = if (isGoodUi) FontWeight.ExtraBold else FontWeight.Normal
                )

                Spacer(modifier = Modifier.height(if (isGoodUi) 6.dp else 1.dp))

                Text(
                    text = "Belajar membuat animasi 120fps, tata letak 8pt grid, dan psikologi warna.",
                    color = if (isGoodUi) Color(0xFF94A3B8) else Color(0xFF6E6E6E),
                    fontSize = if (isGoodUi) 13.sp else 12.sp,
                    lineHeight = if (isGoodUi) 19.sp else 13.sp
                )

                Spacer(modifier = Modifier.height(if (isGoodUi) 16.dp else 4.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(if (isGoodUi) 12.dp else 2.dp))
                        .background(ctaColor)
                        .padding(vertical = if (isGoodUi) 12.dp else 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Mulai Belajar Sekarang",
                        color = Color.White,
                        fontSize = if (isGoodUi) 13.sp else 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private data class PalettePreset(
    val name: String,
    val primary: Color,
    val surface: Color,
    val accent: Color
)

@Composable
fun ColorThemeHarmonyLab() {
    val palettes = remember {
        listOf(
            PalettePreset("Indigo", Color(0xFF6366F1), Color(0xFF111827), Color(0xFF38BDF8)),
            PalettePreset("Emerald", Color(0xFF10B981), Color(0xFF062019), Color(0xFF6EE7B7)),
            PalettePreset("Sunset", Color(0xFFF43F5E), Color(0xFF230C15), Color(0xFFFBBF24)),
            PalettePreset("Violet", Color(0xFFA855F7), Color(0xFF1A0F2E), Color(0xFFF472B6))
        )
    }
    var selected by remember { mutableIntStateOf(0) }
    val active = palettes[selected]

    val animPrimary by animateColorAsState(active.primary, tween(350))
    val animSurface by animateColorAsState(active.surface, tween(350))
    val animAccent by animateColorAsState(active.accent, tween(350))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2230))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Color Harmony & Theme Transition",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Text(
                text = "Pilih palet untuk melihat transisi warna 60-30-10 secara halus",
                color = Color(0xFF94A3B8),
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                palettes.forEachIndexed { idx, p ->
                    val isSelected = idx == selected
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) Color(0xFF334155) else Color(0xFF0F172A))
                            .border(
                                1.dp,
                                if (isSelected) p.primary else Color.Transparent,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { selected = idx }
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(p.primary)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = p.name,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(animSurface)
                    .border(1.dp, animPrimary.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ACTIVE PALETTE",
                            color = animAccent,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${active.name} Design System",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(animPrimary)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text("Action", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
