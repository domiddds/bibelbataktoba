import React from 'react';
import {
  BookOpen,
  Calendar,
  Church,
  Cross,
  Heart,
  Home,
  Info,
  Megaphone,
  Music,
  Scale,
  Settings,
  Shield,
  Sparkles,
  X,
} from 'lucide-react';
import type { LiturgicalPalette } from '../lib/liturgy';
import type { AppRoute } from '../lib/types';

interface DrawerProps {
  open: boolean;
  onClose: () => void;
  route: AppRoute;
  onNavigate: (r: AppRoute) => void;
  palette: LiturgicalPalette;
  darkTheme: boolean;
  isAdmin: boolean;
  previewAsReader: boolean;
}

function isSameKind(a: AppRoute, b: AppRoute): boolean {
  if (a.kind !== b.kind) return false;
  if (a.kind === 'alkitab' && b.kind === 'alkitab') return a.testament === b.testament;
  if (a.kind === 'doa' && b.kind === 'doa') return a.filter === b.filter;
  if (a.kind === 'ibadat' && b.kind === 'ibadat') return a.guideType === b.guideType;
  if (a.kind === 'magisterium' && b.kind === 'magisterium') return a.munus === b.munus;
  if (a.kind === 'lagu' && b.kind === 'lagu') return a.book === b.book;
  return true;
}

export const SanctuarySidebar: React.FC<DrawerProps> = ({
  open,
  onClose,
  route,
  onNavigate,
  palette,
  darkTheme,
  isAdmin,
  previewAsReader,
}) => {
  const accent = darkTheme ? palette.accentOnDark : palette.accentOnLight;

  const heading = (label: string) => (
    <div
      className="px-3 pt-5 pb-1.5 text-[11px] font-bold uppercase tracking-[0.12em]"
      style={{ color: 'var(--text-muted)' }}
    >
      {label}
    </div>
  );

  const item = (label: string, icon: React.ReactNode, target: AppRoute) => {
    const active = isSameKind(route, target);
    return (
      <button
        type="button"
        onClick={() => {
          onNavigate(target);
          onClose();
        }}
        className="w-full flex items-center gap-3 px-3 py-2.5 rounded-xl text-left text-sm transition cursor-pointer"
        style={{
          backgroundColor: active ? `${accent}22` : 'transparent',
          color: active ? accent : 'var(--text)',
          fontWeight: active ? 600 : 500,
        }}
      >
        <span className="shrink-0 opacity-90">{icon}</span>
        <span className="truncate">{label}</span>
      </button>
    );
  };

  const body = (
    <div className="flex flex-col h-full overflow-y-auto px-3 py-5">
      <div className="flex items-center justify-between px-3 pb-4 border-b" style={{ borderColor: 'var(--border)' }}>
        <div className="min-w-0">
          <p className="font-display font-bold text-base leading-tight truncate">Bibel Katolik</p>
          <p className="text-xs truncate" style={{ color: accent }}>
            Hata Batak Toba · Web
          </p>
        </div>
        <button
          type="button"
          onClick={onClose}
          aria-label="Tutup menu"
          className="lg:hidden p-2 rounded-lg hover:opacity-80 cursor-pointer"
          style={{ color: 'var(--text-muted)' }}
        >
          <X size={18} />
        </button>
      </div>

      <div className="mt-3 space-y-0.5">
        {item('Beranda', <Home size={18} />, { kind: 'beranda' })}

        {heading('Firman Allah')}
        {item('Kitab Suci Perjanjian Lama', <BookOpen size={17} />, { kind: 'alkitab', testament: 'OT' })}
        {item('Kitab Suci Deutrokanonika', <BookOpen size={17} />, { kind: 'alkitab', testament: 'DEUTERO' })}
        {item('Kitab Suci Perjanjian Baru', <BookOpen size={17} />, { kind: 'alkitab', testament: 'NT' })}

        {heading('Kalender Liturgi')}
        {item('Kalender Liturgi', <Calendar size={17} />, { kind: 'kalender' })}

        {heading('Ibadat')}
        {item('Kumpulan Doa', <Heart size={17} />, { kind: 'doa', filter: 'KUMPULAN_DOA', title: 'Kumpulan Doa' })}
        {item('Doa Rosario', <Sparkles size={17} />, { kind: 'doa', filter: 'ROSARY', title: 'Doa Rosario' })}
        {item('Doa Novena', <Sparkles size={17} />, { kind: 'doa', filter: 'NOVENA', title: 'Doa Novena' })}
        {item('Tata Perayaan Ekaristi', <Church size={17} />, { kind: 'ibadat', guideType: 'EUKARISTI', title: 'Tata Perayaan Ekaristi' })}
        {item('Tata Perayaan Liturgi Sabda', <Church size={17} />, { kind: 'ibadat', guideType: 'LITURGI_SABDA', title: 'Tata Perayaan Liturgi Sabda' })}
        {item('Teks Misa', <Cross size={17} />, { kind: 'ibadat', guideType: 'TEKS_MISA', title: 'Teks Misa' })}

        {heading('Magisterium dan Ajaran Gereja Katolik')}
        {item('Munus Docendi', <BookOpen size={17} />, { kind: 'magisterium', munus: 'DOCENDI' })}
        {item('Munus Regendi', <Scale size={17} />, { kind: 'magisterium', munus: 'REGENDI' })}
        {item('Munus Sanctificandi', <Cross size={17} />, { kind: 'magisterium', munus: 'SANCTIFICANDI' })}

        {heading('Buku Lagu')}
        {item('Puji Syukur', <Music size={17} />, { kind: 'lagu', book: 'PUJI_SYUKUR' })}
        {item('Madah Bakti', <Music size={17} />, { kind: 'lagu', book: 'MADAH_BAKTI' })}
        {item('Buku Ende dohot Tangiang Katolik (BETK)', <Music size={17} />, { kind: 'lagu', book: 'BETK' })}

        {heading('Pengumuman')}
        {item('Pengumuman', <Megaphone size={17} />, { kind: 'pengumuman' })}

        {heading('Aplikasi')}
        {item('Pengaturan', <Settings size={17} />, { kind: 'pengaturan' })}
        {item('Pengembang Aplikasi', <Info size={17} />, { kind: 'pengembang' })}
        {item('Persembahan Kasih', <Heart size={17} />, { kind: 'persembahan' })}

        {isAdmin && !previewAsReader && (
          <div className="pt-4">
            <button
              type="button"
              onClick={() => {
                onNavigate({ kind: 'admin' });
                onClose();
              }}
              className="w-full flex items-center gap-2.5 px-3.5 py-3 rounded-2xl border text-sm font-semibold transition cursor-pointer hover:opacity-90"
              style={{
                backgroundColor: `${accent}1F`,
                borderColor: `${accent}66`,
                color: accent,
              }}
            >
              <Shield size={18} />
              <span>Admin Studio · CSV</span>
            </button>
          </div>
        )}
      </div>
    </div>
  );

  return (
    <>
      {/* Desktop persistent left rail */}
      <aside
        className="hidden lg:block w-72 shrink-0 h-screen sticky top-0 border-r"
        style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
      >
        {body}
      </aside>

      {/* Mobile slide-over drawer */}
      {open && (
        <div className="fixed inset-0 z-50 lg:hidden flex">
          <div className="fixed inset-0 bg-black/60 backdrop-blur-xs" onClick={onClose} />
          <aside
            className="relative z-10 w-80 max-w-[85vw] h-full border-r shadow-2xl"
            style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
          >
            {body}
          </aside>
        </div>
      )}
    </>
  );
};

