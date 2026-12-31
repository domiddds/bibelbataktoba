package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.data.LiturgicalCalendarEngine
import com.example.data.pickLocalized
import com.example.ui.AppRoute
import com.example.ui.AppStrings
import com.example.ui.MainViewModel
import com.example.ui.components.LiturgicalIcons
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.shareText
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiterataFontFamily
import com.example.ui.theme.LocalSanctuaryColors
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.liturgicalPaletteFor
import java.util.Calendar

@Composable
fun PerayaanIbadahHubScreen(
    viewModel: MainViewModel,
    nestedScrollConnection: NestedScrollConnection,
    onOpenDrawer: () -> Unit,
    onNavigate: (AppRoute) -> Unit
) {
    val extra = LocalSanctuaryColors.current
    val day = viewModel.selectedDate.collectAsStateWithLifecycle().value

    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val showIdSub = prefs.language == AppLanguage.LATIN && prefs.latinIncludeIndonesian

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(
            title = AppStrings.navWorship(prefs.language),
            latinSubTitle = if (showIdSub) "Ibadah" else null,
            onMenuClick = onOpenDrawer
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(nestedScrollConnection),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Ibadah
            item {
                Text(
                    AppStrings.navWorship(prefs.language),
                    fontFamily = LoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = extra.activeAccent,
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                )
            }
            item {
                WorshipTile(AppStrings.prayersTitle(prefs.language), Icons.Rounded.VolunteerActivism) {
                    onNavigate(AppRoute.KumpulanDoa)
                }
            }
            item {
                WorshipTile(AppStrings.rosaryTitle(prefs.language), LiturgicalIcons.Rosary) {
                    onNavigate(AppRoute.DoaRosario)
                }
            }
            item {
                WorshipTile(AppStrings.novenaTitle(prefs.language), Icons.Rounded.SelfImprovement) {
                    onNavigate(AppRoute.DoaNovena)
                }
            }
            item {
                WorshipTile(AppStrings.eucharistTitle(prefs.language), LiturgicalIcons.Eucharist) {
                    onNavigate(AppRoute.WorshipGuide("EUKARISTI"))
                }
            }
            item {
                WorshipTile(AppStrings.liturgyWordTitle(prefs.language), LiturgicalIcons.LiturgyWord) {
                    onNavigate(AppRoute.WorshipGuide("LITURGI_SABDA"))
                }
            }
            item {
                WorshipTile(AppStrings.massTextsTitle(prefs.language), Icons.Rounded.Article) {
                    onNavigate(AppRoute.WorshipGuide("TEKS_MISA"))
                }
            }

            // 2. Buku Lagu
            item {
                Text(
                    AppStrings.headingHymnal(prefs.language),
                    fontFamily = LoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = extra.activeAccent,
                    modifier = Modifier.padding(top = 10.dp, start = 4.dp)
                )
            }
            item {
                WorshipTile("Puji Syukur", LiturgicalIcons.PujiSyukur) {
                    onNavigate(AppRoute.BukuLagu("PUJI_SYUKUR"))
                }
            }
            item {
                WorshipTile("Madah Bakti", LiturgicalIcons.MadahBakti) {
                    onNavigate(AppRoute.BukuLagu("MADAH_BAKTI"))
                }
            }
            item {
                WorshipTile("Buku Ende dohot Tangiang Katolik (BETK)", LiturgicalIcons.Betk) {
                    onNavigate(AppRoute.BukuLagu("BETK"))
                }
            }

            // 3. Liturgi (below Buku Lagu, matching sidebar)
            item {
                Text(
                    AppStrings.headingLiturgy(prefs.language),
                    fontFamily = LoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = extra.activeAccent,
                    modifier = Modifier.padding(top = 10.dp, start = 4.dp)
                )
            }
            item {
                WorshipTile(AppStrings.liturgicalColorsTitle(prefs.language), Icons.Rounded.Palette) {
                    onNavigate(AppRoute.ArtiWarnaLiturgi("WARNA"))
                }
            }
            item {
                WorshipTile(AppStrings.liturgicalYearTitle(prefs.language), Icons.Rounded.EventRepeat) {
                    onNavigate(AppRoute.ArtiWarnaLiturgi("TAHUN"))
                }
            }
            item {
                WorshipTile(AppStrings.liturgicalCycleTitle(prefs.language), LiturgicalIcons.LiturgicalCycle) {
                    onNavigate(AppRoute.ArtiWarnaLiturgi("SIKLUS"))
                }
            }
            item {
                WorshipTile(AppStrings.saintsCelebrationTitle(prefs.language), Icons.Rounded.AutoAwesome) {
                    onNavigate(AppRoute.ArtiWarnaLiturgi("SANTO"))
                }
            }

            // 4. Gereja Katolik di Indonesia (Heading 1 with Corpus Christi cross icon)
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 14.dp, bottom = 2.dp, start = 4.dp)
                ) {
                    Icon(
                        imageVector = LiturgicalIcons.CrucifixCorpus,
                        contentDescription = AppStrings.headingCatholicChurchId(prefs.language),
                        tint = extra.activeAccent,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        AppStrings.headingCatholicChurchId(prefs.language),
                        fontFamily = LoraFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = extra.activeAccent
                    )
                }
            }
            item {
                WorshipTile(
                    title = AppStrings.kwiTitle(prefs.language),
                    icon = Icons.Rounded.AccountBalance,
                    iconRes = R.drawable.ic_logo_kwi
                ) {
                    onNavigate(AppRoute.GerejaIndonesia("KWI"))
                }
            }
            item {
                WorshipTile(AppStrings.keuskupanTitle(prefs.language), Icons.Rounded.AccountBalance) {
                    onNavigate(AppRoute.GerejaIndonesia("KEUSKUPAN"))
                }
            }
            item {
                WorshipTile(AppStrings.kongregasiTitle(prefs.language), Icons.Rounded.Diversity3) {
                    onNavigate(AppRoute.GerejaIndonesia("KONGREGASI"))
                }
            }
            item {
                WorshipTile(AppStrings.karyaTitle(prefs.language), Icons.Rounded.VolunteerActivism) {
                    onNavigate(AppRoute.GerejaIndonesia("KARYA"))
                }
            }
            item {
                WorshipTile(AppStrings.awamTitle(prefs.language), Icons.Rounded.Groups) {
                    onNavigate(AppRoute.GerejaIndonesia("AWAM"))
                }
            }
        }
    }
}

