package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.CsvSheetTemplates
import com.example.data.SheetCellEngine
import com.example.data.UiState
import com.example.ui.MainViewModel
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalSanctuaryColors
import com.example.ui.theme.LoraFontFamily
import java.io.File
import java.util.UUID

private enum class AdminTab(val label: String) {
    CELLS("Sel (C45)"),
    MEDIA("Foto & Media"),
    CSV("Impor CSV"),
    OTHER("Lainnya")
}

private data class PhotoCategory(
    val code: String,
    val label: String,
    val keyPrefix: String,
    val exampleKey: String,
    val hint: String
)

private val photoCategories = listOf(
    PhotoCategory("CALENDAR_DAY", "Hari / Kalender", "day:", "day:2026-12-29", "Contoh: day:YYYY-MM-DD (mengganti foto santo/pesta)"),
    PhotoCategory("READING", "Bacaan", "reading:", "reading:2026-12-29:first", "Slot: first, psalm, second, gospel"),
    PhotoCategory("HYMN_BOOK", "Buku Lagu", "book:", "book:BETK", "Pilihan: book:PUJI_SYUKUR, book:MADAH_BAKTI, book:BETK"),
    PhotoCategory("HYMN", "Lagu / Not", "hymn:", "hymn:BETK_1", "Gunakan ID lagu (mis. BETK_1, PS_1)"),
    PhotoCategory("PRAYER", "Doa", "prayer:", "prayer:angelus", "Gunakan ID doa"),
    PhotoCategory("MAGISTERIUM", "Magisterium", "mag:", "mag:CCC_1", "Gunakan ID dokumen Magisterium"),
    PhotoCategory("ANNOUNCEMENT", "Pengumuman", "ann:", "ann:1", "Gunakan ID pengumuman"),
    PhotoCategory("BERANDA_BANNER", "Banner Beranda", "home:", "home:hero", "Muncul opsional di atas kotak Kalender Liturgi Beranda")
)

