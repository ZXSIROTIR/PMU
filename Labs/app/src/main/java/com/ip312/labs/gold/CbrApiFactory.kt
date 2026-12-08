package com.ip312.labs.gold

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

fun createCbrApi(): CbrApi {

    val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            chain.proceed(
                chain.request().newBuilder()
                    .header("User-Agent", "Mozilla/5.0 (Android) BugsGame")
                    .build()
            )
        }
        .build()

    return Retrofit.Builder()
        .baseUrl("https://www.cbr.ru/")
        .client(client)
        .build()
        .create(CbrApi::class.java)
}
