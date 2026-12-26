package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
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
 * 粒子消散删除的公共状态机（奖惩/记工/支出/计件项共用）：
 * 确认后 [start] 播放消散，播完 [finish] 才调用真删回调；
 * 消散中其它删除被忽略（[isBusy] 时 [start] 无效）；
 * 卡片中途离开列表（切筛选/日期/月份）由调用方 [commitIfMissing] 直接真删；
 * 离开页面时若正在消散，[rememberDissolveDelete] 的 onDispose 直接提交。
 */
class DissolveDeleteState<T> internal constructor(
    private val idOf: (T) -> String
) {
    var dissolving by mutableStateOf<T?>(null)
        private set

    internal var onDelete: (T) -> Unit = {}

    val isBusy: Boolean get() = dissolving != null

    fun isDissolving(item: T): Boolean =
        dissolving?.let { idOf(it) == idOf(item) } == true

    fun start(item: T) {
        if (dissolving == null) dissolving = item
    }

    fun finish(item: T) {
        val target = dissolving ?: return
        if (idOf(target) == idOf(item)) {
            dissolving = null
            onDelete(target)
        }
    }

    fun commitIfMissing(visibleIds: Collection<String>) {
        val target = dissolving ?: return
        if (idOf(target) !in visibleIds) {
            dissolving = null
            onDelete(target)
        }
    }

    internal fun commitOnDispose() {
        val target = dissolving ?: return
        dissolving = null
        onDelete(target)
    }
}

@Composable
fun <T> rememberDissolveDelete(
    idOf: (T) -> String,
    onDelete: (T) -> Unit
): DissolveDeleteState<T> {
    val state = remember { DissolveDeleteState(idOf) }
    SideEffect { state.onDelete = onDelete }
    DisposableEffect(state) {
        onDispose { state.commitOnDispose() }
    }
    return state
}

/**
 * 包裹一张卡片。[dissolving] 变 true 后播放消散+合拢动画，
 * 结束后回调 [onDissolveFinished]（调用方此时真正删除记录）。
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
