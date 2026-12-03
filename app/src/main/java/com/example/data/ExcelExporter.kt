package com.example.data

import android.content.Context
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.nio.charset.StandardCharsets
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Pure-Kotlin OOXML (.xlsx) workbook generator for personal worker salary slips:
 *  1. 个人月度工资条 (Personal Monthly Paycheck & Net Savings Summary)
 *  2. 每日记工明细 (Personal Daily Piece & Time Logs)
 *  3. 补贴与扣罚明细 (Personal Subsidies & Deductions)
 *  4. 每日支出明细 (Personal Daily Expenses)
 */
object ExcelExporter {

    const val XLSX_MIME_TYPE =
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"

    fun suggestedFileName(monthKey: String): String = "工计通_个人工资账单_${monthKey}.xlsx"

    fun writeToCacheForShare(
        context: Context,
        profile: PersonalProfile,
        report: PersonalMonthlyReport,
        monthLogs: List<WorkLog>,
        monthAdjustments: List<AdjustmentRecord>,
        monthExpenses: List<ExpenseRecord> = emptyList()
    ): Pair<File, android.net.Uri> {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, suggestedFileName(report.monthKey))
        FileOutputStream(file).use { out ->
            writeWorkbook(out, profile, report, monthLogs, monthAdjustments, monthExpenses)
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return file to uri
    }

    fun writeWorkbook(
        outputStream: OutputStream,
        profile: PersonalProfile,
        report: PersonalMonthlyReport,
        monthLogs: List<WorkLog>,
        monthAdjustments: List<AdjustmentRecord>,
        monthExpenses: List<ExpenseRecord> = emptyList()
    ) {
        val sheet1Xml = buildSummarySheetXml(profile, report)
        val sheet2Xml = buildWorkLogsSheetXml(report.monthKey, monthLogs)
        val sheet3Xml = buildAdjustmentsSheetXml(report.monthKey, monthAdjustments)
        val sheet4Xml = buildExpensesSheetXml(report.monthKey, monthExpenses)

        ZipOutputStream(outputStream).use { zip ->
            addZipEntry(zip, "[Content_Types].xml", CONTENT_TYPES_XML)
            addZipEntry(zip, "_rels/.rels", ROOT_RELS_XML)
            addZipEntry(zip, "xl/workbook.xml", WORKBOOK_XML)
            addZipEntry(zip, "xl/_rels/workbook.xml.rels", WORKBOOK_RELS_XML)
            addZipEntry(zip, "xl/styles.xml", STYLES_XML)
            addZipEntry(zip, "xl/worksheets/sheet1.xml", sheet1Xml)
            addZipEntry(zip, "xl/worksheets/sheet2.xml", sheet2Xml)
            addZipEntry(zip, "xl/worksheets/sheet3.xml", sheet3Xml)
            addZipEntry(zip, "xl/worksheets/sheet4.xml", sheet4Xml)
        }
    }

