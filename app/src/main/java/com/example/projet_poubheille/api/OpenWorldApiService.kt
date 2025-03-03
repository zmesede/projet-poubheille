package com.example.projet_poubheille.api

import android.nfc.tech.NfcBarcode
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

const val BASE_URL = "https://world.openfoodfacts.org/"

data class ProductResponse(
    val code: String,
    val product: Map<String, Any>?,
    val status: Int,
    val status_verbose: String
)

interface OpenFoodFactsApi{
    @GET("api/v2/product/{barcode}")
    suspend fun getProduct(@Path("barcode") barcode:String ): ProductResponse
}

object RetrofitInstance {
    val api: OpenFoodFactsApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://world.openfoodfacts.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenFoodFactsApi::class.java)
    }
}