package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.LocalGlassPalette
import kotlin.math.roundToInt
import kotlin.random.Random

// 第一版粒子消散（用户确认的预览规格）：
// 卡片 clip 前沿右→左推进，粒子从卡片区域随机生成、向右上飘散带重力回落，
// 消散完高度合拢。帧时钟只在绘制/布局阶段读取，不触发重组。

private const val CLIP_SECONDS = 1.25f
private const val PARTICLE_PHASE_SECONDS = 1.55f
private const val PARTICLE_LIFE_SECONDS = 0.85f
private const val COLLAPSE_MILLIS = 450
private const val MAX_PARTICLES = 900

private class DissolveParticle(
    val x0: Float,
    val y0: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val delay: Float,
    val semantic: Boolean
)

/**
 * 包裹一张卡片。[dissolving] 变 true 后播放消散+合拢动画，
 * 结束后回调 [onDissolveFinished]（此时调用方再把卡片移出列表、进入待删状态）。
 * 动画期间内容被 clip 前沿裁切，按钮应由调用方禁用。
 */
@Composable
fun ParticleDissolveBox(
    dissolving: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onDissolveFinished: () -> Unit,
    content: @Composable () -> Unit
) {
    val glass = LocalGlassPalette.current
    val density = LocalDensity.current
    val neutralColor = if (glass.isDark) Color(0xFFE2E8F0) else Color(0xFF64748B)

    var cardSize by remember { mutableStateOf(IntSize.Zero) }
    // 帧时钟：只在 drawWithContent / Canvas 绘制阶段读取
    val timeSec = remember { mutableFloatStateOf(0f) }
    // 合拢进度：只在 layout 阶段读取
    val collapse = remember { Animatable(1f) }

    val particles = remember(dissolving, cardSize) {
        if (!dissolving || cardSize == IntSize.Zero) {
            emptyList()
        } else {
            val wDp = with(density) { cardSize.width.toDp().value }
            val hDp = with(density) { cardSize.height.toDp().value }
            val count = (wDp * hDp / 35f).toInt().coerceIn(300, MAX_PARTICLES)
            val pxPerDp = density.density
            List(count) {
                val xFrac = Random.nextFloat()
                DissolveParticle(
                    x0 = xFrac * cardSize.width,
                    y0 = Random.nextFloat() * cardSize.height,
                    vx = (30f + Random.nextFloat() * 90f) * pxPerDp,
                    vy = -(20f + Random.nextFloat() * 70f) * pxPerDp,
                    radius = (0.8f + Random.nextFloat() * 2.2f) * pxPerDp,
                    delay = (1f - xFrac) * 0.55f + Random.nextFloat() * 0.12f,
                    semantic = Random.nextFloat() < 0.72f
                )
            }
        }
    }

    LaunchedEffect(dissolving) {
        if (!dissolving) {
            timeSec.floatValue = 0f
            collapse.snapTo(1f)
            return@LaunchedEffect
        }
        timeSec.floatValue = 0f
        collapse.snapTo(1f)
        val start = withFrameMillis { it }
        var t = 0f
        while (t < PARTICLE_PHASE_SECONDS) {
            withFrameMillis { frame -> t = (frame - start) / 1000f }
            timeSec.floatValue = t
        }
        collapse.animateTo(
            targetValue = 0f,
            animationSpec = tween(COLLAPSE_MILLIS, easing = FastOutSlowInEasing)
        )
        onDissolveFinished()
    }

    Box(
        modifier = modifier
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                val h = (placeable.height * collapse.value).roundToInt()
                layout(placeable.width, h) { placeable.place(0, 0) }
            }
            .onSizeChanged { cardSize = it }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawWithContent {
                    if (dissolving) {
                        val front = (1f - timeSec.floatValue / CLIP_SECONDS * 1.15f)
                            .coerceIn(0f, 1f)
                        clipRect(right = size.width * front) { this@drawWithContent.drawContent() }
                    } else {
                        drawContent()
                    }
                }
        ) {
            content()
        }

        if (dissolving && cardSize != IntSize.Zero) {
            Canvas(
                modifier = Modifier
                    // 零尺寸占位：粒子层溢出卡片绘制，但不撑大列表项高度
                    .layout { measurable, _ ->
                        val w = cardSize.width + 20.dp.roundToPx()
                        val h = cardSize.height + 60.dp.roundToPx()
                        val placeable = measurable.measure(Constraints.fixed(w, h))
                        layout(0, 0) {
                            placeable.place(-10.dp.roundToPx(), -30.dp.roundToPx())
                        }
                    }
                    .zIndex(5f)
            ) {
                val t = timeSec.floatValue
                val ox = 10.dp.toPx()
                val oy = 30.dp.toPx()
                val gravity = 55f * density.density
                for (p in particles) {
                    val lt = t - p.delay
                    if (lt < 0f || lt > PARTICLE_LIFE_SECONDS) continue
                    val alpha = (1f - lt / PARTICLE_LIFE_SECONDS).coerceIn(0f, 1f)
                    drawCircle(
                        color = (if (p.semantic) accentColor else neutralColor)
                            .copy(alpha = alpha),
                        radius = p.radius,
                        center = Offset(
                            x = ox + p.x0 + p.vx * lt,
                            y = oy + p.y0 + p.vy * lt + gravity * lt * lt
                        )
                    )
                }
            }
        }
    }
}

