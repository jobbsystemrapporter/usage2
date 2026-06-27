package com.example.data.provider

import com.example.domain.model.*
import com.example.domain.repository.ProviderConnector
import com.example.data.mock.MockData
import kotlinx.coroutines.delay

class MockProviderConnector(override val providerId: String) : ProviderConnector {
    override suspend fun testConnection(): ConnectionResult {
        delay(1000) // Simulate network delay
        return ConnectionResult(ConnectionResultStatus.SUCCESS, "Connection successful to mock provider $providerId")
    }

    override suspend fun fetchUsage(): UsageSnapshot? {
        delay(800)
        return MockData.initialSnapshots.find { it.providerId == providerId }
    }

    override suspend fun fetchModels(): List<AiModel> {
        return MockData.tokenPrices.filter { it.providerId == providerId }
    }
}

class ManualProviderConnector(override val providerId: String) : ProviderConnector {
    override suspend fun testConnection(): ConnectionResult {
        return ConnectionResult(ConnectionResultStatus.MANUAL_ONLY, "This provider only supports manual tracking.")
    }

    override suspend fun fetchUsage(): UsageSnapshot? = null

    override suspend fun fetchModels(): List<AiModel> = emptyList()
}

class OpenAIConnector : ProviderConnector {
    override val providerId: String = "codex"

    override suspend fun testConnection(): ConnectionResult {
        // TODO: Implement actual OpenAI/Codex API key validation using Retrofit/Ktor
        // Call GET https://api.openai.com/v1/models with 'Authorization: Bearer <API_KEY>'
        delay(1000)
        return ConnectionResult(ConnectionResultStatus.SUCCESS, "OpenAI API connection verified (Placeholder)")
    }

    override suspend fun fetchUsage(): UsageSnapshot? {
        // TODO: Fetch real OpenAI usage stats if available, or calculate from logged transactions
        delay(500)
        return MockData.initialSnapshots.find { it.providerId == providerId }
    }

    override suspend fun fetchModels(): List<AiModel> {
        return MockData.tokenPrices.filter { it.providerId == providerId }
    }
}

class ClaudeConnector : ProviderConnector {
    override val providerId: String = "claude"

    override suspend fun testConnection(): ConnectionResult {
        // TODO: Implement Anthropic API key validation
        // Call POST https://api.anthropic.com/v1/messages with lightweight prompt to verify key
        delay(1000)
        return ConnectionResult(ConnectionResultStatus.SUCCESS, "Claude API connection verified (Placeholder)")
    }

    override suspend fun fetchUsage(): UsageSnapshot? {
        // TODO: Retrieve real Anthropic usage stats or estimate via transaction history
        delay(500)
        return MockData.initialSnapshots.find { it.providerId == providerId }
    }

    override suspend fun fetchModels(): List<AiModel> {
        return MockData.tokenPrices.filter { it.providerId == providerId }
    }
}

class GeminiConnector : ProviderConnector {
    override val providerId: String = "gemini"

    override suspend fun testConnection(): ConnectionResult {
        // TODO: Verify Google Gemini API key
        // Send a lightweight generateContent request to a small model to test key
        delay(1000)
        return ConnectionResult(ConnectionResultStatus.SUCCESS, "Gemini API connection verified (Placeholder)")
    }

    override suspend fun fetchUsage(): UsageSnapshot? {
        // TODO: Fetch real-time billing quotas or calculate local sums
        delay(500)
        return MockData.initialSnapshots.find { it.providerId == providerId }
    }

    override suspend fun fetchModels(): List<AiModel> {
        return MockData.tokenPrices.filter { it.providerId == providerId }
    }
}

class OpenRouterConnector : ProviderConnector {
    override val providerId: String = "openrouter"

    override suspend fun testConnection(): ConnectionResult {
        // TODO: Verify OpenRouter API key
        // Call GET https://openrouter.ai/api/v1/auth/key to inspect key limits and validity
        delay(1000)
        return ConnectionResult(ConnectionResultStatus.SUCCESS, "OpenRouter API connection verified (Placeholder)")
    }

    override suspend fun fetchUsage(): UsageSnapshot? {
        // TODO: Retrieve actual usage credit/limit stats from OpenRouter key endpoint
        delay(500)
        return MockData.initialSnapshots.find { it.providerId == providerId }
    }

    override suspend fun fetchModels(): List<AiModel> {
        return MockData.tokenPrices.filter { it.providerId == providerId }
    }
}

class OllamaConnector : ProviderConnector {
    override val providerId: String = "ollama"

    override suspend fun testConnection(): ConnectionResult {
        // TODO: Test local Ollama server connectivity
        // Send GET request to http://<base_url>:<port>/api/tags to list loaded models and test server response
        delay(1000)
        return ConnectionResult(ConnectionResultStatus.SUCCESS, "Ollama local server detected (Placeholder)")
    }

    override suspend fun fetchUsage(): UsageSnapshot? {
        // TODO: Read active models or count total generation hits locally
        return MockData.initialSnapshots.find { it.providerId == providerId }
    }

    override suspend fun fetchModels(): List<AiModel> {
        // TODO: Fetch models dynamically from Ollama GET /api/tags
        return listOf(
            AiModel("llama3", "ollama", "Llama 3 (8B Local)", 0.0, 0.0),
            AiModel("mistral", "ollama", "Mistral (7B Local)", 0.0, 0.0),
            AiModel("phi3", "ollama", "Phi 3 (Local)", 0.0, 0.0)
        )
    }
}

class CustomApiConnector : ProviderConnector {
    override val providerId: String = "custom"

    override suspend fun testConnection(): ConnectionResult {
        // TODO: Send customizable ping or model query to custom provider Base URL
        delay(1000)
        return ConnectionResult(ConnectionResultStatus.SUCCESS, "Custom provider connection verified (Placeholder)")
    }

    override suspend fun fetchUsage(): UsageSnapshot? {
        // TODO: Call custom usage tracking endpoint if standard OpenAI-compliant
        return MockData.initialSnapshots.find { it.providerId == providerId }
    }

    override suspend fun fetchModels(): List<AiModel> {
        // TODO: Call /v1/models or similar OpenAI-compliant lists
        return MockData.tokenPrices.filter { it.providerId == providerId }
    }
}
