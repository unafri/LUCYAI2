package com.example.lucyai.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lucyai.ui.theme.LucyBackground
import com.example.lucyai.ui.theme.LucyBorder
import com.example.lucyai.ui.theme.LucyPrimary
import com.example.lucyai.ui.theme.LucySkyBlue
import com.example.lucyai.ui.theme.LucySkyBlueLight
import com.example.lucyai.ui.theme.LucySurface
import com.example.lucyai.ui.theme.LucyTextMuted
import com.example.lucyai.ui.theme.LucyTextPrimary
import com.example.lucyai.ui.theme.LucyTextSecondary

@Composable
fun ParaphraseScreen(
    inputText: String,
    outputText: String,
    isSyncing: Boolean,
    onInputTextChange: (String) -> Unit,
    onExecuteParaphrase: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LucyBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Title
        Text(
            text = "Cek Tulisan",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = LucyTextPrimary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Card 1: Input Teks Asli (0/5000 karakter)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = LucySurface),
            border = BorderStroke(1.dp, LucyBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Teks Asli Akademik",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = LucyTextPrimary
                    )
                    Text(
                        text = "${inputText.length} / 5000 karakter",
                        fontSize = 12.sp,
                        color = LucyTextMuted
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = inputText,
                    onValueChange = onInputTextChange,
                    placeholder = { Text("Ketik atau tempel draf naskah/abstrak Anda di sini...", fontSize = 13.sp, color = LucyTextMuted) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LucySkyBlue,
                        unfocusedBorderColor = LucyBorder
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Cek Parafrase Button
                Button(
                    onClick = onExecuteParaphrase,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    enabled = !isSyncing,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlue)
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                    } else {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Parafrase dengan Gemini",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Action buttons: Unduh File & Salin Teks
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            if (outputText.isNotBlank()) {
                                try {
                                    val file = com.example.lucyai.util.WordExporter.exportToWordFile(context, "Hasil_Parafrase_Lucy_AI", outputText)
                                    Toast.makeText(context, "Dokumen Word (.doc) berhasil diunduh: ${file.name}", Toast.LENGTH_LONG).show()
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Gagal menyimpan file Word", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                Toast.makeText(context, "Tidak ada teks untuk diunduh", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlueLight)
                    ) {
                        Text("Unduh Word (.doc)", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = LucySkyBlue)
                    }

                    Button(
                        onClick = {
                            if (outputText.isNotBlank()) {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Lucy AI Paraphrase", outputText)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Teks berhasil disalin ke clipboard", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlueLight)
                    ) {
                        Text("Salin Teks", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = LucySkyBlue)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Card 2: Hasil Perbaikan
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = LucySurface),
            border = BorderStroke(1.dp, LucyBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Hasil Perbaikan Akademik",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = LucyTextPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (outputText.isEmpty()) "Hasil perbaikan akan muncul di sini secara otomatis setelah proses parafrase." else outputText,
                    fontSize = 13.sp,
                    color = if (outputText.isEmpty()) LucyTextSecondary else LucyTextPrimary,
                    lineHeight = 20.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
