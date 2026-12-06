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

    private val _selectedTemplate = MutableStateFlow<TemplateItem?>(null)
    val selectedTemplate: StateFlow<TemplateItem?> = _selectedTemplate.asStateFlow()

    private val _recentUpdates = MutableStateFlow<List<JournalUpdate>>(emptyList())
    val recentUpdates: StateFlow<List<JournalUpdate>> = _recentUpdates.asStateFlow()

    private val _errorDetails = MutableStateFlow<List<ErrorDetailModel>>(emptyList())
    val errorDetails: StateFlow<List<ErrorDetailModel>> = _errorDetails.asStateFlow()

    private val _paraphraseInputText = MutableStateFlow("")
    val paraphraseInputText: StateFlow<String> = _paraphraseInputText.asStateFlow()

    private val _paraphraseResultText = MutableStateFlow("")
    val paraphraseResultText: StateFlow<String> = _paraphraseResultText.asStateFlow()

    private val _paperContent = MutableStateFlow("")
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

    fun loginWithGoogle(name: String = "Pengguna Google", email: String = "user.device@gmail.com") {
        viewModelScope.launch(exceptionHandler) {
            val existing = repository.getSavedUserProfile()
            val finalEmail = email.ifBlank { "user.device@gmail.com" }
            val session = if (existing != null && (existing.placeBirthdayDate.isNotBlank() || existing.major.isNotBlank() || existing.university.isNotBlank())) {
                existing.copy(
                    name = name.ifBlank { existing.name },
                    email = finalEmail,
                    authProvider = AuthProvider.GOOGLE
                )
            } else {
                UserSession(
                    name = name.ifBlank { "Pengguna Google" },
                    email = finalEmail,
                    placeBirthdayDate = existing?.placeBirthdayDate ?: "",
                    major = existing?.major ?: "",
                    university = existing?.university ?: "",
                    authProvider = AuthProvider.GOOGLE
                )
            }
            _currentSession.value = session
            _isLoggedIn.value = true
            repository.saveUserProfile(session)
        }
    }

    fun loginWithFacebook(name: String = "Pengguna Facebook", email: String = "user.fb@facebook.com") {
        viewModelScope.launch(exceptionHandler) {
            val existing = repository.getSavedUserProfile()
            val finalEmail = email.ifBlank { "user.fb@facebook.com" }
            val session = if (existing != null && (existing.placeBirthdayDate.isNotBlank() || existing.major.isNotBlank() || existing.university.isNotBlank())) {
                existing.copy(
                    name = name.ifBlank { existing.name },
                    email = finalEmail,
                    authProvider = AuthProvider.FACEBOOK
                )
            } else {
                UserSession(
                    name = name.ifBlank { "Pengguna Facebook" },
                    email = finalEmail,
                    placeBirthdayDate = existing?.placeBirthdayDate ?: "",
                    major = existing?.major ?: "",
                    university = existing?.university ?: "",
                    authProvider = AuthProvider.FACEBOOK
                )
            }
            _currentSession.value = session
            _isLoggedIn.value = true
            repository.saveUserProfile(session)
        }
    }

    fun loginWithEmail(name: String, email: String) {
        viewModelScope.launch(exceptionHandler) {
            val existing = repository.getSavedUserProfile()
            val finalEmail = email.ifBlank { "user@gmail.com" }
            val session = if (existing != null && (existing.placeBirthdayDate.isNotBlank() || existing.major.isNotBlank() || existing.university.isNotBlank())) {
                existing.copy(
                    name = name.ifBlank { existing.name },
                    email = finalEmail,
                    authProvider = AuthProvider.EMAIL
                )
            } else {
                UserSession(
                    name = name.ifBlank { "Pengguna" },
                    email = finalEmail,
                    placeBirthdayDate = existing?.placeBirthdayDate ?: "",
                    major = existing?.major ?: "",
                    university = existing?.university ?: "",
                    authProvider = AuthProvider.EMAIL
                )
            }
            _currentSession.value = session
            _isLoggedIn.value = true
            repository.saveUserProfile(session)
        }
    }

    fun logout() {
        viewModelScope.launch(exceptionHandler) {
            repository.clearUserProfile()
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
            val current = _currentSession.value ?: UserSession()
            val updated = current.copy(
                name = name.ifBlank { current.name },
                placeBirthdayDate = placeBirthdayDate,
                major = major,
                university = university,
                email = email
            )
            _currentSession.value = updated
            repository.saveUserProfile(updated)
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

    fun updateJournalCredibility(journal: JournalEntry, newCredibility: String) {
        viewModelScope.launch(exceptionHandler) {
            val updated = journal.copy(credibilityIndex = newCredibility)
            val list = _academicJournals.value.map { if (it.id == journal.id || it.title.equals(journal.title, ignoreCase = true)) updated else it }
            _academicJournals.value = list

            // SYNC MATCHING REFERENCE CREDIBILITY INSTANTLY
            val updatedRefs = _references.value.map { ref ->
                if (ref.title.equals(journal.title, ignoreCase = true) || ref.id == journal.id) {
                    ref.copy(credibilityIndex = newCredibility)
                } else {
                    ref
                }
            }
            _references.value = updatedRefs
            updateBibliographyWithList(updatedRefs)

            val userEmail = _currentSession.value?.email ?: "user@gmail.com"
            repository.addJournal(updated, userEmail)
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

    private fun findMatchingJournal(title: String, doi: String = ""): JournalEntry? {
        val cleanTitle = title.lowercase().replace(Regex("[^a-z0-9]"), "")
        val cleanDoi = doi.lowercase().removePrefix("https://doi.org/").removePrefix("http://doi.org/").removePrefix("doi:").replace(Regex("[^a-z0-9]"), "")

        return _academicJournals.value.find { journal ->
            val jTitle = journal.title.lowercase().replace(Regex("[^a-z0-9]"), "")
            val jDoi = journal.doi.lowercase().removePrefix("https://doi.org/").removePrefix("http://doi.org/").removePrefix("doi:").replace(Regex("[^a-z0-9]"), "")

            (cleanDoi.isNotBlank() && jDoi.isNotBlank() && (cleanDoi.contains(jDoi) || jDoi.contains(cleanDoi))) ||
            (cleanTitle.isNotBlank() && jTitle.isNotBlank() && (cleanTitle.contains(jTitle) || jTitle.contains(cleanTitle)))
        }
    }

    fun addManualReference(title: String, author: String, year: Int, isCited: Boolean, credibilityIndex: String = "SINTA 2"): Boolean {
        // Search if matching journal ALREADY exists in Journal Repository!
        val matchingJournal = findMatchingJournal(title)

        val finalCredibility = matchingJournal?.credibilityIndex ?: credibilityIndex
        val finalTitle = matchingJournal?.title ?: title
        val finalAuthor = matchingJournal?.author ?: author
        val finalYear = matchingJournal?.year ?: year

        if (finalCredibility.contains("Di Bawah Standar", ignoreCase = true) || finalCredibility.contains("Unindexed", ignoreCase = true)) {
            return false // Rejects under-standard journals
        }

        viewModelScope.launch(exceptionHandler) {
            val userEmail = _currentSession.value?.email ?: "user@gmail.com"
            val success = repository.addReference(finalTitle, finalAuthor, finalYear, isCited, userEmail, finalCredibility)
            if (success) {
                if (matchingJournal == null) {
                    val evalCat = repository.evaluateCategory(finalTitle, "Sains & Teknologi")
                    val newJournal = JournalEntry(
                        id = UUID.randomUUID().toString(),
                        title = finalTitle,
                        author = finalAuthor,
                        doi = "10.1234/ref.${System.currentTimeMillis()}",
                        category = evalCat,
                        year = finalYear,
                        isUserDraft = true,
                        statusText = "TERBIT",
                        updateTime = "Terverifikasi Referensi",
                        credibilityIndex = finalCredibility
                    )
                    repository.addJournal(newJournal, userEmail)
                    _academicJournals.value = (listOf(newJournal) + _academicJournals.value).distinctBy { it.id }
                }
                updateBibliographyInPaper()
            }
            _showAddReferenceDialog.value = false
        }
        return true
    }

    fun addReferenceByDoi(doi: String) {
        if (doi.isBlank()) return
        viewModelScope.launch(exceptionHandler) {
            val userEmail = _currentSession.value?.email ?: "user@gmail.com"
            val cleanDoi = doi.trim()

            val matchingJournal = findMatchingJournal("", cleanDoi)

            if (matchingJournal != null) {
                val success = repository.addReference(
                    title = matchingJournal.title,
                    author = matchingJournal.author,
                    year = matchingJournal.year,
                    isCited = true,
                    userEmail = userEmail,
                    credibilityIndex = matchingJournal.credibilityIndex
                )
                if (success) {
                    updateBibliographyInPaper()
                    repository.addJournalUpdate(
                        title = "Sitasi Jurnal Berhasil Ditambahkan",
                        description = "Metadata otomatis dicocokkan dari Halaman Jurnal: ${matchingJournal.title}",
                        badgeText = "${matchingJournal.credibilityIndex} • Terverifikasi"
                    )
                }
            } else {
                val success = repository.addReferenceByDoi(cleanDoi, userEmail)
                if (success) {
                    updateBibliographyInPaper()
                    repository.addJournalUpdate(
                        title = "Sitasi DOI Berhasil Ditambahkan",
                        description = "Metadata otomatis terverifikasi dari Crossref DOI: $cleanDoi",
                        badgeText = "DOI • Terverifikasi"
                    )
                }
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

        val syncedRefs = refs.map { ref ->
            val matchingJournal = findMatchingJournal(ref.title)
            if (matchingJournal != null) {
                ref.copy(credibilityIndex = matchingJournal.credibilityIndex)
            } else {
                ref
            }
        }

        val refListFormatted = syncedRefs.mapIndexed { idx, ref ->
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
            val result = repository.paraphraseWithGemini(_paraphraseInputText.value, _perplexityApiKey.value)
            _paraphraseResultText.value = result
            _isSyncing.value = false
        }
    }

    fun fixJournalWithAI() {
        viewModelScope.launch(exceptionHandler) {
            _isSyncing.value = true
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
