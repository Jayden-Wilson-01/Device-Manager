package com.example.devicemanager

import android.bluetooth.BluetoothClass
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.devicemanager.Models.Device

//Properties for the screen
@Composable
fun viewDeviceScreen(
    device: Device,
    onDeleteDevice: (Device) -> Unit = {},
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
)
{
    //Colum for entire screen
    Column(modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(24.dp, 42.dp, 24.dp, 24.dp),
        verticalArrangement = Arrangement.spacedBy(64.dp),)
    {
        //Header for page name and primary action
        Row(modifier = Modifier
            .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically)
        {
            OutlinedButton(onClick = {onNavigateBack()}, ) {Text("<")} //Navigates back to inventory page
            Text(text = "View Device", fontSize = 48.sp)
        }

        //Column for device details
        Column(modifier = Modifier
            .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp))
        {
            Text("Device Information", fontWeight = FontWeight.Bold, fontSize = 24.sp)

            Row(modifier = Modifier, horizontalArrangement = Arrangement.spacedBy(8.dp))
            {
                Text("Name:", fontWeight = FontWeight.Bold)
                Text(device.name)
            }


            Row(modifier = Modifier, horizontalArrangement = Arrangement.spacedBy(8.dp))
            {
                Text("Id:", fontWeight = FontWeight.Bold)
                Text(device.id)
            }

            Row(modifier = Modifier, horizontalArrangement = Arrangement.spacedBy(8.dp))
            {
                Text("Type:", fontWeight = FontWeight.Bold)
                Text(device.type)
            }
        }

        //Column for device condition
        Column(modifier = Modifier
            .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp))
        {
            Text("Device Condition", fontWeight = FontWeight.Bold, fontSize = 24.sp)

            Row(modifier = Modifier, horizontalArrangement = Arrangement.spacedBy(8.dp))
            {
                Text("Overall:", fontWeight = FontWeight.Bold)
                Text(device.overallCondition)
            }


            Row(modifier = Modifier, horizontalArrangement = Arrangement.spacedBy(8.dp))
            {
                Text("Cosmetic:", fontWeight = FontWeight.Bold)
                Text(device.cosmeticCondition)
            }

            Row(modifier = Modifier, horizontalArrangement = Arrangement.spacedBy(8.dp))
            {
                Text("Malfunction:", fontWeight = FontWeight.Bold)
                Text(device.malfunction)
            }
        }

        //delete and cancel buttons for additional functionality
        Column(modifier = Modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                modifier = modifier.fillMaxWidth(),
                onClick = {
                    onDeleteDevice(device)
                    onNavigateBack() },
            ) { Text("Delete") }
            FilledTonalButton(
                modifier = modifier.fillMaxWidth(),
                onClick = { onNavigateBack() },
            ) { Text("Cancel") }
        }
    }
}