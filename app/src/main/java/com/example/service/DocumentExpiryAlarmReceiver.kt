package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class DocumentExpiryAlarmReceiver : BroadcastReceiver() {
    companion object {
        const val ACTION_CHECK_EXPIRY = "com.example.ACTION_CHECK_DOCUMENT_EXPIRY"
        private const val TAG = "ExpiryAlarmReceiver"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        Log.d(TAG, "Document expiry alarm broadcast received: action=${intent?.action}")
        when (intent?.action) {
            Intent.ACTION_BOOT_COMPLETED,
            ACTION_CHECK_EXPIRY,
            null -> {
                // Check database and send notification if documents are within 30 days of expiry
                DocumentExpiryTracker.checkAndNotifyFromDatabase(context)
                // Ensure alarm is scheduled for subsequent days
                DocumentExpiryTracker.scheduleDailyCheck(context)
            }
        }
    }
}
