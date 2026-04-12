package com.nitesh.healthmate.network.fcm

import com.google.gson.GsonBuilder
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Singleton Retrofit client configured for the FCM legacy HTTP API.
 *
 * Features:
 * - Authorization header injected via OkHttp interceptor.
 * - Content-Type header set automatically.
 * - HTTP logging enabled (BODY level) for POC debugging.
 * - Gson converter for JSON serialisation/deserialisation.
 *
 * ⚠️ **SECURITY NOTE**: The server key is embedded here for **POC purposes only**.
 * In a production environment, this should be handled by a backend server.
 * The FCM legacy API should never be called directly from a client app in production.
 */
object RetrofitClient {

    private const val BASE_URL = "https://fcm.googleapis.com/"

    // ⚠️ This is for POC only, not production-safe.
    // Replace with your actual FCM server key.
    // In production, FCM sends should go through YOUR backend server.
    //private const val FCM_SERVER_KEY = "YOUR_SERVER_KEY"
    private const val FCM_SERVER_KEY = "AIzaSyCeEbqsPvBlYSk1BpOeOSH-T0vRHuET4Nk"

    /**
     * OkHttp interceptor that adds the `Authorization` and `Content-Type`
     * headers to every outgoing request.
     */
    private val authInterceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
            .addHeader("Authorization", "key=$FCM_SERVER_KEY")
            .addHeader("Content-Type", "application/json")
            .build()
        chain.proceed(request)
    }

    /**
     * HTTP logging interceptor — logs full request/response bodies.
     * Useful for debugging during POC; disable or reduce level in production.
     */
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val gson = GsonBuilder()
        .setLenient()
        .create()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    /**
     * Lazily-created [FcmApiService] instance.
     * Use this to make FCM API calls.
     */
    val fcmApiService: FcmApiService by lazy {
        retrofit.create(FcmApiService::class.java)
    }
}

