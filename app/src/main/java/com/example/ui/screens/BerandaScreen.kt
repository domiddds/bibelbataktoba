package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.audio.TtsPlaybackState
import com.example.data.AppLanguage
import com.example.data.LiturgicalDayInfo
import com.example.data.pickLocalized
import com.example.data.local.AnnouncementEntity
import com.example.data.local.BibleVerseEntity
import com.example.data.local.DailyReadingEntity
import com.example.data.local.SaintEntity
import com.example.ui.AppRoute
import com.example.ui.components.LanguagePillBar
import com.example.ui.components.shareText
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiterataFontFamily
import com.example.ui.theme.LocalSanctuaryColors
import com.example.ui.theme.LoraFontFamily
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

private data class ReadingPopupData(val label: String, val reference: String, val body: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BerandaScreen(
    liturgicalDay: LiturgicalDayInfo,
    reading: DailyReadingEntity?,
    saint: SaintEntity?,
    dailyVerse: BibleVerseEntity?,
    announcements: List<AnnouncementEntity>,
    language: AppLanguage,
    favoriteIds: Set<String>,
    ttsState: TtsPlaybackState,
    nestedScrollConnection: NestedScrollConnection,
    onLanguageChange: (AppLanguage) -> Unit,
    onOpenDrawer: () -> Unit,
    onNavigate: (AppRoute) -> Unit,
    onListenReadings: () -> Unit,
    onStopAudio: () -> Unit,
    onNextAudio: () -> Unit,
    onCycleSpeed: () -> Unit,
    onToggleFavorite: (type: String, id: String, citation: String, snippet: String) -> Unit
) {
    val context = LocalContext.current
    val extra = LocalSanctuaryColors.current
    val user = Firebase.auth.currentUser
    val displayName = user?.displayName?.takeIf { it.isNotBlank() } ?: "Sahabat Beriman"
    val photoUrl = user?.photoUrl?.toString()
    val initials = displayName.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }

    var showLiturgicalDetail by remember { mutableStateOf(false) }
    var activeReadingPopup by remember { mutableStateOf<ReadingPopupData?>(null) }

    val colorLabel = when (language) {
        AppLanguage.BATAK_TOBA -> extra.liturgical.labelBt
        AppLanguage.ENGLISH -> extra.liturgical.labelEn
        AppLanguage.LATIN -> extra.liturgical.labelLa
        else -> extra.liturgical.labelId
    }
    val greeting = when (language) {
        AppLanguage.BATAK_TOBA -> "Horas & Dame,"
        AppLanguage.ENGLISH -> "Grace and Peace,"
        AppLanguage.LATIN -> "Pax Domini,"
        else -> "Berkah Dalem,"
    }
    val feastTitle = if (reading != null) {
        pickLocalized(language, reading.titleBt, reading.titleId, reading.titleEn, reading.titleLa)
    } else {
        liturgicalDay.defaultTitleId
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(nestedScrollConnection)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Top Greeting Header matching reference mockup
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = greeting,
                            fontFamily = InterFontFamily,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = displayName,
                            fontFamily = LoraFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            lineHeight = 29.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                // Circular avatar ringed in daily liturgical color — opens swipe drawer/profile
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .border(2.dp, extra.activeAccent, CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { onOpenDrawer() }
                        .testTag("beranda_avatar_menu")
                ) {
                    if (!photoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = "Buka menu dan profil",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = initials.ifBlank { "BK" },
                            fontFamily = LoraFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = extra.activeAccent
                        )
                    }
                }
            }
        }

        // 2. Hero Liturgical Calendar Card filled directly with daily liturgical color
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = extra.liturgical.heroFill,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .clickable { showLiturgicalDetail = true }
                    .testTag("hero_liturgical_card")
            ) {
                Column(modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(extra.liturgical.heroAccentDot)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "KALENDER LITURGI",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 1.1.sp,
                            color = extra.liturgical.heroInkMuted
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = feastTitle,
                        fontFamily = LoraFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        lineHeight = 32.sp,
                        color = extra.liturgical.heroInk
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = liturgicalDay.formattedDateId,
                        fontFamily = InterFontFamily,
                        fontSize = 15.sp,
                        color = extra.liturgical.heroInk
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = "Warna liturgi",
                            tint = extra.liturgical.heroAccentDot,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = "Warna liturgi $colorLabel",
                            fontFamily = InterFontFamily,
                            fontSize = 14.sp,
                            color = extra.liturgical.heroInkMuted
                        )
                    }

                    // Saint, feast, or celebration of the day based on Calendarium Romanum
                    val celebName = if (saint != null) {
                        pickLocalized(language, saint.nameBt, saint.nameId, saint.nameEn, saint.nameLa)
                    } else {
                        liturgicalDay.romanCelebrationId.ifBlank { feastTitle }
                    }
                    val celebRank = saint?.rank?.takeIf { it.isNotBlank() } ?: liturgicalDay.rank
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = extra.liturgical.heroInk.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth().testTag("beranda_roman_celebration_row")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = feastDrawableResFor(liturgicalDay.feastArtKey)),
                                contentDescription = celebName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.5.dp, extra.liturgical.heroInk.copy(alpha = 0.22f), RoundedCornerShape(12.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = celebRank.uppercase(),
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.8.sp,
                                    color = extra.liturgical.heroInkMuted
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = celebName,
                                    fontFamily = LoraFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    lineHeight = 20.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    color = extra.liturgical.heroInk
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Lihat keterangan",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        textDecoration = TextDecoration.Underline,
                        color = extra.liturgical.heroInk,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .defaultMinSize(minHeight = 48.dp)
                            .clickable { showLiturgicalDetail = true }
                            .wrapContentHeight(Alignment.CenterVertically)
                            .testTag("lihat_keterangan_link")
                    )
                }
            }
        }

        // 3. Elevated Dark "Bacaan Hari Ini" Card matching reference mockup
        item {
            val activeReading = reading
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, extra.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .testTag("bacaan_hari_ini_card")
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
                    Text(
                        text = "Bacaan Hari Ini",
                        fontFamily = LoraFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = extra.border, thickness = 1.dp)

                    val firstRef = activeReading?.firstRef?.ifBlank { "1Yoh 2:3-11" } ?: "1Yoh 2:3-11"
                    val psalmRef = activeReading?.psalmRef?.ifBlank { "Mzm 96:1-2a, 2b-3, 5b-6" } ?: "Mzm 96:1-2a, 2b-3, 5b-6"
                    val secondRef = activeReading?.secondRef.orEmpty()
                    val gospelRef = activeReading?.gospelRef?.ifBlank { "Luk 2:22-35" } ?: "Luk 2:22-35"

                    ReadingListRow("Bacaan I", firstRef) {
                        activeReadingPopup = ReadingPopupData(
                            "Bacaan I", firstRef,
                            activeReading?.firstText.orEmpty().ifBlank { "Bacaan pertama tersedia setelah sinkronisasi CSV." }
                        )
                    }
                    HorizontalDivider(color = extra.border, thickness = 1.dp)
                    ReadingListRow("Mazmur", psalmRef) {
                        activeReadingPopup = ReadingPopupData(
                            "Mazmur Tanggapan", psalmRef,
                            activeReading?.psalmText.orEmpty().ifBlank { "Mazmur tanggapan tersedia setelah sinkronisasi CSV." }
                        )
                    }
                    if (secondRef.isNotBlank()) {
                        HorizontalDivider(color = extra.border, thickness = 1.dp)
                        ReadingListRow("Bacaan II", secondRef) {
                            activeReadingPopup = ReadingPopupData(
                                "Bacaan II", secondRef,
                                activeReading?.secondText.orEmpty()
                            )
                        }
                    }
                    HorizontalDivider(color = extra.border, thickness = 1.dp)
                    ReadingListRow("Injil", gospelRef) {
                        activeReadingPopup = ReadingPopupData(
                            "Injil Suci", gospelRef,
                            activeReading?.gospelText.orEmpty().ifBlank { "Teks Injil tersedia setelah sinkronisasi CSV." }
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    // Outlined "Dengarkan bacaan" button powered by real offline TTS
                    OutlinedButton(
                        onClick = onListenReadings,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, if (ttsState.isPlaying) extra.activeAccent else extra.border),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = extra.activeAccent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("dengarkan_bacaan_button")
                    ) {
                        Icon(
                            imageVector = if (ttsState.isPlaying) Icons.Rounded.Stop else Icons.Rounded.Headphones,
                            contentDescription = "Dengarkan bacaan",
                            tint = extra.activeAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = if (ttsState.isPlaying) "Hentikan bacaan (${ttsState.currentLabel})" else "Dengarkan bacaan",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = extra.activeAccent
                        )
                    }

                    // Active mini TTS controller
                    AnimatedVisibility(visible = ttsState.isPlaying || ttsState.statusMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ttsState.statusMessage ?: "Membacakan: ${ttsState.currentLabel} · ${ttsState.currentRef}",
                                        fontFamily = InterFontFamily,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (ttsState.isPlaying) {
                                    TextButton(onClick = onCycleSpeed) {
                                        Text("${ttsState.speed}x", color = extra.activeAccent, fontSize = 12.sp)
                                    }
                                    IconButton(onClick = onNextAudio) {
                                        Icon(Icons.Rounded.SkipNext, contentDescription = "Berikutnya", tint = extra.activeAccent)
                                    }
                                    IconButton(onClick = onStopAudio) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Tutup audio", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Below the fold: Ayat Hari Ini with instant ID · BT · EN · LA switcher
        if (dailyVerse != null) {
            item {
                val verseText = pickLocalized(
                    language, dailyVerse.textBt, dailyVerse.textId, dailyVerse.textEn, dailyVerse.textLa
                )
                val citation = "${dailyVerse.bookCode} ${dailyVerse.chapter}:${dailyVerse.verse}"
                val isFav = favoriteIds.contains("VERSE_${dailyVerse.id}")
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Ayat Hari Ini",
                                fontFamily = LoraFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row {
                                IconButton(
                                    onClick = { onToggleFavorite("VERSE", dailyVerse.id, citation, verseText) },
                                    modifier = Modifier.testTag("daily_verse_fav_button")
                                ) {
                                    Icon(
                                        if (isFav) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = "Simpan ayat",
                                        tint = if (isFav) extra.activeAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { shareText(context, citation, "\"$verseText\" — $citation") },
                                    modifier = Modifier.testTag("daily_verse_share_button")
                                ) {
                                    Icon(
                                        Icons.Rounded.Share,
                                        contentDescription = "Bagikan ayat",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        LanguagePillBar(selected = language, onSelect = onLanguageChange)
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "“$verseText”",
                            fontFamily = LiterataFontFamily,
                            fontSize = 17.sp,
                            lineHeight = 27.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "$citation · ${language.displayName}",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = extra.activeAccent
                        )
                    }
                }
            }
        }

        // 5. Quick Worship & Hymnal Shortcuts
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Akses Cepat Ibadah",
                    fontFamily = LoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickShortcutCard(
                        title = if (liturgicalDay.isEasterSeason) "Regina Caeli" else "Angelus",
                        subtitle = "06 · 12 · 18",
                        icon = Icons.Rounded.NotificationsActive,
                        onClick = { onNavigate(AppRoute.KumpulanDoa) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickShortcutCard(
                        title = "Teks Misa",
                        subtitle = "4 Bahasa",
                        icon = Icons.Rounded.Church,
                        onClick = { onNavigate(AppRoute.WorshipGuide("TEKS_MISA")) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickShortcutCard(
                        title = "Buku Lagu BETK",
                        subtitle = "PS · MB · BETK",
                        icon = Icons.Rounded.QueueMusic,
                        onClick = { onNavigate(AppRoute.BukuLagu("BETK")) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickShortcutCard(
                        title = "Kalender Liturgi",
                        subtitle = "Thn ${liturgicalDay.sundayCycle} / ${liturgicalDay.weekdayCycle}",
                        icon = Icons.Rounded.CalendarMonth,
                        onClick = { onNavigate(AppRoute.KalenderLiturgi) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 6. Latest Announcement Card
        val latest = announcements.firstOrNull()
        if (latest != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                        .clickable { onNavigate(AppRoute.Pengumuman) }
                        .testTag("beranda_pengumuman_card")
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Campaign,
                                contentDescription = null,
                                tint = extra.activeAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Pengumuman · ${latest.dateLabel}",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = extra.activeAccent
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = latest.title,
                            fontFamily = LoraFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = latest.body,
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    // Modal Sheet: Liturgical Explanation ("Lihat keterangan")
    if (showLiturgicalDetail) {
        ModalBottomSheet(
            onDismissRequest = { showLiturgicalDetail = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .padding(bottom = 28.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = extra.liturgical.heroFill
                ) {
                    Text(
                        text = "${liturgicalDay.rank} · Warna $colorLabel",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = extra.liturgical.heroInk,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = feastTitle,
                    fontFamily = LoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 23.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${liturgicalDay.formattedDateId} · Tahun ${liturgicalDay.sundayCycle} / Siklus ${liturgicalDay.weekdayCycle}",
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp,
                    color = extra.activeAccent
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = reading?.explanation?.ifBlank { liturgicalDay.explanation } ?: liturgicalDay.explanation,
                    fontFamily = LiterataFontFamily,
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Arti Warna Liturgi: ${extra.liturgical.meaningId}",
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (saint != null) {
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = extra.border)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Santo/Santa Hari Ini",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = extra.activeAccent
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = pickLocalized(language, saint.nameBt, saint.nameId, saint.nameEn, saint.nameLa),
                        fontFamily = LoraFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = pickLocalized(language, saint.bioBt, saint.bioId, saint.bioEn, saint.bioLa),
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = {
                        showLiturgicalDetail = false
                        onNavigate(AppRoute.KalenderLiturgi)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extra.activeAccent,
                        contentColor = extra.onActiveAccent
                    ),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Buka Kalender Liturgi Bulanan", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    // Modal Sheet: Reading Detail Popup (Bacaan I / Mazmur / Bacaan II / Injil)
    activeReadingPopup?.let { popup ->
        ModalBottomSheet(
            onDismissRequest = { activeReadingPopup = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .padding(bottom = 32.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = popup.label,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = extra.activeAccent
                        )
                        Text(
                            text = popup.reference,
                            fontFamily = LoraFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = {
                        shareText(context, "${popup.label} (${popup.reference})", "${popup.reference}\n\n${popup.body}")
                    }) {
                        Icon(Icons.Rounded.Share, contentDescription = "Bagikan bacaan", tint = extra.activeAccent)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = popup.body,
                    fontFamily = LiterataFontFamily,
                    fontSize = 17.sp,
                    lineHeight = 28.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(20.dp))
                OutlinedButton(
                    onClick = {
                        activeReadingPopup = null
                        onListenReadings()
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, extra.activeAccent),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.Headphones, contentDescription = null, tint = extra.activeAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Dengarkan bacaan hari ini", color = extra.activeAccent, fontFamily = InterFontFamily)
                }
            }
        }
    }
}

@Composable
private fun ReadingListRow(
    label: String,
    reference: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(102.dp)
        )
        Text(
            text = reference,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = "Buka $label",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun QuickShortcutCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalSanctuaryColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extra.border),
        modifier = modifier
            .defaultMinSize(minHeight = 76.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(extra.activeAccent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = extra.activeAccent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
