package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import com.example.data.ActivityEntry
import com.example.model.ALL_CATEGORIES
import com.example.model.AppLanguage
import com.example.model.ReportPeriod
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExportHelper {

    fun generateHtmlReport(
        period: ReportPeriod,
        entries: List<ActivityEntry>,
        lang: AppLanguage
    ): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val periodLabel = period.getLocalizedLabel(lang)

        val totalValue = entries.sumOf { it.value }
        val categoryMap = entries.groupBy { it.categoryId }

        val rows = entries.map { entry ->
            val cat = ALL_CATEGORIES.find { it.id == entry.categoryId }
            val catName = cat?.getLocalizedName(lang) ?: entry.categoryId
            val unit = cat?.unit ?: ""
            """
            <tr>
                <td style="padding:8px; border-bottom:1px solid #ddd;">${dateFormat.format(Date(entry.timestamp))}</td>
                <td style="padding:8px; border-bottom:1px solid #ddd;">${cat?.icon ?: "📌"} $catName</td>
                <td style="padding:8px; border-bottom:1px solid #ddd;"><strong>${entry.label}</strong></td>
                <td style="padding:8px; border-bottom:1px solid #ddd;">${entry.value} $unit</td>
                <td style="padding:8px; border-bottom:1px solid #ddd;">${entry.location.ifEmpty { "-" }}</td>
            </tr>
            """.trimIndent()
        }.joinToString("\n")

        val summaryRows = categoryMap.map { (catId, catEntries) ->
            val cat = ALL_CATEGORIES.find { it.id == catId }
            val catName = cat?.getLocalizedName(lang) ?: catId
            val sum = catEntries.sumOf { it.value }
            val unit = cat?.unit ?: ""
            """
            <li style="margin-bottom:4px;">${cat?.icon ?: "📌"} <strong>$catName</strong>: $sum $unit (${catEntries.size} entries)</li>
            """.trimIndent()
        }.joinToString("\n")

        return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8"/>
            <title>ASIF RANA - Activity Report</title>
            <style>
                body { font-family: sans-serif; margin: 20px; color: #1e293b; }
                h1 { color: #0f172a; border-bottom: 3px solid #ff2a5f; padding-bottom: 8px; }
                .meta { color: #64748b; font-size: 0.9em; margin-bottom: 20px; }
                .summary { background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 8px; padding: 12px; margin-bottom: 20px; }
                table { width: 100%; border-collapse: collapse; margin-top: 10px; font-size: 0.9em; }
                th { background: #f1f5f9; padding: 8px; text-align: left; border-bottom: 2px solid #cbd5e1; }
                .footer { margin-top: 30px; text-align: center; font-size: 0.85em; color: #94a3b8; }
            </style>
        </head>
        <body>
            <h1>ASIF RANA - $periodLabel Report</h1>
            <div class="meta">
                Generated: ${dateFormat.format(Date())} | Total Records: ${entries.size} | Total Sum: $totalValue
            </div>

            <div class="summary">
                <h3>Category Breakdown:</h3>
                <ul>$summaryRows</ul>
            </div>

            <table>
                <thead>
                    <tr>
                        <th>Date & Time</th>
                        <th>Category</th>
                        <th>Description</th>
                        <th>Value</th>
                        <th>Location</th>
                    </tr>
                </thead>
                <tbody>
                    $rows
                </tbody>
            </table>

            <div class="footer">
                ডেভেলপ বাই imran KABIR • ASIF RANA Personal Tracker
            </div>
        </body>
        </html>
        """.trimIndent()
    }

    fun printOrSavePdf(
        context: Context,
        period: ReportPeriod,
        entries: List<ActivityEntry>,
        lang: AppLanguage
    ) {
        val htmlContent = generateHtmlReport(period, entries, lang)
        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                val printAdapter: PrintDocumentAdapter = webView.createPrintDocumentAdapter("ASIF_RANA_Report")
                val jobName = "ASIF_RANA_${period.name}_Report"
                printManager?.print(jobName, printAdapter, PrintAttributes.Builder().build())
            }
        }
        webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
    }

    fun shareToGmail(context: Context, backupJson: String, summaryText: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "ASIF RANA App Backup & Summary")
            putExtra(
                Intent.EXTRA_TEXT,
                "ASIF RANA Application Activity Report & Backup\n\n$summaryText\n\nJSON Backup Data:\n$backupJson"
            )
        }
        try {
            context.startActivity(Intent.createChooser(intent, "Send via Email / Gmail"))
        } catch (e: Exception) {
            Toast.makeText(context, "No email app found: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareJsonBackup(context: Context, jsonContent: String) {
        try {
            val cacheFile = File(context.cacheDir, "ASIF-RANA-Backup.json")
            FileOutputStream(cacheFile).use { it.write(jsonContent.toByteArray()) }

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_SUBJECT, "ASIF RANA JSON Backup")
                putExtra(Intent.EXTRA_TEXT, jsonContent)
            }
            context.startActivity(Intent.createChooser(intent, "Share JSON Backup"))
        } catch (e: Exception) {
            Toast.makeText(context, "Export error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
