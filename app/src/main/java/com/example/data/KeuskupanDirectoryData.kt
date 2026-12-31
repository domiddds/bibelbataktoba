package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Structured Indonesian Catholic Church hierarchy matching:
 * Regio / Special Ordinariate (Level 1)
 *   -> Keuskupan (Level 2, single-open accordion with sample icon)
 *     -> Vikariat Episkopal / Dekanat (italic title before Paroki, interchangeable)
 *       -> Paroki (Level 3 bordered container)
 *         -> Rayon (italic title before Stasi/Kapel, optional grouping)
 *           -> Stasi / Kapel (Level 4 bordered container)
 */
data class StasiEntry(
    val name: String,
    val type: String = "Stasi", // "Stasi" or "Kapel"
    val note: String = ""
)

data class RayonGroup(
    val label: String, // e.g., "Rayon Cinta Rame" (blank if ungrouped directly under Paroki)
    val stations: List<StasiEntry>
)

data class ParokiEntry(
    val name: String,
    val location: String = "",
    val rayons: List<RayonGroup> = emptyList()
)

data class VikariatOrDekanatGroup(
    val label: String, // e.g., "Vikariat Episkopal Aek Kanopan" or "Dekanat Jakarta Pusat"
    val parishes: List<ParokiEntry>
)

data class KeuskupanEntry(
    val id: String,
    val name: String,
    val seatCity: String,
    val icon: ImageVector,
    val subdivisions: List<VikariatOrDekanatGroup>
)

data class RegioGroup(
    val id: String,
    val title: String,
    val isSpecialOrdinariate: Boolean = false,
    val dioceses: List<KeuskupanEntry>
)

object KeuskupanDirectoryData {

    private fun placeholderSubdivision(
        subdivisionLabel: String,
        parishName: String,
        rayonLabel: String = "Rayon Pusat",
        stasiName: String = "Stasi / Kapel (akan diperbarui)"
    ): List<VikariatOrDekanatGroup> = listOf(
        VikariatOrDekanatGroup(
            label = subdivisionLabel,
            parishes = listOf(
                ParokiEntry(
                    name = parishName,
                    location = "Data lengkap paroki akan ditambahkan",
                    rayons = listOf(
                        RayonGroup(
                            label = rayonLabel,
                            stations = listOf(
                                StasiEntry(name = stasiName, type = "Stasi")
                            )
                        )
                    )
                )
            )
        )
    )