    private fun buildSummarySheetXml(profile: PersonalProfile, r: PersonalMonthlyReport): String {
        val colWidths = listOf(24, 18, 30)
        val rows = StringBuilder()

        rows.append(rowXml(1, listOf(textCell("A1", "${profile.workerName} · ${r.monthKey} 个人月度工资条与结余", style = 3))))
        rows.append(
            rowXml(
                2,
                listOf(
                    textCell("A2", "核算项目", style = 1),
                    textCell("B2", "统计数值", style = 1),
                    textCell("C2", "说明", style = 1)
                )
            )
        )

        val lines = listOf(
            Triple("姓名 / 工种", "${profile.workerName} (${profile.jobTitle})", "个人记工档案"),
            Triple("出勤天数", "${r.workDays} 天", "有记工记录的日期总数"),
            Triple("合格产量 / 次品数", "${r.qualifiedPieces} / ${r.defectPieces}", "综合良品率 ${String.format(Locale.US, "%.1f", r.yieldRatePercent)}%"),
            Triple("正常工时", "${String.format(Locale.US, "%.1f", r.regularHours)} 小时", "标准时薪 ¥${profile.hourlyRate}/h"),
            Triple("加班工时", "${String.format(Locale.US, "%.1f", r.overtimeHours)} 小时", "默认加班倍率 ${profile.overtimeMultiplier}x"),
            Triple("月度底薪 (元)", String.format(Locale.US, "%.2f", r.baseSalary), "固定底薪"),
            Triple("计件收入 (元)", String.format(Locale.US, "%.2f", r.piecePay), "按合格产量 × 单价累计"),
            Triple("计时/加班收入 (元)", String.format(Locale.US, "%.2f", r.hourlyPay), "含正常工时与加班工时"),
            Triple("补贴与奖金 (+元)", String.format(Locale.US, "%.2f", r.subsidyTotal), "全勤奖/夜班/餐补等"),
            Triple("扣罚与扣款 (-元)", String.format(Locale.US, "%.2f", r.deductionTotal), "迟到/请假/次品扣款等")
        )

        var rowNum = 3
        lines.forEach { (k, v, desc) ->
            val numVal = v.toDoubleOrNull()
            val valCell = if (numVal != null) numCell("B$rowNum", numVal, style = 2) else textCell("B$rowNum", v)
            rows.append(rowXml(rowNum, listOf(textCell("A$rowNum", k), valCell, textCell("C$rowNum", desc))))
            rowNum++
        }

        rows.append(
            rowXml(
                rowNum,
                listOf(
                    textCell("A$rowNum", "本月预计实发合计 (元)", style = 5),
                    numCell("B$rowNum", round2(r.netPayable), style = 5),
                    textCell("C$rowNum", "底薪 + 计件 + 计时 + 补贴 - 扣罚", style = 5)
                )
            )
        )
        rowNum++

        rows.append(
            rowXml(
                rowNum,
                listOf(
                    textCell("A$rowNum", "本月日常支出 (-元)"),
                    numCell("B$rowNum", round2(r.expenseTotal), style = 2),
                    textCell("C$rowNum", "餐饮/交通/日用等每日消费累计")
                )
            )
        )
        rowNum++

        rows.append(
            rowXml(
                rowNum,
                listOf(
                    textCell("A$rowNum", "本月扣除支出后净结余 (元)", style = 5),
                    numCell("B$rowNum", round2(r.netSavings), style = 5),
                    textCell("C$rowNum", "预计实发工资 - 日常支出", style = 5)
                )
            )
        )

        return wrapWorksheet(colWidths, rows.toString(), mergeRef = "A1:C1")
    }

    private fun buildWorkLogsSheetXml(monthKey: String, logs: List<WorkLog>): String {
        val headers = listOf(
            "日期", "计薪方式", "工序/产品", "总产量", "次品数", "合格数",
            "计件单价", "正常工时(h)", "加班工时(h)", "时薪(元)", "加班倍数",
            "计件收入(元)", "计时收入(元)", "本笔合计(元)", "备注"
        )
        val colWidths = listOf(13, 12, 22, 10, 10, 10, 11, 12, 12, 11, 10, 13, 13, 14, 28)
        val rows = StringBuilder()

        rows.append(rowXml(1, listOf(textCell("A1", "$monthKey 个人每日计件与工时明细（共 ${logs.size} 笔）", style = 3))))
        rows.append(rowXml(2, headers.mapIndexed { idx, title -> textCell("${colRef(idx)}2", title, style = 1) }))

        logs.sortedByDescending { it.workDate }.forEachIndexed { i, log ->
            val r = i + 3
            val cells = listOf(
                textCell("A$r", log.workDate),
                textCell("B$r", log.modeEnum.label),
                textCell("C$r", log.pieceItemName.ifBlank { "计时工作" }),
                numCell("D$r", log.quantity.toDouble(), style = 4),
                numCell("E$r", log.defectQuantity.toDouble(), style = 4),
                numCell("F$r", log.qualifiedQuantity.toDouble(), style = 4),
                numCell("G$r", round2(log.unitPrice), style = 2),
                numCell("H$r", round2(log.regularHours), style = 2),
                numCell("I$r", round2(log.overtimeHours), style = 2),
                numCell("J$r", round2(log.hourlyRate), style = 2),
                numCell("K$r", round2(log.overtimeMultiplier), style = 2),
                numCell("L$r", round2(log.pieceEarnings), style = 2),
                numCell("M$r", round2(log.hourlyEarnings), style = 2),
                numCell("N$r", round2(log.totalEarnings), style = 5),
                textCell("O$r", log.notes)
            )
            rows.append(rowXml(r, cells))
        }

        return wrapWorksheet(colWidths, rows.toString(), mergeRef = "A1:O1")
    }

