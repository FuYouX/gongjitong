package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.GlassPalette
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.DayQuickInfo
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Holiday Calendar 日历：主题玻璃卡 + 顶部「活场景窗」（丝带光 / 圣诞雪 / 跨年烟花 / 春节灯笼），
 * 选中日期发光胶囊滑移，整卡色调随节假日变化。接真实记工数据（DayQuickInfo）。
 * 设计参考 uberdesigner holiday-calendar 提示词，Compose Canvas 手绘，无新依赖。
 *
 * 主题适配逻辑（四主题一致）：卡片/舞台/文字/网格/详情全部走 GlassPalette + ColorScheme；
 * 顶部场景窗用该主题的 Hero 气质做底（青蓝=青蓝渐变、深海=深海渐变、玻璃=浅/深蓝紫玻璃、
 * 黑白=黑 Hero），保证雪/烟花在任何主题下都可见，节假日再叠对应色调辉光。
 */

private enum class HolidayScene { AMBIENT, SNOW, FIREWORKS, LANTERN }

private data class HolidayInfo(
    val name: String,
    val scene: HolidayScene,
    val tint: Color,
    val dot: Color
)

private val AmbientTint = Color(70, 200, 215)
private val SnowTint = Color(140, 185, 255)
private val FireworkTint = Color(255, 176, 72)
private val LanternTint = Color(255, 84, 44)

/** 日历全部颜色：由当前主题调色板 + ColorScheme 派生，四主题 × 浅/深共用一套结构 */
private data class CalColors(
    val isDark: Boolean,
    val sheetBg: Color,
    val stageTop: Color,
    val stageMid: Color,
    val stageBottom: Color,
    val cardTop: Color,
    val cardBottom: Color,
    val cardBorder: Color,
    val sheen: Color,
    val text: Color,
    val muted: Color,
    val accent: Color,
    val ambientTint: Color,
    val sceneTop: Color,
    val sceneBottom: Color,
    val sceneContent: Color,
    val ribbonA: Color,
    val ribbonB: Color,
    val scenePlusBlend: Boolean,
    val snowColor: Color,
    val overlaySnowColor: Color,
    val stageGlowAlpha: Float,
    val edgeAlpha: Float,
    val pillStart: Color,
    val pillEnd: Color,
    val pillText: Color,
    val workDot: Color,
    val detailFill: Color,
    val detailBorder: Color,
    val buttonBg: Color,
    val buttonFg: Color
)

@Composable
private fun rememberCalColors(): CalColors {
    val palette = LocalGlassPalette.current
    val scheme = MaterialTheme.colorScheme
    return remember(palette, scheme) { calColors(palette, scheme) }
}

private fun calColors(palette: GlassPalette, scheme: androidx.compose.material3.ColorScheme): CalColors {
    val dark = palette.isDark
    // 场景窗底色 = 该主题 Hero 气质；玻璃浅色是唯一浅色窗，粒子改深色系
    val (sceneTop, sceneBottom, sceneContent) = when (palette.style) {
        AppThemeStyle.CYAN ->
            if (dark) Triple(Color(0xFF0B3B54), Color(0xFF172554), Color.White)
            else Triple(palette.heroStart, palette.heroEnd, Color.White)
        AppThemeStyle.DEEP_SEA ->
            Triple(palette.heroStart, palette.heroEnd, Color(0xFFE2E8F0))
        AppThemeStyle.GLASS ->
            if (dark) Triple(Color(0xFF172554), Color(0xFF2E1065), Color(0xFFE0F2FE))
            else Triple(Color(0xFFE0F2FE), Color(0xFFDDD6FE), Color(0xFF0C2D48))
        AppThemeStyle.MONO ->
            if (dark) Triple(Color(0xFF1C1C1C), Color(0xFF0A0A0A), Color(0xFFFAFAFA))
            else Triple(Color(0xFF262626), Color(0xFF171717), Color.White)
    }
    val lightScene = palette.style == AppThemeStyle.GLASS && !dark
    val (ribbonA, ribbonB) = when (palette.style) {
        AppThemeStyle.MONO -> Color.White to Color(0xFFA3A3A3)
        AppThemeStyle.GLASS ->
            if (dark) Color(0xFF22D3EE) to Color(0xFF8B5CF6)
            else Color(0xFF0891B2) to Color(0xFF7C3AED)
        AppThemeStyle.CYAN ->
            if (dark) Color(60, 230, 210) to Color(110, 120, 255)
            else Color.White to Color(0xFFA5F3FC)
        AppThemeStyle.DEEP_SEA -> Color(60, 230, 210) to Color(110, 120, 255)
    }
    val (pillStart, pillEnd, pillText) = when (palette.style) {
        AppThemeStyle.MONO ->
            if (dark) Triple(Color.White, Color(0xFFD4D4D4), Color(0xFF171717))
            else Triple(Color(0xFF404040), Color(0xFF171717), Color.White)
        AppThemeStyle.GLASS ->
            if (dark) Triple(Color(0xFF22D3EE), Color(0xFF2563EB), Color.White)
            else Triple(Color(0xFF06B6D4), Color(0xFF2563EB), Color.White)
        else -> Triple(Color(0xFF5EEAD4), Color(0xFF0F766E), Color.White)
    }
    return CalColors(
        isDark = dark,
        sheetBg = scheme.background,
        stageTop = palette.backdropTop,
        stageMid = palette.backdropMid,
        stageBottom = palette.backdropBottom,
        cardTop = palette.cardFillTop,
        cardBottom = palette.cardFillBottom,
        cardBorder = palette.borderMid,
        sheen = palette.topSheen,
        text = scheme.onSurface,
        muted = scheme.onSurfaceVariant,
        accent = scheme.primary,
        ambientTint = if (palette.style == AppThemeStyle.MONO) scheme.primary else AmbientTint,
        sceneTop = sceneTop,
        sceneBottom = sceneBottom,
        sceneContent = sceneContent,
        ribbonA = ribbonA,
        ribbonB = ribbonB,
        scenePlusBlend = !lightScene,
        snowColor = if (lightScene) Color(0xFF7FB2E8) else Color(240, 247, 255),
        overlaySnowColor = if (dark) Color(240, 247, 255) else Color(0xFF8FB8E8),
        stageGlowAlpha = when {
            palette.style == AppThemeStyle.MONO -> if (dark) 0.14f else 0.10f
            dark -> 0.30f
            palette.style == AppThemeStyle.GLASS -> 0.20f
            else -> 0.16f
        },
        edgeAlpha = if (dark) 0.30f else 0.22f,
        pillStart = pillStart,
        pillEnd = pillEnd,
        pillText = pillText,
        workDot = if (palette.style == AppThemeStyle.MONO) scheme.onSurfaceVariant else Color(0xFF2DD4BF),
        detailFill = palette.chipFill,
        detailBorder = palette.borderMid,
        buttonBg = scheme.primary,
        buttonFg = scheme.onPrimary
    )
}

