package com.example.data.mock

import com.example.domain.model.*

object MockData {
    val initialUserProfile = UserProfile(
        uid = "mock_user_123",
        displayName = "Dev Companion",
        email = "developer@aiwatch.io",
        createdAt = System.currentTimeMillis() - 30 * 24 * 60 * 60 * 1000L,
        selectedProvider = "gemini",
        themeMode = "dark",
        planType = "Pro Developer",
        currency = "USD",
        notificationSettings = mapOf(
            "daily_report" to true,
            "limit_alerts" to true,
            "reset_reminders" to true
        )
    )

    val initialProviders = listOf(
        AiProvider(
            providerId = "opencode",
            displayName = "OpenCode",
            shortCode = "OPC",
            type = "manual",
            connected = true,
            connectionStatus = "connected",
            lastUpdated = System.currentTimeMillis() - 15 * 60 * 1000L,
            activeAccountId = "opc_primary"
        ),
        AiProvider(
            providerId = "gemini",
            displayName = "Gemini",
            shortCode = "GEM",
            type = "official_api",
            connected = true,
            connectionStatus = "connected",
            lastUpdated = System.currentTimeMillis() - 5 * 60 * 1000L,
            supportsUsageApi = true,
            activeAccountId = "gem_personal"
        ),
        AiProvider(
            providerId = "antigravity",
            displayName = "Antigravity",
            shortCode = "AGY",
            type = "manual",
            connected = true,
            connectionStatus = "manual_only",
            lastUpdated = System.currentTimeMillis() - 60 * 60 * 1000L,
            activeAccountId = "agy_dev"
        ),
        AiProvider(
            providerId = "copilot",
            displayName = "GitHub Copilot",
            shortCode = "COP",
            type = "manual",
            connected = true,
            connectionStatus = "connected",
            lastUpdated = System.currentTimeMillis() - 10 * 60 * 1000L,
            activeAccountId = "cop_work"
        ),
        AiProvider(
            providerId = "cursor",
            displayName = "Cursor",
            shortCode = "CUR",
            type = "manual",
            connected = true,
            connectionStatus = "manual_only",
            lastUpdated = System.currentTimeMillis() - 4 * 3600 * 1000L,
            activeAccountId = "cur_personal"
        ),
        AiProvider(
            providerId = "codex",
            displayName = "OpenAI / Codex",
            shortCode = "CDX",
            type = "official_api",
            connected = true,
            connectionStatus = "connected",
            lastUpdated = System.currentTimeMillis() - 2 * 60 * 1000L,
            supportsUsageApi = true,
            activeAccountId = "cdx_client"
        ),
        AiProvider(
            providerId = "claude",
            displayName = "Claude",
            shortCode = "CLA",
            type = "official_api",
            connected = true,
            connectionStatus = "connected",
            lastUpdated = System.currentTimeMillis() - 12 * 60 * 1000L,
            supportsUsageApi = true,
            activeAccountId = "cla_personal"
        ),
        AiProvider(
            providerId = "openrouter",
            displayName = "OpenRouter",
            shortCode = "OR",
            type = "official_api",
            connected = true,
            connectionStatus = "connected",
            lastUpdated = System.currentTimeMillis() - 22 * 60 * 1000L,
            supportsUsageApi = true,
            activeAccountId = "or_main"
        ),
        AiProvider(
            providerId = "ollama",
            displayName = "Ollama Remote",
            shortCode = "OLL",
            type = "custom_api",
            connected = false,
            connectionStatus = "not_connected",
            lastUpdated = System.currentTimeMillis(),
            supportsUsageApi = true,
            activeAccountId = "oll_local"
        ),
        AiProvider(
            providerId = "custom",
            displayName = "Custom Provider",
            shortCode = "CUS",
            type = "custom_api",
            connected = false,
            connectionStatus = "not_connected",
            lastUpdated = System.currentTimeMillis(),
            supportsUsageApi = true,
            activeAccountId = ""
        )
    )

