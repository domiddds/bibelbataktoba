package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.data.LiturgicalDayInfo
import com.example.ui.AppRoute
import com.example.ui.AppStrings
import com.example.ui.FooterTab
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalSanctuaryColors
import com.example.ui.theme.LoraFontFamily

fun shareText(context: Context, subject: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, "$text\n\n— Bibel Katolik Hata Batak Toba")
    }
    context.startActivity(Intent.createChooser(intent, "Bagikan"))
}

/**
 * Scroll-aware floating pill footer matching the user's reference mockup:
 * - Translucent elevated dark capsule with hairline border
 * - Active tab shows tinted icon above a solid liturgical-color rounded pill label
 * - Displays exactly: Beranda | Alkitab | Perayaan Ibadah
 */
@Composable
fun FloatingSanctuaryFooter(
    visible: Boolean,
    activeTab: FooterTab?,
    language: AppLanguage = AppLanguage.INDONESIAN,
    onSelectTab: (FooterTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalSanctuaryColors.current
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
            initialOffsetY = { it + 48 }
        ) + fadeIn(),
        exit = slideOutVertically(
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            targetOffsetY = { it + 48 }
        ) + fadeOut(),
        modifier = modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Surface(
            color = extra.footerBg,
            shape = RoundedCornerShape(32.dp),
            tonalElevation = 8.dp,
            shadowElevation = 14.dp,
            border = BorderStroke(1.dp, extra.border.copy(alpha = 0.85f)),
            modifier = Modifier.widthIn(max = 460.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FooterPillItem(
                    label = AppStrings.navHome(language),
                    icon = Icons.Rounded.Home,
                    selected = activeTab == FooterTab.BERANDA,
                    tag = "footer_beranda",
                    onClick = { onSelectTab(FooterTab.BERANDA) },
                    modifier = Modifier.weight(0.86f)
                )
                FooterPillItem(
                    label = AppStrings.navBible(language),
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    selected = activeTab == FooterTab.ALKITAB,
                    tag = "footer_alkitab",
                    onClick = { onSelectTab(FooterTab.ALKITAB) },
                    modifier = Modifier.weight(0.98f)
                )
                FooterPillItem(
                    label = AppStrings.navCalendar(language),
                    icon = Icons.Rounded.CalendarMonth,
                    selected = activeTab == FooterTab.KALENDER_LITURGI,
                    tag = "footer_kalender_liturgi",
                    onClick = { onSelectTab(FooterTab.KALENDER_LITURGI) },
                    modifier = Modifier.weight(1.38f)
                )
                FooterPillItem(
                    label = AppStrings.navWorship(language),
                    icon = Icons.Rounded.Church,
                    selected = activeTab == FooterTab.PERAYAAN_IBADAH,
                    tag = "footer_perayaan_ibadah",
                    onClick = { onSelectTab(FooterTab.PERAYAAN_IBADAH) },
                    modifier = Modifier.weight(0.78f)
                )
            }
        }
    }
}

@Composable
private fun FooterPillItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalSanctuaryColors.current
    val activeTint = extra.activeAccent
    val inactiveTint = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag(tag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) activeTint else inactiveTint,
            modifier = Modifier.size(21.dp)
        )
        Spacer(Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (selected) activeTint else Color.Transparent)
                .padding(horizontal = if (selected) 8.dp else 2.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontFamily = InterFontFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 10.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                color = if (selected) extra.onActiveAccent else inactiveTint
            )
        }
    }
}

/**
 * Unnumbered, heading-styled swipe-from-left navigation drawer matching the user's exact hierarchy:
 * Beranda / Firman Allah / Kalender Liturgi / Ibadat / Magisterium (Munus Docendi, Regendi,
 * Sanctificandi) / Buku Lagu / Pengumuman / Aplikasi.
 */
