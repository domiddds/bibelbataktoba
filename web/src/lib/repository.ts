import {
  collection,
  deleteDoc,
  doc,
  getDoc,
  getDocs,
  query,
  serverTimestamp,
  setDoc,
  updateDoc,
  where,
  writeBatch,
} from 'firebase/firestore';
import { db } from './firebase';
import type { CsvParseResult } from './csv';
import { normalizeColor } from './liturgy';
import type {
  Announcement,
  AppConfig,
  BibleBook,
  BibleVerse,
  DailyReading,
  FavoriteItem,
  Hymn,
  MagisteriumDoc,
  MediaAsset,
  Prayer,
  Saint,
  SheetCellBinding,
  SheetSource,
  WorshipStep,
} from './types';
import { validateHttpsImageUrl } from './sheets';

function requireDb() {
  if (!db) {
    throw new Error(
      'Firebase belum dikonfigurasi. Tambahkan VITE_FIREBASE_API_KEY & VITE_FIREBASE_APP_ID di Vercel.'
    );
  }
  return db;
}

export function sanitizeId(raw: string): string {
  const cleaned = raw.replace(/[^a-zA-Z0-9_-]/g, '_').slice(0, 120);
  return cleaned || 'doc_1';
}

function formatDateLabel(date = new Date()): string {
  return date.toLocaleDateString('id-ID', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
  });
}

export interface LoadedLibrary {
  books: BibleBook[];
  verses: BibleVerse[];
  readings: DailyReading[];
  saints: Saint[];
  prayers: Prayer[];
  worshipSteps: WorshipStep[];
  magisterium: MagisteriumDoc[];
  hymns: Hymn[];
  announcements: Announcement[];
  appConfig: AppConfig | null;
  mediaAssets: MediaAsset[];
  sheetCells: SheetCellBinding[];
}

export async function loadAllPublishedContent(): Promise<LoadedLibrary> {
  const firestore = requireDb();

  const [
    booksSnap,
    versesSnap,
    readingsSnap,
    saintsSnap,
    prayersSnap,
    stepsSnap,
    docsSnap,
    hymnsSnap,
    annsSnap,
    cfgSnap,
    mediaSnap,
    cellsSnap,
  ] = await Promise.all([
    getDocs(query(collection(firestore, 'bible_books'), where('published', '==', true))),
    getDocs(query(collection(firestore, 'bible_verses'), where('published', '==', true))),
    getDocs(query(collection(firestore, 'daily_readings'), where('published', '==', true))),
    getDocs(query(collection(firestore, 'saints'), where('published', '==', true))),
    getDocs(query(collection(firestore, 'prayers'), where('published', '==', true))),
    getDocs(query(collection(firestore, 'worship_steps'), where('published', '==', true))),
    getDocs(query(collection(firestore, 'magisterium_docs'), where('published', '==', true))),
    getDocs(query(collection(firestore, 'hymns'), where('published', '==', true))),
    getDocs(query(collection(firestore, 'announcements'), where('published', '==', true))),
    getDoc(doc(firestore, 'app_config', 'public')),
    getDocs(query(collection(firestore, 'media_assets'), where('published', '==', true))),
    getDocs(query(collection(firestore, 'sheet_cells'), where('published', '==', true))),
  ]);

  return {
    books: booksSnap.docs
      .map((d) => ({ id: d.id, ...(d.data() as Omit<BibleBook, 'id'>) }))
      .sort((a, b) => a.orderIndex - b.orderIndex),
    verses: versesSnap.docs
      .map((d) => ({ id: d.id, ...(d.data() as Omit<BibleVerse, 'id'>) }))
      .sort((a, b) => a.bookCode.localeCompare(b.bookCode) || a.chapter - b.chapter || a.verse - b.verse),
    readings: readingsSnap.docs
      .map((d) => ({ id: d.id, ...(d.data() as Omit<DailyReading, 'id'>) }))
      .sort((a, b) => b.dateKey.localeCompare(a.dateKey)),
    saints: saintsSnap.docs
      .map((d) => ({ id: d.id, ...(d.data() as Omit<Saint, 'id'>) }))
      .sort((a, b) => a.month - b.month || a.day - b.day),
    prayers: prayersSnap.docs
      .map((d) => ({ id: d.id, ...(d.data() as Omit<Prayer, 'id'>) }))
      .sort((a, b) => a.prayerType.localeCompare(b.prayerType) || a.dayOrOrder - b.dayOrOrder),
    worshipSteps: stepsSnap.docs
      .map((d) => ({ id: d.id, ...(d.data() as Omit<WorshipStep, 'id'>) }))
      .sort((a, b) => a.guideType.localeCompare(b.guideType) || a.stepOrder - b.stepOrder),
    magisterium: docsSnap.docs
      .map((d) => ({ id: d.id, ...(d.data() as Omit<MagisteriumDoc, 'id'>) }))
      .sort((a, b) => a.orderIndex - b.orderIndex),
    hymns: hymnsSnap.docs
      .map((d) => ({ id: d.id, ...(d.data() as Omit<Hymn, 'id'>) }))
      .sort((a, b) => a.book.localeCompare(b.book) || a.orderIndex - b.orderIndex),
    announcements: annsSnap.docs
      .map((d) => ({ id: d.id, ...(d.data() as Omit<Announcement, 'id'>) }))
      .sort((a, b) => Number(b.pinned) - Number(a.pinned) || b.id.localeCompare(a.id)),
    appConfig: cfgSnap.exists()
      ? { id: cfgSnap.id, ...(cfgSnap.data() as Omit<AppConfig, 'id'>) }
      : null,
    mediaAssets: mediaSnap.docs
      .map((d) => ({ id: d.id, ...(d.data() as Omit<MediaAsset, 'id'>) }))
      .sort((a, b) => a.targetKey.localeCompare(b.targetKey)),
    sheetCells: cellsSnap.docs
      .map((d) => ({ id: d.id, ...(d.data() as Omit<SheetCellBinding, 'id'>) }))
      .sort((a, b) => a.targetKey.localeCompare(b.targetKey)),
  };
}