    val initialAccounts = listOf(
        // OpenCode Accounts
        ProviderAccount("opc_primary", "opencode", "OPC1 Personal", "Personal", true, "manual", System.currentTimeMillis(), System.currentTimeMillis(), true),
        // Gemini Accounts
        ProviderAccount("gem_personal", "gemini", "GEM1 Personal", "Personal", true, "api_key", System.currentTimeMillis(), System.currentTimeMillis(), true),
        ProviderAccount("gem_work", "gemini", "GEM2 Corporate", "Work", false, "api_key", System.currentTimeMillis(), 0, false),
        // Antigravity Accounts
        ProviderAccount("agy_dev", "antigravity", "AGY1 Antigravity", "Dev Team", true, "manual", System.currentTimeMillis(), System.currentTimeMillis(), true),
        // Copilot Accounts
        ProviderAccount("cop_work", "copilot", "COP1 Copilot Work", "Enterprise", true, "manual", System.currentTimeMillis(), System.currentTimeMillis(), true),
        // Cursor Accounts
        ProviderAccount("cur_personal", "cursor", "CUR1 Pro", "Personal Pro", true, "manual", System.currentTimeMillis(), System.currentTimeMillis(), true),
        // Codex Accounts
        ProviderAccount("cdx_client", "codex", "CDX1 Client Project", "Billing-A", true, "api_key", System.currentTimeMillis(), System.currentTimeMillis(), true),
        ProviderAccount("cdx_personal", "codex", "CDX2 Personal Sandbox", "Personal", false, "api_key", System.currentTimeMillis(), 0, false),
        // Claude Accounts
        ProviderAccount("cla_personal", "claude", "CLA1 Personal", "Personal", true, "api_key", System.currentTimeMillis(), System.currentTimeMillis(), true),
        ProviderAccount("cla_work", "claude", "CLA2 Work", "Work", true, "api_key", System.currentTimeMillis(), System.currentTimeMillis(), false),
        // OpenRouter Accounts
        ProviderAccount("or_main", "openrouter", "OR1 Main", "Default Key", true, "api_key", System.currentTimeMillis(), System.currentTimeMillis(), true),
        // Ollama Accounts
        ProviderAccount("oll_local", "ollama", "OLL1 Local Instance", "localhost:11434", false, "custom", System.currentTimeMillis(), 0, true)
    )

