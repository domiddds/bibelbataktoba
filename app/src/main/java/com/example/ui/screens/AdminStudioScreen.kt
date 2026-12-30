package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CsvSheetTemplates
import com.example.data.UiState
import com.example.ui.MainViewModel
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalSanctuaryColors
import com.example.ui.theme.LoraFontFamily

@Composable
fun AdminStudioScreen(
    viewModel: MainViewModel,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val extra = LocalSanctuaryColors.current
    val sourcesState by viewModel.sheetSources.collectAsStateWithLifecycle()
    val csvPreview by viewModel.csvPreview.collectAsStateWithLifecycle()
    val csvLoading by viewModel.csvLoading.collectAsStateWithLifecycle()
    val appConfig by viewModel.appConfig.collectAsStateWithLifecycle()

    var sheetName by remember { mutableStateOf("") }
    var targetType by remember { mutableStateOf("BIBLE_BOOK") }
    var subCategory by remember { mutableStateOf("") }
    var csvUrl by remember { mutableStateOf("") }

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
        SubScreenHeader("Admin Studio", "Impor Google Spreadsheet CSV & Kelola Konten", onMenuClick = onOpenDrawer, onBackClick = onBack)

        if (!viewModel.isActualAdmin) {
            Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Text("Akses khusus akun admin.", fontFamily = LoraFontFamily, fontSize = 18.sp)
            }
            return
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Google Sheets CSV Importer
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Impor Google Spreadsheet (CSV)", fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                        Text("Pilih jenis data, salin header template ke Google Sheets, publikasikan sebagai CSV, lalu tempel tautannya di bawah.", fontFamily = InterFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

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
                            label = { Text("Tautan Google Sheet CSV (https://...)") },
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

            // 2. Registered Sheet Sources List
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

            // 3. Quick Publish Announcement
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

            // 4. Edit Persembahan Kasih details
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