@Composable
fun SanctuaryDrawerSheet(
    currentRoute: AppRoute,
    liturgicalDay: LiturgicalDayInfo,
    language: AppLanguage,
    latinIncludeIndonesian: Boolean,
    darkTheme: Boolean,
    profileName: String,
    profileEmail: String,
    profilePhotoUrl: String,
    isAdmin: Boolean,
    previewAsReader: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleLatinIncludeIndonesian: (Boolean) -> Unit,
    onNavigate: (AppRoute) -> Unit
) {
    val extra = LocalSanctuaryColors.current
    val showIdSub = language == AppLanguage.LATIN && latinIncludeIndonesian
    val initials = profileName.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }.ifBlank { "BK" }

    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        drawerContentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.widthIn(max = 328.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            // Top bar: Theme switch on top-left corner, Language dropdown on top-right corner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (darkTheme) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                        contentDescription = if (darkTheme) "Mode Gelap" else "Mode Terang",
                        tint = extra.activeAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Switch(
                        checked = darkTheme,
                        onCheckedChange = onToggleDarkTheme,
                        modifier = Modifier.testTag("drawer_theme_switch")
                    )
                }
                LanguageDropdownButton(
                    selectedLanguage = language,
                    latinIncludeIndonesian = latinIncludeIndonesian,
                    onSelectLanguage = onSelectLanguage,
                    onToggleLatinIncludeIndonesian = onToggleLatinIncludeIndonesian
                )
            }

            Spacer(Modifier.height(8.dp))

            // Profile Card at top of sidebar above Beranda
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = extra.liturgical.heroFill,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onNavigate(AppRoute.Profile) }
                    .testTag("drawer_profile_item")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .border(2.dp, extra.liturgical.heroInk.copy(alpha = 0.4f), CircleShape)
                            .background(extra.liturgical.heroInk.copy(alpha = 0.14f))
                    ) {
                        if (profilePhotoUrl.isNotBlank()) {
                            AsyncImage(
                                model = profilePhotoUrl,
                                contentDescription = profileName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = initials,
                                fontFamily = LoraFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = extra.liturgical.heroInk
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profileName.ifBlank { "Sahabat Beriman" },
                            fontFamily = LoraFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = extra.liturgical.heroInk
                        )
                        Text(
                            text = profileEmail.ifBlank { "Ketuk untuk kelola profil" },
                            fontFamily = InterFontFamily,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = extra.liturgical.heroInkMuted
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Buka profil",
                        tint = extra.liturgical.heroInkMuted
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Standalone: Beranda
            DrawerSubItem(
                label = AppStrings.navHome(language),
                latinSubLabel = if (showIdSub) "Beranda" else null,
                icon = Icons.Rounded.Home,
                selected = currentRoute is AppRoute.Beranda,
                isTopLevelHeading = true,
                tag = "drawer_beranda",
                onClick = { onNavigate(AppRoute.Beranda) }
            )

            DrawerSectionRule()

            // Firman Allah
            DrawerHeading(
                title = AppStrings.headingWordOfGod(language),
                latinSubLabel = if (showIdSub) "Firman Allah" else null,
                icon = Icons.AutoMirrored.Rounded.MenuBook
            )
            DrawerSubItem(
                label = if (language == AppLanguage.INDONESIAN) "Kitab Suci Perjanjian Lama" else AppStrings.subOldTestament(language),
                latinSubLabel = if (showIdSub) "Kitab Suci Perjanjian Lama" else null,
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                selected = currentRoute is AppRoute.Alkitab && currentRoute.initialTestament == "OT",
                tag = "drawer_ot",
                onClick = { onNavigate(AppRoute.Alkitab(initialTestament = "OT")) }
            )
            DrawerSubItem(
                label = if (language == AppLanguage.INDONESIAN) "Kitab Suci Deutrokanonika" else AppStrings.subDeutero(language),
                latinSubLabel = if (showIdSub) "Kitab Suci Deutrokanonika" else null,
                icon = Icons.Rounded.AutoStories,
                selected = currentRoute is AppRoute.Alkitab && currentRoute.initialTestament == "DEUTERO",
                tag = "drawer_deutero",
                onClick = { onNavigate(AppRoute.Alkitab(initialTestament = "DEUTERO")) }
            )
            DrawerSubItem(
                label = if (language == AppLanguage.INDONESIAN) "Kitab Suci Perjanjian Baru" else AppStrings.subNewTestament(language),
                latinSubLabel = if (showIdSub) "Kitab Suci Perjanjian Baru" else null,
                icon = Icons.Rounded.Book,
                selected = currentRoute is AppRoute.Alkitab && currentRoute.initialTestament == "NT",
                tag = "drawer_nt",
                onClick = { onNavigate(AppRoute.Alkitab(initialTestament = "NT")) }
            )

            DrawerSectionRule()

            // Kalender Liturgi
            DrawerSubItem(
                label = AppStrings.navCalendar(language),
                latinSubLabel = if (showIdSub) "Kalender Liturgi" else null,
                icon = Icons.Rounded.CalendarMonth,
                selected = currentRoute is AppRoute.KalenderLiturgi,
                isTopLevelHeading = true,
                tag = "drawer_kalender",
                onClick = { onNavigate(AppRoute.KalenderLiturgi) }
            )

            DrawerSectionRule()

            // Magisterium dan Ajaran Gereja Katolik (positioned above Ibadah/Worship)
            DrawerHeading(
                title = AppStrings.headingMagisterium(language),
                latinSubLabel = if (showIdSub) "Magisterium dan Ajaran Gereja Katolik" else null,
                icon = LiturgicalIcons.Magisterium
            )
            DrawerSubHeading("Munus Docendi")
            DrawerSubItem(
                AppStrings.magisteriumCategoryTitle("DOCTRINE", language),
                Icons.Rounded.School,
                currentRoute is AppRoute.Magisterium && currentRoute.munus == "DOCENDI" && currentRoute.initialCategory == "DOCTRINE",
                indent = 20.dp,
                latinSubLabel = if (showIdSub) "Doctrine" else null,
                tag = "drawer_docendi_doctrine"
            ) { onNavigate(AppRoute.Magisterium("DOCENDI", "DOCTRINE")) }
            DrawerSubItem(
                AppStrings.magisteriumCategoryTitle("DOGMA", language),
                Icons.Rounded.Verified,
                currentRoute is AppRoute.Magisterium && currentRoute.munus == "DOCENDI" && currentRoute.initialCategory == "DOGMA",
                indent = 20.dp,
                latinSubLabel = if (showIdSub) "Dogma" else null,
                tag = "drawer_docendi_dogma"
            ) { onNavigate(AppRoute.Magisterium("DOCENDI", "DOGMA")) }
            DrawerSubItem(
                AppStrings.magisteriumCategoryTitle("KATEKISMUS", language),
                Icons.AutoMirrored.Rounded.MenuBook,
                currentRoute is AppRoute.Magisterium && currentRoute.munus == "DOCENDI" && (currentRoute.initialCategory == "KATEKISMUS" || currentRoute.initialCategory == null),
                indent = 20.dp,
                latinSubLabel = if (showIdSub) "Katekismus (CCC)" else null,
                tag = "drawer_docendi_katekismus"
            ) { onNavigate(AppRoute.Magisterium("DOCENDI", "KATEKISMUS")) }

            DrawerSubHeading("Munus Regendi")
            DrawerSubItem(
                AppStrings.magisteriumCategoryTitle("COCL_KHK", language),
                Icons.Rounded.Gavel,
                currentRoute is AppRoute.Magisterium && currentRoute.munus == "REGENDI",
                indent = 20.dp,
                latinSubLabel = if (showIdSub) "Hukum Kanonik" else null,
                tag = "drawer_munus_regendi"
            ) { onNavigate(AppRoute.Magisterium("REGENDI", "COCL_KHK")) }

            DrawerSubHeading("Munus Sanctificandi")
            DrawerSubItem(
                AppStrings.magisteriumCategoryTitle("LITURGI", language),
                LiturgicalIcons.SacramentsDove,
                currentRoute is AppRoute.Magisterium && currentRoute.munus == "SANCTIFICANDI" && currentRoute.initialCategory == "LITURGI",
                indent = 20.dp,
                latinSubLabel = if (showIdSub) "Sakramen" else null,
                tag = "drawer_sanctificandi_liturgi"
            ) { onNavigate(AppRoute.Magisterium("SANCTIFICANDI", "LITURGI")) }
            DrawerSubItem(
                AppStrings.magisteriumCategoryTitle("DOKUMEN_LITURGI", language),
                Icons.Rounded.Description,
                currentRoute is AppRoute.Magisterium && currentRoute.munus == "SANCTIFICANDI" && (currentRoute.initialCategory == "DOKUMEN_LITURGI" || currentRoute.initialCategory == null),
                indent = 20.dp,
                latinSubLabel = if (showIdSub) "Dokumen Liturgi" else null,
                tag = "drawer_sanctificandi_dokumen"
            ) { onNavigate(AppRoute.Magisterium("SANCTIFICANDI", "DOKUMEN_LITURGI")) }

            DrawerSectionRule()

            // Ibadah
            DrawerHeading(
                title = AppStrings.navWorship(language),
                latinSubLabel = if (showIdSub) "Ibadah" else null,
                icon = Icons.Rounded.Church
            )
            DrawerSubItem(
                AppStrings.prayersTitle(language),
                Icons.Rounded.VolunteerActivism,
                currentRoute is AppRoute.KumpulanDoa,
                latinSubLabel = if (showIdSub) "Kumpulan Doa" else null,
                tag = "drawer_doa"
            ) { onNavigate(AppRoute.KumpulanDoa) }
            DrawerSubItem(
                AppStrings.rosaryTitle(language),
                LiturgicalIcons.Rosary,
                currentRoute is AppRoute.DoaRosario,
                latinSubLabel = if (showIdSub) "Doa Rosario" else null,
                tag = "drawer_rosario"
            ) { onNavigate(AppRoute.DoaRosario) }
            DrawerSubItem(
                AppStrings.novenaTitle(language),
                Icons.Rounded.SelfImprovement,
                currentRoute is AppRoute.DoaNovena,
                latinSubLabel = if (showIdSub) "Doa Novena" else null,
                tag = "drawer_novena"
            ) { onNavigate(AppRoute.DoaNovena) }
            DrawerSubItem(
                AppStrings.eucharistTitle(language),
                LiturgicalIcons.Eucharist,
                currentRoute is AppRoute.WorshipGuide && currentRoute.guideType == "EUKARISTI",
                latinSubLabel = if (showIdSub) "Tata Perayaan Ekaristi" else null,
                tag = "drawer_ekaristi"
            ) { onNavigate(AppRoute.WorshipGuide("EUKARISTI")) }
            DrawerSubItem(
                AppStrings.liturgyWordTitle(language),
                LiturgicalIcons.LiturgyWord,
                currentRoute is AppRoute.WorshipGuide && currentRoute.guideType == "LITURGI_SABDA",
                latinSubLabel = if (showIdSub) "Tata Perayaan Liturgi Sabda" else null,
                tag = "drawer_liturgi_sabda"
            ) { onNavigate(AppRoute.WorshipGuide("LITURGI_SABDA")) }
            DrawerSubItem(
                AppStrings.massTextsTitle(language),
                Icons.Rounded.Article,
                currentRoute is AppRoute.WorshipGuide && currentRoute.guideType == "TEKS_MISA",
                latinSubLabel = if (showIdSub) "Teks Misa" else null,
                tag = "drawer_teks_misa"
            ) { onNavigate(AppRoute.WorshipGuide("TEKS_MISA")) }

            DrawerSectionRule()

            // Buku Lagu (above Liturgi to match Ibadah footer tab)
            DrawerHeading(
                title = AppStrings.headingHymnal(language),
                latinSubLabel = if (showIdSub) "Buku Lagu" else null,
                icon = Icons.Rounded.LibraryMusic
            )
            DrawerSubItem(
                "Puji Syukur",
                LiturgicalIcons.PujiSyukur,
                currentRoute is AppRoute.BukuLagu && currentRoute.book == "PUJI_SYUKUR",
                tag = "drawer_ps"
            ) { onNavigate(AppRoute.BukuLagu("PUJI_SYUKUR")) }
            DrawerSubItem(
                "Madah Bakti",
                LiturgicalIcons.MadahBakti,
                currentRoute is AppRoute.BukuLagu && currentRoute.book == "MADAH_BAKTI",
                tag = "drawer_mb"
            ) { onNavigate(AppRoute.BukuLagu("MADAH_BAKTI")) }
            DrawerSubItem(
                "Buku Ende dohot Tangiang Katolik (BETK)",
                LiturgicalIcons.Betk,
                currentRoute is AppRoute.BukuLagu && currentRoute.book == "BETK",
                tag = "drawer_betk"
            ) { onNavigate(AppRoute.BukuLagu("BETK")) }

            DrawerSectionRule()

            // Liturgi (Warna, Tahun, Siklus, Perayaan Orang Kudus) — below Buku Lagu
            DrawerHeading(
                title = AppStrings.headingLiturgy(language),
                latinSubLabel = if (showIdSub) "Liturgi" else null,
                icon = Icons.Rounded.Palette
            )
            DrawerSubItem(
                AppStrings.liturgicalColorsTitle(language),
                Icons.Rounded.Palette,
                currentRoute is AppRoute.ArtiWarnaLiturgi && currentRoute.initialTab == "WARNA",
                latinSubLabel = if (showIdSub) "Warna Liturgi" else null,
                tag = "drawer_liturgi_warna"
            ) { onNavigate(AppRoute.ArtiWarnaLiturgi("WARNA")) }
            DrawerSubItem(
                AppStrings.liturgicalYearTitle(language),
                Icons.Rounded.EventRepeat,
                currentRoute is AppRoute.ArtiWarnaLiturgi && currentRoute.initialTab == "TAHUN",
                latinSubLabel = if (showIdSub) "Tahun Liturgi" else null,
                tag = "drawer_liturgi_tahun"
            ) { onNavigate(AppRoute.ArtiWarnaLiturgi("TAHUN")) }
            DrawerSubItem(
                AppStrings.liturgicalCycleTitle(language),
                LiturgicalIcons.LiturgicalCycle,
                currentRoute is AppRoute.ArtiWarnaLiturgi && currentRoute.initialTab == "SIKLUS",
                latinSubLabel = if (showIdSub) "Siklus Liturgi" else null,
                tag = "drawer_liturgi_siklus"
            ) { onNavigate(AppRoute.ArtiWarnaLiturgi("SIKLUS")) }
            DrawerSubItem(
                AppStrings.saintsCelebrationTitle(language),
                Icons.Rounded.AutoAwesome,
                currentRoute is AppRoute.ArtiWarnaLiturgi && currentRoute.initialTab == "SANTO",
                latinSubLabel = if (showIdSub) "Perayaan Orang Kudus" else null,
                tag = "drawer_liturgi_santo"
            ) { onNavigate(AppRoute.ArtiWarnaLiturgi("SANTO")) }

            DrawerSectionRule()

            // Gereja Katolik di Indonesia (after Liturgi, before Pengumuman)
            DrawerHeading(
                title = AppStrings.headingCatholicChurchId(language),
                latinSubLabel = if (showIdSub) "Gereja Katolik di Indonesia" else null,
                icon = LiturgicalIcons.CrucifixCorpus
            )
            DrawerSubItem(
                label = AppStrings.kwiTitle(language),
                icon = Icons.Rounded.AccountBalance,
                iconRes = R.drawable.ic_logo_kwi,
                selected = currentRoute is AppRoute.GerejaIndonesia && currentRoute.initialTab == "KWI",
                latinSubLabel = if (showIdSub) "Konferensi Wali Gereja Indonesia" else null,
                tag = "drawer_gcid_kwi"
            ) { onNavigate(AppRoute.GerejaIndonesia("KWI")) }
            DrawerSubItem(
                label = AppStrings.keuskupanTitle(language),
                icon = Icons.Rounded.AccountBalance,
                selected = currentRoute is AppRoute.GerejaIndonesia && currentRoute.initialTab == "KEUSKUPAN",
                latinSubLabel = if (showIdSub) "Keuskupan di Indonesia" else null,
                tag = "drawer_gcid_keuskupan"
            ) { onNavigate(AppRoute.GerejaIndonesia("KEUSKUPAN")) }
            DrawerSubItem(
                label = AppStrings.kongregasiTitle(language),
                icon = Icons.Rounded.Diversity3,
                selected = currentRoute is AppRoute.GerejaIndonesia && currentRoute.initialTab == "KONGREGASI",
                latinSubLabel = if (showIdSub) "Kongregasi dan Persaudaraan Biara" else null,
                tag = "drawer_gcid_kongregasi"
            ) { onNavigate(AppRoute.GerejaIndonesia("KONGREGASI")) }
            DrawerSubItem(
                label = AppStrings.karyaTitle(language),
                icon = Icons.Rounded.VolunteerActivism,
                selected = currentRoute is AppRoute.GerejaIndonesia && currentRoute.initialTab == "KARYA",
                latinSubLabel = if (showIdSub) "Karya Pendidikan, Sosial dan Kesehatan" else null,
                tag = "drawer_gcid_karya"
            ) { onNavigate(AppRoute.GerejaIndonesia("KARYA")) }
            DrawerSubItem(
                label = AppStrings.awamTitle(language),
                icon = Icons.Rounded.Groups,
                selected = currentRoute is AppRoute.GerejaIndonesia && currentRoute.initialTab == "AWAM",
                latinSubLabel = if (showIdSub) "Kaum Awam dan Organisasi" else null,
                tag = "drawer_gcid_awam"
            ) { onNavigate(AppRoute.GerejaIndonesia("AWAM")) }

            DrawerSectionRule()

            // Pengumuman
            DrawerSubItem(
                label = AppStrings.headingAnnouncements(language),
                latinSubLabel = if (showIdSub) "Pengumuman" else null,
                icon = Icons.Rounded.Campaign,
                selected = currentRoute is AppRoute.Pengumuman,
                isTopLevelHeading = true,
                tag = "drawer_pengumuman",
                onClick = { onNavigate(AppRoute.Pengumuman) }
            )

            DrawerSectionRule()

            // Aplikasi
            DrawerHeading(
                title = AppStrings.headingApp(language),
                latinSubLabel = if (showIdSub) "Aplikasi" else null,
                icon = Icons.Rounded.Settings
            )
            DrawerSubItem(
                AppStrings.settingsTitle(language),
                Icons.Rounded.Settings,
                currentRoute is AppRoute.Pengaturan,
                latinSubLabel = if (showIdSub) "Pengaturan" else null,
                tag = "drawer_pengaturan"
            ) { onNavigate(AppRoute.Pengaturan) }
            DrawerSubItem(
                AppStrings.developerTitle(language),
                Icons.Rounded.Info,
                currentRoute is AppRoute.PengembangAplikasi,
                latinSubLabel = if (showIdSub) "Pengembang Aplikasi" else null,
                tag = "drawer_pengembang"
            ) { onNavigate(AppRoute.PengembangAplikasi) }
            DrawerSubItem(
                AppStrings.offeringTitle(language),
                Icons.Rounded.FavoriteBorder,
                currentRoute is AppRoute.PersembahanKasih,
                latinSubLabel = if (showIdSub) "Persembahan Kasih" else null,
                tag = "drawer_persembahan"
            ) { onNavigate(AppRoute.PersembahanKasih) }

            if (isAdmin && !previewAsReader) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = extra.activeAccent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, extra.activeAccent.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onNavigate(AppRoute.AdminStudio) }
                        .testTag("drawer_admin_studio")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.AdminPanelSettings,
                            contentDescription = "Admin Studio",
                            tint = extra.activeAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Admin Studio · CSV",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = extra.activeAccent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerHeading(
    title: String,
    icon: ImageVector? = null,
    latinSubLabel: String? = null
) {
    val extra = LocalSanctuaryColors.current
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.padding(start = 10.dp, top = 8.dp, bottom = 6.dp, end = 8.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = extra.activeAccent,
                modifier = Modifier.padding(top = 1.dp).size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
        }
        Column {
            Text(
                text = title,
                fontFamily = LoraFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                lineHeight = 22.sp,
                letterSpacing = 0.2.sp,
                color = extra.activeAccent
            )
            if (!latinSubLabel.isNullOrBlank() && latinSubLabel != title) {
                Text(
                    text = latinSubLabel,
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DrawerSubHeading(title: String) {
    Text(
        text = title,
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.5.sp,
        letterSpacing = 0.3.sp,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(start = 18.dp, top = 8.dp, bottom = 2.dp)
    )
}

@Composable
private fun DrawerSectionRule() {
    val extra = LocalSanctuaryColors.current
    HorizontalDivider(
        color = extra.border.copy(alpha = 0.7f),
        thickness = 1.dp,
        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
    )
}

@Composable
private fun DrawerSubItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    isTopLevelHeading: Boolean = false,
    indent: androidx.compose.ui.unit.Dp = 10.dp,
    latinSubLabel: String? = null,
    @DrawableRes iconRes: Int? = null,
    tag: String,
    onClick: () -> Unit
) {
    val extra = LocalSanctuaryColors.current
    val itemTint = when {
        isTopLevelHeading || selected -> extra.activeAccent
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) extra.activeAccent.copy(alpha = 0.16f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(start = indent, end = 12.dp, top = 10.dp, bottom = 10.dp)
            .testTag(tag)
    ) {
        if (iconRes != null) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                colorFilter = ColorFilter.tint(itemTint),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .padding(top = if (isTopLevelHeading) 1.dp else 0.dp)
                    .size(if (isTopLevelHeading) 20.dp else 18.dp)
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = itemTint,
                modifier = Modifier
                    .padding(top = if (isTopLevelHeading) 1.dp else 0.dp)
                    .size(if (isTopLevelHeading) 20.dp else 18.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontFamily = if (isTopLevelHeading) LoraFontFamily else InterFontFamily,
                fontWeight = when {
                    isTopLevelHeading -> FontWeight.Bold
                    selected -> FontWeight.SemiBold
                    else -> FontWeight.Medium
                },
                fontSize = if (isTopLevelHeading) 17.sp else 13.5.sp,
                color = when {
                    isTopLevelHeading || selected -> extra.activeAccent
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 3,
                lineHeight = if (isTopLevelHeading) 22.sp else 18.sp
            )
            if (!latinSubLabel.isNullOrBlank() && latinSubLabel != label) {
                Text(
                    text = latinSubLabel,
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    maxLines = 2
                )
            }
        }
    }
}

/**
 * Standardized page header across the entire app:
 * - Fixed top-left three-line menu button at identical coordinates on every page
 * - Uniform 22.sp bold Lora title tinted in the daily liturgical color
 * - No subtitle text below the title (except optional Latin->Indonesian companion line when LA+ID active)
 */
@Composable
fun SubScreenHeader(
    title: String,
    subtitle: String? = null,
    latinSubTitle: String? = null,
    onMenuClick: () -> Unit,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val extra = LocalSanctuaryColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .heightIn(min = 60.dp)
            .padding(start = 6.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onMenuClick, modifier = Modifier.testTag("header_menu_button")) {
            Icon(
                Icons.Rounded.Menu,
                contentDescription = "Buka Menu",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
        Spacer(Modifier.width(2.dp))
        Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
            Text(
                text = title,
                fontFamily = LoraFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 27.sp,
                maxLines = 2,
                color = extra.activeAccent
            )
            if (!latinSubTitle.isNullOrBlank() && latinSubTitle != title) {
                Text(
                    text = latinSubTitle,
                    fontFamily = InterFontFamily,
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        actions()
    }
}

@Composable
fun LanguagePillBar(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalSanctuaryColors.current
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppLanguage.entries.forEach { lang ->
            val active = lang == selected
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .background(if (active) extra.activeAccent else MaterialTheme.colorScheme.surfaceVariant)
                    .border(
                        width = 1.dp,
                        color = if (active) extra.activeAccent else extra.border,
                        shape = RoundedCornerShape(50)
                    )
                    .clickable { onSelect(lang) }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("lang_pill_${lang.code}")
            ) {
                Text(
                    text = lang.shortLabel,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = if (active) extra.onActiveAccent else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Wraps a horizontal title/chip LazyRow with sleek, transparent flanking left/right
 * triangular arrows tightly scoped to the title row (zero full-height dark bar or overlay).
 * Each arrow smoothly collapses away when scrolled to its respective edge.
 */
@Composable
fun HorizontalScrollWithArrows(
    listState: LazyListState,
    modifier: Modifier = Modifier,
    edgeBackgroundColor: Color = Color.Transparent,
    scrollByItems: Int = 3,
    content: @Composable () -> Unit
) {
    val extra = LocalSanctuaryColors.current
    val scope = rememberCoroutineScope()
    val canLeft = listState.canScrollBackward
    val canRight = listState.canScrollForward
    val leftAlpha by animateFloatAsState(
        targetValue = if (canLeft) 1f else 0f,
        animationSpec = tween(durationMillis = 160),
        label = "scrollLeftArrowAlpha"
    )
    val rightAlpha by animateFloatAsState(
        targetValue = if (canRight) 1f else 0f,
        animationSpec = tween(durationMillis = 160),
        label = "scrollRightArrowAlpha"
    )
    val leftWidth by animateDpAsState(
        targetValue = if (canLeft) 24.dp else 0.dp,
        animationSpec = tween(durationMillis = 160),
        label = "scrollLeftArrowWidth"
    )
    val rightWidth by animateDpAsState(
        targetValue = if (canRight) 24.dp else 0.dp,
        animationSpec = tween(durationMillis = 160),
        label = "scrollRightArrowWidth"
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leftWidth > 0.5.dp) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(leftWidth)
                    .heightIn(min = 36.dp)
                    .graphicsLayer { alpha = leftAlpha }
                    .clickable(enabled = canLeft) {
                        scope.launch {
                            val target = (listState.firstVisibleItemIndex - scrollByItems).coerceAtLeast(0)
                            listState.animateScrollToItem(target)
                        }
                    }
                    .testTag("scroll_arrow_left")
            ) {
                Canvas(modifier = Modifier.size(width = 7.dp, height = 11.dp)) {
                    val path = Path().apply {
                        moveTo(size.width, 0f)
                        lineTo(0f, size.height / 2f)
                        lineTo(size.width, size.height)
                        close()
                    }
                    drawPath(path, color = extra.activeAccent.copy(alpha = 0.85f))
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                .drawWithContent {
                    drawContent()
                    val fadePx = 12.dp.toPx()
                    if (leftAlpha > 0.01f && size.width > fadePx * 2f) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Black.copy(alpha = 1f - leftAlpha), Color.Black),
                                startX = 0f,
                                endX = fadePx
                            ),
                            topLeft = Offset.Zero,
                            size = Size(fadePx, size.height),
                            blendMode = BlendMode.DstIn
                        )
                    }
                    if (rightAlpha > 0.01f && size.width > fadePx * 2f) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Black, Color.Black.copy(alpha = 1f - rightAlpha)),
                                startX = size.width - fadePx,
                                endX = size.width
                            ),
                            topLeft = Offset(size.width - fadePx, 0f),
                            size = Size(fadePx, size.height),
                            blendMode = BlendMode.DstIn
                        )
                    }
                }
        ) {
            content()
        }

        if (rightWidth > 0.5.dp) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(rightWidth)
                    .heightIn(min = 36.dp)
                    .graphicsLayer { alpha = rightAlpha }
                    .clickable(enabled = canRight) {
                        scope.launch {
                            val total = listState.layoutInfo.totalItemsCount
                            val target = (listState.firstVisibleItemIndex + scrollByItems)
                                .coerceAtMost((total - 1).coerceAtLeast(0))
                            listState.animateScrollToItem(target)
                        }
                    }
                    .testTag("scroll_arrow_right")
            ) {
                Canvas(modifier = Modifier.size(width = 7.dp, height = 11.dp)) {
                    val path = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(size.width, size.height / 2f)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(path, color = extra.activeAccent.copy(alpha = 0.85f))
                }
            }
        }
    }
}