    val initialSnapshots = listOf(
        UsageSnapshot(
            snapshotId = "opc_snap", providerId = "opencode", timestamp = System.currentTimeMillis(),
            fiveHourUsagePercent = 25f, dailyUsagePercent = 30f, weeklyUsagePercent = 40f, monthlyUsagePercent = 48f,
            fiveHourResetText = "2h 45m left", dailyResetText = "14h 22m left", weeklyResetText = "2d 5h left", monthlyResetText = "12d left",
            tokenInput = 120_000, tokenOutput = 45_000, totalTokens = 165_000, estimatedCostUsd = 0.0,
            status = "safe", source = "manual"
        ),
        UsageSnapshot(
            snapshotId = "gem_snap", providerId = "gemini", timestamp = System.currentTimeMillis(),
            fiveHourUsagePercent = 10f, dailyUsagePercent = 15f, weeklyUsagePercent = 20f, monthlyUsagePercent = 25f,
            fiveHourResetText = "4h 10m left", dailyResetText = "15h 10m left", weeklyResetText = "4d 1h left", monthlyResetText = "24d left",
            tokenInput = 2_500_000, tokenOutput = 1_200_000, tokenCache = 800_000, totalTokens = 4_500_000, estimatedCostUsd = 4.25,
            status = "safe", source = "api"
        ),
        UsageSnapshot(
            snapshotId = "agy_snap", providerId = "antigravity", timestamp = System.currentTimeMillis(),
            fiveHourUsagePercent = 5f, dailyUsagePercent = 10f, weeklyUsagePercent = 15f, monthlyUsagePercent = 18f,
            fiveHourResetText = "4h 50m left", dailyResetText = "19h left", weeklyResetText = "3d left", monthlyResetText = "15d left",
            tokenInput = 50_000, tokenOutput = 20_000, totalTokens = 70_000, estimatedCostUsd = 0.35,
            status = "safe", source = "manual"
        ),
        UsageSnapshot(
            snapshotId = "cop_snap", providerId = "copilot", timestamp = System.currentTimeMillis(),
            fiveHourUsagePercent = 30f, dailyUsagePercent = 45f, weeklyUsagePercent = 62f, monthlyUsagePercent = 55f,
            fiveHourResetText = "1h 12m left", dailyResetText = "10h 40m left", weeklyResetText = "1d 12h left", monthlyResetText = "8d left",
            tokenInput = 0, tokenOutput = 0, totalTokens = 0, estimatedCostUsd = 12.00, // Monthly flat subscription fallback
            status = "warning", source = "manual"
        ),
        UsageSnapshot(
            snapshotId = "cur_snap", providerId = "cursor", timestamp = System.currentTimeMillis(),
            fiveHourUsagePercent = 0f, dailyUsagePercent = 0f, weeklyUsagePercent = 0f, monthlyUsagePercent = 0f,
            fiveHourResetText = "N/A", dailyResetText = "Continuous", weeklyResetText = "5d left", monthlyResetText = "14d left",
            tokenInput = 0, tokenOutput = 0, totalTokens = 0, estimatedCostUsd = 20.00,
            status = "safe", source = "manual"
        ),
        UsageSnapshot(
            snapshotId = "cdx_snap", providerId = "codex", timestamp = System.currentTimeMillis(),
            fiveHourUsagePercent = 40f, dailyUsagePercent = 55f, weeklyUsagePercent = 70f, monthlyUsagePercent = 65f,
            fiveHourResetText = "1h 5m left", dailyResetText = "16h 15m left", weeklyResetText = "3d left", monthlyResetText = "12d left",
            tokenInput = 4_800_000, tokenOutput = 2_100_000, tokenReasoning = 400_000, totalTokens = 7_300_000, estimatedCostUsd = 34.50,
            status = "warning", source = "api"
        ),
        UsageSnapshot(
            snapshotId = "cla_snap", providerId = "claude", timestamp = System.currentTimeMillis(),
            fiveHourUsagePercent = 20f, dailyUsagePercent = 35f, weeklyUsagePercent = 42f, monthlyUsagePercent = 50f,
            fiveHourResetText = "3h 45m left", dailyResetText = "18h left", weeklyResetText = "2d 4h left", monthlyResetText = "9d left",
            tokenInput = 1_850_000, tokenOutput = 650_000, tokenCache = 250_000, totalTokens = 2_750_000, estimatedCostUsd = 15.75,
            status = "safe", source = "api"
        ),
        UsageSnapshot(
            snapshotId = "or_snap", providerId = "openrouter", timestamp = System.currentTimeMillis(),
            fiveHourUsagePercent = 15f, dailyUsagePercent = 25f, weeklyUsagePercent = 35f, monthlyUsagePercent = 45f,
            fiveHourResetText = "4h left", dailyResetText = "20h left", weeklyResetText = "5d left", monthlyResetText = "21d left",
            tokenInput = 3_100_000, tokenOutput = 1_500_000, totalTokens = 4_600_000, estimatedCostUsd = 8.90,
            status = "safe", source = "api"
        ),
        UsageSnapshot(
            snapshotId = "oll_snap", providerId = "ollama", timestamp = System.currentTimeMillis(),
            fiveHourUsagePercent = 0f, dailyUsagePercent = 0f, weeklyUsagePercent = 0f, monthlyUsagePercent = 0f,
            fiveHourResetText = "-", dailyResetText = "-", weeklyResetText = "-", monthlyResetText = "-",
            tokenInput = 0, tokenOutput = 0, totalTokens = 0, estimatedCostUsd = 0.0,
            status = "safe", source = "mock"
        ),
        UsageSnapshot(
            snapshotId = "cus_snap", providerId = "custom", timestamp = System.currentTimeMillis(),
            fiveHourUsagePercent = 0f, dailyUsagePercent = 0f, weeklyUsagePercent = 0f, monthlyUsagePercent = 0f,
            fiveHourResetText = "-", dailyResetText = "-", weeklyResetText = "-", monthlyResetText = "-",
            tokenInput = 0, tokenOutput = 0, totalTokens = 0, estimatedCostUsd = 0.0,
            status = "safe", source = "mock"
        )
    )

