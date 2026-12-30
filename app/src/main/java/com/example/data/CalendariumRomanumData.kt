package com.example.data

import androidx.compose.runtime.Immutable

@Immutable
data class LiturgicalColorGuide(
    val code: String,
    val nameId: String,
    val nameBt: String,
    val nameLa: String,
    val hexColor: Long,
    val meaning: String,
    val sundayUsage: String,
    val weekdayAndFeastUsage: String,
    val note: String = ""
)

@Immutable
data class LiturgicalCycleGuide(
    val badge: String,
    val title: String,
    val focus: String,
    val description: String,
    val exampleYears: String
)

@Immutable
data class CelebrationRankGuide(
    val rank: String,
    val latinName: String,
    val gloria: String,
    val creed: String,
    val readings: String,
    val description: String
)

@Immutable
data class LiturgicalSeasonGuide(
    val season: String,
    val colorCode: String,
    val duration: String,
    val description: String
)

@Immutable
data class RomanCalendarDayEntry(
    val month: Int,
    val day: Int,
    val name: String,
    val rank: String,
    val colorCode: String,
    val note: String = ""
)

/**
 * Comprehensive reference data for "Arti Warna Liturgi":
 * - Liturgical colors (Putih/Emas, Hijau, Ungu, Merah, Merah Muda, Hitam)
 * - Sunday Cycles A, B, C & Weekday Cycles I, II
 * - Celebration ranks & Liturgical seasons
 * - General Roman Calendar (Calendarium Romanum) entries from 1 Jan to 31 Dec
 */
object CalendariumRomanumData {

    val monthNames = listOf(
        "", "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    val monthShorts = listOf(
        "", "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    val colorGuides: List<LiturgicalColorGuide> = listOf(
        LiturgicalColorGuide(
            code = "PUTIH",
            nameId = "Putih (atau Emas)",
            nameBt = "Bontar",
            nameLa = "Albus",
            hexColor = 0xFFF5E9C0,
            meaning = "Melambangkan kemuliaan, kesucian, terang ilahi, sukacita, dan kemenangan Kristus atas maut.",
            sundayUsage = "Semua Hari Minggu Masa Natal (termasuk Epifani & Pembaptisan Tuhan), semua Hari Minggu Masa Paskah, Hari Raya Tritunggal Mahakudus, Tubuh dan Darah Kristus (Corpus Christi), dan Kristus Raja Semesta Alam.",
            weekdayAndFeastUsage = "Hari Raya & Pesta Tuhan Yesus (kecuali Sengsara-Nya), Santa Perawan Maria, para Malaikat, para Santo/Santa bukan Martir, Misa Pernikahan, Baptisan, Tahbisan, dan Hari Raya Semua Orang Kudus (1 Nov).",
            note = "Warna emas atau perak dapat menggantikan warna putih (dan kadang warna liturgi lain) pada perayaan yang sangat meriah."
        ),
        LiturgicalColorGuide(
            code = "HIJAU",
            nameId = "Hijau",
            nameBt = "Rata",
            nameLa = "Viridis",
            hexColor = 0xFF235238,
            meaning = "Melambangkan pengharapan, pertumbuhan hidup rohani, kesegaran iman, dan kesetiaan peziarahan umat Allah sehari-hari.",
            sundayUsage = "Sebagian besar Hari Minggu Biasa (sekitar 33–34 minggu dalam setahun), di luar Masa Adven, Natal, Prapaskah, dan Paskah.",
            weekdayAndFeastUsage = "Hari-hari biasa (feria) sepanjang Masa Biasa apabila tidak ada Hari Raya, Pesta, atau Peringatan khusus yang memakai warna putih atau merah."
        ),
        LiturgicalColorGuide(
            code = "UNGU",
            nameId = "Ungu",
            nameBt = "Rara Tua",
            nameLa = "Violaceus",
            hexColor = 0xFF523061,
            meaning = "Melambangkan pertobatan, matiraga, kerendahan hati, doa yang mendalam, serta penantian penuh harapan.",
            sundayUsage = "Minggu Adven I, II, dan IV; serta Minggu Prapaskah I, II, III, dan V.",
            weekdayAndFeastUsage = "Rabu Abu, hari-hari biasa Masa Adven dan Masa Prapaskah, Peringatan Arwah Semua Orang Beriman (2 Nov), Sakramen Tobat (Pengakuan Dosa), serta Misa Pemakaman/Arwah."
        ),
        LiturgicalColorGuide(
            code = "MERAH",
            nameId = "Merah",
            nameBt = "Rara",
            nameLa = "Ruber",
            hexColor = 0xFF8F2323,
            meaning = "Melambangkan api kasih Roh Kudus serta darah pengorbanan Kristus dan kesaksian iman para martir.",
            sundayUsage = "Minggu Palma Mengenang Sengsara Tuhan dan Hari Raya Pentakosta.",
            weekdayAndFeastUsage = "Jumat Agung, Pesta Salib Suci (14 Sep), Misa Krisma/Roh Kudus, Sakramen Krisma, serta peringatan dan pesta para Rasul dan Martir (kecuali St. Yohanes Rasul dan Pertobatan St. Paulus)."
        ),
        LiturgicalColorGuide(
            code = "MERAH_MUDA",
            nameId = "Merah Muda (Rose)",
            nameBt = "Rara Muda",
            nameLa = "Rosaceus",
            hexColor = 0xFFAD4E70,
            meaning = "Melambangkan fajar sukacita yang meringankan suasana penantian dan matiraga di pertengahan masa tobat.",
            sundayUsage = "Hanya dua hari Minggu dalam setahun: Minggu Adven III (Gaudete — 'Bersukacitalah') dan Minggu Prapaskah IV (Laetare — 'Bergembiralah').",
            weekdayAndFeastUsage = "Tidak dipakai pada hari biasa. Apabila kasula merah muda tidak tersedia, boleh diganti warna ungu."
        ),
        LiturgicalColorGuide(
            code = "HITAM",
            nameId = "Hitam (Opsional)",
            nameBt = "Birong",
            nameLa = "Niger",
            hexColor = 0xFF2B2B2E,
            meaning = "Melambangkan duka cita dan kerahiman bagi jiwa-jiwa yang telah meninggal dunia.",
            sundayUsage = "Tidak pernah digunakan pada Hari Minggu.",
            weekdayAndFeastUsage = "Dapat digunakan secara fakultatif pada Misa Arwah atau Peringatan Arwah Semua Orang Beriman (2 Nov); di Indonesia umumnya digantikan dengan warna ungu atau putih sebagai tanda harapan kebangkitan."
        )
    )

