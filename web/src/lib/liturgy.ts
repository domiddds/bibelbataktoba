import type { LiturgicalColorCode } from './types';

export interface LiturgicalPalette {
  code: LiturgicalColorCode;
  labelId: string;
  labelBt: string;
  labelEn: string;
  labelLa: string;
  heroFill: string;
  heroInk: string;
  heroInkMuted: string;
  heroAccentDot: string;
  accentOnDark: string;
  onAccentOnDark: string;
  accentOnLight: string;
  onAccentOnLight: string;
  calendarDot: string;
  meaningId: string;
}

export const LITURGICAL_PALETTES: Record<LiturgicalColorCode, LiturgicalPalette> = {
  PUTIH: {
    code: 'PUTIH',
    labelId: 'Putih',
    labelBt: 'Bontar',
    labelEn: 'White / Gold',
    labelLa: 'Albus',
    heroFill: '#F5E9C0',
    heroInk: '#2A2314',
    heroInkMuted: '#5A4E33',
    heroAccentDot: '#4F4329',
    accentOnDark: '#F2DE9B',
    onAccentOnDark: '#261F0E',
    accentOnLight: '#8C6B14',
    onAccentOnLight: '#FFFFFF',
    calendarDot: '#E6CE81',
    meaningId:
      'Lambang kemuliaan, sukacita, kesucian, dan kemenangan Kristus atas maut. Digunakan pada Masa Natal, Masa Paskah, dan Hari Raya Tuhan, Maria, serta para kudus non-martir.',
  },
  HIJAU: {
    code: 'HIJAU',
    labelId: 'Hijau',
    labelBt: 'Rata',
    labelEn: 'Green',
    labelLa: 'Viridis',
    heroFill: '#CBE0CE',
    heroInk: '#122719',
    heroInkMuted: '#33523D',
    heroAccentDot: '#225433',
    accentOnDark: '#A7D1B0',
    onAccentOnDark: '#102416',
    accentOnLight: '#2B5B3F',
    onAccentOnLight: '#FFFFFF',
    calendarDot: '#69A878',
    meaningId:
      'Lambang pengharapan, pertumbuhan rohani, dan kesetiaan hidup sehari-hari bersama Kristus selama Masa Biasa.',
  },
  UNGU: {
    code: 'UNGU',
    labelId: 'Ungu',
    labelBt: 'Rara Tua',
    labelEn: 'Violet',
    labelLa: 'Violaceus',
    heroFill: '#DFCFE8',
    heroInk: '#26132D',
    heroInkMuted: '#4E355A',
    heroAccentDot: '#5D346E',
    accentOnDark: '#CFAEE0',
    onAccentOnDark: '#25122D',
    accentOnLight: '#5B3566',
    onAccentOnLight: '#FFFFFF',
    calendarDot: '#9F73B3',
    meaningId:
      'Lambang pertobatan, matiraga, penantian penuh harapan, dan doa yang mendalam pada Masa Adven serta Masa Prapaskah.',
  },
  MERAH: {
    code: 'MERAH',
    labelId: 'Merah',
    labelBt: 'Rara',
    labelEn: 'Red',
    labelLa: 'Ruber',
    heroFill: '#EED0CE',
    heroInk: '#321012',
    heroInkMuted: '#633134',
    heroAccentDot: '#8C242B',
    accentOnDark: '#E89A9A',
    onAccentOnDark: '#311012',
    accentOnLight: '#8C242B',
    onAccentOnLight: '#FFFFFF',
    calendarDot: '#D15B60',
    meaningId:
      'Lambang api Roh Kudus dan darah kesaksian iman. Digunakan pada Minggu Palma, Jumat Agung, Pentakosta, dan peringatan para martir.',
  },
  MERAH_MUDA: {
    code: 'MERAH_MUDA',
    labelId: 'Merah Muda',
    labelBt: 'Rara Muda',
    labelEn: 'Rose',
    labelLa: 'Rosaceus',
    heroFill: '#F3D5E0',
    heroInk: '#351522',
    heroInkMuted: '#633749',
    heroAccentDot: '#9A3E5F',
    accentOnDark: '#E8A9BF',
    onAccentOnDark: '#331420',
    accentOnLight: '#A44E6B',
    onAccentOnLight: '#FFFFFF',
    calendarDot: '#D97D9B',
    meaningId:
      'Lambang sukacita di tengah penantian dan pertobatan, khusus dikenakan pada Minggu Adven III (Gaudete) dan Minggu Prapaskah IV (Laetare).',
  },
};

export function normalizeColor(raw?: string): LiturgicalColorCode {
  switch ((raw || '').trim().toUpperCase()) {
    case 'HIJAU':
    case 'GREEN':
      return 'HIJAU';
    case 'UNGU':
    case 'VIOLET':
    case 'PURPLE':
      return 'UNGU';
    case 'MERAH':
    case 'RED':
      return 'MERAH';
    case 'MERAH_MUDA':
    case 'ROSE':
    case 'PINK':
      return 'MERAH_MUDA';
    default:
      return 'PUTIH';
  }
}

