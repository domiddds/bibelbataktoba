package com.example.ui

import androidx.compose.runtime.Immutable

/**
 * Navigation routes covering the 3 floating-footer tabs and every unnumbered
 * heading & sub-item in the swipe-from-left sidebar menu.
 */
sealed interface AppRoute {
    // Floating Footer Primary Tabs
    data object Beranda : AppRoute
    data class Alkitab(val initialTestament: String = "ALL", val initialBookCode: String? = null, val initialChapter: Int? = null) : AppRoute
    data object PerayaanIbadah : AppRoute

    // Drawer: Kalender Liturgi
    data object KalenderLiturgi : AppRoute
    data class ArtiWarnaLiturgi(val initialTab: String = "WARNA") : AppRoute // WARNA, TAHUN, SIKLUS, SANTO

    // Drawer: Ibadat sub-screens
    data object KumpulanDoa : AppRoute
    data object DoaRosario : AppRoute
    data object DoaNovena : AppRoute
    data class WorshipGuide(val guideType: String) : AppRoute // EUKARISTI, LITURGI_SABDA, TEKS_MISA

    // Drawer: Magisterium (Tria Munera)
    data class Magisterium(val munus: String, val initialCategory: String? = null) : AppRoute // DOCENDI, REGENDI, SANCTIFICANDI

    // Drawer: Buku Lagu
    data class BukuLagu(val book: String) : AppRoute // PUJI_SYUKUR, MADAH_BAKTI, BETK

    // Drawer: Gereja Katolik di Indonesia
    data class GerejaIndonesia(val initialTab: String = "KWI") : AppRoute // KWI, KEUSKUPAN, KONGREGASI, KARYA, AWAM

    // Drawer: Pengumuman
    data object Pengumuman : AppRoute

    // Drawer: Aplikasi
    data object Pengaturan : AppRoute
    data object PengembangAplikasi : AppRoute
    data object PersembahanKasih : AppRoute

    // Quick access sheets/screens
    data object Profile : AppRoute
    data object FavoritSaya : AppRoute
    data object AdminStudio : AppRoute
}

@Immutable
enum class FooterTab(val route: AppRoute) {
    BERANDA(AppRoute.Beranda),
    ALKITAB(AppRoute.Alkitab()),
    KALENDER_LITURGI(AppRoute.KalenderLiturgi),
    PERAYAAN_IBADAH(AppRoute.PerayaanIbadah)
}
