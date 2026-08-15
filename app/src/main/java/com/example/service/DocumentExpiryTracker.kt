package com.example.service

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.data.database.ProbashiDatabase
import com.example.data.model.DocumentEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DocumentExpiryTracker {
    private const val TAG = "DocumentExpiryTracker"
    const val CHANNEL_ID = "document_expiry_channel"
    const val NOTIFICATION_ID = 9001
    const val EXTRA_SCREEN_DESTINATION = "extra_screen_destination"
    const val DESTINATION_DOCUMENTS = "documents"
    const val EXPIRY_WARNING_DAYS = 30L

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelName = "ডকুমেন্ট মেয়াদ সতর্কতা (Document Expiry Alerts)"
            val descriptionText = "পাসপোর্ট, আকামা ও ভিসার মেয়াদ ৩০ দিন বা তার কম হলে নোটিফিকেশন প্রদর্শন করা হয়।"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, channelName, importance).apply {
                description = descriptionText
                enableLights(true)
                lightColor = Color.RED
                enableVibration(true)
                setShowBadge(true)
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun calculateDaysRemaining(expiryDateStr: String): Long {
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val expiryDate = format.parse(expiryDateStr.trim()) ?: return 999L
            val todayFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val todayStr = todayFormat.format(Date())
            val today = todayFormat.parse(todayStr) ?: Date()

            val diffMs = expiryDate.time - today.time
            diffMs / (1000 * 60 * 60 * 24)
        } catch (e: Exception) {
            Log.e(TAG, "Error calculating days remaining for $expiryDateStr", e)
            999L
        }
    }

    fun getExpiringDocuments(documents: List<DocumentEntity>): List<Pair<DocumentEntity, Long>> {
        return documents.mapNotNull { doc ->
            val days = calculateDaysRemaining(doc.expiryDate)
            if (days <= EXPIRY_WARNING_DAYS) {
                Pair(doc, days)
            } else {
                null
            }
        }.sortedBy { it.second }
    }

    fun showExpiryNotification(
        context: Context,
        expiringList: List<Pair<DocumentEntity, Long>>,
        forceShow: Boolean = false
    ) {
        if (expiringList.isEmpty()) {
            if (forceShow) {
                // If manually tested and all documents safe
                showSafeNotification(context)
            }
            return
        }

        // Check POST_NOTIFICATIONS permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permissionCheck = ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            )
            if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
                Log.w(TAG, "POST_NOTIFICATIONS permission not granted.")
                return
            }
        }

        createNotificationChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra(EXTRA_SCREEN_DESTINATION, DESTINATION_DOCUMENTS)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val expiredCount = expiringList.count { it.second < 0 }
        val expiringSoonCount = expiringList.count { it.second in 0..EXPIRY_WARNING_DAYS }

        val title = when {
            expiredCount > 0 && expiringSoonCount > 0 -> "⚠️ $expiredCount টি ডকুমেন্টের মেয়াদ শেষ ও $expiringSoonCount টির মেয়াদ প্রায় শেষ!"
            expiredCount > 0 -> "🚨 $expiredCount টি ডকুমেন্টের মেয়াদ উত্তীর্ণ হয়েছে!"
            expiringList.size == 1 -> {
                val single = expiringList.first()
                "⚠️ ${single.first.documentName} এর মেয়াদ আর ${single.second} দিন বাকি!"
            }
            else -> "⚠️ ${expiringList.size} টি ডকুমেন্টের মেয়াদ ৩০ দিনের মধ্যে শেষ হচ্ছে!"
        }

        val contentSummary = buildString {
            if (expiringList.size == 1) {
                val item = expiringList.first()
                val doc = item.first
                val days = item.second
                if (days < 0) {
                    append("${doc.documentName} (${doc.documentNumber.takeLast(4)}) এর মেয়াদ ইতিমধ্যে শেষ হয়ে গেছে। অবিলম্বে রিনিউ করুন।")
                } else if (days == 0L) {
                    append("${doc.documentName} (${doc.documentNumber.takeLast(4)}) এর মেয়াদ আজই শেষ হচ্ছে!")
                } else {
                    append("${doc.documentName} (${doc.documentNumber.takeLast(4)}) এর মেয়াদ আর $days দিন বাকি আছে। দ্রুত রিনিউ সম্পন্ন করুন।")
                }
            } else {
                append("আপনার প্রয়োজনীয় ডকুমেন্টের মেয়াদ শেষ হতে চলেছে। বিস্তারিত দেখতে ট্যাপ করুন।")
            }
        }

        val bigContentText = buildString {
            append(contentSummary)
            append("\n\n")
            expiringList.take(5).forEach { (doc, days) ->
                val statusText = when {
                    days < 0 -> "মেয়াদ উত্তীর্ণ (${Math.abs(days)} দিন আগে)"
                    days == 0L -> "আজই মেয়াদ শেষ"
                    else -> "আর $days দিন বাকি"
                }
                append("• ${doc.documentName} (${doc.documentNumber.takeLast(4)}): $statusText\n")
            }
            if (expiringList.size > 5) {
                append("... এবং আরও ${expiringList.size - 5} টি ডকুমেন্ট")
            }
        }

        val bigTextStyle = NotificationCompat.BigTextStyle()
            .setBigContentTitle(title)
            .bigText(bigContentText)
            .setSummaryText("ডকুমেন্ট ভল্ট সতর্কতা")

        val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(contentSummary)
            .setStyle(bigTextStyle)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setColor(ContextCompat.getColor(context, android.R.color.holo_red_dark))

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notificationBuilder.build())
    }

    private fun showSafeNotification(context: Context) {
        createNotificationChannel(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra(EXTRA_SCREEN_DESTINATION, DESTINATION_DOCUMENTS)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("✅ সব ডকুমেন্ট নিরাপদ রয়েছে")
            .setContentText("আগামী ৩০ দিনের মধ্যে কোনো ডকুমেন্টের মেয়াদ শেষ হওয়ার ঝুঁকি নেই।")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, builder.build())
    }

    fun checkAndNotifyFromDatabase(context: Context, forceShow: Boolean = false) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = ProbashiDatabase.getDatabase(context)
                val docs = db.documentDao().getAllDocumentsList()
                val expiring = getExpiringDocuments(docs)
                showExpiryNotification(context, expiring, forceShow = forceShow)
            } catch (e: Exception) {
                Log.e(TAG, "Error checking document expiry from database", e)
            }
        }
    }

    fun scheduleDailyCheck(context: Context) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, DocumentExpiryAlarmReceiver::class.java).apply {
                action = DocumentExpiryAlarmReceiver.ACTION_CHECK_EXPIRY
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                1002,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Trigger everyday at 09:00 AM
            val calendar = Calendar.getInstance().apply {
                timeInMillis = System.currentTimeMillis()
                set(Calendar.HOUR_OF_DAY, 9)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                if (before(Calendar.getInstance())) {
                    add(Calendar.DAY_OF_MONTH, 1)
                }
            }

            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pendingIntent
            )
            Log.d(TAG, "Daily Document Expiry check alarm scheduled for ${calendar.time}")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule daily alarm", e)
        }
    }
}
