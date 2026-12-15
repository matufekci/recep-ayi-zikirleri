package com.recepayizikirleri.app

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import android.os.Build
import android.content.pm.PackageManager
import com.recepayizikirleri.app.notifications.NotificationScheduler
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.unit.Dp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.border
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.lifecycleScope
import com.recepayizikirleri.app.data.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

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
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Emerald, secondary = Gold, background = Cream, surface = Cream)) {
                var tab by remember { mutableIntStateOf(0) }
                val settingsPrefs = getSharedPreferences("recep_settings", MODE_PRIVATE)
                // Android ICU'nun yerel Hicrî hesabı Türkiye'de kullanılan takvimden bu tarihte
                // bir gün geride kalabildiği için ilk kurulum varsayılanı +1 gündür.
                // Kullanıcının daha önce seçtiği düzeltme değeri aynen korunur.
                var hijriOffset by remember {
                    mutableIntStateOf(
                        if (settingsPrefs.contains("hijri_offset")) settingsPrefs.getInt("hijri_offset", 1) else 1
                    )
                }
                val initialHijri = remember(hijriOffset) { HijriDateProvider.today(hijriOffset) }
                var monthLength by remember { mutableIntStateOf(settingsPrefs.getInt("month_length", 30)) }
                var selectedDay by remember { mutableIntStateOf(if (initialHijri.month == 7) initialHijri.day.coerceIn(1, 30) else 1) }
                var all by remember { mutableStateOf(emptyList<ZikirProgress>()) }
                var active by remember { mutableStateOf<Program.Task?>(null) }
                var pendingStart by remember { mutableStateOf<Program.Task?>(null) }
                var count by remember { mutableIntStateOf(0) }
                var undo by remember { mutableStateOf(listOf<Int>()) }
                var prayer by remember { mutableStateOf(false) }
                var dua by remember { mutableStateOf(false) }
                var showFinish by remember { mutableStateOf(false) }
                var welcomeDone by remember { mutableStateOf(getSharedPreferences("recep_settings", MODE_PRIVATE).getBoolean("welcome_done", false)) }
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
                val hijriLabel = remember(hijriOffset) { HijriDateProvider.today(hijriOffset).display }
                val bedi = all.firstOrNull { it.programDay == 29 && it.zikirIndex == 29 }?.count ?: 0
                val varis = if (monthLength == 29) all.firstOrNull { it.programDay == 29 && it.zikirIndex == 30 }?.count ?: 0
                    else all.firstOrNull { it.programDay == 30 && it.zikirIndex == 30 }?.count ?: 0
                val finished = Program.isFinished(monthLength, bedi, varis)
                Scaffold(containerColor = Cream, bottomBar = {
                    if (tab != 2 && welcomeDone && active == null && pendingStart == null && !showFinish && !finished) NavigationBar(
                        containerColor = Cream,
                        contentColor = Emerald,
                        tonalElevation = 8.dp,
                        modifier = Modifier.border(width = 1.dp, color = Gold.copy(alpha = .45f))
                    ) {
                        val navIcons = listOf(Icons.Outlined.Home, Icons.Outlined.History, Icons.Outlined.MenuBook, Icons.Outlined.Settings)
                        listOf("Ana Sayfa", "Tarihçe", "Zikir Listesi", "Ayarlar").forEachIndexed { i, label ->
                            NavigationBarItem(
                                selected = tab == i,
                                onClick = { tab = i },
                                icon = { Icon(imageVector = navIcons[i], contentDescription = label) },
                                label = { Text(label, fontSize = 9.sp, fontWeight = if (tab == i) FontWeight.Bold else FontWeight.Normal) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Emerald,
                                    selectedTextColor = Emerald,
                                    indicatorColor = Color(0xFFDCE9D4),
                                    unselectedIconColor = Ink.copy(alpha = .58f),
                                    unselectedTextColor = Ink.copy(alpha = .58f)
                                )
                            )
                        }
                    }
                }) { padding ->
                    Column(Modifier.fillMaxSize().padding(padding).background(Cream)) {
                        Row(
                            Modifier.fillMaxWidth().height(64.dp)
                                .background(Brush.horizontalGradient(listOf(Deep, Color(0xFF124338), Deep)))
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { tab = if (tab == 0) 2 else 0 }) {
                                Text(if (tab == 0) "☰" else "‹", color = Cream, fontSize = if (tab == 0) 24.sp else 34.sp,
                                    textAlign = TextAlign.Center)
                            }
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                if (tab == 0) {
                                    Text("Recep Ayı", color = Cream, fontSize = 19.sp, fontWeight = FontWeight.SemiBold,
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.Serif, lineHeight = 20.sp)
                                    Text("Zikirleri", color = Cream, fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.Serif, lineHeight = 19.sp)
                                } else {
                                    Text(when (tab) { 1 -> "Tarihçe"; 2 -> "Recep Ayı Zikirleri"; else -> "Ayarlar" },
                                        color = Cream, fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.Serif, textAlign = TextAlign.Center)
                                }
                            }
                            if (tab == 0 || tab == 3) {
                                IconButton(onClick = { tab = 3 }) {
                                    Icon(Icons.Outlined.Settings, contentDescription = "Ayarlar", tint = Cream)
                                }
                            } else if (tab == 2) {
                                IconButton(onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "Recep Ayı Zikirleri")
                                    }
                                    startActivity(Intent.createChooser(shareIntent, "Uygulamayı paylaş"))
                                }) { Text("↗", color = Cream, fontSize = 24.sp) }
                            } else {
                                IconButton(onClick = { tab = 3 }) { Text("▦", color = Cream, fontSize = 20.sp) }
                            }
                        }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, Gold.copy(alpha = .75f), Color.Transparent))))
                        when (tab) {
                            0 -> HomeScreen(selectedDay, monthLength, tasks, all, hijriLabel, onDay = { selectedDay = it }, onStart = { task ->
                                pendingStart = task
                            })
                            1 -> HistoryScreen(monthLength, all)
                            2 -> ZikirListScreen(selectedDay, monthLength, all, onSelect = { selectedDay = it; tab = 0 })
                            else -> SettingsScreen(monthLength, { monthLength = it; selectedDay = selectedDay.coerceIn(1, it); getSharedPreferences("recep_settings", MODE_PRIVATE).edit().putInt("month_length", it).apply(); NotificationScheduler.scheduleAll(this@MainActivity) }, prayer, { prayer = it; saveCompletion(it, dua) }, dua, { dua = it; saveCompletion(prayer, it) },
                                onExport = { exportBackup.launch("recep-ayi-zikirleri-yedek.json") },
                                onImport = { importBackup.launch(arrayOf("application/json", "text/*", "*/*")) },
                                dailyNotify = dailyNotify, incompleteNotify = incompleteNotify, previousNotify = previousNotify,
                                hijriOffset = hijriOffset, onHijriOffset = { hijriOffset = it; settingsPrefs.edit().putInt("hijri_offset", it).apply() },
                                dailyTime = "%02d:%02d".format(settingsPrefs.getInt("time_daily_hour", 12), settingsPrefs.getInt("time_daily_minute", 0)),
                                incompleteTime = "%02d:%02d".format(settingsPrefs.getInt("time_incomplete_hour", 16), settingsPrefs.getInt("time_incomplete_minute", 0)),
                                previousTime = "%02d:%02d".format(settingsPrefs.getInt("time_previous_hour", 9), settingsPrefs.getInt("time_previous_minute", 0)),
                                onSaveTimes = { daily, incomplete, previous ->
                                    fun saveTime(prefix: String, value: String) {
                                        val parts = value.split(":")
                                        val hour = parts.getOrNull(0)?.toIntOrNull()
                                        val minute = parts.getOrNull(1)?.toIntOrNull()
                                        if (hour != null && minute != null && hour in 0..23 && minute in 0..59) {
                                            settingsPrefs.edit().putInt("time_${prefix}_hour", hour).putInt("time_${prefix}_minute", minute).apply()
                                        }
                                    }
                                    saveTime("daily", daily); saveTime("incomplete", incomplete); saveTime("previous", previous)
                                    NotificationScheduler.scheduleAll(this@MainActivity)
                                },
                                onDailyNotify = { dailyNotify = it; settingsPrefs.edit().putBoolean("notify_daily", it).apply(); NotificationScheduler.scheduleAll(this@MainActivity) },
                                onIncompleteNotify = { incompleteNotify = it; settingsPrefs.edit().putBoolean("notify_incomplete", it).apply(); NotificationScheduler.scheduleAll(this@MainActivity) },
                                onPreviousNotify = { previousNotify = it; settingsPrefs.edit().putBoolean("notify_previous", it).apply(); NotificationScheduler.scheduleAll(this@MainActivity) })
                        }
                    }
                }
                pendingStart?.let { task ->
                    AlertDialog(
                        onDismissRequest = { pendingStart = null },
                        containerColor = Color(0xFFFFF5E2),
                        shape = RoundedCornerShape(26.dp),
                        title = {
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("☘", color = Emerald, fontSize = 42.sp)
                                Spacer(Modifier.height(5.dp))
                                Text("Zikri Başlattınız", color = Deep, fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold, fontFamily = androidx.compose.ui.text.font.FontFamily.Serif)
                            }
                        },
                        text = {
                            Text("Allah'ım! Bu zikirleri samimiyetle senin rızan için çekmeyi nasip eyle.",
                                color = Ink, fontSize = 14.sp, textAlign = TextAlign.Center)
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    active = task
                                    count = all.firstOrNull { p -> p.programDay == task.programDay && p.zikirIndex == task.zikirIndex }?.count ?: 0
                                    undo = emptyList()
                                    pendingStart = null
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Emerald)
                            ) { Text("TAMAM", color = Cream, fontWeight = FontWeight.Bold) }
                        }
                    )
                }
                active?.let { task ->
                    var confirmComplete by remember(task) { mutableStateOf(false) }
                    var confirmReset by remember(task) { mutableStateOf(false) }
                    val haptics = LocalHapticFeedback.current
                    val currentProgress = (count / 1000f).coerceIn(0f, 1f)
                    Dialog(onDismissRequest = { active = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
                        Surface(modifier = Modifier.fillMaxSize(), color = Deep) {
                            Box(Modifier.fillMaxSize().background(Deep)) {
                                Image(
                                    painter = painterResource(id = R.drawable.mosque_courtyard),
                                    contentDescription = "Gece ışıklarıyla aydınlatılmış cami mimarisi",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxWidth().height(560.dp)
                                )
                                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x33000000), Color(0xD9062923), Deep))))
                            Column(
                                Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(onClick = { active = null }) { Text("‹  GERİ", color = Gold, fontWeight = FontWeight.Bold) }
                                        Spacer(Modifier.weight(1f))
                                        Text("RECEP AYI ZİKİRLERİ", color = Cream.copy(alpha = .75f), fontSize = 10.sp, letterSpacing = 1.5.sp)
                                    }
                                    Spacer(Modifier.height(18.dp))
                                    Text("${task.programDay}. GÜN", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                                    Text(task.name, color = Cream, fontSize = 27.sp, fontWeight = FontWeight.Bold, fontFamily = androidx.compose.ui.text.font.FontFamily.Serif, textAlign = TextAlign.Center)
                                    Text("1000 ZİKİR HEDEFİ", color = Cream.copy(alpha = .65f), fontSize = 11.sp, letterSpacing = 1.5.sp)
                                }
                                Box(Modifier.size(270.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(progress = { currentProgress }, modifier = Modifier.fillMaxSize(), color = Gold, trackColor = Cream.copy(alpha = .13f), strokeWidth = 13.dp)
                                    Box(Modifier.size(236.dp).clip(CircleShape).background(Color(0xFF0D3B32)).border(1.dp, Gold.copy(alpha = .55f), CircleShape), contentAlignment = Alignment.Center) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(count.toString(), color = Cream, fontSize = 62.sp, fontWeight = FontWeight.Light)
                                            Text("/ 1000", color = Gold, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                                            Spacer(Modifier.height(5.dp))
                                            Text("KALAN ${(1000-count).coerceAtLeast(0)}", color = Cream.copy(alpha = .7f), fontSize = 10.sp, letterSpacing = 1.5.sp)
                                        }
                                    }
                                }
                                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                        listOf(1, 10, 100).forEach { n ->
                                            Button(onClick = {
                                                if (count < 1000) {
                                                    undo = undo + count
                                                    count = (count + n).coerceAtMost(1000)
                                                    persist(task, count)
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                            }, modifier = Modifier.weight(1f).height(58.dp), shape = RoundedCornerShape(16.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = if (n == 1) Color(0xFFE8D7B4) else Color(0xFF236653), contentColor = if (n == 1) Deep else Cream)
                                            ) { Text("+$n", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                        OutlinedButton(onClick = { if (undo.isNotEmpty()) { count = undo.last(); undo = undo.dropLast(1); persist(task, count) } }, modifier = Modifier.weight(1f).height(48.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .65f)), colors = ButtonDefaults.outlinedButtonColors(contentColor = Cream)) { Text("↶  GERİ AL") }
                                        OutlinedButton(onClick = { confirmReset = true }, modifier = Modifier.weight(1f).height(48.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .65f)), colors = ButtonDefaults.outlinedButtonColors(contentColor = Cream)) { Text("SIFIRLA") }
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    Button(onClick = { confirmComplete = true }, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE4C58A), contentColor = Deep)) { Text("ZİKİRİ TAMAMLA", fontWeight = FontWeight.Bold, letterSpacing = 1.sp) }
                                    Spacer(Modifier.height(6.dp))
                                    Text("İlerlemeniz her sayımda otomatik kaydedilir.", color = Cream.copy(alpha = .58f), fontSize = 10.sp)
                                }
                            }
                            }
                        }
                    }
                    if (confirmComplete) AlertDialog(
                        onDismissRequest = { confirmComplete = false }, containerColor = Cream,
                        title = { Text("Zikri tamamla?", color = Emerald, fontWeight = FontWeight.Bold) },
                        text = { Text("${task.name} zikri 1000/1000 olarak işaretlenecek. Bu işlem kayıt altına alınacak.") },
                        confirmButton = { TextButton(onClick = {
                            count = 1000; persist(task, count); active = null; confirmComplete = false
                            val bediAfter = if (task.zikirIndex == 29) 1000 else bedi
                            val varisAfter = if (task.zikirIndex == 30) 1000 else varis
                            if (Program.isFinished(monthLength, bediAfter, varisAfter)) showFinish = true
                        }) { Text("ONAYLA", color = Emerald, fontWeight = FontWeight.Bold) } },
                        dismissButton = { TextButton(onClick = { confirmComplete = false }) { Text("VAZGEÇ") } }
                    )
                    if (confirmReset) AlertDialog(
                        onDismissRequest = { confirmReset = false }, containerColor = Cream,
                        title = { Text("Sayacı sıfırla?", color = Emerald, fontWeight = FontWeight.Bold) },
                        text = { Text("Bu zikrin mevcut sayımı sıfırlanacak.") },
                        confirmButton = { TextButton(onClick = { undo = undo + count; count = 0; persist(task, count); confirmReset = false }) { Text("SIFIRLA", color = Emerald) } },
                        dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("VAZGEÇ") } }
                    )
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
                                            hijriOffset = restoredPrefs.getInt("hijri_offset", 0)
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
                if (!welcomeDone) {
                    WelcomeScreen(onContinue = {
                        welcomeDone = true
                        settingsPrefs.edit().putBoolean("welcome_done", true).apply()
                        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 410)
                        }
                    })
                }
                if (showFinish || finished) {
                    Dialog(onDismissRequest = { showFinish = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
                        Box(Modifier.fillMaxSize().background(Deep)) {
                            Image(
                                    painter = painterResource(id = R.drawable.mosque_courtyard),
                                    contentDescription = "Gün batımında cami silüeti",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x66062923), Color(0xB8062923), Color(0xF2062923)))))
                            Column(
                                Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Spacer(Modifier.height(10.dp))
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(Modifier.size(112.dp).clip(RoundedCornerShape(30.dp))
                                        .background(Color(0xEE07382E)).border(2.dp, Gold, RoundedCornerShape(30.dp)),
                                        contentAlignment = Alignment.Center) {
                                        Text("✓", color = Gold, fontSize = 66.sp, fontWeight = FontWeight.Light)
                                    }
                                    Spacer(Modifier.height(20.dp))
                                    Text("$monthLength Gün Tamamlandı!", color = Gold, fontSize = 27.sp, fontWeight = FontWeight.Bold,
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.Serif, textAlign = TextAlign.Center)
                                    Spacer(Modifier.height(14.dp))
                                    Text("Recep ayı zikirlerini başarıyla tamamladınız.\nAllah kabul eylesin.",
                                        color = Cream, fontSize = 16.sp, textAlign = TextAlign.Center, lineHeight = 24.sp)
                                }
                                Card(
                                    Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E2C1)),
                                    shape = RoundedCornerShape(22.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Gold)
                                ) {
                                    Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Şükür Namazı (2 Rekât)", color = Deep, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Checkbox(prayer, { prayer = it; saveCompletion(it, dua) })
                                            Text("Şükür namazını kıldım", color = Ink, fontSize = 13.sp)
                                        }
                                        Divider(color = Gold.copy(alpha = .6f))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Checkbox(dua, { dua = it; saveCompletion(prayer, it) })
                                            Text("Dua ettim", color = Ink, fontSize = 13.sp)
                                        }
                                    }
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Rabbine sadakat, hayatına bereket getirir.", color = Cream.copy(alpha = .82f), fontSize = 11.sp)
                                    Spacer(Modifier.height(14.dp))
                                    Button(
                                        onClick = { showFinish = false },
                                        modifier = Modifier.fillMaxWidth().height(54.dp).shadow(6.dp, RoundedCornerShape(50.dp)),
                                        shape = RoundedCornerShape(50.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF176447), contentColor = Cream)
                                    ) { Text("TAMAM", fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp) }
                                }
                            }
                        }
                    }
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
    val missedTasks = (1 until day).sumOf { previousDay ->
        Program.tasksForDay(previousDay, monthLength).count { task ->
            (all.firstOrNull { it.programDay == task.programDay && it.zikirIndex == task.zikirIndex }?.count ?: 0) < 1000
        }
    }
    val completedDays = (1..monthLength).count { d ->
        Program.tasksForDay(d, monthLength).all { task ->
            (all.firstOrNull { it.programDay == task.programDay && it.zikirIndex == task.zikirIndex }?.count ?: 0) >= 1000
        }
    }
    LazyColumn(
        Modifier.fillMaxSize().background(Cream),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(bottom = 18.dp)
    ) {
        item {
            Box(
                Modifier.fillMaxWidth().height(570.dp)
                    .background(Deep)
            ) {
                Image(
                                    painter = painterResource(id = R.drawable.mosque_courtyard),
                                    contentDescription = "Cami avlusu, kubbeler ve minareler",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                Box(Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(Color(0x22062923), Color(0x8F062923), Color(0xF2062923)))
                ))
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.height(5.dp))
                    Text("✦  MÜBAREK RECEP AYI  ✦", color = Gold, fontSize = 10.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
                    Spacer(Modifier.height(9.dp))
                    Text(dateLabel, color = Cream, fontSize = 14.sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Serif)
                    Spacer(Modifier.height(12.dp))
                    Box(
                        Modifier.clip(RoundedCornerShape(50.dp))
                            .background(Color(0xFFF1DFB9))
                            .border(1.dp, Gold, RoundedCornerShape(50.dp))
                            .padding(horizontal = 22.dp, vertical = 8.dp)
                    ) {
                        Text("▦   Gün $day / $monthLength", color = Deep, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(18.dp))
                    Box(
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(topStart = 86.dp, topEnd = 86.dp, bottomStart = 26.dp, bottomEnd = 26.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xF20B3B32), Color(0xF0062923))))
                            .border(2.dp, Gold.copy(alpha = .9f), RoundedCornerShape(topStart = 86.dp, topEnd = 86.dp, bottomStart = 26.dp, bottomEnd = 26.dp))
                            .padding(horizontal = 16.dp, vertical = 17.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("BUGÜNÜN ZİKRİ", color = Gold, fontSize = 11.sp,
                                fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
                            Spacer(Modifier.height(6.dp))
                            tasks.forEachIndexed { index, task ->
                                val n = all.firstOrNull { it.programDay == task.programDay && it.zikirIndex == task.zikirIndex }?.count ?: 0
                                if (index > 0) Spacer(Modifier.height(10.dp))
                                Text(task.name, color = Cream, fontSize = if (tasks.size > 1) 21.sp else 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                                    textAlign = TextAlign.Center)
                                Text("1000 Defa", color = Cream.copy(alpha = .92f), fontSize = 16.sp)
                                Spacer(Modifier.height(10.dp))
                                Box(Modifier.size(if (tasks.size > 1) 142.dp else 174.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(
                                        progress = { (n / 1000f).coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxSize(),
                                        color = Color(0xFF36B96E),
                                        trackColor = Cream.copy(alpha = .26f),
                                        strokeWidth = 10.dp
                                    )
                                    Box(
                                        Modifier.size(if (tasks.size > 1) 122.dp else 150.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFF8EEDB))
                                            .border(2.dp, Gold, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("☘", color = Emerald, fontSize = 26.sp)
                                            Text("$n / 1000", color = Deep, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(13.dp))
                                Button(
                                    onClick = { onStart(task) },
                                    modifier = Modifier.fillMaxWidth(.94f).height(52.dp)
                                        .shadow(5.dp, RoundedCornerShape(50.dp)),
                                    shape = RoundedCornerShape(50.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF176447), contentColor = Cream)
                                ) {
                                    Text("▶   Zikre Başla", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Rabbinize yaklaşmak için bir adım daha…", color = Cream.copy(alpha = .9f),
                        fontSize = 12.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Serif)
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF5)),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .55f))
                ) {
                    Column(Modifier.padding(13.dp)) {
                        Text("TOPLAM ZİKİR", color = Ink.copy(alpha = .65f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(total.toString(), color = Emerald, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Card(
                    Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF5)),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .55f))
                ) {
                    Column(Modifier.padding(13.dp)) {
                        Text("TAMAMLANAN GÜN", color = Ink.copy(alpha = .65f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("$completedDays / $monthLength", color = Emerald, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Card(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF5)),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .55f))
            ) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("◷", color = Emerald, fontSize = 25.sp)
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text("ÖNCEKİ GÜNLERDEN EKSİK ZİKİR", color = Ink.copy(alpha = .7f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("$missedTasks zikir kaydı tamamlanmayı bekliyor", color = Emerald, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Card(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEAD9B8)),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Gold)
            ) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("☾", color = Emerald, fontSize = 30.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Recep ayının bereketiyle", color = Deep, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Rabbine daha yakın ol…", color = Ink, fontSize = 12.sp)
                    }
                    Text("✧", color = Gold, fontSize = 26.sp)
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Zikir günleri", color = Deep, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Serif)
                Spacer(Modifier.weight(1f))
                Text("Gün seçmek için Zikir Listesi'ni açın", color = Emerald.copy(alpha = .75f), fontSize = 10.sp)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable private fun WelcomeScreen(onContinue: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Deep)) {
        Image(
                                    painter = painterResource(id = R.drawable.mosque_courtyard),
                                    contentDescription = "Gece ışıklarıyla aydınlatılmış cami avlusu ve minareler",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
        Box(Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xA0062923), Color(0x33062923), Color(0xF0062923)))
        ))
        Column(
            Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(12.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(76.dp).clip(CircleShape)
                        .background(Color(0xCC062923))
                        .border(1.5.dp, Gold, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Text("☾", color = Gold, fontSize = 45.sp) }
                Spacer(Modifier.height(22.dp))
                Text("RECEP AYI", color = Gold, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                Text("Zikirleri", color = Cream, fontSize = 38.sp, fontWeight = FontWeight.Bold,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Serif, textAlign = TextAlign.Center)
                Spacer(Modifier.height(20.dp))
                Box(Modifier.width(130.dp).height(1.dp).background(Gold))
                Spacer(Modifier.height(18.dp))
                Text("Rabbinize yaklaşmak için\nbir adım daha…", color = Cream, fontSize = 15.sp,
                    textAlign = TextAlign.Center, lineHeight = 23.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Recep ayının zikir yolculuğunu takip edin; ilerlemenizi ve eksiklerinizi güvenle kaydedin.",
                    color = Cream.copy(alpha = .86f), fontSize = 12.sp, textAlign = TextAlign.Center, lineHeight = 18.sp)
                Spacer(Modifier.height(14.dp))
                Text("Bildirim izni yalnızca hatırlatmalar içindir. İzin vermeseniz de uygulamayı kullanabilirsiniz.",
                    color = Cream.copy(alpha = .7f), fontSize = 10.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = onContinue,
                    modifier = Modifier.fillMaxWidth().height(54.dp).shadow(7.dp, RoundedCornerShape(50.dp)),
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF176447), contentColor = Cream)
                ) { Text("BAŞLAYALIM", fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp) }
            }
        }
    }
}

