package com.example.lucyai.ui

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lucyai.ui.screens.HomeScreen
import com.example.lucyai.ui.screens.JournalListScreen
import com.example.lucyai.ui.screens.LoginScreen
import com.example.lucyai.ui.screens.ParaphraseScreen
import com.example.lucyai.ui.screens.ProfileScreen
import com.example.lucyai.ui.screens.RegisterScreen
import com.example.lucyai.ui.screens.TemplateWorkspaceScreen
import com.example.lucyai.ui.theme.LucyPrimary
import com.example.lucyai.ui.theme.LucyPrimaryLight
import com.example.lucyai.ui.theme.LucySurface
import com.example.lucyai.ui.theme.LucyTextPrimary
import com.example.lucyai.ui.theme.LucyTextSecondary

@Composable
fun LucyMainApp(
    viewModel: LucyViewModel
) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val currentSession by viewModel.currentSession.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val academicJournals by viewModel.academicJournals.collectAsState()
    val journalFilter by viewModel.journalFilter.collectAsState()
    val references by viewModel.references.collectAsState()
    val templates by viewModel.templates.collectAsState()
    val selectedTemplate by viewModel.selectedTemplate.collectAsState()
    val recentUpdates by viewModel.recentUpdates.collectAsState()
    val errorDetails by viewModel.errorDetails.collectAsState()
    val paraphraseInputText by viewModel.paraphraseInputText.collectAsState()
    val paraphraseResultText by viewModel.paraphraseResultText.collectAsState()
    val paperContent by viewModel.paperContent.collectAsState()
    val templateWorkspaceMode by viewModel.templateWorkspaceMode.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val perplexityApiKey by viewModel.perplexityApiKey.collectAsState()
    val showFilterDialog by viewModel.showFilterDialog.collectAsState()
    val showFormatDialog by viewModel.showFormatDialog.collectAsState()
    val showReferenceSheet by viewModel.showReferenceSheet.collectAsState()
    val showHasilPerbaikanScreen by viewModel.showHasilPerbaikanScreen.collectAsState()
    val showAddJournalDialog by viewModel.showAddJournalDialog.collectAsState()
    val showAddReferenceDialog by viewModel.showAddReferenceDialog.collectAsState()

    var isRegisterScreen by remember { mutableStateOf(false) }

    if (!isLoggedIn || currentSession == null) {
        if (isRegisterScreen) {
            RegisterScreen(
                onRegisterSuccess = { name, email -> viewModel.loginWithEmail(name, email) },
                onGoogleLogin = { viewModel.loginWithGoogle() },
                onPerplexityLogin = { viewModel.loginWithFacebook() },
                onNavigateToLogin = { isRegisterScreen = false }
            )
        } else {
            LoginScreen(
                onLoginSuccess = { name, email -> viewModel.loginWithEmail(name, email) },
                onGoogleLogin = { viewModel.loginWithGoogle() },
                onPerplexityLogin = { viewModel.loginWithFacebook() },
                onNavigateToRegister = { isRegisterScreen = true }
            )
        }
    } else {
        Scaffold(
            topBar = {
                LucyTopBar(
                    userName = currentSession?.name ?: "Pengguna",
                    onProfileClick = { viewModel.selectTab(4) }
                )
            },
            bottomBar = {
                LucyBottomNavigation(
                    selectedTab = selectedTab,
                    onTabSelected = { viewModel.selectTab(it) }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (selectedTab) {
                    0 -> HomeScreen(
                        journals = academicJournals,
                        recentUpdates = recentUpdates,
                        isSyncing = isSyncing,
                        onNavigateToJournalSearch = { query ->
                            viewModel.updateSearchKeyword(query)
                            viewModel.selectTab(1)
                        },
                        onSyncScholar = { query -> viewModel.syncGoogleScholar(query) },
                        onOpenAddJournal = {
                            viewModel.toggleAddJournalDialog(true)
                            viewModel.selectTab(1)
                        }
                    )
                    1 -> JournalListScreen(
                        journals = academicJournals,
                        currentFilter = journalFilter,
                        showFilterDialog = showFilterDialog,
                        showAddJournalDialog = showAddJournalDialog,
                        isSyncing = isSyncing,
                        onSearchQueryChange = { viewModel.updateSearchKeyword(it) },
                        onSyncScholar = { viewModel.syncGoogleScholar(it) },
                        onOpenFilterDialog = { viewModel.toggleFilterDialog(true) },
                        onCloseFilterDialog = { viewModel.toggleFilterDialog(false) },
                        onOpenAddJournalDialog = { viewModel.toggleAddJournalDialog(true) },
                        onCloseAddJournalDialog = { viewModel.toggleAddJournalDialog(false) },
                        onAddManualJournal = { title, author, doi, cat, yr, cred ->
                            viewModel.addManualJournal(title, author, doi, cat, yr, cred)
                        },
                        onDeleteJournal = { viewModel.deleteJournal(it) },
                        onUpdateJournalCredibility = { j, cred -> viewModel.updateJournalCredibility(j, cred) },
                        onApplyFilter = { yr, cat, lang, cred -> viewModel.applyFilter(yr, cat, lang, cred) }
                    )
                    2 -> ParaphraseScreen(
                        inputText = paraphraseInputText,
                        outputText = paraphraseResultText,
                        isSyncing = isSyncing,
                        onInputTextChange = { viewModel.updateParaphraseInput(it) },
                        onExecuteParaphrase = { viewModel.executeParaphrase() }
                    )
                    3 -> TemplateWorkspaceScreen(
                        templates = templates,
                        selectedTemplate = selectedTemplate,
                        references = references,
                        errorDetails = errorDetails,
                        paperContent = paperContent,
                        workspaceMode = templateWorkspaceMode,
                        isSyncing = isSyncing,
                        onWorkspaceModeChange = { viewModel.setTemplateWorkspaceMode(it) },
                        onPaperContentChange = { viewModel.updatePaperContent(it) },
                        onPerbaikiJurnalAI = { viewModel.fixJournalWithAI() },
                        showFormatDialog = showFormatDialog,
                        showReferenceSheet = showReferenceSheet,
                        showHasilPerbaikanScreen = showHasilPerbaikanScreen,
                        showAddReferenceDialog = showAddReferenceDialog,
                        onOpenFormatDialog = { viewModel.toggleFormatDialog(true) },
                        onCloseFormatDialog = { viewModel.toggleFormatDialog(false) },
                        onOpenReferenceSheet = { viewModel.toggleReferenceSheet(true) },
                        onCloseReferenceSheet = { viewModel.toggleReferenceSheet(false) },
                        onOpenAddReferenceDialog = { viewModel.toggleAddReferenceDialog(true) },
                        onCloseAddReferenceDialog = { viewModel.toggleAddReferenceDialog(false) },
                        onAddReference = { t, a, y, c -> viewModel.addManualReference(t, a, y, c) },
                        onAddReferenceByDoi = { doi -> viewModel.addReferenceByDoi(doi) },
                        onDeleteReference = { ref -> viewModel.deleteReference(ref) },
                        onImportBibTeX = { viewModel.importBibTeX(it) },
                        onSelectTemplate = { viewModel.selectTemplateAndReformat(it) },
                        onToggleHasilPerbaikan = { viewModel.toggleHasilPerbaikanScreen(it) }
                    )
                    4 -> ProfileScreen(
                        userSession = currentSession!!,
                        onSaveData = { nm, date, maj, uni, email -> viewModel.updateProfile(nm, date, maj, uni, email) },
                        onLogout = { viewModel.logout() }
                    )
                }
            }
        }
    }
}

