package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ActivityEntry
import com.example.model.ALL_CATEGORIES
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.ReportPeriod
import com.example.ui.theme.RainbowBrush
import com.example.ui.theme.RainbowCyan
import com.example.ui.theme.RainbowIndigo
import com.example.ui.theme.RainbowRed

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportsAndBackupSection(
    period: ReportPeriod,
    onPeriodChanged: (ReportPeriod) -> Unit,
    periodEntries: List<ActivityEntry>,
    allEntries: List<ActivityEntry>,
    onPrintPdf: () -> Unit,
    onGmailBackup: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onClearAll: () -> Unit,
    onShareAppClicked: () -> Unit,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Rainbow header accent
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(RainbowBrush, RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Section Header & Action Buttons
            Text(
                text = AppStrings.reportsTitle(lang),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons: Share App, PDF, Gmail, JSON, Restore
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ActionButton(
                    text = "📱 ${AppStrings.shareApp(lang)}",
                    onClick = onShareAppClicked,
                    testTag = "reports_share_app_button"
                )
                ActionButton(text = "📄 PDF", onClick = onPrintPdf, testTag = "btn_pdf_report")
                ActionButton(text = "✉️ Gmail Backup", onClick = onGmailBackup, testTag = "btn_gmail_backup")
                ActionButton(text = "💾 JSON", onClick = onExportJson, testTag = "btn_json_export")
                ActionButton(text = "♻️ Restore", onClick = onImportJson, testTag = "btn_json_restore")
                ActionButton(text = "🗑️ Clear", onClick = onClearAll, testTag = "btn_clear_data", isDestructive = true)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Period Selector Tabs (Daily, Weekly, Monthly, Yearly)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ReportPeriod.entries.forEach { p ->
                    val isSelected = p == period
                    val bg = if (isSelected) RainbowCyan else MaterialTheme.colorScheme.surfaceVariant
                    val textColor = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = bg,
                        border = if (isSelected) null else CardDefaults.outlinedCardBorder(),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onPeriodChanged(p) }
                            .testTag("period_tab_${p.code}")
                    ) {
                        Text(
                            text = p.getLocalizedLabel(lang),
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = textColor,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Report Summary Card
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = CardDefaults.outlinedCardBorder(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    val totalSum = periodEntries.sumOf { it.value }
                    val formattedSum = if (totalSum % 1.0 == 0.0) {
                        totalSum.toInt().toString()
                    } else {
                        String.format("%.1f", totalSum)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${period.getLocalizedLabel(lang)}: ${periodEntries.size} ${AppStrings.records(lang)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${AppStrings.total(lang)}: $formattedSum",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RainbowCyan
                        )
                    }

                    if (periodEntries.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        val categoryGroups = periodEntries.groupBy { it.categoryId }

                        categoryGroups.entries.take(5).forEach { (catId, items) ->
                            val cat = ALL_CATEGORIES.find { it.id == catId }
                            val sum = items.sumOf { it.value }
                            val fraction = if (totalSum > 0) (sum / totalSum).toFloat().coerceIn(0f, 1f) else 0f

                            Column(modifier = Modifier.padding(vertical = 3.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${cat?.icon ?: "📌"} ${cat?.getLocalizedName(lang) ?: catId}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    val formattedCatSum = if (sum % 1.0 == 0.0) sum.toInt().toString() else String.format("%.1f", sum)
                                    Text(
                                        text = "$formattedCatSum ${cat?.unit ?: ""} (${items.size})",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                LinearProgressIndicator(
                                    progress = { fraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp)),
                                    color = RainbowCyan,
                                    trackColor = MaterialTheme.colorScheme.surface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionButton(
    text: String,
    onClick: () -> Unit,
    testTag: String,
    isDestructive: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isDestructive) RainbowRed.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
        border = CardDefaults.outlinedCardBorder(),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isDestructive) RainbowRed else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}
