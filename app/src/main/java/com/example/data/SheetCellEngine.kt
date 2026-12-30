package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

data class SheetCellSlotPreset(
    val key: String,
    val label: String,
    val sampleCell: String,
    val hint: String
)

/**
 * Connects the master Google Spreadsheet as a live cell-addressed database.
 * Converts standard Google Sheets edit URLs into CSV export URLs and resolves
 * A1-style coordinates (e.g. "C45", "B12", "AA3") directly from the fetched grid.
 */
object SheetCellEngine {
    const val DEFAULT_MASTER_SHEET_ID = "1ZV64UA-k0kOdgy45mq2OrYBEsxwL3NnHyDxZ6H-I3Jo"
    const val DEFAULT_MASTER_SHEET_URL =
        "https://docs.google.com/spreadsheets/d/1ZV64UA-k0kOdgy45mq2OrYBEsxwL3NnHyDxZ6H-I3Jo/edit?gid=0#gid=0"

    val presetSlots = listOf(
        SheetCellSlotPreset("beranda.title_id", "Judul Perayaan Beranda", "C2", "Mengganti judul perayaan hari ini di Beranda"),
        SheetCellSlotPreset("beranda.date_label", "Label Tanggal Beranda", "C3", "Opsional label tanggal khusus"),
        SheetCellSlotPreset("liturgy.color", "Warna Liturgi Aktif", "C4", "PUTIH / HIJAU / UNGU / MERAH / MERAH_MUDA"),
        SheetCellSlotPreset("liturgy.explanation", "Keterangan Liturgi Hari Ini", "C5", "Ditampilkan di kartu Kalender Liturgi"),
        SheetCellSlotPreset("theme.hex.PUTIH", "Warna Hex: Putih (opsional)", "D2", "Contoh: #F5E9C0"),
        SheetCellSlotPreset("theme.hex.HIJAU", "Warna Hex: Hijau (opsional)", "D3", "Contoh: #235238"),
        SheetCellSlotPreset("theme.hex.UNGU", "Warna Hex: Ungu (opsional)", "D4", "Contoh: #523061"),
        SheetCellSlotPreset("theme.hex.MERAH", "Warna Hex: Merah (opsional)", "D5", "Contoh: #8F2323"),
        SheetCellSlotPreset("theme.hex.MERAH_MUDA", "Warna Hex: Merah Muda", "D6", "Contoh: #AD4E70"),
        SheetCellSlotPreset("verse.JHN_1_1.id", "Ayat Hari Ini (ID)", "E2", "Teks Yoh 1:1 Bahasa Indonesia"),
        SheetCellSlotPreset("verse.JHN_1_1.bt", "Ayat Hari Ini (BT)", "E3", "Teks Yoh 1:1 Hata Batak Toba"),
        SheetCellSlotPreset("verse.JHN_1_1.en", "Ayat Hari Ini (EN)", "E4", "Teks Yoh 1:1 English"),
        SheetCellSlotPreset("verse.JHN_1_1.la", "Ayat Hari Ini (LA)", "E5", "Teks Yoh 1:1 Latina"),
        SheetCellSlotPreset("photo.day.2026-12-29", "Foto Hari/Kalender", "F2", "URL https:// foto perayaan tanggal"),
        SheetCellSlotPreset("photo.hymn.BETK_1", "Foto Lagu BETK 1", "F3", "URL https:// foto untuk lagu/not angka"),
        SheetCellSlotPreset("app.offering_details", "Info Persembahan Kasih", "G2", "Nomor rekening / info dukungan resmi")
    )

    fun extractSheetId(url: String): String? {
        val match = Regex("""/spreadsheets/d/([a-zA-Z0-9_-]+)""").find(url.trim())
        return match?.groupValues?.getOrNull(1)
    }

    fun extractGid(url: String, fallback: String = "0"): String {
        val match = Regex("""[?#&]gid=(\d+)""").find(url.trim())
        return match?.groupValues?.getOrNull(1)?.ifBlank { fallback } ?: fallback
    }

