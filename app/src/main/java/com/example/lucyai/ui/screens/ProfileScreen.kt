package com.example.lucyai.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.lucyai.data.UserSession
import com.example.lucyai.security.SecurityManager
import com.example.lucyai.ui.theme.LucyBackground
import com.example.lucyai.ui.theme.LucyBorder
import com.example.lucyai.ui.theme.LucyPrimary
import com.example.lucyai.ui.theme.LucyPrimaryLight
import com.example.lucyai.ui.theme.LucySkyBlue
import com.example.lucyai.ui.theme.LucySurface
import com.example.lucyai.ui.theme.LucyTextPrimary
import com.example.lucyai.ui.theme.LucyTextSecondary

@Composable
fun ProfileScreen(
    userSession: UserSession,
    onSaveData: (name: String, placeBirthdayDate: String, major: String, university: String, email: String) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current

    // Split saved major into Major & Research Focus if formatted with " — "
    val savedMajorParts = remember(userSession.email) { userSession.major.split(" — ", limit = 2) }
    var nameInput by remember(userSession.email) { mutableStateOf(userSession.name) }
    var placeBirthdayDateInput by remember(userSession.email) { mutableStateOf(userSession.placeBirthdayDate) }
    var majorInput by remember(userSession.email) { mutableStateOf(savedMajorParts.getOrElse(0) { "" }) }
    var researchFocusInput by remember(userSession.email) { mutableStateOf(savedMajorParts.getOrElse(1) { "" }) }
    var universityInput by remember(userSession.email) { mutableStateOf(userSession.university) }
    var emailInput by remember(userSession.email) { mutableStateOf(userSession.email) }

    var saveErrorMessage by remember { mutableStateOf<String?>(null) }
    var saveSuccessMessage by remember { mutableStateOf<String?>(null) }

    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var showLogoutConfirmDialog by remember { mutableStateOf(false) }
    var showLogoutSuccessDialog by remember { mutableStateOf(false) }

    val quickFields = listOf(
        "Teknik Informatika & AI",
        "Sistem Informasi",
        "Ekonomi & Manajemen",
        "Kesehatan & Kedokteran",
        "Hukum & Sosial"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LucyBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Edit Profile & Preferensi AI",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = LucyTextPrimary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = LucySurface),
            border = BorderStroke(1.dp, LucyBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(LucyPrimaryLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = "Avatar",
                        tint = LucyPrimary,
                        modifier = Modifier.size(50.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = userSession.name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = LucyTextPrimary
                )

                if (userSession.major.isNotBlank()) {
                    Text(
                        text = userSession.major,
                        fontSize = 12.sp,
                        color = LucyPrimary,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Field 0: Nama Lengkap
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Nama Lengkap / Username *", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = LucyTextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = {
                            nameInput = it
                            saveErrorMessage = null
                            saveSuccessMessage = null
                        },
                        isError = saveErrorMessage != null && nameInput.isBlank(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LucySkyBlue,
                            unfocusedBorderColor = LucyBorder,
                            focusedContainerColor = Color(0xFFF7F9FC),
                            unfocusedContainerColor = Color(0xFFF7F9FC)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Field 1: Tempat, Tanggal Lahir
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Tempat, Tanggal Lahir", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = LucyTextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = placeBirthdayDateInput,
                        onValueChange = { placeBirthdayDateInput = it },
                        placeholder = { Text("Contoh: Palembang, 12 Mei 2004", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LucySkyBlue,
                            unfocusedBorderColor = LucyBorder,
                            focusedContainerColor = Color(0xFFF7F9FC),
                            unfocusedContainerColor = Color(0xFFF7F9FC)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Field 2: Jurusan / Program Studi
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Program Studi / Jurusan", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = LucyTextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = majorInput,
                        onValueChange = {
                            majorInput = it
                            saveSuccessMessage = null
                        },
                        placeholder = { Text("Contoh: Teknik Informatika", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LucySkyBlue,
                            unfocusedBorderColor = LucyBorder,
                            focusedContainerColor = Color(0xFFF7F9FC),
                            unfocusedContainerColor = Color(0xFFF7F9FC)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Field 2B: Preferensi Bidang Keilmuan / Topik Skripsi (Anti-Halusinasi AI)
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Bidang Keilmuan / Topik Skripsi (Konteks AI)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = LucyPrimary)
                    Text(
                        text = "Membantu AI menjaga istilah akademik tetap sesuai bidang riset Anda.",
                        fontSize = 11.sp,
                        color = LucyTextSecondary,
                        modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)
                    )
                    OutlinedTextField(
                        value = researchFocusInput,
                        onValueChange = {
                            researchFocusInput = it
                            saveSuccessMessage = null
                        },
                        placeholder = { Text("Contoh: Machine Learning, NLP, Analisis Sentimen", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LucyPrimary,
                            unfocusedBorderColor = LucyBorder,
                            focusedContainerColor = Color(0xFFF7F9FC),
                            unfocusedContainerColor = Color(0xFFF7F9FC)
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickFields.forEach { preset ->
                            FilterChip(
                                selected = researchFocusInput.equals(preset, ignoreCase = true),
                                onClick = { researchFocusInput = preset },
                                label = { Text(preset, fontSize = 11.sp) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Field 3: Universitas
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Universitas / Institusi", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = LucyTextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = universityInput,
                        onValueChange = { universityInput = it },
                        placeholder = { Text("Contoh: Universitas Sriwijaya", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LucySkyBlue,
                            unfocusedBorderColor = LucyBorder,
                            focusedContainerColor = Color(0xFFF7F9FC),
                            unfocusedContainerColor = Color(0xFFF7F9FC)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Field 4: Email
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Email *", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = LucyTextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = {
                            emailInput = it
                            saveErrorMessage = null
                            saveSuccessMessage = null
                        },
                        isError = saveErrorMessage != null && !android.util.Patterns.EMAIL_ADDRESS.matcher(emailInput.trim()).matches(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LucySkyBlue,
                            unfocusedBorderColor = LucyBorder,
                            focusedContainerColor = Color(0xFFF7F9FC),
                            unfocusedContainerColor = Color(0xFFF7F9FC)
                        )
                    )
                }

                if (saveErrorMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = saveErrorMessage!!,
                        color = Color(0xFFD32F2F),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (saveSuccessMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = saveSuccessMessage!!,
                        color = Color(0xFF2E7D32),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Save Data Button with Validation & Auth Prefs Sync
                Button(
                    onClick = {
                        val cleanName = nameInput.trim()
                        val cleanEmail = emailInput.trim()
                        val oldEmail = userSession.email.trim()
                        when {
                            cleanName.isBlank() -> {
                                saveErrorMessage = "Gagal menyimpan: Nama lengkap tidak boleh kosong."
                                saveSuccessMessage = null
                            }
                            !android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> {
                                saveErrorMessage = "Gagal menyimpan: Format alamat email tidak valid."
                                saveSuccessMessage = null
                            }
                            else -> {
                                try {
                                    // Sync updated name & email credentials in lucy_auth_prefs
                                    val prefs = context.getSharedPreferences("lucy_auth_prefs", Context.MODE_PRIVATE)
                                    val editor = prefs.edit()
                                    if (oldEmail.isNotBlank() && oldEmail != cleanEmail) {
                                        val existingPass = prefs.getString("pass_$oldEmail", null)
                                        if (existingPass != null) {
                                            editor.putString("pass_$cleanEmail", existingPass)
                                            editor.remove("pass_$oldEmail")
                                        }
                                        editor.remove("name_$oldEmail")
                                    }
                                    editor.putString("name_$cleanEmail", cleanName)
                                    editor.apply()

                                    val combinedAcademicContext = listOf(majorInput.trim(), researchFocusInput.trim())
                                        .filter { it.isNotBlank() }
                                        .joinToString(" — ")

                                    onSaveData(
                                        cleanName,
                                        placeBirthdayDateInput.trim(),
                                        combinedAcademicContext,
                                        universityInput.trim(),
                                        cleanEmail
                                    )
                                    saveErrorMessage = null
                                    saveSuccessMessage = "Profil & preferensi bidang keilmuan berhasil disimpan!"
                                    Toast.makeText(context, "Data profil berhasil diperbarui", Toast.LENGTH_SHORT).show()
                                } catch (e: Exception) {
                                    saveErrorMessage = "Terjadi kesalahan saat menyimpan profil: ${e.message ?: "Coba lagi"}"
                                    saveSuccessMessage = null
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlue)
                ) {
                    Text("Simpan Profil & Preferensi AI", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Session & Security Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = LucySurface),
            border = BorderStroke(1.dp, LucyBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Keamanan Akun & Sesi",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = LucyTextPrimary
                )
                Text(
                    text = "Ubah password terenkripsi atau reset sesi aktif dari perangkat ini.",
                    fontSize = 12.sp,
                    color = LucyTextSecondary,
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                )

                Text(
                    text = "Ubah Password Akun",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = LucyPrimary,
                    modifier = Modifier
                        .clickable { showChangePasswordDialog = true }
                        .padding(vertical = 4.dp)
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 10.dp),
                    color = LucyBorder
                )

                Text(
                    text = "Keluar & Reset Sesi Aman",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD32F2F),
                    modifier = Modifier
                        .clickable { showLogoutConfirmDialog = true }
                        .padding(vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showChangePasswordDialog) {
        ChangePasswordDialog(
            email = userSession.email,
            onDismiss = { showChangePasswordDialog = false },
            onPasswordChanged = {
                showChangePasswordDialog = false
                Toast.makeText(context, "Password akun berhasil diperbarui!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showLogoutConfirmDialog) {
        Dialog(onDismissRequest = { showLogoutConfirmDialog = false }) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = LucySurface
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Apakah Anda yakin ingin keluar dan mereset sesi aktif?",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = LucyTextPrimary
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showLogoutConfirmDialog = false },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, LucyBorder)
                        ) {
                            Text("Batal", color = LucyTextPrimary)
                        }

                        Button(
                            onClick = {
                                showLogoutConfirmDialog = false
                                showLogoutSuccessDialog = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                        ) {
                            Text("Keluar", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showLogoutSuccessDialog) {
        Dialog(onDismissRequest = { }) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = LucySurface
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Sesi aman direset. Anda berhasil keluar.",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = LucyTextPrimary
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            showLogoutSuccessDialog = false
                            onLogout()
                        },
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlue)
                    ) {
                        Text("OK", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun ChangePasswordDialog(
    email: String,
    onDismiss: () -> Unit,
    onPasswordChanged: () -> Unit
) {
    val context = LocalContext.current
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = LucySurface
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Ubah Password",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = LucyTextPrimary
                )
                Text(
                    text = "Akun: $email",
                    fontSize = 12.sp,
                    color = LucyTextSecondary,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )

                OutlinedTextField(
                    value = newPassword,
                    onValueChange = {
                        newPassword = it
                        errorMessage = null
                    },
                    label = { Text("Password Baru (min. 6 karakter)") },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = null
                            )
                        }
                    },
                    isError = errorMessage != null && newPassword.length < 6,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LucyPrimary,
                        unfocusedBorderColor = LucyBorder
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        errorMessage = null
                    },
                    label = { Text("Konfirmasi Password Baru") },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    isError = errorMessage != null && confirmPassword != newPassword,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LucyPrimary,
                        unfocusedBorderColor = LucyBorder
                    )
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage!!,
                        color = Color(0xFFD32F2F),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Batal", color = LucyTextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            when {
                                newPassword.length < 6 -> {
                                    errorMessage = "Password baru minimal 6 karakter."
                                }
                                newPassword != confirmPassword -> {
                                    errorMessage = "Konfirmasi password tidak cocok."
                                }
                                else -> {
                                    val prefs = context.getSharedPreferences("lucy_auth_prefs", Context.MODE_PRIVATE)
                                    val encryptedPass = SecurityManager.encryptData(newPassword)
                                    val editor = prefs.edit()
                                    editor.putString("pass_${email.trim()}", encryptedPass)
                                    editor.apply()
                                    onPasswordChanged()
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlue)
                    ) {
                        Text("Simpan", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
