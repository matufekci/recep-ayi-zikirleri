package com.recepayizikirleri.app.data

import android.content.Context
import android.net.Uri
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
            .put("notifyPrevious", prefs.getBoolean("notify_previous", true)))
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
        dao.replaceAll(rows, completion)
        if (settings != null) {
            val monthLength = restoredMonthLength
            context.getSharedPreferences("recep_settings", Context.MODE_PRIVATE).edit()
                .putInt("month_length", monthLength)
                .putBoolean("notify_daily", settings.optBoolean("notifyDaily", true))
                .putBoolean("notify_incomplete", settings.optBoolean("notifyIncomplete", true))
                .putBoolean("notify_previous", settings.optBoolean("notifyPrevious", true))
                .apply()
        }
    }
}
