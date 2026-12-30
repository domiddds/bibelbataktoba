package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalSanctuaryColors

@Composable
fun FlagBadge(
    lang: AppLanguage,
    modifier: Modifier = Modifier,
    width: Dp = 22.dp,
    height: Dp = 15.dp
) {
    if (lang == AppLanguage.BATAK_TOBA) {
        Image(
            painter = painterResource(id = R.drawable.ic_flag_bt),
            contentDescription = "Bendera Batak Toba",
            contentScale = ContentScale.FillBounds,
            modifier = modifier
                .size(width = width, height = height)
                .clip(RoundedCornerShape(2.dp))
        )
    } else {
        val emoji = when (lang) {
            AppLanguage.ENGLISH -> "\uD83C\uDDEC\uD83C\uDDE7" // UK
            AppLanguage.INDONESIAN -> "\uD83C\uDDEE\uD83C\uDDE9" // ID
            AppLanguage.LATIN -> "\uD83C\uDDFB\uD83C\uDDE6" // VA
            else -> ""
        }
        Box(contentAlignment = Alignment.Center, modifier = modifier.widthIn(min = width)) {
            Text(text = emoji, fontSize = 15.sp, lineHeight = 16.sp)
        }
    }
}

/**
 * Top-right Beranda language selector button + dropdown popup.
 * Supports Latin + Indonesian dual selection:
 * - Selecting Latin turns on BOTH Latin and Indonesian (smaller ID subtitle under titles).
 * - While Latin is selected, unselecting Indonesian leaves Latin only; deselecting Latin returns to ID only.
 */
@Composable
fun LanguageDropdownButton(
    selectedLanguage: AppLanguage,
    latinIncludeIndonesian: Boolean,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleLatinIncludeIndonesian: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalSanctuaryColors.current
    var expanded by remember { mutableStateOf(false) }

    val orderedLanguages = listOf(
        AppLanguage.ENGLISH,
        AppLanguage.INDONESIAN,
        AppLanguage.LATIN,
        AppLanguage.BATAK_TOBA
    )

    Box(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, extra.border, RoundedCornerShape(50))
                .clickable { expanded = true }
                .padding(horizontal = 10.dp, vertical = 7.dp)
                .testTag("beranda_language_dropdown_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Language,
                contentDescription = "Pilih Bahasa",
                tint = extra.activeAccent,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(5.dp))
            FlagBadge(selectedLanguage, width = 18.dp, height = 12.dp)
            Spacer(Modifier.width(4.dp))
            Text(
                text = if (selectedLanguage == AppLanguage.LATIN && latinIncludeIndonesian) "LA+ID" else selectedLanguage.shortLabel,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.widthIn(min = 210.dp)
        ) {
            orderedLanguages.forEach { lang ->
                val isSelected = when {
                    lang == selectedLanguage -> true
                    selectedLanguage == AppLanguage.LATIN && latinIncludeIndonesian && lang == AppLanguage.INDONESIAN -> true
                    else -> false
                }
                DropdownMenuItem(
                    leadingIcon = { FlagBadge(lang) },
                    text = {
                        Column {
                            Text(
                                text = lang.shortLabel,
                                fontFamily = InterFontFamily,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                color = if (isSelected) extra.activeAccent else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = lang.displayName,
                                fontFamily = InterFontFamily,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    trailingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Aktif",
                                tint = extra.activeAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else null,
                    onClick = {
                        when {
                            lang == AppLanguage.LATIN -> {
                                if (selectedLanguage == AppLanguage.LATIN) {
                                    // Deselecting Latin turns the language into Indonesian only
                                    onSelectLanguage(AppLanguage.INDONESIAN)
                                    onToggleLatinIncludeIndonesian(false)
                                } else {
                                    // Clicking Latin selects BOTH Latin and Indonesian
                                    onSelectLanguage(AppLanguage.LATIN)
                                    onToggleLatinIncludeIndonesian(true)
                                }
                            }
                            lang == AppLanguage.INDONESIAN && selectedLanguage == AppLanguage.LATIN -> {
                                // Toggle Indonesian subtitle while keeping Latin selected
                                onToggleLatinIncludeIndonesian(!latinIncludeIndonesian)
                            }
                            else -> {
                                onSelectLanguage(lang)
                                onToggleLatinIncludeIndonesian(false)
                            }
                        }
                        expanded = false
                    },
                    modifier = Modifier.testTag("lang_menu_${lang.code}")
                )
            }
        }
    }
}
