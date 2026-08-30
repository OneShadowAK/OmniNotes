package com.example.domain.service

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderNotificationReceiver : BroadcastReceiver() {
    companion object {
        const val CHANNEL_ID = "omninotes_reminders"
        const val EXTRA_NOTE_ID = "extra_note_id"
        const val EXTRA_NOTE_TITLE = "extra_note_title"
        const val EXTRA_NOTE_CONTENT = "extra_note_content"
        const val EXTRA_REPEAT = "extra_repeat"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val noteId = intent.getStringExtra(EXTRA_NOTE_ID) ?: return
        val noteTitle = intent.getStringExtra(EXTRA_NOTE_TITLE) ?: "Note Reminder"
        val noteContent = intent.getStringExtra(EXTRA_NOTE_CONTENT) ?: "You have a scheduled note reminder."
        val repeat = intent.getStringExtra(EXTRA_REPEAT) ?: "NONE"

        createNotificationChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("navigate_note_id", noteId)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            noteId.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(if (noteTitle.isNotBlank()) noteTitle else "OmniNotes Reminder")
            .setContentText(if (noteContent.isNotBlank()) noteContent.take(100) else "Open note to view details")
            .setStyle(NotificationCompat.BigTextStyle().bigText(noteContent))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(noteId.hashCode(), notification)

        // Reschedule if repeating
        if (repeat != "NONE") {
            rescheduleRepeating(context, noteId, noteTitle, noteContent, repeat)
        }
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Note Reminders"
            val descriptionText = "Notifications for scheduled note reminders"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
                enableVibration(true)
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun rescheduleRepeating(
        context: Context,
        noteId: String,
        title: String,
        content: String,
        repeat: String
    ) {
        val intervalMs = when (repeat) {
            "DAILY" -> 86400000L
            "WEEKLY" -> 86400000L * 7
            "MONTHLY" -> 86400000L * 30
            else -> 0L
        }
        if (intervalMs > 0) {
            val nextTime = System.currentTimeMillis() + intervalMs
            ReminderSchedulerHelper.scheduleReminder(
                context = context,
                noteId = noteId,
                title = title,
                content = content,
                triggerAtMillis = nextTime,
                repeat = repeat
            )

            // Update reminderTime in database
            val scope = CoroutineScope(Dispatchers.IO)
            scope.launch {
                try {
                    val db = AppDatabase.getDatabase(context, scope)
                    val note = db.noteDao().getNoteByIdSync(noteId)
                    if (note != null) {
                        db.noteDao().update(note.copy(reminderTime = nextTime, isReminderDone = false))
                    }
                } catch (e: Exception) {
                    Log.e("ReminderReceiver", "Error updating recurring reminder", e)
                }
            }
        }
    }
}

object ReminderSchedulerHelper {
    fun scheduleReminder(
        context: Context,
        noteId: String,
        title: String,
        content: String,
        triggerAtMillis: Long,
        repeat: String = "NONE"
    ) {
        if (triggerAtMillis <= System.currentTimeMillis()) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderNotificationReceiver::class.java).apply {
            putExtra(ReminderNotificationReceiver.EXTRA_NOTE_ID, noteId)
            putExtra(ReminderNotificationReceiver.EXTRA_NOTE_TITLE, title)
            putExtra(ReminderNotificationReceiver.EXTRA_NOTE_CONTENT, content)
            putExtra(ReminderNotificationReceiver.EXTRA_REPEAT, repeat)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            noteId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        } catch (e: SecurityException) {
            // If exact alarm permission is missing on Android 12+, fallback to inexact set
            try {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } catch (ex: Exception) {
                Log.e("ReminderScheduler", "Failed to schedule alarm: ${ex.message}")
            }
        } catch (e: Exception) {
            Log.e("ReminderScheduler", "Failed to schedule alarm: ${e.message}")
        }
    }

    fun cancelReminder(context: Context, noteId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderNotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            noteId.hashCode(),
            intent,
            PendingIntent.FLAG_NO_CREATE or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}
