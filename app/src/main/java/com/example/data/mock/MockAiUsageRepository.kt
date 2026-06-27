package com.example.data.mock

import com.example.domain.model.*
import com.example.domain.repository.AiUsageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID

class MockAiUsageRepository : AiUsageRepository {

    private val userProfileState = MutableStateFlow<UserProfile?>(MockData.initialUserProfile)
    private val providersState = MutableStateFlow<List<AiProvider>>(MockData.initialProviders)
    private val accountsState = MutableStateFlow<List<ProviderAccount>>(MockData.initialAccounts)
    private val snapshotsState = MutableStateFlow<List<UsageSnapshot>>(MockData.initialSnapshots)
    private val sessionsState = MutableStateFlow<List<AiSession>>(MockData.initialSessions)
    private val manualEntriesState = MutableStateFlow<List<ManualUsageEntry>>(MockData.initialManualEntries)
    private val alertsState = MutableStateFlow<List<AlertRule>>(MockData.initialAlerts)
    private val limitsState = MutableStateFlow<List<ProviderLimit>>(MockData.initialLimits)
    private val localApiKeys = MutableStateFlow<Map<String, String>>(emptyMap())

    override fun getUserProfile(): Flow<UserProfile?> = userProfileState

    override suspend fun saveUserProfile(profile: UserProfile) {
        userProfileState.value = profile
    }

    override suspend fun getCurrentUserId(): String = userProfileState.value?.uid ?: "mock_uid"

    override suspend fun signOut() {
        userProfileState.value = null
    }

    override fun getProviders(): Flow<List<AiProvider>> = providersState

    override suspend fun getProviderSync(providerId: String): AiProvider? {
        return providersState.value.find { it.providerId == providerId }
    }

    override suspend fun saveProvider(provider: AiProvider) {
        val current = providersState.value.toMutableList()
        val index = current.indexOfFirst { it.providerId == provider.providerId }
        if (index >= 0) {
            current[index] = provider
        } else {
            current.add(provider)
        }
        providersState.value = current
    }

    override fun getAccounts(providerId: String): Flow<List<ProviderAccount>> {
        return accountsState.map { accounts ->
            accounts.filter { it.providerId == providerId }
        }
    }

    override suspend fun saveAccount(account: ProviderAccount) {
        val current = accountsState.value.toMutableList()
        val index = current.indexOfFirst { it.accountId == account.accountId }
        
        // If set as primary, un-primary others for this provider
        if (account.isPrimary) {
            for (i in current.indices) {
                if (current[i].providerId == account.providerId && current[i].accountId != account.accountId) {
                    current[i] = current[i].copy(isPrimary = false)
                }
            }
        }

        if (index >= 0) {
            current[index] = account
        } else {
            val finalAccount = if (account.accountId.isEmpty()) {
                account.copy(accountId = "acc_${UUID.randomUUID()}")
            } else {
                account
            }
            current.add(finalAccount)
        }
        accountsState.value = current

        // Auto update activeAccountId in provider if needed
        val provider = getProviderSync(account.providerId)
        if (provider != null && (provider.activeAccountId.isEmpty() || account.isPrimary)) {
            val targetAccountId = if (account.accountId.isEmpty()) current.last().accountId else account.accountId
            saveProvider(provider.copy(activeAccountId = targetAccountId))
        }
    }

    override suspend fun deleteAccount(providerId: String, accountId: String) {
        val current = accountsState.value.toMutableList()
        current.removeAll { it.accountId == accountId }
        accountsState.value = current

        // If active account deleted, re-assign active account
        val provider = getProviderSync(providerId)
        if (provider != null && provider.activeAccountId == accountId) {
            val remaining = current.filter { it.providerId == providerId }
            val nextActive = remaining.firstOrNull { it.isPrimary }?.accountId
                ?: remaining.firstOrNull()?.accountId
                ?: ""
            saveProvider(provider.copy(activeAccountId = nextActive))
        }
    }

    override fun getUsageSnapshots(providerId: String): Flow<List<UsageSnapshot>> {
        return snapshotsState.map { snapshots ->
            snapshots.filter { it.providerId == providerId }
        }
    }

