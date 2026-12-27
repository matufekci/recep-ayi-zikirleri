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
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Menu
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.toArgb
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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.lifecycleScope
import com.recepayizikirleri.app.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

// ── Tasarım paletleri: Zümrüt (varsayılan), Gül, Gül Kurusu — applyTheme ile değişir ──
internal var themeId by mutableStateOf(0)
internal var Emerald by mutableStateOf(Color(0xFF0B3B32))
internal var Deep by mutableStateOf(Color(0xFF062923))
internal var Gold by mutableStateOf(Color(0xFFD8B56D))
internal var GoldLight by mutableStateOf(Color(0xFFE9C87C))
internal var GoldSoft by mutableStateOf(Color(0xFFE4C58A))
internal var CreamBtn by mutableStateOf(Color(0xFFE8D7B4))
internal var Cream by mutableStateOf(Color(0xFFF6EBD4))
internal var Ink by mutableStateOf(Color(0xFF27352E))
internal var CardCream by mutableStateOf(Color(0xFFFFFCF5))
internal var ActionGreen by mutableStateOf(Color(0xFF176447))
internal var RingGreen by mutableStateOf(Color(0xFF2E9E55))
internal var ArcLight by mutableStateOf(Color(0xFF8ED97A))
internal var ArcMid by mutableStateOf(Color(0xFF3FAE5C))
internal var ArcDark by mutableStateOf(Color(0xFF1E7A44))
internal var ChipDoneBg by mutableStateOf(Color(0xFFE3F0DA))
internal var ChipDoneText by mutableStateOf(Color(0xFF2E7D4F))
internal var ChipTodayBg by mutableStateOf(Color(0xFF2E7D4F))
internal var ChipPendingBg by mutableStateOf(Color(0xFFEDE7DA))
internal var ChipPendingText by mutableStateOf(Color(0xFF8B8574))
private val Serif = FontFamily.Serif
// Metalik altın geçişi — hero başlıklarda fotogerçekçi altın efekti (temaya göre değişir)
internal var GoldMetal by mutableStateOf(Brush.linearGradient(
    listOf(Color(0xFFF9EDC0), Color(0xFFE9C87C), Color(0xFFCBA44E), Color(0xFFF2DCA6), Color(0xFFD8B56D))
))

private fun saveReminderTime(
    prefs: android.content.SharedPreferences,
    prefix: String,
    value: String
): Boolean {
    val (hour, minute) = ReminderTime.parse(value) ?: return false
    prefs.edit()
        .putInt("time_${prefix}_hour", hour)
        .putInt("time_${prefix}_minute", minute)
        .apply()
    return true
}

internal fun applyTheme(id: Int, activity: MainActivity? = null) {
    // Özel sürüm: yeşil (Zümrüt) kapalı — her koşulda Gül Kurusu uygulanır
    val t = if (RecepApplication.ozelEdition) 2 else id
    themeId = t
    when (t) {
        2 -> { // Gül Kurusu — mat toz pembe
            Emerald = Color(0xFF55363C); Deep = Color(0xFF25171A)
            Gold = Color(0xFFC7A29C); GoldLight = Color(0xFFDCC0BB); GoldSoft = Color(0xFFD2ACA6); CreamBtn = Color(0xFFE4CCC7)
            Cream = Color(0xFFEDDFDB); Ink = Color(0xFF34262A); CardCream = Color(0xFFFAF3F1)
            ActionGreen = Color(0xFF8A5560); RingGreen = Color(0xFFC4838E)
            ArcLight = Color(0xFFDBB4B0); ArcMid = Color(0xFFC4838E); ArcDark = Color(0xFF96636C)
            ChipDoneBg = Color(0xFFEDE0DC); ChipDoneText = Color(0xFF8A5560); ChipTodayBg = Color(0xFF96636C)
            ChipPendingBg = Color(0xFFECE3E0); ChipPendingText = Color(0xFF96888A)
            GoldMetal = Brush.linearGradient(listOf(Color(0xFFF2E4E1), Color(0xFFDCC2BD), Color(0xFFC6A49E), Color(0xFFEAD5D1), Color(0xFFC7A29C)))
        }
        else -> { // Zümrüt — varsayılan
            Emerald = Color(0xFF0B3B32); Deep = Color(0xFF062923)
            Gold = Color(0xFFD8B56D); GoldLight = Color(0xFFE9C87C); GoldSoft = Color(0xFFE4C58A); CreamBtn = Color(0xFFE8D7B4)
            Cream = Color(0xFFF6EBD4); Ink = Color(0xFF27352E); CardCream = Color(0xFFFFFCF5)
            ActionGreen = Color(0xFF176447); RingGreen = Color(0xFF2E9E55)
            ArcLight = Color(0xFF8ED97A); ArcMid = Color(0xFF3FAE5C); ArcDark = Color(0xFF1E7A44)
            ChipDoneBg = Color(0xFFE3F0DA); ChipDoneText = Color(0xFF2E7D4F); ChipTodayBg = Color(0xFF2E7D4F)
            ChipPendingBg = Color(0xFFEDE7DA); ChipPendingText = Color(0xFF8B8574)
            GoldMetal = Brush.linearGradient(listOf(Color(0xFFF9EDC0), Color(0xFFE9C87C), Color(0xFFCBA44E), Color(0xFFF2DCA6), Color(0xFFD8B56D)))
        }
    }
    activity?.window?.let {
        it.statusBarColor = Deep.toArgb()
        it.navigationBarColor = Deep.toArgb()
    }
}

// Tema uyumlu drawable seçimi (Gül teması kaldırıldı)
@Composable private fun themedRes(green: Int, gk: Int): Int =
    if (themeId == 2) gk else green

