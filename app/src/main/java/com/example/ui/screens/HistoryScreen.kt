package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.mock.MockData
import com.example.domain.model.ManualUsageEntry
import com.example.ui.theme.*
import com.example.ui.viewmodel.AiUsageViewModel

@Composable
fun HistoryScreen(
    viewModel: AiUsageViewModel,
    onAddUsageClick: () -> Unit
) {
    val manualEntries by viewModel.manualEntries.collectAsState()
    val providers by viewModel.providers.collectAsState()
    
    var selectedFilterProvider by remember { mutableStateOf("all") }
    
    val filteredEntries = if (selectedFilterProvider == "all") {
        manualEntries
    } else {
        manualEntries.filter { it.providerId == selectedFilterProvider }
    }.sortedByDescending { it.date }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "AI USAGE WATCH",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryNeon,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Usage History",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
            }
            
            IconButton(
                onClick = onAddUsageClick,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PrimaryNeon.copy(alpha = 0.15f))
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Entry", tint = PrimaryNeon)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Quick Totals Summary Card
        HistorySummaryCard(entries = manualEntries)

        Spacer(modifier = Modifier.height(16.dp))

        // Custom 7-Day Usage Pillar Chart
        WeeklyUsageChartCard()

        Spacer(modifier = Modifier.height(16.dp))

        // Custom 30-Day Cost Flowing Line Chart
        MonthlyCostLineChartCard()

        Spacer(modifier = Modifier.height(24.dp))

        // Filter and List Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "TRANSACTION LOGS",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = SecondaryNeon,
                letterSpacing = 1.sp
            )
            
            // Minimal filter chip indicator
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterTabChip("ALL", selectedFilterProvider == "all", onClick = { selectedFilterProvider = "all" })
                providers.forEach { p ->
                    FilterTabChip(
                        p.shortCode,
                        selectedFilterProvider == p.providerId,
                        onClick = { selectedFilterProvider = p.providerId }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // List of entries
        if (filteredEntries.isEmpty()) {
            EmptyStateLogsCard()
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filteredEntries.forEach { entry ->
                    val prov = providers.find { it.providerId == entry.providerId }
                    HistoryLogItem(
                        entry = entry,
                        providerName = prov?.displayName ?: entry.providerId.uppercase(),
                        providerShortCode = prov?.shortCode ?: "CUS",
                        onDelete = { viewModel.deleteManualEntry(entry.entryId) }
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun FilterTabChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) PrimaryNeon.copy(alpha = 0.2f) else DarkSurfaceElevated)
            .border(1.dp, if (isSelected) PrimaryNeon else BorderColor, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) PrimaryNeon else TextSecondary
        )
    }
}

@Composable
fun HistorySummaryCard(entries: List<ManualUsageEntry>) {
    val totalCost = entries.sumOf { it.costUsd }
    val totalInput = entries.sumOf { it.tokensInput }
    val totalOutput = entries.sumOf { it.tokensOutput }
    val totalTokens = totalInput + totalOutput + entries.sumOf { it.cacheTokens + it.reasoningTokens }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("TOTAL ACCUMULATED SAVINGS & USE", fontSize = 10.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = String.format("$%.2f", totalCost),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                    Text(" spent in app", fontSize = 12.sp, color = TextSecondary, modifier = Modifier.padding(bottom = 6.dp, start = 4.dp))
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${formatTokens(totalTokens)} tokens processes over ${entries.size} logs.",
                    fontSize = 11.sp,
                    color = AccentNeon,
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AccentNeon.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.QueryStats, contentDescription = null, tint = AccentNeon, modifier = Modifier.size(26.dp))
            }
        }
    }
}

