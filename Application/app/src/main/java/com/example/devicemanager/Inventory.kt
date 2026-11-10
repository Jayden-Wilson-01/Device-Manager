package com.example.devicemanager

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController

@Composable
fun inventoryScreen(navController: NavController, modifier : Modifier = Modifier)
{
    Row(modifier = Modifier.fillMaxWidth().background(Color.Red), horizontalArrangement = Arrangement.SpaceBetween)
    {
        Text(text = "Inventory")
        OutlinedButton(onClick = {TODO()}) {Text("+ Add Device")}
    }
}