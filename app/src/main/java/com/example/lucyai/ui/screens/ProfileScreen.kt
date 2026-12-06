package com.example.lucyai.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lucyai.data.UserSession
import com.example.lucyai.ui.theme.LucyBackground
import com.example.lucyai.ui.theme.LucyBorder
import com.example.lucyai.ui.theme.LucyPrimary
import com.example.lucyai.ui.theme.LucyPrimaryLight
import com.example.lucyai.ui.theme.LucySkyBlue
import com.example.lucyai.ui.theme.LucySurface
import com.example.lucyai.ui.theme.LucyTextMuted
import com.example.lucyai.ui.theme.LucyTextPrimary
import com.example.lucyai.ui.theme.LucyTextSecondary

@Composable
fun ProfileScreen(
    userSession: UserSession,
    onSaveData: (name: String, placeBirthdayDate: String, major: String, university: String, email: String) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current

    var nameInput by remember(userSession.email) { mutableStateOf(userSession.name) }
    var placeBirthdayDateInput by remember(userSession.email) { mutableStateOf(userSession.placeBirthdayDate) }
    var majorInput by remember(userSession.email) { mutableStateOf(userSession.major) }
    var universityInput by remember(userSession.email) { mutableStateOf(userSession.university) }
    var emailInput by remember(userSession.email) { mutableStateOf(userSession.email) }

    var showLogoutConfirmDialog by remember { mutableStateOf(false) }
    var showLogoutSuccessDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LucyBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Title
        Text(
            text = "Edit Profile",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = LucyTextPrimary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Main Edit Profile Card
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
                // Profile Avatar Image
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

                // Name
                Text(
                    text = userSession.name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = LucyTextPrimary
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Field 0: Nama Lengkap / Username
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Nama Lengkap / Username", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = LucyTextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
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

                // Field 1: Place, birthday date
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Place, birthday date", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = LucyTextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = placeBirthdayDateInput,
                        onValueChange = { placeBirthdayDateInput = it },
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

                // Field 2: Major
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Major", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = LucyTextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = majorInput,
                        onValueChange = { majorInput = it },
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

                // Field 3: Universities
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Universities", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = LucyTextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = universityInput,
                        onValueChange = { universityInput = it },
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
                    Text("Email", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = LucyTextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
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

                Spacer(modifier = Modifier.height(28.dp))

                // Save Data Button
                Button(
                    onClick = {
                        try {
                            onSaveData(nameInput, placeBirthdayDateInput, majorInput, universityInput, emailInput)
                            Toast.makeText(context, "Data profil berhasil diperbarui", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            // Safe catch
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlue)
                ) {
                    Text("Save Data", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Support Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = LucySurface),
            border = BorderStroke(1.dp, LucyBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Support",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = LucyTextPrimary
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Logout",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = LucyPrimary,
                    modifier = Modifier.clickable { showLogoutConfirmDialog = true }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Component 8: Logout Confirm Dialog Bubble
    if (showLogoutConfirmDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showLogoutConfirmDialog = false }) {
            androidx.compose.material3.Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = LucySurface
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Apakah anda yakin ingin keluar?",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = LucyTextPrimary
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        androidx.compose.material3.OutlinedButton(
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
                            colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlue)
                        ) {
                            Text("Ya", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Component 9: Logout Success Popup (Exact Screenshot Match)
    if (showLogoutSuccessDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { }) {
            androidx.compose.material3.Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = LucySurface
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Selamat! Anda berhasil keluar.",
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
