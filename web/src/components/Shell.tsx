import React from 'react';
import {
  BookOpen,
  Calendar,
  ChevronRight,
  Church,
  Cross,
  FileText,
  GraduationCap,
  Heart,
  Home,
  Info,
  Megaphone,
  Moon,
  Music,
  Scale,
  Settings,
  Shield,
  ShieldCheck,
  Sparkles,
  Sun,
  X,
} from 'lucide-react';
import { i18n } from '../lib/i18n';
import type { LiturgicalDayInfo, LiturgicalPalette } from '../lib/liturgy';
import type { AppLanguage, AppRoute } from '../lib/types';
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
  liturgicalDay: LiturgicalDayInfo;
  language: AppLanguage;
  latinIncludeIndonesian: boolean;
  darkTheme: boolean;
  onToggleDarkTheme: (v: boolean) => void;
  profileName: string;
  profileEmail: string;
  profilePhoto: string;
  isAdmin: boolean;
  previewAsReader: boolean;
}

function isSameKind(a: AppRoute, b: AppRoute): boolean {
  if (a.kind !== b.kind) return false;
  if (a.kind === 'alkitab' && b.kind === 'alkitab') return a.testament === b.testament;
  if (a.kind === 'doa' && b.kind === 'doa') return a.filter === b.filter;
  if (a.kind === 'ibadat' && b.kind === 'ibadat') return a.guideType === b.guideType;
  if (a.kind === 'magisterium' && b.kind === 'magisterium') {
    return a.munus === b.munus && (a.category || '') === (b.category || '');
  }
  if (a.kind === 'lagu' && b.kind === 'lagu') return a.book === b.book;
  return true;
}

