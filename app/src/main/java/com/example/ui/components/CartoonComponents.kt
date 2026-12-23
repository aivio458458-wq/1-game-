package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardWhite
import com.example.ui.theme.InkDeep
import com.example.ui.theme.InkOnColor
import com.example.ui.theme.SkyCloudBg
import com.example.ui.theme.SkyCloudBgEnd
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.SunshineGoldDark
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Cheerful gradient sky background with subtle animated floating bubbles.
 * Kept lightweight (few circles) for smooth performance on low-end phones.
 */
@Composable
fun WonderSkyBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val transition = rememberInfiniteTransition(label = "bubbles")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bubblePhase",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFDBEAFE), SkyCloudBg, SkyCloudBgEnd)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val bubbles = listOf(
                Triple(0.12f, 0.14f, 44f),
                Triple(0.86f, 0.22f, 62f),
                Triple(0.22f, 0.56f, 36f),
                Triple(0.90f, 0.68f, 52f),
                Triple(0.14f, 0.85f, 48f),
                Triple(0.65f, 0.90f, 32f),
            )
            bubbles.forEachIndexed { idx, (fx, fy, radius) ->
                val dx = sin(phase + idx * 1.1f) * 14f
                val dy = cos(phase + idx * 0.8f) * 18f
                val center = Offset(w * fx + dx, h * fy + dy)
                drawCircle(
                    color = Color.White.copy(alpha = 0.48f),
                    radius = radius,
                    center = center,
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.72f),
                    radius = radius * 0.25f,
                    center = Offset(center.x - radius * 0.3f, center.y - radius * 0.3f),
                )
            }
        }
        content()
    }
}

/**
 * Tactile 3D cartoon button with bottom bevel lip that depresses when tapped.
 * Always keeps at least a 48.dp touch target.
 */
@Composable
fun Cartoon3DButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    shadowColor: Color = lerp(color, Color.Black, 0.28f),
    contentColor: Color = InkOnColor,
    leadingEmoji: String? = null,
    enabled: Boolean = true,
    cornerRadius: Dp = 20.dp,
    depth: Dp = 5.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    testTag: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val faceOffset by animateDpAsState(
        targetValue = if (pressed && enabled) depth else 0.dp,
        animationSpec = tween(70),
        label = "btnPress",
    )
    val effectiveColor = if (enabled) color else Color(0xFFCBD5E1)
    val effectiveShadow = if (enabled) shadowColor else Color(0xFF94A3B8)
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(bottom = depth)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.35f)),
                onClick = onClick,
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Bottom 3D lip
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = depth)
                .clip(shape)
                .background(effectiveShadow)
        )
        // Top glossy face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = faceOffset)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            lerp(effectiveColor, Color.White, 0.16f),
                            effectiveColor,
                        )
                    )
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.38f), shape)
                .padding(contentPadding),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (leadingEmoji != null) {
                    Text(leadingEmoji, fontSize = 19.sp)
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (enabled) contentColor else Color(0xFF475569),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Elevated rounded cartoon card with a soft bottom 3D rim.
 */
@Composable
fun CartoonCard(
    modifier: Modifier = Modifier,
    containerColor: Color = CardWhite,
    borderColor: Color = SoftBorder,
    cornerRadius: Dp = 24.dp,
    rimDepth: Dp = 4.dp,
    onClick: (() -> Unit)? = null,
    testTag: String? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val rimColor = lerp(borderColor, Color(0xFF64748B), 0.18f)
    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(bottom = rimDepth),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = rimDepth)
                .clip(shape)
                .background(rimColor)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(containerColor)
                .border(2.dp, borderColor, shape)
                .then(
                    if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
                ),
            content = content,
        )
    }
}

@Composable
fun StarBadgeRow(
    stars: Int,
    maxStars: Int = 3,
    starSize: Dp = 18.dp,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
        for (i in 1..maxStars) {
            val earned = i <= stars
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = if (earned) "Earned star" else "Empty star",
                tint = if (earned) SunshineGold else Color(0xFFCBD5E1),
                modifier = Modifier.size(starSize),
            )
        }
    }
}

@Composable
fun StatPill(
    emoji: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = CardWhite,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .border(2.dp, accentColor.copy(alpha = 0.38f), RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(emoji, fontSize = 15.sp)
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = InkDeep,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

@Composable
fun CelebrationConfettiOverlay(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "confetti")
    val fall by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "fall",
    )
    val palette = listOf(
        Color(0xFFFBBF24), Color(0xFFFF5C7C), Color(0xFF10B981),
        Color(0xFF38BDF8), Color(0xFF8B5CF6), Color(0xFFF97316),
    )
    Canvas(modifier = modifier.fillMaxSize()) {
        val count = 28
        for (i in 0 until count) {
            val seedX = ((i * 73) % 100) / 100f
            val speed = 0.7f + (i % 4) * 0.2f
            val y = ((fall * speed + (i * 0.17f)) % 1f) * size.height
            val x = seedX * size.width + sin(fall * 2 * PI + i).toFloat() * 16f
            drawCircle(
                color = palette[i % palette.size].copy(alpha = 0.9f),
                radius = 7f + (i % 3) * 4f,
                center = Offset(x, y),
            )
        }
    }
}

@Composable
fun OfflineReadyChip(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFFDCFCE7))
            .border(1.5.dp, Color(0xFF10B981).copy(alpha = 0.4f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(Color(0xFF10B981))
        )
        Text(
            text = "Offline Ready",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF065F46),
        )
    }
}

@Composable
fun LevelProgressRibbon(
    playerLevel: Int,
    starsToNext: Int,
    totalStars: Int,
    modifier: Modifier = Modifier,
) {
    val progress = ((10 - starsToNext).coerceIn(0, 10)) / 10f
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Explorer Level $playerLevel",
                style = MaterialTheme.typography.titleSmall,
                color = InkDeep,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = "⭐ $totalStars • $starsToNext to Lv.${playerLevel + 1}",
                style = MaterialTheme.typography.labelMedium,
                color = SunshineGoldDark,
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(CircleShape)
                .background(Color(0xFFE2E8F0))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceAtLeast(0.08f))
                    .height(12.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(listOf(SunshineGold, Color(0xFFF97316)))
                    )
            )
        }
    }
}