    val cycleGuides: List<LiturgicalCycleGuide> = listOf(
        LiturgicalCycleGuide(
            badge = "A",
            title = "Tahun A (Hari Minggu)",
            focus = "Injil Matius",
            description = "Bacaan Injil utama pada Hari Minggu diambil dari Injil Matius, yang menekankan Yesus sebagai Guru Agung dan penggenapan Perjanjian Lama. Bacaan I dipilih selaras dengan Injil; Bacaan II bersambung dari surat-surat para rasul.",
            exampleYears = "2023, 2026, 2029 (tahun yang habis dibagi 3 bersisa 1)"
        ),
        LiturgicalCycleGuide(
            badge = "B",
            title = "Tahun B (Hari Minggu)",
            focus = "Injil Markus (+ Yohanes 6)",
            description = "Menggunakan Injil Markus yang singkat dan padat, mengisahkan Yesus sebagai Putra Allah yang menderita. Karena Injil Markus lebih pendek, beberapa minggu diisi dengan Injil Yohanes bab 6 (Roti Hidup).",
            exampleYears = "2024, 2027, 2030 (tahun yang habis dibagi 3 bersisa 2)"
        ),
        LiturgicalCycleGuide(
            badge = "C",
            title = "Tahun C (Hari Minggu)",
            focus = "Injil Lukas",
            description = "Menggunakan Injil Lukas yang menonjolkan kerahiman Allah, peran Roh Kudus, doa, Maria, dan perhatian Kristus terhadap kaum miskin serta yang tersingkir.",
            exampleYears = "2025, 2028, 2031 (tahun yang habis dibagi 3)"
        ),
        LiturgicalCycleGuide(
            badge = "I",
            title = "Siklus I (Hari Biasa)",
            focus = "Tahun Ganjil",
            description = "Dipakai untuk Bacaan I pada hari Senin–Sabtu selama Masa Biasa di tahun ganjil. Injil harian dibaca secara berurutan setiap tahun dari Markus, Matius, lalu Lukas.",
            exampleYears = "2025, 2027, 2029"
        ),
        LiturgicalCycleGuide(
            badge = "II",
            title = "Siklus II (Hari Biasa)",
            focus = "Tahun Genap",
            description = "Dipakai untuk Bacaan I pada hari Senin–Sabtu selama Masa Biasa di tahun genap (bergantian dengan Siklus I sehingga hampir seluruh Perjanjian Lama & Surat Rasul terbaca).",
            exampleYears = "2024, 2026, 2028"
        )
    )

