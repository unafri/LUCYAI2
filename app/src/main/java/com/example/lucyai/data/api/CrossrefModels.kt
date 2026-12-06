package com.example.lucyai.data.api

import com.google.gson.annotations.SerializedName

data class CrossrefResponse(
    @SerializedName("status") val status: String?,
    @SerializedName("message") val message: CrossrefMessage?
)

data class CrossrefSingleResponse(
    @SerializedName("status") val status: String?,
    @SerializedName("message") val message: CrossrefItem?
)

data class CrossrefMessage(
    @SerializedName("total-results") val totalResults: Int?,
    @SerializedName("items") val items: List<CrossrefItem>?
)

data class CrossrefItem(
    @SerializedName("DOI") val doi: String?,
    @SerializedName("title") val titleList: List<String>?,
    @SerializedName("author") val authorList: List<CrossrefAuthor>?,
    @SerializedName("container-title") val containerTitle: List<String>?,
    @SerializedName("publisher") val publisher: String?,
    @SerializedName("subject") val subjectList: List<String>?,
    @SerializedName("created") val createdDate: CrossrefDate?,
    @SerializedName("published-print") val publishedPrintDate: CrossrefDate?,
    @SerializedName("published-online") val publishedOnlineDate: CrossrefDate?,
    @SerializedName("issued") val issuedDate: CrossrefDate?,
    @SerializedName("URL") val url: String?
) {
    fun getCleanTitle(): String {
        val t = titleList?.firstOrNull()?.trim() ?: ""
        if (t.isNotBlank() && !t.startsWith("http://") && !t.startsWith("https://")) {
            return t
        }
        val journalName = containerTitle?.firstOrNull()?.trim() ?: ""
        if (journalName.isNotBlank()) {
            return "Publikasi $journalName"
        }
        return doi ?: ""
    }

    fun getAuthorsString(): String {
        val authors = authorList?.map { it.getFullName() }?.filter { it.isNotBlank() && it != "Penulis Anonim" }
        return if (!authors.isNullOrEmpty()) authors.joinToString(", ") else ""
    }

    fun getYear(): Int {
        val y1 = publishedPrintDate?.getYear()
        if (y1 != null && y1 in 1900..2030) return y1
        val y2 = publishedOnlineDate?.getYear()
        if (y2 != null && y2 in 1900..2030) return y2
        val y3 = issuedDate?.getYear()
        if (y3 != null && y3 in 1900..2030) return y3
        return createdDate?.getYear() ?: 2024
    }

    fun getCategoryName(): String {
        val subj = subjectList?.firstOrNull()?.trim()
        if (!subj.isNullOrBlank()) return subj
        val venue = containerTitle?.firstOrNull()?.trim()
        if (!venue.isNullOrBlank()) return venue
        return publisher ?: "Sains & Teknologi"
    }

    fun getVenueName(): String {
        val venue = containerTitle?.firstOrNull()?.trim() ?: ""
        val pub = publisher?.trim() ?: ""
        return "$venue $pub".trim()
    }
}

data class CrossrefAuthor(
    @SerializedName("given") val given: String?,
    @SerializedName("family") val family: String?
) {
    fun getFullName(): String {
        val parts = listOfNotNull(given?.trim(), family?.trim()).filter { it.isNotBlank() }
        return parts.joinToString(" ")
    }
}

data class CrossrefDate(
    @SerializedName("date-parts") val dateParts: List<List<Int>>?
) {
    fun getYear(): Int? {
        return dateParts?.firstOrNull()?.firstOrNull()
    }
}
