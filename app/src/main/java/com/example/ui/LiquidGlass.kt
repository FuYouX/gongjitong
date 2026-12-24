package com.example.ui

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalGlassPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-bleed living optical backdrop behind all Liquid Glass surfaces.
 * Uses softly drifting refractive light orbs + Android 12+ hardware blur for authentic glass depth.
 */
@Composable
fun LiquidGlassBackdrop(modifier: Modifier = Modifier) {
    val glass = LocalGlassPalette.current
    val transition = rememberInfiniteTransition(label = "liquid_glass_mesh")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_phase"
    )

    val topBg by animateColorAsState(glass.backdropTop, tween(400), label = "bg_top")
    val midBg by animateColorAsState(glass.backdropMid, tween(400), label = "bg_mid")
    val bottomBg by animateColorAsState(glass.backdropBottom, tween(400), label = "bg_bottom")
    val orb1 by animateColorAsState(glass.orbPrimary, tween(400), label = "orb_1")
    val orb2 by animateColorAsState(glass.orbSecondary, tween(400), label = "orb_2")
    val orb3 by animateColorAsState(glass.orbAccent, tween(400), label = "orb_3")

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(topBg, midBg, bottomBg)))
    ) {
        val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Modifier.blur(54.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
        } else {
            Modifier
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier)
        ) {
            val w = size.width
            val h = size.height
            val sinP = sin(phase)
            val cosP = cos(phase)

            // Upper-left cobalt refractive orb
            val c1 = Offset(
                x = w * (0.18f + 0.08f * sinP),
                y = h * (0.14f + 0.05f * cosP)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(orb1, orb1.copy(alpha = orb1.alpha * 0.35f), Color.Transparent),
                    center = c1,
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = c1
            )

            // Mid-right cyan-ice refractive orb
            val c2 = Offset(
                x = w * (0.86f + 0.07f * cosP),
                y = h * (0.42f + 0.06f * sinP)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(orb2, orb2.copy(alpha = orb2.alpha * 0.35f), Color.Transparent),
                    center = c2,
                    radius = w * 0.56f
                ),
                radius = w * 0.56f,
                center = c2
            )

            // Lower-left warm amber glow orb
            val c3 = Offset(
                x = w * (0.24f - 0.06f * cosP),
                y = h * (0.82f + 0.05f * sinP)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(orb3, orb3.copy(alpha = orb3.alpha * 0.3f), Color.Transparent),
                    center = c3,
                    radius = w * 0.52f
                ),
                radius = w * 0.52f,
                center = c3
            )
        }
    }
}

/**
 * Translucent Liquid Glass container with diagonal refractive rim light and top specular sheen.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    tintColor: Color? = null,
    tintAlpha: Float? = null,
    borderTint: Color? = null,
    contentPadding: Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val glass = LocalGlassPalette.current
    val shape = RoundedCornerShape(cornerRadius)

    val fillBrush = if (tintColor != null) {
        Brush.linearGradient(
            colors = listOf(
                tintColor.copy(alpha = tintAlpha ?: if (glass.isDark) 0.24f else 0.16f),
                glass.cardFillBottom
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(glass.cardFillTop, glass.cardFillBottom)
        )
    }

    val rimBrush = if (borderTint != null) {
        Brush.linearGradient(
            colors = listOf(
                glass.borderHighlight,
                borderTint.copy(alpha = if (glass.isDark) 0.42f else 0.35f),
                glass.borderShadow
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(glass.borderHighlight, glass.borderMid, glass.borderShadow)
        )
    }

    val sheenColor = glass.topSheen

    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
        Column(
            modifier = modifier
                .shadow(
                    elevation = if (glass.isDark) 10.dp else 8.dp,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = if (glass.isDark) 0.45f else 0.06f),
                    spotColor = Color.Black.copy(alpha = if (glass.isDark) 0.5f else 0.08f)
                )
                .clip(shape)
                .background(fillBrush)
                .drawWithContent {
                    drawContent()
                    // Subtle top specular highlight curving across upper edge
                    val sheenHeight = 2.dp.toPx()
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                sheenColor,
                                Color.Transparent
                            )
                        ),
                        topLeft = Offset(size.width * 0.08f, 0.5.dp.toPx()),
                        size = Size(size.width * 0.84f, sheenHeight),
                        cornerRadius = CornerRadius(sheenHeight, sheenHeight)
                    )
                }
                .border(width = 1.dp, brush = rimBrush, shape = shape)
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Interactive Liquid Glass pill surface with specular border and ripple feedback.
 */