class MainActivity : ComponentActivity() {
    private val dao by lazy { ZikirDatabase.get(this).dao() }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyTheme(getSharedPreferences("recep_settings", MODE_PRIVATE).getInt("theme_id", 0), this)
        NotificationScheduler.scheduleAll(this)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Emerald, secondary = Gold, background = Cream, surface = Cream)) {
                var tab by remember { mutableIntStateOf(0) }
                val settingsPrefs = getSharedPreferences("recep_settings", MODE_PRIVATE)
                val saveTime: (String, String) -> Boolean = { prefix, value ->
                    saveReminderTime(settingsPrefs, prefix, value)
                }
                // Android ICU'nun yerel Hicrî hesabı Türkiye'de kullanılan takvimden bu tarihte
                // bir gün geride kalabildiği için ilk kurulum varsayılanı +1 gündür.
                // Kullanıcının önceki seçtiği düzeltme değeri aynen korunur.
                var hijriOffset by remember {
                    mutableIntStateOf(
                        settingsPrefs.getInt("hijri_offset", HijriDateProvider.DEFAULT_OFFSET_DAYS)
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
                var bulkConfirm by remember { mutableStateOf(false) }
                var bulkDone by remember { mutableStateOf(0) }
                var bulkSnapshot by remember { mutableStateOf(emptyList<ZikirProgress>()) }
                var finishAcked by remember { mutableStateOf(settingsPrefs.getBoolean("finish_acked", false)) }
                var splashVisible by remember { mutableStateOf(true) }
                var welcomeDone by remember { mutableStateOf(getSharedPreferences("recep_settings", MODE_PRIVATE).getBoolean("welcome_done", false)) }
                var dailyNotify by remember { mutableStateOf(settingsPrefs.getBoolean("notify_daily", true)) }
                var incompleteNotify by remember { mutableStateOf(settingsPrefs.getBoolean("notify_incomplete", true)) }
                var previousNotify by remember { mutableStateOf(settingsPrefs.getBoolean("notify_previous", true)) }
                var pendingRestore by remember { mutableStateOf<Uri?>(null) }
                val shareApp: () -> Unit = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "Recep Ayı Zikirleri — Recep ayı için çevrimdışı zikir uygulaması.\n" +
                                "İndir: https://github.com/matufekci/recep-ayi-zikirleri/releases"
                        )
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
                val bulkTasks = (1 until selectedDay).flatMap { d -> Program.tasksForDay(d, monthLength) }
                    .filter { task -> (all.firstOrNull { p -> p.programDay == task.programDay && p.zikirIndex == task.zikirIndex }?.count ?: 0) < 1000 }
                // Gerçek bugünün program günü: zincir asla bugünden ileriye geçmez
                val realToday = if (initialHijri.month == 7) initialHijri.day.coerceIn(1, monthLength) else 1
                // Verilen zikirden SONRAKİ, bugün (dahil) kadar olan ilk eksik zikir
                val nextAfter: (Program.Task) -> Program.Task? = { cur ->
                    val endDay = monthLength.coerceAtMost(realToday)
                    val flat = if (cur.programDay <= endDay) (cur.programDay..endDay).flatMap { d -> Program.tasksForDay(d, monthLength) } else emptyList()
                    val at = flat.indexOfFirst { it.programDay == cur.programDay && it.zikirIndex == cur.zikirIndex }
                    if (at < 0) null
                    else (at + 1 until flat.size).asSequence().map { flat[it] }
                        .firstOrNull { nt -> (all.firstOrNull { p -> p.programDay == nt.programDay && p.zikirIndex == nt.zikirIndex }?.count ?: 0) < 1000 }
                }
                val finishVisible = (showFinish || finished) && !finishAcked
                // Sistem geri tuşu: menülerde (liste/ayarlar) ana sayfaya döner, ana sayfadan çıkar
                BackHandler(enabled = welcomeDone && tab != 0) { tab = 0 }
                Scaffold(containerColor = Cream, contentWindowInsets = WindowInsets(0, 0, 0, 0)) { padding ->
                    Column(Modifier.fillMaxSize().padding(padding).background(Cream)) {
                        TopBar(
                            tab = tab,
                            onMenu = { tab = 1 },
                            onBack = { tab = 0 },
                            onSettings = { tab = 2 },
                            onShare = shareApp
                        )
                        when (tab) {
                            0 -> HomeScreen(selectedDay, monthLength, tasks, all, hijriLabel, onDay = { selectedDay = it }, onStart = { task ->
                                pendingStart = task
                            }, onOpenList = { tab = 1 }, onBulkComplete = { if (bulkTasks.isNotEmpty()) bulkConfirm = true })
                            1 -> ZikirListScreen(selectedDay, monthLength, all, onSelect = { selectedDay = it; tab = 0 })
                            else -> SettingsScreen(monthLength, { monthLength = it; selectedDay = selectedDay.coerceIn(1, it); getSharedPreferences("recep_settings", MODE_PRIVATE).edit().putInt("month_length", it).apply(); NotificationScheduler.scheduleAll(this@MainActivity) }, prayer, { prayer = it; saveCompletion(it, dua) }, dua, { dua = it; saveCompletion(prayer, it) },
                                onExport = { exportBackup.launch("recep-ayi-zikirleri-yedek.json") },
                                onImport = { importBackup.launch(arrayOf("application/json", "text/*", "*/*")) },
                                dailyNotify = dailyNotify, incompleteNotify = incompleteNotify, previousNotify = previousNotify,
                                hijriOffset = hijriOffset, onHijriOffset = { hijriOffset = it; settingsPrefs.edit().putInt("hijri_offset", it).apply(); NotificationScheduler.scheduleAll(this@MainActivity) },
                                dailyTime = ReminderTime.format(settingsPrefs.getInt("time_daily_hour", 12), settingsPrefs.getInt("time_daily_minute", 0)),
                                incompleteTime = ReminderTime.format(settingsPrefs.getInt("time_incomplete_hour", 16), settingsPrefs.getInt("time_incomplete_minute", 0)),
                                previousTime = ReminderTime.format(settingsPrefs.getInt("time_previous_hour", 9), settingsPrefs.getInt("time_previous_minute", 0)),
                                onSelectTime = { prefix, value ->
                                    if (saveTime(prefix, value)) {
                                        NotificationScheduler.scheduleAll(this@MainActivity)
                                    }
                                    value
                                },
                                onAdjustTime = { prefix, value, deltaMinutes ->
                                    val adjusted = ReminderTime.adjust(value, deltaMinutes)
                                    if (adjusted != null && saveTime(prefix, adjusted)) {
                                        // Düğmeyle değişen saat hemen alarm programına da yazılır.
                                        NotificationScheduler.scheduleAll(this@MainActivity)
                                        adjusted
                                    } else {
                                        Toast.makeText(this@MainActivity, "Saat değiştirilemedi.", Toast.LENGTH_LONG).show()
                                        value
                                    }
                                },
                                onDailyNotify = { dailyNotify = it; settingsPrefs.edit().putBoolean("notify_daily", it).apply(); NotificationScheduler.scheduleAll(this@MainActivity) },
                                onIncompleteNotify = { incompleteNotify = it; settingsPrefs.edit().putBoolean("notify_incomplete", it).apply(); NotificationScheduler.scheduleAll(this@MainActivity) },
                                onPreviousNotify = { previousNotify = it; settingsPrefs.edit().putBoolean("notify_previous", it).apply(); NotificationScheduler.scheduleAll(this@MainActivity) },
                                onShare = shareApp,
                                themeId = themeId, onThemeChange = {
                                    applyTheme(it, this@MainActivity)
                                    settingsPrefs.edit().putInt("theme_id", it).apply()
                                })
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
                    var focusMode by remember(task) { mutableStateOf(false) }
                    val addOne = {
                        if (count < 1000) {
                            undo = undo + count
                            count = (count + 1).coerceAtMost(1000)
                            persist(task, count)
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }
                    val nextTask = nextAfter(task)
                    Dialog(onDismissRequest = { active = null }, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
                        Surface(modifier = Modifier.fillMaxSize(), color = Deep) {
                            Box(Modifier.fillMaxSize().background(Deep)) {
                                Image(
                                    painter = painterResource(id = themedRes(R.drawable.mosque_night_portrait, R.drawable.mosque_night_portrait_gk)),
                                    contentDescription = "Gece ışıklarıyla aydınlatılmış cami mimarisi",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x33000000), Deep.copy(alpha = 0.851f), Deep))))
                                Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(Color.Transparent, Deep.copy(alpha = 0.400f)))))
                            if (focusMode) {
                                Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { addOne() } })
                                Column(
                                    Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 22.dp, vertical = 14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Text("ODAK MODU", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                                        Spacer(Modifier.weight(1f))
                                        Box(
                                            Modifier.size(46.dp).clip(CircleShape)
                                                .background(Cream.copy(alpha = .10f))
                                                .border(1.dp, Gold.copy(alpha = .6f), CircleShape)
                                                .clickable { focusMode = false },
                                            contentAlignment = Alignment.Center
                                        ) { Text("✕", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(task.name, color = Cream, fontSize = 30.sp, fontWeight = FontWeight.Bold, fontFamily = Serif, textAlign = TextAlign.Center)
                                        Spacer(Modifier.height(20.dp))
                                        Box(Modifier.size(284.dp), contentAlignment = Alignment.Center) {
                                            CircularProgressIndicator(progress = { currentProgress }, modifier = Modifier.fillMaxSize(), color = Gold, trackColor = Cream.copy(alpha = .13f), strokeWidth = 14.dp)
                                            Box(Modifier.size(250.dp).clip(CircleShape).background(Emerald).border(1.dp, Gold.copy(alpha = .55f), CircleShape), contentAlignment = Alignment.Center) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Image(painter = painterResource(id = themedRes(R.drawable.tesbih, R.drawable.tesbih_gk)), contentDescription = null, modifier = Modifier.size(width = 104.dp, height = 52.dp))
                                                    Spacer(Modifier.height(4.dp))
                                                    Text(count.toString(), color = Cream, fontSize = 64.sp, fontWeight = FontWeight.Light)
                                                    Text("/ 1000", color = Gold, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                                                    Spacer(Modifier.height(4.dp))
                                                    Text("KALAN ${(1000 - count).coerceAtLeast(0)}", color = Cream.copy(alpha = .7f), fontSize = 11.sp, letterSpacing = 1.5.sp)
                                                }
                                            }
                                        }
                                    }
                                    Text("Ekrana dokunun · her dokunuş +1 · çıkış için ✕", color = Cream.copy(alpha = .55f), fontSize = 11.sp, modifier = Modifier.navigationBarsPadding())
                                }
                            } else {
                            Column(
                                Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 22.dp, vertical = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(onClick = { active = null }) { Text("‹  GERİ", color = Gold, fontWeight = FontWeight.Bold) }
                                        Spacer(Modifier.weight(1f))
                                        Text("RECEP AYI ZİKİRLERİ", color = Cream.copy(alpha = .75f), fontSize = 10.sp, letterSpacing = 1.5.sp)
                                        Spacer(Modifier.width(8.dp))
                                        TextButton(onClick = { focusMode = true }) { Text("⛶  ODAK", color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                                    }
                                    Spacer(Modifier.height(14.dp))
                                    Text("${task.programDay}. GÜN", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                                    Text(task.name, color = Cream, fontSize = 27.sp, fontWeight = FontWeight.Bold, fontFamily = Serif, textAlign = TextAlign.Center)
                                    Text("1000 ZİKİR HEDEFİ", color = Cream.copy(alpha = .65f), fontSize = 11.sp, letterSpacing = 1.5.sp)
                                }
                                Box(Modifier.size(262.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(progress = { currentProgress }, modifier = Modifier.fillMaxSize(), color = Gold, trackColor = Cream.copy(alpha = .13f), strokeWidth = 13.dp)
                                    Box(
                                    Modifier.size(230.dp).clip(CircleShape).background(Emerald)
                                        .border(1.dp, Gold.copy(alpha = .55f), CircleShape)
                                        .clickable { addOne() },
                                    contentAlignment = Alignment.Center
                                ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Image(painter = painterResource(id = themedRes(R.drawable.tesbih, R.drawable.tesbih_gk)), contentDescription = null,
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
                                        listOf(33, 100, 500).forEach { n ->
                                            Button(onClick = {
                                                if (count < 1000) {
                                                    undo = undo + count
                                                    count = (count + n).coerceAtMost(1000)
                                                    persist(task, count)
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                            }, modifier = Modifier.weight(1f).height(58.dp), shape = RoundedCornerShape(16.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = if (n == 33) CreamBtn else ActionGreen, contentColor = if (n == 33) Deep else Cream)
                                            ) { Text("+$n", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                        OutlinedButton(onClick = { if (undo.isNotEmpty()) { count = undo.last(); undo = undo.dropLast(1); persist(task, count) } }, modifier = Modifier.weight(1f).height(48.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .65f)), colors = ButtonDefaults.outlinedButtonColors(contentColor = Cream)) { Text("↶  GERİ AL") }
                                        OutlinedButton(onClick = { confirmReset = true }, modifier = Modifier.weight(1f).height(48.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .65f)), colors = ButtonDefaults.outlinedButtonColors(contentColor = Cream)) { Text("SIFIRLA") }
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    Button(onClick = { confirmComplete = true }, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(50.dp), colors = ButtonDefaults.buttonColors(containerColor = GoldSoft, contentColor = Deep)) { Text("ZİKİRİ TAMAMLA", fontWeight = FontWeight.Bold, letterSpacing = 1.sp) }
                                    if (count >= 1000) nextTask?.let { nxt ->
                                        Spacer(Modifier.height(10.dp))
                                        Button(
                                            onClick = {
                                                active = nxt
                                                count = all.firstOrNull { p -> p.programDay == nxt.programDay && p.zikirIndex == nxt.zikirIndex }?.count ?: 0
                                                undo = emptyList()
                                            },
                                            modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(50.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = ActionGreen, contentColor = Cream)
                                        ) { Text("SONRAKİ ZİKİR →", fontWeight = FontWeight.Bold, letterSpacing = 1.sp) }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text("İlerlemeniz her sayımda otomatik kaydedilir.", color = Cream.copy(alpha = .58f), fontSize = 10.sp)
                                }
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
                            count = 1000; persist(task, count); confirmComplete = false
                            val bediAfter = if (task.zikirIndex == 29) 1000 else bedi
                            val varisAfter = if (task.zikirIndex == 30) 1000 else varis
                            if (Program.isFinished(monthLength, bediAfter, varisAfter)) {
                                active = null; showFinish = true
                            } else {
                                val nxt = nextAfter(task)
                                if (nxt != null) {
                                    active = nxt
                                    count = all.firstOrNull { p -> p.programDay == nxt.programDay && p.zikirIndex == nxt.zikirIndex }?.count ?: 0
                                    undo = emptyList()
                                } else {
                                    active = null
                                }
                            }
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
                if (bulkConfirm) AlertDialog(
                    onDismissRequest = { bulkConfirm = false }, containerColor = Cream,
                    title = { Text("Önceki günler tamamlansın mı?", color = Emerald, fontWeight = FontWeight.Bold) },
                    text = { Text("Eksik ${bulkTasks.size} kayıt (gününüzden önceki günler) 1000 olarak tamamlanacak. İstediğinizde geri alabilirsiniz.") },
                    confirmButton = { TextButton(onClick = {
                        bulkSnapshot = bulkTasks.map { task ->
                            all.firstOrNull { p -> p.programDay == task.programDay && p.zikirIndex == task.zikirIndex }
                                ?: ZikirProgress(programDay = task.programDay, zikirIndex = task.zikirIndex, count = 0, completedAt = null)
                        }
                        val now = System.currentTimeMillis()
                        lifecycleScope.launch {
                            bulkTasks.forEach { task ->
                                dao.put(ZikirProgress(programDay = task.programDay, zikirIndex = task.zikirIndex, count = 1000, completedAt = now))
                            }
                        }
                        bulkDone = bulkTasks.size
                        bulkConfirm = false
                    }) { Text("TAMAMLA", color = Emerald, fontWeight = FontWeight.Bold) } },
                    dismissButton = { TextButton(onClick = { bulkConfirm = false }) { Text("VAZGEÇ") } }
                )
                if (bulkDone > 0) AlertDialog(
                    onDismissRequest = { bulkDone = 0; bulkSnapshot = emptyList() }, containerColor = Cream,
                    title = { Text("Tamamlandı ✓", color = Emerald, fontWeight = FontWeight.Bold) },
                    text = { Text("$bulkDone eksik kayıt 1000 olarak işaretlendi.") },
                    confirmButton = { TextButton(onClick = {
                        lifecycleScope.launch { bulkSnapshot.forEach { dao.put(it) } }
                        bulkDone = 0; bulkSnapshot = emptyList()
                    }) { Text("GERİ AL", color = Emerald, fontWeight = FontWeight.Bold) } },
                    dismissButton = { TextButton(onClick = { bulkDone = 0; bulkSnapshot = emptyList() }) { Text("KAPAT") } }
                )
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
                                            hijriOffset = restoredPrefs.getInt(
                                                "hijri_offset", HijriDateProvider.DEFAULT_OFFSET_DAYS
                                            )
                                            selectedDay = selectedDay.coerceIn(1, monthLength)
                                            dailyNotify = restoredPrefs.getBoolean("notify_daily", true)
                                            incompleteNotify = restoredPrefs.getBoolean("notify_incomplete", true)
                                            previousNotify = restoredPrefs.getBoolean("notify_previous", true)
                                            finishAcked = restoredPrefs.getBoolean("finish_acked", false)
                                            applyTheme(restoredPrefs.getInt("theme_id", 0), this@MainActivity)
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
                    }, themeId = themeId, onThemeChange = {
                        applyTheme(it, this@MainActivity)
                        settingsPrefs.edit().putInt("theme_id", it).apply()
                    }, monthLength = monthLength, onMonthLength = { len ->
                        monthLength = len
                        selectedDay = selectedDay.coerceIn(1, len)
                        settingsPrefs.edit().putInt("month_length", len).apply()
                        NotificationScheduler.scheduleAll(this@MainActivity)
                    }, dailyNotify = dailyNotify, onDailyNotify = { on ->
                        dailyNotify = on
                        settingsPrefs.edit().putBoolean("notify_daily", on).apply()
                        NotificationScheduler.scheduleAll(this@MainActivity)
                    })
                }
                if (finishVisible) {
                    Dialog(onDismissRequest = { }, properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)) {
                        Box(Modifier.fillMaxSize().background(Deep)) {
                            Image(
                                painter = painterResource(id = themedRes(R.drawable.mosque_sunset_portrait, R.drawable.mosque_sunset_portrait_gk)),
                                contentDescription = "Gün batımında cami silüeti",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Deep.copy(alpha = 0.45f), Deep.copy(alpha = 0.65f), Deep.copy(alpha = 0.92f)))))
                            Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(Color.Transparent, Deep.copy(alpha = 0.52f)))))
                            // İnce altın çerçeve — sade ve keskin
                            Box(
                                Modifier.fillMaxSize().padding(14.dp)
                                    .border(1.dp, Gold.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                            )
                            // Mihrab kemeri — tamamlanma mührünü taçlandırır
                            Canvas(Modifier.fillMaxSize()) {
                                val w = size.width; val h = size.height
                                val archW = w * 0.56f
                                val cx = w / 2f
                                val left = cx - archW / 2f; val right = cx + archW / 2f
                                val springY = h * 0.56f
                                val apexY = h * 0.155f
                                val rise = springY - apexY
                                val baseY = h * 0.88f
                                val path = Path().apply {
                                    moveTo(left, baseY)
                                    lineTo(left, springY)
                                    cubicTo(left, springY - rise * 0.62f, cx - archW * 0.10f, apexY + rise * 0.10f, cx, apexY)
                                    cubicTo(cx + archW * 0.10f, apexY + rise * 0.10f, right, springY - rise * 0.62f, right, springY)
                                    lineTo(right, baseY)
                                }
                                drawPath(path, color = Gold.copy(alpha = 0.34f), style = Stroke(width = 2.dp.toPx()))
                                drawCircle(color = Gold.copy(alpha = 0.55f), radius = 3.5.dp.toPx(), center = Offset(cx, apexY - 12.dp.toPx()))
                            }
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
                                    colors = CardDefaults.cardColors(containerColor = CardCream),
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
                                            Checkbox(prayer, { prayer = it; saveCompletion(it, dua) }, colors = CheckboxDefaults.colors(checkedColor = ActionGreen))
                                            Text("Şükür namazını kıldım", color = Ink, fontSize = 13.sp)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                            Checkbox(dua, { dua = it; saveCompletion(prayer, it) }, colors = CheckboxDefaults.colors(checkedColor = ActionGreen))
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
    onShare: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().height(64.dp)
            .background(Brush.horizontalGradient(listOf(Deep, Emerald, Deep)))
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
                    when (tab) { 1 -> "Recep Ayı Zikirleri"; else -> "Ayarlar" },
                    color = Cream, fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
                    fontFamily = Serif, textAlign = TextAlign.Center
                )
            }
        }
        when (tab) {
            0 -> IconButton(onClick = onSettings) {
                Icon(Icons.Outlined.Settings, contentDescription = "Ayarlar", tint = Cream, modifier = Modifier.size(24.dp))
            }
            1 -> IconButton(onClick = onShare) {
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
                .background(Brush.verticalGradient(listOf(Emerald.copy(alpha = .949f), Deep.copy(alpha = 0.941f))))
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
            drawArc(Cream.copy(alpha = .8f), 0f, 360f, false, Offset(pad, pad), arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round))
            if (progress > 0f) {
                drawArc(
                    Brush.sweepGradient(listOf(ArcLight, ArcMid, ArcDark, ArcLight)),
                    -90f, 360f * progress.coerceIn(0f, 1f), false, Offset(pad, pad), arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
            }
        }
        Box(
            Modifier.size(size * 0.80f).clip(CircleShape)
                .background(Cream).border(2.dp, Gold, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(painter = painterResource(id = themedRes(R.drawable.tesbih, R.drawable.tesbih_gk)), contentDescription = null,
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
            drawCircle(ActionGreen, ringR * 0.93f)
            drawArc(Gold.copy(alpha = .85f), 0f, 360f, false, Offset(c - ringR * 0.74f, c - ringR * 0.74f),
                Size(ringR * 1.48f, ringR * 1.48f), style = Stroke(1.6.dp.toPx()))
        }
        Text("✓", color = GoldLight, fontSize = 46.sp, fontWeight = FontWeight.Bold)
    }
}

/** Açılışta kısa süre görünen, referanstaki "Yükleniyor..." karşılama yüklemesi. */
@Composable private fun SplashOverlay() {
    Box(Modifier.fillMaxSize().background(Deep)) {
        Image(
            painter = painterResource(id = themedRes(R.drawable.mosque_night_portrait, R.drawable.mosque_night_portrait_gk)),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Fotoğraf gradasyonu — atmosferik doku
        Box(Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Deep.copy(alpha = 0.74f), Deep.copy(alpha = 0.30f), Deep.copy(alpha = 0.95f)))
        ))
        Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(Color.Transparent, Deep.copy(alpha = 0.58f)))))
        // İnce altın çerçeve — sade ve keskin
        Box(
            Modifier.fillMaxSize().padding(14.dp)
                .border(1.dp, Gold.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
        )
        // Mihrab kemeri + yazı — birlikte ekranın ortasında
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width; val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val archW = w * 0.76f
            val left = cx - archW / 2f; val right = cx + archW / 2f
            // mihrab + yazı birliği ekranın tam ortasında (h/2 ± 130dp)
            val apexY = cy - 130.dp.toPx()
            val springY = cy - 64.dp.toPx()
            val baseY = cy + 130.dp.toPx()
            val rise = springY - apexY
            // dış kontur — taban çizgisi kemeri kapatır (yazının altı)
            val outer = Path().apply {
                moveTo(left, baseY)
                lineTo(left, springY)
                cubicTo(left, springY - rise * 0.75f, cx - archW * 0.30f, apexY + rise * 0.28f, cx, apexY)
                cubicTo(cx + archW * 0.30f, apexY + rise * 0.28f, right, springY - rise * 0.75f, right, springY)
                lineTo(right, baseY)
                close()
            }
            drawPath(outer, color = Gold.copy(alpha = 0.34f), style = Stroke(width = 2.dp.toPx()))
            // iç ince kontur
            val inset = 14.dp.toPx()
            val inner = Path().apply {
                moveTo(left + inset, baseY - 8.dp.toPx())
                lineTo(left + inset, springY - 2.dp.toPx())
                cubicTo(left + inset, springY - 2.dp.toPx() - rise * 0.72f,
                        cx - (archW - inset * 2) * 0.30f, apexY + 16.dp.toPx() + rise * 0.26f,
                        cx, apexY + 16.dp.toPx())
                cubicTo(cx + (archW - inset * 2) * 0.30f, apexY + 16.dp.toPx() + rise * 0.26f,
                        right - inset, springY - 2.dp.toPx() - rise * 0.72f,
                        right - inset, springY - 2.dp.toPx())
                lineTo(right - inset, baseY - 8.dp.toPx())
                close()
            }
            drawPath(inner, color = Gold.copy(alpha = 0.22f), style = Stroke(width = 1.dp.toPx()))
            drawCircle(color = Gold.copy(alpha = 0.6f), radius = 4.dp.toPx(), center = Offset(cx, apexY))
        }
        // yükleme — sabit alt konumda
        Column(
            Modifier.align(Alignment.BottomCenter).padding(bottom = 112.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                color = Gold, strokeWidth = 2.dp, trackColor = Cream.copy(alpha = .18f),
                modifier = Modifier.size(30.dp)
            )
            Spacer(Modifier.height(14.dp))
            Text("Yükleniyor...", color = Gold.copy(alpha = .95f), fontSize = 11.5.sp, letterSpacing = 3.sp,
                style = TextStyle(shadow = Shadow(Color(0xE6000000), Offset(0f, 1f), 4f)))
        }
        // mihrab + yazı bir bütün olarak ekranın ortasında
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(Modifier.offset(y = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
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
        }
    }
}

