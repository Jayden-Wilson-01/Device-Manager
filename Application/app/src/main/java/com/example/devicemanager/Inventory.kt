package com.example.devicemanager

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.devicemanager.Models.Device
import androidx.compose.foundation.lazy.items

@Composable
fun inventoryScreen(devices: List<Device>, onNavigateToAddDevice: () -> Unit, modifier : Modifier = Modifier)
{
    //Colum for entire screen
    Column(modifier = Modifier
        .fillMaxSize()
        .padding(24.dp, 42.dp, 24.dp, 24.dp),
        verticalArrangement = Arrangement.spacedBy(32.dp))
    {
        //Header for page name and primary action
        Row(modifier = Modifier
            .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically)
        {
            Text(text = "Inventory", fontSize = 48.sp)
            Button(onClick = {onNavigateToAddDevice()}, ) {Text("+ Add Device")}
        }

        //Search box
        TextField(modifier = Modifier
            .fillMaxWidth(),
            state = rememberTextFieldState(),
            label = { Text("Search") }
        )

        //Filter buttons
        FlowRow(modifier = Modifier
            .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp))
        {
            Button(onClick = {TODO()}, ) {Text("All")}
            FilledTonalButton(onClick = {TODO()}, ) {Text("Critical")}
            FilledTonalButton(onClick = {TODO()}, ) {Text("Bad")}
            FilledTonalButton(onClick = {TODO()}, ) {Text("Good")}
            FilledTonalButton(onClick = {TODO()}, ) {Text("Excellent")}
        }

        //Column for main content (List of devices)
        Column(modifier = Modifier
            .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp))
        {
            //Column header
            Text("All Devices", fontSize = 16.sp, fontWeight = FontWeight.Bold)

            //Todo: this is to be a lazy column
            //List of the devices
            LazyColumn(modifier = modifier
                .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp))
            {
                items(
                    items = devices,
                    key = { device -> device.id }
                )
                {
                    device -> DeviceCard(device = device)
                }
            }
        }

        //Button isn't needed as there will be a lazy column where when the user scrolls more items are loaded
        //Button(onClick = {}, modifier = modifier.fillMaxWidth()) {Text("Load More")}
    }
}

@Composable
fun DeviceCard(device: Device, modifier: Modifier = Modifier)
{
    Card(onClick = {})
    {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        )
        {
            //Column for the text details of the device
            Column(verticalArrangement = Arrangement.spacedBy(10.dp))
            {
                if(device.overallCondition == "Critical" || device.overallCondition == "Bad")
                {
                    Badge(
                        containerColor = Color.Red,
                        contentColor = Color.White
                    ) {
                        Text(text = device.overallCondition)
                    }
                }

                else if(device.overallCondition == "Fair")
                {
                    Badge(
                        containerColor = Color.Yellow,
                        contentColor = Color.Black
                    ) {
                        Text(text = device.overallCondition)
                    }
                }

                else if(device.overallCondition == "Excellent" || device.overallCondition == "Good")
                {
                    Badge(
                        containerColor = Color.Green,
                        contentColor = Color.Black
                    ) {
                        Text(text = device.overallCondition)
                    }
                }

                else if(device.overallCondition == "New")
                {
                    Badge(
                        containerColor = Color.Blue,
                        contentColor = Color.White
                    ) {
                        Text(text = device.overallCondition)
                    }
                }
                else
                {
                    Badge(
                        containerColor = Color.Gray,
                        contentColor = Color.White
                    ) {
                        Text(text = device.overallCondition)
                    }
                }

                Text(device.name, fontWeight = FontWeight.Bold)

                Row()
                {
                    Text(device.id)
                    Text(" • ")
                    Text(device.type)
                    Text(" • ")
                    Text(device.malfunction)
                }
            }

            Row()
            {
                TextButton(onClick = { TODO() }) { Text(">") }
            }
        }
    }
}