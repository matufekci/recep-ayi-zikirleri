package com.recepayizikirleri.app

import android.os.Bundle
import android.net.Uri
import android.widget.Toast
import android.os.Build
import android.content.pm.PackageManager
import com.recepayizikirleri.app.notifications.NotificationScheduler
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.recepayizikirleri.app.data.*
import kotlinx.coroutines.launch

private val Emerald = Color(0xFF0B3B32)
private val Deep = Color(0xFF062923)
private val Gold = Color(0xFFD8B56D)
private val Cream = Color(0xFFF6EBD4)
private val Ink = Color(0xFF27352E)

class MainActivity : ComponentActivity() {
    private val dao by lazy { ZikirDatabase.get(this).dao() }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationScheduler.scheduleAll(this)
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 410)
        }
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Emerald, secondary = Gold, background = Cream, surface = Cream)) {
                var tab by remember { mutableIntStateOf(0) }
                val initialHijri = remember { HijriDateProvider.today() }
                var monthLength by remember { mutableIntStateOf(getSharedPreferences("recep_settings", MODE_PRIVATE).getInt("month_length", 30)) }
                var selectedDay by remember { mutableIntStateOf(if (initialHijri.month == 7) initialHijri.day.coerceIn(1, 30) else 1) }
                var all by remember { mutableStateOf(emptyList<ZikirProgress>()) }
                var active by remember { mutableStateOf<Program.Task?>(null) }
                var count by remember { mutableIntStateOf(0) }
                var undo by remember { mutableStateOf(listOf<Int>()) }
                var prayer by remember { mutableStateOf(false) }
                var dua by remember { mutableStateOf(false) }
                var showFinish by remember { mutableStateOf(false) }
                val settingsPrefs = getSharedPreferences("recep_settings", MODE_PRIVATE)
                var dailyNotify by remember { mutableStateOf(settingsPrefs.getBoolean("notify_daily", true)) }
                var incompleteNotify by remember { mutableStateOf(settingsPrefs.getBoolean("notify_incomplete", true)) }
                var previousNotify by remember { mutableStateOf(settingsPrefs.getBoolean("notify_previous", true)) }
                var pendingRestore by remember { mutableStateOf<Uri?>(null) }
                val exportBackup = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
                    if (uri != null) lifecycleScope.launch {
                        runCatching { BackupManager.export(this@MainActivity, uri, dao) }
                            .onSuccess { Toast.makeText(this@MainActivity, "Yedek başarıyla oluşturuldu.", Toast.LENGTH_LONG).show() }
                            .onFailure { Toast.makeText(this@MainActivity, "Yedekleme başarısız: " + it.message, Toast.LENGTH_LONG).show() }
                    }
                }
                val importBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                    pendingRestore = uri
                }
                LaunchedEffect(Unit) {
                    dao.observeAll().collect { all = it }
                }
                LaunchedEffect(Unit) {
                    val c = dao.getCompletion() ?: CompletionRecord()
                    prayer = c.prayerDone
                    dua = c.duaDone
                }
                val tasks = Program.tasksForDay(selectedDay.coerceIn(1, monthLength), monthLength)
                val hijriLabel = remember { HijriDateProvider.today().display }
                val bedi = all.firstOrNull { it.programDay == 29 && it.zikirIndex == 29 }?.count ?: 0
                val varis = if (monthLength == 29) all.firstOrNull { it.programDay == 29 && it.zikirIndex == 30 }?.count ?: 0
                    else all.firstOrNull { it.programDay == 30 && it.zikirIndex == 30 }?.count ?: 0
                val finished = Program.isFinished(monthLength, bedi, varis)
                Scaffold(containerColor = Cream, bottomBar = {
                    NavigationBar(containerColor = Deep, contentColor = Cream) {
                        listOf("Ana Sayfa", "Tarihçe", "Zikir Listesi", "Ayarlar").forEachIndexed { i, label ->
                            NavigationBarItem(selected = tab == i, onClick = { tab = i },
                                icon = { Text(listOf("⌂", "◷", "☷", "⚙")[i], color = if (tab == i) Gold else Cream, fontSize = 20.sp) },
                                label = { Text(label, fontSize = 10.sp) })
                        }
                    }
                }) { padding ->
                    Column(Modifier.fillMaxSize().padding(padding).background(Cream)) {
                        Row(Modifier.fillMaxWidth().background(Deep).padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("☾", color = Gold, fontSize = 25.sp)
                            Spacer(Modifier.width(12.dp))
                            Text("Recep Ayı Zikirleri", color = Cream, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        }
                        when (tab) {
                            0 -> HomeScreen(selectedDay, monthLength, tasks, all, hijriLabel, onDay = { selectedDay = it }, onStart = { task ->
                                active = task
                                count = all.firstOrNull { p -> p.programDay == task.programDay && p.zikirIndex == task.zikirIndex }?.count ?: 0
                                undo = emptyList()
                            })
                            1 -> HistoryScreen(all)
                            2 -> ZikirListScreen(monthLength, all, onSelect = { selectedDay = it; tab = 0 })
                            else -> SettingsScreen(monthLength, { monthLength = it; selectedDay = selectedDay.coerceIn(1, it); getSharedPreferences("recep_settings", MODE_PRIVATE).edit().putInt("month_length", it).apply(); NotificationScheduler.scheduleAll(this@MainActivity) }, prayer, { prayer = it; saveCompletion(it, dua) }, dua, { dua = it; saveCompletion(prayer, it) },
                                onExport = { exportBackup.launch("recep-ayi-zikirleri-yedek.json") },
                                onImport = { importBackup.launch(arrayOf("application/json", "text/*", "*/*")) },
                                dailyNotify = dailyNotify, incompleteNotify = incompleteNotify, previousNotify = previousNotify,
                                onDailyNotify = { dailyNotify = it; settingsPrefs.edit().putBoolean("notify_daily", it).apply(); NotificationScheduler.scheduleAll(this@MainActivity) },
                                onIncompleteNotify = { incompleteNotify = it; settingsPrefs.edit().putBoolean("notify_incomplete", it).apply(); NotificationScheduler.scheduleAll(this@MainActivity) },
                                onPreviousNotify = { previousNotify = it; settingsPrefs.edit().putBoolean("notify_previous", it).apply(); NotificationScheduler.scheduleAll(this@MainActivity) })
                        }
                    }
                }
                active?.let { task ->
                    AlertDialog(onDismissRequest = { active = null }, containerColor = Cream,
                        title = { Text(task.name, color = Emerald, fontWeight = FontWeight.Bold) },
                        text = {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${task.programDay}. Gün • Hedef 1000", color = Ink)
                                Spacer(Modifier.height(14.dp))
                                Box(Modifier.size(190.dp).clip(CircleShape).background(Emerald), contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("$count", color = Cream, fontSize = 42.sp, fontWeight = FontWeight.Bold)
                                        Text("/ 1000", color = Gold)
                                    }
                                }
                                Text("Kalan: ${(1000-count).coerceAtLeast(0)}", color = Ink)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                    listOf(1, 10, 100).forEach { n ->
                                        Button(onClick = { undo = undo + count; count = (count+n).coerceAtMost(1000); persist(task, count) },
                                            colors = ButtonDefaults.buttonColors(containerColor = Emerald)) { Text("+$n") }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { if (undo.isNotEmpty()) { count = undo.last(); undo = undo.dropLast(1); persist(task, count) } }) { Text("Geri al") }
                                    OutlinedButton(onClick = { undo = undo + count; count = 0; persist(task, count) }) { Text("Sıfırla") }
                                }
                            }
                        },
                        confirmButton = { TextButton(onClick = { count = 1000; persist(task, count); active = null; if (finished || (task.zikirIndex == 30 && monthLength == 30) || (task.zikirIndex == 30 && monthLength == 29 && bedi >= 1000)) showFinish = true }) { Text("Zikir Tamamla", color = Emerald) } },
                        dismissButton = { TextButton(onClick = { active = null }) { Text("Kapat") } })
                }
                if (pendingRestore != null) {
                    AlertDialog(
                        onDismissRequest = { pendingRestore = null },
                        title = { Text("Yedeği geri yükle?") },
                        text = { Text("Mevcut zikir kayıtları ve tamamlanma işaretleri yedekteki verilerle değiştirilecek. Bu işlem geri alınamaz.") },
                        confirmButton = {
                            TextButton(onClick = {
                                val uri = pendingRestore
                                pendingRestore = null
                                if (uri != null) lifecycleScope.launch {
                                    runCatching { BackupManager.import(this@MainActivity, uri, dao) }
                                         .onSuccess {
                                            val restoredPrefs = getSharedPreferences("recep_settings", MODE_PRIVATE)
                                            monthLength = restoredPrefs.getInt("month_length", 30)
                                            selectedDay = selectedDay.coerceIn(1, monthLength)
                                            dailyNotify = restoredPrefs.getBoolean("notify_daily", true)
                                            incompleteNotify = restoredPrefs.getBoolean("notify_incomplete", true)
                                            previousNotify = restoredPrefs.getBoolean("notify_previous", true)
                                            lifecycleScope.launch {
                                                val restoredCompletion = dao.getCompletion() ?: CompletionRecord()
                                                prayer = restoredCompletion.prayerDone
                                                dua = restoredCompletion.duaDone
                                            }
                                            NotificationScheduler.scheduleAll(this@MainActivity)
                                            Toast.makeText(this@MainActivity, "Yedek geri yüklendi.", Toast.LENGTH_LONG).show()
                                        }
                                        .onFailure { Toast.makeText(this@MainActivity, "Geri yükleme başarısız: " + it.message, Toast.LENGTH_LONG).show() }
                                }
                            }) { Text("Geri Yükle") }
                        },
                        dismissButton = { TextButton(onClick = { pendingRestore = null }) { Text("Vazgeç") } }
                    )
                }
                if (showFinish || finished) {
                    AlertDialog(onDismissRequest = { showFinish = false }, containerColor = Cream,
                        title = { Text("Program Tamamlandı!", color = Emerald, fontWeight = FontWeight.Bold) },
                        text = { Column {
                            Text("Recep ayı zikir programını tamamladınız. Allah kabul eylesin.")
                            Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(prayer, { prayer = it; saveCompletion(it, dua) }); Text("İki rekât şükür namazı") }
                            Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(dua, { dua = it; saveCompletion(prayer, it) }); Text("Dua") }
                        } },
                        confirmButton = { TextButton(onClick = { showFinish = false }) { Text("Tamam") } })
                }
            }
        }
    }
    private fun persist(task: Program.Task, value: Int) {
        lifecycleScope.launch {
            dao.put(ZikirProgress(programDay = task.programDay, zikirIndex = task.zikirIndex, count = value,
                completedAt = if (value >= 1000) System.currentTimeMillis() else null))
        }
    }
    private fun saveCompletion(prayer: Boolean, dua: Boolean) {
        lifecycleScope.launch { dao.putCompletion(CompletionRecord(prayerDone = prayer, duaDone = dua)) }
    }
}

