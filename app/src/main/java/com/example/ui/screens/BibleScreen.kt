package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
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
import com.example.data.local.StarterSeedData
import com.example.data.pickLocalized
import com.example.ui.AppStrings
import com.example.ui.MainViewModel
import com.example.ui.components.BibleBookIcons
import com.example.ui.components.HorizontalScrollWithArrows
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
    val verseCounts by viewModel.verseCountsByBook.collectAsStateWithLifecycle()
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
    val maxChapters = (activeBook?.chapterCount ?: 1).coerceAtLeast(1)

    LaunchedEffect(maxChapters, selectedChapter) {
        if (selectedChapter > maxChapters) selectedChapter = 1
        if (selectedChapter < 1) selectedChapter = 1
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
    } ?: AppStrings.navBible(prefs.language)

    val latinIdSub = if (prefs.language == AppLanguage.LATIN && prefs.latinIncludeIndonesian && activeBook != null) {
        "${activeBook.nameId} $selectedChapter"
    } else null

    val pagerScope = rememberCoroutineScope()
    val chapterPagerState = rememberPagerState(
        initialPage = (selectedChapter - 1).coerceIn(0, maxChapters - 1),
        pageCount = { maxChapters }
    )
    var pendingChapterPage by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(selectedBookCode, maxChapters) {
        val targetPage = (selectedChapter - 1).coerceIn(0, maxChapters - 1)
        pendingChapterPage = targetPage
        if (chapterPagerState.currentPage != targetPage) {
            chapterPagerState.scrollToPage(targetPage)
        }
        pendingChapterPage = null
    }

    LaunchedEffect(chapterPagerState, selectedBookCode) {
        snapshotFlow { chapterPagerState.settledPage }
            .collect { settled ->
                val pending = pendingChapterPage
                if (pending != null) {
                    if (settled == pending) pendingChapterPage = null
                    return@collect
                }
                val ch = settled + 1
                if (ch != selectedChapter) {
                    selectedChapter = ch
                    viewModel.setLastRead(selectedBookCode, ch)
                }
            }
    }

    val chapterStripState = rememberLazyListState()
    LaunchedEffect(selectedBookCode, selectedChapter) {
        val targetIdx = (selectedChapter - 1).coerceAtLeast(0)
        chapterStripState.animateScrollToItem((targetIdx - 1).coerceAtLeast(0))
    }

    fun selectChapterViaChip(ch: Int) {
        val targetPage = (ch - 1).coerceIn(0, maxChapters - 1)
        selectedChapter = ch
        pendingChapterPage = targetPage
        viewModel.setLastRead(selectedBookCode, ch)
        pagerScope.launch {
            chapterPagerState.animateScrollToPage(targetPage)
            pendingChapterPage = null
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(
            title = "$bookTitle $selectedChapter",
            latinSubTitle = latinIdSub,
            onMenuClick = onOpenDrawer,
            actions = {
                IconButton(
                    onClick = { viewModel.setFontScale(prefs.fontScale - 0.1f) },
                    modifier = Modifier.testTag("bible_font_down")
                ) {
                    Text("A-", color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                IconButton(
                    onClick = { viewModel.setFontScale(prefs.fontScale + 0.1f) },
                    modifier = Modifier.testTag("bible_font_up")
                ) {
                    Text("A+", color = extra.activeAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                IconButton(
                    onClick = { showBookPicker = true },
                    modifier = Modifier.testTag("bible_book_picker_toggle")
                ) {
                    Icon(
                        Icons.Rounded.ViewList,
                        contentDescription = AppStrings.bookListTitle(prefs.language),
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

        // One-line scrollable chapter strip without arrows or scrollbar
        LazyRow(
            state = chapterStripState,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("bible_chapter_strip")
        ) {
            items((1..maxChapters).toList(), key = { "ch_$it" }) { ch ->
                val isSelected = ch == selectedChapter
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(38.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (isSelected) extra.activeAccent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                        .clickable { selectChapterViaChip(ch) }
                        .animateContentSize(animationSpec = tween(180))
                        .padding(horizontal = if (isSelected) 16.dp else 12.dp)
                        .testTag("bible_chapter_chip_$ch")
                ) {
                    Text(
                        text = if (isSelected) AppStrings.chapterLabel(prefs.language, ch) else "$ch",
                        fontFamily = InterFontFamily,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.sp,
                        maxLines = 1,
                        softWrap = false,
                        color = if (isSelected) extra.onActiveAccent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Parallel Language Bar (only language selector allowed inside Kitab Suci)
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
                        fontWeight = FontWeight.SemiBold,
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

        // Real HorizontalPager: adjacent chapters hang side-by-side following your finger seamlessly
        HorizontalPager(
            state = chapterPagerState,
            beyondViewportPageCount = 1,
            pageSpacing = 16.dp,
            key = { pageIdx -> "${selectedBookCode}_ch_${pageIdx + 1}" },
            modifier = Modifier
                .fillMaxSize()
                .testTag("bible_chapter_pager")
        ) { pageIdx ->
            val animChapter = pageIdx + 1
            val displayVerses by remember(selectedBookCode, animChapter) {
                viewModel.observeVerses(selectedBookCode, animChapter)
            }.collectAsStateWithLifecycle(initialValue = if (animChapter == selectedChapter) verses else emptyList())

            val isSampleFallback = displayVerses.isEmpty()
            val versesToRender = remember(displayVerses, selectedBookCode, animChapter, activeBook?.testament) {
                if (displayVerses.isNotEmpty()) {
                    displayVerses
                } else {
                    val templatePrefix = if (activeBook?.testament == "NT") "JHN_1_" else "GEN_1_"
                    val templates = StarterSeedData.bibleVerses.filter { it.id.startsWith(templatePrefix) }.take(5)
                    templates.mapIndexed { idx, tpl ->
                        tpl.copy(
                            id = "${selectedBookCode}_${animChapter}_${idx + 1}",
                            bookCode = selectedBookCode,
                            chapter = animChapter,
                            verse = idx + 1,
                            heading = if (idx == 0) "$bookTitle $animChapter" else ""
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(nestedScrollConnection),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 124.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isSampleFallback) {
                    item(key = "sample_notice_${selectedBookCode}_$animChapter") {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = extra.activeAccent.copy(alpha = 0.09f),
                            border = BorderStroke(1.dp, extra.activeAccent.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = extra.activeAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Contoh pratinjau — impor CSV untuk teks lengkap",
                                    fontFamily = InterFontFamily,
                                    fontSize = 11.5.sp,
                                    color = extra.activeAccent
                                )
                            }
                        }
                    }
                }

                items(versesToRender, key = { it.id }) { verse ->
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
                    // Header without subtitle + explicit Close button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = AppStrings.bookListTitle(prefs.language),
                            fontFamily = LoraFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                            lineHeight = 26.sp,
                            color = extra.activeAccent,
                            modifier = Modifier.weight(1f)
                        )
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

                    // Compact search bar
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, extra.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .height(36.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        "Cari kitab atau ayat...",
                                        fontFamily = InterFontFamily,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        fontFamily = InterFontFamily,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    cursorBrush = SolidColor(extra.activeAccent),
                                    modifier = Modifier.fillMaxWidth().testTag("bible_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Hapus", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    val testamentTabsState = rememberLazyListState()
                    HorizontalScrollWithArrows(
                        listState = testamentTabsState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp)
                    ) {
                        LazyRow(
                            state = testamentTabsState,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val tabs = listOf(
                                "ALL" to "Semua (73)",
                                "OT" to AppStrings.subOldTestament(prefs.language),
                                "DEUTERO" to AppStrings.subDeutero(prefs.language),
                                "NT" to AppStrings.subNewTestament(prefs.language)
                            )
                            items(tabs) { (code, label) ->
                                FilterChip(
                                    selected = selectedTestament == code,
                                    onClick = { selectedTestament = code },
                                    label = { Text(label, fontFamily = InterFontFamily, fontSize = 12.sp, maxLines = 1, softWrap = false) }
                                )
                            }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 20.dp),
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
                        } else if (selectedTestament == "ALL") {
                            val groups = listOf(
                                Triple("OT", AppStrings.subOldTestament(prefs.language), "PL"),
                                Triple("DEUTERO", AppStrings.subDeutero(prefs.language), "DK"),
                                Triple("NT", AppStrings.subNewTestament(prefs.language), "PB")
                            )
                            groups.forEachIndexed { gIdx, (code, label, shortBadge) ->
                                val groupBooks = allBooks.filter { it.testament == code }.sortedBy { it.orderIndex }
                                if (groupBooks.isNotEmpty()) {
                                    item(key = "section_header_$code") {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(
                                                    top = if (gIdx > 0) 14.dp else 10.dp,
                                                    bottom = 8.dp
                                                )
                                        ) {
                                            if (gIdx > 0) {
                                                HorizontalDivider(
                                                    color = extra.border.copy(alpha = 0.8f),
                                                    thickness = 1.dp,
                                                    modifier = Modifier.padding(bottom = 12.dp)
                                                )
                                            }
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 4.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "$label (${groupBooks.size})",
                                                    fontFamily = LoraFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp,
                                                    letterSpacing = 0.2.sp,
                                                    color = extra.activeAccent
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = extra.activeAccent.copy(alpha = 0.14f)
                                                ) {
                                                    Text(
                                                        text = shortBadge,
                                                        fontFamily = InterFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.5.sp,
                                                        color = extra.activeAccent,
                                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    items(groupBooks, key = { it.code }) { book ->
                                        BookRowCard(
                                            book = book,
                                            verseCount = verseCounts[book.code] ?: 0,
                                            lang = prefs.language,
                                            selected = book.code == selectedBookCode,
                                            onClick = {
                                                selectedBookCode = book.code
                                                selectedChapter = when (book.code) {
                                                    "PSA" -> 23
                                                    "TOB" -> 12
                                                    "LUK" -> 2
                                                    else -> 1
                                                }
                                                viewModel.setLastRead(selectedBookCode, selectedChapter)
                                                showBookPicker = false
                                            }
                                        )
                                    }
                                }
                            }
                        } else {
                            items(filteredBooks, key = { it.code }) { book ->
                                BookRowCard(
                                    book = book,
                                    verseCount = verseCounts[book.code] ?: 0,
                                    lang = prefs.language,
                                    selected = book.code == selectedBookCode,
                                    onClick = {
                                        selectedBookCode = book.code
                                        selectedChapter = when (book.code) {
                                            "PSA" -> 23
                                            "TOB" -> 12
                                            "LUK" -> 2
                                            else -> 1
                                        }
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
    verseCount: Int,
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
    val chUnit = AppStrings.chapterUnit(lang)
    val vUnit = AppStrings.verseUnit(lang)
    val displayVerseCount = if (verseCount > 0) verseCount else 5 * book.chapterCount
    val metaLine = "${book.chapterCount} $chUnit · $displayVerseCount $vUnit"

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
            verticalAlignment = Alignment.Top
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(extra.activeAccent.copy(alpha = 0.14f))
            ) {
                Icon(
                    painter = painterResource(id = BibleBookIcons.drawableResFor(book.code, book.orderIndex)),
                    contentDescription = "$name ($badge)",
                    tint = extra.activeAccent,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, fontFamily = LoraFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(metaLine, fontFamily = InterFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
        }
    }
}
