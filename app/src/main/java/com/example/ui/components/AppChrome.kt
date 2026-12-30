package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.LiturgicalDayInfo
import com.example.ui.AppRoute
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
                    label = "Beranda",
                    icon = Icons.Rounded.Home,
                    selected = activeTab == FooterTab.BERANDA,
                    tag = "footer_beranda",
                    onClick = { onSelectTab(FooterTab.BERANDA) },
                    modifier = Modifier.weight(0.86f)
                )
                FooterPillItem(
                    label = "Kitab Suci",
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    selected = activeTab == FooterTab.ALKITAB,
                    tag = "footer_alkitab",
                    onClick = { onSelectTab(FooterTab.ALKITAB) },
                    modifier = Modifier.weight(0.98f)
                )
                FooterPillItem(
                    label = "Kalender Liturgi",
                    icon = Icons.Rounded.CalendarMonth,
                    selected = activeTab == FooterTab.KALENDER_LITURGI,
                    tag = "footer_kalender_liturgi",
                    onClick = { onSelectTab(FooterTab.KALENDER_LITURGI) },
                    modifier = Modifier.weight(1.38f)
                )
                FooterPillItem(
                    label = "Ibadah",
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
    isAdmin: Boolean,
    previewAsReader: Boolean,
    onNavigate: (AppRoute) -> Unit
) {
    val extra = LocalSanctuaryColors.current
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
            // Editorial Sanctuary Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(extra.liturgical.heroFill)
                    .padding(16.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(extra.liturgical.heroAccentDot)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "KALENDER LITURGI",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 1.sp,
                            color = extra.liturgical.heroInkMuted
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Bibel Katolik Hata Batak Toba",
                        fontFamily = LoraFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        lineHeight = 23.sp,
                        color = extra.liturgical.heroInk
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${liturgicalDay.seasonNameId} · Thn ${liturgicalDay.sundayCycle} / ${liturgicalDay.weekdayCycle}",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = extra.liturgical.heroInkMuted
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Standalone: Beranda
            DrawerSubItem(
                label = "Beranda",
                icon = Icons.Rounded.Home,
                selected = currentRoute is AppRoute.Beranda,
                isTopLevelHeading = true,
                tag = "drawer_beranda",
                onClick = { onNavigate(AppRoute.Beranda) }
            )

            DrawerSectionRule()

            // Firman Allah
            DrawerHeading("Firman Allah", Icons.AutoMirrored.Rounded.MenuBook)
            DrawerSubItem(
                label = "Kitab Suci Perjanjian Lama",
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                selected = currentRoute is AppRoute.Alkitab && currentRoute.initialTestament == "OT",
                tag = "drawer_ot",
                onClick = { onNavigate(AppRoute.Alkitab(initialTestament = "OT")) }
            )
            DrawerSubItem(
                label = "Kitab Suci Deutrokanonika",
                icon = Icons.Rounded.AutoStories,
                selected = currentRoute is AppRoute.Alkitab && currentRoute.initialTestament == "DEUTERO",
                tag = "drawer_deutero",
                onClick = { onNavigate(AppRoute.Alkitab(initialTestament = "DEUTERO")) }
            )
            DrawerSubItem(
                label = "Kitab Suci Perjanjian Baru",
                icon = Icons.Rounded.Book,
                selected = currentRoute is AppRoute.Alkitab && currentRoute.initialTestament == "NT",
                tag = "drawer_nt",
                onClick = { onNavigate(AppRoute.Alkitab(initialTestament = "NT")) }
            )

            DrawerSectionRule()

            // Kalender Liturgi
            DrawerSubItem(
                label = "Kalender Liturgi",
                icon = Icons.Rounded.CalendarMonth,
                selected = currentRoute is AppRoute.KalenderLiturgi,
                isTopLevelHeading = true,
                tag = "drawer_kalender",
                onClick = { onNavigate(AppRoute.KalenderLiturgi) }
            )

            DrawerSectionRule()

            // Ibadah
            DrawerHeading("Ibadah", Icons.Rounded.Church)
            DrawerSubItem(
                "Warna Liturgi",
                Icons.Rounded.Palette,
                currentRoute is AppRoute.ArtiWarnaLiturgi,
                tag = "drawer_arti_warna"
            ) { onNavigate(AppRoute.ArtiWarnaLiturgi) }
            DrawerSubItem("Kumpulan Doa", Icons.Rounded.VolunteerActivism, currentRoute is AppRoute.KumpulanDoa, tag = "drawer_doa") {
                onNavigate(AppRoute.KumpulanDoa)
            }
            DrawerSubItem("Doa Rosario", LiturgicalIcons.Rosary, currentRoute is AppRoute.DoaRosario, tag = "drawer_rosario") {
                onNavigate(AppRoute.DoaRosario)
            }
            DrawerSubItem("Doa Novena", Icons.Rounded.SelfImprovement, currentRoute is AppRoute.DoaNovena, tag = "drawer_novena") {
                onNavigate(AppRoute.DoaNovena)
            }
            DrawerSubItem(
                "Tata Perayaan Ekaristi",
                LiturgicalIcons.Eucharist,
                currentRoute is AppRoute.WorshipGuide && currentRoute.guideType == "EUKARISTI",
                tag = "drawer_ekaristi"
            ) { onNavigate(AppRoute.WorshipGuide("EUKARISTI")) }
            DrawerSubItem(
                "Tata Perayaan Liturgi Sabda",
                LiturgicalIcons.LiturgyWord,
                currentRoute is AppRoute.WorshipGuide && currentRoute.guideType == "LITURGI_SABDA",
                tag = "drawer_liturgi_sabda"
            ) { onNavigate(AppRoute.WorshipGuide("LITURGI_SABDA")) }
            DrawerSubItem(
                "Teks Misa",
                Icons.Rounded.Article,
                currentRoute is AppRoute.WorshipGuide && currentRoute.guideType == "TEKS_MISA",
                tag = "drawer_teks_misa"
            ) { onNavigate(AppRoute.WorshipGuide("TEKS_MISA")) }

            DrawerSectionRule()

            // Magisterium dan Ajaran Gereja Katolik
            DrawerHeading("Magisterium dan Ajaran Gereja Katolik", LiturgicalIcons.Magisterium)
            DrawerSubHeading("Munus Docendi")
            DrawerSubItem(
                "Doctrine & Katekismus (CCC)",
                Icons.Rounded.School,
                currentRoute is AppRoute.Magisterium && currentRoute.munus == "DOCENDI",
                indent = 20.dp,
                tag = "drawer_munus_docendi"
            ) { onNavigate(AppRoute.Magisterium("DOCENDI", "DOCTRINE")) }

            DrawerSubHeading("Munus Regendi")
            DrawerSubItem(
                "Hukum Kanonik (CoCL / KHK)",
                Icons.Rounded.Gavel,
                currentRoute is AppRoute.Magisterium && currentRoute.munus == "REGENDI",
                indent = 20.dp,
                tag = "drawer_munus_regendi"
            ) { onNavigate(AppRoute.Magisterium("REGENDI")) }

            DrawerSubHeading("Munus Sanctificandi")
            DrawerSubItem(
                "Dokumen Liturgi & Sakramen",
                Icons.Rounded.AutoAwesome,
                currentRoute is AppRoute.Magisterium && currentRoute.munus == "SANCTIFICANDI",
                indent = 20.dp,
                tag = "drawer_munus_sanctificandi"
            ) { onNavigate(AppRoute.Magisterium("SANCTIFICANDI")) }

            DrawerSectionRule()

            // Buku Lagu
            DrawerHeading("Buku Lagu", Icons.Rounded.LibraryMusic)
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

            // Pengumuman
            DrawerSubItem(
                label = "Pengumuman",
                icon = Icons.Rounded.Campaign,
                selected = currentRoute is AppRoute.Pengumuman,
                isTopLevelHeading = true,
                tag = "drawer_pengumuman",
                onClick = { onNavigate(AppRoute.Pengumuman) }
            )

            DrawerSectionRule()

            // Aplikasi
            DrawerHeading("Aplikasi", Icons.Rounded.Settings)
            DrawerSubItem("Pengaturan", Icons.Rounded.Settings, currentRoute is AppRoute.Pengaturan, tag = "drawer_pengaturan") {
                onNavigate(AppRoute.Pengaturan)
            }
            DrawerSubItem("Pengembang Aplikasi", Icons.Rounded.Info, currentRoute is AppRoute.PengembangAplikasi, tag = "drawer_pengembang") {
                onNavigate(AppRoute.PengembangAplikasi)
            }
            DrawerSubItem("Persembahan Kasih", Icons.Rounded.FavoriteBorder, currentRoute is AppRoute.PersembahanKasih, tag = "drawer_persembahan") {
                onNavigate(AppRoute.PersembahanKasih)
            }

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
private fun DrawerHeading(title: String, icon: ImageVector? = null) {
    val extra = LocalSanctuaryColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(start = 10.dp, top = 8.dp, bottom = 6.dp, end = 8.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = extra.activeAccent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
        }
        Text(
            text = title,
            fontFamily = LoraFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            lineHeight = 22.sp,
            letterSpacing = 0.2.sp,
            color = extra.activeAccent
        )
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
    tag: String,
    onClick: () -> Unit
) {
    val extra = LocalSanctuaryColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) extra.activeAccent.copy(alpha = 0.16f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(start = indent, end = 12.dp, top = 8.dp, bottom = 8.dp)
            .testTag(tag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = when {
                isTopLevelHeading || selected -> extra.activeAccent
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.size(if (isTopLevelHeading) 20.dp else 18.dp)
        )
        Spacer(Modifier.width(12.dp))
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
    }
}

@Composable
fun SubScreenHeader(
    title: String,
    subtitle: String? = null,
    onMenuClick: () -> Unit,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val extra = LocalSanctuaryColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onMenuClick, modifier = Modifier.testTag("header_menu_button")) {
                Icon(
                    Icons.Rounded.Menu,
                    contentDescription = "Buka Menu",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            if (onBackClick != null) {
                IconButton(onClick = onBackClick, modifier = Modifier.testTag("header_back_button")) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                Text(
                    text = title,
                    fontFamily = LoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 25.sp,
                    maxLines = 3,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = extra.activeAccent,
                        maxLines = 2
                    )
                }
            }
            actions()
        }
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