    /**
     * Converts any Google Sheets edit/view/pub link into a clean HTTPS CSV download URL.
     */
    fun toCsvExportUrl(rawUrl: String, explicitGid: String? = null): String {
        val trimmed = rawUrl.trim()
        if (trimmed.contains("output=csv") || trimmed.contains("format=csv")) {
            return trimmed
        }
        val sheetId = extractSheetId(trimmed)
        if (sheetId != null) {
            val gid = explicitGid?.trim()?.takeIf { it.isNotEmpty() && it.all(Char::isDigit) }
                ?: extractGid(trimmed, "0")
            return "https://docs.google.com/spreadsheets/d/$sheetId/export?format=csv&gid=$gid"
        }
        return trimmed
    }

    /**
     * Parses an A1-style cell coordinate (e.g. "C45") into zero-based (rowIndex, colIndex).
     */
    fun parseCellRef(cellRef: String): Pair<Int, Int>? {
        val cleaned = cellRef.trim().uppercase().replace("$", "")
        val match = Regex("""^([A-Z]{1,3})(\d{1,6})$""").matchEntire(cleaned) ?: return null
        val colLetters = match.groupValues[1]
        val rowNum = match.groupValues[2].toIntOrNull() ?: return null
        if (rowNum < 1) return null
        var colIndex = 0
        for (ch in colLetters) {
            colIndex = colIndex * 26 + (ch - 'A' + 1)
        }
        return (rowNum - 1) to (colIndex - 1)
    }

    fun lookupCell(grid: List<List<String>>, cellRef: String): String? {
        val (r, c) = parseCellRef(cellRef) ?: return null
        return grid.getOrNull(r)?.getOrNull(c)?.trim()
    }

    fun validateHttpsImageUrl(raw: String): String? {
        val t = raw.trim()
        if (t.isBlank()) return ""
        return when {
            t.startsWith("https://", ignoreCase = true) -> t.take(1000)
            t.startsWith("file://", ignoreCase = true) -> t.take(1000)
            else -> null
        }
    }

    suspend fun fetchGrid(
        sheetUrl: String,
        gid: String = "0",
        client: OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    ): Result<List<List<String>>> = withContext(Dispatchers.IO) {
        val exportUrl = toCsvExportUrl(sheetUrl, gid)
        if (!exportUrl.startsWith("https://")) {
            return@withContext Result.failure(IllegalArgumentException("Tautan spreadsheet harus diawali https://"))
        }
        val lower = exportUrl.lowercase()
        val allowed = lower.contains("docs.google.com/spreadsheets") ||
            lower.contains("googleusercontent.com") ||
            lower.contains("output=csv") ||
            lower.contains("format=csv") ||
            lower.endsWith(".csv")
        if (!allowed) {
            return@withContext Result.failure(IllegalArgumentException("Gunakan tautan Google Spreadsheet yang valid."))
        }
        try {
            val req = Request.Builder()
                .url(exportUrl)
                .header("Accept", "text/csv,text/plain,*/*")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    val hint = if (resp.code in listOf(401, 403)) {
                        "Akses ditolak (HTTP ${resp.code}). Bagikan sheet sebagai 'Siapa saja yang memiliki tautan dapat melihat' atau Publikasikan ke Web (CSV)."
                    } else {
                        "Gagal memuat spreadsheet (HTTP ${resp.code})."
                    }
                    return@withContext Result.failure(IllegalStateException(hint))
                }
                val body = resp.body?.string().orEmpty()
                if (body.isBlank() || body.trimStart().startsWith("<!DOCTYPE html", ignoreCase = true)) {
                    return@withContext Result.failure(
                        IllegalStateException("Sheet belum dapat diakses sebagai CSV publik. Ubah izin berbagi atau Publikasikan ke Web (CSV).")
                    )
                }
                Result.success(parseRawGrid(body))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Parses RFC 4180 CSV preserving exact empty rows/columns so A1 coordinates (like C45)
     * align identically with Google Sheets.
     */
    fun parseRawGrid(rawCsv: String): List<List<String>> {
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
                    currentRow.add(cell.toString())
                    cell.setLength(0)
                }
                ch == '\n' -> {
                    currentRow.add(cell.toString())
                    cell.setLength(0)
                    table.add(currentRow.toList())
                    currentRow.clear()
                }
                ch == '\r' -> Unit
                else -> cell.append(ch)
            }
            i++
        }
        if (cell.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(cell.toString())
            table.add(currentRow.toList())
        }
        return table
    }
}
