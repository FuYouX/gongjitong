package com.example.ui

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ExcelExporter
import com.example.data.PersonalMonthlyReport
import com.example.data.PieceCategorySummary
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.PersonalDashboardData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ReportsScreen(
    data: PersonalDashboardData,
    onStepMonth: (Int) -> Unit,
    onFeedbackMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val glass = LocalGlassPalette.current
    val report = data.monthlyReport

    var chartMode by remember { mutableIntStateOf(0) } // 0 = earnings, 1 = pieces, 2 = hours
    var isExporting by remember { mutableStateOf(false) }
    var showMonthPicker by remember { mutableStateOf(false) }

    val saveExcelLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(ExcelExporter.XLSX_MIME_TYPE)
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            isExporting = true
            try {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        ExcelExporter.writeWorkbook(
                            outputStream = out,
                            profile = data.profile,
                            report = report,
                            monthLogs = data.monthWorkLogs,
                            monthAdjustments = data.monthAdjustments,
                            monthExpenses = data.monthExpenses
                        )
                    } ?: error("无法打开导出文件流")
                }
                onFeedbackMessage("已保存个人月度工资表 (.xlsx)")
            } catch (e: Exception) {
                onFeedbackMessage("导出失败：${e.message}")
            } finally {
                isExporting = false
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "month_stepper") {
            PeriodStepperBar(
                label = data.selectedMonthKey,
                subtitle = "个人月度工资条 · 出勤 ${report.workDays} 天",
                onPrevious = { onStepMonth(-1) },
                onNext = { onStepMonth(1) },
                onCenterClick = { showMonthPicker = true },
                testTagPrefix = "report_month"
            )
        }

        item(key = "paycheck_hero") {
            PaycheckHeroCard(report = report, workerName = data.profile.workerName)
        }

        item(key = "paycheck_breakdown") {
            PaycheckBreakdownCard(report = report)
        }

        item(key = "trend_chart") {
            val chipColors = FilterChipDefaults.filterChipColors(
                containerColor = glass.chipFill,
                selectedContainerColor = glass.chipSelectedFill
            )
            LiquidGlassCard(
                cornerRadius = 20.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.BarChart,
                                contentDescription = "每日趋势",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "每日趋势统计",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "近 ${report.dailyTrend.takeLast(7).size} 个工作日",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = chartMode == 0,
                            onClick = { chartMode = 0 },
                            label = { Text("日收入", maxLines = 1) },
                            colors = chipColors,
                            modifier = Modifier.testTag("chart_mode_earnings")
                        )
                        FilterChip(
                            selected = chartMode == 3,
                            onClick = { chartMode = 3 },
                            label = { Text("日剩余", maxLines = 1) },
                            colors = chipColors,
                            modifier = Modifier.testTag("chart_mode_remaining")
                        )
                        FilterChip(
                            selected = chartMode == 1,
                            onClick = { chartMode = 1 },
                            label = { Text("日产量", maxLines = 1) },
                            colors = chipColors,
                            modifier = Modifier.testTag("chart_mode_pieces")
                        )
                        FilterChip(
                            selected = chartMode == 2,
                            onClick = { chartMode = 2 },
                            label = { Text("日工时", maxLines = 1) },
                            colors = chipColors,
                            modifier = Modifier.testTag("chart_mode_hours")
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    val points = report.dailyTrend.takeLast(7)
                    if (points.isEmpty()) {
                        Text(
                            text = "本月暂无每日记工记录，去「记工」页添加后自动生成趋势图。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    } else {
                        val peakVal = when (chartMode) {
                            0 -> points.maxOf { it.totalEarnings }
                            1 -> points.maxOf { it.qualifiedPieces.toDouble() }
                            2 -> points.maxOf { it.totalHours }
                            else -> points.maxOf { it.netRemaining.coerceAtLeast(0.0) }
                        }
                        val barItems = points.map { pt ->
                            when (chartMode) {
                                0 -> ChartBarItem(
                                    label = pt.dayLabel,
                                    value = pt.totalEarnings,
                                    valueLabel = "¥${pt.totalEarnings.toInt()}",
                                    isAccent = pt.totalEarnings >= peakVal && peakVal > 0.0
                                )
                                1 -> ChartBarItem(
                                    label = pt.dayLabel,
                                    value = pt.qualifiedPieces.toDouble(),
                                    valueLabel = "${pt.qualifiedPieces}",
                                    isAccent = pt.qualifiedPieces.toDouble() >= peakVal && peakVal > 0.0
                                )
                                2 -> ChartBarItem(
                                    label = pt.dayLabel,
                                    value = pt.totalHours,
                                    valueLabel = formatHours(pt.totalHours),
                                    isAccent = pt.totalHours >= peakVal && peakVal > 0.0
                                )
                                else -> ChartBarItem(
                                    label = pt.dayLabel,
                                    value = pt.netRemaining.coerceAtLeast(0.0),
                                    valueLabel = "${if (pt.netRemaining < 0) "-" else ""}¥${kotlin.math.abs(pt.netRemaining).toInt()}",
                                    isAccent = pt.netRemaining >= peakVal && peakVal > 0.0
                                )
                            }
                        }
                        IndustrialBarChart(items = barItems)
                    }
                }
            }
        }

        if (report.pieceBreakdown.isNotEmpty()) {
            item(key = "piece_breakdown") {
                PieceBreakdownCard(items = report.pieceBreakdown, totalPiecePay = report.piecePay)
            }
        }

        item(key = "excel_export") {
            LiquidGlassCard(
                cornerRadius = 20.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.ReceiptLong,
                            contentDescription = "导出Excel",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "导出个人 Excel 工资账单 (.xlsx)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "包含：月度工资条、每日记工明细、补贴扣罚明细、每日支出明细共 4 个工作表",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                saveExcelLauncher.launch(ExcelExporter.suggestedFileName(report.monthKey))
                            },
                            enabled = !isExporting,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("export_excel_save_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.export_excel_save),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    isExporting = true
                                    try {
                                        val (_, uri) = withContext(Dispatchers.IO) {
                                            ExcelExporter.writeToCacheForShare(
                                                context = context,
                                                profile = data.profile,
                                                report = report,
                                                monthLogs = data.monthWorkLogs,
                                                monthAdjustments = data.monthAdjustments,
                                                monthExpenses = data.monthExpenses
                                            )
                                        }
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = ExcelExporter.XLSX_MIME_TYPE
                                            putExtra(Intent.EXTRA_STREAM, uri)
                                            putExtra(
                                                Intent.EXTRA_SUBJECT,
                                                "${data.profile.workerName} ${report.monthKey} 个人工资账单"
                                            )
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(
                                            Intent.createChooser(shareIntent, "分享个人 Excel 工资账单")
                                        )
                                    } catch (e: Exception) {
                                        onFeedbackMessage("分享失败：${e.message}")
                                    } finally {
                                        isExporting = false
                                    }
                                }
                            },
                            enabled = !isExporting,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("export_excel_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.export_excel_share),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    if (showMonthPicker) {
        HolidayMonthPickerSheet(
            selectedMonthKey = data.selectedMonthKey,
            onDismiss = { showMonthPicker = false },
            onMonthConfirmed = { targetKey ->
                showMonthPicker = false
                val sel = data.selectedMonthKey.split("-")
                val tgt = targetKey.split("-")
                val selYear = sel.getOrNull(0)?.toIntOrNull()
                val selMonth = sel.getOrNull(1)?.toIntOrNull()
                val tgtYear = tgt.getOrNull(0)?.toIntOrNull()
                val tgtMonth = tgt.getOrNull(1)?.toIntOrNull()
                if (selYear != null && selMonth != null && tgtYear != null && tgtMonth != null) {
                    val delta = (tgtYear - selYear) * 12 + (tgtMonth - selMonth)
                    if (delta != 0) onStepMonth(delta)
                }
            }
        )
    }
}