    val regions: List<RegioGroup> = listOf(
        // Special occasion: Ordinariat Militer placed at the same level as Regio
        RegioGroup(
            id = "ordinariat_militer",
            title = "Keuskupan Ordinariat Militer TNI/POLRI",
            isSpecialOrdinariate = true,
            dioceses = listOf(
                KeuskupanEntry(
                    id = "oci",
                    name = "Keuskupan Ordinariat Militer TNI/POLRI",
                    seatCity = "Jakarta (Ordinariatus Castrensis Indonesiae)",
                    icon = Icons.Rounded.Shield,
                    subdivisions = listOf(
                        VikariatOrDekanatGroup(
                            label = "Dekanat TNI Angkatan Darat",
                            parishes = listOf(
                                ParokiEntry(
                                    name = "Paroki St. Yohanes Pemandi - Cijantung",
                                    rayons = listOf(
                                        RayonGroup(
                                            label = "Rayon Pembinaan Rohani AD",
                                            stations = listOf(
                                                StasiEntry("Kapel Katolik Mabes TNI AD", "Kapel"),
                                                StasiEntry("Stasi / Pos Pelayanan Rohani (contoh)", "Stasi")
                                            )
                                        )
                                    )
                                )
                            )
                        ),
                        VikariatOrDekanatGroup(
                            label = "Dekanat TNI AL, TNI AU & POLRI",
                            parishes = listOf(
                                ParokiEntry(
                                    name = "Paroki St. Mikael - Halim Perdanakusuma",
                                    rayons = listOf(
                                        RayonGroup(
                                            label = "Rayon Pelayanan Militer & Kepolisian",
                                            stations = listOf(
                                                StasiEntry("Kapel St. Gabriel - Cilangkap", "Kapel")
                                            )
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            )
        ),

        // Regio Sumatera
        RegioGroup(
            id = "sumatera",
            title = "Regio Sumatera",
            dioceses = listOf(
                KeuskupanEntry(
                    id = "kam",
                    name = "Keuskupan Agung Medan",
                    seatCity = "Medan, Sumatera Utara",
                    icon = Icons.Rounded.Church,
                    subdivisions = listOf(
                        VikariatOrDekanatGroup(
                            label = "Vikariat Episkopal Aek Kanopan",
                            parishes = listOf(
                                ParokiEntry(
                                    name = "Paroki Aek Kanopan St. Pius X",
                                    location = "Labuhanbatu Utara",
                                    rayons = listOf(
                                        RayonGroup(
                                            label = "Rayon Cinta Rame",
                                            stations = listOf(
                                                StasiEntry("Stasi St. Bonaventura - Cinta Rame", "Stasi"),
                                                StasiEntry("Stasi St. Yosef - (contoh)", "Stasi")
                                            )
                                        ),
                                        RayonGroup(
                                            label = "Rayon Bandar Durian",
                                            stations = listOf(
                                                StasiEntry("Stasi St. Fransiskus Asisi - (contoh)", "Stasi"),
                                                StasiEntry("Kapel Hati Kudus Yesus - (contoh)", "Kapel")
                                            )
                                        )
                                    )
                                )
                            )
                        ),
                        VikariatOrDekanatGroup(
                            label = "Vikariat Episkopal Medan Katedral",
                            parishes = listOf(
                                ParokiEntry(
                                    name = "Paroki Katedral Santa Maria Tak Bernoda - Medan",
                                    rayons = listOf(
                                        RayonGroup(
                                            label = "Rayon Pusat Kota",
                                            stations = listOf(
                                                StasiEntry("Kapel St. Antonius - Medan", "Kapel")
                                            )
                                        )
                                    )
                                )
                            )
                        )
                    )
                ),
                KeuskupanEntry(
                    id = "padang",
                    name = "Keuskupan Padang",
                    seatCity = "Padang, Sumatera Barat",
                    icon = Icons.Rounded.AccountBalance,
                    subdivisions = placeholderSubdivision(
                        subdivisionLabel = "Dekanat Sumatera Barat",
                        parishName = "Paroki Katedral Santa Theresia dari Kanak-Kanak Yesus"
                    )
                ),
                KeuskupanEntry(
                    id = "sibolga",
                    name = "Keuskupan Sibolga",
                    seatCity = "Sibolga, Sumatera Utara",
                    icon = Icons.Rounded.Landscape,
                    subdivisions = placeholderSubdivision(
                        subdivisionLabel = "Dekanat Tapanuli",
                        parishName = "Paroki Katedral Santa Theresia Liseux"
                    )
                ),
                KeuskupanEntry(
                    id = "palembang",
                    name = "Keuskupan Agung Palembang",
                    seatCity = "Palembang, Sumatera Selatan",
                    icon = Icons.Rounded.AccountBalance,
                    subdivisions = placeholderSubdivision(
                        subdivisionLabel = "Dekanat Palembang",
                        parishName = "Paroki Katedral Santa Maria"
                    )
                ),
                KeuskupanEntry(
                    id = "pangkalpinang",
                    name = "Keuskupan Pangkalpinang",
                    seatCity = "Pangkalpinang, Kep. Bangka Belitung",
                    icon = Icons.Rounded.Water,
                    subdivisions = placeholderSubdivision(
                        subdivisionLabel = "Dekanat Bangka",
                        parishName = "Paroki Katedral Santo Yosep"
                    )
                ),
                KeuskupanEntry(
                    id = "tanjungkarang",
                    name = "Keuskupan Tanjungkarang",
                    seatCity = "Bandar Lampung, Lampung",
                    icon = Icons.Rounded.Church,
                    subdivisions = placeholderSubdivision(
                        subdivisionLabel = "Dekanat Tanjungkarang",
                        parishName = "Paroki Katedral Kristus Raja"
                    )
                )
            )
        ),

        // Regio Jawa
        RegioGroup(
            id = "jawa",
            title = "Regio Jawa",
            dioceses = listOf(
                KeuskupanEntry(
                    id = "kaj",
                    name = "Keuskupan Agung Jakarta",
                    seatCity = "Jakarta",
                    icon = Icons.Rounded.LocationCity,
                    subdivisions = placeholderSubdivision(
                        subdivisionLabel = "Dekanat Jakarta Pusat",
                        parishName = "Paroki Katedral Santa Maria Diangkat ke Surga"
                    )
                ),
                KeuskupanEntry(
                    id = "bandung",
                    name = "Keuskupan Bandung",
                    seatCity = "Bandung, Jawa Barat",
                    icon = Icons.Rounded.Park,
                    subdivisions = placeholderSubdivision(
                        subdivisionLabel = "Dekanat Bandung Utara",
                        parishName = "Paroki Katedral Santo Petrus"
                    )
                ),
                KeuskupanEntry(
                    id = "bogor",
                    name = "Keuskupan Bogor",
                    seatCity = "Bogor, Jawa Barat",
                    icon = Icons.Rounded.Eco,
                    subdivisions = placeholderSubdivision(
                        subdivisionLabel = "Dekanat Tengah",
                        parishName = "Paroki Katedral Beatae Mariae Virginis"
                    )
                ),
                KeuskupanEntry(
                    id = "kas",
                    name = "Keuskupan Agung Semarang",
                    seatCity = "Semarang, Jawa Tengah",
                    icon = Icons.Rounded.Church,
                    subdivisions = placeholderSubdivision(
                        subdivisionLabel = "Vikariat Episkopal Semarang",
                        parishName = "Paroki Katedral Santa Perawan Maria Ratu Rosario Suci"
                    )
                ),
                KeuskupanEntry(
                    id = "malang",
                    name = "Keuskupan Malang",
                    seatCity = "Malang, Jawa Timur",
                    icon = Icons.Rounded.Terrain,
                    subdivisions = placeholderSubdivision(
                        subdivisionLabel = "Dekanat Malang",
                        parishName = "Paroki Katedral Santa Perawan Maria dari Gunung Karmel"
                    )
                ),
                KeuskupanEntry(
                    id = "purwokerto",
                    name = "Keuskupan Purwokerto",
                    seatCity = "Purwokerto, Jawa Tengah",
                    icon = Icons.Rounded.AccountBalance,
                    subdivisions = placeholderSubdivision(
                        subdivisionLabel = "Dekanat Tengah",
                        parishName = "Paroki Katedral Kristus Raja"
                    )
                ),
                KeuskupanEntry(
                    id = "surabaya",
                    name = "Keuskupan Surabaya",
                    seatCity = "Surabaya, Jawa Timur",
                    icon = Icons.Rounded.LocationCity,
                    subdivisions = placeholderSubdivision(
                        subdivisionLabel = "Vikariat Episkopal Surabaya Utara",
                        parishName = "Paroki Katedral Hati Kudus Yesus"
                    )
                )
            )
        ),

        // Regio Kalimantan
        RegioGroup(
            id = "kalimantan",
            title = "Regio Kalimantan",
            dioceses = listOf(
                KeuskupanEntry(
                    id = "pontianak",
                    name = "Keuskupan Agung Pontianak",
                    seatCity = "Pontianak, Kalimantan Barat",
                    icon = Icons.Rounded.Forest,
                    subdivisions = placeholderSubdivision("Dekanat Pontianak", "Paroki Katedral Santo Yosef")
                ),
                KeuskupanEntry(
                    id = "ketapang",
                    name = "Keuskupan Ketapang",
                    seatCity = "Ketapang, Kalimantan Barat",
                    icon = Icons.Rounded.Nature,
                    subdivisions = placeholderSubdivision("Dekanat Kota", "Paroki Katedral Santa Gemma Galgani")
                ),
                KeuskupanEntry(
                    id = "sanggau",
                    name = "Keuskupan Sanggau",
                    seatCity = "Sanggau, Kalimantan Barat",
                    icon = Icons.Rounded.Water,
                    subdivisions = placeholderSubdivision("Dekanat Sanggau", "Paroki Katedral Hati Kudus Yesus")
                ),
                KeuskupanEntry(
                    id = "sintang",
                    name = "Keuskupan Sintang",
                    seatCity = "Sintang, Kalimantan Barat",
                    icon = Icons.Rounded.Landscape,
                    subdivisions = placeholderSubdivision("Dekanat Sintang", "Paroki Katedral Kristus Raja")
                ),
                KeuskupanEntry(
                    id = "samarinda",
                    name = "Keuskupan Agung Samarinda",
                    seatCity = "Samarinda, Kalimantan Timur",
                    icon = Icons.Rounded.Church,
                    subdivisions = placeholderSubdivision("Dekanat Samarinda", "Paroki Katedral Santa Maria Penolong Abadi")
                ),
                KeuskupanEntry(
                    id = "banjarmasin",
                    name = "Keuskupan Banjarmasin",
                    seatCity = "Banjarmasin, Kalimantan Selatan",
                    icon = Icons.Rounded.DirectionsBoat,
                    subdivisions = placeholderSubdivision("Dekanat Banjarmasin", "Paroki Katedral Keluarga Kudus")
                ),
                KeuskupanEntry(
                    id = "palangkaraya",
                    name = "Keuskupan Palangkaraya",
                    seatCity = "Palangkaraya, Kalimantan Tengah",
                    icon = Icons.Rounded.Park,
                    subdivisions = placeholderSubdivision("Dekanat Tengah", "Paroki Katedral Santa Maria")
                ),
                KeuskupanEntry(
                    id = "tanjungselor",
                    name = "Keuskupan Tanjung Selor",
                    seatCity = "Tanjung Selor, Kalimantan Utara",
                    icon = Icons.Rounded.Waves,
                    subdivisions = placeholderSubdivision("Dekanat Bulungan", "Paroki Katedral Santa Maria Assumpta")
                )
            )
        ),

        // Regio Sulawesi
        RegioGroup(
            id = "sulawesi",
            title = "Regio Sulawesi",
            dioceses = listOf(
                KeuskupanEntry(
                    id = "makassar",
                    name = "Keuskupan Agung Makassar",
                    seatCity = "Makassar, Sulawesi Selatan",
                    icon = Icons.Rounded.Anchor,
                    subdivisions = placeholderSubdivision("Vikariat Episkopal Makassar", "Paroki Katedral Hati Yesus Yang Mahakudus")
                ),
                KeuskupanEntry(
                    id = "manado",
                    name = "Keuskupan Manado",
                    seatCity = "Manado, Sulawesi Utara",
                    icon = Icons.Rounded.Church,
                    subdivisions = placeholderSubdivision("Vikariat Episkopal Manado", "Paroki Katedral Hati Tersuci Maria")
                ),
                KeuskupanEntry(
                    id = "amboina",
                    name = "Keuskupan Amboina",
                    seatCity = "Ambon, Maluku",
                    icon = Icons.Rounded.Sailing,
                    subdivisions = placeholderSubdivision("Wilayah Ambon", "Paroki Katedral Santo Fransiskus Xaverius")
                )
            )
        ),

        // Regio Nusa Tenggara
        RegioGroup(
            id = "nusa_tenggara",
            title = "Regio Nusa Tenggara",
            dioceses = listOf(
                KeuskupanEntry(
                    id = "ende",
                    name = "Keuskupan Agung Ende",
                    seatCity = "Ende, NTT",
                    icon = Icons.Rounded.Church,
                    subdivisions = placeholderSubdivision("Vikariat Episkopal Ende", "Paroki Katedral Kristus Raja")
                ),
                KeuskupanEntry(
                    id = "denpasar",
                    name = "Keuskupan Denpasar",
                    seatCity = "Denpasar, Bali",
                    icon = Icons.Rounded.WbSunny,
                    subdivisions = placeholderSubdivision("Dekanat Bali Selatan", "Paroki Katedral Roh Kudus")
                ),
                KeuskupanEntry(
                    id = "larantuka",
                    name = "Keuskupan Larantuka",
                    seatCity = "Larantuka, NTT",
                    icon = Icons.Rounded.LocalFireDepartment,
                    subdivisions = placeholderSubdivision("Dekanat Larantuka", "Paroki Katedral Reinha Rosari")
                ),
                KeuskupanEntry(
                    id = "maumere",
                    name = "Keuskupan Maumere",
                    seatCity = "Maumere, NTT",
                    icon = Icons.Rounded.AccountBalance,
                    subdivisions = placeholderSubdivision("Dekanat Maumere", "Paroki Katedral Santo Yosef")
                ),
                KeuskupanEntry(
                    id = "ruteng",
                    name = "Keuskupan Ruteng",
                    seatCity = "Ruteng, NTT",
                    icon = Icons.Rounded.Terrain,
                    subdivisions = placeholderSubdivision("Vikariat Episkopal Ruteng", "Paroki Katedral Santa Maria Assumpta")
                ),
                KeuskupanEntry(
                    id = "labuanbajo",
                    name = "Keuskupan Labuan Bajo",
                    seatCity = "Labuan Bajo, NTT",
                    icon = Icons.Rounded.Sailing,
                    subdivisions = placeholderSubdivision("Vikariat Episkopal Labuan Bajo", "Paroki Katedral Roh Kudus")
                ),
                KeuskupanEntry(
                    id = "kupang",
                    name = "Keuskupan Agung Kupang",
                    seatCity = "Kupang, NTT",
                    icon = Icons.Rounded.Church,
                    subdivisions = placeholderSubdivision("Dekanat Kota Kupang", "Paroki Katedral Kristus Raja")
                ),
                KeuskupanEntry(
                    id = "atambua",
                    name = "Keuskupan Atambua",
                    seatCity = "Atambua, NTT",
                    icon = Icons.Rounded.Landscape,
                    subdivisions = placeholderSubdivision("Dekanat Belu", "Paroki Katedral Santa Maria Imakulata")
                ),
                KeuskupanEntry(
                    id = "weetebula",
                    name = "Keuskupan Weetebula",
                    seatCity = "Sumba Barat Daya, NTT",
                    icon = Icons.Rounded.Nature,
                    subdivisions = placeholderSubdivision("Dekanat Weetebula", "Paroki Katedral Roh Kudus")
                )
            )
        ),

        // Regio Papua
        RegioGroup(
            id = "papua",
            title = "Regio Papua",
            dioceses = listOf(
                KeuskupanEntry(
                    id = "merauke",
                    name = "Keuskupan Agung Merauke",
                    seatCity = "Merauke, Papua Selatan",
                    icon = Icons.Rounded.Church,
                    subdivisions = placeholderSubdivision("Vikariat Episkopal Merauke", "Paroki Katedral Santo Fransiskus Xaverius")
                ),
                KeuskupanEntry(
                    id = "agats",
                    name = "Keuskupan Agats",
                    seatCity = "Agats, Papua Selatan",
                    icon = Icons.Rounded.DirectionsBoat,
                    subdivisions = placeholderSubdivision("Dekanat Agats", "Paroki Katedral Salib Suci")
                ),
                KeuskupanEntry(
                    id = "jayapura",
                    name = "Keuskupan Jayapura",
                    seatCity = "Jayapura, Papua",
                    icon = Icons.Rounded.Landscape,
                    subdivisions = placeholderSubdivision("Dekanat Jayapura", "Paroki Katedral Kristus Raja")
                ),
                KeuskupanEntry(
                    id = "manokwarisorong",
                    name = "Keuskupan Manokwari-Sorong",
                    seatCity = "Sorong, Papua Barat Daya",
                    icon = Icons.Rounded.Water,
                    subdivisions = placeholderSubdivision("Dekanat Sorong", "Paroki Katedral Kristus Raja")
                ),
                KeuskupanEntry(
                    id = "timika",
                    name = "Keuskupan Timika",
                    seatCity = "Timika, Papua Tengah",
                    icon = Icons.Rounded.Terrain,
                    subdivisions = placeholderSubdivision("Dekanat Mimika", "Paroki Katedral Tiga Raja")
                )
            )
        )
    )
}
