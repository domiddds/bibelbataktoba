import React, { useEffect, useState } from 'react';
import {
  CheckCircle2,
  Copy,
  FileUp,
  Grid,
  ImagePlus,
  Megaphone,
  RefreshCw,
  Save,
  Shield,
  Trash2,
  Upload,
} from 'lucide-react';
import {
  CSV_TARGET_TYPES,
  fetchAndParseCsvUrl,
  parseCsv,
  templateFor,
  type CsvParseResult,
} from '../lib/csv';
import {
  deleteAnnouncementCloud,
  deleteMediaAssetCloud,
  deleteSheetCellCloud,
  deleteSheetSourceCloud,
  importCsvToFirestore,
  loadSheetSources,
  publishAnnouncement,
  publishDailyReading,
  saveAppConfigCloud,
  saveMediaAssetCloud,
  saveSheetCellCloud,
} from '../lib/repository';
import {
  DEFAULT_MASTER_SHEET_URL,
  fetchGrid,
  lookupCell,
  PRESET_CELL_SLOTS,
} from '../lib/sheets';
import type { LiturgicalPalette } from '../lib/liturgy';
import type {
  Announcement,
  AppConfig,
  LiturgicalColorCode,
  MediaAsset,
  SheetCellBinding,
  SheetSource,
} from '../lib/types';

interface AdminPanelProps {
  isAdmin: boolean;
  isConfigured: boolean;
  palette: LiturgicalPalette;
  darkTheme: boolean;
  announcements: Announcement[];
  appConfig: AppConfig;
  mediaAssets: MediaAsset[];
  sheetCells: SheetCellBinding[];
  onRefreshCloud: () => Promise<void>;
  onToast: (msg: string) => void;
}

type AdminTab = 'cells' | 'media' | 'csv' | 'reading' | 'announcements' | 'config';

const PHOTO_CATEGORIES = [
  { code: 'CALENDAR_DAY', label: 'Hari / Kalender', exampleKey: 'day:2026-12-29', hint: 'Format: day:YYYY-MM-DD' },
  { code: 'READING', label: 'Bacaan', exampleKey: 'reading:2026-12-29:first', hint: 'Slot: first, psalm, second, gospel' },
  { code: 'HYMN_BOOK', label: 'Buku Lagu', exampleKey: 'book:BETK', hint: 'book:PUJI_SYUKUR, book:MADAH_BAKTI, book:BETK' },
  { code: 'HYMN', label: 'Lagu / Not', exampleKey: 'hymn:BETK_1', hint: 'Gunakan ID lagu (mis. BETK_1, PS_1)' },
  { code: 'PRAYER', label: 'Doa', exampleKey: 'prayer:angelus', hint: 'Gunakan ID doa' },
  { code: 'MAGISTERIUM', label: 'Magisterium', exampleKey: 'mag:CCC_1', hint: 'Gunakan ID dokumen Magisterium' },
  { code: 'ANNOUNCEMENT', label: 'Pengumuman', exampleKey: 'ann:1', hint: 'Gunakan ID pengumuman' },
  { code: 'BERANDA_BANNER', label: 'Banner Beranda', exampleKey: 'home:hero', hint: 'Banner opsional di atas hero Beranda' },
];

