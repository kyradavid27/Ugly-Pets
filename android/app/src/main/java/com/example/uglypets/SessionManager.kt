package com.example.uglypets

import android.content.Context

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences(
        "UglyPetsSession", Context.MODE_PRIVATE
    )

    fun saveSession(token: String, username: String) {
        prefs.edit()
            .putString("token", token)
            .putString("username", username)
            .apply()
    }

    fun getToken(): String? {
        return prefs.getString("token", null)
    }

    fun getUsername(): String? {
        return prefs.getString("username", null)
    }

    fun isLoggedIn(): Boolean {
        return !getToken().isNullOrEmpty()
    }

    fun logout() {
        prefs.edit().clear().apply()
    }
}