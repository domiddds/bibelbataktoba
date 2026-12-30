package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LiturgicalCalendarEngine
import com.example.data.pickLocalized
import com.example.ui.AppRoute
import com.example.ui.MainViewModel
import com.example.ui.components.LanguagePillBar
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.shareText
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiterataFontFamily
import com.example.ui.theme.LocalSanctuaryColors
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.liturgicalPaletteFor
import java.util.Calendar

@Composable
fun PerayaanIbadahHubScreen(
    viewModel: MainViewModel,
    nestedScrollConnection: NestedScrollConnection,
    onOpenDrawer: () -> Unit,
    onNavigate: (AppRoute) -> Unit
) {
    val extra = LocalSanctuaryColors.current
    val day = viewModel.selectedDate.collectAsStateWithLifecycle().value

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(
            title = "Perayaan Ibadah",
            subtitle = "${day.seasonNameId} · Tahun ${day.sundayCycle} / ${day.weekdayCycle}",
            onMenuClick = onOpenDrawer
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(nestedScrollConnection),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                WorshipTile("Kalender Liturgi", "Warna liturgi harian, Tahun A–B–C & I–II, Santo/Santa", Icons.Rounded.CalendarMonth) {
                    onNavigate(AppRoute.KalenderLiturgi)
                }
            }
            item {
                Text(
                    "Ibadat & Doa",
                    fontFamily = LoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = extra.activeAccent,
                    modifier = Modifier.padding(top = 8.dp, start = 4.dp)
                )
            }
            item {
                WorshipTile("Kumpulan Doa", if (day.isEasterSeason) "Regina Caeli, Bapa Kami & doa harian" else "Angelus, Bapa Kami & doa harian Batak Toba", Icons.Rounded.VolunteerActivism) {
                    onNavigate(AppRoute.KumpulanDoa)
                }
            }
            item {
                WorshipTile("Doa Rosario", "Peristiwa Gembira, Sedih, Mulia & Terang dengan penghitung", Icons.Rounded.Grain) {
                    onNavigate(AppRoute.DoaRosario)
                }
            }
            item {
                WorshipTile("Doa Novena", "Pelacak doa 9 hari dan renungan", Icons.Rounded.SelfImprovement) {
                    onNavigate(AppRoute.DoaNovena)
                }
            }
            item {
                WorshipTile("Tata Perayaan Ekaristi", "Panduan langkah Misa lengkap dengan sikap tubuh", Icons.Rounded.Church) {
                    onNavigate(AppRoute.WorshipGuide("EUKARISTI"))
                }
            }
            item {
                WorshipTile("Tata Perayaan Liturgi Sabda", "Panduan ibadat Sabda tanpa imam", Icons.Rounded.SpeakerNotes) {
                    onNavigate(AppRoute.WorshipGuide("LITURGI_SABDA"))
                }
            }
            item {
                WorshipTile("Teks Misa", "Gloria, Sanctus, Agnus Dei dalam 4 bahasa", Icons.Rounded.Article) {
                    onNavigate(AppRoute.WorshipGuide("TEKS_MISA"))
                }
            }
            item {
                Text(
                    "Buku Lagu Liturgi",
                    fontFamily = LoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = extra.activeAccent,
                    modifier = Modifier.padding(top = 8.dp, start = 4.dp)
                )
            }
            item {
                WorshipTile("Puji Syukur · Madah Bakti · BETK", "Cari nomor lagu dan lirik liturgi secara luring", Icons.Rounded.QueueMusic) {
                    onNavigate(AppRoute.BukuLagu("BETK"))
                }
            }
        }
    }
}