@Composable
private fun PaycheckHeroCard(
    report: PersonalMonthlyReport,
    workerName: String
) {
    val glass = LocalGlassPalette.current
    val shape = RoundedCornerShape(24.dp)
    val rimBrush = Brush.linearGradient(
        colors = listOf(glass.borderHighlight, glass.borderMid, glass.borderShadow)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)
            )
            .clip(shape)
            .background(
                if (glass.heroGlass) {
                    Brush.linearGradient(
                        colors = listOf(glass.cardFillTop, glass.cardFillBottom)
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(glass.heroStart, glass.heroMid, glass.heroEnd)
                    )
                }
            )
            .border(1.2.dp, rimBrush, shape)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.20f), Color.Transparent)
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "$workerName · ${report.monthKey} 预计实发",
                        style = MaterialTheme.typography.labelLarge,
                        color = glass.heroContentVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    AnimatedMoneyText(
                        amount = report.netPayable,
                        style = MaterialTheme.typography.headlineLarge.copy(fontFamily = MonoFontFamily),
                        color = glass.heroContent,
                        fontWeight = FontWeight.Bold,
                        brush = Brush.linearGradient(
                            colors = listOf(glass.heroAmountStart, glass.heroAmountEnd)
                        )
                    )
                }
                Surface(
                    color = glass.heroChipFill,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.border(
                        width = 0.8.dp,
                        color = glass.heroChipBorder,
                        shape = RoundedCornerShape(10.dp)
                    )
                ) {
                    Text(
                        text = "良品率 ${formatPercent(report.yieldRatePercent)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                        color = glass.heroContent,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            if (report.monthlyGoal > 0) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "月薪目标 ${formatMoney(report.monthlyGoal)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.heroContentVariant
                        )
                        Text(
                            text = "${(report.goalProgress * 100f).toInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                            color = glass.heroContent
                        )
                    }
                    val animatedGoalProgress = rememberAnimatedProgress(report.goalProgress)
                    LinearProgressIndicator(
                        progress = { animatedGoalProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = glass.heroProgress,
                        trackColor = glass.heroTrack
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                HeroStatItem("出勤天数", "${report.workDays} 天")
                HeroStatItem("合格总产量", "${report.qualifiedPieces} 件")
                HeroStatItem("累计工时", formatHours(report.totalHours))
            }
        }
    }
}

