package com.example.fe_mtsproject.data.auth

import android.content.Context
import java.util.UUID

object Session {
    private fun preferences(context: Context) =
        context.getSharedPreferences("session", Context.MODE_PRIVATE)

    fun save(context: Context, userId: UUID) =
        preferences(context).edit()
            .putString("userId", userId.toString()).apply()

    fun userId(context: Context): UUID? =
        preferences(context)
            .getString("userId", null)?.let { UUID.fromString(it) }

    fun saveToken(context: Context, token: String) =
        preferences(context).edit()
            .putString("token", token).apply()

    fun token(context: Context): String? =
        preferences(context).getString("token", null)

    fun clear(context: Context) =
        preferences(context).edit().clear().apply()
}
