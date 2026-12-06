package com.example.lucyai.ui.screens

import android.widget.Toast
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.lucyai.data.ErrorDetailModel
import com.example.lucyai.data.ReferenceItem
import com.example.lucyai.data.TemplateItem
import com.example.lucyai.ui.theme.LucyBackground
import com.example.lucyai.ui.theme.LucyBorder
import com.example.lucyai.ui.theme.LucyError
import com.example.lucyai.ui.theme.LucyPrimary
import com.example.lucyai.ui.theme.LucyPrimaryLight
import com.example.lucyai.ui.theme.LucySkyBlue
import com.example.lucyai.ui.theme.LucySkyBlueLight
import com.example.lucyai.ui.theme.LucySuccess
import com.example.lucyai.ui.theme.LucySurface
import com.example.lucyai.ui.theme.LucyTextMuted
import com.example.lucyai.ui.theme.LucyTextPrimary
import com.example.lucyai.ui.theme.LucyTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateWorkspaceScreen(
    templates: List<TemplateItem>,
    selectedTemplate: TemplateItem?,
    references: List<ReferenceItem>,
    errorDetails: List<ErrorDetailModel>,
    paperContent: String,
    workspaceMode: Int,
    isSyncing: Boolean = false,
    onWorkspaceModeChange: (Int) -> Unit,
    onPaperContentChange: (String) -> Unit,
    onPerbaikiJurnalAI: () -> Unit = {},
    showFormatDialog: Boolean,
    showReferenceSheet: Boolean,
    showHasilPerbaikanScreen: Boolean,
    showAddReferenceDialog: Boolean,
    onOpenFormatDialog: () -> Unit,
    onCloseFormatDialog: () -> Unit,
    onOpenReferenceSheet: () -> Unit,
    onCloseReferenceSheet: () -> Unit,
    onOpenAddReferenceDialog: () -> Unit,
    onCloseAddReferenceDialog: () -> Unit,
    onAddReference: (title: String, author: String, year: Int, isCited: Boolean) -> Unit,
    onAddReferenceByDoi: (String) -> Unit,
    onDeleteReference: (ReferenceItem) -> Unit = {},
    onImportBibTeX: (String) -> Unit,
    onSelectTemplate: (TemplateItem) -> Unit,
    onToggleHasilPerbaikan: (Boolean) -> Unit
) {
    var showImportBibTeXDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LucyBackground)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
            .imePadding()
    ) {
        if (showHasilPerbaikanScreen || workspaceMode == 2) {
            // Screen 5: Hasil Perbaikan & Detail Kesalahan (Image 4)
            HasilPerbaikanContent(
                paperContent = paperContent,
                errorDetails = errorDetails,
                onBack = { onToggleHasilPerbaikan(false); onWorkspaceModeChange(1) }
            )
        } else {
            // Header
            Text(
                text = if (workspaceMode == 0) "Template Jurnal" else "Alat Bantu Jurnal",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = LucyTextPrimary,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (workspaceMode == 0) {
                // Template Catalog Grid (Image 6)
                TemplateCatalogGrid(
                    templates = templates,
                    onTemplateClick = { template ->
                        onSelectTemplate(template)
                        onWorkspaceModeChange(1)
                    }
                )
            } else {
                // Workspace Alat Bantu Jurnal (Image 5)
                AlatBantuJurnalWorkspace(
                    selectedTemplate = selectedTemplate,
                    editableContent = paperContent,
                    referencesCount = references.size,
                    onContentChange = onPaperContentChange,
                    onPerbaikiJurnalClick = { onPerbaikiJurnalAI() },
                    onUbahTemplateClick = { onWorkspaceModeChange(0) },
                    onCariReferensiClick = onOpenReferenceSheet,
                    onTambahReferensiClick = onOpenAddReferenceDialog
                )
            }
        }
    }

    // Modal Dialog 1: Pilih Format Jurnal (Image 3)
    if (showFormatDialog) {
        SelectTemplateDialog(
            templates = templates,
            selectedTemplate = selectedTemplate,
            onDismiss = onCloseFormatDialog,
            onSelect = { template ->
                onSelectTemplate(template)
                onWorkspaceModeChange(1)
            }
        )
    }

    // Modal Sheet 2: Daftar Referensi (Image 3)
    if (showReferenceSheet) {
        ModalBottomSheet(onDismissRequest = onCloseReferenceSheet) {
            DaftarReferensiContent(
                references = references,
                onOpenAddDialog = onOpenAddReferenceDialog,
                onOpenBibTeXDialog = { showImportBibTeXDialog = true },
                onDeleteReference = onDeleteReference,
                onDismiss = onCloseReferenceSheet
            )
        }
    }

    // Add Reference Dialog
    if (showAddReferenceDialog) {
        AddReferenceDialog(
            onDismiss = onCloseAddReferenceDialog,
            onAdd = onAddReference,
            onAddByDoi = onAddReferenceByDoi
        )
    }

    // Import BibTeX Dialog
    if (showImportBibTeXDialog) {
        ImportBibTeXDialog(
            onDismiss = { showImportBibTeXDialog = false },
            onImport = { bib ->
                onImportBibTeX(bib)
                showImportBibTeXDialog = false
            }
        )
    }

    // Component 1 AI Loading Dialog
    if (isSyncing) {
        Component1AiLoadingDialog()
    }
}

