package com.example.lucyai.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val email: String,
    val name: String,
    val placeBirthdayDate: String = "",
    val major: String = "",
    val university: String = "",
    val authProvider: String = "EMAIL",
    val encryptedToken: String = ""
)

@Entity(tableName = "journals")
data class JournalEntity(
    @PrimaryKey val id: String,
    val userEmail: String = "shaniaputriia@gmail.com",
    val title: String,
    val author: String,
    val doi: String,
    val category: String,
    val year: Int,
    val isUserDraft: Boolean = false,
    val statusText: String = "TERBIT",
    val updateTime: String = "Terbaru",
    val summary: String = "",
    val collaboratorsCount: Int = 0,
    val language: String = "Indonesia",
    val source: String = "LOKAL",
    val credibilityIndex: String = "SINTA 2"
)

@Entity(tableName = "reference_items")
data class ReferenceEntity(
    @PrimaryKey val id: String,
    val userEmail: String = "shaniaputriia@gmail.com",
    val title: String,
    val author: String,
    val isCited: Boolean = false,
    val year: Int = 2024,
    val doi: String = "",
    val credibilityIndex: String = "SINTA 2"
)

@Entity(tableName = "journal_updates")
data class JournalUpdateEntity(
    @PrimaryKey val id: String,
    val timeLabel: String,
    val title: String,
    val description: String,
    val badgeText: String,
    val isActionable: Boolean = false
)
