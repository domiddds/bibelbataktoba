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
import {
  BetkIcon,
  EucharistIcon,
  LiturgyWordIcon,
  MadahBaktiIcon,
  MagisteriumIcon,
  PujiSyukurIcon,
  RosaryIcon,
} from './LiturgicalIcons';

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

  const heading1 = (label: string, target?: AppRoute, icon?: React.ReactNode) => {
    const active = target ? isSameKind(route, target) : false;
    if (target) {
      return (
        <button
          type="button"
          onClick={() => {
            onNavigate(target);
            onClose();
          }}
          className="w-full flex items-center gap-2.5 px-3 pt-4 pb-2 rounded-xl text-left font-display text-[17px] font-bold tracking-tight transition cursor-pointer hover:opacity-90"
          style={{
            color: accent,
            backgroundColor: active ? `${accent}18` : 'transparent',
          }}
        >
          {icon && <span className="shrink-0">{icon}</span>}
          <span className="leading-snug">{label}</span>
        </button>
      );
    }
    return (
      <div
        className="flex items-center gap-2.5 px-3 pt-5 pb-1 font-display text-[17px] font-bold tracking-tight leading-snug"
        style={{ color: accent }}
      >
        {icon && <span className="shrink-0">{icon}</span>}
        <span className="leading-snug">{label}</span>
      </div>
    );
  };

  const heading2 = (label: string) => (
    <div
      className="px-4 pt-2 pb-1 text-[12px] font-semibold tracking-wide"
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
        className="w-full flex items-center gap-3 pl-5 pr-3 py-2 rounded-xl text-left text-[13.5px] transition cursor-pointer"
        style={{
          backgroundColor: active ? `${accent}22` : 'transparent',
          color: active ? accent : 'var(--text)',
          fontWeight: active ? 600 : 400,
        }}
      >
        <span className="shrink-0 opacity-85">{icon}</span>
        <span className="leading-snug">{label}</span>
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

      <div className="mt-2 space-y-0.5">
        {heading1('Beranda', { kind: 'beranda' }, <Home size={18} />)}

        {heading1('Firman Allah', undefined, <BookOpen size={18} />)}
        {item('Kitab Suci Perjanjian Lama', <BookOpen size={16} />, { kind: 'alkitab', testament: 'OT' })}
        {item('Kitab Suci Deutrokanonika', <BookOpen size={16} />, { kind: 'alkitab', testament: 'DEUTERO' })}
        {item('Kitab Suci Perjanjian Baru', <BookOpen size={16} />, { kind: 'alkitab', testament: 'NT' })}

        {heading1('Kalender Liturgi', { kind: 'kalender' }, <Calendar size={18} />)}

        {heading1('Ibadah', undefined, <Church size={18} />)}
        {item('Warna Liturgi', <Sparkles size={16} />, { kind: 'arti-warna' })}
        {item('Kumpulan Doa', <Heart size={16} />, { kind: 'doa', filter: 'KUMPULAN_DOA', title: 'Kumpulan Doa' })}
        {item('Doa Rosario', <RosaryIcon size={16} />, { kind: 'doa', filter: 'ROSARY', title: 'Doa Rosario' })}
        {item('Doa Novena', <Sparkles size={16} />, { kind: 'doa', filter: 'NOVENA', title: 'Doa Novena' })}
        {item('Tata Perayaan Ekaristi', <EucharistIcon size={16} />, { kind: 'ibadat', guideType: 'EUKARISTI', title: 'Tata Perayaan Ekaristi' })}
        {item('Tata Perayaan Liturgi Sabda', <LiturgyWordIcon size={16} />, { kind: 'ibadat', guideType: 'LITURGI_SABDA', title: 'Tata Perayaan Liturgi Sabda' })}
        {item('Teks Misa', <Cross size={16} />, { kind: 'ibadat', guideType: 'TEKS_MISA', title: 'Teks Misa' })}

        {heading1('Magisterium dan Ajaran Gereja Katolik', undefined, <MagisteriumIcon size={18} />)}
        {heading2('Munus Docendi')}
        {item('Doctrine & Katekismus', <BookOpen size={16} />, { kind: 'magisterium', munus: 'DOCENDI' })}
        {heading2('Munus Regendi')}
        {item('Hukum Kanonik & Pastoral', <Scale size={16} />, { kind: 'magisterium', munus: 'REGENDI' })}
        {heading2('Munus Sanctificandi')}
        {item('Liturgi & Sakramen', <Cross size={16} />, { kind: 'magisterium', munus: 'SANCTIFICANDI' })}

        {heading1('Buku Lagu', undefined, <Music size={18} />)}
        {item('Puji Syukur', <PujiSyukurIcon size={16} />, { kind: 'lagu', book: 'PUJI_SYUKUR' })}
        {item('Madah Bakti', <MadahBaktiIcon size={16} />, { kind: 'lagu', book: 'MADAH_BAKTI' })}
        {item('Buku Ende dohot Tangiang Katolik (BETK)', <BetkIcon size={16} />, { kind: 'lagu', book: 'BETK' })}

        {heading1('Pengumuman', { kind: 'pengumuman' }, <Megaphone size={18} />)}

        {heading1('Aplikasi', undefined, <Settings size={18} />)}
        {item('Pengaturan', <Settings size={16} />, { kind: 'pengaturan' })}
        {item('Pengembang Aplikasi', <Info size={16} />, { kind: 'pengembang' })}
        {item('Persembahan Kasih', <Heart size={16} />, { kind: 'persembahan' })}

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
    { id: 'alkitab', label: 'Kitab Suci', icon: <BookOpen size={18} />, target: { kind: 'alkitab' } },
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