@Composable
fun LiquidGlassPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    selected: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalGlassPalette.current
    val bgColor by animateColorAsState(
        targetValue = if (selected) glass.chipSelectedFill else glass.chipFill,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pill_bg"
    )
    val borderBrush = Brush.linearGradient(
        colors = listOf(glass.borderHighlight, glass.borderMid, glass.borderShadow)
    )

    val interactionSource = remember { MutableInteractionSource() }
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
        Box(
            modifier = modifier
                .pressScale(interactionSource)
                .clip(shape)
                .background(bgColor)
                .border(1.dp, borderBrush, shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true),
                    role = Role.Button,
                    onClick = onClick
                )
                .minimumInteractiveComponentSize(),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}

data class GlassNavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

/**
 * Floating Liquid Glass Capsule Bottom Navigation Dock with safe navigationBars insets.
 */
@Composable
fun LiquidGlassBottomDock(
    items: List<GlassNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassPalette.current
    val dockShape = RoundedCornerShape(28.dp)
    val rimBrush = Brush.linearGradient(
        colors = listOf(glass.borderHighlight, glass.borderMid, glass.borderShadow)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (glass.isDark) 18.dp else 14.dp,
                    shape = dockShape,
                    ambientColor = Color.Black.copy(alpha = if (glass.isDark) 0.6f else 0.10f),
                    spotColor = Color.Black.copy(alpha = if (glass.isDark) 0.65f else 0.12f)
                )
                .clip(dockShape)
                .background(Brush.verticalGradient(listOf(glass.dockFillTop, glass.dockFillBottom)))
                .border(1.2.dp, rimBrush, dockShape)
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            val itemCount = items.size.coerceAtLeast(1)
            val itemWidth = maxWidth / itemCount
            val indicatorOffset by animateDpAsState(
                targetValue = itemWidth * selectedIndex.coerceIn(0, itemCount - 1),
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "dock_indicator"
            )
            // Sliding capsule behind the selected tab
            Box(
                modifier = Modifier
                    .offset { IntOffset(x = indicatorOffset.roundToPx(), y = 0) }
                    .width(itemWidth)
                    .height(52.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(glass.dockActivePill)
                    .border(
                        width = 0.8.dp,
                        color = glass.borderHighlight.copy(alpha = if (glass.isDark) 0.25f else 0.75f),
                        shape = RoundedCornerShape(22.dp)
                    )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { idx, item ->
                    val isSelected = selectedIndex == idx
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) (if (glass.isDark) Color.White else Color(0xFF0369A1)) else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "dock_fg_$idx"
                    )
                    val iconScale by androidx.compose.animation.core.animateFloatAsState(
                        targetValue = if (isSelected) 1.12f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "dock_icon_$idx"
                    )
                    val itemShape = RoundedCornerShape(22.dp)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(itemShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true),
                                role = Role.Tab,
                                onClick = { onSelect(idx) }
                            )
                            .minimumInteractiveComponentSize()
                            .padding(vertical = 7.dp)
                            .testTag(item.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            tint = contentColor,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = contentColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * Adaptive Liquid Glass Side Rail for Medium/Expanded screens (tablets / foldables).
 */
@Composable
fun LiquidGlassNavRail(
    items: List<GlassNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassPalette.current
    val railShape = RoundedCornerShape(24.dp)
    val rimBrush = Brush.linearGradient(
        colors = listOf(glass.borderHighlight, glass.borderMid, glass.borderShadow)
    )

    Column(
        modifier = modifier
            .padding(start = 12.dp, top = 8.dp, bottom = 12.dp)
            .width(84.dp)
            .fillMaxHeight()
            .clip(railShape)
            .background(Brush.verticalGradient(listOf(glass.dockFillTop, glass.dockFillBottom)))
            .border(1.dp, rimBrush, railShape)
            .padding(vertical = 12.dp, horizontal = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items.forEachIndexed { idx, item ->
            val isSelected = selectedIndex == idx
            val pillColor by animateColorAsState(
                targetValue = if (isSelected) glass.dockActivePill else Color.Transparent,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "rail_pill_$idx"
            )
            val contentColor by animateColorAsState(
                targetValue = if (isSelected) (if (glass.isDark) Color.White else Color(0xFF0369A1)) else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "rail_fg_$idx"
            )
            val itemShape = RoundedCornerShape(18.dp)

            Surface(
                onClick = { onSelect(idx) },
                shape = itemShape,
                color = pillColor,
                border = if (isSelected) BorderStroke(0.8.dp, glass.borderHighlight.copy(alpha = 0.5f)) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(item.testTag)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                        tint = contentColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = contentColor
                    )
                }
            }
        }
    }
}
