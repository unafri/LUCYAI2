package com.example.lucyai.ui.screens

import android.content.Context
import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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

private const val AUTH_PREFS = "lucy_auth_prefs"
private const val ACADEMIC_CONTEXT_SEPARATOR = " — "
private const val MIN_PASSWORD_LENGTH = 6

private val researchFocusPresets = listOf(
    "Teknik Informatika & AI",
    "Sistem Informasi",
    "Ekonomi & Manajemen",
    "Kesehatan & Kedokteran",
    "Hukum & Sosial"
)

@Composable
fun ProfileScreen(
    userSession: UserSession,
    onSaveData: (name: String, placeBirthdayDate: String, major: String, university: String, email: String) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val savedMajorParts = remember(userSession.email, userSession.major) {
        userSession.major.split(ACADEMIC_CONTEXT_SEPARATOR, limit = 2)
    }

    var name by remember(userSession.email, userSession.name) { mutableStateOf(userSession.name) }
    var birthday by remember(userSession.email, userSession.placeBirthdayDate) {
        mutableStateOf(userSession.placeBirthdayDate)
    }
    var major by remember(userSession.email, userSession.major) {
        mutableStateOf(savedMajorParts.getOrElse(0) { "" })
    }
    var researchFocus by remember(userSession.email, userSession.major) {
        mutableStateOf(savedMajorParts.getOrElse(1) { "" })
    }
    var university by remember(userSession.email, userSession.university) {
        mutableStateOf(userSession.university)
    }
    var email by remember(userSession.email) { mutableStateOf(userSession.email) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showLogoutConfirmation by remember { mutableStateOf(false) }
    var showLogoutSuccess by remember { mutableStateOf(false) }

    fun clearFeedback() {
        errorMessage = null
        successMessage = null
    }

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

        ProfileCard {
            ProfileAvatar()
            Spacer(Modifier.height(12.dp))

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

            Spacer(Modifier.height(24.dp))

            ProfileTextField(
                label = "Nama Lengkap / Username *",
                value = name,
                onValueChange = {
                    name = it
                    clearFeedback()
                },
                isError = errorMessage != null && name.isBlank()
            )
            ProfileTextField(
                label = "Tempat, Tanggal Lahir",
                value = birthday,
                onValueChange = { birthday = it },
                placeholder = "Contoh: Palembang, 12 Mei 2004"
            )
            ProfileTextField(
                label = "Program Studi / Jurusan",
                value = major,
                onValueChange = {
                    major = it
                    successMessage = null
                },
                placeholder = "Contoh: Teknik Informatika"
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Bidang Keilmuan / Topik Skripsi (Konteks AI)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = LucyPrimary
                )
                Text(
                    text = "Membantu AI menjaga istilah akademik tetap sesuai bidang riset Anda.",
                    fontSize = 11.sp,
                    color = LucyTextSecondary,
                    modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)
                )
                OutlinedTextField(
                    value = researchFocus,
                    onValueChange = {
                        researchFocus = it
                        successMessage = null
                    },
                    placeholder = {
                        Text("Contoh: Machine Learning, NLP, Analisis Sentimen", fontSize = 12.sp)
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = profileFieldColors(focusedColor = LucyPrimary)
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    researchFocusPresets.forEach { preset ->
                        FilterChip(
                            selected = researchFocus.equals(preset, ignoreCase = true),
                            onClick = {
                                researchFocus = preset
                                successMessage = null
                            },
                            label = { Text(preset, fontSize = 11.sp) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            ProfileTextField(
                label = "Universitas / Institusi",
                value = university,
                onValueChange = { university = it },
                placeholder = "Contoh: Universitas Sriwijaya"
            )
            ProfileTextField(
                label = "Email *",
                value = email,
                onValueChange = {
                    email = it
                    clearFeedback()
                },
                isError = errorMessage != null && !isValidEmail(email)
            )

            FeedbackMessage(errorMessage, isError = true)
            FeedbackMessage(successMessage, isError = false)

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    val cleanName = name.trim()
                    val cleanEmail = email.trim()
                    val oldEmail = userSession.email.trim()

                    when {
                        cleanName.isBlank() -> {
                            errorMessage = "Gagal menyimpan: Nama lengkap tidak boleh kosong."
                            successMessage = null
                        }
                        !isValidEmail(cleanEmail) -> {
                            errorMessage = "Gagal menyimpan: Format alamat email tidak valid."
                            successMessage = null
                        }
                        else -> {
                            try {
                                updateStoredProfileCredentials(
                                    context = context,
                                    oldEmail = oldEmail,
                                    newEmail = cleanEmail,
                                    newName = cleanName
                                )

                                val academicContext = listOf(major.trim(), researchFocus.trim())
                                    .filter(String::isNotBlank)
                                    .joinToString(ACADEMIC_CONTEXT_SEPARATOR)

                                onSaveData(
                                    cleanName,
                                    birthday.trim(),
                                    academicContext,
                                    university.trim(),
                                    cleanEmail
                                )

                                errorMessage = null
                                successMessage = "Profil & preferensi bidang keilmuan berhasil disimpan!"
                                Toast.makeText(
                                    context,
                                    "Data profil berhasil diperbarui",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } catch (exception: Exception) {
                                errorMessage = "Terjadi kesalahan saat menyimpan profil: ${exception.message ?: "Coba lagi"}"
                                successMessage = null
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
                Text(
                    "Simpan Profil & Preferensi AI",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        SecurityCard(
            onChangePassword = { showPasswordDialog = true },
            onLogout = { showLogoutConfirmation = true }
        )
        Spacer(Modifier.height(24.dp))
    }

    if (showPasswordDialog) {
        ChangePasswordDialog(
            email = userSession.email,
            onDismiss = { showPasswordDialog = false },
            onPasswordChanged = {
                showPasswordDialog = false
                Toast.makeText(context, "Password akun berhasil diperbarui!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showLogoutConfirmation) {
        LogoutConfirmationDialog(
            onDismiss = { showLogoutConfirmation = false },
            onConfirm = {
                showLogoutConfirmation = false
                showLogoutSuccess = true
            }
        )
    }

    if (showLogoutSuccess) {
        LogoutSuccessDialog(
            onContinue = {
                showLogoutSuccess = false
                onLogout()
            }
        )
    }
}

@Composable
private fun ProfileCard(content: @Composable ColumnScope.() -> Unit) {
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
            content()
        }
    }
}

@Composable
private fun ProfileAvatar() {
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
}

@Composable
private fun ProfileTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String? = null,
    isError: Boolean = false
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = LucyTextSecondary
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                if (placeholder != null) Text(placeholder, fontSize = 12.sp)
            },
            isError = isError,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = profileFieldColors()
        )
    }
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun profileFieldColors(focusedColor: Color = LucySkyBlue) =
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = focusedColor,
        unfocusedBorderColor = LucyBorder,
        focusedContainerColor = Color(0xFFF7F9FC),
        unfocusedContainerColor = Color(0xFFF7F9FC)
    )

@Composable
private fun FeedbackMessage(message: String?, isError: Boolean) {
    if (message != null) {
        Spacer(Modifier.height(12.dp))
        Text(
            text = message,
            color = if (isError) Color(0xFFD32F2F) else Color(0xFF2E7D32),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SecurityCard(
    onChangePassword: () -> Unit,
    onLogout: () -> Unit
) {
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
                    .clickable(onClick = onChangePassword)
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
                    .clickable(onClick = onLogout)
                    .padding(vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun LogoutConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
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
                Spacer(Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, LucyBorder)
                    ) {
                        Text("Batal", color = LucyTextPrimary)
                    }
                    Button(
                        onClick = onConfirm,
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

@Composable
private fun LogoutSuccessDialog(onContinue: () -> Unit) {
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
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onContinue,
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

                PasswordInput(
                    value = newPassword,
                    onValueChange = {
                        newPassword = it
                        errorMessage = null
                    },
                    label = "Password Baru (min. $MIN_PASSWORD_LENGTH karakter)",
                    passwordVisible = passwordVisible,
                    onToggleVisibility = { passwordVisible = !passwordVisible },
                    isError = errorMessage != null && newPassword.length < MIN_PASSWORD_LENGTH,
                    showVisibilityToggle = true
                )
                Spacer(Modifier.height(12.dp))
                PasswordInput(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        errorMessage = null
                    },
                    label = "Konfirmasi Password Baru",
                    passwordVisible = passwordVisible,
                    isError = errorMessage != null && confirmPassword != newPassword
                )

                if (errorMessage != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = errorMessage!!,
                        color = Color(0xFFD32F2F),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Batal", color = LucyTextSecondary)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            when {
                                newPassword.length < MIN_PASSWORD_LENGTH -> {
                                    errorMessage = "Password baru minimal $MIN_PASSWORD_LENGTH karakter."
                                }
                                newPassword != confirmPassword -> {
                                    errorMessage = "Konfirmasi password tidak cocok."
                                }
                                else -> {
                                    saveEncryptedPassword(context, email, newPassword)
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

@Composable
private fun PasswordInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    passwordVisible: Boolean,
    isError: Boolean,
    onToggleVisibility: (() -> Unit)? = null,
    showVisibilityToggle: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
        trailingIcon = if (showVisibilityToggle && onToggleVisibility != null) {
            {
                IconButton(onClick = onToggleVisibility) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = if (passwordVisible) "Sembunyikan password" else "Tampilkan password"
                    )
                }
            }
        } else {
            null
        },
        isError = isError,
        visualTransformation = if (passwordVisible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = LucyPrimary,
            unfocusedBorderColor = LucyBorder
        )
    )
}

private fun isValidEmail(value: String): Boolean =
    Patterns.EMAIL_ADDRESS.matcher(value.trim()).matches()

private fun updateStoredProfileCredentials(
    context: Context,
    oldEmail: String,
    newEmail: String,
    newName: String
) {
    val preferences = context.getSharedPreferences(AUTH_PREFS, Context.MODE_PRIVATE)
    val editor = preferences.edit()

    if (oldEmail.isNotBlank() && oldEmail != newEmail) {
        val existingPassword = preferences.getString("pass_$oldEmail", null)
        if (existingPassword != null) {
            editor.putString("pass_$newEmail", existingPassword)
            editor.remove("pass_$oldEmail")
        }
        editor.remove("name_$oldEmail")
    }

    editor.putString("name_$newEmail", newName)
    editor.apply()
}

private fun saveEncryptedPassword(context: Context, email: String, password: String) {
    val encryptedPassword = SecurityManager.encryptData(password)
    context.getSharedPreferences(AUTH_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString("pass_${email.trim()}", encryptedPassword)
        .apply()
}
