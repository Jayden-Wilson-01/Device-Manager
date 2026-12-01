package com.example.devicemanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.devicemanager.viewModels.InventoryViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()

            val inventoryViewModel: InventoryViewModel = viewModel()
            val devices by inventoryViewModel.devices.collectAsState()
            val errorMessage by inventoryViewModel.errorMessage.collectAsState()
            val selectedDevice by inventoryViewModel.selectedDevice.collectAsState()

            NavHost(navController = navController, startDestination = "inventoryScreen")
            {
                composable("inventoryScreen")
                {
                    inventoryScreen(
                        devices = devices,
                        errorMessage = errorMessage,
                        onRetry = { inventoryViewModel.fetchDevices() },
                        onNavigateToAddDevice = { navController.navigate("addDeviceScreen") },
                        onDeviceClick = { device ->
                            inventoryViewModel.selectDevice(device)
                            navController.navigate("viewDeviceScreen")
                        }
                    )
                }

                composable("addDeviceScreen")
                {
                    addDeviceScreen(
                        onAddDevice = { newDevice -> inventoryViewModel.addDevice(newDevice)
                        },
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable("viewDeviceScreen")
                {
                    selectedDevice?.let { device ->
                        viewDeviceScreen(
                            device = device,
                            onDeleteDevice = { deviceToDelete ->
                                inventoryViewModel.deleteDevice(deviceToDelete)
                            },
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}