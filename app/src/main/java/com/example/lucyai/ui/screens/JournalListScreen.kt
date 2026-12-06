package com.example.lucyai.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.lucyai.data.JournalEntry
import com.example.lucyai.data.JournalFilter
import com.example.lucyai.ui.theme.LucyBackground
import com.example.lucyai.ui.theme.LucyBorder
import com.example.lucyai.ui.theme.LucyError
import com.example.lucyai.ui.theme.LucyPrimary
import com.example.lucyai.ui.theme.LucySkyBlue
import com.example.lucyai.ui.theme.LucySurface
import com.example.lucyai.ui.theme.LucyTextMuted
import com.example.lucyai.ui.theme.LucyTextPrimary
import com.example.lucyai.ui.theme.LucyTextSecondary

@Composable
fun JournalListScreen(
    journals: List<JournalEntry>,
    currentFilter: JournalFilter,
    showFilterDialog: Boolean,
    showAddJournalDialog: Boolean,
    isSyncing: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSyncScholar: (String) -> Unit,
    onOpenFilterDialog: () -> Unit,
    onCloseFilterDialog: () -> Unit,
    onOpenAddJournalDialog: () -> Unit,
    onCloseAddJournalDialog: () -> Unit,
    onAddManualJournal: (title: String, author: String, doi: String, category: String, year: Int, credibilityIndex: String) -> Unit,
    onDeleteJournal: (JournalEntry) -> Unit,
    onUpdateJournalCredibility: (JournalEntry, String) -> Unit = { _, _ -> },
    onApplyFilter: (Int?, String?, String?, String?) -> Unit
) {
    var searchInput by remember(currentFilter.keyword) { mutableStateOf(currentFilter.keyword) }
    var selectedJournalDetail by remember { mutableStateOf<JournalEntry?>(null) }
    var sortDescending by remember { mutableStateOf(true) }

    val context = LocalContext.current

    // Smart Flexible Filtering
    val filteredJournals = journals.filter { journal ->
        val matchKey = searchInput.isBlank() ||
                journal.title.contains(searchInput, ignoreCase = true) ||
                journal.author.contains(searchInput, ignoreCase = true) ||
                journal.category.contains(searchInput, ignoreCase = true) ||
                journal.doi.contains(searchInput, ignoreCase = true)

        val matchYear = currentFilter.selectedYear == null || journal.year == currentFilter.selectedYear

        val matchCat = currentFilter.selectedCategory.isNullOrBlank() ||
                journal.category.contains(currentFilter.selectedCategory, ignoreCase = true) ||
                currentFilter.selectedCategory.contains(journal.category, ignoreCase = true) ||
                (currentFilter.selectedCategory.contains("Ekonomi", ignoreCase = true) && (journal.category.contains("Ekonomi", ignoreCase = true) || journal.category.contains("Bisnis", ignoreCase = true) || journal.category.contains("Manajemen", ignoreCase = true))) ||
                (currentFilter.selectedCategory.contains("Sistem Informasi", ignoreCase = true) && (journal.category.contains("Sistem", ignoreCase = true) || journal.category.contains("Komputer", ignoreCase = true) || journal.category.contains("Teknologi", ignoreCase = true)))

        val matchLang = currentFilter.selectedLanguage.isNullOrBlank() ||
                journal.language.contains(currentFilter.selectedLanguage, ignoreCase = true) ||
                currentFilter.selectedLanguage.contains(journal.language, ignoreCase = true)

        val matchCred = when {
            currentFilter.selectedCredibility.isNullOrBlank() -> true
            currentFilter.selectedCredibility.equals("Di Bawah Standar", ignoreCase = true) -> {
                journal.credibilityIndex.contains("Di Bawah Standar", ignoreCase = true) ||
                journal.credibilityIndex.contains("SINTA 5", ignoreCase = true) ||
                journal.credibilityIndex.contains("SINTA 6", ignoreCase = true) ||
                journal.credibilityIndex.contains("Unindexed", ignoreCase = true)
            }
            else -> journal.credibilityIndex.contains(currentFilter.selectedCredibility, ignoreCase = true)
        }

        matchKey && matchYear && matchCat && matchLang && matchCred
    }.let { list ->
        if (sortDescending) list.sortedByDescending { it.year } else list.sortedBy { it.year }
    }

    // Real 10-Item Pagination
    var currentPage by remember { mutableStateOf(1) }
    val itemsPerPage = 10
    val totalPages = maxOf(1, (filteredJournals.size + itemsPerPage - 1) / itemsPerPage)

    if (currentPage > totalPages) {
        currentPage = totalPages
    }

    val pagedJournals = filteredJournals.drop((currentPage - 1) * itemsPerPage).take(itemsPerPage)

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LucyBackground)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Title
            Text(
                text = "Daftar Jurnal Akademik",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = LucyTextPrimary,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Search Bar Row with "Cari" Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchInput,
                    onValueChange = {
                        searchInput = it
                        onSearchQueryChange(it)
                    },
                    placeholder = { Text("Cari jurnal...", fontSize = 13.sp, color = LucyTextMuted) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LucySkyBlue,
                        unfocusedBorderColor = LucyBorder
                    )
                )

                Spacer(modifier = Modifier.width(10.dp))

                Button(
                    onClick = {
                        onSearchQueryChange(searchInput)
                        if (searchInput.isNotBlank()) {
                            onSyncScholar(searchInput)
                        } else {
                            Toast.makeText(context, "Menampilkan hasil pencarian", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.height(52.dp),
                    enabled = !isSyncing,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlue)
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp))
                    } else {
                        Text("Cari", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons: Filter & Urutkan
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onOpenFilterDialog,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlue)
                ) {
                    Icon(Icons.Filled.FilterList, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Filter", color = Color.White)
                }

                OutlinedButton(
                    onClick = { sortDescending = !sortDescending },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, LucyBorder)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = null, tint = LucyTextPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (sortDescending) "Terbaru" else "Terlama", color = LucyTextPrimary, fontSize = 12.sp)
                }
            }

            if (searchInput.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Hasil pencarian: $searchInput (${filteredJournals.size} ditemukan)",
                    fontSize = 13.sp,
                    color = LucyTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Journal List Cards (10 Items Per Page)
            if (pagedJournals.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    pagedJournals.forEach { journal ->
                        JournalItemCard(
                            journal = journal,
                            onDetailClick = { selectedJournalDetail = journal },
                            onDeleteClick = { onDeleteJournal(journal) }
                        )
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = LucySurface),
                    border = BorderStroke(1.dp, LucyBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Book,
                            contentDescription = null,
                            tint = LucySkyBlue,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Tidak Ada Jurnal Ditemukan",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = LucyTextPrimary
                        )
                        Text(
                            text = "Ketikkan judul atau nama penulis lalu tekan 'Cari' untuk menyinkronkan publikasi resmi dari Google Scholar / Crossref API.",
                            fontSize = 12.sp,
                            color = LucyTextSecondary,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Real Interactive 10-Item Pagination Bar
            if (filteredJournals.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = LucySurface),
                    border = BorderStroke(1.dp, LucyBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { if (currentPage > 1) currentPage-- },
                            enabled = currentPage > 1,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(Icons.Filled.ChevronLeft, contentDescription = "Sebelumnya", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Prev", fontSize = 12.sp)
                        }

                        Text(
                            text = "Halaman $currentPage dari $totalPages (${filteredJournals.size} Jurnal)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = LucyTextPrimary
                        )

                        OutlinedButton(
                            onClick = { if (currentPage < totalPages) currentPage++ },
                            enabled = currentPage < totalPages,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("Next", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Filled.ChevronRight, contentDescription = "Selanjutnya", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Floating Action Button to Add Manual Journal
        FloatingActionButton(
            onClick = onOpenAddJournalDialog,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            containerColor = LucyPrimary,
            contentColor = Color.White
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Tambah Jurnal")
        }
    }

    // Detail Dialog
    selectedJournalDetail?.let { journal ->
        JournalDetailDialog(
            journal = journal,
            onDismiss = { selectedJournalDetail = null },
            onUpdateCredibility = { j, cred -> onUpdateJournalCredibility(j, cred) }
        )
    }

    // Filter Dialog
    if (showFilterDialog) {
        FilterDialog(
            currentFilter = currentFilter,
            onDismiss = onCloseFilterDialog,
            onApply = onApplyFilter
        )
    }

    // Add Manual Journal Dialog
    if (showAddJournalDialog) {
        AddJournalDialog(
            onDismiss = onCloseAddJournalDialog,
            onAdd = onAddManualJournal
        )
    }
}

@Composable
fun JournalItemCard(
    journal: JournalEntry,
    onDetailClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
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
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = journal.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = LucyTextPrimary,
                    modifier = Modifier.weight(1f)
                )

                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = LucyError, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(text = "Penulis: ${journal.author}", fontSize = 12.sp, color = LucyTextSecondary)
            Text(text = "DOI: ${journal.doi}", fontSize = 12.sp, color = LucyTextMuted)
            
            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (journal.credibilityIndex.contains("Di Bawah Standar", ignoreCase = true)) LucyError.copy(alpha = 0.15f) else LucySkyBlue.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, if (journal.credibilityIndex.contains("Di Bawah Standar", ignoreCase = true)) LucyError else LucySkyBlue)
                ) {
                    Text(
                        text = journal.credibilityIndex,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (journal.credibilityIndex.contains("Di Bawah Standar", ignoreCase = true)) LucyError else LucySkyBlue,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Text(text = journal.category, fontSize = 12.sp, color = LucyTextSecondary)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${journal.year}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = LucyTextPrimary
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onDetailClick() }
                ) {
                    Text(
                        text = "Baca Detail",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = LucySkyBlue
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = LucySkyBlue,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

fun openPublicationInBrowser(context: android.content.Context, doiOrUrl: String) {
    try {
        val clean = doiOrUrl.trim()
        val url = when {
            clean.startsWith("http://") || clean.startsWith("https://") -> clean
            clean.startsWith("10.") -> "https://doi.org/$clean"
            else -> "https://scholar.google.com/scholar?q=${android.net.Uri.encode(clean)}"
        }
        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Tidak dapat membuka browser", Toast.LENGTH_SHORT).show()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JournalDetailDialog(
    journal: JournalEntry,
    onDismiss: () -> Unit,
    onUpdateCredibility: (JournalEntry, String) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            shape = RoundedCornerShape(20.dp),
            color = LucySurface
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Detail Artikel Akademik", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = LucyTextPrimary)
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = null, tint = LucyTextSecondary, modifier = Modifier.size(20.dp))
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(text = journal.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = LucyPrimary, lineHeight = 20.sp)

                Spacer(modifier = Modifier.height(6.dp))

                Text(text = "Penulis: ${journal.author}", fontSize = 12.sp, color = LucyTextPrimary)
                Text(text = "DOI: ${journal.doi}", fontSize = 11.sp, color = LucyTextMuted)
                Text(text = "Kategori: ${journal.category}", fontSize = 11.sp, color = LucyTextSecondary)
                Text(text = "Tahun Publikasi: ${journal.year} | Bahasa: ${journal.language}", fontSize = 11.sp, color = LucyTextSecondary)

                Spacer(modifier = Modifier.height(10.dp))

                // Accreditation Card Section with Notice
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = LucyBackground),
                    border = BorderStroke(1.dp, LucyBorder)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = LucySkyBlue.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, LucySkyBlue)
                            ) {
                                Text(
                                    text = journal.credibilityIndex,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = LucySkyBlue,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Bot Dapat melakukan kesalahan.",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = LucyTextMuted
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Tap untuk mengubah akreditasi:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = LucyTextSecondary
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("SINTA 1", "SINTA 2", "SINTA 3", "SINTA 4", "SINTA 5", "SCOPUS Q1", "SCOPUS Q2").forEach { cred ->
                                val isSelected = journal.credibilityIndex.equals(cred, ignoreCase = true)
                                Surface(
                                    modifier = Modifier.clickable {
                                        onUpdateCredibility(journal, cred)
                                        Toast.makeText(context, "Akreditasi diubah menjadi $cred", Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isSelected) LucySkyBlue else LucySurface,
                                    border = BorderStroke(1.dp, if (isSelected) LucySkyBlue else LucyBorder)
                                ) {
                                    Text(
                                        text = cred,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else LucyTextSecondary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Abstrak:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = LucyTextPrimary
                )
                Text(
                    text = journal.summary.ifBlank { "Artikel ilmiah ini diambil dari indeksasi publikasi repositori akademik tersinkronisasi. Struktur sitasi telah terdaftar dengan DOI resmi." },
                    fontSize = 11.sp,
                    color = LucyTextSecondary,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(
                        onClick = {
                            openPublicationInBrowser(context, journal.doi.ifBlank { journal.title })
                            onDismiss()
                        },
                        modifier = Modifier.height(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlue)
                    ) {
                        Text("Buka Publikasi", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddJournalDialog(
    onDismiss: () -> Unit,
    onAdd: (title: String, author: String, doi: String, category: String, year: Int, credibilityIndex: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var doi by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Ekonomi, Bisnis & Manajemen") }
    var selectedCredibility by remember { mutableStateOf("SINTA 2") }
    var yearStr by remember { mutableStateOf("2024") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            shape = RoundedCornerShape(20.dp),
            color = LucySurface
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text("Tambah Draf Jurnal", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = LucyTextPrimary)

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul Jurnal / Artikel") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("Penulis") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = doi,
                    onValueChange = { doi = it },
                    label = { Text("DOI / No Identifikasi") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text("Bidang / Kategori Jurnal", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = LucyTextPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Ekonomi, Bisnis & Manajemen", "Sistem Informasi & Komputer", "Kedokteran & Kesehatan", "Psikologi & Sosial", "Teknik & Industri", "Hukum & Politik").forEach { cat ->
                        val isSelected = selectedCategory == cat
                        Surface(
                            modifier = Modifier.clickable { selectedCategory = cat },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) LucySkyBlue else LucyBackground,
                            border = BorderStroke(1.dp, if (isSelected) LucySkyBlue else LucyBorder)
                        ) {
                            Text(
                                text = cat,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else LucyTextSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text("Kredibilitas Jurnal", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = LucyTextPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("SINTA 1", "SINTA 2", "SINTA 3", "SINTA 4", "SINTA 5", "SINTA 6", "SCOPUS Q1", "SCOPUS Q2", "Di Bawah Standar").forEach { cred ->
                        val isSelected = selectedCredibility == cred
                        Surface(
                            modifier = Modifier.clickable { selectedCredibility = cred },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) LucySkyBlue else LucyBackground,
                            border = BorderStroke(1.dp, if (isSelected) LucySkyBlue else LucyBorder)
                        ) {
                            Text(
                                text = cred,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else LucyTextSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = yearStr,
                    onValueChange = { yearStr = it },
                    label = { Text("Tahun") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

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
                            if (title.isNotBlank()) {
                                onAdd(title, author.ifBlank { "Anonim" }, doi.ifBlank { "N/A" }, selectedCategory, yearStr.toIntOrNull() ?: 2024, selectedCredibility)
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlue)
                    ) {
                        Text("Simpan", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilterDialog(
    currentFilter: JournalFilter,
    onDismiss: () -> Unit,
    onApply: (Int?, String?, String?, String?) -> Unit
) {
    var selectedYear by remember { mutableStateOf(currentFilter.selectedYear) }
    var selectedCategory by remember { mutableStateOf(currentFilter.selectedCategory) }
    var selectedLanguage by remember { mutableStateOf(currentFilter.selectedLanguage) }
    var selectedCredibility by remember { mutableStateOf(currentFilter.selectedCredibility) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = LucySurface
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Tahun", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = LucyTextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(2021, 2022, 2023, 2024, 2025, 2026).forEach { year ->
                        val isSelected = selectedYear == year
                        FilterChipItem(
                            label = "$year",
                            isSelected = isSelected,
                            onClick = { selectedYear = if (isSelected) null else year }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Kredibilitas Jurnal", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = LucyTextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("SCOPUS Q1", "SCOPUS Q2", "SINTA 2", "SINTA 3", "SINTA 4", "Di Bawah Standar").forEach { cred ->
                        val isSelected = selectedCredibility == cred
                        FilterChipItem(
                            label = cred,
                            isSelected = isSelected,
                            onClick = { selectedCredibility = if (isSelected) null else cred }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Jurnal & Bidang", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = LucyTextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Ekonomi & Bisnis", "Sistem Informasi & Komputer", "Kedokteran & Kesehatan", "Psikologi & Sosial", "Teknik & Industri").forEach { cat ->
                        val isSelected = selectedCategory == cat
                        FilterChipItem(
                            label = cat,
                            isSelected = isSelected,
                            onClick = { selectedCategory = if (isSelected) null else cat }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Bahasa", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = LucyTextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Indonesia", "Inggris").forEach { lang ->
                        val isSelected = selectedLanguage == lang
                        FilterChipItem(
                            label = lang,
                            isSelected = isSelected,
                            onClick = { selectedLanguage = if (isSelected) null else lang }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Batal", color = LucyTextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onApply(selectedYear, selectedCategory, selectedLanguage, selectedCredibility) },
                        colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlue)
                    ) {
                        Text("Terapkan", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun FilterChipItem(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) LucySkyBlue else LucySurface,
        border = BorderStroke(1.dp, if (isSelected) LucySkyBlue else LucyTextPrimary)
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) Color.White else LucyTextPrimary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun PaginationRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(32.dp),
            shape = CircleShape,
            border = BorderStroke(1.dp, LucyBorder)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = null, tint = LucyTextSecondary, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        Surface(
            modifier = Modifier.size(32.dp),
            shape = CircleShape,
            color = LucyPrimary
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("1", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        listOf("2", "3", "4", "5", "...", "10").forEach { p ->
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
                modifier = Modifier.size(32.dp),
                shape = CircleShape,
                border = BorderStroke(1.dp, LucyBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(p, fontSize = 12.sp, color = LucyTextSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        Surface(
            modifier = Modifier.size(32.dp),
            shape = CircleShape,
            border = BorderStroke(1.dp, LucyBorder)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = LucyTextSecondary, modifier = Modifier.size(18.dp))
            }
        }
    }
}
