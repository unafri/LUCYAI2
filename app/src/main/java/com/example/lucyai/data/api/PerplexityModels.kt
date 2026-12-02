package com.example.lucyai.data.api

import com.google.gson.annotations.SerializedName

data class PerplexityRequest(
    @SerializedName("model") val model: String = "sonar-pro",
    @SerializedName("messages") val messages: List<PerplexityMessage>
)

data class PerplexityMessage(
    @SerializedName("role") val role: String,
    @SerializedName("content") val content: String
)

data class PerplexityResponse(
    @SerializedName("id") val id: String?,
    @SerializedName("choices") val choices: List<PerplexityChoice>?
)

data class PerplexityChoice(
    @SerializedName("message") val message: PerplexityMessage?
)
