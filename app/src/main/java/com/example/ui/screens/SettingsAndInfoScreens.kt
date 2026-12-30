package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.notifications.ReminderScheduler
import com.example.ui.AppRoute
import com.example.ui.MainViewModel
import com.example.ui.components.LanguagePillBar
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.shareText
import com.example.ui.theme.*
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun PengaturanScreen(
    viewModel: MainViewModel,
    nestedScrollConnection: NestedScrollConnection,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (AppRoute) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val extra = LocalSanctuaryColors.current
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val stats by viewModel.cacheStats.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val user = Firebase.auth.currentUser

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            viewModel.showMessage("Izin notifikasi diperlukan untuk pengingat layar kunci & Angelus.")
        }
    }

    fun requestNotifIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(
            "Pengaturan",
            when {
                viewModel.isCloudAdmin -> user?.email ?: "Admin Terverifikasi"
                viewModel.isPreviewAdmin -> "Mode Admin Pratinjau (Lokal)"
                else -> user?.email ?: "Preferensi & Notifikasi"
            },
            onMenuClick = onOpenDrawer,
            onBackClick = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize().nestedScroll(nestedScrollConnection),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Admin / Reader Preview Banner
            if (viewModel.isActualAdmin) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = extra.liturgical.heroFill,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                if (viewModel.isCloudAdmin) "Akun Admin Terverifikasi" else "Mode Admin Pratinjau (Lokal)",
                                fontFamily = LoraFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = extra.liturgical.heroInk
                            )
                            Text(
                                if (viewModel.isCloudAdmin) {
                                    "Kelola Google Spreadsheet (sel & CSV), foto tiap hari/bagian, atau pratinjau tampilan sebagai pembaca biasa."
                                } else {
                                    "Perubahan disimpan lokal di perangkat ini. Masuk dengan akun Google admin untuk menerbitkan ke cloud Firebase."
                                },
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                color = extra.liturgical.heroInkMuted
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Pratinjau sebagai Pembaca", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = extra.liturgical.heroInk)
                                Switch(
                                    checked = prefs.previewAsReader,
                                    onCheckedChange = viewModel::setPreviewAsReader
                                )
                            }
                            if (!prefs.previewAsReader) {
                                Spacer(Modifier.height(8.dp))
                                Button(
                                    onClick = { onNavigate(AppRoute.AdminStudio) },
                                    colors = ButtonDefaults.buttonColors(containerColor = extra.liturgical.heroInk, contentColor = extra.liturgical.heroFill),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("open_admin_studio_button")
                                ) {
                                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Buka Admin Studio")
                                }
                            }
                        }
                    }
                }
            }

            // Favorit shortcut
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier.fillMaxWidth().clickable { onNavigate(AppRoute.FavoritSaya) }
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Bookmarks, contentDescription = null, tint = extra.activeAccent)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Favorit Saya", fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Ayat, doa, lagu & dokumen tersimpan luring", fontFamily = InterFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Bahasa & Tampilan
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Bahasa & Tampilan", fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        LanguagePillBar(selected = prefs.language, onSelect = viewModel::setLanguage)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Mode Gelap (Sanctuary)", fontFamily = InterFontFamily, fontSize = 14.sp)
                            Switch(checked = prefs.darkTheme, onCheckedChange = viewModel::setDarkTheme)
                        }
                        Text("Uji Warna Liturgi Harian", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val overrides = listOf(
                            "AUTO" to "Otomatis",
                            "PUTIH" to "Putih",
                            "HIJAU" to "Hijau",
                            "UNGU" to "Ungu",
                            "MERAH" to "Merah",
                            "MERAH_MUDA" to "M. Muda"
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(overrides) { (code, label) ->
                                val active = prefs.liturgicalColorOverride == code
                                FilterChip(
                                    selected = active,
                                    onClick = { viewModel.setLiturgicalOverride(code) },
                                    leadingIcon = if (code != "AUTO") {
                                        {
                                            Box(
                                                Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(liturgicalPaletteFor(code).calendarDot)
                                            )
                                        }
                                    } else null,
                                    label = { Text(label, fontSize = 12.sp) },
                                    modifier = Modifier.testTag("season_override_$code")
                                )
                            }
                        }
                    }
                }
            }

            // Lock Screen Notifications & Angelus Reminders
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Notifikasi Layar Kunci & Angelus", fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        ToggleRow("Ayat Harian di Layar Kunci (06:00)", prefs.dailyVerseNotifEnabled) { enabled ->
                            if (enabled) requestNotifIfNeeded()
                            viewModel.updateNotificationPrefs(enabled, prefs.dailyVerseHour, prefs.angelusMorningEnabled, prefs.angelusNoonEnabled, prefs.angelusEveningEnabled)
                        }
                        ToggleRow("Angelus / Regina Caeli · 06:00", prefs.angelusMorningEnabled) { enabled ->
                            if (enabled) requestNotifIfNeeded()
                            viewModel.updateNotificationPrefs(prefs.dailyVerseNotifEnabled, prefs.dailyVerseHour, enabled, prefs.angelusNoonEnabled, prefs.angelusEveningEnabled)
                        }
                        ToggleRow("Angelus / Regina Caeli · 12:00", prefs.angelusNoonEnabled) { enabled ->
                            if (enabled) requestNotifIfNeeded()
                            viewModel.updateNotificationPrefs(prefs.dailyVerseNotifEnabled, prefs.dailyVerseHour, prefs.angelusMorningEnabled, enabled, prefs.angelusEveningEnabled)
                        }
                        ToggleRow("Angelus / Regina Caeli · 18:00", prefs.angelusEveningEnabled) { enabled ->
                            if (enabled) requestNotifIfNeeded()
                            viewModel.updateNotificationPrefs(prefs.dailyVerseNotifEnabled, prefs.dailyVerseHour, prefs.angelusMorningEnabled, prefs.angelusNoonEnabled, enabled)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    requestNotifIfNeeded()
                                    ReminderScheduler.sendTestDailyVerse(context)
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Tes Ayat", fontSize = 12.sp) }
                            OutlinedButton(
                                onClick = {
                                    requestNotifIfNeeded()
                                    ReminderScheduler.sendTestAngelus(context)
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Tes Angelus", fontSize = 12.sp) }
                        }
                    }
                }
            }

            // Offline Cache & Cloud Sync
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Penyimpanan Luring (Offline)", fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(
                            "${stats.books} Kitab · ${stats.verses} Ayat · ${stats.readings} Bacaan · ${stats.prayers} Doa · ${stats.magisterium} Magisterium · ${stats.hymns} Lagu",
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(prefs.lastSyncLabel, fontFamily = InterFontFamily, fontSize = 12.sp, color = extra.activeAccent)
                        Button(
                            onClick = { viewModel.syncCloud(silent = false) },
                            enabled = !isSyncing,
                            colors = ButtonDefaults.buttonColors(containerColor = extra.activeAccent, contentColor = extra.onActiveAccent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (isSyncing) "Menyinkronkan..." else "Sinkronkan dari Cloud Sekarang")
                        }
                    }
                }
            }

            // Sign Out
            item {
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (viewModel.isPreviewAdmin && !viewModel.isCloudAdmin) "Keluar dari Mode Pratinjau" else "Keluar dari Akun Google")
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontFamily = InterFontFamily, fontSize = 13.5.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
fun FavoritSayaScreen(
    viewModel: MainViewModel,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val extra = LocalSanctuaryColors.current
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader("Favorit Saya", "${favorites.size} item tersimpan", onMenuClick = onOpenDrawer, onBackClick = onBack)
        if (favorites.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.BookmarkBorder, contentDescription = null, tint = extra.activeAccent, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Belum ada favorit tersimpan", fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("Ketuk ayat Alkitab, doa, lagu, atau dokumen Magisterium untuk menyimpannya.", fontFamily = InterFontFamily, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(favorites, key = { it.id }) { fav ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, extra.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${fav.targetType} · ${fav.citation}", fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = extra.activeAccent, modifier = Modifier.weight(1f))
                                Row {
                                    IconButton(onClick = { shareText(context, fav.citation, "${fav.citation}\n\n${fav.snippet}") }) {
                                        Icon(Icons.Rounded.Share, contentDescription = "Bagikan", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { viewModel.toggleFavorite(fav.targetType, fav.targetId, fav.citation, fav.snippet) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            Text(fav.snippet, fontFamily = LiterataFontFamily, fontSize = 15.sp, lineHeight = 23.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StaticInfoScreen(
    title: String,
    subtitle: String,
    body: String,
    details: String,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    val extra = LocalSanctuaryColors.current
    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(title, subtitle, onMenuClick = onOpenDrawer, onBackClick = onBack)
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = extra.liturgical.heroFill,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text(title, fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = extra.liturgical.heroInk)
                    Spacer(Modifier.height(6.dp))
                    Text("Bibel Katolik Hata Batak Toba", fontFamily = InterFontFamily, fontSize = 13.sp, color = extra.liturgical.heroInkMuted)
                }
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, extra.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(body, fontFamily = LiterataFontFamily, fontSize = 15.5.sp, lineHeight = 26.sp)
                    if (details.isNotBlank()) {
                        HorizontalDivider(color = extra.border)
                        Text(details, fontFamily = InterFontFamily, fontSize = 13.sp, color = extra.activeAccent)
                    }
                }
            }
        }
    }
}
