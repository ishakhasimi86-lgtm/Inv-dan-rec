package com.example.auth

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserSession(
    val isSignedIn: Boolean = false,
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val loginTimestamp: Long = 0L
)

class SessionManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    private val _sessionState = MutableStateFlow(loadSession())
    val sessionState: StateFlow<UserSession> = _sessionState.asStateFlow()

    private fun loadSession(): UserSession {
        val signedIn = prefs.getBoolean(KEY_IS_SIGNED_IN, false)
        val email = prefs.getString(KEY_EMAIL, "") ?: ""
        val name = prefs.getString(KEY_NAME, "") ?: ""
        val photo = prefs.getString(KEY_PHOTO, "") ?: ""
        val time = prefs.getLong(KEY_LOGIN_TIME, 0L)
        return UserSession(
            isSignedIn = signedIn,
            email = email,
            displayName = name,
            photoUrl = photo,
            loginTimestamp = time
        )
    }

    fun saveSession(email: String, displayName: String, photoUrl: String = "") {
        val now = System.currentTimeMillis()
        prefs.edit()
            .putBoolean(KEY_IS_SIGNED_IN, true)
            .putString(KEY_EMAIL, email)
            .putString(KEY_NAME, displayName)
            .putString(KEY_PHOTO, photoUrl)
            .putLong(KEY_LOGIN_TIME, now)
            .apply()

        _sessionState.value = UserSession(
            isSignedIn = true,
            email = email,
            displayName = displayName,
            photoUrl = photoUrl,
            loginTimestamp = now
        )
    }

    fun signOut() {
        prefs.edit()
            .clear()
            .apply()

        _sessionState.value = UserSession()
    }

    companion object {
        private const val PREF_NAME = "ish_user_session_pref"
        private const val KEY_IS_SIGNED_IN = "is_signed_in"
        private const val KEY_EMAIL = "user_email"
        private const val KEY_NAME = "user_name"
        private const val KEY_PHOTO = "user_photo"
        private const val KEY_LOGIN_TIME = "user_login_time"

        @Volatile
        private var INSTANCE: SessionManager? = null

        fun getInstance(context: Context): SessionManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SessionManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
