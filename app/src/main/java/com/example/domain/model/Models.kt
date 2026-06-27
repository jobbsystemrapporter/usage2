package com.example.domain.model

import java.io.Serializable

data class UserProfile(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val createdAt: Long = 0,
    val selectedProvider: String = "",
    val themeMode: String = "dark",
    val planType: String = "free",
    val currency: String = "USD",
    val notificationSettings: Map<String, Boolean> = emptyMap()
) : Serializable

data class AiProvider(
    val providerId: String = "",
    val displayName: String = "",
    val shortCode: String = "",
    val type: String = "mock", // "official_api", "manual", "oauth", "custom_api", "mock"
    val connected: Boolean = false,
    val connectionStatus: String = "not_connected", // "connected", "not_connected", "needs_api_key", "needs_login", "manual_only", "unsupported", "error"
    val lastUpdated: Long = 0,
    val supportsUsageApi: Boolean = false,
    val supportsCostTracking: Boolean = true,
    val supportsTokens: Boolean = true,
    val supportsLimits: Boolean = true,
    val activeAccountId: String = ""
) : Serializable

data class ProviderAccount(
    val accountId: String = "",
    val providerId: String = "",
    val displayName: String = "",
    val accountLabel: String = "",
    val connected: Boolean = false,
    val authType: String = "manual", // "api_key", "oauth", "manual", "custom"
    val createdAt: Long = 0,
    val lastUsed: Long = 0,
    val isPrimary: Boolean = false
) : Serializable

data class UsageSnapshot(
    val snapshotId: String = "",
    val providerId: String = "",
    val timestamp: Long = 0,
    val fiveHourUsagePercent: Float = 0f,
    val dailyUsagePercent: Float = 0f,
    val weeklyUsagePercent: Float = 0f,
    val monthlyUsagePercent: Float = 0f,
    val fiveHourResetText: String = "",
    val dailyResetText: String = "",
    val weeklyResetText: String = "",
    val monthlyResetText: String = "",
    val tokenInput: Long = 0,
    val tokenOutput: Long = 0,
    val tokenCache: Long = 0,
    val tokenReasoning: Long = 0,
    val totalTokens: Long = 0,
    val estimatedCostUsd: Double = 0.0,
    val rateDeltaPercent: Float = 0f,
    val status: String = "safe", // "safe", "warning", "danger", "blocked"
    val source: String = "mock" // "api", "manual", "local_session", "mock"
) : Serializable

data class AiSession(
    val sessionId: String = "",
    val providerId: String = "",
    val accountId: String = "",
    val modelId: String = "",
    val title: String = "",
    val startedAt: Long = 0,
    val endedAt: Long? = null,
    val lastActivityAt: Long = 0,
    val durationMinutes: Long = 0,
    val tokensUsed: Long = 0,
    val estimatedCostUsd: Double = 0.0,
    val usagePercent: Float = 0f,
    val status: String = "active", // "active", "paused", "ended"
    val createdFrom: String = "timer" // "manual", "timer", "api"
) : Serializable

data class ManualUsageEntry(
    val entryId: String = "",
    val providerId: String = "",
    val accountId: String = "",
    val date: Long = 0,
    val tokensInput: Long = 0,
    val tokensOutput: Long = 0,
    val cacheTokens: Long = 0,
    val reasoningTokens: Long = 0,
    val costUsd: Double = 0.0,
    val notes: String = "",
    val createdAt: Long = 0
) : Serializable

data class AlertRule(
    val alertId: String = "",
    val providerId: String = "",
    val accountId: String = "",
    val thresholdPercent: Float = 0f,
    val alertType: String = "", // "daily", "weekly", "monthly", "cost", "tokens", "session"
    val enabled: Boolean = true,
    val createdAt: Long = 0
) : Serializable

data class AiModel(
    val modelId: String = "",
    val providerId: String = "",
    val displayName: String = "",
    val inputCostPerMillion: Double = 0.0,
    val outputCostPerMillion: Double = 0.0,
    val cacheCostPerMillion: Double = 0.0,
    val reasoningCostPerMillion: Double = 0.0
) : Serializable

enum class ConnectionResultStatus {
    SUCCESS,
    FAILED_INVALID_KEY,
    FAILED_NETWORK,
    MANUAL_ONLY
}

data class ConnectionResult(
    val status: ConnectionResultStatus,
    val message: String
)

data class ProviderLimit(
    val providerId: String,
    val accountId: String,
    val fiveHourLimit: Long = 100,
    val dailyLimit: Long = 500,
    val weeklyLimit: Long = 2000,
    val monthlyLimit: Long = 10000,
    val tokenLimit: Long = 1000000,
    val costLimit: Double = 50.0,
    val warningLevelPercent: Float = 85f, // 70%, 85%, 95%, 100%
    val customResetTime: String = "Sunday 00:00"
)
