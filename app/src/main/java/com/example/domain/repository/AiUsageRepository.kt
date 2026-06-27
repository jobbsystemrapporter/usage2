package com.example.domain.repository

import com.example.domain.model.*
import kotlinx.coroutines.flow.Flow

interface AiUsageRepository {
    // Auth & User Profile
    fun getUserProfile(): Flow<UserProfile?>
    suspend fun saveUserProfile(profile: UserProfile)
    suspend fun getCurrentUserId(): String
    suspend fun signOut()

    // Providers
    fun getProviders(): Flow<List<AiProvider>>
    suspend fun getProviderSync(providerId: String): AiProvider?
    suspend fun saveProvider(provider: AiProvider)

    // Accounts
    fun getAccounts(providerId: String): Flow<List<ProviderAccount>>
    suspend fun saveAccount(account: ProviderAccount)
    suspend fun deleteAccount(providerId: String, accountId: String)

    // Snapshots
    fun getUsageSnapshots(providerId: String): Flow<List<UsageSnapshot>>
    suspend fun saveSnapshot(snapshot: UsageSnapshot)

    // Sessions
    fun getSessions(): Flow<List<AiSession>>
    suspend fun saveSession(session: AiSession)
    suspend fun deleteSession(sessionId: String)

    // Manual Entries
    fun getManualEntries(): Flow<List<ManualUsageEntry>>
    suspend fun saveManualEntry(entry: ManualUsageEntry)
    suspend fun deleteManualEntry(entryId: String)

    // Alerts
    fun getAlertRules(): Flow<List<AlertRule>>
    suspend fun saveAlertRule(rule: AlertRule)
    suspend fun deleteAlertRule(alertId: String)

    // Limits
    fun getLimits(): Flow<List<ProviderLimit>>
    suspend fun saveLimit(limit: ProviderLimit)

    // Local API Key Storage (Secure local preferences fallback)
    suspend fun getLocalApiKey(providerId: String): String?
    suspend fun saveLocalApiKey(providerId: String, apiKey: String)
    suspend fun clearLocalApiKey(providerId: String)
}

interface ProviderConnector {
    val providerId: String
    suspend fun testConnection(): ConnectionResult
    suspend fun fetchUsage(): UsageSnapshot?
    suspend fun fetchModels(): List<AiModel>
}
