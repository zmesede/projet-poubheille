package com.example.projet_poubheille.data.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path


data class ProductResponse(
    val status: Int = 0,
    val product: Product = Product()
)

data class Product(
    val product_name: String? = null,
    val packaging: String? = null,
    val ingredients_text_fr: String? = null,
    val image_url: String? = null,
    val type : String?=null
)

data class LocalProductResponse(
    val name: String,
    val imageUrl: String,
    val description: String?,
    val type : String?= null,
    val packaging: String?
)

interface OpenFoodFactsApi {
    @GET("api/products/{barcode}")
    suspend fun getLocalProduct(@Path("barcode") barcode: String): LocalProductResponse
}

object RetrofitInstance {

    val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    val retrofit = Retrofit.Builder()
        .baseUrl("https://f2e9-2a02-8440-9120-2a0d-902d-7926-2b06-dd99.ngrok-free.app")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api = retrofit.create(OpenFoodFactsApi::class.java)
}