    val initialSessions = listOf(
        AiSession(
            "sess_1", "gemini", "gem_personal", "gemini-1.5-pro", "Refactoring Compose UI",
            System.currentTimeMillis() - 45 * 60 * 1000L, System.currentTimeMillis() - 15 * 60 * 1000L,
            System.currentTimeMillis() - 15 * 60 * 1000L, 30, 45_000, 0.35, 10f, "ended", "timer"
        ),
        AiSession(
            "sess_2", "claude", "cla_personal", "claude-3-5-sonnet", "Architecture Review",
            System.currentTimeMillis() - 10 * 60 * 1000L, null,
            System.currentTimeMillis(), 10, 85_000, 0.72, 35f, "active", "timer"
        ),
        AiSession(
            "sess_3", "codex", "cdx_client", "gpt-4o", "API endpoint stubbing",
            System.currentTimeMillis() - 3 * 3600 * 1000L, System.currentTimeMillis() - 2 * 3600 * 1000L,
            System.currentTimeMillis() - 2 * 3600 * 1000L, 60, 250_000, 1.25, 55f, "ended", "manual"
        )
    )

    val initialManualEntries = listOf(
        ManualUsageEntry("entry_1", "cursor", "cur_personal", System.currentTimeMillis() - 3600 * 1000L, 12_000, 4_000, 0, 0, 0.10, "Feature development in editor", System.currentTimeMillis()),
        ManualUsageEntry("entry_2", "copilot", "cop_work", System.currentTimeMillis() - 86400 * 1000L, 0, 0, 0, 0, 1.20, "Daily active programming usage", System.currentTimeMillis() - 86400 * 1000L),
        ManualUsageEntry("entry_3", "antigravity", "agy_dev", System.currentTimeMillis() - 2 * 86400 * 1000L, 45_000, 15_000, 0, 0, 0.30, "Testing remote backend pipeline", System.currentTimeMillis() - 2 * 86400 * 1000L)
    )

    val initialAlerts = listOf(
        AlertRule("alert_1", "codex", "cdx_client", 70f, "weekly", true, System.currentTimeMillis()),
        AlertRule("alert_2", "claude", "cla_personal", 85f, "daily", true, System.currentTimeMillis()),
        AlertRule("alert_3", "gemini", "gem_personal", 95f, "cost", true, System.currentTimeMillis()),
        AlertRule("alert_4", "copilot", "cop_work", 80f, "session", false, System.currentTimeMillis())
    )

    val initialLimits = listOf(
        ProviderLimit("codex", "cdx_client", 100, 500, 2000, 10000, 5_000_000, 50.0, 70f, "Sunday 00:00"),
        ProviderLimit("claude", "cla_personal", 100, 400, 1500, 5000, 2_000_000, 30.0, 85f, "Monday 08:00"),
        ProviderLimit("gemini", "gem_personal", 200, 1000, 5000, 20000, 10_000_000, 20.0, 95f, "Continuous"),
        ProviderLimit("openrouter", "or_main", 150, 800, 3000, 15000, 8_000_000, 40.0, 85f, "Monthly")
    )

