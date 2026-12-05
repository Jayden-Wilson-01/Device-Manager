package com.example.devicemanager.Models

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

//Class for the device
@Serializable
@Entity(tableName = "devices")
data class Device(
    @PrimaryKey
    val id: String = "",
    val name: String = "",
    val type: String = "",
    val overallCondition: String = "",
    val cosmeticCondition: String = "",
    val malfunction: String = ""
)