@Composable
fun WeeklyUsageChartCard() {
    val data = MockData.sevenDayUsageData

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                "7-DAY PROVIDER LOAD IN %",
                fontSize = 11.sp,
                color = PrimaryNeon,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(20.dp))

            // Canvas Drawing
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                
                val columns = data.keys.toList()
                val colWidth = canvasWidth / columns.size
                
                // Draw grid guides
                for (i in 1..3) {
                    val y = canvasHeight * (i / 4f)
                    drawLine(
                        color = BorderColor.copy(alpha = 0.2f),
                        start = Offset(0f, y),
                        end = Offset(canvasWidth, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                columns.forEachIndexed { index, day ->
                    val providersMap = data[day] ?: emptyMap()
                    // Sum usage percentage for presentation
                    val totalUsage = providersMap.values.sum().coerceAtMost(100f)
                    
                    val barHeight = (totalUsage / 100f) * (canvasHeight - 30.dp.toPx())
                    val barWidth = 14.dp.toPx()
                    
                    val x = (index * colWidth) + (colWidth / 2f) - (barWidth / 2f)
                    val y = canvasHeight - 20.dp.toPx() - barHeight

                    // Draw cylindrical shadow pillar background
                    drawRoundRect(
                        color = BorderColor.copy(alpha = 0.1f),
                        topLeft = Offset(x, 0f),
                        size = Size(barWidth, canvasHeight - 20.dp.toPx()),
                        cornerRadius = CornerRadius(barWidth / 2, barWidth / 2)
                    )

                    // Draw neon pillar foreground
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(PrimaryNeon, SecondaryNeon)
                        ),
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight.coerceAtLeast(4.dp.toPx())),
                        cornerRadius = CornerRadius(barWidth / 2, barWidth / 2)
                    )
                }
            }
            
            // X-axis text
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                data.keys.forEach { day ->
                    Text(
                        text = day,
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(36.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun MonthlyCostLineChartCard() {
    val costs = MockData.thirtyDayCostData

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                "30-DAY ESTIMATED SPENDING TREND",
                fontSize = 11.sp,
                color = AccentNeon,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(20.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                
                val maxCost = costs.maxOrNull() ?: 1.0
                val colWidth = canvasWidth / (costs.size - 1)
                
                val points = costs.mapIndexed { index, valCost ->
                    val x = index * colWidth
                    val ratio = valCost / maxCost
                    val y = canvasHeight - 15.dp.toPx() - (ratio * (canvasHeight - 30.dp.toPx())).toFloat()
                    Offset(x, y)
                }

                // Create fill path
                val fillPath = Path().apply {
                    moveTo(0f, canvasHeight - 15.dp.toPx())
                    points.forEach { lineTo(it.x, it.y) }
                    lineTo(canvasWidth, canvasHeight - 15.dp.toPx())
                    close()
                }

                // Draw gradient under-shade
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(AccentNeon.copy(alpha = 0.25f), Color.Transparent)
                    )
                )

                // Create stroke line path
                val linePath = Path().apply {
                    points.forEachIndexed { i, pt ->
                        if (i == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                    }
                }

                // Draw glowing line
                drawPath(
                    path = linePath,
                    color = AccentNeon,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("30 Days Ago", fontSize = 10.sp, color = TextSecondary)
                Text("Today", fontSize = 10.sp, color = AccentNeon, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun HistoryLogItem(
    entry: ManualUsageEntry,
    providerName: String,
    providerShortCode: String,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(DarkSurface)
            .border(1.dp, BorderColor.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
            .clickable { expanded = !expanded }
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circle Avatar for Provider code
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(PrimaryNeon.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = providerShortCode,
                    color = PrimaryNeon,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column {
                Text(
                    text = providerName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                
                Text(
                    text = if (entry.notes.isNotEmpty()) entry.notes else "Manual tracking logging",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    maxLines = if (expanded) Int.MAX_VALUE else 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (expanded) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Inputs: ${entry.tokensInput} • Outputs: ${entry.tokensOutput}\nCache: ${entry.cacheTokens} • Reasoning: ${entry.reasoningTokens}",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        lineHeight = 15.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Delete Entry",
                        fontSize = 11.sp,
                        color = DangerNeon,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable(onClick = onDelete)
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }
        
        Column(horizontalAlignment = Alignment.End) {
            val total = entry.tokensInput + entry.tokensOutput + entry.cacheTokens + entry.reasoningTokens
            Text(
                text = if (total > 0) formatTokens(total) else "No tokens",
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
            Text(
                text = String.format("$%.4f", entry.costUsd),
                fontSize = 11.sp,
                color = PrimaryNeon,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun EmptyStateLogsCard() {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.HourglassEmpty, contentDescription = null, modifier = Modifier.size(40.dp), tint = TextSecondary)
            Spacer(modifier = Modifier.height(10.dp))
            Text("No usage logs matching this filter.", color = TextPrimary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Tap the + icon to record model tokens and costs.", color = TextSecondary, fontSize = 12.sp, textAlign = TextAlign.Center)
        }
    }
}