@Composable
private fun WorshipTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val extra = LocalSanctuaryColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extra.border),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(extra.activeAccent.copy(alpha = 0.14f))
            ) {
                Icon(icon, contentDescription = title, tint = extra.activeAccent, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, fontFamily = InterFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun KalenderLiturgiScreen(
    viewModel: MainViewModel,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onGoBeranda: () -> Unit
) {
    val extra = LocalSanctuaryColors.current
    val selectedDay by viewModel.selectedDate.collectAsStateWithLifecycle()
    val saints by viewModel.saints.collectAsStateWithLifecycle()
    var viewYear by remember { mutableIntStateOf(selectedDay.year) }
    var viewMonth by remember { mutableIntStateOf(selectedDay.month) }

    val daysInMonth = remember(viewYear, viewMonth) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, viewYear)
            set(Calendar.MONTH, viewMonth - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }.getActualMaximum(Calendar.DAY_OF_MONTH)
    }
    val monthNames = listOf("", "Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli", "Agustus", "September", "Oktober", "November", "Desember")
    val dayInfos = remember(viewYear, viewMonth, daysInMonth) {
        (1..daysInMonth).map { d -> LiturgicalCalendarEngine.infoFor(viewYear, viewMonth, d) }
    }
    val monthSaint = saints.firstOrNull { it.month == selectedDay.month && it.day == selectedDay.day }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(
            title = "Kalender Liturgi",
            subtitle = "Siklus Minggu ${selectedDay.sundayCycle} · Harian ${selectedDay.weekdayCycle}",
            onMenuClick = onOpenDrawer,
            onBackClick = onBack
        )

        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = {
                    if (viewMonth == 1) { viewMonth = 12; viewYear-- } else viewMonth--
                }) { Icon(Icons.Rounded.ChevronLeft, contentDescription = "Bulan sebelumnya") }
                Text(
                    "${monthNames[viewMonth]} $viewYear",
                    fontFamily = LoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                IconButton(onClick = {
                    if (viewMonth == 12) { viewMonth = 1; viewYear++ } else viewMonth++
                }) { Icon(Icons.Rounded.ChevronRight, contentDescription = "Bulan berikutnya") }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.height(270.dp)
            ) {
                items(dayInfos, key = { it.dateKey }) { info ->
                    val pal = liturgicalPaletteFor(info.colorCode)
                    val isSel = info.dateKey == selectedDay.dateKey
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSel) pal.heroFill else MaterialTheme.colorScheme.surface)
                            .clickable { viewModel.selectCalendarDate(info.year, info.month, info.day) }
                            .padding(vertical = 6.dp)
                    ) {
                        Text(
                            text = "${info.day}",
                            fontFamily = InterFontFamily,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp,
                            color = if (isSel) pal.heroInk else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (isSel) pal.heroAccentDot else pal.calendarDot)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            val selPal = liturgicalPaletteFor(selectedDay.colorCode)
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = selPal.heroFill,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        "${selectedDay.formattedDateId} · Warna ${selPal.labelId}",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = selPal.heroInkMuted
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        selectedDay.defaultTitleId,
                        fontFamily = LoraFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = selPal.heroInk
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        selectedDay.explanation,
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        color = selPal.heroInkMuted
                    )
                    if (monthSaint != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Peringatan: ${monthSaint.nameId}",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = selPal.heroInk
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onGoBeranda,
                        colors = ButtonDefaults.buttonColors(containerColor = selPal.heroInk, contentColor = selPal.heroFill),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Terapkan Warna & Lihat di Beranda")
                    }
                }
            }
        }
    }
}

