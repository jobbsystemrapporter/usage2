package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AlertRule
import com.example.ui.theme.*
import com.example.ui.viewmodel.AiUsageViewModel

@Composable
fun AlertsScreen(
    viewModel: AiUsageViewModel
) {
    val alerts by viewModel.alertRules.collectAsState()
    val providers by viewModel.providers.collectAsState()
    val allAccounts by viewModel.allAccounts.collectAsState()

    var showAddAlertForm by remember { mutableStateOf(false) }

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
                    color = WarningNeon,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Usage Alerts",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
            }
            
            Button(
                onClick = { showAddAlertForm = !showAddAlertForm },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (showAddAlertForm) BorderColor else WarningNeon,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(if (showAddAlertForm) Icons.Default.Close else Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (showAddAlertForm) "Close" else "Add Alert", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Expandable Form
        AnimatedVisibility(
            visible = showAddAlertForm,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Box(modifier = Modifier.padding(bottom = 16.dp)) {
                AddAlertForm(
                    providers = providers,
                    allAccounts = allAccounts,
                    onCreate = { providerId, accountId, threshold, type ->
                        viewModel.addAlertRule(providerId, accountId, threshold, type)
                        showAddAlertForm = false
                    }
                )
            }
        }

        // Active Alerts summary banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(WarningNeon.copy(alpha = 0.15f))
                .border(1.dp, WarningNeon.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = WarningNeon)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Limit rules are evaluated automatically during manual logging and live session timer increments.",
                    fontSize = 12.sp,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Alerts list header
        Text(
            "ACTIVE THRESHOLDS & ALERTS",
            fontSize = 11.sp,
            color = TextSecondary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        
        Spacer(modifier = Modifier.height(10.dp))

        if (alerts.isEmpty()) {
            EmptyAlertsCard()
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                alerts.forEach { rule ->
                    val prov = providers.find { it.providerId == rule.providerId }
                    AlertRuleItem(
                        rule = rule,
                        providerShortCode = prov?.shortCode ?: "CUS",
                        onToggle = { viewModel.toggleAlertRule(rule) },
                        onDelete = { viewModel.deleteAlertRule(rule.alertId) }
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAlertForm(
    providers: List<com.example.domain.model.AiProvider>,
    allAccounts: List<com.example.domain.model.ProviderAccount>,
    onCreate: (providerId: String, accountId: String, threshold: Float, type: String) -> Unit
) {
    var selectedProvider by remember { mutableStateOf(providers.firstOrNull()?.providerId ?: "gemini") }
    val filteredAccounts = allAccounts.filter { it.providerId == selectedProvider }
    var selectedAccount by remember { mutableStateOf(filteredAccounts.firstOrNull()?.accountId ?: "") }
    
    // alertType: "daily", "weekly", "monthly", "cost", "tokens", "session"
    var alertType by remember { mutableStateOf("weekly") }
    var thresholdValue by remember { mutableStateOf("80") }

    LaunchedEffect(selectedProvider) {
        selectedAccount = allAccounts.filter { it.providerId == selectedProvider }.firstOrNull()?.accountId ?: ""
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text("CREATE ALERT RULE", fontSize = 11.sp, color = WarningNeon, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            // Selector row
            Text("Provider", fontSize = 11.sp, color = TextSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                providers.forEach { p ->
                    val isChosen = p.providerId == selectedProvider
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isChosen) WarningNeon.copy(alpha = 0.2f) else DarkSurfaceElevated)
                            .border(1.dp, if (isChosen) WarningNeon else BorderColor, RoundedCornerShape(8.dp))
                            .clickable { selectedProvider = p.providerId }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(p.displayName, color = if (isChosen) WarningNeon else TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Alert Type
            Text("Alert Type / Interval", fontSize = 11.sp, color = TextSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val types = listOf("daily" to "Daily %", "weekly" to "Weekly %", "monthly" to "Monthly %", "cost" to "Cost ($)", "tokens" to "Tokens count")
                types.forEach { t ->
                    val isChosen = t.first == alertType
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isChosen) WarningNeon.copy(alpha = 0.2f) else DarkSurfaceElevated)
                            .border(1.dp, if (isChosen) WarningNeon else BorderColor, RoundedCornerShape(8.dp))
                            .clickable { alertType = t.first }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(t.second, color = if (isChosen) WarningNeon else TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Threshold Input
            OutlinedTextField(
                value = thresholdValue,
                onValueChange = { thresholdValue = it },
                label = { Text("Threshold Limit (e.g. 85 for %, or credit amount)", color = TextSecondary) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("alert_threshold_input"),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WarningNeon,
                    unfocusedBorderColor = BorderColor,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val threshold = thresholdValue.toFloatOrNull() ?: 80f
                    onCreate(selectedProvider, selectedAccount, threshold, alertType)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("save_alert_button"),
                colors = ButtonDefaults.buttonColors(containerColor = WarningNeon, contentColor = Color.Black),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("CREATE THRESHOLD RULE", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AlertRuleItem(
    rule: AlertRule,
    providerShortCode: String,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(DarkSurface)
            .border(1.dp, BorderColor.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(WarningNeon.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(providerShortCode, color = WarningNeon, fontSize = 11.sp, fontWeight = FontWeight.Black)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                val label = when (rule.alertType) {
                    "daily" -> "Daily limit exceed trigger"
                    "weekly" -> "Weekly limit exceed trigger"
                    "monthly" -> "Monthly limit exceed trigger"
                    "cost" -> "Monthly spending threshold"
                    "tokens" -> "Single-session token limit"
                    else -> "Limit trigger alert"
                }
                
                Text(label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                
                val valStr = if (rule.alertType == "cost") {
                    String.format("$%.2f limit", rule.thresholdPercent)
                } else if (rule.alertType == "tokens") {
                    "${rule.thresholdPercent.toInt()} tokens threshold"
                } else {
                    "${rule.thresholdPercent.toInt()}% usage load"
                }
                Text(valStr, fontSize = 12.sp, color = TextSecondary)
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(
                checked = rule.enabled,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = WarningNeon,
                    checkedTrackColor = WarningNeon.copy(alpha = 0.4f),
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = DarkSurfaceElevated
                )
            )
            
            Spacer(modifier = Modifier.width(4.dp))

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete alert", tint = DangerNeon)
            }
        }
    }
}

@Composable
fun EmptyAlertsCard() {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.NotificationsOff, contentDescription = null, modifier = Modifier.size(40.dp), tint = TextSecondary)
            Spacer(modifier = Modifier.height(10.dp))
            Text("No alert rules active.", color = TextPrimary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Set triggers for daily, weekly, or monthly limit percentages to monitor spending.", color = TextSecondary, fontSize = 12.sp, textAlign = TextAlign.Center)
        }
    }
}
