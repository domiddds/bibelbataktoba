package com.example.data

import android.content.Context
import com.example.R
import com.example.auth.safeFirebaseAuth
import com.example.data.local.*
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class OfflineCacheStats(
    val books: Int = 0,
    val verses: Int = 0,
    val readings: Int = 0,
    val prayers: Int = 0,
    val magisterium: Int = 0,
    val hymns: Int = 0
)

class ContentRepository(
    private val context: Context,
    private val dao: ContentDao,
    private val firestore: FirebaseFirestore?,
    private val csvImporter: CsvSheetImporter = CsvSheetImporter()
) {
    constructor(context: Context) : this(
        context = context.applicationContext,
        dao = AppDatabase.getInstance(context).contentDao(),
        firestore = runCatching {
            if (FirebaseApp.getApps(context.applicationContext).isNotEmpty()) {
                FirebaseFirestore.getInstance(
                    context.applicationContext.getString(R.string.firestore_database_id)
                )
            } else {
                null
            }
        }.getOrNull()
    )

    private val db: FirebaseFirestore
        get() = firestore ?: throw IllegalStateException(
            "Firebase belum dikonfigurasi (google-services.json tidak ditemukan)."
        )

    private val auth = safeFirebaseAuth(context)

    private fun requireUserId(): String =
        auth?.currentUser?.uid
            ?: throw IllegalStateException("Silakan masuk dengan akun Google terlebih dahulu.")

    fun hasSignedInUser(): Boolean = auth?.currentUser != null

    fun isCurrentUserAdmin(): Boolean {
        val user = auth?.currentUser ?: return false
        return user.isEmailVerified && user.email.equals("d4stkr@gmail.com", ignoreCase = true)
    }

    suspend fun ensureSeededLocally() = withContext(Dispatchers.IO) {
        if (dao.countBooks() == 0) {
            dao.upsertBooks(StarterSeedData.bibleBooks)
            dao.upsertVerses(StarterSeedData.bibleVerses)
            dao.upsertReadings(StarterSeedData.dailyReadings)
            dao.upsertSaints(StarterSeedData.saints)
            dao.upsertPrayers(StarterSeedData.prayers)
            dao.upsertWorshipSteps(StarterSeedData.worshipSteps)
            dao.upsertMagisterium(StarterSeedData.magisteriumDocs)
            dao.upsertHymns(StarterSeedData.hymns)
            dao.upsertAnnouncements(StarterSeedData.announcements)
            dao.upsertAppConfig(StarterSeedData.appConfig)
        } else {
            if (dao.countBooks() < StarterSeedData.bibleBooks.size) {
                dao.upsertBooks(StarterSeedData.bibleBooks)
            }
            if (dao.countReadings() < StarterSeedData.dailyReadings.size) {
                dao.upsertReadings(StarterSeedData.dailyReadings)
            }
            if (dao.countMagisterium() < StarterSeedData.magisteriumDocs.size) {
                dao.upsertMagisterium(StarterSeedData.magisteriumDocs)
            }
        }
    }

    suspend fun getCacheStats(): OfflineCacheStats = withContext(Dispatchers.IO) {
        OfflineCacheStats(
            books = dao.countBooks(),
            verses = dao.countVerses(),
            readings = dao.countReadings(),
            prayers = dao.countPrayers(),
            magisterium = dao.countMagisterium(),
            hymns = dao.countHymns()
        )
    }

    // Reactive offline Room streams
    fun observeBooks() = dao.observeAllBooks()
    fun observeVerses(bookCode: String, chapter: Int) = dao.observeVerses(bookCode, chapter)
    fun observeAvailableChapters(bookCode: String) = dao.observeAvailableChapters(bookCode)
    fun observeVerseCountsByBook(): Flow<Map<String, Int>> =
        dao.observeVerseCountsByBook().map { list -> list.associate { it.bookCode to it.cnt } }
    fun searchVerses(query: String) = dao.searchVerses(query)
    fun observeReadings() = dao.observeAllReadings()
    fun observeReadingForDate(dateKey: String) = dao.observeReadingForDate(dateKey)
    fun observeSaints() = dao.observeAllSaints()
    fun observeSaintForDate(month: Int, day: Int) = dao.observeSaintForDate(month, day)
    fun observePrayers(type: String? = null) =
        if (type == null) dao.observeAllPrayers() else dao.observePrayersByType(type)
    fun observeWorshipSteps(guideType: String) = dao.observeWorshipSteps(guideType)
    fun observeMagisterium(munus: String? = null) =
        if (munus == null) dao.observeAllMagisterium() else dao.observeMagisteriumByMunus(munus)
    fun observeHymns(book: String) = dao.observeHymnsByBook(book)
    fun observeAnnouncements() = dao.observeAnnouncements()
    fun observeFavorites() = dao.observeFavorites()
    fun observeAppConfig() = dao.observeAppConfig()
    fun observeMediaAssets() = dao.observeMediaAssets()
    fun observeSheetCells() = dao.observeSheetCells()

    // Admin Sheet Sources stream (only attached when authenticated admin)
    fun observeSheetSources(): Flow<List<SheetSourceModel>> = flow {
        val uid = auth?.currentUser?.uid
        if (uid.isNullOrBlank() || !isCurrentUserAdmin() || firestore == null) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("sheet_sources")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        SheetSourceModel::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth?.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, "sheet_sources")
                    }
                    throw error
                }
        )
    }

    // Cloud -> Local Room offline sync
    suspend fun syncFromCloud(): Result<String> = withContext(Dispatchers.IO) {
        val uid = auth?.currentUser?.uid
        if (uid.isNullOrBlank() || firestore == null) {
            return@withContext Result.success("Mode Pratinjau lokal aktif (masuk Google untuk sinkron cloud)")
        }
        try {
            var syncedCount = 0

            val books = db.collection("bible_books").whereEqualTo("published", true).get().await()
                .toObjects(BibleBookModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            if (books.isNotEmpty()) {
                dao.upsertBooks(books.map {
                    BibleBookEntity(it.code.ifBlank { it.id }, it.testament, it.orderIndex.toInt(), it.chapterCount.toInt(), it.nameBt, it.nameId, it.nameEn, it.nameLa)
                })
                syncedCount += books.size
            }

            val verses = db.collection("bible_verses").whereEqualTo("published", true).get().await()
                .toObjects(BibleVerseModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            if (verses.isNotEmpty()) {
                dao.upsertVerses(verses.map {
                    BibleVerseEntity(it.id.ifBlank { "${it.bookCode}_${it.chapter}_${it.verse}" }, it.bookCode, it.chapter.toInt(), it.verse.toInt(), it.heading, it.textBt, it.textId, it.textEn, it.textLa)
                })
                syncedCount += verses.size
            }

            val readings = db.collection("daily_readings").whereEqualTo("published", true).get().await()
                .toObjects(DailyReadingModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            if (readings.isNotEmpty()) {
                dao.upsertReadings(readings.map {
                    DailyReadingEntity(it.id, it.dateKey, it.sundayCycle, it.weekdayCycle, it.season, it.color, it.rank, it.titleBt, it.titleId, it.titleEn, it.titleLa, it.explanation, it.firstRef, it.firstText, it.psalmRef, it.psalmText, it.secondRef, it.secondText, it.gospelRef, it.gospelText)
                })
                syncedCount += readings.size
            }

            val saints = db.collection("saints").whereEqualTo("published", true).get().await()
                .toObjects(SaintModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            if (saints.isNotEmpty()) {
                dao.upsertSaints(saints.map {
                    SaintEntity(it.id, it.month.toInt(), it.day.toInt(), it.rank, it.color, it.nameBt, it.nameId, it.nameEn, it.nameLa, it.bioBt, it.bioId, it.bioEn, it.bioLa, it.patronage)
                })
                syncedCount += saints.size
            }

            val prayers = db.collection("prayers").whereEqualTo("published", true).get().await()
                .toObjects(PrayerModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            if (prayers.isNotEmpty()) {
                dao.upsertPrayers(prayers.map {
                    PrayerEntity(it.id, it.prayerType, it.dayOrOrder.toInt(), it.timeHint, it.titleBt, it.titleId, it.titleEn, it.titleLa, it.bodyBt, it.bodyId, it.bodyEn, it.bodyLa)
                })
                syncedCount += prayers.size
            }

            val steps = db.collection("worship_steps").whereEqualTo("published", true).get().await()
                .toObjects(WorshipStepModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            if (steps.isNotEmpty()) {
                dao.upsertWorshipSteps(steps.map {
                    WorshipStepEntity(it.id, it.guideType, it.stepOrder.toInt(), it.part, it.role, it.posture, it.titleBt, it.titleId, it.titleEn, it.titleLa, it.bodyBt, it.bodyId, it.bodyEn, it.bodyLa)
                })
                syncedCount += steps.size
            }

            val docs = db.collection("magisterium_docs").whereEqualTo("published", true).get().await()
                .toObjects(MagisteriumDocModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            if (docs.isNotEmpty()) {
                dao.upsertMagisterium(docs.map {
                    MagisteriumDocEntity(it.id, it.munus, it.category, it.docCode, it.numberLabel, it.orderIndex.toInt(), it.section, it.titleBt, it.titleId, it.titleEn, it.titleLa, it.bodyBt, it.bodyId, it.bodyEn, it.bodyLa)
                })
                syncedCount += docs.size
            }

            val hymns = db.collection("hymns").whereEqualTo("published", true).get().await()
                .toObjects(HymnModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            if (hymns.isNotEmpty()) {
                dao.upsertHymns(hymns.map {
                    HymnEntity(it.id, it.book, it.number, it.orderIndex.toInt(), it.category, it.title, it.refrain, it.verses, it.languageCode, it.notes)
                })
                syncedCount += hymns.size
            }

            val anns = db.collection("announcements").whereEqualTo("published", true).get().await()
                .toObjects(AnnouncementModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            if (anns.isNotEmpty()) {
                dao.upsertAnnouncements(anns.map {
                    AnnouncementEntity(it.id, it.category, it.pinned, it.dateLabel, it.title, it.body, it.linkTarget)
                })
                syncedCount += anns.size
            }

            val cfgSnap = db.collection("app_config").document("public").get().await()
            if (cfgSnap.exists()) {
                cfgSnap.toObject(AppConfigModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.let {
                    dao.upsertAppConfig(AppConfigEntity("public", it.developerTitle, it.developerBody, it.contactInfo, it.offeringTitle, it.offeringBody, it.offeringDetails))
                }
            }

            val mediaAssets = db.collection("media_assets").whereEqualTo("published", true).get().await()
                .toObjects(MediaAssetModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            if (mediaAssets.isNotEmpty()) {
                dao.upsertMediaAssets(mediaAssets.map {
                    MediaAssetEntity(it.targetKey.ifBlank { it.id }, it.category, it.label, it.photoUrl, (it.updatedAt?.seconds ?: 0L) * 1000L)
                })
                syncedCount += mediaAssets.size
            }

            val cells = db.collection("sheet_cells").whereEqualTo("published", true).get().await()
                .toObjects(SheetCellBindingModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            if (cells.isNotEmpty()) {
                dao.upsertSheetCells(cells.map {
                    SheetCellBindingEntity(it.targetKey.ifBlank { it.id }, it.cellRef, it.gid, it.sheetUrl, it.label, it.resolvedValue, (it.updatedAt?.seconds ?: 0L) * 1000L)
                })
                syncedCount += cells.size
            }

            val favs = db.collection("users").document(uid).collection("favorites").get().await()
                .toObjects(FavoriteModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            if (favs.isNotEmpty()) {
                dao.upsertFavorites(favs.map {
                    FavoriteEntity(it.id, it.targetType, it.targetId, it.citation, it.snippet, it.note, (it.updatedAt?.seconds ?: 0L) * 1000L)
                })
            }

            val time = SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(Date())
            val msg = if (syncedCount > 0) "Tersinkron $syncedCount item · $time" else "Cloud siap (memakai data lokal) · $time"
            Result.success(msg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "syncFromCloud")
            Result.failure(e)
        }
    }

    // Favorites CRUD (optimistic local Room + owner-isolated Firestore)
    suspend fun toggleFavorite(
        targetType: String,
        targetId: String,
        citation: String,
        snippet: String,
        currentlySaved: Boolean
    ): Result<Boolean> {
        val docId = sanitizeId("${targetType}_${targetId}")
        val uid = auth?.currentUser?.uid
        return try {
            if (currentlySaved) {
                dao.deleteFavorite(docId)
                if (!uid.isNullOrBlank()) {
                    db.collection("users").document(uid).collection("favorites").document(docId).delete().await()
                }
                Result.success(false)
            } else {
                val now = System.currentTimeMillis()
                dao.upsertFavorite(FavoriteEntity(docId, targetType, targetId, citation, snippet, "", now))
                if (!uid.isNullOrBlank()) {
                    val payload = mapOf(
                        "userId" to uid,
                        "targetType" to targetType,
                        "targetId" to targetId.take(128),
                        "citation" to citation.take(200),
                        "snippet" to snippet.take(2000),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    db.collection("users").document(uid).collection("favorites").document(docId)
                        .set(payload).await()
                }
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${uid ?: "anon"}/favorites/$docId")
            Result.failure(e)
        }
    }

    // Rosary / Novena progress
    suspend fun saveProgress(trackType: String, trackKey: String, step: Int, total: Int): Result<Unit> {
        val docId = sanitizeId("${trackType}_${trackKey}")
        val uid = auth?.currentUser?.uid
        if (uid.isNullOrBlank()) return Result.success(Unit)
        return try {
            val payload = mapOf(
                "userId" to uid,
                "trackType" to trackType,
                "trackKey" to trackKey.take(80),
                "currentStep" to step.toLong(),
                "totalSteps" to total.toLong(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).collection("progress").document(docId)
                .set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/progress/$docId")
            Result.failure(e)
        }
    }

    // CSV preview & Admin batch import
    suspend fun previewCsv(url: String): Result<CsvParsePreview> = csvImporter.fetchAndParse(url)

    suspend fun importCsvToCloudAndLocal(
        name: String,
        targetType: String,
        subCategory: String,
        csvUrl: String,
        preview: CsvParsePreview
    ): Result<Int> = withContext(Dispatchers.IO) {
        val sourceId = sanitizeId("${targetType}_${name.lowercase(Locale.US)}")
        val hasCloudAdmin = isCurrentUserAdmin()
        try {
            if (hasCloudAdmin) requireUserId()
            var count = 0
            when (targetType) {
                "BIBLE_NAMES" -> {
                    val entities = mutableListOf<BibleBookEntity>()
                    preview.rows.forEachIndexed { idx, row ->
                        val code = (row["code"] ?: row["book_code"]).orEmpty().uppercase().trim()
                        if (code.isBlank()) return@forEachIndexed
                        val testament = row["testament"].orEmpty().uppercase().trim().ifBlank { "OT" }
                        val order = row["order_index"]?.toIntOrNull() ?: (idx + 1)
                        val chapters = row["chapter_count"]?.toIntOrNull()?.coerceAtLeast(1) ?: 1
                        val nameBt = row["name_bt"].orEmpty().trim()
                        val nameId = row["name_id"].orEmpty().trim().ifBlank { nameBt.ifBlank { code } }
                        val nameEn = row["name_en"].orEmpty().trim().ifBlank { nameId }
                        val nameLa = row["name_la"].orEmpty().trim().ifBlank { nameEn }
                        val payload = mapOf(
                            "code" to code,
                            "testament" to testament,
                            "orderIndex" to order.toLong(),
                            "chapterCount" to chapters.toLong(),
                            "nameBt" to nameBt.take(120),
                            "nameId" to nameId.take(120),
                            "nameEn" to nameEn.take(120),
                            "nameLa" to nameLa.take(120),
                            "published" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                        if (hasCloudAdmin && firestore != null) {
                            db.collection("bible_books").document(code).set(payload).await()
                        }
                        entities.add(BibleBookEntity(code, testament, order, chapters, nameBt, nameId, nameEn, nameLa))
                        count++
                    }
                    if (entities.isNotEmpty()) dao.upsertBooks(entities)
                }

                "BIBLE_BOOK" -> {
                    val entities = mutableListOf<BibleVerseEntity>()
                    preview.rows.forEach { row ->
                        val book = (row["book_code"] ?: subCategory).uppercase().trim()
                        val ch = row["chapter"]?.toIntOrNull() ?: return@forEach
                        val vs = row["verse"]?.toIntOrNull() ?: return@forEach
                        if (book.isBlank()) return@forEach
                        val id = sanitizeId("${book}_${ch}_${vs}")
                        val payload = mapOf(
                            "bookCode" to book,
                            "chapter" to ch.toLong(),
                            "verse" to vs.toLong(),
                            "heading" to row["heading"].orEmpty().take(240),
                            "textBt" to row["text_bt"].orEmpty().take(4000),
                            "textId" to row["text_id"].orEmpty().take(4000),
                            "textEn" to row["text_en"].orEmpty().take(4000),
                            "textLa" to row["text_la"].orEmpty().take(4000),
                            "published" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                        db.collection("bible_verses").document(id).set(payload).await()
                        entities.add(BibleVerseEntity(id, book, ch, vs, row["heading"].orEmpty(), row["text_bt"].orEmpty(), row["text_id"].orEmpty(), row["text_en"].orEmpty(), row["text_la"].orEmpty()))
                        count++
                    }
                    if (entities.isNotEmpty()) dao.upsertVerses(entities)
                }

                "DAILY_READINGS" -> {
                    val entities = mutableListOf<DailyReadingEntity>()
                    preview.rows.forEachIndexed { idx, row ->
                        val key = (row["date_or_key"] ?: "reading_$idx").trim()
                        val id = sanitizeId(key)
                        val color = normalizeColor(row["color"])
                        val sc = row["sunday_cycle"]?.uppercase()?.takeIf { it in listOf("A", "B", "C", "ALL") } ?: "ALL"
                        val wc = row["weekday_cycle"]?.uppercase()?.takeIf { it in listOf("I", "II", "ALL") } ?: "ALL"
                        val titleId = row["title_id"].orEmpty().ifBlank { row["title_bt"].orEmpty().ifBlank { key } }
                        val payload = mapOf(
                            "dateKey" to key.take(40),
                            "sundayCycle" to sc,
                            "weekdayCycle" to wc,
                            "season" to row["season"].orEmpty().take(80),
                            "color" to color,
                            "rank" to row["rank"].orEmpty().take(80),
                            "titleBt" to row["title_bt"].orEmpty().take(200),
                            "titleId" to titleId.take(200),
                            "titleEn" to row["title_en"].orEmpty().take(200),
                            "titleLa" to row["title_la"].orEmpty().take(200),
                            "explanation" to row["explanation"].orEmpty().take(4000),
                            "firstRef" to row["first_ref"].orEmpty().take(120),
                            "firstText" to row["first_text"].orEmpty().take(12000),
                            "psalmRef" to row["psalm_ref"].orEmpty().take(120),
                            "psalmText" to row["psalm_text"].orEmpty().take(8000),
                            "secondRef" to row["second_ref"].orEmpty().take(120),
                            "secondText" to row["second_text"].orEmpty().take(12000),
                            "gospelRef" to row["gospel_ref"].orEmpty().take(120),
                            "gospelText" to row["gospel_text"].orEmpty().take(12000),
                            "published" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                        db.collection("daily_readings").document(id).set(payload).await()
                        entities.add(DailyReadingEntity(id, key, sc, wc, row["season"].orEmpty(), color, row["rank"].orEmpty(), row["title_bt"].orEmpty(), titleId, row["title_en"].orEmpty(), row["title_la"].orEmpty(), row["explanation"].orEmpty(), row["first_ref"].orEmpty(), row["first_text"].orEmpty(), row["psalm_ref"].orEmpty(), row["psalm_text"].orEmpty(), row["second_ref"].orEmpty(), row["second_text"].orEmpty(), row["gospel_ref"].orEmpty(), row["gospel_text"].orEmpty()))
                        count++
                    }
                    if (entities.isNotEmpty()) dao.upsertReadings(entities)
                }

                "SAINTS" -> {
                    val entities = mutableListOf<SaintEntity>()
                    preview.rows.forEachIndexed { idx, row ->
                        val m = (row["month"]?.toIntOrNull() ?: 1).coerceIn(1, 12)
                        val d = (row["day"]?.toIntOrNull() ?: 1).coerceIn(1, 31)
                        val id = sanitizeId("saint_${m}_${d}_$idx")
                        val color = normalizeColor(row["color"])
                        val nameId = row["name_id"].orEmpty().ifBlank { "Santo $m/$d" }
                        val payload = mapOf(
                            "month" to m.toLong(),
                            "day" to d.toLong(),
                            "rank" to row["rank"].orEmpty().take(80),
                            "color" to color,
                            "nameBt" to row["name_bt"].orEmpty().take(160),
                            "nameId" to nameId.take(160),
                            "nameEn" to row["name_en"].orEmpty().take(160),
                            "nameLa" to row["name_la"].orEmpty().take(160),
                            "bioBt" to row["bio_bt"].orEmpty().take(6000),
                            "bioId" to row["bio_id"].orEmpty().take(6000),
                            "bioEn" to row["bio_en"].orEmpty().take(6000),
                            "bioLa" to row["bio_la"].orEmpty().take(6000),
                            "patronage" to row["patronage"].orEmpty().take(240),
                            "published" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                        db.collection("saints").document(id).set(payload).await()
                        entities.add(SaintEntity(id, m, d, row["rank"].orEmpty(), color, row["name_bt"].orEmpty(), nameId, row["name_en"].orEmpty(), row["name_la"].orEmpty(), row["bio_bt"].orEmpty(), row["bio_id"].orEmpty(), row["bio_en"].orEmpty(), row["bio_la"].orEmpty(), row["patronage"].orEmpty()))
                        count++
                    }
                    if (entities.isNotEmpty()) dao.upsertSaints(entities)
                }

                "PRAYERS" -> {
                    val entities = mutableListOf<PrayerEntity>()
                    preview.rows.forEachIndexed { idx, row ->
                        val id = sanitizeId(row["id"].orEmpty().ifBlank { "prayer_$idx" })
                        val type = row["type"]?.uppercase()?.takeIf { it in listOf("KUMPULAN_DOA", "ANGELUS", "REGINA_CAELI", "ROSARY", "NOVENA") } ?: "KUMPULAN_DOA"
                        val order = (row["day_or_order"]?.toIntOrNull() ?: idx).coerceIn(0, 500)
                        val titleId = row["title_id"].orEmpty().ifBlank { id }
                        val payload = mapOf(
                            "prayerType" to type,
                            "dayOrOrder" to order.toLong(),
                            "timeHint" to row["time_hint"].orEmpty().take(80),
                            "titleBt" to row["title_bt"].orEmpty().take(200),
                            "titleId" to titleId.take(200),
                            "titleEn" to row["title_en"].orEmpty().take(200),
                            "titleLa" to row["title_la"].orEmpty().take(200),
                            "bodyBt" to row["body_bt"].orEmpty().take(12000),
                            "bodyId" to row["body_id"].orEmpty().take(12000),
                            "bodyEn" to row["body_en"].orEmpty().take(12000),
                            "bodyLa" to row["body_la"].orEmpty().take(12000),
                            "published" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                        db.collection("prayers").document(id).set(payload).await()
                        entities.add(PrayerEntity(id, type, order, row["time_hint"].orEmpty(), row["title_bt"].orEmpty(), titleId, row["title_en"].orEmpty(), row["title_la"].orEmpty(), row["body_bt"].orEmpty(), row["body_id"].orEmpty(), row["body_en"].orEmpty(), row["body_la"].orEmpty()))
                        count++
                    }
                    if (entities.isNotEmpty()) dao.upsertPrayers(entities)
                }

                "WORSHIP_GUIDES" -> {
                    val entities = mutableListOf<WorshipStepEntity>()
                    preview.rows.forEachIndexed { idx, row ->
                        val gType = row["guide_type"]?.uppercase()?.takeIf { it in listOf("EUKARISTI", "LITURGI_SABDA", "TEKS_MISA") } ?: "EUKARISTI"
                        val order = (row["step_order"]?.toIntOrNull() ?: idx).coerceIn(0, 1000)
                        val id = sanitizeId("${gType}_${order}")
                        val role = row["role"]?.uppercase()?.takeIf { it in listOf("PRIEST", "LEADER", "PEOPLE", "ALL", "DEACON") } ?: "ALL"
                        val posture = row["posture"]?.uppercase()?.takeIf { it in listOf("STAND", "SIT", "KNEEL", "NONE") } ?: "NONE"
                        val part = row["part"].orEmpty().ifBlank { "Ibadat" }
                        val titleId = row["title_id"].orEmpty().ifBlank { part }
                        val payload = mapOf(
                            "guideType" to gType,
                            "stepOrder" to order.toLong(),
                            "part" to part.take(120),
                            "role" to role,
                            "posture" to posture,
                            "titleBt" to row["title_bt"].orEmpty().take(200),
                            "titleId" to titleId.take(200),
                            "titleEn" to row["title_en"].orEmpty().take(200),
                            "titleLa" to row["title_la"].orEmpty().take(200),
                            "bodyBt" to row["body_bt"].orEmpty().take(12000),
                            "bodyId" to row["body_id"].orEmpty().take(12000),
                            "bodyEn" to row["body_en"].orEmpty().take(12000),
                            "bodyLa" to row["body_la"].orEmpty().take(12000),
                            "published" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                        db.collection("worship_steps").document(id).set(payload).await()
                        entities.add(WorshipStepEntity(id, gType, order, part, role, posture, row["title_bt"].orEmpty(), titleId, row["title_en"].orEmpty(), row["title_la"].orEmpty(), row["body_bt"].orEmpty(), row["body_id"].orEmpty(), row["body_en"].orEmpty(), row["body_la"].orEmpty()))
                        count++
                    }
                    if (entities.isNotEmpty()) dao.upsertWorshipSteps(entities)
                }

                "MAGISTERIUM" -> {
                    val entities = mutableListOf<MagisteriumDocEntity>()
                    preview.rows.forEachIndexed { idx, row ->
                        val munus = row["munus"]?.uppercase()?.takeIf { it in listOf("DOCENDI", "REGENDI", "SANCTIFICANDI") } ?: "DOCENDI"
                        val docCode = row["doc_code"].orEmpty().ifBlank { "DOC" }
                        val num = row["number"].orEmpty().ifBlank { "${idx + 1}" }
                        val id = sanitizeId("${docCode}_${num}_$idx")
                        val category = row["category"].orEmpty().ifBlank { "DOCTRINE" }
                        val titleId = row["title_id"].orEmpty().ifBlank { "$docCode $num" }
                        val payload = mapOf(
                            "munus" to munus,
                            "category" to category.take(80),
                            "docCode" to docCode.take(40),
                            "numberLabel" to num.take(40),
                            "orderIndex" to idx.toLong(),
                            "section" to row["section"].orEmpty().take(160),
                            "titleBt" to row["title_bt"].orEmpty().take(200),
                            "titleId" to titleId.take(200),
                            "titleEn" to row["title_en"].orEmpty().take(200),
                            "titleLa" to row["title_la"].orEmpty().take(200),
                            "bodyBt" to row["body_bt"].orEmpty().take(12000),
                            "bodyId" to row["body_id"].orEmpty().take(12000),
                            "bodyEn" to row["body_en"].orEmpty().take(12000),
                            "bodyLa" to row["body_la"].orEmpty().take(12000),
                            "published" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                        db.collection("magisterium_docs").document(id).set(payload).await()
                        entities.add(MagisteriumDocEntity(id, munus, category, docCode, num, idx, row["section"].orEmpty(), row["title_bt"].orEmpty(), titleId, row["title_en"].orEmpty(), row["title_la"].orEmpty(), row["body_bt"].orEmpty(), row["body_id"].orEmpty(), row["body_en"].orEmpty(), row["body_la"].orEmpty()))
                        count++
                    }
                    if (entities.isNotEmpty()) dao.upsertMagisterium(entities)
                }

                "HYMNBOOK" -> {
                    val entities = mutableListOf<HymnEntity>()
                    preview.rows.forEachIndexed { idx, row ->
                        val book = row["book"]?.uppercase()?.takeIf { it in listOf("PUJI_SYUKUR", "MADAH_BAKTI", "BETK") }
                            ?: subCategory.uppercase().takeIf { it in listOf("PUJI_SYUKUR", "MADAH_BAKTI", "BETK") }
                            ?: "PUJI_SYUKUR"
                        val num = row["number"].orEmpty().ifBlank { "${idx + 1}" }
                        val id = sanitizeId("${book}_$num")
                        val title = row["title"].orEmpty().ifBlank { "Lagu $num" }
                        val verses = row["verses"].orEmpty().ifBlank { title }
                        val payload = mapOf(
                            "book" to book,
                            "number" to num.take(20),
                            "orderIndex" to (num.filter { it.isDigit() }.toIntOrNull() ?: idx).toLong(),
                            "category" to row["category"].orEmpty().take(80),
                            "title" to title.take(200),
                            "refrain" to row["refrain"].orEmpty().take(3000),
                            "verses" to verses.take(16000),
                            "languageCode" to row["language_code"].orEmpty().ifBlank { if (book == "BETK") "bt" else "id" }.take(12),
                            "notes" to row["notes"].orEmpty().take(500),
                            "published" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                        db.collection("hymns").document(id).set(payload).await()
                        entities.add(HymnEntity(id, book, num, num.filter { it.isDigit() }.toIntOrNull() ?: idx, row["category"].orEmpty(), title, row["refrain"].orEmpty(), verses, row["language_code"].orEmpty(), row["notes"].orEmpty()))
                        count++
                    }
                    if (entities.isNotEmpty()) dao.upsertHymns(entities)
                }

                "ANNOUNCEMENTS" -> {
                    val entities = mutableListOf<AnnouncementEntity>()
                    preview.rows.forEachIndexed { idx, row ->
                        val id = sanitizeId(row["id"].orEmpty().ifBlank { "ann_$idx" })
                        val pinned = row["pinned"].equals("true", ignoreCase = true) || row["pinned"] == "1"
                        val category = row["category"].orEmpty().ifBlank { "Pengumuman" }
                        val dateLabel = row["date"].orEmpty().ifBlank { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()) }
                        val title = row["title"].orEmpty().ifBlank { "Pengumuman" }
                        val body = row["body"].orEmpty().ifBlank { title }
                        val payload = mapOf(
                            "category" to category.take(60),
                            "pinned" to pinned,
                            "dateLabel" to dateLabel.take(60),
                            "title" to title.take(200),
                            "body" to body.take(8000),
                            "linkTarget" to row["link_target"].orEmpty().take(200),
                            "published" to true,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                        db.collection("announcements").document(id).set(payload).await()
                        entities.add(AnnouncementEntity(id, category, pinned, dateLabel, title, body, row["link_target"].orEmpty()))
                        count++
                    }
                    if (entities.isNotEmpty()) dao.upsertAnnouncements(entities)
                }

                "MEDIA_PHOTOS" -> {
                    val entities = mutableListOf<MediaAssetEntity>()
                    preview.rows.forEach { row ->
                        val targetKey = row["target_key"].orEmpty().trim()
                        val photoUrl = SheetCellEngine.validateHttpsImageUrl(row["photo_url"].orEmpty()) ?: return@forEach
                        if (targetKey.isBlank() || photoUrl.isBlank()) return@forEach
                        val category = normalizeMediaCategory(row["category"])
                        val label = row["label"].orEmpty().ifBlank { targetKey }.take(200)
                        val id = sanitizeId(targetKey)
                        if (hasCloudAdmin && photoUrl.startsWith("https://")) {
                            db.collection("media_assets").document(id).set(
                                mapOf(
                                    "targetKey" to targetKey.take(120),
                                    "category" to category,
                                    "label" to label,
                                    "photoUrl" to photoUrl.take(1000),
                                    "published" to true,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            ).await()
                        }
                        entities.add(MediaAssetEntity(targetKey.take(120), category, label, photoUrl.take(1000)))
                        count++
                    }
                    if (entities.isNotEmpty()) dao.upsertMediaAssets(entities)
                }

                "SHEET_CELLS" -> {
                    val entities = mutableListOf<SheetCellBindingEntity>()
                    preview.rows.forEach { row ->
                        val targetKey = row["target_key"].orEmpty().trim()
                        val cellRef = row["cell_ref"].orEmpty().trim().uppercase()
                        if (targetKey.isBlank() || cellRef.isBlank()) return@forEach
                        val gid = row["gid"].orEmpty().trim().ifBlank { "0" }
                        val label = row["label"].orEmpty().ifBlank { targetKey }.take(200)
                        val resolved = row["value"].orEmpty().take(8000)
                        val id = sanitizeId(targetKey)
                        if (hasCloudAdmin) {
                            db.collection("sheet_cells").document(id).set(
                                mapOf(
                                    "targetKey" to targetKey.take(120),
                                    "cellRef" to cellRef.take(16),
                                    "gid" to gid.take(24),
                                    "sheetUrl" to SheetCellEngine.toCsvExportUrl(csvUrl, gid).take(1000),
                                    "label" to label,
                                    "resolvedValue" to resolved,
                                    "published" to true,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            ).await()
                        }
                        entities.add(SheetCellBindingEntity(targetKey.take(120), cellRef.take(16), gid.take(24), csvUrl.take(1000), label, resolved))
                        count++
                    }
                    if (entities.isNotEmpty()) dao.upsertSheetCells(entities)
                }
            }

            // Record sheet source registry (cloud admin only)
            if (hasCloudAdmin) {
                val sourceDoc = db.collection("sheet_sources").document(sourceId)
                val existing = sourceDoc.get().await()
                val statusMsg = "Berhasil sinkron $count baris"
                if (existing.exists()) {
                    sourceDoc.update(
                        mapOf(
                            "name" to name.take(120),
                            "targetType" to targetType,
                            "subCategory" to subCategory.take(64),
                            "csvUrl" to csvUrl.take(1000),
                            "rowCount" to count.toLong(),
                            "lastStatus" to statusMsg,
                            "lastSyncedAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    sourceDoc.set(
                        mapOf(
                            "name" to name.take(120),
                            "targetType" to targetType,
                            "subCategory" to subCategory.take(64),
                            "csvUrl" to csvUrl.take(1000),
                            "rowCount" to count.toLong(),
                            "lastStatus" to statusMsg,
                            "lastSyncedAt" to FieldValue.serverTimestamp(),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "sheet_sources/$sourceId")
            Result.failure(e)
        }
    }

    suspend fun deleteSheetSource(sourceId: String): Result<Unit> = try {
        requireUserId()
        db.collection("sheet_sources").document(sourceId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "sheet_sources/$sourceId")
        Result.failure(e)
    }

    suspend fun quickPublishAnnouncement(title: String, category: String, body: String, pinned: Boolean): Result<Unit> {
        val id = sanitizeId("ann_${System.currentTimeMillis()}")
        val dateLabel = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        return try {
            requireUserId()
            val payload = mapOf(
                "category" to category.take(60),
                "pinned" to pinned,
                "dateLabel" to dateLabel,
                "title" to title.take(200),
                "body" to body.take(8000),
                "linkTarget" to "",
                "published" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("announcements").document(id).set(payload).await()
            dao.upsertAnnouncements(listOf(AnnouncementEntity(id, category, pinned, dateLabel, title, body, "")))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "announcements/$id")
            Result.failure(e)
        }
    }

    suspend fun updateAppConfig(config: AppConfigEntity): Result<Unit> = try {
        requireUserId()
        val payload = mapOf(
            "developerTitle" to config.developerTitle.take(160),
            "developerBody" to config.developerBody.take(4000),
            "contactInfo" to config.contactInfo.take(500),
            "offeringTitle" to config.offeringTitle.take(160),
            "offeringBody" to config.offeringBody.take(4000),
            "offeringDetails" to config.offeringDetails.take(2000),
            "published" to true,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("app_config").document("public").set(payload).await()
        dao.upsertAppConfig(config)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "app_config/public")
        Result.failure(e)
    }

    suspend fun saveMediaAsset(
        targetKey: String,
        category: String,
        label: String,
        photoUrl: String
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        val cleanKey = targetKey.trim().take(120)
        val validUrl = SheetCellEngine.validateHttpsImageUrl(photoUrl)
            ?: return@withContext Result.failure(IllegalArgumentException("Gunakan URL https:// atau pilih foto lokal."))
        if (cleanKey.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Kunci target foto wajib diisi."))
        }
        val normCat = normalizeMediaCategory(category)
        try {
            if (validUrl.isBlank()) {
                dao.deleteMediaAsset(cleanKey)
                if (isCurrentUserAdmin()) {
                    db.collection("media_assets").document(sanitizeId(cleanKey)).delete().await()
                }
                return@withContext Result.success(false)
            }
            val entity = MediaAssetEntity(cleanKey, normCat, label.trim().ifBlank { cleanKey }.take(200), validUrl)
            dao.upsertMediaAsset(entity)
            val syncedCloud = isCurrentUserAdmin() && validUrl.startsWith("https://")
            if (syncedCloud) {
                db.collection("media_assets").document(sanitizeId(cleanKey)).set(
                    mapOf(
                        "targetKey" to cleanKey,
                        "category" to normCat,
                        "label" to entity.label,
                        "photoUrl" to validUrl,
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(syncedCloud)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "media_assets/${sanitizeId(cleanKey)}")
            Result.failure(e)
        }
    }

    suspend fun deleteMediaAsset(targetKey: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            dao.deleteMediaAsset(targetKey)
            if (isCurrentUserAdmin()) {
                db.collection("media_assets").document(sanitizeId(targetKey)).delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "media_assets/${sanitizeId(targetKey)}")
            Result.failure(e)
        }
    }

    suspend fun saveSheetCellBinding(
        targetKey: String,
        cellRef: String,
        gid: String,
        sheetUrl: String,
        label: String,
        resolvedValue: String
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        val cleanKey = targetKey.trim().take(120)
        val cleanRef = cellRef.trim().uppercase().take(16)
        val cleanGid = gid.trim().ifBlank { "0" }.take(24)
        if (cleanKey.isBlank() || SheetCellEngine.parseCellRef(cleanRef) == null) {
            return@withContext Result.failure(IllegalArgumentException("Format sel tidak valid (contoh: C45)."))
        }
        try {
            val entity = SheetCellBindingEntity(
                targetKey = cleanKey,
                cellRef = cleanRef,
                gid = cleanGid,
                sheetUrl = sheetUrl.trim().take(1000),
                label = label.trim().ifBlank { cleanKey }.take(200),
                resolvedValue = resolvedValue.take(8000)
            )
            dao.upsertSheetCell(entity)
            val syncedCloud = isCurrentUserAdmin()
            if (syncedCloud) {
                db.collection("sheet_cells").document(sanitizeId(cleanKey)).set(
                    mapOf(
                        "targetKey" to cleanKey,
                        "cellRef" to cleanRef,
                        "gid" to cleanGid,
                        "sheetUrl" to entity.sheetUrl,
                        "label" to entity.label,
                        "resolvedValue" to entity.resolvedValue,
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(syncedCloud)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "sheet_cells/${sanitizeId(cleanKey)}")
            Result.failure(e)
        }
    }

    suspend fun deleteSheetCellBinding(targetKey: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            dao.deleteSheetCell(targetKey)
            if (isCurrentUserAdmin()) {
                db.collection("sheet_cells").document(sanitizeId(targetKey)).delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "sheet_cells/${sanitizeId(targetKey)}")
            Result.failure(e)
        }
    }

    suspend fun refreshCellBindingsFromList(
        bindings: List<SheetCellBindingEntity>,
        defaultSheetUrl: String
    ): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val grouped = bindings.groupBy { (it.sheetUrl.ifBlank { defaultSheetUrl }) to it.gid.ifBlank { "0" } }
            var count = 0
            val updatedEntities = mutableListOf<SheetCellBindingEntity>()
            for ((urlAndGid, group) in grouped) {
                val (url, gid) = urlAndGid
                val grid = SheetCellEngine.fetchGrid(url, gid).getOrElse { return@withContext Result.failure(it) }
                for (b in group) {
                    val v = SheetCellEngine.lookupCell(grid, b.cellRef) ?: continue
                    val next = b.copy(resolvedValue = v.take(8000), updatedAtMillis = System.currentTimeMillis())
                    updatedEntities.add(next)
                    if (isCurrentUserAdmin()) {
                        db.collection("sheet_cells").document(sanitizeId(next.targetKey)).set(
                            mapOf(
                                "targetKey" to next.targetKey,
                                "cellRef" to next.cellRef,
                                "gid" to next.gid,
                                "sheetUrl" to next.sheetUrl,
                                "label" to next.label,
                                "resolvedValue" to next.resolvedValue,
                                "published" to true,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                    count++
                }
            }
            if (updatedEntities.isNotEmpty()) {
                dao.upsertSheetCells(updatedEntities)
            }
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun normalizeMediaCategory(raw: String?): String = when (raw?.uppercase()?.trim()) {
        "CALENDAR_DAY", "READING", "HYMN_BOOK", "HYMN", "PRAYER", "MAGISTERIUM", "ANNOUNCEMENT", "WORSHIP", "BERANDA_BANNER" -> raw.uppercase().trim()
        else -> "CALENDAR_DAY"
    }

    private fun normalizeColor(raw: String?): String = when (raw?.uppercase()?.trim()) {
        "HIJAU", "GREEN" -> "HIJAU"
        "UNGU", "VIOLET", "PURPLE" -> "UNGU"
        "MERAH", "RED" -> "MERAH"
        "MERAH_MUDA", "ROSE", "PINK" -> "MERAH_MUDA"
        else -> "PUTIH"
    }

    private fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "doc_1" }
}
