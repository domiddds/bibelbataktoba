package com.example.data

import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

data class LiturgicalDayInfo(
    val dateKey: String,
    val formattedDateId: String,
    val formattedDateShort: String,
    val year: Int,
    val month: Int, // 1..12
    val day: Int,   // 1..31
    val sundayCycle: String, // A, B, C
    val weekdayCycle: String, // I, II
    val seasonNameId: String,
    val defaultTitleId: String,
    val rank: String,
    val colorCode: String, // PUTIH, HIJAU, UNGU, MERAH, MERAH_MUDA
    val isEasterSeason: Boolean,
    val explanation: String,
    val shortDayId: String = "MIN",
    val feastArtKey: String = "SAINT", // NATIVITY, MARTYR, SAINT
    val romanCelebrationId: String = ""
)

/**
 * On-device Catholic liturgical calendar calculator using Gregorian Computus
 * (API 24+ safe using Calendar instead of java.time).
 * Resolves liturgical color, season, feast name, Sunday cycle A/B/C, Weekday cycle I/II,
 * and Angelus vs. Regina Caeli switching completely offline.
 */
object LiturgicalCalendarEngine {

    private val indonesianDays = arrayOf(
        "", "Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"
    )
    private val indonesianMonths = arrayOf(
        "", "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    fun dateKey(year: Int, month: Int, day: Int): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    fun todayInfo(): LiturgicalDayInfo {
        val cal = Calendar.getInstance()
        return infoFor(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun computeEaster(year: Int): Calendar {
        val a = year % 19
        val b = year / 100
        val c = year % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val month = (h + l - 7 * m + 114) / 31
        val day = ((h + l - 7 * m + 114) % 31) + 1
        return calendarAt(year, month, day)
    }

    private fun firstSundayOfAdvent(year: Int): Calendar {
        // Sunday closest to Nov 30
        val nov30 = calendarAt(year, 11, 30)
        val dow = nov30.get(Calendar.DAY_OF_WEEK) // Sun=1 .. Sat=7
        val offset = when (dow) {
            Calendar.SUNDAY -> 0
            Calendar.MONDAY -> -1
            Calendar.TUESDAY -> -2
            Calendar.WEDNESDAY -> -3
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 2
            else -> 1
        }
        nov30.add(Calendar.DAY_OF_YEAR, offset)
        return nov30
    }

    fun calendarAt(year: Int, month: Int, day: Int): Calendar = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month - 1)
        set(Calendar.DAY_OF_MONTH, day)
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    private fun dayDiff(target: Calendar, ref: Calendar): Int {
        val ms = target.timeInMillis - ref.timeInMillis
        return Math.round(ms.toDouble() / (24.0 * 60.0 * 60.0 * 1000.0)).toInt()
    }

    fun infoFor(year: Int, month: Int, day: Int): LiturgicalDayInfo {
        val target = calendarAt(year, month, day)
        val dow = target.get(Calendar.DAY_OF_WEEK)
        val key = dateKey(year, month, day)
        val formattedDate = "${indonesianDays[dow]}, $day ${indonesianMonths[month]} $year"
        val shortDate = "$day ${indonesianMonths[month].take(3)} $year"

        val adventThisYear = firstSundayOfAdvent(year)
        val liturgicalYear = if (target.timeInMillis >= adventThisYear.timeInMillis) year + 1 else year
        val sundayCycle = when (liturgicalYear % 3) {
            1 -> "A"
            2 -> "B"
            else -> "C"
        }
        val weekdayCycle = if (year % 2 == 1) "I" else "II"

        val easter = computeEaster(year)
        val diffFromEaster = dayDiff(target, easter)
        val ashWednesday = (easter.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -46) }
        val palmSunday = (easter.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -7) }
        val pentecost = (easter.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 49) }

        val isAdvent = target.timeInMillis >= adventThisYear.timeInMillis &&
            (month == 11 || (month == 12 && day < 25))
        val isChristmas = (month == 12 && day >= 25) || (month == 1 && day <= 12)
        val isLent = diffFromEaster in -46..-1
        val isEasterSeason = diffFromEaster in 0..49

        // Determine exact feast title, color, rank & season
        val result: Quad<String, String, String, String> = when {
            month == 12 && day == 25 -> Quad("Masa Natal", "Hari Raya Natal Tuhan Kita Yesus Kristus", "Hari Raya", "PUTIH")
            month == 12 && day == 26 -> Quad("Oktaf Natal", "Pesta St. Stefanus, Martir Pertama", "Pesta", "MERAH")
            month == 12 && day == 27 && dow == Calendar.SUNDAY -> Quad("Oktaf Natal", "Pesta Keluarga Kudus: Yesus, Maria, dan Yusuf", "Pesta", "PUTIH")
            month == 12 && day == 27 -> Quad("Oktaf Natal", "Pesta St. Yohanes, Rasul dan Pengarang Injil", "Pesta", "PUTIH")
            month == 12 && day == 28 -> Quad("Oktaf Natal", "Pesta Kanak-kanak Suci, Martir", "Pesta", "MERAH")
            month == 12 && day == 29 -> Quad("Oktaf Natal", "Hari Kelima dalam Oktaf Natal", "Oktaf", "PUTIH")
            month == 12 && day == 30 -> Quad("Oktaf Natal", "Hari Keenam dalam Oktaf Natal", "Oktaf", "PUTIH")
            month == 12 && day == 31 -> Quad("Oktaf Natal", "Hari Ketujuh dalam Oktaf Natal", "Oktaf", "PUTIH")
            month == 1 && day == 1 -> Quad("Oktaf Natal", "Hari Raya Santa Maria Bunda Allah", "Hari Raya", "PUTIH")
            month == 1 && day in 2..6 -> Quad("Masa Natal", "Masa Natal", "Feria", "PUTIH")
            month == 1 && day == 6 -> Quad("Masa Natal", "Hari Raya Penampakan Tuhan (Epifani)", "Hari Raya", "PUTIH")
            month == 6 && day == 29 -> Quad("Masa Biasa", "Hari Raya St. Petrus dan St. Paulus, Rasul", "Hari Raya", "MERAH")
            month == 8 && day == 15 -> Quad("Masa Biasa", "Hari Raya Santa Maria Diangkat ke Surga", "Hari Raya", "PUTIH")
            month == 11 && day == 1 -> Quad("Masa Biasa", "Hari Raya Semua Orang Kudus", "Hari Raya", "PUTIH")
            month == 11 && day == 2 -> Quad("Masa Biasa", "Peringatan Arwah Semua Orang Beriman", "Peringatan", "UNGU")
            month == 12 && day == 8 -> Quad("Masa Adven", "Hari Raya Santa Perawan Maria Dikandung Tanpa Noda", "Hari Raya", "PUTIH")
            diffFromEaster == 0 -> Quad("Masa Paskah", "Hari Raya Paskah Kebangkitan Tuhan", "Hari Raya", "PUTIH")
            diffFromEaster == 49 -> Quad("Masa Paskah", "Hari Raya Pentakosta", "Hari Raya", "MERAH")
            diffFromEaster == -7 -> Quad("Pekan Suci", "Minggu Palma Mengenang Sengsara Tuhan", "Hari Raya", "MERAH")
            diffFromEaster == -2 -> Quad("Trihari Suci", "Jumat Agung Mengenang Sengsara Tuhan", "Trihari Suci", "MERAH")
            diffFromEaster == -3 -> Quad("Trihari Suci", "Kamis Putih Perjamuan Tuhan", "Trihari Suci", "PUTIH")
            diffFromEaster == -46 -> Quad("Masa Prapaskah", "Rabu Abu", "Hari Puasa & Pantang", "UNGU")
            diffFromEaster == -21 -> Quad("Masa Prapaskah", "Minggu Prapaskah IV (Laetare)", "Minggu", "MERAH_MUDA")
            isAdvent && dow == Calendar.SUNDAY && dayDiff(target, adventThisYear) == 14 ->
                Quad("Masa Adven", "Minggu Adven III (Gaudete)", "Minggu", "MERAH_MUDA")
            isAdvent -> Quad("Masa Adven", "Masa Adven", if (dow == Calendar.SUNDAY) "Minggu" else "Feria", "UNGU")
            isLent -> Quad("Masa Prapaskah", "Masa Prapaskah", if (dow == Calendar.SUNDAY) "Minggu" else "Feria", "UNGU")
            isEasterSeason -> {
                val week = (diffFromEaster / 7) + 1
                Quad("Masa Paskah", "Pekan Paskah $week", if (dow == Calendar.SUNDAY) "Minggu" else "Feria", "PUTIH")
            }
            isChristmas -> Quad("Masa Natal", "Masa Natal", if (dow == Calendar.SUNDAY) "Minggu" else "Feria", "PUTIH")
            else -> {
                val ordWeek = computeOrdinaryWeek(target, easter, pentecost, adventThisYear)
                val title = if (dow == Calendar.SUNDAY) "Minggu Biasa $ordWeek" else "Hari Biasa Pekan Biasa $ordWeek"
                Quad("Masa Biasa", title, if (dow == Calendar.SUNDAY) "Minggu" else "Feria", "HIJAU")
            }
        }

        // Suppress unused lint warnings
        abs(ashWednesday.timeInMillis)
        abs(palmSunday.timeInMillis)

        val explanation = buildString {
            append("${result.first} · Tahun Liturgi $sundayCycle (Minggu) / Siklus $weekdayCycle (Harian). ")
            when (result.fourth) {
                "PUTIH" -> append("Warna putih melambangkan sukacita, kemuliaan, dan terang Kristus.")
                "HIJAU" -> append("Warna hijau melambangkan pengharapan dan pertumbuhan iman sehari-hari.")
                "UNGU" -> append("Warna ungu mengajak umat pada pertobatan, doa, dan penantian penuh harap.")
                "MERAH" -> append("Warna merah melambangkan api Roh Kudus dan kesetiaan kesaksian iman.")
                "MERAH_MUDA" -> append("Warna merah muda menjadi tanda sukacita di tengah masa penantian.")
            }
            if (isEasterSeason) {
                append(" Doa Angelus berganti menjadi Regina Caeli selama Masa Paskah.")
            }
        }

        val shortDays = arrayOf("", "MIN", "SEN", "SEL", "RAB", "KAM", "JUM", "SAB")
        val romanCeleb = romanCalendarEntry(month, day, result.second, result.fourth)
        val artKey = when {
            result.fourth == "MERAH" || romanCeleb.contains("Martir", ignoreCase = true) -> "MARTYR"
            isChristmas || (month == 12 && day >= 24) || (month == 1 && day <= 12) -> "NATIVITY"
            else -> "SAINT"
        }

        return LiturgicalDayInfo(
            dateKey = key,
            formattedDateId = formattedDate,
            formattedDateShort = shortDate,
            year = year,
            month = month,
            day = day,
            sundayCycle = sundayCycle,
            weekdayCycle = weekdayCycle,
            seasonNameId = result.first,
            defaultTitleId = result.second,
            rank = result.third,
            colorCode = result.fourth,
            isEasterSeason = isEasterSeason,
            explanation = explanation,
            shortDayId = shortDays[dow],
            feastArtKey = artKey,
            romanCelebrationId = romanCeleb
        )
    }

    private fun romanCalendarEntry(month: Int, day: Int, fallbackTitle: String, color: String): String =
        when (month to day) {
            1 to 1 -> "Santa Maria Bunda Allah"
            1 to 2 -> "St. Basilius Agung & St. Gregorius dari Nazianze"
            1 to 3 -> "Nama Tersuci Yesus"
            1 to 6 -> "Penampakan Tuhan (Epifani)"
            1 to 17 -> "St. Antonius, Abas"
            1 to 21 -> "St. Agnes, Perawan & Martir"
            1 to 24 -> "St. Fransiskus de Sales, Uskup"
            1 to 25 -> "Pertobatan St. Paulus, Rasul"
            1 to 28 -> "St. Thomas Aquinas, Imam & Pujangga"
            1 to 31 -> "St. Yohanes Bosco, Imam"
            2 to 2 -> "Pesta Yesus Dipersembahkan di Bait Allah"
            2 to 11 -> "Santa Perawan Maria dari Lourdes"
            3 to 19 -> "St. Yusuf, Suami Santa Perawan Maria"
            3 to 25 -> "Kabar Sukacita"
            4 to 25 -> "St. Markus, Pengarang Injil"
            4 to 29 -> "St. Katarina dari Siena"
            5 to 1 -> "St. Yusuf Pekerja"
            5 to 3 -> "St. Filipus & St. Yakobus, Rasul"
            5 to 31 -> "Kunjungan Santa Perawan Maria"
            6 to 13 -> "St. Antonius dari Padua"
            6 to 24 -> "Kelahiran St. Yohanes Pembaptis"
            6 to 29 -> "St. Petrus & St. Paulus, Rasul"
            7 to 3 -> "St. Thomas, Rasul"
            7 to 11 -> "St. Benediktus, Abas"
            7 to 22 -> "St. Maria Magdalena"
            7 to 25 -> "St. Yakobus, Rasul"
            7 to 26 -> "St. Yoakim & St. Anna"
            7 to 31 -> "St. Ignatius dari Loyola"
            8 to 4 -> "St. Yohanes Maria Vianney"
            8 to 6 -> "Transfigurasi Tuhan"
            8 to 8 -> "St. Dominikus, Imam"
            8 to 10 -> "St. Laurensius, Diakon & Martir"
            8 to 11 -> "St. Klara, Perawan"
            8 to 14 -> "St. Maksimilianus Maria Kolbe, Martir"
            8 to 15 -> "Santa Perawan Maria Diangkat ke Surga"
            8 to 20 -> "St. Bernardus, Abas & Pujangga"
            8 to 27 -> "St. Monika"
            8 to 28 -> "St. Agustinus, Uskup & Pujangga"
            9 to 8 -> "Kelahiran Santa Perawan Maria"
            9 to 14 -> "Pesta Salib Suci"
            9 to 21 -> "St. Matius, Rasul & Pengarang Injil"
            9 to 23 -> "St. Pio dari Pietrelcina"
            9 to 29 -> "St. Mikael, Gabriel, dan Rafael"
            9 to 30 -> "St. Hieronimus, Imam & Pujangga"
            10 to 1 -> "St. Theresia dari Kanak-Kanak Yesus"
            10 to 2 -> "Para Malaikat Pelindung"
            10 to 4 -> "St. Fransiskus dari Assisi"
            10 to 7 -> "Santa Perawan Maria Ratu Rosario"
            10 to 15 -> "St. Teresa dari Avila"
            10 to 18 -> "St. Lukas, Pengarang Injil"
            11 to 1 -> "Semua Orang Kudus"
            11 to 2 -> "Arwah Semua Orang Beriman"
            11 to 9 -> "Pesta Pemberkatan Basilika Lateran"
            11 to 22 -> "St. Sesilia, Perawan & Martir"
            11 to 30 -> "St. Andreas, Rasul"
            12 to 3 -> "St. Fransiskus Xaverius, Imam"
            12 to 6 -> "St. Nikolaus, Uskup"
            12 to 7 -> "St. Ambrosius, Uskup & Pujangga"
            12 to 8 -> "Santa Perawan Maria Dikandung Tanpa Noda"
            12 to 13 -> "St. Lusia, Perawan & Martir"
            12 to 14 -> "St. Yohanes dari Salib"
            12 to 25 -> "Kelahiran Tuhan Kita Yesus Kristus"
            12 to 26 -> "St. Stefanus, Martir Pertama"
            12 to 27 -> "St. Yohanes, Rasul & Pengarang Injil"
            12 to 28 -> "Kanak-Kanak Suci, Martir"
            12 to 29 -> "St. Thomas Becket, Uskup & Martir"
            12 to 30 -> "Hari Keenam dalam Oktaf Natal"
            12 to 31 -> "St. Silvester I, Paus"
            else -> if (color == "MERAH") "$fallbackTitle (Martir)" else fallbackTitle
        }

    private fun computeOrdinaryWeek(
        target: Calendar,
        easter: Calendar,
        pentecost: Calendar,
        advent: Calendar
    ): Int {
        return if (target.timeInMillis < easter.timeInMillis) {
            val jan13 = calendarAt(target.get(Calendar.YEAR), 1, 13)
            val diff = dayDiff(target, jan13).coerceAtLeast(0)
            (diff / 7 + 1).coerceIn(1, 9)
        } else {
            val weeksBeforeAdvent = dayDiff(advent, target).coerceAtLeast(0) / 7
            (34 - weeksBeforeAdvent).coerceIn(7, 34)
        }
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
