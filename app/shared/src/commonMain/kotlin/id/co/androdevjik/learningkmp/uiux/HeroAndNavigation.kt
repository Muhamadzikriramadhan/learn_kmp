@file:OptIn(androidx.compose.animation.ExperimentalSharedTransitionApi::class)

package id.co.androdevjik.learningkmp.uiux

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * =========================================================================
 * SHARED ELEMENT HERO TRANSITION & FLUID FLOATING BOTTOM NAVIGATION
 * =========================================================================
 */

private data class HeroTopic(
    val id: String,
    val emoji: String,
    val title: String,
    val subtitle: String,
    val detail: String,
    val color: Color
)

@Composable
fun SharedElementHeroGallery() {
    val topics = remember {
        listOf(
            HeroTopic(
                id = "typography",
                emoji = "Aa",
                title = "Typography",
                subtitle = "Hirarki & Keterbacaan",
                detail = "Gunakan rasio ukuran yang jelas (misal 24sp judul, 14sp isi) dan lineHeight ~1.4x agar teks nyaman dipindai di layar mobile.",
                color = Color(0xFF6366F1)
            ),
            HeroTopic(
                id = "color",
                emoji = "🎨",
                title = "Color 60-30-10",
                subtitle = "Keseimbangan Warna",
                detail = "60% warna latar netral gelap/terang, 30% warna surface/kartu sekunder, dan 10% warna aksen cerah untuk tombol aksi utama.",
                color = Color(0xFFEC4899)
            ),
            HeroTopic(
                id = "spacing",
                emoji = "📐",
                title = "Whitespace",
                subtitle = "Nafas Visual",
                detail = "Ruang kosong bukan area terbuang. Padding 16-20dp dan jarak antar kartu 12-16dp membuat antarmuka terasa mewah dan fokus.",
                color = Color(0xFF38BDF8)
            ),
            HeroTopic(
                id = "feedback",
                emoji = "✨",
                title = "Micro-Feedback",
                subtitle = "Respon Seketika",
                detail = "Setiap ketukan harus memberi respon visual dalam <100ms (scale, warna, atau ripple) agar aplikasi terasa hidup.",
                color = Color(0xFF34D399)
            )
        )
    }

    var selectedTopic by remember { mutableStateOf<HeroTopic?>(null) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2230))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Shared Element Hero Transition",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Text(
                text = "Ketuk kartu untuk melihat transisi morphing SharedTransitionLayout",
                color = Color(0xFF94A3B8),
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(14.dp))

            SharedTransitionLayout {
                AnimatedContent(
                    targetState = selectedTopic,
                    transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                    label = "HeroTransition"
                ) { target ->
                    if (target == null) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            topics.chunked(2).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowItems.forEach { item ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .sharedBounds(
                                                    sharedContentState = rememberSharedContentState(key = "card-${item.id}"),
                                                    animatedVisibilityScope = this@AnimatedContent
                                                )
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(
                                                            item.color.copy(alpha = 0.22f),
                                                            Color(0xFF111827)
                                                        )
                                                    )
                                                )
                                                .border(
                                                    1.dp,
                                                    item.color.copy(alpha = 0.45f),
                                                    RoundedCornerShape(16.dp)
                                                )
                                                .clickable { selectedTopic = item }
                                                .padding(14.dp)
                                        ) {
                                            Column {
                                                Box(
                                                    modifier = Modifier
                                                        .sharedElement(
                                                            sharedContentState = rememberSharedContentState(key = "badge-${item.id}"),
                                                            animatedVisibilityScope = this@AnimatedContent
                                                        )
                                                        .size(36.dp)
                                                        .clip(CircleShape)
                                                        .background(item.color.copy(alpha = 0.25f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = item.emoji,
                                                        color = Color.White,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 14.sp
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(10.dp))
                                                Text(
                                                    text = item.title,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp
                                                )
                                                Text(
                                                    text = item.subtitle,
                                                    color = Color(0xFF94A3B8),
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .sharedBounds(
                                    sharedContentState = rememberSharedContentState(key = "card-${target.id}"),
                                    animatedVisibilityScope = this@AnimatedContent
                                )
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            target.color.copy(alpha = 0.28f),
                                            Color(0xFF0F172A)
                                        )
                                    )
                                )
                                .border(
                                    1.5.dp,
                                    target.color.copy(alpha = 0.65f),
                                    RoundedCornerShape(20.dp)
                                )
                                .clickable { selectedTopic = null }
                                .padding(18.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .sharedElement(
                                                    sharedContentState = rememberSharedContentState(key = "badge-${target.id}"),
                                                    animatedVisibilityScope = this@AnimatedContent
                                                )
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(target.color.copy(alpha = 0.3f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = target.emoji,
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 16.sp
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = target.title,
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 18.sp
                                            )
                                            Text(
                                                text = target.subtitle,
                                                color = target.color,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    Text(
                                        text = "✕ Tutup",
                                        color = Color(0xFFCBD5E1),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = target.detail,
                                    color = Color(0xFFE2E8F0),
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FluidFloatingBottomNav(
    dampingRatio: Float = Spring.DampingRatioMediumBouncy,
    stiffness: Float = Spring.StiffnessMedium
) {
    val items = remember {
        listOf(
            "🏠" to "Home",
            "🧭" to "Explore",
            "⚡" to "Studio",
            "👤" to "Profile"
        )
    }
    var selectedIndex by remember { mutableIntStateOf(0) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2230))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Fluid Floating Bottom Navigation",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Text(
                text = "Indikator kapsul meluncur dengan pegas + label muncul halus",
                color = Color(0xFF94A3B8),
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(16.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color(0xFF0B0F19))
                    .border(1.dp, Color(0xFF334155), RoundedCornerShape(30.dp))
                    .padding(5.dp)
            ) {
                val itemWidth = maxWidth / items.size
                val indicatorOffset by animateDpAsState(
                    targetValue = itemWidth * selectedIndex,
                    animationSpec = spring(dampingRatio = dampingRatio, stiffness = stiffness),
                    label = "NavIndicatorOffset"
                )

                // Sliding active pill background
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(itemWidth)
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF4F46E5), Color(0xFF6366F1))
                            )
                        )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEachIndexed { index, (icon, label) ->
                        val isSelected = selectedIndex == index
                        val iconScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.12f else 0.95f,
                            animationSpec = spring(dampingRatio = dampingRatio, stiffness = stiffness),
                            label = "NavIconScale"
                        )
                        val textColor by animateColorAsState(
                            targetValue = if (isSelected) Color.White else Color(0xFF64748B),
                            label = "NavTextColor"
                        )

                        Column(
                            modifier = Modifier
                                .width(itemWidth)
                                .height(48.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .clickable { selectedIndex = index },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = icon,
                                fontSize = 15.sp,
                                modifier = Modifier.graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                            )
                            AnimatedVisibility(
                                visible = isSelected,
                                enter = fadeIn() + expandHorizontally(),
                                exit = fadeOut() + shrinkHorizontally()
                            ) {
                                Text(
                                    text = label,
                                    color = textColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
