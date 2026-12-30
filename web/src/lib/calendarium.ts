import type { LiturgicalColorCode } from './types';

export interface LiturgicalColorGuide {
  code: string;
  nameId: string;
  nameBt: string;
  nameLa: string;
  swatchHex: string;
  meaning: string;
  sundayUsage: string;
  weekdayAndFeastUsage: string;
  note?: string;
}

export interface LiturgicalCycleGuide {
  badge: string;
  title: string;
  focus: string;
  description: string;
  exampleYears: string;
}

export interface CelebrationRankGuide {
  rank: string;
  latinName: string;
  gloria: string;
  creed: string;
  readings: string;
  description: string;
}

export interface LiturgicalSeasonGuide {
  season: string;
  colorCode: LiturgicalColorCode;
  duration: string;
  description: string;
}

export interface RomanCalendarEntry {
  month: number;
  day: number;
  name: string;
  rank: string;
  colorCode: LiturgicalColorCode;
  note?: string;
}

export const MONTH_NAMES = [
  '',
  'Januari',
  'Februari',
  'Maret',
  'April',
  'Mei',
  'Juni',
  'Juli',
  'Agustus',
  'September',
  'Oktober',
  'November',
  'Desember',
];

export const MONTH_SHORTS = ['', 'Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];

export const COLOR_GUIDES: LiturgicalColorGuide[] = [
  {
    code: 'PUTIH',
    nameId: 'Putih (atau Emas)',
    nameBt: 'Bontar',
    nameLa: 'Albus',
    swatchHex: '#F5E9C0',
    meaning: 'Melambangkan kemuliaan, kesucian, terang ilahi, sukacita, dan kemenangan Kristus atas maut.',
    sundayUsage:
      'Semua Hari Minggu Masa Natal (termasuk Epifani & Pembaptisan Tuhan), semua Hari Minggu Masa Paskah, Hari Raya Tritunggal Mahakudus, Corpus Christi, dan Kristus Raja Semesta Alam.',
    weekdayAndFeastUsage:
      'Hari Raya & Pesta Tuhan Yesus (kecuali Sengsara-Nya), Santa Perawan Maria, para Malaikat, para Santo/Santa bukan Martir, Misa Pernikahan, Baptisan, Tahbisan, dan Semua Orang Kudus (1 Nov).',
    note: 'Warna emas atau perak dapat menggantikan warna putih pada perayaan yang sangat meriah.',
  },
  {
    code: 'HIJAU',
    nameId: 'Hijau',
    nameBt: 'Rata',
    nameLa: 'Viridis',
    swatchHex: '#235238',
    meaning: 'Melambangkan pengharapan, pertumbuhan hidup rohani, kesegaran iman, dan kesetiaan peziarahan umat Allah sehari-hari.',
    sundayUsage: 'Sebagian besar Hari Minggu Biasa (sekitar 33–34 minggu setahun) di luar Masa Adven, Natal, Prapaskah, dan Paskah.',
    weekdayAndFeastUsage: 'Hari-hari biasa (feria) sepanjang Masa Biasa apabila tidak ada perayaan khusus berwarna putih atau merah.',
  },
  {
    code: 'UNGU',
    nameId: 'Ungu',
    nameBt: 'Rara Tua',
    nameLa: 'Violaceus',
    swatchHex: '#523061',
    meaning: 'Melambangkan pertobatan, matiraga, kerendahan hati, doa yang mendalam, serta penantian penuh harapan.',
    sundayUsage: 'Minggu Adven I, II, dan IV; serta Minggu Prapaskah I, II, III, dan V.',
    weekdayAndFeastUsage: 'Rabu Abu, hari biasa Adven & Prapaskah, Peringatan Arwah (2 Nov), Sakramen Tobat, dan Misa Pemakaman/Arwah.',
  },
  {
    code: 'MERAH',
    nameId: 'Merah',
    nameBt: 'Rara',
    nameLa: 'Ruber',
    swatchHex: '#8F2323',
    meaning: 'Melambangkan api kasih Roh Kudus serta darah pengorbanan Kristus dan kesaksian iman para martir.',
    sundayUsage: 'Minggu Palma Mengenang Sengsara Tuhan dan Hari Raya Pentakosta.',
    weekdayAndFeastUsage: 'Jumat Agung, Pesta Salib Suci (14 Sep), Sakramen Krisma, serta pesta/peringatan para Rasul dan Martir.',
  },
  {
    code: 'MERAH_MUDA',
    nameId: 'Merah Muda (Rose)',
    nameBt: 'Rara Muda',
    nameLa: 'Rosaceus',
    swatchHex: '#AD4E70',
    meaning: 'Melambangkan fajar sukacita di pertengahan masa penantian dan matiraga.',
    sundayUsage: 'Hanya Minggu Adven III (Gaudete) dan Minggu Prapaskah IV (Laetare).',
    weekdayAndFeastUsage: 'Tidak dipakai pada hari biasa; bila tidak tersedia dapat diganti warna ungu.',
  },
  {
    code: 'HITAM',
    nameId: 'Hitam (Opsional)',
    nameBt: 'Birong',
    nameLa: 'Niger',
    swatchHex: '#2B2B2E',
    meaning: 'Melambangkan duka cita dan doa kerahiman bagi jiwa-jiwa yang telah berpulang.',
    sundayUsage: 'Tidak pernah digunakan pada Hari Minggu.',
    weekdayAndFeastUsage: 'Opsional pada Misa Arwah atau 2 November; di Indonesia umumnya diganti ungu atau putih.',
  },
];

export const CYCLE_GUIDES: LiturgicalCycleGuide[] = [
  {
    badge: 'A',
    title: 'Tahun A (Hari Minggu)',
    focus: 'Injil Matius',
    description: 'Bacaan Injil Hari Minggu berfokus pada Injil Matius yang menekankan Yesus sebagai Guru Agung dan penggenapan janji Perjanjian Lama.',
    exampleYears: '2023, 2026, 2029',
  },
  {
    badge: 'B',
    title: 'Tahun B (Hari Minggu)',
    focus: 'Injil Markus (+ Yohanes 6)',
    description: 'Menggunakan Injil Markus yang padat dan langsung, dilengkapi Yohanes bab 6 (Roti Hidup) pada beberapa minggu.',
    exampleYears: '2024, 2027, 2030',
  },
  {
    badge: 'C',
    title: 'Tahun C (Hari Minggu)',
    focus: 'Injil Lukas',
    description: 'Menggunakan Injil Lukas yang menonjolkan kerahiman Allah, peran Roh Kudus, doa, Maria, dan perhatian kepada kaum miskin.',
    exampleYears: '2025, 2028, 2031',
  },
  {
    badge: 'I',
    title: 'Siklus I (Hari Biasa)',
    focus: 'Tahun Ganjil',
    description: 'Dipakai untuk Bacaan I hari Senin–Sabtu pada Masa Biasa di tahun ganjil.',
    exampleYears: '2025, 2027, 2029',
  },
  {
    badge: 'II',
    title: 'Siklus II (Hari Biasa)',
    focus: 'Tahun Genap',
    description: 'Dipakai untuk Bacaan I hari Senin–Sabtu pada Masa Biasa di tahun genap (bergantian dengan Siklus I).',
    exampleYears: '2024, 2026, 2028',
  },
];

export const RANK_GUIDES: CelebrationRankGuide[] = [
  {
    rank: 'Hari Raya',
    latinName: 'Solemnitas',
    gloria: 'Ya',
    creed: 'Ya',
    readings: '3 Bacaan',
    description: 'Tingkatan tertinggi perayaan iman (Natal, Paskah, Pentakosta, Maria Bunda Allah, Petrus & Paulus, Semua Orang Kudus).',
  },
  {
    rank: 'Pesta',
    latinName: 'Festum',
    gloria: 'Ya',
    creed: 'Kecuali non-Minggu',
    readings: '2 Bacaan',
    description: 'Perayaan peristiwa penting keselamatan atau tokoh besar (para Rasul, Pengarang Injil, St. Stefanus, Keluarga Kudus).',
  },
  {
    rank: 'Peringatan Wajib',
    latinName: 'Memoria Obligatoria',
    gloria: 'Tidak',
    creed: 'Tidak',
    readings: '2 Bacaan',
    description: 'Penghormatan wajib bagi para kudus penting di seluruh Gereja semesta.',
  },
  {
    rank: 'Peringatan Fakultatif',
    latinName: 'Memoria ad libitum',
    gloria: 'Tidak',
    creed: 'Tidak',
    readings: '2 Bacaan',
    description: 'Pilihan devosi setempat atau dapat menggunakan Misa hari biasa (feria).',
  },
  {
    rank: 'Oktaf',
    latinName: 'Octava',
    gloria: 'Ya (Natal & Paskah)',
    creed: 'Sesuai hari',
    readings: '2–3 Bacaan',
    description: 'Perpanjangan 8 hari berturut-turut untuk Oktaf Natal (25 Des–1 Jan) dan Oktaf Paskah.',
  },
  {
    rank: 'Hari Biasa',
    latinName: 'Feria',
    gloria: 'Tidak',
    creed: 'Tidak',
    readings: '2 Bacaan',
    description: 'Hari Senin sampai Sabtu tanpa perayaan khusus, mengikuti Siklus I atau II.',
  },
];

export const SEASON_GUIDES: LiturgicalSeasonGuide[] = [
  { season: 'Masa Adven', colorCode: 'UNGU', duration: '4 Minggu', description: 'Penantian dan persiapan menyambut kedatangan Kristus (Minggu III: Merah Muda).' },
  { season: 'Masa Natal', colorCode: 'PUTIH', duration: '25 Des – Pembaptisan Tuhan', description: 'Merayakan kelahiran Yesus Kristus, Oktaf Natal, Epifani, dan Keluarga Kudus.' },
  { season: 'Masa Biasa I', colorCode: 'HIJAU', duration: 'Antara Natal & Rabu Abu', description: 'Mengikuti karya dan pewartaan Tuhan Yesus sehari-hari.' },
  { season: 'Masa Prapaskah', colorCode: 'UNGU', duration: '40 Hari', description: 'Masa doa, puasa, dan amal kasih menyambut Paskah (Minggu IV: Merah Muda; Palma: Merah).' },
  { season: 'Trihari Suci', colorCode: 'MERAH', duration: 'Kamis Putih – Malam Paskah', description: 'Puncak tahun liturgi: Perjamuan Terakhir (Putih), Jumat Agung (Merah), Kebangkitan Tuhan (Putih).' },
  { season: 'Masa Paskah', colorCode: 'PUTIH', duration: '50 Hari', description: 'Sukacita kebangkitan; doa Angelus berganti Regina Caeli hingga Pentakosta (Merah).' },
  { season: 'Masa Biasa II', colorCode: 'HIJAU', duration: 'Usai Pentakosta – Akhir Tahun', description: 'Pertumbuhan iman menuju Hari Raya Kristus Raja Semesta Alam (Putih).' },
];

export const FULL_YEAR_SAINTS: RomanCalendarEntry[] = [
  // JAN
  { month: 1, day: 1, name: 'Santa Maria Bunda Allah (Oktaf Natal)', rank: 'Hari Raya', colorCode: 'PUTIH' },
  { month: 1, day: 2, name: 'St. Basilius Agung & St. Gregorius dari Nazianze', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 1, day: 3, name: 'Nama Tersuci Yesus', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 1, day: 6, name: 'Hari Raya Penampakan Tuhan (Epifani)', rank: 'Hari Raya', colorCode: 'PUTIH', note: 'Di Indonesia dirayakan Minggu antara 2–8 Jan.' },
  { month: 1, day: 7, name: 'St. Raimundus dari Penyafort, Imam', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 1, day: 13, name: 'St. Hilarius dari Poitiers, Uskup & Pujangga', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 1, day: 17, name: 'St. Antonius, Abas', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 1, day: 20, name: 'St. Fabianus & St. Sebastianus, Martir', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 1, day: 21, name: 'St. Agnes, Perawan & Martir', rank: 'Peringatan Wajib', colorCode: 'MERAH' },
  { month: 1, day: 22, name: 'St. Vinsensius dari Saragossa, Diakon & Martir', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 1, day: 24, name: 'St. Fransiskus de Sales, Uskup & Pujangga', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 1, day: 25, name: 'Pertobatan St. Paulus, Rasul', rank: 'Pesta', colorCode: 'PUTIH' },
  { month: 1, day: 26, name: 'St. Timotius & St. Titus, Uskup', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 1, day: 27, name: 'St. Angela Merici, Perawan', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 1, day: 28, name: 'St. Thomas Aquinas, Imam & Pujangga', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 1, day: 31, name: 'St. Yohanes Bosco, Imam', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  // FEB
  { month: 2, day: 2, name: 'Yesus Dipersembahkan di Bait Allah', rank: 'Pesta', colorCode: 'PUTIH' },
  { month: 2, day: 3, name: 'St. Blasius, Martir; St. Ansgarius, Uskup', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 2, day: 5, name: 'St. Agata, Perawan & Martir', rank: 'Peringatan Wajib', colorCode: 'MERAH' },
  { month: 2, day: 6, name: 'St. Paulus Miki & kawan-kawan, Martir', rank: 'Peringatan Wajib', colorCode: 'MERAH' },
  { month: 2, day: 8, name: 'St. Hieronimus Emilianus; St. Yosefina Bakhita', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 2, day: 10, name: 'St. Skolastika, Perawan', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 2, day: 11, name: 'Santa Perawan Maria dari Lourdes', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 2, day: 14, name: 'St. Sirilus & St. Metodius', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 2, day: 17, name: 'Tujuh Pendiri Ordo Hamba-Hamba Maria', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 2, day: 21, name: 'St. Petrus Damianus, Uskup & Pujangga', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 2, day: 22, name: 'Takhta St. Petrus, Rasul', rank: 'Pesta', colorCode: 'PUTIH' },
  { month: 2, day: 23, name: 'St. Polikarpus, Uskup & Martir', rank: 'Peringatan Wajib', colorCode: 'MERAH' },
  { month: 2, day: 27, name: 'St. Gregorius dari Narek, Abas & Pujangga', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  // MAR
  { month: 3, day: 4, name: 'St. Kasimirus', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 3, day: 7, name: 'St. Perpetua & St. Felisitas, Martir', rank: 'Peringatan Wajib', colorCode: 'MERAH' },
  { month: 3, day: 8, name: 'St. Yohanes dari Allah, Biarawan', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 3, day: 9, name: 'St. Fransiska dari Roma, Biarawati', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 3, day: 17, name: 'St. Patrisius, Uskup', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 3, day: 18, name: 'St. Sirilus dari Yerusalem, Uskup & Pujangga', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 3, day: 19, name: 'St. Yusuf, Suami Santa Perawan Maria', rank: 'Hari Raya', colorCode: 'PUTIH' },
  { month: 3, day: 23, name: 'St. Turibius dari Mongrovejo, Uskup', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 3, day: 25, name: 'Kabar Sukacita (Santa Perawan Maria)', rank: 'Hari Raya', colorCode: 'PUTIH' },
  // APR
  { month: 4, day: 2, name: 'St. Fransiskus dari Paola, Pertapa', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 4, day: 4, name: 'St. Isidorus, Uskup & Pujangga', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 4, day: 5, name: 'St. Vinsensius Ferrer, Imam', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 4, day: 7, name: 'St. Yohanes Pembaptis de la Salle, Imam', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 4, day: 11, name: 'St. Stanislaus, Uskup & Martir', rank: 'Peringatan Wajib', colorCode: 'MERAH' },
  { month: 4, day: 13, name: 'St. Martinus I, Paus & Martir', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 4, day: 21, name: 'St. Anselmus, Uskup & Pujangga', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 4, day: 23, name: 'St. Georgius, Martir; St. Adalbertus', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 4, day: 24, name: 'St. Fidelis dari Sigmaringen, Imam & Martir', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 4, day: 25, name: 'St. Markus, Pengarang Injil', rank: 'Pesta', colorCode: 'MERAH' },
  { month: 4, day: 28, name: 'St. Petrus Chanel; St. Louis de Montfort', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 4, day: 29, name: 'St. Katarina dari Siena, Perawan & Pujangga', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 4, day: 30, name: 'St. Pius V, Paus', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  // MEI
  { month: 5, day: 1, name: 'St. Yusuf Pekerja', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 5, day: 2, name: 'St. Atanasius, Uskup & Pujangga', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 5, day: 3, name: 'St. Filipus & St. Yakobus, Rasul', rank: 'Pesta', colorCode: 'MERAH' },
  { month: 5, day: 10, name: 'St. Yohanes dari Avila, Imam & Pujangga', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 5, day: 12, name: 'St. Nereus, Akhilleus & Pankrasius, Martir', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 5, day: 13, name: 'Santa Perawan Maria dari Fatima', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 5, day: 14, name: 'St. Matias, Rasul', rank: 'Pesta', colorCode: 'MERAH' },
  { month: 5, day: 18, name: 'St. Yohanes I, Paus & Martir', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 5, day: 20, name: 'St. Bernardinus dari Siena, Imam', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 5, day: 21, name: 'St. Kristoforus Magallanes & kawan-kawan, Martir', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 5, day: 22, name: 'St. Rita dari Cascia, Biarawati', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 5, day: 25, name: 'St. Beda Venerabilis; St. Gregorius VII', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 5, day: 26, name: 'St. Filipus Neri, Imam', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 5, day: 27, name: 'St. Agustinus dari Canterbury, Uskup', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 5, day: 29, name: 'St. Paulus VI, Paus', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 5, day: 31, name: 'Kunjungan Santa Perawan Maria', rank: 'Pesta', colorCode: 'PUTIH' },
  // JUN
  { month: 6, day: 1, name: 'St. Yustinus, Martir', rank: 'Peringatan Wajib', colorCode: 'MERAH' },
  { month: 6, day: 2, name: 'St. Marselinus & St. Petrus, Martir', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 6, day: 3, name: 'St. Karolus Lwanga & kawan-kawan, Martir', rank: 'Peringatan Wajib', colorCode: 'MERAH' },
  { month: 6, day: 5, name: 'St. Bonifasius, Uskup & Martir', rank: 'Peringatan Wajib', colorCode: 'MERAH' },
  { month: 6, day: 6, name: 'St. Norbertus, Uskup', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 6, day: 9, name: 'St. Efrem, Diakon & Pujangga', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 6, day: 11, name: 'St. Barnabas, Rasul', rank: 'Peringatan Wajib', colorCode: 'MERAH' },
  { month: 6, day: 13, name: 'St. Antonius dari Padua, Imam & Pujangga', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 6, day: 19, name: 'St. Romualdus, Abas', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 6, day: 21, name: 'St. Aloysius Gonzaga, Biarawan', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 6, day: 22, name: 'St. Yohanes Fisher & St. Thomas More, Martir', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 6, day: 24, name: 'Kelahiran St. Yohanes Pembaptis', rank: 'Hari Raya', colorCode: 'PUTIH' },
  { month: 6, day: 27, name: 'St. Sirilus dari Aleksandria, Uskup & Pujangga', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 6, day: 28, name: 'St. Ireneus, Uskup & Martir', rank: 'Peringatan Wajib', colorCode: 'MERAH' },
  { month: 6, day: 29, name: 'St. Petrus & St. Paulus, Rasul', rank: 'Hari Raya', colorCode: 'MERAH' },
  { month: 6, day: 30, name: 'Para Martir Pertama Gereja Roma', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  // JUL
  { month: 7, day: 3, name: 'St. Thomas, Rasul', rank: 'Pesta', colorCode: 'MERAH' },
  { month: 7, day: 4, name: 'St. Elisabet dari Portugal', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 7, day: 5, name: 'St. Antonius Maria Zaccaria, Imam', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 7, day: 6, name: 'St. Maria Goretti, Perawan & Martir', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 7, day: 9, name: 'St. Agustinus Zhao Rong & kawan-kawan, Martir', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 7, day: 11, name: 'St. Benediktus, Abas', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 7, day: 13, name: 'St. Henrikus', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 7, day: 14, name: 'St. Kamillus dari Lellis, Imam', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 7, day: 15, name: 'St. Bonaventura, Uskup & Pujangga', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 7, day: 16, name: 'Santa Perawan Maria dari Gunung Karmel', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 7, day: 20, name: 'St. Apollinaris, Uskup & Martir', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 7, day: 21, name: 'St. Laurensius dari Brindisi, Imam & Pujangga', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 7, day: 22, name: 'St. Maria Magdalena', rank: 'Pesta', colorCode: 'PUTIH' },
  { month: 7, day: 23, name: 'St. Brigita, Biarawati', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 7, day: 24, name: 'St. Sarbelius Makhluf, Imam', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 7, day: 25, name: 'St. Yakobus, Rasul', rank: 'Pesta', colorCode: 'MERAH' },
  { month: 7, day: 26, name: 'St. Yoakim & St. Anna, Orang Tua Maria', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 7, day: 29, name: 'St. Marta, Maria, dan Lazarus', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 7, day: 30, name: 'St. Petrus Krisologus, Uskup & Pujangga', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 7, day: 31, name: 'St. Ignatius dari Loyola, Imam', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  // AGU
  { month: 8, day: 1, name: 'St. Alfonsus Maria de Liguori, Uskup & Pujangga', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 8, day: 2, name: 'St. Eusebius dari Vercelli; St. Petrus Yulianus Eymard', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 8, day: 4, name: 'St. Yohanes Maria Vianney, Imam', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 8, day: 5, name: 'Pemberkatan Basilika Santa Maria Maggiore', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 8, day: 6, name: 'Transfigurasi Tuhan', rank: 'Pesta', colorCode: 'PUTIH' },
  { month: 8, day: 7, name: 'St. Sikstus II & kawan-kawan, Martir', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 8, day: 8, name: 'St. Dominikus, Imam', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 8, day: 9, name: 'St. Teresa Benedikta dari Salib (Edith Stein), Martir', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 8, day: 10, name: 'St. Laurensius, Diakon & Martir', rank: 'Pesta', colorCode: 'MERAH' },
  { month: 8, day: 11, name: 'St. Klara dari Assisi, Perawan', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 8, day: 12, name: 'St. Yohana Fransiska de Chantal, Biarawati', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 8, day: 13, name: 'St. Pontianus & St. Hippolitus, Martir', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 8, day: 14, name: 'St. Maksimilianus Maria Kolbe, Imam & Martir', rank: 'Peringatan Wajib', colorCode: 'MERAH' },
  { month: 8, day: 15, name: 'Santa Perawan Maria Diangkat ke Surga', rank: 'Hari Raya', colorCode: 'PUTIH' },
  { month: 8, day: 16, name: 'St. Stefanus dari Hongaria', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 8, day: 19, name: 'St. Yohanes Eudes, Imam', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 8, day: 20, name: 'St. Bernardus, Abas & Pujangga', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 8, day: 21, name: 'St. Pius X, Paus', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 8, day: 22, name: 'Santa Perawan Maria Ratu', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 8, day: 23, name: 'St. Rosa dari Lima, Perawan', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 8, day: 24, name: 'St. Bartolomeus, Rasul', rank: 'Pesta', colorCode: 'MERAH' },
  { month: 8, day: 25, name: 'St. Louis; St. Yosef Calasanz', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 8, day: 27, name: 'St. Monika', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 8, day: 28, name: 'St. Agustinus, Uskup & Pujangga', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 8, day: 29, name: 'Wafatnya St. Yohanes Pembaptis, Martir', rank: 'Peringatan Wajib', colorCode: 'MERAH' },
  // SEP
  { month: 9, day: 3, name: 'St. Gregorius Agung, Paus & Pujangga', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 9, day: 8, name: 'Kelahiran Santa Perawan Maria', rank: 'Pesta', colorCode: 'PUTIH' },
  { month: 9, day: 9, name: 'St. Petrus Claver, Imam', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 9, day: 12, name: 'Nama Tersuci Maria', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 9, day: 13, name: 'St. Yohanes Krisostomus, Uskup & Pujangga', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 9, day: 14, name: 'Pesta Salib Suci', rank: 'Pesta', colorCode: 'MERAH' },
  { month: 9, day: 15, name: 'Santa Perawan Maria Berdukacita', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 9, day: 16, name: 'St. Kornelius & St. Siprianus, Martir', rank: 'Peringatan Wajib', colorCode: 'MERAH' },
  { month: 9, day: 17, name: 'St. Robertus Bellarminus; St. Hildegardis', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 9, day: 19, name: 'St. Yanuarius, Uskup & Martir', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 9, day: 20, name: 'St. Andreas Kim Tae-gon & kawan-kawan, Martir', rank: 'Peringatan Wajib', colorCode: 'MERAH' },
  { month: 9, day: 21, name: 'St. Matius, Rasul & Pengarang Injil', rank: 'Pesta', colorCode: 'MERAH' },
  { month: 9, day: 23, name: 'St. Pio dari Pietrelcina (Padre Pio)', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 9, day: 26, name: 'St. Kosmas & St. Damianus, Martir', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 9, day: 27, name: 'St. Vinsensius a Paulo, Imam', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 9, day: 28, name: 'St. Wenseslaus; St. Laurensius Ruiz, Martir', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 9, day: 29, name: 'St. Mikael, St. Gabriel & St. Rafael, Malaikat Agung', rank: 'Pesta', colorCode: 'PUTIH' },
  { month: 9, day: 30, name: 'St. Hieronimus, Imam & Pujangga', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  // OKT
  { month: 10, day: 1, name: 'St. Theresia dari Kanak-Kanak Yesus', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 10, day: 2, name: 'Para Malaikat Pelindung', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 10, day: 4, name: 'St. Fransiskus dari Assisi', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 10, day: 5, name: 'St. Faustina Kowalska, Perawan', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 10, day: 6, name: 'St. Bruno, Imam', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 10, day: 7, name: 'Santa Perawan Maria Ratu Rosario', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 10, day: 9, name: 'St. Dionisius & kawan-kawan, Martir', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 10, day: 11, name: 'St. Yohanes XXIII, Paus', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 10, day: 14, name: 'St. Kalistus I, Paus & Martir', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 10, day: 15, name: 'St. Teresa dari Yesus (Avila), Pujangga', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 10, day: 16, name: 'St. Hedwig; St. Margareta Maria Alacoque', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 10, day: 17, name: 'St. Ignatius dari Antiokhia, Uskup & Martir', rank: 'Peringatan Wajib', colorCode: 'MERAH' },
  { month: 10, day: 18, name: 'St. Lukas, Pengarang Injil', rank: 'Pesta', colorCode: 'MERAH' },
  { month: 10, day: 19, name: 'St. Yohanes de Brebeuf & Paulus dari Salib', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 10, day: 22, name: 'St. Yohanes Paulus II, Paus', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 10, day: 23, name: 'St. Yohanes dari Kapistrano, Imam', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 10, day: 24, name: 'St. Antonius Maria Claret, Uskup', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 10, day: 28, name: 'St. Simon & St. Yudas, Rasul', rank: 'Pesta', colorCode: 'MERAH' },
  // NOV
  { month: 11, day: 1, name: 'Hari Raya Semua Orang Kudus', rank: 'Hari Raya', colorCode: 'PUTIH' },
  { month: 11, day: 2, name: 'Peringatan Arwah Semua Orang Beriman', rank: 'Peringatan Wajib', colorCode: 'UNGU' },
  { month: 11, day: 3, name: 'St. Martinus de Porres, Biarawan', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 11, day: 4, name: 'St. Karolus Borromeus, Uskup', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 11, day: 9, name: 'Pemberkatan Basilika Lateran', rank: 'Pesta', colorCode: 'PUTIH' },
  { month: 11, day: 10, name: 'St. Leo Agung, Paus & Pujangga', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 11, day: 11, name: 'St. Martinus dari Tours, Uskup', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 11, day: 12, name: 'St. Yosafat, Uskup & Martir', rank: 'Peringatan Wajib', colorCode: 'MERAH' },
  { month: 11, day: 15, name: 'St. Albertus Agung, Uskup & Pujangga', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 11, day: 16, name: 'St. Margareta dari Skotlandia; St. Gertrudis', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 11, day: 17, name: 'St. Elisabet dari Hongaria, Biarawati', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 11, day: 18, name: 'Pemberkatan Basilika St. Petrus & St. Paulus', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 11, day: 21, name: 'Santa Perawan Maria Dipersembahkan kepada Allah', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 11, day: 22, name: 'St. Sesilia, Perawan & Martir', rank: 'Peringatan Wajib', colorCode: 'MERAH' },
  { month: 11, day: 23, name: 'St. Klemens I, Paus & Martir', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 11, day: 24, name: 'St. Andreas Dung-Lac & kawan-kawan, Martir', rank: 'Peringatan Wajib', colorCode: 'MERAH' },
  { month: 11, day: 25, name: 'St. Katarina dari Aleksandria, Martir', rank: 'Peringatan Fakultatif', colorCode: 'MERAH' },
  { month: 11, day: 30, name: 'St. Andreas, Rasul', rank: 'Pesta', colorCode: 'MERAH' },
  // DES
  { month: 12, day: 3, name: 'St. Fransiskus Xaverius, Imam', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 12, day: 4, name: 'St. Yohanes dari Damaskus, Imam & Pujangga', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 12, day: 6, name: 'St. Nikolaus, Uskup', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 12, day: 7, name: 'St. Ambrosius, Uskup & Pujangga', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 12, day: 8, name: 'Santa Perawan Maria Dikandung Tanpa Noda', rank: 'Hari Raya', colorCode: 'PUTIH' },
  { month: 12, day: 9, name: 'St. Yohanes Diego Cuauhtlatoatzin', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 12, day: 10, name: 'Santa Perawan Maria dari Loreto', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 12, day: 11, name: 'St. Damasus I, Paus', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 12, day: 12, name: 'Santa Perawan Maria dari Guadalupe', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 12, day: 13, name: 'St. Lusia, Perawan & Martir', rank: 'Peringatan Wajib', colorCode: 'MERAH' },
  { month: 12, day: 14, name: 'St. Yohanes dari Salib, Imam & Pujangga', rank: 'Peringatan Wajib', colorCode: 'PUTIH' },
  { month: 12, day: 21, name: 'St. Petrus Kanisius, Imam & Pujangga', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 12, day: 23, name: 'St. Yohanes dari Kanty, Imam', rank: 'Peringatan Fakultatif', colorCode: 'PUTIH' },
  { month: 12, day: 25, name: 'Kelahiran Tuhan Kita Yesus Kristus (Natal)', rank: 'Hari Raya', colorCode: 'PUTIH' },
  { month: 12, day: 26, name: 'St. Stefanus, Martir Pertama', rank: 'Pesta', colorCode: 'MERAH' },
  { month: 12, day: 27, name: 'St. Yohanes, Rasul & Pengarang Injil', rank: 'Pesta', colorCode: 'PUTIH' },
  { month: 12, day: 28, name: 'Kanak-kanak Suci, Martir', rank: 'Pesta', colorCode: 'MERAH' },
  { month: 12, day: 29, name: 'St. Thomas Becket, Uskup & Martir (Oktaf Natal)', rank: 'Oktaf / Peringatan', colorCode: 'PUTIH' },
  { month: 12, day: 30, name: 'Hari Keenam dalam Oktaf Natal', rank: 'Oktaf', colorCode: 'PUTIH' },
  { month: 12, day: 31, name: 'St. Silvester I, Paus (Oktaf Natal)', rank: 'Oktaf / Peringatan', colorCode: 'PUTIH' },
];
