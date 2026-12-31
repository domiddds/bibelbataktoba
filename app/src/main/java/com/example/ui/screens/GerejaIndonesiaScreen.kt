package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AppLanguage
import com.example.ui.AppStrings
import com.example.ui.MainViewModel
import com.example.ui.components.HorizontalScrollWithArrows
import com.example.ui.components.LiturgicalIcons
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiterataFontFamily
import com.example.ui.theme.LocalSanctuaryColors
import com.example.ui.theme.LoraFontFamily

private enum class GerejaTab {
    KWI,
    KEUSKUPAN,
    KONGREGASI,
    KARYA,
    AWAM;

    companion object {
        fun fromKey(key: String): GerejaTab =
            entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: KWI
    }
}

private data class ChurchDirectoryEntry(
    val title: String,
    val tag: String,
    val description: String
)

private val kwiEntries = listOf(
    ChurchDirectoryEntry(
        "Profil & Peran KWI",
        "KWI",
        "Konferensi Waligereja Indonesia (KWI) adalah lembaga persatuan para uskup Gereja Katolik di Indonesia yang berpusat di Jakarta, didirikan pada 1924 (sebagai Majelis Agung Waligereja Indonesia / MAWI dan bernama KWI sejak 1987)."
    ),
    ChurchDirectoryEntry(
        "Komisi & Lembaga",
        "Pastoral",
        "KWI melayani melalui berbagai komisi seperti Komisi Liturgi, Komisi Kitab Suci, Komisi Kateketik, Komisi Kepemudaan, Komisi Pendidikan, Komisi Pengembangan Sosial Ekonomi (PSE), dan Komisi Keadilan Perdamaian & Pastoral Migran-Perantau."
    ),
    ChurchDirectoryEntry(
        "Sekretariat Jenderal",
        "Alamat",
        "Jl. Cut Meutia No. 10, Jakarta Pusat. KWI menjadi penghubung pastoral antara Gereja Katolik di seluruh nusantara dengan Takhta Suci Vatikan serta mitra dialog lintas agama."
    )
)

private val keuskupanEntries = listOf(
    ChurchDirectoryEntry("Keuskupan Agung Medan", "Sumatera", "Membawahi Keuskupan Padang dan Keuskupan Sibolga."),
    ChurchDirectoryEntry("Keuskupan Agung Palembang", "Sumatera", "Membawahi Keuskupan Pangkalpinang dan Keuskupan Tanjungkarang."),
    ChurchDirectoryEntry("Keuskupan Agung Jakarta", "Jawa", "Membawahi Keuskupan Bandung dan Keuskupan Bogor."),
    ChurchDirectoryEntry("Keuskupan Agung Semarang", "Jawa", "Membawahi Keuskupan Malang, Keuskupan Purwokerto, dan Keuskupan Surabaya."),
    ChurchDirectoryEntry("Keuskupan Agung Pontianak", "Kalimantan", "Membawahi Keuskupan Ketapang, Keuskupan Sanggau, dan Keuskupan Sintang."),
    ChurchDirectoryEntry("Keuskupan Agung Samarinda", "Kalimantan", "Membawahi Keuskupan Banjarmasin, Keuskupan Palangkaraya, dan Keuskupan Tanjung Selor."),
    ChurchDirectoryEntry("Keuskupan Agung Makassar", "Sulawesi", "Membawahi Keuskupan Amboina dan Keuskupan Manado."),
    ChurchDirectoryEntry("Keuskupan Agung Ende", "Nusa Tenggara", "Membawahi Keuskupan Denpasar, Keuskupan Larantuka, Keuskupan Maumere, Keuskupan Ruteng, dan Keuskupan Labuan Bajo."),
    ChurchDirectoryEntry("Keuskupan Agung Kupang", "Nusa Tenggara", "Membawahi Keuskupan Atambua dan Keuskupan Weetebula."),
    ChurchDirectoryEntry("Keuskupan Agung Merauke", "Papua", "Membawahi Keuskupan Agats, Keuskupan Jayapura, Keuskupan Manokwari-Sorong, dan Keuskupan Timika.")
)

private val kongregasiEntries = listOf(
    ChurchDirectoryEntry("Tarekat Imam & Bruder", "Religius", "OFM, OFMCap, OFMConv, SJ, MSC, SVD, SCJ, MSF, OMI, O.Carm, CSE, CICM, SS.CC, SX, CMM, FIC, dan banyak lagi yang melayani paroki, seminari, serta misi di seluruh Indonesia."),
    ChurchDirectoryEntry("Kongregasi Suster", "Religius", "OSU, CB, FMM, SSpS, RGS, HK, KFS, PRR, PMY, SFD, AK, OSF, SCMM, dan berbagai tarekat biarawati yang mengabdi di bidang pendidikan, kesehatan, sosial, dan kontemplatif."),
    ChurchDirectoryEntry("Persaudaraan & Biara Kontemplatif", "Doa", "Biara Karmelit (OCD), Trappis (OCSO), dan Klaris (OSC) yang setia menopang Gereja dan bangsa melalui hidup doa tanpa henti.")
)

private val karyaEntries = listOf(
    ChurchDirectoryEntry("Karya Pendidikan", "Pendidikan", "Ribuan sekolah TK hingga SMA/SMK serta perguruan tinggi Katolik di seluruh nusantara yang mencerdaskan bangsa dengan nilai kasih, kejujuran, dan pelayanan."),
    ChurchDirectoryEntry("Karya Kesehatan", "Kesehatan", "Rumah sakit, klinik, balai pengobatan, dan panti perawatan Katolik yang hadir bagi sesama tanpa memandang latar belakang."),
    ChurchDirectoryEntry("Karya Sosial & Karitatif", "Sosial", "Karina KWI (Caritas Indonesia), panti asuhan, rumah singgah, pendampingan masyarakat adat, serta respon kemanusiaan bagi korban bencana alam.")
)

