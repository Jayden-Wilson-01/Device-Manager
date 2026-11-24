package com.example.devicemanager.Models
import androidx.room3.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
data class Device(
    @PrimaryKey
    val id: String = "",
    val name: String = "",
    val type: String = "",
    val overallCondition: String = "",
    val cosmeticCondition: String = "",
    val malfunction: String = ""
)