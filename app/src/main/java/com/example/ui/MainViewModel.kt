package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.ReadingSegment
import com.example.audio.ReadingTtsController
import com.example.audio.TtsPlaybackState
import com.example.data.*
import com.example.data.local.*
import com.example.notifications.ReminderScheduler
import com.example.auth.safeFirebaseUser
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(
    private val appContext: Context,
    private val repository: ContentRepository,
    private val prefsRepo: PreferencesRepository,
    val ttsController: ReadingTtsController,
    val isPreviewAdmin: Boolean = false
) : ViewModel() {

    val prefs: StateFlow<UserPrefs> = prefsRepo.prefs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPrefs())

    val books: StateFlow<List<BibleBookEntity>> = repository.observeBooks()
        .map { dbBooks ->
            if (dbBooks.isEmpty()) {
                StarterSeedData.bibleBooks
            } else {
                val byCode = dbBooks.associateBy { it.code }
                StarterSeedData.bibleBooks.map { seed -> byCode[seed.code] ?: seed } +
                    dbBooks.filter { db -> StarterSeedData.bibleBooks.none { it.code == db.code } }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StarterSeedData.bibleBooks)

    val verseCountsByBook: StateFlow<Map<String, Int>> = repository.observeVerseCountsByBook()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val allReadings: StateFlow<List<DailyReadingEntity>> = repository.observeReadings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val saints: StateFlow<List<SaintEntity>> = repository.observeSaints()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val prayers: StateFlow<List<PrayerEntity>> = repository.observePrayers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val magisteriumDocs: StateFlow<List<MagisteriumDocEntity>> = repository.observeMagisterium()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val announcements: StateFlow<List<AnnouncementEntity>> = repository.observeAnnouncements()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<FavoriteEntity>> = repository.observeFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appConfig: StateFlow<AppConfigEntity> = repository.observeAppConfig()
        .map { it ?: StarterSeedData.appConfig }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StarterSeedData.appConfig)

    val ttsState: StateFlow<TtsPlaybackState> = ttsController.state

    private val _selectedDate = MutableStateFlow(LiturgicalCalendarEngine.todayInfo())
    val selectedDate: StateFlow<LiturgicalDayInfo> = _selectedDate.asStateFlow()

    private val _cacheStats = MutableStateFlow(OfflineCacheStats())
    val cacheStats: StateFlow<OfflineCacheStats> = _cacheStats.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _sheetSources = MutableStateFlow<UiState<List<SheetSourceModel>>>(UiState.Success(emptyList()))
    val sheetSources: StateFlow<UiState<List<SheetSourceModel>>> = _sheetSources.asStateFlow()

    private val _csvPreview = MutableStateFlow<CsvParsePreview?>(null)
    val csvPreview: StateFlow<CsvParsePreview?> = _csvPreview.asStateFlow()

    private val _csvLoading = MutableStateFlow(false)
    val csvLoading: StateFlow<Boolean> = _csvLoading.asStateFlow()

    val mediaAssets: StateFlow<List<MediaAssetEntity>> = repository.observeMediaAssets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sheetCells: StateFlow<List<SheetCellBindingEntity>> = repository.observeSheetCells()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mediaByKey: StateFlow<Map<String, String>> = mediaAssets
        .map { list -> list.filter { it.photoUrl.isNotBlank() }.associate { it.targetKey to it.photoUrl } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val cellsByKey: StateFlow<Map<String, String>> = sheetCells
        .map { list -> list.filter { it.resolvedValue.isNotBlank() }.associate { it.targetKey to it.resolvedValue } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val isCloudAdmin: Boolean
        get() = repository.isCurrentUserAdmin()

    val isActualAdmin: Boolean
        get() = repository.isCurrentUserAdmin() || isPreviewAdmin

    init {
        viewModelScope.launch {
            repository.ensureSeededLocally()
            _cacheStats.value = repository.getCacheStats()
            // Perform quiet background sync only when signed in with Google
            if (repository.hasSignedInUser()) {
                syncCloud(silent = true)
            }
        }
        observeAdminSourcesIfAllowed()
    }

    private fun observeAdminSourcesIfAllowed() {
        if (!repository.isCurrentUserAdmin()) return
        viewModelScope.launch {
            repository.observeSheetSources()
                .map<List<SheetSourceModel>, UiState<List<SheetSourceModel>>> { UiState.Success(it) }
                .catch { error ->
                    emit(UiState.Error(error.message ?: "Gagal memuat daftar Google Sheets."))
                }
                .collect { _sheetSources.value = it }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    fun selectCalendarDate(year: Int, month: Int, day: Int) {
        _selectedDate.value = LiturgicalCalendarEngine.infoFor(year, month, day)
    }

    fun selectToday() {
        _selectedDate.value = LiturgicalCalendarEngine.todayInfo()
    }

    fun observeVerses(bookCode: String, chapter: Int): Flow<List<BibleVerseEntity>> =
        repository.observeVerses(bookCode, chapter)

    fun observeAvailableChapters(bookCode: String): Flow<List<Int>> =
        repository.observeAvailableChapters(bookCode)

    fun searchVerses(query: String): Flow<List<BibleVerseEntity>> =
        repository.searchVerses(query)

    fun observeWorshipSteps(guideType: String): Flow<List<WorshipStepEntity>> =
        repository.observeWorshipSteps(guideType)

    fun observeHymns(book: String): Flow<List<HymnEntity>> =
        repository.observeHymns(book)

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(lang) }
    }

    fun setLatinIncludeIndonesian(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setLatinIncludeIndonesian(enabled) }
    }

    fun saveProfile(displayName: String, photoUri: String, email: String, onDone: (String) -> Unit = {}) {
        viewModelScope.launch {
            val cleanName = displayName.trim()
            val cleanPhoto = photoUri.trim()
            val cleanEmail = email.trim()
            prefsRepo.setProfileOverrides(cleanName, cleanPhoto, cleanEmail)
            val fbUser = safeFirebaseUser(appContext)
            if (fbUser != null && cleanName.isNotBlank()) {
                runCatching {
                    val req = UserProfileChangeRequest.Builder()
                        .setDisplayName(cleanName)
                        .apply {
                            if (cleanPhoto.startsWith("https://")) {
                                setPhotoUri(android.net.Uri.parse(cleanPhoto))
                            }
                        }
                        .build()
                    fbUser.updateProfile(req).addOnCompleteListener { }
                }
            }
            val msg = if (fbUser != null) "Profil berhasil diperbarui." else "Profil disimpan lokal (Mode Pratinjau)."
            _toastMessage.value = msg
            onDone(msg)
        }
    }

    fun deleteAccount(onDeleted: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val fbUser = safeFirebaseUser(appContext)
            if (fbUser == null) {
                prefsRepo.clearProfileOverrides()
                _toastMessage.value = "Data profil pratinjau lokal telah dihapus."
                onDeleted()
                return@launch
            }
            fbUser.delete().addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    viewModelScope.launch { prefsRepo.clearProfileOverrides() }
                    _toastMessage.value = "Akun berhasil dihapus."
                    onDeleted()
                } else {
                    val ex = task.exception
                    val msg = if (ex is FirebaseAuthRecentLoginRequiredException) {
                        "Demi keamanan, silakan keluar lalu masuk kembali dengan Google sebelum menghapus akun."
                    } else {
                        ex?.localizedMessage ?: "Gagal menghapus akun."
                    }
                    _toastMessage.value = msg
                    onError(msg)
                }
            }
        }
    }

    fun setParallel(enabled: Boolean, lang: AppLanguage) {
        viewModelScope.launch { prefsRepo.setParallel(enabled, lang) }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkTheme(enabled) }
    }

    fun setLiturgicalOverride(code: String) {
        viewModelScope.launch { prefsRepo.setLiturgicalOverride(code) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { prefsRepo.setFontScale(scale) }
    }

    fun setPreviewAsReader(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setPreviewAsReader(enabled) }
    }

    fun setLastRead(bookCode: String, chapter: Int) {
        viewModelScope.launch { prefsRepo.setLastRead(bookCode, chapter) }
    }

    fun updateNotificationPrefs(
        dailyEnabled: Boolean,
        dailyHour: Int,
        angelusMorning: Boolean,
        angelusNoon: Boolean,
        angelusEvening: Boolean
    ) {
        viewModelScope.launch {
            prefsRepo.setDailyVerseNotif(dailyEnabled, dailyHour)
            prefsRepo.setAngelusPrefs(angelusMorning, angelusNoon, angelusEvening)
            val updated = prefsRepo.prefs.first()
            ReminderScheduler.applySchedules(appContext, updated)
        }
    }

    fun toggleFavorite(targetType: String, targetId: String, citation: String, snippet: String) {
        val docId = "${targetType}_${targetId}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val exists = favorites.value.any { it.id == docId }
        viewModelScope.launch {
            repository.toggleFavorite(targetType, targetId, citation, snippet, exists)
                .onSuccess { added ->
                    _toastMessage.value = if (added) "Disimpan ke Favorit Saya" else "Dihapus dari Favorit"
                }
                .onFailure {
                    _toastMessage.value = "Perubahan favorit tersimpan lokal."
                }
        }
    }

    fun saveProgress(trackType: String, trackKey: String, step: Int, total: Int) {
        viewModelScope.launch {
            repository.saveProgress(trackType, trackKey, step, total)
        }
    }

    fun playDailyReading(reading: DailyReadingEntity?) {
        val currentLang = prefs.value.language
        if (ttsState.value.isPlaying) {
            ttsController.stop()
            return
        }
        val active = reading ?: StarterSeedData.dailyReadings.first()
        val segments = buildList {
            if (active.firstRef.isNotBlank()) {
                add(ReadingSegment("Bacaan I", active.firstRef, "Bacaan Pertama, ${active.firstRef}. ${active.firstText}"))
            }
            if (active.psalmRef.isNotBlank()) {
                add(ReadingSegment("Mazmur", active.psalmRef, "Mazmur Tanggapan, ${active.psalmRef}. ${active.psalmText}"))
            }
            if (active.secondRef.isNotBlank()) {
                add(ReadingSegment("Bacaan II", active.secondRef, "Bacaan Kedua, ${active.secondRef}. ${active.secondText}"))
            }
            if (active.gospelRef.isNotBlank()) {
                add(ReadingSegment("Injil", active.gospelRef, "Bacaan Injil Suci, ${active.gospelRef}. ${active.gospelText}"))
            }
        }
        ttsController.playSegments(segments, currentLang)
    }

    fun syncCloud(silent: Boolean = false) {
        if (!repository.hasSignedInUser()) {
            if (!silent) {
                _toastMessage.value = "Mode Pratinjau lokal: masuk dengan akun Google untuk sinkronisasi cloud."
            }
            return
        }
        viewModelScope.launch {
            if (!silent) _isSyncing.value = true
            repository.syncFromCloud()
                .onSuccess { msg ->
                    prefsRepo.setLastSyncLabel(msg)
                    _cacheStats.value = repository.getCacheStats()
                    if (!silent) _toastMessage.value = msg
                }
                .onFailure { err ->
                    if (!silent) _toastMessage.value = "Mode luring aktif: ${err.localizedMessage ?: "tidak terhubung"}"
                }
            _isSyncing.value = false
        }
    }

    fun previewCsvUrl(url: String) {
        viewModelScope.launch {
            _csvLoading.value = true
            _csvPreview.value = null
            repository.previewCsv(url)
                .onSuccess { _csvPreview.value = it }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Gagal memuat CSV." }
            _csvLoading.value = false
        }
    }

    fun clearCsvPreview() {
        _csvPreview.value = null
    }

    fun commitCsvImport(name: String, targetType: String, subCategory: String, csvUrl: String) {
        val preview = _csvPreview.value ?: return
        viewModelScope.launch {
            _csvLoading.value = true
            repository.importCsvToCloudAndLocal(name, targetType, subCategory, csvUrl, preview)
                .onSuccess { count ->
                    _csvPreview.value = null
                    _cacheStats.value = repository.getCacheStats()
                    _toastMessage.value = "Berhasil menerbitkan $count baris ke Firestore & cache offline!"
                }
                .onFailure { err ->
                    _toastMessage.value = "Gagal impor CSV: ${err.localizedMessage ?: "periksa izin admin"}"
                }
            _csvLoading.value = false
        }
    }

    fun deleteSheetSource(sourceId: String) {
        viewModelScope.launch {
            repository.deleteSheetSource(sourceId)
                .onSuccess { _toastMessage.value = "Sumber spreadsheet dihapus." }
                .onFailure { _toastMessage.value = "Gagal menghapus sumber." }
        }
    }

    fun publishAnnouncement(title: String, category: String, body: String, pinned: Boolean) {
        if (title.isBlank() || body.isBlank()) {
            _toastMessage.value = "Judul dan isi pengumuman wajib diisi."
            return
        }
        viewModelScope.launch {
            repository.quickPublishAnnouncement(title.trim(), category.trim(), body.trim(), pinned)
                .onSuccess { _toastMessage.value = "Pengumuman berhasil diterbitkan!" }
                .onFailure { _toastMessage.value = "Gagal menerbitkan pengumuman." }
        }
    }

    fun saveAppConfig(config: AppConfigEntity) {
        viewModelScope.launch {
            repository.updateAppConfig(config)
                .onSuccess { _toastMessage.value = "Informasi aplikasi diperbarui." }
                .onFailure { _toastMessage.value = "Gagal memperbarui informasi." }
        }
    }

    fun setMasterSheetUrl(url: String) {
        viewModelScope.launch {
            prefsRepo.setMasterSheetUrl(url)
            _toastMessage.value = "Tautan Google Spreadsheet utama disimpan."
        }
    }

    fun saveMediaAsset(targetKey: String, category: String, label: String, photoUrl: String) {
        viewModelScope.launch {
            repository.saveMediaAsset(targetKey, category, label, photoUrl)
                .onSuccess { syncedCloud ->
                    _toastMessage.value = when {
                        photoUrl.isBlank() -> "Foto dihapus — ruang gambar dilewati otomatis."
                        syncedCloud -> "Foto disimpan & tersinkron ke Firestore!"
                        else -> "Foto disimpan lokal untuk pratinjau."
                    }
                }
                .onFailure { err ->
                    _toastMessage.value = err.localizedMessage ?: "Gagal menyimpan foto."
                }
        }
    }

    fun deleteMediaAsset(targetKey: String) {
        viewModelScope.launch {
            repository.deleteMediaAsset(targetKey)
                .onSuccess { _toastMessage.value = "Foto dihapus — ruang dilewati." }
                .onFailure { _toastMessage.value = "Gagal menghapus foto." }
        }
    }

    fun saveAndResolveSheetCell(
        targetKey: String,
        cellRef: String,
        gid: String,
        sheetUrl: String,
        label: String
    ) {
        viewModelScope.launch {
            _csvLoading.value = true
            val resolved = SheetCellEngine.fetchGrid(sheetUrl, gid).fold(
                onSuccess = { grid -> SheetCellEngine.lookupCell(grid, cellRef).orEmpty() },
                onFailure = { err ->
                    _csvLoading.value = false
                    _toastMessage.value = err.localizedMessage ?: "Gagal membaca sel dari spreadsheet."
                    return@launch
                }
            )
            repository.saveSheetCellBinding(targetKey, cellRef, gid, sheetUrl, label, resolved)
                .onSuccess { syncedCloud ->
                    val status = if (syncedCloud) "cloud & lokal" else "lokal pratinjau"
                    val previewVal = if (resolved.isBlank()) "(sel kosong)" else resolved.take(60)
                    _toastMessage.value = "Sel $cellRef → \"$previewVal\" tersimpan ($status)."
                }
                .onFailure { err ->
                    _toastMessage.value = err.localizedMessage ?: "Gagal menyimpan koneksi sel."
                }
            _csvLoading.value = false
        }
    }

    fun deleteSheetCellBinding(targetKey: String) {
        viewModelScope.launch {
            repository.deleteSheetCellBinding(targetKey)
                .onSuccess { _toastMessage.value = "Koneksi sel dihapus." }
                .onFailure { _toastMessage.value = "Gagal menghapus koneksi sel." }
        }
    }

    fun refreshAllSheetCells() {
        val current = sheetCells.value
        if (current.isEmpty()) {
            _toastMessage.value = "Belum ada koneksi sel terdaftar."
            return
        }
        viewModelScope.launch {
            _csvLoading.value = true
            repository.refreshCellBindingsFromList(current, prefs.value.masterSheetUrl)
                .onSuccess { n ->
                    _toastMessage.value = "Berhasil memperbarui $n nilai sel dari Google Spreadsheet!"
                }
                .onFailure { err ->
                    _toastMessage.value = err.localizedMessage ?: "Gagal menyinkronkan sel."
                }
            _csvLoading.value = false
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsController.release()
    }
}
