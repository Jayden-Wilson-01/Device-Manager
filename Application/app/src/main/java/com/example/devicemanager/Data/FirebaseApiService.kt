package com.example.devicemanager.Data

import com.example.devicemanager.Models.Device
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface FirebaseApiService {

    @GET(".json")
    suspend fun getDevices(): List<Device>?

    @PUT("{index}.json")
    suspend fun addDeviceAtIndex(
        @Path("index") index: Int,
        @Body device: Device
    ): Device

    companion object {
        // Replace with YOUR Realtime Database URL (must end with '/')
        private const val BASE_URL =
            "https://devicemanager-8fa79-default-rtdb.europe-west1.firebasedatabase.app/"

        private val json = Json { ignoreUnknownKeys = true }

        fun create(): FirebaseApiService {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(FirebaseApiService::class.java)
        }
    }
}