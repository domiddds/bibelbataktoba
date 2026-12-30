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
    heroFill = Color(0xFF235238),
    heroInk = Color(0xFFF6FBF7),
    heroInkMuted = Color(0xFFCDE3D4),
    heroAccentDot = Color(0xFFE0F0E4),
    accentOnDark = Color(0xFF8FD1A2),
    onAccentOnDark = Color(0xFF0F2617),
    accentOnLight = Color(0xFF235238),
    onAccentOnLight = Color(0xFFFFFFFF),
    calendarDot = Color(0xFF5FB075),
    meaningId = "Lambang pengharapan, pertumbuhan rohani, dan kesetiaan hidup sehari-hari bersama Kristus selama Masa Biasa."
)

val LiturgicalViolet = LiturgicalPalette(
    code = "UNGU",
    labelId = "Ungu",
    labelBt = "Rara Tua",
    labelEn = "Violet",
    labelLa = "Violaceus",
    heroFill = Color(0xFF523061),
    heroInk = Color(0xFFFAF5FC),
    heroInkMuted = Color(0xFFE0D0E8),
    heroAccentDot = Color(0xFFEDDFF5),
    accentOnDark = Color(0xFFD2AEE3),
    onAccentOnDark = Color(0xFF25122D),
    accentOnLight = Color(0xFF523061),
    onAccentOnLight = Color(0xFFFFFFFF),
    calendarDot = Color(0xFFA473BA),
    meaningId = "Lambang pertobatan, matiraga, penantian penuh harapan, dan doa yang mendalam pada Masa Adven serta Masa Prapaskah."
)

val LiturgicalRed = LiturgicalPalette(
    code = "MERAH",
    labelId = "Merah",
    labelBt = "Rara",
    labelEn = "Red",
    labelLa = "Ruber",
    heroFill = Color(0xFF8F2323),
    heroInk = Color(0xFFFFFFFF),
    heroInkMuted = Color(0xFFF4D4D4),
    heroAccentDot = Color(0xFFFFFFFF),
    accentOnDark = Color(0xFFEA8F8F),
    onAccentOnDark = Color(0xFF330F0F),
    accentOnLight = Color(0xFF8F2323),
    onAccentOnLight = Color(0xFFFFFFFF),
    calendarDot = Color(0xFFD95858),
    meaningId = "Lambang api Roh Kudus dan darah kesaksian iman. Digunakan pada Minggu Palma, Jumat Agung, Pentakosta, dan peringatan para martir."
)

val LiturgicalRose = LiturgicalPalette(
    code = "MERAH_MUDA",
    labelId = "Merah Muda",
    labelBt = "Rara Muda",
    labelEn = "Rose",
    labelLa = "Rosaceus",
    heroFill = Color(0xFFAD4E70),
    heroInk = Color(0xFFFFFFFF),
    heroInkMuted = Color(0xFFF8DCE6),
    heroAccentDot = Color(0xFFFFFFFF),
    accentOnDark = Color(0xFFEDA6C0),
    onAccentOnDark = Color(0xFF331420),
    accentOnLight = Color(0xFF9C4363),
    onAccentOnLight = Color(0xFFFFFFFF),
    calendarDot = Color(0xFFE07D9E),
    meaningId = "Lambang sukacita di tengah penantian dan pertobatan, khusus dikenakan pada Minggu Adven III (Gaudete) dan Minggu Prapaskah IV (Laetare)."
)

fun liturgicalPaletteFor(code: String): LiturgicalPalette = when (code.uppercase()) {
    "HIJAU", "GREEN" -> LiturgicalGreen
    "UNGU", "VIOLET", "PURPLE" -> LiturgicalViolet
    "MERAH", "RED" -> LiturgicalRed
    "MERAH_MUDA", "ROSE", "PINK" -> LiturgicalRose
    else -> LiturgicalWhite
}
