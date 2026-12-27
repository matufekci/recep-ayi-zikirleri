package com.recepayizikirleri.app.data

import android.content.Context
import android.net.Uri
import com.recepayizikirleri.app.HijriDateProvider
import org.json.JSONArray
import org.json.JSONObject

object BackupManager {
    private const val FORMAT_VERSION = 1

    suspend fun export(context: Context, uri: Uri, dao: ZikirDao) {
        val root = JSONObject()
            .put("format", "recep-ayi-zikirleri-backup")
            .put("version", FORMAT_VERSION)
            .put("exportedAt", System.currentTimeMillis())
        val progress = JSONArray()
        dao.getAllSnapshot().forEach { item ->
            progress.put(JSONObject()
                .put("programDay", item.programDay)
                .put("zikirIndex", item.zikirIndex)
                .put("count", item.count)
                .put("completedAt", item.completedAt ?: JSONObject.NULL)
                .put("updatedAt", item.updatedAt))
        }
        val completion = dao.getCompletion() ?: CompletionRecord()
        root.put("progress", progress)
        root.put("completion", JSONObject()
            .put("prayerDone", completion.prayerDone)
            .put("duaDone", completion.duaDone))
        val prefs = context.getSharedPreferences("recep_settings", Context.MODE_PRIVATE)
        root.put("settings", JSONObject()
            .put("monthLength", prefs.getInt("month_length", 30))
            .put("notifyDaily", prefs.getBoolean("notify_daily", true))
            .put("notifyIncomplete", prefs.getBoolean("notify_incomplete", true))
            .put("notifyPrevious", prefs.getBoolean("notify_previous", true))
            .put("hijriOffset", prefs.getInt("hijri_offset", HijriDateProvider.DEFAULT_OFFSET_DAYS))
            .put("themeId", prefs.getInt("theme_id", 0))
            .put("dailyHour", prefs.getInt("time_daily_hour", 12))
            .put("dailyMinute", prefs.getInt("time_daily_minute", 0))
            .put("incompleteHour", prefs.getInt("time_incomplete_hour", 16))
            .put("incompleteMinute", prefs.getInt("time_incomplete_minute", 0))
            .put("previousHour", prefs.getInt("time_previous_hour", 9))
            .put("previousMinute", prefs.getInt("time_previous_minute", 0)))
        context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(root.toString(2)) }
            ?: error("Yedek dosyası oluşturulamadı.")
    }

    suspend fun import(context: Context, uri: Uri, dao: ZikirDao) {
        val raw = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            ?: error("Yedek dosyası okunamadı.")
        val root = JSONObject(raw)
        require(root.optString("format") == "recep-ayi-zikirleri-backup") { "Dosya bu uygulamanın yedeği değil." }
        require(root.optInt("version") == FORMAT_VERSION) { "Desteklenmeyen yedek sürümü." }
        val array = root.getJSONArray("progress")
        require(array.length() <= 60) { "Yedek dosyasında beklenenden fazla kayıt var." }
        val rows = (0 until array.length()).map { i ->
            val item = array.getJSONObject(i)
            val day = item.getInt("programDay")
            val index = item.getInt("zikirIndex")
            val count = item.getInt("count")
            require(day in 1..30 && index in 1..30 && count in 0..1000) { "Yedekte geçersiz zikir kaydı var." }
            ZikirProgress(
                programDay = day,
                zikirIndex = index,
                count = count,
                completedAt = if (item.isNull("completedAt")) null else item.getLong("completedAt"),
                updatedAt = item.optLong("updatedAt", System.currentTimeMillis())
            )
        }
        require(rows.map { it.programDay to it.zikirIndex }.distinct().size == rows.size) { "Yedekte yinelenen zikir kaydı var." }
        val c = root.optJSONObject("completion") ?: JSONObject()
        val completion = CompletionRecord(prayerDone = c.optBoolean("prayerDone"), duaDone = c.optBoolean("duaDone"))
        val settings = root.optJSONObject("settings")
        val restoredMonthLength = settings?.optInt("monthLength", 30) ?: 30
        require(restoredMonthLength == 29 || restoredMonthLength == 30) { "Yedekte geçersiz Recep ayı uzunluğu var." }
        val offset = settings?.optInt("hijriOffset", HijriDateProvider.DEFAULT_OFFSET_DAYS)
            ?: HijriDateProvider.DEFAULT_OFFSET_DAYS
        require(offset in -2..2) { "Yedekte geçersiz Hicrî tarih düzeltmesi var." }
        fun validTime(hour: Int, minute: Int) = hour in 0..23 && minute in 0..59
        require(validTime(settings?.optInt("dailyHour", 12) ?: 12, settings?.optInt("dailyMinute", 0) ?: 0)) { "Günlük bildirim saati geçersiz." }
        require(validTime(settings?.optInt("incompleteHour", 16) ?: 16, settings?.optInt("incompleteMinute", 0) ?: 0)) { "Yarım kalan bildirim saati geçersiz." }
        require(validTime(settings?.optInt("previousHour", 9) ?: 9, settings?.optInt("previousMinute", 0) ?: 0)) { "Eksik zikir bildirim saati geçersiz." }
        dao.replaceAll(rows, completion)
        if (settings != null) {
            val monthLength = restoredMonthLength
            context.getSharedPreferences("recep_settings", Context.MODE_PRIVATE).edit()
                .putInt("month_length", monthLength)
                .putBoolean("notify_daily", settings.optBoolean("notifyDaily", true))
                .putBoolean("notify_incomplete", settings.optBoolean("notifyIncomplete", true))
                .putBoolean("notify_previous", settings.optBoolean("notifyPrevious", true))
                .putInt("hijri_offset", offset)
                .putInt("theme_id", settings.optInt("themeId", 0))
                .putInt("time_daily_hour", settings.optInt("dailyHour", 12))
                .putInt("time_daily_minute", settings.optInt("dailyMinute", 0))
                .putInt("time_incomplete_hour", settings.optInt("incompleteHour", 16))
                .putInt("time_incomplete_minute", settings.optInt("incompleteMinute", 0))
                .putInt("time_previous_hour", settings.optInt("previousHour", 9))
                .putInt("time_previous_minute", settings.optInt("previousMinute", 0))
                .apply()
        }
    }
}
