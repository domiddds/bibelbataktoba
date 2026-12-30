import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { onAuthStateChanged, signInWithPopup, signOut, type User } from 'firebase/auth';
import { auth, googleProvider, isFirebaseConfigured, isVerifiedAdmin } from './lib/firebase';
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
import { Cross, Heart, Palette, Sparkles } from 'lucide-react';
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
import {
  BerandaView,
  BibleView,
  KalenderView,
  LanguagePills,
  PageHeader,
  PengaturanView,
  SimpleCollectionView,
} from './components/ReaderViews';

export function App() {
  const [route, setRoute] = useState<AppRoute>({ kind: 'beranda' });
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [language, setLanguage] = useState<AppLanguage>('id');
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
    showToast('Keluar dari akun Google.');
  };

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
        darkTheme={darkTheme}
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
              onLanguageChange={setLanguage}
              reading={todayReading}
              saint={todayOnlySaint}
              dailyVerse={dailyVerse}
              announcements={announcements}
              favoriteIds={favoriteIds}
              mediaByKey={mediaByKey}
              cellsByKey={cellsByKey}
              userName={user?.displayName || 'Sahabat Beriman'}
              userPhoto={user?.photoURL || null}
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
              <PageHeader title="Ibadah" subtitle="Warna Liturgi, Doa, Teks Misa & Buku Lagu" onOpenMenu={() => setDrawerOpen(true)} accent={accent} />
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
              title={route.title}
              subtitle="Doa Katolik Multibahasa"
              palette={palette}
              darkTheme={darkTheme}
              onOpenMenu={() => setDrawerOpen(true)}
              extra={<LanguagePills language={language} onChange={setLanguage} palette={palette} darkTheme={darkTheme} />}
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
              title={route.title}
              subtitle="Panduan Liturgi"
              palette={palette}
              darkTheme={darkTheme}
              onOpenMenu={() => setDrawerOpen(true)}
              extra={<LanguagePills language={language} onChange={setLanguage} palette={palette} darkTheme={darkTheme} />}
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

          {route.kind === 'magisterium' && (
            <SimpleCollectionView
              title="Magisterium Gereja Katolik"
              subtitle={route.munus ? `Munus ${route.munus}` : 'Docendi · Regendi · Sanctificandi'}
              palette={palette}
              darkTheme={darkTheme}
              onOpenMenu={() => setDrawerOpen(true)}
              extra={<LanguagePills language={language} onChange={setLanguage} palette={palette} darkTheme={darkTheme} />}
              items={magisterium
                .filter((m) => !route.munus || m.munus === route.munus)
                .map((m) => ({
                  id: m.id,
                  badge: `${m.docCode} ${m.numberLabel} · ${m.category}`,
                  title: pickLocalized(language, m.titleBt, m.titleId, m.titleEn, m.titleLa),
                  body: pickLocalized(language, m.bodyBt, m.bodyId, m.bodyEn, m.bodyLa),
                  footer: m.section,
                  photoUrl: mediaByKey[`mag:${m.id}`],
                }))}
            />
          )}

          {route.kind === 'lagu' && (
            <SimpleCollectionView
              title={
                route.book === 'BETK'
                  ? 'BETK'
                  : route.book === 'MADAH_BAKTI'
                    ? 'Madah Bakti'
                    : 'Puji Syukur'
              }
              subtitle="Buku Lagu Liturgi"
              bannerUrl={mediaByKey[`book:${route.book || 'PUJI_SYUKUR'}`]}
              palette={palette}
              darkTheme={darkTheme}
              onOpenMenu={() => setDrawerOpen(true)}
              items={hymns
                .filter((h) => !route.book || h.book === route.book)
                .map((h) => ({
                  id: h.id,
                  badge: `No. ${h.number} · ${h.category}`,
                  title: h.title,
                  body: `${h.refrain ? `Refren: ${h.refrain}\n\n` : ''}${h.verses}`,
                  footer: h.notes,
                  photoUrl: mediaByKey[`hymn:${h.id}`],
                }))}
            />
          )}

          {route.kind === 'pengumuman' && (
            <SimpleCollectionView
              title="Pengumuman"
              subtitle="Warta & Pembaruan"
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
