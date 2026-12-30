import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  Bookmark,
  BookmarkCheck,
  Calendar,
  ChevronRight,
  Headphones,
  List,
  LogIn,
  LogOut,
  Megaphone,
  Menu,
  Moon,
  RefreshCw,
  Search,
  Share2,
  Square,
  Sun,
  X,
} from 'lucide-react';
import {
  LITURGICAL_PALETTES,
  liturgicalInfoFor,
  type LiturgicalDayInfo,
  type LiturgicalPalette,
} from '../lib/liturgy';
import { i18n } from '../lib/i18n';
import { LanguageDropdown } from './FlagBadge';
import {
  LANGUAGE_OPTIONS,
  pickLocalized,
  type Announcement,
  type AppConfig,
  type AppLanguage,
  type AppRoute,
  type BibleBook,
  type BibleVerse,
  type DailyReading,
  type FavoriteItem,
  type Hymn,
  type MagisteriumDoc,
  type Prayer,
  type Saint,
  type WorshipStep,
} from '../lib/types';

export function LanguagePills({
  language,
  onChange,
  palette,
  darkTheme,
}: {
  language: AppLanguage;
  onChange: (l: AppLanguage) => void;
  palette: LiturgicalPalette;
  darkTheme: boolean;
}) {
  const accent = darkTheme ? palette.accentOnDark : palette.accentOnLight;
  const onAccent = darkTheme ? palette.onAccentOnDark : palette.onAccentOnLight;
  return (
    <div className="flex flex-wrap gap-1.5">
      {LANGUAGE_OPTIONS.map((opt) => {
        const active = opt.code === language;
        return (
          <button
            key={opt.code}
            type="button"
            onClick={() => onChange(opt.code)}
            className="px-3 py-1.5 rounded-full text-xs font-semibold border transition cursor-pointer"
            style={{
              backgroundColor: active ? accent : 'transparent',
              borderColor: active ? accent : 'var(--border)',
              color: active ? onAccent : 'var(--text-muted)',
            }}
          >
            {opt.short} · {opt.label.split(' ')[0]}
          </button>
        );
      })}
    </div>
  );
}

async function shareText(title: string, text: string, onToast: (m: string) => void) {
  try {
    if (navigator.share) {
      await navigator.share({ title, text });
    } else {
      await navigator.clipboard.writeText(`${title}\n${text}`);
      onToast('Teks disalin ke clipboard!');
    }
  } catch {
    // user cancelled share
  }
}

export const PageHeader: React.FC<{
  title: string;
  subtitle?: string;
  latinSubTitle?: string;
  onOpenMenu: () => void;
  accent: string;
  right?: React.ReactNode;
}> = ({ title, latinSubTitle, onOpenMenu, accent, right }) => (
  <header className="flex items-center justify-between gap-2 mb-5 min-h-[48px]">
    <div className="flex items-center gap-2.5 min-w-0 flex-1">
      <button
        type="button"
        onClick={onOpenMenu}
        aria-label="Buka menu"
        className="lg:hidden p-2.5 rounded-xl border shrink-0 cursor-pointer"
        style={{ borderColor: 'var(--border)', backgroundColor: 'var(--surface)' }}
      >
        <Menu size={18} />
      </button>
      <div className="min-w-0 flex-1">
        <h1
          className="font-display font-bold text-[22px] leading-snug break-words"
          style={{ color: accent }}
        >
          {title}
        </h1>
        {latinSubTitle && latinSubTitle !== title && (
          <p className="text-[11px] leading-tight mt-0.5 truncate" style={{ color: 'var(--text-muted)' }}>
            {latinSubTitle}
          </p>
        )}
      </div>
    </div>
    {right && <div className="shrink-0">{right}</div>}
  </header>
);

interface BerandaProps {
  liturgicalDay: LiturgicalDayInfo;
  palette: LiturgicalPalette;
  darkTheme: boolean;
  language: AppLanguage;
  latinIncludeIndonesian: boolean;
  onLanguageChange: (l: AppLanguage) => void;
  onToggleLatinIndonesian: (includeId: boolean) => void;
  reading: DailyReading | null;
  saint: Saint | null;
  dailyVerse: BibleVerse | null;
  announcements: Announcement[];
  favoriteIds: Set<string>;
  mediaByKey: Record<string, string>;
  cellsByKey: Record<string, string>;
  userName: string;
  userPhoto: string | null;
  onOpenMenu: () => void;
  onNavigate: (r: AppRoute) => void;
  onToggleFavorite: (type: FavoriteItem['targetType'], id: string, citation: string, snippet: string) => void;
  onToast: (m: string) => void;
}

