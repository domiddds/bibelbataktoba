package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.AppLanguage
import com.example.data.local.HymnEntity
import com.example.data.pickLocalized
import com.example.ui.AppStrings
import com.example.ui.MainViewModel
import com.example.ui.components.LiturgicalIcons
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.shareText
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiterataFontFamily
import com.example.ui.theme.LocalSanctuaryColors
import com.example.ui.theme.LoraFontFamily

@Composable
fun MagisteriumScreen(
    initialMunus: String,
    initialCategory: String? = null,
    viewModel: MainViewModel,
    nestedScrollConnection: NestedScrollConnection,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val extra = LocalSanctuaryColors.current
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val allDocs by viewModel.magisteriumDocs.collectAsStateWithLifecycle()
    val mediaByKey by viewModel.mediaByKey.collectAsStateWithLifecycle()

    val defaultCat = initialCategory ?: when (initialMunus) {
        "REGENDI" -> "COCL_KHK"
        "SANCTIFICANDI" -> "DOKUMEN_LITURGI"
        else -> "KATEKISMUS"
    }
    var selectedCategory by remember(initialMunus, initialCategory) { mutableStateOf(defaultCat) }
    var showTocDialog by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }

    fun matchesCategory(docCategory: String, catKey: String): Boolean {
        val c = docCategory.uppercase()
        return when (catKey.uppercase()) {
            "DOCTRINE" -> c == "DOCTRINE"
            "DOGMA" -> c == "DOGMA"
            "KATEKISMUS", "CCC", "KOMPENDIUM" -> c in listOf("CCC", "KOMPENDIUM", "KATEKISMUS")
            "COCL_KHK", "HUKUM_KANONIK" -> c in listOf("COCL_KHK", "HUKUM_KANONIK", "CANON_LAW", "KHK")
            "LITURGI", "SAKRAMEN", "SACRAMENTS" -> c in listOf("LITURGI", "SAKRAMEN", "SACRAMENTS")
            "DOKUMEN_LITURGI", "LITURGY_NORM" -> c in listOf("LITURGY_NORM", "DOKUMEN_LITURGI")
            else -> true
        }
    }

    val filtered = remember(allDocs, selectedCategory, search) {
        allDocs.filter { doc ->
            matchesCategory(doc.category, selectedCategory) &&
                (search.isBlank() ||
                    doc.titleId.contains(search, ignoreCase = true) ||
                    doc.numberLabel.contains(search, ignoreCase = true) ||
                    doc.docCode.contains(search, ignoreCase = true) ||
                    doc.bodyId.contains(search, ignoreCase = true))
        }
    }

    val headerTitle = AppStrings.magisteriumCategoryTitle(selectedCategory, prefs.language)
    val showIdSub = prefs.language == AppLanguage.LATIN && prefs.latinIncludeIndonesian
    val latinIdSub = if (showIdSub) AppStrings.magisteriumCategoryTitleId(selectedCategory) else null

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(
            title = headerTitle,
            latinSubTitle = latinIdSub,
            onMenuClick = onOpenDrawer,
            actions = {
                IconButton(
                    onClick = { showTocDialog = true },
                    modifier = Modifier.testTag("magisterium_toc_button")
                ) {
                    Icon(
                        Icons.Rounded.ViewList,
                        contentDescription = "Daftar Isi",
                        tint = extra.activeAccent
                    )
                }
            }
        )

        // Compact search bar
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, extra.border),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .height(40.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp)
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (search.isEmpty()) {
                        Text("Cari nomor CCC, Kanon, atau topik...", fontFamily = InterFontFamily, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    BasicTextField(
                        value = search,
                        onValueChange = { search = it },
                        singleLine = true,
                        textStyle = TextStyle(fontFamily = InterFontFamily, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface),
                        cursorBrush = SolidColor(extra.activeAccent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (search.isNotEmpty()) {
                    IconButton(onClick = { search = "" }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Hapus", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().nestedScroll(nestedScrollConnection),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, extra.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Belum ada dokumen pada bagian $headerTitle. Ketuk ikon daftar isi di kanan atas untuk berpindah bagian.",
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(filtered, key = { it.id }) { doc ->
                    val title = pickLocalized(prefs.language, doc.titleBt, doc.titleId, doc.titleEn, doc.titleLa)
                    val body = pickLocalized(prefs.language, doc.bodyBt, doc.bodyId, doc.bodyEn, doc.bodyLa)
                    val citation = "${doc.docCode} ${doc.numberLabel}"
                    val photoUrl = mediaByKey["mag:${doc.id}"].orEmpty()
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, extra.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            if (photoUrl.isNotBlank()) {
                                AsyncImage(
                                    model = photoUrl,
                                    contentDescription = title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(170.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                                Spacer(Modifier.height(12.dp))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(shape = RoundedCornerShape(50), color = extra.activeAccent.copy(alpha = 0.14f)) {
                                    Text(
                                        "$citation · ${doc.category}",
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = extra.activeAccent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Row {
                                    IconButton(onClick = { viewModel.toggleFavorite("MAGISTERIUM", doc.id, citation, body.take(200)) }) {
                                        Icon(Icons.Rounded.BookmarkBorder, contentDescription = "Simpan", tint = extra.activeAccent)
                                    }
                                    IconButton(onClick = { shareText(context, citation, "$citation — $title\n\n$body") }) {
                                        Icon(Icons.Rounded.Share, contentDescription = "Bagikan", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(title, fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                            if (doc.section.isNotBlank()) {
                                Text(doc.section, fontFamily = InterFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(body, fontFamily = LiterataFontFamily, fontSize = 15.5.sp, lineHeight = 25.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }

    // Daftar Isi Magisterium Popup
    if (showTocDialog) {
        val sections = listOf(
            "Munus Docendi" to listOf("DOCTRINE", "DOGMA", "KATEKISMUS"),
            "Munus Regendi" to listOf("COCL_KHK"),
            "Munus Sanctificandi" to listOf("LITURGI", "DOKUMEN_LITURGI")
        )
        Dialog(
            onDismissRequest = { showTocDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, extra.border),
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .fillMaxHeight(0.75f)
                    .widthIn(max = 520.dp)
                    .testTag("magisterium_toc_popup")
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Daftar Isi",
                            fontFamily = LoraFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                            color = extra.activeAccent
                        )
                        IconButton(onClick = { showTocDialog = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Tutup Daftar Isi")
                        }
                    }
                    HorizontalDivider(color = extra.border.copy(alpha = 0.7f))
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        sections.forEach { (groupName, cats) ->
                            item(key = "toc_grp_$groupName") {
                                Text(
                                    text = groupName,
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp, start = 4.dp)
                                )
                            }
                            cats.forEach { catKey ->
                                val count = allDocs.count { matchesCategory(it.category, catKey) }
                                val active = selectedCategory.equals(catKey, ignoreCase = true)
                                item(key = "toc_cat_$catKey") {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (active) extra.activeAccent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.background,
                                        border = BorderStroke(1.dp, if (active) extra.activeAccent else extra.border),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedCategory = catKey
                                                search = ""
                                                showTocDialog = false
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = AppStrings.magisteriumCategoryTitle(catKey, prefs.language),
                                                    fontFamily = LoraFontFamily,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 15.5.sp,
                                                    color = if (active) extra.activeAccent else MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "$count dokumen",
                                                    fontFamily = InterFontFamily,
                                                    fontSize = 11.5.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Icon(
                                                Icons.Rounded.ChevronRight,
                                                contentDescription = null,
                                                tint = if (active) extra.activeAccent else MaterialTheme.colorScheme.onSurfaceVariant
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BukuLaguScreen(
    initialBook: String,
    viewModel: MainViewModel,
    nestedScrollConnection: NestedScrollConnection,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val extra = LocalSanctuaryColors.current
    val mediaByKey by viewModel.mediaByKey.collectAsStateWithLifecycle()
    var selectedBook by remember(initialBook) { mutableStateOf(initialBook) }
    var search by remember { mutableStateOf("") }
    var selectedHymn by remember { mutableStateOf<HymnEntity?>(null) }
    var showBookDropdown by remember { mutableStateOf(false) }

    val hymns by remember(selectedBook) {
        viewModel.observeHymns(selectedBook)
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    val filtered = remember(hymns, search) {
        hymns.filter {
            search.isBlank() ||
                it.number.contains(search, ignoreCase = true) ||
                it.title.contains(search, ignoreCase = true) ||
                it.category.contains(search, ignoreCase = true)
        }
    }

    val bookTitle = when (selectedBook) {
        "PUJI_SYUKUR" -> "Puji Syukur"
        "MADAH_BAKTI" -> "Madah Bakti"
        else -> "BETK"
    }
    val bookPhotoUrl = mediaByKey["book:$selectedBook"].orEmpty()

    val bookOptions = listOf(
        "PUJI_SYUKUR" to "Puji Syukur",
        "MADAH_BAKTI" to "Madah Bakti",
        "BETK" to "BETK (Batak Toba)"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(
            title = bookTitle,
            onMenuClick = onOpenDrawer,
            actions = {
                Box {
                    IconButton(
                        onClick = { showBookDropdown = true },
                        modifier = Modifier.testTag("hymnal_book_dropdown_button")
                    ) {
                        Icon(
                            Icons.Rounded.ViewList,
                            contentDescription = "Pilih Buku Lagu",
                            tint = extra.activeAccent
                        )
                    }
                    DropdownMenu(
                        expanded = showBookDropdown,
                        onDismissRequest = { showBookDropdown = false },
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        bookOptions.forEach { (code, label) ->
                            val isSelected = selectedBook == code
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(
                                        imageVector = LiturgicalIcons.hymnBookIcon(code),
                                        contentDescription = null,
                                        tint = if (isSelected) extra.activeAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                text = {
                                    Text(
                                        text = label,
                                        fontFamily = InterFontFamily,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) extra.activeAccent else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                trailingIcon = if (isSelected) {
                                    {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = extra.activeAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                } else null,
                                onClick = {
                                    selectedBook = code
                                    showBookDropdown = false
                                },
                                modifier = Modifier.testTag("hymnal_dropdown_$code")
                            )
                        }
                    }
                }
            }
        )

        // Compact search bar
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, extra.border),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .height(40.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp)
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (search.isEmpty()) {
                        Text("Cari nomor atau judul lagu...", fontFamily = InterFontFamily, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    BasicTextField(
                        value = search,
                        onValueChange = { search = it },
                        singleLine = true,
                        textStyle = TextStyle(fontFamily = InterFontFamily, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface),
                        cursorBrush = SolidColor(extra.activeAccent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (search.isNotEmpty()) {
                    IconButton(onClick = { search = "" }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Hapus", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().nestedScroll(nestedScrollConnection),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (bookPhotoUrl.isNotBlank()) {
                item(key = "book_banner_$selectedBook") {
                    AsyncImage(
                        model = bookPhotoUrl,
                        contentDescription = bookTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(18.dp))
                    )
                }
            }
            items(filtered, key = { it.id }) { hymn ->
                val hymnPhoto = mediaByKey["hymn:${hymn.id}"].orEmpty()
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier.fillMaxWidth().clickable { selectedHymn = hymn }
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                        if (hymnPhoto.isNotBlank()) {
                            AsyncImage(
                                model = hymnPhoto,
                                contentDescription = hymn.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                        } else {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(extra.activeAccent.copy(alpha = 0.14f))
                            ) {
                                Text(
                                    hymn.number,
                                    fontFamily = LoraFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = extra.activeAccent
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(hymn.title, fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text("${hymn.category} · $bookTitle", fontFamily = InterFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(
                            LiturgicalIcons.hymnBookIcon(selectedBook),
                            contentDescription = null,
                            tint = extra.activeAccent,
                            modifier = Modifier.padding(top = 4.dp).size(20.dp)
                        )
                    }
                }
            }
        }
    }

    selectedHymn?.let { h ->
        val sheetPhoto = mediaByKey["hymn:${h.id}"].orEmpty()
        ModalBottomSheet(onDismissRequest = { selectedHymn = null }, containerColor = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp).padding(bottom = 32.dp)) {
                if (sheetPhoto.isNotBlank()) {
                    AsyncImage(
                        model = sheetPhoto,
                        contentDescription = h.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Spacer(Modifier.height(12.dp))
                }
                Text("$bookTitle No. ${h.number}", fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = extra.activeAccent)
                Text(h.title, fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = MaterialTheme.colorScheme.onSurface)
                if (h.refrain.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Surface(shape = RoundedCornerShape(14.dp), color = extra.liturgical.heroFill) {
                        Column(Modifier.padding(12.dp)) {
                            Text("Refren", fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = extra.liturgical.heroInkMuted)
                            Text(h.refrain, fontFamily = LiterataFontFamily, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = extra.liturgical.heroInk)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(h.verses, fontFamily = LiterataFontFamily, fontSize = 16.sp, lineHeight = 27.sp, color = MaterialTheme.colorScheme.onSurface)
                if (h.notes.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(h.notes, fontFamily = InterFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { viewModel.toggleFavorite("HYMN", h.id, "$bookTitle ${h.number} — ${h.title}", h.verses.take(200)) },
                        colors = ButtonDefaults.buttonColors(containerColor = extra.activeAccent, contentColor = extra.onActiveAccent),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Simpan") }
                    OutlinedButton(
                        onClick = { shareText(context, "$bookTitle ${h.number}", "${h.title}\n\n${h.refrain}\n\n${h.verses}") },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Bagikan") }
                }
            }
        }
    }
}

@Composable
fun PengumumanScreen(
    viewModel: MainViewModel,
    nestedScrollConnection: NestedScrollConnection,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    val extra = LocalSanctuaryColors.current
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val items by viewModel.announcements.collectAsStateWithLifecycle()
    val mediaByKey by viewModel.mediaByKey.collectAsStateWithLifecycle()
    val showIdSub = prefs.language == AppLanguage.LATIN && prefs.latinIncludeIndonesian

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(
            title = AppStrings.headingAnnouncements(prefs.language),
            latinSubTitle = if (showIdSub) "Pengumuman" else null,
            onMenuClick = onOpenDrawer
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize().nestedScroll(nestedScrollConnection),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { it.id }) { ann ->
                val annPhoto = mediaByKey["ann:${ann.id}"].orEmpty()
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (ann.pinned) extra.activeAccent else extra.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        if (annPhoto.isNotBlank()) {
                            AsyncImage(
                                model = annPhoto,
                                contentDescription = ann.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Spacer(Modifier.height(12.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (ann.pinned) {
                                Icon(Icons.Rounded.PushPin, contentDescription = "Disematkan", tint = extra.activeAccent, modifier = Modifier.size(16.dp))
                            }
                            Text(
                                "${ann.category} · ${ann.dateLabel}",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = extra.activeAccent
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(ann.title, fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(Modifier.height(6.dp))
                        Text(ann.body, fontFamily = LiterataFontFamily, fontSize = 15.sp, lineHeight = 24.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}