interface FooterProps {
  visible: boolean;
  route: AppRoute;
  onNavigate: (r: AppRoute) => void;
  palette: LiturgicalPalette;
  darkTheme: boolean;
}

export const FloatingFooter: React.FC<FooterProps> = ({
  visible,
  route,
  onNavigate,
  palette,
  darkTheme,
}) => {
  const accent = darkTheme ? palette.accentOnDark : palette.accentOnLight;
  const onAccent = darkTheme ? palette.onAccentOnDark : palette.onAccentOnLight;

  const tabs: { id: 'beranda' | 'alkitab' | 'kalender' | 'perayaan'; label: string; icon: React.ReactNode; target: AppRoute }[] = [
    { id: 'beranda', label: 'Beranda', icon: <Home size={18} />, target: { kind: 'beranda' } },
    { id: 'alkitab', label: 'Alkitab', icon: <BookOpen size={18} />, target: { kind: 'alkitab' } },
    { id: 'kalender', label: 'Kalender Liturgi', icon: <Calendar size={18} />, target: { kind: 'kalender' } },
    { id: 'perayaan', label: 'Ibadah', icon: <Church size={18} />, target: { kind: 'perayaan' } },
  ];

  const activeId =
    route.kind === 'beranda'
      ? 'beranda'
      : route.kind === 'alkitab'
        ? 'alkitab'
        : route.kind === 'kalender'
          ? 'kalender'
          : route.kind === 'perayaan' || route.kind === 'doa' || route.kind === 'ibadat'
            ? 'perayaan'
            : null;

  return (
    <div
      className={`fixed bottom-5 left-1/2 -translate-x-1/2 lg:left-[calc(50%+9rem)] z-40 transition-all duration-300 ${
        visible ? 'translate-y-0 opacity-100' : 'translate-y-24 opacity-0 pointer-events-none'
      }`}
    >
      <nav
        className="flex items-center gap-1.5 px-2.5 py-2 rounded-full border shadow-2xl backdrop-blur-md"
        style={{ backgroundColor: 'var(--footer-bg)', borderColor: 'var(--border)' }}
      >
        {tabs.map((t) => {
          const active = activeId === t.id;
          return (
            <button
              key={t.id}
              type="button"
              onClick={() => onNavigate(t.target)}
              className="flex flex-col items-center justify-center px-3 py-1 rounded-full transition cursor-pointer min-w-[72px]"
              style={{ color: active ? accent : 'var(--text-muted)' }}
            >
              {t.icon}
              <span
                className="mt-1 px-2.5 py-0.5 rounded-full text-[11px] font-semibold whitespace-nowrap transition"
                style={{
                  backgroundColor: active ? accent : 'transparent',
                  color: active ? onAccent : 'var(--text-muted)',
                }}
              >
                {t.label}
              </span>
            </button>
          );
        })}
      </nav>
    </div>
  );
};