// ───────────────────────── AÇILIŞ / KARŞILAMA ─────────────────────────
@Composable private fun WelcomeScreen(
    onContinue: () -> Unit,
    themeId: Int, onThemeChange: (Int) -> Unit,
    monthLength: Int, onMonthLength: (Int) -> Unit,
    dailyNotify: Boolean, onDailyNotify: (Boolean) -> Unit
) {
    val themeOptions = listOf(
        Triple("Zümrüt", 0, Color(0xFF2E9E55)),
        Triple("Gül Kurusu", 2, Color(0xFFC4838E))
    )
    Box(Modifier.fillMaxSize().background(Deep)) {
        // Düşük opaklıkta gerçek fotoğraf — yalnızca derinlik katar
        Image(
            painter = painterResource(id = themedRes(R.drawable.mosque_night_portrait, R.drawable.mosque_night_portrait_gk)),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().alpha(0.30f)
        )
        Box(Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Deep.copy(alpha = .88f), Deep.copy(alpha = .55f), Deep.copy(alpha = .96f)))
        ))
        Box(Modifier.fillMaxSize().background(
            Brush.radialGradient(listOf(Color.Transparent, Deep.copy(alpha = .8f)))
        ))
        // İnce altın çerçeve — sade ve gösterişsiz
        Box(
            Modifier.fillMaxSize().padding(12.dp)
                .border(1.dp, Gold.copy(alpha = .45f), RoundedCornerShape(20.dp))
        )
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = 26.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (RecepApplication.ozelEdition) {
                Spacer(Modifier.height(4.dp))
                Box(
                    Modifier.shadow(14.dp, RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.5.dp, Gold.copy(alpha = .75f), RoundedCornerShape(22.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ozel_photo),
                        contentDescription = "Özel fotoğraf",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(196.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "Bu uygulama özel bir kişi için geliştirildi.",
                    color = Cream.copy(alpha = .92f), fontSize = 14.sp,
                    textAlign = TextAlign.Center, lineHeight = 21.sp,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )
                Spacer(Modifier.height(18.dp))
            }
            Spacer(Modifier.height(16.dp))
            OrnamentDivider(130.dp)
            Spacer(Modifier.height(16.dp))
            Text("Recep Ayı", style = TextStyle(brush = GoldMetal, fontSize = 32.sp, fontWeight = FontWeight.Bold,
                fontFamily = Serif, textAlign = TextAlign.Center, lineHeight = 36.sp))
            Text("Zikirleri", style = TextStyle(brush = GoldMetal, fontSize = 32.sp, fontWeight = FontWeight.Bold,
                fontFamily = Serif, textAlign = TextAlign.Center, lineHeight = 36.sp))
            Spacer(Modifier.height(10.dp))
            Text("Rabbinize yaklaşmak için bir adım daha...", color = Cream.copy(alpha = .85f),
                fontSize = 13.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(26.dp))
            // Cam kart — gerçekçi derinlik, sade düzen
            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = .09f)),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .45f))
            ) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 18.dp)) {
                    if (!RecepApplication.ozelEdition) {
                    Text("TEMA", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Spacer(Modifier.height(12.dp))
                    themeOptions.forEach { (name, tid, swatch) ->
                        val selected = themeId == tid
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                .background(if (selected) Gold.copy(alpha = .12f) else Color.Transparent)
                                .border(1.dp, if (selected) Gold else Color.White.copy(alpha = .18f), RoundedCornerShape(14.dp))
                                .clickable { onThemeChange(tid) }
                                .padding(horizontal = 13.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.size(22.dp).clip(CircleShape).background(swatch)
                                .border(2.dp, if (selected) Gold else Color.White.copy(alpha = .4f), CircleShape))
                            Spacer(Modifier.width(12.dp))
                            Text(name, color = Cream, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f))
                            if (selected) Text("✓", color = Gold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                    HorizontalDivider(color = Gold.copy(alpha = .25f))
                    Spacer(Modifier.height(14.dp))
                    }
                    Text("AY UZUNLUĞU", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(50.dp))
                            .background(Color.White.copy(alpha = .07f))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(30 to "30 Gün", 29 to "29 Gün").forEach { (len, label) ->
                            val sel = monthLength == len
                            Box(
                                Modifier.weight(1f).clip(RoundedCornerShape(50.dp))
                                    .background(if (sel) ActionGreen else Color.Transparent)
                                    .clickable { onMonthLength(len) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) { Text(label, color = if (sel) Cream else Cream.copy(alpha = .7f),
                                fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Günlük Hatırlatma", color = Cream, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(2.dp))
                            Text("Her gün zikir hatırlatması gönderilsin", color = Cream.copy(alpha = .65f), fontSize = 11.sp)
                        }
                        Switch(checked = dailyNotify, onCheckedChange = onDailyNotify,
                            colors = SwitchDefaults.colors(checkedThumbColor = Cream, checkedTrackColor = ActionGreen,
                                uncheckedTrackColor = Color.White.copy(alpha = .18f), uncheckedThumbColor = Cream))
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("Bildirim izni yalnızca hatırlatmalar içindir. İzin vermeseniz de uygulamayı kullanabilirsiniz.",
                color = Cream.copy(alpha = .6f), fontSize = 10.5.sp, textAlign = TextAlign.Center, lineHeight = 15.sp)
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth().height(54.dp).shadow(9.dp, RoundedCornerShape(50.dp)),
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ActionGreen, contentColor = Cream)
            ) { Text("BAŞLAYALIM", fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp) }
            Spacer(Modifier.height(10.dp))
        }
    }
}

// ───────────────────────── ZİKİR BAŞLATMA ONAYI ─────────────────────────
@Composable private fun StartDikrDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardCream),
            shape = RoundedCornerShape(28.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, Gold)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(painter = painterResource(id = themedRes(R.drawable.tesbih, R.drawable.tesbih_gk)), contentDescription = null,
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
                      onDay: (Int) -> Unit, onStart: (Program.Task) -> Unit, onOpenList: () -> Unit,
                      onBulkComplete: () -> Unit) {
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
                    painter = painterResource(id = themedRes(R.drawable.mosque_courtyard_day, R.drawable.mosque_courtyard_day_gk)),
                    contentDescription = "Cami avlusu, kubbeler ve minareler",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(Deep.copy(alpha = 0.200f), Deep.copy(alpha = 0.600f), Deep.copy(alpha = 0.949f)))
                ))
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(dateLabel, color = Cream, fontSize = 13.sp,
                        fontFamily = Serif, letterSpacing = .5.sp, fontWeight = FontWeight.SemiBold,
                        style = TextStyle(shadow = Shadow(Color(0xE6000000), Offset(0f, 1f), 6f)))
                    Spacer(Modifier.height(10.dp))
                    ArchPanel {
                        Text("Bugünün Zikri", color = GoldLight, fontSize = 13.sp,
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
                            .background(CreamBtn)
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
            if (RecepApplication.ozelEdition) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier.fillMaxWidth().shadow(12.dp, RoundedCornerShape(22.dp))
                            .clip(RoundedCornerShape(22.dp))
                            .border(1.5.dp, Gold.copy(alpha = .75f), RoundedCornerShape(22.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ozel_photo),
                            contentDescription = "Özel fotoğraf",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(184.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Bu uygulama özel bir kişi için geliştirildi.",
                        color = Deep, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center, lineHeight = 19.sp
                    )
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
                        painter = painterResource(id = themedRes(R.drawable.mosque_panorama, R.drawable.mosque_panorama_gk)),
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
                Modifier.fillMaxWidth().padding(horizontal = 16.dp).clickable { onOpenList() },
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
                        if (missedTasks > 0) {
                            Spacer(Modifier.height(7.dp))
                            Box(
                                Modifier.clip(RoundedCornerShape(50))
                                    .background(Emerald)
                                    .clickable { onBulkComplete() }
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) { Text("TÜMÜNÜ TAMAMLA", color = Cream, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp) }
                        }
                    }
                    Icon(Icons.Outlined.ChevronRight, contentDescription = "Zikir listesine git", tint = Ink.copy(alpha = .5f), modifier = Modifier.size(20.dp))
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
    // Tarihçe ile birleştirilmiş tek liste: program satırları + özet istatistik +
    // tamamlanma tarihleri + çekilen/kalan bilgisi + alıntı kartı.
    val dateFormat = remember { SimpleDateFormat("dd.MM.yyyy", Locale("tr", "TR")) }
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
    LazyColumn(
        Modifier.fillMaxSize().background(Cream).padding(horizontal = 12.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 20.dp)
    ) {
        item {
            Text("$monthLength Günlük Zikir Listesi", color = Deep, fontSize = 17.sp,
                fontWeight = FontWeight.Bold, fontFamily = Serif, modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                textAlign = TextAlign.Center)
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
            Spacer(Modifier.height(10.dp))
        }
        items((1..monthLength).toList()) { day ->
            val tasks = Program.tasksForDay(day, monthLength)
            val progressRows = tasks.map { task ->
                task to all.firstOrNull { it.programDay == task.programDay && it.zikirIndex == task.zikirIndex }
            }
            val dayDone = progressRows.all { (it.second?.count ?: 0) >= 1000 }
            val started = progressRows.any { (it.second?.count ?: 0) > 0 }
            val isToday = day == currentDay
            val lastCompleted = progressRows.mapNotNull { it.second?.completedAt }.maxOrNull()
            Card(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isToday && !dayDone) ChipDoneBg else CardCream
                ),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp,
                    if (dayDone) Gold.copy(alpha = .75f) else Gold.copy(alpha = .4f))
            ) {
                Row(
                    Modifier.fillMaxWidth().clickable { onSelect(day) }.padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(36.dp).clip(CircleShape)
                            .background(if (dayDone) ChipTodayBg else ChipPendingBg)
                            .border(1.dp, if (dayDone) ChipTodayBg else Gold.copy(alpha = .7f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (dayDone) Text("\u2713", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        else Text(day.toString(), color = Deep, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        progressRows.forEachIndexed { index, (task, progress) ->
                            if (index > 0) Spacer(Modifier.height(5.dp))
                            Text("1000 Defa", color = Ink.copy(alpha = .6f), fontSize = 10.sp)
                            Text(task.name, color = Deep, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            val n = progress?.count ?: 0
                            if (!dayDone && n > 0) {
                                Text("Çekilen $n \u2022 Kalan ${1000 - n}", color = Ink.copy(alpha = .6f), fontSize = 10.sp)
                            }
                        }
                        if (!dayDone && !started) {
                            Text("Başlanmadı", color = Ink.copy(alpha = .55f), fontSize = 10.sp)
                        }
                    }
                    Spacer(Modifier.width(6.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        StatusChip(
                            done = dayDone,
                            today = isToday,
                            started = started
                        )
                        if (dayDone && lastCompleted != null) {
                            Spacer(Modifier.height(4.dp))
                            Text(dateFormat.format(Date(lastCompleted)), color = Ink.copy(alpha = .65f), fontSize = 9.5.sp)
                        }
                    }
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
                    painter = painterResource(id = themedRes(R.drawable.mosque_panorama, R.drawable.mosque_panorama_gk)),
                    contentDescription = "Cami silüeti",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Deep.copy(alpha = 0.702f), Deep.copy(alpha = 0.600f)))))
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

// ───────────────────────── AYARLAR ─────────────────────────
@Composable private fun SettingsScreen(monthLength: Int, setMonthLength: (Int) -> Unit, prayer: Boolean, setPrayer: (Boolean) -> Unit,
                                       dua: Boolean, setDua: (Boolean) -> Unit, onExport: () -> Unit, onImport: () -> Unit,
                                       dailyNotify: Boolean, incompleteNotify: Boolean, previousNotify: Boolean,
                                       hijriOffset: Int, onHijriOffset: (Int) -> Unit,
                                       dailyTime: String, incompleteTime: String, previousTime: String,
                                       onSelectTime: (String, String) -> String,
                                       onAdjustTime: (String, String, Int) -> String,
                                       onDailyNotify: (Boolean) -> Unit, onIncompleteNotify: (Boolean) -> Unit, onPreviousNotify: (Boolean) -> Unit,
                                       onShare: () -> Unit,
                                       themeId: Int, onThemeChange: (Int) -> Unit) {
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
                        HorizontalDivider(color = Gold.copy(alpha = .4f))
                        NotifySwitchRow("Günlük Zikir Bildirimi", "Her gün hatırlatma gönder", dailyNotify, onDailyNotify)
                        HorizontalDivider(color = Gold.copy(alpha = .4f))
                        NotifySwitchRow("Eksik Zikir Hatırlatması", "Çekilmeyen günler için bildirim gönder", incompleteNotify, onIncompleteNotify)
                        HorizontalDivider(color = Gold.copy(alpha = .4f))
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
                Text("− / + hızlı 15 dk ayarlar. Saate dokunup saat ve dakika listelerinden hassas seçim yapın.", color = Ink.copy(alpha = .68f), fontSize = 11.sp)
                if (Build.VERSION.SDK_INT >= 31) {
                    val ctx = androidx.compose.ui.platform.LocalContext.current
                    val canExact = remember { ctx.getSystemService(android.app.AlarmManager::class.java).canScheduleExactAlarms() }
                    if (!canExact) {
                        Spacer(Modifier.height(10.dp))
                        Box(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                .border(1.dp, ActionGreen, RoundedCornerShape(12.dp))
                                .background(ActionGreen.copy(alpha = .08f))
                                .clickable { ctx.startActivity(Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, android.net.Uri.parse("package:" + ctx.packageName))) }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text("⚠ Bildirimlerin tam saatinde gelmesi için izin verin — dokunun", color = Deep, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                ReminderTimeField(
                    label = "Günün Zikri",
                    value = dailyTimeText,
                    onSelect = { selected -> dailyTimeText = onSelectTime("daily", selected) },
                    onAdjust = { delta -> dailyTimeText = onAdjustTime("daily", dailyTimeText, delta) }
                )
                Spacer(Modifier.height(12.dp))
                ReminderTimeField(
                    label = "Zikir Hatırlatması",
                    value = incompleteTimeText,
                    onSelect = { selected -> incompleteTimeText = onSelectTime("incomplete", selected) },
                    onAdjust = { delta -> incompleteTimeText = onAdjustTime("incomplete", incompleteTimeText, delta) }
                )
                Spacer(Modifier.height(12.dp))
                ReminderTimeField(
                    label = "Eksik Zikirler",
                    value = previousTimeText,
                    onSelect = { selected -> previousTimeText = onSelectTime("previous", selected) },
                    onAdjust = { delta -> previousTimeText = onAdjustTime("previous", previousTimeText, delta) }
                )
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
                }
                HorizontalDivider(color = Gold.copy(alpha = .4f))
                ExpandableSettingsRow(
                    icon = Icons.Outlined.CheckCircle,
                    title = "Tamamlanma Görevleri",
                    value = "${(if (prayer) 1 else 0) + (if (dua) 1 else 0)} / 2",
                    expanded = completionExpanded,
                    onToggle = { completionExpanded = !completionExpanded }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(prayer, setPrayer, colors = CheckboxDefaults.colors(checkedColor = ActionGreen))
                        Text("İki rekât şükür namazı", color = Ink, fontSize = 13.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(dua, setDua, colors = CheckboxDefaults.colors(checkedColor = ActionGreen))
                        Text("Dua", color = Ink, fontSize = 13.sp)
                    }
                }
                HorizontalDivider(color = Gold.copy(alpha = .4f))
                if (!RecepApplication.ozelEdition) {
                Text("Görünüm", color = Ink.copy(alpha = .6f), fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Zümrüt" to 0, "Gül Kurusu" to 2).forEach { (label, tid) ->
                        val sel = themeId == tid
                        Row(
                            Modifier.weight(1f).clip(RoundedCornerShape(50.dp))
                                .background(if (sel) ActionGreen else CardCream)
                                .border(1.dp, if (sel) Gold else Gold.copy(alpha = .45f), RoundedCornerShape(50.dp))
                                .clickable { onThemeChange(tid) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(
                                when (tid) { 2 -> Color(0xFF55363C); else -> Color(0xFF0B3B32) }))
                            Spacer(Modifier.width(5.dp))
                            Text(label, color = if (sel) Cream else Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                HorizontalDivider(color = Gold.copy(alpha = .4f))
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
                HorizontalDivider(color = Gold.copy(alpha = .4f))
                StaticSettingsRow(icon = Icons.Outlined.Info, title = "Hakkında", onClick = { showAbout = true }, trailingInfo = true)
                HorizontalDivider(color = Gold.copy(alpha = .4f))
                StaticSettingsRow(icon = Icons.Outlined.Share, title = "Uygulamayı Paylaş", onClick = onShare)
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            containerColor = CardCream,
            title = { Text("Hakkında", color = Deep, fontWeight = FontWeight.Bold, fontFamily = Serif) },
            text = {
                Text("Recep Ayı Zikirleri\nSürüm ${BuildConfig.VERSION_NAME}\n\nRecep ayında 30 günlük zikir programınızı takip etmenizi sağlayan, tamamen çevrimdışı çalışan uygulama.",
                    color = Ink, lineHeight = 21.sp)
            },
            confirmButton = { TextButton(onClick = { showAbout = false }) { Text("TAMAM", color = Emerald, fontWeight = FontWeight.Bold) } }
        )
    }
}

@Composable private fun ReminderTimeField(
    label: String,
    value: String,
    onSelect: (String) -> Unit,
    onAdjust: (Int) -> Unit
) {
    var showTimePicker by remember { mutableStateOf(false) }
    var selectedHour by remember { mutableIntStateOf(0) }
    var selectedMinute by remember { mutableIntStateOf(0) }
    val hours = remember { ReminderTime.hourOptions() }
    val minutes = remember { ReminderTime.minuteOptions() }
    val hourListState = rememberLazyListState()
    val minuteListState = rememberLazyListState()

    LaunchedEffect(showTimePicker) {
        if (showTimePicker) {
            hourListState.scrollToItem(selectedHour)
            minuteListState.scrollToItem(selectedMinute)
        }
    }

    Column(Modifier.fillMaxWidth()) {
        Text(
            label,
            color = Ink,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
        )
        Row(
            Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { onAdjust(-ReminderTime.STEP_MINUTES) },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    Icons.Filled.Remove,
                    contentDescription = "15 dakika geri",
                    tint = ActionGreen
                )
            }
            Spacer(Modifier.width(6.dp))
            OutlinedButton(
                onClick = {
                    val parts = ReminderTime.parse(value)
                    selectedHour = parts?.first ?: 0
                    selectedMinute = parts?.second ?: 0
                    showTimePicker = true
                },
                modifier = Modifier.width(120.dp).height(48.dp),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
            ) {
                Text(value, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(3.dp))
                Icon(
                    Icons.Outlined.KeyboardArrowDown,
                    contentDescription = null,
                    tint = ActionGreen,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(6.dp))
            IconButton(
                onClick = { onAdjust(ReminderTime.STEP_MINUTES) },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = "15 dakika ileri",
                    tint = ActionGreen
                )
            }
        }
    }

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = CardCream,
            title = { Text("$label saati", color = Deep, fontWeight = FontWeight.Bold) },
            text = {
                Column(Modifier.fillMaxWidth()) {
                    Text(
                        "Seçilen: ${hours[selectedHour]}:${minutes[selectedMinute]}",
                        color = ActionGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TimeListColumn(
                            modifier = Modifier.weight(1f),
                            title = "Saat",
                            values = hours,
                            selectedValue = hours[selectedHour],
                            listState = hourListState,
                            onSelect = { selectedHour = it.toInt() }
                        )
                        TimeListColumn(
                            modifier = Modifier.weight(1f),
                            title = "Dakika",
                            values = minutes,
                            selectedValue = minutes[selectedMinute],
                            listState = minuteListState,
                            onSelect = { selectedMinute = it.toInt() }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSelect(ReminderTime.format(selectedHour, selectedMinute))
                    showTimePicker = false
                }) {
                    Text("UYGULA", color = ActionGreen, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("VAZGEÇ", color = Ink.copy(alpha = .7f))
                }
            }
        )
    }
}

@Composable private fun TimeListColumn(
    modifier: Modifier = Modifier,
    title: String,
    values: List<String>,
    selectedValue: String,
    listState: LazyListState,
    onSelect: (String) -> Unit
) {
    Column(modifier) {
        Text(
            title,
            color = Deep,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp)
        ) {
            items(values) { value ->
                val selected = value == selectedValue
                Row(
                    Modifier.fillMaxWidth()
                        .background(if (selected) ActionGreen.copy(alpha = .12f) else Color.Transparent)
                        .clickable { onSelect(value) }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        value,
                        color = if (selected) ActionGreen else Ink,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )
                    if (selected) {
                        Text("✓", color = ActionGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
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
                checkedTrackColor = ActionGreen,
                checkedThumbColor = Cream,
                uncheckedTrackColor = Color(0xFFD9D3C4),
                uncheckedThumbColor = CardCream,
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
