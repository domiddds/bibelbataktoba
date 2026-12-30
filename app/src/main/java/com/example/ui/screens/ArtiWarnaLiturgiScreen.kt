package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiterataFontFamily
import com.example.ui.theme.LocalSanctuaryColors
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.liturgicalPaletteFor

private enum class ArtiWarnaTab(val label: String) {
    WARNA("Warna"),
    SIKLUS("Siklus A–B–C"),
    SANTO("Santo/Santa (1 Jan–31 Des)")
}

@Composable
fun ArtiWarnaLiturgiScreen(
    viewModel: MainViewModel,
    nestedScrollConnection: NestedScrollConnection,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    val extra = LocalSanctuaryColors.current
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val customSaints by viewModel.saints.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(ArtiWarnaTab.WARNA) }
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

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(
            title = "Arti Warna Liturgi",
            subtitle = "Panduan Warna, Siklus A–B–C / I–II & Daftar Santo/Santa",
            onMenuClick = onOpenDrawer,
            onBackClick = onBack
        )

        // Section Tabs
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(ArtiWarnaTab.entries) { tab ->
                FilterChip(
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    label = {
                        Text(
                            tab.label,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp
                        )
                    },
                    modifier = Modifier.testTag("arti_warna_tab_${tab.name.lowercase()}")
                )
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

                    item {
                        Text(
                            "Masa-Masa dalam Tahun Liturgi",
                            fontFamily = LoraFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = extra.activeAccent,
                            modifier = Modifier.padding(top = 8.dp, start = 4.dp, end = 4.dp)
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
                        Text(
                            "Siklus Bacaan A–B–C (Minggu) & I–II (Harian)",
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
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text("Cari Santo/Santa, tanggal, atau tingkatan...", fontFamily = InterFontFamily, fontSize = 13.5.sp)
                            },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Hapus pencarian")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("arti_warna_saint_search")
                        )
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedMonth == 0,
                                    onClick = { selectedMonth = 0 },
                                    label = { Text("Semua", fontSize = 12.sp) }
                                )
                            }
                            items((1..12).toList()) { m ->
                                FilterChip(
                                    selected = selectedMonth == m,
                                    onClick = { selectedMonth = m },
                                    label = { Text(CalendariumRomanumData.monthShorts[m], fontSize = 12.sp) }
                                )
                            }
                        }
                    }
                    if (filteredSaints.isEmpty()) {
                        item {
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
                        }
                    } else {
                        items(filteredSaints, key = { "${it.month}-${it.day}-${it.name}" }) { entry ->
                            val pal = liturgicalPaletteFor(entry.colorCode)
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, extra.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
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
                                            text = "${entry.rank} · Warna ${pal.labelId}",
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
