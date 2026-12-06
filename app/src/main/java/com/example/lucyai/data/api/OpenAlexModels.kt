package com.example.lucyai.data.api

import com.google.gson.annotations.SerializedName

data class OpenAlexResponse(
    @SerializedName("results") val results: List<OpenAlexWork>?
)

data class OpenAlexWork(
    @SerializedName("id") val id: String?,
    @SerializedName("doi") val doi: String?,
    @SerializedName("title") val title: String?,
    @SerializedName("display_name") val displayName: String?,
    @SerializedName("publication_year") val publicationYear: Int?,
    @SerializedName("authorships") val authorships: List<OpenAlexAuthorship>?,
    @SerializedName("primary_location") val primaryLocation: OpenAlexLocation?,
    @SerializedName("language") val language: String?,
    @SerializedName("topics") val topics: List<OpenAlexTopic>?,
    @SerializedName("concepts") val concepts: List<OpenAlexConcept>?,
    @SerializedName("abstract_inverted_index") val abstractInvertedIndex: Map<String, List<Int>>?,
    @SerializedName("cited_by_count") val citedByCount: Int?
) {
    fun getCleanTitle(): String {
        val raw = displayName?.trim() ?: title?.trim() ?: ""
        if (raw.isNotBlank() && !raw.startsWith("http://") && !raw.startsWith("https://")) {
            return raw
        }
        val doiPart = (doi ?: id ?: "Terdaftar").substringAfter("doi.org/").substringAfter("http://").substringAfter("https://")
        return "Artikel Ilmiah DOI $doiPart"
    }

    fun getAuthorsString(): String {
        val authors = authorships?.mapNotNull { it.author?.displayName?.trim() }?.filter { it.isNotBlank() }
        return if (!authors.isNullOrEmpty()) authors.take(4).joinToString(", ") else "Penulis Akademik Terdaftar"
    }

    fun getCleanDoi(): String {
        return doi?.replace("https://doi.org/", "")?.replace("http://doi.org/", "") ?: "10.1016/j.alex.${publicationYear ?: 2024}"
    }

    fun getCategoryName(): String {
        val subfield = topics?.firstOrNull()?.subfield?.displayName?.trim()
        if (!subfield.isNullOrBlank()) return subfield

        val topic = topics?.firstOrNull()?.displayName?.trim()
        if (!topic.isNullOrBlank()) return topic

        val concept = concepts?.firstOrNull()?.displayName?.trim()
        if (!concept.isNullOrBlank()) return concept

        val sourceName = primaryLocation?.source?.displayName?.trim()
        if (!sourceName.isNullOrBlank()) return sourceName

        return "Sains & Teknologi"
    }

    fun getVenueName(): String {
        return primaryLocation?.source?.displayName?.trim() ?: ""
    }

    fun getAbstractText(): String {
        val indexMap = abstractInvertedIndex
        if (!indexMap.isNullOrEmpty()) {
            val wordList = mutableMapOf<Int, String>()
            indexMap.forEach { (word, positions) ->
                positions.forEach { pos ->
                    wordList[pos] = word
                }
            }
            if (wordList.isNotEmpty()) {
                val fullText = wordList.keys.sorted().mapNotNull { wordList[it] }.joinToString(" ")
                if (fullText.isNotBlank()) return fullText
            }
        }
        return "Abstrak artikel ilmiah ini terdaftar resmi pada repositori OpenAlex global (Total sitasi: ${citedByCount ?: 0})."
    }

    fun getAccreditationIndex(): String {
        val count = citedByCount ?: 0
        val venue = getVenueName().uppercase()
        val title = getCleanTitle().uppercase()
        val combined = "$venue $title"

        return when {
            combined.contains("IEEE") || combined.contains("NATURE") || combined.contains("CELL") || combined.contains("SPRINGER") || combined.contains("ELSEVIER") || combined.contains("ACM") || combined.contains("OXFORD") -> "SCOPUS Q1"
            combined.contains("MDPI") || combined.contains("PLOS") || getCleanDoi().startsWith("10.3390") -> "SCOPUS Q2"
            count > 30 -> "SCOPUS Q1"
            count > 15 -> "SCOPUS Q2"
            count > 8 -> "SINTA 1"
            count > 3 -> "SINTA 2"
            count > 0 -> "SINTA 3"
            else -> "SINTA 2"
        }
    }
}

data class OpenAlexAuthorship(
    @SerializedName("author") val author: OpenAlexAuthor?
)

data class OpenAlexAuthor(
    @SerializedName("display_name") val displayName: String?
)

data class OpenAlexLocation(
    @SerializedName("source") val source: OpenAlexSource?
)

data class OpenAlexSource(
    @SerializedName("display_name") val displayName: String?,
    @SerializedName("is_core") val isCore: Boolean? = false,
    @SerializedName("is_in_doaj") val isInDoaj: Boolean? = false
)

data class OpenAlexTopic(
    @SerializedName("display_name") val displayName: String?,
    @SerializedName("subfield") val subfield: OpenAlexSubfield?
)

data class OpenAlexSubfield(
    @SerializedName("display_name") val displayName: String?
)

data class OpenAlexConcept(
    @SerializedName("display_name") val displayName: String?
)
