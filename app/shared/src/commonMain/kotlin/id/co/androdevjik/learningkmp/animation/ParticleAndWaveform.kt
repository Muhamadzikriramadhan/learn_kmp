package id.co.androdevjik.learningkmp.animation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * =========================================================================
 * PARTICLE CONFETTI BURST & AUDIO WAVEFORM VISUALIZER
 * =========================================================================
 */

private data class ConfettiParticle(
    val angleRad: Float,
    val speed: Float,
    val sizePx: Float,
    val color: Color,
    val spinSpeed: Float
)

@Composable
fun ConfettiCelebrationCard() {
    val scope = rememberCoroutineScope()
    val burstProgress = remember { Animatable(1f) }
    var burstCount by remember { mutableIntStateOf(0) }

    val particles = remember(burstCount) {
        val palette = listOf(
            Color(0xFF6366F1),
            Color(0xFF38BDF8),
            Color(0xFF34D399),
            Color(0xFFF59E0B),
            Color(0xFFEC4899),
            Color(0xFFA855F7)
        )
        List(44) {
            ConfettiParticle(
                angleRad = Random.nextFloat() * (2f * PI).toFloat(),
                speed = 110f + Random.nextFloat() * 230f,
                sizePx = 7f + Random.nextFloat() * 8f,
                color = palette[it % palette.size],
                spinSpeed = (Random.nextFloat() - 0.5f) * 540f
            )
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
                        text = "Canvas Particle Explosion",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Simulasi kecepatan radial, gravitasi, & rotasi partikel",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0F172A))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "${burstCount}x",
                        color = Color(0xFF38BDF8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Dedicated dark stage for particle burst
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0B0F19)),
                contentAlignment = Alignment.Center
            ) {
                if (burstProgress.value >= 0.99f) {
                    Text(
                        text = "Ketuk tombol di bawah untuk\nmemicu ledakan confetti",
                        color = Color(0xFF64748B),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val t = burstProgress.value
                    if (t < 0.99f && burstCount > 0) {
                        val originX = size.width / 2f
                        val originY = size.height * 0.45f
                        val alpha = (1f - t).coerceIn(0f, 1f)
                        val gravity = 240f * t * t

                        particles.forEach { p ->
                            val px = originX + cos(p.angleRad) * p.speed * t
                            val py = originY + sin(p.angleRad) * p.speed * t + gravity
                            rotate(
                                degrees = p.spinSpeed * t,
                                pivot = Offset(px, py)
                            ) {
                                drawRoundRect(
                                    color = p.color.copy(alpha = alpha),
                                    topLeft = Offset(px - p.sizePx / 2f, py - p.sizePx / 2f),
                                    size = Size(p.sizePx, p.sizePx * 0.65f),
                                    cornerRadius = CornerRadius(2f, 2f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF6366F1), Color(0xFFEC4899))
                        )
                    )
                    .clickable {
                        burstCount++
                        scope.launch {
                            burstProgress.snapTo(0f)
                            burstProgress.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing)
                            )
                        }
                    }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Rayakan Keberhasilan! 🎉",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun AudioEqualizerVisualizer() {
    var isPlaying by remember { mutableStateOf(true) }
    val infiniteTransition = rememberInfiniteTransition(label = "EqualizerWave")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "WavePhase"
    )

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
                        text = "Harmonic Waveform Visualizer",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isPlaying) "Sedang memutar animasi gelombang" else "Dijeda",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isPlaying) Color(0xFF4F46E5) else Color(0xFF334155))
                        .clickable { isPlaying = !isPlaying }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (isPlaying) "⏸ Pause" else "▶ Play",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0B0F19))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                val barCount = 20
                val gap = 6.dp.toPx()
                val totalGaps = gap * (barCount - 1)
                val barWidth = ((size.width - totalGaps) / barCount).coerceAtLeast(4f)
                val centerY = size.height / 2f

                for (i in 0 until barCount) {
                    val harmonic = if (isPlaying) {
                        val norm = i / barCount.toFloat()
                        val s1 = sin(wavePhase + norm * 6.5f)
                        val s2 = cos(wavePhase * 1.6f - norm * 4.2f)
                        (0.28f + 0.36f * (s1 + 1f) / 2f + 0.36f * (s2 + 1f) / 2f)
                    } else {
                        0.15f
                    }
                    val barHeight = (size.height * harmonic).coerceAtLeast(6.dp.toPx())
                    val x = i * (barWidth + gap)
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFF38BDF8), Color(0xFF6366F1), Color(0xFFEC4899))
                        ),
                        topLeft = Offset(x, centerY - barHeight / 2f),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                    )
                }
            }
        }
    }
}
