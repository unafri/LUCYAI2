package com.example.lucyai.ui.screens

import android.accounts.AccountManager
import android.app.Activity
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.lucyai.security.SecurityManager
import com.example.lucyai.ui.theme.LucyBackground
import com.example.lucyai.ui.theme.LucyBorder
import com.example.lucyai.ui.theme.LucyPrimary
import com.example.lucyai.ui.theme.LucyPrimaryDark
import com.example.lucyai.ui.theme.LucySkyBlue
import com.example.lucyai.ui.theme.LucySurface
import com.example.lucyai.ui.theme.LucyTextPrimary
import com.example.lucyai.ui.theme.LucyTextSecondary

fun getSafeDeviceGoogleAccounts(context: Context): List<Pair<String, String>> {
    return try {
        val am = AccountManager.get(context)
        val accounts = am.getAccountsByType("com.google")
        if (!accounts.isNullOrEmpty()) {
            accounts.map { acc ->
                val localName = acc.name.substringBefore("@").replace(".", " ")
                    .split(" ").joinToString(" ") { word -> word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() } }
                Pair(localName.ifBlank { "Pengguna Google" }, acc.name)
            }
        } else {
            listOf(
                Pair("Shania Putri A.", "shaniaputriia@gmail.com"),
                Pair("Akun Perangkat Lokal", "user.device@gmail.com"),
            )
        }
    } catch (_: Throwable) {
        listOf(Pair("Shania Putri A.", "shaniaputriia@gmail.com"))
    }
}

