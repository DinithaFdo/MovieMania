package com.moviemania.app.data.repository

import com.moviemania.app.data.model.config.VidsrcConfigResponse
import com.moviemania.app.data.preferences.VidsrcConfigPreferences
import com.moviemania.app.util.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.CacheControl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class VidsrcConfigRepository(
    private val preferences: VidsrcConfigPreferences,
    private val applicationScope: CoroutineScope,
    private val okHttpClient: OkHttpClient = createVidsrcOkHttpClient()
) {

    companion object {
        private const val CONFIG_URL = "https://gist.githubusercontent.com/DinithaFdo/0de4f18dbc329bd43d2cd81b12d4824c/raw/7431c80291c5a3fe57732d06d12f06e196ae0af0/config.json"
    }

    private val _currentBaseUrl = MutableStateFlow(Constants.DEFAULT_VIDSRC_BASE_URL)
    val currentBaseUrl: StateFlow<String> = _currentBaseUrl.asStateFlow()

    init {
        applicationScope.launch {
            loadCachedBaseUrl()
            refreshBaseUrl()
        }
    }

    suspend fun refreshBaseUrl() {
        val remoteBaseUrl = withContext(Dispatchers.IO) {
            fetchRemoteBaseUrl()
        } ?: return

        _currentBaseUrl.value = remoteBaseUrl
        preferences.setVidsrcBaseUrl(remoteBaseUrl)
    }

    private suspend fun loadCachedBaseUrl() {
        val cachedBaseUrl = preferences.getStoredVidsrcBaseUrl().orEmpty().trim()
        if (cachedBaseUrl.isNotBlank()) {
            _currentBaseUrl.value = normalizeBaseUrl(cachedBaseUrl)
        }
    }

    private fun fetchRemoteBaseUrl(): String? {
        val requestUrl = "$CONFIG_URL?t=${System.currentTimeMillis()}"
        val request = Request.Builder()
            .url(requestUrl)
            .cacheControl(CacheControl.FORCE_NETWORK)
            .get()
            .build()

        return runCatching {
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null

                val body = response.body?.string().orEmpty()
                if (body.isBlank()) return null

                parseBaseUrlFromJson(body)
            }
        }.getOrNull()
    }

    private fun parseBaseUrlFromJson(body: String): String? {
        val json = JSONObject(body)
        val response = VidsrcConfigResponse(
            vidsrcBaseUrl = json.optString("vidsrc_base_url", null),
            fallbackUrl = json.optString("fallback_url", null),
            updatedAt = json.optString("updated_at", null)
        )

        val resolvedBaseUrl = response.vidsrcBaseUrl
            .orEmpty()
            .ifBlank { response.fallbackUrl.orEmpty() }
            .ifBlank { Constants.DEFAULT_VIDSRC_BASE_URL }

        return normalizeBaseUrl(resolvedBaseUrl)
    }

    private fun normalizeBaseUrl(baseUrl: String): String {
        return baseUrl.trim().trimEnd('/')
    }

}

private fun createVidsrcOkHttpClient(): OkHttpClient {
    return OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()
}