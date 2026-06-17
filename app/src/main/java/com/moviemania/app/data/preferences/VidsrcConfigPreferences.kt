package com.moviemania.app.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.moviemania.app.util.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class VidsrcConfigPreferences(private val context: Context) {

    companion object {
        val VIDSRC_BASE_URL = stringPreferencesKey("vidsrc_base_url")
    }

    val vidsrcBaseUrl: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[VIDSRC_BASE_URL] ?: Constants.DEFAULT_VIDSRC_BASE_URL
    }

    suspend fun getStoredVidsrcBaseUrl(): String? {
        return context.dataStore.data.first()[VIDSRC_BASE_URL]
    }

    suspend fun setVidsrcBaseUrl(baseUrl: String) {
        context.dataStore.edit { preferences ->
            preferences[VIDSRC_BASE_URL] = baseUrl
        }
    }
}