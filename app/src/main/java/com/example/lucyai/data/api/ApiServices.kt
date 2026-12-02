package com.example.lucyai.data.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// Gemini AI Service
interface GeminiService {
    @POST("v1beta/models/gemini-1.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String = "AQ.Ab8RN6L4Tz295hHwQqztyVG-epLjpPnoh44-pjpIjSxe-9i7ig",
        @Body request: GeminiRequest
    ): Response<GeminiResponse>

    @POST("v1beta/models/gemini-1.5-flash:generateContent")
    suspend fun fixJournalContent(
        @Query("key") apiKey: String = "AQ.Ab8RN6LoQubd_ZZk2wZ8ovyM1CDH7QPc6LZQ0iNpzHDiy8gBKg",
        @Body request: GeminiRequest
    ): Response<GeminiResponse>
}

// OpenAlex Academic Journal Database Service
interface OpenAlexService {
    @GET("works")
    suspend fun searchWorks(
        @Query("search") query: String,
        @Query("per_page") perPage: Int = 20,
        @Header("User-Agent") userAgent: String = "LucyAI/1.0 (mailto:shaniaputriia@gmail.com)"
    ): Response<OpenAlexResponse>
}

// Google Scholar / Crossref API & DOI Metadata Lookup
interface CrossrefScholarService {
    @GET("works")
    suspend fun searchWorks(
        @Query("query") query: String,
        @Query("rows") rows: Int = 15
    ): Response<CrossrefResponse>

    @GET("works/{doi}")
    suspend fun getWorkByDoi(
        @Path("doi") doi: String
    ): Response<CrossrefResponse>
}

// Perplexity AI Academic Service
interface PerplexityService {
    @POST("chat/completions")
    suspend fun generateAcademicText(
        @Header("Authorization") bearerToken: String,
        @Body request: PerplexityRequest
    ): Response<PerplexityResponse>
}

// Supabase Cloud Database REST API
interface SupabaseService {
    @GET("rest/v1/user_profiles")
    suspend fun getUserProfile(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authHeader: String,
        @Query("email") emailEq: String
    ): Response<List<SupabaseUserProfile>>

    @Headers("Prefer: resolution=merge-duplicates,return=representation")
    @POST("rest/v1/user_profiles")
    suspend fun upsertUserProfile(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authHeader: String,
        @Body profile: SupabaseUserProfile
    ): Response<List<SupabaseUserProfile>>

    @GET("rest/v1/journals")
    suspend fun getJournals(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authHeader: String,
        @Query("user_email") userEmailEq: String
    ): Response<List<SupabaseJournal>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/journals")
    suspend fun insertJournal(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authHeader: String,
        @Body journal: SupabaseJournal
    ): Response<List<SupabaseJournal>>

    @DELETE("rest/v1/journals")
    suspend fun deleteJournal(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authHeader: String,
        @Query("id") idEq: String
    ): Response<Unit>

    @GET("rest/v1/reference_items")
    suspend fun getReferences(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authHeader: String,
        @Query("user_email") userEmailEq: String
    ): Response<List<SupabaseReference>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/reference_items")
    suspend fun insertReference(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authHeader: String,
        @Body ref: SupabaseReference
    ): Response<List<SupabaseReference>>
}

object NetworkClient {
    var SUPABASE_URL = "https://xhnagbwdqgplmflxxyvd.supabase.co/"
    var SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InhobmFnYndkcWdwbG1mbHh4eXZkIiwicm9sZSI6ImFub24iLCJpYXQiOjE3MDAwMDAwMDAsImV4cCI6MjAxNTA0MDAwMH0.SUPABASE_KEY"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(loggingInterceptor)
        .build()

    val geminiService: GeminiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GeminiService::class.java)
    }

    val openAlexService: OpenAlexService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.openalex.org/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenAlexService::class.java)
    }

    val crossrefService: CrossrefScholarService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.crossref.org/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CrossrefScholarService::class.java)
    }

    val perplexityService: PerplexityService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.perplexity.ai/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PerplexityService::class.java)
    }

    val supabaseService: SupabaseService by lazy {
        Retrofit.Builder()
            .baseUrl(if (SUPABASE_URL.endsWith("/")) SUPABASE_URL else "$SUPABASE_URL/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SupabaseService::class.java)
    }
}