/** 节假日圆点：浅色主题用加深版保证可见 */
private fun holidayDotColor(info: HolidayInfo, isDark: Boolean): Color =
    if (isDark) info.dot else when (info.scene) {
        HolidayScene.SNOW -> Color(0xFF4A90D9)
        HolidayScene.FIREWORKS -> Color(0xFFE8930C)
        HolidayScene.LANTERN -> Color(0xFFE64A24)
        HolidayScene.AMBIENT -> info.dot
    }

/** 春节（农历正月初一）日期映射，够用到 2028 年 */
private val SpringFestivalDates = setOf(
    Triple(2026, 2, 17),
    Triple(2027, 2, 6),
    Triple(2028, 1, 26)
)

private fun holidayInfo(year: Int, month: Int, day: Int): HolidayInfo? = when {
    month == 12 && day == 25 -> HolidayInfo("圣诞节", HolidayScene.SNOW, SnowTint, Color(0xFF9CC4FF))
    month == 12 && day == 31 -> HolidayInfo("跨年夜", HolidayScene.FIREWORKS, FireworkTint, Color(0xFFFFC060))
    month == 1 && day == 1 -> HolidayInfo("元旦", HolidayScene.FIREWORKS, FireworkTint, Color(0xFFFFC060))
    Triple(year, month, day) in SpringFestivalDates ->
        HolidayInfo("春节", HolidayScene.LANTERN, LanternTint, Color(0xFFFF6A45))
    else -> null
}

private val MonthAbbr = listOf(
    "JAN", "FEB", "MAR", "APR", "MAY", "JUN",
    "JUL", "AUG", "SEP", "OCT", "NOV", "DEC"
)
private val WeekdayAbbr = listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")

private fun dateString(year: Int, month: Int, day: Int): String =
    String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

