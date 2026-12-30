package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "bible_books")
data class BibleBookEntity(
    @PrimaryKey val code: String,
    val testament: String,
    val orderIndex: Int,
    val chapterCount: Int,
    val nameBt: String,
    val nameId: String,
    val nameEn: String,
    val nameLa: String
)

@Entity(tableName = "bible_verses")
data class BibleVerseEntity(
    @PrimaryKey val id: String,
    val bookCode: String,
    val chapter: Int,
    val verse: Int,
    val heading: String,
    val textBt: String,
    val textId: String,
    val textEn: String,
    val textLa: String
)

@Entity(tableName = "daily_readings")
data class DailyReadingEntity(
    @PrimaryKey val id: String,
    val dateKey: String,
    val sundayCycle: String,
    val weekdayCycle: String,
    val season: String,
    val color: String,
    val rank: String,
    val titleBt: String,
    val titleId: String,
    val titleEn: String,
    val titleLa: String,
    val explanation: String,
    val firstRef: String,
    val firstText: String,
    val psalmRef: String,
    val psalmText: String,
    val secondRef: String,
    val secondText: String,
    val gospelRef: String,
    val gospelText: String
)

@Entity(tableName = "saints")
data class SaintEntity(
    @PrimaryKey val id: String,
    val month: Int,
    val day: Int,
    val rank: String,
    val color: String,
    val nameBt: String,
    val nameId: String,
    val nameEn: String,
    val nameLa: String,
    val bioBt: String,
    val bioId: String,
    val bioEn: String,
    val bioLa: String,
    val patronage: String
)

@Entity(tableName = "prayers")
data class PrayerEntity(
    @PrimaryKey val id: String,
    val prayerType: String,
    val dayOrOrder: Int,
    val timeHint: String,
    val titleBt: String,
    val titleId: String,
    val titleEn: String,
    val titleLa: String,
    val bodyBt: String,
    val bodyId: String,
    val bodyEn: String,
    val bodyLa: String
)

@Entity(tableName = "worship_steps")
data class WorshipStepEntity(
    @PrimaryKey val id: String,
    val guideType: String,
    val stepOrder: Int,
    val part: String,
    val role: String,
    val posture: String,
    val titleBt: String,
    val titleId: String,
    val titleEn: String,
    val titleLa: String,
    val bodyBt: String,
    val bodyId: String,
    val bodyEn: String,
    val bodyLa: String
)

@Entity(tableName = "magisterium_docs")
data class MagisteriumDocEntity(
    @PrimaryKey val id: String,
    val munus: String,
    val category: String,
    val docCode: String,
    val numberLabel: String,
    val orderIndex: Int,
    val section: String,
    val titleBt: String,
    val titleId: String,
    val titleEn: String,
    val titleLa: String,
    val bodyBt: String,
    val bodyId: String,
    val bodyEn: String,
    val bodyLa: String
)

@Entity(tableName = "hymns")
data class HymnEntity(
    @PrimaryKey val id: String,
    val book: String,
    val number: String,
    val orderIndex: Int,
    val category: String,
    val title: String,
    val refrain: String,
    val verses: String,
    val languageCode: String,
    val notes: String
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey val id: String,
    val category: String,
    val pinned: Boolean,
    val dateLabel: String,
    val title: String,
    val body: String,
    val linkTarget: String
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String,
    val targetType: String,
    val targetId: String,
    val citation: String,
    val snippet: String,
    val note: String,
    val updatedAtMillis: Long
)

@Entity(tableName = "app_config")
data class AppConfigEntity(
    @PrimaryKey val id: String = "public",
    val developerTitle: String,
    val developerBody: String,
    val contactInfo: String,
    val offeringTitle: String,
    val offeringBody: String,
    val offeringDetails: String
)

@Entity(tableName = "media_assets")
data class MediaAssetEntity(
    @PrimaryKey val targetKey: String,
    val category: String,
    val label: String,
    val photoUrl: String,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "sheet_cells")
