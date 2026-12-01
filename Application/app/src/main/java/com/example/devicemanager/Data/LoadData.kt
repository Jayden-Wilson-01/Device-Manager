package com.example.devicemanager.Data

import android.content.Context
import com.example.devicemanager.Models.Device
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object DeviceStorage {
    private const val FILE_NAME = "devices.json"

    // Loads devices from writable internal storage, or seeds from assets if it doesn't exist yet
    fun loadDevices(context: Context): List<Device> {
        val internalFile = File(context.filesDir, FILE_NAME)

        val jsonString = if (internalFile.exists()) {
            internalFile.readText()
        } else {
            // Seed from read-only assets on first launch if present, or return empty JSON array
            try {
                val assetText = context.assets.open(FILE_NAME).bufferedReader().use { it.readText() }
                internalFile.writeText(assetText)
                assetText
            } catch (_: Exception) {
                "[]"
            }
        }

        return parseJsonToDevices(jsonString)
    }

    // Converts a List<Device> into JSON and writes it to internal storage
    fun saveDevices(context: Context, devices: List<Device>) {
        val jsonArray = JSONArray()
        devices.forEach { device ->
            val jsonObj = JSONObject().apply {
                put("id", device.id)
                put("name", device.name)
                put("type", device.type)
                put("overallCondition", device.overallCondition)
                put("cosmeticCondition", device.cosmeticCondition)
                put("malfunction", device.malfunction)
            }
            jsonArray.put(jsonObj)
        }
        val internalFile = File(context.filesDir, FILE_NAME)
        internalFile.writeText(jsonArray.toString(2))
    }

    // Parses a JSON string into a List<Device>
    private fun parseJsonToDevices(jsonString: String): List<Device> {
        val list = mutableListOf<Device>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val item = jsonArray.getJSONObject(i)
                list.add(
                    Device(
                        id = item.optString("id", ""),
                        name = item.optString("name", ""),
                        type = item.optString("type", ""),
                        overallCondition = item.optString("overallCondition", "Good"),
                        cosmeticCondition = item.optString("cosmeticCondition", ""),
                        malfunction = item.optString("malfunction", "")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }
}