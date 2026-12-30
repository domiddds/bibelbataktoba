package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Sanctuary Dark Foundations (from Beranda reference mockup)
val SanctuaryBg = Color(0xFF111110)
val SanctuarySurface = Color(0xFF1C1C1B)
val SanctuarySurfaceElevated = Color(0xFF232321)
val SanctuaryBorder = Color(0xFF2E2E2C)
val SanctuaryOnBg = Color(0xFFF4F1EA)
val SanctuaryOnBgMuted = Color(0xFFA9A59B)
val SanctuaryFooterBg = Color(0xEB1A1A18)

// Light Parchment Mode Foundations (optional toggle in Pengaturan)
val ParchmentBg = Color(0xFFFAF7F1)
val ParchmentSurface = Color(0xFFFFFFFF)
val ParchmentSurfaceElevated = Color(0xFFF2ECE0)
val ParchmentBorder = Color(0xFFE3DBCC)
val ParchmentOnBg = Color(0xFF1E1B16)
val ParchmentOnBgMuted = Color(0xFF6B655B)
val ParchmentFooterBg = Color(0xF0FFFFFF)

/**
 * Dynamic Catholic Liturgical Color Palettes matching the reference mockup:
 * - Hero card uses a luminous soft fill with deep espresso/pine/plum/burgundy ink.
 * - Dark sanctuary UI uses a crisp tinted liturgical accent for avatar ring,
 *   "Dengarkan bacaan" button, and active floating-footer pill.
 */
data class LiturgicalPalette(
    val code: String,
    val labelId: String,
    val labelBt: String,
    val labelEn: String,
    val labelLa: String,
    val heroFill: Color,
    val heroInk: Color,
    val heroInkMuted: Color,
    val heroAccentDot: Color,
    val accentOnDark: Color,
    val onAccentOnDark: Color,
    val accentOnLight: Color,
    val onAccentOnLight: Color,
    val calendarDot: Color,
    val meaningId: String
)

val LiturgicalWhite = LiturgicalPalette(
    code = "PUTIH",
    labelId = "Putih",
    labelBt = "Bontar",
    labelEn = "White / Gold",
    labelLa = "Albus",
    heroFill = Color(0xFFF5E9C0),
    heroInk = Color(0xFF2A2314),
    heroInkMuted = Color(0xFF5A4E33),
    heroAccentDot = Color(0xFF4F4329),
    accentOnDark = Color(0xFFF2DE9B),
    onAccentOnDark = Color(0xFF261F0E),
    accentOnLight = Color(0xFF8C6B14),
    onAccentOnLight = Color(0xFFFFFFFF),
    calendarDot = Color(0xFFE6CE81),
    meaningId = "Lambang kemuliaan, sukacita, kesucian, dan kemenangan Kristus atas maut. Digunakan pada Masa Natal, Masa Paskah, dan Hari Raya Tuhan, Maria, serta para kudus non-martir."
)

val LiturgicalGreen = LiturgicalPalette(
    code = "HIJAU",
    labelId = "Hijau",
    labelBt = "Rata",
    labelEn = "Green",
    labelLa = "Viridis",
    heroFill = Color(0xFFCBE0CE),
    heroInk = Color(0xFF122719),
    heroInkMuted = Color(0xFF33523D),
    heroAccentDot = Color(0xFF225433),
    accentOnDark = Color(0xFFA7D1B0),
    onAccentOnDark = Color(0xFF102416),
    accentOnLight = Color(0xFF2B5B3F),
    onAccentOnLight = Color(0xFFFFFFFF),
    calendarDot = Color(0xFF69A878),
    meaningId = "Lambang pengharapan, pertumbuhan rohani, dan kesetiaan hidup sehari-hari bersama Kristus selama Masa Biasa."
)

val LiturgicalViolet = LiturgicalPalette(
    code = "UNGU",
    labelId = "Ungu",
    labelBt = "Rara Tua",
    labelEn = "Violet",
    labelLa = "Violaceus",
    heroFill = Color(0xFFDFCFE8),
    heroInk = Color(0xFF26132D),
    heroInkMuted = Color(0xFF4E355A),
    heroAccentDot = Color(0xFF5D346E),
    accentOnDark = Color(0xFFCFAEE0),
    onAccentOnDark = Color(0xFF25122D),
    accentOnLight = Color(0xFF5B3566),
    onAccentOnLight = Color(0xFFFFFFFF),
    calendarDot = Color(0xFF9F73B3),
    meaningId = "Lambang pertobatan, matiraga, penantian penuh harapan, dan doa yang mendalam pada Masa Adven serta Masa Prapaskah."
)

val LiturgicalRed = LiturgicalPalette(
    code = "MERAH",
    labelId = "Merah",
    labelBt = "Rara",
    labelEn = "Red",
    labelLa = "Ruber",
    heroFill = Color(0xFFEED0CE),
    heroInk = Color(0xFF321012),
    heroInkMuted = Color(0xFF633134),
    heroAccentDot = Color(0xFF8C242B),
    accentOnDark = Color(0xFFE89A9A),
    onAccentOnDark = Color(0xFF311012),
    accentOnLight = Color(0xFF8C242B),
    onAccentOnLight = Color(0xFFFFFFFF),
    calendarDot = Color(0xFFD15B60),
    meaningId = "Lambang api Roh Kudus dan darah kesaksian iman. Digunakan pada Minggu Palma, Jumat Agung, Pentakosta, dan peringatan para martir."
)

val LiturgicalRose = LiturgicalPalette(
    code = "MERAH_MUDA",
    labelId = "Merah Muda",
    labelBt = "Rara Muda",
    labelEn = "Rose",
    labelLa = "Rosaceus",
    heroFill = Color(0xFFF3D5E0),
    heroInk = Color(0xFF351522),
    heroInkMuted = Color(0xFF633749),
    heroAccentDot = Color(0xFF9A3E5F),
    accentOnDark = Color(0xFFE8A9BF),
    onAccentOnDark = Color(0xFF331420),
    accentOnLight = Color(0xFFA44E6B),
    onAccentOnLight = Color(0xFFFFFFFF),
    calendarDot = Color(0xFFD97D9B),
    meaningId = "Lambang sukacita di tengah penantian dan pertobatan, khusus dikenakan pada Minggu Adven III (Gaudete) dan Minggu Prapaskah IV (Laetare)."
)

fun liturgicalPaletteFor(code: String): LiturgicalPalette = when (code.uppercase()) {
    "HIJAU", "GREEN" -> LiturgicalGreen
    "UNGU", "VIOLET", "PURPLE" -> LiturgicalViolet
    "MERAH", "RED" -> LiturgicalRed
    "MERAH_MUDA", "ROSE", "PINK" -> LiturgicalRose
    else -> LiturgicalWhite
}