private fun parseDate(dateStr: String): Triple<Int, Int, Int> {
    val p = dateStr.split("-")
    return if (p.size == 3) {
        Triple(p[0].toIntOrNull() ?: 2026, p[1].toIntOrNull() ?: 1, p[2].toIntOrNull() ?: 1)
    } else {
        val cal = Calendar.getInstance()
        Triple(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
    }
}

private fun holidayLabelSmall(year: Int, month: Int, day: Int): String {
    val cal = Calendar.getInstance().apply { set(year, month - 1, day) }
    val wd = WeekdayAbbr[cal.get(Calendar.DAY_OF_WEEK) - 1]
    return "$wd · $day ${MonthAbbr[month - 1]}"
}

/** 种子伪随机 [0,1)，保证粒子位置稳定 */
private fun rnd(n: Int): Float {
    val x = sin(n * 127.1 + 311.7) * 43758.5453
    return (x - kotlin.math.floor(x)).toFloat()
}

private fun clamp01(v: Float): Float = max(0f, min(1f, v))

// 粒子参数预计算：避免每帧对每个粒子重算种子随机（sin），帧内只做乘加
private class SnowFlake(val depth: Float, val x0: Float, val y0: Float, val sway: Float)
private val SnowFlakes = List(90) { i -> SnowFlake(rnd(i + 130), rnd(i), rnd(i + 50), rnd(i + 170)) }
private val SparkAngleJitter = FloatArray(6 * 36) { rnd((it / 36) * 31 + it % 36) }
private val SparkSpeed = FloatArray(6 * 36) { rnd((it / 36) * 53 + it % 36) }
private val LanternOrder = (0 until 11).sortedBy { rnd(it + 23) }
private val LanternDepth = FloatArray(11) { rnd(it + 23) }
private val LanternPhase = FloatArray(11) { rnd(it + 63) }
private val EmberPhase = FloatArray(24) { rnd(it + 330) }
private val EmberSpeed = FloatArray(24) { rnd(it + 300) }
private val EmberX = FloatArray(24) { rnd(it + 360) }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun HolidayCalendarSheet(
    initialDate: String,
    dailyQuickStats: Map<String, DayQuickInfo>,
    confirmButtonLabel: String = "查看当日数据",
    onDismiss: () -> Unit,
    onDateConfirmed: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val today = remember { todayDateString() }
    val (initYear, initMonth, _) = remember(initialDate) { parseDate(initialDate) }

    var displayYear by remember { mutableIntStateOf(initYear) }
    var displayMonth by remember { mutableIntStateOf(initMonth) } // 1-based
    var monthDirection by remember { mutableIntStateOf(1) }
    var focusedDate by remember { mutableStateOf(initialDate) }

    val (focusYear, focusMonth, focusDay) = parseDate(focusedDate)
    val focusedInDisplay = focusYear == displayYear && focusMonth == displayMonth
    val focusedHoliday = if (focusedInDisplay) holidayInfo(focusYear, focusMonth, focusDay) else null
    val scene = focusedHoliday?.scene ?: HolidayScene.AMBIENT
    val focusedStats = dailyQuickStats[focusedDate]
    val colors = rememberCalColors()
    // 系统字体放大时场景窗同步加高，避免大标题被窗底裁掉
    val fontScale = LocalDensity.current.fontScale
    val sceneExtra = ((fontScale - 1f).coerceAtLeast(0f) * 110f).dp

    val tint by animateColorAsState(
        targetValue = focusedHoliday?.tint ?: colors.ambientTint,
        animationSpec = tween(600),
        label = "calendarTint"
    )
    val snowAlpha by animateFloatAsState(
        targetValue = if (scene == HolidayScene.SNOW) 1f else 0f,
        animationSpec = tween(600),
        label = "snowAlpha"
    )
    val fireworkAlpha by animateFloatAsState(
        targetValue = if (scene == HolidayScene.FIREWORKS) 1f else 0f,
        animationSpec = tween(600),
        label = "fireworkAlpha"
    )
    val lanternAlpha by animateFloatAsState(
        targetValue = if (scene == HolidayScene.LANTERN) 1f else 0f,
        animationSpec = tween(600),
        label = "lanternAlpha"
    )

    // 帧时钟：只在 Canvas 绘制阶段读取，避免整页重组；离开页面自动停止
    val timeSec = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withFrameMillis { it }
        while (true) {
            withFrameMillis { frame -> timeSec.floatValue = (frame - start) / 1000f }
        }
    }

    fun moveMonth(delta: Int) {
        monthDirection = if (delta >= 0) 1 else -1
        var y = displayYear
        var m = displayMonth + delta
        while (m > 12) { m -= 12; y += 1 }
        while (m < 1) { m += 12; y -= 1 }
        displayYear = y
        displayMonth = m
    }

    fun pickDate(year: Int, month: Int, day: Int) {
        if (year != displayYear || month != displayMonth) {
            monthDirection = if (year * 12 + month > displayYear * 12 + displayMonth) 1 else -1
            displayYear = year
            displayMonth = month
        }
        focusedDate = dateString(year, month, day)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.sheetBg,
        contentColor = colors.text
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 主题舞台（backdrop 渐变）+ 背后彩色辉光
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(colors.stageTop, colors.stageMid, colors.stageBottom)
                        )
                    )
            ) {
                // 舞台辉光静态绘制（只随 tint 变化重绘），不跟帧时钟走，避免全屏大渐变每帧重绘
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawStageGlow(tint, colors.stageGlowAlpha)
                }

                Column(modifier = Modifier.padding(14.dp)) {
                    // 主题玻璃卡
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(32.dp))
                            .background(
                                Brush.verticalGradient(listOf(colors.cardTop, colors.cardBottom))
                            )
                            .border(1.dp, colors.cardBorder, RoundedCornerShape(32.dp))
                    ) {
                        // 顶部活场景窗：主题 Hero 气质底 + 丝带/雪/烟花/灯笼
                        SceneWindow(
                            colors = colors,
                            tint = tint,
                            sceneExtra = sceneExtra,
                            snowAlpha = snowAlpha,
                            fireworkAlpha = fireworkAlpha,
                            lanternAlpha = lanternAlpha,
                            timeProvider = { timeSec.floatValue },
                            modifier = Modifier.align(Alignment.TopCenter)
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp)
                        ) {
                            // 顶部：今天 + 切月玻璃圆钮
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(17.dp))
                                        .background(colors.sceneContent.copy(alpha = 0.14f))
                                        .border(
                                            1.dp,
                                            colors.sceneContent.copy(alpha = 0.22f),
                                            RoundedCornerShape(17.dp)
                                        )
                                        .clickable(role = Role.Button) {
                                            val (ty, tm, td) = parseDate(today)
                                            pickDate(ty, tm, td)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                        .testTag("calendar_today_button")
                                ) {
                                    Text(
                                        text = "今天",
                                        color = colors.sceneContent,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                GlassNavButton(
                                    colors = colors,
                                    isNext = false,
                                    contentDescription = "上个月",
                                    testTag = "calendar_prev_month",
                                    onClick = { moveMonth(-1) }
                                )
                                Spacer(Modifier.width(8.dp))
                                GlassNavButton(
                                    colors = colors,
                                    isNext = true,
                                    contentDescription = "下个月",
                                    testTag = "calendar_next_month",
                                    onClick = { moveMonth(1) }
                                )
                            }

                            Spacer(Modifier.height(24.dp))

                            // 标签：等宽小字 + 大标题，模糊过渡
                            val labelSmall: String
                            val labelTitle: String
                            when {
                                focusedHoliday != null -> {
                                    labelSmall = holidayLabelSmall(focusYear, focusMonth, focusDay)
                                    labelTitle = focusedHoliday.name
                                }
                                focusedInDisplay -> {
                                    labelSmall = "$focusYear · ${focusMonth}月${focusDay}日"
                                    labelTitle = if ((focusedStats?.logCount ?: 0) > 0) "已记工" else "休息日"
                                }
                                else -> {
                                    labelSmall = "$displayYear"
                                    labelTitle = "${displayMonth}月"
                                }
                            }
                            CalendarLabel(small = labelSmall, title = labelTitle, colors = colors)

                            Spacer(Modifier.height(20.dp + sceneExtra))

                            // 星期行 MON-SUN
                            Row(modifier = Modifier.fillMaxWidth()) {
                                listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN").forEach { wd ->
                                    Text(
                                        text = wd,
                                        fontFamily = MonoFontFamily,
                                        fontSize = 10.sp,
                                        letterSpacing = 1.sp,
                                        color = colors.muted.copy(alpha = 0.75f),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Spacer(Modifier.height(4.dp))

                            // 月历网格 + 选中胶囊
                            CalendarGridWithPill(
                                displayYear = displayYear,
                                displayMonth = displayMonth,
                                direction = monthDirection,
                                focusedDate = focusedDate,
                                focusedInDisplay = focusedInDisplay,
                                focusDay = focusDay,
                                focusedHoliday = focusedHoliday,
                                today = today,
                                dailyQuickStats = dailyQuickStats,
                                tint = tint,
                                colors = colors,
                                onPick = ::pickDate
                            )

                            Spacer(Modifier.height(12.dp))

                            // 详情条：件数 / 工时 / 预计工钱（真实数据）
                            CalendarDetailStrip(stats = focusedStats, colors = colors)
                        }

                        // 整卡淡雪层（浅色主题用冰蓝雪，保证可见）
                        if (snowAlpha > 0.01f) {
                            Canvas(modifier = Modifier.matchParentSize()) {
                                drawSnow(
                                    timeSec.floatValue, snowAlpha, count = 30,
                                    overlay = true, colors = colors
                                )
                            }
                        }

                        // 玻璃边缘辉光
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawRoundRect(
                                color = tint.copy(alpha = colors.edgeAlpha),
                                cornerRadius = CornerRadius(32.dp.toPx()),
                                style = Stroke(width = 1.dp.toPx())
                            )
                            drawLine(
                                color = colors.sheen,
                                start = Offset(32.dp.toPx(), 0.5.dp.toPx()),
                                end = Offset(size.width - 32.dp.toPx(), 0.5.dp.toPx()),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // 图例
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegendDot(colors.workDot, "记工", colors.muted)
                        Spacer(Modifier.width(12.dp))
                        LegendDot(Color(0xFFEF4444), "支出", colors.muted)
                        Spacer(Modifier.width(12.dp))
                        LegendDot(Color(0xFFF59E0B), "奖惩", colors.muted)
                        Spacer(Modifier.width(12.dp))
                        LegendDot(if (colors.isDark) Color(0xFFFFC060) else Color(0xFFE8930C), "节假日", colors.muted)
                        Spacer(Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .border(1.2.dp, colors.accent, CircleShape)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "今日",
                            color = colors.muted,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }
            }

            Button(
                onClick = { onDateConfirmed(focusedDate) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (focusedHoliday != null) tint else colors.buttonBg,
                    contentColor = if (focusedHoliday != null) {
                        if (tint.luminance() > 0.55f) Color(0xFF1A1206) else Color.White
                    } else {
                        colors.buttonFg
                    }
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("confirm_pick_date_button")
            ) {
                Text(confirmButtonLabel, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}



/**
 * 月份选择器：与 Holiday Calendar 同风格（主题舞台 + 玻璃卡 + 顶部活场景窗），
 * 年份切换 + 12 个月网格，点选月份直接回调 "yyyy-MM" 并由调用方关闭。
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun HolidayMonthPickerSheet(
    selectedMonthKey: String,
    onDismiss: () -> Unit,
    onMonthConfirmed: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colors = rememberCalColors()
    val fontScale = LocalDensity.current.fontScale
    val sceneExtra = ((fontScale - 1f).coerceAtLeast(0f) * 110f).dp

    val selParts = selectedMonthKey.split("-")
    val selectedYear = selParts.getOrNull(0)?.toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
    val selectedMonth = (selParts.getOrNull(1)?.toIntOrNull() ?: 1).coerceIn(1, 12)
    val now = remember { Calendar.getInstance() }
    val currentYear = now.get(Calendar.YEAR)
    val currentMonth = now.get(Calendar.MONTH) + 1

    var displayYear by remember { mutableIntStateOf(selectedYear) }

    // 帧时钟：只在 Canvas 绘制阶段读取
    val timeSec = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withFrameMillis { it }
        while (true) {
            withFrameMillis { frame -> timeSec.floatValue = (frame - start) / 1000f }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.sheetBg,
        contentColor = colors.text
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .padding(bottom = 26.dp)
                .testTag("month_picker"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(colors.stageTop, colors.stageMid, colors.stageBottom)
                        )
                    )
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawStageGlow(colors.ambientTint, colors.stageGlowAlpha)
                }

                Column(modifier = Modifier.padding(14.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(32.dp))
                            .background(
                                Brush.verticalGradient(listOf(colors.cardTop, colors.cardBottom))
                            )
                            .border(1.dp, colors.cardBorder, RoundedCornerShape(32.dp))
                    ) {
                        SceneWindow(
                            colors = colors,
                            tint = colors.ambientTint,
                            sceneExtra = sceneExtra,
                            snowAlpha = 0f,
                            fireworkAlpha = 0f,
                            lanternAlpha = 0f,
                            timeProvider = { timeSec.floatValue },
                            modifier = Modifier.align(Alignment.TopCenter)
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp)
                        ) {
                            // 顶部：本月 + 切年玻璃圆钮（与日历「今天 + 切月」同位）
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(17.dp))
                                        .background(colors.sceneContent.copy(alpha = 0.14f))
                                        .border(
                                            1.dp,
                                            colors.sceneContent.copy(alpha = 0.22f),
                                            RoundedCornerShape(17.dp)
                                        )
                                        .clickable(role = Role.Button) {
                                            // 跳到实时时间的本月份：直接确认当前年月并关闭
                                            val nowCal = Calendar.getInstance()
                                            onMonthConfirmed(
                                                String.format(
                                                    Locale.US,
                                                    "%04d-%02d",
                                                    nowCal.get(Calendar.YEAR),
                                                    nowCal.get(Calendar.MONTH) + 1
                                                )
                                            )
                                        }
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                        .testTag("month_picker_this_month")
                                ) {
                                    Text(
                                        text = "本月",
                                        color = colors.sceneContent,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                GlassNavButton(
                                    colors = colors,
                                    isNext = false,
                                    contentDescription = "上一年",
                                    testTag = "month_picker_prev_year",
                                    onClick = { displayYear -= 1 }
                                )
                                Spacer(Modifier.width(8.dp))
                                GlassNavButton(
                                    colors = colors,
                                    isNext = true,
                                    contentDescription = "下一年",
                                    testTag = "month_picker_next_year",
                                    onClick = { displayYear += 1 }
                                )
                            }

                            Spacer(Modifier.height(24.dp))

                            if (displayYear == selectedYear) {
                                CalendarLabel(
                                    small = "$selectedYear · ${MonthAbbr[selectedMonth - 1]}",
                                    title = "${selectedMonth}月",
                                    colors = colors
                                )
                            } else {
                                CalendarLabel(
                                    small = "SELECT MONTH",
                                    title = "${displayYear}年",
                                    colors = colors
                                )
                            }

                            Spacer(Modifier.height(20.dp + sceneExtra))

                            // 12 个月网格：4 列 × 3 行，选中月发光胶囊（同日历选中胶囊配色）
                            AnimatedContent(
                                targetState = displayYear,
                                transitionSpec = {
                                    val dir = if (targetState >= initialState) 1 else -1
                                    (slideInHorizontally(tween(320)) { it / 6 * dir } +
                                        fadeIn(tween(320))) togetherWith
                                        (slideOutHorizontally(tween(320)) { -it / 6 * dir } +
                                            fadeOut(tween(200)))
                                },
                                label = "monthPickerYear"
                            ) { year ->
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    for (row in 0 until 3) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            for (col in 0 until 4) {
                                                val month = row * 4 + col + 1
                                                val isSelected =
                                                    year == selectedYear && month == selectedMonth
                                                val isCurrent =
                                                    year == currentYear && month == currentMonth
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(56.dp)
                                                        .then(
                                                            if (isSelected) {
                                                                Modifier.shadow(
                                                                    elevation = 8.dp,
                                                                    shape = RoundedCornerShape(16.dp),
                                                                    ambientColor = colors.pillEnd,
                                                                    spotColor = colors.pillEnd
                                                                )
                                                            } else {
                                                                Modifier
                                                            }
                                                        )
                                                        .clip(RoundedCornerShape(16.dp))
                                                        .background(
                                                            if (isSelected) {
                                                                Brush.horizontalGradient(
                                                                    listOf(
                                                                        colors.pillStart,
                                                                        colors.pillEnd
                                                                    )
                                                                )
                                                            } else {
                                                                Brush.horizontalGradient(
                                                                    listOf(
                                                                        colors.detailFill,
                                                                        colors.detailFill
                                                                    )
                                                                )
                                                            }
                                                        )
                                                        .border(
                                                            1.dp,
                                                            if (isSelected) {
                                                                Color.Transparent
                                                            } else {
                                                                colors.detailBorder
                                                            },
                                                            RoundedCornerShape(16.dp)
                                                        )
                                                        .clickable(role = Role.Button) {
                                                            onMonthConfirmed(
                                                                String.format(
                                                                    Locale.US,
                                                                    "%04d-%02d",
                                                                    year,
                                                                    month
                                                                )
                                                            )
                                                        }
                                                        .testTag(
                                                            String.format(
                                                                Locale.US,
                                                                "month_option_%04d_%02d",
                                                                year,
                                                                month
                                                            )
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        Text(
                                                            text = "${month}月",
                                                            fontSize = 16.sp,
                                                            lineHeight = 20.sp,
                                                            fontWeight = if (isSelected) {
                                                                FontWeight.Bold
                                                            } else {
                                                                FontWeight.Medium
                                                            },
                                                            color = if (isSelected) {
                                                                colors.pillText
                                                            } else {
                                                                colors.text
                                                            },
                                                            maxLines = 1
                                                        )
                                                        Spacer(Modifier.height(3.dp))
                                                        // 本月标记点（占位保持各格等高）
                                                        Box(
                                                            modifier = Modifier
                                                                .size(5.dp)
                                                                .clip(CircleShape)
                                                                .background(
                                                                    when {
                                                                        !isCurrent -> Color.Transparent
                                                                        isSelected -> colors.pillText
                                                                        else -> colors.workDot
                                                                    }
                                                                )
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(colors.workDot)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "本月 · 点选月份直接切换",
                                    color = colors.muted,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        }

                        // 玻璃边缘辉光（同日历）
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawRoundRect(
                                color = colors.ambientTint.copy(alpha = colors.edgeAlpha),
                                cornerRadius = CornerRadius(32.dp.toPx()),
                                style = Stroke(width = 1.dp.toPx())
                            )
                            drawLine(
                                color = colors.sheen,
                                start = Offset(32.dp.toPx(), 0.5.dp.toPx()),
                                end = Offset(size.width - 32.dp.toPx(), 0.5.dp.toPx()),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                    }
                }
            }
        }
    }
}

/** 顶部活场景窗（日历与月份选择器共用）：主题 Hero 气质底 + 丝带/雪/烟花/灯笼 */
@Composable
private fun SceneWindow(
    colors: CalColors,
    tint: Color,
    sceneExtra: androidx.compose.ui.unit.Dp,
    snowAlpha: Float,
    fireworkAlpha: Float,
    lanternAlpha: Float,
    timeProvider: () -> Float,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(158.dp + sceneExtra)
    ) {
        val inset = 10.dp.toPx()
        val winH = (138.dp + sceneExtra).toPx()
        val radius = 24.dp.toPx()
        val windowPath = Path().apply {
            addRoundRect(
                RoundRect(
                    left = inset,
                    top = inset,
                    right = size.width - inset,
                    bottom = inset + winH,
                    cornerRadius = CornerRadius(radius)
                )
            )
        }
        clipPath(windowPath) {
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(colors.sceneTop, colors.sceneBottom),
                    startY = inset,
                    endY = inset + winH
                )
            )
            glow(
                center = Offset(size.width * 0.5f, inset),
                radius = size.width * 0.55f,
                color = tint,
                alpha = 0.28f,
                blendMode = if (colors.scenePlusBlend) {
                    BlendMode.Plus
                } else {
                    BlendMode.SrcOver
                }
            )
            val t = timeProvider()
            val effect = maxOf(snowAlpha, fireworkAlpha, lanternAlpha)
            drawAmbientRibbons(t, 1f - 0.9f * effect, colors)
            if (snowAlpha > 0.01f) {
                drawSnow(t, snowAlpha, count = 64, overlay = false, colors = colors)
            }
            if (fireworkAlpha > 0.01f) drawFireworks(t, fireworkAlpha, colors)
            if (lanternAlpha > 0.01f) drawLanterns(t, lanternAlpha, colors)
        }
        drawRoundRect(
            color = tint.copy(alpha = colors.edgeAlpha),
            topLeft = Offset(inset, inset),
            size = Size(size.width - inset * 2, winH),
            cornerRadius = CornerRadius(radius),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

private fun Color.luminance(): Float = 0.299f * red + 0.587f * green + 0.114f * blue

@Composable
private fun GlassNavButton(
    colors: CalColors,
    isNext: Boolean,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(colors.sceneContent.copy(alpha = 0.14f))
            .border(1.dp, colors.sceneContent.copy(alpha = 0.22f), CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isNext) {
                Icons.AutoMirrored.Filled.KeyboardArrowRight
            } else {
                Icons.AutoMirrored.Filled.KeyboardArrowLeft
            },
            contentDescription = contentDescription,
            tint = colors.sceneContent,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun CalendarLabel(small: String, title: String, colors: CalColors) {
    val anim = remember { Animatable(1f) }
    LaunchedEffect(small, title) {
        anim.snapTo(0f)
        anim.animateTo(1f, tween(450))
    }
    // 动画值只在 graphicsLayer 阶段读取，不触发重组；不用 blur（低端机昂贵），只淡入+位移
    Column(
        modifier = Modifier.graphicsLayer {
            val a = anim.value
            alpha = a
            translationY = (1f - a) * 10.dp.toPx()
        }
    ) {
        Text(
            text = small,
            fontFamily = MonoFontFamily,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            letterSpacing = 1.sp,
            color = colors.sceneContent.copy(alpha = 0.65f),
            maxLines = 1
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = title,
            fontSize = 29.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = (-0.5).sp,
            color = colors.sceneContent,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun CalendarGridWithPill(
    displayYear: Int,
    displayMonth: Int,
    direction: Int,
    focusedDate: String,
    focusedInDisplay: Boolean,
    focusDay: Int,
    focusedHoliday: HolidayInfo?,
    today: String,
    dailyQuickStats: Map<String, DayQuickInfo>,
    tint: Color,
    colors: CalColors,
    onPick: (Int, Int, Int) -> Unit
) {
    var gridSize by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current
    val cellHeightPx = with(density) { 46.dp.toPx() }
    val pillSizePx = with(density) { 40.dp.toPx() }

    val firstOffset = remember(displayYear, displayMonth) {
        val cal = Calendar.getInstance().apply { set(displayYear, displayMonth - 1, 1) }
        // 周一开头：周日=1..周六=7 -> 周一=0..周日=6
        (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
    }

    val pillTarget = remember(gridSize, firstOffset, focusDay, focusedInDisplay) {
        if (gridSize.width == 0 || !focusedInDisplay) {
            IntOffset(0, 0)
        } else {
            val index = firstOffset + focusDay - 1
            val col = index % 7
            val row = index / 7
            val cellW = gridSize.width / 7f
            IntOffset(
                (col * cellW + cellW / 2f - pillSizePx / 2f).roundToInt(),
                (row * cellHeightPx + cellHeightPx / 2f - pillSizePx / 2f).roundToInt()
            )
        }
    }
    val pillOffset by animateIntOffsetAsState(
        targetValue = pillTarget,
        animationSpec = tween(500),
        label = "calendarPill"
    )
    val pillAlpha by animateFloatAsState(
        targetValue = if (focusedInDisplay) 1f else 0f,
        animationSpec = tween(300),
        label = "calendarPillAlpha"
    )
    val pillBrush = remember(focusedHoliday, colors) {
        if (focusedHoliday != null) {
            val c = focusedHoliday.tint
            Brush.linearGradient(
                listOf(
                    Color(
                        min(255, (c.red * 255).toInt() + 60),
                        min(255, (c.green * 255).toInt() + 60),
                        min(255, (c.blue * 255).toInt() + 60)
                    ),
                    Color(
                        (c.red * 255 * 0.65f).toInt(),
                        (c.green * 255 * 0.65f).toInt(),
                        (c.blue * 255 * 0.65f).toInt()
                    )
                )
            )
        } else {
            Brush.linearGradient(listOf(colors.pillStart, colors.pillEnd))
        }
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        // 选中胶囊（在数字之下）
        Box(
            modifier = Modifier
                .offset { pillOffset }
                .size(40.dp)
                .graphicsLayer(alpha = pillAlpha)
                .shadow(
                    elevation = 8.dp,
                    shape = CircleShape,
                    ambientColor = tint,
                    spotColor = tint
                )
                .clip(CircleShape)
                .background(pillBrush)
                .border(1.dp, colors.pillText.copy(alpha = 0.35f), CircleShape)
        )

        AnimatedContent(
            targetState = displayYear * 12 + displayMonth,
            transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(200)) },
            label = "calendarMonth",
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { gridSize = it }
        ) { monthKey ->
            val year = (monthKey - 1) / 12
            val month = monthKey - year * 12
            CalendarMonthGrid(
                colors = colors,
                selectedTextColor = when {
                    focusedHoliday == null -> colors.pillText
                    focusedHoliday.tint.luminance() > 0.55f -> Color(0xFF1A1206)
                    else -> Color.White
                },
                year = year,
                month = month,
                direction = direction,
                focusedDate = focusedDate,
                today = today,
                dailyQuickStats = dailyQuickStats,
                onPick = onPick
            )
        }
    }
}

@Composable
private fun CalendarMonthGrid(
    colors: CalColors,
    selectedTextColor: Color,
    year: Int,
    month: Int,
    direction: Int,
    focusedDate: String,
    today: String,
    dailyQuickStats: Map<String, DayQuickInfo>,
    onPick: (Int, Int, Int) -> Unit
) {
    val cal = remember(year, month) {
        Calendar.getInstance().apply { set(year, month - 1, 1) }
    }
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstOffset = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
    val rows = (firstOffset + daysInMonth + 6) / 7
    val prevCal = remember(year, month) {
        Calendar.getInstance().apply {
            set(year, month - 1, 1)
            add(Calendar.MONTH, -1)
        }
    }
    val prevDays = prevCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val prevYear = prevCal.get(Calendar.YEAR)
    val prevMonth = prevCal.get(Calendar.MONTH) + 1
    val nextCal = remember(year, month) {
        Calendar.getInstance().apply {
            set(year, month - 1, 1)
            add(Calendar.MONTH, 1)
        }
    }
    val nextYear = nextCal.get(Calendar.YEAR)
    val nextMonth = nextCal.get(Calendar.MONTH) + 1

    // 全网格共用一个入场动画（按列延迟在 layer 阶段算），避免 42 个格子各跑一个动画
    val enter = remember(year, month) { Animatable(0f) }
    LaunchedEffect(year, month) {
        enter.snapTo(0f)
        enter.animateTo(1f, tween(560))
    }
    Column {
        for (row in 0 until rows) {
            Row(modifier = Modifier.fillMaxWidth()) {
                for (col in 0 until 7) {
                    val index = row * 7 + col
                    val dayNum = index - firstOffset + 1
                    val cellYear: Int
                    val cellMonth: Int
                    val cellDay: Int
                    val inMonth: Boolean
                    when {
                        dayNum < 1 -> {
                            cellYear = prevYear; cellMonth = prevMonth
                            cellDay = prevDays + dayNum; inMonth = false
                        }
                        dayNum > daysInMonth -> {
                            cellYear = nextYear; cellMonth = nextMonth
                            cellDay = dayNum - daysInMonth; inMonth = false
                        }
                        else -> {
                            cellYear = year; cellMonth = month
                            cellDay = dayNum; inMonth = true
                        }
                    }
                    CalendarDayCell(
                        colors = colors,
                        selectedTextColor = selectedTextColor,
                        year = cellYear,
                        month = cellMonth,
                        day = cellDay,
                        inMonth = inMonth,
                        column = col,
                        direction = direction,
                        enterProgress = { enter.value },
                        isSelected = dateString(cellYear, cellMonth, cellDay) == focusedDate,
                        isToday = dateString(cellYear, cellMonth, cellDay) == today,
                        info = dailyQuickStats[dateString(cellYear, cellMonth, cellDay)],
                        modifier = Modifier.weight(1f),
                        onPick = onPick
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    colors: CalColors,
    selectedTextColor: Color,
    year: Int,
    month: Int,
    day: Int,
    inMonth: Boolean,
    column: Int,
    direction: Int,
    enterProgress: () -> Float,
    isSelected: Boolean,
    isToday: Boolean,
    info: DayQuickInfo?,
    modifier: Modifier = Modifier,
    onPick: (Int, Int, Int) -> Unit
) {
    val holiday = if (inMonth) holidayInfo(year, month, day) else null
    val hasWork = (info?.logCount ?: 0) > 0
    val hasExpense = (info?.expenseCount ?: 0) > 0
    val hasAdj = (info?.adjustmentCount ?: 0) > 0
    val cellDate = dateString(year, month, day)

    Box(
        modifier = modifier
            .height(46.dp)
            .graphicsLayer {
                // 按列 stagger：列越靠右越晚入场，只在 layer 阶段读动画值
                val p = clamp01((enterProgress() - column * 0.055f) / 0.67f)
                alpha = p
                translationX = direction * (1f - p) * 24.dp.toPx()
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, color = colors.accent),
                role = Role.Button,
                onClick = { onPick(year, month, day) }
            )
            .testTag("calendar_day_$cellDate"),
        contentAlignment = Alignment.Center
    ) {
        if (isToday && !isSelected) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .border(1.2.dp, colors.accent, CircleShape)
            )
        }
        Text(
            text = day.toString(),
            fontFamily = MonoFontFamily,
            fontSize = 16.sp,
            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
            color = when {
                !inMonth -> colors.muted.copy(alpha = 0.45f)
                isSelected -> selectedTextColor
                else -> colors.text
            },
            maxLines = 1,
            modifier = Modifier.offset(y = (-4).dp)
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 5.dp)
                .height(5.dp)
        ) {
            if (holiday != null && !isSelected) {
                Dot(holidayDotColor(holiday, colors.isDark))
            }
            if (hasWork) {
                Dot(if (isSelected) selectedTextColor else colors.workDot)
            }
            if (hasExpense) {
                Dot(if (isSelected) selectedTextColor.copy(alpha = 0.85f) else Color(0xFFEF4444))
            }
            if (hasAdj) {
                Dot(if (isSelected) selectedTextColor.copy(alpha = 0.7f) else Color(0xFFF59E0B))
            }
        }
    }
}

@Composable
private fun Dot(color: Color) {
    Box(
        modifier = Modifier
            .size(4.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
private fun LegendDot(color: Color, label: String, textColor: Color) {
    Box(
        modifier = Modifier
            .size(7.dp)
            .clip(CircleShape)
            .background(color)
    )
    Spacer(Modifier.width(4.dp))
    Text(
        text = label,
        color = textColor,
        fontSize = 11.sp,
        maxLines = 1
    )
}

@Composable
private fun CalendarDetailStrip(stats: DayQuickInfo?, colors: CalColors) {
    val hasRecord = stats != null &&
        (stats.logCount > 0 || stats.expenseCount > 0 || stats.adjustmentCount > 0)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.detailFill)
            .border(1.dp, colors.detailBorder, RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DetailValue(
                value = if (hasRecord) String.format(Locale.US, "%,d", stats?.qualifiedPieces ?: 0L) else "—",
                label = "件数",
                modifier = Modifier.weight(1f),
                colors = colors
            )
            DetailValue(
                value = if (hasRecord) formatHoursCal(stats?.totalHours ?: 0.0) else "—",
                label = "工时",
                modifier = Modifier.weight(1f),
                colors = colors
            )
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (hasRecord) {
                        val earnings = stats?.totalEarnings ?: 0.0
                        AnimatedMoneyText(
                            amount = earnings,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = MonoFontFamily,
                                // 长金额自动缩小字号，完整显示不截断
                                fontSize = adaptiveValueFontSize(formatMoney(earnings))
                            ),
                            color = colors.text
                        )
                    } else {
                        Text(
                            text = "休息",
                            fontFamily = MonoFontFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.text.copy(alpha = 0.7f),
                            maxLines = 1
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "预计工钱",
                        fontSize = 11.sp,
                        color = colors.muted,
                        maxLines = 1
                    )
                }
            }
        }
        if (stats != null && (stats.expenseCount > 0 || stats.adjustmentCount > 0)) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = buildString {
                    if (stats.expenseCount > 0) append("支出 ${formatMoney(stats.expenseTotal)}")
                    if (stats.adjustmentCount > 0) {
                        if (isNotEmpty()) append(" · ")
                        append("奖惩 ${stats.adjustmentCount}笔")
                    }
                    append(" · 当日剩余 ${formatSignedMoney(stats.netRemaining)}")
                },
                fontSize = 11.sp,
                color = colors.muted,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun DetailValue(value: String, label: String, modifier: Modifier = Modifier, colors: CalColors) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(
            text = value,
            fontFamily = MonoFontFamily,
            fontSize = adaptiveValueFontSize(value),
            lineHeight = 22.sp,
            fontWeight = FontWeight.Bold,
            color = colors.text,
            maxLines = 1,
            softWrap = false
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = colors.muted,
            maxLines = 1
        )
    }
}

/** 详情条数值字号：越长越小，保证完整显示不省略 */
private fun adaptiveValueFontSize(text: String) = when {
    text.length <= 7 -> 17.sp
    text.length <= 9 -> 15.sp
    text.length <= 11 -> 13.sp
    else -> 11.5.sp
}

private fun formatHoursCal(hours: Double): String =
    if (hours % 1.0 == 0.0) "${hours.toInt()}h" else String.format(Locale.US, "%.1fh", hours)

// ---------------------------------------------------------------------------
// Canvas 场景绘制（纯函数 of t，种子随机）
// ---------------------------------------------------------------------------

private fun DrawScope.glow(
    center: Offset,
    radius: Float,
    color: Color,
    alpha: Float,
    blendMode: BlendMode = BlendMode.SrcOver
) {
    if (alpha <= 0.003f || radius <= 0f) return
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = clamp01(alpha)), color.copy(alpha = 0f)),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center,
        blendMode = blendMode
    )
}

private fun lerpColor(a: Color, b: Color, t: Float): Color = Color(
    red = a.red + (b.red - a.red) * t,
    green = a.green + (b.green - a.green) * t,
    blue = a.blue + (b.blue - a.blue) * t,
    alpha = a.alpha + (b.alpha - a.alpha) * t
)

private fun DrawScope.drawStageGlow(tint: Color, alphaScale: Float) {
    val w = size.width
    val h = size.height
    glow(
        center = Offset(w * 0.35f, h * 0.30f),
        radius = w * 0.75f,
        color = tint,
        alpha = alphaScale
    )
    glow(
        center = Offset(w * 0.78f, h * 0.86f),
        radius = w * 0.65f,
        color = Color(
            (tint.red * 0.5f + 30f / 255f).coerceAtMost(1f),
            (tint.green * 0.5f + 35f / 255f).coerceAtMost(1f),
            (tint.blue * 0.5f + 80f / 255f).coerceAtMost(1f)
        ),
        alpha = alphaScale * 0.73f
    )
    glow(
        center = Offset(w * 0.5f, h * 0.12f),
        radius = w * 0.45f,
        color = tint,
        alpha = alphaScale * 0.53f
    )
}

private fun DrawScope.drawAmbientRibbons(t: Float, alpha: Float, colors: CalColors) {
    if (alpha < 0.01f) return
    val w = size.width
    val h = size.height
    val blend = if (colors.scenePlusBlend) BlendMode.Plus else BlendMode.SrcOver
    glow(Offset(w * 0.55f, h * 0.12f), w * 0.55f, colors.ribbonA, 0.22f * alpha, blend)
    glow(Offset(w * 0.86f, h * 0.24f), w * 0.42f, colors.ribbonB, 0.16f * alpha, blend)
    for (k in 0 until 22) {
        val u = k / 21f
        val baseAlpha = (0.07f + 0.13f * sin(PI.toFloat() * u)) * alpha
        val color = lerpColor(colors.ribbonA, colors.ribbonB, u)
            .copy(alpha = clamp01(if (colors.scenePlusBlend) baseAlpha else baseAlpha * 2.2f))
        val path = Path()
        val steps = 18
        for (s in 0..steps) {
            val xn = -0.04f + 1.08f * s / steps
            val x = xn * w
            val y = h * (
                0.30f +
                    0.12f * u * sin(xn * 6f + t * 0.5f + 1f) +
                    0.09f * sin(xn * 9f - t * 0.7f + u * 2.2f) +
                    0.05f * sin(xn * 21f + t * 1.1f + u * 4f)
                )
            if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 1.5.dp.toPx()),
            blendMode = blend
        )
    }
}

private fun DrawScope.drawSnow(t: Float, alpha: Float, count: Int, overlay: Boolean, colors: CalColors) {
    if (alpha < 0.01f) return
    val w = size.width
    val h = size.height
    val alphaScale = if (overlay) 0.5f else 1f
    val blend = if (colors.scenePlusBlend || (overlay && colors.isDark)) BlendMode.Plus else BlendMode.SrcOver
    if (!overlay) {
        glow(Offset(w * 0.75f, h * 0.08f), w * 0.5f, Color(120, 160, 255), 0.30f * alpha, blend)
        glow(Offset(w * 0.25f, h * 0.04f), w * 0.42f, Color(200, 225, 255), 0.18f * alpha, blend)
    }
    for (i in 0 until count) {
        val flake = SnowFlakes[i]
        val depth = flake.depth
        val speed = (30f + depth * 55f) * (0.6f + depth * 0.8f)
        val y = ((flake.y0 * h + t * speed) % (h + 30f)) - 15f
        val x = ((flake.x0 * w + sin(t * (0.6f + flake.sway) + i) * (8f + depth * 14f) + t * 6f) % (w + 30f)) - 15f
        if (depth > 0.93f && !overlay) {
            glow(Offset(x, y), (6f + depth * 4f) * 2.2f, colors.snowColor, 0.16f * alpha * alphaScale, blend)
        } else {
            drawCircle(
                color = (if (overlay) colors.overlaySnowColor else colors.snowColor)
                    .copy(alpha = clamp01((0.35f + depth * 0.6f) * alpha * alphaScale)),
                radius = 1.2f + depth * 2.4f,
                center = Offset(x, y)
            )
        }
    }
}

private fun DrawScope.drawFireworks(t: Float, alpha: Float, colors: CalColors) {
    if (alpha < 0.01f) return
    val w = size.width
    val h = size.height
    val palette = listOf(
        Color(255, 196, 92), Color(255, 110, 150), Color(110, 220, 255),
        Color(255, 244, 220), Color(190, 150, 255), Color(255, 150, 70)
    )
    val burstX = listOf(0.72f, 0.30f, 0.52f, 0.14f, 0.86f, 0.42f)
    val blend = if (colors.scenePlusBlend) BlendMode.Plus else BlendMode.SrcOver
    glow(Offset(w * 0.5f, h * 0.92f), w * 0.6f, Color(60, 40, 120), 0.25f * alpha, blend)
    val cycle = 3.6f
    for (k in 0 until 6) {
        val age = (t - k * 0.55f).mod(cycle)
        val bx = burstX[k] * w
        val by = h * (0.16f + rnd(k + 17) * 0.18f)
        val color = palette[k % palette.size]
        if (age < 0.42f) {
            // 火箭上升
            val u = age / 0.42f
            val eased = 1f - (1f - u).pow(5)
            val y = h * 0.95f + (by - h * 0.95f) * eased
            val x = bx + sin(u * 9f + k) * 3f
            drawLine(
                color = Color(255, 236, 200).copy(alpha = 0.8f * alpha),
                start = Offset(x, y),
                end = Offset(x, y + 26f * (1f - u) + 6f),
                strokeWidth = 2f,
                cap = StrokeCap.Round,
                blendMode = blend
            )
            glow(Offset(x, y), 10f, Color(255, 236, 200), 0.7f * alpha, blend)
        } else {
            val d = age - 0.42f
            if (d < 1.7f) {
                val life = d / 1.7f
                glow(
                    Offset(bx, by),
                    w * 0.36f * min(1f, d * 3f),
                    color,
                    0.35f * (1f - life) * alpha * exp(-d * 2f),
                    blend
                )
                val kk = 2.6f
                val sNow = (1f - exp(-kk * d)) / kk
                val dPrev = max(0f, d - 0.15f)
                val sPrev = (1f - exp(-kk * dPrev)) / kk
                for (i in 0 until 28) {
                    val angle = i / 28f * 2f * PI.toFloat() + SparkAngleJitter[k * 36 + i] * 0.25f
                    val speed = w * (0.34f + SparkSpeed[k * 36 + i] * 0.32f) * (if (i % 3 == 0) 0.55f else 1f)
                    val flicker = 0.6f + 0.4f * sin(d * 38f + i * 2.3f)
                    val a = clamp01((1f - life).pow(1.4f) * flicker * alpha)
                    drawLine(
                        color = color.copy(alpha = a),
                        start = Offset(
                            bx + cos(angle) * speed * sPrev,
                            by + sin(angle) * speed * sPrev + h * 0.08f * dPrev * dPrev
                        ),
                        end = Offset(
                            bx + cos(angle) * speed * sNow,
                            by + sin(angle) * speed * sNow + h * 0.08f * d * d
                        ),
                        strokeWidth = 2.5f,
                        cap = StrokeCap.Round,
                        blendMode = blend
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawLanterns(t: Float, alpha: Float, colors: CalColors) {
    if (alpha < 0.01f) return
    val w = size.width
    val h = size.height
    val blend = if (colors.scenePlusBlend) BlendMode.Plus else BlendMode.SrcOver
    glow(Offset(w * 0.5f, h * 0.95f), w * 0.65f, Color(255, 70, 30), 0.26f * alpha, blend)
    glow(Offset(w * 0.22f, h * 0.75f), w * 0.4f, Color(255, 150, 40), 0.14f * alpha, blend)
    for (i in LanternOrder) {
        val depth = LanternDepth[i]
        val scale = 0.5f + depth * 1.0f
        val lw = w * 0.055f * scale
        val lh = lw * 1.3f
        val travel = h + 90f
        val riseSpeed = h * 0.045f * (0.6f + depth)
        val y = h + 45f - ((LanternPhase[i] * travel + t * riseSpeed) % travel)
        val x = (i + 0.5f) / 11f * w + sin(t * 0.8f + i * 1.7f) * 8f * scale
        val a = clamp01(alpha * (0.55f + 0.45f * depth) * clamp01((h + 20f - y) / 40f))
        if (a < 0.01f) continue
        glow(Offset(x, y), lh * 2.2f, Color(255, 120, 40), 0.30f * a, blend)
        drawRoundRect(
            color = Color(248, 96, 36).copy(alpha = a),
            topLeft = Offset(x - lw / 2f, y - lh / 2f),
            size = Size(lw, lh),
            cornerRadius = CornerRadius(lw * 0.42f)
        )
        glow(Offset(x, y + lh * 0.18f), lw * 0.7f, Color(255, 240, 190), 0.85f * a, blend)
        // 上下盖 + 流苏
        drawRect(
            color = Color(120, 20, 14).copy(alpha = a),
            topLeft = Offset(x - lw * 0.26f, y - lh / 2f - 2f * scale),
            size = Size(lw * 0.52f, 3f * scale)
        )
        drawRect(
            color = Color(120, 20, 14).copy(alpha = a),
            topLeft = Offset(x - lw * 0.26f, y + lh / 2f - 1f * scale),
            size = Size(lw * 0.52f, 3f * scale)
        )
        drawLine(
            color = Color(255, 200, 120).copy(alpha = 0.7f * a),
            start = Offset(x, y + lh / 2f + 2f * scale),
            end = Offset(x + sin(t * 2f + i) * 2f, y + lh / 2f + 12f * scale),
            strokeWidth = 1f,
            cap = StrokeCap.Round
        )
    }
    // 上升余烬
    for (i in 0 until 16) {
        val ph = (t * (0.10f + EmberSpeed[i] * 0.12f) + EmberPhase[i]) % 1f
        val x = EmberX[i] * w + sin(t + i) * 6f
        val y = h - ph * h
        drawCircle(
            color = Color(255, 200, 120).copy(alpha = clamp01(sin(PI.toFloat() * ph) * 0.7f * alpha)),
            radius = 1.2f,
            center = Offset(x, y),
            blendMode = blend
        )
    }
}
