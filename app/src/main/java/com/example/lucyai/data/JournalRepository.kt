package com.example.lucyai.data

import android.content.Context
import com.example.lucyai.data.api.GeminiContent
import com.example.lucyai.data.api.GeminiPart
import com.example.lucyai.data.api.GeminiRequest
import com.example.lucyai.data.api.NetworkClient
import com.example.lucyai.data.api.PerplexityMessage
import com.example.lucyai.data.api.PerplexityRequest
import com.example.lucyai.data.api.SupabaseJournal
import com.example.lucyai.data.api.SupabaseReference
import com.example.lucyai.data.api.SupabaseUserProfile
import com.example.lucyai.data.local.JournalEntity
import com.example.lucyai.data.local.JournalUpdateEntity
import com.example.lucyai.data.local.LucyDatabase
import com.example.lucyai.data.local.ReferenceEntity
import com.example.lucyai.data.local.UserProfileEntity
import com.example.lucyai.security.AuthProvider
import com.example.lucyai.security.SecurityManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

class JournalRepository(context: Context? = null) {

    private val db = context?.let { LucyDatabase.getDatabase(it) }

    suspend fun initializeDefaultDataIfNeeded() {
        withContext(Dispatchers.IO) {
            try {
                if (db?.userProfileDao()?.getUserProfile() == null) {
                    val defaultUser = UserProfileEntity(
                        email = SecurityManager.encryptData("shaniaputriia@gmail.com"),
                        name = "Shania Putri A.",
                        placeBirthdayDate = "Jakarta, January 20th",
                        major = "Informatics Engineering",
                        university = "Universitas Sriwijaya",
                        authProvider = AuthProvider.EMAIL.name
                    )
                    db?.userProfileDao()?.insertOrUpdateProfile(defaultUser)
                }
            } catch (_: Throwable) {
                // Safe catch
            }
        }
    }

    // User Profile Flow from DB
    fun getUserProfileFlow(): Flow<UserSession?>? {
        return db?.userProfileDao()?.getUserProfileFlow()?.map { entity ->
            entity?.let {
                UserSession(
                    name = it.name,
                    email = SecurityManager.decryptData(it.email),
                    placeBirthdayDate = it.placeBirthdayDate,
                    major = it.major,
                    university = it.university,
                    authProvider = try { AuthProvider.valueOf(it.authProvider) } catch (_: Exception) { AuthProvider.EMAIL }
                )
            }
        }
    }

    suspend fun saveUserProfile(session: UserSession) {
        withContext(Dispatchers.IO) {
            try {
                val encryptedEmail = SecurityManager.encryptData(session.email)
                val entity = UserProfileEntity(
                    email = encryptedEmail,
                    name = session.name,
                    placeBirthdayDate = session.placeBirthdayDate,
                    major = session.major,
                    university = session.university,
                    authProvider = session.authProvider.name
                )
                db?.userProfileDao()?.clearProfile()
                db?.userProfileDao()?.insertOrUpdateProfile(entity)

                runCatching {
                    val supabaseProfile = SupabaseUserProfile(
                        email = session.email,
                        name = session.name,
                        placeBirthdayDate = session.placeBirthdayDate,
                        major = session.major,
                        university = session.university,
                        authProvider = session.authProvider.name
                    )
                    NetworkClient.supabaseService.upsertUserProfile(
                        apiKey = NetworkClient.SUPABASE_ANON_KEY,
                        authHeader = "Bearer ${NetworkClient.SUPABASE_ANON_KEY}",
                        profile = supabaseProfile
                    )
                }
            } catch (_: Throwable) {
                // Safeguard against crashes
            }
        }
    }

    suspend fun clearUserProfile() {
        withContext(Dispatchers.IO) {
            try {
                db?.userProfileDao()?.clearProfile()
            } catch (_: Throwable) {
                // Safeguard
            }
        }
    }

    // Journals Flow from DB filtered by User Email
    fun getJournalsFlow(userEmail: String = "shaniaputriia@gmail.com"): Flow<List<JournalEntry>>? {
        return db?.journalDao()?.getAllJournalsFlow(userEmail)?.map { list ->
            list.map { it.toDomainModel() }
        }
    }

