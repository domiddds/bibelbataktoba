package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppLanguage
import com.example.data.local.BibleBookEntity
import com.example.data.local.BibleVerseEntity
import com.example.data.pickLocalized
import com.example.ui.MainViewModel
import com.example.ui.components.LanguagePillBar
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.shareText
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiterataFontFamily
import com.example.ui.theme.LocalSanctuaryColors
import com.example.ui.theme.LoraFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleScreen(
    viewModel: MainViewModel,
    initialTestament: String,
    initialBookCode: String?,
    initialChapter: Int?,
    nestedScrollConnection: NestedScrollConnection,
    onOpenDrawer: () -> Unit
) {
    val context = LocalContext.current
    val extra = LocalSanctuaryColors.current
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val allBooks by viewModel.books.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val favoriteIds = remember(favorites) { favorites.map { it.id }.toSet() }

    var selectedTestament by remember(initialTestament) { mutableStateOf(initialTestament) }
    var selectedBookCode by remember(initialBookCode) { mutableStateOf(initialBookCode ?: prefs.lastBookCode) }
    var selectedChapter by remember(initialChapter) { mutableStateOf(initialChapter ?: prefs.lastChapter) }
    var showBookPicker by remember(initialTestament, initialBookCode) {
        mutableStateOf(initialTestament != "ALL" && initialBookCode == null)
    }
    var searchQuery by remember { mutableStateOf("") }
    var selectedVerseForSheet by remember { mutableStateOf<BibleVerseEntity?>(null) }

    val activeBook = remember(allBooks, selectedBookCode) {
        allBooks.firstOrNull { it.code == selectedBookCode } ?: allBooks.firstOrNull { it.code == "JHN" } ?: allBooks.firstOrNull()
    }
    val verses by remember(selectedBookCode, selectedChapter) {
        viewModel.observeVerses(selectedBookCode, selectedChapter)
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val searchResults by remember(searchQuery) {
        viewModel.searchVerses(searchQuery.trim())
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    val filteredBooks = remember(allBooks, selectedTestament) {
        when (selectedTestament) {
            "OT" -> allBooks.filter { it.testament == "OT" }
            "DEUTERO" -> allBooks.filter { it.testament == "DEUTERO" }
            "NT" -> allBooks.filter { it.testament == "NT" }
            else -> allBooks
        }
    }

    val bookTitle = activeBook?.let {
        pickLocalized(prefs.language, it.nameBt, it.nameId, it.nameEn, it.nameLa)
    } ?: "Kitab Suci"

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(
            title = "$bookTitle $selectedChapter",
            subtitle = null,
            onMenuClick = onOpenDrawer,
            actions = {
                IconButton(
                    onClick = { showBookPicker = true },
                    modifier = Modifier.testTag("bible_book_picker_toggle")
                ) {
                    Icon(
                        Icons.Rounded.ViewList,
                        contentDescription = "Daftar Kitab Suci",
                        tint = extra.activeAccent
                    )
                }
                IconButton(
                    onClick = { viewModel.setParallel(!prefs.parallelEnabled, prefs.parallelLanguage) },
                    modifier = Modifier.testTag("bible_parallel_toggle")
                ) {
                    Icon(
                        Icons.Rounded.ViewAgenda,
                        contentDescription = "Mode Paralel",
                        tint = if (prefs.parallelEnabled) extra.activeAccent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )

        // Language & Quick Controls Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LanguagePillBar(selected = prefs.language, onSelect = viewModel::setLanguage)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.setFontScale(prefs.fontScale - 0.1f) }) {
                    Text("A-", color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = { viewModel.setFontScale(prefs.fontScale + 0.1f) }) {
                    Text("A+", color = extra.activeAccent, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Main Book Reading View (always rendered underneath the floating Daftar Kitab Suci popup)
        if (prefs.parallelEnabled) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    Text(
                        "Paralel:",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(AppLanguage.entries.filter { it != prefs.language }) { lang ->
                        FilterChip(
                            selected = prefs.parallelLanguage == lang,
                            onClick = { viewModel.setParallel(true, lang) },
                            label = { Text(lang.displayName, fontSize = 12.sp) }
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(nestedScrollConnection),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 124.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Quick chapter chips for books with seeded sample chapters
                val quickChapters = when (selectedBookCode) {
                    "PSA" -> listOf(23, 1, 96)
                    "TOB" -> listOf(12, 1)
                    "LUK" -> listOf(2, 1)
                    "1JN" -> listOf(2, 1)
                    else -> listOf(1, 2, 3)
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickChapters) { ch ->
                            FilterChip(
                                selected = selectedChapter == ch,
                                onClick = {
                                    selectedChapter = ch
                                    viewModel.setLastRead(selectedBookCode, ch)
                                },
                                label = { Text("Pasal $ch", fontFamily = InterFontFamily) }
                            )
                        }
                    }
                }

                if (verses.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extra.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = extra.activeAccent, modifier = Modifier.size(36.dp))
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    "Ayat $bookTitle $selectedChapter belum tersedia di cache awal.",
                                    fontFamily = LoraFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "Admin dapat mengimpor Google Spreadsheet CSV untuk kitab ini melalui Admin Studio. Contoh lengkap tersedia pada Kejadian 1, Mazmur 23, Tobit 12, Lukas 2, Yohanes 1, dan 1 Yohanes 2.",
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(verses, key = { it.id }) { verse ->
                        val primaryText = pickLocalized(prefs.language, verse.textBt, verse.textId, verse.textEn, verse.textLa)
                        val secondaryText = pickLocalized(prefs.parallelLanguage, verse.textBt, verse.textId, verse.textEn, verse.textLa)
                        val isFav = favoriteIds.contains("VERSE_${verse.id}")

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedVerseForSheet = verse }
                                .padding(horizontal = 6.dp, vertical = 6.dp)
                        ) {
                            if (verse.heading.isNotBlank()) {
                                Text(
                                    text = verse.heading,
                                    fontFamily = LoraFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (18f * prefs.fontScale).sp,
                                    color = extra.activeAccent,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            color = extra.activeAccent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = (12f * prefs.fontScale).sp,
                                            baselineShift = BaselineShift.Superscript
                                        )
                                    ) {
                                        append("${verse.verse} ")
                                    }
                                    append(primaryText)
                                },
                                fontFamily = LiterataFontFamily,
                                fontSize = (17f * prefs.fontScale).sp,
                                lineHeight = (28f * prefs.fontScale).sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (prefs.parallelEnabled && prefs.parallelLanguage != prefs.language) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "[${prefs.parallelLanguage.shortLabel}] $secondaryText",
                                    fontFamily = LiterataFontFamily,
                                    fontSize = (14.5f * prefs.fontScale).sp,
                                    lineHeight = (23f * prefs.fontScale).sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isFav) {
                                Spacer(Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Bookmark, contentDescription = "Tersimpan", tint = extra.activeAccent, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Tersimpan di Favorit", fontSize = 11.sp, color = extra.activeAccent, fontFamily = InterFontFamily)
                                }
                            }
                        }
                    }
                }
            }
        }

    // Floating Popup Modal: Daftar Kitab Suci
    if (showBookPicker) {
        Dialog(
            onDismissRequest = { showBookPicker = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, extra.border),
                tonalElevation = 10.dp,
                shadowElevation = 16.dp,
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .fillMaxHeight(0.84f)
                    .widthIn(max = 560.dp)
                    .testTag("daftar_kitab_suci_popup")
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Popup Header with explicit Close button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 8.dp, top = 14.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Daftar Kitab Suci",
                                fontFamily = LoraFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                lineHeight = 26.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Kanon Katolik 73 Kitab",
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                color = extra.activeAccent
                            )
                        }
                        IconButton(
                            onClick = { showBookPicker = false },
                            modifier = Modifier.testTag("daftar_kitab_suci_close")
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Tutup Daftar Kitab Suci",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    HorizontalDivider(color = extra.border.copy(alpha = 0.7f))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Cari ayat atau kata kunci...", fontFamily = InterFontFamily, fontSize = 14.sp) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Hapus")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("bible_search_input")
                    )

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val tabs = listOf(
                            "ALL" to "Semua (73)",
                            "OT" to "Perjanjian Lama",
                            "DEUTERO" to "Deutrokanonika",
                            "NT" to "Perjanjian Baru"
                        )
                        items(tabs) { (code, label) ->
                            FilterChip(
                                selected = selectedTestament == code,
                                onClick = { selectedTestament = code },
                                label = { Text(label, fontFamily = InterFontFamily, fontSize = 12.sp) }
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (searchQuery.trim().length >= 2) {
                            items(searchResults, key = { it.id }) { v ->
                                val text = pickLocalized(prefs.language, v.textBt, v.textId, v.textEn, v.textLa)
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.background,
                                    border = BorderStroke(1.dp, extra.border),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedBookCode = v.bookCode
                                            selectedChapter = v.chapter
                                            viewModel.setLastRead(v.bookCode, v.chapter)
                                            showBookPicker = false
                                        }
                                ) {
                                    Column(Modifier.padding(14.dp)) {
                                        Text(
                                            "${v.bookCode} ${v.chapter}:${v.verse}",
                                            fontFamily = InterFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = extra.activeAccent
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(text, fontFamily = LiterataFontFamily, fontSize = 14.sp, lineHeight = 22.sp)
                                    }
                                }
                            }
                        } else {
                            items(filteredBooks, key = { it.code }) { book ->
                                BookRowCard(
                                    book = book,
                                    lang = prefs.language,
                                    selected = book.code == selectedBookCode,
                                    onClick = {
                                        selectedBookCode = book.code
                                        selectedChapter = if (book.code == "PSA") 23 else if (book.code == "TOB") 12 else if (book.code == "LUK") 2 else 1
                                        viewModel.setLastRead(selectedBookCode, selectedChapter)
                                        showBookPicker = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedVerseForSheet?.let { v ->
        val text = pickLocalized(prefs.language, v.textBt, v.textId, v.textEn, v.textLa)
        val citation = "$bookTitle ${v.chapter}:${v.verse}"
        val isFav = favoriteIds.contains("VERSE_${v.id}")
        ModalBottomSheet(onDismissRequest = { selectedVerseForSheet = null }, containerColor = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp).padding(bottom = 28.dp)) {
                Text(citation, fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = extra.activeAccent)
                Spacer(Modifier.height(8.dp))
                Text("“$text”", fontFamily = LiterataFontFamily, fontSize = 16.sp, lineHeight = 26.sp)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            viewModel.toggleFavorite("VERSE", v.id, citation, text)
                            selectedVerseForSheet = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = extra.activeAccent, contentColor = extra.onActiveAccent),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(if (isFav) Icons.Rounded.BookmarkRemove else Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isFav) "Hapus" else "Favorit")
                    }
                    OutlinedButton(
                        onClick = {
                            shareText(context, citation, "\"$text\" — $citation")
                            selectedVerseForSheet = null
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Bagikan")
                    }
                }
            }
        }
    }
}

@Composable
private fun BookRowCard(
    book: BibleBookEntity,
    lang: AppLanguage,
    selected: Boolean,
    onClick: () -> Unit
) {
    val extra = LocalSanctuaryColors.current
    val name = pickLocalized(lang, book.nameBt, book.nameId, book.nameEn, book.nameLa)
    val badge = when (book.testament) {
        "OT" -> "PL"
        "DEUTERO" -> "DK"
        else -> "PB"
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) extra.activeAccent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (selected) extra.activeAccent else extra.border),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Text(badge, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = extra.activeAccent)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, fontFamily = LoraFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                Text("${book.nameBt} · ${book.chapterCount} Pasal", fontFamily = InterFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