export async function loadFavorites(uid: string): Promise<FavoriteItem[]> {
  const firestore = requireDb();
  const snap = await getDocs(collection(firestore, 'users', uid, 'favorites'));
  return snap.docs.map((d) => ({ id: d.id, ...(d.data() as Omit<FavoriteItem, 'id'>) }));
}

export async function toggleFavoriteCloud(
  uid: string,
  targetType: FavoriteItem['targetType'],
  targetId: string,
  citation: string,
  snippet: string,
  currentlySaved: boolean
): Promise<boolean> {
  const firestore = requireDb();
  const docId = sanitizeId(`${targetType}_${targetId}`);
  const ref = doc(firestore, 'users', uid, 'favorites', docId);
  if (currentlySaved) {
    await deleteDoc(ref);
    return false;
  }
  await setDoc(ref, {
    userId: uid,
    targetType,
    targetId: targetId.slice(0, 128),
    citation: citation.slice(0, 200),
    snippet: snippet.slice(0, 2000),
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  });
  return true;
}

export async function loadSheetSources(): Promise<SheetSource[]> {
  const firestore = requireDb();
  const snap = await getDocs(collection(firestore, 'sheet_sources'));
  return snap.docs.map((d) => {
    const data = d.data();
    return {
      id: d.id,
      name: String(data.name || ''),
      targetType: String(data.targetType || ''),
      subCategory: String(data.subCategory || ''),
      csvUrl: String(data.csvUrl || ''),
      rowCount: Number(data.rowCount || 0),
      lastStatus: String(data.lastStatus || ''),
    };
  });
}

export async function deleteSheetSourceCloud(id: string): Promise<void> {
  const firestore = requireDb();
  await deleteDoc(doc(firestore, 'sheet_sources', id));
}

export async function publishDailyReading(reading: Omit<DailyReading, 'id'>): Promise<string> {
  const firestore = requireDb();
  const id = sanitizeId(reading.dateKey);
  await setDoc(doc(firestore, 'daily_readings', id), {
    dateKey: reading.dateKey.slice(0, 40),
    sundayCycle: ['A', 'B', 'C', 'ALL'].includes(reading.sundayCycle) ? reading.sundayCycle : 'ALL',
    weekdayCycle: ['I', 'II', 'ALL'].includes(reading.weekdayCycle) ? reading.weekdayCycle : 'ALL',
    season: reading.season.slice(0, 80),
    color: normalizeColor(reading.color),
    rank: reading.rank.slice(0, 80),
    titleBt: reading.titleBt.slice(0, 200),
    titleId: (reading.titleId || reading.dateKey).slice(0, 200),
    titleEn: reading.titleEn.slice(0, 200),
    titleLa: reading.titleLa.slice(0, 200),
    explanation: reading.explanation.slice(0, 4000),
    firstRef: reading.firstRef.slice(0, 120),
    firstText: reading.firstText.slice(0, 12000),
    psalmRef: reading.psalmRef.slice(0, 120),
    psalmText: reading.psalmText.slice(0, 8000),
    secondRef: reading.secondRef.slice(0, 120),
    secondText: reading.secondText.slice(0, 12000),
    gospelRef: reading.gospelRef.slice(0, 120),
    gospelText: reading.gospelText.slice(0, 12000),
    published: true,
    updatedAt: serverTimestamp(),
  });
  return id;
}

