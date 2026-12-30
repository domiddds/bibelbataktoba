package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.AppLanguage
import com.example.ui.AppStrings
import com.example.ui.MainViewModel
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalSanctuaryColors
import com.example.ui.theme.LoraFontFamily
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import java.io.File
import java.util.UUID

private fun copyProfilePhotoToFiles(context: Context, uri: Uri): String? {
    return runCatching {
        val dir = File(context.filesDir, "profile_photos").apply { mkdirs() }
        val file = File(dir, "avatar_${UUID.randomUUID().toString().take(8)}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }
        if (file.exists() && file.length() > 0L) Uri.fromFile(file).toString() else null
    }.getOrNull()
}

@Composable
fun ProfileScreen(
    viewModel: MainViewModel,
    nestedScrollConnection: NestedScrollConnection,
    onOpenDrawer: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val extra = LocalSanctuaryColors.current
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val user = Firebase.auth.currentUser
    val showIdSub = prefs.language == AppLanguage.LATIN && prefs.latinIncludeIndonesian

    val initialName = prefs.profileDisplayNameOverride.ifBlank { user?.displayName.orEmpty() }.ifBlank { "Sahabat Beriman" }
    val initialEmail = prefs.profileEmailOverride.ifBlank { user?.email.orEmpty() }
    val initialPhoto = prefs.profilePhotoUriOverride.ifBlank { user?.photoUrl?.toString().orEmpty() }

    var nameInput by remember(initialName) { mutableStateOf(initialName) }
    var emailInput by remember(initialEmail) { mutableStateOf(initialEmail) }
    var photoInput by remember(initialPhoto) { mutableStateOf(initialPhoto) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedPath = copyProfilePhotoToFiles(context, uri)
            if (savedPath != null) {
                photoInput = savedPath
                viewModel.saveProfile(nameInput, savedPath, emailInput)
            } else {
                viewModel.showMessage("Gagal memuat foto profil.")
            }
        }
    }

    val initials = nameInput.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }.ifBlank { "BK" }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(
            title = AppStrings.profileTitle(prefs.language),
            latinSubTitle = if (showIdSub) "Profil" else null,
            onMenuClick = onOpenDrawer
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(nestedScrollConnection),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Avatar Picker Card
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .border(3.dp, extra.activeAccent, CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("profile_photo_picker")
                    ) {
                        if (photoInput.isNotBlank()) {
                            AsyncImage(
                                model = photoInput,
                                contentDescription = "Foto profil",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = initials,
                                fontFamily = LoraFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 30.sp,
                                color = extra.activeAccent
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, extra.activeAccent),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = extra.activeAccent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Ubah Foto Profil", color = extra.activeAccent, fontFamily = InterFontFamily, fontSize = 13.sp)
                    }
                }
            }

            // Display Name & Email Form
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Informasi Akun", fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = extra.activeAccent)

                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("Nama Tampilan") },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                        )

                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text("Email") },
                            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                            singleLine = true,
                            readOnly = user != null,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("profile_email_input")
                        )
                        if (user != null) {
                            Text(
                                "Email akun dikelola melalui Google Sign-In. Untuk mengganti email atau kata sandi akun, buka pengaturan Keamanan Akun Google.",
                                fontFamily = InterFontFamily,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Button(
                            onClick = { viewModel.saveProfile(nameInput, photoInput, emailInput) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extra.activeAccent,
                                contentColor = extra.onActiveAccent
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_save_button")
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Simpan Perubahan", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Password / Account Security
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Kata Sandi & Keamanan", fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = extra.activeAccent)
                        Text(
                            if (user != null) {
                                "Aplikasi ini menggunakan Google Sign-In sehingga kata sandi Anda dilindungi langsung oleh Google dan tidak disimpan di aplikasi."
                            } else {
                                "Anda sedang menggunakan Mode Pratinjau lokal. Masuk dengan akun Google untuk keamanan cloud penuh."
                            },
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://myaccount.google.com/security"))
                                context.startActivity(intent)
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Kelola Kata Sandi di Akun Google", fontFamily = InterFontFamily, fontSize = 13.sp)
                        }
                    }
                }
            }

            // Sign Out & Delete Account
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (user != null) "Keluar dari Akun" else "Keluar dari Mode Pratinjau")
                    }

                    Button(
                        onClick = { showDeleteConfirm = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_delete_account_button")
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Hapus Akun", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Hapus Akun?", fontFamily = LoraFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (user != null) {
                        "Tindakan ini akan menghapus akun autentikasi Google Anda dari aplikasi secara permanen. Lanjutkan?"
                    } else {
                        "Tindakan ini akan menghapus data profil pratinjau lokal dan keluar ke halaman masuk. Lanjutkan?"
                    },
                    fontFamily = InterFontFamily,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        viewModel.deleteAccount(
                            onDeleted = onSignOut,
                            onError = { }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) { Text("Ya, Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Batal") }
            }
        )
    }
}
