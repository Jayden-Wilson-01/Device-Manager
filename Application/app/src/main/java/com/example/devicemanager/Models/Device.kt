package com.example.devicemanager.Models

import kotlinx.serialization.Serializable

//Class for the device
@Serializable
data class Device(
    val id: String = "",
    val name: String = "",
    val type: String = "",
    val overallCondition: String = "",
    val cosmeticCondition: String = "",
    val malfunction: String = ""
)