/**
 * 「🗑 已删除 + 撤销」胶囊，撤销按钮带 [durationMillis] 倒计时条。
 * 颜色全部取自主题：胶囊 inverseSurface/inverseOnSurface，
 * 按钮 heroMid（黑白主题与胶囊同色，改用反色互换），四套主题×明暗自动适配。
 */
@Composable
fun UndoDeleteCapsule(
    visible: Boolean,
    durationMillis: Int = 5000,
    modifier: Modifier = Modifier,
    onUndo: () -> Unit
) {
    val glass = LocalGlassPalette.current
    val scheme = MaterialTheme.colorScheme
    val capsuleBg = scheme.inverseSurface
    val capsuleFg = scheme.inverseOnSurface
    val buttonBg: Color
    val buttonFg: Color
    if (glass.style == AppThemeStyle.MONO) {
        buttonBg = capsuleFg
        buttonFg = capsuleBg
    } else {
        buttonBg = glass.heroMid
        buttonFg = Color.White
    }

    // 倒计时进度：只在 graphicsLayer 阶段读取
    val progress = remember { Animatable(1f) }
    LaunchedEffect(visible) {
        if (visible) {
            progress.snapTo(1f)
            progress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis, easing = LinearEasing)
            )
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            initialOffsetY = { it / 2 }
        ) + scaleIn(initialScale = 0.9f),
        exit = fadeOut(tween(200)) + slideOutVertically(tween(200)) { it / 2 },
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .shadow(12.dp, RoundedCornerShape(50))
                .clip(RoundedCornerShape(50))
                .background(capsuleBg)
                .border(1.dp, glass.borderMid, RoundedCornerShape(50))
                .padding(start = 18.dp, end = 8.dp, top = 8.dp, bottom = 8.dp)
                .testTag("undo_delete_capsule")
        ) {
            Text(
                text = "🗑 已删除",
                style = MaterialTheme.typography.bodyMedium,
                color = capsuleFg
            )
            Spacer(Modifier.width(14.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(buttonBg)
                    .clickable { onUndo() }
                    .testTag("undo_delete_button")
            ) {
                Text(
                    text = "撤销",
                    style = MaterialTheme.typography.bodyMedium,
                    color = buttonFg,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(3.dp)
                        .graphicsLayer {
                            scaleX = progress.value
                            transformOrigin = TransformOrigin(0f, 0.5f)
                        }
                        .background(buttonFg.copy(alpha = 0.45f))
                )
            }
        }
    }
}