export async function publishAnnouncement(
  title: string,
  category: string,
  body: string,
  pinned: boolean
): Promise<string> {
  const firestore = requireDb();
  const id = sanitizeId(`ann_${Date.now()}`);
  await setDoc(doc(firestore, 'announcements', id), {
    category: (category || 'Pengumuman').slice(0, 60),
    pinned,
    dateLabel: formatDateLabel(),
    title: title.slice(0, 200),
    body: body.slice(0, 8000),
    linkTarget: '',
    published: true,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  });
  return id;
}

export async function deleteAnnouncementCloud(id: string): Promise<void> {
  const firestore = requireDb();
  await deleteDoc(doc(firestore, 'announcements', id));
}

export async function saveAppConfigCloud(config: AppConfig): Promise<void> {
  const firestore = requireDb();
  await setDoc(doc(firestore, 'app_config', 'public'), {
    developerTitle: (config.developerTitle || 'Pengembang Aplikasi').slice(0, 160),
    developerBody: config.developerBody.slice(0, 4000),
    contactInfo: config.contactInfo.slice(0, 500),
    offeringTitle: (config.offeringTitle || 'Persembahan Kasih').slice(0, 160),
    offeringBody: config.offeringBody.slice(0, 4000),
    offeringDetails: config.offeringDetails.slice(0, 2000),
    published: true,
    updatedAt: serverTimestamp(),
  });
}

export async function saveMediaAssetCloud(
  targetKey: string,
  category: string,
  label: string,
  rawPhotoUrl: string
): Promise<void> {
  const firestore = requireDb();
  const validated = validateHttpsImageUrl(rawPhotoUrl);
  if (validated === null) {
    throw new Error('URL foto harus diawali https:// (atau kosongkan untuk menghapus).');
  }
  const id = sanitizeId(targetKey);
  if (!validated) {
    await deleteDoc(doc(firestore, 'media_assets', id));
    return;
  }
  await setDoc(doc(firestore, 'media_assets', id), {
    targetKey: targetKey.trim().slice(0, 120),
    category: (category || 'CALENDAR_DAY').slice(0, 40),
    label: (label || targetKey).slice(0, 160),
    photoUrl: validated,
    published: true,
    updatedAt: serverTimestamp(),
  });
}

export async function deleteMediaAssetCloud(targetKey: string): Promise<void> {
  const firestore = requireDb();
  await deleteDoc(doc(firestore, 'media_assets', sanitizeId(targetKey)));
}

export async function saveSheetCellCloud(binding: Omit<SheetCellBinding, 'id'>): Promise<void> {
  const firestore = requireDb();
  const id = sanitizeId(binding.targetKey);
  await setDoc(doc(firestore, 'sheet_cells', id), {
    targetKey: binding.targetKey.trim().slice(0, 120),
    sheetUrl: binding.sheetUrl.trim().slice(0, 1000),
    gid: (binding.gid || '0').trim().slice(0, 24),
    cellRef: binding.cellRef.trim().toUpperCase().slice(0, 16),
    label: (binding.label || binding.targetKey).slice(0, 160),
    resolvedValue: (binding.resolvedValue || '').slice(0, 8000),
    published: true,
    updatedAt: serverTimestamp(),
  });
}

export async function deleteSheetCellCloud(targetKey: string): Promise<void> {
  const firestore = requireDb();
  await deleteDoc(doc(firestore, 'sheet_cells', sanitizeId(targetKey)));
}

async function commitBatches(ops: { col: string; id: string; data: Record<string, unknown> }[]) {
  const firestore = requireDb();
  const chunkSize = 400;
  for (let i = 0; i < ops.length; i += chunkSize) {
    const batch = writeBatch(firestore);
    for (const op of ops.slice(i, i + chunkSize)) {
      batch.set(doc(firestore, op.col, op.id), op.data);
    }
    await batch.commit();
  }
}

