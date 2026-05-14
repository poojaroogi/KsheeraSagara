package com.ksheerasagara.app.data

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.ksheerasagara.app.logic.FarmCalculators
import com.ksheerasagara.app.logic.money
import java.io.File

class ReportExporter(private val context: Context) {
    fun export(settings: FarmSettingsEntity, cows: List<CowEntity>, incomes: List<IncomeEntity>, expenses: List<ExpenseEntity>, insights: List<String>): File {
        val document = PdfDocument()
        val page = document.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
        val canvas = page.canvas
        val title = Paint().apply { textSize = 22f; isFakeBoldText = true }
        val body = Paint().apply { textSize = 13f }
        var y = 48f
        fun line(text: String, gap: Float = 24f) {
            canvas.drawText(text, 40f, y, body)
            y += gap
        }
        canvas.drawText("Ksheera-Sagara Financial Report", 40f, y, title)
        y += 34f
        line("Farm: ${settings.farmName.ifBlank { "Dairy farm" }}")
        line("Location: ${settings.location.ifBlank { "Not set" }}")
        line("Total income: ${money(FarmCalculators.totalIncome(incomes))}")
        line("Total expenses: ${money(FarmCalculators.totalExpense(expenses))}")
        line("Net profit: ${money(FarmCalculators.netProfit(incomes, expenses))}")
        line("Active cattle: ${cows.count { it.isActive }}")
        y += 12f
        canvas.drawText("Insights", 40f, y, title)
        y += 30f
        insights.forEach { line("- $it", 20f) }
        document.finishPage(page)
        val dir = File(context.getExternalFilesDir(null), "reports").apply { mkdirs() }
        val file = File(dir, "ksheera-report-${System.currentTimeMillis()}.pdf")
        file.outputStream().use { document.writeTo(it) }
        document.close()
        return file
    }
}
