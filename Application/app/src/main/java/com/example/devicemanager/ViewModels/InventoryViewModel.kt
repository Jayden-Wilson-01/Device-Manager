package com.example.devicemanager.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.devicemanager.Data.FirebaseApiService
import com.example.devicemanager.Models.Device
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement

//AI Generated
class InventoryViewModel : ViewModel() {

    private val api = FirebaseApiService.create()

    private val _devices = MutableStateFlow<List<Device>>(emptyList())
    val devices: StateFlow<List<Device>> = _devices.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _selectedDevice = MutableStateFlow<Device?>(null)
    val selectedDevice: StateFlow<Device?> = _selectedDevice.asStateFlow()

    fun selectDevice(device: Device) {
        _selectedDevice.value = device
    }

    init {
        fetchDevices()
    }

    fun fetchDevices() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val jsonElement = api.getDevicesJson()
                val fetchedList = mutableListOf<Device>()
                if (jsonElement != null) {
                    if (jsonElement is JsonArray) {
                        for (element in jsonElement) {
                            if (element is JsonObject) {
                                try {
                                    val device = FirebaseApiService.json.decodeFromJsonElement<Device>(element)
                                    fetchedList.add(device)
                                } catch (_: Exception) {}
                            }
                        }
                    } else if (jsonElement is JsonObject) {
                        for ((_, value) in jsonElement) {
                            if (value is JsonObject) {
                                try {
                                    val device = FirebaseApiService.json.decodeFromJsonElement<Device>(value)
                                    fetchedList.add(device)
                                } catch (_: Exception) {}
                            }
                        }
                    }
                }
                _devices.value = fetchedList
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load inventory: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addDevice(newDevice: Device) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val key = newDevice.id.ifEmpty { System.currentTimeMillis().toString() }
                api.addDevice(id = key, device = newDevice)
                fetchDevices()
            } catch (e: Exception) {
                _errorMessage.value = "Failed to add device: ${e.localizedMessage}"
                _isLoading.value = false
            }
        }
    }

    fun deleteDevice(deviceToDelete: Device) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                // 1. Fetch current Firebase JSON to locate the exact key for this device
                val jsonElement = api.getDevicesJson()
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

                // 2. Fetch updated inventory directly from database
                fetchDevices()
            } catch (e: Exception) {
                _errorMessage.value = "Failed to delete device: ${e.localizedMessage}"
                _isLoading.value = false
            }
        }
    }
}