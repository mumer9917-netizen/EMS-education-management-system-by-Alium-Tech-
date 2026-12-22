package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.emsDataStore: DataStore<Preferences> by preferencesDataStore(name = "ems_prefs")

data class EmsAppPreferences(
  val isDarkTheme: Boolean = true,
  val language: AppLanguage = AppLanguage.ENGLISH,
  val activeInstitutionId: String = "inst_school_01",
  val activeUserId: String? = null,
  val rememberedEmail: String = "",
  val hasCompletedOnboarding: Boolean = false,
  val isPinLockEnabled: Boolean = false,
  val encryptedPin: String = "",
)

class EmsPreferencesManager(private val context: Context) {

  private object Keys {
    val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
    val LANGUAGE_CODE = stringPreferencesKey("language_code")
    val ACTIVE_INSTITUTION_ID = stringPreferencesKey("active_institution_id")
    val ACTIVE_USER_ID = stringPreferencesKey("active_user_id")
    val REMEMBERED_EMAIL = stringPreferencesKey("remembered_email")
    val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
    val IS_PIN_LOCK_ENABLED = booleanPreferencesKey("is_pin_lock_enabled")
    val ENCRYPTED_PIN = stringPreferencesKey("encrypted_pin")
  }

  val preferencesFlow: Flow<EmsAppPreferences> =
    context.emsDataStore.data.map { prefs ->
      EmsAppPreferences(
        isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: true,
        language = AppLanguage.fromCode(prefs[Keys.LANGUAGE_CODE] ?: AppLanguage.ENGLISH.code),
        activeInstitutionId = prefs[Keys.ACTIVE_INSTITUTION_ID] ?: "inst_school_01",
        activeUserId = prefs[Keys.ACTIVE_USER_ID]?.takeIf { it.isNotBlank() },
        rememberedEmail = prefs[Keys.REMEMBERED_EMAIL] ?: "",
        hasCompletedOnboarding = prefs[Keys.HAS_COMPLETED_ONBOARDING] ?: false,
        isPinLockEnabled = prefs[Keys.IS_PIN_LOCK_ENABLED] ?: false,
        encryptedPin = prefs[Keys.ENCRYPTED_PIN] ?: "",
      )
    }

  suspend fun setDarkTheme(enabled: Boolean) {
    context.emsDataStore.edit { it[Keys.IS_DARK_THEME] = enabled }
  }

  suspend fun setLanguage(language: AppLanguage) {
    context.emsDataStore.edit { it[Keys.LANGUAGE_CODE] = language.code }
  }

  suspend fun setActiveInstitution(institutionId: String) {
    context.emsDataStore.edit { it[Keys.ACTIVE_INSTITUTION_ID] = institutionId }
  }

  suspend fun setActiveUser(userId: String?, rememberedEmail: String? = null) {
    context.emsDataStore.edit { prefs ->
      if (userId.isNullOrBlank()) {
        prefs.remove(Keys.ACTIVE_USER_ID)
      } else {
        prefs[Keys.ACTIVE_USER_ID] = userId
      }
      if (rememberedEmail != null) {
        prefs[Keys.REMEMBERED_EMAIL] = rememberedEmail
      }
    }
  }

  suspend fun setOnboardingCompleted(completed: Boolean) {
    context.emsDataStore.edit { it[Keys.HAS_COMPLETED_ONBOARDING] = completed }
  }

  suspend fun setPinLock(enabled: Boolean, encryptedPin: String) {
    context.emsDataStore.edit { prefs ->
      prefs[Keys.IS_PIN_LOCK_ENABLED] = enabled
      prefs[Keys.ENCRYPTED_PIN] = encryptedPin
    }
  }
}
