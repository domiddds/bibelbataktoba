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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.local.HymnEntity
import com.example.data.pickLocalized
import com.example.ui.MainViewModel
import com.example.ui.components.LanguagePillBar
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.shareText
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiterataFontFamily
import com.example.ui.theme.LocalSanctuaryColors
import com.example.ui.theme.LoraFontFamily

@Composable
fun MagisteriumScreen(
    initialMunus: String,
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
    var selectedMunus by remember(initialMunus) { mutableStateOf(initialMunus) }
    var search by remember { mutableStateOf("") }

    val filtered = remember(allDocs, selectedMunus, search) {
        allDocs.filter { doc ->
            doc.munus == selectedMunus &&
                (search.isBlank() ||
                    doc.titleId.contains(search, ignoreCase = true) ||
                    doc.numberLabel.contains(search, ignoreCase = true) ||
                    doc.docCode.contains(search, ignoreCase = true) ||
                    doc.bodyId.contains(search, ignoreCase = true))
        }
    }

    val munusTabs = listOf(
        "DOCENDI" to "Munus Docendi",
        "REGENDI" to "Munus Regendi",
        "SANCTIFICANDI" to "Munus Sanctificandi"
    )
    val subtitle = when (selectedMunus) {
        "DOCENDI" -> "Doctrine · Katekismus (CCC) · Kompendium"
        "REGENDI" -> "Kitab Hukum Kanonik (CoCL / KHK) & Pastoral"
        else -> "Dokumen Liturgi, Sakramen & Peribadatan"
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(
            title = "Magisterium",
            subtitle = subtitle,
            onMenuClick = onOpenDrawer,
            onBackClick = onBack
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(munusTabs) { (code, label) ->
                FilterChip(
                    selected = selectedMunus == code,
                    onClick = { selectedMunus = code },
                    label = { Text(label, fontFamily = InterFontFamily, fontSize = 12.sp) },
                    modifier = Modifier.testTag("munus_chip_$code")
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LanguagePillBar(selected = prefs.language, onSelect = viewModel::setLanguage)
        }
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Cari nomor CCC, Kanon, atau topik...", fontFamily = InterFontFamily, fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().nestedScroll(nestedScrollConnection),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(
            title = "Buku Lagu",
            subtitle = if (selectedBook == "BETK") "Buku Ende dohot Tangiang Katolik" else bookTitle,
            onMenuClick = onOpenDrawer,
            onBackClick = onBack
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val books = listOf(
                "PUJI_SYUKUR" to "Puji Syukur",
                "MADAH_BAKTI" to "Madah Bakti",
                "BETK" to "BETK"
            )
            items(books) { (code, label) ->
                FilterChip(
                    selected = selectedBook == code,
                    onClick = { selectedBook = code },
                    leadingIcon = {
                        Icon(
                            imageVector = com.example.ui.components.LiturgicalIcons.hymnBookIcon(code),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    label = { Text(label, fontFamily = InterFontFamily) },
                    modifier = Modifier.testTag("hymnal_tab_$code")
                )
            }
        }
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Cari nomor atau judul lagu...", fontFamily = InterFontFamily, fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
        )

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
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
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
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = extra.activeAccent)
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
    val items by viewModel.announcements.collectAsStateWithLifecycle()
    val mediaByKey by viewModel.mediaByKey.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader("Pengumuman", "Informasi Liturgi & Aplikasi", onMenuClick = onOpenDrawer, onBackClick = onBack)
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
