package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.ReadingTtsController
import com.example.auth.safeFirebaseAuth
import com.example.auth.safeFirebaseUser
import com.example.auth.signOutGoogle
import com.example.data.ContentRepository
import com.example.data.LiturgicalCalendarEngine
import com.example.data.PreferencesRepository
import com.example.data.local.StarterSeedData
import com.example.ui.AppRoute
import com.example.ui.FooterTab
import com.example.ui.MainViewModel
import com.example.ui.components.FloatingSanctuaryFooter
import com.example.ui.components.SanctuaryDrawerSheet
import com.example.ui.screens.*
import com.example.ui.theme.BibelKatolikTheme
import com.example.ui.theme.liturgicalPaletteFor
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BibelKatolikRoot()
        }
    }
}

@Composable
private fun BibelKatolikRoot() {
    val context = LocalContext.current
    val firebaseAuth = remember(context) { safeFirebaseAuth(context) }
    var currentUser by remember { mutableStateOf(firebaseAuth?.currentUser) }
    var adminPreviewActive by remember { mutableStateOf(false) }
    DisposableEffect(firebaseAuth) {
        if (firebaseAuth == null) {
            onDispose { }
        } else {
            val listener = FirebaseAuth.AuthStateListener { auth ->
                currentUser = auth.currentUser
                if (auth.currentUser != null) adminPreviewActive = false
            }
            firebaseAuth.addAuthStateListener(listener)
            onDispose { firebaseAuth.removeAuthStateListener(listener) }
        }
    }

    val todayInfo = remember { LiturgicalCalendarEngine.todayInfo() }
    val defaultPalette = remember(todayInfo.colorCode) { liturgicalPaletteFor(todayInfo.colorCode) }

    if (currentUser == null && !adminPreviewActive) {
        BibelKatolikTheme(darkTheme = true, liturgicalPalette = defaultPalette) {
            AuthScreen(
                liturgicalDay = todayInfo,
                onAuthSuccess = {
                    adminPreviewActive = false
                    currentUser = firebaseAuth?.currentUser
                },
                onAdminPreviewSuccess = { adminPreviewActive = true }
            )
        }
    } else {
        val uid = currentUser?.uid ?: "admin_preview_local"
        val isPreviewSession = currentUser == null && adminPreviewActive
        key(uid) {
            val vm: MainViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val appCtx = context.applicationContext
                        MainViewModel(
                            appContext = appCtx,
                            repository = ContentRepository(appCtx),
                            prefsRepo = PreferencesRepository(appCtx),
                            ttsController = ReadingTtsController(appCtx),
                            isPreviewAdmin = isPreviewSession
                        )
                    }
                }
            )
            AuthenticatedAppShell(
                viewModel = vm,
                onSignedOut = {
                    adminPreviewActive = false
                    currentUser = null
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    viewModel: MainViewModel,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val selectedDay by viewModel.selectedDate.collectAsStateWithLifecycle()
    val allReadings by viewModel.allReadings.collectAsStateWithLifecycle()
    val saints by viewModel.saints.collectAsStateWithLifecycle()
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val appConfig by viewModel.appConfig.collectAsStateWithLifecycle()
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val mediaByKey by viewModel.mediaByKey.collectAsStateWithLifecycle()
    val cellsByKey by viewModel.cellsByKey.collectAsStateWithLifecycle()

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearToast()
        }
    }

    val todayInfo = remember { LiturgicalCalendarEngine.todayInfo() }
    val todayReading = remember(allReadings, todayInfo.dateKey) {
        allReadings.firstOrNull { it.dateKey == todayInfo.dateKey }
            ?: allReadings.firstOrNull { it.dateKey == "2026-12-29" }
            ?: allReadings.firstOrNull()
    }
    val todayOnlySaint = remember(saints, todayInfo.month, todayInfo.day) {
        saints.firstOrNull { it.month == todayInfo.month && it.day == todayInfo.day }
    }
    val activeReading = remember(allReadings, selectedDay.dateKey) {
        allReadings.firstOrNull { it.dateKey == selectedDay.dateKey }
            ?: allReadings.firstOrNull { it.dateKey == "2026-12-29" }
            ?: allReadings.firstOrNull()
    }
    val dailyVerse = remember { StarterSeedData.bibleVerses.firstOrNull { it.id == "JHN_1_1" } }
    val favoriteIds = remember(favorites) { favorites.map { it.id }.toSet() }

    var currentRoute by remember { mutableStateOf<AppRoute>(AppRoute.Beranda) }
    var footerVisible by remember { mutableStateOf(true) }

    val sheetColorOverride = cellsByKey["liturgy.color"]?.uppercase()?.trim().orEmpty()
    val useSelectedDayTheme = currentRoute is AppRoute.KalenderLiturgi
    val themeDay = if (useSelectedDayTheme) selectedDay else todayInfo
    val themeReading = if (useSelectedDayTheme) activeReading else todayReading
    val effectiveColorCode = when {
        prefs.liturgicalColorOverride != "AUTO" -> prefs.liturgicalColorOverride
        sheetColorOverride in listOf("PUTIH", "HIJAU", "UNGU", "MERAH", "MERAH_MUDA") -> sheetColorOverride
        themeReading != null && themeDay.dateKey == themeReading.dateKey -> themeReading.color
        else -> themeDay.colorCode
    }
    val liturgicalPalette = remember(effectiveColorCode) { liturgicalPaletteFor(effectiveColorCode) }

    // Scroll-aware floating footer: disappears on scroll down, reappears on scroll up
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -10f && footerVisible) {
                    footerVisible = false
                } else if (available.y > 10f && !footerVisible) {
                    footerVisible = true
                }
                return Offset.Zero
            }
        }
    }

    val activeFooterTab = when (currentRoute) {
        is AppRoute.Beranda -> FooterTab.BERANDA
        is AppRoute.Alkitab -> FooterTab.ALKITAB
        is AppRoute.KalenderLiturgi -> FooterTab.KALENDER_LITURGI
        is AppRoute.PerayaanIbadah -> FooterTab.PERAYAAN_IBADAH
        else -> null
    }

    fun navigateTo(route: AppRoute) {
        currentRoute = route
        footerVisible = true
        scope.launch { drawerState.close() }
    }

    // Return to Beranda from secondary routes on system back
    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }
    BackHandler(enabled = !drawerState.isOpen && currentRoute !is AppRoute.Beranda) {
        currentRoute = AppRoute.Beranda
        footerVisible = true
    }

    val fbUser = safeFirebaseUser(context)
    val activeProfileName = prefs.profileDisplayNameOverride.ifBlank {
        fbUser?.displayName.orEmpty()
    }.ifBlank { "Sahabat Beriman" }
    val activeProfileEmail = prefs.profileEmailOverride.ifBlank {
        fbUser?.email.orEmpty()
    }
    val activeProfilePhoto = prefs.profilePhotoUriOverride.ifBlank {
        fbUser?.photoUrl?.toString().orEmpty()
    }

    val showFooter = footerVisible && currentRoute !is AppRoute.Pengaturan

    BibelKatolikTheme(darkTheme = prefs.darkTheme, liturgicalPalette = liturgicalPalette) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                SanctuaryDrawerSheet(
                    currentRoute = currentRoute,
                    liturgicalDay = todayInfo,
                    language = prefs.language,
                    latinIncludeIndonesian = prefs.latinIncludeIndonesian,
                    darkTheme = prefs.darkTheme,
                    profileName = activeProfileName,
                    profileEmail = activeProfileEmail,
                    profilePhotoUrl = activeProfilePhoto,
                    isAdmin = viewModel.isActualAdmin,
                    previewAsReader = prefs.previewAsReader,
                    onToggleDarkTheme = viewModel::setDarkTheme,
                    onSelectLanguage = viewModel::setLanguage,
                    onToggleLatinIncludeIndonesian = viewModel::setLatinIncludeIndonesian,
                    onNavigate = ::navigateTo
                )
            }
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier.padding(bottom = if (showFooter) 88.dp else 16.dp)
                        )
                    },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0)
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        when (val route = currentRoute) {
                            is AppRoute.Beranda -> BerandaScreen(
                                liturgicalDay = todayInfo,
                                reading = todayReading,
                                saint = todayOnlySaint,
                                dailyVerse = dailyVerse,
                                announcements = announcements,
                                language = prefs.language,
                                latinIncludeIndonesian = prefs.latinIncludeIndonesian,
                                profileName = activeProfileName,
                                profilePhotoUrl = activeProfilePhoto,
                                favoriteIds = favoriteIds,
                                ttsState = ttsState,
                                mediaByKey = mediaByKey,
                                cellsByKey = cellsByKey,
                                nestedScrollConnection = nestedScrollConnection,
                                onLanguageChange = viewModel::setLanguage,
                                onToggleLatinIncludeIndonesian = viewModel::setLatinIncludeIndonesian,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onNavigate = ::navigateTo,
                                onListenReadings = { viewModel.playDailyReading(todayReading) },
                                onStopAudio = { viewModel.ttsController.stop() },
                                onNextAudio = { viewModel.ttsController.next(prefs.language) },
                                onCycleSpeed = { viewModel.ttsController.cycleSpeed() },
                                onToggleFavorite = viewModel::toggleFavorite
                            )

                            is AppRoute.Alkitab -> BibleScreen(
                                viewModel = viewModel,
                                initialTestament = route.initialTestament,
                                initialBookCode = route.initialBookCode,
                                initialChapter = route.initialChapter,
                                nestedScrollConnection = nestedScrollConnection,
                                onOpenDrawer = { scope.launch { drawerState.open() } }
                            )

                            is AppRoute.PerayaanIbadah -> PerayaanIbadahHubScreen(
                                viewModel = viewModel,
                                nestedScrollConnection = nestedScrollConnection,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onNavigate = ::navigateTo
                            )

                            is AppRoute.KalenderLiturgi -> KalenderLiturgiScreen(
                                viewModel = viewModel,
                                nestedScrollConnection = nestedScrollConnection,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onBack = { navigateTo(AppRoute.Beranda) },
                                onGoBeranda = { navigateTo(AppRoute.Beranda) }
                            )

                            is AppRoute.ArtiWarnaLiturgi -> ArtiWarnaLiturgiScreen(
                                initialTabKey = route.initialTab,
                                viewModel = viewModel,
                                nestedScrollConnection = nestedScrollConnection,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onBack = { navigateTo(AppRoute.PerayaanIbadah) }
                            )

                            is AppRoute.GerejaIndonesia -> GerejaIndonesiaScreen(
                                initialTabKey = route.initialTab,
                                viewModel = viewModel,
                                nestedScrollConnection = nestedScrollConnection,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onBack = { navigateTo(AppRoute.PerayaanIbadah) }
                            )

                            is AppRoute.KumpulanDoa -> PrayerCollectionScreen(
                                title = "Kumpulan Doa",
                                prayerTypeFilter = "KUMPULAN_DOA",
                                viewModel = viewModel,
                                nestedScrollConnection = nestedScrollConnection,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onBack = { navigateTo(AppRoute.PerayaanIbadah) }
                            )

                            is AppRoute.DoaRosario -> PrayerCollectionScreen(
                                title = "Doa Rosario",
                                prayerTypeFilter = "ROSARY",
                                viewModel = viewModel,
                                nestedScrollConnection = nestedScrollConnection,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onBack = { navigateTo(AppRoute.PerayaanIbadah) }
                            )

                            is AppRoute.DoaNovena -> PrayerCollectionScreen(
                                title = "Doa Novena",
                                prayerTypeFilter = "NOVENA",
                                viewModel = viewModel,
                                nestedScrollConnection = nestedScrollConnection,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onBack = { navigateTo(AppRoute.PerayaanIbadah) }
                            )

                            is AppRoute.WorshipGuide -> WorshipGuideScreen(
                                guideType = route.guideType,
                                viewModel = viewModel,
                                nestedScrollConnection = nestedScrollConnection,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onBack = { navigateTo(AppRoute.PerayaanIbadah) }
                            )

                            is AppRoute.Magisterium -> MagisteriumScreen(
                                initialMunus = route.munus,
                                initialCategory = route.initialCategory,
                                viewModel = viewModel,
                                nestedScrollConnection = nestedScrollConnection,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onBack = { navigateTo(AppRoute.Beranda) }
                            )

                            is AppRoute.BukuLagu -> BukuLaguScreen(
                                initialBook = route.book,
                                viewModel = viewModel,
                                nestedScrollConnection = nestedScrollConnection,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onBack = { navigateTo(AppRoute.Beranda) }
                            )

                            is AppRoute.Pengumuman -> PengumumanScreen(
                                viewModel = viewModel,
                                nestedScrollConnection = nestedScrollConnection,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onBack = { navigateTo(AppRoute.Beranda) }
                            )

                            is AppRoute.Pengaturan -> PengaturanScreen(
                                viewModel = viewModel,
                                nestedScrollConnection = nestedScrollConnection,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onBack = { navigateTo(AppRoute.Beranda) },
                                onNavigate = ::navigateTo,
                                onSignOut = {
                                    signOutGoogle(credentialManager, scope) {
                                        onSignedOut()
                                    }
                                }
                            )

                            is AppRoute.FavoritSaya -> FavoritSayaScreen(
                                viewModel = viewModel,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onBack = { navigateTo(AppRoute.Pengaturan) }
                            )

                            is AppRoute.PengembangAplikasi -> StaticInfoScreen(
                                title = appConfig.developerTitle,
                                subtitle = "Profil & Misi Pelayanan",
                                body = appConfig.developerBody,
                                details = appConfig.contactInfo,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onBack = { navigateTo(AppRoute.Beranda) }
                            )

                            is AppRoute.PersembahanKasih -> StaticInfoScreen(
                                title = appConfig.offeringTitle,
                                subtitle = "Dukungan Sukarela Pelayanan",
                                body = appConfig.offeringBody,
                                details = appConfig.offeringDetails,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onBack = { navigateTo(AppRoute.Beranda) }
                            )

                            is AppRoute.Profile -> ProfileScreen(
                                viewModel = viewModel,
                                nestedScrollConnection = nestedScrollConnection,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onSignOut = {
                                    signOutGoogle(credentialManager, scope) {
                                        onSignedOut()
                                    }
                                }
                            )

                            is AppRoute.AdminStudio -> AdminStudioScreen(
                                viewModel = viewModel,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onBack = { navigateTo(AppRoute.Pengaturan) }
                            )
                        }
                    }
                }

                // Floating scroll-aware footer (hidden on Pengaturan)
                FloatingSanctuaryFooter(
                    visible = showFooter,
                    activeTab = activeFooterTab,
                    language = prefs.language,
                    onSelectTab = { tab -> navigateTo(tab.route) },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}