private fun copyPickedImageToAppFiles(context: Context, uri: Uri): String? {
    return runCatching {
        val dir = File(context.filesDir, "admin_photos").apply { mkdirs() }
        val file = File(dir, "photo_${UUID.randomUUID().toString().take(8)}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }
        if (file.exists() && file.length() > 0L) Uri.fromFile(file).toString() else null
    }.getOrNull()
}

@Composable
fun AdminStudioScreen(
    viewModel: MainViewModel,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val extra = LocalSanctuaryColors.current
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val sourcesState by viewModel.sheetSources.collectAsStateWithLifecycle()
    val csvPreview by viewModel.csvPreview.collectAsStateWithLifecycle()
    val csvLoading by viewModel.csvLoading.collectAsStateWithLifecycle()
    val appConfig by viewModel.appConfig.collectAsStateWithLifecycle()
    val sheetCells by viewModel.sheetCells.collectAsStateWithLifecycle()
    val mediaAssets by viewModel.mediaAssets.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(AdminTab.CELLS) }

    // Master Spreadsheet & Cell Binding state
    var masterSheetUrl by remember(prefs.masterSheetUrl) {
        mutableStateOf(prefs.masterSheetUrl.ifBlank { SheetCellEngine.DEFAULT_MASTER_SHEET_URL })
    }
    var cellTargetKey by remember { mutableStateOf("beranda.title_id") }
    var cellRef by remember { mutableStateOf("C45") }
    var cellGid by remember { mutableStateOf("0") }
    var cellLabel by remember { mutableStateOf("Judul Perayaan Beranda") }

    // Photo & Media Manager state
    var selectedPhotoCat by remember { mutableStateOf(photoCategories.first()) }
    var mediaKey by remember { mutableStateOf("day:2026-12-29") }
    var mediaLabel by remember { mutableStateOf("") }
    var mediaUrl by remember { mutableStateOf("") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedUri = copyPickedImageToAppFiles(context, uri)
            if (savedUri != null) {
                mediaUrl = savedUri
                viewModel.showMessage("Foto lokal dipilih. Ketuk Simpan untuk menampilkan (hanya lokal pratinjau).")
            } else {
                viewModel.showMessage("Gagal menyalin foto yang dipilih.")
            }
        }
    }

    // CSV Importer state
    var sheetName by remember { mutableStateOf("") }
    var targetType by remember { mutableStateOf("BIBLE_BOOK") }
    var subCategory by remember { mutableStateOf("") }
    var csvUrl by remember { mutableStateOf(prefs.masterSheetUrl.ifBlank { SheetCellEngine.DEFAULT_MASTER_SHEET_URL }) }

    // Announcements & Offering state
    var annTitle by remember { mutableStateOf("") }
    var annCategory by remember { mutableStateOf("Liturgi") }
    var annBody by remember { mutableStateOf("") }
    var annPinned by remember { mutableStateOf(false) }
    var offeringDetails by remember(appConfig.offeringDetails) { mutableStateOf(appConfig.offeringDetails) }

    fun copyTemplate(text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("CSV Header", text))
        viewModel.showMessage("Header template CSV disalin!")
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(
            title = "Admin Studio",
            subtitle = if (viewModel.isCloudAdmin) {
                "Cloud Admin · Spreadsheet, Foto & Konten"
            } else {
                "Mode Admin Pratinjau · Tersimpan Lokal"
            },
            onMenuClick = onOpenDrawer,
            onBackClick = onBack
        )

        if (!viewModel.isActualAdmin) {
            Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Text("Akses khusus akun admin.", fontFamily = LoraFontFamily, fontSize = 18.sp)
            }
            return
        }

        // Mode indicator banner when using preview password
        if (!viewModel.isCloudAdmin && viewModel.isPreviewAdmin) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = extra.liturgical.heroFill,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Text(
                    "Pratinjau lokal aktif: perubahan foto, sel spreadsheet, dan CSV tersimpan di perangkat ini. Masuk via Google Admin agar terbit ke seluruh pengguna.",
                    fontFamily = InterFontFamily,
                    fontSize = 11.5.sp,
                    color = extra.liturgical.heroInk,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AdminTab.entries) { tab ->
                FilterChip(
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    label = { Text(tab.label, fontFamily = InterFontFamily, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}")
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (activeTab) {
                AdminTab.CELLS -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extra.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Google Spreadsheet Utama", fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text(
                                    "Tempel tautan Google Spreadsheet utama (boleh link /edit langsung). Pastikan akses berbagi diatur 'Siapa saja dengan tautan dapat melihat' atau Publikasikan ke Web (CSV).",
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = masterSheetUrl,
                                    onValueChange = { masterSheetUrl = it },
                                    label = { Text("Tautan Google Spreadsheet") },
                                    modifier = Modifier.fillMaxWidth().testTag("admin_master_sheet_url"),
                                    singleLine = false,
                                    maxLines = 3
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = { viewModel.setMasterSheetUrl(masterSheetUrl.trim()) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Text("Simpan URL", fontSize = 12.5.sp)
                                    }
                                    Button(
                                        onClick = { viewModel.refreshAllSheetCells() },
                                        enabled = !csvLoading,
                                        colors = ButtonDefaults.buttonColors(containerColor = extra.activeAccent, contentColor = extra.onActiveAccent),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("admin_refresh_cells_button")
                                    ) {
                                        if (csvLoading) {
                                            CircularProgressIndicator(Modifier.size(18.dp), color = extra.onActiveAccent, strokeWidth = 2.dp)
                                        } else {
                                            Text("Perbarui Semua Sel", fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extra.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Hubungkan Sel (mis. C45)", fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text(
                                    "Pilih slot cepat di bawah atau ketik kunci sendiri (contoh: verse.JHN_1_1.bt, beranda.title_id, liturgy.color), lalu masukkan alamat sel.",
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(SheetCellEngine.presetSlots) { preset ->
                                        FilterChip(
                                            selected = cellTargetKey == preset.key,
                                            onClick = {
                                                cellTargetKey = preset.key
                                                cellLabel = preset.label
                                                cellRef = preset.sampleCell
                                            },
                                            label = { Text(preset.label, fontSize = 11.sp) }
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = cellTargetKey,
                                    onValueChange = { cellTargetKey = it },
                                    label = { Text("Kunci Target di Aplikasi") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("admin_cell_target_key")
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = cellRef,
                                        onValueChange = { cellRef = it.uppercase() },
                                        label = { Text("Sel (mis. C45)") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("admin_cell_ref")
                                    )
                                    OutlinedTextField(
                                        value = cellGid,
                                        onValueChange = { cellGid = it.filter(Char::isDigit) },
                                        label = { Text("Tab gid") },
                                        singleLine = true,
                                        modifier = Modifier.width(110.dp)
                                    )
                                }
                                OutlinedTextField(
                                    value = cellLabel,
                                    onValueChange = { cellLabel = it },
                                    label = { Text("Label Deskriptif (opsional)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        viewModel.saveAndResolveSheetCell(
                                            targetKey = cellTargetKey.trim(),
                                            cellRef = cellRef.trim().uppercase(),
                                            gid = cellGid.ifBlank { "0" },
                                            sheetUrl = masterSheetUrl.trim(),
                                            label = cellLabel.ifBlank { cellTargetKey.trim() }
                                        )
                                    },
                                    enabled = !csvLoading && cellTargetKey.isNotBlank() && cellRef.isNotBlank() && masterSheetUrl.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(containerColor = extra.activeAccent, contentColor = extra.onActiveAccent),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_bind_cell_button")
                                ) {
                                    Icon(Icons.Rounded.GridOn, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Hubungkan & Tarik Sel")
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extra.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Daftar Koneksi Sel (${sheetCells.size})", fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                if (sheetCells.isEmpty()) {
                                    Text(
                                        "Belum ada sel terhubung. Hubungkan misalnya C45 untuk mulai mengatur isi aplikasi langsung dari Spreadsheet.",
                                        fontFamily = InterFontFamily,
                                        fontSize = 12.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    sheetCells.forEach { binding ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(Modifier.weight(1f)) {
                                                    Text(
                                                        "${binding.cellRef} · gid ${binding.gid} → ${binding.targetKey}",
                                                        fontFamily = InterFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        color = extra.activeAccent
                                                    )
                                                    if (binding.label.isNotBlank()) {
                                                        Text(binding.label, fontFamily = InterFontFamily, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                    Text(
                                                        binding.resolvedValue.ifBlank { "(sel kosong)" },
                                                        fontFamily = LoraFontFamily,
                                                        fontSize = 13.5.sp,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                IconButton(onClick = { viewModel.deleteSheetCellBinding(binding.targetKey) }) {
                                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus koneksi sel")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                AdminTab.MEDIA -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extra.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Manajemen Foto & Media", fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                                Text(
                                    "Tambahkan foto untuk hari/kalender, bacaan, Buku Lagu (PS, MB, BETK), doa, Magisterium, pengumuman, atau banner Beranda. Jika tidak ada foto ditambahkan, ruang gambar dilewati otomatis.",
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(photoCategories) { cat ->
                                        FilterChip(
                                            selected = selectedPhotoCat.code == cat.code,
                                            onClick = {
                                                selectedPhotoCat = cat
                                                mediaKey = cat.exampleKey
                                            },
                                            label = { Text(cat.label, fontSize = 11.5.sp) }
                                        )
                                    }
                                }
                                Text(selectedPhotoCat.hint, fontFamily = InterFontFamily, fontSize = 11.5.sp, color = extra.activeAccent)

                                OutlinedTextField(
                                    value = mediaKey,
                                    onValueChange = { mediaKey = it },
                                    label = { Text("Kunci Target Foto") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("admin_media_key")
                                )
                                OutlinedTextField(
                                    value = mediaLabel,
                                    onValueChange = { mediaLabel = it },
                                    label = { Text("Keterangan / Judul (opsional)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = mediaUrl,
                                    onValueChange = { mediaUrl = it },
                                    label = { Text("URL Foto https://... (disarankan untuk sinkron cloud)") },
                                    modifier = Modifier.fillMaxWidth().testTag("admin_media_url")
                                )
                                OutlinedButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_pick_photo_button")
                                ) {
                                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Pilih Foto dari Perangkat (Pratinjau Lokal)")
                                }

                                if (mediaUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = mediaUrl,
                                        contentDescription = "Pratinjau foto",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(160.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = { mediaUrl = "" },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) { Text("Kosongkan") }
                                    Button(
                                        onClick = {
                                            viewModel.saveMediaAsset(
                                                targetKey = mediaKey.trim(),
                                                category = selectedPhotoCat.code,
                                                label = mediaLabel.ifBlank { mediaKey.trim() },
                                                photoUrl = mediaUrl.trim()
                                            )
                                        },
                                        enabled = mediaKey.isNotBlank(),
                                        colors = ButtonDefaults.buttonColors(containerColor = extra.activeAccent, contentColor = extra.onActiveAccent),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("admin_save_photo_button")
                                    ) { Text("Simpan Foto") }
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extra.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Foto Terpasang (${mediaAssets.size})", fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                if (mediaAssets.isEmpty()) {
                                    Text(
                                        "Belum ada foto khusus ditambahkan. Bagian tanpa foto akan tampil bersih tanpa ruang kosong.",
                                        fontFamily = InterFontFamily,
                                        fontSize = 12.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    mediaAssets.forEach { asset ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                AsyncImage(
                                                    model = asset.photoUrl,
                                                    contentDescription = asset.label,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .size(56.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                )
                                                Spacer(Modifier.width(12.dp))
                                                Column(Modifier.weight(1f)) {
                                                    Text(asset.targetKey, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = extra.activeAccent)
                                                    Text(asset.label, fontFamily = InterFontFamily, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(asset.category, fontFamily = InterFontFamily, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                IconButton(onClick = { viewModel.deleteMediaAsset(asset.targetKey) }) {
                                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus foto")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                AdminTab.CSV -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extra.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Impor Google Spreadsheet (CSV)", fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                                Text(
                                    "Pilih jenis data (termasuk Foto Media & Binding Sel), salin header template ke Google Sheets, lalu tempel tautan CSV atau link /edit spreadsheet.",
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(CsvSheetTemplates.allTargetTypes) { (code, label) ->
                                        FilterChip(
                                            selected = targetType == code,
                                            onClick = { targetType = code },
                                            label = { Text(label, fontSize = 11.5.sp) }
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = { copyTemplate(CsvSheetTemplates.headerTemplateFor(targetType)) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Salin Header CSV Template", fontSize = 13.sp)
                                }

                                OutlinedTextField(
                                    value = sheetName,
                                    onValueChange = { sheetName = it },
                                    label = { Text("Nama Sheet (mis. Injil Yohanes)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("admin_sheet_name")
                                )
                                OutlinedTextField(
                                    value = subCategory,
                                    onValueChange = { subCategory = it },
                                    label = { Text("Sub-kategori / Kode Kitab (opsional)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = csvUrl,
                                    onValueChange = { csvUrl = it },
                                    label = { Text("Tautan Google Sheet CSV atau /edit (https://...)") },
                                    modifier = Modifier.fillMaxWidth().testTag("admin_csv_url")
                                )

                                Button(
                                    onClick = { viewModel.previewCsvUrl(csvUrl) },
                                    enabled = !csvLoading && csvUrl.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(containerColor = extra.activeAccent, contentColor = extra.onActiveAccent),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_preview_csv_button")
                                ) {
                                    if (csvLoading) {
                                        CircularProgressIndicator(Modifier.size(20.dp), color = extra.onActiveAccent, strokeWidth = 2.dp)
                                    } else {
                                        Text("Ambil & Validasi CSV")
                                    }
                                }

                                csvPreview?.let { preview ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = extra.liturgical.heroFill,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                "Siap Diimpor: ${preview.rows.size} baris · ${preview.headers.size} kolom",
                                                fontFamily = InterFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = extra.liturgical.heroInk
                                            )
                                            Text(
                                                "Kolom: ${preview.headers.joinToString(", ")}",
                                                fontFamily = InterFontFamily,
                                                fontSize = 11.sp,
                                                color = extra.liturgical.heroInkMuted
                                            )
                                            preview.warnings.take(3).forEach { w ->
                                                Text("⚠ $w", fontSize = 11.sp, color = extra.liturgical.heroInk)
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                OutlinedButton(onClick = { viewModel.clearCsvPreview() }, modifier = Modifier.weight(1f)) {
                                                    Text("Batal", color = extra.liturgical.heroInk)
                                                }
                                                Button(
                                                    onClick = {
                                                        viewModel.commitCsvImport(
                                                            name = sheetName.ifBlank { targetType },
                                                            targetType = targetType,
                                                            subCategory = subCategory,
                                                            csvUrl = csvUrl
                                                        )
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = extra.liturgical.heroInk, contentColor = extra.liturgical.heroFill),
                                                    modifier = Modifier.weight(1f).testTag("admin_commit_csv_button")
                                                ) { Text("Terbitkan") }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extra.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Daftar Sumber Spreadsheet", fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                when (val s = sourcesState) {
                                    is UiState.Loading -> CircularProgressIndicator(Modifier.size(22.dp))
                                    is UiState.Error -> Text(s.message, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                                    is UiState.Success -> {
                                        if (s.data.isEmpty()) {
                                            Text("Belum ada tautan Google Spreadsheet tersimpan.", fontFamily = InterFontFamily, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        } else {
                                            s.data.forEach { src ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(Modifier.weight(1f)) {
                                                        Text(src.name, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                        Text("${CsvSheetTemplates.labelFor(src.targetType)} · ${src.rowCount} baris", fontSize = 12.sp, color = extra.activeAccent)
                                                    }
                                                    IconButton(onClick = { viewModel.deleteSheetSource(src.id) }) {
                                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus sumber")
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

                AdminTab.OTHER -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extra.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Terbitkan Pengumuman Cepat", fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                OutlinedTextField(value = annTitle, onValueChange = { annTitle = it }, label = { Text("Judul") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = annCategory, onValueChange = { annCategory = it }, label = { Text("Kategori") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = annBody, onValueChange = { annBody = it }, label = { Text("Isi Pengumuman") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("Sematkan di atas", fontSize = 13.sp)
                                    Switch(checked = annPinned, onCheckedChange = { annPinned = it })
                                }
                                Button(
                                    onClick = {
                                        viewModel.publishAnnouncement(annTitle, annCategory, annBody, annPinned)
                                        annTitle = ""; annBody = ""
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = extra.activeAccent, contentColor = extra.onActiveAccent),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) { Text("Terbitkan Pengumuman") }
                            }
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extra.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Perbarui Info Persembahan Kasih", fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                OutlinedTextField(
                                    value = offeringDetails,
                                    onValueChange = { offeringDetails = it },
                                    label = { Text("Detail Transfer / Kontak Resmi") },
                                    modifier = Modifier.fillMaxWidth(),
                                    minLines = 2
                                )
                                Button(
                                    onClick = { viewModel.saveAppConfig(appConfig.copy(offeringDetails = offeringDetails)) },
                                    colors = ButtonDefaults.buttonColors(containerColor = extra.activeAccent, contentColor = extra.onActiveAccent),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) { Text("Simpan Perubahan") }
                            }
                        }
                    }
                }
            }
        }
    }
}