export const BerandaView: React.FC<BerandaProps> = ({
  liturgicalDay,
  palette,
  darkTheme,
  language,
  latinIncludeIndonesian,
  onLanguageChange,
  onToggleLatinIndonesian,
  reading,
  saint,
  dailyVerse,
  announcements,
  favoriteIds,
  mediaByKey,
  cellsByKey,
  userName,
  userPhoto,
  onOpenMenu,
  onNavigate,
  onToggleFavorite,
  onToast,
}) => {
  const accent = darkTheme ? palette.accentOnDark : palette.accentOnLight;
  const onAccent = darkTheme ? palette.onAccentOnDark : palette.onAccentOnLight;
  const [readingPopup, setReadingPopup] = useState<{ label: string; ref: string; text: string } | null>(null);
  const [speaking, setSpeaking] = useState(false);
  const touchStartX = useRef<number | null>(null);

  const greeting = i18n.greeting(language);
  const colorLabel =
    language === 'bt'
      ? palette.labelBt
      : language === 'en'
        ? palette.labelEn
        : language === 'la'
          ? palette.labelLa
          : palette.labelId;
  const feastTitle =
    cellsByKey['beranda.title_id'] ||
    (reading
      ? pickLocalized(language, reading.titleBt, reading.titleId, reading.titleEn, reading.titleLa)
      : liturgicalDay.defaultTitleId);
  const displayedDateLabel = cellsByKey['beranda.date_label'] || liturgicalDay.formattedDateId;
  const heroRank = reading?.rank || liturgicalDay.rank;
  const heroBannerUrl = mediaByKey['home:hero'] || '';
  const dayPhotoUrl = mediaByKey[`day:${liturgicalDay.dateKey}`] || cellsByKey[`photo.day.${liturgicalDay.dateKey}`] || liturgicalDay.feastArtUrl;

  const initials = userName
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((p) => p[0]?.toUpperCase() || '')
    .join('');

  const handleToggleAudio = () => {
    if (typeof window === 'undefined' || !('speechSynthesis' in window)) {
      onToast('Fitur audio browser tidak tersedia di perangkat ini.');
      return;
    }
    if (speaking) {
      window.speechSynthesis.cancel();
      setSpeaking(false);
      return;
    }
    if (!reading) return;
    const text = [
      reading.firstRef ? `Bacaan Pertama, ${reading.firstRef}. ${reading.firstText}` : '',
      reading.psalmRef ? `Mazmur Tanggapan, ${reading.psalmRef}. ${reading.psalmText}` : '',
      reading.secondRef ? `Bacaan Kedua, ${reading.secondRef}. ${reading.secondText}` : '',
      reading.gospelRef ? `Injil Suci, ${reading.gospelRef}. ${reading.gospelText}` : '',
    ]
      .filter(Boolean)
      .join(' ');
    const utter = new SpeechSynthesisUtterance(text);
    utter.lang = language === 'en' ? 'en-US' : language === 'la' ? 'it-IT' : 'id-ID';
    utter.onend = () => setSpeaking(false);
    utter.onerror = () => setSpeaking(false);
    window.speechSynthesis.cancel();
    setSpeaking(true);
    window.speechSynthesis.speak(utter);
  };

  const readingRows = reading
    ? [
        { label: 'Bacaan I', ref: reading.firstRef, text: reading.firstText },
        { label: 'Mazmur', ref: reading.psalmRef, text: reading.psalmText },
        ...(reading.secondRef ? [{ label: 'Bacaan II', ref: reading.secondRef, text: reading.secondText }] : []),
        { label: 'Injil', ref: reading.gospelRef, text: reading.gospelText },
      ].filter((r) => r.ref)
    : [];

  return (
    <div
      className="space-y-5"
      onTouchStart={(e) => {
        touchStartX.current = e.touches[0]?.clientX ?? null;
      }}
      onTouchEnd={(e) => {
        if (touchStartX.current === null) return;
        const endX = e.changedTouches[0]?.clientX ?? touchStartX.current;
        if (touchStartX.current - endX > 80) {
          onOpenMenu();
        }
        touchStartX.current = null;
      }}
    >
      {/* Top Bar: [Menu] [Profile Avatar] [Greeting + Name] ... [LanguageDropdown] */}
      <div className="flex items-center justify-between gap-2.5 min-h-[48px]">
        <div className="flex items-center gap-2.5 min-w-0 flex-1">
          <button
            type="button"
            onClick={onOpenMenu}
            aria-label="Buka menu"
            className="lg:hidden p-2.5 rounded-xl border shrink-0 cursor-pointer"
            style={{ borderColor: 'var(--border)', backgroundColor: 'var(--surface)' }}
          >
            <Menu size={18} />
          </button>
          <button
            type="button"
            onClick={() => onNavigate({ kind: 'profile' })}
            aria-label="Buka profil"
            className="w-10 h-10 rounded-full overflow-hidden flex items-center justify-center shrink-0 cursor-pointer transition hover:opacity-90"
            style={{
              border: `2px solid ${accent}`,
              backgroundColor: 'var(--surface-elevated)',
              color: accent,
            }}
          >
            {userPhoto ? (
              <img src={userPhoto} alt={userName} className="w-full h-full object-cover" />
            ) : (
              <span className="font-display font-bold text-xs">{initials || 'BK'}</span>
            )}
          </button>
          <div className="min-w-0 flex-1">
            <p className="text-[11px] leading-tight truncate" style={{ color: 'var(--text-muted)' }}>
              {greeting}
            </p>
            <h1 className="font-display font-bold text-lg sm:text-xl leading-snug truncate">
              {userName}
            </h1>
          </div>
        </div>
        <LanguageDropdown
          language={language}
          latinIncludeIndonesian={latinIncludeIndonesian}
          accent={accent}
          onSelectLanguage={onLanguageChange}
          onToggleLatinIndonesian={onToggleLatinIndonesian}
        />
      </div>

      {/* Optional admin-managed Beranda banner (skipped if empty) */}
      {heroBannerUrl && (
        <img
          src={heroBannerUrl}
          alt={feastTitle}
          className="w-full h-44 object-cover rounded-[22px] border"
          style={{ borderColor: 'var(--border)' }}
        />
      )}

      {/* Hero Liturgical Calendar Card */}
      <div
        onClick={() => onNavigate({ kind: 'kalender' })}
        role="button"
        tabIndex={0}
        onKeyDown={(e) => e.key === 'Enter' && onNavigate({ kind: 'kalender' })}
        className="rounded-[26px] p-6 cursor-pointer transition hover:brightness-[0.98]"
        style={{ backgroundColor: palette.heroFill, color: palette.heroInk }}
      >
        <div className="flex items-start justify-between gap-3">
          <div className="min-w-0">
            <div className="flex items-center gap-2">
              <span
                className="w-2.5 h-2.5 rounded-full shrink-0"
                style={{ backgroundColor: palette.heroAccentDot }}
              />
              <span
                className="text-xs font-bold uppercase tracking-[0.1em]"
                style={{ color: palette.heroInkMuted }}
              >
                {i18n.navCalendar(language)}
              </span>
            </div>
            <p className="text-[11px] font-medium mt-0.5 pl-4" style={{ color: palette.heroInkMuted }}>
              Tahun {liturgicalDay.sundayCycle} · Siklus {liturgicalDay.weekdayCycle}
            </p>
          </div>
          <span
            className="shrink-0 px-3 py-1 rounded-full text-[11px] font-bold"
            style={{ backgroundColor: `${palette.heroInk}1C`, color: palette.heroInk }}
          >
            {heroRank} • Warna {colorLabel}
          </span>
        </div>

        <h2 className="font-display font-bold text-2xl sm:text-3xl leading-tight mt-4">
          {feastTitle}
        </h2>
        <p className="text-[15px] mt-2.5">{displayedDateLabel}</p>

        {/* Saint, feast, or celebration of the day based on Calendarium Romanum */}
        <div
          className="mt-4 rounded-2xl p-2.5 flex items-center gap-3"
          style={{ backgroundColor: `${palette.heroInk}14` }}
        >
          {dayPhotoUrl && (
            <img
              src={dayPhotoUrl}
              alt={saint ? pickLocalized(language, saint.nameBt, saint.nameId, saint.nameEn, saint.nameLa) : liturgicalDay.romanCelebrationId}
              className="w-14 h-14 rounded-xl object-cover shrink-0 border"
              style={{ borderColor: `${palette.heroInk}38` }}
            />
          )}
          <div className="min-w-0">
            <p className="text-[10px] font-bold uppercase tracking-wider" style={{ color: palette.heroInkMuted }}>
              {saint?.rank || liturgicalDay.rank}
            </p>
            <p className="font-display font-bold text-sm sm:text-base leading-snug line-clamp-2">
              {saint ? pickLocalized(language, saint.nameBt, saint.nameId, saint.nameEn, saint.nameLa) : liturgicalDay.romanCelebrationId || feastTitle}
            </p>
          </div>
        </div>
      </div>

      {/* Elevated Dark Bacaan Hari Ini Card */}
      <section
        className="rounded-[26px] border p-5 sm:p-6"
        style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
      >
        <h2 className="font-display font-bold text-2xl mb-3">{i18n.readingsToday(language)}</h2>
        <div className="divide-y" style={{ borderColor: 'var(--border)' }}>
          {readingRows.map((row) => (
            <button
              key={row.label}
              type="button"
              onClick={() => setReadingPopup(row)}
              className="w-full py-3.5 flex items-center justify-between gap-4 text-left hover:opacity-85 transition cursor-pointer"
              style={{ borderColor: 'var(--border)' }}
            >
              <span className="font-medium text-sm sm:text-base">{row.label}</span>
              <span className="inline-flex items-center gap-2 text-sm sm:text-base" style={{ color: 'var(--text-muted)' }}>
                <span>{row.ref}</span>
                <ChevronRight size={17} />
              </span>
            </button>
          ))}
        </div>

        <button
          type="button"
          onClick={handleToggleAudio}
          className="mt-4 w-full py-3.5 rounded-2xl border font-semibold text-sm inline-flex items-center justify-center gap-2.5 cursor-pointer transition hover:opacity-90"
          style={{
            backgroundColor: speaking ? accent : 'transparent',
            borderColor: speaking ? accent : 'var(--border)',
            color: speaking ? onAccent : accent,
          }}
        >
          {speaking ? <Square size={16} /> : <Headphones size={18} />}
          <span>{speaking ? 'Hentikan audio bacaan' : i18n.listenReadings(language)}</span>
        </button>
      </section>

      {/* Ayat Hari Ini */}
      {dailyVerse && (() => {
        const cellOverride = cellsByKey[`verse.${dailyVerse.id}.${language}`];
        const text =
          cellOverride ||
          pickLocalized(language, dailyVerse.textBt, dailyVerse.textId, dailyVerse.textEn, dailyVerse.textLa);
        const citation = `${dailyVerse.bookCode} ${dailyVerse.chapter}:${dailyVerse.verse}`;
        const saved = favoriteIds.has(`VERSE_${dailyVerse.id}`);
        return (
          <section
            className="rounded-3xl border p-5 space-y-3"
            style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
          >
            <div className="flex items-center justify-between gap-2">
              <h3 className="font-display font-bold text-xl">{i18n.verseToday(language)}</h3>
              <div className="flex items-center gap-1">
                <button
                  type="button"
                  onClick={() => onToggleFavorite('VERSE', dailyVerse.id, citation, text)}
                  className="p-2 rounded-xl hover:opacity-80 cursor-pointer"
                  aria-label="Simpan ayat"
                  style={{ color: saved ? accent : 'var(--text-muted)' }}
                >
                  {saved ? <BookmarkCheck size={19} /> : <Bookmark size={19} />}
                </button>
                <button
                  type="button"
                  onClick={() => shareText(citation, `"${text}" — ${citation}`, onToast)}
                  className="p-2 rounded-xl hover:opacity-80 cursor-pointer"
                  aria-label="Bagikan ayat"
                  style={{ color: 'var(--text-muted)' }}
                >
                  <Share2 size={18} />
                </button>
              </div>
            </div>
            <p className="font-reading text-lg leading-relaxed">“{text}”</p>
            <p className="text-xs font-semibold" style={{ color: accent }}>
              {citation}
            </p>
          </section>
        );
      })()}

      {/* Latest Announcement */}
      {announcements[0] && (
        <button
          type="button"
          onClick={() => onNavigate({ kind: 'pengumuman' })}
          className="w-full rounded-3xl border p-5 text-left hover:opacity-90 transition cursor-pointer"
          style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
        >
          <p className="text-xs font-semibold inline-flex items-center gap-1.5" style={{ color: accent }}>
            <Megaphone size={14} /> Pengumuman · {announcements[0].dateLabel}
          </p>
          <p className="font-display font-bold text-lg mt-1.5">{announcements[0].title}</p>
          <p className="text-sm mt-1 line-clamp-2" style={{ color: 'var(--text-muted)' }}>
            {announcements[0].body}
          </p>
        </button>
      )}

      {/* Modal: Reading Detail */}
      {readingPopup && (
        <div className="fixed inset-0 z-50 bg-black/70 flex items-center justify-center p-4" onClick={() => setReadingPopup(null)}>
          <div
            className="w-full max-w-xl rounded-3xl border p-6 space-y-3 max-h-[85vh] overflow-y-auto"
            style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-start justify-between gap-2">
              <div>
                <p className="text-xs font-bold uppercase tracking-wider" style={{ color: accent }}>
                  {readingPopup.label}
                </p>
                <h3 className="font-display font-bold text-2xl mt-0.5">{readingPopup.ref}</h3>
              </div>
              <button type="button" onClick={() => setReadingPopup(null)} className="p-1.5 cursor-pointer">
                <X size={18} />
              </button>
            </div>
            <p className="font-reading text-[15px] leading-relaxed whitespace-pre-line">
              {readingPopup.text}
            </p>
            <button
              type="button"
              onClick={() => shareText(`${readingPopup.label} · ${readingPopup.ref}`, readingPopup.text, onToast)}
              className="inline-flex items-center gap-2 px-4 py-2 rounded-xl border text-xs font-semibold cursor-pointer"
              style={{ borderColor: 'var(--border)', color: accent }}
            >
              <Share2 size={14} /> Bagikan Bacaan
            </button>
          </div>
        </div>
      )}
    </div>
  );
};

