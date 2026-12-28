package com.example.financeapp.data.remote

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

data class RatesResponse(
    val result: String?,
    @SerializedName("base_code") val baseCode: String?,
    val rates: Map<String, Double>?
)

/** Бесплатный API без ключа: https://open.er-api.com/v6/latest/{base} */
interface RatesApi {
    @GET("v6/latest/{base}")
    suspend fun latest(@Path("base") base: String): RatesResponse
}

object RetrofitProvider {
    val ratesApi: RatesApi by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl("https://open.er-api.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RatesApi::class.java)
    }
}