@Composable
fun Component1AiLoadingDialog() {
    val infiniteTransition = rememberInfiniteTransition(label = "AiLoading")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Rotation"
    )

    androidx.compose.ui.window.Dialog(onDismissRequest = { }) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.85f),
            shape = RoundedCornerShape(24.dp),
            color = LucySurface,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = LucySkyBlue,
                        modifier = Modifier
                            .size(54.dp)
                            .graphicsLayer { rotationZ = rotation }
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Menganalisis & Memperbaiki Jurnal...",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = LucyTextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "AI sedang mengoptimalkan struktur, koherensi, dan nada akademik naskah Anda.",
                    fontSize = 12.sp,
                    color = LucyTextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun TemplateCatalogGrid(
    templates: List<TemplateItem>,
    onTemplateClick: (TemplateItem) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        templates.chunked(2).forEach { rowTemplates ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                rowTemplates.forEach { template ->
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(200.dp)
                            .clickable { onTemplateClick(template) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = LucySurface),
                        border = BorderStroke(1.dp, LucyBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(LucyBackground),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Description,
                                    contentDescription = null,
                                    tint = LucyTextMuted,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                            Text(
                                text = template.name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = LucyTextPrimary,
                                maxLines = 2,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AlatBantuJurnalWorkspace(
    selectedTemplate: TemplateItem?,
    editableContent: String,
    referencesCount: Int,
    onContentChange: (String) -> Unit,
    onPerbaikiJurnalClick: () -> Unit,
    onUbahTemplateClick: () -> Unit,
    onCariReferensiClick: () -> Unit,
    onTambahReferensiClick: () -> Unit
) {
    var isFolded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = LucySurface),
        border = BorderStroke(1.dp, LucyBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isFolded = !isFolded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ALAT BANTU JURNAL & AI ACTIONS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = LucyPrimary
                )
                Icon(
                    imageVector = if (isFolded) Icons.Filled.KeyboardArrowDown else Icons.Filled.KeyboardArrowUp,
                    contentDescription = "Lipat Alat Bantu",
                    tint = LucyPrimary
                )
            }

            if (!isFolded) {
                Spacer(modifier = Modifier.height(12.dp))

                // Button 1: Perbaiki Jurnal
                Button(
                    onClick = onPerbaikiJurnalClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlue)
                ) {
                    Text(
                        text = "Perbaiki Jurnal",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = "Menganalisis struktur, koherensi, dan nada akademik secara otomatis.",
                    fontSize = 12.sp,
                    color = LucyTextSecondary,
                    modifier = Modifier.padding(top = 6.dp, bottom = 12.dp)
                )

                // Button 2: Ubah Template
                Button(
                    onClick = onUbahTemplateClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlueLight)
                ) {
                    Text(
                        text = "Ubah Template (${selectedTemplate?.styleName ?: "APA STYLE"})",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = LucySkyBlue,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Button Row: Lihat Referensi | Tambah Referensi
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onCariReferensiClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlue)
                    ) {
                        Text(
                            text = "Lihat Referensi ($referencesCount)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = onTambahReferensiClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlue)
                    ) {
                        Text(
                            text = "+ Referensi",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Button 4: Unduh Hasil Penulisan Jurnal Format Word (.doc)
                val context = LocalContext.current
                Button(
                    onClick = {
                        try {
                            val title = selectedTemplate?.styleName ?: "Jurnal_Lucy_AI"
                            val file = com.example.lucyai.util.WordExporter.exportToWordFile(context, title, editableContent)
                            Toast.makeText(context, "Dokumen Word (.doc) berhasil diunduh: ${file.name}", Toast.LENGTH_LONG).show()
                        } catch (e: Exception) {
                            Toast.makeText(context, "Gagal mengunduh dokumen Word", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlueLight)
                ) {
                    Icon(Icons.Filled.FileUpload, contentDescription = null, tint = LucySkyBlue, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Unduh Word (.doc)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = LucySkyBlue,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // Real Editable Word-Style Canvas Container (Image 5)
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
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    modifier = Modifier.clickable { onPerbaikiJurnalClick() },
                    shape = RoundedCornerShape(20.dp),
                    color = LucySkyBlueLight,
                    border = BorderStroke(1.dp, LucySkyBlue.copy(alpha = 0.5f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = LucySkyBlue, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Fix", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LucySkyBlue)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Editable Document Text Field
            OutlinedTextField(
                value = editableContent,
                onValueChange = onContentChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LucySkyBlue,
                    unfocusedBorderColor = LucyBorder,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )
        }
    }
}

@Composable
fun HasilPerbaikanContent(
    paperContent: String,
    errorDetails: List<ErrorDetailModel>,
    onBack: () -> Unit
) {
    Column {
        Text(
            text = "Hasil Perbaikan AI Gemini",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = LucyTextPrimary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Revised Paper Card (Image 4)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = LucySurface),
            border = BorderStroke(1.dp, LucyBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "HASIL PERBAIKAN STRUKTUR & TATA BAHASA AKADEMIK",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = LucyPrimary,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                Text(
                    text = paperContent,
                    fontSize = 13.sp,
                    color = LucyTextPrimary,
                    lineHeight = 20.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Section: Detail Kesalahan (Image 4)
        Text(
            text = "Detail Kesalahan",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = LucyTextPrimary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = LucySurface),
            border = BorderStroke(1.dp, LucyBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (errorDetails.isNotEmpty()) {
                    errorDetails.forEach { err ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Close, contentDescription = null, tint = LucyError, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = err.description, fontSize = 13.sp, color = LucyTextPrimary)
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = LucySuccess, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Tidak ada kesalahan kritis ditemukan.", fontSize = 13.sp, color = LucyTextPrimary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlue)
        ) {
            Text("Kembali ke Workspace", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DaftarReferensiContent(
    references: List<ReferenceItem>,
    onOpenAddDialog: () -> Unit,
    onOpenBibTeXDialog: () -> Unit,
    onDeleteReference: (ReferenceItem) -> Unit = {},
    onDismiss: () -> Unit
) {
    var searchRef by remember { mutableStateOf("") }

    val filteredRefs = references.filter {
        searchRef.isEmpty() || it.title.contains(searchRef, ignoreCase = true) || it.author.contains(searchRef, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("DAFTAR REFERENSI", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = LucyTextPrimary)

            IconButton(onClick = onOpenAddDialog) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = LucyPrimary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = searchRef,
            onValueChange = { searchRef = it },
            placeholder = { Text("Cari referensi...", fontSize = 13.sp, color = LucyTextMuted) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = LucyTextMuted) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = LucySkyBlue,
                unfocusedBorderColor = LucyBorder
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            filteredRefs.forEach { ref ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = LucySurface),
                    border = BorderStroke(1.dp, LucyBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = ref.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = LucyPrimary,
                                modifier = Modifier.weight(1f)
                            )

                            IconButton(onClick = { onDeleteReference(ref) }) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "Hapus Referensi",
                                    tint = LucyError,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Author: ${ref.author}", fontSize = 12.sp, color = LucyTextSecondary)

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (ref.credibilityIndex.contains("Di Bawah Standar", ignoreCase = true)) LucyError.copy(alpha = 0.15f) else LucySkyBlue.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, if (ref.credibilityIndex.contains("Di Bawah Standar", ignoreCase = true)) LucyError else LucySkyBlue)
                            ) {
                                Text(
                                    text = ref.credibilityIndex,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (ref.credibilityIndex.contains("Di Bawah Standar", ignoreCase = true)) LucyError else LucySkyBlue,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }

                            if (ref.isCited) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = LucySkyBlue
                                ) {
                                    Text("CITED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = LucyBackground
                            ) {
                                Text("${ref.year}", fontSize = 10.sp, color = LucyTextSecondary, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clickable { onOpenBibTeXDialog() },
            shape = RoundedCornerShape(12.dp),
            color = LucyBackground,
            border = BorderStroke(1.dp, LucyTextMuted)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Filled.FileUpload, contentDescription = null, tint = LucyTextSecondary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Import BibTeX", fontSize = 14.sp, color = LucyTextSecondary, fontWeight = FontWeight.Medium)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddReferenceDialog(
    onDismiss: () -> Unit,
    onAdd: (title: String, author: String, year: Int, isCited: Boolean) -> Unit,
    onAddByDoi: (doi: String) -> Unit = {}
) {
    val context = LocalContext.current

    var isDoiMode by remember { mutableStateOf(false) }
    var doiInput by remember { mutableStateOf("") }
    var selectedCredibility by remember { mutableStateOf("SINTA 2") }

    var uploadedFileName by remember { mutableStateOf<String?>(null) }
    var authorInput by remember { mutableStateOf("") }
    var yearInput by remember { mutableStateOf("") }
    var monthInput by remember { mutableStateOf("") }
    var dayInput by remember { mutableStateOf("") }
    var volumeInput by remember { mutableStateOf("") }
    var issueInput by remember { mutableStateOf("") }
    var journalTitleInput by remember { mutableStateOf("") }

    val filePickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            uploadedFileName = "Jurnal_Terunggah_${System.currentTimeMillis()}.pdf"
            Toast.makeText(context, "File jurnal berhasil terunggah!", Toast.LENGTH_SHORT).show()
        }
    }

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
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Title
                Text(
                    text = "TAMBAH REFERENSI",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = LucyTextPrimary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Tab Chooser: Gunakan DOI vs Input Manual
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { isDoiMode = true },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isDoiMode) LucySkyBlue else LucyBackground,
                        border = BorderStroke(1.dp, LucyBorder)
                    ) {
                        Text(
                            text = "Gunakan DOI",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDoiMode) Color.White else LucyTextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { isDoiMode = false },
                        shape = RoundedCornerShape(10.dp),
                        color = if (!isDoiMode) LucySkyBlue else LucyBackground,
                        border = BorderStroke(1.dp, LucyBorder)
                    ) {
                        Text(
                            text = "Input Manual",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (!isDoiMode) Color.White else LucyTextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }

                if (isDoiMode) {
                    // DOI Input Mode
                    OutlinedTextField(
                        value = doiInput,
                        onValueChange = { doiInput = it },
                        label = { Text("Nomor / Tautan DOI") },
                        placeholder = { Text("Misal: 10.1038/s41586-020-2649-2", fontSize = 11.sp, color = LucyTextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LucySkyBlue,
                            unfocusedBorderColor = LucyBorder
                        )
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (doiInput.isNotBlank()) {
                                onAddByDoi(doiInput)
                                Toast.makeText(context, "Memeriksa & menambahkan DOI...", Toast.LENGTH_SHORT).show()
                                onDismiss()
                            } else {
                                Toast.makeText(context, "Masukkan nomor DOI terlebih dahulu!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlue)
                    ) {
                        Text("Periksa DOI", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                } else {
                    // Manual Input Mode (Matching Target Screenshot)
                    // Top Box: Upload Jurnal Disini
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(84.dp)
                            .clickable {
                                filePickerLauncher.launch("application/pdf")
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = LucyBackground,
                        border = BorderStroke(1.dp, LucyBorder)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FileUpload,
                                contentDescription = null,
                                tint = LucyTextPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = uploadedFileName ?: "Upload Jurnal Disini",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (uploadedFileName != null) LucyPrimary else LucySkyBlue
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Input Field 1: Pengarang
                    OutlinedTextField(
                        value = authorInput,
                        onValueChange = { authorInput = it },
                        placeholder = { Text("Pengarang", fontSize = 13.sp, color = LucyTextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LucySkyBlue,
                            unfocusedBorderColor = LucyBorder
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Input Field 2: Tahun
                    OutlinedTextField(
                        value = yearInput,
                        onValueChange = { yearInput = it },
                        placeholder = { Text("Tahun", fontSize = 13.sp, color = LucyTextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LucySkyBlue,
                            unfocusedBorderColor = LucyBorder
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Input Field 3: Bulan
                    OutlinedTextField(
                        value = monthInput,
                        onValueChange = { monthInput = it },
                        placeholder = { Text("Bulan", fontSize = 13.sp, color = LucyTextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LucySkyBlue,
                            unfocusedBorderColor = LucyBorder
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Input Field 4: Hari
                    OutlinedTextField(
                        value = dayInput,
                        onValueChange = { dayInput = it },
                        placeholder = { Text("Hari", fontSize = 13.sp, color = LucyTextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LucySkyBlue,
                            unfocusedBorderColor = LucyBorder
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Input Field 5: Volume
                    OutlinedTextField(
                        value = volumeInput,
                        onValueChange = { volumeInput = it },
                        placeholder = { Text("Volume", fontSize = 13.sp, color = LucyTextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LucySkyBlue,
                            unfocusedBorderColor = LucyBorder
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Input Field 6: Issue
                    OutlinedTextField(
                        value = issueInput,
                        onValueChange = { issueInput = it },
                        placeholder = { Text("Issue", fontSize = 13.sp, color = LucyTextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LucySkyBlue,
                            unfocusedBorderColor = LucyBorder
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Input Field 7: Jurnal
                    OutlinedTextField(
                        value = journalTitleInput,
                        onValueChange = { journalTitleInput = it },
                        placeholder = { Text("Jurnal", fontSize = 13.sp, color = LucyTextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LucySkyBlue,
                            unfocusedBorderColor = LucyBorder
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Input Field 8: Kredibilitas Jurnal Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = LucyBackground),
                        border = BorderStroke(1.dp, LucyBorder)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Kredibilitas Jurnal",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = LucyTextPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("SINTA 1", "SINTA 2", "SINTA 3", "SINTA 5", "SCOPUS Q1", "SCOPUS Q2", "Di Bawah Standar").forEach { cred ->
                                    val isSelected = selectedCredibility == cred
                                    Surface(
                                        modifier = Modifier.clickable { selectedCredibility = cred },
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isSelected) LucySkyBlue else LucySurface,
                                        border = BorderStroke(1.dp, if (isSelected) LucySkyBlue else LucyBorder)
                                    ) {
                                        Text(
                                            text = cred,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else LucyTextSecondary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Bottom Action Button: OK
                    Button(
                        onClick = {
                            if (selectedCredibility == "Di Bawah Standar") {
                                Toast.makeText(context, "Gagal! Jurnal 'Di Bawah Standar' tidak dapat digunakan sebagai referensi akademik.", Toast.LENGTH_SHORT).show()
                            } else {
                                val isFileUploaded = uploadedFileName != null
                                if (!isFileUploaded && (authorInput.isBlank() || yearInput.isBlank() || monthInput.isBlank() || dayInput.isBlank() || volumeInput.isBlank() || issueInput.isBlank() || journalTitleInput.isBlank())) {
                                    Toast.makeText(context, "Wajib mengisi seluruh identitas jurnal jika tidak mengunggah file!", Toast.LENGTH_SHORT).show()
                                } else {
                                    val title = journalTitleInput.ifBlank { "Jurnal Terunggah: ${uploadedFileName ?: "Publikasi Akademik"}" }
                                    val author = authorInput.ifBlank { "Penulis Terdaftar" }
                                    val year = yearInput.toIntOrNull() ?: 2024
                                    onAdd(title, author, year, true)
                                    Toast.makeText(context, "Referensi ($selectedCredibility) berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                                    onDismiss()
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp),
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
fun ImportBibTeXDialog(
    onDismiss: () -> Unit,
    onImport: (String) -> Unit
) {
    var bibContent by remember { mutableStateOf("") }
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = LucySurface
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Import BibTeX", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = LucyTextPrimary)

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Tempelkan teks sitasi standar BibTeX di bawah ini:",
                    fontSize = 12.sp,
                    color = LucyTextSecondary
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = bibContent,
                    onValueChange = { bibContent = it },
                    placeholder = { Text("@article{...\n  title={...},\n  author={...},\n  year={2024}\n}", fontSize = 11.sp, color = LucyTextMuted) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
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
                            if (bibContent.isNotBlank()) {
                                onImport(bibContent)
                                Toast.makeText(context, "Menganalisis & mengimpor BibTeX...", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlue)
                    ) {
                        Text("Import", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun SelectTemplateDialog(
    templates: List<TemplateItem>,
    selectedTemplate: TemplateItem?,
    onDismiss: () -> Unit,
    onSelect: (TemplateItem) -> Unit
) {
    var tempSelected by remember { mutableStateOf(selectedTemplate ?: templates.firstOrNull()) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = LucySurface
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pilih Format Jurnal", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = LucyTextPrimary)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = null, tint = LucyTextSecondary)
                    }
                }

                Text(
                    text = "Tentukan kerangka penulisan berdasarkan standar akademik yang Anda butuhkan.",
                    fontSize = 12.sp,
                    color = LucyTextSecondary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    templates.chunked(3).forEach { rowList ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            rowList.forEach { item ->
                                val isSelected = tempSelected?.id == item.id
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(84.dp)
                                        .clickable { tempSelected = item },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) LucyPrimaryLight else LucySurface,
                                    border = BorderStroke(1.dp, if (isSelected) LucyPrimary else LucyBorder)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(Icons.Filled.Description, contentDescription = null, tint = if (isSelected) LucyPrimary else LucySkyBlue, modifier = Modifier.size(24.dp))
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(text = item.styleName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LucyTextPrimary, textAlign = TextAlign.Center)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, LucyBorder)
                    ) {
                        Text("BATAL", color = LucyTextPrimary)
                    }

                    Button(
                        onClick = { tempSelected?.let { onSelect(it) } },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LucySkyBlue)
                    ) {
                        Text("LANJUTKAN", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