@Composable
private fun HeroStatItem(label: String, value: String) {
    val glass = LocalGlassPalette.current
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = glass.heroContentVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
            color = glass.heroContent,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun PaycheckBreakdownCard(report: PersonalMonthlyReport) {
    val glass = LocalGlassPalette.current
    LiquidGlassCard(
        cornerRadius = 20.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "个人月度工资条明细",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            PaycheckLineRow("月度固定底薪", formatMoney(report.baseSalary), MaterialTheme.colorScheme.onSurface)
            PaycheckLineRow(
                "计件收入（合格 ${report.qualifiedPieces} / 次品 ${report.defectPieces}）",
                formatMoney(report.piecePay),
                MaterialTheme.colorScheme.onSurface
            )
            PaycheckLineRow(
                "计时与加班（正班 ${formatHours(report.regularHours)} + 加班 ${formatHours(report.overtimeHours)}）",
                formatMoney(report.hourlyPay),
                MaterialTheme.colorScheme.onSurface
            )
            PaycheckLineRow("补贴与奖金 (+)", "+${formatMoney(report.subsidyTotal)}", glass.subsidyFg)
            PaycheckLineRow("扣罚与扣款 (-)", "-${formatMoney(report.deductionTotal)}", glass.deductionFg)

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "本月预计实发合计",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = formatMoney(report.netPayable),
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            PaycheckLineRow("本月日常支出 (-)", "-${formatMoney(report.expenseTotal)}", glass.deductionFg)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "扣除支出后本月净结余",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                val savingsColor = if (report.netSavings >= 0.0) glass.subsidyFg else glass.deductionFg
                Text(
                    text = formatSignedMoney(report.netSavings),
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                    color = savingsColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun PaycheckLineRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge.copy(fontFamily = MonoFontFamily),
            color = valueColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun PieceBreakdownCard(
    items: List<PieceCategorySummary>,
    totalPiecePay: Double
) {
    val glass = LocalGlassPalette.current
    val safeTotal = totalPiecePay.coerceAtLeast(1.0)
    LiquidGlassCard(
        cornerRadius = 20.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "本月计件工序收入构成",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            items.forEach { cat ->
                val share = (cat.totalPiecePay / safeTotal).toFloat().coerceIn(0.03f, 1f)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${cat.itemName}（${cat.qualifiedPieces}${cat.unitLabel}）",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = formatMoney(cat.totalPiecePay),
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { share },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = glass.amberFg,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    )
                }
            }
        }
    }
}
