import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { deleteUser, onAuthStateChanged, signInWithPopup, signOut, type User } from 'firebase/auth';
import { auth, googleProvider, isFirebaseConfigured, isVerifiedAdmin } from './lib/firebase';
import { i18n } from './lib/i18n';
import { liturgicalInfoFor, liturgicalPaletteFor, todayLiturgicalInfo } from './lib/liturgy';
import {
  loadAllPublishedContent,
  loadFavorites,
  toggleFavoriteCloud,
} from './lib/repository';
import {
  SEED_ANNOUNCEMENTS,
  SEED_BOOKS,
  SEED_CONFIG,
  SEED_HYMNS,
  SEED_MAGISTERIUM,
  SEED_PRAYERS,
  SEED_READINGS,
  SEED_SAINTS,
  SEED_VERSES,
  SEED_WORSHIP_STEPS,
} from './lib/seed';
import {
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
  type MediaAsset,
  type Prayer,
  type Saint,
  type SheetCellBinding,
  type WorshipStep,
} from './lib/types';
import { Check, Cross, Heart, List, Palette, Sparkles, X } from 'lucide-react';
import {
  BetkIcon,
  EucharistIcon,
  LiturgyWordIcon,
  MadahBaktiIcon,
  PujiSyukurIcon,
  RosaryIcon,
} from './components/LiturgicalIcons';
import { FloatingFooter, SanctuarySidebar } from './components/Shell';
import { AdminPanel } from './components/AdminPanel';
import { ArtiWarnaLiturgiView } from './components/ArtiWarnaView';
import { ProfileView } from './components/ProfileView';
import {
  BerandaView,
  BibleView,
  KalenderView,
  PageHeader,
  PengaturanView,
  SimpleCollectionView,
} from './components/ReaderViews';

