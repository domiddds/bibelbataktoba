package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.R
import com.example.auth.AdminPreviewAuth
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.data.LiturgicalDayInfo
import com.example.data.PreferencesRepository
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalSanctuaryColors
import com.example.ui.theme.LoraFontFamily
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    liturgicalDay: LiturgicalDayInfo,
    onAuthSuccess: () -> Unit,
    onAdminPreviewSuccess: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val prefsRepo = remember { PreferencesRepository(context.applicationContext) }
    val extra = LocalSanctuaryColors.current
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showAdminPassDialog by remember { mutableStateOf(false) }
    var passInput by remember { mutableStateOf("") }
    var passError by remember { mutableStateOf<String?>(null) }
    var storedHash by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        storedHash = prefsRepo.prefs.first().adminPreviewPassHash
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = { /* Wait for interactive button tap */ }
        )
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_sanctuary_hero)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Sanctuary hero artwork backdrop
        AsyncImage(
            model = R.drawable.img_sanctuary_hero,
            contentDescription = "Sanctuary candlelit Bible banner",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
                .align(Alignment.TopCenter)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.25f),
                        0.6f to MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                        1f to MaterialTheme.colorScheme.background
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Season indicator chip
            Surface(
                shape = RoundedCornerShape(50),
                color = extra.liturgical.heroFill.copy(alpha = 0.92f),
                modifier = Modifier.padding(top = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(extra.liturgical.heroAccentDot)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${liturgicalDay.seasonNameId} · ${liturgicalDay.formattedDateShort}",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = extra.liturgical.heroInk
                    )
                }
            }

            // Center title & welcome copy
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 420.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = extra.activeAccent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, extra.activeAccent.copy(alpha = 0.45f)),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.AutoStories,
                            contentDescription = "Bibel Katolik",
                            tint = extra.activeAccent,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "Bibel Katolik\nHata Batak Toba",
                    fontFamily = LoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 31.sp,
                    lineHeight = 38.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Alkitab Katolik 73 kitab, Kalender Liturgi, Bacaan Harian, Doa, Teks Misa, Magisterium, serta Buku Lagu Puji Syukur, Madah Bakti & BETK dalam Bahasa Indonesia, Hata Batak Toba, Inggris, dan Latin.",
                    fontFamily = InterFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(20.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.WifiOff,
                            contentDescription = null,
                            tint = extra.activeAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Baca Luring",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.CloudDone,
                            contentDescription = null,
                            tint = extra.activeAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Sinkron Favorit",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Bottom Sign-in CTA
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .padding(bottom = 12.dp)
            ) {
                if (!errorMessage.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Text(
                            text = errorMessage!!,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                Button(
                    onClick = {
                        errorMessage = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            scope = scope,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            onAuthCancelled = {
                                isLoading = false
                            }
                        )
                    },
                    enabled = !isLoading,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extra.activeAccent,
                        contentColor = extra.onActiveAccent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("google_sign_in_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = extra.onActiveAccent,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Masuk dengan Google",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
                if (BuildConfig.DEBUG) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            passInput = ""
                            passError = null
                            showAdminPassDialog = true
                        },
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, extra.activeAccent.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = extra.activeAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_preview_pass_button")
                    ) {
                        Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Masuk Admin Pratinjau",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Data favorit & sinkronisasi Google Sheets terlindungi akun Google Anda.",
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showAdminPassDialog && BuildConfig.DEBUG) {
        val secretSet = AdminPreviewAuth.isSecretConfigured()
        val isFirstRunClaim = !secretSet && storedHash.isBlank()
        AlertDialog(
            onDismissRequest = { showAdminPassDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = if (isFirstRunClaim) "Atur Kata Sandi Admin Pratinjau" else "Masuk Admin Pratinjau",
                    fontFamily = LoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isFirstRunClaim) {
                            "Mode pratinjau lokal: buat kata sandi admin Anda untuk pengujian cepat tanpa login Google. (Untuk sinkronisasi cloud Firebase tetap gunakan akun Google.)"
                        } else {
                            "Masukkan kata sandi admin pratinjau untuk membuka aplikasi dan Admin Studio secara lokal."
                        },
                        fontFamily = InterFontFamily,
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = passInput,
                        onValueChange = {
                            passInput = it
                            passError = null
                        },
                        label = { Text(if (isFirstRunClaim) "Kata sandi baru (min. 6 karakter)" else "Kata sandi admin") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        isError = passError != null,
                        modifier = Modifier.fillMaxWidth().testTag("admin_preview_pass_input")
                    )
                    if (passError != null) {
                        Text(passError!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdminPassDialog = false }) {
                    Text("Batal")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = passInput.trim()
                        when {
                            secretSet -> {
                                if (AdminPreviewAuth.verifyAgainstSecret(trimmed)) {
                                    showAdminPassDialog = false
                                    onAdminPreviewSuccess()
                                } else {
                                    passError = "Kata sandi admin tidak sesuai."
                                }
                            }
                            isFirstRunClaim -> {
                                if (trimmed.length < 6) {
                                    passError = "Gunakan minimal 6 karakter."
                                } else {
                                    val salted = AdminPreviewAuth.createSaltedHash(trimmed)
                                    scope.launch {
                                        prefsRepo.setAdminPreviewPassHash(salted)
                                        storedHash = salted
                                        showAdminPassDialog = false
                                        onAdminPreviewSuccess()
                                    }
                                }
                            }
                            else -> {
                                if (AdminPreviewAuth.verifySaltedHash(trimmed, storedHash)) {
                                    showAdminPassDialog = false
                                    onAdminPreviewSuccess()
                                } else {
                                    passError = "Kata sandi admin tidak sesuai."
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extra.activeAccent,
                        contentColor = extra.onActiveAccent
                    ),
                    modifier = Modifier.testTag("admin_preview_pass_confirm")
                ) {
                    Text(if (isFirstRunClaim) "Simpan & Masuk" else "Masuk")
                }
            }
        )
    }
}
