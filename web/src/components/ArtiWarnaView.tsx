import React, { useMemo, useState } from 'react';
import { Search, X } from 'lucide-react';
import {
  COLOR_GUIDES,
  CYCLE_GUIDES,
  FULL_YEAR_SAINTS,
  MONTH_NAMES,
  MONTH_SHORTS,
  RANK_GUIDES,
  SEASON_GUIDES,
  type RomanCalendarEntry,
} from '../lib/calendarium';
import { i18n } from '../lib/i18n';
import { LITURGICAL_PALETTES, type LiturgicalPalette } from '../lib/liturgy';
import { pickLocalized, type AppLanguage, type Saint } from '../lib/types';
import { PageHeader } from './ReaderViews';

type Tab = 'warna' | 'siklus' | 'santo';

export const ArtiWarnaLiturgiView: React.FC<{
  saints: Saint[];
  language: AppLanguage;
  latinIncludeIndonesian?: boolean;
  palette: LiturgicalPalette;
  darkTheme: boolean;
  onOpenMenu: () => void;
}> = ({ saints, language, latinIncludeIndonesian = false, palette, darkTheme, onOpenMenu }) => {
  const accent = darkTheme ? palette.accentOnDark : palette.accentOnLight;
  const onAccent = darkTheme ? palette.onAccentOnDark : palette.onAccentOnLight;
  const [tab, setTab] = useState<Tab>('warna');
  const [selectedMonth, setSelectedMonth] = useState(0);
  const [search, setSearch] = useState('');

  const mergedSaints = useMemo(() => {
    const map = new Map<string, RomanCalendarEntry>();
    for (const e of FULL_YEAR_SAINTS) map.set(`${e.month}-${e.day}`, e);
    for (const s of saints) {
      const name = pickLocalized(language, s.nameBt, s.nameId, s.nameEn, s.nameLa);
      if (!name) continue;
      map.set(`${s.month}-${s.day}`, {
        month: s.month,
        day: s.day,
        name,
        rank: s.rank || 'Peringatan',
        colorCode: s.color || 'PUTIH',
        note: pickLocalized(language, s.bioBt, s.bioId, s.bioEn, s.bioLa).slice(0, 120),
      });
    }
    return Array.from(map.values()).sort((a, b) => a.month - b.month || a.day - b.day);
  }, [saints, language]);

  const filteredSaints = useMemo(() => {
    const q = search.trim().toLowerCase();
    return mergedSaints.filter((e) => {
      const mOk = selectedMonth === 0 || e.month === selectedMonth;
      const qOk =
        !q ||
        e.name.toLowerCase().includes(q) ||
        e.rank.toLowerCase().includes(q) ||
        MONTH_NAMES[e.month].toLowerCase().includes(q) ||
        String(e.day).includes(q);
      return mOk && qOk;
    });
  }, [mergedSaints, selectedMonth, search]);

  const tabs: { id: Tab; label: string }[] = [
    { id: 'warna', label: 'Warna' },
    { id: 'siklus', label: 'Siklus A–B–C' },
    { id: 'santo', label: 'Perayaan Orang Kudus' },
  ];

  const showIdSub = language === 'la' && latinIncludeIndonesian;

  return (
    <div className="space-y-4">
      <PageHeader
        title={i18n.liturgicalColorsTitle(language)}
        latinSubTitle={showIdSub ? 'Warna Liturgi' : undefined}
        onOpenMenu={onOpenMenu}
        accent={accent}
      />

      <div className="flex flex-wrap gap-2">
        {tabs.map((t) => {
          const active = tab === t.id;
          return (
            <button
              key={t.id}
              type="button"
              onClick={() => setTab(t.id)}
              className="px-4 py-2 rounded-full border text-xs font-semibold cursor-pointer transition"
              style={{
                backgroundColor: active ? accent : 'var(--surface)',
                borderColor: active ? accent : 'var(--border)',
                color: active ? onAccent : 'var(--text)',
              }}
            >
              {t.label}
            </button>
          );
        })}
      </div>

      {tab === 'warna' && (
        <div className="space-y-4">
          <p className="text-sm leading-relaxed" style={{ color: 'var(--text-muted)' }}>
            Warna busana liturgi membantu umat menghayati suasana batin setiap Hari Minggu, hari biasa, masa liturgi, dan perayaan para kudus.
          </p>
          <div className="space-y-3">
            {COLOR_GUIDES.map((g) => (
              <article
                key={g.code}
                className="rounded-3xl border p-5 space-y-3"
                style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
              >
                <div className="flex items-center gap-3.5">
                  <span
                    className="w-11 h-11 rounded-full shrink-0 border"
                    style={{ backgroundColor: g.swatchHex, borderColor: 'var(--border)' }}
                  />
                  <div>
                    <h2 className="font-display font-bold text-lg">{g.nameId}</h2>
                    <p className="text-xs" style={{ color: accent }}>
                      Batak: {g.nameBt} · Latin: {g.nameLa}
                    </p>
                  </div>
                </div>
                <p className="font-reading text-sm leading-relaxed">{g.meaning}</p>
                <div className="border-t pt-3 space-y-2 text-xs leading-relaxed" style={{ borderColor: 'var(--border)' }}>
                  <p>
                    <strong style={{ color: accent }}>Hari Minggu:</strong> {g.sundayUsage}
                  </p>
                  <p>
                    <strong style={{ color: accent }}>Hari Biasa &amp; Perayaan:</strong> {g.weekdayAndFeastUsage}
                  </p>
                  {g.note && <p style={{ color: 'var(--text-muted)' }}>Catatan: {g.note}</p>}
                </div>
              </article>
            ))}
          </div>

          <h3 className="font-display font-bold text-xl pt-2" style={{ color: accent }}>
            Masa-Masa dalam Tahun Liturgi
          </h3>
          <div className="space-y-2.5">
            {SEASON_GUIDES.map((s) => {
              const p = LITURGICAL_PALETTES[s.colorCode];
              return (
                <div
                  key={s.season}
                  className="rounded-2xl border p-4 flex items-start gap-3"
                  style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
                >
                  <span
                    className="w-3.5 h-3.5 rounded-full shrink-0 mt-1 border"
                    style={{ backgroundColor: p.heroFill, borderColor: 'var(--border)' }}
                  />
                  <div>
                    <p className="font-display font-bold text-base">
                      {s.season} · <span className="text-xs font-ui font-normal opacity-80">{s.duration}</span>
                    </p>
                    <p className="text-xs mt-1 leading-relaxed" style={{ color: 'var(--text-muted)' }}>
                      {s.description}
                    </p>
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      )}

      {tab === 'siklus' && (
        <div className="space-y-4">
          <p className="text-sm leading-relaxed" style={{ color: 'var(--text-muted)' }}>
            Tahun liturgi dimulai pada Hari Minggu Adven I (akhir November / awal Desember), bukan 1 Januari.
          </p>
          <div className="space-y-3">
            {CYCLE_GUIDES.map((c) => (
              <div
                key={c.badge}
                className="rounded-2xl border p-4 flex items-start gap-3.5"
                style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
              >
                <div
                  className="w-11 h-11 rounded-xl shrink-0 flex items-center justify-center font-display font-bold text-xl"
                  style={{ backgroundColor: `${accent}22`, color: accent }}
                >
                  {c.badge}
                </div>
                <div className="space-y-1">
                  <p className="font-display font-bold text-base">{c.title}</p>
                  <p className="text-xs font-semibold" style={{ color: accent }}>
                    Fokus: {c.focus}
                  </p>
                  <p className="text-xs leading-relaxed">{c.description}</p>
                  <p className="text-[11px]" style={{ color: 'var(--text-muted)' }}>
                    Contoh tahun: {c.exampleYears}
                  </p>
                </div>
              </div>
            ))}
          </div>

          <h3 className="font-display font-bold text-xl pt-2" style={{ color: accent }}>
            Tingkatan Perayaan Liturgi
          </h3>
          <div className="space-y-2.5">
            {RANK_GUIDES.map((r) => (
              <div
                key={r.rank}
                className="rounded-2xl border p-4 space-y-2"
                style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
              >
                <div className="flex items-center justify-between gap-2 flex-wrap">
                  <p className="font-display font-bold text-base">{r.rank}</p>
                  <p className="text-xs" style={{ color: accent }}>
                    {r.latinName}
                  </p>
                </div>
                <p className="text-xs leading-relaxed">{r.description}</p>
                <div className="flex flex-wrap gap-1.5 text-[11px]" style={{ color: 'var(--text-muted)' }}>
                  <span className="px-2.5 py-0.5 rounded-full border" style={{ borderColor: 'var(--border)' }}>
                    Gloria: {r.gloria}
                  </span>
                  <span className="px-2.5 py-0.5 rounded-full border" style={{ borderColor: 'var(--border)' }}>
                    Kredo: {r.creed}
                  </span>
                  <span className="px-2.5 py-0.5 rounded-full border" style={{ borderColor: 'var(--border)' }}>
                    {r.readings}
                  </span>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {tab === 'santo' && (
        <div className="space-y-3">
          <div
            className="flex items-center gap-2 rounded-xl border px-3 h-9"
            style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
          >
            <Search size={14} style={{ color: 'var(--text-muted)' }} />
            <input
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Cari orang kudus atau tanggal..."
              className="w-full py-1 text-xs bg-transparent outline-none"
            />
            {search && (
              <button type="button" onClick={() => setSearch('')} aria-label="Hapus pencarian" className="cursor-pointer">
                <X size={14} />
              </button>
            )}
          </div>

          <div className="flex flex-wrap gap-1.5">
            <button
              type="button"
              onClick={() => setSelectedMonth(0)}
              className="px-3 py-1.5 rounded-full border text-xs font-semibold cursor-pointer"
              style={{
                backgroundColor: selectedMonth === 0 ? accent : 'var(--surface)',
                borderColor: selectedMonth === 0 ? accent : 'var(--border)',
                color: selectedMonth === 0 ? onAccent : 'var(--text)',
              }}
            >
              Semua
            </button>
            {Array.from({ length: 12 }).map((_, i) => {
              const m = i + 1;
              const active = selectedMonth === m;
              return (
                <button
                  key={m}
                  type="button"
                  onClick={() => setSelectedMonth(m)}
                  className="px-3 py-1.5 rounded-full border text-xs font-semibold cursor-pointer"
                  style={{
                    backgroundColor: active ? accent : 'var(--surface)',
                    borderColor: active ? accent : 'var(--border)',
                    color: active ? onAccent : 'var(--text)',
                  }}
                >
                  {MONTH_SHORTS[m]}
                </button>
              );
            })}
          </div>

          <div className="space-y-2.5">
            {filteredSaints.map((e) => {
              const p = LITURGICAL_PALETTES[e.colorCode];
              return (
                <div
                  key={`${e.month}-${e.day}-${e.name}`}
                  className="rounded-2xl border p-3.5 flex items-center gap-3"
                  style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
                >
                  <div
                    className="w-12 py-2 rounded-xl shrink-0 text-center"
                    style={{ backgroundColor: p.heroFill, color: p.heroInk }}
                  >
                    <p className="font-display font-bold text-base leading-none">{e.day}</p>
                    <p className="text-[10px] font-bold mt-0.5" style={{ color: p.heroInkMuted }}>
                      {MONTH_SHORTS[e.month]}
                    </p>
                  </div>
                  <div className="min-w-0">
                    <p className="font-display font-semibold text-sm sm:text-base leading-snug">{e.name}</p>
                    <p className="text-xs mt-0.5" style={{ color: accent }}>
                      {e.rank} · Warna {p.labelId}
                    </p>
                    {e.note && (
                      <p className="text-xs mt-0.5" style={{ color: 'var(--text-muted)' }}>
                        {e.note}
                      </p>
                    )}
                  </div>
                </div>
              );
            })}
            {filteredSaints.length === 0 && (
              <div
                className="rounded-2xl border p-6 text-center text-sm"
                style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)', color: 'var(--text-muted)' }}
              >
                Tidak ada peringatan yang cocok dengan pencarian &ldquo;{search}&rdquo;.
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
};
