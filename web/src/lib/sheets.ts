export interface SheetCellSlotPreset {
  key: string;
  label: string;
  sampleCell: string;
  hint: string;
}

export const DEFAULT_MASTER_SHEET_ID = '1ZV64UA-k0kOdgy45mq2OrYBEsxwL3NnHyDxZ6H-I3Jo';
export const DEFAULT_MASTER_SHEET_URL =
  'https://docs.google.com/spreadsheets/d/1ZV64UA-k0kOdgy45mq2OrYBEsxwL3NnHyDxZ6H-I3Jo/edit?gid=0#gid=0';

export const PRESET_CELL_SLOTS: SheetCellSlotPreset[] = [
  { key: 'beranda.title_id', label: 'Judul Perayaan Beranda', sampleCell: 'C2', hint: 'Mengganti judul perayaan hari ini di Beranda' },
  { key: 'beranda.date_label', label: 'Label Tanggal Beranda', sampleCell: 'C3', hint: 'Opsional label tanggal khusus' },
  { key: 'liturgy.color', label: 'Warna Liturgi Aktif', sampleCell: 'C4', hint: 'PUTIH / HIJAU / UNGU / MERAH / MERAH_MUDA' },
  { key: 'liturgy.explanation', label: 'Keterangan Liturgi Hari Ini', sampleCell: 'C5', hint: 'Ditampilkan di kartu Kalender Liturgi' },
  { key: 'theme.hex.PUTIH', label: 'Warna Hex: Putih', sampleCell: 'D2', hint: 'Contoh: #F5E9C0' },
  { key: 'theme.hex.HIJAU', label: 'Warna Hex: Hijau', sampleCell: 'D3', hint: 'Contoh: #235238' },
  { key: 'theme.hex.UNGU', label: 'Warna Hex: Ungu', sampleCell: 'D4', hint: 'Contoh: #523061' },
  { key: 'theme.hex.MERAH', label: 'Warna Hex: Merah', sampleCell: 'D5', hint: 'Contoh: #8F2323' },
  { key: 'theme.hex.MERAH_MUDA', label: 'Warna Hex: Merah Muda', sampleCell: 'D6', hint: 'Contoh: #AD4E70' },
  { key: 'verse.JHN_1_1.id', label: 'Ayat Hari Ini (ID)', sampleCell: 'E2', hint: 'Teks Yoh 1:1 Bahasa Indonesia' },
  { key: 'verse.JHN_1_1.bt', label: 'Ayat Hari Ini (BT)', sampleCell: 'E3', hint: 'Teks Yoh 1:1 Hata Batak Toba' },
  { key: 'verse.JHN_1_1.en', label: 'Ayat Hari Ini (EN)', sampleCell: 'E4', hint: 'Teks Yoh 1:1 English' },
  { key: 'verse.JHN_1_1.la', label: 'Ayat Hari Ini (LA)', sampleCell: 'E5', hint: 'Teks Yoh 1:1 Latina' },
  { key: 'photo.day.2026-12-29', label: 'Foto Hari/Kalender', sampleCell: 'F2', hint: 'URL https:// foto perayaan tanggal' },
  { key: 'photo.hymn.BETK_1', label: 'Foto Lagu BETK 1', sampleCell: 'F3', hint: 'URL https:// foto untuk lagu/not angka' },
  { key: 'app.offering_details', label: 'Info Persembahan Kasih', sampleCell: 'G2', hint: 'Nomor rekening / info dukungan resmi' },
];

export function extractSheetId(url: string): string | null {
  const m = url.trim().match(/\/spreadsheets\/d\/([a-zA-Z0-9_-]+)/);
  return m?.[1] ?? null;
}

export function extractGid(url: string, fallback = '0'): string {
  const m = url.trim().match(/[?#&]gid=(\d+)/);
  return m?.[1] || fallback;
}

export function toCsvExportUrl(rawUrl: string, explicitGid?: string): string {
  const trimmed = rawUrl.trim();
  if (trimmed.includes('output=csv') || trimmed.includes('format=csv')) {
    return trimmed;
  }
  const id = extractSheetId(trimmed);
  if (id) {
    const gid =
      explicitGid && /^\d+$/.test(explicitGid.trim())
        ? explicitGid.trim()
        : extractGid(trimmed, '0');
    return `https://docs.google.com/spreadsheets/d/${id}/export?format=csv&gid=${gid}`;
  }
  return trimmed;
}

export function parseCellRef(cellRef: string): [number, number] | null {
  const cleaned = cellRef.trim().toUpperCase().replace(/\$/g, '');
  const m = cleaned.match(/^([A-Z]{1,3})(\d{1,6})$/);
  if (!m) return null;
  const colLetters = m[1];
  const rowNum = Number.parseInt(m[2], 10);
  if (!Number.isFinite(rowNum) || rowNum < 1) return null;
  let colIndex = 0;
  for (let i = 0; i < colLetters.length; i++) {
    colIndex = colIndex * 26 + (colLetters.charCodeAt(i) - 65 + 1);
  }
  return [rowNum - 1, colIndex - 1];
}

export function lookupCell(grid: string[][], cellRef: string): string {
  const coords = parseCellRef(cellRef);
  if (!coords) return '';
  const [r, c] = coords;
  return (grid[r]?.[c] ?? '').trim();
}

export function validateHttpsImageUrl(raw: string): string | null {
  const t = raw.trim();
  if (!t) return '';
  if (t.toLowerCase().startsWith('https://')) return t.slice(0, 1000);
  return null;
}

export function parseRawGrid(rawCsv: string): string[][] {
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
      row.push(cell);
      cell = '';
    } else if (ch === '\n') {
      row.push(cell);
      cell = '';
      table.push(row);
      row = [];
    } else if (ch !== '\r') {
      cell += ch;
    }
  }
  if (cell.length > 0 || row.length > 0) {
    row.push(cell);
    table.push(row);
  }
  return table;
}

export async function fetchGrid(sheetUrl: string, gid = '0'): Promise<string[][]> {
  const exportUrl = toCsvExportUrl(sheetUrl, gid);
  if (!exportUrl.startsWith('https://')) {
    throw new Error('Tautan spreadsheet harus diawali https://');
  }
  const lower = exportUrl.toLowerCase();
  const allowed =
    lower.includes('docs.google.com/spreadsheets') ||
    lower.includes('googleusercontent.com') ||
    lower.includes('output=csv') ||
    lower.includes('format=csv') ||
    lower.endsWith('.csv');
  if (!allowed) {
    throw new Error('Gunakan tautan Google Spreadsheet yang valid.');
  }
  const res = await fetch(exportUrl, { headers: { Accept: 'text/csv,text/plain,*/*' } });
  if (!res.ok) {
    if (res.status === 401 || res.status === 403) {
      throw new Error(
        `Akses ditolak (HTTP ${res.status}). Ubah izin berbagi Google Sheet menjadi 'Siapa saja dengan tautan dapat melihat' atau Publikasikan ke Web (CSV).`
      );
    }
    throw new Error(`Gagal memuat spreadsheet (HTTP ${res.status}).`);
  }
  const body = await res.text();
  if (!body.trim() || body.trimStart().toLowerCase().startsWith('<!doctype html')) {
    throw new Error(
      'Sheet belum dapat diakses sebagai CSV publik. Ubah izin berbagi atau Publikasikan ke Web (CSV).'
    );
  }
  return parseRawGrid(body);
}
