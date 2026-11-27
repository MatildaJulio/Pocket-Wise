package com.example.myapplication.data

import android.content.Context
import android.content.SharedPreferences

class UserPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("pocket_wise_prefs", Context.MODE_PRIVATE)

    var currentUserId: String
        get() = prefs.getString("current_user_id", "") ?: ""
        set(value) = prefs.edit().putString("current_user_id", value).apply()

    var isLoggedIn: Boolean
        get() = prefs.getBoolean("is_logged_in", false) && currentUserId.isNotEmpty()
        set(value) = prefs.edit().putBoolean("is_logged_in", value).apply()

    fun clearSession() {
        prefs.edit().remove("current_user_id").remove("is_logged_in").apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }
}
