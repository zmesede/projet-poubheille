package com.example.projet_poubheille.api

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.http.GET

interface TrashStatusApi {
    @GET("api/products/status")
    suspend fun getBinStatus(): String
}

/**
 * Service pour vérifier l'état des poubelles via l'API
 */
object TrashStatusService {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://b4db-2a02-8440-9120-2a0d-a583-2d78-311c-221f.ngrok-free.app")
        .client(RetrofitInstance.client) // Réutilisation du client HTTP existant
        .addConverterFactory(ScalarsConverterFactory.create())
        .build()

    private val api = retrofit.create(TrashStatusApi::class.java)

    suspend fun checkIfBinIsFull(): Boolean = withContext(Dispatchers.IO) {
        try {
            val response = api.getBinStatus()
            return@withContext response.contains("pleine", ignoreCase = true)
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext false
        }
    }
}