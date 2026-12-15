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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.ui.unit.Dp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.border
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

// ── Tasarım paleti: derin zümrüt, gece mavisi, altın, krem/parşömen ──
private val Emerald = Color(0xFF0B3B32)
private val Deep = Color(0xFF062923)
private val Gold = Color(0xFFD8B56D)
private val Cream = Color(0xFFF6EBD4)
private val Ink = Color(0xFF27352E)
private val CardCream = Color(0xFFFFFCF5)
private val ActionGreen = Color(0xFF176447)
private val RingGreen = Color(0xFF2E9E55)
private val ChipDoneBg = Color(0xFFE3F0DA)
private val ChipDoneText = Color(0xFF2E7D4F)
private val ChipTodayBg = Color(0xFF2E7D4F)
private val ChipPendingBg = Color(0xFFEDE7DA)
private val ChipPendingText = Color(0xFF8B8574)
private val Serif = FontFamily.Serif
// Metalik altın geçişi — hero başlıklarda fotogerçekçi altın efekti
private val GoldMetal = Brush.linearGradient(
    listOf(Color(0xFFF9EDC0), Color(0xFFE9C87C), Color(0xFFCBA44E), Color(0xFFF2DCA6), Color(0xFFD8B56D))
)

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
                // Kullanıcının önceki seçtiği düzeltme değeri aynen korunur.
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
                var finishAcked by remember { mutableStateOf(settingsPrefs.getBoolean("finish_acked", false)) }
                var historyFilter by remember { mutableIntStateOf(0) }
                var splashVisible by remember { mutableStateOf(true) }
                var welcomeDone by remember { mutableStateOf(getSharedPreferences("recep_settings", MODE_PRIVATE).getBoolean("welcome_done", false)) }
                var dailyNotify by remember { mutableStateOf(settingsPrefs.getBoolean("notify_daily", true)) }
                var incompleteNotify by remember { mutableStateOf(settingsPrefs.getBoolean("notify_incomplete", true)) }
                var previousNotify by remember { mutableStateOf(settingsPrefs.getBoolean("notify_previous", true)) }
                var pendingRestore by remember { mutableStateOf<Uri?>(null) }
                val shareApp: () -> Unit = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Recep Ayı Zikirleri")
                    }
                    startActivity(Intent.createChooser(shareIntent, "Uygulamayı paylaş"))
                }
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
                LaunchedEffect(Unit) {
                    delay(1400)
                    splashVisible = false
                }
                val tasks = Program.tasksForDay(selectedDay.coerceIn(1, monthLength), monthLength)
                val hijriLabel = remember(hijriOffset) { HijriDateProvider.today(hijriOffset).display }
                val bedi = all.firstOrNull { it.programDay == 29 && it.zikirIndex == 29 }?.count ?: 0
                val varis = if (monthLength == 29) all.firstOrNull { it.programDay == 29 && it.zikirIndex == 30 }?.count ?: 0
                    else all.firstOrNull { it.programDay == 30 && it.zikirIndex == 30 }?.count ?: 0
                val finished = Program.isFinished(monthLength, bedi, varis)
                val finishVisible = (showFinish || finished) && !finishAcked
                Scaffold(containerColor = Cream, contentWindowInsets = WindowInsets(0, 0, 0, 0), bottomBar = {
                    if (tab != 2 && welcomeDone && active == null && pendingStart == null && !finishVisible) NavigationBar(
                        containerColor = Cream,
                        contentColor = Emerald,
                        tonalElevation = 0.dp,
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
                                    selectedIconColor = Color(0xFF176447),
                                    selectedTextColor = Color(0xFF176447),
                                    indicatorColor = Color.Transparent,
                                    unselectedIconColor = Ink.copy(alpha = .55f),
                                    unselectedTextColor = Ink.copy(alpha = .55f)
                                )
                            )
                        }
                    }
                }) { padding ->
                    Column(Modifier.fillMaxSize().padding(padding).background(Cream)) {
                        TopBar(
                            tab = tab,
                            onMenu = { tab = 2 },
                            onBack = { tab = 0 },
                            onSettings = { tab = 3 },
                            onShare = shareApp,
                            onCalendar = { historyFilter = 1 }
                        )
                        when (tab) {
                            0 -> HomeScreen(selectedDay, monthLength, tasks, all, hijriLabel, onDay = { selectedDay = it }, onStart = { task ->
                                pendingStart = task
                            })
                            1 -> HistoryScreen(monthLength, all, historyFilter, onFilter = { historyFilter = it })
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
                                onPreviousNotify = { previousNotify = it; settingsPrefs.edit().putBoolean("notify_previous", it).apply(); NotificationScheduler.scheduleAll(this@MainActivity) },
                                onShare = shareApp)
                        }
                    }
                }
                pendingStart?.let { task -> StartDikrDialog(
                    onDismiss = { pendingStart = null },
                    onConfirm = {
                        active = task
                        count = all.firstOrNull { p -> p.programDay == task.programDay && p.zikirIndex == task.zikirIndex }?.count ?: 0
                        undo = emptyList()
                        pendingStart = null
                    }
                ) }
                active?.let { task ->
                    var confirmComplete by remember(task) { mutableStateOf(false) }
                    var confirmReset by remember(task) { mutableStateOf(false) }
                    val haptics = LocalHapticFeedback.current
                    val currentProgress = (count / 1000f).coerceIn(0f, 1f)
                    Dialog(onDismissRequest = { active = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
                        Surface(modifier = Modifier.fillMaxSize(), color = Deep) {
                            Box(Modifier.fillMaxSize().background(Deep)) {
                                Image(
                                    painter = painterResource(id = R.drawable.mosque_night_portrait),
                                    contentDescription = "Gece ışıklarıyla aydınlatılmış cami mimarisi",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x33000000), Color(0xD9062923), Deep))))
                                Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(Color.Transparent, Color(0x66062923)))))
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
                                    Spacer(Modifier.height(14.dp))
                                    Text("${task.programDay}. GÜN", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                                    Text(task.name, color = Cream, fontSize = 27.sp, fontWeight = FontWeight.Bold, fontFamily = Serif, textAlign = TextAlign.Center)
                                    Text("1000 ZİKİR HEDEFİ", color = Cream.copy(alpha = .65f), fontSize = 11.sp, letterSpacing = 1.5.sp)
                                }
                                Box(Modifier.size(262.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(progress = { currentProgress }, modifier = Modifier.fillMaxSize(), color = Gold, trackColor = Cream.copy(alpha = .13f), strokeWidth = 13.dp)
                                    Box(Modifier.size(230.dp).clip(CircleShape).background(Color(0xFF0D3B32)).border(1.dp, Gold.copy(alpha = .55f), CircleShape), contentAlignment = Alignment.Center) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Image(painter = painterResource(id = R.drawable.tesbih), contentDescription = null,
                                                modifier = Modifier.size(width = 96.dp, height = 48.dp))
                                            Spacer(Modifier.height(4.dp))
                                            Text(count.toString(), color = Cream, fontSize = 54.sp, fontWeight = FontWeight.Light)
                                            Text("/ 1000", color = Gold, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                                            Spacer(Modifier.height(4.dp))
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
                                            finishAcked = restoredPrefs.getBoolean("finish_acked", false)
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
                if (finishVisible) {
                    Dialog(onDismissRequest = { }, properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)) {
                        Box(Modifier.fillMaxSize().background(Deep)) {
                            Image(
                                painter = painterResource(id = R.drawable.mosque_sunset_portrait),
                                contentDescription = "Gün batımında cami silüeti",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x55062923), Color(0x99062923), Color(0xE6062923)))))
                            Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(Color.Transparent, Color(0x66062923)))))
                            Image(
                                painter = painterResource(id = R.drawable.gold_frame),
                                contentDescription = null,
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize()
                            )
                            // Çerçeve üzerini bir tık koyulaştır ki altın başlık okunur kalsın
                            Box(Modifier.fillMaxSize().background(Color(0x73062923)))
                            Column(
                                Modifier.fillMaxSize().padding(horizontal = 26.dp, vertical = 30.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Spacer(Modifier.height(6.dp))
                                    ScallopMedallion(104.dp)
                                    Spacer(Modifier.height(18.dp))
                                    Text("$monthLength Gün Tamamlandı!", style = TextStyle(brush = GoldMetal, fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold, fontFamily = Serif, textAlign = TextAlign.Center,
                                        shadow = Shadow(Color(0xE6000000), Offset(0f, 2f), 8f)))
                                    Spacer(Modifier.height(12.dp))
                                    Text("Recep ayı zikirlerini başarıyla tamamladınız.\nAllah kabul eylesin.",
                                        color = Cream, fontSize = 15.sp, textAlign = TextAlign.Center, lineHeight = 23.sp)
                                }
                                Card(
                                    Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E7CD)),
                                    shape = RoundedCornerShape(22.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Gold)
                                ) {
                                    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Image(painter = painterResource(id = R.drawable.praying_silhouette), contentDescription = null, modifier = Modifier.size(52.dp))
                                            Spacer(Modifier.width(12.dp))
                                            Text("Şükür Namazı\n(2 Rekât)", color = Deep, fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 22.sp)
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        HorizontalDivider(color = Gold.copy(alpha = .6f))
                                        Spacer(Modifier.height(6.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                            Checkbox(prayer, { prayer = it; saveCompletion(it, dua) }, colors = CheckboxDefaults.colors(checkedColor = Color(0xFF176447)))
                                            Text("Şükür namazını kıldım", color = Ink, fontSize = 13.sp)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                            Checkbox(dua, { dua = it; saveCompletion(prayer, it) }, colors = CheckboxDefaults.colors(checkedColor = Color(0xFF176447)))
                                            Text("Dua ettim", color = Ink, fontSize = 13.sp)
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text("Ardından dua etmeyi unutmayın...", color = Ink.copy(alpha = .75f), fontSize = 12.sp, textAlign = TextAlign.Center)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Rabbine sadakat, hayatına bereket getirir.", color = Cream.copy(alpha = .85f), fontSize = 11.sp)
                                    Spacer(Modifier.height(12.dp))
                                    Button(
                                        onClick = {
                                            showFinish = false
                                            finishAcked = true
                                            settingsPrefs.edit().putBoolean("finish_acked", true).apply()
                                        },
                                        modifier = Modifier.fillMaxWidth().height(54.dp).shadow(6.dp, RoundedCornerShape(50.dp)),
                                        shape = RoundedCornerShape(50.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ActionGreen, contentColor = Cream)
                                    ) { Text("TAMAM", fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp) }
                                }
                            }
                        }
                    }
                }
                // Açılış yüklemesi en üstte (referans ekran 1: "Yükleniyor...")
                AnimatedVisibility(visible = splashVisible, exit = fadeOut()) {
                    SplashOverlay()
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

// ───────────────────────── ÜST ÇUBUK ─────────────────────────
@Composable private fun TopBar(
    tab: Int,
    onMenu: () -> Unit,
    onBack: () -> Unit,
    onSettings: () -> Unit,
    onShare: () -> Unit,
    onCalendar: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().height(64.dp)
            .background(Brush.horizontalGradient(listOf(Deep, Color(0xFF124338), Deep)))
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (tab == 0) {
            IconButton(onClick = onMenu) {
                Icon(Icons.Outlined.Menu, contentDescription = "Zikir listesi", tint = Cream, modifier = Modifier.size(26.dp))
            }
        } else {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Cream, modifier = Modifier.size(24.dp))
            }
        }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            if (tab == 0) {
                Text("Recep Ayı", color = Cream, fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                    fontFamily = Serif, lineHeight = 19.sp)
                Text("Zikirleri", color = Cream, fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
                    fontFamily = Serif, lineHeight = 18.sp)
            } else {
                Text(
                    when (tab) { 1 -> "Tarihçe"; 2 -> "Recep Ayı Zikirleri"; else -> "Ayarlar" },
                    color = Cream, fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
                    fontFamily = Serif, textAlign = TextAlign.Center
                )
            }
        }
        when (tab) {
            0 -> IconButton(onClick = onSettings) {
                Icon(Icons.Outlined.Settings, contentDescription = "Ayarlar", tint = Cream, modifier = Modifier.size(24.dp))
            }
            1 -> IconButton(onClick = onCalendar) {
                Icon(Icons.Outlined.CalendarMonth, contentDescription = "Bu ay", tint = Cream, modifier = Modifier.size(22.dp))
            }
            2 -> IconButton(onClick = onShare) {
                Icon(Icons.Outlined.Share, contentDescription = "Paylaş", tint = Cream, modifier = Modifier.size(22.dp))
            }
            else -> Spacer(Modifier.size(48.dp))
        }
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, Gold.copy(alpha = .8f), Color.Transparent))))
}

