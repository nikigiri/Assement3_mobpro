package com.nikigiri00058.stylevault.network

import com.nikigiri00058.stylevault.model.Pakaian
import com.nikigiri00058.stylevault.model.PakaianRequest
import com.nikigiri00058.stylevault.model.PakaianUpdate
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

private const val BASE_URL = "https://bjqxiobntxiamgdosvrc.supabase.co/"
private const val API_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImJqcXhpb2JudHhpYW1nZG9zdnJjIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODIwNTAxNDYsImV4cCI6MjA5NzYyNjE0Nn0.DkCsqqv1g3NfvDvI1mPVor_tRBKKS2VQcnPMRxnkHT4"
private const val BUCKET_NAME = "pakaian-images"

private val moshi = Moshi.Builder()
    .add(KotlinJsonAdapterFactory())
    .build()

private val retrofit = Retrofit.Builder()
    .addConverterFactory(MoshiConverterFactory.create(moshi))
    .baseUrl(BASE_URL)
    .build()

interface PakaianApiService {

    @GET("rest/v1/pakaian")
    suspend fun getPakaian(
        @Header("apikey") apiKey: String = API_KEY,
        @Header("Authorization") authorization: String = "Bearer $API_KEY",
        @Query("select") select: String = "*",
        @Query("userId") userId: String
    ): List<Pakaian>

    @POST("rest/v1/pakaian")
    suspend fun postPakaian(
        @Header("apikey") apiKey: String = API_KEY,
        @Header("Authorization") authorization: String = "Bearer $API_KEY",
        @Header("Content-Type") contentType: String = "application/json",
        @Header("Prefer") prefer: String = "return=representation",
        @Body pakaian: PakaianRequest
    ): List<Pakaian>

    @PATCH("rest/v1/pakaian")
    suspend fun putPakaian(
        @Header("apikey") apiKey: String = API_KEY,
        @Header("Authorization") authorization: String = "Bearer $API_KEY",
        @Header("Content-Type") contentType: String = "application/json",
        @Header("Prefer") prefer: String = "return=representation",
        @Query("id") id: String,
        @Body pakaian: PakaianUpdate
    ): List<Pakaian>

    @DELETE("rest/v1/pakaian")
    suspend fun deletePakaian(
        @Header("apikey") apiKey: String = API_KEY,
        @Header("Authorization") authorization: String = "Bearer $API_KEY",
        @Query("id") id: String
    ): Response<Unit>

    @POST("storage/v1/object/$BUCKET_NAME/{fileName}")
    suspend fun uploadImage(
        @Header("apikey") apiKey: String = API_KEY,
        @Header("Authorization") authorization: String = "Bearer $API_KEY",
        @Header("Content-Type") contentType: String = "image/jpeg",
        @Header("x-upsert") upsert: String = "true",
        @Path(value = "fileName", encoded = true) fileName: String,
        @Body image: RequestBody
    ): Response<Unit>
}

object PakaianApi {
    val service: PakaianApiService by lazy {
        retrofit.create(PakaianApiService::class.java)
    }

    fun getImageUrl(imageId: String): String {
        return "${BASE_URL}storage/v1/object/public/$BUCKET_NAME/$imageId"
    }

    enum class ApiStatus {
        LOADING, SUCCESS, FAILED
    }
}