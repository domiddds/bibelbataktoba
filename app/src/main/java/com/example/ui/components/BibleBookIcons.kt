package com.example.ui.components

import androidx.annotation.DrawableRes
import com.example.R

/**
 * Per-book theme-color-tinted icon registry for all 73 Catholic Bible books
 * in traditional Catholic canon order (Genesis 1 through Revelation 73).
 *
 * Each PNG in res/drawable/ic_bible_<code>.png is a transparent-background alpha mask
 * extracted from the user-supplied 73-icon grid image, so Icon(tint = extra.activeAccent)
 * dynamically recolors every book icon to match the active liturgical theme color
 * and light/dark mode.
 */
object BibleBookIcons {
    @DrawableRes
    fun drawableResFor(bookCode: String, orderIndex: Int = 0): Int = when (bookCode.uppercase()) {
        // Row 1 (1–8): Pentateuch + Joshua–Ruth
        "GEN" -> R.drawable.ic_bible_gen
        "EXO" -> R.drawable.ic_bible_exo
        "LEV" -> R.drawable.ic_bible_lev
        "NUM" -> R.drawable.ic_bible_num
        "DEU" -> R.drawable.ic_bible_deu
        "JOS" -> R.drawable.ic_bible_jos
        "JDG" -> R.drawable.ic_bible_jdg
        "RUT" -> R.drawable.ic_bible_rut

        // Row 2 (9–16): Samuel, Kings, Chronicles, Ezra, Nehemiah
        "1SA" -> R.drawable.ic_bible_1sa
        "2SA" -> R.drawable.ic_bible_2sa
        "1KI" -> R.drawable.ic_bible_1ki
        "2KI" -> R.drawable.ic_bible_2ki
        "1CH" -> R.drawable.ic_bible_1ch
        "2CH" -> R.drawable.ic_bible_2ch
        "EZR" -> R.drawable.ic_bible_ezr
        "NEH" -> R.drawable.ic_bible_neh

        // Row 3 (17–24): Tobit, Judith, Esther, Maccabees, Job, Psalms, Proverbs
        "TOB" -> R.drawable.ic_bible_tob
        "JDT" -> R.drawable.ic_bible_jdt
        "EST" -> R.drawable.ic_bible_est
        "1MA" -> R.drawable.ic_bible_1ma
        "2MA" -> R.drawable.ic_bible_2ma
        "JOB" -> R.drawable.ic_bible_job
        "PSA" -> R.drawable.ic_bible_psa
        "PRO" -> R.drawable.ic_bible_pro

        // Row 4 (25–32): Ecclesiastes, Song, Wisdom, Sirach, Isaiah, Jeremiah, Lamentations, Baruch
        "ECC" -> R.drawable.ic_bible_ecc
        "SNG" -> R.drawable.ic_bible_sng
        "WIS" -> R.drawable.ic_bible_wis
        "SIR" -> R.drawable.ic_bible_sir
        "ISA" -> R.drawable.ic_bible_isa
        "JER" -> R.drawable.ic_bible_jer
        "LAM" -> R.drawable.ic_bible_lam
        "BAR" -> R.drawable.ic_bible_bar

        // Row 5 (33–40): Ezekiel, Daniel, Hosea–Micah
        "EZK" -> R.drawable.ic_bible_ezk
        "DAN" -> R.drawable.ic_bible_dan
        "HOS" -> R.drawable.ic_bible_hos
        "JOL" -> R.drawable.ic_bible_jol
        "AMO" -> R.drawable.ic_bible_amo
        "OBA" -> R.drawable.ic_bible_oba
        "JON" -> R.drawable.ic_bible_jon
        "MIC" -> R.drawable.ic_bible_mic

        // Row 6 (41–48): Nahum–Malachi, Matthew, Mark
        "NAM" -> R.drawable.ic_bible_nam
        "HAB" -> R.drawable.ic_bible_hab
        "ZEP" -> R.drawable.ic_bible_zep
        "HAG" -> R.drawable.ic_bible_hag
        "ZEC" -> R.drawable.ic_bible_zec
        "MAL" -> R.drawable.ic_bible_mal
        "MAT" -> R.drawable.ic_bible_mat
        "MRK" -> R.drawable.ic_bible_mrk

        // Row 7 (49–56): Luke, John, Acts, Romans–Ephesians
        "LUK" -> R.drawable.ic_bible_luk
        "JHN" -> R.drawable.ic_bible_jhn
        "ACT" -> R.drawable.ic_bible_act
        "ROM" -> R.drawable.ic_bible_rom
        "1CO" -> R.drawable.ic_bible_1co
        "2CO" -> R.drawable.ic_bible_2co
        "GAL" -> R.drawable.ic_bible_gal
        "EPH" -> R.drawable.ic_bible_eph

        // Row 8 (57–64): Philippians–Philemon
        "PHP" -> R.drawable.ic_bible_php
        "COL" -> R.drawable.ic_bible_col
        "1TH" -> R.drawable.ic_bible_1th
        "2TH" -> R.drawable.ic_bible_2th
        "1TI" -> R.drawable.ic_bible_1ti
        "2TI" -> R.drawable.ic_bible_2ti
        "TIT" -> R.drawable.ic_bible_tit
        "PHM" -> R.drawable.ic_bible_phm

        // Row 9 (65–72): Hebrews–Jude
        "HEB" -> R.drawable.ic_bible_heb
        "JAS" -> R.drawable.ic_bible_jas
        "1PE" -> R.drawable.ic_bible_1pe
        "2PE" -> R.drawable.ic_bible_2pe
        "1JN" -> R.drawable.ic_bible_1jn
        "2JN" -> R.drawable.ic_bible_2jn
        "3JN" -> R.drawable.ic_bible_3jn
        "JUD" -> R.drawable.ic_bible_jud

        // Row 10 (73): Revelation
        "REV" -> R.drawable.ic_bible_rev

        else -> R.drawable.ic_bible_wis
    }
}