// ───────────────────────── ORTAK GÖRSEL PARÇALAR ─────────────────────────

/** Kemerli, altın çerçeveli mihrab paneli — referanstaki bugünün zikri kartı. */
@Composable private fun ArchPanel(content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(topStart = 84.dp, topEnd = 84.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
    Box(Modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth()
                .shadow(10.dp, shape)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(Color(0xF20C3A31), Color(0xF0062923))))
                .border(2.dp, Gold.copy(alpha = .9f), shape)
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content
        )
        Box(
            Modifier.align(Alignment.TopCenter).offset(y = (-6).dp)
                .size(11.dp).background(Gold, RoundedCornerShape(2.dp)).rotate(45f)
        )
    }
}

/** Altın çizgi–baklava–çizgi süsleme. */
@Composable private fun OrnamentDivider(width: Dp = 120.dp) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(width / 2).height(1.dp).background(Gold))
        Box(Modifier.padding(horizontal = 5.dp).size(6.dp).background(Gold, RoundedCornerShape(1.dp)).rotate(45f))
        Box(Modifier.width(width / 2).height(1.dp).background(Gold))
    }
}

/** Yeşil ilerleme halkası: krem pist, zümrüt geçişli yay, altın çerçeveli krem iç daire. */
@Composable private fun DhikrRing(progress: Float, count: Int, size: Dp = 196.dp) {
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 11.dp.toPx()
            val pad = stroke / 2 + 1.dp.toPx()
            val arcSize = Size(size.toPx() - pad * 2, size.toPx() - pad * 2)
            drawArc(Color(0xCCF6EFDF), 0f, 360f, false, Offset(pad, pad), arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round))
            if (progress > 0f) {
                drawArc(
                    Brush.sweepGradient(listOf(Color(0xFF8ED97A), Color(0xFF3FAE5C), Color(0xFF1E7A44), Color(0xFF8ED97A))),
                    -90f, 360f * progress.coerceIn(0f, 1f), false, Offset(pad, pad), arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
            }
        }
        Box(
            Modifier.size(size * 0.80f).clip(CircleShape)
                .background(Color(0xFFF8EEDB)).border(2.dp, Gold, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(painter = painterResource(id = R.drawable.tesbih), contentDescription = null,
                    modifier = Modifier.size(width = 82.dp, height = 41.dp))
                Spacer(Modifier.height(2.dp))
                Text("$count / 1000", color = Deep, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** Bitiş ekranındaki taraklı altın madalyon. */
@Composable private fun ScallopMedallion(size: Dp = 104.dp) {
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.toPx()
            val c = w / 2f
            val ringR = w * 0.38f
            val scallopR = w * 0.11f
            val n = 12
            for (i in 0 until n) {
                val a = 2.0 * Math.PI * i / n
                drawCircle(Gold, scallopR, Offset((c + ringR * cos(a)).toFloat(), (c + ringR * sin(a)).toFloat()))
            }
            drawCircle(Gold, ringR)
            drawCircle(Color(0xFF176447), ringR * 0.93f)
            drawArc(Gold.copy(alpha = .85f), 0f, 360f, false, Offset(c - ringR * 0.74f, c - ringR * 0.74f),
                Size(ringR * 1.48f, ringR * 1.48f), style = Stroke(1.6.dp.toPx()))
        }
        Text("✓", color = Color(0xFFE9C87C), fontSize = 46.sp, fontWeight = FontWeight.Bold)
    }
}

/** Açılışta kısa süre görünen, referanstaki "Yükleniyor..." karşılama yüklemesi. */
@Composable private fun SplashOverlay() {
    Box(Modifier.fillMaxSize().background(Deep)) {
        Image(
            painter = painterResource(id = R.drawable.mosque_night_portrait),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xB3062923), Color(0x44062923), Color(0xF2062923)))
        ))
        Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(Color.Transparent, Color(0x59062923)))))
        Image(
            painter = painterResource(id = R.drawable.gold_frame),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            Modifier.fillMaxSize().padding(horizontal = 30.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 56.dp)) {
                Text("Recep Ayı", style = TextStyle(brush = GoldMetal, fontSize = 36.sp, fontWeight = FontWeight.Bold,
                    fontFamily = Serif, textAlign = TextAlign.Center, lineHeight = 42.sp))
                Text("Zikirleri", style = TextStyle(brush = GoldMetal, fontSize = 36.sp, fontWeight = FontWeight.Bold,
                    fontFamily = Serif, textAlign = TextAlign.Center, lineHeight = 42.sp))
                Spacer(Modifier.height(16.dp))
                OrnamentDivider(150.dp)
                Spacer(Modifier.height(16.dp))
                Text("Rabbinize yaklaşmak için\nbir adım daha...", color = Cream, fontSize = 15.sp,
                    textAlign = TextAlign.Center, lineHeight = 23.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(bottom = 72.dp)) {
                CircularProgressIndicator(
                    color = Cream, strokeWidth = 3.dp, trackColor = Cream.copy(alpha = .25f),
                    modifier = Modifier.size(34.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text("Yükleniyor...", color = Cream.copy(alpha = .88f), fontSize = 13.sp, letterSpacing = 1.sp,
                    style = TextStyle(shadow = Shadow(Color(0xE6000000), Offset(0f, 1f), 4f)))
            }
        }
    }
}