export function liturgicalPaletteFor(code: string): LiturgicalPalette {
  return LITURGICAL_PALETTES[normalizeColor(code)];
}

export interface LiturgicalDayInfo {
  dateKey: string;
  formattedDateId: string;
  year: number;
  month: number;
  day: number;
  sundayCycle: 'A' | 'B' | 'C';
  weekdayCycle: 'I' | 'II';
  seasonNameId: string;
  defaultTitleId: string;
  rank: string;
  colorCode: LiturgicalColorCode;
  isEasterSeason: boolean;
  explanation: string;
}

const DAYS = ['Minggu', 'Senin', 'Selasa', 'Rabu', 'Kamis', 'Jumat', 'Sabtu'];
const MONTHS = [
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

function computeEaster(year: number): Date {
  const a = year % 19;
  const b = Math.floor(year / 100);
  const c = year % 100;
  const d = Math.floor(b / 4);
  const e = b % 4;
  const f = Math.floor((b + 8) / 25);
  const g = Math.floor((b - f + 1) / 3);
  const h = (19 * a + b - d - g + 15) % 30;
  const i = Math.floor(c / 4);
  const k = c % 4;
  const l = (32 + 2 * e + 2 * i - h - k) % 7;
  const m = Math.floor((a + 11 * h + 22 * l) / 451);
  const month = Math.floor((h + l - 7 * m + 114) / 31);
  const day = ((h + l - 7 * m + 114) % 31) + 1;
  return new Date(year, month - 1, day, 12, 0, 0);
}

function firstSundayOfAdvent(year: number): Date {
  const nov30 = new Date(year, 10, 30, 12, 0, 0);
  const dow = nov30.getDay(); // Sun=0..Sat=6
  const offset = dow === 0 ? 0 : dow === 1 ? -1 : dow === 2 ? -2 : dow === 3 ? -3 : dow === 4 ? 3 : dow === 5 ? 2 : 1;
  nov30.setDate(nov30.getDate() + offset);
  return nov30;
}

function diffDays(a: Date, b: Date): number {
  return Math.round((a.getTime() - b.getTime()) / (24 * 60 * 60 * 1000));
}

export function dateKeyFor(year: number, month: number, day: number): string {
  return `${String(year).padStart(4, '0')}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
}

export function liturgicalInfoFor(year: number, month: number, day: number): LiturgicalDayInfo {
  const target = new Date(year, month - 1, day, 12, 0, 0);
  const dow = target.getDay();
  const key = dateKeyFor(year, month, day);
  const formattedDateId = `${DAYS[dow]}, ${day} ${MONTHS[month]} ${year}`;

  const advent = firstSundayOfAdvent(year);
  const litYear = target.getTime() >= advent.getTime() ? year + 1 : year;
  const sundayCycle: 'A' | 'B' | 'C' = litYear % 3 === 1 ? 'A' : litYear % 3 === 2 ? 'B' : 'C';
  const weekdayCycle: 'I' | 'II' = year % 2 === 1 ? 'I' : 'II';

  const easter = computeEaster(year);
  const dEaster = diffDays(target, easter);
  const isAdvent = target.getTime() >= advent.getTime() && (month === 11 || (month === 12 && day < 25));
  const isLent = dEaster >= -46 && dEaster <= -1;
  const isEasterSeason = dEaster >= 0 && dEaster <= 49;

  let season = 'Masa Biasa';
  let title = dow === 0 ? 'Hari Minggu Biasa' : 'Hari Biasa';
  let rank = dow === 0 ? 'Minggu' : 'Feria';
  let color: LiturgicalColorCode = 'HIJAU';

  if (month === 12 && day === 25) {
    [season, title, rank, color] = ['Masa Natal', 'Hari Raya Natal Tuhan Kita Yesus Kristus', 'Hari Raya', 'PUTIH'];
  } else if (month === 12 && day === 26) {
    [season, title, rank, color] = ['Oktaf Natal', 'Pesta St. Stefanus, Martir Pertama', 'Pesta', 'MERAH'];
  } else if (month === 12 && day === 27) {
    [season, title, rank, color] =
      dow === 0
        ? ['Oktaf Natal', 'Pesta Keluarga Kudus: Yesus, Maria, dan Yusuf', 'Pesta', 'PUTIH']
        : ['Oktaf Natal', 'Pesta St. Yohanes, Rasul dan Pengarang Injil', 'Pesta', 'PUTIH'];
  } else if (month === 12 && day === 28) {
    [season, title, rank, color] = ['Oktaf Natal', 'Pesta Kanak-kanak Suci, Martir', 'Pesta', 'MERAH'];
  } else if (month === 12 && day === 29) {
    [season, title, rank, color] = ['Oktaf Natal', 'Hari Kelima dalam Oktaf Natal', 'Oktaf', 'PUTIH'];
  } else if (month === 12 && day === 30) {
    [season, title, rank, color] = ['Oktaf Natal', 'Hari Keenam dalam Oktaf Natal', 'Oktaf', 'PUTIH'];
  } else if (month === 12 && day === 31) {
    [season, title, rank, color] = ['Oktaf Natal', 'Hari Ketujuh dalam Oktaf Natal', 'Oktaf', 'PUTIH'];
  } else if (month === 1 && day === 1) {
    [season, title, rank, color] = ['Oktaf Natal', 'Hari Raya Santa Maria Bunda Allah', 'Hari Raya', 'PUTIH'];
  } else if (month === 1 && day === 6) {
    [season, title, rank, color] = ['Masa Natal', 'Hari Raya Penampakan Tuhan (Epifani)', 'Hari Raya', 'PUTIH'];
  } else if (month === 1 && day <= 12) {
    [season, title, rank, color] = ['Masa Natal', 'Masa Natal', 'Feria', 'PUTIH'];
  } else if (month === 6 && day === 29) {
    [season, title, rank, color] = ['Masa Biasa', 'Hari Raya St. Petrus dan St. Paulus, Rasul', 'Hari Raya', 'MERAH'];
  } else if (month === 8 && day === 15) {
    [season, title, rank, color] = ['Masa Biasa', 'Hari Raya Santa Maria Diangkat ke Surga', 'Hari Raya', 'PUTIH'];
  } else if (month === 11 && day === 1) {
    [season, title, rank, color] = ['Masa Biasa', 'Hari Raya Semua Orang Kudus', 'Hari Raya', 'PUTIH'];
  } else if (month === 11 && day === 2) {
    [season, title, rank, color] = ['Masa Biasa', 'Peringatan Arwah Semua Orang Beriman', 'Peringatan', 'UNGU'];
  } else if (month === 12 && day === 8) {
    [season, title, rank, color] = ['Masa Adven', 'Hari Raya Santa Perawan Maria Dikandung Tanpa Noda', 'Hari Raya', 'PUTIH'];
  } else if (dEaster === 0) {
    [season, title, rank, color] = ['Masa Paskah', 'Hari Raya Paskah Kebangkitan Tuhan', 'Hari Raya', 'PUTIH'];
  } else if (dEaster === 49) {
    [season, title, rank, color] = ['Masa Paskah', 'Hari Raya Pentakosta', 'Hari Raya', 'MERAH'];
  } else if (dEaster === -7) {
    [season, title, rank, color] = ['Pekan Suci', 'Minggu Palma Mengenang Sengsara Tuhan', 'Hari Raya', 'MERAH'];
  } else if (dEaster === -3) {
    [season, title, rank, color] = ['Trihari Suci', 'Kamis Putih Perjamuan Tuhan', 'Trihari Suci', 'PUTIH'];
  } else if (dEaster === -2) {
    [season, title, rank, color] = ['Trihari Suci', 'Jumat Agung Mengenang Sengsara Tuhan', 'Trihari Suci', 'MERAH'];
  } else if (dEaster === -46) {
    [season, title, rank, color] = ['Masa Prapaskah', 'Rabu Abu', 'Hari Puasa & Pantang', 'UNGU'];
  } else if (dEaster === -21) {
    [season, title, rank, color] = ['Masa Prapaskah', 'Minggu Prapaskah IV (Laetare)', 'Minggu', 'MERAH_MUDA'];
  } else if (isAdvent && dow === 0 && diffDays(target, advent) === 14) {
    [season, title, rank, color] = ['Masa Adven', 'Minggu Adven III (Gaudete)', 'Minggu', 'MERAH_MUDA'];
  } else if (isAdvent) {
    [season, title, rank, color] = ['Masa Adven', dow === 0 ? 'Hari Minggu Adven' : 'Masa Adven', dow === 0 ? 'Minggu' : 'Feria', 'UNGU'];
  } else if (isLent) {
    [season, title, rank, color] = ['Masa Prapaskah', dow === 0 ? 'Hari Minggu Prapaskah' : 'Masa Prapaskah', dow === 0 ? 'Minggu' : 'Feria', 'UNGU'];
  } else if (isEasterSeason) {
    const week = Math.floor(dEaster / 7) + 1;
    [season, title, rank, color] = ['Masa Paskah', `Pekan Paskah ke-${week}`, dow === 0 ? 'Minggu' : 'Feria', 'PUTIH'];
  }

  return {
    dateKey: key,
    formattedDateId,
    year,
    month,
    day,
    sundayCycle,
    weekdayCycle,
    seasonNameId: season,
    defaultTitleId: title,
    rank,
    colorCode: color,
    isEasterSeason,
    explanation: `${title} berada dalam ${season}. Tahun Liturgi Minggu: ${sundayCycle} · Siklus Harian: ${weekdayCycle}. ${LITURGICAL_PALETTES[color].meaningId}`,
  };
}

export function todayLiturgicalInfo(): LiturgicalDayInfo {
  const now = new Date();
  return liturgicalInfoFor(now.getFullYear(), now.getMonth() + 1, now.getDate());
}
