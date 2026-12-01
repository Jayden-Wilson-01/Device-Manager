package com.example.devicemanager.Data

import com.example.devicemanager.Models.Device
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface FirebaseApiService {

    @GET(".json")
    suspend fun getDevicesJson(): JsonElement?

    @PUT("{id}.json")
    suspend fun addDevice(
        @Path("id") id: String,
        @Body device: Device
    ): Device

    @DELETE("{id}.json")
    suspend fun deleteDeviceById(
        @Path("id") id: String
    ): Response<Unit>

    @PUT(".json")
    suspend fun updateAllDevices(
        @Body devices: List<Device>
    ): List<Device>

    companion object {
        // Replace with YOUR Realtime Database URL (must end with '/')
        private const val BASE_URL =
            "https://devicemanager-8fa79-default-rtdb.europe-west1.firebasedatabase.app/"

        val json = Json { ignoreUnknownKeys = true }

        fun create(): FirebaseApiService {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(FirebaseApiService::class.java)
        }
    }
}