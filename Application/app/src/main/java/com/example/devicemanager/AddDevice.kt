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
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.input.rememberTextFieldState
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
import androidx.navigation.NavController

@Composable
fun addDeviceScreen(navController: NavController, modifier : Modifier = Modifier)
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
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically)
        {
            OutlinedButton(onClick = {TODO()}, ) {Text("<")}
            Text(text = "Inventory", fontSize = 48.sp)
        }

        //Column for device details
        Column(modifier = Modifier
            .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp))
        {

            //Header
            Column()
            {
                Text("Device Information")
                Text("Add hardware and record its condition. * Required fields")
            }


            //Input fields
            Column(modifier = Modifier, verticalArrangement = Arrangement.spacedBy(12.dp))
            {
                //Device name
                OutlinedTextField(modifier = Modifier
                    .fillMaxWidth(),
                    state = rememberTextFieldState(),
                    label = { Text("Device name *") }
                )

                //Device id
                OutlinedTextField(modifier = Modifier
                    .fillMaxWidth(),
                    state = rememberTextFieldState(),
                    label = { Text("Device id *") }
                )

                var selectedDeviceType by rememberSaveable { mutableStateOf("Laptop") }
                DeviceTypeRadioGroup(selectedOption = selectedDeviceType, onOptionSelected = {selectedDeviceType = it})

            }
        }

        //Button isn't needed as there will be a lazy column where when the user scrolls more items are loaded
        //Button(onClick = {}, modifier = modifier.fillMaxWidth()) {Text("Load More")}
    }
}

@Composable
fun DeviceTypeRadioGroup(
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val deviceOptions = listOf("Laptop", "Phone", "Console", "Peripheral", "Printer", "Other")

    // selectableGroup() is critical for accessibility (TalkBack) to announce position in the list
    Column(modifier = modifier.selectableGroup().border(width = 1.dp, color = Color.Red)) {
        deviceOptions.forEach { text ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp) // Recommended minimum touch target height
                    .selectable(
                        selected = (text == selectedOption),
                        onClick = { onOptionSelected(text) },
                        role = Role.RadioButton
                    )
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = (text == selectedOption),
                    onClick = null // Handled by the parent Row's .selectable modifier
                )
                Text(
                    text = text,
                    modifier = Modifier.padding(start = 16.dp)
                )
            }
        }
    }
}