    val tokenPrices = listOf(
        // Codex / OpenAI
        AiModel("gpt-4o", "codex", "GPT-4o (Standard)", 5.0, 15.0, 2.50, 15.0),
        AiModel("gpt-4o-mini", "codex", "GPT-4o Mini (Cost-effective)", 0.15, 0.60, 0.075, 0.60),
        AiModel("o1-preview", "codex", "o1 Preview (Reasoning)", 15.0, 60.0, 7.50, 60.0),
        
        // Claude
        AiModel("claude-3-5-sonnet", "claude", "Claude 3.5 Sonnet", 3.0, 15.0, 3.0, 15.0),
        AiModel("claude-3-opus", "claude", "Claude 3 Opus", 15.0, 75.0, 15.0, 75.0),
        AiModel("claude-3-5-haiku", "claude", "Claude 3.5 Haiku", 0.80, 4.0, 0.80, 4.0),

        // Gemini
        AiModel("gemini-1.5-pro", "gemini", "Gemini 1.5 Pro", 1.25, 5.0, 0.3125, 5.0),
        AiModel("gemini-1.5-flash", "gemini", "Gemini 1.5 Flash", 0.075, 0.30, 0.01875, 0.30),

        // OpenRouter
        AiModel("meta-llama-3-1-405b", "openrouter", "Llama 3.1 405B", 2.66, 2.66, 1.33, 2.66),
        AiModel("mistral-large-2", "openrouter", "Mistral Large 2", 2.0, 6.0, 1.0, 6.0),

        // Custom
        AiModel("custom-model-1", "custom", "Custom Model", 1.0, 2.0, 0.5, 2.0)
    )

    // Generate simulated 7-day usage in %, input, output and estimated cost per provider
    val sevenDayUsageData = mapOf(
        "Mon" to mapOf("OPC" to 15f, "GEM" to 12f, "AGY" to 5f, "COP" to 45f, "CUR" to 5f, "CDX" to 50f, "CLA" to 22f, "OR" to 20f),
        "Tue" to mapOf("OPC" to 18f, "GEM" to 14f, "AGY" to 8f, "COP" to 42f, "CUR" to 10f, "CDX" to 60f, "CLA" to 28f, "OR" to 18f),
        "Wed" to mapOf("OPC" to 25f, "GEM" to 18f, "AGY" to 10f, "COP" to 50f, "CUR" to 12f, "CDX" to 65f, "CLA" to 32f, "OR" to 25f),
        "Thu" to mapOf("OPC" to 20f, "GEM" to 10f, "AGY" to 7f, "COP" to 55f, "CUR" to 8f, "CDX" to 45f, "CLA" to 40f, "OR" to 30f),
        "Fri" to mapOf("OPC" to 30f, "GEM" to 15f, "AGY" to 12f, "COP" to 60f, "CUR" to 15f, "CDX" to 70f, "CLA" to 42f, "OR" to 35f),
        "Sat" to mapOf("OPC" to 10f, "GEM" to 5f, "AGY" to 3f, "COP" to 20f, "CUR" to 2f, "CDX" to 20f, "CLA" to 15f, "OR" to 10f),
        "Sun" to mapOf("OPC" to 8f, "GEM" to 8f, "AGY" to 2f, "COP" to 15f, "CUR" to 4f, "CDX" to 15f, "CLA" to 12f, "OR" to 8f)
    )

    val thirtyDayCostData = listOf(
        1.5, 2.2, 0.8, 1.9, 3.4, 4.5, 1.1,
        2.0, 1.8, 2.5, 3.0, 5.2, 4.1, 0.9,
        1.7, 2.9, 3.5, 4.0, 5.8, 6.2, 1.5,
        2.2, 3.1, 2.7, 4.4, 5.9, 4.8, 1.2,
        2.5, 3.8
    )
}
