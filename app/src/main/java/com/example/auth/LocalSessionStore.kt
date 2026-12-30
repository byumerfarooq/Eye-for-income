package com.example.auth

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class StorageMode {
    UNDECIDED,
    GOOGLE_CLOUD,
    LOCAL_DEVICE
}

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

data class LocalSession(
    val userId: String,
    val email: String,
    val displayName: String
)

class LocalSessionStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _storageMode = MutableStateFlow(readStorageMode())
    val storageMode: StateFlow<StorageMode> = _storageMode.asStateFlow()

    private val _localSession = MutableStateFlow(readLocalSession())
    val localSession: StateFlow<LocalSession?> = _localSession.asStateFlow()

    private val _themeMode = MutableStateFlow(readThemeMode())
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    private fun readStorageMode(): StorageMode {
        val raw = prefs.getString(KEY_STORAGE_MODE, StorageMode.UNDECIDED.name)
        return StorageMode.entries.firstOrNull { it.name == raw } ?: StorageMode.UNDECIDED
    }

    private fun readThemeMode(): AppThemeMode {
        val raw = prefs.getString(KEY_THEME_MODE, AppThemeMode.SYSTEM.name)
        return AppThemeMode.entries.firstOrNull { it.name == raw } ?: AppThemeMode.SYSTEM
    }

    private fun readLocalSession(): LocalSession? {
        val uid = prefs.getString(KEY_LOCAL_UID, null)?.takeIf { it.isNotBlank() } ?: return null
        val email = prefs.getString(KEY_LOCAL_EMAIL, "") ?: ""
        val name = prefs.getString(KEY_LOCAL_NAME, "") ?: ""
        return LocalSession(userId = uid, email = email, displayName = name)
    }

    fun hasSeenIntro(): Boolean = prefs.getBoolean(KEY_INTRO_SEEN, false)

    fun markIntroSeen() {
        prefs.edit().putBoolean(KEY_INTRO_SEEN, true).apply()
    }

    fun resetIntroSeen() {
        prefs.edit().putBoolean(KEY_INTRO_SEEN, false).apply()
    }

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
        _themeMode.value = mode
    }

    fun setStorageMode(mode: StorageMode) {
        prefs.edit().putString(KEY_STORAGE_MODE, mode.name).apply()
        _storageMode.value = mode
    }

    fun setLocalSession(session: LocalSession) {
        prefs.edit()
            .putString(KEY_STORAGE_MODE, StorageMode.LOCAL_DEVICE.name)
            .putString(KEY_LOCAL_UID, session.userId)
            .putString(KEY_LOCAL_EMAIL, session.email)
            .putString(KEY_LOCAL_NAME, session.displayName)
            .apply()
        _storageMode.value = StorageMode.LOCAL_DEVICE
        _localSession.value = session
    }

    fun signOutLocal() {
        prefs.edit()
            .remove(KEY_LOCAL_UID)
            .remove(KEY_LOCAL_EMAIL)
            .remove(KEY_LOCAL_NAME)
            .apply()
        _localSession.value = null
    }

    fun resetStorageChoice() {
        prefs.edit()
            .putString(KEY_STORAGE_MODE, StorageMode.UNDECIDED.name)
            .remove(KEY_LOCAL_UID)
            .remove(KEY_LOCAL_EMAIL)
            .remove(KEY_LOCAL_NAME)
            .apply()
        _storageMode.value = StorageMode.UNDECIDED
        _localSession.value = null
    }

    companion object {
        private const val PREFS_NAME = "xpend_session_prefs"
        private const val KEY_STORAGE_MODE = "storage_mode"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_LOCAL_UID = "local_uid"
        private const val KEY_LOCAL_EMAIL = "local_email"
        private const val KEY_LOCAL_NAME = "local_name"
        private const val KEY_INTRO_SEEN = "intro_seen_v2"

        @Volatile
        private var INSTANCE: LocalSessionStore? = null

        fun getInstance(context: Context): LocalSessionStore {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: LocalSessionStore(context).also { INSTANCE = it }
            }
        }
    }
}
