package com.example.devicemanager.Data

import android.content.Context
import com.example.devicemanager.Models.Device
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement

class DeviceRepository(
    private val deviceDao: DeviceDao,
    private val apiService: FirebaseApiService,
    private val context: Context
) {
    val allDevices: Flow<List<Device>> = deviceDao.getAllDevicesFlow()

    // Seeds initial Room database from local JSON file/assets if Room is empty
    suspend fun seedInitialDataIfNeeded() {
        val currentLocal = deviceDao.getAllDevices()
        if (currentLocal.isEmpty()) {
            val seedDevices = DeviceStorage.loadDevices(context)
            if (seedDevices.isNotEmpty()) {
                deviceDao.insertDevices(seedDevices)
            }
        }
    }

    // Fetches remote devices and updates Room local database
    suspend fun fetchAndSyncRemoteDevices(): Result<List<Device>> {
        return try {
            val jsonElement = apiService.getDevicesJson()
            val remoteList = mutableListOf<Device>()
            if (jsonElement != null) {
                if (jsonElement is JsonArray) {
                    for (element in jsonElement) {
                        if (element is JsonObject) {
                            try {
                                val device = FirebaseApiService.json.decodeFromJsonElement<Device>(element)
                                remoteList.add(device)
                            } catch (_: Exception) {}
                        }
                    }
                } else if (jsonElement is JsonObject) {
                    for ((_, value) in jsonElement) {
                        if (value is JsonObject) {
                            try {
                                val device = FirebaseApiService.json.decodeFromJsonElement<Device>(value)
                                remoteList.add(device)
                            } catch (_: Exception) {}
                        }
                    }
                }
            }

            // Sync remote list into local Room DB so both data sources are identical
            if (remoteList.isNotEmpty()) {
                deviceDao.deleteAllDevices()
                deviceDao.insertDevices(remoteList)
                DeviceStorage.saveDevices(context, remoteList)
            }
            Result.success(remoteList)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Adds a device to Room local DB first, then attempts remote sync
    suspend fun addDevice(device: Device): Result<Unit> {
        val key = device.id.ifEmpty { System.currentTimeMillis().toString() }
        val finalDevice = device.copy(id = key)

        // 1. Insert into Room local DB immediately (works offline)
        deviceDao.insertDevice(finalDevice)

        // 2. Try posting to remote API if online
        return try {
            apiService.addDevice(id = key, device = finalDevice)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Deletes a device from Room local DB first, then attempts remote deletion
    suspend fun deleteDevice(deviceToDelete: Device): Result<Unit> {
        // 1. Delete from Room local DB immediately (works offline)
        if (deviceToDelete.id.isNotEmpty()) {
            deviceDao.deleteDeviceById(deviceToDelete.id)
        } else {
            deviceDao.deleteDevice(deviceToDelete)
        }

        // 2. Try deleting from remote API if online
        return try {
            val jsonElement = try { apiService.getDevicesJson() } catch (_: Exception) { null }
            var keyToDelete: String? = null

            if (jsonElement is JsonArray) {
                for (i in 0 until jsonElement.size) {
                    val element = jsonElement[i]
                    if (element is JsonObject) {
                        try {
                            val dev = FirebaseApiService.json.decodeFromJsonElement<Device>(element)
                            if (dev.id == deviceToDelete.id || dev == deviceToDelete) {
                                keyToDelete = i.toString()
                                break
                            }
                        } catch (_: Exception) {}
                    }
                }
            } else if (jsonElement is JsonObject) {
                for ((key, value) in jsonElement) {
                    if (value is JsonObject) {
                        try {
                            val dev = FirebaseApiService.json.decodeFromJsonElement<Device>(value)
                            if (dev.id == deviceToDelete.id || key == deviceToDelete.id || dev == deviceToDelete) {
                                keyToDelete = key
                                break
                            }
                        } catch (_: Exception) {}
                    }
                }
            }

            if (keyToDelete == null && deviceToDelete.id.isNotEmpty()) {
                keyToDelete = deviceToDelete.id
            }

            if (keyToDelete != null) {
                apiService.deleteDeviceById(keyToDelete)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Syncs local Room database data with remote server to ensure both have identical data when online
    suspend fun syncData(): Result<Unit> {
        return try {
            val currentLocal = deviceDao.getAllDevices()
            apiService.updateAllDevices(currentLocal)
            fetchAndSyncRemoteDevices()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
