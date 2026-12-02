package com.example.lucyai.ui.screens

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lucyai.data.JournalEntry
import com.example.lucyai.data.JournalUpdate
import com.example.lucyai.ui.theme.LucyBackground
import com.example.lucyai.ui.theme.LucyBorder
import com.example.lucyai.ui.theme.LucyPrimary
import com.example.lucyai.ui.theme.LucyPrimaryLight
import com.example.lucyai.ui.theme.LucySkyBlue
import com.example.lucyai.ui.theme.LucySkyBlueLight
import com.example.lucyai.ui.theme.LucySurface
import com.example.lucyai.ui.theme.LucyTextMuted
import com.example.lucyai.ui.theme.LucyTextPrimary
import com.example.lucyai.ui.theme.LucyTextSecondary

@Composable
fun HomeScreen(
    journals: List<JournalEntry>,
    recentUpdates: List<JournalUpdate>,
    isSyncing: Boolean,
    onNavigateToJournalSearch: (String) -> Unit,
    onSyncScholar: (String) -> Unit,
    onOpenAddJournal: () -> Unit
) {
    var searchInput by remember { mutableStateOf("") }

    val totalActive = journals.size
    val totalDrafts = journals.count { it.isUserDraft }
    val featuredJournal = journals.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LucyBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Dashboard Title
        Text(
            text = "Dashboard Pengelolaan Jurnal",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = LucyTextPrimary
        )
        Text(
            text = "Kelola publikasi dan draf akademik Anda secara tersinkronisasi.",
            fontSize = 13.sp,
            color = LucyTextSecondary,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        // Featured Card Section: Jurnal Terbaru / Empty State
        Text(
            text = "Daftar Jurnal Pengguna",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = LucyTextPrimary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (featuredJournal != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = LucySurface),
                border = BorderStroke(1.dp, LucyBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = featuredJournal.statusText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = LucyPrimary
                        )
                        Text(
                            text = featuredJournal.updateTime,
                            fontSize = 11.sp,
                            color = LucyTextMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = featuredJournal.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = LucyTextPrimary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Penulis: ${featuredJournal.author} • DOI: ${featuredJournal.doi}",
                        fontSize = 12.sp,
                        color = LucyTextSecondary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(LucyPrimaryLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = LucyPrimary, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Kategori: ${featuredJournal.category}",
                            fontSize = 12.sp,
                            color = LucyTextSecondary
                        )
                    }
                }
            }
        } else {
            // Clean Empty State
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = LucySurface),
                border = BorderStroke(1.dp, LucyBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.Book,
                        contentDescription = null,
                        tint = LucySkyBlue,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Belum Ada Jurnal Tersimpan",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = LucyTextPrimary
                    )
                    Text(
                        text = "Gunakan kolom pencarian di bawah untuk menyinkronkan artikel dari Google Scholar / Crossref API, atau buat draf baru.",
                        fontSize = 12.sp,
                        color = LucyTextSecondary,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onOpenAddJournal,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlue)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tambah Jurnal Baru", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Dynamic Stats Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(96.dp),
                shape = RoundedCornerShape(16.dp),
                color = LucyPrimaryLight,
                border = BorderStroke(1.dp, LucyPrimary.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = "%02d".format(totalActive), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = LucyPrimary)
                    Text(text = "Total Jurnal Aktif", fontSize = 12.sp, color = LucyTextSecondary)
                }
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(96.dp),
                shape = RoundedCornerShape(16.dp),
                color = LucySurface,
                border = BorderStroke(1.dp, LucyBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = "%02d".format(maxOf(totalDrafts, 1)), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = LucyTextPrimary)
                    Text(text = "Draft Berjalan", fontSize = 12.sp, color = LucyTextSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Section: Kumpulan Jurnal & Google Scholar Sync
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = LucySurface),
            border = BorderStroke(1.dp, LucyBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Pencarian & Sinkronisasi Akademik",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = LucyTextPrimary
                )
                Text(
                    text = "Cari di repositori atau impor publikasi dari Google Scholar / Crossref API secara langsung.",
                    fontSize = 12.sp,
                    color = LucyTextSecondary,
                    modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                )

                OutlinedTextField(
                    value = searchInput,
                    onValueChange = { searchInput = it },
                    placeholder = { Text("Masukkan topik, DOI, atau nama penulis...", fontSize = 12.sp, color = LucyTextMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LucySkyBlue,
                        unfocusedBorderColor = LucyBorder
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onNavigateToJournalSearch(searchInput) },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlue)
                    ) {
                        Text(
                            text = "Cari Lokal",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = { onSyncScholar(searchInput) },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        enabled = !isSyncing,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LucyPrimary)
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp))
                        } else {
                            Icon(Icons.Filled.CloudDownload, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "DOI Online",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Section: Update Jurnal Terbaru
        Text(
            text = "Update Jurnal Terbaru",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = LucyTextPrimary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (recentUpdates.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                recentUpdates.forEach { update ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = LucySurface),
                        border = BorderStroke(1.dp, LucyBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(text = update.timeLabel, fontSize = 11.sp, color = LucyTextMuted)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = update.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = LucyTextPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = update.description, fontSize = 12.sp, color = LucyTextSecondary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = update.badgeText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (update.isActionable) LucyPrimary else LucySkyBlue
                            )
                        }
                    }
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = LucySurface),
                border = BorderStroke(1.dp, LucyBorder)
            ) {
                Box(
                    modifier = Modifier.padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum Ada Update Terbaru. Aktivitas publikasi Anda akan dicatat di sini secara otomatis.",
                        fontSize = 12.sp,
                        color = LucyTextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
