package com.example.lucyai.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lucyai.data.ErrorDetailModel
import com.example.lucyai.data.JournalEntry
import com.example.lucyai.data.JournalFilter
import com.example.lucyai.data.JournalRepository
import com.example.lucyai.data.JournalUpdate
import com.example.lucyai.data.ReferenceItem
import com.example.lucyai.data.TemplateItem
import com.example.lucyai.data.UserSession
import com.example.lucyai.security.AuthProvider
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID

class LucyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = JournalRepository(application.applicationContext)

    // Global exception handler to prevent any uncaught coroutine crash
    private val exceptionHandler = CoroutineExceptionHandler { _, _ ->
        // Uncaught exceptions silently handled safely
    }

    private val _isLoggedIn = MutableStateFlow(value = false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _currentSession = MutableStateFlow<UserSession?>(null)
    val currentSession: StateFlow<UserSession?> = _currentSession.asStateFlow()

    private val _selectedTab = MutableStateFlow(0) // 0: Beranda, 1: Jurnal, 2: Parafrase, 3: Template, 4: Profile
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _journalFilter = MutableStateFlow(JournalFilter())
    val journalFilter: StateFlow<JournalFilter> = _journalFilter.asStateFlow()

    private val _academicJournals = MutableStateFlow<List<JournalEntry>>(emptyList())
    val academicJournals: StateFlow<List<JournalEntry>> = _academicJournals.asStateFlow()

    private val _references = MutableStateFlow<List<ReferenceItem>>(emptyList())
    val references: StateFlow<List<ReferenceItem>> = _references.asStateFlow()

    private val defaultTemplates = listOf(
        TemplateItem("t1", "Contoh format style APA.word", "APA STYLE", ".word", true),
        TemplateItem("t2", "Contoh format style MLA.word", "MLA STYLE", ".word", false),
        TemplateItem("t3", "Contoh format style Chicago.word", "CHICAGO STYLE", ".word", false),
        TemplateItem("t4", "Contoh format style Harvard.pdf", "HARVARD STYLE", ".pdf", false),
        TemplateItem("t5", "Contoh format style IEEE.word", "IEEE STYLE", ".word", false),
        TemplateItem("t6", "Contoh format style Vancouver.pdf", "VANCOUVER STYLE", ".pdf", false)
    )

    private val _templates = MutableStateFlow(defaultTemplates)
    val templates: StateFlow<List<TemplateItem>> = _templates.asStateFlow()

    private val _selectedTemplate = MutableStateFlow(defaultTemplates.firstOrNull())
    val selectedTemplate: StateFlow<TemplateItem?> = _selectedTemplate.asStateFlow()

    private val _recentUpdates = MutableStateFlow<List<JournalUpdate>>(emptyList())
    val recentUpdates: StateFlow<List<JournalUpdate>> = _recentUpdates.asStateFlow()

    private val defaultErrorDetails = listOf(
        ErrorDetailModel("e1", "Terdapat Kesalahan Kata Di Latar Belakang", false),
        ErrorDetailModel("e2", "Penulisan Daftar Pustaka di Heading mengalami kesalahan", false)
    )

    private val _errorDetails = MutableStateFlow<List<ErrorDetailModel>>(defaultErrorDetails)
    val errorDetails: StateFlow<List<ErrorDetailModel>> = _errorDetails.asStateFlow()

    private val _paraphraseInputText = MutableStateFlow("")
    val paraphraseInputText: StateFlow<String> = _paraphraseInputText.asStateFlow()

    private val _paraphraseResultText = MutableStateFlow("")
    val paraphraseResultText: StateFlow<String> = _paraphraseResultText.asStateFlow()

    private val _paperContent = MutableStateFlow(
        "THIS IS YOUR TITLE: IT SHOULD BE DESCRIPTIVE BUT SUCCINCT\n\n" +
        "YOUR NAME\n" +
        "DEPARTMENT OF ABC, UNIVERSITY OF WISCONSIN - WHITEWATER\n" +
        "ABC 101: COURSE NAME\n" +
        "PROFESSOR (OR DR.) FIRSTNAME LASTNAME\n" +
        "DATE\n\n" +
        "THIS IS YOUR TITLE: IT SHOULD BE DESCRIPTIVE BUT SUCCINCT\n" +
        "THIS IS YOUR INTRODUCTION AND THESIS PARAGRAPH. THE INTRODUCTION SHOULD BE ABOUT FIVE OR SIX SENTENCES AND PROVIDE SOME BACKGROUND OR CONTEXT FOR YOUR TOPIC. LIMIT THE USE OF 'I' AND 'YOU' IN ACADEMIC WRITING, THOUGH THEY ARE BOTH USED IN THIS DIRECTIONS / TEMPLATE DOCUMENT WHEN APPROPRIATE.\n\n" +
        "LITERATURE REVIEW OR BACKGROUND\n" +
        "SUMMARIZE AND QUOTE THE IMPORTANT RESEARCH ON THIS TOPIC THAT HAS GONE BEFORE YOU DEFINE SUBJECT-SPECIFIC VOCABULARY OR RELATED THEORY. USUALLY, YOU WANT TO LOOK AT BOOKS FOR BACKGROUND.\n\n" +
        "HEADING\n" +
        "LET'S TALK ABOUT IN-TEXT CITATION. ANYTIME YOU SUMMARIZE WHAT SOMEONE ELSE HAS SAID, YOU MUST ALWAYS INCLUDE THE AUTHOR'S LAST NAME AND YEAR EITHER IN THE TEXT NARRATION OR IN PARENTHESES AT THE END.\n\n" +
        "THE PURPOSE OF IN-TEXT CITATIONS IS SO YOUR READER CAN FIND THE CORRECT SOURCE IN YOUR REFERENCES."
    )
    val paperContent: StateFlow<String> = _paperContent.asStateFlow()

    private val _templateWorkspaceMode = MutableStateFlow(0) // 0: Catalog, 1: Workspace, 2: Hasil Perbaikan
    val templateWorkspaceMode: StateFlow<Int> = _templateWorkspaceMode.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _perplexityApiKey = MutableStateFlow("")
    val perplexityApiKey: StateFlow<String> = _perplexityApiKey.asStateFlow()

    // Dialog & Modal States
    private val _showFilterDialog = MutableStateFlow(false)
    val showFilterDialog: StateFlow<Boolean> = _showFilterDialog.asStateFlow()

    private val _showFormatDialog = MutableStateFlow(false)
    val showFormatDialog: StateFlow<Boolean> = _showFormatDialog.asStateFlow()

    private val _showReferenceSheet = MutableStateFlow(false)
    val showReferenceSheet: StateFlow<Boolean> = _showReferenceSheet.asStateFlow()

    private val _showHasilPerbaikanScreen = MutableStateFlow(false)
    val showHasilPerbaikanScreen: StateFlow<Boolean> = _showHasilPerbaikanScreen.asStateFlow()

    private val _showAddJournalDialog = MutableStateFlow(false)
    val showAddJournalDialog: StateFlow<Boolean> = _showAddJournalDialog.asStateFlow()

    private val _showAddReferenceDialog = MutableStateFlow(false)
    val showAddReferenceDialog: StateFlow<Boolean> = _showAddReferenceDialog.asStateFlow()

    private val prefs = application.getSharedPreferences("lucy_paper_prefs", android.content.Context.MODE_PRIVATE)

    init {
        val savedPaper = prefs.getString("saved_paper_content", null)
        if (!savedPaper.isNullOrBlank()) {
            _paperContent.value = savedPaper
        }
        val savedStyle = prefs.getString("saved_template_style", null)
        if (!savedStyle.isNullOrBlank()) {
            defaultTemplates.find { it.styleName.equals(savedStyle, ignoreCase = true) }?.let {
                _selectedTemplate.value = it
            }
        }

        viewModelScope.launch(exceptionHandler) {
            repository.initializeDefaultDataIfNeeded()
        }
        viewModelScope.launch(exceptionHandler) {
            repository.getUserProfileFlow()?.collectLatest { session ->
                if (session != null && session.email.isNotBlank()) {
                    _currentSession.value = session
                    _isLoggedIn.value = true

                    launch {
                        repository.getJournalsFlow(session.email)?.collectLatest { list ->
                            _academicJournals.value = list
                        }
                    }
                    launch {
                        repository.getReferencesFlow(session.email)?.collectLatest { list ->
                            _references.value = list
                        }
                    }
                }
            }
        }
        viewModelScope.launch(exceptionHandler) {
            repository.getRecentUpdatesFlow()?.collectLatest { list ->
                if (list.isNotEmpty()) {
                    _recentUpdates.value = list
                }
            }
        }
    }

    fun selectTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }

    fun loginWithGoogle(name: String = "Shania Putri A.", email: String = "shaniaputriia@gmail.com") {
        viewModelScope.launch(exceptionHandler) {
            val session = UserSession(
                name = name,
                email = email,
                placeBirthdayDate = "Jakarta, January 20th",
                major = "Informatics Engineering",
                university = "Universitas Sriwijaya",
                authProvider = AuthProvider.GOOGLE
            )
            _currentSession.value = session
            _isLoggedIn.value = true
            repository.saveUserProfile(session)
        }
    }

    fun loginWithFacebook(name: String = "Shania Putri A. (Facebook)", email: String = "shania.fb@facebook.com") {
        viewModelScope.launch(exceptionHandler) {
            val session = UserSession(
                name = name,
                email = email,
                placeBirthdayDate = "Jakarta, January 20th",
                major = "Informatics Engineering",
                university = "Universitas Sriwijaya",
                authProvider = AuthProvider.FACEBOOK
            )
            _currentSession.value = session
            _isLoggedIn.value = true
            repository.saveUserProfile(session)
        }
    }

    fun loginWithEmail(name: String, email: String) {
        viewModelScope.launch(exceptionHandler) {
            val session = UserSession(
                name = name.ifBlank { "Shania Putri A." },
                email = email.ifBlank { "shaniaputriia@gmail.com" },
                placeBirthdayDate = "Jakarta, January 20th",
                major = "Informatics Engineering",
                university = "Universitas Sriwijaya",
                authProvider = AuthProvider.EMAIL
            )
            _currentSession.value = session
            _isLoggedIn.value = true
            repository.saveUserProfile(session)
        }
    }

    fun logout() {
        viewModelScope.launch(exceptionHandler) {
            repository.clearUserProfile()
            _currentSession.value = null
            _isLoggedIn.value = false
            _selectedTab.value = 0
        }
    }

    fun updateProfile(
        name: String,
        placeBirthdayDate: String,
        major: String,
        university: String,
        email: String
    ) {
       viewModelScope.launch(exceptionHandler) {
        val current = _currentSession.value ?: UserSession(
            id = 1,
            name = name,
            placeBirthdayDate = placeBirthdayDate,
            major = major,
            university = university,
            email = email
        )
        val updatedSession = current.copy(
            name = name,
            placeBirthdayDate = placeBirthdayDate,
            major = major,
            university = university,
            email = email
        )
        _currentSession.value = updatedSession
        repository.saveUserSession(updatedSession)
        }
    }

    fun syncGoogleScholar(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch(exceptionHandler) {
            _isSyncing.value = true
            val userEmail = _currentSession.value?.email ?: "shaniaputriia@gmail.com"
            val results = repository.syncOpenAlexScholar(query, userEmail)
            if (results.isNotEmpty()) {
                _academicJournals.value = (results + _academicJournals.value).distinctBy { it.id }
                repository.addJournalUpdate(
                    title = "Sinkronisasi OpenAlex Scholar",
                    description = "Ditemukan ${results.size} artikel ilmiah dari OpenAlex & Crossref untuk kata kunci \"$query\".",
                    badgeText = "OpenAlex API • Sukses"
                )
            }
            _isSyncing.value = false
        }
    }

    fun addManualJournal(title: String, author: String, doi: String, category: String, year: Int, credibilityIndex: String = "SINTA 2") {
        viewModelScope.launch(exceptionHandler) {
            val userEmail = _currentSession.value?.email ?: "shaniaputriia@gmail.com"
            val evalCat = repository.evaluateCategory(title, category)
            val evalCred = repository.evaluateCredibility(title, doi, evalCat, credibilityIndex)
            val newJournal = JournalEntry(
                id = UUID.randomUUID().toString(),
                title = title,
                author = author,
                doi = doi,
                category = evalCat,
                year = year,
                isUserDraft = true,
                statusText = "DRAF",
                updateTime = "Baru Saja",
                credibilityIndex = evalCred
            )
            repository.addJournal(newJournal, userEmail)
            _academicJournals.value = (listOf(newJournal) + _academicJournals.value).distinctBy { it.id }
            repository.addJournalUpdate(
                title = "Jurnal Baru Ditambahkan",
                description = "\"$title\" ($evalCat, $evalCred) telah ditambahkan ke database repositori Anda.",
                badgeText = "Draf • Baru"
            )
            _showAddJournalDialog.value = false
        }
    }

    fun deleteJournal(journal: JournalEntry) {
        viewModelScope.launch(exceptionHandler) {
            repository.deleteJournal(journal)
        }
    }

    fun deleteReference(reference: ReferenceItem) {
        viewModelScope.launch(exceptionHandler) {
            val userEmail = _currentSession.value?.email ?: "shaniaputriia@gmail.com"
            repository.deleteReference(reference, userEmail)

            val remaining = _references.value.filter { it.id != reference.id }
            _references.value = remaining
            updateBibliographyWithList(remaining)
        }
    }

    fun addManualReference(title: String, author: String, year: Int, isCited: Boolean, credibilityIndex: String = "SINTA 2"): Boolean {
        if (credibilityIndex.contains("Di Bawah Standar", ignoreCase = true) || credibilityIndex.contains("Unindexed", ignoreCase = true)) {
            return false // Rejects under-standard journals
        }

        viewModelScope.launch(exceptionHandler) {
            val userEmail = _currentSession.value?.email ?: "shaniaputriia@gmail.com"
            val success = repository.addReference(title, author, year, isCited, userEmail, credibilityIndex)
            if (success) {
                updateBibliographyInPaper()
            }
            _showAddReferenceDialog.value = false
        }
        return true
    }

    fun addReferenceByDoi(doi: String) {
        if (doi.isBlank()) return
        viewModelScope.launch(exceptionHandler) {
            val userEmail = _currentSession.value?.email ?: "shaniaputriia@gmail.com"
            val success = repository.addReferenceByDoi(doi, userEmail)
            if (success) {
                updateBibliographyInPaper()
                repository.addJournalUpdate(
                    title = "Sitasi DOI Berhasil Ditambahkan",
                    description = "Metadata otomatis terverifikasi dari Crossref DOI: $doi",
                    badgeText = "DOI • Terverifikasi"
                )
            }
            _showAddReferenceDialog.value = false
        }
    }

    private fun updateBibliographyWithList(refs: List<ReferenceItem>) {
        val currentText = _paperContent.value
        val styleName = _selectedTemplate.value?.styleName ?: "APA STYLE"
        val cleanBase = currentText.substringBefore("\n\n=== ").trim()

        if (refs.isEmpty()) {
            _paperContent.value = cleanBase
            prefs.edit().putString("saved_paper_content", cleanBase).apply()
            return
        }

        val header = when (styleName.uppercase()) {
            "MLA STYLE" -> "KARYA DIKUTIP (WORKS CITED)"
            "CHICAGO STYLE" -> "BIBLIOGRAFI"
            else -> "DAFTAR PUSTAKA (REFERENCES)"
        }

        val refListFormatted = refs.mapIndexed { idx, ref ->
            when (styleName.uppercase()) {
                "IEEE STYLE", "VANCOUVER STYLE" -> "[${idx + 1}] ${ref.author}. \"${ref.title}.\" (${ref.year}). [${ref.credibilityIndex}]"
                "MLA STYLE" -> "${ref.author}. \"${ref.title}.\" (${ref.year}). [${ref.credibilityIndex}]"
                else -> "${ref.author} (${ref.year}). ${ref.title}. [${ref.credibilityIndex}]"
            }
        }.joinToString("\n")

        val newFullPaper = "$cleanBase\n\n=== $header ===\n$refListFormatted"
        _paperContent.value = newFullPaper
        prefs.edit().putString("saved_paper_content", newFullPaper).apply()
    }

    private fun updateBibliographyInPaper() {
        updateBibliographyWithList(_references.value)
    }

    fun selectTemplateAndReformat(template: TemplateItem) {
        _selectedTemplate.value = template
        _showFormatDialog.value = false
        _templateWorkspaceMode.value = 1
        prefs.edit().putString("saved_template_style", template.styleName).apply()

        viewModelScope.launch(exceptionHandler) {
            _isSyncing.value = true
            val formatted = repository.reformatJournalTemplateWithGemini(_paperContent.value, template.styleName)
            _paperContent.value = formatted
            prefs.edit().putString("saved_paper_content", formatted).apply()
            _isSyncing.value = false
        }
    }

    fun setTemplateWorkspaceMode(mode: Int) {
        _templateWorkspaceMode.value = mode
    }

    fun importBibTeX(bibText: String) {
        viewModelScope.launch(exceptionHandler) {
            val userEmail = _currentSession.value?.email ?: "shaniaputriia@gmail.com"
            val count = repository.parseAndImportBibTeX(bibText, userEmail)
            if (count > 0) {
                repository.addJournalUpdate(
                    title = "Impor BibTeX Berhasil",
                    description = "Sebanyak $count referensi telah diimpor ke daftar sitasi.",
                    badgeText = "BibTeX • $count Referensi"
                )
            }
        }
    }

    fun updateSearchKeyword(query: String) {
        _journalFilter.value = _journalFilter.value.copy(keyword = query)
    }

    fun applyFilter(year: Int?, category: String?, language: String?, credibility: String? = null) {
        _journalFilter.value = _journalFilter.value.copy(
            selectedYear = year,
            selectedCategory = category,
            selectedLanguage = language,
            selectedCredibility = credibility
        )
        _showFilterDialog.value = false
    }

    fun updatePerplexityApiKey(key: String) {
        _perplexityApiKey.value = key
    }

    fun toggleFilterDialog(show: Boolean) {
        _showFilterDialog.value = show
    }

    fun toggleFormatDialog(show: Boolean) {
        _showFormatDialog.value = show
    }

    fun toggleReferenceSheet(show: Boolean) {
        _showReferenceSheet.value = show
    }

    fun toggleHasilPerbaikanScreen(show: Boolean) {
        _showHasilPerbaikanScreen.value = show
    }

    fun toggleAddJournalDialog(show: Boolean) {
        _showAddJournalDialog.value = show
    }

    fun toggleAddReferenceDialog(show: Boolean) {
        _showAddReferenceDialog.value = show
    }

    fun selectTemplate(template: TemplateItem) {
        _selectedTemplate.value = template
        _showFormatDialog.value = false
    }

    fun updateParaphraseInput(text: String) {
        if (text.length <= 5000) {
            _paraphraseInputText.value = text
        }
    }

    fun updatePaperContent(text: String) {
        _paperContent.value = text
        prefs.edit().putString("saved_paper_content", text).apply()
    }

    fun executeParaphrase() {
        viewModelScope.launch(exceptionHandler) {
            _isSyncing.value = true
            val academicContext = _currentSession.value?.major.orEmpty()
            val result = repository.paraphraseWithGemini(
                inputText = _paraphraseInputText.value,
                apiKey = _perplexityApiKey.value,
                academicContext = academicContext
            )
            //val result = repository.paraphraseWithGemini(_paraphraseInputText.value, _perplexityApiKey.value)
            _paraphraseResultText.value = result
            _isSyncing.value = false
            
        }
    }

    fun fixJournalWithAI() {
        viewModelScope.launch(exceptionHandler) {
            _isSyncing.value = true
            val academicContext = _currentSession.value?.major.orEmpty()
            val fixedText = repository.fixJournalWithGemini(_paperContent.value)
            val errors = repository.analyzeErrorsWithGemini(_paperContent.value)
            _paperContent.value = fixedText
            if (errors.isNotEmpty()) {
                _errorDetails.value = errors
            }
            _showHasilPerbaikanScreen.value = true
            _isSyncing.value = false
        }
    }
}
