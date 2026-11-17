package com.example.devicemanager.Models

data class Device(
    val id: String,
    val name: String,
    val type: String,
    val overallCondition: String = "Good",
    val cosmeticCondition: String = "Scratches",
    val malfunction: String = "Battery"
)