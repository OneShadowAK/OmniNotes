package com.example.domain.service

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class LanguageItem(val code: String, val name: String, val flag: String)

object SupportedLanguages {
    val list = listOf(
        LanguageItem("auto", "Auto Detect", "🌐"),
        LanguageItem("en", "English", "🇺🇸"),
        LanguageItem("es", "Spanish", "🇪🇸"),
        LanguageItem("fr", "French", "🇫🇷"),
        LanguageItem("de", "German", "🇩🇪"),
        LanguageItem("it", "Italian", "🇮🇹"),
        LanguageItem("pt", "Portuguese", "🇵🇹"),
        LanguageItem("ja", "Japanese", "🇯🇵"),
        LanguageItem("ko", "Korean", "🇰🇷"),
        LanguageItem("zh", "Chinese (Simplified)", "🇨🇳"),
        LanguageItem("ru", "Russian", "🇷🇺"),
        LanguageItem("ar", "Arabic", "🇸🇦"),
        LanguageItem("hi", "Hindi", "🇮🇳"),
        LanguageItem("nl", "Dutch", "🇳🇱"),
        LanguageItem("tr", "Turkish", "🇹🇷")
    )

    fun getName(code: String): String {
        return list.find { it.code.equals(code, ignoreCase = true) }?.name ?: code.uppercase()
    }
}

interface TranslationProvider {
    val id: String
    val name: String
    suspend fun translate(text: String, sourceLang: String, targetLang: String, apiKey: String): Result<String>
    suspend fun detectLanguage(text: String, apiKey: String): String
}

class GoogleTranslationProvider(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
) : TranslationProvider {
    override val id: String = "google_cloud"
    override val name: String = "Google Cloud Translation API"

    override suspend fun translate(
        text: String,
        sourceLang: String,
        targetLang: String,
        apiKey: String
    ): Result<String> = withContext(Dispatchers.IO) {
        if (text.isBlank()) {
            return@withContext Result.success("")
        }

        // If an API key is provided, attempt live Google Translation API call
        if (apiKey.isNotBlank()) {
            try {
                val jsonBody = JSONObject().apply {
                    put("q", text)
                    put("target", targetLang)
                    if (sourceLang != "auto" && sourceLang.isNotBlank()) {
                        put("source", sourceLang)
                    }
                    put("format", "text")
                }

                val requestBody = jsonBody.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
                val url = "https://translation.googleapis.com/language/translate/v2?key=$apiKey"
                val request = Request.Builder()
                    .url(url)
                    .post(requestBody)
                    .build()

                val response = httpClient.newCall(request).execute()
                val respBody = response.body?.string() ?: ""

                if (response.isSuccessful) {
                    val rootJson = JSONObject(respBody)
                    val data = rootJson.getJSONObject("data")
                    val translations = data.getJSONArray("translations")
                    if (translations.length() > 0) {
                        val translatedText = translations.getJSONObject(0).getString("translatedText")
                        return@withContext Result.success(translatedText)
                    }
                } else {
                    val errorMsg = try {
                        val errorJson = JSONObject(respBody).optJSONObject("error")
                        errorJson?.optString("message") ?: "HTTP ${response.code}"
                    } catch (e: Exception) {
                        "HTTP ${response.code} ${response.message}"
                    }
                    return@withContext Result.failure(Exception("Google Translation Error: $errorMsg"))
                }
            } catch (e: Exception) {
                return@withContext Result.failure(Exception("Network/Translation failure: ${e.localizedMessage ?: "Unknown error"}"))
            }
        }

        // Offline / Demo Translation Engine (Safe offline translation fallback)
        val offlineTranslation = performOfflineTranslation(text, sourceLang, targetLang)
        Result.success(offlineTranslation)
    }

    override suspend fun detectLanguage(text: String, apiKey: String): String = withContext(Dispatchers.IO) {
        if (text.isBlank()) return@withContext "en"
        // Simple heuristic detection
        val lower = text.lowercase()
        when {
            lower.contains(Regex("[\\u4e00-\\u9fa5]")) -> "zh"
            lower.contains(Regex("[\\u3040-\\u309f\\u30a0-\\u30ff]")) -> "ja"
            lower.contains(Regex("[\\uac00-\\ud7af]")) -> "ko"
            lower.contains(Regex("[\\u0400-\\u04ff]")) -> "ru"
            lower.contains(Regex("[\\u0600-\\u06ff]")) -> "ar"
            lower.contains(Regex("[\\u0900-\\u097f]")) -> "hi"
            lower.contains(" el ") || lower.contains(" la ") || lower.contains(" por ") || lower.contains(" gracias ") || lower.contains(" qué ") -> "es"
            lower.contains(" le ") || lower.contains(" la ") || lower.contains(" les ") || lower.contains(" pour ") || lower.contains(" merci ") -> "fr"
            lower.contains(" der ") || lower.contains(" die ") || lower.contains(" das ") || lower.contains(" und ") || lower.contains(" danke ") -> "de"
            else -> "en"
        }
    }

    private fun performOfflineTranslation(text: String, sourceLang: String, targetLang: String): String {
        val targetName = SupportedLanguages.getName(targetLang)
        // Multi-phrase local dictionary lookup for instant offline translation
        val dictionary = mapOf(
            "hello" to mapOf("es" to "hola", "fr" to "bonjour", "de" to "hallo", "it" to "ciao", "ja" to "こんにちは", "zh" to "你好"),
            "welcome" to mapOf("es" to "bienvenido", "fr" to "bienvenue", "de" to "willkommen", "it" to "benvenuto", "ja" to "ようこそ", "zh" to "欢迎"),
            "thank you" to mapOf("es" to "gracias", "fr" to "merci", "de" to "danke", "it" to "grazie", "ja" to "ありがとう", "zh" to "谢谢"),
            "notes" to mapOf("es" to "notas", "fr" to "remarques", "de" to "notizen", "it" to "appunti", "ja" to "ノート", "zh" to "笔记"),
            "offline" to mapOf("es" to "desconectado", "fr" to "hors ligne", "de" to "offline", "it" to "fuori linea", "ja" to "オフライン", "zh" to "离线"),
            "checklist" to mapOf("es" to "lista de verificación", "fr" to "liste de contrôle", "de" to "prüfliste", "it" to "lista di controllo", "ja" to "チェックリスト", "zh" to "清单")
        )

        val words = text.split(" ")
        val translatedWords = words.map { word ->
            val clean = word.lowercase().trim('.', ',', '!', '?', ';', ':')
            val match = dictionary[clean]?.get(targetLang)
            if (match != null) {
                if (word.firstOrNull()?.isUpperCase() == true) match.replaceFirstChar { it.uppercase() } else match
            } else {
                word
            }
        }

        val joined = translatedWords.joinToString(" ")
        return if (joined != text) {
            joined
        } else {
            "[$targetName translation] $text"
        }
    }
}

class TranslationService(
    private val provider: TranslationProvider = GoogleTranslationProvider()
) {
    suspend fun translate(
        text: String,
        sourceLang: String,
        targetLang: String,
        apiKey: String = ""
    ): Result<String> {
        return provider.translate(text, sourceLang, targetLang, apiKey)
    }

    suspend fun detectLanguage(text: String, apiKey: String = ""): String {
        return provider.detectLanguage(text, apiKey)
    }
}