// ───────────────────────── AÇILIŞ / KARŞILAMA ─────────────────────────
@Composable private fun WelcomeScreen(onContinue: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Deep)) {
        Image(
            painter = painterResource(id = R.drawable.mosque_night_portrait),
            contentDescription = "Gece ışıklarıyla aydınlatılmış cami avlusu ve minareler",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xB3062923), Color(0x44062923), Color(0xF2062923)))
        ))
        Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(Color.Transparent, Color(0x59062923)))))
        Image(
            painter = painterResource(id = R.drawable.gold_frame),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            Modifier.fillMaxSize().padding(horizontal = 30.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 46.dp)) {
                Text("Recep Ayı", style = TextStyle(brush = GoldMetal, fontSize = 36.sp, fontWeight = FontWeight.Bold,
                    fontFamily = Serif, textAlign = TextAlign.Center, lineHeight = 42.sp))
                Text("Zikirleri", style = TextStyle(brush = GoldMetal, fontSize = 36.sp, fontWeight = FontWeight.Bold,
                    fontFamily = Serif, textAlign = TextAlign.Center, lineHeight = 42.sp))
                Spacer(Modifier.height(16.dp))
                OrnamentDivider(150.dp)
                Spacer(Modifier.height(16.dp))
                Text("Rabbinize yaklaşmak için\nbir adım daha...", color = Cream, fontSize = 15.sp,
                    textAlign = TextAlign.Center, lineHeight = 23.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Recep ayının zikir yolculuğunu takip edin; ilerlemenizi ve eksiklerinizi güvenle kaydedin.",
                    color = Cream.copy(alpha = .86f), fontSize = 12.sp, textAlign = TextAlign.Center, lineHeight = 18.sp)
                Spacer(Modifier.height(12.dp))
                Text("Bildirim izni yalnızca hatırlatmalar içindir. İzin vermeseniz de uygulamayı kullanabilirsiniz.",
                    color = Cream.copy(alpha = .7f), fontSize = 10.sp, textAlign = TextAlign.Center, lineHeight = 15.sp)
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = onContinue,
                    modifier = Modifier.fillMaxWidth().height(54.dp).shadow(7.dp, RoundedCornerShape(50.dp)),
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ActionGreen, contentColor = Cream)
                ) { Text("BAŞLAYALIM", fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp) }
            }
        }
    }
}