@Composable private fun HomeScreen(day: Int, monthLength: Int, tasks: List<Program.Task>, all: List<ZikirProgress>, dateLabel: String,
                                   onDay: (Int) -> Unit, onStart: (Program.Task) -> Unit) {
    val total = all.sumOf { it.count }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        item {
            Text("HİCRÎ TAKVİM", color = Emerald, fontWeight = FontWeight.SemiBold)
            Text(dateLabel, color = Gold)
            Text("Program günü $day / $monthLength", color = Gold)
            Spacer(Modifier.height(14.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Emerald), shape = RoundedCornerShape(26.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Bugünün Zikri", color = Gold)
                    tasks.forEach { task ->
                        val n = all.firstOrNull { it.programDay == task.programDay && it.zikirIndex == task.zikirIndex }?.count ?: 0
                        Text(task.name, color = Cream, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        Text("$n / 1000", color = Cream, fontSize = 19.sp)
                        LinearProgressIndicator(progress = { n / 1000f }, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), color = Gold)
                        Button(onClick = { onStart(task) }, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Deep), modifier = Modifier.fillMaxWidth()) { Text("▶  Zikre Başla") }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) { Text("Toplam çekilen zikir", color = Ink); Text(total.toString(), color = Emerald, fontSize = 26.sp, fontWeight = FontWeight.Bold) }
            }
            Spacer(Modifier.height(12.dp))
            Text("Gün seçimi", color = Emerald, fontWeight = FontWeight.Bold)
            (1..monthLength).chunked(6).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    row.forEach { d -> FilterChip(selected = d == day, onClick = { onDay(d) }, label = { Text("$d") }) }
                }
            }
        }
    }
}