    override suspend fun saveSnapshot(snapshot: UsageSnapshot) {
        val current = snapshotsState.value.toMutableList()
        val index = current.indexOfFirst { it.snapshotId == snapshot.snapshotId }
        if (index >= 0) {
            current[index] = snapshot
        } else {
            val finalSnap = if (snapshot.snapshotId.isEmpty()) {
                snapshot.copy(snapshotId = "snap_${UUID.randomUUID()}")
            } else {
                snapshot
            }
            current.add(finalSnap)
        }
        snapshotsState.value = current
    }

    override fun getSessions(): Flow<List<AiSession>> = sessionsState

    override suspend fun saveSession(session: AiSession) {
        val current = sessionsState.value.toMutableList()
        val index = current.indexOfFirst { it.sessionId == session.sessionId }
        val finalSession = if (index >= 0) {
            session
        } else {
            session.copy(sessionId = if (session.sessionId.isEmpty()) "sess_${UUID.randomUUID()}" else session.sessionId)
        }

        if (index >= 0) {
            current[index] = finalSession
        } else {
            current.add(finalSession)
        }
        sessionsState.value = current

        // If session was saved and it has tokens/costs, let's propagate/add them to provider snapshot usage!
        if (finalSession.status == "ended") {
            propagateSessionToUsage(finalSession)
        }
    }

    private suspend fun propagateSessionToUsage(session: AiSession) {
        val providerId = session.providerId
        val snapshots = snapshotsState.value.toMutableList()
        val snapIndex = snapshots.indexOfFirst { it.providerId == providerId }
        if (snapIndex >= 0) {
            val snap = snapshots[snapIndex]
            val addedInput = session.tokensUsed * 2 / 3 // Mock split input/output
            val addedOutput = session.tokensUsed / 3
            val newTotal = snap.totalTokens + session.tokensUsed
            val newCost = snap.estimatedCostUsd + session.estimatedCostUsd
            
            // Increment percentage slightly to simulate real impact
            val newDaily = (snap.dailyUsagePercent + (session.usagePercent * 0.1f)).coerceAtMost(100f)
            val newWeekly = (snap.weeklyUsagePercent + (session.usagePercent * 0.05f)).coerceAtMost(100f)
            val newMonthly = (snap.monthlyUsagePercent + (session.usagePercent * 0.02f)).coerceAtMost(100f)
            
            val status = when {
                newWeekly >= 90f -> "danger"
                newWeekly >= 80f -> "danger"
                newWeekly >= 60f -> "warning"
                else -> "safe"
            }

            snapshots[snapIndex] = snap.copy(
                tokenInput = snap.tokenInput + addedInput,
                tokenOutput = snap.tokenOutput + addedOutput,
                totalTokens = newTotal,
                estimatedCostUsd = newCost,
                dailyUsagePercent = newDaily,
                weeklyUsagePercent = newWeekly,
                monthlyUsagePercent = newMonthly,
                status = status,
                timestamp = System.currentTimeMillis(),
                source = "local_session"
            )
            snapshotsState.value = snapshots
        }
    }

    override suspend fun deleteSession(sessionId: String) {
        val current = sessionsState.value.toMutableList()
        current.removeAll { it.sessionId == sessionId }
        sessionsState.value = current
    }

    override fun getManualEntries(): Flow<List<ManualUsageEntry>> = manualEntriesState

    override suspend fun saveManualEntry(entry: ManualUsageEntry) {
        val current = manualEntriesState.value.toMutableList()
        val index = current.indexOfFirst { it.entryId == entry.entryId }
        val finalEntry = if (index >= 0) {
            entry
        } else {
            entry.copy(entryId = if (entry.entryId.isEmpty()) "entry_${UUID.randomUUID()}" else entry.entryId)
        }

        if (index >= 0) {
            current[index] = finalEntry
        } else {
            current.add(finalEntry)
        }
        manualEntriesState.value = current

        // Also update corresponding provider snapshot
        propagateManualEntryToUsage(finalEntry)
    }