@Composable
fun LucyTopBar(
    userName: String = "Lucy",
    onProfileClick: () -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = LucySurface,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(LucyPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = "Lucy Logo",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Lucy AI",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = LucyTextPrimary
                    )
                    Text(
                        text = "Asisten Akademik & Jurnal",
                        fontSize = 12.sp,
                        color = LucyTextSecondary
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { }) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notification",
                        tint = LucyTextPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(LucyPrimaryLight)
                        .clickable { onProfileClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = "Profile",
                        tint = LucyPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val tabIndex: Int
)

val bottomNavItems = listOf(
    BottomNavItem("Beranda", Icons.Filled.GridView, 0),
    BottomNavItem("Jurnal", Icons.Filled.Book, 1),
    BottomNavItem("Parafrase", Icons.Filled.Spellcheck, 2),
    BottomNavItem("Template", Icons.Filled.EditNote, 3),
    BottomNavItem("Profile", Icons.Filled.Person, 4)
)

@Composable
fun LucyBottomNavigation(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    Surface(
        color = LucySurface,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            bottomNavItems.forEach { item ->
                val isSelected = selectedTab == item.tabIndex
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) LucyPrimaryLight else Color.Transparent)
                        .clickable { onTabSelected(item.tabIndex) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (isSelected) LucyPrimary else LucyTextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) LucyPrimary else LucyTextSecondary
                    )
                }
            }
        }
    }
}
