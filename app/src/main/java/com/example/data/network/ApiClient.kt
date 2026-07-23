package com.example.data.network

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    // ZA ISPIT (KADA KORISTIŠ FIZIČKI TELEFON I HOTSPOT):
    // 1. Poveži laptop na hotspot telefona (ili oboje na isti WiFi).
    // 2. Na laptopu nađi njegovu IPv4 adresu (komanda: ipconfig na Windowsu, ifconfig ili ip a na Mac/Linux).
    // 3. Zameni "10.0.2.2" sa tom IP adresom ispod (npr. "http://192.168.43.50:8080/").
    // Napomena: 10.0.2.2 radi samo kada se koristi Android emulator na istom računaru.
    private const val BASE_URL = "http://10.0.2.2:8080/"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }


    private val hostSelectionInterceptor = okhttp3.Interceptor { chain ->
        var request = chain.request()
        val customIp = com.example.util.ServerConfig.currentIp
        if (customIp.isNotEmpty() && customIp != "10.0.2.2") {
            try {
                val newUrl = request.url.newBuilder()
                    .host(customIp)
                    .build()
                request = request.newBuilder()
                    .url(newUrl)
                    .build()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        chain.proceed(request)
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor(hostSelectionInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()


    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}