export async function importCsvToFirestore(
  name: string,
  targetType: string,
  subCategory: string,
  csvUrl: string,
  preview: CsvParseResult
): Promise<number> {
  const firestore = requireDb();
  const ops: { col: string; id: string; data: Record<string, unknown> }[] = [];

  preview.rows.forEach((row, idx) => {
    switch (targetType) {
      case 'BIBLE_BOOK': {
        const book = (row.book_code || subCategory || 'GEN').trim().toUpperCase().slice(0, 20);
        const ch = Math.max(1, Math.min(200, Number.parseInt(row.chapter || '1', 10) || 1));
        const vs = Math.max(1, Math.min(250, Number.parseInt(row.verse || String(idx + 1), 10) || 1));
        const id = sanitizeId(`${book}_${ch}_${vs}`);
        ops.push({
          col: 'bible_verses',
          id,
          data: {
            bookCode: book,
            chapter: ch,
            verse: vs,
            heading: (row.heading || '').slice(0, 240),
            textBt: (row.text_bt || '').slice(0, 4000),
            textId: (row.text_id || '').slice(0, 4000),
            textEn: (row.text_en || '').slice(0, 4000),
            textLa: (row.text_la || '').slice(0, 4000),
            published: true,
            updatedAt: serverTimestamp(),
          },
        });
        break;
      }
      case 'DAILY_READINGS': {
        const key = (row.date_or_key || `reading_${idx}`).trim().slice(0, 40);
        const sc = ['A', 'B', 'C', 'ALL'].includes((row.sunday_cycle || '').toUpperCase())
          ? (row.sunday_cycle || '').toUpperCase()
          : 'ALL';
        const wc = ['I', 'II', 'ALL'].includes((row.weekday_cycle || '').toUpperCase())
          ? (row.weekday_cycle || '').toUpperCase()
          : 'ALL';
        ops.push({
          col: 'daily_readings',
          id: sanitizeId(key),
          data: {
            dateKey: key,
            sundayCycle: sc,
            weekdayCycle: wc,
            season: (row.season || '').slice(0, 80),
            color: normalizeColor(row.color),
            rank: (row.rank || '').slice(0, 80),
            titleBt: (row.title_bt || '').slice(0, 200),
            titleId: (row.title_id || row.title_bt || key).slice(0, 200),
            titleEn: (row.title_en || '').slice(0, 200),
            titleLa: (row.title_la || '').slice(0, 200),
            explanation: (row.explanation || '').slice(0, 4000),
            firstRef: (row.first_ref || '').slice(0, 120),
            firstText: (row.first_text || '').slice(0, 12000),
            psalmRef: (row.psalm_ref || '').slice(0, 120),
            psalmText: (row.psalm_text || '').slice(0, 8000),
            secondRef: (row.second_ref || '').slice(0, 120),
            secondText: (row.second_text || '').slice(0, 12000),
            gospelRef: (row.gospel_ref || '').slice(0, 120),
            gospelText: (row.gospel_text || '').slice(0, 12000),
            published: true,
            updatedAt: serverTimestamp(),
          },
        });
        break;
      }
      case 'SAINTS': {
        const m = Math.max(1, Math.min(12, Number.parseInt(row.month || '1', 10) || 1));
        const d = Math.max(1, Math.min(31, Number.parseInt(row.day || '1', 10) || 1));
        ops.push({
          col: 'saints',
          id: sanitizeId(`saint_${m}_${d}_${idx}`),
          data: {
            month: m,
            day: d,
            rank: (row.rank || '').slice(0, 80),
            color: normalizeColor(row.color),
            nameBt: (row.name_bt || '').slice(0, 160),
            nameId: (row.name_id || `Santo ${m}/${d}`).slice(0, 160),
            nameEn: (row.name_en || '').slice(0, 160),
            nameLa: (row.name_la || '').slice(0, 160),
            bioBt: (row.bio_bt || '').slice(0, 6000),
            bioId: (row.bio_id || '').slice(0, 6000),
            bioEn: (row.bio_en || '').slice(0, 6000),
            bioLa: (row.bio_la || '').slice(0, 6000),
            patronage: (row.patronage || '').slice(0, 240),
            published: true,
            updatedAt: serverTimestamp(),
          },
        });
        break;
      }
      case 'PRAYERS': {
        const id = sanitizeId(row.id || `prayer_${idx}`);
        const rawType = (row.type || '').toUpperCase();
        const type = ['KUMPULAN_DOA', 'ANGELUS', 'REGINA_CAELI', 'ROSARY', 'NOVENA'].includes(rawType)
          ? rawType
          : 'KUMPULAN_DOA';
        ops.push({
          col: 'prayers',
          id,
          data: {
            prayerType: type,
            dayOrOrder: Math.max(0, Math.min(500, Number.parseInt(row.day_or_order || String(idx), 10) || 0)),
            timeHint: (row.time_hint || '').slice(0, 80),
            titleBt: (row.title_bt || '').slice(0, 200),
            titleId: (row.title_id || id).slice(0, 200),
            titleEn: (row.title_en || '').slice(0, 200),
            titleLa: (row.title_la || '').slice(0, 200),
            bodyBt: (row.body_bt || '').slice(0, 12000),
            bodyId: (row.body_id || '').slice(0, 12000),
            bodyEn: (row.body_en || '').slice(0, 12000),
            bodyLa: (row.body_la || '').slice(0, 12000),
            published: true,
            updatedAt: serverTimestamp(),
          },
        });
        break;
      }
      case 'WORSHIP_GUIDES': {
        const rawG = (row.guide_type || '').toUpperCase();
        const gType = ['EUKARISTI', 'LITURGI_SABDA', 'TEKS_MISA'].includes(rawG) ? rawG : 'EUKARISTI';
        const order = Math.max(0, Math.min(1000, Number.parseInt(row.step_order || String(idx), 10) || 0));
        const rawRole = (row.role || '').toUpperCase();
        const role = ['PRIEST', 'LEADER', 'PEOPLE', 'ALL', 'DEACON'].includes(rawRole) ? rawRole : 'ALL';
        const rawPosture = (row.posture || '').toUpperCase();
        const posture = ['STAND', 'SIT', 'KNEEL', 'NONE'].includes(rawPosture) ? rawPosture : 'NONE';
        ops.push({
          col: 'worship_steps',
          id: sanitizeId(`${gType}_${order}`),
          data: {
            guideType: gType,
            stepOrder: order,
            part: (row.part || 'Ibadat').slice(0, 120),
            role,
            posture,
            titleBt: (row.title_bt || '').slice(0, 200),
            titleId: (row.title_id || row.part || 'Ibadat').slice(0, 200),
            titleEn: (row.title_en || '').slice(0, 200),
            titleLa: (row.title_la || '').slice(0, 200),
            bodyBt: (row.body_bt || '').slice(0, 12000),
            bodyId: (row.body_id || '').slice(0, 12000),
            bodyEn: (row.body_en || '').slice(0, 12000),
            bodyLa: (row.body_la || '').slice(0, 12000),
            published: true,
            updatedAt: serverTimestamp(),
          },
        });
        break;
      }
      case 'MAGISTERIUM': {
        const rawM = (row.munus || '').toUpperCase();
        const munus = ['DOCENDI', 'REGENDI', 'SANCTIFICANDI'].includes(rawM) ? rawM : 'DOCENDI';
        const docCode = (row.doc_code || 'DOC').slice(0, 40);
        const num = (row.number || String(idx + 1)).slice(0, 40);
        ops.push({
          col: 'magisterium_docs',
          id: sanitizeId(`${docCode}_${num}_${idx}`),
          data: {
            munus,
            category: (row.category || 'DOCTRINE').slice(0, 80),
            docCode,
            numberLabel: num,
            orderIndex: idx,
            section: (row.section || '').slice(0, 160),
            titleBt: (row.title_bt || '').slice(0, 200),
            titleId: (row.title_id || `${docCode} ${num}`).slice(0, 200),
            titleEn: (row.title_en || '').slice(0, 200),
            titleLa: (row.title_la || '').slice(0, 200),
            bodyBt: (row.body_bt || '').slice(0, 12000),
            bodyId: (row.body_id || '').slice(0, 12000),
            bodyEn: (row.body_en || '').slice(0, 12000),
            bodyLa: (row.body_la || '').slice(0, 12000),
            published: true,
            updatedAt: serverTimestamp(),
          },
        });
        break;
      }
      case 'HYMNBOOK': {
        const rawB = (row.book || subCategory || 'PUJI_SYUKUR').toUpperCase();
        const book = ['PUJI_SYUKUR', 'MADAH_BAKTI', 'BETK'].includes(rawB) ? rawB : 'PUJI_SYUKUR';
        const num = (row.number || String(idx + 1)).slice(0, 20);
        const digits = Number.parseInt(num.replace(/\D/g, ''), 10);
        ops.push({
          col: 'hymns',
          id: sanitizeId(`${book}_${num}`),
          data: {
            book,
            number: num,
            orderIndex: Number.isNaN(digits) ? idx : digits,
            category: (row.category || '').slice(0, 80),
            title: (row.title || `Lagu ${num}`).slice(0, 200),
            refrain: (row.refrain || '').slice(0, 3000),
            verses: (row.verses || row.title || `Lagu ${num}`).slice(0, 16000),
            languageCode: (row.language_code || (book === 'BETK' ? 'bt' : 'id')).slice(0, 12),
            notes: (row.notes || '').slice(0, 500),
            published: true,
            updatedAt: serverTimestamp(),
          },
        });
        break;
      }
      case 'ANNOUNCEMENTS': {
        const id = sanitizeId(row.id || `ann_${idx}`);
        const pinned = ['true', '1', 'yes', 'ya'].includes((row.pinned || '').toLowerCase());
        ops.push({
          col: 'announcements',
          id,
          data: {
            category: (row.category || 'Pengumuman').slice(0, 60),
            pinned,
            dateLabel: (row.date || formatDateLabel()).slice(0, 60),
            title: (row.title || 'Pengumuman').slice(0, 200),
            body: (row.body || row.title || 'Pengumuman').slice(0, 8000),
            linkTarget: (row.link_target || '').slice(0, 200),
            published: true,
            createdAt: serverTimestamp(),
            updatedAt: serverTimestamp(),
          },
        });
        break;
      }
      case 'MEDIA_PHOTOS': {
        const targetKey = (row.target_key || '').trim();
        const url = validateHttpsImageUrl(row.photo_url || '');
        if (!targetKey || !url) break;
        ops.push({
          col: 'media_assets',
          id: sanitizeId(targetKey),
          data: {
            targetKey: targetKey.slice(0, 120),
            category: (row.category || 'CALENDAR_DAY').toUpperCase().slice(0, 40),
            label: (row.label || targetKey).slice(0, 160),
            photoUrl: url,
            published: true,
            updatedAt: serverTimestamp(),
          },
        });
        break;
      }
      case 'SHEET_CELLS': {
        const targetKey = (row.target_key || '').trim();
        const cellRef = (row.cell_ref || '').trim().toUpperCase();
        if (!targetKey || !cellRef) break;
        ops.push({
          col: 'sheet_cells',
          id: sanitizeId(targetKey),
          data: {
            targetKey: targetKey.slice(0, 120),
            sheetUrl: (row.sheet_url || csvUrl || '').slice(0, 1000),
            gid: (row.gid || '0').slice(0, 24),
            cellRef: cellRef.slice(0, 16),
            label: (row.label || targetKey).slice(0, 160),
            resolvedValue: (row.resolved_value || '').slice(0, 8000),
            published: true,
            updatedAt: serverTimestamp(),
          },
        });
        break;
      }
    }
  });

  if (ops.length > 0) {
    await commitBatches(ops);
  }

  // Register HTTPS sheet source in Firestore if a valid published URL was provided
  if (csvUrl && csvUrl.startsWith('https://')) {
    const sourceId = sanitizeId(`${targetType}_${name}`);
    const ref = doc(firestore, 'sheet_sources', sourceId);
    const snap = await getDoc(ref);
    const statusMsg = `Berhasil sinkron ${ops.length} baris`;
    if (snap.exists()) {
      await updateDoc(ref, {
        name: name.slice(0, 120),
        targetType,
        subCategory: subCategory.slice(0, 64),
        csvUrl: csvUrl.slice(0, 1000),
        rowCount: ops.length,
        lastStatus: statusMsg,
        lastSyncedAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      });
    } else {
      await setDoc(ref, {
        name: name.slice(0, 120),
        targetType,
        subCategory: subCategory.slice(0, 64),
        csvUrl: csvUrl.slice(0, 1000),
        rowCount: ops.length,
        lastStatus: statusMsg,
        lastSyncedAt: serverTimestamp(),
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      });
    }
  }

  return ops.length;
}
