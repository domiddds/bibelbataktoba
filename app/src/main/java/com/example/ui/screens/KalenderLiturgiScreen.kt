package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AppLanguage
import com.example.data.LiturgicalCalendarEngine
import com.example.data.LiturgicalDayInfo
import com.example.data.pickLocalized
import com.example.data.local.DailyReadingEntity
import com.example.ui.MainViewModel
import com.example.ui.components.shareText
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiterataFontFamily
import com.example.ui.theme.LocalSanctuaryColors
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.liturgicalPaletteFor
import kotlinx.coroutines.launch
import java.util.Calendar

private data class KalenderReadingItem(
    val title: String,
    val reference: String,
    val preview: String,
    val fullBody: String,
    val hasAudio: Boolean
)

fun feastDrawableResFor(artKey: String): Int = when (artKey.uppercase()) {
    "MARTYR" -> R.drawable.img_feast_martyr
    "NATIVITY" -> R.drawable.img_feast_nativity
    else -> R.drawable.img_feast_saint_default
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KalenderLiturgiScreen(
    viewModel: MainViewModel,
    nestedScrollConnection: NestedScrollConnection,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onGoBeranda: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val extra = LocalSanctuaryColors.current
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val selectedDay by viewModel.selectedDate.collectAsStateWithLifecycle()
    val allReadings by viewModel.allReadings.collectAsStateWithLifecycle()
    val saints by viewModel.saints.collectAsStateWithLifecycle()
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()

    val todayInfo = remember { LiturgicalCalendarEngine.todayInfo() }
    var viewYear by remember(selectedDay.year) { mutableIntStateOf(selectedDay.year) }
    var viewMonth by remember(selectedDay.month) { mutableIntStateOf(selectedDay.month) }
    var showMonthPicker by remember { mutableStateOf(false) }
    var showExplanation by remember { mutableStateOf(false) }
    var activeReading by remember { mutableStateOf<KalenderReadingItem?>(null) }

    val monthNames = remember {
        listOf(
            "", "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
        )
    }

    // Build scrollable date strip across the selected month + 7 days buffer on each side
    val daysInMonth = remember(viewYear, viewMonth) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, viewYear)
            set(Calendar.MONTH, viewMonth - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }.getActualMaximum(Calendar.DAY_OF_MONTH)
    }
    val dateStrip = remember(viewYear, viewMonth, daysInMonth) {
        (1..daysInMonth).map { d -> LiturgicalCalendarEngine.infoFor(viewYear, viewMonth, d) }
    }
    val stripState = rememberLazyListState()

    LaunchedEffect(selectedDay.dateKey, viewYear, viewMonth) {
        val idx = dateStrip.indexOfFirst { it.dateKey == selectedDay.dateKey }
        if (idx >= 0) {
            stripState.animateScrollToItem((idx - 2).coerceAtLeast(0))
        }
    }

    val dayReading: DailyReadingEntity? = remember(allReadings, selectedDay.dateKey) {
        allReadings.firstOrNull { it.dateKey == selectedDay.dateKey }
    }
    val daySaint = remember(saints, selectedDay.month, selectedDay.day) {
        saints.firstOrNull { it.month == selectedDay.month && it.day == selectedDay.day }
    }

    val activeColorCode = dayReading?.color ?: selectedDay.colorCode
    val selPal = remember(activeColorCode) { liturgicalPaletteFor(activeColorCode) }
    val feastTitle = if (dayReading != null) {
        pickLocalized(prefs.language, dayReading.titleBt, dayReading.titleId, dayReading.titleEn, dayReading.titleLa)
    } else {
        selectedDay.defaultTitleId
    }
    val colorLabel = when (prefs.language) {
        AppLanguage.BATAK_TOBA -> selPal.labelBt
        AppLanguage.ENGLISH -> selPal.labelEn
        AppLanguage.LATIN -> selPal.labelLa
        else -> selPal.labelId
    }

    // Build daily reading items matching screenshot 2 (Bacaan I, Mazmur Tanggapan, Bait Pengantar Injil, optional Bacaan II, Bacaan Injil)
    val readingItems = remember(dayReading, selectedDay) {
        val r = dayReading
        val acclamation = if (selectedDay.seasonNameId.contains("Prapaskah", ignoreCase = true)) {
            "S: Terpujilah Kristus Tuhan, Raja mulia dan kekal.\nU: Terpujilah Kristus Tuhan, Raja mulia dan kekal."
        } else {
            "S: Alleluya.\nU: Alleluya...."
        }
        if (r != null) {
            buildList {
                if (r.firstRef.isNotBlank()) {
                    add(KalenderReadingItem("Bacaan I", r.firstRef, r.firstText.lines().firstOrNull().orEmpty(), r.firstText, true))
                }
                if (r.psalmRef.isNotBlank()) {
                    add(KalenderReadingItem("Mazmur Tanggapan", r.psalmRef, r.psalmText.lines().firstOrNull().orEmpty(), r.psalmText, false))
                }
                add(KalenderReadingItem("Bait Pengantar Injil", "", acclamation, acclamation, false))
                if (r.secondRef.isNotBlank()) {
                    add(KalenderReadingItem("Bacaan II", r.secondRef, r.secondText.lines().firstOrNull().orEmpty(), r.secondText, true))
                }
                if (r.gospelRef.isNotBlank()) {
                    add(KalenderReadingItem("Bacaan Injil", r.gospelRef, r.gospelText.lines().firstOrNull().orEmpty(), r.gospelText, true))
                }
            }
        } else {
            listOf(
                KalenderReadingItem(
                    "Bacaan Harian",
                    "Tahun ${selectedDay.sundayCycle} · Siklus ${selectedDay.weekdayCycle}",
                    "Bacaan tanggal ${selectedDay.formattedDateShort} belum diimpor dari Google Sheets. Admin dapat menambahkannya di Admin Studio.",
                    "Silakan buka Admin Studio → Impor CSV Google Sheets untuk menambahkan bacaan lengkap tanggal ${selectedDay.formattedDateId}.",
                    false
                ),
                KalenderReadingItem("Bait Pengantar Injil", "", acclamation, acclamation, false)
            )
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(nestedScrollConnection)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header row matching screenshot 1: "Kalender Liturgi" + share icon
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 8.dp, top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Kalender Liturgi",
                    fontFamily = LoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Rounded.Menu, contentDescription = "Buka menu", tint = MaterialTheme.colorScheme.onBackground)
                    }
                    IconButton(
                        onClick = {
                            val summary = buildString {
                                append("$feastTitle\n${selectedDay.formattedDateId}\nWarna liturgi $colorLabel")
                                readingItems.filter { it.reference.isNotBlank() }.forEach {
                                    append("\n- ${it.title}: ${it.reference}")
                                }
                            }
                            shareText(context, feastTitle, summary)
                        },
                        modifier = Modifier.testTag("kalender_share_button")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = "Bagikan kalender liturgi", tint = MaterialTheme.colorScheme.onBackground)
                    }
                }
            }
        }

        // Month picker + "Hari ini" pill row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showMonthPicker = true }
                        .padding(horizontal = 4.dp, vertical = 8.dp)
                        .testTag("kalender_month_picker")
                ) {
                    Text(
                        text = "${monthNames[viewMonth]} $viewYear",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Pilih bulan", tint = MaterialTheme.colorScheme.onBackground)
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            viewYear = todayInfo.year
                            viewMonth = todayInfo.month
                            viewModel.selectToday()
                            scope.launch {
                                val i = (todayInfo.day - 3).coerceAtLeast(0)
                                stripState.animateScrollToItem(i)
                            }
                        }
                        .testTag("kalender_hari_ini_button")
                ) {
                    Text(
                        text = "Hari ini",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.background,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                    )
                }
            }
        }

        // Horizontally scrollable date strip with liturgical color dots
        item {
            LazyRow(
                state = stripState,
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("kalender_date_strip")
            ) {
                itemsIndexed(dateStrip, key = { _, item -> item.dateKey }) { _, info ->
                    val pal = liturgicalPaletteFor(info.colorCode)
                    val isSelected = info.dateKey == selectedDay.dateKey
                    val isToday = info.dateKey == todayInfo.dateKey
                    DateStripItem(
                        info = info,
                        liturgicalFill = pal.heroFill,
                        liturgicalInk = pal.heroInk,
                        dotColor = if (isSelected) pal.heroAccentDot else pal.calendarDot,
                        todayBorderColor = extra.activeAccent,
                        isSelected = isSelected,
                        isToday = isToday,
                        onClick = { viewModel.selectCalendarDate(info.year, info.month, info.day) }
                    )
                }
            }
        }

        // Hero Liturgical Card with dynamic daily color + "Mulai baca | Dengarkan" bottom bar
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = selPal.heroFill,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .testTag("kalender_hero_card")
            ) {
                Column {
                    Column(modifier = Modifier.padding(start = 22.dp, end = 22.dp, top = 20.dp, bottom = 18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(selPal.heroAccentDot)
                            )
                            Spacer(Modifier.width(9.dp))
                            Text(
                                text = "KALENDER LITURGI",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                letterSpacing = 1.sp,
                                color = selPal.heroInkMuted
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = feastTitle,
                            fontFamily = LoraFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            lineHeight = 32.sp,
                            color = selPal.heroInk
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = selectedDay.formattedDateId,
                            fontFamily = InterFontFamily,
                            fontSize = 15.sp,
                            color = selPal.heroInk
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Palette,
                                contentDescription = "Warna liturgi",
                                tint = selPal.heroAccentDot,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = "Warna liturgi $colorLabel",
                                fontFamily = InterFontFamily,
                                fontSize = 14.sp,
                                color = selPal.heroInkMuted
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Lihat keterangan",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            textDecoration = TextDecoration.Underline,
                            color = selPal.heroInk,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { showExplanation = true }
                                .wrapContentHeight(Alignment.CenterVertically)
                        )
                    }

                    HorizontalDivider(color = selPal.heroInk.copy(alpha = 0.22f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable { activeReading = readingItems.firstOrNull() }
                                .testTag("kalender_mulai_baca"),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = selPal.heroInk, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Mulai baca", fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = selPal.heroInk)
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(28.dp)
                                .background(selPal.heroInk.copy(alpha = 0.22f))
                        )

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable {
                                    if (dayReading != null) {
                                        viewModel.playDailyReading(dayReading)
                                    } else {
                                        viewModel.showMessage("Bacaan audio belum tersedia untuk tanggal ini.")
                                    }
                                }
                                .testTag("kalender_dengarkan"),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (ttsState.isPlaying) Icons.Rounded.Stop else Icons.Rounded.Headphones,
                                contentDescription = null,
                                tint = selPal.heroInk,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (ttsState.isPlaying) "Hentikan" else "Dengarkan",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = selPal.heroInk
                            )
                        }
                    }
                }
            }
        }

        // Section Heading: Bacaan
        item {
            Text(
                text = "Bacaan",
                fontFamily = LoraFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 2.dp)
            )
        }

        // Individual Reading Cards matching Screenshot 2
        itemsIndexed(readingItems, key = { idx, item -> "${item.title}_$idx" }) { _, item ->
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, extra.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .clickable { activeReading = item }
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (item.reference.isNotBlank()) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = item.reference,
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Baca selengkapnya",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    if (item.preview.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = item.preview,
                            fontFamily = LiterataFontFamily,
                            fontSize = 15.sp,
                            lineHeight = 23.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (item.hasAudio) {
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Headphones,
                                contentDescription = null,
                                tint = extra.activeAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "TERSEDIA VERSI AUDIO",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 0.8.sp,
                                color = extra.activeAccent
                            )
                        }
                    }
                }
            }
        }
    }

    // Month Picker Dialog
    if (showMonthPicker) {
        AlertDialog(
            onDismissRequest = { showMonthPicker = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Pilih Bulan & Tahun", fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { viewYear-- }) { Icon(Icons.Rounded.ChevronLeft, contentDescription = "Tahun sebelumnya") }
                        Text("$viewYear", fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        IconButton(onClick = { viewYear++ }) { Icon(Icons.Rounded.ChevronRight, contentDescription = "Tahun berikutnya") }
                    }
                    (1..12).chunked(3).forEach { rowMonths ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            rowMonths.forEach { m ->
                                val selected = m == viewMonth
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) extra.activeAccent else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .clickable {
                                            viewMonth = m
                                            viewModel.selectCalendarDate(viewYear, m, 1)
                                            showMonthPicker = false
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            monthNames[m].take(3),
                                            fontFamily = InterFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            color = if (selected) extra.onActiveAccent else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMonthPicker = false }) { Text("Tutup") }
            }
        )
    }

    // Liturgical Explanation Sheet
    if (showExplanation) {
        ModalBottomSheet(
            onDismissRequest = { showExplanation = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .padding(bottom = 28.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Image(
                        painter = painterResource(feastDrawableResFor(selectedDay.feastArtKey)),
                        contentDescription = feastTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(62.dp).clip(RoundedCornerShape(14.dp))
                    )
                    Column {
                        Text(selectedDay.rank, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = extra.activeAccent)
                        Text(feastTitle, fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = dayReading?.explanation?.ifBlank { selectedDay.explanation } ?: selectedDay.explanation,
                    fontFamily = LiterataFontFamily,
                    fontSize = 15.sp,
                    lineHeight = 24.sp
                )
                if (daySaint != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(daySaint.nameId, fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = extra.activeAccent)
                    Spacer(Modifier.height(4.dp))
                    Text(daySaint.bioId, fontFamily = InterFontFamily, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { showExplanation = false; onGoBeranda() },
                    colors = ButtonDefaults.buttonColors(containerColor = extra.activeAccent, contentColor = extra.onActiveAccent),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Lihat di Beranda")
                }
            }
        }
    }

    // Reading Full-Text Modal
    activeReading?.let { item ->
        ModalBottomSheet(
            onDismissRequest = { activeReading = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(item.title, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = extra.activeAccent)
                if (item.reference.isNotBlank()) {
                    Text(item.reference, fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 23.sp)
                }
                Spacer(Modifier.height(12.dp))
                Text(item.fullBody, fontFamily = LiterataFontFamily, fontSize = 16.sp, lineHeight = 27.sp)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { shareText(context, "${item.title} · ${item.reference}", item.fullBody) },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Bagikan")
                    }
                    if (item.hasAudio && dayReading != null) {
                        Button(
                            onClick = { viewModel.playDailyReading(dayReading) },
                            colors = ButtonDefaults.buttonColors(containerColor = extra.activeAccent, contentColor = extra.onActiveAccent),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Headphones, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Dengarkan")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DateStripItem(
    info: LiturgicalDayInfo,
    liturgicalFill: androidx.compose.ui.graphics.Color,
    liturgicalInk: androidx.compose.ui.graphics.Color,
    dotColor: androidx.compose.ui.graphics.Color,
    todayBorderColor: androidx.compose.ui.graphics.Color,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .width(50.dp)
            .height(74.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) liturgicalFill else androidx.compose.ui.graphics.Color.Transparent)
            .then(
                if (!isSelected && isToday) {
                    Modifier.border(1.5.dp, todayBorderColor.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                } else Modifier
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = info.shortDayId,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = if (isSelected) liturgicalInk.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${info.day}",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = when {
                isSelected -> liturgicalInk
                isToday -> todayBorderColor
                else -> MaterialTheme.colorScheme.onBackground
            }
        )
        Spacer(Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
    }
}
