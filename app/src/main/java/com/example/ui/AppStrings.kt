package com.example.ui

import com.example.data.AppLanguage

/**
 * Centralized UI localization helper supporting ID, BT, EN, and LA.
 * Also provides dual-language Indonesian subtitles when Latin + Indonesian mode is active.
 */
object AppStrings {
    fun greeting(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Horas jala gabe,"
        AppLanguage.ENGLISH -> "Blessings,"
        AppLanguage.LATIN -> "Pax Domini,"
        AppLanguage.INDONESIAN -> "Berkah Dalem,"
    }

    fun navHome(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Jabu"
        AppLanguage.ENGLISH -> "Home"
        AppLanguage.LATIN -> "Domus"
        AppLanguage.INDONESIAN -> "Beranda"
    }

    fun navBible(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Bibel"
        AppLanguage.ENGLISH -> "Holy Scripture"
        AppLanguage.LATIN -> "Sacra Scriptura"
        AppLanguage.INDONESIAN -> "Kitab Suci"
    }

    fun navCalendar(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Kalender Liturgi"
        AppLanguage.ENGLISH -> "Liturgical Calendar"
        AppLanguage.LATIN -> "Calendarium Liturgicum"
        AppLanguage.INDONESIAN -> "Kalender Liturgi"
    }

    fun navWorship(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Parpunguan"
        AppLanguage.ENGLISH -> "Worship"
        AppLanguage.LATIN -> "Cultus"
        AppLanguage.INDONESIAN -> "Ibadah"
    }

    fun headingWordOfGod(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Hata ni Debata"
        AppLanguage.ENGLISH -> "Word of God"
        AppLanguage.LATIN -> "Verbum Dei"
        AppLanguage.INDONESIAN -> "Firman Allah"
    }

    fun headingMagisterium(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Magisterium dohot Poda ni Huria Katolik"
        AppLanguage.ENGLISH -> "Magisterium and Catholic Teaching"
        AppLanguage.LATIN -> "Magisterium et Doctrina Ecclesiae"
        AppLanguage.INDONESIAN -> "Magisterium dan Ajaran Gereja Katolik"
    }

    fun headingHymnal(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Buku Ende"
        AppLanguage.ENGLISH -> "Hymnal"
        AppLanguage.LATIN -> "Liber Cantuum"
        AppLanguage.INDONESIAN -> "Buku Lagu"
    }

    fun headingAnnouncements(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Barita"
        AppLanguage.ENGLISH -> "Announcements"
        AppLanguage.LATIN -> "Nuntii"
        AppLanguage.INDONESIAN -> "Pengumuman"
    }

    fun headingApp(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Aplikasi"
        AppLanguage.ENGLISH -> "Application"
        AppLanguage.LATIN -> "Applicatio"
        AppLanguage.INDONESIAN -> "Aplikasi"
    }

    fun subOldTestament(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Padan na Robi"
        AppLanguage.ENGLISH -> "Old Testament"
        AppLanguage.LATIN -> "Vetus Testamentum"
        AppLanguage.INDONESIAN -> "Perjanjian Lama"
    }

    fun subDeutero(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Deutrokanonika"
        AppLanguage.ENGLISH -> "Deuterocanonical"
        AppLanguage.LATIN -> "Deuterocanonici"
        AppLanguage.INDONESIAN -> "Deutrokanonika"
    }

    fun subNewTestament(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Padan na Imbaru"
        AppLanguage.ENGLISH -> "New Testament"
        AppLanguage.LATIN -> "Novum Testamentum"
        AppLanguage.INDONESIAN -> "Perjanjian Baru"
    }

