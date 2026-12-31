package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CalendariumRomanumData
import com.example.data.RomanCalendarDayEntry
import com.example.data.pickLocalized
import com.example.ui.MainViewModel
import com.example.ui.components.HorizontalScrollWithArrows
import com.example.ui.components.LiturgicalIcons
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiterataFontFamily
import com.example.ui.theme.LocalSanctuaryColors
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.liturgicalPaletteFor

import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import com.example.data.AppLanguage
import com.example.ui.AppStrings
import kotlinx.coroutines.launch

private enum class ArtiWarnaTab {
    WARNA,
    TAHUN,
    SIKLUS,
    SANTO;

    companion object {
        fun fromKey(key: String): ArtiWarnaTab = entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: WARNA
    }
}

@Composable
fun ArtiWarnaLiturgiScreen(
    initialTabKey: String = "WARNA",
    viewModel: MainViewModel,
    nestedScrollConnection: NestedScrollConnection,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    val extra = LocalSanctuaryColors.current
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val customSaints by viewModel.saints.collectAsStateWithLifecycle()

    var activeTab by remember(initialTabKey) { mutableStateOf(ArtiWarnaTab.fromKey(initialTabKey)) }
    var selectedMonth by remember { mutableIntStateOf(0) } // 0 = all months
    var searchQuery by remember { mutableStateOf("") }

    // Merge base full-year Calendarium Romanum entries with any custom Firestore saint records
    val mergedSaints = remember(customSaints, prefs.language) {
        val byKey = LinkedHashMap<String, RomanCalendarDayEntry>()
        CalendariumRomanumData.fullYearSaints.forEach { e ->
            byKey["${e.month}-${e.day}"] = e
        }
        customSaints.forEach { s ->
            val key = "${s.month}-${s.day}"
            val name = pickLocalized(prefs.language, s.nameBt, s.nameId, s.nameEn, s.nameLa)
            val bio = pickLocalized(prefs.language, s.bioBt, s.bioId, s.bioEn, s.bioLa)
            if (name.isNotBlank()) {
                byKey[key] = RomanCalendarDayEntry(
                    month = s.month,
                    day = s.day,
                    name = name,
                    rank = s.rank.ifBlank { "Peringatan" },
                    colorCode = s.color.ifBlank { "PUTIH" },
                    note = bio.take(120)
                )
            }
        }
        byKey.values.sortedWith(compareBy({ it.month }, { it.day }))
    }

    val filteredSaints = remember(mergedSaints, selectedMonth, searchQuery) {
        val q = searchQuery.trim().lowercase()
        mergedSaints.filter { entry ->
            val monthMatch = selectedMonth == 0 || entry.month == selectedMonth
            val queryMatch = q.isBlank() ||
                entry.name.lowercase().contains(q) ||
                entry.rank.lowercase().contains(q) ||
                CalendariumRomanumData.monthNames[entry.month].lowercase().contains(q) ||
                "${entry.day}".contains(q)
            monthMatch && queryMatch
        }
    }

    val showIdSub = prefs.language == AppLanguage.LATIN && prefs.latinIncludeIndonesian

    val topTabsState = rememberLazyListState()
    val monthStripState = rememberLazyListState()
    val pagerScope = rememberCoroutineScope()
    val monthPagerState = rememberPagerState(
        initialPage = selectedMonth.coerceIn(0, 12),
        pageCount = { 13 }
    )
    var pendingMonthPage by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(monthPagerState) {
        snapshotFlow { monthPagerState.settledPage }
            .collect { settled ->
                val pending = pendingMonthPage
                if (pending != null) {
                    if (settled == pending) pendingMonthPage = null
                    return@collect
                }
                if (settled != selectedMonth) {
                    selectedMonth = settled
                }
            }
    }

    fun selectSaintMonth(month: Int) {
        val clamped = month.coerceIn(0, 12)
        selectedMonth = clamped
        pendingMonthPage = clamped
        pagerScope.launch {
            monthPagerState.animateScrollToPage(clamped)
            pendingMonthPage = null
        }
    }

    LaunchedEffect(selectedMonth) {
        monthStripState.animateScrollToItem(selectedMonth.coerceIn(0, 12))
    }

    val tabTitle = when (activeTab) {
        ArtiWarnaTab.WARNA -> AppStrings.liturgicalColorsTitle(prefs.language)
        ArtiWarnaTab.TAHUN -> AppStrings.liturgicalYearTitle(prefs.language)
        ArtiWarnaTab.SIKLUS -> AppStrings.liturgicalCycleTitle(prefs.language)
        ArtiWarnaTab.SANTO -> AppStrings.saintsCelebrationTitle(prefs.language)
    }
    val tabTitleId = when (activeTab) {
        ArtiWarnaTab.WARNA -> "Warna Liturgi"
        ArtiWarnaTab.TAHUN -> "Tahun Liturgi"
        ArtiWarnaTab.SIKLUS -> "Siklus Liturgi"
        ArtiWarnaTab.SANTO -> "Perayaan Orang Kudus"
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(
            title = tabTitle,
            latinSubTitle = if (showIdSub) tabTitleId else null,
            onMenuClick = onOpenDrawer
        )

        // Section Tabs with soft left/right triangular scroll arrows and consistent icons
        HorizontalScrollWithArrows(
            listState = topTabsState,
            modifier = Modifier.fillMaxWidth()
        ) {
            LazyRow(
                state = topTabsState,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ArtiWarnaTab.entries) { tab ->
                    val label = when (tab) {
                        ArtiWarnaTab.WARNA -> AppStrings.liturgicalColorsTitle(prefs.language)
                        ArtiWarnaTab.TAHUN -> AppStrings.liturgicalYearTitle(prefs.language)
                        ArtiWarnaTab.SIKLUS -> AppStrings.liturgicalCycleTitle(prefs.language)
                        ArtiWarnaTab.SANTO -> AppStrings.saintsCelebrationTitle(prefs.language)
                    }
                    val icon = when (tab) {
                        ArtiWarnaTab.WARNA -> Icons.Rounded.Palette
                        ArtiWarnaTab.TAHUN -> Icons.Rounded.EventRepeat
                        ArtiWarnaTab.SIKLUS -> LiturgicalIcons.LiturgicalCycle
                        ArtiWarnaTab.SANTO -> Icons.Rounded.AutoAwesome
                    }
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        leadingIcon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                label,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp
                            )
                        },
                        modifier = Modifier.testTag("arti_warna_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(nestedScrollConnection),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (activeTab) {
                ArtiWarnaTab.WARNA -> {
                    item {
                        Text(
                            "Makna Warna Liturgi Gereja Katolik",
                            fontFamily = LoraFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = extra.activeAccent,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                        Text(
                            "Warna busana liturgi membantu umat menghayati suasana batin setiap Hari Minggu, hari biasa, masa liturgi, dan perayaan para kudus.",
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                        )
                    }
                    items(CalendariumRomanumData.colorGuides, key = { it.code }) { guide ->
                        val swatchColor = Color(guide.hexColor)
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extra.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(swatchColor)
                                            .border(1.5.dp, extra.border, CircleShape)
                                    )
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = guide.nameId,
                                            fontFamily = LoraFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Batak: ${guide.nameBt} · Latin: ${guide.nameLa}",
                                            fontFamily = InterFontFamily,
                                            fontSize = 11.5.sp,
                                            color = extra.activeAccent
                                        )
                                    }
                                }
                                Text(
                                    text = guide.meaning,
                                    fontFamily = LiterataFontFamily,
                                    fontSize = 14.5.sp,
                                    lineHeight = 22.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                HorizontalDivider(color = extra.border.copy(alpha = 0.7f))
                                InfoBlock("Hari Minggu:", guide.sundayUsage)
                                InfoBlock("Hari Biasa & Perayaan:", guide.weekdayAndFeastUsage)
                                if (guide.note.isNotBlank()) {
                                    Text(
                                        text = "Catatan: ${guide.note}",
                                        fontFamily = InterFontFamily,
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                ArtiWarnaTab.TAHUN -> {
                    item {
                        Text(
                            "Masa-Masa dalam Tahun Liturgi",
                            fontFamily = LoraFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = extra.activeAccent,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                        Text(
                            "Tahun liturgi dimulai pada Hari Minggu Adven I (akhir November / awal Desember), bukan 1 Januari.",
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                        )
                    }
                    items(CalendariumRomanumData.seasonGuides, key = { it.season }) { season ->
                        val pal = liturgicalPaletteFor(season.colorCode)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extra.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(pal.heroFill)
                                        .border(1.dp, extra.border, CircleShape)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${season.season} · ${season.duration}",
                                        fontFamily = LoraFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.5.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = season.description,
                                        fontFamily = InterFontFamily,
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                ArtiWarnaTab.SIKLUS -> {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = LiturgicalIcons.LiturgicalCycle,
                                contentDescription = null,
                                tint = extra.activeAccent,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Siklus Bacaan A–B–C (Minggu) & I–II (Harian)",
                                fontFamily = LoraFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = extra.activeAccent
                            )
                        }
                        Text(
                            "Tahun liturgi dimulai pada Hari Minggu Adven I (akhir November / awal Desember), bukan 1 Januari.",
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                        )
                    }
                    items(CalendariumRomanumData.cycleGuides, key = { it.badge }) { cycle ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extra.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(extra.activeAccent.copy(alpha = 0.16f))
                                ) {
                                    Text(
                                        cycle.badge,
                                        fontFamily = LoraFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        color = extra.activeAccent
                                    )
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        cycle.title,
                                        fontFamily = LoraFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        "Fokus: ${cycle.focus}",
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = extra.activeAccent
                                    )
                                    Text(
                                        cycle.description,
                                        fontFamily = InterFontFamily,
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        "Contoh tahun: ${cycle.exampleYears}",
                                        fontFamily = InterFontFamily,
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            "Tingkatan Perayaan Liturgi",
                            fontFamily = LoraFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = extra.activeAccent,
                            modifier = Modifier.padding(top = 8.dp, start = 4.dp, end = 4.dp)
                        )
                    }
                    items(CalendariumRomanumData.rankGuides, key = { it.rank }) { rank ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extra.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        rank.rank,
                                        fontFamily = LoraFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        rank.latinName,
                                        fontFamily = InterFontFamily,
                                        fontSize = 11.5.sp,
                                        color = extra.activeAccent
                                    )
                                }
                                Text(
                                    rank.description,
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(top = 2.dp)
                                ) {
                                    SmallTag("Gloria: ${rank.gloria}")
                                    SmallTag("Kredo: ${rank.creed}")
                                    SmallTag(rank.readings)
                                }
                            }
                        }
                    }
                }

                ArtiWarnaTab.SANTO -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, extra.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            "Cari orang kudus atau tanggal...",
                                            fontFamily = InterFontFamily,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        singleLine = true,
                                        textStyle = TextStyle(fontFamily = InterFontFamily, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface),
                                        cursorBrush = SolidColor(extra.activeAccent),
                                        modifier = Modifier.fillMaxWidth().testTag("arti_warna_saint_search")
                                    )
                                }
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Hapus pencarian", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                    item {
                        HorizontalScrollWithArrows(
                            listState = monthStripState,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            LazyRow(
                                state = monthStripState,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                item {
                                    FilterChip(
                                        selected = selectedMonth == 0,
                                        onClick = { selectSaintMonth(0) },
                                        label = { Text("All", fontSize = 12.sp, maxLines = 1, softWrap = false) }
                                    )
                                }
                                items((1..12).toList()) { m ->
                                    FilterChip(
                                        selected = selectedMonth == m,
                                        onClick = { selectSaintMonth(m) },
                                        label = { Text(CalendariumRomanumData.monthShorts[m], fontSize = 12.sp, maxLines = 1, softWrap = false) }
                                    )
                                }
                            }
                        }
                    }
                    item {
                        HorizontalPager(
                            state = monthPagerState,
                            beyondViewportPageCount = 1,
                            pageSpacing = 14.dp,
                            verticalAlignment = Alignment.Top,
                            key = { pageMonth -> "saint_month_page_$pageMonth" },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("saints_month_pager")
                        ) { pageMonth ->
                            val q = searchQuery.trim().lowercase()
                            val pageSaints = remember(mergedSaints, pageMonth, q) {
                                mergedSaints.filter { entry ->
                                    val monthMatch = pageMonth == 0 || entry.month == pageMonth
                                    val queryMatch = q.isBlank() ||
                                        entry.name.lowercase().contains(q) ||
                                        entry.rank.lowercase().contains(q) ||
                                        CalendariumRomanumData.monthNames[entry.month].lowercase().contains(q) ||
                                        "${entry.day}".contains(q)
                                    monthMatch && queryMatch
                                }
                            }
                            val monthLabel = if (pageMonth == 0) "All Months (Jan–Dec)" else CalendariumRomanumData.monthNames[pageMonth]
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "$monthLabel · Swipe left/right to switch month",
                                    fontFamily = InterFontFamily,
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                                if (pageSaints.isEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, extra.border),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            "Tidak ada peringatan yang cocok dengan pencarian \"$searchQuery\".",
                                            fontFamily = InterFontFamily,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(18.dp)
                                        )
                                    }
                                } else {
                                    pageSaints.forEach { entry ->
                                        val pal = liturgicalPaletteFor(entry.colorCode)
                                        val entryRankLabel = AppStrings.liturgicalRankLabel(entry.rank, prefs.language)
                                        val entryColorLabel = AppStrings.liturgicalColorOnly(entry.colorCode, prefs.language)
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, extra.border),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center,
                                                    modifier = Modifier
                                                        .width(52.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(pal.heroFill)
                                                        .padding(vertical = 8.dp)
                                                ) {
                                                    Text(
                                                        text = "${entry.day}",
                                                        fontFamily = LoraFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 17.sp,
                                                        color = pal.heroInk
                                                    )
                                                    Text(
                                                        text = CalendariumRomanumData.monthShorts[entry.month],
                                                        fontFamily = InterFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.sp,
                                                        color = pal.heroInkMuted
                                                    )
                                                }
                                                Spacer(Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = entry.name,
                                                        fontFamily = LoraFontFamily,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 15.sp,
                                                        lineHeight = 20.sp,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Spacer(Modifier.height(2.dp))
                                                    Text(
                                                        text = "$entryRankLabel · $entryColorLabel",
                                                        fontFamily = InterFontFamily,
                                                        fontSize = 11.5.sp,
                                                        color = extra.activeAccent
                                                    )
                                                    if (entry.note.isNotBlank()) {
                                                        Spacer(Modifier.height(2.dp))
                                                        Text(
                                                            text = entry.note,
                                                            fontFamily = InterFontFamily,
                                                            fontSize = 11.5.sp,
                                                            lineHeight = 16.sp,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoBlock(label: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = LocalSanctuaryColors.current.activeAccent
        )
        Text(
            text = body,
            fontFamily = InterFontFamily,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SmallTag(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = text,
            fontFamily = InterFontFamily,
            fontSize = 10.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
