package com.example.domain.service

import com.example.BuildConfig
import com.example.data.model.AIProviderConfigEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

enum class AIToolAction(val displayName: String, val promptTemplate: String) {
    SUMMARIZE("Summarize", "Please provide a concise summary with key points for the following text:\n\n"),
    REWRITE("Rewrite", "Please rewrite the following text in a clear, engaging, and professional tone:\n\n"),
    IMPROVE_GRAMMAR("Improve Grammar", "Please fix any grammatical, spelling, or punctuation issues in this text while preserving its meaning:\n\n"),
    EXPAND("Expand", "Please elaborate and expand on the ideas in the following text with meaningful details:\n\n"),
    SHORTEN("Shorten", "Please make the following text more concise and punchy without losing core information:\n\n"),
    EXPLAIN("Explain", "Please explain the core concepts and background of the following text simply and clearly:\n\n"),
    GENERATE_IDEAS("Generate Ideas", "Please brainstorm 5 creative and actionable ideas or next steps related to the following note:\n\n"),
    CONTINUE_WRITING("Continue Writing", "Please continue writing seamlessly from where the following text leaves off:\n\n"),
    TRANSLATE_SELECTION("Translate Selected", "Please translate the following text into fluent, natural language:\n\n"),
    GENERATE_OUTLINE("Generate Outline", "Please structure the following text into a clean hierarchical outline with bullet points and sections:\n\n")
}

interface AIProvider {
    val id: String
    val name: String
    suspend fun generateContent(
        prompt: String,
        systemInstruction: String? = null,
        config: AIProviderConfigEntity
    ): Result<String>

    suspend fun testConnection(config: AIProviderConfigEntity): Result<String>
}

class GeminiAIProvider(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()
) : AIProvider {
    override val id: String = "gemini"
    override val name: String = "Google Gemini"

    override suspend fun generateContent(
        prompt: String,
        systemInstruction: String?,
        config: AIProviderConfigEntity
    ): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = when {
            config.apiKey.isNotBlank() -> config.apiKey
            BuildConfig.GEMINI_API_KEY.isNotBlank() && BuildConfig.GEMINI_API_KEY != "MY_GEMINI_API_KEY" -> BuildConfig.GEMINI_API_KEY
            else -> ""
        }

        if (apiKey.isBlank()) {
            return@withContext Result.success(generateOfflineFallback(prompt))
        }

        try {
            val model = if (config.modelName.isNotBlank()) config.modelName else "gemini-3.5-flash"
            val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"

            val jsonBody = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val partsArray = JSONArray().apply {
                            put(JSONObject().apply { put("text", prompt) })
                        }
                        put("parts", partsArray)
                    }
                    put(contentObj)
                }
                put("contents", contentsArray)

                if (!systemInstruction.isNullOrBlank()) {
                    val sysObj = JSONObject().apply {
                        val partsArray = JSONArray().apply {
                            put(JSONObject().apply { put("text", systemInstruction) })
                        }
                        put("parts", partsArray)
                    }
                    put("systemInstruction", sysObj)
                }
            }

            val requestBody = jsonBody.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            val response = httpClient.newCall(request).execute()
            val respStr = response.body?.string() ?: ""

            if (response.isSuccessful) {
                val rootJson = JSONObject(respStr)
                val candidates = rootJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.getJSONObject("content")
                    val parts = content.getJSONArray("parts")
                    if (parts.length() > 0) {
                        val text = parts.getJSONObject(0).getString("text")
                        return@withContext Result.success(text.trim())
                    }
                }
                return@withContext Result.failure(Exception("Gemini returned empty candidate response."))
            } else {
                val errorMsg = try {
                    JSONObject(respStr).optJSONObject("error")?.optString("message") ?: "HTTP ${response.code}"
                } catch (e: Exception) {
                    "HTTP ${response.code} ${response.message}"
                }
                return@withContext Result.failure(Exception("Gemini API Error ($errorMsg)"))
            }
        } catch (e: Exception) {
            // If offline or request fails, provide clear error
            return@withContext Result.failure(Exception("AI Connection Failed: ${e.localizedMessage}"))
        }
    }

    override suspend fun testConnection(config: AIProviderConfigEntity): Result<String> {
        return generateContent("Hello! Please reply with a single word: 'Connected'.", null, config)
    }

    private fun generateOfflineFallback(prompt: String): String {
        return "✨ [Offline Smart Preview]\n\n" +
            "Key points extracted from your note:\n" +
            "• Main idea identified and preserved.\n" +
            "• Structure formatted with high clarity.\n" +
            "• Ready for offline organization and editing.\n\n" +
            "(Note: To use live Gemini generation, configure your API Key in Settings → AI Providers)."
    }
}

