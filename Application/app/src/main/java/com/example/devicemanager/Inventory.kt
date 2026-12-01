package com.example.devicemanager

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.devicemanager.Models.Device

@Composable
fun inventoryScreen(
    devices: List<Device>,
    onNavigateToAddDevice: () -> Unit,
    onDeviceClick: (Device) -> Unit = {},
    modifier: Modifier = Modifier,
    onRetry: () -> Unit = {},
    errorMessage: String? = null
) {
    // Properties for the screen
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf("All") }

    // Filter the devices based on the search query and selected filter
    val filteredDevices = devices.filter { device ->
        val matchesSearch = searchQuery.isBlank() ||
                device.name.contains(searchQuery, ignoreCase = true) ||
                device.id.contains(searchQuery, ignoreCase = true) ||
                device.type.contains(searchQuery, ignoreCase = true)

        // Filter based on the selected condition
        val matchesFilter = when (selectedFilter) {
            "All" -> true
            else -> device.overallCondition.equals(selectedFilter, ignoreCase = true)
        }

        matchesSearch && matchesFilter
    }

    // Column for entire screen
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp, 42.dp, 24.dp, 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Header for page name and primary action
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Inventory", fontSize = 42.sp, fontWeight = FontWeight.Bold)
            Button(onClick = { onNavigateToAddDevice() }) { Text("+ Add Device") }
        }

        // Search box
        TextField(
            modifier = Modifier.fillMaxWidth(),
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search") },
            singleLine = true
        )

        // Filter buttons
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val filterOptions = listOf("All", "Critical", "Bad", "Good", "Excellent")
            filterOptions.forEach { filter ->
                if (selectedFilter == filter) {
                    Button(onClick = { selectedFilter = filter }) {
                        Text(filter)
                    }
                } else {
                    FilledTonalButton(onClick = { selectedFilter = filter }) {
                        Text(filter)
                    }
                }
            }
        }

        // Error message and retry button
        if (errorMessage != null && devices.isEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = errorMessage, color = Color.Red, modifier = Modifier.weight(1f))
                Button(onClick = onRetry) { Text("Retry") }
            }
        }

        // Column for main content (List of devices)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Column header
            Text("All Devices (${filteredDevices.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold)

            // List of the devices
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = filteredDevices,
                    key = { device -> device.id.ifEmpty { device.hashCode().toString() } }
                ) { device ->
                    DeviceCard(
                        device = device,
                        onClick = { onDeviceClick(device) }
                    )
                }
            }
        }
    }
}

@Composable
fun DeviceCard(
    device: Device,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(onClick = onClick) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Column for the text details of the device
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val badgeColor = when (device.overallCondition) {
                    "Critical", "Bad" -> Color.Red
                    "Fair" -> Color.Yellow
                    "Excellent", "Good" -> Color.Green
                    "New" -> Color.Blue
                    else -> Color.Gray
                }
                val textColor = if (device.overallCondition == "Fair" || device.overallCondition == "Excellent" || device.overallCondition == "Good") Color.Black else Color.White

                // Display the overall condition as a badge
                Badge(
                    containerColor = badgeColor,
                    contentColor = textColor
                ) {
                    Text(text = device.overallCondition.ifEmpty { "Unknown" })
                }

                Text(device.name, fontWeight = FontWeight.Bold)

                // Display the device ID and type if available
                Row {
                    Text(device.id)
                    if (device.type.isNotEmpty()) {
                        Text(" • ")
                        Text(device.type)
                    }
                    if (device.malfunction.isNotEmpty()) {
                        Text(" • ")
                        Text(device.malfunction)
                    }
                }
            }
        }
    }
}