    suspend fun addJournal(entry: JournalEntry, userEmail: String = "shaniaputriia@gmail.com") {
        withContext(Dispatchers.IO) {
            try {
                val entity = entry.toEntity(userEmail)
                db?.journalDao()?.insertJournal(entity)

                runCatching {
                    val supabaseJournal = SupabaseJournal(
                        id = entity.id,
                        userEmail = userEmail,
                        title = entry.title,
                        author = entry.author,
                        doi = entry.doi,
                        category = entry.category,
                        year = entry.year,
                        isUserDraft = entry.isUserDraft,
                        statusText = entry.statusText,
                        language = entry.language
                    )
                    NetworkClient.supabaseService.insertJournal(
                        apiKey = NetworkClient.SUPABASE_ANON_KEY,
                        authHeader = "Bearer ${NetworkClient.SUPABASE_ANON_KEY}",
                        journal = supabaseJournal
                    )
                }
            } catch (_: Throwable) {
                // Safeguard
            }
        }
    }

    suspend fun deleteJournal(entry: JournalEntry) {
        withContext(Dispatchers.IO) {
            try {
                val entity = entry.toEntity()
                db?.journalDao()?.deleteJournal(entity)

                runCatching {
                    NetworkClient.supabaseService.deleteJournal(
                        apiKey = NetworkClient.SUPABASE_ANON_KEY,
                        authHeader = "Bearer ${NetworkClient.SUPABASE_ANON_KEY}",
                        idEq = "eq.${entry.id}"
                    )
                }
            } catch (_: Throwable) {
                // Safeguard
            }
        }
    }

    // References Flow from DB filtered by User Email
    fun getReferencesFlow(userEmail: String = "shaniaputriia@gmail.com"): Flow<List<ReferenceItem>>? {
        return db?.referenceDao()?.getAllReferencesFlow(userEmail)?.map { list ->
            list.map { ReferenceItem(it.id, it.title, it.author, it.isCited, it.year, it.credibilityIndex) }
        }
    }

    suspend fun deleteReference(reference: ReferenceItem, userEmail: String = "shaniaputriia@gmail.com") {
        withContext(Dispatchers.IO) {
            try {
                val entity = ReferenceEntity(
                    id = reference.id,
                    userEmail = userEmail,
                    title = reference.title,
                    author = reference.author,
                    isCited = reference.isCited,
                    year = reference.year,
                    credibilityIndex = reference.credibilityIndex
                )
                db?.referenceDao()?.deleteReference(entity)
            } catch (_: Throwable) {
                // Safe catch
            }
        }
    }

    suspend fun addReference(title: String, author: String, year: Int = 2024, isCited: Boolean = false, userEmail: String = "shaniaputriia@gmail.com", credibilityIndex: String = "SINTA 2"): Boolean {
        if (credibilityIndex.contains("Di Bawah Standar", ignoreCase = true) || credibilityIndex.contains("Unindexed", ignoreCase = true)) {
            return false
        }

        return withContext(Dispatchers.IO) {
            try {
                val id = UUID.randomUUID().toString()
                val ref = ReferenceEntity(
                    id = id,
                    userEmail = userEmail,
                    title = title,
                    author = author,
                    isCited = isCited,
                    year = year,
                    credibilityIndex = credibilityIndex
                )
                db?.referenceDao()?.insertReference(ref)

                runCatching {
                    val supabaseRef = SupabaseReference(
                        id = id,
                        userEmail = userEmail,
                        title = title,
                        author = author,
                        isCited = isCited,
                        year = year
                    )
                    NetworkClient.supabaseService.insertReference(
                        apiKey = NetworkClient.SUPABASE_ANON_KEY,
                        authHeader = "Bearer ${NetworkClient.SUPABASE_ANON_KEY}",
                        ref = supabaseRef
                    )
                }
                true
            } catch (_: Throwable) {
                false
            }
        }
    }

    fun evaluateCategory(title: String, categoryInput: String = ""): String {
        if (categoryInput.isNotBlank() && categoryInput != "Teknologi Informasi" && categoryInput != "Lainnya") {
            return categoryInput
        }
        val clean = title.uppercase()
        return when {
            clean.contains("MANAJEMEN") || clean.contains("EKONOMI") || clean.contains("BISNIS") || clean.contains("AKUNTANSI") || clean.contains("FINANCE") || clean.contains("MARKETING") -> "Ekonomi, Bisnis & Manajemen"
            clean.contains("SISTEM INFORMASI") || clean.contains("KOMPUTER") || clean.contains("INFORMATIKA") || clean.contains("SOFTWARE") || clean.contains("ALGORITMA") -> "Sistem Informasi & Komputer"
            clean.contains("KEDOKTERAN") || clean.contains("KESEHATAN") || clean.contains("MEDIS") || clean.contains("CLINIC") -> "Kedokteran & Kesehatan"
            clean.contains("PSIKOLOGI") || clean.contains("SOSIAL") || clean.contains("MASYARAKAT") -> "Psikologi & Sosial"
            clean.contains("TEKNIK") || clean.contains("INDUSTRI") || clean.contains("MESIN") || clean.contains("SIPIL") -> "Teknik & Industri"
            clean.contains("HUKUM") || clean.contains("POLITIK") -> "Hukum & Politik"
            else -> categoryInput.ifBlank { "Ekonomi, Bisnis & Manajemen" }
        }
    }

