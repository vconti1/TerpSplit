package com.example.terpsplit

import android.content.Context

class UserPreferences(context: Context) {

    private val preferences =
        context.getSharedPreferences("terpsplit_preferences", Context.MODE_PRIVATE)

    fun getUsername(): String {
        return preferences.getString("username", "") ?: ""
    }

    fun getListKey(): String {
        return preferences.getString("listKey", "") ?: ""
    }

    fun saveLastList(username: String, listKey: String) {
        preferences.edit()
            .putString("username", username)
            .putString("listKey", listKey)
            .apply()
    }
}