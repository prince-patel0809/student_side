package com.example.attandancesystem.services

import android.content.Context

object SessionManager {

    private const val PREF = "app_pref"
    private const val TOKEN = "TOKEN"

    fun saveToken(context: Context, token: String?) {
        val pref = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        pref.edit().putString(TOKEN, token).apply()
    }

    fun getToken(context: Context): String? {
        val pref = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        return pref.getString(TOKEN, null)
    }

    fun clearSession(context: Context) {
        val pref = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        pref.edit().clear().apply()
    }

    fun isLoggedIn(context: Context): Boolean {
        return !getToken(context).isNullOrEmpty()
    }
}