    fun evaluateCredibility(
        title: String,
        doi: String,
        category: String = "",
        userCredibility: String = "",
        venueName: String = "",
        isCoreSource: Boolean = false,
        isInDoaj: Boolean = false
    ): String {
        if (userCredibility.isNotBlank() && userCredibility != "AUTO") {
            return userCredibility
        }
        val clean = "$title$doi $category$venueName".uppercase()

        // 1. Explicit SINTA 1 - 6 detection
        when {
            clean.contains("SINTA 1") || clean.contains("S1 ") -> return "SINTA 1"
            clean.contains("SINTA 2") || clean.contains("S2 ") -> return "SINTA 2"
            clean.contains("SINTA 3") || clean.contains("S3 ") -> return "SINTA 3"
            clean.contains("SINTA 4") || clean.contains("S4 ") -> return "SINTA 4"
            clean.contains("SINTA 5") || clean.contains("S5 ") -> return "SINTA 5"
            clean.contains("SINTA 6") || clean.contains("S6 ") -> return "SINTA 6"
        }

        // 2. Explicit Scopus Quartile detection
        when {
            clean.contains("SCOPUS Q1") || clean.contains("Q1") -> return "SCOPUS Q1"
            clean.contains("SCOPUS Q2") || clean.contains("Q2") -> return "SCOPUS Q2"
            clean.contains("SCOPUS Q3") || clean.contains("Q3") -> return "SCOPUS Q3"
            clean.contains("SCOPUS Q4") || clean.contains("Q4") -> return "SCOPUS Q4"
        }

        // 3. Top-tier Scopus Q1 Publishers & Journals
        val scopusQ1Keywords = listOf(
            "IEEE TRANSACTIONS", "IEEE ACCESS", "IEEE JOURNAL", "ACM TRANSACTIONS",
            "NATURE", "SCIENCE", "CELL PRESS", "LANCET", "NEJM",
            "ELSEVIER", "SCIENCE DIRECT", "SCIENCEDIRECT", "SPRINGER",
            "WILEY", "OXFORD UNIVERSITY PRESS", "CAMBRIDGE UNIVERSITY PRESS",
            "TAYLOR & FRANCIS", "SAGE PUBLICATIONS", "JMIR"
        )
        if (scopusQ1Keywords.any { clean.contains(it) }) {
            return "SCOPUS Q1"
        }

        // 4. Scopus Q2 Publishers & Indexed Proceedings
        val scopusQ2Keywords = listOf(
            "MDPI", "PLOS ONE", "FRONTIERS IN", "PEERJ", "BMC ",
            "IOP CONFERENCE", "LECTURE NOTES IN COMPUTER SCIENCE", "LNCS",
            "PROCEDIA COMPUTER SCIENCE", "TELKOMNIKA", "IJEEI", "IJASEIT", "IJECE"
        )
        if (scopusQ2Keywords.any { clean.contains(it) }) {
            return "SCOPUS Q2"
        }

        // 5. Well-known Indonesian SINTA 1 & SINTA 2 Journals
        val sinta1And2Journals = listOf(
            "JURNAL ILMU KOMPUTER DAN INFORMASI", "JIKI",
            "REGISTER JURNAL", "KINETIK", "LONTAR KOMPUTER",
            "JURNAL TEKNOLOGI DAN SISTEM KOMPUTER", "JTSISKOM",
            "JURNAL RESTI", "IJCCS", "JURNAL SISTEM INFORMASI",
            "JURNAL PENDIDIKAN IPA INDONESIA", "INDONESIAN JOURNAL OF CHEMISTRY",
            "MAKARA JOURNAL", "GADJAH MADA INTERNATIONAL JOURNAL"
        )
        if (sinta1And2Journals.any { clean.contains(it) }) {
            return "SINTA 2"
        }

        // 6. OpenAlex Core / DOAJ & Indonesian DOI Prefix Checks
        if (isCoreSource) return "SCOPUS Q2"
        if (isInDoaj && (clean.contains("JURNAL") || clean.contains("INDONESIA") || doi.startsWith("10.1") || doi.startsWith("10.2") || doi.startsWith("10.3"))) {
            return "SINTA 3"
        }
        if (clean.contains("JURNAL") || clean.contains("PROSIDING") || clean.contains("INDONESIA")) {
            return "SINTA 4"
        }

        if (clean.contains("DI BAWAH STANDAR") || clean.contains("UNINDEXED")) {
            return "Di Bawah Standar"
        }

        return if (doi.startsWith("10.")) "SCOPUS Q3" else "SINTA 5"
    }

