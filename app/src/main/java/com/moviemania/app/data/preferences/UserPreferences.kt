package com.moviemania.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.moviemania.app.util.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class UserPreferences(private val context: Context) {
    
    companion object {
        val SUBTITLE_LANGUAGE = stringPreferencesKey("subtitle_language")
    }
    
    val subtitleLanguage: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[SUBTITLE_LANGUAGE] ?: Constants.SubtitleLanguage.ENGLISH.code
        }
    
    suspend fun setSubtitleLanguage(language: String) {
        context.dataStore.edit { preferences ->
            preferences[SUBTITLE_LANGUAGE] = language
        }
    }
}