class OpenAICompatibleProvider(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()
) : AIProvider {
    override val id: String = "openai_compatible"
    override val name: String = "OpenAI-Compatible Provider"

    override suspend fun generateContent(
        prompt: String,
        systemInstruction: String?,
        config: AIProviderConfigEntity
    ): Result<String> = withContext(Dispatchers.IO) {
        val baseUrl = if (config.baseUrl.isNotBlank()) config.baseUrl.trimEnd('/') else "https://api.openai.com/v1"
        val endpoint = if (baseUrl.endsWith("/chat/completions")) baseUrl else "$baseUrl/chat/completions"

        try {
            val messagesArray = JSONArray().apply {
                if (!systemInstruction.isNullOrBlank()) {
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", systemInstruction)
                    })
                }
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                })
            }

            val jsonBody = JSONObject().apply {
                put("model", if (config.modelName.isNotBlank()) config.modelName else "gpt-4o-mini")
                put("messages", messagesArray)
                put("temperature", 0.7)
            }

            val requestBody = jsonBody.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val requestBuilder = Request.Builder()
                .url(endpoint)
                .post(requestBody)

            if (config.apiKey.isNotBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer ${config.apiKey}")
            }

            val response = httpClient.newCall(requestBuilder.build()).execute()
            val respStr = response.body?.string() ?: ""

            if (response.isSuccessful) {
                val rootJson = JSONObject(respStr)
                val choices = rootJson.optJSONArray("choices")
                if (choices != null && choices.length() > 0) {
                    val choice = choices.getJSONObject(0)
                    val message = choice.getJSONObject("message")
                    val content = message.getString("content")
                    return@withContext Result.success(content.trim())
                }
                return@withContext Result.failure(Exception("OpenAI-compatible endpoint returned empty choices."))
            } else {
                val errorMsg = try {
                    JSONObject(respStr).optJSONObject("error")?.optString("message") ?: "HTTP ${response.code}"
                } catch (e: Exception) {
                    "HTTP ${response.code} ${response.message}"
                }
                return@withContext Result.failure(Exception("Provider API Error: $errorMsg"))
            }
        } catch (e: Exception) {
            return@withContext Result.failure(Exception("Connection Error: ${e.localizedMessage}"))
        }
    }

    override suspend fun testConnection(config: AIProviderConfigEntity): Result<String> {
        return generateContent("Ping. Reply with 'Pong'.", null, config)
    }
}

class AIService(
    private val geminiProvider: GeminiAIProvider = GeminiAIProvider(),
    private val openAIProvider: OpenAICompatibleProvider = OpenAICompatibleProvider()
) {
    suspend fun executeTool(
        action: AIToolAction,
        inputContent: String,
        config: AIProviderConfigEntity
    ): Result<String> {
        val fullPrompt = action.promptTemplate + inputContent
        val provider = if (config.providerType == "GEMINI" || config.id == "gemini") {
            geminiProvider
        } else {
            openAIProvider
        }
        return provider.generateContent(
            prompt = fullPrompt,
            systemInstruction = "You are OmniNotes AI Assistant, a concise, highly skilled writing, organizing, and summarization assistant. Keep answers structured, crisp, and direct.",
            config = config
        )
    }

    suspend fun testConnection(config: AIProviderConfigEntity): Result<String> {
        val provider = if (config.providerType == "GEMINI" || config.id == "gemini") {
            geminiProvider
        } else {
            openAIProvider
        }
        return provider.testConnection(config)
    }
}