    fun chapterLabel(lang: AppLanguage, chapter: Int): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Bindu $chapter"
        AppLanguage.ENGLISH -> "Chapter $chapter"
        AppLanguage.LATIN -> "Capitulum $chapter"
        AppLanguage.INDONESIAN -> "Pasal $chapter"
    }

    fun chapterUnit(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "bindu"
        AppLanguage.ENGLISH -> "chapters"
        AppLanguage.LATIN -> "capitula"
        AppLanguage.INDONESIAN -> "pasal"
    }

    fun verseUnit(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "ayat"
        AppLanguage.ENGLISH -> "verses"
        AppLanguage.LATIN -> "versus"
        AppLanguage.INDONESIAN -> "ayat"
    }

    fun readingsToday(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Sijahaon Sadarion"
        AppLanguage.ENGLISH -> "Today's Readings"
        AppLanguage.LATIN -> "Lectiones Hodiernae"
        AppLanguage.INDONESIAN -> "Bacaan Hari Ini"
    }

    fun verseToday(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Ayat Sadarion"
        AppLanguage.ENGLISH -> "Verse of the Day"
        AppLanguage.LATIN -> "Versus Diei"
        AppLanguage.INDONESIAN -> "Ayat Hari Ini"
    }

    fun listenReadings(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Tangihon sijahaon"
        AppLanguage.ENGLISH -> "Listen to readings"
        AppLanguage.LATIN -> "Audi lectiones"
        AppLanguage.INDONESIAN -> "Dengarkan bacaan"
    }

    fun bookListTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Daftar Bibel"
        AppLanguage.ENGLISH -> "List of Books"
        AppLanguage.LATIN -> "Index Librorum"
        AppLanguage.INDONESIAN -> "Daftar Kitab Suci"
    }

    fun headingLiturgy(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Liturgi"
        AppLanguage.ENGLISH -> "Liturgy"
        AppLanguage.LATIN -> "Liturgia"
        AppLanguage.INDONESIAN -> "Liturgi"
    }

    fun liturgicalColorsTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Warna Liturgi"
        AppLanguage.ENGLISH -> "Liturgical Colors"
        AppLanguage.LATIN -> "Colores Liturgici"
        AppLanguage.INDONESIAN -> "Warna Liturgi"
    }

    fun liturgicalYearTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Taon Liturgi"
        AppLanguage.ENGLISH -> "Liturgical Year"
        AppLanguage.LATIN -> "Annus Liturgicus"
        AppLanguage.INDONESIAN -> "Tahun Liturgi"
    }

    fun liturgicalCycleTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Siklus Liturgi"
        AppLanguage.ENGLISH -> "Liturgical Cycle"
        AppLanguage.LATIN -> "Cyclus Liturgicus"
        AppLanguage.INDONESIAN -> "Siklus Liturgi"
    }

    fun saintsCelebrationTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Perayaan Orang Kudus"
        AppLanguage.ENGLISH -> "Celebration of the Saints"
        AppLanguage.LATIN -> "Celebratio Sanctorum"
        AppLanguage.INDONESIAN -> "Perayaan Orang Kudus"
    }

    fun prayersTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Punguan Tangiang"
        AppLanguage.ENGLISH -> "Prayers"
        AppLanguage.LATIN -> "Orationes"
        AppLanguage.INDONESIAN -> "Kumpulan Doa"
    }

    fun rosaryTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Tangiang Rosario"
        AppLanguage.ENGLISH -> "Rosary"
        AppLanguage.LATIN -> "Rosarium"
        AppLanguage.INDONESIAN -> "Doa Rosario"
    }

    fun novenaTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Tangiang Novena"
        AppLanguage.ENGLISH -> "Novena"
        AppLanguage.LATIN -> "Novena"
        AppLanguage.INDONESIAN -> "Doa Novena"
    }

    fun eucharistTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Tata Perayaan Ekaristi"
        AppLanguage.ENGLISH -> "Order of Mass"
        AppLanguage.LATIN -> "Ordo Missae"
        AppLanguage.INDONESIAN -> "Tata Perayaan Ekaristi"
    }

    fun liturgyWordTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Tata Perayaan Liturgi Sabda"
        AppLanguage.ENGLISH -> "Liturgy of the Word"
        AppLanguage.LATIN -> "Liturgia Verbi"
        AppLanguage.INDONESIAN -> "Tata Perayaan Liturgi Sabda"
    }

    fun massTextsTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Teks Misa"
        AppLanguage.ENGLISH -> "Mass Texts"
        AppLanguage.LATIN -> "Textus Missae"
        AppLanguage.INDONESIAN -> "Teks Misa"
    }

    fun settingsTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Pengaturan"
        AppLanguage.ENGLISH -> "Settings"
        AppLanguage.LATIN -> "Optiones"
        AppLanguage.INDONESIAN -> "Pengaturan"
    }

    fun profileTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Profil"
        AppLanguage.ENGLISH -> "Profile"
        AppLanguage.LATIN -> "Profilum"
        AppLanguage.INDONESIAN -> "Profil"
    }

    fun developerTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Pengembang Aplikasi"
        AppLanguage.ENGLISH -> "App Developer"
        AppLanguage.LATIN -> "Auctor Applicationis"
        AppLanguage.INDONESIAN -> "Pengembang Aplikasi"
    }

    fun offeringTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Pelean Holong"
        AppLanguage.ENGLISH -> "Love Offering"
        AppLanguage.LATIN -> "Oblatio Caritatis"
        AppLanguage.INDONESIAN -> "Persembahan Kasih"
    }

    fun headingCatholicChurchId(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Huria Katolik di Indonesia"
        AppLanguage.ENGLISH -> "Catholic Church in Indonesia"
        AppLanguage.LATIN -> "Ecclesia Catholica in Indonesia"
        AppLanguage.INDONESIAN -> "Gereja Katolik di Indonesia"
    }

    fun kwiTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Bishops' Conference of Indonesia (KWI)"
        AppLanguage.LATIN -> "Conferentia Episcoporum Indonesiae (KWI)"
        else -> "Konferensi Wali Gereja Indonesia"
    }

    fun keuskupanTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.BATAK_TOBA -> "Keuskupan di Indonesia"
        AppLanguage.ENGLISH -> "Dioceses in Indonesia"
        AppLanguage.LATIN -> "Dioeceses in Indonesia"
        AppLanguage.INDONESIAN -> "Keuskupan di Indonesia"
    }

    fun kongregasiTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Congregations and Religious Orders"
        AppLanguage.LATIN -> "Congregationes et Ordines Religiosi"
        else -> "Kongregasi dan Persaudaraan Biara"
    }

    fun karyaTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Education, Social and Health Works"
        AppLanguage.LATIN -> "Opera Educationis, Socialia et Sanitatis"
        else -> "Karya Pendidikan, Sosial dan Kesehatan"
    }

    fun awamTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Laity and Organizations"
        AppLanguage.LATIN -> "Laici et Consociationes"
        else -> "Kaum Awam dan Organisasi"
    }

    fun magisteriumCategoryTitle(category: String?, lang: AppLanguage): String = when (category?.uppercase()) {
        "DOCTRINE" -> if (lang == AppLanguage.LATIN) "Doctrina" else "Doctrine"
        "DOGMA" -> "Dogma"
        "KATEKISMUS", "CCC", "KOMPENDIUM" -> when (lang) {
            AppLanguage.LATIN -> "Catechismus (CCC)"
            AppLanguage.ENGLISH -> "Catechism (CCC)"
            else -> "Katekismus (CCC)"
        }
        "COCL_KHK", "HUKUM_KANONIK" -> when (lang) {
            AppLanguage.LATIN -> "Codex Iuris Canonici"
            AppLanguage.ENGLISH -> "Canon Law (CIC)"
            else -> "Hukum Kanonik"
        }
        "LITURGI", "SAKRAMEN", "SACRAMENTS" -> when (lang) {
            AppLanguage.LATIN -> "Sacramenta"
            AppLanguage.ENGLISH -> "Sacraments"
            AppLanguage.BATAK_TOBA -> "Sakramen"
            AppLanguage.INDONESIAN -> "Sakramen"
        }
        "DOKUMEN_LITURGI", "LITURGY_NORM" -> when (lang) {
            AppLanguage.LATIN -> "Documenta Liturgica"
            AppLanguage.ENGLISH -> "Liturgical Documents"
            else -> "Dokumen Liturgi"
        }
        else -> when (lang) {
            AppLanguage.LATIN -> "Catechismus (CCC)"
            AppLanguage.ENGLISH -> "Catechism (CCC)"
            else -> "Katekismus (CCC)"
        }
    }

    fun magisteriumCategoryTitleId(category: String?): String = when (category?.uppercase()) {
        "DOCTRINE" -> "Doctrine"
        "DOGMA" -> "Dogma"
        "KATEKISMUS", "CCC", "KOMPENDIUM" -> "Katekismus (CCC)"
        "COCL_KHK", "HUKUM_KANONIK" -> "Hukum Kanonik"
        "LITURGI", "SAKRAMEN", "SACRAMENTS" -> "Sakramen"
        "DOKUMEN_LITURGI", "LITURGY_NORM" -> "Dokumen Liturgi"
        else -> "Katekismus (CCC)"
    }

    fun liturgicalRankLabel(rank: String, lang: AppLanguage): String {
        val r = rank.trim()
        return when (lang) {
            AppLanguage.ENGLISH -> when (r.lowercase()) {
                "hari raya" -> "Solemnity"
                "pesta" -> "Feast"
                "peringatan", "peringatan wajib" -> "Memorial"
                "peringatan fakultatif" -> "Optional Memorial"
                "oktaf" -> "Octave"
                "minggu" -> "Sunday"
                "feria" -> "Weekday"
                "trihari suci" -> "Triduum"
                "hari puasa & pantang" -> "Fast & Abstinence"
                else -> r
            }
            AppLanguage.LATIN -> when (r.lowercase()) {
                "hari raya" -> "Sollemnitas"
                "pesta" -> "Festum"
                "peringatan", "peringatan wajib" -> "Memoria"
                "peringatan fakultatif" -> "Memoria ad libitum"
                "oktaf" -> "Octava"
                "minggu" -> "Dominica"
                "feria" -> "Feria"
                "trihari suci" -> "Triduum"
                else -> r
            }
            AppLanguage.BATAK_TOBA -> when (r.lowercase()) {
                "hari raya" -> "Ari Raya"
                "pesta" -> "Pesta"
                "oktaf" -> "Oktaf"
                "minggu" -> "Minggu"
                "feria" -> "Ari Biasa"
                else -> r
            }
            AppLanguage.INDONESIAN -> r
        }
    }

    fun liturgicalColorOnly(colorCode: String, lang: AppLanguage): String = when (colorCode.uppercase()) {
        "PUTIH" -> when (lang) {
            AppLanguage.BATAK_TOBA -> "Bontar"
            AppLanguage.ENGLISH -> "White"
            AppLanguage.LATIN -> "Albus"
            AppLanguage.INDONESIAN -> "Putih"
        }
        "MERAH" -> when (lang) {
            AppLanguage.BATAK_TOBA -> "Rara"
            AppLanguage.ENGLISH -> "Red"
            AppLanguage.LATIN -> "Ruber"
            AppLanguage.INDONESIAN -> "Merah"
        }
        "HIJAU" -> when (lang) {
            AppLanguage.BATAK_TOBA -> "Rata"
            AppLanguage.ENGLISH -> "Green"
            AppLanguage.LATIN -> "Viridis"
            AppLanguage.INDONESIAN -> "Hijau"
        }
        "UNGU" -> when (lang) {
            AppLanguage.BATAK_TOBA -> "Rara Tua"
            AppLanguage.ENGLISH -> "Purple"
            AppLanguage.LATIN -> "Violaceus"
            AppLanguage.INDONESIAN -> "Ungu"
        }
        "MERAH_MUDA" -> when (lang) {
            AppLanguage.BATAK_TOBA -> "Rara Muda"
            AppLanguage.ENGLISH -> "Rose"
            AppLanguage.LATIN -> "Rosaceus"
            AppLanguage.INDONESIAN -> "Merah Muda"
        }
        else -> when (lang) {
            AppLanguage.ENGLISH -> "White"
            AppLanguage.LATIN -> "Albus"
            AppLanguage.BATAK_TOBA -> "Bontar"
            AppLanguage.INDONESIAN -> "Putih"
        }
    }

    fun liturgicalCycleShort(sundayCycle: String, weekdayCycle: String, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Year $sundayCycle · Cycle $weekdayCycle"
        AppLanguage.LATIN -> "Annus $sundayCycle · Cyclus $weekdayCycle"
        AppLanguage.BATAK_TOBA -> "Taon $sundayCycle · Siklus $weekdayCycle"
        AppLanguage.INDONESIAN -> "Tahun $sundayCycle · Siklus $weekdayCycle"
    }
}
