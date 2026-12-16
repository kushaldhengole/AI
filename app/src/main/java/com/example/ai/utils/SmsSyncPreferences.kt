package com.example.ai.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class SmsSyncPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("sms_sync_prefs", Context.MODE_PRIVATE)

    fun getLastSyncedTimestamp(): Long {
        return prefs.getLong("last_synced_sms_timestamp", 0L)
    }

    fun setLastSyncedTimestamp(timestamp: Long) {
        val current = getLastSyncedTimestamp()
        if (timestamp > current) {
            prefs.edit { putLong("last_synced_sms_timestamp", timestamp) }
        }
    }
}
