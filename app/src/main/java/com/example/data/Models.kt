package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(val code: String, val shortLabel: String, val displayName: String) {
    INDONESIAN("id", "ID", "Bahasa Indonesia"),
    BATAK_TOBA("bt", "BT", "Hata Batak Toba"),
    ENGLISH("en", "EN", "English"),
    LATIN("la", "LA", "Latina")
}

fun pickLocalized(
    lang: AppLanguage,
    bt: String,
    id: String,
    en: String,
    la: String
): String {
    val preferred = when (lang) {
        AppLanguage.BATAK_TOBA -> bt
        AppLanguage.INDONESIAN -> id
        AppLanguage.ENGLISH -> en
        AppLanguage.LATIN -> la
    }
    return preferred.ifBlank { id.ifBlank { bt.ifBlank { en.ifBlank { la } } } }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class SheetSourceModel(
    @DocumentId val id: String = "",
    val name: String = "",
    val targetType: String = "BIBLE_BOOK",
    val subCategory: String = "",
    val csvUrl: String = "",
    val rowCount: Long = 0L,
    val lastStatus: String = "Belum disinkronkan",
    @ServerTimestamp val lastSyncedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BibleBookModel(
    @DocumentId val id: String = "",
    val code: String = "",
    val testament: String = "OT",
    val orderIndex: Long = 0L,
    val chapterCount: Long = 1L,
    val nameBt: String = "",
    val nameId: String = "",
    val nameEn: String = "",
    val nameLa: String = "",
    val published: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BibleVerseModel(
    @DocumentId val id: String = "",
    val bookCode: String = "",
    val chapter: Long = 1L,
    val verse: Long = 1L,
    val heading: String = "",
    val textBt: String = "",
    val textId: String = "",
    val textEn: String = "",
    val textLa: String = "",
    val published: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyReadingModel(
    @DocumentId val id: String = "",
    val dateKey: String = "",
    val sundayCycle: String = "B",
    val weekdayCycle: String = "II",
    val season: String = "Oktaf Natal",
    val color: String = "PUTIH",
    val rank: String = "Oktaf",
    val titleBt: String = "",
    val titleId: String = "",
    val titleEn: String = "",
    val titleLa: String = "",
    val explanation: String = "",
    val firstRef: String = "",
    val firstText: String = "",
    val psalmRef: String = "",
    val psalmText: String = "",
    val secondRef: String = "",
    val secondText: String = "",
    val gospelRef: String = "",
    val gospelText: String = "",
    val published: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SaintModel(
    @DocumentId val id: String = "",
    val month: Long = 1L,
    val day: Long = 1L,
    val rank: String = "Peringatan",
    val color: String = "PUTIH",
    val nameBt: String = "",
    val nameId: String = "",
    val nameEn: String = "",
    val nameLa: String = "",
    val bioBt: String = "",
    val bioId: String = "",
    val bioEn: String = "",
    val bioLa: String = "",
    val patronage: String = "",
    val published: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PrayerModel(
    @DocumentId val id: String = "",
    val prayerType: String = "KUMPULAN_DOA",
    val dayOrOrder: Long = 0L,
    val timeHint: String = "",
    val titleBt: String = "",
    val titleId: String = "",
    val titleEn: String = "",
    val titleLa: String = "",
    val bodyBt: String = "",
    val bodyId: String = "",
    val bodyEn: String = "",
    val bodyLa: String = "",
    val published: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WorshipStepModel(
    @DocumentId val id: String = "",
    val guideType: String = "EUKARISTI",
    val stepOrder: Long = 0L,
    val part: String = "",
    val role: String = "ALL",
    val posture: String = "STAND",
    val titleBt: String = "",
    val titleId: String = "",
    val titleEn: String = "",
    val titleLa: String = "",
    val bodyBt: String = "",
    val bodyId: String = "",
    val bodyEn: String = "",
    val bodyLa: String = "",
    val published: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MagisteriumDocModel(
    @DocumentId val id: String = "",
    val munus: String = "DOCENDI",
    val category: String = "DOCTRINE",
    val docCode: String = "CCC",
    val numberLabel: String = "1",
    val orderIndex: Long = 0L,
    val section: String = "",
    val titleBt: String = "",
    val titleId: String = "",
    val titleEn: String = "",
    val titleLa: String = "",
    val bodyBt: String = "",
    val bodyId: String = "",
    val bodyEn: String = "",
    val bodyLa: String = "",
    val published: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HymnModel(
    @DocumentId val id: String = "",
    val book: String = "PUJI_SYUKUR",
    val number: String = "1",
    val orderIndex: Long = 1L,
    val category: String = "Pembukaan",
    val title: String = "",
    val refrain: String = "",
    val verses: String = "",
    val languageCode: String = "id",
    val notes: String = "",
    val published: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AnnouncementModel(
    @DocumentId val id: String = "",
    val category: String = "Liturgi",
    val pinned: Boolean = false,
    val dateLabel: String = "",
    val title: String = "",
    val body: String = "",
    val linkTarget: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppConfigModel(
    @DocumentId val id: String = "public",
    val developerTitle: String = "Pengembang Aplikasi",
    val developerBody: String = "",
    val contactInfo: String = "",
    val offeringTitle: String = "Persembahan Kasih",
    val offeringBody: String = "",
    val offeringDetails: String = "",
    val published: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FavoriteModel(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetType: String = "VERSE",
    val targetId: String = "",
    val citation: String = "",
    val snippet: String = "",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProgressModel(
    @DocumentId val id: String = "",
    val userId: String = "",
    val trackType: String = "NOVENA",
    val trackKey: String = "",
    val currentStep: Long = 0L,
    val totalSteps: Long = 9L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MediaAssetModel(
    @DocumentId val id: String = "",
    val targetKey: String = "",
    val category: String = "CALENDAR_DAY",
    val label: String = "",
    val photoUrl: String = "",
    val published: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SheetCellBindingModel(
    @DocumentId val id: String = "",
    val targetKey: String = "",
    val cellRef: String = "",
    val gid: String = "0",
    val sheetUrl: String = "",
    val label: String = "",
    val resolvedValue: String = "",
    val published: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
