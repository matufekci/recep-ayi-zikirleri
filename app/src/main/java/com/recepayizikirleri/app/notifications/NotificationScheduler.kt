package com.recepayizikirleri.app.notifications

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
import androidx.compose.ui.graphics.toArgb
import com.recepayizikirleri.app.Emerald
import com.recepayizikirleri.app.HijriDateProvider
import com.recepayizikirleri.app.MainActivity
import com.recepayizikirleri.app.Program
import com.recepayizikirleri.app.R
import com.recepayizikirleri.app.data.ZikirDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

object ReminderRules {
    const val DAILY = 1
    const val INCOMPLETE = 2
    const val PREVIOUS = 3

    fun shouldShow(type: Int, day: Int, monthLength: Int, counts: Map<Int, Int>): Boolean {
        val indices = if (monthLength == 29 && day == 29) listOf(29, 30) else listOf(day)
        val values = indices.map { counts[it] ?: 0 }
        return when (type) {
            DAILY -> values.all { it == 0 }
            INCOMPLETE -> values.any { it in 1..999 } || (values.any { it == 0 } && values.any { it >= 1000 })
            PREVIOUS -> counts.any { (index, count) ->
                val originalDay = if (monthLength == 29 && index == 30) 29 else index
                originalDay < day && count < 1000
            }
            else -> false
        }
    }
}

object NotificationScheduler {
    private const val CHANNEL_DAILY = "daily_zikir"
    private const val CHANNEL_INCOMPLETE = "incomplete_zikir"
    private const val CHANNEL_PREVIOUS = "previous_zikir"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannels(listOf(
                NotificationChannel(CHANNEL_DAILY, "Günlük zikir hatırlatması", NotificationManager.IMPORTANCE_DEFAULT),
                NotificationChannel(CHANNEL_INCOMPLETE, "Yarım kalan zikir", NotificationManager.IMPORTANCE_DEFAULT),
                NotificationChannel(CHANNEL_PREVIOUS, "Önceki günlerin eksikleri", NotificationManager.IMPORTANCE_DEFAULT)
            ))
        }
    }

    fun scheduleAll(context: Context) {
        createChannels(context)
        val prefs = context.getSharedPreferences("recep_settings", Context.MODE_PRIVATE)
        configure(context, ReminderRules.PREVIOUS, prefs.getBoolean("notify_previous", true), prefs.getInt("time_previous_hour", 9), prefs.getInt("time_previous_minute", 0))
        configure(context, ReminderRules.DAILY, prefs.getBoolean("notify_daily", true), prefs.getInt("time_daily_hour", 12), prefs.getInt("time_daily_minute", 0))
        configure(context, ReminderRules.INCOMPLETE, prefs.getBoolean("notify_incomplete", true), prefs.getInt("time_incomplete_hour", 16), prefs.getInt("time_incomplete_minute", 0))
    }

    private fun configure(context: Context, type: Int, enabled: Boolean, hour: Int, minute: Int) {
        if (enabled) schedule(context, type, hour, minute) else {
            val intent = Intent(context, ZikirReminderReceiver::class.java).putExtra("type", type)
            val pending = PendingIntent.getBroadcast(context, type, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending)
        }
    }

    private fun schedule(context: Context, type: Int, hour: Int, minute: Int) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ZikirReminderReceiver::class.java).putExtra("type", type)
        val pending = PendingIntent.getBroadcast(context, type, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        // Kesin zamanlama: setAndAllowWhileIdle doze'da toplu (batch) teslim eder —
        // bildirimler aynı pencerede aynı saate düşer. setExactAndAllowWhileIdle saatinde verir.
        val at = next.timeInMillis
        val exact = Build.VERSION.SDK_INT < 31 || alarm.canScheduleExactAlarms()
        try {
            when {
                exact && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ->
                    alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
                exact -> alarm.setExact(AlarmManager.RTC_WAKEUP, at, pending)
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ->
                    alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending) // izin henüz verilmedi
                else -> alarm.set(AlarmManager.RTC_WAKEUP, at, pending)
            }
        } catch (e: SecurityException) {
            // İzin arada iptal edildiyse kesin olmayan yola düş
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
            else alarm.set(AlarmManager.RTC_WAKEUP, at, pending)
        }
    }

    internal fun scheduleAgain(context: Context, type: Int) {
        val prefs = context.getSharedPreferences("recep_settings", Context.MODE_PRIVATE)
        val enabledKey = when (type) {
            ReminderRules.DAILY -> "notify_daily"
            ReminderRules.INCOMPLETE -> "notify_incomplete"
            else -> "notify_previous"
        }
        if (!prefs.getBoolean(enabledKey, true)) return
        val prefix = when (type) { ReminderRules.PREVIOUS -> "previous"; ReminderRules.DAILY -> "daily"; else -> "incomplete" }
        schedule(context, type, prefs.getInt("time_${prefix}_hour", when (type) { ReminderRules.PREVIOUS -> 9; ReminderRules.DAILY -> 12; else -> 16 }), prefs.getInt("time_${prefix}_minute", 0))
    }

    internal fun notify(context: Context, type: Int, title: String, body: String) {
        val channel = when (type) {
            ReminderRules.DAILY -> CHANNEL_DAILY
            ReminderRules.INCOMPLETE -> CHANNEL_INCOMPLETE
            else -> CHANNEL_PREVIOUS
        }
        val pending = PendingIntent.getActivity(context, 100 + type, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(Emerald.toArgb())
            .setContentTitle(title).setContentText(body).setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(pending).setAutoCancel(true).build()
        if (Build.VERSION.SDK_INT < 33 || context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            NotificationManagerCompat.from(context).notify(100 + type, notification)
        }
    }
}

class ZikirReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getIntExtra("type", 0)
        if (type !in 1..3) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = context.getSharedPreferences("recep_settings", Context.MODE_PRIVATE)
                val monthLength = prefs.getInt("month_length", 30)
                // Ana ekranla aynı offset ve aynı varsayılan kullanılır. Özellikle
                // tercih henüz kaydedilmemiş yeni kurulumlarda +1/-0 farkı oluşmaz.
                val hijriToday = HijriDateProvider.today(
                    prefs.getInt("hijri_offset", HijriDateProvider.DEFAULT_OFFSET_DAYS)
                )
                val isRajab = hijriToday.month == 7
                val day = hijriToday.day.coerceIn(1, monthLength)
                val rows = ZikirDatabase.get(context).dao().getAllSnapshot()
                val counts = rows.associate { it.zikirIndex to it.count }
                val previousMissing = (1 until day).flatMap { previousDay ->
                    Program.tasksForDay(previousDay, monthLength).mapNotNull { task ->
                        val n = rows.firstOrNull { it.programDay == task.programDay && it.zikirIndex == task.zikirIndex }?.count ?: 0
                        if (n < 1000) "${previousDay}. gün ${task.name}: $n/1000" else null
                    }
                }
                val show = isRajab && when (type) {
                    ReminderRules.PREVIOUS -> previousMissing.isNotEmpty()
                    else -> ReminderRules.shouldShow(type, day, monthLength, counts)
                }
                if (show) {
                    val body = when (type) {
                        ReminderRules.DAILY -> {
                            val names = Program.tasksForDay(day, monthLength).joinToString(" ve ") { it.name }
                            "Bugün '$names' zikrini çekmeyi unutmayın. 🌿"
                        }
                        ReminderRules.INCOMPLETE -> {
                            val tasks = Program.tasksForDay(day, monthLength)
                            val names = tasks.mapNotNull { task ->
                                val n = rows.firstOrNull { it.programDay == task.programDay && it.zikirIndex == task.zikirIndex }?.count ?: 0
                                if (n < 1000) task.name else null
                            }.joinToString(" ve ")
                            "Yarım kalan zikiriniz için '$names' zikrini tamamlayın."
                        }
                        else -> previousMissing.joinToString(" • ")
                    }
                    NotificationScheduler.notify(context, type,
                        when (type) { ReminderRules.DAILY -> "Günün Zikri"; ReminderRules.INCOMPLETE -> "Zikir Hatırlatması"; else -> "Eksik Zikirler" }, body)
                }
                NotificationScheduler.scheduleAgain(context, type)
            } finally { pending.finish() }
        }
    }
}

class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_TIME_CHANGED || intent.action == Intent.ACTION_TIMEZONE_CHANGED) {
            NotificationScheduler.scheduleAll(context)
        }
    }
}
