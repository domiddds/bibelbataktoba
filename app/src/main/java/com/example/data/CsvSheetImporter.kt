package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

data class CsvParsePreview(
    val headers: List<String>,
    val rows: List<Map<String, String>>,
    val warnings: List<String>
)

object CsvSheetTemplates {
    val allTargetTypes = listOf(
        "BIBLE_NAMES" to "Nama & Terjemahan Kitab (73 Kitab)",
        "BIBLE_BOOK" to "Ayat Kitab Suci (per Kitab)",
        "DAILY_READINGS" to "Bacaan Harian (A-B-C / I-II)",
        "SAINTS" to "Daftar Santo/Santa",
        "PRAYERS" to "Doa, Rosario & Novena",
        "WORSHIP_GUIDES" to "Ekaristi / Liturgi Sabda / Teks Misa",
        "MAGISTERIUM" to "Magisterium (Docendi/Regendi/Sanctificandi)",
        "HYMNBOOK" to "Buku Lagu (PS / MB / BETK)",
        "ANNOUNCEMENTS" to "Pengumuman",
        "MEDIA_PHOTOS" to "Foto Kalender, Bacaan & Buku Lagu",
        "SHEET_CELLS" to "Koneksi Sel (mis. C45)"
    )

    fun headerTemplateFor(targetType: String): String = when (targetType) {
        "BIBLE_NAMES" -> "code,testament,order_index,chapter_count,name_bt,name_id,name_en,name_la"
        "BIBLE_BOOK" -> "book_code,chapter,verse,heading,text_bt,text_id,text_en,text_la"
        "DAILY_READINGS" -> "date_or_key,sunday_cycle,weekday_cycle,season,color,rank,explanation,first_ref,first_text,psalm_ref,psalm_text,second_ref,second_text,gospel_ref,gospel_text,title_bt,title_id,title_en,title_la"
        "SAINTS" -> "month,day,rank,color,name_bt,name_id,name_en,name_la,bio_bt,bio_id,bio_en,bio_la,patronage"
        "PRAYERS" -> "id,type,day_or_order,time_hint,title_bt,title_id,title_en,title_la,body_bt,body_id,body_en,body_la"
        "WORSHIP_GUIDES" -> "guide_type,step_order,part,role,posture,title_bt,title_id,title_en,title_la,body_bt,body_id,body_en,body_la"
        "MAGISTERIUM" -> "munus,category,doc_code,number,section,title_bt,title_id,title_en,title_la,body_bt,body_id,body_en,body_la"
        "HYMNBOOK" -> "book,number,category,title,refrain,verses,language_code,notes"
        "ANNOUNCEMENTS" -> "id,category,pinned,date,title,body,link_target"
        "MEDIA_PHOTOS" -> "target_key,category,label,photo_url"
        "SHEET_CELLS" -> "target_key,cell_ref,gid,label,value"
        else -> "id,title,body"
    }

    fun labelFor(targetType: String): String =
        allTargetTypes.firstOrNull { it.first == targetType }?.second ?: targetType
}

/**
 * Fetches published Google Spreadsheet CSV links over HTTPS and parses RFC 4180 CSV
 * supporting quoted fields, embedded commas, escaped quotes (""), and multiline cells.
 */
class CsvSheetImporter(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()
) {
    fun validateCsvUrl(url: String): Result<String> {
        val converted = SheetCellEngine.toCsvExportUrl(url)
        if (!converted.startsWith("https://")) {
            return Result.failure(IllegalArgumentException("Tautan CSV harus diawali https://"))
        }
        val lower = converted.lowercase()
        val isGoogleSheet = lower.contains("docs.google.com/spreadsheets") ||
            lower.contains("googleusercontent.com") ||
            lower.contains("output=csv") ||
            lower.contains("format=csv") ||
            lower.endsWith(".csv")
        if (!isGoogleSheet) {
            return Result.failure(
                IllegalArgumentException("Gunakan tautan Google Spreadsheet 'Publikasikan ke web' format CSV.")
            )
        }
        return Result.success(converted)
    }

    suspend fun fetchAndParse(url: String): Result<CsvParsePreview> = withContext(Dispatchers.IO) {
        val validUrl = validateCsvUrl(url).getOrElse { return@withContext Result.failure(it) }
        try {
            val request = Request.Builder()
                .url(validUrl)
                .header("Accept", "text/csv,text/plain,*/*")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("Gagal mengunduh CSV (HTTP ${response.code}). Pastikan sheet sudah dipublikasikan.")
                    )
                }
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) {
                    return@withContext Result.failure(IllegalStateException("Isi CSV kosong."))
                }
                Result.success(parseCsv(body))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun parseCsv(rawCsv: String): CsvParsePreview {
        val cleaned = rawCsv.removePrefix("\uFEFF")
        val table = mutableListOf<List<String>>()
        val currentRow = mutableListOf<String>()
        val cell = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < cleaned.length) {
            val ch = cleaned[i]
            when {
                inQuotes -> {
                    if (ch == '"') {
                        if (i + 1 < cleaned.length && cleaned[i + 1] == '"') {
                            cell.append('"')
                            i++
                        } else {
                            inQuotes = false
                        }
                    } else {
                        cell.append(ch)
                    }
                }
                ch == '"' -> inQuotes = true
                ch == ',' -> {
                    currentRow.add(cell.toString().trim())
                    cell.setLength(0)
                }
                ch == '\n' -> {
                    currentRow.add(cell.toString().trim())
                    cell.setLength(0)
                    if (currentRow.any { it.isNotEmpty() }) {
                        table.add(currentRow.toList())
                    }
                    currentRow.clear()
                }
                ch == '\r' -> Unit
                else -> cell.append(ch)
            }
            i++
        }
        currentRow.add(cell.toString().trim())
        if (currentRow.any { it.isNotEmpty() }) {
            table.add(currentRow.toList())
        }

        if (table.isEmpty()) {
            return CsvParsePreview(emptyList(), emptyList(), listOf("Tidak ada baris data ditemukan."))
        }
        val headers = table.first().map { it.lowercase().trim() }
        val warnings = mutableListOf<String>()
        val rows = mutableListOf<Map<String, String>>()
        table.drop(1).forEachIndexed { idx, cols ->
            if (cols.size < headers.size) {
                warnings.add("Baris ${idx + 2} memiliki ${cols.size} kolom (diharapkan ${headers.size}).")
            }
            val map = buildMap {
                headers.forEachIndexed { colIdx, key ->
                    if (key.isNotBlank()) put(key, cols.getOrNull(colIdx).orEmpty())
                }
            }
            rows.add(map)
        }
        return CsvParsePreview(headers, rows, warnings)
    }
}
