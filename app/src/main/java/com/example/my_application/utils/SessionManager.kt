package com.example.my_application.utils

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import org.json.JSONObject

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_AUTH_TOKEN = "auth_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
    }

    fun saveTokens(accessToken: String, refreshToken: String) {
        prefs.edit()
            .putString(KEY_AUTH_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .apply()
    }

    fun saveAuthToken(token: String) {
        prefs.edit().putString(KEY_AUTH_TOKEN, token).apply()
    }

    fun fetchAuthToken(): String? = prefs.getString(KEY_AUTH_TOKEN, null)

    fun fetchRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    // csak a hozzáférési token (401-nél ezt töröljük, a frissítő token marad)
    fun clearAuthToken() {
        prefs.edit().remove(KEY_AUTH_TOKEN).apply()
    }

    // kijelentkezés vagy elutasított frissítés: mindkettő törlődik
    fun clearAll() {
        prefs.edit().remove(KEY_AUTH_TOKEN).remove(KEY_REFRESH_TOKEN).apply()
    }

    fun fetchUserId(): Long? {
        val token = fetchAuthToken() ?: return null
        return runCatching {
            val payload = token.split(".")[1]
            val json = String(
                Base64.decode(payload, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
            )
            JSONObject(json).getLong("sub")
        }.getOrNull()
    }
}