export function App() {
  const [route, setRoute] = useState<AppRoute>({ kind: 'beranda' });
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [language, setLanguage] = useState<AppLanguage>('id');
  const [latinIncludeIndonesian, setLatinIncludeIndonesian] = useState(false);
  const [profileNameOverride, setProfileNameOverride] = useState('');
  const [profilePhotoOverride, setProfilePhotoOverride] = useState('');
  const [showHymnDropdown, setShowHymnDropdown] = useState(false);
  const [showMagToc, setShowMagToc] = useState(false);
  const [darkTheme, setDarkTheme] = useState(true);
  const [colorOverride, setColorOverride] = useState('AUTO');
  const [previewAsReader, setPreviewAsReader] = useState(false);
  const [footerVisible, setFooterVisible] = useState(true);
  const [toast, setToast] = useState<string | null>(null);
  const [isSyncing, setIsSyncing] = useState(false);

  const [user, setUser] = useState<User | null>(null);
  const todayDay = useMemo(() => todayLiturgicalInfo(), []);
  const [selectedDay, setSelectedDay] = useState(() => todayLiturgicalInfo());

  const [books, setBooks] = useState<BibleBook[]>(SEED_BOOKS);
  const [verses, setVerses] = useState<BibleVerse[]>(SEED_VERSES);
  const [readings, setReadings] = useState<DailyReading[]>(SEED_READINGS);
  const [saints, setSaints] = useState<Saint[]>(SEED_SAINTS);
  const [prayers, setPrayers] = useState<Prayer[]>(SEED_PRAYERS);
  const [worshipSteps, setWorshipSteps] = useState<WorshipStep[]>(SEED_WORSHIP_STEPS);
  const [magisterium, setMagisterium] = useState<MagisteriumDoc[]>(SEED_MAGISTERIUM);
  const [hymns, setHymns] = useState<Hymn[]>(SEED_HYMNS);
  const [announcements, setAnnouncements] = useState<Announcement[]>(SEED_ANNOUNCEMENTS);
  const [appConfig, setAppConfig] = useState<AppConfig>(SEED_CONFIG);
  const [favorites, setFavorites] = useState<FavoriteItem[]>([]);
  const [mediaAssets, setMediaAssets] = useState<MediaAsset[]>([]);
  const [sheetCells, setSheetCells] = useState<SheetCellBinding[]>([]);

  const lastScrollY = useRef(0);

  const showToast = useCallback((msg: string) => {
    setToast(msg);
    window.setTimeout(() => {
      setToast((curr) => (curr === msg ? null : curr));
    }, 3600);
  }, []);

  // Scroll-aware floating footer: hide on scroll down, show on scroll up
  useEffect(() => {
    const onScroll = () => {
      const curr = window.scrollY;
      if (curr > lastScrollY.current + 12 && curr > 80) {
        setFooterVisible(false);
      } else if (curr < lastScrollY.current - 12) {
        setFooterVisible(true);
      }
      lastScrollY.current = curr;
    };
    window.addEventListener('scroll', onScroll, { passive: true });
    return () => window.removeEventListener('scroll', onScroll);
  }, []);

  const refreshCloud = useCallback(async () => {
    if (!isFirebaseConfigured || !auth?.currentUser) return;
    setIsSyncing(true);
    try {
      const data = await loadAllPublishedContent();
      if (data.books.length > 0) setBooks(data.books);
      if (data.verses.length > 0) setVerses(data.verses);
      if (data.readings.length > 0) setReadings(data.readings);
      if (data.saints.length > 0) setSaints(data.saints);
      if (data.prayers.length > 0) setPrayers(data.prayers);
      if (data.worshipSteps.length > 0) setWorshipSteps(data.worshipSteps);
      if (data.magisterium.length > 0) setMagisterium(data.magisterium);
      if (data.hymns.length > 0) setHymns(data.hymns);
      if (data.announcements.length > 0) setAnnouncements(data.announcements);
      if (data.appConfig) setAppConfig(data.appConfig);
      setMediaAssets(data.mediaAssets);
      setSheetCells(data.sheetCells);
      const favs = await loadFavorites(auth.currentUser.uid);
      setFavorites(favs);
    } catch {
      showToast('Gagal menyinkronkan beberapa data dari Firebase.');
    } finally {
      setIsSyncing(false);
    }
  }, [showToast]);

  useEffect(() => {
    if (!auth) return;
    return onAuthStateChanged(auth, (u) => {
      setUser(u);
      if (u) {
        refreshCloud();
      } else {
        setFavorites([]);
      }
    });
  }, [refreshCloud]);

  const isAdmin = isVerifiedAdmin(user?.email, user?.emailVerified);

  const todayReading = useMemo(
    () =>
      readings.find((r) => r.dateKey === todayDay.dateKey) ||
      readings.find((r) => r.dateKey === '2026-12-29') ||
      readings[0] ||
      null,
    [readings, todayDay.dateKey]
  );

  const todayOnlySaint = useMemo(
    () => saints.find((s) => s.month === todayDay.month && s.day === todayDay.day) || null,
    [saints, todayDay.month, todayDay.day]
  );

  const dailyVerse = useMemo(
    () => verses.find((v) => v.id === 'JHN_1_1') || verses[0] || null,
    [verses]
  );

  const mediaByKey = useMemo(() => {
    const map: Record<string, string> = {};
    for (const m of mediaAssets) {
      if (m.photoUrl) map[m.targetKey] = m.photoUrl;
    }
    return map;
  }, [mediaAssets]);

  const cellsByKey = useMemo(() => {
    const map: Record<string, string> = {};
    for (const c of sheetCells) {
      if (c.resolvedValue) map[c.targetKey] = c.resolvedValue;
    }
    return map;
  }, [sheetCells]);

  const activeReading = useMemo(
    () => readings.find((r) => r.dateKey === selectedDay.dateKey) || null,
    [readings, selectedDay.dateKey]
  );

  const useSelectedTheme = route.kind === 'kalender';
  const themeDay = useSelectedTheme ? selectedDay : todayDay;
  const themeReading = useSelectedTheme ? activeReading : todayReading;

  const effectiveColor =
    colorOverride !== 'AUTO'
      ? colorOverride
      : cellsByKey['liturgy.color']
        ? cellsByKey['liturgy.color'].toUpperCase()
        : themeReading?.dateKey === themeDay.dateKey
          ? themeReading.color
          : themeDay.colorCode;

  const palette = useMemo(() => liturgicalPaletteFor(effectiveColor), [effectiveColor]);
  const accent = darkTheme ? palette.accentOnDark : palette.accentOnLight;
  const favoriteIds = useMemo(() => new Set(favorites.map((f) => f.id)), [favorites]);

  const handleSignIn = async () => {
    if (!auth || !googleProvider) {
      showToast('Tambahkan env Firebase Web di Vercel terlebih dahulu.');
      return;
    }
    try {
      await signInWithPopup(auth, googleProvider);
      showToast('Berhasil masuk dengan akun Google!');
    } catch {
      showToast('Login dibatalkan atau domain belum didaftarkan di Firebase Auth.');
    }
  };

  const handleSignOut = async () => {
    if (!auth) return;
    await signOut(auth);
    setProfileNameOverride('');
    setProfilePhotoOverride('');
    showToast('Keluar dari akun Google.');
  };

  const handleDeleteAccount = async () => {
    if (auth?.currentUser) {
      try {
        await deleteUser(auth.currentUser);
        setProfileNameOverride('');
        setProfilePhotoOverride('');
        setRoute({ kind: 'beranda' });
        showToast('Akun berhasil dihapus.');
      } catch {
        showToast('Demi keamanan, silakan masuk ulang dengan Google sebelum menghapus akun.');
      }
    } else {
      setProfileNameOverride('');
      setProfilePhotoOverride('');
      setRoute({ kind: 'beranda' });
      showToast('Data profil lokal telah dibersihkan.');
    }
  };

  const activeProfileName = profileNameOverride || user?.displayName || 'Sahabat Beriman';
  const activeProfileEmail = user?.email || '';
  const activeProfilePhoto = profilePhotoOverride || user?.photoURL || '';
  const showIdSub = language === 'la' && latinIncludeIndonesian;

  const handleToggleFavorite = async (
    type: FavoriteItem['targetType'],
    id: string,
    citation: string,
    snippet: string
  ) => {
    if (!user) {
      showToast('Masuk dengan Google di Pengaturan untuk menyimpan favorit.');
      return;
    }
    const key = `${type}_${id}`.replace(/[^a-zA-Z0-9_-]/g, '_').slice(0, 120);
    const saved = favoriteIds.has(key);
    try {
      const added = await toggleFavoriteCloud(user.uid, type, id, citation, snippet, saved);
      setFavorites(await loadFavorites(user.uid));
      showToast(added ? 'Disimpan ke Favorit!' : 'Dihapus dari Favorit.');
    } catch {
      showToast('Gagal menyimpan favorit.');
    }
  };

  const navigate = (r: AppRoute) => {
    setRoute(r);
    setFooterVisible(true);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  return (
    <div
      className={`min-h-screen flex ${darkTheme ? '' : 'theme-light'}`}
      style={{ backgroundColor: 'var(--bg)', color: 'var(--text)' }}
    >
      <SanctuarySidebar
        open={drawerOpen}
        onClose={() => setDrawerOpen(false)}
        route={route}
        onNavigate={navigate}
        palette={palette}
        liturgicalDay={todayDay}
        language={language}
        latinIncludeIndonesian={latinIncludeIndonesian}
        darkTheme={darkTheme}
        onToggleDarkTheme={setDarkTheme}
        profileName={activeProfileName}
        profileEmail={activeProfileEmail}
        profilePhoto={activeProfilePhoto}
        isAdmin={isAdmin}
        previewAsReader={previewAsReader}
      />

      <main className="flex-1 min-w-0 px-4 sm:px-6 lg:px-10 pt-5 pb-32">
        <div className="max-w-3xl mx-auto">
          {!isFirebaseConfigured && (
            <div
              className="mb-4 rounded-2xl border px-4 py-3 text-xs leading-relaxed"
              style={{
                borderColor: `${accent}55`,
                backgroundColor: `${accent}14`,
                color: 'var(--text)',
              }}
            >
              <strong>Mode Pratinjau:</strong> Hubungkan ke Vercel dengan mengisi{' '}
              <code>VITE_FIREBASE_API_KEY</code> dan <code>VITE_FIREBASE_APP_ID</code> dari Firebase
              Console (project <code>gen-lang-client-0038897267</code>) agar sinkronisasi live &amp;
              Admin Studio aktif.
            </div>
          )}

          {route.kind === 'beranda' && (
            <BerandaView
              liturgicalDay={todayDay}
              palette={palette}
              darkTheme={darkTheme}
              language={language}
              latinIncludeIndonesian={latinIncludeIndonesian}
              onLanguageChange={setLanguage}
              onToggleLatinIndonesian={setLatinIncludeIndonesian}
              reading={todayReading}
              saint={todayOnlySaint}
              dailyVerse={dailyVerse}
              announcements={announcements}
              favoriteIds={favoriteIds}
              mediaByKey={mediaByKey}
              cellsByKey={cellsByKey}
              userName={activeProfileName}
              userPhoto={activeProfilePhoto || null}
              onOpenMenu={() => setDrawerOpen(true)}
              onNavigate={navigate}
              onToggleFavorite={handleToggleFavorite}
              onToast={showToast}
            />
          )}

          {route.kind === 'alkitab' && (
            <BibleView
              books={books}
              verses={verses}
              initialTestament={route.testament}
              language={language}
              latinIncludeIndonesian={latinIncludeIndonesian}
              onLanguageChange={setLanguage}
              palette={palette}
              darkTheme={darkTheme}
              favoriteIds={favoriteIds}
              onToggleFavorite={handleToggleFavorite}
              onOpenMenu={() => setDrawerOpen(true)}
              onToast={showToast}
            />
          )}

          {route.kind === 'perayaan' && (
            <div className="space-y-4">
              <PageHeader
                title={i18n.navWorship(language)}
                latinSubTitle={showIdSub ? 'Ibadah' : undefined}
                onOpenMenu={() => setDrawerOpen(true)}
                accent={accent}
              />
              <div className="grid sm:grid-cols-2 gap-3">
                {[
                  { title: 'Warna Liturgi', sub: 'Makna warna, Siklus A–B–C / I–II, Daftar Santo/Santa 1 Jan–31 Des', icon: <Palette size={20} />, r: { kind: 'arti-warna' as const } },
                  { title: 'Kumpulan Doa', sub: 'Angelus, Regina Caeli & Doa Harian', icon: <Heart size={20} />, r: { kind: 'doa' as const, filter: 'KUMPULAN_DOA' as const, title: 'Kumpulan Doa' } },
                  { title: 'Doa Rosario', sub: 'Peristiwa Gembira, Sedih, Mulia, Terang', icon: <RosaryIcon size={20} />, r: { kind: 'doa' as const, filter: 'ROSARY' as const, title: 'Doa Rosario' } },
                  { title: 'Doa Novena', sub: 'Devosi 9 Hari', icon: <Sparkles size={20} />, r: { kind: 'doa' as const, filter: 'NOVENA' as const, title: 'Doa Novena' } },
                  { title: 'Tata Perayaan Ekaristi', sub: 'Panduan Perayaan Ekaristi', icon: <EucharistIcon size={20} />, r: { kind: 'ibadat' as const, guideType: 'EUKARISTI' as const, title: 'Tata Perayaan Ekaristi' } },
                  { title: 'Tata Perayaan Liturgi Sabda', sub: 'Ibadah Tanpa Imam', icon: <LiturgyWordIcon size={20} />, r: { kind: 'ibadat' as const, guideType: 'LITURGI_SABDA' as const, title: 'Tata Perayaan Liturgi Sabda' } },
                  { title: 'Teks Misa', sub: '4 Bahasa (ID · BT · EN · LA)', icon: <Cross size={20} />, r: { kind: 'ibadat' as const, guideType: 'TEKS_MISA' as const, title: 'Teks Misa' } },
                ].map((card) => (
                  <button
                    key={card.title}
                    type="button"
                    onClick={() => navigate(card.r)}
                    className="rounded-2xl border p-5 text-left hover:opacity-90 cursor-pointer flex items-start gap-3.5"
                    style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
                  >
                    <span className="shrink-0 mt-0.5" style={{ color: accent }}>{card.icon}</span>
                    <span className="min-w-0">
                      <span className="block font-display font-bold text-lg leading-snug">{card.title}</span>
                      <span className="block text-xs mt-1 leading-relaxed" style={{ color: 'var(--text-muted)' }}>
                        {card.sub}
                      </span>
                    </span>
                  </button>
                ))}
              </div>
              <h2 className="font-display font-bold text-lg pt-2" style={{ color: accent }}>
                Buku Lagu Liturgi
              </h2>
              <div className="grid sm:grid-cols-3 gap-3">
                {[
                  { title: 'Puji Syukur', sub: 'Nyanyian liturgi Puji Syukur', icon: <PujiSyukurIcon size={20} />, r: { kind: 'lagu' as const, book: 'PUJI_SYUKUR' as const } },
                  { title: 'Madah Bakti', sub: 'Nyanyian liturgi Madah Bakti', icon: <MadahBaktiIcon size={20} />, r: { kind: 'lagu' as const, book: 'MADAH_BAKTI' as const } },
                  { title: 'Buku Ende dohot Tangiang Katolik (BETK)', sub: 'Nyanyian & doa Hata Batak Toba', icon: <BetkIcon size={20} />, r: { kind: 'lagu' as const, book: 'BETK' as const } },
                ].map((card) => (
                  <button
                    key={card.title}
                    type="button"
                    onClick={() => navigate(card.r)}
                    className="rounded-2xl border p-5 text-left hover:opacity-90 cursor-pointer flex items-start gap-3"
                    style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
                  >
                    <span className="shrink-0 mt-0.5" style={{ color: accent }}>{card.icon}</span>
                    <span className="min-w-0">
                      <span className="block font-display font-bold text-base leading-snug">{card.title}</span>
                      <span className="block text-xs mt-1 leading-relaxed" style={{ color: 'var(--text-muted)' }}>
                        {card.sub}
                      </span>
                    </span>
                  </button>
                ))}
              </div>
            </div>
          )}

          {route.kind === 'arti-warna' && (
            <ArtiWarnaLiturgiView
              saints={saints}
              language={language}
              latinIncludeIndonesian={latinIncludeIndonesian}
              palette={palette}
              darkTheme={darkTheme}
              onOpenMenu={() => setDrawerOpen(true)}
            />
          )}

          {route.kind === 'kalender' && (
            <KalenderView
              selectedDay={selectedDay}
              readings={readings}
              saints={saints}
              mediaByKey={mediaByKey}
              cellsByKey={cellsByKey}
              language={language}
              onSelectDate={(y, m, d) => setSelectedDay(liturgicalInfoFor(y, m, d))}
              palette={palette}
              darkTheme={darkTheme}
              onOpenMenu={() => setDrawerOpen(true)}
              onToast={showToast}
            />
          )}

          {route.kind === 'doa' && (
            <SimpleCollectionView
              title={
                route.filter === 'ROSARY'
                  ? i18n.rosaryTitle(language)
                  : route.filter === 'NOVENA'
                    ? i18n.novenaTitle(language)
                    : i18n.prayersTitle(language)
              }
              latinSubTitle={showIdSub ? route.title : undefined}
              palette={palette}
              darkTheme={darkTheme}
              onOpenMenu={() => setDrawerOpen(true)}
              items={prayers
                .filter((p) =>
                  route.filter === 'KUMPULAN_DOA'
                    ? ['KUMPULAN_DOA', 'ANGELUS', 'REGINA_CAELI'].includes(p.prayerType)
                    : p.prayerType === route.filter
                )
                .map((p) => ({
                  id: p.id,
                  badge: p.timeHint || p.prayerType,
                  title: pickLocalized(language, p.titleBt, p.titleId, p.titleEn, p.titleLa),
                  body: pickLocalized(language, p.bodyBt, p.bodyId, p.bodyEn, p.bodyLa),
                  photoUrl: mediaByKey[`prayer:${p.id}`],
                }))}
            />
          )}

          {route.kind === 'ibadat' && (
            <SimpleCollectionView
              title={
                route.guideType === 'EUKARISTI'
                  ? i18n.eucharistTitle(language)
                  : route.guideType === 'LITURGI_SABDA'
                    ? i18n.liturgyWordTitle(language)
                    : i18n.massTextsTitle(language)
              }
              latinSubTitle={showIdSub ? route.title : undefined}
              palette={palette}
              darkTheme={darkTheme}
              onOpenMenu={() => setDrawerOpen(true)}
              items={worshipSteps
                .filter((s) => s.guideType === route.guideType)
                .map((s) => ({
                  id: s.id,
                  badge: `${s.part} · ${s.posture}`,
                  title: pickLocalized(language, s.titleBt, s.titleId, s.titleEn, s.titleLa),
                  body: pickLocalized(language, s.bodyBt, s.bodyId, s.bodyEn, s.bodyLa),
                  photoUrl: mediaByKey[`worship:${s.id}`],
                }))}
            />
          )}

          {route.kind === 'magisterium' && (() => {
            const catKey =
              route.category ||
              (route.munus === 'REGENDI'
                ? 'COCL_KHK'
                : route.munus === 'SANCTIFICANDI'
                  ? 'DOKUMEN_LITURGI'
                  : 'KATEKISMUS');
            const matchesCat = (docCat: string, k: string) => {
              const c = docCat.toUpperCase();
              switch (k.toUpperCase()) {
                case 'DOCTRINE':
                  return c === 'DOCTRINE';
                case 'DOGMA':
                  return c === 'DOGMA';
                case 'KATEKISMUS':
                case 'CCC':
                case 'KOMPENDIUM':
                  return ['CCC', 'KOMPENDIUM', 'KATEKISMUS'].includes(c);
                case 'COCL_KHK':
                case 'HUKUM_KANONIK':
                  return ['COCL_KHK', 'HUKUM_KANONIK', 'CANON_LAW', 'KHK'].includes(c);
                case 'LITURGI':
                  return c === 'LITURGI';
                case 'DOKUMEN_LITURGI':
                case 'LITURGY_NORM':
                  return ['LITURGY_NORM', 'DOKUMEN_LITURGI'].includes(c);
                default:
                  return true;
              }
            };
            return (
              <>
                <SimpleCollectionView
                  title={i18n.magisteriumCategoryTitle(catKey, language)}
                  latinSubTitle={showIdSub ? i18n.magisteriumCategoryTitleId(catKey) : undefined}
                  palette={palette}
                  darkTheme={darkTheme}
                  onOpenMenu={() => setDrawerOpen(true)}
                  right={
                    <button
                      type="button"
                      onClick={() => setShowMagToc(true)}
                      aria-label="Daftar Isi"
                      className="p-2.5 rounded-xl border cursor-pointer"
                      style={{ borderColor: 'var(--border)', backgroundColor: 'var(--surface)', color: accent }}
                    >
                      <List size={18} />
                    </button>
                  }
                  items={magisterium
                    .filter((m) => matchesCat(m.category, catKey))
                    .map((m) => ({
                      id: m.id,
                      badge: `${m.docCode} ${m.numberLabel} · ${m.category}`,
                      title: pickLocalized(language, m.titleBt, m.titleId, m.titleEn, m.titleLa),
                      body: pickLocalized(language, m.bodyBt, m.bodyId, m.bodyEn, m.bodyLa),
                      footer: m.section,
                      photoUrl: mediaByKey[`mag:${m.id}`],
                    }))}
                />
                {showMagToc && (
                  <div
                    className="fixed inset-0 z-50 bg-black/70 backdrop-blur-xs flex items-center justify-center p-4"
                    onClick={() => setShowMagToc(false)}
                  >
                    <div
                      className="w-full max-w-md max-h-[76vh] rounded-3xl border flex flex-col overflow-hidden shadow-2xl"
                      style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
                      onClick={(e) => e.stopPropagation()}
                    >
                      <div className="flex items-center justify-between px-5 py-3 border-b" style={{ borderColor: 'var(--border)' }}>
                        <h3 className="font-display font-bold text-xl" style={{ color: accent }}>Daftar Isi</h3>
                        <button type="button" onClick={() => setShowMagToc(false)} className="p-1.5 cursor-pointer">
                          <X size={18} />
                        </button>
                      </div>
                      <div className="flex-1 overflow-y-auto p-4 space-y-3">
                        {(
                          [
                            ['Munus Docendi', 'DOCENDI', ['DOCTRINE', 'DOGMA', 'KATEKISMUS']],
                            ['Munus Regendi', 'REGENDI', ['COCL_KHK']],
                            ['Munus Sanctificandi', 'SANCTIFICANDI', ['LITURGI', 'DOKUMEN_LITURGI']],
                          ] as const
                        ).map(([groupTitle, munusKey, cats]) => (
                          <div key={groupTitle} className="space-y-1.5">
                            <p className="text-xs font-bold px-1" style={{ color: 'var(--text-muted)' }}>
                              {groupTitle}
                            </p>
                            {cats.map((ck) => {
                              const active = catKey.toUpperCase() === ck;
                              const cnt = magisterium.filter((m) => matchesCat(m.category, ck)).length;
                              return (
                                <button
                                  key={ck}
                                  type="button"
                                  onClick={() => {
                                    navigate({ kind: 'magisterium', munus: munusKey, category: ck });
                                    setShowMagToc(false);
                                  }}
                                  className="w-full rounded-xl border px-3.5 py-2.5 text-left flex items-center justify-between cursor-pointer"
                                  style={{
                                    backgroundColor: active ? `${accent}18` : 'var(--bg)',
                                    borderColor: active ? accent : 'var(--border)',
                                    color: active ? accent : 'var(--text)',
                                  }}
                                >
                                  <span className="font-display font-semibold text-sm">
                                    {i18n.magisteriumCategoryTitle(ck, language)}
                                  </span>
                                  <span className="text-[11px]" style={{ color: 'var(--text-muted)' }}>
                                    {cnt} dok
                                  </span>
                                </button>
                              );
                            })}
                          </div>
                        ))}
                      </div>
                    </div>
                  </div>
                )}
              </>
            );
          })()}

          {route.kind === 'lagu' && (() => {
            const activeBook = route.book || 'PUJI_SYUKUR';
            const bookTitle =
              activeBook === 'BETK' ? 'BETK' : activeBook === 'MADAH_BAKTI' ? 'Madah Bakti' : 'Puji Syukur';
            const options: { code: 'PUJI_SYUKUR' | 'MADAH_BAKTI' | 'BETK'; label: string; icon: React.ReactNode }[] = [
              { code: 'PUJI_SYUKUR', label: 'Puji Syukur', icon: <PujiSyukurIcon size={17} /> },
              { code: 'MADAH_BAKTI', label: 'Madah Bakti', icon: <MadahBaktiIcon size={17} /> },
              { code: 'BETK', label: 'BETK (Batak Toba)', icon: <BetkIcon size={17} /> },
            ];
            return (
              <SimpleCollectionView
                title={bookTitle}
                bannerUrl={mediaByKey[`book:${activeBook}`]}
                palette={palette}
                darkTheme={darkTheme}
                onOpenMenu={() => setDrawerOpen(true)}
                right={
                  <div className="relative">
                    <button
                      type="button"
                      onClick={() => setShowHymnDropdown((v) => !v)}
                      aria-label="Pilih Buku Lagu"
                      className="p-2.5 rounded-xl border cursor-pointer"
                      style={{ borderColor: 'var(--border)', backgroundColor: 'var(--surface)', color: accent }}
                    >
                      <List size={18} />
                    </button>
                    {showHymnDropdown && (
                      <div
                        className="absolute right-0 top-12 z-40 w-56 rounded-2xl border p-1.5 shadow-2xl space-y-0.5"
                        style={{ backgroundColor: 'var(--surface)', borderColor: 'var(--border)' }}
                      >
                        {options.map((opt) => {
                          const selected = activeBook === opt.code;
                          return (
                            <button
                              key={opt.code}
                              type="button"
                              onClick={() => {
                                navigate({ kind: 'lagu', book: opt.code });
                                setShowHymnDropdown(false);
                              }}
                              className="w-full flex items-center justify-between gap-2 px-3 py-2.5 rounded-xl text-xs cursor-pointer hover:opacity-90"
                              style={{
                                backgroundColor: selected ? `${accent}18` : 'transparent',
                                color: selected ? accent : 'var(--text)',
                                fontWeight: selected ? 700 : 500,
                              }}
                            >
                              <span className="inline-flex items-center gap-2.5">
                                {opt.icon}
                                <span>{opt.label}</span>
                              </span>
                              {selected && <Check size={14} />}
                            </button>
                          );
                        })}
                      </div>
                    )}
                  </div>
                }
                items={hymns
                  .filter((h) => h.book === activeBook)
                  .map((h) => ({
                    id: h.id,
                    badge: `No. ${h.number} · ${h.category}`,
                    title: h.title,
                    body: `${h.refrain ? `Refren: ${h.refrain}\n\n` : ''}${h.verses}`,
                    footer: h.notes,
                    photoUrl: mediaByKey[`hymn:${h.id}`],
                  }))}
              />
            );
          })()}

          {route.kind === 'pengumuman' && (
            <SimpleCollectionView
              title={i18n.headingAnnouncements(language)}
              latinSubTitle={showIdSub ? 'Pengumuman' : undefined}
              palette={palette}
              darkTheme={darkTheme}
              onOpenMenu={() => setDrawerOpen(true)}
              items={announcements.map((a) => ({
                id: a.id,
                badge: `${a.category} · ${a.dateLabel}${a.pinned ? ' · Disematkan' : ''}`,
                title: a.title,
                body: a.body,
                photoUrl: mediaByKey[`ann:${a.id}`],
              }))}
            />
          )}

          {route.kind === 'profile' && (
            <ProfileView
              language={language}
              latinIncludeIndonesian={latinIncludeIndonesian}
              displayName={activeProfileName}
              email={activeProfileEmail}
              photoUrl={activeProfilePhoto}
              isGoogleSignedIn={Boolean(user)}
              palette={palette}
              darkTheme={darkTheme}
              onOpenMenu={() => setDrawerOpen(true)}
              onSaveProfile={(name, photo) => {
                setProfileNameOverride(name);
                setProfilePhotoOverride(photo);
              }}
              onSignOut={handleSignOut}
              onDeleteAccount={handleDeleteAccount}
              onToast={showToast}
            />
          )}

          {route.kind === 'pengaturan' && (
            <PengaturanView
              darkTheme={darkTheme}
              onDarkThemeChange={setDarkTheme}
              colorOverride={colorOverride}
              onColorOverrideChange={setColorOverride}
              isSignedIn={Boolean(user)}
              userEmail={user?.email || null}
              isAdmin={isAdmin}
              previewAsReader={previewAsReader}
              onPreviewAsReaderChange={setPreviewAsReader}
              isFirebaseConfigured={isFirebaseConfigured}
              isSyncing={isSyncing}
              onSync={refreshCloud}
              onSignIn={handleSignIn}
              onSignOut={handleSignOut}
              onNavigate={navigate}
              palette={palette}
              onOpenMenu={() => setDrawerOpen(true)}
            />
          )}

          {route.kind === 'pengembang' && (
            <SimpleCollectionView
              title={appConfig.developerTitle}
              subtitle="Profil & Misi Pelayanan"
              palette={palette}
              darkTheme={darkTheme}
              onOpenMenu={() => setDrawerOpen(true)}
              items={[
                {
                  id: 'dev',
                  title: 'Tentang Aplikasi',
                  body: appConfig.developerBody,
                  footer: appConfig.contactInfo,
                },
              ]}
            />
          )}

          {route.kind === 'persembahan' && (
            <SimpleCollectionView
              title={appConfig.offeringTitle}
              subtitle="Dukungan Sukarela Pelayanan"
              palette={palette}
              darkTheme={darkTheme}
              onOpenMenu={() => setDrawerOpen(true)}
              items={[
                {
                  id: 'offer',
                  title: 'Dukung Pelayanan Kami',
                  body: appConfig.offeringBody,
                  footer: appConfig.offeringDetails,
                },
              ]}
            />
          )}

          {route.kind === 'admin' && (
            <div className="space-y-4">
              <PageHeader
                title="Admin Studio"
                subtitle="Sinkron Live dengan Aplikasi Android"
                onOpenMenu={() => setDrawerOpen(true)}
                accent={accent}
              />
              <AdminPanel
                isAdmin={isAdmin}
                isConfigured={isFirebaseConfigured}
                palette={palette}
                darkTheme={darkTheme}
                announcements={announcements}
                appConfig={appConfig}
                mediaAssets={mediaAssets}
                sheetCells={sheetCells}
                onRefreshCloud={refreshCloud}
                onToast={showToast}
              />
            </div>
          )}
        </div>
      </main>

      <FloatingFooter
        visible={footerVisible}
        route={route}
        language={language}
        onNavigate={navigate}
        palette={palette}
        darkTheme={darkTheme}
      />

      {toast && (
        <div
          className="fixed top-5 left-1/2 -translate-x-1/2 z-50 px-4 py-2.5 rounded-full border shadow-xl text-xs font-semibold backdrop-blur-md max-w-[90vw] text-center"
          style={{
            backgroundColor: 'var(--surface-elevated)',
            borderColor: accent,
            color: 'var(--text)',
          }}
        >
          {toast}
        </div>
      )}
    </div>
  );
}

export default App;
