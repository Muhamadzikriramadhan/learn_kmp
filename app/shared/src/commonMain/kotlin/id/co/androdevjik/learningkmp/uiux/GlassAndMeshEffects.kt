package id.co.androdevjik.learningkmp.uiux

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * =========================================================================
 * GLASSMORPHISM, AURORA MESH GRADIENTS & 3D PERSPECTIVE TILT
 * =========================================================================
 */

@Composable
fun AuroraGlassCard3D(
    dampingRatio: Float = Spring.DampingRatioMediumBouncy,
    stiffness: Float = Spring.StiffnessMedium
) {
    val scope = rememberCoroutineScope()
    val rotX = remember { Animatable(0f) }
    val rotY = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "AuroraTransition")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "AuroraPhase"
    )
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "GlassSpecularSweep"
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF090D16))
                .pointerInput(dampingRatio, stiffness) {
                    detectDragGestures(
                        onDragEnd = {
                            scope.launch {
                                launch { rotX.animateTo(0f, spring(dampingRatio, stiffness)) }
                                launch { rotY.animateTo(0f, spring(dampingRatio, stiffness)) }
                            }
                        },
                        onDragCancel = {
                            scope.launch {
                                launch { rotX.animateTo(0f, spring(dampingRatio, stiffness)) }
                                launch { rotY.animateTo(0f, spring(dampingRatio, stiffness)) }
                            }
                        }
                    ) { change, dragAmount ->
                        change.consume()
                        scope.launch {
                            val nextY = (rotY.value + dragAmount.x * 0.14f).coerceIn(-18f, 18f)
                            val nextX = (rotX.value - dragAmount.y * 0.14f).coerceIn(-18f, 18f)
                            rotY.snapTo(nextY)
                            rotX.snapTo(nextX)
                        }
                    }
                }
        ) {
            // 1. Animated Aurora Mesh Orbs on Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val orb1Center = Offset(
                    x = size.width * (0.25f + 0.18f * cos(phase)),
                    y = size.height * (0.30f + 0.15f * sin(phase))
                )
                val orb2Center = Offset(
                    x = size.width * (0.75f + 0.15f * sin(phase * 1.2f)),
                    y = size.height * (0.68f + 0.16f * cos(phase * 0.8f))
                )
                val orb3Center = Offset(
                    x = size.width * (0.50f + 0.20f * cos(phase + 2f)),
                    y = size.height * (0.50f + 0.18f * sin(phase + 1f))
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xAA6366F1), Color.Transparent),
                        center = orb1Center,
                        radius = size.width * 0.55f
                    ),
                    center = orb1Center,
                    radius = size.width * 0.55f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x99EC4899), Color.Transparent),
                        center = orb2Center,
                        radius = size.width * 0.50f
                    ),
                    center = orb2Center,
                    radius = size.width * 0.50f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x8838BDF8), Color.Transparent),
                        center = orb3Center,
                        radius = size.width * 0.45f
                    ),
                    center = orb3Center,
                    radius = size.width * 0.45f
                )
            }

            // 2. Frosted Glass Card with 3D Perspective Tilt
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
                    .graphicsLayer {
                        rotationX = rotX.value
                        rotationY = rotY.value
                        cameraDistance = 14f * density
                    }
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.18f),
                                Color.White.copy(alpha = 0.06f)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.45f),
                                Color.White.copy(alpha = 0.10f),
                                Color(0xFF38BDF8).copy(alpha = 0.35f)
                            )
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
            ) {
                // Specular light sweep
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val startX = size.width * shimmerOffset
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.16f),
                                Color.Transparent
                            ),
                            start = Offset(startX - 140f, 0f),
                            end = Offset(startX + 140f, size.height)
                        )
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.14f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "GLASS 3D",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            )
                        }
                        Text(
                            text = "Geser untuk Tilt 3D ✦",
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 11.sp
                        )
                    }

                    Column {
                        Text(
                            text = "KMP PRO PASS",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "4821  ••••  ••••  2026",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "compose.graphicsLayer",
                            color = Color(0xFFBAE6FD),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xCCEC4899))
                            )
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xCC38BDF8))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedNeonBorderButton() {
    var activated by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "NeonBtnScale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "SweepRotation")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "SweepAngle"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2230))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Rotating Sweep-Gradient Border",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Efek border neon berputar menggunakan Canvas rotate + sweepGradient",
                color = Color(0xFF94A3B8),
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(RoundedCornerShape(50))
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) { activated = !activated }
                    .padding(2.5.dp),
                contentAlignment = Alignment.Center
            ) {
                // Rotating sweep gradient border layer
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(RoundedCornerShape(50))
                ) {
                    rotate(degrees = angle) {
                        drawCircle(
                            brush = Brush.sweepGradient(
                                colors = if (activated) {
                                    listOf(
                                        Color(0xFF34D399),
                                        Color(0xFF38BDF8),
                                        Color(0xFF6366F1),
                                        Color(0xFF34D399)
                                    )
                                } else {
                                    listOf(
                                        Color(0xFF6366F1),
                                        Color(0xFFEC4899),
                                        Color(0xFFF59E0B),
                                        Color(0xFF38BDF8),
                                        Color(0xFF6366F1)
                                    )
                                }
                            ),
                            radius = size.maxDimension
                        )
                    }
                }

                // Inner dark pill
                Row(
                    modifier = Modifier
                        .padding(2.5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF0F172A))
                        .padding(horizontal = 28.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (activated) "⚡" else "✦",
                        fontSize = 15.sp
                    )
                    Text(
                        text = if (activated) "Boost Mode Aktif!" else "Aktifkan Neon Boost",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