@Composable private fun HistoryScreen(all: List<ZikirProgress>) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
        items(all) { p ->
            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (p.count >= 1000) "✓" else "◷", color = Emerald, fontSize = 22.sp)
                    Spacer(Modifier.width(12.dp))
                    Column { Text("${p.programDay}. Gün • ${Program.items[p.zikirIndex-1].name}", color = Ink, fontWeight = FontWeight.Bold); Text("${p.count}/1000", color = Emerald) }
                }
            }
        }
        if (all.isEmpty()) item { Text("Henüz zikir kaydı bulunmuyor.", color = Ink) }
    }
}

@Composable private fun ZikirListScreen(monthLength: Int, all: List<ZikirProgress>, onSelect: (Int) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
        items((1..monthLength).toList()) { day ->
            val names = Program.tasksForDay(day, monthLength).joinToString(" + ") { it.name }
            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("$day", color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(14.dp))
                    Text(names, color = Emerald, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    TextButton(onClick = { onSelect(day) }) { Text("Aç") }
                }
            }
        }
    }
}

@Composable private fun SettingsScreen(monthLength: Int, setMonthLength: (Int) -> Unit, prayer: Boolean, setPrayer: (Boolean) -> Unit,
                                       dua: Boolean, setDua: (Boolean) -> Unit, onExport: () -> Unit, onImport: () -> Unit,
                                       dailyNotify: Boolean, incompleteNotify: Boolean, previousNotify: Boolean,
                                       onDailyNotify: (Boolean) -> Unit, onIncompleteNotify: (Boolean) -> Unit, onPreviousNotify: (Boolean) -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Text("Takvim Ayarları", color = Emerald, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text("Recep ayının uzunluğu", color = Ink)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = monthLength == 29, onClick = { setMonthLength(29) }, label = { Text("29 Gün") })
            FilterChip(selected = monthLength == 30, onClick = { setMonthLength(30) }, label = { Text("30 Gün") })
        }
        Spacer(Modifier.height(20.dp))
        Text("Tamamlanma görevleri", color = Emerald, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(prayer, setPrayer); Text("İki rekât şükür namazı") }
        Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(dua, setDua); Text("Dua") }
        Spacer(Modifier.height(20.dp))
        Text("Bildirim Ayarları", color = Emerald, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Günlük zikir • 12.00", color = Ink); Switch(dailyNotify, onDailyNotify)
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Yarım kalan zikir • 16.00", color = Ink); Switch(incompleteNotify, onIncompleteNotify)
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Önceki gün eksikleri • 09.00", color = Ink); Switch(previousNotify, onPreviousNotify)
        }
        Spacer(Modifier.height(12.dp))
        Text("Yedekleme", color = Emerald, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text("Zikir ilerlemesi ve tamamlanma işaretlerini JSON dosyası olarak saklayabilir veya geri yükleyebilirsin.", color = Ink, fontSize = 13.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onExport, colors = ButtonDefaults.buttonColors(containerColor = Emerald)) { Text("Yedek Oluştur") }
            OutlinedButton(onClick = onImport) { Text("Yedeği Geri Yükle") }
        }
        Spacer(Modifier.height(12.dp))
        Text("Hicrî tarih düzeltmesi ve bildirim saatlerini özelleştirme seçenekleri sonraki geliştirme aşamasındadır.", color = Ink, fontSize = 12.sp)
    }
}
