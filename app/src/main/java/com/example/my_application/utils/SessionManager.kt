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
    }
    fun saveAuthToken(token: String) {
        prefs.edit().putString(KEY_AUTH_TOKEN, token).apply()
    }
    fun fetchAuthToken(): String? {
        return prefs.getString(KEY_AUTH_TOKEN, null)
    }
    fun clearAuthToken() {
        prefs.edit().remove(KEY_AUTH_TOKEN).apply()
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
