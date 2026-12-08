package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ActivityEntry
import com.example.model.ALL_CATEGORIES
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.ui.theme.RainbowBrush
import com.example.ui.theme.RainbowCyan
import com.example.ui.theme.RainbowGradientList
import com.example.ui.theme.RainbowPurple
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VisualMapSection(
    entries: List<ActivityEntry>,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    var selectedPointIndex by remember { mutableStateOf<Int?>(null) }
    val displayPoints = remember(entries) {
        entries.sortedBy { it.timestamp }.takeLast(14)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header with Rainbow Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(RainbowBrush, RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = AppStrings.mapTitle(lang),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (displayPoints.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = RainbowCyan.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "${displayPoints.size} nodes",
                            color = RainbowCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (displayPoints.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🗺️", fontSize = 32.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = AppStrings.mapHint(lang),
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                // Interactive Canvas Chart & Path
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                        .padding(8.dp)
                ) {
                    val pointsCoords = remember(displayPoints) { mutableListOf<Offset>() }

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(154.dp)
                            .pointerInput(displayPoints) {
                                detectTapGestures { tapOffset ->
                                    val hitIndex = pointsCoords.indexOfFirst { offset ->
                                        (offset - tapOffset).getDistance() <= 36f
                                    }
                                    selectedPointIndex = if (hitIndex != -1) hitIndex else null
                                }
                            }
                    ) {
                        pointsCoords.clear()
                        val w = size.width
                        val h = size.height

                        val stepX = if (displayPoints.size > 1) {
                            (w - 60f) / (displayPoints.size - 1)
                        } else {
                            0f
                        }

                        val path = Path()
                        val computedPoints = mutableListOf<Offset>()

                        for (i in displayPoints.indices) {
                            val item = displayPoints[i]
                            val x = if (displayPoints.size == 1) w / 2f else 30f + i * stepX
                            val valueNorm = (item.value.coerceIn(0.1, 12.0) / 12.0).toFloat()
                            val y = 25f + ((i * 31f + valueNorm * 45f) % (h - 50f))
                            val offset = Offset(x, y)
                            computedPoints.add(offset)
                            pointsCoords.add(offset)
                        }

                        // Draw Rainbow connecting path
                        if (computedPoints.size > 1) {
                            path.moveTo(computedPoints[0].x, computedPoints[0].y)
                            for (i in 1 until computedPoints.size) {
                                val prev = computedPoints[i - 1]
                                val cur = computedPoints[i]
                                val cx = (prev.x + cur.x) / 2f
                                path.cubicTo(cx, prev.y, cx, cur.y, cur.x, cur.y)
                            }

                            drawPath(
                                path = path,
                                brush = RainbowBrush,
                                style = Stroke(
                                    width = 3.5.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }

                        // Draw nodes
                        for (i in computedPoints.indices) {
                            val pt = computedPoints[i]
                            val isSelected = selectedPointIndex == i
                            val color = RainbowGradientList[i % RainbowGradientList.size]

                            // Outer glow if selected
                            if (isSelected) {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.4f),
                                    radius = 16.dp.toPx(),
                                    center = pt
                                )
                            }

                            // Base Circle
                            drawCircle(
                                color = color,
                                radius = if (isSelected) 8.dp.toPx() else 6.dp.toPx(),
                                center = pt
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 2.5.dp.toPx(),
                                center = pt
                            )

                            // Draw label text on Canvas using nativeCanvas
                            val labelText = displayPoints[i].label.take(8)
                            val textPaint = android.graphics.Paint().apply {
                                this.color = android.graphics.Color.WHITE
                                textSize = 24f
                                textAlign = android.graphics.Paint.Align.CENTER
                                isFakeBoldText = true
                                setShadowLayer(3f, 0f, 1f, android.graphics.Color.BLACK)
                            }
                            drawContext.canvas.nativeCanvas.drawText(
                                labelText,
                                pt.x,
                                pt.y - 12.dp.toPx(),
                                textPaint
                            )
                        }
                    }
                }

                // Selected Node Inspector Card
                selectedPointIndex?.let { idx ->
                    if (idx in displayPoints.indices) {
                        val item = displayPoints[idx]
                        val cat = ALL_CATEGORIES.find { it.id == item.categoryId }
                        val timeStr = SimpleDateFormat("h:mm a, MMM d", Locale.getDefault()).format(Date(item.timestamp))

                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = cat?.icon ?: "📌", fontSize = 20.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${item.value} ${cat?.unit ?: ""} • $timeStr",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (item.location.isNotEmpty()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = RainbowCyan,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(
                                            text = item.location,
                                            fontSize = 11.sp,
                                            color = RainbowCyan,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Location trail pins
                val locations = remember(displayPoints) {
                    displayPoints.map { it.location }.filter { it.isNotBlank() }.distinct()
                }

                if (locations.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "📍 Location Journey Flow:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        locations.forEachIndexed { index, loc ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = CardDefaults.outlinedCardBorder()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "📍", fontSize = 10.sp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = loc,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                            if (index < locations.size - 1) {
                                Text(
                                    text = "→",
                                    fontSize = 12.sp,
                                    color = RainbowPurple,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