private val awamEntries = listOf(
    ChurchDirectoryEntry("Orang Muda Katolik (OMK)", "Kepemudaan", "Wadah pembinaan iman, persaudaraan, kreativitas, dan pelayanan sosial kaum muda Katolik di paroki dan keuskupan."),
    ChurchDirectoryEntry("Wanita Katolik RI (WKRI)", "Kemasyarakatan", "Organisasi perempuan Katolik yang aktif dalam karya sosial, keluarga, pendidikan, dan pemberdayaan masyarakat."),
    ChurchDirectoryEntry("Pemuda Katolik & PMKRI", "Kebangsaan", "Organisasi kepemudaan dan mahasiswa Katolik yang menumbuhkan kepemimpinan berjiwa Kristiani dan cinta tanah air."),
    ChurchDirectoryEntry("Kerasulan Doa & Devosi", "Rohani", "Legio Maria, Persekutuan Doa Karismatik Katolik (PDKK), Komunitas Tritunggal Mahakudus (KTM), serta berbagai gerakan awam lainnya.")
)

@Composable
fun GerejaIndonesiaScreen(
    initialTabKey: String = "KWI",
    viewModel: MainViewModel,
    nestedScrollConnection: NestedScrollConnection,
    onOpenDrawer: () -> Unit,
    onBack: () -> Unit
) {
    val extra = LocalSanctuaryColors.current
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    var activeTab by remember(initialTabKey) { mutableStateOf(GerejaTab.fromKey(initialTabKey)) }
    val showIdSub = prefs.language == AppLanguage.LATIN && prefs.latinIncludeIndonesian
    val tabsState = rememberLazyListState()

    val tabTitle = when (activeTab) {
        GerejaTab.KWI -> AppStrings.kwiTitle(prefs.language)
        GerejaTab.KEUSKUPAN -> AppStrings.keuskupanTitle(prefs.language)
        GerejaTab.KONGREGASI -> AppStrings.kongregasiTitle(prefs.language)
        GerejaTab.KARYA -> AppStrings.karyaTitle(prefs.language)
        GerejaTab.AWAM -> AppStrings.awamTitle(prefs.language)
    }
    val tabTitleId = when (activeTab) {
        GerejaTab.KWI -> "Konferensi Wali Gereja Indonesia"
        GerejaTab.KEUSKUPAN -> "Keuskupan di Indonesia"
        GerejaTab.KONGREGASI -> "Kongregasi dan Persaudaraan Biara"
        GerejaTab.KARYA -> "Karya Pendidikan, Sosial dan Kesehatan"
        GerejaTab.AWAM -> "Kaum Awam dan Organisasi"
    }

    val entries = when (activeTab) {
        GerejaTab.KWI -> kwiEntries
        GerejaTab.KEUSKUPAN -> keuskupanEntries
        GerejaTab.KONGREGASI -> kongregasiEntries
        GerejaTab.KARYA -> karyaEntries
        GerejaTab.AWAM -> awamEntries
    }

    LaunchedEffect(activeTab) {
        tabsState.animateScrollToItem(activeTab.ordinal)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(
            title = tabTitle,
            latinSubTitle = if (showIdSub) tabTitleId else null,
            onMenuClick = onOpenDrawer
        )

        HorizontalScrollWithArrows(
            listState = tabsState,
            modifier = Modifier.fillMaxWidth()
        ) {
            LazyRow(
                state = tabsState,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(GerejaTab.entries) { tab ->
                    val label = when (tab) {
                        GerejaTab.KWI -> "KWI"
                        GerejaTab.KEUSKUPAN -> "Keuskupan"
                        GerejaTab.KONGREGASI -> "Kongregasi"
                        GerejaTab.KARYA -> "Karya"
                        GerejaTab.AWAM -> "Kaum Awam"
                    }
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        leadingIcon = {
                            if (tab == GerejaTab.KWI) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_logo_kwi),
                                    contentDescription = null,
                                    colorFilter = ColorFilter.tint(
                                        if (activeTab == tab) extra.activeAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                val icon = when (tab) {
                                    GerejaTab.KEUSKUPAN -> Icons.Rounded.AccountBalance
                                    GerejaTab.KONGREGASI -> Icons.Rounded.Diversity3
                                    GerejaTab.KARYA -> Icons.Rounded.VolunteerActivism
                                    else -> Icons.Rounded.Groups
                                }
                                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        },
                        label = { Text(label, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp) },
                        modifier = Modifier.testTag("gereja_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().nestedScroll(nestedScrollConnection),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (activeTab == GerejaTab.KWI) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = extra.liturgical.heroFill,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(extra.liturgical.heroInk.copy(alpha = 0.1f))
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_logo_kwi),
                                    contentDescription = "Logo KWI",
                                    colorFilter = ColorFilter.tint(extra.liturgical.heroInk),
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(58.dp)
                                )
                            }
                            Spacer(Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "KWI",
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    letterSpacing = 1.sp,
                                    color = extra.liturgical.heroInkMuted
                                )
                                Text(
                                    text = "Konferensi Waligereja Indonesia",
                                    fontFamily = LoraFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    lineHeight = 24.sp,
                                    color = extra.liturgical.heroInk
                                )
                            }
                        }
                    }
                }
            }

            items(entries, key = { "${activeTab.name}_${it.title}" }) { entry ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = extra.activeAccent.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = entry.tag,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = extra.activeAccent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = entry.title,
                            fontFamily = LoraFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = entry.description,
                            fontFamily = LiterataFontFamily,
                            fontSize = 14.5.sp,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
