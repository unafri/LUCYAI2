package com.example.lucyai.data.api

import com.google.gson.annotations.SerializedName

data class SupabaseUserProfile(
    @SerializedName("id") val id: String? = null,
    @SerializedName("email") val email: String,
    @SerializedName("name") val name: String,
    @SerializedName("place_birthday_date") val placeBirthdayDate: String = "",
    @SerializedName("major") val major: String = "",
    @SerializedName("university") val university: String = "",
    @SerializedName("auth_provider") val authProvider: String = "EMAIL",
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class SupabaseJournal(
    @SerializedName("id") val id: String,
    @SerializedName("user_email") val userEmail: String = "",
    @SerializedName("title") val title: String,
    @SerializedName("author") val author: String,
    @SerializedName("doi") val doi: String,
    @SerializedName("category") val category: String,
    @SerializedName("year") val year: Int,
    @SerializedName("is_user_draft") val isUserDraft: Boolean = false,
    @SerializedName("status_text") val statusText: String = "TERBIT",
    @SerializedName("language") val language: String = "Indonesia",
    @SerializedName("source") val source: String = "GOOGLE_SCHOLAR"
)

data class SupabaseReference(
    @SerializedName("id") val id: String,
    @SerializedName("user_email") val userEmail: String = "",
    @SerializedName("title") val title: String,
    @SerializedName("author") val author: String,
    @SerializedName("is_cited") val isCited: Boolean = false,
    @SerializedName("year") val year: Int = 2024
)
