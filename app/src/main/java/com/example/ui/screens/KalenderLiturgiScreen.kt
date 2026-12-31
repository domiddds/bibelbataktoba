package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp as lerpDp
import androidx.compose.ui.unit.sp
import kotlin.math.floor
import kotlin.math.roundToInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.data.LiturgicalCalendarEngine
import com.example.data.LiturgicalDayInfo
import com.example.data.pickLocalized
import com.example.data.local.DailyReadingEntity
import com.example.ui.AppStrings
import com.example.ui.MainViewModel
import com.example.ui.components.HorizontalScrollWithArrows
import com.example.ui.components.LiturgicalIcons
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.shareText
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiterataFontFamily
import com.example.ui.theme.LocalSanctuaryColors
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.liturgicalPaletteFor
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.abs

private data class KalenderReadingItem(
    val slotKey: String,
    val title: String,
    val reference: String,
    val preview: String,
    val fullBody: String,
    val hasAudio: Boolean,
    val photoUrl: String = ""
)

fun feastDrawableResFor(artKey: String): Int = when (artKey.uppercase()) {
    "MARTYR" -> R.drawable.img_feast_martyr
    "NATIVITY" -> R.drawable.img_feast_nativity
    else -> R.drawable.img_feast_saint_default
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KalenderLiturgiScreen(
    viewModel: MainViewModel,
    nestedScrollConnection: NestedScrollConnection,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit,
    onGoBeranda: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val extra = LocalSanctuaryColors.current
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val selectedDay by viewModel.selectedDate.collectAsStateWithLifecycle()
    val allReadings by viewModel.allReadings.collectAsStateWithLifecycle()
    val saints by viewModel.saints.collectAsStateWithLifecycle()
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()
    val mediaByKey by viewModel.mediaByKey.collectAsStateWithLifecycle()
    val cellsByKey by viewModel.cellsByKey.collectAsStateWithLifecycle()

    val todayInfo = remember { LiturgicalCalendarEngine.todayInfo() }
    var viewYear by remember { mutableIntStateOf(selectedDay.year) }
    var viewMonth by remember { mutableIntStateOf(selectedDay.month) }
    var showMonthPicker by remember { mutableStateOf(false) }
    var activeReading by remember { mutableStateOf<KalenderReadingItem?>(null) }

    val monthNames = remember {
        listOf(
            "", "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
        )
    }

    val daysInMonth = remember(viewYear, viewMonth) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, viewYear)
            set(Calendar.MONTH, viewMonth - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }.getActualMaximum(Calendar.DAY_OF_MONTH)
    }
    val dateStrip = remember(viewYear, viewMonth, daysInMonth) {
        (1..daysInMonth).map { d -> LiturgicalCalendarEngine.infoFor(viewYear, viewMonth, d) }
    }

    val initialIdx = remember {
        dateStrip.indexOfFirst { it.dateKey == selectedDay.dateKey }.coerceAtLeast(0)
    }
    val stripState = rememberLazyListState(initialFirstVisibleItemIndex = initialIdx)
    val snapBehavior = rememberSnapFlingBehavior(lazyListState = stripState)

    val dayPagerState = rememberPagerState(
        initialPage = initialIdx.coerceIn(0, (dateStrip.size - 1).coerceAtLeast(0)),
        pageCount = { dateStrip.size.coerceAtLeast(1) }
    )
    var pendingDayPage by remember { mutableStateOf<Int?>(null) }

    val continuousPage by remember(dayPagerState, dateStrip.size) {
        derivedStateOf {
            val maxIdx = (dateStrip.size - 1).coerceAtLeast(0).toFloat()
            (dayPagerState.currentPage + dayPagerState.currentPageOffsetFraction).coerceIn(0f, maxIdx)
        }
    }

    val centeredIndex by remember {
        derivedStateOf {
            val layoutInfo = stripState.layoutInfo
            val items = layoutInfo.visibleItemsInfo
            if (items.isEmpty()) return@derivedStateOf -1
            val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
            items.minByOrNull { item ->
                abs((item.offset + item.size / 2) - viewportCenter)
            }?.index ?: -1
        }
    }

    var scrollGeneration by remember { mutableIntStateOf(0) }
    var activeScrollJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    val currentDateStrip by rememberUpdatedState(dateStrip)
    val currentSelectedDay by rememberUpdatedState(selectedDay)
    val slotPx = with(LocalDensity.current) { 72.dp.toPx() }

    // Keep top date strip locked 1:1 to HorizontalPager swipe offset (zero glitch / lag)
    LaunchedEffect(dayPagerState, slotPx) {
        snapshotFlow {
            Triple(
                dayPagerState.currentPage,
                dayPagerState.currentPageOffsetFraction,
                dayPagerState.isScrollInProgress
            )
        }.collect { (page, offset, pagerScrolling) ->
            if (pagerScrolling && activeScrollJob?.isActive != true) {
                val maxIdx = (currentDateStrip.size - 1).coerceAtLeast(0)
                val pos = (page + offset).coerceIn(0f, maxIdx.toFloat())
                val idx = floor(pos).toInt()
                val offsetPx = ((pos - idx) * slotPx).roundToInt()
                stripState.scrollToItem(idx, offsetPx)
            }
        }
    }

    // Update selected day only when pager finishes settling on a new day
    LaunchedEffect(dayPagerState) {
        snapshotFlow { dayPagerState.settledPage }
            .collect { settled ->
                val pending = pendingDayPage
                if (pending != null) {
                    if (settled == pending) pendingDayPage = null
                    return@collect
                }
                val info = currentDateStrip.getOrNull(settled)
                if (info != null && info.dateKey != currentSelectedDay.dateKey) {
                    viewModel.selectCalendarDate(info.year, info.month, info.day)
                }
            }
    }

    // Only commit user-driven strip scrolls once fully settled and pager isn't driving it
    LaunchedEffect(stripState) {
        snapshotFlow { stripState.isScrollInProgress }
            .collect { scrolling ->
                if (!scrolling && activeScrollJob?.isActive != true && !dayPagerState.isScrollInProgress) {
                    val idx = centeredIndex
                    val info = currentDateStrip.getOrNull(idx)
                    if (info != null && info.dateKey != currentSelectedDay.dateKey) {
                        viewModel.selectCalendarDate(info.year, info.month, info.day)
                        pendingDayPage = idx
                        dayPagerState.animateScrollToPage(idx)
                        pendingDayPage = null
                    }
                }
            }
    }

    fun scrollToCenter(index: Int, animate: Boolean = true) {
        if (index !in currentDateStrip.indices) return
        activeScrollJob?.cancel()
        val gen = ++scrollGeneration
        pendingDayPage = index
        activeScrollJob = scope.launch {
            try {
                if (animate) {
                    val stripAnim = launch { stripState.animateScrollToItem(index) }
                    val pagerAnim = launch { dayPagerState.animateScrollToPage(index) }
                    stripAnim.join()
                    pagerAnim.join()
                } else {
                    stripState.scrollToItem(index)
                    dayPagerState.scrollToPage(index)
                }
            } finally {
                if (scrollGeneration == gen) {
                    activeScrollJob = null
                    pendingDayPage = null
                }
            }
        }
    }

    fun shiftDay(delta: Int) {
        val cur = currentSelectedDay
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, cur.year)
            set(Calendar.MONTH, cur.month - 1)
            set(Calendar.DAY_OF_MONTH, cur.day)
            add(Calendar.DAY_OF_MONTH, delta)
        }
        val ny = cal.get(Calendar.YEAR)
        val nm = cal.get(Calendar.MONTH) + 1
        val nd = cal.get(Calendar.DAY_OF_MONTH)
        val monthChanged = ny != viewYear || nm != viewMonth
        viewModel.selectCalendarDate(ny, nm, nd)
        if (monthChanged) {
            viewYear = ny
            viewMonth = nm
        } else {
            scrollToCenter((nd - 1).coerceIn(0, (daysInMonth - 1).coerceAtLeast(0)), animate = true)
        }
    }

    LaunchedEffect(viewYear, viewMonth) {
        val idx = dateStrip.indexOfFirst { it.dateKey == currentSelectedDay.dateKey }.coerceAtLeast(0)
        scrollToCenter(idx, animate = false)
    }

    val dayReading: DailyReadingEntity? = remember(allReadings, selectedDay.dateKey) {
        allReadings.firstOrNull { it.dateKey == selectedDay.dateKey }
    }
    val daySaint = remember(saints, selectedDay.month, selectedDay.day) {
        saints.firstOrNull { it.month == selectedDay.month && it.day == selectedDay.day }
    }

    val activeColorCode = dayReading?.color ?: selectedDay.colorCode
    val selPal = remember(activeColorCode) { liturgicalPaletteFor(activeColorCode) }
    val feastTitle = if (dayReading != null) {
        pickLocalized(prefs.language, dayReading.titleBt, dayReading.titleId, dayReading.titleEn, dayReading.titleLa)
    } else {
        selectedDay.defaultTitleId
    }
    val colorLabel = AppStrings.liturgicalColorOnly(activeColorCode, prefs.language)
    val rankLabel = AppStrings.liturgicalRankLabel(selectedDay.rank, prefs.language)
    val customDayPhoto = mediaByKey["day:${selectedDay.dateKey}"].orEmpty()
    val explanationText = cellsByKey["liturgy.explanation"]?.takeIf { it.isNotBlank() }
        ?: dayReading?.explanation?.takeIf { it.isNotBlank() }
        ?: selectedDay.explanation

    val readingItems = remember(dayReading, selectedDay, mediaByKey) {
        val r = dayReading
        val acclamation = if (selectedDay.seasonNameId.contains("Prapaskah", ignoreCase = true)) {
            "S: Terpujilah Kristus Tuhan, Raja mulia dan kekal.\nU: Terpujilah Kristus Tuhan, Raja mulia dan kekal."
        } else {
            "S: Alleluya.\nU: Alleluya...."
        }
        val dKey = selectedDay.dateKey
        if (r != null) {
            buildList {
                if (r.firstRef.isNotBlank()) {
                    add(
                        KalenderReadingItem(
                            "first", "Bacaan I", r.firstRef, r.firstText.lines().firstOrNull().orEmpty(), r.firstText, true,
                            mediaByKey["reading:$dKey:first"].orEmpty()
                        )
                    )
                }
                if (r.psalmRef.isNotBlank()) {
                    add(
                        KalenderReadingItem(
                            "psalm", "Mazmur Tanggapan", r.psalmRef, r.psalmText.lines().firstOrNull().orEmpty(), r.psalmText, false,
                            mediaByKey["reading:$dKey:psalm"].orEmpty()
                        )
                    )
                }
                add(
                    KalenderReadingItem(
                        "acclamation", "Bait Pengantar Injil", "", acclamation, acclamation, false,
                        mediaByKey["reading:$dKey:acclamation"].orEmpty()
                    )
                )
                if (r.secondRef.isNotBlank()) {
                    add(
                        KalenderReadingItem(
                            "second", "Bacaan II", r.secondRef, r.secondText.lines().firstOrNull().orEmpty(), r.secondText, true,
                            mediaByKey["reading:$dKey:second"].orEmpty()
                        )
                    )
                }
                if (r.gospelRef.isNotBlank()) {
                    add(
                        KalenderReadingItem(
                            "gospel", "Bacaan Injil", r.gospelRef, r.gospelText.lines().firstOrNull().orEmpty(), r.gospelText, true,
                            mediaByKey["reading:$dKey:gospel"].orEmpty()
                        )
                    )
                }
            }
        } else {
            listOf(
                KalenderReadingItem(
                    "daily",
                    "Bacaan Harian",
                    "Tahun ${selectedDay.sundayCycle} • Siklus ${selectedDay.weekdayCycle}",
                    "Bacaan tanggal ${selectedDay.formattedDateShort} belum diimpor dari Google Sheets. Admin dapat menambahkannya di Admin Studio.",
                    "Silakan buka Admin Studio → Impor CSV Google Sheets untuk menambahkan bacaan lengkap tanggal ${selectedDay.formattedDateId}.",
                    false
                ),
                KalenderReadingItem("acclamation", "Bait Pengantar Injil", "", acclamation, acclamation, false)
            )
        }
    }

    val showIdSub = prefs.language == AppLanguage.LATIN && prefs.latinIncludeIndonesian
    var daySwipeAccum by remember { mutableFloatStateOf(0f) }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(
            title = AppStrings.navCalendar(prefs.language),
            latinSubTitle = if (showIdSub) "Kalender Liturgi" else null,
            onMenuClick = onOpenDrawer,
            actions = {
                IconButton(
                    onClick = {
                        val summary = buildString {
                            append("$feastTitle\n${selectedDay.formattedDateId}\n$rankLabel · $colorLabel")
                            readingItems.filter { it.reference.isNotBlank() }.forEach {
                                append("\n- ${it.title}: ${it.reference}")
                            }
                        }
                        shareText(context, feastTitle, summary)
                    },
                    modifier = Modifier.testTag("kalender_share_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = "Bagikan kalender liturgi", tint = MaterialTheme.colorScheme.onBackground)
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(nestedScrollConnection),
            contentPadding = PaddingValues(bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

        // Month picker + "Hari ini" pill
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showMonthPicker = true }
                        .padding(horizontal = 4.dp, vertical = 8.dp)
                        .testTag("kalender_month_picker")
                ) {
                    Text(
                        text = "${monthNames[viewMonth]} $viewYear",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Pilih bulan", tint = MaterialTheme.colorScheme.onBackground)
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            viewYear = todayInfo.year
                            viewMonth = todayInfo.month
                            viewModel.selectToday()
                            scrollToCenter((todayInfo.day - 1).coerceAtLeast(0))
                        }
                        .testTag("kalender_hari_ini_button")
                ) {
                    Text(
                        text = "Hari ini",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.background,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                    )
                }
            }
        }

        // Top-aligned center-snapping date strip synced smoothly 1:1 with HorizontalPager
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val centerItemWidth = 64.dp
                val sidePad = ((maxWidth - centerItemWidth) / 2).coerceAtLeast(16.dp)

                LazyRow(
                    state = stripState,
                    flingBehavior = snapBehavior,
                    contentPadding = PaddingValues(horizontal = sidePad),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .testTag("kalender_date_strip")
                ) {
                    itemsIndexed(dateStrip, key = { _, item -> item.dateKey }) { idx, info ->
                        val pal = liturgicalPaletteFor(info.colorCode)
                        val isToday = info.dateKey == todayInfo.dateKey
                        val focus = (1f - abs(continuousPage - idx)).coerceIn(0f, 1f)
                        DateStripItem(
                            info = info,
                            liturgicalFill = pal.heroFill,
                            liturgicalInk = pal.heroInk,
                            todayBorderColor = extra.activeAccent,
                            focus = focus,
                            isToday = isToday,
                            onClick = {
                                viewModel.selectCalendarDate(info.year, info.month, info.day)
                                scrollToCenter(idx)
                            }
                        )
                    }
                }
            }
        }

        // Dynamic Hero Liturgical Card with top-aligned side-by-side HorizontalPager
        item {
            HorizontalPager(
                state = dayPagerState,
                beyondViewportPageCount = 1,
                contentPadding = PaddingValues(horizontal = 18.dp),
                pageSpacing = 12.dp,
                verticalAlignment = Alignment.Top,
                key = { idx -> dateStrip.getOrNull(idx)?.dateKey ?: "day_$idx" },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("kalender_hero_pager")
            ) { pageIdx ->
                val animDay = dateStrip.getOrNull(pageIdx) ?: selectedDay
                val animReading = allReadings.firstOrNull { it.dateKey == animDay.dateKey }
                val animSaint = saints.firstOrNull { it.month == animDay.month && it.day == animDay.day }
                val animPal = liturgicalPaletteFor(animReading?.color ?: animDay.colorCode)
                val animFeastTitle = if (animReading != null) {
                    pickLocalized(prefs.language, animReading.titleBt, animReading.titleId, animReading.titleEn, animReading.titleLa)
                } else {
                    animDay.defaultTitleId
                }
                val animColorCode = animReading?.color ?: animDay.colorCode
                val animColorLabel = AppStrings.liturgicalColorOnly(animColorCode, prefs.language)
                val animRankLabel = AppStrings.liturgicalRankLabel(animDay.rank, prefs.language)
                val animCycleLabel = AppStrings.liturgicalCycleShort(animDay.sundayCycle, animDay.weekdayCycle, prefs.language)
                val animCustomDayPhoto = mediaByKey["day:${animDay.dateKey}"].orEmpty()
                val animExplanationText = cellsByKey["liturgy.explanation"]?.takeIf { it.isNotBlank() }
                    ?: animReading?.explanation?.takeIf { it.isNotBlank() }
                    ?: animDay.explanation
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = animPal.heroFill,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("kalender_hero_card")
                ) {
                    Column {
                        Column(modifier = Modifier.padding(start = 22.dp, end = 22.dp, top = 20.dp, bottom = 18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = LiturgicalIcons.LiturgicalCycle,
                                        contentDescription = null,
                                        tint = animPal.heroInkMuted,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = animCycleLabel,
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = animPal.heroInkMuted
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = animPal.heroInk.copy(alpha = 0.12f)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Palette,
                                            contentDescription = null,
                                            tint = animPal.heroAccentDot,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = "$animRankLabel · $animColorLabel",
                                            fontFamily = InterFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp,
                                            color = animPal.heroInk
                                        )
                                    }
                                }
                            }

                            if (animCustomDayPhoto.isNotBlank()) {
                                Spacer(Modifier.height(14.dp))
                                AsyncImage(
                                    model = animCustomDayPhoto,
                                    contentDescription = animFeastTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(170.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                            }

                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = animFeastTitle,
                                fontFamily = LoraFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                lineHeight = 32.sp,
                                color = animPal.heroInk
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = animDay.formattedDateId,
                                fontFamily = InterFontFamily,
                                fontSize = 14.sp,
                                color = animPal.heroInk.copy(alpha = 0.9f)
                            )

                            Spacer(Modifier.height(14.dp))
                            HorizontalDivider(color = animPal.heroInk.copy(alpha = 0.18f))
                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = animExplanationText,
                                fontFamily = LiterataFontFamily,
                                fontSize = 14.5.sp,
                                lineHeight = 22.sp,
                                color = animPal.heroInk
                            )

                            if (animSaint != null) {
                                Spacer(Modifier.height(12.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = animPal.heroInk.copy(alpha = 0.08f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "Peringatan: ${pickLocalized(prefs.language, animSaint.nameBt, animSaint.nameId, animSaint.nameEn, animSaint.nameLa)}",
                                            fontFamily = LoraFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            color = animPal.heroInk
                                        )
                                        val bio = pickLocalized(prefs.language, animSaint.bioBt, animSaint.bioId, animSaint.bioEn, animSaint.bioLa)
                                        if (bio.isNotBlank()) {
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = bio,
                                                fontFamily = InterFontFamily,
                                                fontSize = 12.sp,
                                                lineHeight = 17.sp,
                                                color = animPal.heroInkMuted,
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = animPal.heroInk.copy(alpha = 0.22f))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable { activeReading = readingItems.firstOrNull() }
                                    .testTag("kalender_mulai_baca"),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = animPal.heroInk, modifier = Modifier.size(19.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Mulai baca", fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = animPal.heroInk)
                            }

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(28.dp)
                                    .background(animPal.heroInk.copy(alpha = 0.22f))
                            )

                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable {
                                        if (animReading != null) {
                                            viewModel.playDailyReading(animReading)
                                        } else {
                                            viewModel.showMessage("Bacaan audio belum tersedia untuk tanggal ini.")
                                        }
                                    }
                                    .testTag("kalender_dengarkan"),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (ttsState.isPlaying) Icons.Rounded.Stop else Icons.Rounded.Headphones,
                                    contentDescription = null,
                                    tint = animPal.heroInk,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (ttsState.isPlaying) "Hentikan" else "Dengarkan",
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = animPal.heroInk
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section Heading: Bacaan
        item {
            Text(
                text = "Bacaan",
                fontFamily = LoraFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 2.dp)
            )
        }

        // Reading Cards (skip photo space when no photo is added)
        itemsIndexed(readingItems, key = { idx, item -> "${item.title}_$idx" }) { _, item ->
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, extra.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .clickable { activeReading = item }
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    if (item.photoUrl.isNotBlank()) {
                        AsyncImage(
                            model = item.photoUrl,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (item.reference.isNotBlank()) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = item.reference,
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Baca selengkapnya",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    if (item.preview.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = item.preview,
                            fontFamily = LiterataFontFamily,
                            fontSize = 15.sp,
                            lineHeight = 23.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (item.hasAudio) {
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Headphones,
                                contentDescription = null,
                                tint = extra.activeAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "TERSEDIA VERSI AUDIO",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 0.8.sp,
                                color = extra.activeAccent
                            )
                        }
                    }
                }
            }
        }
    }
    }

    // Month Picker Dialog
    if (showMonthPicker) {
        AlertDialog(
            onDismissRequest = { showMonthPicker = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Pilih Bulan & Tahun", fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { viewYear-- }) { Icon(Icons.Rounded.ChevronLeft, contentDescription = "Tahun sebelumnya") }
                        Text("$viewYear", fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        IconButton(onClick = { viewYear++ }) { Icon(Icons.Rounded.ChevronRight, contentDescription = "Tahun berikutnya") }
                    }
                    (1..12).chunked(3).forEach { rowMonths ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            rowMonths.forEach { m ->
                                val selected = m == viewMonth
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) extra.activeAccent else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .clickable {
                                            viewMonth = m
                                            viewModel.selectCalendarDate(viewYear, m, 1)
                                            showMonthPicker = false
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            monthNames[m].take(3),
                                            fontFamily = InterFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            color = if (selected) extra.onActiveAccent else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMonthPicker = false }) { Text("Tutup") }
            }
        )
    }

    // Reading Full-Text Modal
    activeReading?.let { item ->
        ModalBottomSheet(
            onDismissRequest = { activeReading = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .padding(bottom = 28.dp)
            ) {
                if (item.photoUrl.isNotBlank()) {
                    AsyncImage(
                        model = item.photoUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Spacer(Modifier.height(12.dp))
                }
                Text(item.title, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = extra.activeAccent)
                if (item.reference.isNotBlank()) {
                    Text(item.reference, fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 23.sp)
                }
                Spacer(Modifier.height(12.dp))
                Text(item.fullBody, fontFamily = LiterataFontFamily, fontSize = 16.sp, lineHeight = 27.sp)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { shareText(context, "${item.title} · ${item.reference}", item.fullBody) },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Bagikan")
                    }
                    if (item.hasAudio && dayReading != null) {
                        Button(
                            onClick = { viewModel.playDailyReading(dayReading) },
                            colors = ButtonDefaults.buttonColors(containerColor = extra.activeAccent, contentColor = extra.onActiveAccent),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Headphones, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Dengarkan")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DateStripItem(
    info: LiturgicalDayInfo,
    liturgicalFill: Color,
    liturgicalInk: Color,
    todayBorderColor: Color,
    focus: Float,
    isToday: Boolean,
    onClick: () -> Unit
) {
    val t = focus.coerceIn(0f, 1f)
    // Continuous interpolation driven by pager offset so day/date never shrinks or glitches mid-swipe
    val innerWidth = lerpDp(46.dp, 64.dp, t)
    val innerHeight = lerpDp(66.dp, 86.dp, t)
    val radius = lerpDp(14.dp, 20.dp, t)
    val bgColor = lerpColor(Color.Transparent, liturgicalFill, t)
    val dayColor = lerpColor(MaterialTheme.colorScheme.onSurfaceVariant, liturgicalInk.copy(alpha = 0.9f), t)
    val numBase = if (isToday) todayBorderColor else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
    val numColor = lerpColor(numBase, liturgicalInk, t)
    val dayFontSp = (10f + (11.5f - 10f) * t).sp
    val numFontSp = (16f + (23f - 16f) * t).sp
    val gap = lerpDp(2.dp, 4.dp, t)

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .width(64.dp)
            .height(90.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .width(innerWidth)
                .height(innerHeight)
                .clip(RoundedCornerShape(radius))
                .background(bgColor)
                .then(
                    if (t < 0.3f && isToday) {
                        Modifier.border(1.5.dp, todayBorderColor.copy(alpha = 0.65f * (1f - t)), RoundedCornerShape(radius))
                    } else Modifier
                )
                .padding(vertical = 6.dp)
        ) {
            Text(
                text = info.shortDayId,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = dayFontSp,
                maxLines = 1,
                softWrap = false,
                color = dayColor
            )
            Spacer(Modifier.height(gap))
            Text(
                text = "${info.day}",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = numFontSp,
                maxLines = 1,
                softWrap = false,
                color = numColor
            )
        }
    }
}
