package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.AiUsageViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddUsageScreen(
    viewModel: AiUsageViewModel,
    onBack: () -> Unit
) {
    val providers by viewModel.providers.collectAsState()
    val allAccounts by viewModel.allAccounts.collectAsState()

    var selectedProviderId by remember { mutableStateOf(providers.firstOrNull()?.providerId ?: "gemini") }
    val filteredAccounts = allAccounts.filter { it.providerId == selectedProviderId }
    var selectedAccountId by remember { mutableStateOf(filteredAccounts.firstOrNull()?.accountId ?: "") }

    var inputTokensStr by remember { mutableStateOf("") }
    var outputTokensStr by remember { mutableStateOf("") }
    var cacheTokensStr by remember { mutableStateOf("") }
    var reasoningTokensStr by remember { mutableStateOf("") }
    var costStr by remember { mutableStateOf("") }
    var notesStr by remember { mutableStateOf("") }

    // Synchronize account selection on provider change
    LaunchedEffect(selectedProviderId) {
        selectedAccountId = allAccounts.filter { it.providerId == selectedProviderId }.firstOrNull()?.accountId ?: ""
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Log AI Usage", color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PrimaryNeon)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBg)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBg)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section Header
            Text(
                "RECORD AI TRANSACTION ENTRY",
                fontSize = 11.sp,
                color = PrimaryNeon,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            // Form Content inside glassmorphism card
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    
                    // Selector: Provider
                    Text("Select Provider", fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        providers.forEach { p ->
                            val chosen = p.providerId == selectedProviderId
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (chosen) PrimaryNeon.copy(alpha = 0.2f) else DarkSurfaceElevated)
                                    .border(1.dp, if (chosen) PrimaryNeon else BorderColor, RoundedCornerShape(8.dp))
                                    .clickable { selectedProviderId = p.providerId }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(p.shortCode, fontSize = 11.sp, color = if (chosen) PrimaryNeon else TextPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Selector: Billing Account
                    if (filteredAccounts.isNotEmpty()) {
                        Text("Billing Account", fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            filteredAccounts.forEach { acc ->
                                val chosen = acc.accountId == selectedAccountId
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (chosen) SecondaryNeon.copy(alpha = 0.2f) else DarkSurfaceElevated)
                                        .border(1.dp, if (chosen) SecondaryNeon else BorderColor, RoundedCornerShape(8.dp))
                                        .clickable { selectedAccountId = acc.accountId }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(acc.displayName, fontSize = 11.sp, color = if (chosen) SecondaryNeon else TextPrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Divider(color = BorderColor.copy(alpha = 0.3f))

                    // Fields: Input & Output tokens
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = inputTokensStr,
                            onValueChange = { inputTokensStr = it },
                            label = { Text("Input Tokens", color = TextSecondary, fontSize = 12.sp) },
                            modifier = Modifier.weight(1f).testTag("input_tokens_field"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryNeon,
                                unfocusedBorderColor = BorderColor,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )

                        OutlinedTextField(
                            value = outputTokensStr,
                            onValueChange = { outputTokensStr = it },
                            label = { Text("Output Tokens", color = TextSecondary, fontSize = 12.sp) },
                            modifier = Modifier.weight(1f).testTag("output_tokens_field"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryNeon,
                                unfocusedBorderColor = BorderColor,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )
                    }

                    // Fields: Cache & Reasoning tokens
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = cacheTokensStr,
                            onValueChange = { cacheTokensStr = it },
                            label = { Text("Cache Tokens", color = TextSecondary, fontSize = 12.sp) },
                            modifier = Modifier.weight(1f).testTag("cache_tokens_field"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryNeon,
                                unfocusedBorderColor = BorderColor,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )

                        OutlinedTextField(
                            value = reasoningTokensStr,
                            onValueChange = { reasoningTokensStr = it },
                            label = { Text("Reasoning Tokens", color = TextSecondary, fontSize = 12.sp) },
                            modifier = Modifier.weight(1f).testTag("reasoning_tokens_field"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryNeon,
                                unfocusedBorderColor = BorderColor,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )
                    }

                    // Field: Cost
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = costStr,
                            onValueChange = { costStr = it },
                            label = { Text("Estimated Cost ($ USD)", color = TextSecondary, fontSize = 12.sp) },
                            placeholder = { Text("e.g. 0.045", color = TextSecondary.copy(alpha = 0.4f)) },
                            modifier = Modifier.weight(1.5f).testTag("cost_field"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryNeon,
                                unfocusedBorderColor = BorderColor,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )

                        // Auto calculate button
                        IconButton(
                            onClick = {
                                val input = inputTokensStr.toLongOrNull() ?: 0L
                                val output = outputTokensStr.toLongOrNull() ?: 0L
                                val cache = cacheTokensStr.toLongOrNull() ?: 0L
                                val reasoning = reasoningTokensStr.toLongOrNull() ?: 0L
                                val calcCost = viewModel.calculateCostWithCacheAndReasoning(
                                    selectedProviderId, input, output, cache, reasoning
                                )
                                costStr = String.format("%.5f", calcCost)
                            },
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(PrimaryNeon.copy(alpha = 0.15f))
                                .size(50.dp)
                        ) {
                            Icon(Icons.Default.Calculate, contentDescription = "Calculate", tint = PrimaryNeon)
                        }
                    }

                    // Field: Notes
                    OutlinedTextField(
                        value = notesStr,
                        onValueChange = { notesStr = it },
                        label = { Text("Project Note / Task Description", color = TextSecondary) },
                        placeholder = { Text("e.g. Refactoring legacy database queries", color = TextSecondary.copy(alpha = 0.4f)) },
                        modifier = Modifier.fillMaxWidth().testTag("notes_field"),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryNeon,
                            unfocusedBorderColor = BorderColor,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        singleLine = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Save Transaction Button
            Button(
                onClick = {
                    val input = inputTokensStr.toLongOrNull() ?: 0L
                    val output = outputTokensStr.toLongOrNull() ?: 0L
                    val cache = cacheTokensStr.toLongOrNull() ?: 0L
                    val reasoning = reasoningTokensStr.toLongOrNull() ?: 0L
                    val cost = costStr.toDoubleOrNull() ?: 0.0
                    
                    viewModel.addManualUsage(
                        selectedProviderId,
                        selectedAccountId,
                        input,
                        output,
                        cache,
                        reasoning,
                        cost,
                        notesStr.ifEmpty { "Manual usage entry" }
                    )
                    onBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_manual_entry_button"),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = Color.Black),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("SAVE TRANSACTION LOG", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            }
        }
    }
}
