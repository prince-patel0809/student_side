package com.example.attandancesystem.services

import android.content.Context
import java.util.UUID

object DeviceIdManager {

    const val PREF = "app_pref"
    const val KEY = "device_id"

    fun generateDeviceId(context: Context): String {

        val pref = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)

        /*var id = pref.getString(KEY, null)

        if (id == null) {

            // ✅ Get real device ID (stable)
            id = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ANDROID_ID
            )

            // Save once
            pref.edit().putString(KEY, id).apply()
        }*/

        val id = pref.getString(KEY, null) ?: run {
            val newId = UUID.randomUUID().toString()
            pref.edit().putString(KEY, newId).apply()
            newId
        }

        return id ?: "UNKNOWN_DEVICE"
    }
}