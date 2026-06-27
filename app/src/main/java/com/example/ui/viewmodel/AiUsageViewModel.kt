package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.*
import com.example.domain.repository.AiUsageRepository
import com.example.data.mock.MockAiUsageRepository
import com.example.data.mock.MockData
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AiUsageViewModel(
    private val repository: AiUsageRepository = MockAiUsageRepository()
) : ViewModel() {

    // Selected Provider on Dashboard
    private val _selectedProviderId = MutableStateFlow("gemini")
    val selectedProviderId: StateFlow<String> = _selectedProviderId.asStateFlow()

    // Providers List
    val providers: StateFlow<List<AiProvider>> = repository.getProviders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All Accounts
    private val _allAccounts = MutableStateFlow<List<ProviderAccount>>(emptyList())
    val allAccounts: StateFlow<List<ProviderAccount>> = _allAccounts.asStateFlow()

    init {
        // Collect accounts dynamically
        viewModelScope.launch {
            providers.collect { provList ->
                val list = mutableListOf<ProviderAccount>()
                provList.forEach { prov ->
                    repository.getAccounts(prov.providerId).firstOrNull()?.let {
                        list.addAll(it)
                    }
                }
                _allAccounts.value = list
            }
        }
    }

    // Selected Provider Accounts
    val selectedProviderAccounts: StateFlow<List<ProviderAccount>> = _selectedProviderId
        .flatMapLatest { providerId ->
            repository.getAccounts(providerId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected Provider Snapshots (takes the latest snapshot)
    val selectedProviderSnapshot: StateFlow<UsageSnapshot?> = _selectedProviderId
        .flatMapLatest { providerId ->
            repository.getUsageSnapshots(providerId).map { it.lastOrNull() }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // All Snapshots
    private val _allSnapshots = MutableStateFlow<List<UsageSnapshot>>(emptyList())
    val allSnapshots: StateFlow<List<UsageSnapshot>> = _allSnapshots.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                providers,
                _selectedProviderId
            ) { provList, _ -> provList }.collect { provList ->
                val list = mutableListOf<UsageSnapshot>()
                provList.forEach { prov ->
                    repository.getUsageSnapshots(prov.providerId).firstOrNull()?.lastOrNull()?.let {
                        list.add(it)
                    }
                }
                _allSnapshots.value = list
            }
        }
    }

    // Active Sessions & History
    val sessions: StateFlow<List<AiSession>> = repository.getSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Session tracking
    private val _activeSession = MutableStateFlow<AiSession?>(null)
    val activeSession: StateFlow<AiSession?> = _activeSession.asStateFlow()

    private val _sessionTimerSeconds = MutableStateFlow(0L)
    val sessionTimerSeconds: StateFlow<Long> = _sessionTimerSeconds.asStateFlow()

    private var timerJob: Job? = null

    init {
        // Find if there is already an active session in repository on launch
        viewModelScope.launch {
            repository.getSessions().collect { sessionList ->
                val active = sessionList.find { it.status == "active" }
                if (active != null && _activeSession.value == null) {
                    _activeSession.value = active
                    val elapsed = (System.currentTimeMillis() - active.startedAt) / 1000L
                    _sessionTimerSeconds.value = if (elapsed > 0) elapsed else 0
                    startTimerCoroutine()
                }
            }
        }
    }

    // Manual Entry state
    val manualEntries: StateFlow<List<ManualUsageEntry>> = repository.getManualEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Alert rules
    val alertRules: StateFlow<List<AlertRule>> = repository.getAlertRules()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Limits
    val limits: StateFlow<List<ProviderLimit>> = repository.getLimits()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // User Profile
    val userProfile: StateFlow<UserProfile?> = repository.getUserProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Selected Account for active session or manual input
    private val _selectedAccountId = MutableStateFlow("")
    val selectedAccountId: StateFlow<String> = _selectedAccountId.asStateFlow()

    // Recommended Best Tool State
    private val _bestToolRecommendation = MutableStateFlow<String>("")
    val bestToolRecommendation: StateFlow<String> = _bestToolRecommendation.asStateFlow()

    private val _bestToolAvoidList = MutableStateFlow<List<String>>(emptyList())
    val bestToolAvoidList: StateFlow<List<String>> = _bestToolAvoidList.asStateFlow()

    private val _bestToolInsights = MutableStateFlow<List<String>>(emptyList())
    val bestToolInsights: StateFlow<List<String>> = _bestToolInsights.asStateFlow()

    init {
        // Calculate recommendations dynamically when snapshots or limits change
        viewModelScope.launch {
            combine(providers, sessions, manualEntries) { _, _, _ -> }.collect {
                calculateBestToolRecommendation()
            }
        }
    }

    fun selectProvider(providerId: String) {
        _selectedProviderId.value = providerId
        // Auto select first account for this provider as active
        viewModelScope.launch {
            val accounts = repository.getAccounts(providerId).firstOrNull() ?: emptyList()
            val primary = accounts.find { it.isPrimary } ?: accounts.firstOrNull()
            _selectedAccountId.value = primary?.accountId ?: ""
        }
    }

    // --- Session Actions ---

    fun startSession(providerId: String, accountId: String, modelId: String, title: String) {
        timerJob?.cancel()
        _sessionTimerSeconds.value = 0

        val newSession = AiSession(
            sessionId = "sess_${System.currentTimeMillis()}",
            providerId = providerId,
            accountId = accountId,
            modelId = modelId,
            title = title.ifEmpty { "Session with ${modelId.uppercase()}" },
            startedAt = System.currentTimeMillis(),
            lastActivityAt = System.currentTimeMillis(),
            durationMinutes = 0,
            tokensUsed = 0,
            estimatedCostUsd = 0.0,
            usagePercent = 0f,
            status = "active",
            createdFrom = "timer"
        )

        _activeSession.value = newSession
        viewModelScope.launch {
            repository.saveSession(newSession)
        }
        startTimerCoroutine()
    }

    private fun startTimerCoroutine() {
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _sessionTimerSeconds.value += 1
                _activeSession.value?.let { current ->
                    // Calculate mock tokens accumulating during active session
                    val durationSeconds = _sessionTimerSeconds.value
                    val minutes = durationSeconds / 60
                    
                    // Base accumulation depending on duration
                    val mockTokens = durationSeconds * 25L // 25 tokens per second
                    val model = MockData.tokenPrices.find { it.modelId == current.modelId }
                    val cost = calculateCost(current.modelId, mockTokens, mockTokens / 3)

                    _activeSession.value = current.copy(
                        durationMinutes = minutes,
                        tokensUsed = mockTokens,
                        estimatedCostUsd = cost,
                        usagePercent = ((mockTokens.toFloat() / 500_000f) * 100f).coerceAtMost(100f),
                        lastActivityAt = System.currentTimeMillis()
                    )
                }
            }
        }
    }

    fun pauseSession() {
        timerJob?.cancel()
        _activeSession.value?.let { current ->
            val pausedSession = current.copy(status = "paused")
            _activeSession.value = pausedSession
            viewModelScope.launch {
                repository.saveSession(pausedSession)
            }
        }
    }

    fun resumeSession() {
        _activeSession.value?.let { current ->
            val resumedSession = current.copy(status = "active")
            _activeSession.value = resumedSession
            viewModelScope.launch {
                repository.saveSession(resumedSession)
            }
            startTimerCoroutine()
        }
    }

    fun endSession(finalInputTokens: Long, finalOutputTokens: Long, notes: String) {
        timerJob?.cancel()
        val current = _activeSession.value ?: return
        val totalTokens = finalInputTokens + finalOutputTokens
        val cost = calculateCost(current.modelId, finalInputTokens, finalOutputTokens)

        val endedSession = current.copy(
            status = "ended",
            endedAt = System.currentTimeMillis(),
            tokensUsed = totalTokens,
            estimatedCostUsd = cost,
            durationMinutes = _sessionTimerSeconds.value / 60
        )

        _activeSession.value = null
        _sessionTimerSeconds.value = 0

        viewModelScope.launch {
            repository.saveSession(endedSession)
            // Save manual entry under the hood to preserve history in history-list as well
            val manual = ManualUsageEntry(
                entryId = "entry_from_sess_${System.currentTimeMillis()}",
                providerId = endedSession.providerId,
                accountId = endedSession.accountId,
                date = System.currentTimeMillis(),
                tokensInput = finalInputTokens,
                tokensOutput = finalOutputTokens,
                costUsd = cost,
                notes = notes.ifEmpty { "Completed session: ${endedSession.title}" },
                createdAt = System.currentTimeMillis()
            )
            repository.saveManualEntry(manual)
        }
    }

    fun cancelActiveSession() {
        timerJob?.cancel()
        val current = _activeSession.value
        _activeSession.value = null
        _sessionTimerSeconds.value = 0
        if (current != null) {
            viewModelScope.launch {
                repository.deleteSession(current.sessionId)
            }
        }
    }

    // --- Manual Tracking Actions ---

    fun addManualUsage(
        providerId: String,
        accountId: String,
        inputTokens: Long,
        outputTokens: Long,
        cacheTokens: Long,
        reasoningTokens: Long,
        cost: Double,
        notes: String
    ) {
        viewModelScope.launch {
            val finalCost = if (cost > 0) cost else calculateCostWithCacheAndReasoning(
                providerId = providerId,
                inputTokens = inputTokens,
                outputTokens = outputTokens,
                cacheTokens = cacheTokens,
                reasoningTokens = reasoningTokens
            )

            val entry = ManualUsageEntry(
                entryId = "manual_${System.currentTimeMillis()}",
                providerId = providerId,
                accountId = accountId,
                date = System.currentTimeMillis(),
                tokensInput = inputTokens,
                tokensOutput = outputTokens,
                cacheTokens = cacheTokens,
                reasoningTokens = reasoningTokens,
                costUsd = finalCost,
                notes = notes,
                createdAt = System.currentTimeMillis()
            )

            repository.saveManualEntry(entry)
        }
    }

    fun deleteManualEntry(entryId: String) {
        viewModelScope.launch {
            repository.deleteManualEntry(entryId)
        }
    }

    // --- Alert Actions ---

    fun addAlertRule(providerId: String, accountId: String, threshold: Float, alertType: String) {
        viewModelScope.launch {
            val rule = AlertRule(
                alertId = "alert_${System.currentTimeMillis()}",
                providerId = providerId,
                accountId = accountId,
                thresholdPercent = threshold,
                alertType = alertType,
                enabled = true,
                createdAt = System.currentTimeMillis()
            )
            repository.saveAlertRule(rule)
        }
    }

    fun toggleAlertRule(rule: AlertRule) {
        viewModelScope.launch {
            repository.saveAlertRule(rule.copy(enabled = !rule.enabled))
        }
    }

    fun deleteAlertRule(alertId: String) {
        viewModelScope.launch {
            repository.deleteAlertRule(alertId)
        }
    }

    // --- Account Management ---

    fun addAccount(providerId: String, name: String, label: String, authType: String) {
        viewModelScope.launch {
            val account = ProviderAccount(
                accountId = "acc_${System.currentTimeMillis()}",
                providerId = providerId,
                displayName = name,
                accountLabel = label,
                connected = true,
                authType = authType,
                createdAt = System.currentTimeMillis(),
                lastUsed = System.currentTimeMillis(),
                isPrimary = false
            )
            repository.saveAccount(account)
        }
    }

    fun deleteAccount(providerId: String, accountId: String) {
        viewModelScope.launch {
            repository.deleteAccount(providerId, accountId)
        }
    }

    fun setPrimaryAccount(account: ProviderAccount) {
        viewModelScope.launch {
            repository.saveAccount(account.copy(isPrimary = true))
        }
    }

    // --- API Configuration ---

    fun saveApiKey(providerId: String, apiKey: String) {
        viewModelScope.launch {
            repository.saveLocalApiKey(providerId, apiKey)
        }
    }

    fun clearApiKey(providerId: String) {
        viewModelScope.launch {
            repository.clearLocalApiKey(providerId)
        }
    }

    // --- Limits Management ---

    fun saveLimit(limit: ProviderLimit) {
        viewModelScope.launch {
            repository.saveLimit(limit)
        }
    }

    // --- Helpers / Token Calculator ---

    fun calculateCost(modelId: String, inputTokens: Long, outputTokens: Long): Double {
        val model = MockData.tokenPrices.find { it.modelId == modelId } ?: return 0.0
        val inputCost = (inputTokens.toDouble() / 1_000_000.0) * model.inputCostPerMillion
        val outputCost = (outputTokens.toDouble() / 1_000_000.0) * model.outputCostPerMillion
        return inputCost + outputCost
    }

    fun calculateCostWithCacheAndReasoning(
        providerId: String,
        inputTokens: Long,
        outputTokens: Long,
        cacheTokens: Long,
        reasoningTokens: Long
    ): Double {
        // Find default model or price for provider
        val model = MockData.tokenPrices.find { it.providerId == providerId } ?: MockData.tokenPrices.first()
        val inputCost = (inputTokens.toDouble() / 1_000_000.0) * model.inputCostPerMillion
        val outputCost = (outputTokens.toDouble() / 1_000_000.0) * model.outputCostPerMillion
        val cacheCost = (cacheTokens.toDouble() / 1_000_000.0) * model.cacheCostPerMillion
        val reasoningCost = (reasoningTokens.toDouble() / 1_000_000.0) * model.reasoningCostPerMillion
        return inputCost + outputCost + cacheCost + reasoningCost
    }

    // --- Recommendation Engine ---

    private suspend fun calculateBestToolRecommendation() {
        val snapshots = _allSnapshots.value
        val list = providers.value

        if (snapshots.isEmpty() || list.isEmpty()) {
            _bestToolRecommendation.value = "Gemini"
            _bestToolAvoidList.value = listOf("OpenAI / Codex")
            _bestToolInsights.value = listOf("Claude is safe: 42 % used", "OpenRouter has the lowest estimated cost")
            return
        }

        // Exclude local unconnected OLL & CUS
        val connectedProviders = snapshots.filter { snap ->
            val prov = list.find { it.providerId == snap.providerId }
            prov?.connected == true && snap.providerId != "ollama" && snap.providerId != "custom"
        }

        if (connectedProviders.isEmpty()) {
            _bestToolRecommendation.value = "None"
            _bestToolAvoidList.value = emptyList()
            _bestToolInsights.value = listOf("Please connect an API key or enable manual tracking in Settings first.")
            return
        }

        // Recommendation logic:
        // 1. Sort connected by weekly/daily usage percentage ascending
        val sortedByUsage = connectedProviders.sortedBy { it.weeklyUsagePercent }
        val bestSnap = sortedByUsage.firstOrNull()
        val worstSnap = sortedByUsage.lastOrNull()

        val bestProvider = list.find { it.providerId == bestSnap?.providerId }
        val worstProvider = list.find { it.providerId == worstSnap?.providerId }

        _bestToolRecommendation.value = bestProvider?.displayName ?: "Gemini"

        val avoidList = mutableListOf<String>()
        if (worstSnap != null && worstSnap.weeklyUsagePercent > 60f) {
            avoidList.add(worstProvider?.displayName ?: "OpenAI / Codex")
        }
        _bestToolAvoidList.value = avoidList

        val insights = mutableListOf<String>()
        sortedByUsage.forEach { snap ->
            val p = list.find { it.providerId == snap.providerId } ?: return@forEach
            val costStr = String.format("%.2f", snap.estimatedCostUsd)
            if (snap.weeklyUsagePercent > 0) {
                insights.add("${p.displayName}: ${snap.weeklyUsagePercent.toInt()}% weekly usage ($${costStr} spent)")
            } else {
                insights.add("${p.displayName} is safe: 0% usage")
            }
        }

        // Add interesting cost insights
        val lowestCostSnap = connectedProviders.minByOrNull { it.estimatedCostUsd }
        val lowestCostProv = list.find { it.providerId == lowestCostSnap?.providerId }
        if (lowestCostProv != null) {
            insights.add("${lowestCostProv.displayName} has the lowest overall cost footprint ($${String.format("%.2f", lowestCostSnap?.estimatedCostUsd ?: 0.0)})")
        }

        _bestToolInsights.value = insights
    }
}
