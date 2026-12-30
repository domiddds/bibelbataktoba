package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.data.LiturgicalCalendarEngine
import com.example.data.PreferencesRepository
import com.example.data.UserPrefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

object NotificationHelper {
    const val CHANNEL_DAILY_VERSE = "daily_verse_channel"
    const val CHANNEL_ANGELUS = "angelus_channel"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_DAILY_VERSE,
                    "Ayat Harian (Layar Kunci)",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Renungan ayat Kitab Suci harian yang tampil di layar kunci"
                    lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
                }
            )
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ANGELUS,
                    "Pengingat Doa Angelus",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Pengingat Doa Malaikat Tuhan (Angelus / Regina Caeli)"
                    lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
                }
            )
        }
    }

    fun showPrayerNotification(context: Context, id: Int, channelId: String, title: String, body: String) {
        ensureChannels(context)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context, id, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(id, notif)
        } catch (_: SecurityException) {
            // Permission not granted on Android 13+
        }
    }
}

object ReminderScheduler {
    const val EXTRA_TYPE = "reminder_type"
    const val TYPE_DAILY_VERSE = "daily_verse"
    const val TYPE_ANGELUS_06 = "angelus_06"
    const val TYPE_ANGELUS_12 = "angelus_12"
    const val TYPE_ANGELUS_18 = "angelus_18"

    fun applySchedules(context: Context, prefs: UserPrefs) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        scheduleOrCancel(context, am, 1001, TYPE_DAILY_VERSE, prefs.dailyVerseHour, 0, prefs.dailyVerseNotifEnabled)
        scheduleOrCancel(context, am, 1002, TYPE_ANGELUS_06, 6, 0, prefs.angelusMorningEnabled)
        scheduleOrCancel(context, am, 1003, TYPE_ANGELUS_12, 12, 0, prefs.angelusNoonEnabled)
        scheduleOrCancel(context, am, 1004, TYPE_ANGELUS_18, 18, 0, prefs.angelusEveningEnabled)
    }

    private fun scheduleOrCancel(
        context: Context,
        am: AlarmManager,
        reqCode: Int,
        type: String,
        hour: Int,
        minute: Int,
        enabled: Boolean
    ) {
        val intent = Intent(context, PrayerReminderReceiver::class.java).putExtra(EXTRA_TYPE, type)
        val pi = PendingIntent.getBroadcast(
            context, reqCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (!enabled) {
            am.cancel(pi)
            return
        }
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        // Policy-compliant inexact daily alarm (no SCHEDULE_EXACT_ALARM required)
        am.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pi
        )
    }

    fun sendTestDailyVerse(context: Context) {
        val today = LiturgicalCalendarEngine.todayInfo()
        val verseText = "Yoh 1:1 — Di mula ni mulana nunga adong Hata i. · Pada mulanya adalah Firman."
        NotificationHelper.showPrayerNotification(
            context = context,
            id = 2001,
            channelId = NotificationHelper.CHANNEL_DAILY_VERSE,
            title = "Ayat Hari Ini · ${today.defaultTitleId}",
            body = verseText
        )
    }

    fun sendTestAngelus(context: Context) {
        val today = LiturgicalCalendarEngine.todayInfo()
        val title = if (today.isEasterSeason) "Regina Caeli · Ratu Surga" else "Doa Malaikat Tuhan · Angelus"
        val body = if (today.isEasterSeason) {
            "Ratu surga bersukacitalah, alleluia. Sebab Ia yang sudi kaukandung telah bangkit, alleluia."
        } else {
            "Maria diberi kabar oleh Malaikat Tuhan, maka ia mengandung dari Roh Kudus."
        }
        NotificationHelper.showPrayerNotification(
            context = context,
            id = 2002,
            channelId = NotificationHelper.CHANNEL_ANGELUS,
            title = title,
            body = body
        )
    }
}

class PrayerReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.getStringExtra(ReminderScheduler.EXTRA_TYPE)) {
            ReminderScheduler.TYPE_DAILY_VERSE -> ReminderScheduler.sendTestDailyVerse(context)
            else -> ReminderScheduler.sendTestAngelus(context)
        }
    }
}

class BootRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            CoroutineScope(Dispatchers.IO).launch {
                val prefs = PreferencesRepository(context).prefs.first()
                ReminderScheduler.applySchedules(context, prefs)
            }
        }
    }
}
