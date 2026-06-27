package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.AiUsageViewModel

@Composable
fun SettingsScreen(
    viewModel: AiUsageViewModel
) {
    val providers by viewModel.providers.collectAsState()
    val allAccounts by viewModel.allAccounts.collectAsState()

    var activeCategory by remember { mutableStateOf<String?>("privacy") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // Header
        Text(
            text = "AI USAGE WATCH",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryNeon,
            letterSpacing = 1.5.sp
        )
        Text(
            text = "Settings",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(20.dp))

        // Privacy First Card (Pristine focus)
        PrivacySummaryWidget()

        Spacer(modifier = Modifier.height(20.dp))

        // Expandable Settings Sections
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Category: API Connections
            SettingsCategoryHeader(
                title = "API CONNECTIONS & SECURE KEYS",
                icon = Icons.Default.VpnKey,
                isExpanded = activeCategory == "api_connections",
                onClick = { activeCategory = if (activeCategory == "api_connections") null else "api_connections" }
            )
            AnimatedVisibility(visible = activeCategory == "api_connections") {
                ApiKeysManagementBlock(providers = providers, viewModel = viewModel)
            }

            // Category: Billing Accounts
            SettingsCategoryHeader(
                title = "MULTI-ACCOUNT MANAGEMENT",
                icon = Icons.Default.Group,
                isExpanded = activeCategory == "billing_accounts",
                onClick = { activeCategory = if (activeCategory == "billing_accounts") null else "billing_accounts" }
            )
            AnimatedVisibility(visible = activeCategory == "billing_accounts") {
                AccountsManagementBlock(providers = providers, allAccounts = allAccounts, viewModel = viewModel)
            }

            // Category: Pricing grids
            SettingsCategoryHeader(
                title = "TOKEN MODEL PRICING GRID",
                icon = Icons.Default.ReceiptLong,
                isExpanded = activeCategory == "pricing_grid",
                onClick = { activeCategory = if (activeCategory == "pricing_grid") null else "pricing_grid" }
            )
            AnimatedVisibility(visible = activeCategory == "pricing_grid") {
                PricingGridBlock()
            }

            // Category: General Actions
            SettingsCategoryHeader(
                title = "EXPORT & LOCAL DELETION",
                icon = Icons.Default.Settings,
                isExpanded = activeCategory == "system_actions",
                onClick = { activeCategory = if (activeCategory == "system_actions") null else "system_actions" }
            )
            AnimatedVisibility(visible = activeCategory == "system_actions") {
                SystemActionsBlock(viewModel = viewModel)
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp))
    }
}

