export type AppLanguage = 'id' | 'bt' | 'en' | 'la';

export type LiturgicalColorCode = 'PUTIH' | 'HIJAU' | 'UNGU' | 'MERAH' | 'MERAH_MUDA';

export const LANGUAGE_OPTIONS: { code: AppLanguage; short: string; label: string }[] = [
  { code: 'id', short: 'ID', label: 'Bahasa Indonesia' },
  { code: 'bt', short: 'BT', label: 'Hata Batak Toba' },
  { code: 'en', short: 'EN', label: 'English' },
  { code: 'la', short: 'LA', label: 'Latina' },
];

export function pickLocalized(
  lang: AppLanguage,
  bt: string,
  id: string,
  en: string,
  la: string
): string {
  const preferred =
    lang === 'bt' ? bt : lang === 'id' ? id : lang === 'en' ? en : la;
  return preferred || id || bt || en || la || '';
}

export interface BibleBook {
  id: string;
  code: string;
  testament: 'OT' | 'DEUTERO' | 'NT';
  orderIndex: number;
  chapterCount: number;
  nameBt: string;
  nameId: string;
  nameEn: string;
  nameLa: string;
}

export interface BibleVerse {
  id: string;
  bookCode: string;
  chapter: number;
  verse: number;
  heading: string;
  textBt: string;
  textId: string;
  textEn: string;
  textLa: string;
}

export interface DailyReading {
  id: string;
  dateKey: string;
  sundayCycle: string;
  weekdayCycle: string;
  season: string;
  color: LiturgicalColorCode;
  rank: string;
  titleBt: string;
  titleId: string;
  titleEn: string;
  titleLa: string;
  explanation: string;
  firstRef: string;
  firstText: string;
  psalmRef: string;
  psalmText: string;
  secondRef: string;
  secondText: string;
  gospelRef: string;
  gospelText: string;
}

export interface Saint {
  id: string;
  month: number;
  day: number;
  rank: string;
  color: LiturgicalColorCode;
  nameBt: string;
  nameId: string;
  nameEn: string;
  nameLa: string;
  bioBt: string;
  bioId: string;
  bioEn: string;
  bioLa: string;
  patronage: string;
}

export interface Prayer {
  id: string;
  prayerType: 'KUMPULAN_DOA' | 'ANGELUS' | 'REGINA_CAELI' | 'ROSARY' | 'NOVENA';
  dayOrOrder: number;
  timeHint: string;
  titleBt: string;
  titleId: string;
  titleEn: string;
  titleLa: string;
  bodyBt: string;
  bodyId: string;
  bodyEn: string;
  bodyLa: string;
}

export interface WorshipStep {
  id: string;
  guideType: 'EUKARISTI' | 'LITURGI_SABDA' | 'TEKS_MISA';
  stepOrder: number;
  part: string;
  role: string;
  posture: string;
  titleBt: string;
  titleId: string;
  titleEn: string;
  titleLa: string;
  bodyBt: string;
  bodyId: string;
  bodyEn: string;
  bodyLa: string;
}

export interface MagisteriumDoc {
  id: string;
  munus: 'DOCENDI' | 'REGENDI' | 'SANCTIFICANDI';
  category: string;
  docCode: string;
  numberLabel: string;
  orderIndex: number;
  section: string;
  titleBt: string;
  titleId: string;
  titleEn: string;
  titleLa: string;
  bodyBt: string;
  bodyId: string;
  bodyEn: string;
  bodyLa: string;
}

export interface Hymn {
  id: string;
  book: 'PUJI_SYUKUR' | 'MADAH_BAKTI' | 'BETK';
  number: string;
  orderIndex: number;
  category: string;
  title: string;
  refrain: string;
  verses: string;
  languageCode: string;
  notes: string;
}

export interface Announcement {
  id: string;
  category: string;
  pinned: boolean;
  dateLabel: string;
  title: string;
  body: string;
  linkTarget: string;
}

export interface AppConfig {
  id: string;
  developerTitle: string;
  developerBody: string;
  contactInfo: string;
  offeringTitle: string;
  offeringBody: string;
  offeringDetails: string;
}

export interface SheetSource {
  id: string;
  name: string;
  targetType: string;
  subCategory: string;
  csvUrl: string;
  rowCount: number;
  lastStatus: string;
}

export interface FavoriteItem {
  id: string;
  targetType: 'VERSE' | 'PRAYER' | 'SAINT' | 'MAGISTERIUM' | 'HYMN' | 'READING';
  targetId: string;
  citation: string;
  snippet: string;
}

export interface MediaAsset {
  id: string;
  targetKey: string;
  category: string;
  label: string;
  photoUrl: string;
}

export interface SheetCellBinding {
  id: string;
  targetKey: string;
  sheetUrl: string;
  gid: string;
  cellRef: string;
  label: string;
  resolvedValue: string;
}

export type AppRoute =
  | { kind: 'beranda' }
  | { kind: 'alkitab'; testament?: 'OT' | 'DEUTERO' | 'NT'; bookCode?: string; chapter?: number }
  | { kind: 'perayaan' }
  | { kind: 'kalender' }
  | { kind: 'arti-warna' }
  | { kind: 'doa'; filter: 'KUMPULAN_DOA' | 'ROSARY' | 'NOVENA'; title: string }
  | { kind: 'ibadat'; guideType: 'EUKARISTI' | 'LITURGI_SABDA' | 'TEKS_MISA'; title: string }
  | { kind: 'magisterium'; munus?: 'DOCENDI' | 'REGENDI' | 'SANCTIFICANDI'; category?: string }
  | { kind: 'lagu'; book?: 'PUJI_SYUKUR' | 'MADAH_BAKTI' | 'BETK' }
  | { kind: 'pengumuman' }
  | { kind: 'pengaturan' }
  | { kind: 'profile' }
  | { kind: 'favorit' }
  | { kind: 'pengembang' }
  | { kind: 'persembahan' }
  | { kind: 'admin' };
