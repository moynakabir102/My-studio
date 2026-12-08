package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ActivityEntry
import com.example.model.ALL_CATEGORIES
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.ui.theme.RainbowBrush
import com.example.ui.theme.RainbowCyan
import com.example.ui.theme.RainbowGreen
import com.example.ui.theme.RainbowOrange
import com.example.ui.theme.RainbowPurple
import com.example.ui.theme.RainbowRed
import com.example.ui.theme.RainbowYellow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@Composable
fun SpotRoadMapSection(
    entries: List<ActivityEntry>,
    lang: AppLanguage,
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    // Extract all distinct spots (ignoring blanks, or providing a default if completely empty)
    val distinctSpots = remember(entries) {
        val list = entries.map { it.location.trim() }
            .filter { it.isNotBlank() }
            .distinct()
        if (list.isEmpty()) {
            listOf("City Park", "Stadium Track", "Central Station", "Home Point")
        } else {
            list
        }
    }

    var selectedSpotIndex by remember(distinctSpots) { mutableIntStateOf(0) }
    val currentSpot = distinctSpots.getOrElse(selectedSpotIndex) { distinctSpots.firstOrNull() ?: "Current Spot" }

    // Entries logged at this specific spot
    val spotEntries = remember(entries, currentSpot) {
        entries.filter { it.location.equals(currentSpot, ignoreCase = true) }
    }

    val totalSpotValue = remember(spotEntries) {
        spotEntries.sumOf { it.value }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("spot_road_map_section"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Rainbow top line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(RainbowBrush, RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = AppStrings.spotRoadMapTitle(lang),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = AppStrings.spotRoadMapSubtitle(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = RainbowCyan.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "${distinctSpots.size} Spots",
                        color = RainbowCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Spot Selector Tabs / Pills
            Text(
                text = "📍 " + AppStrings.spotSelectPrompt(lang) + ":",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                distinctSpots.forEachIndexed { index, spotName ->
                    val isSelected = index == selectedSpotIndex
                    val spotVisits = entries.count { it.location.equals(spotName, ignoreCase = true) }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) RainbowCyan else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (isSelected) null else CardDefaults.outlinedCardBorder(),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedSpotIndex = index }
                            .testTag("spot_pill_$index")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "📍",
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = spotName,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface
                            )
                            if (spotVisits > 0) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSelected) Color.Black.copy(alpha = 0.2f) else RainbowCyan.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "$spotVisits",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.Black else RainbowCyan,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Dedicated Road Map Canvas Card for this specific spot
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = CardDefaults.outlinedCardBorder(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    // Header of the active spot road map
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Place,
                                contentDescription = null,
                                tint = RainbowRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = currentSpot,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = RainbowGreen.copy(alpha = 0.15f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(RainbowGreen, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = AppStrings.liveRouteStatus(lang),
                                    fontSize = 10.sp,
                                    color = RainbowGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Stylized Road Map Canvas with roads, crossings, waypoint routes, and destination
                    SpotRoadMapCanvas(
                        spotName = currentSpot,
                        spotEntries = spotEntries,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Road Waypoints & Stats summary
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = AppStrings.totalTimeAtSpot(lang),
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val valStr = if (totalSpotValue % 1.0 == 0.0) totalSpotValue.toInt().toString() else String.format("%.1f", totalSpotValue)
                            Text(
                                text = "$valStr hrs • ${spotEntries.size} activities",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = RainbowCyan
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Copy location name / coordinates button
                            OutlinedButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(currentSpot))
                                    onShowMessage("📍 $currentSpot কপি করা হয়েছে!")
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy Spot",
                                    modifier = Modifier.size(14.dp)
                                )
                            }

                            // Open in Google Maps button
                            Button(
                                onClick = {
                                    try {
                                        val geoUri = Uri.parse("geo:0,0?q=" + Uri.encode(currentSpot))
                                        val mapIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
                                            setPackage("com.google.android.apps.maps")
                                        }
                                        if (mapIntent.resolveActivity(context.packageManager) != null) {
                                            context.startActivity(mapIntent)
                                        } else {
                                            // Fallback to web maps
                                            val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(currentSpot))
                                            context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
                                        }
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Map link: ${e.message}", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RainbowCyan,
                                    contentColor = Color.Black
                                ),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Directions,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = AppStrings.openInGoogleMaps(lang),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Waypoints list at this spot
                    if (spotEntries.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "🛣️ " + AppStrings.spotWaypoints(lang) + ":",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            spotEntries.take(3).forEachIndexed { i, entry ->
                                val cat = ALL_CATEGORIES.find { it.id == entry.categoryId }
                                val timeFormat = SimpleDateFormat("h:mm a, MMM d", Locale.getDefault()).format(Date(entry.timestamp))

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = CardDefaults.outlinedCardBorder(),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(text = cat?.icon ?: "📌", fontSize = 14.sp)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Column {
                                                Text(
                                                    text = entry.label,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${entry.value} ${cat?.unit ?: ""} • $timeFormat",
                                                    fontSize = 9.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Text(
                                            text = "Point #${i + 1}",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = RainbowOrange
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Draws a dedicated, highly visual road map for a specific spot.
 * Features:
 * - Multi-lane roads (Avenues, Cross streets, Ring road)
 * - Dashed center road dividers
 * - Waypoint navigation route with glowing gradient line
 * - Compass Rose (N, S, E, W)
 * - Street Name text banners
 * - Destination Radar Pin with outer pulse rings
 */
@Composable
fun SpotRoadMapCanvas(
    spotName: String,
    spotEntries: List<ActivityEntry>,
    modifier: Modifier = Modifier
) {
    // Generate deterministic seed based on spot name for consistent road variations
    val seed = remember(spotName) { abs(spotName.hashCode()) }

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0F172A))
    ) {
        val w = size.width
        val h = size.height

        // 1. Draw subtle background terrain grid
        val gridColor = Color(0xFF1E293B)
        val gridSize = 24.dp.toPx()
        var curX = 0f
        while (curX < w) {
            drawLine(
                color = gridColor,
                start = Offset(curX, 0f),
                end = Offset(curX, h),
                strokeWidth = 1f
            )
            curX += gridSize
        }
        var curY = 0f
        while (curY < h) {
            drawLine(
                color = gridColor,
                start = Offset(0f, curY),
                end = Offset(w, curY),
                strokeWidth = 1f
            )
            curY += gridSize
        }

        // 2. Draw Secondary Roads (Dark Grey Roadbeds)
        val roadBedColor = Color(0xFF1E2638)
        val roadBorderColor = Color(0xFF334155)
        val mainRoadWidth = 26.dp.toPx()
        val crossRoadWidth = 18.dp.toPx()

        val crossY1 = h * 0.32f
        val crossY2 = h * 0.72f
        val crossX1 = w * 0.28f
        val crossX2 = w * 0.75f

        // Horizontal Secondary Roads
        drawRoadLine(roadBedColor, roadBorderColor, Offset(0f, crossY1), Offset(w, crossY1), crossRoadWidth)
        drawRoadLine(roadBedColor, roadBorderColor, Offset(0f, crossY2), Offset(w, crossY2), crossRoadWidth)

        // Vertical Secondary Roads
        drawRoadLine(roadBedColor, roadBorderColor, Offset(crossX1, 0f), Offset(crossX1, h), crossRoadWidth)
        drawRoadLine(roadBedColor, roadBorderColor, Offset(crossX2, 0f), Offset(crossX2, h), crossRoadWidth)

        // 3. Primary Diagonal/Curved Highway leading into Spot Hub
        val primaryRoadPath = Path().apply {
            val startPt = Offset(30f, h - 20f)
            val ctrl1 = Offset(w * 0.35f, h * 0.85f)
            val ctrl2 = Offset(w * 0.40f, h * 0.45f)
            val targetPt = Offset(w * 0.68f, h * 0.38f)

            moveTo(startPt.x, startPt.y)
            cubicTo(ctrl1.x, ctrl1.y, ctrl2.x, ctrl2.y, targetPt.x, targetPt.y)
        }

        // Highway border & asphalt
        drawPath(
            path = primaryRoadPath,
            color = Color(0xFF334155),
            style = Stroke(width = mainRoadWidth + 4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = primaryRoadPath,
            color = Color(0xFF172033),
            style = Stroke(width = mainRoadWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Highway dashed yellow divider line
        drawPath(
            path = primaryRoadPath,
            color = Color(0xFFFFD000).copy(alpha = 0.6f),
            style = Stroke(
                width = 2f,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            )
        )

        // 4. Highlighted Navigation Route (Cyan to Rainbow Gradient)
        val routePath = Path().apply {
            moveTo(40f, h - 20f)
            cubicTo(w * 0.35f, h * 0.85f, w * 0.40f, h * 0.45f, w * 0.68f, h * 0.38f)
        }

        // Glowing outer route aura
        drawPath(
            path = routePath,
            color = RainbowCyan.copy(alpha = 0.25f),
            style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Bright route line
        drawPath(
            path = routePath,
            brush = Brush.linearGradient(
                colors = listOf(RainbowOrange, RainbowYellow, RainbowCyan),
                start = Offset(40f, h - 20f),
                end = Offset(w * 0.68f, h * 0.38f)
            ),
            style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // 5. Checkpoint circles along the road
        val checkpoints = listOf(
            Offset(40f, h - 20f) to "Start",
            Offset(w * 0.36f, h * 0.68f) to "Gate",
            Offset(w * 0.48f, h * 0.46f) to "Station"
        )

        checkpoints.forEachIndexed { idx, (pt, label) ->
            drawCircle(color = Color.Black, radius = 7.dp.toPx(), center = pt)
            drawCircle(color = RainbowCyan, radius = 5.dp.toPx(), center = pt)
            drawCircle(color = Color.White, radius = 2.dp.toPx(), center = pt)

            val paint = android.graphics.Paint().apply {
                this.color = android.graphics.Color.LTGRAY
                textSize = 20f
                isFakeBoldText = true
            }
            drawContext.canvas.nativeCanvas.drawText(label, pt.x + 12f, pt.y + 4f, paint)
        }

        // 6. Destination Spot Pin (Target Hub)
        val destPt = Offset(w * 0.68f, h * 0.38f)

        // Radar pulse wave
        drawCircle(
            color = RainbowRed.copy(alpha = 0.2f),
            radius = 24.dp.toPx(),
            center = destPt
        )
        drawCircle(
            color = RainbowRed.copy(alpha = 0.4f),
            radius = 16.dp.toPx(),
            center = destPt
        )
        // Main target circle
        drawCircle(
            color = RainbowRed,
            radius = 9.dp.toPx(),
            center = destPt
        )
        drawCircle(
            color = Color.White,
            radius = 4.dp.toPx(),
            center = destPt
        )

        // Destination Callout Badge
        val badgeW = 120.dp.toPx()
        val badgeH = 26.dp.toPx()
        val badgeLeft = (destPt.x - badgeW / 2f).coerceIn(10f, w - badgeW - 10f)
        val badgeTop = destPt.y - 36.dp.toPx()

        drawRoundRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(badgeLeft, badgeTop),
            size = Size(badgeW, badgeH),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
        )
        drawRoundRect(
            color = RainbowRed,
            topLeft = Offset(badgeLeft, badgeTop),
            size = Size(badgeW, badgeH),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
            style = Stroke(width = 1.5.dp.toPx())
        )

        val textPaint = android.graphics.Paint().apply {
            this.color = android.graphics.Color.WHITE
            textSize = 22f
            textAlign = android.graphics.Paint.Align.CENTER
            isFakeBoldText = true
        }
        val cleanName = if (spotName.length > 12) spotName.take(10) + ".." else spotName
        drawContext.canvas.nativeCanvas.drawText(
            "📍 $cleanName",
            badgeLeft + badgeW / 2f,
            badgeTop + badgeH * 0.68f,
            textPaint
        )

        // 7. Street Name Text on the secondary roads
        val streetPaint = android.graphics.Paint().apply {
            this.color = android.graphics.Color.DKGRAY
            textSize = 18f
            isFakeBoldText = false
        }
        drawContext.canvas.nativeCanvas.drawText("Main Blvd", 14f, crossY1 - 4f, streetPaint)
        drawContext.canvas.nativeCanvas.drawText("Ringway Rd", 14f, crossY2 - 4f, streetPaint)

        // 8. Compass Rose in top-right
        val compassCenter = Offset(w - 24.dp.toPx(), 24.dp.toPx())
        drawCircle(color = Color(0xFF1E293B), radius = 14.dp.toPx(), center = compassCenter)
        val compassPaint = android.graphics.Paint().apply {
            this.color = android.graphics.Color.CYAN
            textSize = 18f
            textAlign = android.graphics.Paint.Align.CENTER
            isFakeBoldText = true
        }
        drawContext.canvas.nativeCanvas.drawText("N", compassCenter.x, compassCenter.y + 6f, compassPaint)
    }
}

private fun DrawScope.drawRoadLine(
    bedColor: Color,
    borderColor: Color,
    start: Offset,
    end: Offset,
    width: Float
) {
    // Road Border
    drawLine(
        color = borderColor,
        start = start,
        end = end,
        strokeWidth = width + 2f,
        cap = StrokeCap.Square
    )
    // Road Asphalt
    drawLine(
        color = bedColor,
        start = start,
        end = end,
        strokeWidth = width,
        cap = StrokeCap.Square
    )
    // Dashed center divider
    drawLine(
        color = Color(0xFF475569).copy(alpha = 0.5f),
        start = start,
        end = end,
        strokeWidth = 1.5f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
    )
}
