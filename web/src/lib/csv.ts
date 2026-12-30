import { toCsvExportUrl } from './sheets';

export interface CsvParseResult {
  headers: string[];
  rows: Record<string, string>[];
  warnings: string[];
}

export const CSV_TARGET_TYPES: { id: string; label: string; template: string }[] = [
  {
    id: 'BIBLE_BOOK',
    label: 'Ayat Kitab Suci (per Kitab)',
    template: 'book_code,chapter,verse,heading,text_bt,text_id,text_en,text_la',
  },
  {
    id: 'DAILY_READINGS',
    label: 'Bacaan Harian (A-B-C / I-II)',
    template:
      'date_or_key,sunday_cycle,weekday_cycle,season,color,rank,explanation,first_ref,first_text,psalm_ref,psalm_text,second_ref,second_text,gospel_ref,gospel_text,title_bt,title_id,title_en,title_la',
  },
  {
    id: 'SAINTS',
    label: 'Daftar Santo/Santa',
    template: 'month,day,rank,color,name_bt,name_id,name_en,name_la,bio_bt,bio_id,bio_en,bio_la,patronage',
  },
  {
    id: 'PRAYERS',
    label: 'Doa, Rosario & Novena',
    template: 'id,type,day_or_order,time_hint,title_bt,title_id,title_en,title_la,body_bt,body_id,body_en,body_la',
  },
  {
    id: 'WORSHIP_GUIDES',
    label: 'Ekaristi / Liturgi Sabda / Teks Misa',
    template: 'guide_type,step_order,part,role,posture,title_bt,title_id,title_en,title_la,body_bt,body_id,body_en,body_la',
  },
  {
    id: 'MAGISTERIUM',
    label: 'Magisterium (Docendi / Regendi / Sanctificandi)',
    template: 'munus,category,doc_code,number,section,title_bt,title_id,title_en,title_la,body_bt,body_id,body_en,body_la',
  },
  {
    id: 'HYMNBOOK',
    label: 'Buku Lagu (PS / MB / BETK)',
    template: 'book,number,category,title,refrain,verses,language_code,notes',
  },
  {
    id: 'ANNOUNCEMENTS',
    label: 'Pengumuman',
    template: 'id,category,pinned,date,title,body,link_target',
  },
  {
    id: 'MEDIA_PHOTOS',
    label: 'Foto & Media (Kalender, Lagu, Doa, dll)',
    template: 'target_key,category,label,photo_url',
  },
  {
    id: 'SHEET_CELLS',
    label: 'Binding Sel Spreadsheet (mis. C45)',
    template: 'target_key,cell_ref,gid,sheet_url,label,resolved_value',
  },
];

export function templateFor(targetType: string): string {
  return CSV_TARGET_TYPES.find((t) => t.id === targetType)?.template || 'id,title,body';
}

export function validateCsvUrl(url: string): string {
  const converted = toCsvExportUrl(url);
  if (!converted.startsWith('https://')) {
    throw new Error('Tautan CSV harus diawali https://');
  }
  const lower = converted.toLowerCase();
  const looksValid =
    lower.includes('docs.google.com/spreadsheets') ||
    lower.includes('googleusercontent.com') ||
    lower.includes('output=csv') ||
    lower.includes('format=csv') ||
    lower.endsWith('.csv');
  if (!looksValid) {
    throw new Error("Gunakan tautan Google Spreadsheet /edit atau 'Publikasikan ke web' format CSV.");
  }
  return converted;
}

export function parseCsv(rawCsv: string): CsvParseResult {
  const cleaned = rawCsv.replace(/^\uFEFF/, '');
  const table: string[][] = [];
  let row: string[] = [];
  let cell = '';
  let inQuotes = false;

  for (let i = 0; i < cleaned.length; i++) {
    const ch = cleaned[i];
    if (inQuotes) {
      if (ch === '"') {
        if (cleaned[i + 1] === '"') {
          cell += '"';
          i++;
        } else {
          inQuotes = false;
        }
      } else {
        cell += ch;
      }
    } else if (ch === '"') {
      inQuotes = true;
    } else if (ch === ',') {
      row.push(cell.trim());
      cell = '';
    } else if (ch === '\n') {
      row.push(cell.trim());
      cell = '';
      if (row.some((c) => c.length > 0)) table.push(row);
      row = [];
    } else if (ch !== '\r') {
      cell += ch;
    }
  }
  row.push(cell.trim());
  if (row.some((c) => c.length > 0)) table.push(row);

  if (table.length === 0) {
    return { headers: [], rows: [], warnings: ['Tidak ada baris data ditemukan.'] };
  }

  const headers = table[0].map((h) => h.toLowerCase().trim());
  const warnings: string[] = [];
  const rows: Record<string, string>[] = [];

  for (let r = 1; r < table.length; r++) {
    const cols = table[r];
    if (cols.length < headers.length) {
      warnings.push(`Baris ${r + 1} memiliki ${cols.length} kolom (diharapkan ${headers.length}).`);
    }
    const obj: Record<string, string> = {};
    headers.forEach((key, idx) => {
      if (key) obj[key] = cols[idx] ?? '';
    });
    rows.push(obj);
  }

  return { headers, rows, warnings };
}

export async function fetchAndParseCsvUrl(url: string): Promise<CsvParseResult> {
  const valid = validateCsvUrl(url);
  const res = await fetch(valid, { headers: { Accept: 'text/csv,text/plain,*/*' } });
  if (!res.ok) {
    throw new Error(`Gagal mengunduh CSV (HTTP ${res.status}). Pastikan sheet sudah dipublikasikan.`);
  }
  const text = await res.text();
  if (!text.trim()) throw new Error('Isi CSV kosong.');
  return parseCsv(text);
}