@Composable
fun LoginScreen(
    onLoginSuccess: (String, String) -> Unit,
    onGoogleLogin: () -> Unit,
    onPerplexityLogin: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    val context = LocalContext.current

    var nameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var loginError by remember { mutableStateOf<String?>(null) }

    var showGoogleDeviceDialog by remember { mutableStateOf(false) }
    var showFacebookDeviceDialog by remember { mutableStateOf(false) }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }

    val googleAccountPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        try {
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                val accountName = result.data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)
                if (!accountName.isNullOrBlank()) {
                    val displayName = accountName.substringBefore("@")
                        .split(".", "_", "-")
                        .joinToString(" ") { word -> word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() } }
                    onLoginSuccess(displayName.ifBlank { "Pengguna Google" }, accountName)
                    Toast.makeText(context, "Masuk dengan Google: $accountName", Toast.LENGTH_SHORT).show()
                }
            } else {
                showGoogleDeviceDialog = true
            }
        } catch (t: Throwable) {
            showGoogleDeviceDialog = true
        }
    }

    fun launchGoogleSignIn() {
        try {
            val intent = AccountManager.newChooseAccountIntent(
                null, null, arrayOf("com.google"), false, null, null, null, null
            )
            googleAccountPickerLauncher.launch(intent)
        } catch (t: Throwable) {
            showGoogleDeviceDialog = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(LucyPrimaryDark, LucyPrimary, LucyBackground)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = "Logo",
                    tint = Color.White,
                    modifier = Modifier.size(54.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Selamat Datang Kembali!",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Silakan masuk ke akun Lucy-mu!",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.85f)
            )

            Spacer(modifier = Modifier.height(36.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp, bottomStart = 24.dp, bottomEnd = 24.dp),
                color = LucySurface,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = {
                            nameInput = it
                            loginError = null
                        },
                        placeholder = { Text("Masukkan email/username Anda", color = LucyTextSecondary) },
                        leadingIcon = {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = LucyTextSecondary)
                        },
                        isError = loginError != null && nameInput.isBlank(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LucyPrimary,
                            unfocusedBorderColor = LucyBorder
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = {
                            passwordInput = it
                            loginError = null
                        },
                        placeholder = { Text("Masukkan password Anda (min. 6 karakter)", color = LucyTextSecondary) },
                        leadingIcon = {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = LucyTextSecondary)
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                    contentDescription = null,
                                    tint = LucyTextSecondary
                                )
                            }
                        },
                        isError = loginError != null && passwordInput.length < 6,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LucyPrimary,
                            unfocusedBorderColor = LucyBorder
                        )
                    )

                    if (loginError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = loginError!!,
                            color = Color(0xFFD32F2F),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            val cleanInput = nameInput.trim()
                            when {
                                cleanInput.isBlank() -> {
                                    loginError = "Email atau username tidak boleh kosong."
                                }
                                cleanInput.contains("@") && !android.util.Patterns.EMAIL_ADDRESS.matcher(cleanInput).matches() -> {
                                    loginError = "Format alamat email tidak valid."
                                }
                                passwordInput.length < 6 -> {
                                    loginError = "Password minimal harus 6 karakter."
                                }
                                else -> {
                                    val finalEmail = if (cleanInput.contains("@")) cleanInput else "$cleanInput@gmail.com"
                                    val prefs = context.getSharedPreferences("lucy_auth_prefs", Context.MODE_PRIVATE)
                                    val savedEncryptedPass = prefs.getString("pass_$finalEmail", null)

                                    when {
                                    savedEncryptedPass == null -> {
                                        loginError = "Akun $finalEmail belum terdaftar. Silakan klik Daftar terlebih dahulu."
                                    }
                                    SecurityManager.decryptData(savedEncryptedPass) != passwordInput -> {
                                        loginError = "Password salah untuk akun $finalEmail."
                                    }
                                    else -> {
                                        loginError = null
                                        val savedName = prefs.getString("name_$finalEmail", null)
                                        val finalName = savedName ?: cleanInput.substringBefore("@").replace(".", " ")
                                        onLoginSuccess(finalName, finalEmail)
                                        Toast.makeText(context, "Masuk sebagai $finalName", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlue)
                    ) {
                        Text("Masuk", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showForgotPasswordDialog = true }) {
                            Text("Lupa Password?", fontSize = 13.sp, color = LucyTextSecondary)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = LucyBorder)
                        Text(
                            text = " atau login dengan ",
                            fontSize = 12.sp,
                            color = LucyTextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = LucyBorder)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { launchGoogleSignIn() },
                            shape = RoundedCornerShape(12.dp),
                            color = LucySurface,
                            border = BorderStroke(1.dp, LucyBorder)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text("G", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color(0xFFEA4335))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Google", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = LucyTextPrimary)
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { showFacebookDeviceDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            color = LucySurface,
                            border = BorderStroke(1.dp, LucyBorder)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text("f", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color(0xFF1877F2))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Facebook", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = LucyTextPrimary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Belum punya akun? ", fontSize = 13.sp, color = LucyTextSecondary)
                        Text(
                            text = "Daftar",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = LucyPrimary,
                            modifier = Modifier.clickable { onNavigateToRegister() }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showGoogleDeviceDialog) {
        DeviceGoogleAccountChooser(
            context = context,
            onDismiss = { showGoogleDeviceDialog = false },
            onAccountChosen = { name, email ->
                showGoogleDeviceDialog = false
                onLoginSuccess(name, email)
                Toast.makeText(context, "Masuk dengan Google: $email", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showFacebookDeviceDialog) {
        DeviceFacebookAccountChooser(
            onDismiss = { showFacebookDeviceDialog = false },
            onAccountChosen = { name, email ->
                showFacebookDeviceDialog = false
                onLoginSuccess(name, email)
                Toast.makeText(context, "Terhubung dengan Akun Facebook: $email", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showForgotPasswordDialog) {
        ForgotPasswordDialog(
            initialEmail = if (nameInput.contains("@")) nameInput.trim() else "",
            onDismiss = { showForgotPasswordDialog = false },
            onPasswordReset = { email, newPassword ->
                showForgotPasswordDialog = false
                nameInput = email
                passwordInput = newPassword
                loginError = null
                Toast.makeText(context, "Password berhasil diperbarui! Silakan klik Masuk.", Toast.LENGTH_LONG).show()
            }
        )
    }
}

@Composable
fun RegisterScreen(
    onRegisterSuccess: (String, String) -> Unit,
    onGoogleLogin: () -> Unit,
    onPerplexityLogin: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var nameInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var registerError by remember { mutableStateOf<String?>(null) }

    var showRegisterGoogleDialog by remember { mutableStateOf(false) }
    var showRegisterFacebookDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(LucyPrimaryDark, LucyPrimary, LucyBackground)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = "Logo",
                tint = Color.White,
                modifier = Modifier.size(54.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Selamat Datang!",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(36.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp, bottomStart = 24.dp, bottomEnd = 24.dp),
                color = LucySurface,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = {
                            nameInput = it
                            registerError = null
                        },
                        placeholder = { Text("Masukkan nama lengkap Anda", color = LucyTextSecondary) },
                        leadingIcon = {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = LucyTextSecondary)
                        },
                        isError = registerError != null && nameInput.trim().length < 2,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LucyPrimary,
                            unfocusedBorderColor = LucyBorder
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = {
                            emailInput = it
                            registerError = null
                        },
                        placeholder = { Text("username@gmail.com", color = LucyTextSecondary) },
                        leadingIcon = {
                            Icon(Icons.Filled.Email, contentDescription = null, tint = LucyTextSecondary)
                        },
                        isError = registerError != null && !android.util.Patterns.EMAIL_ADDRESS.matcher(emailInput.trim()).matches(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LucyPrimary,
                            unfocusedBorderColor = LucyBorder
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = {
                            passwordInput = it
                            registerError = null
                        },
                        placeholder = { Text("Buat password (min. 6 karakter)", color = LucyTextSecondary) },
                        leadingIcon = {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = LucyTextSecondary)
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                    contentDescription = null,
                                    tint = LucyTextSecondary
                                )
                            }
                        },
                        isError = registerError != null && passwordInput.length < 6,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LucyPrimary,
                            unfocusedBorderColor = LucyBorder
                        )
                    )

                    if (registerError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = registerError!!,
                            color = Color(0xFFD32F2F),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            val cleanName = nameInput.trim()
                            val cleanEmail = emailInput.trim()
                            when {
                                cleanName.length < 2 -> {
                                    registerError = "Nama lengkap minimal 2 karakter."
                                }
                                !android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> {
                                    registerError = "Masukkan alamat email yang valid (contoh: nama@univ.ac.id)."
                                }
                                passwordInput.length < 6 -> {
                                    registerError = "Password minimal harus 6 karakter."
                                }
                                else -> {
                                    registerError = null
                                    val prefs = context.getSharedPreferences("lucy_auth_prefs", Context.MODE_PRIVATE)
                                    val encryptedPass = SecurityManager.encryptData(passwordInput)
                                    prefs.edit().putString("pass_$cleanEmail", encryptedPass).apply()
                                        .putString("pass_$cleanEmail", encryptedPass)
                                        .putString("name_$cleanEmail", cleanName)
                                        .apply()        

                                    onRegisterSuccess(cleanName, cleanEmail)
                                    Toast.makeText(context, "Pendaftaran berhasil! Selamat datang $cleanName", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlue)
                    ) {
                        Text("Daftar", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = LucyBorder)
                        Text(
                            text = " atau daftar dengan ",
                            fontSize = 12.sp,
                            color = LucyTextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = LucyBorder)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { showRegisterGoogleDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            color = LucySurface,
                            border = BorderStroke(1.dp, LucyBorder)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text("G", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color(0xFFEA4335))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Google", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = LucyTextPrimary)
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { showRegisterFacebookDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            color = LucySurface,
                            border = BorderStroke(1.dp, LucyBorder)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text("f", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color(0xFF1877F2))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Facebook", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = LucyTextPrimary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Sudah memiliki akun? ", fontSize = 13.sp, color = LucyTextSecondary)
                        Text(
                            text = "Masuk",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = LucyPrimary,
                            modifier = Modifier.clickable { onNavigateToLogin() }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showRegisterGoogleDialog) {
        DeviceGoogleAccountChooser(
            context = context,
            onDismiss = { showRegisterGoogleDialog = false },
            onAccountChosen = { name, email ->
                showRegisterGoogleDialog = false
                onRegisterSuccess(name, email)
                Toast.makeText(context, "Daftar dengan Google: $email", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showRegisterFacebookDialog) {
        DeviceFacebookAccountChooser(
            onDismiss = { showRegisterFacebookDialog = false },
            onAccountChosen = { name, email ->
                showRegisterFacebookDialog = false
                onRegisterSuccess(name, email)
                Toast.makeText(context, "Daftar dengan Facebook: $email", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun DeviceGoogleAccountChooser(
    context: Context,
    onDismiss: () -> Unit,
    onAccountChosen: (String, String) -> Unit
) {
    val accounts = getSafeDeviceGoogleAccounts(context)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = LucySurface
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Pilih Akun Google Perangkat", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = LucyTextPrimary)
                Text("Akun Google terdeteksi di perangkat Android ini:", fontSize = 12.sp, color = LucyTextSecondary, modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    accounts.forEach { (name, email) ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onAccountChosen(name, email) },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = LucyBackground),
                            border = BorderStroke(1.dp, LucyBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(LucySkyBlue.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("G", fontWeight = FontWeight.Bold, color = Color(0xFFEA4335), fontSize = 18.sp)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(text = name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = LucyTextPrimary)
                                    Text(text = email, fontSize = 12.sp, color = LucyTextSecondary)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Batal", color = LucyTextSecondary) }
                }
            }
        }
    }
}

@Composable
fun DeviceFacebookAccountChooser(
    onDismiss: () -> Unit,
    onAccountChosen: (String, String) -> Unit
) {
    var fbEmailInput by remember { mutableStateOf("shaniaputri.fb@facebook.com") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = LucySurface
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Masuk dengan Akun Facebook", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = LucyTextPrimary)
                Text("Pilih akun Facebook terdeteksi atau masukkan email akun Anda:", fontSize = 12.sp, color = LucyTextSecondary, modifier = Modifier.padding(top = 4.dp, bottom = 14.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAccountChosen("Shania Putri A. (Facebook)", "shaniaputri.fb@facebook.com") },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = LucyBackground),
                    border = BorderStroke(1.dp, LucyBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1877F2).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("f", fontWeight = FontWeight.Bold, color = Color(0xFF1877F2), fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = "Shania Putri A. (Facebook)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = LucyTextPrimary)
                            Text(text = "shaniaputri.fb@facebook.com", fontSize = 12.sp, color = LucyTextSecondary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = fbEmailInput,
                    onValueChange = { fbEmailInput = it },
                    label = { Text("Email / No HP Facebook") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF1877F2),
                        unfocusedBorderColor = LucyBorder
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Batal", color = LucyTextSecondary) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val name = fbEmailInput.substringBefore("@")
                                .split(".", "_", "-")
                                .joinToString(" ") { word -> word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() } }
                            onAccountChosen("$name (Facebook)", fbEmailInput.ifBlank { "shaniaputri.fb@facebook.com" })
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1877F2))
                    ) {
                        Text("Lanjutkan", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun DevicePerplexityAccountChooser(
    onDismiss: () -> Unit,
    onAccountChosen: (String, String) -> Unit
) {
    var perplexityEmailInput by remember { mutableStateOf("shaniaputriia@gmail.com") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = LucySurface
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Hubungkan Akun Perplexity AI", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = LucyTextPrimary)
                Text("Masukkan alamat email akun Perplexity AI terdaftar Anda:", fontSize = 12.sp, color = LucyTextSecondary, modifier = Modifier.padding(top = 4.dp, bottom = 14.dp))

                OutlinedTextField(
                    value = perplexityEmailInput,
                    onValueChange = { perplexityEmailInput = it },
                    label = { Text("Email Akun Perplexity AI") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LucyPrimary,
                        unfocusedBorderColor = LucyBorder
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Batal", color = LucyTextSecondary) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val name = perplexityEmailInput.substringBefore("@")
                                .split(".", "_", "-")
                                .joinToString(" ") { word -> word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() } }
                            onAccountChosen(name.ifBlank { "Peneliti Perplexity" }, perplexityEmailInput.ifBlank { "shaniaputriia@gmail.com" })
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LucyPrimary)
                    ) {
                        Text("Hubungkan Akun", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ForgotPasswordDialog(
    initialEmail: String = "",
    onDismiss: () -> Unit,
    onPasswordReset: (email: String, newPassword: String) -> Unit
) {
    val context = LocalContext.current
    var emailInput by remember { mutableStateOf(initialEmail) }
    var newPasswordInput by remember { mutableStateOf("") }
    var confirmPasswordInput by remember { mutableStateOf("") }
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
                    text = "Reset Password",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = LucyTextPrimary
                )
                Text(
                    text = "Masukkan email terdaftar dan buat password baru Anda.",
                    fontSize = 12.sp,
                    color = LucyTextSecondary,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )

                OutlinedTextField(
                    value = emailInput,
                    onValueChange = {
                        emailInput = it
                        errorMessage = null
                    },
                    label = { Text("Email Terdaftar") },
                    leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                    isError = errorMessage != null && !android.util.Patterns.EMAIL_ADDRESS.matcher(emailInput.trim()).matches(),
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
                    value = newPasswordInput,
                    onValueChange = {
                        newPasswordInput = it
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
                    isError = errorMessage != null && newPasswordInput.length < 6,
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
                    value = confirmPasswordInput,
                    onValueChange = {
                        confirmPasswordInput = it
                        errorMessage = null
                    },
                    label = { Text("Konfirmasi Password Baru") },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    isError = errorMessage != null && confirmPasswordInput != newPasswordInput,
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
                            val cleanEmail = emailInput.trim()
                            when {
                                !android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> {
                                    errorMessage = "Format alamat email tidak valid."
                                }
                                newPasswordInput.length < 6 -> {
                                    errorMessage = "Password baru minimal 6 karakter."
                                }
                                newPasswordInput != confirmPasswordInput -> {
                                    errorMessage = "Konfirmasi password tidak cocok."
                                }
                                else -> {
                                    val prefs = context.getSharedPreferences("lucy_auth_prefs", Context.MODE_PRIVATE)
                                    val encryptedPass = SecurityManager.encryptData(newPasswordInput)
                                    prefs.edit().putString("pass_$cleanEmail", encryptedPass).apply()
                                    onPasswordReset(cleanEmail, newPasswordInput)
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlue)
                    ) {
                        Text("Simpan Password", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
