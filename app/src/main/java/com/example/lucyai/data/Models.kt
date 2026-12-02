package com.example.lucyai.data

import com.example.lucyai.security.AuthProvider

data class UserSession(
    val name: String = "Shania Putri A.",
    val email: String = "shaniaputriia@gmail.com",
    val placeBirthdayDate: String = "Jakarta, January 20th",
    val major: String = "Informatics Engineering",
    val university: String = "Universitas Sriwijaya",
    val authProvider: AuthProvider = AuthProvider.EMAIL,
    val profileImageResId: Int? = null
)

data class JournalEntry(
    val id: String,
    val title: String,
    val author: String,
    val doi: String,
    val category: String,
    val year: Int,
    val isUserDraft: Boolean = false,
    val statusText: String = "TERBIT",
    val updateTime: String = "2 Jam Lalu",
    val summary: String = "",
    val collaboratorsCount: Int = 0,
    val language: String = "Indonesia",
    val credibilityIndex: String = "SINTA 2"
)

data class ReferenceItem(
    val id: String,
    val title: String,
    val author: String,
    val isCited: Boolean = false,
    val year: Int = 2023,
    val credibilityIndex: String = "SINTA 2"
)

data class TemplateItem(
    val id: String,
    val name: String,
    val styleName: String, // e.g. "APA STYLE", "MLA STYLE"
    val fileExtension: String, // e.g. ".word", ".pdf"
    val isRecommended: Boolean = false
)

data class ErrorDetailModel(
    val id: String,
    val description: String,
    val isResolved: Boolean = false
)

data class JournalUpdate(
    val id: String,
    val timeLabel: String,
    val title: String,
    val description: String,
    val badgeText: String,
    val isActionable: Boolean = false
)

data class JournalFilter(
    val selectedYear: Int? = null,
    val selectedCategory: String? = null,
    val selectedLanguage: String? = null,
    val selectedCredibility: String? = null,
    val keyword: String = ""
)