@Composable private fun MosqueBanner(title: String, subtitle: String, height: Dp = 170.dp) {
    val shape = RoundedCornerShape(topStart = 66.dp, topEnd = 66.dp, bottomStart = 22.dp, bottomEnd = 22.dp)
    Box(
        Modifier.fillMaxWidth().height(height).shadow(8.dp, shape).clip(shape)
            .border(1.5.dp, Gold.copy(alpha = .9f), shape)
    ) {
        Image(
            painter = painterResource(id = R.drawable.mosque_courtyard),
            contentDescription = "Gece ışıklarıyla aydınlatılmış cami mimarisi",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x18000000), Color(0x4D062923), Color(0xF2062923)))))
        Column(Modifier.align(Alignment.BottomStart).padding(horizontal = 18.dp, vertical = 15.dp)) {
            Text("✦  RECEP AYI  ✦", color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(Modifier.height(4.dp))
            Text(title, color = Cream, fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = androidx.compose.ui.text.font.FontFamily.Serif)
            Box(Modifier.padding(top = 7.dp, bottom = 6.dp).width(48.dp).height(1.dp).background(Gold))
            Text(subtitle, color = Cream.copy(alpha = .9f), fontSize = 11.sp)
        }
    }
}

@Composable private fun HistoryScreen(monthLength: Int, all: List<ZikirProgress>) {
    var filter by remember { mutableIntStateOf(0) }
    val now = Calendar.getInstance()
    val currentMonth = now.get(Calendar.MONTH)
    val currentYear = now.get(Calendar.YEAR)
    val dateFormat = remember { SimpleDateFormat("dd.MM.yyyy", Locale("tr", "TR")) }

    fun matchesPeriod(progress: ZikirProgress): Boolean {
        val timestamp = progress.completedAt ?: return false
        val date = Calendar.getInstance().apply { timeInMillis = timestamp }
        return when (filter) {
            1 -> date.get(Calendar.YEAR) == currentYear && date.get(Calendar.MONTH) == currentMonth
            2 -> date.get(Calendar.YEAR) == currentYear
            else -> true
        }
    }

    val total = all.sumOf { it.count }
    val completedDays = (1..monthLength).count { day ->
        Program.tasksForDay(day, monthLength).all { task ->
            (all.firstOrNull { it.programDay == task.programDay && it.zikirIndex == task.zikirIndex }?.count ?: 0) >= 1000
        }
    }
    val pendingTasks = (1..monthLength).sumOf { day ->
        Program.tasksForDay(day, monthLength).count { task ->
            (all.firstOrNull { it.programDay == task.programDay && it.zikirIndex == task.zikirIndex }?.count ?: 0) < 1000
        }
    }
    val visibleDays = (1..monthLength).filter { day ->
        if (filter == 0) true
        else Program.tasksForDay(day, monthLength).any { task ->
            all.firstOrNull { it.programDay == task.programDay && it.zikirIndex == task.zikirIndex }?.let { matchesPeriod(it) } == true
        }
    }

    LazyColumn(Modifier.fillMaxSize().background(Cream).padding(horizontal = 16.dp), contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)) {
        item {
            MosqueBanner("Zikir Yolculuğunuz", "Günlük ilerlemenizi ve tamamlanma durumunuzu takip edin.", 142.dp)
            Spacer(Modifier.height(14.dp))
        }
        item {
            Spacer(Modifier.height(4.dp))
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Brush.verticalGradient(listOf(Color(0xFF164D40), Deep))).border(1.dp, Gold.copy(alpha = .65f), RoundedCornerShape(22.dp)).padding(16.dp)) {
                Column {
                    Text("GENEL İLERLEME", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Text("$completedDays / $monthLength gün tamamlandı", color = Cream, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(9.dp))
                    LinearProgressIndicator(progress = { completedDays / monthLength.toFloat() }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape), color = Gold, trackColor = Cream.copy(alpha = .2f))
                    Spacer(Modifier.height(13.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column { Text("TOPLAM ZİKİR", color = Cream.copy(alpha = .65f), fontSize = 9.sp); Text(total.toString(), color = Cream, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
                        Column { Text("EKSİK ZİKİR", color = Cream.copy(alpha = .65f), fontSize = 9.sp); Text(pendingTasks.toString(), color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Tüm Geçmiş", "Bu Ay", "Bu Yıl").forEachIndexed { index, label ->
                    FilterChip(selected = filter == index, onClick = { filter = index },
                        label = { Text(label, fontSize = 11.sp) }, modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Emerald,
                            selectedLabelColor = Cream, containerColor = Color(0xFFECE1CB), labelColor = Ink))
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Günlük geçmiş", color = Deep, fontSize = 19.sp, fontWeight = FontWeight.Bold, fontFamily = androidx.compose.ui.text.font.FontFamily.Serif)
        }
        if (visibleDays.isEmpty()) {
            item {
                Card(Modifier.fillMaxWidth().padding(vertical = 10.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF5))) {
                    Text(if (filter == 1) "Bu ay için tamamlanma kaydı bulunmuyor." else "Bu yıl için tamamlanma kaydı bulunmuyor.",
                        modifier = Modifier.fillMaxWidth().padding(20.dp), color = Ink.copy(alpha = .7f), textAlign = TextAlign.Center)
                }
            }
        }
        items(visibleDays) { day ->
            val tasks = Program.tasksForDay(day, monthLength)
            val progressRows = tasks.map { task ->
                task to all.firstOrNull { it.programDay == task.programDay && it.zikirIndex == task.zikirIndex }
            }
            val done = progressRows.all { (it.second?.count ?: 0) >= 1000 }
            Card(Modifier.fillMaxWidth().padding(vertical = 5.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF5)),
                shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, if (done) Gold.copy(alpha = .7f) else Color(0xFFE7DDCA))) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(38.dp).clip(CircleShape).background(if (done) Emerald else Color(0xFFE9DFC9)), contentAlignment = Alignment.Center) {
                            Text(if (done) "✓" else day.toString(), color = if (done) Gold else Emerald, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("$day. Gün", color = Deep, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(if (done) "Tamamlandı" else if (progressRows.any { (it.second?.count ?: 0) > 0 }) "Devam ediyor / eksik" else "Başlanmadı",
                                color = if (done) Emerald else Ink.copy(alpha = .65f), fontSize = 11.sp)
                        }
                        val lastCompleted = progressRows.mapNotNull { it.second?.completedAt }.maxOrNull()
                        Text(lastCompleted?.let { dateFormat.format(Date(it)) } ?: "—", color = Ink.copy(alpha = .7f), fontSize = 10.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                    progressRows.forEach { (task, progress) ->
                        val n = progress?.count ?: 0
                        Text(task.name, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(progress = { (n / 1000f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape), color = Emerald, trackColor = Color(0xFFE8DFC9))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("$n / 1000", color = Emerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Kalan ${(1000-n).coerceAtLeast(0)}", color = Ink.copy(alpha = .65f), fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun ZikirListScreen(currentDay: Int, monthLength: Int, all: List<ZikirProgress>, onSelect: (Int) -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize().background(Cream).padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 22.dp)
    ) {
        item {
            MosqueBanner("Recep Ayı Zikir Programı", "Her gün bir adım, her adımda istikrar.", 146.dp)
            Spacer(Modifier.height(12.dp))
            Card(
                Modifier.fillMaxWidth().padding(bottom = 10.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF5)),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .65f))
            ) {
                Column(Modifier.fillMaxWidth().padding(15.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$monthLength Günlük Zikir Listesi", color = Deep, fontSize = 17.sp,
                        fontWeight = FontWeight.Bold, fontFamily = androidx.compose.ui.text.font.FontFamily.Serif)
                    Spacer(Modifier.height(4.dp))
                    Text("Her zikir 1000 defa okunur.", color = Ink.copy(alpha = .68f), fontSize = 11.sp)
                }
            }
        }
        items((1..monthLength).toList()) { day ->
            val tasks = Program.tasksForDay(day, monthLength)
            val progressValues = tasks.map { task ->
                all.firstOrNull { it.programDay == task.programDay && it.zikirIndex == task.zikirIndex }?.count ?: 0
            }
            val dayDone = progressValues.all { it >= 1000 }
            val started = progressValues.any { it > 0 }
            Card(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = if ((started || day == currentDay) && !dayDone) Color(0xFFE5EBCF) else Color(0xFFFFFCF5)),
                shape = RoundedCornerShape(15.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (dayDone) Gold.copy(alpha = .75f) else Color(0xFFE8DDC8))
            ) {
                Row(
                    Modifier.fillMaxWidth().clickable { onSelect(day) }.padding(horizontal = 10.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(38.dp).clip(CircleShape)
                            .background(if (dayDone) Color(0xFFE8D6A9) else Color(0xFFF0E3C9))
                            .border(1.dp, Gold.copy(alpha = .65f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (dayDone) "✓" else day.toString(), color = Deep, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        tasks.forEachIndexed { index, task ->
                            if (tasks.size > 1) Text("$day. Gün • ${index + 1}. zikir", color = Ink.copy(alpha = .65f), fontSize = 9.sp)
                            Text(task.name, color = Deep, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("1000 Defa", color = Ink.copy(alpha = .7f), fontSize = 10.sp)
                            if (index < tasks.lastIndex) Spacer(Modifier.height(4.dp))
                        }
                    }
                    Spacer(Modifier.width(5.dp))
                    Box(
                        Modifier.clip(RoundedCornerShape(50.dp))
                            .background(if (dayDone) Color(0xFFD7E9C8) else if (started) Color(0xFFD7E9C8) else Color(0xFFEDE4D4))
                            .padding(horizontal = 9.dp, vertical = 6.dp)
                    ) {
                        Text(
                            if (dayDone) "✓ Tamamlandı" else if (day == currentDay) "● Bugün" else if (started) "Devam ediyor" else "Bekliyor",
                            color = if (dayDone || started) Color(0xFF205B3D) else Ink.copy(alpha = .78f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable private fun SettingsScreen(monthLength: Int, setMonthLength: (Int) -> Unit, prayer: Boolean, setPrayer: (Boolean) -> Unit,
                                       dua: Boolean, setDua: (Boolean) -> Unit, onExport: () -> Unit, onImport: () -> Unit,
                                       dailyNotify: Boolean, incompleteNotify: Boolean, previousNotify: Boolean,
                                       hijriOffset: Int, onHijriOffset: (Int) -> Unit,
                                       dailyTime: String, incompleteTime: String, previousTime: String,
                                       onSaveTimes: (String, String, String) -> Unit,
                                       onDailyNotify: (Boolean) -> Unit, onIncompleteNotify: (Boolean) -> Unit, onPreviousNotify: (Boolean) -> Unit) {
    var dailyTimeText by remember(dailyTime) { mutableStateOf(dailyTime) }
    var incompleteTimeText by remember(incompleteTime) { mutableStateOf(incompleteTime) }
    var previousTimeText by remember(previousTime) { mutableStateOf(previousTime) }
    val cardColors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF5))
    Column(Modifier.fillMaxSize().background(Cream).verticalScroll(rememberScrollState()).padding(14.dp)) {
        MosqueBanner("Kişisel Ayarlar", "Hatırlatmalarınızı ve zikir tercihlerinizi düzenleyin.", 142.dp)
        Spacer(Modifier.height(14.dp))
        Card(Modifier.fillMaxWidth(), colors = cardColors, shape = RoundedCornerShape(18.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .55f))) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("♟  Bildirim Ayarları", color = Deep, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Günlük Zikir Bildirimi", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("Her gün hatırlatma gönder", color = Ink.copy(alpha = .68f), fontSize = 11.sp)
                    }
                    Switch(dailyNotify, onDailyNotify)
                }
                Divider(color = Color(0xFFE7DCC7))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Eksik Zikir Hatırlatması", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("Çekilmeyen günler için bildirim gönder", color = Ink.copy(alpha = .68f), fontSize = 11.sp)
                    }
                    Switch(incompleteNotify, onIncompleteNotify)
                }
                Divider(color = Color(0xFFE7DCC7))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Yarım Kalan Zikir Bildirimi", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("İkinci vakitte hatırlat", color = Ink.copy(alpha = .68f), fontSize = 11.sp)
                    }
                    Switch(previousNotify, onPreviousNotify)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(Modifier.fillMaxWidth(), colors = cardColors, shape = RoundedCornerShape(18.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .55f))) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("◷  Hatırlatma Saatleri", color = Deep, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("Saatleri 24 saat biçiminde girin (SS:DD).", color = Ink.copy(alpha = .68f), fontSize = 11.sp)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = dailyTimeText, onValueChange = { dailyTimeText = it }, label = { Text("Günlük zikir") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = incompleteTimeText, onValueChange = { incompleteTimeText = it }, label = { Text("Eksik zikir") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = previousTimeText, onValueChange = { previousTimeText = it }, label = { Text("Yarım kalan zikir") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Button(onClick = { onSaveTimes(dailyTimeText, incompleteTimeText, previousTimeText) },
                    modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald)) {
                    Text("SAATLERİ KAYDET", fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(Modifier.fillMaxWidth(), colors = cardColors, shape = RoundedCornerShape(18.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .55f))) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("☾  Takvim Ayarları", color = Deep, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(7.dp))
                Text("Hicrî tarih düzeltmesi", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text("Cihazın yerel Hicrî hesabını gerektiğinde düzeltin.", color = Ink.copy(alpha = .68f), fontSize = 11.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    (-2..2).forEach { offset ->
                        FilterChip(selected = hijriOffset == offset, onClick = { onHijriOffset(offset) },
                            label = { Text(if (offset > 0) "+$offset" else offset.toString(), fontSize = 11.sp) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Recep ayının uzunluğu", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = monthLength == 29, onClick = { setMonthLength(29) }, label = { Text("29 Gün") })
                    FilterChip(selected = monthLength == 30, onClick = { setMonthLength(30) }, label = { Text("30 Gün") })
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(Modifier.fillMaxWidth(), colors = cardColors, shape = RoundedCornerShape(18.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .55f))) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("✓  Tamamlanma Görevleri", color = Deep, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(prayer, setPrayer)
                    Text("İki rekât şükür namazı", color = Ink, fontSize = 13.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(dua, setDua)
                    Text("Dua", color = Ink, fontSize = 13.sp)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(Modifier.fillMaxWidth(), colors = cardColors, shape = RoundedCornerShape(18.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .55f))) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("⇧  Yedekleme", color = Deep, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("Zikir ilerlemenizi ve tamamlanma kayıtlarınızı yedekleyin.", color = Ink.copy(alpha = .7f), fontSize = 11.sp)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onExport, modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald)) { Text("Yedek Oluştur", fontSize = 11.sp) }
                    OutlinedButton(onClick = onImport, modifier = Modifier.weight(1f)) { Text("Geri Yükle", fontSize = 11.sp) }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}