package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appDataStore by preferencesDataStore(name = "bibel_katolik_prefs")

data class UserPrefs(
    val language: AppLanguage = AppLanguage.INDONESIAN,
    val parallelEnabled: Boolean = false,
    val parallelLanguage: AppLanguage = AppLanguage.BATAK_TOBA,
    val darkTheme: Boolean = true,
    val liturgicalColorOverride: String = "AUTO", // AUTO, PUTIH, HIJAU, UNGU, MERAH, MERAH_MUDA
    val fontScale: Float = 1.0f,
    val dailyVerseNotifEnabled: Boolean = false,
    val dailyVerseHour: Int = 6,
    val angelusMorningEnabled: Boolean = false,
    val angelusNoonEnabled: Boolean = false,
    val angelusEveningEnabled: Boolean = false,
    val previewAsReader: Boolean = false,
    val lastBookCode: String = "JHN",
    val lastChapter: Int = 1,
    val lastSyncLabel: String = "Menggunakan data awal luring",
    val masterSheetUrl: String = SheetCellEngine.DEFAULT_MASTER_SHEET_URL,
    val adminPreviewPassHash: String = "",
    val latinIncludeIndonesian: Boolean = true,
    val profileDisplayNameOverride: String = "",
    val profilePhotoUriOverride: String = "",
    val profileEmailOverride: String = ""
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val PARALLEL_ENABLED = booleanPreferencesKey("parallel_enabled")
        val PARALLEL_LANG = stringPreferencesKey("parallel_lang")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val LITURGICAL_OVERRIDE = stringPreferencesKey("liturgical_override")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val DAILY_VERSE_NOTIF = booleanPreferencesKey("daily_verse_notif")
        val DAILY_VERSE_HOUR = intPreferencesKey("daily_verse_hour")
        val ANGELUS_MORNING = booleanPreferencesKey("angelus_morning")
        val ANGELUS_NOON = booleanPreferencesKey("angelus_noon")
        val ANGELUS_EVENING = booleanPreferencesKey("angelus_evening")
        val PREVIEW_AS_READER = booleanPreferencesKey("preview_as_reader")
        val LAST_BOOK = stringPreferencesKey("last_book")
        val LAST_CHAPTER = intPreferencesKey("last_chapter")
        val LAST_SYNC = stringPreferencesKey("last_sync")
        val MASTER_SHEET_URL = stringPreferencesKey("master_sheet_url")
        val ADMIN_PREVIEW_PASS_HASH = stringPreferencesKey("admin_preview_pass_hash")
        val LATIN_INCLUDE_ID = booleanPreferencesKey("latin_include_id")
        val PROFILE_NAME_OVERRIDE = stringPreferencesKey("profile_name_override")
        val PROFILE_PHOTO_OVERRIDE = stringPreferencesKey("profile_photo_override")
        val PROFILE_EMAIL_OVERRIDE = stringPreferencesKey("profile_email_override")
    }

    val prefs: Flow<UserPrefs> = context.appDataStore.data.map { p ->
        UserPrefs(
            language = enumFromCode(p[Keys.LANGUAGE], AppLanguage.INDONESIAN),
            parallelEnabled = p[Keys.PARALLEL_ENABLED] ?: false,
            parallelLanguage = enumFromCode(p[Keys.PARALLEL_LANG], AppLanguage.BATAK_TOBA),
            darkTheme = p[Keys.DARK_THEME] ?: true,
            liturgicalColorOverride = p[Keys.LITURGICAL_OVERRIDE] ?: "AUTO",
            fontScale = (p[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.5f),
            dailyVerseNotifEnabled = p[Keys.DAILY_VERSE_NOTIF] ?: false,
            dailyVerseHour = p[Keys.DAILY_VERSE_HOUR] ?: 6,
            angelusMorningEnabled = p[Keys.ANGELUS_MORNING] ?: false,
            angelusNoonEnabled = p[Keys.ANGELUS_NOON] ?: false,
            angelusEveningEnabled = p[Keys.ANGELUS_EVENING] ?: false,
            previewAsReader = p[Keys.PREVIEW_AS_READER] ?: false,
            lastBookCode = p[Keys.LAST_BOOK] ?: "JHN",
            lastChapter = p[Keys.LAST_CHAPTER] ?: 1,
            lastSyncLabel = p[Keys.LAST_SYNC] ?: "Menggunakan data awal luring",
            masterSheetUrl = p[Keys.MASTER_SHEET_URL] ?: SheetCellEngine.DEFAULT_MASTER_SHEET_URL,
            adminPreviewPassHash = p[Keys.ADMIN_PREVIEW_PASS_HASH] ?: "",
            latinIncludeIndonesian = p[Keys.LATIN_INCLUDE_ID] ?: true,
            profileDisplayNameOverride = p[Keys.PROFILE_NAME_OVERRIDE] ?: "",
            profilePhotoUriOverride = p[Keys.PROFILE_PHOTO_OVERRIDE] ?: "",
            profileEmailOverride = p[Keys.PROFILE_EMAIL_OVERRIDE] ?: ""
        )
    }

    private fun enumFromCode(code: String?, default: AppLanguage): AppLanguage =
        AppLanguage.entries.firstOrNull { it.code == code } ?: default

    suspend fun setLanguage(lang: AppLanguage) {
        context.appDataStore.edit { it[Keys.LANGUAGE] = lang.code }
    }

    suspend fun setParallel(enabled: Boolean, lang: AppLanguage) {
        context.appDataStore.edit {
            it[Keys.PARALLEL_ENABLED] = enabled
            it[Keys.PARALLEL_LANG] = lang.code
        }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.appDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setLiturgicalOverride(code: String) {
        context.appDataStore.edit { it[Keys.LITURGICAL_OVERRIDE] = code }
    }

    suspend fun setFontScale(scale: Float) {
        context.appDataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.5f) }
    }

    suspend fun setDailyVerseNotif(enabled: Boolean, hour: Int) {
        context.appDataStore.edit {
            it[Keys.DAILY_VERSE_NOTIF] = enabled
            it[Keys.DAILY_VERSE_HOUR] = hour.coerceIn(0, 23)
        }
    }

    suspend fun setAngelusPrefs(morning: Boolean, noon: Boolean, evening: Boolean) {
        context.appDataStore.edit {
            it[Keys.ANGELUS_MORNING] = morning
            it[Keys.ANGELUS_NOON] = noon
            it[Keys.ANGELUS_EVENING] = evening
        }
    }

    suspend fun setPreviewAsReader(enabled: Boolean) {
        context.appDataStore.edit { it[Keys.PREVIEW_AS_READER] = enabled }
    }

    suspend fun setLastRead(bookCode: String, chapter: Int) {
        context.appDataStore.edit {
            it[Keys.LAST_BOOK] = bookCode
            it[Keys.LAST_CHAPTER] = chapter
        }
    }

    suspend fun setLastSyncLabel(label: String) {
        context.appDataStore.edit { it[Keys.LAST_SYNC] = label }
    }

    suspend fun setMasterSheetUrl(url: String) {
        context.appDataStore.edit { it[Keys.MASTER_SHEET_URL] = url.trim() }
    }

    suspend fun setAdminPreviewPassHash(saltedHash: String) {
        context.appDataStore.edit { it[Keys.ADMIN_PREVIEW_PASS_HASH] = saltedHash }
    }

    suspend fun setLatinIncludeIndonesian(enabled: Boolean) {
        context.appDataStore.edit { it[Keys.LATIN_INCLUDE_ID] = enabled }
    }

    suspend fun setProfileOverrides(name: String, photoUri: String, email: String) {
        context.appDataStore.edit {
            it[Keys.PROFILE_NAME_OVERRIDE] = name.trim()
            it[Keys.PROFILE_PHOTO_OVERRIDE] = photoUri.trim()
            it[Keys.PROFILE_EMAIL_OVERRIDE] = email.trim()
        }
    }

    suspend fun clearProfileOverrides() {
        context.appDataStore.edit {
            it.remove(Keys.PROFILE_NAME_OVERRIDE)
            it.remove(Keys.PROFILE_PHOTO_OVERRIDE)
            it.remove(Keys.PROFILE_EMAIL_OVERRIDE)
        }
    }
}
