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
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import com.example.audio.TtsPlaybackState
import com.example.data.AppLanguage
import com.example.data.LiturgicalDayInfo
import com.example.data.pickLocalized
import com.example.data.local.AnnouncementEntity
import com.example.data.local.BibleVerseEntity
import com.example.data.local.DailyReadingEntity
import com.example.data.local.SaintEntity
import com.example.ui.AppRoute
import com.example.ui.AppStrings
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import com.example.ui.components.LanguageDropdownButton
import com.example.ui.components.LiturgicalIcons
import com.example.ui.components.shareText
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiterataFontFamily
import com.example.ui.theme.LocalSanctuaryColors
import com.example.ui.theme.LoraFontFamily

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
    latinIncludeIndonesian: Boolean,
    profileName: String,
    profilePhotoUrl: String,
    favoriteIds: Set<String>,
    ttsState: TtsPlaybackState,
    mediaByKey: Map<String, String> = emptyMap(),
    cellsByKey: Map<String, String> = emptyMap(),
    nestedScrollConnection: NestedScrollConnection,
    onLanguageChange: (AppLanguage) -> Unit,
    onToggleLatinIncludeIndonesian: (Boolean) -> Unit,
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
    val displayName = profileName.ifBlank { "Sahabat Beriman" }
    val showIdSub = language == AppLanguage.LATIN && latinIncludeIndonesian
    val initials = displayName.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }

    var activeReadingPopup by remember { mutableStateOf<ReadingPopupData?>(null) }

    val colorLabel = AppStrings.liturgicalColorOnly(extra.liturgical.code, language)
    val rankLabel = AppStrings.liturgicalRankLabel(liturgicalDay.rank, language)
    val cycleLabel = AppStrings.liturgicalCycleShort(liturgicalDay.sundayCycle, liturgicalDay.weekdayCycle, language)
    val greeting = AppStrings.greeting(language)
    val baseFeastTitle = if (reading != null) {
        pickLocalized(language, reading.titleBt, reading.titleId, reading.titleEn, reading.titleLa)
    } else {
        liturgicalDay.defaultTitleId
    }
    val feastTitle = cellsByKey["beranda.title_id"]?.takeIf { it.isNotBlank() } ?: baseFeastTitle
    val displayedDate = cellsByKey["beranda.date_label"]?.takeIf { it.isNotBlank() } ?: liturgicalDay.formattedDateId
    val customDayPhoto = mediaByKey["day:${liturgicalDay.dateKey}"].orEmpty()
    val bannerPhoto = mediaByKey["home:hero"].orEmpty()

    var dragAccum by remember { mutableFloatStateOf(0f) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(nestedScrollConnection)
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccum = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        dragAccum += dragAmount
                    },
                    onDragEnd = {
                        if (dragAccum < -110f) {
                            onOpenDrawer()
                        }
                        dragAccum = 0f
                    }
                )
            }
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Top Header: [Menu] [Profile Avatar] [Greeting + Name] ........ [Language Dropdown]
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .heightIn(min = 56.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.offset(x = (-12).dp).testTag("beranda_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = "Buka Menu",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    // Circular avatar next to menu, before greeting — opens Profile screen
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset(x = (-8).dp)
                            .size(40.dp)
                            .clip(CircleShape)
                            .border(2.dp, extra.activeAccent, CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { onNavigate(AppRoute.Profile) }
                            .testTag("beranda_avatar_menu")
                    ) {
                        if (profilePhotoUrl.isNotBlank()) {
                            AsyncImage(
                                model = profilePhotoUrl,
                                contentDescription = "Buka profil",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = initials.ifBlank { "BK" },
                                fontFamily = LoraFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = extra.activeAccent
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f).offset(x = (-2).dp)) {
                        Text(
                            text = greeting,
                            fontFamily = InterFontFamily,
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = displayName,
                            fontFamily = LoraFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            lineHeight = 21.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = extra.activeAccent
                        )
                    }
                }
                Spacer(Modifier.width(6.dp))
                LanguageDropdownButton(
                    selectedLanguage = language,
                    latinIncludeIndonesian = latinIncludeIndonesian,
                    onSelectLanguage = onLanguageChange,
                    onToggleLatinIncludeIndonesian = onToggleLatinIncludeIndonesian
                )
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
                    .clickable { onNavigate(AppRoute.KalenderLiturgi) }
                    .testTag("hero_liturgical_card")
            ) {
                Column(modifier = Modifier.padding(horizontal = 22.dp, vertical = 20.dp)) {
                    // Top Row: Left = KALENDER LITURGI (single line) + smaller Tahun/Siklus with cross-cycle icon below; Right = 2-line Rank · / Color badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(extra.liturgical.heroAccentDot)
                                )
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    text = "KALENDER LITURGI",
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    letterSpacing = 0.8.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    color = extra.liturgical.heroInkMuted
                                )
                            }
                            Spacer(Modifier.height(3.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 15.dp)
                            ) {
                                Icon(
                                    imageVector = LiturgicalIcons.LiturgicalCycle,
                                    contentDescription = null,
                                    tint = extra.liturgical.heroInkMuted.copy(alpha = 0.9f),
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = cycleLabel,
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 10.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = extra.liturgical.heroInkMuted.copy(alpha = 0.9f)
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = extra.liturgical.heroInk.copy(alpha = 0.1f)
                        ) {
                            val tightStyle = TextStyle(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.5.sp,
                                lineHeight = 11.sp,
                                color = extra.liturgical.heroInk,
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            )
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(0.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "$rankLabel ·",
                                    style = tightStyle,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = colorLabel,
                                    style = tightStyle.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    if (bannerPhoto.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        AsyncImage(
                            model = bannerPhoto,
                            contentDescription = feastTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(136.dp)
                                .clip(RoundedCornerShape(16.dp))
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
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = displayedDate,
                        fontFamily = InterFontFamily,
                        fontSize = 15.sp,
                        color = extra.liturgical.heroInk
                    )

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
                            if (customDayPhoto.isNotBlank()) {
                                AsyncImage(
                                    model = customDayPhoto,
                                    contentDescription = celebName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(58.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(1.5.dp, extra.liturgical.heroInk.copy(alpha = 0.22f), RoundedCornerShape(12.dp))
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = feastDrawableResFor(liturgicalDay.feastArtKey)),
                                    contentDescription = celebName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(58.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(1.5.dp, extra.liturgical.heroInk.copy(alpha = 0.22f), RoundedCornerShape(12.dp))
                                )
                            }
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
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Buka detail di Kalender Liturgi",
                                tint = extra.liturgical.heroInkMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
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
                    Column {
                        Text(
                            text = AppStrings.readingsToday(language),
                            fontFamily = LoraFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 23.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (showIdSub) {
                            Text(
                                text = "Bacaan Hari Ini",
                                fontFamily = InterFontFamily,
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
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
                val baseVerseText = pickLocalized(
                    language, dailyVerse.textBt, dailyVerse.textId, dailyVerse.textEn, dailyVerse.textLa
                )
                val sheetVerseKey = "verse.${dailyVerse.id}.${language.code}"
                val verseText = cellsByKey[sheetVerseKey]?.takeIf { it.isNotBlank() } ?: baseVerseText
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
                            Column {
                                Text(
                                    text = AppStrings.verseToday(language),
                                    fontFamily = LoraFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (showIdSub) {
                                    Text(
                                        text = "Ayat Hari Ini",
                                        fontFamily = InterFontFamily,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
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
                        Spacer(Modifier.height(10.dp))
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


