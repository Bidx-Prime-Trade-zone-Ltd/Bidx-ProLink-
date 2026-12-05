package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "bidx_prolink_prefs")

class SessionStore(private val context: Context) {
    private val keyUserId = stringPreferencesKey("active_user_id")
    private val keyOnboardingDraft = stringPreferencesKey("onboarding_draft_json")

    val activeUserIdFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[keyUserId]
    }

    val onboardingDraftFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[keyOnboardingDraft]
    }

    suspend fun setActiveUserId(userId: String?) {
        context.dataStore.edit { prefs ->
            if (userId.isNullOrBlank()) prefs.remove(keyUserId)
            else prefs[keyUserId] = userId
        }
    }

    suspend fun saveOnboardingDraft(json: String) {
        context.dataStore.edit { prefs ->
            prefs[keyOnboardingDraft] = json
        }
    }

    suspend fun clearOnboardingDraft() {
        context.dataStore.edit { prefs ->
            prefs.remove(keyOnboardingDraft)
        }
    }
}