export const SanctuarySidebar: React.FC<DrawerProps> = ({
  open,
  onClose,
  route,
  onNavigate,
  palette,
  liturgicalDay,
  language,
  latinIncludeIndonesian,
  darkTheme,
  onToggleDarkTheme,
  profileName,
  profileEmail,
  profilePhoto,
  isAdmin,
  previewAsReader,
}) => {
  const accent = darkTheme ? palette.accentOnDark : palette.accentOnLight;
  const showIdSub = language === 'la' && latinIncludeIndonesian;
  const initials = (profileName || 'BK')
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((p) => p[0]?.toUpperCase() || '')
    .join('');

  const heading1 = (label: string, target?: AppRoute, icon?: React.ReactNode, idSub?: string) => {
    const active = target ? isSameKind(route, target) : false;
    const sub = showIdSub && idSub && idSub !== label ? idSub : null;
    if (target) {
      return (
        <button
          type="button"
          onClick={() => {
            onNavigate(target);
            onClose();
          }}
          className="w-full flex items-center gap-2.5 px-3 pt-3 pb-2 rounded-xl text-left font-display text-[17px] font-bold tracking-tight transition cursor-pointer hover:opacity-90"
          style={{
            color: accent,
            backgroundColor: active ? `${accent}18` : 'transparent',
          }}
        >
          {icon && <span className="shrink-0">{icon}</span>}
          <span className="min-w-0">
            <span className="block leading-snug">{label}</span>
            {sub && (
              <span className="block font-ui font-normal text-[11px] leading-tight opacity-75" style={{ color: 'var(--text-muted)' }}>
                {sub}
              </span>
            )}
          </span>
        </button>
      );
    }
    return (
      <div
        className="flex items-center gap-2.5 px-3 pt-4 pb-1 font-display text-[17px] font-bold tracking-tight leading-snug"
        style={{ color: accent }}
      >
        {icon && <span className="shrink-0">{icon}</span>}
        <span className="min-w-0">
          <span className="block leading-snug">{label}</span>
          {sub && (
            <span className="block font-ui font-normal text-[11px] leading-tight opacity-75" style={{ color: 'var(--text-muted)' }}>
              {sub}
            </span>
          )}
        </span>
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

  const item = (label: string, icon: React.ReactNode, target: AppRoute, idSub?: string, indent = false) => {
    const active = isSameKind(route, target);
    const sub = showIdSub && idSub && idSub !== label ? idSub : null;
    return (
      <button
        type="button"
        onClick={() => {
          onNavigate(target);
          onClose();
        }}
        className={`w-full flex items-center gap-3 ${indent ? 'pl-7' : 'pl-5'} pr-3 py-2 rounded-xl text-left text-[13.5px] transition cursor-pointer`}
        style={{
          backgroundColor: active ? `${accent}22` : 'transparent',
          color: active ? accent : 'var(--text)',
          fontWeight: active ? 600 : 400,
        }}
      >
        <span className="shrink-0 opacity-85">{icon}</span>
        <span className="min-w-0">
          <span className="block leading-snug">{label}</span>
          {sub && (
            <span className="block text-[11px] leading-tight opacity-75" style={{ color: 'var(--text-muted)' }}>
              {sub}
            </span>
          )}
        </span>
      </button>
    );
  };

  const body = (
    <div className="flex flex-col h-full overflow-y-auto px-3 py-4">
      {/* Top bar: Dark/Light theme switch attached to top of sidebar */}
      <div className="flex items-center justify-between px-2 pb-3">
        <button
          type="button"
          onClick={() => onToggleDarkTheme(!darkTheme)}
          className="inline-flex items-center gap-2 text-xs font-semibold cursor-pointer hover:opacity-85"
          style={{ color: 'var(--text)' }}
        >
          {darkTheme ? <Moon size={16} style={{ color: accent }} /> : <Sun size={16} style={{ color: accent }} />}
          <span>{darkTheme ? 'Mode Gelap' : 'Mode Terang'}</span>
        </button>
        <div className="flex items-center gap-2">
          <button
            type="button"
            role="switch"
            aria-checked={darkTheme}
            aria-label="Ubah tema gelap atau terang"
            onClick={() => onToggleDarkTheme(!darkTheme)}
            className="w-11 h-6 rounded-full p-0.5 transition cursor-pointer relative"
            style={{ backgroundColor: darkTheme ? accent : 'var(--border)' }}
          >
            <span
              className={`block w-5 h-5 rounded-full bg-white shadow transition-transform ${
                darkTheme ? 'translate-x-5' : 'translate-x-0'
              }`}
            />
          </button>
          <button
            type="button"
            onClick={onClose}
            aria-label="Tutup menu"
            className="lg:hidden p-1.5 rounded-lg hover:opacity-80 cursor-pointer"
            style={{ color: 'var(--text-muted)' }}
          >
            <X size={18} />
          </button>
        </div>
      </div>

      {/* Profile Card at top of sidebar above Beranda */}
      <button
        type="button"
        onClick={() => {
          onNavigate({ kind: 'profile' });
          onClose();
        }}
        className="w-full rounded-2xl p-3 flex items-center gap-3 text-left transition hover:brightness-95 cursor-pointer mb-2"
        style={{ backgroundColor: palette.heroFill, color: palette.heroInk }}
      >
        <div
          className="w-11 h-11 rounded-full overflow-hidden flex items-center justify-center shrink-0 border-2"
          style={{
            borderColor: `${palette.heroInk}66`,
            backgroundColor: `${palette.heroInk}1E`,
          }}
        >
          {profilePhoto ? (
            <img src={profilePhoto} alt={profileName} className="w-full h-full object-cover" />
          ) : (
            <span className="font-display font-bold text-sm">{initials}</span>
          )}
        </div>
        <div className="min-w-0 flex-1">
          <p className="font-display font-bold text-sm truncate">{profileName || 'Sahabat Beriman'}</p>
          <p className="text-[11px] truncate opacity-85">
            {profileEmail || 'Ketuk untuk kelola profil'}
          </p>
          <p className="text-[10px] truncate opacity-75">
            {liturgicalDay.seasonNameId} · Tahun {liturgicalDay.sundayCycle} · Siklus {liturgicalDay.weekdayCycle}
          </p>
        </div>
        <ChevronRight size={16} className="shrink-0 opacity-80" />
      </button>

      <div className="mt-1 space-y-0.5">
        {heading1(i18n.navHome(language), { kind: 'beranda' }, <Home size={18} />, 'Beranda')}

        {heading1(i18n.headingWordOfGod(language), undefined, <BookOpen size={18} />, 'Firman Allah')}
        {item(
          language === 'id' ? 'Kitab Suci Perjanjian Lama' : i18n.subOldTestament(language),
          <BookOpen size={16} />,
          { kind: 'alkitab', testament: 'OT' },
          'Kitab Suci Perjanjian Lama'
        )}
        {item(
          language === 'id' ? 'Kitab Suci Deutrokanonika' : i18n.subDeutero(language),
          <BookOpen size={16} />,
          { kind: 'alkitab', testament: 'DEUTERO' },
          'Kitab Suci Deutrokanonika'
        )}
        {item(
          language === 'id' ? 'Kitab Suci Perjanjian Baru' : i18n.subNewTestament(language),
          <BookOpen size={16} />,
          { kind: 'alkitab', testament: 'NT' },
          'Kitab Suci Perjanjian Baru'
        )}

        {heading1(i18n.navCalendar(language), { kind: 'kalender' }, <Calendar size={18} />, 'Kalender Liturgi')}

        {heading1(i18n.navWorship(language), undefined, <Church size={18} />, 'Ibadah')}
        {item(i18n.liturgicalColorsTitle(language), <Sparkles size={16} />, { kind: 'arti-warna' }, 'Warna Liturgi')}
        {item(i18n.prayersTitle(language), <Heart size={16} />, { kind: 'doa', filter: 'KUMPULAN_DOA', title: 'Kumpulan Doa' }, 'Kumpulan Doa')}
        {item(i18n.rosaryTitle(language), <RosaryIcon size={16} />, { kind: 'doa', filter: 'ROSARY', title: 'Doa Rosario' }, 'Doa Rosario')}
        {item(i18n.novenaTitle(language), <Sparkles size={16} />, { kind: 'doa', filter: 'NOVENA', title: 'Doa Novena' }, 'Doa Novena')}
        {item(i18n.eucharistTitle(language), <EucharistIcon size={16} />, { kind: 'ibadat', guideType: 'EUKARISTI', title: 'Tata Perayaan Ekaristi' }, 'Tata Perayaan Ekaristi')}
        {item(i18n.liturgyWordTitle(language), <LiturgyWordIcon size={16} />, { kind: 'ibadat', guideType: 'LITURGI_SABDA', title: 'Tata Perayaan Liturgi Sabda' }, 'Tata Perayaan Liturgi Sabda')}
        {item(i18n.massTextsTitle(language), <Cross size={16} />, { kind: 'ibadat', guideType: 'TEKS_MISA', title: 'Teks Misa' }, 'Teks Misa')}

        {heading1(i18n.headingMagisterium(language), undefined, <MagisteriumIcon size={18} />, 'Magisterium dan Ajaran Gereja Katolik')}
        {heading2('Munus Docendi')}
        {item(i18n.magisteriumCategoryTitle('DOCTRINE', language), <GraduationCap size={16} />, { kind: 'magisterium', munus: 'DOCENDI', category: 'DOCTRINE' }, 'Doctrine', true)}
        {item(i18n.magisteriumCategoryTitle('DOGMA', language), <ShieldCheck size={16} />, { kind: 'magisterium', munus: 'DOCENDI', category: 'DOGMA' }, 'Dogma', true)}
        {item(i18n.magisteriumCategoryTitle('KATEKISMUS', language), <BookOpen size={16} />, { kind: 'magisterium', munus: 'DOCENDI', category: 'KATEKISMUS' }, 'Katekismus (CCC)', true)}
        {heading2('Munus Regendi')}
        {item(i18n.magisteriumCategoryTitle('COCL_KHK', language), <Scale size={16} />, { kind: 'magisterium', munus: 'REGENDI', category: 'COCL_KHK' }, 'Hukum Kanonik', true)}
        {heading2('Munus Sanctificandi')}
        {item(i18n.magisteriumCategoryTitle('LITURGI', language), <Sparkles size={16} />, { kind: 'magisterium', munus: 'SANCTIFICANDI', category: 'LITURGI' }, 'Liturgi', true)}
        {item(i18n.magisteriumCategoryTitle('DOKUMEN_LITURGI', language), <FileText size={16} />, { kind: 'magisterium', munus: 'SANCTIFICANDI', category: 'DOKUMEN_LITURGI' }, 'Dokumen Liturgi', true)}

        {heading1(i18n.headingHymnal(language), undefined, <Music size={18} />, 'Buku Lagu')}
        {item('Puji Syukur', <PujiSyukurIcon size={16} />, { kind: 'lagu', book: 'PUJI_SYUKUR' })}
        {item('Madah Bakti', <MadahBaktiIcon size={16} />, { kind: 'lagu', book: 'MADAH_BAKTI' })}
        {item('Buku Ende dohot Tangiang Katolik (BETK)', <BetkIcon size={16} />, { kind: 'lagu', book: 'BETK' })}

        {heading1(i18n.headingAnnouncements(language), { kind: 'pengumuman' }, <Megaphone size={18} />, 'Pengumuman')}

        {heading1(i18n.headingApp(language), undefined, <Settings size={18} />, 'Aplikasi')}
        {item(i18n.settingsTitle(language), <Settings size={16} />, { kind: 'pengaturan' }, 'Pengaturan')}
        {item(i18n.developerTitle(language), <Info size={16} />, { kind: 'pengembang' }, 'Pengembang Aplikasi')}
        {item(i18n.offeringTitle(language), <Heart size={16} />, { kind: 'persembahan' }, 'Persembahan Kasih')}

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
      <aside
        className="hidden lg:block w-72 shrink-0 h-screen sticky top-0 border-r"
        style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
      >
        {body}
      </aside>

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
  language: AppLanguage;
  onNavigate: (r: AppRoute) => void;
  palette: LiturgicalPalette;
  darkTheme: boolean;
}

export const FloatingFooter: React.FC<FooterProps> = ({
  visible,
  route,
  language,
  onNavigate,
  palette,
  darkTheme,
}) => {
  const accent = darkTheme ? palette.accentOnDark : palette.accentOnLight;
  const onAccent = darkTheme ? palette.onAccentOnDark : palette.onAccentOnLight;

  const shouldHide = route.kind === 'pengaturan';

  const tabs: { id: 'beranda' | 'alkitab' | 'kalender' | 'perayaan'; label: string; icon: React.ReactNode; target: AppRoute }[] = [
    { id: 'beranda', label: i18n.navHome(language), icon: <Home size={18} />, target: { kind: 'beranda' } },
    { id: 'alkitab', label: i18n.navBible(language), icon: <BookOpen size={18} />, target: { kind: 'alkitab' } },
    { id: 'kalender', label: i18n.navCalendar(language), icon: <Calendar size={18} />, target: { kind: 'kalender' } },
    { id: 'perayaan', label: i18n.navWorship(language), icon: <Church size={18} />, target: { kind: 'perayaan' } },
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
        visible && !shouldHide ? 'translate-y-0 opacity-100' : 'translate-y-24 opacity-0 pointer-events-none'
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
