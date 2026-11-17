package com.example.devicemanager.ViewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.devicemanager.Data.DeviceStorage
import com.example.devicemanager.Models.Device
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class InventoryViewModel(application: Application) : AndroidViewModel(application) {

    private val devicesList = MutableStateFlow<List<Device>>(emptyList())
    val devices: StateFlow<List<Device>> = devicesList.asStateFlow()

    init {
        // Load initial devices from JSON when ViewModel is created
        devicesList.value = DeviceStorage.loadDevices(getApplication())
    }

    fun addDevice(newDevice: Device) {
        val updatedList = devicesList.value + newDevice
        devicesList.value = updatedList
        // Persist updated list to devices.json in internal storage
        DeviceStorage.saveDevices(getApplication(), updatedList)
    }
}