package com.example.attandancesystem.`interface`

import android.content.Context
import com.example.attandancesystem.services.SessionManager
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val BASE_URL = "https://attancedance-system-backand-zd0i.onrender.com/"

    fun getClient(context: Context): ApiService {

        val client = OkHttpClient.Builder()

            // ✅ FIX: Increase timeout (VERY IMPORTANT)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)

            // ✅ Interceptor (token)
            .addInterceptor { chain ->

                val token = SessionManager.getToken(context)

                val requestBuilder = chain.request().newBuilder()

                // ✅ ADD THIS (VERY IMPORTANT)
                requestBuilder.addHeader("Content-Type", "application/json")

                if (token != null) {
                    requestBuilder.addHeader("Authorization", "Bearer $token")
                }

                chain.proceed(requestBuilder.build())
            }

            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}