    suspend fun addReferenceByDoi(doi: String, userEmail: String = "shaniaputriia@gmail.com"): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val cleanDoi = doi.trim()
                    .removePrefix("https://doi.org/")
                    .removePrefix("http://doi.org/")
                    .removePrefix("doi:")
                    .trim()

                // 1. Try Crossref API
                val crossrefResponse = runCatching { NetworkClient.crossrefService.getWorkByDoi(cleanDoi) }.getOrNull()
                if (crossrefResponse != null && crossrefResponse.isSuccessful) {
                    val item = crossrefResponse.body()?.message?.items?.firstOrNull()
                    if (item != null) {
                        val rawTitle = item.titleList?.firstOrNull()?.trim() ?: ""
                        val author = item.authorList?.joinToString(", ") { it.getFullName() }?.trim() ?: "Penulis Terdaftar DOI"
                        val year = item.createdDate?.getYear() ?: 2024

                        if (rawTitle.isNotBlank() && !rawTitle.startsWith("http") && !rawTitle.contains("Publikasi DOI")) {
                            val cred = evaluateCredibility(
                                title = rawTitle,
                                doi = cleanDoi,
                                venueName = item.getVenueName()
                            )
                            addReference(rawTitle, author, year, true, userEmail, cred)
                            return@withContext true
                        }
                    }
                }

                // 2. Try OpenAlex API fallback for DOI
                val openAlexResponse = runCatching { NetworkClient.openAlexService.searchWorks(query = cleanDoi, perPage = 5) }.getOrNull()
                if (openAlexResponse != null && openAlexResponse.isSuccessful) {
                    val work = openAlexResponse.body()?.results?.firstOrNull { it.getCleanDoi().contains(cleanDoi, ignoreCase = true) }
                        ?: openAlexResponse.body()?.results?.firstOrNull()
                    if (work != null) {
                        val title = work.getCleanTitle()
                        val author = work.getAuthorsString()
                        val year = work.publicationYear ?: 2024
                        if (title.isNotBlank() && !title.startsWith("http") && !title.contains("Publikasi DOI")) {
                            val cred = evaluateCredibility(
                                title = title,
                                doi = cleanDoi,
                                category = work.getCategoryName(),
                                venueName = work.getVenueName(),
                                isCoreSource = work.primaryLocation?.source?.isCore == true,
                                isInDoaj = work.primaryLocation?.source?.isInDoaj == true
                            )
                            addReference(title, author, year, true, userEmail, cred)
                            return@withContext true
                        }
                    }
                }

                // Smart Fallback
                val defaultTitle = "Jurnal Riset Akademik (DOI: $cleanDoi)"
                val cred = evaluateCredibility(defaultTitle, cleanDoi)
                addReference(defaultTitle, "Penulis Terdaftar DOI", 2024, true, userEmail, cred)
                true
            } catch (_: Throwable) {
                false
            }
        }
    }

    suspend fun parseAndImportBibTeX(bibText: String, userEmail: String = "shaniaputriia@gmail.com"): Int {
        return withContext(Dispatchers.IO) {
            try {
                val entriesAdded = mutableListOf<ReferenceEntity>()
                val lines = bibText.split("\n")
                var currentTitle = ""
                var currentAuthor = ""
                var currentYear = 2024

                for (line in lines) {
                    val trimmed = line.trim()
                    when {
                        trimmed.startsWith("title", ignoreCase = true) -> {
                            currentTitle = trimmed.substringAfter("=").replace("{", "").replace("}", "").replace(",", "").trim()
                        }
                        trimmed.startsWith("author", ignoreCase = true)
