package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.mock.MockData
import com.example.domain.model.AiProvider
import com.example.domain.model.ProviderAccount
import com.example.ui.theme.*
import com.example.ui.viewmodel.AiUsageViewModel

@Composable
fun SessionsScreen(
    viewModel: AiUsageViewModel
) {
    val activeSession by viewModel.activeSession.collectAsState()
    val timerSeconds by viewModel.sessionTimerSeconds.collectAsState()
    val providers by viewModel.providers.collectAsState()
    val allAccounts by viewModel.allAccounts.collectAsState()

    var showEndDialog by remember { mutableStateOf(false) }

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
            color = AccentNeon,
            letterSpacing = 1.5.sp
        )
        Text(
            text = "Work Sessions",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(20.dp))

        if (activeSession == null) {
            // No active session: Show "Start Session" Builder form
            SessionBuilderForm(
                providers = providers,
                allAccounts = allAccounts,
                onStartSession = { providerId, accountId, modelId, title ->
                    viewModel.startSession(providerId, accountId, modelId, title)
                }
            )
        } else {
            // Live Session Card with glowing timer
            val session = activeSession!!
            val minutes = timerSeconds / 60
            val seconds = timerSeconds % 60
            val timeString = String.format("%02d:%02d", minutes, seconds)

            ActiveSessionCard(
                timeString = timeString,
                providerName = providers.find { it.providerId == session.providerId }?.displayName ?: session.providerId,
                session = session,
                isPaused = session.status == "paused",
                onPause = { viewModel.pauseSession() },
                onResume = { viewModel.resumeSession() },
                onEnd = { showEndDialog = true },
                onCancel = { viewModel.cancelActiveSession() }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        
        // Active/Past session logs card
        PastSessionsListCard(viewModel = viewModel)
    }

    if (showEndDialog && activeSession != null) {
        EndSessionDialog(
            sessionTitle = activeSession!!.title,
            currentEstimatedTokens = activeSession!!.tokensUsed,
            onDismiss = { showEndDialog = false },
            onConfirm = { inputTokens, outputTokens, notes ->
                viewModel.endSession(inputTokens, outputTokens, notes)
                showEndDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionBuilderForm(
    providers: List<AiProvider>,
    allAccounts: List<ProviderAccount>,
    onStartSession: (providerId: String, accountId: String, modelId: String, title: String) -> Unit
) {
    // Dropdown States
    var selectedProvider by remember { mutableStateOf(providers.firstOrNull()?.providerId ?: "gemini") }
    val filteredAccounts = allAccounts.filter { it.providerId == selectedProvider }
    var selectedAccount by remember { mutableStateOf(filteredAccounts.firstOrNull()?.accountId ?: "") }
    
    // Model Selection depending on provider
    val availableModels = MockData.tokenPrices.filter { it.providerId == selectedProvider }
    var selectedModel by remember { mutableStateOf(availableModels.firstOrNull()?.modelId ?: "") }
    
    var sessionTitle by remember { mutableStateOf("") }

    // Synchronize account and model selection when provider changes
    LaunchedEffect(selectedProvider) {
        val nextAccount = allAccounts.filter { it.providerId == selectedProvider }.firstOrNull()?.accountId ?: ""
        selectedAccount = nextAccount
        val nextModel = MockData.tokenPrices.filter { it.providerId == selectedProvider }.firstOrNull()?.modelId ?: ""
        selectedModel = nextModel
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                "START A NEW SESSION",
                fontSize = 11.sp,
                color = PrimaryNeon,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Title Field
            OutlinedTextField(
                value = sessionTitle,
                onValueChange = { sessionTitle = it },
                label = { Text("Session Title / Project Name", color = TextSecondary) },
                placeholder = { Text("e.g. Fixing authentication workflow", color = TextSecondary.copy(alpha = 0.6f)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("session_title_input"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryNeon,
                    unfocusedBorderColor = BorderColor,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Provider Dropdown Selector
            Text("Select Provider", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                providers.forEach { p ->
                    val isChosen = p.providerId == selectedProvider
                    val chipBg = if (isChosen) PrimaryNeon.copy(alpha = 0.2f) else DarkSurfaceElevated
                    val chipBorder = if (isChosen) PrimaryNeon else BorderColor
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(chipBg)
                            .border(1.dp, chipBorder, RoundedCornerShape(10.dp))
                            .clickable { selectedProvider = p.providerId }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = p.displayName,
                            color = if (isChosen) PrimaryNeon else TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Account Dropdown Selector
            if (filteredAccounts.isNotEmpty()) {
                Text("Select Billing Account", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filteredAccounts.forEach { acc ->
                        val isChosen = acc.accountId == selectedAccount
                        val chipBg = if (isChosen) SecondaryNeon.copy(alpha = 0.2f) else DarkSurfaceElevated
                        val chipBorder = if (isChosen) SecondaryNeon else BorderColor
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(chipBg)
                                .border(1.dp, chipBorder, RoundedCornerShape(10.dp))
                                .clickable { selectedAccount = acc.accountId }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = acc.displayName,
                                color = if (isChosen) SecondaryNeon else TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Model Selector
            if (availableModels.isNotEmpty()) {
                Text("Select Model", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableModels.forEach { m ->
                        val isChosen = m.modelId == selectedModel
                        val chipBg = if (isChosen) AccentNeon.copy(alpha = 0.2f) else DarkSurfaceElevated
                        val chipBorder = if (isChosen) AccentNeon else BorderColor
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(chipBg)
                                .border(1.dp, chipBorder, RoundedCornerShape(10.dp))
                                .clickable { selectedModel = m.modelId }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = m.displayName,
                                color = if (isChosen) AccentNeon else TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            // Start Button
            Button(
                onClick = {
                    onStartSession(selectedProvider, selectedAccount, selectedModel, sessionTitle)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("start_session_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentNeon,
                    contentColor = Color(0xFF020617)
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("START LIVE WORK SESSION", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
fun ActiveSessionCard(
    timeString: String,
    providerName: String,
    session: com.example.domain.model.AiSession,
    isPaused: Boolean,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onEnd: () -> Unit,
    onCancel: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        DarkSurfaceElevated,
                        DarkSurface
                    )
                )
            )
            .border(2.dp, PrimaryNeon.copy(alpha = 0.6f), RoundedCornerShape(28.dp))
            .padding(24.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isPaused) WarningNeon else AccentNeon)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPaused) "SESSION PAUSED" else "LIVE TRACKING SESSION",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isPaused) WarningNeon else AccentNeon,
                        letterSpacing = 1.sp
                    )
                }

                IconButton(onClick = onCancel) {
                    Icon(Icons.Default.Close, contentDescription = "Discard session", tint = DangerNeon)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Session Title
            Text(
                text = session.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Text(
                text = "$providerName • ${session.modelId.uppercase()}",
                fontSize = 12.sp,
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Large futuristic digital clock
            Text(
                text = timeString,
                fontSize = 64.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                color = if (isPaused) WarningNeon else PrimaryNeon,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Dynamic accumulation stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Tokens
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkBg)
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("ACCUMULATED TOKENS", fontSize = 10.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatTokens(session.tokensUsed),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                    }
                }
                
                // Cost
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkBg)
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("ESTIMATED COST", fontSize = 10.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = String.format("$%.4f", session.estimatedCostUsd),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PrimaryNeon
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Controls row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (isPaused) {
                    Button(
                        onClick = onResume,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentNeon, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("RESUME", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = onPause,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WarningNeon, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Pause, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PAUSE", fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = onEnd,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("end_session_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Stop, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("END SESSION", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PastSessionsListCard(viewModel: AiUsageViewModel) {
    val list by viewModel.sessions.collectAsState()
    val pastSessions = list.filter { it.status == "ended" }.sortedByDescending { it.endedAt ?: 0L }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                "SESSION HISTORY",
                fontSize = 11.sp,
                color = SecondaryNeon,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(14.dp))

            if (pastSessions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.History, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No sessions completed yet.", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    pastSessions.take(5).forEach { sess ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(DarkSurfaceElevated)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    sess.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${sess.providerId.uppercase()} • ${sess.modelId.uppercase()} • ${sess.durationMinutes}m",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                            
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = formatTokens(sess.tokensUsed),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = String.format("$%.3f", sess.estimatedCostUsd),
                                    fontSize = 11.sp,
                                    color = PrimaryNeon,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EndSessionDialog(
    sessionTitle: String,
    currentEstimatedTokens: Long,
    onDismiss: () -> Unit,
    onConfirm: (inputTokens: Long, outputTokens: Long, notes: String) -> Unit
) {
    var inputStr by remember { mutableStateOf((currentEstimatedTokens * 2 / 3).toString()) }
    var outputStr by remember { mutableStateOf((currentEstimatedTokens / 3).toString()) }
    var notesStr by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("End Work Session", fontWeight = FontWeight.ExtraBold, color = TextPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Confirm transaction details for '$sessionTitle'. Adjust tokens if you have exact logs.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )

                OutlinedTextField(
                    value = inputStr,
                    onValueChange = { inputStr = it },
                    label = { Text("Input Tokens", color = TextSecondary) },
                    modifier = Modifier.fillMaxWidth().testTag("dialog_input_tokens"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryNeon,
                        unfocusedBorderColor = BorderColor,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                OutlinedTextField(
                    value = outputStr,
                    onValueChange = { outputStr = it },
                    label = { Text("Output Tokens", color = TextSecondary) },
                    modifier = Modifier.fillMaxWidth().testTag("dialog_output_tokens"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryNeon,
                        unfocusedBorderColor = BorderColor,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                OutlinedTextField(
                    value = notesStr,
                    onValueChange = { notesStr = it },
                    label = { Text("Session Notes / Tasks Done", color = TextSecondary) },
                    modifier = Modifier.fillMaxWidth().testTag("dialog_notes"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryNeon,
                        unfocusedBorderColor = BorderColor,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val input = inputStr.toLongOrNull() ?: 0L
                    val output = outputStr.toLongOrNull() ?: 0L
                    onConfirm(input, output, notesStr)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = Color.Black)
            ) {
                Text("Save and Close", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        },
        containerColor = DarkSurfaceElevated,
        shape = RoundedCornerShape(24.dp)
    )
}