    val rankGuides: List<CelebrationRankGuide> = listOf(
        CelebrationRankGuide(
            rank = "Hari Raya",
            latinName = "Solemnitas",
            gloria = "Ya",
            creed = "Ya",
            readings = "3 Bacaan",
            description = "Tingkatan tertinggi perayaan iman (Natal, Paskah, Pentakosta, Maria Bunda Allah, Petrus & Paulus, Semua Orang Kudus, dll). Dimulai sejak doa sore (Vesper I) hari sebelumnya."
        ),
        CelebrationRankGuide(
            rank = "Pesta",
            latinName = "Festum",
            gloria = "Ya",
            creed = "Tidak (kecuali Minggu)",
            readings = "2 Bacaan",
            description = "Merayakan peristiwa penting dalam sejarah keselamatan atau tokoh besar seperti para Rasul, Pengarang Injil, St. Stefanus, Keluarga Kudus, dan Salib Suci."
        ),
        CelebrationRankGuide(
            rank = "Peringatan Wajib",
            latinName = "Memoria Obligatoria",
            gloria = "Tidak",
            creed = "Tidak",
            readings = "2 Bacaan",
            description = "Penghormatan wajib bagi para kudus penting di seluruh Gereja semesta, seperti St. Agustinus, St. Fransiskus dari Assisi, dan St. Theresia dari Kanak-kanak Yesus."
        ),
        CelebrationRankGuide(
            rank = "Peringatan Fakultatif",
            latinName = "Memoria ad libitum",
            gloria = "Tidak",
            creed = "Tidak",
            readings = "2 Bacaan",
            description = "Pilihan perayaan yang dapat dirayakan sesuai devosi setempat atau diganti dengan Misa hari biasa (feria) yang bersangkutan."
        ),
        CelebrationRankGuide(
            rank = "Oktaf",
            latinName = "Octava",
            gloria = "Ya (Natal & Paskah)",
            creed = "Sesuai hari",
            readings = "2–3 Bacaan",
            description = "Perpanjangan perayaan besar selama 8 hari berturut-turut. Dalam liturgi modern terdapat dua Oktaf: Oktaf Natal (25 Des–1 Jan) dan Oktaf Paskah."
        ),
        CelebrationRankGuide(
            rank = "Hari Biasa",
            latinName = "Feria",
            gloria = "Tidak",
            creed = "Tidak",
            readings = "2 Bacaan",
            description = "Hari-hari Senin sampai Sabtu tanpa perayaan khusus. Mengikuti bacaan berurutan sesuai Siklus I (ganjil) atau Siklus II (genap)."
        )
    )