    private fun buildAdjustmentsSheetXml(monthKey: String, adjustments: List<AdjustmentRecord>): String {
        val headers = listOf("日期", "类型", "类目", "金额(元)", "原因/备注")
        val colWidths = listOf(14, 14, 18, 14, 38)
        val rows = StringBuilder()

        rows.append(rowXml(1, listOf(textCell("A1", "$monthKey 个人补贴与扣罚明细（共 ${adjustments.size} 笔）", style = 3))))
        rows.append(rowXml(2, headers.mapIndexed { idx, title -> textCell("${colRef(idx)}2", title, style = 1) }))

        adjustments.sortedByDescending { it.recordDate }.forEachIndexed { i, item ->
            val r = i + 3
            val signedAmount = if (item.typeEnum == AdjustmentType.DEDUCTION) -item.amount else item.amount
            rows.append(
                rowXml(
                    r,
                    listOf(
                        textCell("A$r", item.recordDate),
                        textCell("B$r", item.typeEnum.label),
                        textCell("C$r", item.category),
                        numCell("D$r", round2(signedAmount), style = 2),
                        textCell("E$r", item.reason)
                    )
                )
            )
        }

        return wrapWorksheet(colWidths, rows.toString(), mergeRef = "A1:E1")
    }

    private fun buildExpensesSheetXml(monthKey: String, expenses: List<ExpenseRecord>): String {
        val headers = listOf("日期", "支出分类", "支出金额(元)", "备注")
        val colWidths = listOf(14, 18, 15, 40)
        val rows = StringBuilder()

        rows.append(rowXml(1, listOf(textCell("A1", "$monthKey 个人每日支出明细（共 ${expenses.size} 笔）", style = 3))))
        rows.append(rowXml(2, headers.mapIndexed { idx, title -> textCell("${colRef(idx)}2", title, style = 1) }))

        expenses.sortedByDescending { it.recordDate }.forEachIndexed { i, item ->
            val r = i + 3
            rows.append(
                rowXml(
                    r,
                    listOf(
                        textCell("A$r", item.recordDate),
                        textCell("B$r", item.category),
                        numCell("C$r", round2(item.amount), style = 2),
                        textCell("D$r", item.notes)
                    )
                )
            )
        }

        return wrapWorksheet(colWidths, rows.toString(), mergeRef = "A1:D1")
    }