    private suspend fun propagateManualEntryToUsage(entry: ManualUsageEntry) {
        val providerId = entry.providerId
        val snapshots = snapshotsState.value.toMutableList()
        val snapIndex = snapshots.indexOfFirst { it.providerId == providerId }
        if (snapIndex >= 0) {
            val snap = snapshots[snapIndex]
            val entryTotalTokens = entry.tokensInput + entry.tokensOutput + entry.cacheTokens + entry.reasoningTokens
            val newTotal = snap.totalTokens + entryTotalTokens
            val newCost = snap.estimatedCostUsd + entry.costUsd
            
            // Scale percentages
            val newDaily = (snap.dailyUsagePercent + 10f).coerceAtMost(100f)
            val newWeekly = (snap.weeklyUsagePercent + 5f).coerceAtMost(100f)
            val newMonthly = (snap.monthlyUsagePercent + 2f).coerceAtMost(100f)

            val status = when {
                newWeekly >= 90f -> "danger"
                newWeekly >= 80f -> "danger"
                newWeekly >= 60f -> "warning"
                else -> "safe"
            }

            snapshots[snapIndex] = snap.copy(
                tokenInput = snap.tokenInput + entry.tokensInput,
                tokenOutput = snap.tokenOutput + entry.tokensOutput,
                tokenCache = snap.tokenCache + entry.cacheTokens,
                tokenReasoning = snap.tokenReasoning + entry.reasoningTokens,
                totalTokens = newTotal,
                estimatedCostUsd = newCost,
                dailyUsagePercent = newDaily,
                weeklyUsagePercent = newWeekly,
                monthlyUsagePercent = newMonthly,
                status = status,
                timestamp = System.currentTimeMillis(),
                source = "manual"
            )
            snapshotsState.value = snapshots
        }
    }

    override suspend fun deleteManualEntry(entryId: String) {
        val current = manualEntriesState.value.toMutableList()
        current.removeAll { it.entryId == entryId }
        manualEntriesState.value = current
    }

    override fun getAlertRules(): Flow<List<AlertRule>> = alertsState

    override suspend fun saveAlertRule(rule: AlertRule) {
        val current = alertsState.value.toMutableList()
        val index = current.indexOfFirst { it.alertId == rule.alertId }
        val finalRule = if (index >= 0) {
            rule
        } else {
            rule.copy(alertId = if (rule.alertId.isEmpty()) "alert_${UUID.randomUUID()}" else rule.alertId)
        }

        if (index >= 0) {
            current[index] = finalRule
        } else {
            current.add(finalRule)
        }
        alertsState.value = current
    }

    override suspend fun deleteAlertRule(alertId: String) {
        val current = alertsState.value.toMutableList()
        current.removeAll { it.alertId == alertId }
        alertsState.value = current
    }

    override fun getLimits(): Flow<List<ProviderLimit>> = limitsState

    override suspend fun saveLimit(limit: ProviderLimit) {
        val current = limitsState.value.toMutableList()
        val index = current.indexOfFirst { it.providerId == limit.providerId && it.accountId == limit.accountId }
        if (index >= 0) {
            current[index] = limit
        } else {
            current.add(limit)
        }
        limitsState.value = current
    }

    override suspend fun getLocalApiKey(providerId: String): String? {
        return localApiKeys.value[providerId]
    }

    override suspend fun saveLocalApiKey(providerId: String, apiKey: String) {
        val keys = localApiKeys.value.toMutableMap()
        keys[providerId] = apiKey
        localApiKeys.value = keys

        // Mark corresponding provider as connected and update status
        val provider = getProviderSync(providerId)
        if (provider != null) {
            saveProvider(provider.copy(
                connected = true,
                connectionStatus = "connected",
                lastUpdated = System.currentTimeMillis()
            ))
        }
    }

    override suspend fun clearLocalApiKey(providerId: String) {
        val keys = localApiKeys.value.toMutableMap()
        keys.remove(providerId)
        localApiKeys.value = keys

        // Mark corresponding provider as disconnected and update status
        val provider = getProviderSync(providerId)
        if (provider != null) {
            saveProvider(provider.copy(
                connected = false,
                connectionStatus = "not_connected",
                lastUpdated = System.currentTimeMillis()
            ))
        }
    }
}