    val seasonGuides: List<LiturgicalSeasonGuide> = listOf(
        LiturgicalSeasonGuide("Masa Adven", "UNGU", "4 Minggu", "Masa penantian dan persiapan rohani menyambut kedatangan Kristus saat Natal dan kedatangan-Nya yang kedua. (Minggu III: Merah Muda)"),
        LiturgicalSeasonGuide("Masa Natal", "PUTIH", "25 Des – Pesta Pembaptisan Tuhan", "Merayakan kelahiran Putra Allah ke dunia, termasuk Oktaf Natal, Epifani, dan Keluarga Kudus."),
        LiturgicalSeasonGuide("Masa Biasa I", "HIJAU", "Antara Natal & Rabu Abu", "Mengenal pelayanan dan pengajaran Yesus sehari-hari sebelum memasuki masa tobat Prapaskah."),
        LiturgicalSeasonGuide("Masa Prapaskah", "UNGU", "40 Hari (Rabu Abu – Kamis Putih)", "Masa doa, puasa, dan amal kasih sebagai persiapan menyambut Paskah. (Minggu IV: Merah Muda; Minggu Palma: Merah)"),
        LiturgicalSeasonGuide("Trihari Suci", "MERAH", "Kamis Putih – Malam Paskah", "Puncak seluruh tahun liturgi: Perjamuan Terakhir (Putih), Sengsara & Wafat Tuhan (Merah), dan Kebangkitan Kristus (Putih)."),
        LiturgicalSeasonGuide("Masa Paskah", "PUTIH", "50 Hari (Paskah – Pentakosta)", "Sukacita kebangkitan Tuhan; doa Angelus berganti menjadi Regina Caeli. Ditutup dengan Hari Raya Pentakosta (Merah)."),
        LiturgicalSeasonGuide("Masa Biasa II", "HIJAU", "Setelah Pentakosta – Akhir Tahun", "Pertumbuhan iman umat Allah menuju kepenuhan Kerajaan Surga, berakhir pada Hari Raya Kristus Raja Semesta Alam (Putih).")
    )