@Composable
fun SettingsCategoryHeader(
    title: String,
    icon: ImageVector,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DarkSurface)
            .border(1.dp, BorderColor.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = PrimaryNeon, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(title, fontSize = 12.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
        }
        Icon(
            if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun PrivacySummaryWidget() {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Shield, contentDescription = null, tint = AccentNeon, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("PRIVACY CONTEXT & SECURITY STATEMENT", fontSize = 12.sp, color = AccentNeon, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(14.dp))

            val clauses = listOf(
                "Only usage statistics are stored.",
                "Prompts are never stored.",
                "Code is never stored.",
                "Conversation content is never stored.",
                "API keys are stored securely on this device (Keychain / AES).",
                "You can delete all cloud data from settings instantly."
            )

            clauses.forEach { clause ->
                Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = AccentNeon, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(clause, fontSize = 12.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApiKeysManagementBlock(
    providers: List<com.example.domain.model.AiProvider>,
    viewModel: AiUsageViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        providers.filter { it.type == "official_api" || it.type == "custom_api" }.forEach { p ->
            var keyInput by remember { mutableStateOf("") }
            
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(p.displayName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (p.connected) AccentNeon.copy(alpha = 0.15f) else BorderColor.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                if (p.connected) "SECURED" else "NOT CONNECTED",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (p.connected) AccentNeon else TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = keyInput,
                        onValueChange = { keyInput = it },
                        label = { Text("API Credential Key / URL", fontSize = 12.sp, color = TextSecondary) },
                        placeholder = { Text(if (p.connected) "••••••••••••••••••••" else "Enter secret key", color = TextSecondary.copy(alpha = 0.4f)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("api_key_${p.providerId}"),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryNeon,
                            unfocusedBorderColor = BorderColor,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (keyInput.isNotEmpty()) {
                                    viewModel.saveApiKey(p.providerId, keyInput)
                                    keyInput = ""
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Save Key", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        if (p.connected) {
                            Button(
                                onClick = {
                                    viewModel.clearApiKey(p.providerId)
                                    keyInput = ""
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = BorderColor, contentColor = TextPrimary),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Clear Key", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountsManagementBlock(
    providers: List<com.example.domain.model.AiProvider>,
    allAccounts: List<com.example.domain.model.ProviderAccount>,
    viewModel: AiUsageViewModel
) {
    var showAddAccountForm by remember { mutableStateOf(false) }
    var accountName by remember { mutableStateOf("") }
    var accountLabel by remember { mutableStateOf("Personal") }
    var selectedProviderId by remember { mutableStateOf(providers.firstOrNull()?.providerId ?: "gemini") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Toggle add account form
        Button(
            onClick = { showAddAccountForm = !showAddAccountForm },
            colors = ButtonDefaults.buttonColors(containerColor = SecondaryNeon, contentColor = Color.White),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(if (showAddAccountForm) Icons.Default.Close else Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (showAddAccountForm) "Close Form" else "Register Billing Account", fontWeight = FontWeight.Bold)
        }

        AnimatedVisibility(visible = showAddAccountForm) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("ADD ACCOUNT", fontSize = 11.sp, color = SecondaryNeon, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = accountName,
                        onValueChange = { accountName = it },
                        label = { Text("Account Identifier Name (e.g. Work Org-3)", color = TextSecondary) },
                        modifier = Modifier.fillMaxWidth().testTag("add_account_name"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SecondaryNeon,
                            unfocusedBorderColor = BorderColor,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        providers.take(5).forEach { p ->
                            val chosen = p.providerId == selectedProviderId
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (chosen) SecondaryNeon.copy(alpha = 0.2f) else DarkSurfaceElevated)
                                    .border(1.dp, if (chosen) SecondaryNeon else BorderColor, RoundedCornerShape(8.dp))
                                    .clickable { selectedProviderId = p.providerId }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(p.shortCode, fontSize = 10.sp, color = if (chosen) SecondaryNeon else TextSecondary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (accountName.isNotEmpty()) {
                                viewModel.addAccount(selectedProviderId, accountName, accountLabel, "api_key")
                                accountName = ""
                                showAddAccountForm = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SecondaryNeon, contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("submit_account_button")
                    ) {
                        Text("Add Account Entry", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // List accounts
        allAccounts.forEach { acc ->
            val p = providers.find { it.providerId == acc.providerId }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurface)
                    .border(1.dp, BorderColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(acc.displayName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("${p?.displayName ?: acc.providerId} • ${acc.accountLabel}", fontSize = 11.sp, color = TextSecondary)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (acc.isPrimary) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(AccentNeon.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text("DEFAULT", color = AccentNeon, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        IconButton(onClick = { viewModel.setPrimaryAccount(acc) }) {
                            Icon(Icons.Default.StarBorder, contentDescription = "Set default", tint = TextSecondary)
                        }
                    }

                    IconButton(onClick = { viewModel.deleteAccount(acc.providerId, acc.accountId) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = DangerNeon)
                    }
                }
            }
        }
    }
}

@Composable
fun PricingGridBlock() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val prices = com.example.data.mock.MockData.tokenPrices

        prices.take(6).forEach { model ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurface)
                    .border(1.dp, BorderColor.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(model.displayName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("ID: ${model.modelId}", fontSize = 10.sp, color = TextSecondary)
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Text("In: $${model.inputCostPerMillion}/1M", fontSize = 11.sp, color = AccentNeon, fontWeight = FontWeight.Bold)
                    Text("Out: $${model.outputCostPerMillion}/1M", fontSize = 11.sp, color = PrimaryNeon, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SystemActionsBlock(viewModel: AiUsageViewModel) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Button(
            onClick = { /* Export to JSON template */ },
            colors = ButtonDefaults.buttonColors(containerColor = BorderColor, contentColor = TextPrimary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Export Usage Database (JSON)", fontWeight = FontWeight.Bold)
        }

        Button(
            onClick = {
                // Wipe local keys
                viewModel.clearApiKey("gemini")
                viewModel.clearApiKey("claude")
                viewModel.clearApiKey("codex")
                viewModel.clearApiKey("openrouter")
            },
            colors = ButtonDefaults.buttonColors(containerColor = DangerNeon, contentColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("danger_wipe_keys")
        ) {
            Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Wipe Secure Api Keys", fontWeight = FontWeight.Bold)
        }
    }
}
