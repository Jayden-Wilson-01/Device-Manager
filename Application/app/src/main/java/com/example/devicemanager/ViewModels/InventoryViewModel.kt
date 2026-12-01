package com.example.devicemanager.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.devicemanager.Data.DeviceStorage
import com.example.devicemanager.Data.FirebaseApiService
import com.example.devicemanager.Models.Device
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement


class InventoryViewModel(application: Application) : AndroidViewModel(application) {

    private val api = FirebaseApiService.create()

    private val _devices = MutableStateFlow<List<Device>>(emptyList())
    val devices: StateFlow<List<Device>> = _devices.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isOffline = MutableStateFlow(false)
    val isOffline: StateFlow<Boolean> = _isOffline.asStateFlow()

    private val _selectedDevice = MutableStateFlow<Device?>(null)
    val selectedDevice: StateFlow<Device?> = _selectedDevice.asStateFlow()

    fun selectDevice(device: Device) {
        _selectedDevice.value = device
    }

    init {
        // Load local cached devices immediately for fast/offline UI startup
        loadLocalDevices()
        fetchDevices()
    }

    private fun loadLocalDevices() {
        val localList = DeviceStorage.loadDevices(getApplication())
        if (localList.isNotEmpty() && _devices.value.isEmpty()) {
            _devices.value = localList
        }
    }

    // Fetch devices from remote database
    fun fetchDevices() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            // Display cached local data while network request is pending
            val localDevices = DeviceStorage.loadDevices(getApplication())
            if (localDevices.isNotEmpty()) {
                _devices.value = localDevices
            }

            // Fetch devices from remote database, with json error handling
            //AI generated>>
            try {
                val jsonElement = api.getDevicesJson()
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


                // When network request succeeds, update UI state and sync to local storage
                _isOffline.value = false
                _devices.value = remoteList
                DeviceStorage.saveDevices(getApplication(), remoteList)

            } catch (e: Exception) {
                // When offline, retain and display local storage
                _isOffline.value = true
                val cachedDevices = DeviceStorage.loadDevices(getApplication())
                _devices.value = cachedDevices

                if (cachedDevices.isEmpty()) {
                    _errorMessage.value = "Offline mode: No cached inventory available."
                } else {
                    _errorMessage.value = "Working offline (cached data)"
                }
            } finally {
                _isLoading.value = false
            }

            //AI generated<<
        }
    }

    // Add new device to remote database
    //AI generated>>
    fun addDevice(newDevice: Device) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            // 1. Save to local storage immediately so device is usable offline
            val updatedList = _devices.value + newDevice
            _devices.value = updatedList
            DeviceStorage.saveDevices(getApplication(), updatedList)

            // 2. Sync new device to remote database if connected
            try {
                val key = newDevice.id.ifEmpty { System.currentTimeMillis().toString() }
                api.addDevice(id = key, device = newDevice)
                _isOffline.value = false
            } catch (e: Exception) {
                _isOffline.value = true
                _errorMessage.value = "Device saved locally. Will sync when online."
            } finally {
                _isLoading.value = false
            }
        }
    }
    //AI generated<<

    // Delete device from remote database
    //AI generated>>
    fun deleteDevice(deviceToDelete: Device) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            // 1. Delete from local storage immediately so device is removed offline
            val updatedList = _devices.value.filter { dev ->
                if (deviceToDelete.id.isNotEmpty()) {
                    dev.id != deviceToDelete.id
                } else {
                    dev != deviceToDelete
                }
            }
            _devices.value = updatedList
            DeviceStorage.saveDevices(getApplication(), updatedList)

            // 2. Sync deletion to remote database if connected
            try {
                // Find key in remote database if possible or use ID
                val jsonElement = try { api.getDevicesJson() } catch (_: Exception) { null }
                var keyToDelete: String? = null

                if (jsonElement is JsonArray) {
                    for (i in 0 until jsonElement.size) {
                        val element = jsonElement[i]
                        if (element is JsonObject) {
                            try {
                                val device = FirebaseApiService.json.decodeFromJsonElement<Device>(element)
                                if (device.id == deviceToDelete.id || device == deviceToDelete) {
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
                                val device = FirebaseApiService.json.decodeFromJsonElement<Device>(value)
                                if (device.id == deviceToDelete.id || key == deviceToDelete.id || device == deviceToDelete) {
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
                    api.deleteDeviceById(keyToDelete)
                }

                _isOffline.value = false
            } catch (e: Exception) {
                _isOffline.value = true
                _errorMessage.value = "Deleted locally. Will sync when online."
            } finally {
                _isLoading.value = false
            }
        }
    }
    //AI generated<<

    //AI generated>>
    fun syncData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val currentLocal = DeviceStorage.loadDevices(getApplication())
                api.updateAllDevices(currentLocal)
                _isOffline.value = false
                fetchDevices()
            } catch (e: Exception) {
                _isOffline.value = true
                _errorMessage.value = "Sync failed: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    //AI generated<<
}