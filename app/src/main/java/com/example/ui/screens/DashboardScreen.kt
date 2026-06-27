package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AiProvider
import com.example.domain.model.UsageSnapshot
import com.example.ui.theme.*
import com.example.ui.viewmodel.AiUsageViewModel

@Composable
fun DashboardScreen(
    viewModel: AiUsageViewModel,
    onStartSessionClick: () -> Unit,
    onAddUsageClick: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val providers by viewModel.providers.collectAsState()
    val selectedProviderId by viewModel.selectedProviderId.collectAsState()
    val snapshot by viewModel.selectedProviderSnapshot.collectAsState()
    
    val bestTool by viewModel.bestToolRecommendation.collectAsState()
    val avoidList by viewModel.bestToolAvoidList.collectAsState()
    val insights by viewModel.bestToolInsights.collectAsState()

    val currentProvider = providers.find { it.providerId == selectedProviderId }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddUsageClick,
                containerColor = PrimaryNeon,
                contentColor = Color(0xFF020617),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("add_usage_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Spara användning manuellt")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBg)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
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
                        text = "Dashboard",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                }
                
                // Status Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSurfaceElevated)
                        .clickable { onNavigateToSettings() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(AccentNeon)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("SECURE STORE", fontSize = 10.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Compact Provider Tabs
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(providers) { provider ->
                    ProviderTab(
                        provider = provider,
                        isSelected = provider.providerId == selectedProviderId,
                        onClick = { viewModel.selectProvider(provider.providerId) }
                    )
                }
            }

            if (currentProvider == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PrimaryNeon)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Smart Recommendation Panel
                    BestToolWidget(bestTool = bestTool, avoidList = avoidList, insights = insights)

                    // Active Provider Status Banner
                    ProviderStatusBanner(provider = currentProvider, snapshot = snapshot)

                    // Snapshot Grid Layout
                    if (snapshot != null) {
                        val snap = snapshot!!
                        
                        // Row 1: 5-Hour circular session limit & reset
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                CircularLimitCard(
                                    title = "5-Hour Limit",
                                    percent = snap.fiveHourUsagePercent,
                                    resetText = snap.fiveHourResetText,
                                    subtitle = "Active context window"
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                LinearLimitCard(
                                    title = "Daily Usage",
                                    percent = snap.dailyUsagePercent,
                                    resetText = snap.dailyResetText,
                                    icon = Icons.Default.Today
                                )
                            }
                        }

                        // Row 2: Weekly Limit & Monthly Usage
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                LinearLimitCard(
                                    title = "Weekly Limit",
                                    percent = snap.weeklyUsagePercent,
                                    resetText = snap.weeklyResetText,
                                    icon = Icons.Default.DateRange
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                LinearLimitCard(
                                    title = "Monthly Usage",
                                    percent = snap.monthlyUsagePercent,
                                    resetText = snap.monthlyResetText,
                                    icon = Icons.Default.CalendarMonth
                                )
                            }
                        }

                        // Row 3: Monthly Cost & Token Details
                        CostDetailsCard(snap = snap)
                        
                        TokenDetailsCard(snap = snap)

                        // Rate pace card and quick action to start session
                        QuickActionCard(
                            providerName = currentProvider.displayName,
                            connected = currentProvider.connected,
                            onStartSession = onStartSessionClick
                        )

                    } else {
                        // Unconnected / No snapshot state
                        UnconnectedProviderCard(
                            providerName = currentProvider.displayName,
                            onConnectClick = onNavigateToSettings
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
fun ProviderTab(
    provider: AiProvider,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundBrush = if (isSelected) {
        Brush.horizontalGradient(listOf(PrimaryNeon, SecondaryNeon))
    } else {
        Brush.horizontalGradient(listOf(DarkSurface, DarkSurface))
    }
    
    val textColor = if (isSelected) Color(0xFF020617) else TextSecondary
    val borderStroke = if (isSelected) null else BorderStroke(1.dp, BorderColor)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        border = borderStroke,
        color = Color.Transparent,
        modifier = Modifier
            .height(40.dp)
            .testTag("provider_tab_${provider.shortCode}")
    ) {
        Box(
            modifier = Modifier
                .background(backgroundBrush)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = provider.shortCode,
                color = textColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ProviderStatusBanner(provider: AiProvider, snapshot: UsageSnapshot?) {
    val usageColor = when {
        snapshot == null -> TextSecondary
        snapshot.weeklyUsagePercent >= 90f -> DangerNeon
        snapshot.weeklyUsagePercent >= 80f -> WarningNeon
        snapshot.weeklyUsagePercent >= 60f -> WarningNeon
        else -> AccentNeon
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(DarkSurface)
            .border(1.dp, BorderColor.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = provider.displayName.uppercase(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Text(
                    text = "STATUS: ${provider.connectionStatus.replace("_", " ").uppercase()}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = usageColor
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(usageColor.copy(alpha = 0.15f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (provider.connected) "CONNECTED" else "DISCONNECTED",
                    color = usageColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
fun CircularLimitCard(
    title: String,
    percent: Float,
    resetText: String,
    subtitle: String
) {
    val animatedPercent by animateFloatAsState(
        targetValue = percent,
        animationSpec = tween(1000)
    )
    
    val statusColor = getStatusColor(percent)

    GlassCard(modifier = Modifier.height(160.dp)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, fontSize = 13.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
            
            Box(
                modifier = Modifier.size(70.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(60.dp)) {
                    // Background path
                    drawArc(
                        color = BorderColor.copy(alpha = 0.3f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 5.dp.toPx())
                    )
                    // Foreground path
                    drawArc(
                        color = statusColor,
                        startAngle = -90f,
                        sweepAngle = (animatedPercent / 100f) * 360f,
                        useCenter = false,
                        style = Stroke(width = 6.dp.toPx())
                    )
                }
                Text(
                    text = "${percent.toInt()}%",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
            }
            
            Text(resetText, fontSize = 11.sp, color = statusColor, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun LinearLimitCard(
    title: String,
    percent: Float,
    resetText: String,
    icon: ImageVector
) {
    val animatedPercent by animateFloatAsState(
        targetValue = percent,
        animationSpec = tween(1000)
    )
    val statusColor = getStatusColor(percent)

    GlassCard(modifier = Modifier.height(160.dp)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 13.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = TextSecondary)
            }
            
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "${percent.toInt()}%",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                    Text("used", fontSize = 11.sp, color = TextSecondary, modifier = Modifier.padding(bottom = 6.dp))
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { animatedPercent / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = statusColor,
                    trackColor = BorderColor.copy(alpha = 0.3f),
                )
            }
            
            Text(resetText, fontSize = 11.sp, color = statusColor, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun CostDetailsCard(snap: UsageSnapshot) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("MONTHLY ACCUMULATED COST", fontSize = 11.sp, color = PrimaryNeon, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = String.format("$%.2f", snap.estimatedCostUsd),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    color = TextPrimary
                )
                Text("Estimated USD from manual logs and official APIs", fontSize = 11.sp, color = TextSecondary)
            }
            
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PrimaryNeon.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.AttachMoney, contentDescription = null, tint = PrimaryNeon, modifier = Modifier.size(32.dp))
            }
        }
    }
}

@Composable
fun TokenDetailsCard(snap: UsageSnapshot) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text("TOKEN TRANSACTION LOGS", fontSize = 11.sp, color = SecondaryNeon, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TokenStatColumn("Input", snap.tokenInput, Modifier.weight(1f))
                TokenStatColumn("Output", snap.tokenOutput, Modifier.weight(1f))
                TokenStatColumn("Cache", snap.tokenCache, Modifier.weight(1f))
                TokenStatColumn("Reasoning", snap.tokenReasoning, Modifier.weight(1f))
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = BorderColor.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Total Processed Tokens", fontSize = 13.sp, color = TextSecondary)
                Text(
                    text = formatTokens(snap.totalTokens),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
fun TokenStatColumn(label: String, amount: Long, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, fontSize = 11.sp, color = TextSecondary)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = formatTokens(amount),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
    }
}

@Composable
fun BestToolWidget(bestTool: String, avoidList: List<String>, insights: List<String>) {
    var expanded by remember { mutableStateOf(false) }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        PrimaryNeon.copy(alpha = 0.15f),
                        SecondaryNeon.copy(alpha = 0.05f)
                    )
                )
            )
            .border(1.dp, PrimaryNeon.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
            .clickable { expanded = !expanded }
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = PrimaryNeon,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "BEST TOOL RIGHT NOW",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryNeon,
                        letterSpacing = 1.sp
                    )
                }
                
                Icon(
                    if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Use: $bestTool",
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = TextPrimary
            )
            
            if (avoidList.isNotEmpty()) {
                Text(
                    text = "Avoid: ${avoidList.joinToString()}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DangerNeon,
                    modifier = Modifier.padding(top = 2.dp)
                )
            } else {
                Text(
                    text = "All other providers are safe to use",
                    fontSize = 12.sp,
                    color = AccentNeon,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Divider(color = BorderColor.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "DECISION ENGINE INSIGHTS",
                        fontSize = 10.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    insights.forEach { insight ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryNeon)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(insight, fontSize = 12.sp, color = TextPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionCard(
    providerName: String,
    connected: Boolean,
    onStartSession: () -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text("QUICK ACTION", fontSize = 11.sp, color = AccentNeon, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Work on a project? Start a live tracked timer session using $providerName.",
                fontSize = 14.sp,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(14.dp))
            
            Button(
                onClick = onStartSession,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("quick_start_session_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentNeon,
                    contentColor = Color(0xFF020617)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("START WORK SESSION", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun UnconnectedProviderCard(providerName: String, onConnectClick: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.LinkOff, contentDescription = null, modifier = Modifier.size(48.dp), tint = TextSecondary)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "$providerName is not connected",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Add an API key in settings or use manual tracking to monitor usage logs.",
                fontSize = 12.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onConnectClick,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = Color.Black),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Configure Connection", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val cardModifier = if (onClick != null) {
        modifier.clickable(onClick = onClick)
    } else {
        modifier
    }
    
    Box(
        modifier = cardModifier
            .clip(RoundedCornerShape(24.dp))
            .background(DarkSurface)
            .drawBehind {
                // Subtle glowing radial gradient in the top-right corner to match the blur effect
                val glowRadius = size.minDimension * 0.6f
                val glowCenter = Offset(size.width * 0.95f, size.height * 0.05f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x2206B6D4), // Soft Cyan glow
                            Color.Transparent
                        ),
                        center = glowCenter,
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = glowCenter
                )
            }
            .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
    ) {
        content()
    }
}

fun getStatusColor(percent: Float): Color {
    return when {
        percent < 60f -> AccentNeon
        percent < 80f -> WarningNeon
        percent < 90f -> WarningNeon
        else -> DangerNeon
    }
}

fun formatTokens(tokens: Long): String {
    return when {
        tokens >= 1_000_000 -> String.format("%.1fM", tokens.toDouble() / 1_000_000.0)
        tokens >= 1_000 -> String.format("%.1fk", tokens.toDouble() / 1_000.0)
        else -> tokens.toString()
    }
}
