package com.roommaster.ai

import org.json.JSONObject
import java.io.File

data class RoomProject(
    val id: String,
    val roomType: String,
    val style: String,
    val palette: String,
    val notes: String,
    val imageName: String,
    val imageWidth: Int,
    val imageHeight: Int,
    val imageBytes: Long,
    val createdAt: Long,
    val furnitureMustBePreserved: Boolean = true,
    val alternatives: Int = 2
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("roomType", roomType)
        put("style", style)
        put("palette", palette)
        put("notes", notes)
        put("imageName", imageName)
        put("imageWidth", imageWidth)
        put("imageHeight", imageHeight)
        put("imageBytes", imageBytes)
        put("createdAt", createdAt)
        put("furnitureMustBePreserved", furnitureMustBePreserved)
        put("alternatives", alternatives)
    }

    companion object {
        fun fromJson(json: JSONObject) = RoomProject(
            id = json.optString("id"),
            roomType = json.optString("roomType"),
            style = json.optString("style"),
            palette = json.optString("palette"),
            notes = json.optString("notes"),
            imageName = json.optString("imageName"),
            imageWidth = json.optInt("imageWidth"),
            imageHeight = json.optInt("imageHeight"),
            imageBytes = json.optLong("imageBytes"),
            createdAt = json.optLong("createdAt"),
            furnitureMustBePreserved = json.optBoolean("furnitureMustBePreserved", true),
            alternatives = json.optInt("alternatives", 2)
        )
    }
}