@Composable
fun PrayerCollectionScreen(
    title: String,
    prayerTypeFilter: String,
    viewModel: MainViewModel,
    nestedScrollConnection: NestedScrollConnection,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val extra = LocalSanctuaryColors.current
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val allPrayers by viewModel.prayers.collectAsStateWithLifecycle()
    var rosaryBeadCount by remember { mutableIntStateOf(0) }
    var novenaDay by remember { mutableIntStateOf(1) }

    val itemsList = remember(allPrayers, prayerTypeFilter) {
        when (prayerTypeFilter) {
            "KUMPULAN_DOA" -> allPrayers.filter { it.prayerType in listOf("ANGELUS", "REGINA_CAELI", "KUMPULAN_DOA") }
            else -> allPrayers.filter { it.prayerType == prayerTypeFilter }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(
            title = title,
            subtitle = prefs.language.displayName,
            onMenuClick = onOpenDrawer,
            onBackClick = onBack
        )
        LanguagePillBar(
            selected = prefs.language,
            onSelect = viewModel::setLanguage,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(nestedScrollConnection),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (prayerTypeFilter == "ROSARY") {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = extra.liturgical.heroFill,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Penghitung Salam Maria", fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = extra.liturgical.heroInkMuted)
                            Text(
                                "$rosaryBeadCount / 50",
                                fontFamily = LoraFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 36.sp,
                                color = extra.liturgical.heroInk
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedButton(onClick = {
                                    rosaryBeadCount = 0
                                    viewModel.saveProgress("ROSARY", "daily", 0, 50)
                                }) { Text("Ulang", color = extra.liturgical.heroInk) }
                                Button(
                                    onClick = {
                                        rosaryBeadCount = (rosaryBeadCount + 1).coerceAtMost(50)
                                        viewModel.saveProgress("ROSARY", "daily", rosaryBeadCount, 50)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = extra.liturgical.heroInk, contentColor = extra.liturgical.heroFill),
                                    modifier = Modifier.testTag("rosary_increment_button")
                                ) { Text("+1 Salam Maria") }
                            }
                        }
                    }
                }
            }
            if (prayerTypeFilter == "NOVENA") {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = extra.liturgical.heroFill,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Pelacak Doa 9 Hari", fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = extra.liturgical.heroInkMuted)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                (1..9).forEach { d ->
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(if (d <= novenaDay) extra.liturgical.heroInk else extra.liturgical.heroInk.copy(alpha = 0.14f))
                                            .clickable {
                                                novenaDay = d
                                                viewModel.saveProgress("NOVENA", "default", d, 9)
                                            }
                                    ) {
                                        Text(
                                            "$d",
                                            color = if (d <= novenaDay) extra.liturgical.heroFill else extra.liturgical.heroInk,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            items(itemsList, key = { it.id }) { prayer ->
                val pTitle = pickLocalized(prefs.language, prayer.titleBt, prayer.titleId, prayer.titleEn, prayer.titleLa)
                val pBody = pickLocalized(prefs.language, prayer.bodyBt, prayer.bodyId, prayer.bodyEn, prayer.bodyLa)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                if (prayer.timeHint.isNotBlank()) {
                                    Text(prayer.timeHint, fontFamily = InterFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = extra.activeAccent)
                                }
                                Text(pTitle, fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Row {
                                IconButton(onClick = { viewModel.toggleFavorite("PRAYER", prayer.id, pTitle, pBody.take(200)) }) {
                                    Icon(Icons.Rounded.BookmarkBorder, contentDescription = "Simpan doa", tint = extra.activeAccent)
                                }
                                IconButton(onClick = { shareText(context, pTitle, "$pTitle\n\n$pBody") }) {
                                    Icon(Icons.Rounded.Share, contentDescription = "Bagikan doa", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(pBody, fontFamily = LiterataFontFamily, fontSize = 15.5.sp, lineHeight = 26.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
fun WorshipGuideScreen(
    guideType: String,
    viewModel: MainViewModel,
    nestedScrollConnection: NestedScrollConnection,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    val extra = LocalSanctuaryColors.current
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val steps by remember(guideType) {
        viewModel.observeWorshipSteps(guideType)
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    val title = when (guideType) {
        "EUKARISTI" -> "Tata Perayaan Ekaristi"
        "LITURGI_SABDA" -> "Tata Perayaan Liturgi Sabda"
        else -> "Teks Misa"
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(title = title, subtitle = prefs.language.displayName, onMenuClick = onOpenDrawer, onBackClick = onBack)
        LanguagePillBar(
            selected = prefs.language,
            onSelect = viewModel::setLanguage,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(nestedScrollConnection),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(steps, key = { it.id }) { step ->
                val stTitle = pickLocalized(prefs.language, step.titleBt, step.titleId, step.titleEn, step.titleLa)
                val stBody = pickLocalized(prefs.language, step.bodyBt, step.bodyId, step.bodyEn, step.bodyLa)
                val postureLabel = when (step.posture) {
                    "STAND" -> "Berdiri"
                    "SIT" -> "Duduk"
                    "KNEEL" -> "Berlutut"
                    else -> ""
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(step.part, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = extra.activeAccent)
                            if (postureLabel.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = extra.activeAccent.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        postureLabel,
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                        color = extra.activeAccent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(stTitle, fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(Modifier.height(8.dp))
                        Text(stBody, fontFamily = LiterataFontFamily, fontSize = 15.5.sp, lineHeight = 26.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}