    /**
     * Full-year Calendarium Romanum entries (1 January – 31 December).
     */
    val fullYearSaints: List<RomanCalendarDayEntry> = listOf(
        // JANUARI
        RomanCalendarDayEntry(1, 1, "Santa Maria Bunda Allah (Oktaf Natal)", "Hari Raya", "PUTIH"),
        RomanCalendarDayEntry(1, 2, "St. Basilius Agung & St. Gregorius dari Nazianze, Uskup & Pujangga", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(1, 3, "Nama Tersuci Yesus", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(1, 6, "Hari Raya Penampakan Tuhan (Epifani)", "Hari Raya", "PUTIH", "Di Indonesia dirayakan pada hari Minggu antara 2–8 Jan."),
        RomanCalendarDayEntry(1, 7, "St. Raimundus dari Penyafort, Imam", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(1, 13, "St. Hilarius dari Poitiers, Uskup & Pujangga", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(1, 17, "St. Antonius, Abas", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(1, 20, "St. Fabianus, Paus & Martir; St. Sebastianus, Martir", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(1, 21, "St. Agnes, Perawan & Martir", "Peringatan Wajib", "MERAH"),
        RomanCalendarDayEntry(1, 22, "St. Vinsensius dari Saragossa, Diakon & Martir", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(1, 24, "St. Fransiskus de Sales, Uskup & Pujangga", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(1, 25, "Pertobatan St. Paulus, Rasul", "Pesta", "PUTIH"),
        RomanCalendarDayEntry(1, 26, "St. Timotius & St. Titus, Uskup", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(1, 27, "St. Angela Merici, Perawan", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(1, 28, "St. Thomas Aquinas, Imam & Pujangga", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(1, 31, "St. Yohanes Bosco, Imam", "Peringatan Wajib", "PUTIH"),

        // FEBRUARI
        RomanCalendarDayEntry(2, 2, "Yesus Dipersembahkan di Bait Allah", "Pesta", "PUTIH"),
        RomanCalendarDayEntry(2, 3, "St. Blasius, Uskup & Martir; St. Ansgarius, Uskup", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(2, 5, "St. Agata, Perawan & Martir", "Peringatan Wajib", "MERAH"),
        RomanCalendarDayEntry(2, 6, "St. Paulus Miki dan kawan-kawan, Martir", "Peringatan Wajib", "MERAH"),
        RomanCalendarDayEntry(2, 8, "St. Hieronimus Emilianus; St. Yosefina Bakhita, Perawan", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(2, 10, "St. Skolastika, Perawan", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(2, 11, "Santa Perawan Maria dari Lourdes", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(2, 14, "St. Sirilus, Rahib & St. Metodius, Uskup", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(2, 17, "Tujuh Pendiri Ordo Hamba-Hamba Maria", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(2, 21, "St. Petrus Damianus, Uskup & Pujangga", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(2, 22, "Takhta St. Petrus, Rasul", "Pesta", "PUTIH"),
        RomanCalendarDayEntry(2, 23, "St. Polikarpus, Uskup & Martir", "Peringatan Wajib", "MERAH"),
        RomanCalendarDayEntry(2, 27, "St. Gregorius dari Narek, Abas & Pujangga", "Peringatan Fakultatif", "PUTIH"),

        // MARET
        RomanCalendarDayEntry(3, 4, "St. Kasimirus", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(3, 7, "St. Perpetua & St. Felisitas, Martir", "Peringatan Wajib", "MERAH"),
        RomanCalendarDayEntry(3, 8, "St. Yohanes dari Allah, Biarawan", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(3, 9, "St. Fransiska dari Roma, Biarawati", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(3, 17, "St. Patrisius, Uskup", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(3, 18, "St. Sirilus dari Yerusalem, Uskup & Pujangga", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(3, 19, "St. Yusuf, Suami Santa Perawan Maria", "Hari Raya", "PUTIH"),
        RomanCalendarDayEntry(3, 23, "St. Turibius dari Mongrovejo, Uskup", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(3, 25, "Kabar Sukacita (Santa Perawan Maria)", "Hari Raya", "PUTIH"),

        // APRIL
        RomanCalendarDayEntry(4, 2, "St. Fransiskus dari Paola, Pertapa", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(4, 4, "St. Isidorus, Uskup & Pujangga", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(4, 5, "St. Vinsensius Ferrer, Imam", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(4, 7, "St. Yohanes Pembaptis de la Salle, Imam", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(4, 11, "St. Stanislaus, Uskup & Martir", "Peringatan Wajib", "MERAH"),
        RomanCalendarDayEntry(4, 13, "St. Martinus I, Paus & Martir", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(4, 21, "St. Anselmus, Uskup & Pujangga", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(4, 23, "St. Georgius, Martir; St. Adalbertus, Uskup & Martir", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(4, 24, "St. Fidelis dari Sigmaringen, Imam & Martir", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(4, 25, "St. Markus, Pengarang Injil", "Pesta", "MERAH"),
        RomanCalendarDayEntry(4, 28, "St. Petrus Chanel, Martir; St. Louis Grignion de Montfort", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(4, 29, "St. Katarina dari Siena, Perawan & Pujangga", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(4, 30, "St. Pius V, Paus", "Peringatan Fakultatif", "PUTIH"),

        // MEI
        RomanCalendarDayEntry(5, 1, "St. Yusuf Pekerja", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(5, 2, "St. Atanasius, Uskup & Pujangga", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(5, 3, "St. Filipus & St. Yakobus, Rasul", "Pesta", "MERAH"),
        RomanCalendarDayEntry(5, 10, "St. Yohanes dari Avila, Imam & Pujangga", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(5, 12, "St. Nereus & Akhilleus, Martir; St. Pankrasius, Martir", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(5, 13, "Santa Perawan Maria dari Fatima", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(5, 14, "St. Matias, Rasul", "Pesta", "MERAH"),
        RomanCalendarDayEntry(5, 18, "St. Yohanes I, Paus & Martir", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(5, 20, "St. Bernardinus dari Siena, Imam", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(5, 21, "St. Kristoforus Magallanes dan kawan-kawan, Martir", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(5, 22, "St. Rita dari Cascia, Biarawati", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(5, 25, "St. Beda Venerabilis; St. Gregorius VII; St. Maria Magdalena de Pazzi", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(5, 26, "St. Filipus Neri, Imam", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(5, 27, "St. Agustinus dari Canterbury, Uskup", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(5, 29, "St. Paulus VI, Paus", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(5, 31, "Kunjungan Santa Perawan Maria", "Pesta", "PUTIH"),

        // JUNI
        RomanCalendarDayEntry(6, 1, "St. Yustinus, Martir", "Peringatan Wajib", "MERAH"),
        RomanCalendarDayEntry(6, 2, "St. Marselinus & St. Petrus, Martir", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(6, 3, "St. Karolus Lwanga dan kawan-kawan, Martir", "Peringatan Wajib", "MERAH"),
        RomanCalendarDayEntry(6, 5, "St. Bonifasius, Uskup & Martir", "Peringatan Wajib", "MERAH"),
        RomanCalendarDayEntry(6, 6, "St. Norbertus, Uskup", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(6, 9, "St. Efrem, Diakon & Pujangga", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(6, 11, "St. Barnabas, Rasul", "Peringatan Wajib", "MERAH"),
        RomanCalendarDayEntry(6, 13, "St. Antonius dari Padua, Imam & Pujangga", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(6, 19, "St. Romualdus, Abas", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(6, 21, "St. Aloysius Gonzaga, Biarawan", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(6, 22, "St. Paulinus dari Nola; St. Yohanes Fisher & St. Thomas More, Martir", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(6, 24, "Kelahiran St. Yohanes Pembaptis", "Hari Raya", "PUTIH"),
        RomanCalendarDayEntry(6, 27, "St. Sirilus dari Aleksandria, Uskup & Pujangga", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(6, 28, "St. Ireneus, Uskup & Martir", "Peringatan Wajib", "MERAH"),
        RomanCalendarDayEntry(6, 29, "St. Petrus & St. Paulus, Rasul", "Hari Raya", "MERAH"),
        RomanCalendarDayEntry(6, 30, "Para Martir Pertama Gereja Roma", "Peringatan Fakultatif", "MERAH"),

        // JULI
        RomanCalendarDayEntry(7, 3, "St. Thomas, Rasul", "Pesta", "MERAH"),
        RomanCalendarDayEntry(7, 4, "St. Elisabet dari Portugal", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(7, 5, "St. Antonius Maria Zaccaria, Imam", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(7, 6, "St. Maria Goretti, Perawan & Martir", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(7, 9, "St. Agustinus Zhao Rong dan kawan-kawan, Martir", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(7, 11, "St. Benediktus, Abas", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(7, 13, "St. Henrikus", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(7, 14, "St. Kamillus dari Lellis, Imam", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(7, 15, "St. Bonaventura, Uskup & Pujangga", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(7, 16, "Santa Perawan Maria dari Gunung Karmel", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(7, 20, "St. Apollinaris, Uskup & Martir", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(7, 21, "St. Laurensius dari Brindisi, Imam & Pujangga", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(7, 22, "St. Maria Magdalena", "Pesta", "PUTIH"),
        RomanCalendarDayEntry(7, 23, "St. Brigita, Biarawati", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(7, 24, "St. Sarbelius Makhluf, Imam", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(7, 25, "St. Yakobus, Rasul", "Pesta", "MERAH"),
        RomanCalendarDayEntry(7, 26, "St. Yoakim & St. Anna, Orang Tua Santa Perawan Maria", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(7, 29, "St. Marta, Maria, dan Lazarus", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(7, 30, "St. Petrus Krisologus, Uskup & Pujangga", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(7, 31, "St. Ignatius dari Loyola, Imam", "Peringatan Wajib", "PUTIH"),

        // AGUSTUS
        RomanCalendarDayEntry(8, 1, "St. Alfonsus Maria de Liguori, Uskup & Pujangga", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(8, 2, "St. Eusebius dari Vercelli; St. Petrus Yulianus Eymard", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(8, 4, "St. Yohanes Maria Vianney, Imam", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(8, 5, "Pemberkatan Basilika Santa Maria Maggiore", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(8, 6, "Transfigurasi Tuhan (Tuhan Menampakkan Kemuliaan-Nya)", "Pesta", "PUTIH"),
        RomanCalendarDayEntry(8, 7, "St. Sikstus II & kawan-kawan, Martir; St. Kajetanus", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(8, 8, "St. Dominikus, Imam", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(8, 9, "St. Teresa Benedikta dari Salib (Edith Stein), Martir", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(8, 10, "St. Laurensius, Diakon & Martir", "Pesta", "MERAH"),
        RomanCalendarDayEntry(8, 11, "St. Klara dari Assisi, Perawan", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(8, 12, "St. Yohana Fransiska de Chantal, Biarawati", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(8, 13, "St. Pontianus, Paus & St. Hippolitus, Martir", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(8, 14, "St. Maksimilianus Maria Kolbe, Imam & Martir", "Peringatan Wajib", "MERAH"),
        RomanCalendarDayEntry(8, 15, "Santa Perawan Maria Diangkat ke Surga", "Hari Raya", "PUTIH"),
        RomanCalendarDayEntry(8, 16, "St. Stefanus dari Hongaria", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(8, 19, "St. Yohanes Eudes, Imam", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(8, 20, "St. Bernardus, Abas & Pujangga", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(8, 21, "St. Pius X, Paus", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(8, 22, "Santa Perawan Maria Ratu", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(8, 23, "St. Rosa dari Lima, Perawan", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(8, 24, "St. Bartolomeus, Rasul", "Pesta", "MERAH"),
        RomanCalendarDayEntry(8, 25, "St. Louis; St. Yosef Calasanz", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(8, 27, "St. Monika", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(8, 28, "St. Agustinus, Uskup & Pujangga", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(8, 29, "Wafatnya St. Yohanes Pembaptis, Martir", "Peringatan Wajib", "MERAH"),

        // SEPTEMBER
        RomanCalendarDayEntry(9, 3, "St. Gregorius Agung, Paus & Pujangga", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(9, 8, "Kelahiran Santa Perawan Maria", "Pesta", "PUTIH"),
        RomanCalendarDayEntry(9, 9, "St. Petrus Claver, Imam", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(9, 12, "Nama Tersuci Maria", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(9, 13, "St. Yohanes Krisostomus, Uskup & Pujangga", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(9, 14, "Pesta Salib Suci", "Pesta", "MERAH"),
        RomanCalendarDayEntry(9, 15, "Santa Perawan Maria Berdukacita", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(9, 16, "St. Kornelius, Paus & St. Siprianus, Uskup, Martir", "Peringatan Wajib", "MERAH"),
        RomanCalendarDayEntry(9, 17, "St. Robertus Bellarminus; St. Hildegardis dari Bingen", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(9, 19, "St. Yanuarius, Uskup & Martir", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(9, 20, "St. Andreas Kim Tae-gon & Paulus Chong Ha-sang, Martir", "Peringatan Wajib", "MERAH"),
        RomanCalendarDayEntry(9, 21, "St. Matius, Rasul & Pengarang Injil", "Pesta", "MERAH"),
        RomanCalendarDayEntry(9, 23, "St. Pio dari Pietrelcina (Padre Pio), Imam", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(9, 26, "St. Kosmas & St. Damianus, Martir", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(9, 27, "St. Vinsensius a Paulo, Imam", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(9, 28, "St. Wenseslaus, Martir; St. Laurensius Ruiz & kawan-kawan", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(9, 29, "St. Mikael, St. Gabriel, dan St. Rafael, Malaikat Agung", "Pesta", "PUTIH"),
        RomanCalendarDayEntry(9, 30, "St. Hieronimus, Imam & Pujangga", "Peringatan Wajib", "PUTIH"),

        // OKTOBER
        RomanCalendarDayEntry(10, 1, "St. Theresia dari Kanak-Kanak Yesus, Perawan & Pujangga", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(10, 2, "Para Malaikat Pelindung", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(10, 4, "St. Fransiskus dari Assisi", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(10, 5, "St. Faustina Kowalska, Perawan", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(10, 6, "St. Bruno, Imam", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(10, 7, "Santa Perawan Maria Ratu Rosario", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(10, 9, "St. Dionisius & kawan-kawan, Martir; St. Yohanes Leonardi", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(10, 11, "St. Yohanes XXIII, Paus", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(10, 14, "St. Kalistus I, Paus & Martir", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(10, 15, "St. Teresa dari Yesus (Avila), Perawan & Pujangga", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(10, 16, "St. Hedwig; St. Margareta Maria Alacoque", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(10, 17, "St. Ignatius dari Antiokhia, Uskup & Martir", "Peringatan Wajib", "MERAH"),
        RomanCalendarDayEntry(10, 18, "St. Lukas, Pengarang Injil", "Pesta", "MERAH"),
        RomanCalendarDayEntry(10, 19, "St. Yohanes de Brebeuf & Ishak Jogues, Martir; St. Paulus dari Salib", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(10, 22, "St. Yohanes Paulus II, Paus", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(10, 23, "St. Yohanes dari Kapistrano, Imam", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(10, 24, "St. Antonius Maria Claret, Uskup", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(10, 28, "St. Simon & St. Yudas, Rasul", "Pesta", "MERAH"),

        // NOVEMBER
        RomanCalendarDayEntry(11, 1, "Hari Raya Semua Orang Kudus", "Hari Raya", "PUTIH"),
        RomanCalendarDayEntry(11, 2, "Peringatan Arwah Semua Orang Beriman", "Peringatan Wajib", "UNGU"),
        RomanCalendarDayEntry(11, 3, "St. Martinus de Porres, Biarawan", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(11, 4, "St. Karolus Borromeus, Uskup", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(11, 9, "Pemberkatan Basilika Lateran", "Pesta", "PUTIH"),
        RomanCalendarDayEntry(11, 10, "St. Leo Agung, Paus & Pujangga", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(11, 11, "St. Martinus dari Tours, Uskup", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(11, 12, "St. Yosafat, Uskup & Martir", "Peringatan Wajib", "MERAH"),
        RomanCalendarDayEntry(11, 15, "St. Albertus Agung, Uskup & Pujangga", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(11, 16, "St. Margareta dari Skotlandia; St. Gertrudis", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(11, 17, "St. Elisabet dari Hongaria, Biarawati", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(11, 18, "Pemberkatan Basilika St. Petrus & St. Paulus", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(11, 21, "Santa Perawan Maria Dipersembahkan kepada Allah", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(11, 22, "St. Sesilia, Perawan & Martir", "Peringatan Wajib", "MERAH"),
        RomanCalendarDayEntry(11, 23, "St. Klemens I, Paus & Martir; St. Kolumbanus", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(11, 24, "St. Andreas Dung-Lac dan kawan-kawan, Martir", "Peringatan Wajib", "MERAH"),
        RomanCalendarDayEntry(11, 25, "St. Katarina dari Aleksandria, Perawan & Martir", "Peringatan Fakultatif", "MERAH"),
        RomanCalendarDayEntry(11, 30, "St. Andreas, Rasul", "Pesta", "MERAH"),

        // DESEMBER
        RomanCalendarDayEntry(12, 3, "St. Fransiskus Xaverius, Imam", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(12, 4, "St. Yohanes dari Damaskus, Imam & Pujangga", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(12, 6, "St. Nikolaus, Uskup", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(12, 7, "St. Ambrosius, Uskup & Pujangga", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(12, 8, "Santa Perawan Maria Dikandung Tanpa Noda", "Hari Raya", "PUTIH"),
        RomanCalendarDayEntry(12, 9, "St. Yohanes Diego Cuauhtlatoatzin", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(12, 10, "Santa Perawan Maria dari Loreto", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(12, 11, "St. Damasus I, Paus", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(12, 12, "Santa Perawan Maria dari Guadalupe", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(12, 13, "St. Lusia, Perawan & Martir", "Peringatan Wajib", "MERAH"),
        RomanCalendarDayEntry(12, 14, "St. Yohanes dari Salib, Imam & Pujangga", "Peringatan Wajib", "PUTIH"),
        RomanCalendarDayEntry(12, 21, "St. Petrus Kanisius, Imam & Pujangga", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(12, 23, "St. Yohanes dari Kanty, Imam", "Peringatan Fakultatif", "PUTIH"),
        RomanCalendarDayEntry(12, 25, "Kelahiran Tuhan Kita Yesus Kristus (Natal)", "Hari Raya", "PUTIH"),
        RomanCalendarDayEntry(12, 26, "St. Stefanus, Martir Pertama", "Pesta", "MERAH"),
        RomanCalendarDayEntry(12, 27, "St. Yohanes, Rasul & Pengarang Injil", "Pesta", "PUTIH"),
        RomanCalendarDayEntry(12, 28, "Kanak-kanak Suci, Martir", "Pesta", "MERAH"),
        RomanCalendarDayEntry(12, 29, "St. Thomas Becket, Uskup & Martir (Oktaf Natal)", "Oktaf / Peringatan", "PUTIH"),
        RomanCalendarDayEntry(12, 30, "Hari Keenam dalam Oktaf Natal", "Oktaf", "PUTIH"),
        RomanCalendarDayEntry(12, 31, "St. Silvester I, Paus (Hari Ketujuh Oktaf Natal)", "Oktaf / Peringatan", "PUTIH")
    )
}