// ───────────────────────── ZİKİR BAŞLATMA ONAYI ─────────────────────────
@Composable private fun StartDikrDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF7EFD9)),
            shape = RoundedCornerShape(28.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, Gold)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(painter = painterResource(id = R.drawable.tesbih), contentDescription = null,
                    modifier = Modifier.size(width = 154.dp, height = 78.dp))
                Spacer(Modifier.height(14.dp))
                Text("Zikri Başlattınız", color = Deep, fontSize = 21.sp, fontWeight = FontWeight.Bold, fontFamily = Serif)
                Spacer(Modifier.height(10.dp))
                Text("Allah'ım! Bu zikirleri samimiyetle senin rızan için çekmeyi nasip eyle.",
                    color = Ink, fontSize = 14.sp, textAlign = TextAlign.Center, lineHeight = 21.sp)
                Spacer(Modifier.height(14.dp))
                OrnamentDivider(130.dp)
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onConfirm,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ActionGreen, contentColor = Cream)
                ) { Text("Tamam", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
            }
        }
    }
}

// ───────────────────────── ANA SAYFA ─────────────────────────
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
    val primary = tasks.firstOrNull { t ->
        (all.firstOrNull { it.programDay == t.programDay && it.zikirIndex == t.zikirIndex }?.count ?: 0) < 1000
    } ?: tasks.last()
    val primaryCount = all.firstOrNull { it.programDay == primary.programDay && it.zikirIndex == primary.zikirIndex }?.count ?: 0

    LazyColumn(
        Modifier.fillMaxSize().background(Cream),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(bottom = 18.dp)
    ) {
        item {
            Box(
                Modifier.fillMaxWidth().height(560.dp)
                    .background(Deep)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.mosque_courtyard_day),
                    contentDescription = "Cami avlusu, kubbeler ve minareler",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(Color(0x33062923), Color(0x99062923), Color(0xF2062923)))
                ))
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(dateLabel, color = Color(0xFFFFF3D8), fontSize = 13.sp,
                        fontFamily = Serif, letterSpacing = .5.sp, fontWeight = FontWeight.SemiBold,
                        style = TextStyle(shadow = Shadow(Color(0xE6000000), Offset(0f, 1f), 6f)))
                    Spacer(Modifier.height(10.dp))
                    ArchPanel {
                        Text("Bugünün Zikri", color = Color(0xFFE9C87C), fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold, letterSpacing = .8.sp)
                        Spacer(Modifier.height(6.dp))
                        tasks.forEachIndexed { index, task ->
                            val n = all.firstOrNull { it.programDay == task.programDay && it.zikirIndex == task.zikirIndex }?.count ?: 0
                            if (index > 0) Spacer(Modifier.height(8.dp))
                            Text(task.name, color = Cream, fontSize = if (tasks.size > 1) 21.sp else 27.sp,
                                fontWeight = FontWeight.Bold, fontFamily = Serif, textAlign = TextAlign.Center)
                            Text(if (tasks.size > 1) "$n / 1000" else "1000 Defa",
                                color = Cream.copy(alpha = .92f), fontSize = if (tasks.size > 1) 14.sp else 16.sp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier.clip(RoundedCornerShape(50.dp))
                            .background(Color(0xFFF3E7CE))
                            .border(1.dp, Gold, RoundedCornerShape(50.dp))
                            .padding(horizontal = 16.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = Deep, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("Gün $day / $monthLength", color = Deep, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(14.dp))
                    DhikrRing(progress = primaryCount / 1000f, count = primaryCount, size = 196.dp)
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { onStart(primary) },
                        modifier = Modifier.fillMaxWidth(.94f).height(52.dp)
                            .shadow(6.dp, RoundedCornerShape(50.dp)),
                        shape = RoundedCornerShape(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ActionGreen, contentColor = Cream)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Zikre Başla", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            // Referanstaki krem bağlama kartı
            Card(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                colors = CardDefaults.cardColors(containerColor = CardCream),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, Gold.copy(alpha = .8f))
            ) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.mosque_panorama),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(width = 74.dp, height = 56.dp).clip(RoundedCornerShape(10.dp))
                            .border(1.dp, Gold.copy(alpha = .6f), RoundedCornerShape(10.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Text("Recep ayının bereketiyle\nRabbine daha yakın ol…",
                        color = Deep, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, lineHeight = 19.sp)
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard("TOPLAM ZİKİR", total.toString(), Modifier.weight(1f))
                StatCard("TAMAMLANAN GÜN", "$completedDays / $monthLength", Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Card(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = CardCream),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .55f))
            ) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Schedule, contentDescription = null, tint = Emerald, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text("ÖNCEKİ GÜNLERDEN EKSİK ZİKİR", color = Ink.copy(alpha = .65f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("$missedTasks zikir kaydı tamamlanmayı bekliyor", color = Emerald, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier,
        colors = CardDefaults.cardColors(containerColor = CardCream),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .55f))
    ) {
        Column(Modifier.padding(13.dp)) {
            Text(label, color = Ink.copy(alpha = .65f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(value, color = Emerald, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// ───────────────────────── ZİKİR LİSTESİ ─────────────────────────
@Composable private fun ZikirListScreen(currentDay: Int, monthLength: Int, all: List<ZikirProgress>, onSelect: (Int) -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize().background(Cream).padding(horizontal = 12.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 0.dp)
    ) {
        item {
            Text("$monthLength Günlük Zikir Listesi", color = Deep, fontSize = 17.sp,
                fontWeight = FontWeight.Bold, fontFamily = Serif, modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                textAlign = TextAlign.Center)
        }
        items((1..monthLength).toList()) { day ->
            val tasks = Program.tasksForDay(day, monthLength)
            val progressValues = tasks.map { task ->
                all.firstOrNull { it.programDay == task.programDay && it.zikirIndex == task.zikirIndex }?.count ?: 0
            }
            val dayDone = progressValues.all { it >= 1000 }
            val started = progressValues.any { it > 0 }
            val isToday = day == currentDay
            Card(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        isToday && !dayDone -> Color(0xFFEAF3E3)
                        else -> CardCream
                    }
                ),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp,
                    if (dayDone) Gold.copy(alpha = .75f) else Color(0xFFEAE0CC))
            ) {
                Row(
                    Modifier.fillMaxWidth().clickable { onSelect(day) }.padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(36.dp).clip(CircleShape)
                            .background(if (dayDone) Color(0xFFE8D6A9) else Color(0xFFF3E9D6))
                            .border(1.dp, Gold.copy(alpha = .7f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(day.toString(), color = Deep, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        tasks.forEachIndexed { index, task ->
                            if (index > 0) Spacer(Modifier.height(5.dp))
                            Text("1000 Defa", color = Ink.copy(alpha = .6f), fontSize = 10.sp)
                            Text(task.name, color = Deep, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.width(6.dp))
                    StatusChip(
                        done = dayDone,
                        today = isToday,
                        started = started
                    )
                }
            }
        }
        item {
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().height(150.dp)) {
                Image(
                    painter = painterResource(id = R.drawable.mosque_panorama),
                    contentDescription = "Cami silüeti",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Cream, Color(0x33062923)))))
            }
        }
    }
}

@Composable private fun StatusChip(done: Boolean, today: Boolean, started: Boolean) {
    val (bg, fg, label) = when {
        done -> Triple(ChipDoneBg, ChipDoneText, "✓ Tamamlandı")
        today -> Triple(ChipTodayBg, Color.White, "▶ Bugün")
        started -> Triple(ChipPendingBg, Ink.copy(alpha = .8f), "Devam ediyor")
        else -> Triple(ChipPendingBg, ChipPendingText, "Bekliyor")
    }
    Box(
        Modifier.clip(RoundedCornerShape(50.dp)).background(bg)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(label, color = fg, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold)
    }
}

// ───────────────────────── TARİHÇE ─────────────────────────
@Composable private fun HistoryScreen(monthLength: Int, all: List<ZikirProgress>, filter: Int, onFilter: (Int) -> Unit) {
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

    LazyColumn(
        Modifier.fillMaxSize().background(Cream).padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 20.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Tüm Geçmiş", "Bu Ay", "Bu Yıl").forEachIndexed { index, label ->
                    val selected = filter == index
                    Box(
                        Modifier.clip(RoundedCornerShape(50.dp))
                            .background(if (selected) Emerald else CardCream)
                            .border(1.dp, if (selected) Emerald else Gold.copy(alpha = .65f), RoundedCornerShape(50.dp))
                            .clickable { onFilter(index) }
                            .padding(horizontal = 15.dp, vertical = 8.dp)
                    ) {
                        Text(label, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Cream else Ink)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardCream),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .6f))
            ) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("GÜN", color = Ink.copy(alpha = .6f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("$completedDays / $monthLength", color = Emerald, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(Modifier.width(1.dp).height(30.dp).background(Gold.copy(alpha = .5f)))
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text("TOPLAM ZİKİR", color = Ink.copy(alpha = .6f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(total.toString(), color = Emerald, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(Modifier.width(1.dp).height(30.dp).background(Gold.copy(alpha = .5f)))
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text("EKSİK", color = Ink.copy(alpha = .6f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(pendingTasks.toString(), color = Color(0xFFB07A2E), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        if (visibleDays.isEmpty()) {
            item {
                Card(Modifier.fillMaxWidth().padding(vertical = 10.dp), colors = CardDefaults.cardColors(containerColor = CardCream)) {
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
            val started = progressRows.any { (it.second?.count ?: 0) > 0 }
            Card(
                Modifier.fillMaxWidth().padding(vertical = 5.dp),
                colors = CardDefaults.cardColors(containerColor = CardCream),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (done) Gold.copy(alpha = .7f) else Color(0xFFEAE0CC))
            ) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.Top) {
                    Box(
                        Modifier.size(38.dp).clip(CircleShape)
                            .background(if (done) Color(0xFF2E7D4F) else if (started) Color(0xFFE8D6A9) else Color(0xFFF3E9D6))
                            .border(1.dp, if (done) Color(0xFF2E7D4F) else Gold.copy(alpha = .6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (done) Text("✓", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        else Text(day.toString(), color = Deep, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text("$day. Gün", color = Deep, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(Modifier.height(3.dp))
                        progressRows.forEach { (task, progress) ->
                            val n = progress?.count ?: 0
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(task.name, color = Color(0xFF2E7D4F), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                Spacer(Modifier.width(6.dp))
                                Text("1000 Defa", color = Ink.copy(alpha = .6f), fontSize = 10.sp)
                            }
                            if (n < 1000) {
                                Text("Çekilen $n • Kalan ${1000 - n}", color = Ink.copy(alpha = .6f), fontSize = 10.sp)
                            }
                            Spacer(Modifier.height(4.dp))
                        }
                        if (!done && !started) {
                            Text("Başlanmadı", color = Ink.copy(alpha = .55f), fontSize = 10.sp)
                        }
                    }
                    Spacer(Modifier.width(6.dp))
                    val lastCompleted = progressRows.mapNotNull { it.second?.completedAt }.maxOrNull()
                    Text(
                        lastCompleted?.let { dateFormat.format(Date(it)) } ?: "—",
                        color = Ink.copy(alpha = .65f), fontSize = 10.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
        item {
            Spacer(Modifier.height(14.dp))
            Box(
                Modifier.fillMaxWidth().height(140.dp)
                    .shadow(8.dp, RoundedCornerShape(18.dp))
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.5.dp, Gold.copy(alpha = .85f), RoundedCornerShape(18.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.mosque_panorama),
                    contentDescription = "Cami silüeti",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xB3062923), Color(0x99062923)))))
                Column(
                    Modifier.fillMaxSize().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Rabbine sadakat,\nhayatına bereket getirir.",
                        color = Cream, fontSize = 15.sp, textAlign = TextAlign.Center,
                        fontFamily = Serif, lineHeight = 22.sp)
                }
            }
        }
    }
}

// ───────────────────────── AYARLAR ─────────────────────────
@Composable private fun SettingsScreen(monthLength: Int, setMonthLength: (Int) -> Unit, prayer: Boolean, setPrayer: (Boolean) -> Unit,
                                       dua: Boolean, setDua: (Boolean) -> Unit, onExport: () -> Unit, onImport: () -> Unit,
                                       dailyNotify: Boolean, incompleteNotify: Boolean, previousNotify: Boolean,
                                       hijriOffset: Int, onHijriOffset: (Int) -> Unit,
                                       dailyTime: String, incompleteTime: String, previousTime: String,
                                       onSaveTimes: (String, String, String) -> Unit,
                                       onDailyNotify: (Boolean) -> Unit, onIncompleteNotify: (Boolean) -> Unit, onPreviousNotify: (Boolean) -> Unit,
                                       onShare: () -> Unit) {
    var dailyTimeText by remember(dailyTime) { mutableStateOf(dailyTime) }
    var incompleteTimeText by remember(incompleteTime) { mutableStateOf(incompleteTime) }
    var previousTimeText by remember(previousTime) { mutableStateOf(previousTime) }
    var notifyExpanded by remember { mutableStateOf(true) }
    var calendarExpanded by remember { mutableStateOf(false) }
    var completionExpanded by remember { mutableStateOf(false) }
    var backupExpanded by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    val cardColors = CardDefaults.cardColors(containerColor = CardCream)
    val goldBorder = androidx.compose.foundation.BorderStroke(1.5.dp, Gold.copy(alpha = .7f))

    Column(Modifier.fillMaxSize().background(Cream).verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 14.dp)) {
        // ── Bildirim Ayarları (referans kartı) ──
        Card(Modifier.fillMaxWidth(), colors = cardColors, shape = RoundedCornerShape(18.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp), border = goldBorder) {
            Column {
                Row(
                    Modifier.fillMaxWidth().clickable { notifyExpanded = !notifyExpanded }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Notifications, contentDescription = null, tint = Emerald, modifier = Modifier.size(21.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("Bildirim Ayarları", color = Deep, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    val rot by animateFloatAsState(if (notifyExpanded) 180f else 0f, label = "notifyChevron")
                    Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = Ink.copy(alpha = .6f),
                        modifier = Modifier.size(22.dp).rotate(rot))
                }
                AnimatedVisibility(visible = notifyExpanded) {
                    Column(Modifier.fillMaxWidth()) {
                        HorizontalDivider(color = Color(0xFFEAE0CC))
                        NotifySwitchRow("Günlük Zikir Bildirimi", "Her gün hatırlatma gönder", dailyNotify, onDailyNotify)
                        HorizontalDivider(color = Color(0xFFEAE0CC))
                        NotifySwitchRow("Eksik Zikir Hatırlatması", "Çekilmeyen günler için bildirim gönder", incompleteNotify, onIncompleteNotify)
                        HorizontalDivider(color = Color(0xFFEAE0CC))
                        NotifySwitchRow("Yarım Kalan Zikir Bildirimi", "İkinci vakitte hatırlat", previousNotify, onPreviousNotify)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        // ── Hatırlatma Saatleri ──
        Card(Modifier.fillMaxWidth(), colors = cardColors, shape = RoundedCornerShape(18.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp), border = goldBorder) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Schedule, contentDescription = null, tint = Emerald, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Hatırlatma Saatleri", color = Deep, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Text("Saatleri 24 saat biçiminde girin (SS:DD).", color = Ink.copy(alpha = .68f), fontSize = 11.sp)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = dailyTimeText, onValueChange = { dailyTimeText = it }, label = { Text("Günlük zikir") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = incompleteTimeText, onValueChange = { incompleteTimeText = it }, label = { Text("Eksik zikir") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = previousTimeText, onValueChange = { previousTimeText = it }, label = { Text("Yarım kalan zikir") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                Button(onClick = { onSaveTimes(dailyTimeText, incompleteTimeText, previousTimeText) },
                    modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ActionGreen)) {
                    Text("SAATLERİ KAYDET", fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Uygulama Ayarları", color = Ink.copy(alpha = .7f), fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 6.dp, bottom = 8.dp))
        // ── Uygulama ayarları satırları ──
        Card(Modifier.fillMaxWidth(), colors = cardColors, shape = RoundedCornerShape(18.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp), border = goldBorder) {
            Column {
                ExpandableSettingsRow(
                    icon = Icons.Outlined.CalendarMonth,
                    title = "Takvim Ayarları",
                    value = "Hicrî ${if (hijriOffset >= 0) "+$hijriOffset" else "$hijriOffset"} • $monthLength Gün",
                    expanded = calendarExpanded,
                    onToggle = { calendarExpanded = !calendarExpanded }
                ) {
                    Text("Hicrî tarih düzeltmesi", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("Cihazın yerel Hicrî hesabını gerektiğinde düzeltin.", color = Ink.copy(alpha = .68f), fontSize = 11.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        (-2..2).forEach { offset ->
                            FilterChip(selected = hijriOffset == offset, onClick = { onHijriOffset(offset) },
                                label = { Text(if (offset > 0) "+$offset" else offset.toString(), fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Emerald, selectedLabelColor = Cream))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Recep ayının uzunluğu", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = monthLength == 29, onClick = { setMonthLength(29) }, label = { Text("29 Gün") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Emerald, selectedLabelColor = Cream))
                        FilterChip(selected = monthLength == 30, onClick = { setMonthLength(30) }, label = { Text("30 Gün") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Emerald, selectedLabelColor = Cream))
                    }
                }
                HorizontalDivider(color = Color(0xFFEAE0CC))
                ExpandableSettingsRow(
                    icon = Icons.Outlined.CheckCircle,
                    title = "Tamamlanma Görevleri",
                    value = "${(if (prayer) 1 else 0) + (if (dua) 1 else 0)} / 2",
                    expanded = completionExpanded,
                    onToggle = { completionExpanded = !completionExpanded }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(prayer, setPrayer, colors = CheckboxDefaults.colors(checkedColor = Color(0xFF176447)))
                        Text("İki rekât şükür namazı", color = Ink, fontSize = 13.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(dua, setDua, colors = CheckboxDefaults.colors(checkedColor = Color(0xFF176447)))
                        Text("Dua", color = Ink, fontSize = 13.sp)
                    }
                }
                HorizontalDivider(color = Color(0xFFEAE0CC))
                ExpandableSettingsRow(
                    icon = Icons.Outlined.Save,
                    title = "Yedekleme",
                    expanded = backupExpanded,
                    onToggle = { backupExpanded = !backupExpanded }
                ) {
                    Text("Zikir ilerlemenizi ve tamamlanma kayıtlarınızı yedekleyin.", color = Ink.copy(alpha = .7f), fontSize = 11.sp)
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onExport, modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = ActionGreen)) { Text("Yedek Oluştur", fontSize = 11.sp) }
                        OutlinedButton(onClick = onImport, modifier = Modifier.weight(1f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .7f))) { Text("Geri Yükle", fontSize = 11.sp) }
                    }
                }
                HorizontalDivider(color = Color(0xFFEAE0CC))
                StaticSettingsRow(icon = Icons.Outlined.Info, title = "Hakkında", onClick = { showAbout = true }, trailingInfo = true)
                HorizontalDivider(color = Color(0xFFEAE0CC))
                StaticSettingsRow(icon = Icons.Outlined.Share, title = "Uygulamayı Paylaş", onClick = onShare)
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            containerColor = Color(0xFFF7EFD9),
            title = { Text("Hakkında", color = Deep, fontWeight = FontWeight.Bold, fontFamily = Serif) },
            text = {
                Text("Recep Ayı Zikirleri\nSürüm 1.0.0\n\nRecep ayında 30 günlük zikir programınızı takip etmenizi sağlayan, tamamen çevrimdışı çalışan uygulama.",
                    color = Ink, lineHeight = 21.sp)
            },
            confirmButton = { TextButton(onClick = { showAbout = false }) { Text("TAMAM", color = Emerald, fontWeight = FontWeight.Bold) } }
        )
    }
}

@Composable private fun NotifySwitchRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(subtitle, color = Ink.copy(alpha = .68f), fontSize = 11.sp)
        }
        Spacer(Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = Color(0xFF2E7D4F),
                checkedThumbColor = Cream,
                uncheckedTrackColor = Color(0xFFD9D3C4),
                uncheckedThumbColor = Color(0xFFFFFCF5),
                uncheckedBorderColor = Color(0xFFC9C2B0)
            )
        )
    }
}

@Composable private fun ExpandableSettingsRow(
    icon: ImageVector,
    title: String,
    value: String? = null,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Column {
        Row(
            Modifier.fillMaxWidth().clickable { onToggle() }.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = Emerald, modifier = Modifier.size(21.dp))
            Spacer(Modifier.width(12.dp))
            Text(title, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            if (value != null) {
                Text(value, color = Ink.copy(alpha = .6f), fontSize = 11.5.sp)
                Spacer(Modifier.width(6.dp))
            }
            val rot by animateFloatAsState(if (expanded) 180f else 0f, label = "rowChevron")
            Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = Ink.copy(alpha = .6f),
                modifier = Modifier.size(22.dp).rotate(rot))
        }
        AnimatedVisibility(visible = expanded) {
            Column(Modifier.fillMaxWidth().padding(start = 49.dp, end = 16.dp, bottom = 14.dp), content = content)
        }
    }
}

@Composable private fun StaticSettingsRow(icon: ImageVector, title: String, onClick: () -> Unit, trailingInfo: Boolean = false) {
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Emerald, modifier = Modifier.size(21.dp))
        Spacer(Modifier.width(12.dp))
        Text(title, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        if (trailingInfo) {
            Icon(Icons.Outlined.Info, contentDescription = null, tint = Ink.copy(alpha = .55f), modifier = Modifier.size(18.dp))
        } else {
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = Ink.copy(alpha = .55f), modifier = Modifier.size(20.dp))
        }
    }
}
