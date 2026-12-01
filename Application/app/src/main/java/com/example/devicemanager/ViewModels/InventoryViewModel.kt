package com.example.devicemanager.ViewModels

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

//AI Generated
class InventoryViewModel(application: Application) : AndroidViewModel(application) {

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

            // Seed/Load from local devices.json first so devices are available immediately
            val localDevices = DeviceStorage.loadDevices(getApplication())
            if (localDevices.isNotEmpty()) {
                _devices.value = localDevices
            }

            try {
                val response = api.getDevices()?.filterNotNull()
                if (!response.isNullOrEmpty()) {
                    _devices.value = response
                    DeviceStorage.saveDevices(getApplication(), response)
                }
            } catch (e: Exception) {
                if (_devices.value.isEmpty()) {
                    _errorMessage.value = "Failed to load inventory: ${e.localizedMessage}"
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addDevice(newDevice: Device) {
        viewModelScope.launch {
            _errorMessage.value = null
            val updatedList = _devices.value + newDevice
            _devices.value = updatedList
            DeviceStorage.saveDevices(getApplication(), updatedList)

            try {
                val nextIndex = _devices.value.size - 1
                api.addDeviceAtIndex(index = nextIndex, device = newDevice)
            } catch (_: Exception) {
            }
        }
    }
}