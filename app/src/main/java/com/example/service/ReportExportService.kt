package com.example.service

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.model.*
import java.io.File
import java.io.FileOutputStream
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

object ReportExportService {

    private fun getReportsDir(context: Context): File {
        val dir = File(context.cacheDir, "reports")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    /**
     * Generates a clean, professional PDF financial summary report and shares it.
     */
    fun exportAndShareFinancialPdf(
        context: Context,
        userProfile: UserProfileEntity?,
        totalIncome: Double,
        totalExpense: Double,
        totalRemittanceSar: Double,
        totalRemittanceBdt: Double,
        totalSavings: Double,
        currentBalance: Double,
        expenses: List<ExpenseEntity>,
        salaries: List<SalaryEntity>,
        remittances: List<RemittanceEntity>,
        debts: List<DebtEntity>
    ) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size in PostScript points
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        // Paints
        val headerPaint = Paint().apply {
            color = Color.rgb(11, 19, 43) // Deep Navy Background
            style = Paint.Style.FILL
        }

        val textPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 12f
            isAntiAlias = true
        }

        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val subtitlePaint = Paint().apply {
            color = Color.rgb(0, 183, 134) // Emerald
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val cardBgPaint = Paint().apply {
            color = Color.rgb(245, 247, 250)
            style = Paint.Style.FILL
        }

        val borderPaint = Paint().apply {
            color = Color.rgb(220, 225, 230)
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        val greenTextPaint = Paint().apply {
            color = Color.rgb(0, 150, 100)
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val redTextPaint = Paint().apply {
            color = Color.rgb(220, 50, 50)
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val blueTextPaint = Paint().apply {
            color = Color.rgb(37, 99, 235)
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val boldBlackPaint = Paint().apply {
            color = Color.BLACK
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        // Draw Header Banner
        canvas.drawRect(0f, 0f, 595f, 90f, headerPaint)
        canvas.drawText("Probashi Smart Diary - Financial Report", 24f, 38f, titlePaint)

        val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())
        val name = userProfile?.name ?: "Probashi User"
        val country = userProfile?.country ?: "Saudi Arabia"
        canvas.drawText("Member: $name | Country: $country | Generated: $dateStr", 24f, 62f, subtitlePaint)

        var y = 115f

        // Financial Overview Card
        canvas.drawRoundRect(20f, y, 575f, y + 130f, 8f, 8f, cardBgPaint)
        canvas.drawRoundRect(20f, y, 575f, y + 130f, 8f, 8f, borderPaint)

        canvas.drawText("SUMMARY OVERVIEW", 35f, y + 24f, boldBlackPaint)

        canvas.drawText("Total Income / Salary:", 35f, y + 50f, textPaint)
        canvas.drawText(String.format(Locale.US, "SAR %.2f", totalIncome), 200f, y + 50f, greenTextPaint)

        canvas.drawText("Total Living Expenses:", 35f, y + 72f, textPaint)
        canvas.drawText(String.format(Locale.US, "SAR %.2f", totalExpense), 200f, y + 72f, redTextPaint)

        canvas.drawText("Total Remittance Sent:", 35f, y + 94f, textPaint)
        canvas.drawText(String.format(Locale.US, "SAR %.2f (BDT %.0f)", totalRemittanceSar, totalRemittanceBdt), 200f, y + 94f, blueTextPaint)

        canvas.drawText("Total Savings & Balance:", 310f, y + 50f, textPaint)
        canvas.drawText(String.format(Locale.US, "SAR %.2f", totalSavings), 470f, y + 50f, boldBlackPaint)

        canvas.drawText("Net Remaining Cash:", 310f, y + 72f, textPaint)
        canvas.drawText(String.format(Locale.US, "SAR %.2f", currentBalance), 470f, y + 72f, greenTextPaint)

        val totalReceivable = debts.filter { it.type == "LENT" && !it.isSettled }.sumOf { it.remainingAmount }
        val totalPayable = debts.filter { it.type == "BORROWED" && !it.isSettled }.sumOf { it.remainingAmount }

        canvas.drawText("Receivable / Payable:", 310f, y + 94f, textPaint)
        canvas.drawText(String.format(Locale.US, "+%.0f / -%.0f", totalReceivable, totalPayable), 470f, y + 94f, boldBlackPaint)

        y += 155f

        // Recent Expenses Table Header
        canvas.drawText("RECENT EXPENSES", 24f, y, boldBlackPaint)
        y += 12f
        canvas.drawLine(20f, y, 575f, y, borderPaint)
        y += 18f

        canvas.drawText("Date", 24f, y, boldBlackPaint)
        canvas.drawText("Title / Note", 110f, y, boldBlackPaint)
        canvas.drawText("Category", 340f, y, boldBlackPaint)
        canvas.drawText("Amount (SAR)", 480f, y, boldBlackPaint)
        y += 8f
        canvas.drawLine(20f, y, 575f, y, borderPaint)
        y += 16f

        val topExpenses = expenses.take(12)
        if (topExpenses.isEmpty()) {
            canvas.drawText("No expenses recorded.", 24f, y, textPaint)
            y += 20f
        } else {
            topExpenses.forEach { exp ->
                if (y < 780f) {
                    canvas.drawText(exp.date, 24f, y, textPaint)
                    val noteTrimmed = if (exp.title.isNotEmpty()) {
                        if (exp.title.length > 28) exp.title.substring(0, 25) + "..." else exp.title
                    } else {
                        if (exp.note.length > 28) exp.note.substring(0, 25) + "..." else exp.note
                    }
                    canvas.drawText(noteTrimmed, 110f, y, textPaint)
                    canvas.drawText(exp.category, 340f, y, textPaint)
                    canvas.drawText(String.format(Locale.US, "%.2f", exp.amount), 490f, y, redTextPaint)
                    y += 18f
                }
            }
        }

        y += 10f

        // Remittance Section
        if (y < 730f) {
            canvas.drawText("RECENT REMITTANCES (SENT HOME)", 24f, y, boldBlackPaint)
            y += 12f
            canvas.drawLine(20f, y, 575f, y, borderPaint)
            y += 18f

            canvas.drawText("Date", 24f, y, boldBlackPaint)
            canvas.drawText("Receiver / Method", 110f, y, boldBlackPaint)
            canvas.drawText("Amount (SAR)", 340f, y, boldBlackPaint)
            canvas.drawText("BDT Received", 480f, y, boldBlackPaint)
            y += 8f
            canvas.drawLine(20f, y, 575f, y, borderPaint)
            y += 16f

            val topRemittances = remittances.take(5)
            if (topRemittances.isEmpty()) {
                canvas.drawText("No remittances recorded.", 24f, y, textPaint)
                y += 20f
            } else {
                topRemittances.forEach { rem ->
                    if (y < 780f) {
                        canvas.drawText(rem.date, 24f, y, textPaint)
                        canvas.drawText("${rem.receiver} (${rem.method})", 110f, y, textPaint)
                        canvas.drawText(String.format(Locale.US, "%.2f", rem.sarAmount), 340f, y, textPaint)
                        canvas.drawText(String.format(Locale.US, "৳%.0f", rem.bdtAmount), 480f, y, greenTextPaint)
                        y += 18f
                    }
                }
            }
        }

        // Footer
        val footerPaint = Paint().apply {
            color = Color.GRAY
            textSize = 9f
            isAntiAlias = true
        }
        canvas.drawText("Generated securely by Probashi Smart Diary Android App | Keep your financial records organized", 24f, 825f, footerPaint)

        pdfDocument.finishPage(page)

        // Save PDF to cache dir
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val file = File(getReportsDir(context), "Financial_Report_$timeStamp.pdf")
        val outputStream = FileOutputStream(file)
        pdfDocument.writeTo(outputStream)
        outputStream.close()
        pdfDocument.close()

        // Share PDF Intent
        shareFile(context, file, "application/pdf", "প্রবাসী আর্থিক রিপোর্ট (PDF)")
    }

    /**
     * Exports all Expense data to an Excel-compatible CSV file.
     */
    fun exportExpensesToCsv(context: Context, expenses: List<ExpenseEntity>) {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val file = File(getReportsDir(context), "Expense_Ledger_$timeStamp.csv")
        val writer = FileWriter(file)

        // CSV Header with BOM for Excel UTF-8 support
        writer.write("\uFEFF")
        writer.write("ID,Date,Title,Category,Amount (SAR),Payment Method,Note\n")

        expenses.forEach { exp ->
            val cleanTitle = exp.title.replace(",", ";").replace("\"", "'")
            val cleanNote = exp.note.replace(",", ";").replace("\"", "'")
            val cleanCat = exp.category.replace(",", ";")
            writer.write("${exp.id},\"${exp.date}\",\"$cleanTitle\",\"$cleanCat\",${exp.amount},\"${exp.paymentMethod}\",\"$cleanNote\"\n")
        }

        writer.flush()
        writer.close()

        shareFile(context, file, "text/csv", "খরচের এক্সেল শিট (CSV)")
    }

    /**
     * Exports Room & Mess Bazaar & Member Balance to Excel-compatible CSV.
     */
    fun exportMessBazaarToCsv(
        context: Context,
        members: List<MessMemberEntity>,
        bazaarList: List<MessBazaarEntity>,
        rent: Double,
        currency: String
    ) {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val file = File(getReportsDir(context), "Mess_Bazaar_Report_$timeStamp.csv")
        val writer = FileWriter(file)

        writer.write("\uFEFF")
        writer.write("=== PROBASHI MESS BAZAAR REPORT ===\n")
        writer.write("Total Room Rent,$currency$rent\n")
        val totalBazaar = bazaarList.sumOf { it.amount }
        writer.write("Total Bazaar Expense,$currency$totalBazaar\n")
        val grandTotal = totalBazaar + rent
        writer.write("Grand Total,$currency$grandTotal\n")
        val activeCount = members.count { it.isActive }.coerceAtLeast(1)
        writer.write("Total Active Members,$activeCount\n")
        writer.write("Per Person Total,$currency${grandTotal / activeCount}\n\n")

        writer.write("--- BAZAAR LOGS ---\n")
        writer.write("ID,Date,Member Name,Amount ($currency),Note\n")
        bazaarList.forEach { b ->
            val cleanNote = b.note.replace(",", ";").replace("\"", "'")
            writer.write("${b.id},\"${b.date}\",\"${b.memberName}\",${b.amount},\"$cleanNote\"\n")
        }

        writer.write("\n--- MEMBER BALANCE SUMMARY ---\n")
        writer.write("Member Name,Phone,Total Bazaar Paid,Rent Share,Bazaar Share,Total Share,Net Balance,Status\n")
        val perPersonBazaar = totalBazaar / activeCount
        val perPersonRent = rent / activeCount
        val perPersonTotal = grandTotal / activeCount

        members.forEach { m ->
            val paid = bazaarList.filter { it.memberId == m.id }.sumOf { it.amount }
            val net = paid - perPersonTotal
            val status = if (net >= 0.5) "PABE (Will Receive)" else if (net <= -0.5) "DEBE (Must Pay)" else "EQUAL"
            writer.write("\"${m.name}\",\"${m.phone}\",$paid,$perPersonRent,$perPersonBazaar,$perPersonTotal,$net,\"$status\"\n")
        }

        writer.flush()
        writer.close()

        shareFile(context, file, "text/csv", "মেস বাজার এক্সেল হিসাব (CSV)")
    }

    /**
     * Exports Salary records to Excel-compatible CSV.
     */
    fun exportSalariesToCsv(context: Context, salaries: List<SalaryEntity>) {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val file = File(getReportsDir(context), "Salary_History_$timeStamp.csv")
        val writer = FileWriter(file)

        writer.write("\uFEFF")
        writer.write("ID,Date,Basic Salary,Overtime,Bonus,Other Income,Total Income,Note\n")

        salaries.forEach { sal ->
            val cleanNote = sal.note.replace(",", ";").replace("\"", "'")
            writer.write("${sal.id},\"${sal.date}\",${sal.basicSalary},${sal.overtime},${sal.bonus},${sal.otherIncome},${sal.totalIncome},\"$cleanNote\"\n")
        }

        writer.flush()
        writer.close()

        shareFile(context, file, "text/csv", "বেতনের এক্সেল শিট (CSV)")
    }

    /**
     * Exports Remittance records to Excel-compatible CSV.
     */
    fun exportRemittancesToCsv(context: Context, remittances: List<RemittanceEntity>) {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val file = File(getReportsDir(context), "Remittance_Records_$timeStamp.csv")
        val writer = FileWriter(file)

        writer.write("\uFEFF")
        writer.write("ID,Date,Receiver Name,Amount (SAR),Exchange Rate,Amount (BDT),Payment Method,Reference Code,Status\n")

        remittances.forEach { rem ->
            val cleanReceiver = rem.receiver.replace(",", ";").replace("\"", "'")
            val cleanRef = rem.reference.replace(",", ";").replace("\"", "'")
            val cleanMethod = rem.method.replace(",", ";")
            writer.write("${rem.id},\"${rem.date}\",\"$cleanReceiver\",${rem.sarAmount},${rem.exchangeRate},${rem.bdtAmount},\"$cleanMethod\",\"$cleanRef\",\"${rem.status}\"\n")
        }

        writer.flush()
        writer.close()

        shareFile(context, file, "text/csv", "রেমিট্যান্স এক্সেল শিট (CSV)")
    }

    /**
     * Helper method to launch Android File Share Intent.
     */
    private fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooser = Intent.createChooser(intent, title)
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }
}