export const BibleView: React.FC<{
  books: BibleBook[];
  verses: BibleVerse[];
  initialTestament?: 'OT' | 'DEUTERO' | 'NT';
  language: AppLanguage;
  latinIncludeIndonesian?: boolean;
  onLanguageChange: (l: AppLanguage) => void;
  palette: LiturgicalPalette;
  darkTheme: boolean;
  favoriteIds: Set<string>;
  onToggleFavorite: (type: FavoriteItem['targetType'], id: string, citation: string, snippet: string) => void;
  onOpenMenu: () => void;
  onToast: (m: string) => void;
}> = ({
  books,
  verses,
  initialTestament = 'NT',
  language,
  latinIncludeIndonesian = false,
  palette,
  darkTheme,
  favoriteIds,
  onToggleFavorite,
  onOpenMenu,
  onToast,
}) => {
  const accent = darkTheme ? palette.accentOnDark : palette.accentOnLight;
  const onAccent = darkTheme ? palette.onAccentOnDark : palette.onAccentOnLight;
  const [testament, setTestament] = useState<'ALL' | 'OT' | 'DEUTERO' | 'NT'>(initialTestament || 'ALL');
  const [selectedBook, setSelectedBook] = useState<string>(
    books.find((b) => (initialTestament ? b.testament === initialTestament : true))?.code || books[0]?.code || 'JHN'
  );
  const [selectedChapter, setSelectedChapter] = useState<number>(1);
  const [showBookModal, setShowBookModal] = useState(false);
  const [search, setSearch] = useState('');
  const [parallel, setParallel] = useState(false);
  const [parallelLang, setParallelLang] = useState<AppLanguage>(language === 'id' ? 'bt' : 'id');
  const touchStartX = useRef<number | null>(null);
  const chapterStripRef = useRef<HTMLDivElement | null>(null);

  const filteredBooks = useMemo(
    () => (testament === 'ALL' ? books : books.filter((b) => b.testament === testament)),
    [books, testament]
  );
  const bookObj = books.find((b) => b.code === selectedBook) || filteredBooks[0];
  const maxChapters = Math.max(1, bookObj?.chapterCount || 1);

  const verseCountByBook = useMemo(() => {
    const counts: Record<string, number> = {};
    for (const v of verses) {
      counts[v.bookCode] = (counts[v.bookCode] || 0) + 1;
    }
    return counts;
  }, [verses]);

  useEffect(() => {
    const activeCode = bookObj?.code || selectedBook;
    const available = verses.filter((v) => v.bookCode === activeCode).map((v) => v.chapter);
    if (available.length > 0 && !available.includes(selectedChapter)) {
      setSelectedChapter(available[0]);
    } else if (selectedChapter > maxChapters) {
      setSelectedChapter(1);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [selectedBook]);

  useEffect(() => {
    const strip = chapterStripRef.current;
    const el = strip?.querySelector<HTMLButtonElement>(`[data-ch="${selectedChapter}"]`);
    if (strip && el) {
      const targetLeft = el.offsetLeft - (strip.clientWidth - el.clientWidth) / 2;
      strip.scrollTo({ left: Math.max(0, targetLeft), behavior: 'smooth' });
    }
  }, [selectedChapter, selectedBook]);

  const shiftChapter = (delta: number) => {
    setSelectedChapter((prev) => Math.max(1, Math.min(maxChapters, prev + delta)));
  };

  const bookTitle = bookObj
    ? pickLocalized(language, bookObj.nameBt, bookObj.nameId, bookObj.nameEn, bookObj.nameLa)
    : i18n.navBible(language);
  const latinIdSub =
    language === 'la' && latinIncludeIndonesian && bookObj ? `${bookObj.nameId} ${selectedChapter}` : undefined;

  const displayedVerses = useMemo(() => {
    const q = search.trim().toLowerCase();
    if (q) {
      return verses.filter(
        (v) =>
          v.textId.toLowerCase().includes(q) ||
          v.textBt.toLowerCase().includes(q) ||
          v.textEn.toLowerCase().includes(q) ||
          v.textLa.toLowerCase().includes(q) ||
          v.bookCode.toLowerCase().includes(q)
      );
    }
    return verses.filter((v) => v.bookCode === (bookObj?.code || selectedBook) && v.chapter === selectedChapter);
  }, [verses, search, bookObj, selectedBook, selectedChapter]);

  const renderBookRow = (b: BibleBook) => {
    const active = b.code === selectedBook;
    const chUnit = i18n.chapterUnit(language);
    const vUnit = i18n.verseUnit(language);
    const vCount = verseCountByBook[b.code] || 0;
    return (
      <button
        key={b.code}
        type="button"
        onClick={() => {
          setSelectedBook(b.code);
          setSelectedChapter(1);
          setSearch('');
          setShowBookModal(false);
        }}
        className="w-full rounded-2xl border px-4 py-3 text-left flex items-center justify-between gap-2 cursor-pointer"
        style={{
          backgroundColor: active ? `${accent}1F` : 'var(--bg)',
          borderColor: active ? accent : 'var(--border)',
        }}
      >
        <div className="min-w-0">
          <p className="font-display font-semibold text-sm sm:text-base truncate">
            {pickLocalized(language, b.nameBt, b.nameId, b.nameEn, b.nameLa)}
          </p>
          <p className="text-xs mt-0.5" style={{ color: 'var(--text-muted)' }}>
            {b.chapterCount} {chUnit} · {vCount} {vUnit}
          </p>
        </div>
        <ChevronRight size={16} className="shrink-0 opacity-60" />
      </button>
    );
  };

  return (
    <div className="space-y-4">
      <PageHeader
        title={`${bookTitle} ${selectedChapter}`}
        latinSubTitle={latinIdSub}
        onOpenMenu={onOpenMenu}
        accent={accent}
        right={
          <div className="flex items-center gap-1.5">
            <button
              type="button"
              onClick={() => setShowBookModal(true)}
              aria-label={i18n.bookListTitle(language)}
              className="p-2.5 rounded-xl border cursor-pointer"
              style={{ borderColor: 'var(--border)', backgroundColor: 'var(--surface)', color: accent }}
            >
              <List size={18} />
            </button>
            <button
              type="button"
              onClick={() => setParallel(!parallel)}
              className="px-3 py-2 rounded-xl border text-xs font-semibold cursor-pointer"
              style={{
                borderColor: parallel ? accent : 'var(--border)',
                color: parallel ? onAccent : 'var(--text)',
                backgroundColor: parallel ? accent : 'var(--surface)',
              }}
            >
              Paralel
            </button>
          </div>
        }
      />

      {/* One-line scrollable chapter strip without scrollbar; unselected = number only, selected expands */}
      <div
        ref={chapterStripRef}
        className="flex items-center gap-1.5 overflow-x-auto no-scrollbar py-1"
      >
        {Array.from({ length: maxChapters }).map((_, idx) => {
          const ch = idx + 1;
          const active = ch === selectedChapter;
          return (
            <button
              key={ch}
              data-ch={ch}
              type="button"
              onClick={() => setSelectedChapter(ch)}
              className="shrink-0 h-9 rounded-full text-xs font-bold transition-all duration-200 cursor-pointer whitespace-nowrap"
              style={{
                paddingInline: active ? '14px' : '11px',
                backgroundColor: active ? accent : 'var(--surface)',
                color: active ? onAccent : 'var(--text-muted)',
                border: `1px solid ${active ? accent : 'var(--border)'}`,
              }}
            >
              {active ? i18n.chapterLabel(language, ch) : ch}
            </button>
          );
        })}
      </div>

      {/* Parallel language selector only (main language is set in Beranda) */}
      {parallel && (
        <div className="flex flex-wrap items-center gap-1.5">
          <span className="text-xs font-semibold mr-1" style={{ color: 'var(--text-muted)' }}>
            Paralel:
          </span>
          {LANGUAGE_OPTIONS.filter((opt) => opt.code !== language).map((opt) => {
            const active = parallelLang === opt.code;
            return (
              <button
                key={opt.code}
                type="button"
                onClick={() => setParallelLang(opt.code)}
                className="px-3 py-1 rounded-full text-xs font-semibold border cursor-pointer"
                style={{
                  backgroundColor: active ? accent : 'transparent',
                  borderColor: active ? accent : 'var(--border)',
                  color: active ? onAccent : 'var(--text-muted)',
                }}
              >
                {opt.short} · {opt.label.split(' ')[0]}
              </button>
            );
          })}
        </div>
      )}

      {/* Swipeable reading container */}
      <div
        className="space-y-3"
        onTouchStart={(e) => {
          touchStartX.current = e.touches[0]?.clientX ?? null;
        }}
        onTouchEnd={(e) => {
          if (touchStartX.current === null) return;
          const endX = e.changedTouches[0]?.clientX ?? touchStartX.current;
          const dx = endX - touchStartX.current;
          if (dx < -70) shiftChapter(1);
          else if (dx > 70) shiftChapter(-1);
          touchStartX.current = null;
        }}
      >
        {displayedVerses.map((v) => {
          const text = pickLocalized(language, v.textBt, v.textId, v.textEn, v.textLa);
          const parallelText = pickLocalized(parallelLang, v.textBt, v.textId, v.textEn, v.textLa);
          const citation = `${v.bookCode} ${v.chapter}:${v.verse}`;
          const saved = favoriteIds.has(`VERSE_${v.id}`);
          return (
            <article
              key={v.id}
              className="rounded-2xl border p-4 space-y-2"
              style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
            >
              {v.heading && (
                <p className="text-xs font-bold uppercase tracking-wider" style={{ color: accent }}>
                  {v.heading}
                </p>
              )}
              <div className="flex items-start justify-between gap-2">
                <p className="font-reading text-[16px] leading-relaxed">
                  <span className="font-ui font-bold text-xs mr-2" style={{ color: accent }}>
                    {v.verse}
                  </span>
                  {text}
                </p>
                <div className="flex shrink-0">
                  <button
                    type="button"
                    onClick={() => onToggleFavorite('VERSE', v.id, citation, text)}
                    className="p-1.5 cursor-pointer"
                    style={{ color: saved ? accent : 'var(--text-muted)' }}
                    aria-label="Simpan ayat"
                  >
                    {saved ? <BookmarkCheck size={17} /> : <Bookmark size={17} />}
                  </button>
                  <button
                    type="button"
                    onClick={() => shareText(citation, `"${text}" — ${citation}`, onToast)}
                    className="p-1.5 cursor-pointer"
                    style={{ color: 'var(--text-muted)' }}
                    aria-label="Bagikan ayat"
                  >
                    <Share2 size={16} />
                  </button>
                </div>
              </div>
              {parallel && parallelLang !== language && (
                <div className="pt-2 border-t text-xs opacity-80" style={{ borderColor: 'var(--border)' }}>
                  <p>
                    <strong>{parallelLang.toUpperCase()}:</strong> {parallelText || '—'}
                  </p>
                </div>
              )}
            </article>
          );
        })}
        {displayedVerses.length === 0 && (
          <div className="rounded-2xl border p-6 text-center text-sm" style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)', color: 'var(--text-muted)' }}>
            Belum ada ayat tersimpan untuk {bookTitle} {i18n.chapterLabel(language, selectedChapter)}. Geser kiri/kanan untuk pindah pasal atau pilih kitab lain.
          </div>
        )}
      </div>

      {showBookModal && (
        <div
          className="fixed inset-0 z-50 bg-black/70 backdrop-blur-xs flex items-center justify-center p-4"
          onClick={() => setShowBookModal(false)}
        >
          <div
            className="w-full max-w-lg max-h-[82vh] rounded-3xl border flex flex-col overflow-hidden shadow-2xl"
            style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-center justify-between gap-2 px-5 pt-4 pb-3 border-b" style={{ borderColor: 'var(--border)' }}>
              <h3 className="font-display font-bold text-xl" style={{ color: accent }}>
                {i18n.bookListTitle(language)}
              </h3>
              <button
                type="button"
                onClick={() => setShowBookModal(false)}
                aria-label="Tutup Daftar Kitab Suci"
                className="p-2 rounded-xl border cursor-pointer"
                style={{ borderColor: 'var(--border)' }}
              >
                <X size={18} />
              </button>
            </div>
            <div className="p-3.5 space-y-2.5">
              <div
                className="flex items-center gap-2 rounded-xl border px-3 h-9"
                style={{ backgroundColor: 'var(--bg)', borderColor: 'var(--border)' }}
              >
                <Search size={14} style={{ color: 'var(--text-muted)' }} />
                <input
                  value={search}
                  onChange={(e) => setSearch(e.target.value)}
                  placeholder="Cari kitab atau ayat..."
                  className="w-full py-1 text-xs bg-transparent outline-none"
                />
                {search && (
                  <button type="button" onClick={() => setSearch('')} aria-label="Hapus" className="cursor-pointer">
                    <X size={14} />
                  </button>
                )}
              </div>
              <div className="flex flex-wrap gap-1.5">
                {(
                  [
                    ['ALL', 'Semua (73)'],
                    ['OT', i18n.subOldTestament(language)],
                    ['DEUTERO', i18n.subDeutero(language)],
                    ['NT', i18n.subNewTestament(language)],
                  ] as const
                ).map(([code, label]) => (
                  <button
                    key={code}
                    type="button"
                    onClick={() => setTestament(code)}
                    className="px-3 py-1 rounded-full text-xs font-semibold border cursor-pointer"
                    style={{
                      backgroundColor: testament === code ? accent : 'var(--bg)',
                      borderColor: testament === code ? accent : 'var(--border)',
                      color: testament === code ? onAccent : 'var(--text)',
                    }}
                  >
                    {label}
                  </button>
                ))}
              </div>
            </div>
            <div className="flex-1 overflow-y-auto px-4 pb-5 space-y-2">
              {testament === 'ALL' && !search.trim() ? (
                (
                  [
                    ['OT', i18n.subOldTestament(language)],
                    ['DEUTERO', i18n.subDeutero(language)],
                    ['NT', i18n.subNewTestament(language)],
                  ] as const
                ).map(([code, label], gIdx) => {
                  const group = books.filter((b) => b.testament === code);
                  if (group.length === 0) return null;
                  return (
                    <div key={code} className="space-y-2">
                      {gIdx > 0 && <hr className="my-3" style={{ borderColor: 'var(--border)' }} />}
                      <p className="font-display font-bold text-sm px-1" style={{ color: accent }}>
                        {label}
                      </p>
                      {group.map(renderBookRow)}
                    </div>
                  );
                })
              ) : (
                filteredBooks.map(renderBookRow)
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export const SimpleCollectionView: React.FC<{
  title: string;
  subtitle?: string;
  latinSubTitle?: string;
  bannerUrl?: string;
  items: { id: string; badge?: string; title: string; body: string; footer?: string; photoUrl?: string }[];
  palette: LiturgicalPalette;
  darkTheme: boolean;
  onOpenMenu: () => void;
  right?: React.ReactNode;
  extra?: React.ReactNode;
}> = ({ title, latinSubTitle, bannerUrl, items, palette, darkTheme, onOpenMenu, right, extra }) => {
  const accent = darkTheme ? palette.accentOnDark : palette.accentOnLight;
  return (
    <div className="space-y-4">
      <PageHeader title={title} latinSubTitle={latinSubTitle} onOpenMenu={onOpenMenu} accent={accent} right={right} />
      {extra}
      {bannerUrl && (
        <img
          src={bannerUrl}
          alt={title}
          className="w-full h-44 object-cover rounded-2xl border"
          style={{ borderColor: 'var(--border)' }}
        />
      )}
      <div className="space-y-3">
        {items.map((it) => (
          <article
            key={it.id}
            className="rounded-2xl border p-5 space-y-2"
            style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
          >
            {it.photoUrl && (
              <img
                src={it.photoUrl}
                alt={it.title}
                className="w-full h-44 object-cover rounded-xl mb-2"
              />
            )}
            {it.badge && (
              <p className="text-[11px] font-bold uppercase tracking-wider" style={{ color: accent }}>
                {it.badge}
              </p>
            )}
            <h3 className="font-display font-bold text-lg">{it.title}</h3>
            <p className="font-reading text-sm leading-relaxed whitespace-pre-line">{it.body}</p>
            {it.footer && (
              <p className="text-xs pt-1" style={{ color: 'var(--text-muted)' }}>
                {it.footer}
              </p>
            )}
          </article>
        ))}
        {items.length === 0 && (
          <div className="rounded-2xl border p-6 text-center text-sm" style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)', color: 'var(--text-muted)' }}>
            Konten belum tersedia. Impor melalui Admin Studio.
          </div>
        )}
      </div>
    </div>
  );
};

export const KalenderView: React.FC<{
  selectedDay: LiturgicalDayInfo;
  readings: DailyReading[];
  saints: Saint[];
  mediaByKey: Record<string, string>;
  cellsByKey: Record<string, string>;
  language: AppLanguage;
  onSelectDate: (y: number, m: number, d: number) => void;
  palette: LiturgicalPalette;
  darkTheme: boolean;
  onOpenMenu: () => void;
  onToast: (m: string) => void;
}> = ({ selectedDay, readings, saints, mediaByKey, cellsByKey, language, onSelectDate, palette, darkTheme, onOpenMenu, onToast }) => {
  const accent = darkTheme ? palette.accentOnDark : palette.accentOnLight;
  const [ym, setYm] = useState({ year: selectedDay.year, month: selectedDay.month });
  const [showMonthMenu, setShowMonthMenu] = useState(false);
  const [activePopup, setActivePopup] = useState<{ title: string; ref: string; body: string; audio: boolean; photoUrl?: string } | null>(null);
  const [speaking, setSpeaking] = useState(false);
  const stripRef = useRef<HTMLDivElement | null>(null);
  const scrollTimerRef = useRef<number | null>(null);
  const programmaticScrollRef = useRef(false);

  const today = new Date();
  const todayKey = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`;
  const daysInMonth = new Date(ym.year, ym.month, 0).getDate();
  const monthLabel = new Date(ym.year, ym.month - 1, 1).toLocaleDateString('id-ID', {
    month: 'long',
    year: 'numeric',
  });
  const monthShortNames = ['Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];

  const centerDay = (dayNum: number, behavior: ScrollBehavior = 'smooth') => {
    const strip = stripRef.current;
    if (!strip) return;
    const el = strip.querySelector<HTMLButtonElement>(`[data-day="${dayNum}"]`);
    if (!el) return;
    programmaticScrollRef.current = true;
    const targetLeft = el.offsetLeft - (strip.clientWidth - el.clientWidth) / 2;
    strip.scrollTo({ left: Math.max(0, targetLeft), behavior });
    window.setTimeout(() => {
      programmaticScrollRef.current = false;
    }, behavior === 'smooth' ? 350 : 80);
  };

  useEffect(() => {
    if (selectedDay.year === ym.year && selectedDay.month === ym.month) {
      centerDay(selectedDay.day, 'auto');
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [ym.year, ym.month]);

  const handleStripScroll = () => {
    if (programmaticScrollRef.current) return;
    if (scrollTimerRef.current) window.clearTimeout(scrollTimerRef.current);
    scrollTimerRef.current = window.setTimeout(() => {
      const strip = stripRef.current;
      if (!strip) return;
      const centerX = strip.scrollLeft + strip.clientWidth / 2;
      let closestDay = selectedDay.day;
      let minDist = Number.POSITIVE_INFINITY;
      strip.querySelectorAll<HTMLButtonElement>('[data-day]').forEach((el) => {
        const elCenter = el.offsetLeft + el.clientWidth / 2;
        const dist = Math.abs(elCenter - centerX);
        if (dist < minDist) {
          minDist = dist;
          closestDay = Number(el.dataset.day);
        }
      });
      if (closestDay !== selectedDay.day || ym.year !== selectedDay.year || ym.month !== selectedDay.month) {
        onSelectDate(ym.year, ym.month, closestDay);
      }
    }, 90);
  };

  const dayReading = readings.find((r) => r.dateKey === selectedDay.dateKey) || null;
  const daySaint = saints.find((s) => s.month === selectedDay.month && s.day === selectedDay.day) || null;
  const feastTitle = dayReading
    ? pickLocalized(language, dayReading.titleBt, dayReading.titleId, dayReading.titleEn, dayReading.titleLa)
    : selectedDay.defaultTitleId;
  const colorLabel =
    language === 'bt'
      ? palette.labelBt
      : language === 'en'
        ? palette.labelEn
        : language === 'la'
          ? palette.labelLa
          : palette.labelId;
  const dayDetailExplanation = cellsByKey['liturgy.explanation'] || dayReading?.explanation || selectedDay.explanation;
  const dayCustomPhoto = mediaByKey[`day:${selectedDay.dateKey}`] || cellsByKey[`photo.day.${selectedDay.dateKey}`] || '';

  const acclamation = selectedDay.seasonNameId.toLowerCase().includes('prapaskah')
    ? 'S: Terpujilah Kristus Tuhan, Raja mulia dan kekal.\nU: Terpujilah Kristus Tuhan, Raja mulia dan kekal.'
    : 'S: Alleluya.\nU: Alleluya....';

  const readingItems = dayReading
    ? [
        ...(dayReading.firstRef
          ? [{ title: 'Bacaan I', ref: dayReading.firstRef, body: dayReading.firstText, audio: true, photoUrl: mediaByKey[`reading:${selectedDay.dateKey}:first`] || '' }]
          : []),
        ...(dayReading.psalmRef
          ? [{ title: 'Mazmur Tanggapan', ref: dayReading.psalmRef, body: dayReading.psalmText, audio: false, photoUrl: mediaByKey[`reading:${selectedDay.dateKey}:psalm`] || '' }]
          : []),
        { title: 'Bait Pengantar Injil', ref: '', body: acclamation, audio: false, photoUrl: '' },
        ...(dayReading.secondRef
          ? [{ title: 'Bacaan II', ref: dayReading.secondRef, body: dayReading.secondText, audio: true, photoUrl: mediaByKey[`reading:${selectedDay.dateKey}:second`] || '' }]
          : []),
        ...(dayReading.gospelRef
          ? [{ title: 'Bacaan Injil', ref: dayReading.gospelRef, body: dayReading.gospelText, audio: true, photoUrl: mediaByKey[`reading:${selectedDay.dateKey}:gospel`] || '' }]
          : []),
      ]
    : [
        {
          title: 'Bacaan Harian',
          ref: `Tahun ${selectedDay.sundayCycle} · Siklus ${selectedDay.weekdayCycle}`,
          body: `Bacaan untuk ${selectedDay.formattedDateId} belum diimpor. Admin dapat menambahkannya lewat Admin Studio.`,
          audio: false,
          photoUrl: mediaByKey[`reading:${selectedDay.dateKey}:first`] || '',
        },
        { title: 'Bait Pengantar Injil', ref: '', body: acclamation, audio: false, photoUrl: '' },
      ];

  const handleToggleAudio = () => {
    if (typeof window === 'undefined' || !('speechSynthesis' in window)) {
      onToast('Audio browser tidak tersedia.');
      return;
    }
    if (speaking) {
      window.speechSynthesis.cancel();
      setSpeaking(false);
      return;
    }
    if (!dayReading) {
      onToast('Bacaan audio belum tersedia untuk tanggal ini.');
      return;
    }
    const text = [dayReading.firstText, dayReading.psalmText, dayReading.secondText, dayReading.gospelText]
      .filter(Boolean)
      .join(' ');
    const utter = new SpeechSynthesisUtterance(text);
    utter.lang = language === 'en' ? 'en-US' : language === 'la' ? 'it-IT' : 'id-ID';
    utter.onend = () => setSpeaking(false);
    utter.onerror = () => setSpeaking(false);
    window.speechSynthesis.cancel();
    setSpeaking(true);
    window.speechSynthesis.speak(utter);
  };

  return (
    <div className="space-y-4">
      <PageHeader
        title={i18n.navCalendar(language)}
        onOpenMenu={onOpenMenu}
        accent={accent}
        right={
          <button
            type="button"
            onClick={() => shareText(feastTitle, `${feastTitle}\n${selectedDay.formattedDateId}\nWarna liturgi ${colorLabel}`, onToast)}
            className="p-2.5 rounded-xl border cursor-pointer"
            style={{ borderColor: 'var(--border)', backgroundColor: 'var(--surface)' }}
            aria-label="Bagikan"
          >
            <Share2 size={17} />
          </button>
        }
      />

      {/* Month dropdown & Hari ini pill */}
      <div className="flex items-center justify-between gap-2 relative">
        <button
          type="button"
          onClick={() => setShowMonthMenu((v) => !v)}
          className="font-semibold text-lg inline-flex items-center gap-1.5 cursor-pointer capitalize"
        >
          {monthLabel} <span className="text-xs opacity-75">▾</span>
        </button>
        <button
          type="button"
          onClick={() => {
            const y = today.getFullYear();
            const m = today.getMonth() + 1;
            const d = today.getDate();
            setYm({ year: y, month: m });
            onSelectDate(y, m, d);
            window.setTimeout(() => centerDay(d, 'smooth'), 60);
          }}
          className="px-4 py-1.5 rounded-full text-xs font-bold cursor-pointer"
          style={{ backgroundColor: 'var(--text)', color: 'var(--bg)' }}
        >
          Hari ini
        </button>

        {showMonthMenu && (
          <div
            className="absolute top-10 left-0 z-30 rounded-2xl border p-3 w-64 shadow-2xl space-y-2"
            style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
          >
            <div className="flex items-center justify-between text-sm font-bold">
              <button type="button" onClick={() => setYm((p) => ({ ...p, year: p.year - 1 }))} className="px-2 cursor-pointer">
                ←
              </button>
              <span>{ym.year}</span>
              <button type="button" onClick={() => setYm((p) => ({ ...p, year: p.year + 1 }))} className="px-2 cursor-pointer">
                →
              </button>
            </div>
            <div className="grid grid-cols-3 gap-1.5">
              {monthShortNames.map((mName, idx) => (
                <button
                  key={mName}
                  type="button"
                  onClick={() => {
                    setYm((p) => ({ ...p, month: idx + 1 }));
                    onSelectDate(ym.year, idx + 1, 1);
                    setShowMonthMenu(false);
                  }}
                  className="py-1.5 rounded-lg text-xs font-semibold cursor-pointer"
                  style={{
                    backgroundColor: ym.month === idx + 1 ? accent : 'var(--bg)',
                    color: ym.month === idx + 1 ? (darkTheme ? palette.onAccentOnDark : palette.onAccentOnLight) : 'var(--text)',
                  }}
                >
                  {mName}
                </button>
              ))}
            </div>
          </div>
        )}
      </div>

      {/* Center-snapping scrollable date strip — no scroll buttons or scrollbar */}
      <div
        ref={stripRef}
        onScroll={handleStripScroll}
        className="flex items-center gap-2 overflow-x-auto no-scrollbar py-2 -mx-2"
        style={{
          scrollSnapType: 'x mandatory',
          paddingInline: 'calc(50% - 32px)',
        }}
      >
        {Array.from({ length: daysInMonth }).map((_, idx) => {
          const d = idx + 1;
          const info = liturgicalInfoFor(ym.year, ym.month, d);
          const p = LITURGICAL_PALETTES[info.colorCode];
          const isSelected = info.dateKey === selectedDay.dateKey;
          const isToday = info.dateKey === todayKey;
          return (
            <button
              key={info.dateKey}
              data-day={d}
              type="button"
              onClick={() => {
                onSelectDate(info.year, info.month, info.day);
                centerDay(info.day, 'smooth');
              }}
              className={`shrink-0 rounded-2xl flex flex-col items-center justify-center transition-all duration-200 cursor-pointer ${
                isSelected ? 'w-16 h-[86px] shadow-lg' : 'w-11 h-[64px] opacity-80 hover:opacity-100'
              }`}
              style={{
                scrollSnapAlign: 'center',
                backgroundColor: isSelected ? p.heroFill : 'transparent',
                color: isSelected ? p.heroInk : isToday ? accent : 'var(--text)',
                border: !isSelected && isToday ? `1.5px solid ${accent}AA` : '1.5px solid transparent',
              }}
            >
              <span className={`${isSelected ? 'text-[11px]' : 'text-[9.5px]'} font-bold opacity-85`}>
                {info.shortDayId}
              </span>
              <span className={`${isSelected ? 'text-2xl mt-0.5' : 'text-base'} font-bold leading-none`}>
                {info.day}
              </span>
              <span
                className={`${isSelected ? 'w-2 h-2 mt-1.5' : 'w-1.5 h-1.5 mt-1'} rounded-full`}
                style={{ backgroundColor: isSelected ? p.heroAccentDot : p.calendarDot }}
              />
            </button>
          );
        })}
      </div>

      {/* Dynamic Hero Liturgical Card with smooth transition & swipe left/right to change day */}
      <div
        key={selectedDay.dateKey}
        onTouchStart={(e) => {
          (e.currentTarget as HTMLDivElement).dataset.tx = String(e.touches[0]?.clientX ?? 0);
        }}
        onTouchEnd={(e) => {
          const startX = Number((e.currentTarget as HTMLDivElement).dataset.tx || 0);
          const endX = e.changedTouches[0]?.clientX ?? startX;
          const dx = endX - startX;
          if (Math.abs(dx) > 65) {
            const d = new Date(selectedDay.year, selectedDay.month - 1, selectedDay.day);
            d.setDate(d.getDate() + (dx < 0 ? 1 : -1));
            const ny = d.getFullYear();
            const nm = d.getMonth() + 1;
            const nd = d.getDate();
            setYm({ year: ny, month: nm });
            onSelectDate(ny, nm, nd);
            window.setTimeout(() => centerDay(nd, 'smooth'), 80);
          }
        }}
        className="rounded-[26px] overflow-hidden transition-colors duration-300"
        style={{ backgroundColor: palette.heroFill, color: palette.heroInk }}
      >
        <div className="p-6 space-y-3">
          {dayCustomPhoto && (
            <img
              src={dayCustomPhoto}
              alt={feastTitle}
              className="w-full h-44 object-cover rounded-2xl mb-1"
            />
          )}
          <div className="flex items-start justify-between gap-3">
            <div className="min-w-0">
              <p className="text-[11px] font-semibold mb-1" style={{ color: palette.heroInkMuted }}>
                Tahun {selectedDay.sundayCycle} · Siklus {selectedDay.weekdayCycle}
              </p>
              <h2 className="font-display font-bold text-2xl sm:text-3xl leading-tight">{feastTitle}</h2>
            </div>
            <span
              className="shrink-0 px-3 py-1 rounded-full text-[11px] font-bold"
              style={{ backgroundColor: `${palette.heroInk}1C`, color: palette.heroInk }}
            >
              {dayReading?.rank || selectedDay.rank} • {colorLabel}
            </span>
          </div>
          <p className="text-sm font-medium">{selectedDay.formattedDateId}</p>
          {dayDetailExplanation && (
            <p className="font-reading text-sm leading-relaxed opacity-95">{dayDetailExplanation}</p>
          )}
          {daySaint && (
            <div className="pt-2 border-t text-xs space-y-1" style={{ borderColor: `${palette.heroInk}28` }}>
              <p className="font-bold">
                Peringatan: {pickLocalized(language, daySaint.nameBt, daySaint.nameId, daySaint.nameEn, daySaint.nameLa)}
              </p>
              <p className="opacity-90 leading-relaxed">
                {pickLocalized(language, daySaint.bioBt, daySaint.bioId, daySaint.bioEn, daySaint.bioLa)}
              </p>
            </div>
          )}
        </div>
        <div className="grid grid-cols-2 border-t divide-x" style={{ borderColor: `${palette.heroInk}33` }}>
          <button
            type="button"
            onClick={() => readingItems[0] && setActivePopup(readingItems[0])}
            className="py-3.5 text-sm font-bold inline-flex items-center justify-center gap-2 cursor-pointer hover:opacity-80"
            style={{ borderColor: `${palette.heroInk}33` }}
          >
            <Calendar size={16} /> Mulai baca
          </button>
          <button
            type="button"
            onClick={handleToggleAudio}
            className="py-3.5 text-sm font-bold inline-flex items-center justify-center gap-2 cursor-pointer hover:opacity-80"
            style={{ borderColor: `${palette.heroInk}33` }}
          >
            {speaking ? <Square size={15} /> : <Headphones size={16} />} {speaking ? 'Hentikan' : 'Dengarkan'}
          </button>
        </div>
      </div>

      {/* Bacaan Section */}
      <h3 className="font-display font-bold text-xl pt-1">Bacaan</h3>
      <div className="space-y-3">
        {readingItems.map((item, idx) => (
          <button
            key={`${item.title}_${idx}`}
            type="button"
            onClick={() => setActivePopup(item)}
            className="w-full text-left rounded-3xl border p-5 space-y-2 hover:opacity-90 transition cursor-pointer"
            style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
          >
            {item.photoUrl && (
              <img
                src={item.photoUrl}
                alt={item.title}
                className="w-full h-40 object-cover rounded-2xl mb-1"
              />
            )}
            <div className="flex items-start justify-between gap-3">
              <div>
                <p className="font-bold text-base">{item.title}</p>
                {item.ref && (
                  <p className="text-xs mt-0.5" style={{ color: 'var(--text-muted)' }}>
                    {item.ref}
                  </p>
                )}
              </div>
              <span
                className="w-8 h-8 rounded-full flex items-center justify-center shrink-0"
                style={{ backgroundColor: 'var(--surface-elevated)' }}
              >
                <ChevronRight size={17} />
              </span>
            </div>
            <p className="font-reading text-sm leading-relaxed line-clamp-2 whitespace-pre-line">{item.body}</p>
            {item.audio && (
              <p className="text-[11px] font-bold uppercase tracking-wider inline-flex items-center gap-1.5 pt-1" style={{ color: accent }}>
                <Headphones size={13} /> Tersedia Versi Audio
              </p>
            )}
          </button>
        ))}
      </div>

      {activePopup && (
        <div className="fixed inset-0 z-50 bg-black/70 flex items-center justify-center p-4" onClick={() => setActivePopup(null)}>
          <div
            className="w-full max-w-xl rounded-3xl border p-6 space-y-3 max-h-[85vh] overflow-y-auto"
            style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-start justify-between gap-2">
              <div>
                <p className="text-xs font-bold uppercase tracking-wider" style={{ color: accent }}>
                  {activePopup.title}
                </p>
                {activePopup.ref && <h3 className="font-display font-bold text-2xl mt-0.5">{activePopup.ref}</h3>}
              </div>
              <button type="button" onClick={() => setActivePopup(null)} className="p-1.5 cursor-pointer">
                <X size={18} />
              </button>
            </div>
            <p className="font-reading text-[15px] leading-relaxed whitespace-pre-line">{activePopup.body}</p>
          </div>
        </div>
      )}
    </div>
  );
};

export const PengaturanView: React.FC<{
  darkTheme: boolean;
  onDarkThemeChange: (v: boolean) => void;
  colorOverride: string;
  onColorOverrideChange: (c: string) => void;
  isSignedIn: boolean;
  userEmail: string | null;
  isAdmin: boolean;
  previewAsReader: boolean;
  onPreviewAsReaderChange: (v: boolean) => void;
  isFirebaseConfigured: boolean;
  isSyncing: boolean;
  onSync: () => void;
  onSignIn: () => void;
  onSignOut: () => void;
  onNavigate: (r: AppRoute) => void;
  palette: LiturgicalPalette;
  onOpenMenu: () => void;
}> = ({
  darkTheme,
  onDarkThemeChange,
  colorOverride,
  onColorOverrideChange,
  isSignedIn,
  userEmail,
  isAdmin,
  previewAsReader,
  onPreviewAsReaderChange,
  isFirebaseConfigured,
  isSyncing,
  onSync,
  onSignIn,
  onSignOut,
  onNavigate,
  palette,
  onOpenMenu,
}) => {
  const accent = darkTheme ? palette.accentOnDark : palette.accentOnLight;
  const onAccent = darkTheme ? palette.onAccentOnDark : palette.onAccentOnLight;

  return (
    <div className="space-y-4">
      <PageHeader title="Pengaturan" onOpenMenu={onOpenMenu} accent={accent} />

      {isAdmin && (
        <div className="rounded-3xl p-5 space-y-3" style={{ backgroundColor: palette.heroFill, color: palette.heroInk }}>
          <h3 className="font-display font-bold text-lg">Akun Admin Terverifikasi</h3>
          <label className="flex items-center justify-between text-sm cursor-pointer">
            <span>Pratinjau sebagai Pembaca</span>
            <input type="checkbox" checked={previewAsReader} onChange={(e) => onPreviewAsReaderChange(e.target.checked)} />
          </label>
          {!previewAsReader && (
            <button
              type="button"
              onClick={() => onNavigate({ kind: 'admin' })}
              className="w-full py-2.5 rounded-xl text-sm font-semibold cursor-pointer"
              style={{ backgroundColor: palette.heroInk, color: palette.heroFill }}
            >
              Buka Admin Studio & Impor CSV
            </button>
          )}
        </div>
      )}

      <div className="rounded-3xl border p-5 space-y-4" style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}>
        <div className="flex items-center justify-between">
          <div>
            <p className="font-semibold text-sm">Akun Google</p>
            <p className="text-xs" style={{ color: 'var(--text-muted)' }}>
              {isSignedIn ? userEmail || 'Terhubung' : isFirebaseConfigured ? 'Belum masuk' : 'Menunggu konfigurasi env Firebase di Vercel'}
            </p>
          </div>
          {isSignedIn ? (
            <button
              type="button"
              onClick={onSignOut}
              className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl border text-xs font-semibold cursor-pointer"
              style={{ borderColor: 'var(--border)' }}
            >
              <LogOut size={14} /> Keluar
            </button>
          ) : (
            <button
              type="button"
              onClick={onSignIn}
              disabled={!isFirebaseConfigured}
              className="inline-flex items-center gap-1.5 px-4 py-2 rounded-xl text-xs font-semibold cursor-pointer disabled:opacity-40"
              style={{ backgroundColor: accent, color: onAccent }}
            >
              <LogIn size={14} /> Masuk Google
            </button>
          )}
        </div>

        <button
          type="button"
          onClick={onSync}
          disabled={!isSignedIn || isSyncing}
          className="w-full py-2.5 rounded-xl border text-sm font-semibold inline-flex items-center justify-center gap-2 cursor-pointer disabled:opacity-40"
          style={{ borderColor: 'var(--border)', color: accent }}
        >
          <RefreshCw size={15} className={isSyncing ? 'animate-spin' : ''} />
          {isSyncing ? 'Menyinkronkan...' : 'Sinkronkan Data dari Firebase'}
        </button>

        <div className="flex items-center justify-between pt-2 border-t" style={{ borderColor: 'var(--border)' }}>
          <span className="text-sm font-medium inline-flex items-center gap-2">
            {darkTheme ? <Moon size={16} /> : <Sun size={16} />} Mode Gelap Sanctuary
          </span>
          <input type="checkbox" checked={darkTheme} onChange={(e) => onDarkThemeChange(e.target.checked)} />
        </div>

        <div>
          <p className="text-xs font-semibold mb-2">Warna Liturgi</p>
          <div className="flex flex-wrap gap-1.5">
            {['AUTO', 'PUTIH', 'HIJAU', 'UNGU', 'MERAH', 'MERAH_MUDA'].map((code) => (
              <button
                key={code}
                type="button"
                onClick={() => onColorOverrideChange(code)}
                className="px-3 py-1.5 rounded-full text-xs font-semibold border cursor-pointer"
                style={{
                  backgroundColor: colorOverride === code ? accent : 'transparent',
                  borderColor: colorOverride === code ? accent : 'var(--border)',
                  color: colorOverride === code ? onAccent : 'var(--text)',
                }}
              >
                {code === 'AUTO' ? 'Otomatis' : LITURGICAL_PALETTES[code as keyof typeof LITURGICAL_PALETTES].labelId}
              </button>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
};

export type { Prayer, WorshipStep, MagisteriumDoc, Hymn, AppConfig };