data class SheetCellBindingEntity(
    @PrimaryKey val targetKey: String,
    val cellRef: String,
    val gid: String,
    val sheetUrl: String,
    val label: String,
    val resolvedValue: String,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class BookVerseCount(
    val bookCode: String,
    val cnt: Int
)

@Dao
interface ContentDao {
    // Bible Books
    @Query("SELECT * FROM bible_books ORDER BY orderIndex ASC")
    fun observeAllBooks(): Flow<List<BibleBookEntity>>

    @Query("SELECT COUNT(*) FROM bible_books")
    suspend fun countBooks(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBooks(items: List<BibleBookEntity>)

    // Bible Verses
    @Query("SELECT * FROM bible_verses WHERE bookCode = :bookCode AND chapter = :chapter ORDER BY verse ASC")
    fun observeVerses(bookCode: String, chapter: Int): Flow<List<BibleVerseEntity>>

    @Query("SELECT * FROM bible_verses WHERE textId LIKE '%' || :q || '%' OR textBt LIKE '%' || :q || '%' OR textEn LIKE '%' || :q || '%' OR textLa LIKE '%' || :q || '%' LIMIT 60")
    fun searchVerses(q: String): Flow<List<BibleVerseEntity>>

    @Query("SELECT DISTINCT chapter FROM bible_verses WHERE bookCode = :bookCode ORDER BY chapter ASC")
    fun observeAvailableChapters(bookCode: String): Flow<List<Int>>

    @Query("SELECT bookCode, COUNT(*) AS cnt FROM bible_verses GROUP BY bookCode")
    fun observeVerseCountsByBook(): Flow<List<BookVerseCount>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVerses(items: List<BibleVerseEntity>)

    // Daily Readings
    @Query("SELECT * FROM daily_readings ORDER BY dateKey ASC")
    fun observeAllReadings(): Flow<List<DailyReadingEntity>>

    @Query("SELECT * FROM daily_readings WHERE dateKey = :dateKey LIMIT 1")
    fun observeReadingForDate(dateKey: String): Flow<DailyReadingEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReadings(items: List<DailyReadingEntity>)

    // Saints
    @Query("SELECT * FROM saints ORDER BY month ASC, day ASC")
    fun observeAllSaints(): Flow<List<SaintEntity>>

    @Query("SELECT * FROM saints WHERE month = :month AND day = :day LIMIT 1")
    fun observeSaintForDate(month: Int, day: Int): Flow<SaintEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSaints(items: List<SaintEntity>)

    // Prayers
    @Query("SELECT * FROM prayers ORDER BY dayOrOrder ASC")
    fun observeAllPrayers(): Flow<List<PrayerEntity>>

    @Query("SELECT * FROM prayers WHERE prayerType = :type ORDER BY dayOrOrder ASC")
    fun observePrayersByType(type: String): Flow<List<PrayerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrayers(items: List<PrayerEntity>)

    // Worship Steps
    @Query("SELECT * FROM worship_steps WHERE guideType = :guideType ORDER BY stepOrder ASC")
    fun observeWorshipSteps(guideType: String): Flow<List<WorshipStepEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorshipSteps(items: List<WorshipStepEntity>)

    // Magisterium
    @Query("SELECT * FROM magisterium_docs ORDER BY orderIndex ASC")
    fun observeAllMagisterium(): Flow<List<MagisteriumDocEntity>>

    @Query("SELECT * FROM magisterium_docs WHERE munus = :munus ORDER BY orderIndex ASC")
    fun observeMagisteriumByMunus(munus: String): Flow<List<MagisteriumDocEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMagisterium(items: List<MagisteriumDocEntity>)

    // Hymnals
    @Query("SELECT * FROM hymns WHERE book = :book ORDER BY orderIndex ASC")
    fun observeHymnsByBook(book: String): Flow<List<HymnEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHymns(items: List<HymnEntity>)

    // Announcements
    @Query("SELECT * FROM announcements ORDER BY pinned DESC, id DESC")
    fun observeAnnouncements(): Flow<List<AnnouncementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAnnouncements(items: List<AnnouncementEntity>)

    // Favorites
    @Query("SELECT * FROM favorites ORDER BY updatedAtMillis DESC")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(item: FavoriteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorites(items: List<FavoriteEntity>)

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun deleteFavorite(id: String)

    // App Config
    @Query("SELECT * FROM app_config WHERE id = 'public' LIMIT 1")
    fun observeAppConfig(): Flow<AppConfigEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppConfig(config: AppConfigEntity)

    // Media Photos (skip UI space when absent or blank)
    @Query("SELECT * FROM media_assets ORDER BY updatedAtMillis DESC")
    fun observeMediaAssets(): Flow<List<MediaAssetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMediaAsset(item: MediaAssetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMediaAssets(items: List<MediaAssetEntity>)

    @Query("DELETE FROM media_assets WHERE targetKey = :targetKey")
    suspend fun deleteMediaAsset(targetKey: String)

    // Sheet Cell Reference Bindings (e.g. C45 -> beranda.title_id)
    @Query("SELECT * FROM sheet_cells ORDER BY targetKey ASC")
    fun observeSheetCells(): Flow<List<SheetCellBindingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSheetCell(item: SheetCellBindingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSheetCells(items: List<SheetCellBindingEntity>)

    @Query("DELETE FROM sheet_cells WHERE targetKey = :targetKey")
    suspend fun deleteSheetCell(targetKey: String)

    // Counts for offline cache summary
    @Query("SELECT COUNT(*) FROM bible_verses")
    suspend fun countVerses(): Int

    @Query("SELECT COUNT(*) FROM hymns")
    suspend fun countHymns(): Int

    @Query("SELECT COUNT(*) FROM magisterium_docs")
    suspend fun countMagisterium(): Int

    @Query("SELECT COUNT(*) FROM prayers")
    suspend fun countPrayers(): Int

    @Query("SELECT COUNT(*) FROM daily_readings")
    suspend fun countReadings(): Int
}

@Database(
    entities = [
        BibleBookEntity::class,
        BibleVerseEntity::class,
        DailyReadingEntity::class,
        SaintEntity::class,
        PrayerEntity::class,
        WorshipStepEntity::class,
        MagisteriumDocEntity::class,
        HymnEntity::class,
        AnnouncementEntity::class,
        FavoriteEntity::class,
        AppConfigEntity::class,
        MediaAssetEntity::class,
        SheetCellBindingEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun contentDao(): ContentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "bibel_katolik_offline.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
