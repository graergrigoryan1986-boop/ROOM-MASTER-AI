package com.roommaster.ai

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class RoomProjectRepository(private val context: Context) {
    private val root = File(context.filesDir, "room-projects").apply { mkdirs() }

    fun save(
        sourceFile: File,
        roomType: String,
        style: String,
        palette: String,
        notes: String,
        imageWidth: Int,
        imageHeight: Int
    ): RoomProject {
        val id = UUID.randomUUID().toString()
        val folder = File(root, id).apply { mkdirs() }
        val image = File(folder, "room-photo")
        if (!sourceFile.exists() || sourceFile.length() == 0L) {
            throw IllegalStateException("Selected photo file is missing or empty")
        }
        sourceFile.inputStream().use { input ->
            FileOutputStream(image).use { output -> input.copyTo(output) }
        }

        val project = RoomProject(
            id = id,
            roomType = roomType,
            style = style,
            palette = palette,
            notes = notes,
            imageName = image.name,
            imageWidth = imageWidth,
            imageHeight = imageHeight,
            imageBytes = image.length(),
            createdAt = System.currentTimeMillis()
        )
        File(folder, "project.json").writeText(project.toJson().toString(2))
        return project
    }

    fun list(): List<RoomProject> = root.listFiles()
        ?.filter { it.isDirectory }
        ?.mapNotNull { folder ->
            runCatching {
                RoomProject.fromJson(JSONObject(File(folder, "project.json").readText()))
            }.getOrNull()
        }
        ?.sortedByDescending { it.createdAt }
        ?: emptyList()

    fun imageFor(project: RoomProject): File = File(File(root, project.id), project.imageName)
}