export const AdminPanel: React.FC<AdminPanelProps> = ({
  isAdmin,
  isConfigured,
  palette,
  darkTheme,
  announcements,
  appConfig,
  mediaAssets,
  sheetCells,
  onRefreshCloud,
  onToast,
}) => {
  const accent = darkTheme ? palette.accentOnDark : palette.accentOnLight;
  const onAccent = darkTheme ? palette.onAccentOnDark : palette.onAccentOnLight;
  const [tab, setTab] = useState<AdminTab>('cells');
  const [busy, setBusy] = useState(false);

  // Master Spreadsheet Cell Binding state
  const [masterSheetUrl, setMasterSheetUrl] = useState(DEFAULT_MASTER_SHEET_URL);
  const [cellTargetKey, setCellTargetKey] = useState('beranda.title_id');
  const [cellRef, setCellRef] = useState('C45');
  const [cellGid, setCellGid] = useState('0');
  const [cellLabel, setCellLabel] = useState('Judul Perayaan Beranda');

  // Photo & Media Manager state
  const [photoCat, setPhotoCat] = useState(PHOTO_CATEGORIES[0]);
  const [mediaKey, setMediaKey] = useState('day:2026-12-29');
  const [mediaLabel, setMediaLabel] = useState('');
  const [mediaUrl, setMediaUrl] = useState('');

  // CSV state
  const [sheetName, setSheetName] = useState('Bacaan Harian 2027');
  const [targetType, setTargetType] = useState('DAILY_READINGS');
  const [subCategory, setSubCategory] = useState('');
  const [csvUrl, setCsvUrl] = useState(DEFAULT_MASTER_SHEET_URL);
  const [preview, setPreview] = useState<CsvParseResult | null>(null);
  const [sources, setSources] = useState<SheetSource[]>([]);

  // Reading form state
  const [dateKey, setDateKey] = useState('2026-12-30');
  const [sundayCycle, setSundayCycle] = useState('B');
  const [weekdayCycle, setWeekdayCycle] = useState('II');
  const [season, setSeason] = useState('Oktaf Natal');
  const [color, setColor] = useState<LiturgicalColorCode>('PUTIH');
  const [rank, setRank] = useState('Oktaf');
  const [titleId, setTitleId] = useState('Hari Keenam dalam Oktaf Natal');
  const [titleBt, setTitleBt] = useState('Ari Paonomhon di bagasan Oktaf Natal');
  const [explanation, setExplanation] = useState('');
  const [firstRef, setFirstRef] = useState('');
  const [firstText, setFirstText] = useState('');
  const [psalmRef, setPsalmRef] = useState('');
  const [psalmText, setPsalmText] = useState('');
  const [secondRef, setSecondRef] = useState('');
  const [secondText, setSecondText] = useState('');
  const [gospelRef, setGospelRef] = useState('');
  const [gospelText, setGospelText] = useState('');

  // Announcement state
  const [annTitle, setAnnTitle] = useState('');
  const [annCategory, setAnnCategory] = useState('Liturgi');
  const [annBody, setAnnBody] = useState('');
  const [annPinned, setAnnPinned] = useState(false);

  // Config state
  const [cfg, setCfg] = useState<AppConfig>(appConfig);

  useEffect(() => {
    setCfg(appConfig);
  }, [appConfig]);

  useEffect(() => {
    if (isAdmin && isConfigured) {
      loadSheetSources().then(setSources).catch(() => {});
    }
  }, [isAdmin, isConfigured]);

  if (!isAdmin) {
    return (
      <div
        className="rounded-3xl border p-8 text-center"
        style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
      >
        <Shield size={36} className="mx-auto mb-3 opacity-60" style={{ color: accent }} />
        <h2 className="font-display font-bold text-xl">Akses Khusus Admin</h2>
        <p className="mt-2 text-sm max-w-md mx-auto" style={{ color: 'var(--text-muted)' }}>
          Masuk dengan akun Google admin terverifikasi (<strong>d4stkr@gmail.com</strong>) untuk
          mengimpor Google Spreadsheet CSV, mengedit bacaan harian, dan menerbitkan pengumuman yang
          langsung tersinkron ke aplikasi Android.
        </p>
      </div>
    );
  }

  const handleBindCell = async () => {
    if (!cellTargetKey.trim() || !cellRef.trim() || !masterSheetUrl.trim()) return;
    setBusy(true);
    try {
      const grid = await fetchGrid(masterSheetUrl, cellGid || '0');
      const value = lookupCell(grid, cellRef);
      await saveSheetCellCloud({
        targetKey: cellTargetKey.trim(),
        sheetUrl: masterSheetUrl.trim(),
        gid: cellGid.trim() || '0',
        cellRef: cellRef.trim().toUpperCase(),
        label: cellLabel.trim() || cellTargetKey.trim(),
        resolvedValue: value,
      });
      onToast(`Sel ${cellRef.toUpperCase()} → "${value || '(kosong)'}" tersimpan & tersinkron ke Android!`);
      await onRefreshCloud();
    } catch (e) {
      onToast(e instanceof Error ? e.message : 'Gagal membaca sel spreadsheet.');
    } finally {
      setBusy(false);
    }
  };

  const handleRefreshAllCells = async () => {
    if (sheetCells.length === 0) {
      onToast('Belum ada koneksi sel terdaftar.');
      return;
    }
    setBusy(true);
    try {
      const cache = new Map<string, string[][]>();
      let updated = 0;
      for (const b of sheetCells) {
        const url = b.sheetUrl || masterSheetUrl;
        const gid = b.gid || '0';
        const key = `${url}::${gid}`;
        let grid = cache.get(key);
        if (!grid) {
          grid = await fetchGrid(url, gid);
          cache.set(key, grid);
        }
        const val = lookupCell(grid, b.cellRef);
        await saveSheetCellCloud({
          targetKey: b.targetKey,
          sheetUrl: url,
          gid,
          cellRef: b.cellRef,
          label: b.label,
          resolvedValue: val,
        });
        updated++;
      }
      onToast(`Berhasil memperbarui ${updated} nilai sel dari Google Spreadsheet!`);
      await onRefreshCloud();
    } catch (e) {
      onToast(e instanceof Error ? e.message : 'Gagal menyinkronkan sel.');
    } finally {
      setBusy(false);
    }
  };

  const handleSaveMedia = async () => {
    if (!mediaKey.trim()) return;
    setBusy(true);
    try {
      await saveMediaAssetCloud(
        mediaKey.trim(),
        photoCat.code,
        mediaLabel.trim() || mediaKey.trim(),
        mediaUrl.trim()
      );
      onToast(
        mediaUrl.trim()
          ? 'Foto disimpan & tersinkron ke Firebase + Android!'
          : 'Foto dihapus — ruang gambar dilewati otomatis.'
      );
      await onRefreshCloud();
    } catch (e) {
      onToast(e instanceof Error ? e.message : 'Gagal menyimpan foto.');
    } finally {
      setBusy(false);
    }
  };

  const handleCopyTemplate = async () => {
    try {
      await navigator.clipboard.writeText(templateFor(targetType));
      onToast('Header template CSV disalin ke clipboard!');
    } catch {
      onToast('Gagal menyalin template.');
    }
  };

  const handlePreviewUrl = async () => {
    setBusy(true);
    try {
      const res = await fetchAndParseCsvUrl(csvUrl);
      setPreview(res);
      onToast(`Pratinjau siap: ${res.rows.length} baris ditemukan.`);
    } catch (e) {
      onToast(
        e instanceof Error
          ? `${e.message} (Jika diblokir CORS browser, unduh CSV lalu unggah lewat tombol File CSV.)`
          : 'Gagal memuat tautan CSV.'
      );
    } finally {
      setBusy(false);
    }
  };

  const handleFileUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      const text = String(reader.result || '');
      const parsed = parseCsv(text);
      setPreview(parsed);
      setSheetName((prev) => prev || file.name.replace(/\.csv$/i, ''));
      onToast(`File ${file.name} dimuat: ${parsed.rows.length} baris.`);
    };
    reader.readAsText(file);
  };

  const handlePublishCsv = async () => {
    if (!preview || preview.rows.length === 0) return;
    setBusy(true);
    try {
      const count = await importCsvToFirestore(
        sheetName.trim() || targetType,
        targetType,
        subCategory.trim(),
        csvUrl.trim(),
        preview
      );
      setPreview(null);
      onToast(`Berhasil menerbitkan ${count} baris ke Firebase! Android akan ikut tersinkron saat online.`);
      await onRefreshCloud();
      setSources(await loadSheetSources());
    } catch (e) {
      onToast(e instanceof Error ? e.message : 'Gagal menerbitkan CSV.');
    } finally {
      setBusy(false);
    }
  };

  const handleSaveReading = async (e: React.FormEvent) => {
    e.preventDefault();
    setBusy(true);
    try {
      await publishDailyReading({
        dateKey,
        sundayCycle,
        weekdayCycle,
        season,
        color,
        rank,
        titleBt,
        titleId,
        titleEn: '',
        titleLa: '',
        explanation,
        firstRef,
        firstText,
        psalmRef,
        psalmText,
        secondRef,
        secondText,
        gospelRef,
        gospelText,
      });
      onToast(`Bacaan ${dateKey} diterbitkan! Langsung tersinkron ke aplikasi Android.`);
      await onRefreshCloud();
    } catch (err) {
      onToast(err instanceof Error ? err.message : 'Gagal menyimpan bacaan.');
    } finally {
      setBusy(false);
    }
  };

  const handlePublishAnnouncement = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!annTitle.trim() || !annBody.trim()) return;
    setBusy(true);
    try {
      await publishAnnouncement(annTitle.trim(), annCategory.trim(), annBody.trim(), annPinned);
      setAnnTitle('');
      setAnnBody('');
      setAnnPinned(false);
      onToast('Pengumuman diterbitkan ke cloud & Android!');
      await onRefreshCloud();
    } catch (err) {
      onToast(err instanceof Error ? err.message : 'Gagal menerbitkan pengumuman.');
    } finally {
      setBusy(false);
    }
  };

  const handleSaveConfig = async (e: React.FormEvent) => {
    e.preventDefault();
    setBusy(true);
    try {
      await saveAppConfigCloud(cfg);
      onToast('Info Pengembang & Persembahan Kasih berhasil diperbarui!');
      await onRefreshCloud();
    } catch (err) {
      onToast(err instanceof Error ? err.message : 'Gagal menyimpan info.');
    } finally {
      setBusy(false);
    }
  };

  const inputStyle = {
    backgroundColor: 'var(--bg)',
    borderColor: 'var(--border)',
    color: 'var(--text)',
  };

  const tabBtn = (id: AdminTab, label: string) => {
    const active = tab === id;
    return (
      <button
        type="button"
        onClick={() => setTab(id)}
        className="px-4 py-2 rounded-full text-xs font-semibold border transition cursor-pointer"
        style={{
          backgroundColor: active ? accent : 'var(--surface)',
          borderColor: active ? accent : 'var(--border)',
          color: active ? onAccent : 'var(--text)',
        }}
      >
        {label}
      </button>
    );
  };

  return (
    <div className="space-y-5">
      <div
        className="rounded-3xl p-5 flex flex-wrap items-center justify-between gap-3"
        style={{ backgroundColor: palette.heroFill, color: palette.heroInk }}
      >
        <div>
          <p className="text-[11px] font-bold uppercase tracking-widest opacity-80">
            Admin Studio · Web Editor
          </p>
          <h2 className="font-display font-bold text-2xl mt-0.5">Kelola Konten Live</h2>
          <p className="text-xs mt-1 opacity-80">
            Perubahan disimpan langsung ke Firebase Firestore dan otomatis ditarik aplikasi Android saat dibuka online.
          </p>
        </div>
        <CheckCircle2 size={28} />
      </div>

      <div className="flex flex-wrap gap-2">
        {tabBtn('cells', 'Sel Spreadsheet (C45)')}
        {tabBtn('media', 'Foto & Media')}
        {tabBtn('csv', 'Impor CSV Sheets')}
        {tabBtn('reading', 'Editor Bacaan Harian')}
        {tabBtn('announcements', 'Pengumuman')}
        {tabBtn('config', 'Info & Persembahan')}
      </div>

      {tab === 'cells' && (
        <div className="space-y-4">
          <div
            className="rounded-3xl border p-5 space-y-3"
            style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
          >
            <div className="flex items-start justify-between gap-3 flex-wrap">
              <div>
                <h3 className="font-display font-bold text-lg">Google Spreadsheet Utama</h3>
                <p className="text-xs mt-0.5" style={{ color: 'var(--text-muted)' }}>
                  Boleh memakai tautan <code>/edit</code> langsung. Pastikan izin berbagi diset{' '}
                  <strong>&ldquo;Siapa saja dengan tautan dapat melihat&rdquo;</strong> atau Publikasikan ke Web (CSV).
                </p>
              </div>
              <button
                type="button"
                disabled={busy}
                onClick={handleRefreshAllCells}
                className="inline-flex items-center gap-2 px-4 py-2 rounded-xl text-xs font-semibold cursor-pointer disabled:opacity-40"
                style={{ backgroundColor: accent, color: onAccent }}
              >
                <RefreshCw size={14} className={busy ? 'animate-spin' : ''} /> Perbarui Semua Sel
              </button>
            </div>
            <input
              value={masterSheetUrl}
              onChange={(e) => setMasterSheetUrl(e.target.value)}
              className="w-full rounded-xl border px-3 py-2.5 text-sm outline-none"
              style={inputStyle}
            />
          </div>

          <div
            className="rounded-3xl border p-5 space-y-3"
            style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
          >
            <h3 className="font-display font-bold text-lg">Hubungkan Sel (mis. C45)</h3>
            <div className="flex flex-wrap gap-1.5">
              {PRESET_CELL_SLOTS.map((slot) => (
                <button
                  key={slot.key}
                  type="button"
                  onClick={() => {
                    setCellTargetKey(slot.key);
                    setCellLabel(slot.label);
                    setCellRef(slot.sampleCell);
                  }}
                  className="px-3 py-1.5 rounded-full text-[11px] font-semibold border cursor-pointer"
                  style={{
                    backgroundColor: cellTargetKey === slot.key ? accent : 'var(--bg)',
                    borderColor: cellTargetKey === slot.key ? accent : 'var(--border)',
                    color: cellTargetKey === slot.key ? onAccent : 'var(--text)',
                  }}
                >
                  {slot.label}
                </button>
              ))}
            </div>
            <div className="grid sm:grid-cols-3 gap-3">
              <label className="block text-xs font-semibold sm:col-span-2">
                Kunci Target Aplikasi
                <input
                  value={cellTargetKey}
                  onChange={(e) => setCellTargetKey(e.target.value)}
                  className="mt-1 w-full rounded-xl border px-3 py-2 text-sm"
                  style={inputStyle}
                  placeholder="mis. verse.JHN_1_1.bt"
                />
              </label>
              <div className="grid grid-cols-2 gap-2">
                <label className="block text-xs font-semibold">
                  Sel
                  <input
                    value={cellRef}
                    onChange={(e) => setCellRef(e.target.value.toUpperCase())}
                    className="mt-1 w-full rounded-xl border px-3 py-2 text-sm"
                    style={inputStyle}
                    placeholder="C45"
                  />
                </label>
                <label className="block text-xs font-semibold">
                  gid
                  <input
                    value={cellGid}
                    onChange={(e) => setCellGid(e.target.value.replace(/\D/g, ''))}
                    className="mt-1 w-full rounded-xl border px-2 py-2 text-sm"
                    style={inputStyle}
                    placeholder="0"
                  />
                </label>
              </div>
            </div>
            <input
              value={cellLabel}
              onChange={(e) => setCellLabel(e.target.value)}
              className="w-full rounded-xl border px-3 py-2 text-sm"
              style={inputStyle}
              placeholder="Label deskriptif (opsional)"
            />
            <button
              type="button"
              disabled={busy || !cellTargetKey.trim() || !cellRef.trim()}
              onClick={handleBindCell}
              className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl text-sm font-semibold cursor-pointer disabled:opacity-40"
              style={{ backgroundColor: accent, color: onAccent }}
            >
              <Grid size={16} /> Hubungkan &amp; Tarik Sel
            </button>
          </div>

          <div
            className="rounded-3xl border p-5 space-y-2.5"
            style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
          >
            <h3 className="font-display font-bold text-lg">Koneksi Sel Aktif ({sheetCells.length})</h3>
            {sheetCells.length === 0 ? (
              <p className="text-xs" style={{ color: 'var(--text-muted)' }}>
                Belum ada sel terhubung.
              </p>
            ) : (
              sheetCells.map((c) => (
                <div
                  key={c.id}
                  className="flex items-center justify-between gap-3 rounded-xl border p-3 text-xs"
                  style={{ borderColor: 'var(--border)', backgroundColor: 'var(--bg)' }}
                >
                  <div className="min-w-0">
                    <p className="font-bold" style={{ color: accent }}>
                      {c.cellRef} · gid {c.gid} → {c.targetKey}
                    </p>
                    {c.label && <p className="opacity-70">{c.label}</p>}
                    <p className="font-reading text-sm mt-0.5 truncate">{c.resolvedValue || '(kosong)'}</p>
                  </div>
                  <button
                    type="button"
                    onClick={async () => {
                      await deleteSheetCellCloud(c.targetKey);
                      onToast('Koneksi sel dihapus.');
                      await onRefreshCloud();
                    }}
                    className="p-2 rounded-lg text-red-400 hover:bg-red-500/10 cursor-pointer"
                    aria-label="Hapus koneksi sel"
                  >
                    <Trash2 size={15} />
                  </button>
                </div>
              ))
            )}
          </div>
        </div>
      )}

      {tab === 'media' && (
        <div className="space-y-4">
          <div
            className="rounded-3xl border p-5 space-y-3"
            style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
          >
            <div>
              <h3 className="font-display font-bold text-lg">Manajemen Foto &amp; Media</h3>
              <p className="text-xs mt-0.5" style={{ color: 'var(--text-muted)' }}>
                Tambahkan URL foto <code>https://</code> untuk tiap hari/kalender, bacaan, Buku Lagu (PS, MB, BETK), doa,
                Magisterium, pengumuman, atau banner Beranda. Jika tidak ada foto, ruang gambar dilewati otomatis.
              </p>
            </div>
            <div className="flex flex-wrap gap-1.5">
              {PHOTO_CATEGORIES.map((cat) => (
                <button
                  key={cat.code}
                  type="button"
                  onClick={() => {
                    setPhotoCat(cat);
                    setMediaKey(cat.exampleKey);
                  }}
                  className="px-3 py-1.5 rounded-full text-[11px] font-semibold border cursor-pointer"
                  style={{
                    backgroundColor: photoCat.code === cat.code ? accent : 'var(--bg)',
                    borderColor: photoCat.code === cat.code ? accent : 'var(--border)',
                    color: photoCat.code === cat.code ? onAccent : 'var(--text)',
                  }}
                >
                  {cat.label}
                </button>
              ))}
            </div>
            <p className="text-[11px] font-medium" style={{ color: accent }}>
              {photoCat.hint}
            </p>
            <div className="grid sm:grid-cols-2 gap-3">
              <input
                value={mediaKey}
                onChange={(e) => setMediaKey(e.target.value)}
                placeholder="Kunci target foto"
                className="rounded-xl border px-3 py-2 text-sm"
                style={inputStyle}
              />
              <input
                value={mediaLabel}
                onChange={(e) => setMediaLabel(e.target.value)}
                placeholder="Keterangan / Judul (opsional)"
                className="rounded-xl border px-3 py-2 text-sm"
                style={inputStyle}
              />
            </div>
            <input
              value={mediaUrl}
              onChange={(e) => setMediaUrl(e.target.value)}
              placeholder="https://... (kosongkan lalu simpan untuk menghapus foto)"
              className="w-full rounded-xl border px-3 py-2 text-sm"
              style={inputStyle}
            />
            {mediaUrl.trim().startsWith('https://') && (
              <img
                src={mediaUrl.trim()}
                alt="Pratinjau foto"
                className="w-full h-44 object-cover rounded-2xl border"
                style={{ borderColor: 'var(--border)' }}
              />
            )}
            <div className="flex flex-wrap gap-2">
              <button
                type="button"
                disabled={busy || !mediaKey.trim()}
                onClick={handleSaveMedia}
                className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl text-sm font-semibold cursor-pointer disabled:opacity-40"
                style={{ backgroundColor: accent, color: onAccent }}
              >
                <ImagePlus size={16} /> Simpan Foto
              </button>
              <button
                type="button"
                onClick={() => setMediaUrl('')}
                className="px-4 py-2.5 rounded-xl border text-xs font-semibold cursor-pointer"
                style={{ borderColor: 'var(--border)' }}
              >
                Kosongkan URL
              </button>
            </div>
          </div>

          <div
            className="rounded-3xl border p-5 space-y-2.5"
            style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
          >
            <h3 className="font-display font-bold text-lg">Foto Terpasang ({mediaAssets.length})</h3>
            {mediaAssets.length === 0 ? (
              <p className="text-xs" style={{ color: 'var(--text-muted)' }}>
                Belum ada foto khusus ditambahkan. Bagian tanpa foto akan tampil bersih tanpa ruang kosong.
              </p>
            ) : (
              mediaAssets.map((m) => (
                <div
                  key={m.id}
                  className="flex items-center gap-3 rounded-xl border p-2.5 text-xs"
                  style={{ borderColor: 'var(--border)', backgroundColor: 'var(--bg)' }}
                >
                  <img src={m.photoUrl} alt={m.label} className="w-14 h-14 rounded-lg object-cover shrink-0" />
                  <div className="min-w-0 flex-1">
                    <p className="font-bold truncate" style={{ color: accent }}>
                      {m.targetKey}
                    </p>
                    <p className="truncate">{m.label}</p>
                    <p className="opacity-65">{m.category}</p>
                  </div>
                  <button
                    type="button"
                    onClick={async () => {
                      await deleteMediaAssetCloud(m.targetKey);
                      onToast('Foto dihapus.');
                      await onRefreshCloud();
                    }}
                    className="p-2 rounded-lg text-red-400 hover:bg-red-500/10 cursor-pointer"
                    aria-label="Hapus foto"
                  >
                    <Trash2 size={15} />
                  </button>
                </div>
              ))
            )}
          </div>
        </div>
      )}

      {tab === 'csv' && (
        <div
          className="rounded-3xl border p-5 space-y-4"
          style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
        >
          <div className="grid sm:grid-cols-2 gap-3">
            <label className="block text-xs font-semibold">
              Jenis Konten
              <select
                value={targetType}
                onChange={(e) => setTargetType(e.target.value)}
                className="mt-1.5 w-full rounded-xl border px-3 py-2.5 text-sm outline-none"
                style={inputStyle}
              >
                {CSV_TARGET_TYPES.map((t) => (
                  <option key={t.id} value={t.id}>
                    {t.label}
                  </option>
                ))}
              </select>
            </label>
            <label className="block text-xs font-semibold">
              Nama Sumber / Label
              <input
                value={sheetName}
                onChange={(e) => setSheetName(e.target.value)}
                className="mt-1.5 w-full rounded-xl border px-3 py-2.5 text-sm outline-none"
                style={inputStyle}
                placeholder="mis. Injil Yohanes BT-ID"
              />
            </label>
          </div>

          <div
            className="rounded-2xl border p-3.5 text-xs space-y-2"
            style={{ backgroundColor: 'var(--bg)', borderColor: 'var(--border)' }}
          >
            <div className="flex items-center justify-between gap-2">
              <span className="font-semibold" style={{ color: accent }}>
                Header Kolom Wajib (baris 1 Google Sheet)
              </span>
              <button
                type="button"
                onClick={handleCopyTemplate}
                className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-lg border cursor-pointer hover:opacity-80"
                style={{ borderColor: 'var(--border)', color: 'var(--text)' }}
              >
                <Copy size={13} /> Salin
              </button>
            </div>
            <code className="block break-all opacity-80">{templateFor(targetType)}</code>
          </div>

          <div className="grid sm:grid-cols-3 gap-3">
            <label className="block text-xs font-semibold sm:col-span-2">
              Tautan Published CSV Google Sheets (opsional jika unggah file)
              <input
                value={csvUrl}
                onChange={(e) => setCsvUrl(e.target.value)}
                className="mt-1.5 w-full rounded-xl border px-3 py-2.5 text-sm outline-none"
                style={inputStyle}
                placeholder="https://docs.google.com/spreadsheets/d/e/.../pub?output=csv"
              />
            </label>
            <label className="block text-xs font-semibold">
              Sub-kategori (Kode Kitab / Buku Lagu)
              <input
                value={subCategory}
                onChange={(e) => setSubCategory(e.target.value)}
                className="mt-1.5 w-full rounded-xl border px-3 py-2.5 text-sm outline-none"
                style={inputStyle}
                placeholder="mis. GEN / BETK"
              />
            </label>
          </div>

          <div className="flex flex-wrap gap-2.5">
            <button
              type="button"
              disabled={busy || !csvUrl.trim()}
              onClick={handlePreviewUrl}
              className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl text-sm font-semibold cursor-pointer disabled:opacity-40"
              style={{ backgroundColor: accent, color: onAccent }}
            >
              <Upload size={16} /> Muat Pratinjau URL
            </button>
            <label
              className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl border text-sm font-semibold cursor-pointer hover:opacity-80"
              style={{ borderColor: 'var(--border)', color: 'var(--text)' }}
            >
              <FileUp size={16} /> Unggah File .CSV
              <input type="file" accept=".csv,text/csv" className="hidden" onChange={handleFileUpload} />
            </label>
          </div>

          {preview && (
            <div
              className="rounded-2xl border p-4 space-y-3"
              style={{ backgroundColor: 'var(--bg)', borderColor: `${accent}55` }}
            >
              <div className="flex items-center justify-between gap-2 flex-wrap">
                <div>
                  <p className="font-semibold text-sm">
                    Pratinjau: {preview.rows.length} baris · {preview.headers.length} kolom
                  </p>
                  {preview.warnings.length > 0 && (
                    <p className="text-xs text-amber-400 mt-0.5">{preview.warnings[0]}</p>
                  )}
                </div>
                <button
                  type="button"
                  disabled={busy}
                  onClick={handlePublishCsv}
                  className="inline-flex items-center gap-2 px-4 py-2 rounded-xl text-sm font-semibold cursor-pointer"
                  style={{ backgroundColor: accent, color: onAccent }}
                >
                  <Save size={15} /> Terbitkan ke Firestore
                </button>
              </div>
              <div className="overflow-x-auto max-h-56 text-xs">
                <table className="w-full text-left border-collapse">
                  <thead>
                    <tr className="border-b" style={{ borderColor: 'var(--border)' }}>
                      {preview.headers.slice(0, 6).map((h) => (
                        <th key={h} className="py-1.5 pr-3 font-semibold" style={{ color: accent }}>
                          {h}
                        </th>
                      ))}
                    </tr>
                  </thead>
                  <tbody>
                    {preview.rows.slice(0, 5).map((r, i) => (
                      <tr key={i} className="border-b" style={{ borderColor: 'var(--border)' }}>
                        {preview.headers.slice(0, 6).map((h) => (
                          <td key={h} className="py-1.5 pr-3 max-w-[180px] truncate opacity-85">
                            {r[h]}
                          </td>
                        ))}
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {sources.length > 0 && (
            <div className="pt-2 space-y-2">
              <p className="text-xs font-bold uppercase tracking-wider" style={{ color: 'var(--text-muted)' }}>
                Riwayat Google Sheets Terdaftar
              </p>
              {sources.map((s) => (
                <div
                  key={s.id}
                  className="flex items-center justify-between gap-3 rounded-xl border px-3.5 py-2.5 text-xs"
                  style={{ borderColor: 'var(--border)', backgroundColor: 'var(--bg)' }}
                >
                  <div className="min-w-0">
                    <p className="font-semibold truncate">{s.name}</p>
                    <p className="opacity-70 truncate">
                      {s.targetType} · {s.rowCount} baris · {s.lastStatus}
                    </p>
                  </div>
                  <button
                    type="button"
                    onClick={async () => {
                      await deleteSheetSourceCloud(s.id);
                      setSources(await loadSheetSources());
                      onToast('Sumber dihapus.');
                    }}
                    className="p-2 rounded-lg text-red-400 hover:bg-red-500/10 cursor-pointer"
                    aria-label="Hapus sumber"
                  >
                    <Trash2 size={15} />
                  </button>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {tab === 'reading' && (
        <form
          onSubmit={handleSaveReading}
          className="rounded-3xl border p-5 space-y-3"
          style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
        >
          <div className="grid sm:grid-cols-3 gap-3">
            <label className="block text-xs font-semibold">
              Tanggal (YYYY-MM-DD)
              <input value={dateKey} onChange={(e) => setDateKey(e.target.value)} className="mt-1 w-full rounded-xl border px-3 py-2 text-sm" style={inputStyle} required />
            </label>
            <label className="block text-xs font-semibold">
              Warna Liturgi
              <select value={color} onChange={(e) => setColor(e.target.value as LiturgicalColorCode)} className="mt-1 w-full rounded-xl border px-3 py-2 text-sm" style={inputStyle}>
                <option value="PUTIH">Putih</option>
                <option value="HIJAU">Hijau</option>
                <option value="UNGU">Ungu</option>
                <option value="MERAH">Merah</option>
                <option value="MERAH_MUDA">Merah Muda</option>
              </select>
            </label>
            <div className="grid grid-cols-2 gap-2">
              <label className="block text-xs font-semibold">
                Tahun
                <select value={sundayCycle} onChange={(e) => setSundayCycle(e.target.value)} className="mt-1 w-full rounded-xl border px-2 py-2 text-sm" style={inputStyle}>
                  <option value="A">A</option>
                  <option value="B">B</option>
                  <option value="C">C</option>
                </select>
              </label>
              <label className="block text-xs font-semibold">
                Siklus
                <select value={weekdayCycle} onChange={(e) => setWeekdayCycle(e.target.value)} className="mt-1 w-full rounded-xl border px-2 py-2 text-sm" style={inputStyle}>
                  <option value="I">I</option>
                  <option value="II">II</option>
                </select>
              </label>
            </div>
          </div>

          <div className="grid sm:grid-cols-2 gap-3">
            <label className="block text-xs font-semibold">
              Judul Perayaan (Indonesia)
              <input value={titleId} onChange={(e) => setTitleId(e.target.value)} className="mt-1 w-full rounded-xl border px-3 py-2 text-sm" style={inputStyle} required />
            </label>
            <label className="block text-xs font-semibold">
              Judul Perayaan (Batak Toba)
              <input value={titleBt} onChange={(e) => setTitleBt(e.target.value)} className="mt-1 w-full rounded-xl border px-3 py-2 text-sm" style={inputStyle} />
            </label>
          </div>

          <div className="grid sm:grid-cols-2 gap-3">
            <label className="block text-xs font-semibold">
              Masa Liturgi
              <input value={season} onChange={(e) => setSeason(e.target.value)} className="mt-1 w-full rounded-xl border px-3 py-2 text-sm" style={inputStyle} />
            </label>
            <label className="block text-xs font-semibold">
              Peringkat (Hari Raya/Pesta/Oktaf)
              <input value={rank} onChange={(e) => setRank(e.target.value)} className="mt-1 w-full rounded-xl border px-3 py-2 text-sm" style={inputStyle} />
            </label>
          </div>

          <div className="grid sm:grid-cols-2 gap-3">
            <label className="block text-xs font-semibold">
              Bacaan I (Referensi)
              <input value={firstRef} onChange={(e) => setFirstRef(e.target.value)} placeholder="1Yoh 2:12-17" className="mt-1 w-full rounded-xl border px-3 py-2 text-sm" style={inputStyle} />
            </label>
            <label className="block text-xs font-semibold">
              Mazmur (Referensi)
              <input value={psalmRef} onChange={(e) => setPsalmRef(e.target.value)} placeholder="Mzm 96:7-10" className="mt-1 w-full rounded-xl border px-3 py-2 text-sm" style={inputStyle} />
            </label>
          </div>
          <textarea value={firstText} onChange={(e) => setFirstText(e.target.value)} rows={3} placeholder="Teks lengkap Bacaan I..." className="w-full rounded-xl border px-3 py-2 text-sm" style={inputStyle} />
          <textarea value={psalmText} onChange={(e) => setPsalmText(e.target.value)} rows={2} placeholder="Teks Mazmur Tanggapan..." className="w-full rounded-xl border px-3 py-2 text-sm" style={inputStyle} />

          <div className="grid sm:grid-cols-2 gap-3">
            <label className="block text-xs font-semibold">
              Bacaan II (opsional)
              <input value={secondRef} onChange={(e) => setSecondRef(e.target.value)} className="mt-1 w-full rounded-xl border px-3 py-2 text-sm" style={inputStyle} />
            </label>
            <label className="block text-xs font-semibold">
              Injil (Referensi)
              <input value={gospelRef} onChange={(e) => setGospelRef(e.target.value)} placeholder="Luk 2:36-40" className="mt-1 w-full rounded-xl border px-3 py-2 text-sm" style={inputStyle} />
            </label>
          </div>
          <textarea value={secondText} onChange={(e) => setSecondText(e.target.value)} rows={2} placeholder="Teks Bacaan II (opsional)..." className="w-full rounded-xl border px-3 py-2 text-sm" style={inputStyle} />
          <textarea value={gospelText} onChange={(e) => setGospelText(e.target.value)} rows={3} placeholder="Teks lengkap Injil..." className="w-full rounded-xl border px-3 py-2 text-sm" style={inputStyle} />
          <textarea value={explanation} onChange={(e) => setExplanation(e.target.value)} rows={2} placeholder="Keterangan liturgi..." className="w-full rounded-xl border px-3 py-2 text-sm" style={inputStyle} />

          <button
            type="submit"
            disabled={busy}
            className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl text-sm font-semibold cursor-pointer"
            style={{ backgroundColor: accent, color: onAccent }}
          >
            <Save size={16} /> Terbitkan Bacaan Harian
          </button>
        </form>
      )}

      {tab === 'announcements' && (
        <div className="space-y-4">
          <form
            onSubmit={handlePublishAnnouncement}
            className="rounded-3xl border p-5 space-y-3"
            style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
          >
            <div className="grid sm:grid-cols-3 gap-3">
              <label className="block text-xs font-semibold sm:col-span-2">
                Judul Pengumuman
                <input value={annTitle} onChange={(e) => setAnnTitle(e.target.value)} className="mt-1 w-full rounded-xl border px-3 py-2.5 text-sm" style={inputStyle} required />
              </label>
              <label className="block text-xs font-semibold">
                Kategori
                <input value={annCategory} onChange={(e) => setAnnCategory(e.target.value)} className="mt-1 w-full rounded-xl border px-3 py-2.5 text-sm" style={inputStyle} />
              </label>
            </div>
            <textarea value={annBody} onChange={(e) => setAnnBody(e.target.value)} rows={3} placeholder="Isi pengumuman untuk umat..." className="w-full rounded-xl border px-3 py-2.5 text-sm" style={inputStyle} required />
            <label className="inline-flex items-center gap-2 text-xs cursor-pointer">
              <input type="checkbox" checked={annPinned} onChange={(e) => setAnnPinned(e.target.checked)} />
              Sematkan di atas
            </label>
            <div>
              <button
                type="submit"
                disabled={busy}
                className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl text-sm font-semibold cursor-pointer"
                style={{ backgroundColor: accent, color: onAccent }}
              >
                <Megaphone size={16} /> Terbitkan Pengumuman
              </button>
            </div>
          </form>

          <div className="space-y-2">
            {announcements.map((a) => (
              <div
                key={a.id}
                className="rounded-2xl border p-4 flex items-start justify-between gap-3"
                style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
              >
                <div>
                  <p className="text-xs font-semibold" style={{ color: accent }}>
                    {a.category} · {a.dateLabel} {a.pinned ? '· Disematkan' : ''}
                  </p>
                  <p className="font-display font-bold mt-0.5">{a.title}</p>
                  <p className="text-xs mt-1 opacity-80">{a.body}</p>
                </div>
                <button
                  type="button"
                  onClick={async () => {
                    await deleteAnnouncementCloud(a.id);
                    onToast('Pengumuman dihapus.');
                    await onRefreshCloud();
                  }}
                  className="p-2 rounded-lg text-red-400 hover:bg-red-500/10 cursor-pointer"
                  aria-label="Hapus pengumuman"
                >
                  <Trash2 size={16} />
                </button>
              </div>
            ))}
          </div>
        </div>
      )}

      {tab === 'config' && (
        <form
          onSubmit={handleSaveConfig}
          className="rounded-3xl border p-5 space-y-3"
          style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
        >
          <label className="block text-xs font-semibold">
            Judul Pengembang Aplikasi
            <input value={cfg.developerTitle} onChange={(e) => setCfg({ ...cfg, developerTitle: e.target.value })} className="mt-1 w-full rounded-xl border px-3 py-2 text-sm" style={inputStyle} />
          </label>
          <textarea value={cfg.developerBody} onChange={(e) => setCfg({ ...cfg, developerBody: e.target.value })} rows={3} placeholder="Tentang pengembang..." className="w-full rounded-xl border px-3 py-2 text-sm" style={inputStyle} />
          <label className="block text-xs font-semibold">
            Kontak Pengembang
            <input value={cfg.contactInfo} onChange={(e) => setCfg({ ...cfg, contactInfo: e.target.value })} className="mt-1 w-full rounded-xl border px-3 py-2 text-sm" style={inputStyle} />
          </label>
          <hr className="my-2" style={{ borderColor: 'var(--border)' }} />
          <label className="block text-xs font-semibold">
            Judul Persembahan Kasih
            <input value={cfg.offeringTitle} onChange={(e) => setCfg({ ...cfg, offeringTitle: e.target.value })} className="mt-1 w-full rounded-xl border px-3 py-2 text-sm" style={inputStyle} />
          </label>
          <textarea value={cfg.offeringBody} onChange={(e) => setCfg({ ...cfg, offeringBody: e.target.value })} rows={3} placeholder="Penjelasan dukungan sukarela..." className="w-full rounded-xl border px-3 py-2 text-sm" style={inputStyle} />
          <textarea value={cfg.offeringDetails} onChange={(e) => setCfg({ ...cfg, offeringDetails: e.target.value })} rows={2} placeholder="Detail rekening / QRIS teks..." className="w-full rounded-xl border px-3 py-2 text-sm" style={inputStyle} />
          <button
            type="submit"
            disabled={busy}
            className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl text-sm font-semibold cursor-pointer"
            style={{ backgroundColor: accent, color: onAccent }}
          >
            <Save size={16} /> Simpan & Sinkron ke Android
          </button>
        </form>
      )}
    </div>
  );
};