@Composable
private fun WorshipTile(
    title: String,
    icon: ImageVector,
    @DrawableRes iconRes: Int? = null,
    onClick: () -> Unit
) {
    val extra = LocalSanctuaryColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extra.border),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(extra.activeAccent.copy(alpha = 0.14f))
            ) {
                if (iconRes != null) {
                    Image(
                        painter = painterResource(id = iconRes),
                        contentDescription = title,
                        colorFilter = ColorFilter.tint(extra.activeAccent),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Icon(icon, contentDescription = title, tint = extra.activeAccent, modifier = Modifier.size(21.dp))
                }
            }
            Spacer(Modifier.width(14.dp))
            Text(
                title,
                fontFamily = LoraFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                maxLines = 3,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f).padding(top = 8.dp)
            )
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun PrayerCollectionScreen(
    title: String,
    prayerTypeFilter: String,
    viewModel: MainViewModel,
    nestedScrollConnection: NestedScrollConnection,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val extra = LocalSanctuaryColors.current
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val allPrayers by viewModel.prayers.collectAsStateWithLifecycle()
    val mediaByKey by viewModel.mediaByKey.collectAsStateWithLifecycle()
    var rosaryBeadCount by remember { mutableIntStateOf(0) }
    var novenaDay by remember { mutableIntStateOf(1) }

    val itemsList = remember(allPrayers, prayerTypeFilter) {
        when (prayerTypeFilter) {
            "KUMPULAN_DOA" -> allPrayers.filter { it.prayerType in listOf("ANGELUS", "REGINA_CAELI", "KUMPULAN_DOA") }
            else -> allPrayers.filter { it.prayerType == prayerTypeFilter }
        }
    }

    val showIdSub = prefs.language == AppLanguage.LATIN && prefs.latinIncludeIndonesian
    val displayTitle = when (prayerTypeFilter) {
        "ROSARY" -> AppStrings.rosaryTitle(prefs.language)
        "NOVENA" -> AppStrings.novenaTitle(prefs.language)
        else -> AppStrings.prayersTitle(prefs.language)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(
            title = displayTitle,
            latinSubTitle = if (showIdSub) title else null,
            onMenuClick = onOpenDrawer
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(nestedScrollConnection),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (prayerTypeFilter == "ROSARY") {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = extra.liturgical.heroFill,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Penghitung Salam Maria", fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = extra.liturgical.heroInkMuted)
                            Text(
                                "$rosaryBeadCount / 50",
                                fontFamily = LoraFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 36.sp,
                                color = extra.liturgical.heroInk
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedButton(onClick = {
                                    rosaryBeadCount = 0
                                    viewModel.saveProgress("ROSARY", "daily", 0, 50)
                                }) { Text("Ulang", color = extra.liturgical.heroInk) }
                                Button(
                                    onClick = {
                                        rosaryBeadCount = (rosaryBeadCount + 1).coerceAtMost(50)
                                        viewModel.saveProgress("ROSARY", "daily", rosaryBeadCount, 50)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = extra.liturgical.heroInk, contentColor = extra.liturgical.heroFill),
                                    modifier = Modifier.testTag("rosary_increment_button")
                                ) { Text("+1 Salam Maria") }
                            }
                        }
                    }
                }
            }
            if (prayerTypeFilter == "NOVENA") {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = extra.liturgical.heroFill,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Pelacak Doa 9 Hari", fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = extra.liturgical.heroInkMuted)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                (1..9).forEach { d ->
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(if (d <= novenaDay) extra.liturgical.heroInk else extra.liturgical.heroInk.copy(alpha = 0.14f))
                                            .clickable {
                                                novenaDay = d
                                                viewModel.saveProgress("NOVENA", "default", d, 9)
                                            }
                                    ) {
                                        Text(
                                            "$d",
                                            color = if (d <= novenaDay) extra.liturgical.heroFill else extra.liturgical.heroInk,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            items(itemsList, key = { it.id }) { prayer ->
                val pTitle = pickLocalized(prefs.language, prayer.titleBt, prayer.titleId, prayer.titleEn, prayer.titleLa)
                val pBody = pickLocalized(prefs.language, prayer.bodyBt, prayer.bodyId, prayer.bodyEn, prayer.bodyLa)
                val prayerPhoto = mediaByKey["prayer:${prayer.id}"].orEmpty()
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        if (prayerPhoto.isNotBlank()) {
                            AsyncImage(
                                model = prayerPhoto,
                                contentDescription = pTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Spacer(Modifier.height(12.dp))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                if (prayer.timeHint.isNotBlank()) {
                                    Text(prayer.timeHint, fontFamily = InterFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = extra.activeAccent)
                                }
                                Text(pTitle, fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Row {
                                IconButton(onClick = { viewModel.toggleFavorite("PRAYER", prayer.id, pTitle, pBody.take(200)) }) {
                                    Icon(Icons.Rounded.BookmarkBorder, contentDescription = "Simpan doa", tint = extra.activeAccent)
                                }
                                IconButton(onClick = { shareText(context, pTitle, "$pTitle\n\n$pBody") }) {
                                    Icon(Icons.Rounded.Share, contentDescription = "Bagikan doa", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(pBody, fontFamily = LiterataFontFamily, fontSize = 15.5.sp, lineHeight = 26.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
fun WorshipGuideScreen(
    guideType: String,
    viewModel: MainViewModel,
    nestedScrollConnection: NestedScrollConnection,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    val extra = LocalSanctuaryColors.current
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val mediaByKey by viewModel.mediaByKey.collectAsStateWithLifecycle()
    val steps by remember(guideType) {
        viewModel.observeWorshipSteps(guideType)
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    val showIdSub = prefs.language == AppLanguage.LATIN && prefs.latinIncludeIndonesian
    val title = when (guideType) {
        "EUKARISTI" -> AppStrings.eucharistTitle(prefs.language)
        "LITURGI_SABDA" -> AppStrings.liturgyWordTitle(prefs.language)
        else -> AppStrings.massTextsTitle(prefs.language)
    }
    val idTitle = when (guideType) {
        "EUKARISTI" -> "Tata Perayaan Ekaristi"
        "LITURGI_SABDA" -> "Tata Perayaan Liturgi Sabda"
        else -> "Teks Misa"
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(
            title = title,
            latinSubTitle = if (showIdSub) idTitle else null,
            onMenuClick = onOpenDrawer
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(nestedScrollConnection),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(steps, key = { it.id }) { step ->
                val stTitle = pickLocalized(prefs.language, step.titleBt, step.titleId, step.titleEn, step.titleLa)
                val stBody = pickLocalized(prefs.language, step.bodyBt, step.bodyId, step.bodyEn, step.bodyLa)
                val stepPhoto = mediaByKey["worship:${step.id}"].orEmpty()
                val postureLabel = when (step.posture) {
                    "STAND" -> "Berdiri"
                    "SIT" -> "Duduk"
                    "KNEEL" -> "Berlutut"
                    else -> ""
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        if (stepPhoto.isNotBlank()) {
                            AsyncImage(
                                model = stepPhoto,
                                contentDescription = stTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Spacer(Modifier.height(12.dp))
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(step.part, fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = extra.activeAccent)
                            if (postureLabel.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = extra.activeAccent.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        postureLabel,
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                        color = extra.activeAccent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(stTitle, fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(Modifier.height(8.dp))
                        Text(stBody, fontFamily = LiterataFontFamily, fontSize = 15.5.sp, lineHeight = 26.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}