    private fun wrapWorksheet(colWidths: List<Int>, rowsXml: String, mergeRef: String): String {
        val colsXml = buildString {
            append("<cols>")
            colWidths.forEachIndexed { idx, width ->
                val colIndex = idx + 1
                append("<col min=\"$colIndex\" max=\"$colIndex\" width=\"$width\" customWidth=\"1\"/>")
            }
            append("</cols>")
        }
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <sheetViews><sheetView workbookViewId="0"><pane ySplit="2" topLeftCell="A3" activePane="bottomLeft" state="frozen"/></sheetView></sheetViews>
  $colsXml
  <sheetData>$rowsXml</sheetData>
  <mergeCells count="1"><mergeCell ref="$mergeRef"/></mergeCells>
</worksheet>"""
    }

    private fun rowXml(rowNum: Int, cells: List<String>): String =
        "<row r=\"$rowNum\">${cells.joinToString("")}</row>"

    private fun textCell(ref: String, value: String, style: Int = 0): String =
        "<c r=\"$ref\" t=\"inlineStr\" s=\"$style\"><is><t>${escapeXml(value)}</t></is></c>"

    private fun numCell(ref: String, value: Double, style: Int = 0): String {
        val formatted = if (style == 4) value.toLong().toString() else String.format(Locale.US, "%.2f", value)
        return "<c r=\"$ref\" s=\"$style\"><v>$formatted</v></c>"
    }

    private fun colRef(index: Int): String {
        var n = index
        val sb = StringBuilder()
        while (n >= 0) {
            sb.insert(0, ('A'.code + (n % 26)).toChar())
            n = n / 26 - 1
        }
        return sb.toString()
    }

    private fun escapeXml(raw: String): String {
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            when (ch) {
                '&' -> sb.append("&amp;")
                '<' -> sb.append("&lt;")
                '>' -> sb.append("&gt;")
                '"' -> sb.append("&quot;")
                '\'' -> sb.append("&apos;")
                else -> if (ch.code >= 0x20 || ch == '\t' || ch == '\n') sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun round2(v: Double): Double = Math.round(v * 100.0) / 100.0

    private fun addZipEntry(zip: ZipOutputStream, name: String, content: String) {
        zip.putNextEntry(ZipEntry(name))
        zip.write(content.toByteArray(StandardCharsets.UTF_8))
        zip.closeEntry()
    }

    private const val CONTENT_TYPES_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/worksheets/sheet2.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/worksheets/sheet3.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/worksheets/sheet4.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
</Types>"""

    private const val ROOT_RELS_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""

    private const val WORKBOOK_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="个人月度工资条" sheetId="1" r:id="rId1"/>
    <sheet name="每日记工明细" sheetId="2" r:id="rId2"/>
    <sheet name="补贴与扣罚明细" sheetId="3" r:id="rId3"/>
    <sheet name="每日支出明细" sheetId="4" r:id="rId4"/>
  </sheets>
</workbook>"""

    private const val WORKBOOK_RELS_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet2.xml"/>
  <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet3.xml"/>
  <Relationship Id="rId4" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet4.xml"/>
  <Relationship Id="rId5" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"""

    private const val STYLES_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="4">
    <font><sz val="11"/><name val="Calibri"/></font>
    <font><b/><sz val="11"/><color rgb="FFFFFFFF"/><name val="Calibri"/></font>
    <font><b/><sz val="13"/><color rgb="FF0C326B"/><name val="Calibri"/></font>
    <font><b/><sz val="11"/><color rgb="FF0F172A"/><name val="Calibri"/></font>
  </fonts>
  <fills count="4">
    <fill><patternFill patternType="none"/></fill>
    <fill><patternFill patternType="gray125"/></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FF164E9F"/></patternFill></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FFE8EEF6"/></patternFill></fill>
  </fills>
  <borders count="2">
    <border><left/><right/><top/><bottom/><diagonal/></border>
    <border>
      <left style="thin"><color rgb="FFCBD5E1"/></left>
      <right style="thin"><color rgb="FFCBD5E1"/></right>
      <top style="thin"><color rgb="FFCBD5E1"/></top>
      <bottom style="thin"><color rgb="FFCBD5E1"/></bottom>
    </border>
  </borders>
  <cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
  <cellXfs count="6">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="1" xfId="0"/>
    <xf numFmtId="0" fontId="1" fillId="2" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center"/></xf>
    <xf numFmtId="2" fontId="0" fillId="0" borderId="1" xfId="0" applyNumberFormat="1" applyBorder="1"/>
    <xf numFmtId="0" fontId="2" fillId="3" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1"/>
    <xf numFmtId="1" fontId="0" fillId="0" borderId="1" xfId="0" applyNumberFormat="1" applyBorder="1"/>
    <xf numFmtId="2" fontId="3" fillId="3" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyNumberFormat="1"/>
  </cellXfs>
</styleSheet>"""
}
