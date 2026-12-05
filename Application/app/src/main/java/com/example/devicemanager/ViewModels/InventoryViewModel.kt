package com.example.devicemanager.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.devicemanager.Data.AppDatabase
import com.example.devicemanager.Data.DeviceRepository
import com.example.devicemanager.Data.FirebaseApiService
import com.example.devicemanager.Data.NetworkObserver
import com.example.devicemanager.Models.Device
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class InventoryViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = DeviceRepository(
        deviceDao = database.deviceDao(),
        apiService = FirebaseApiService.create(),
        context = application
    )

    private val networkObserver = NetworkObserver(application) {
        // Automatically sync when internet connection is regained
        syncData()
    }

    // Room database is the Single Source of Truth for the UI
    val devices: StateFlow<List<Device>> = repository.allDevices.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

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
        networkObserver.register()
        viewModelScope.launch {
            repository.seedInitialDataIfNeeded()
            fetchDevices()
        }
    }

    override fun onCleared() {
        super.onCleared()
        networkObserver.unregister()
    }

    // Fetch devices from remote database and sync with Room
    fun fetchDevices() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            val result = repository.fetchAndSyncRemoteDevices()
            if (result.isSuccess) {
                _isOffline.value = false
            } else {
                _isOffline.value = true
                if (devices.value.isEmpty()) {
                    _errorMessage.value = "Offline mode: No cached inventory available."
                } else {
                    _errorMessage.value = "Working offline (cached data in Room)"
                }
            }
            _isLoading.value = false
        }
    }

    // Add new device to Room local DB first, then sync to remote API
    fun addDevice(newDevice: Device) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            val result = repository.addDevice(newDevice)
            if (result.isSuccess) {
                _isOffline.value = false
            } else {
                _isOffline.value = true
                _errorMessage.value = "Device saved locally in Room. Will sync when online."
            }
            _isLoading.value = false
        }
    }

    // Delete device from Room local DB first, then sync deletion to remote API
    fun deleteDevice(deviceToDelete: Device) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            val result = repository.deleteDevice(deviceToDelete)
            if (result.isSuccess) {
                _isOffline.value = false
            } else {
                _isOffline.value = true
                _errorMessage.value = "Deleted locally from Room. Will sync when online."
            }
            _isLoading.value = false
        }
    }

    // Sync local Room data to remote and update local with remote
    fun syncData() {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.syncData()
            if (result.isSuccess) {
                _isOffline.value = false
                _errorMessage.value = null
            } else {
                _isOffline.value = true
                _errorMessage.value = "Sync failed: ${result.exceptionOrNull()?.localizedMessage}"
            }
            _isLoading.value = false
        }
    }
}
