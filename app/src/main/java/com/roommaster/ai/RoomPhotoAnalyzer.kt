package com.roommaster.ai

import android.graphics.BitmapFactory
import java.io.File

data class RoomPhotoAnalysis(
    val width: Int,
    val height: Int,
    val aspectRatio: Float,
    val megapixels: Float
)

object RoomPhotoAnalyzer {
    fun analyze(file: File): RoomPhotoAnalysis {
        if (!file.exists() || file.length() == 0L) {
            throw IllegalArgumentException("Photo file is missing or empty")
        }
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, options)
        val width = options.outWidth
        val height = options.outHeight
        if (width <= 0 || height <= 0) {
            throw IllegalArgumentException("Unsupported or corrupted image file")
        }
        return RoomPhotoAnalysis(
            width = width,
            height = height,
            aspectRatio = width.toFloat() / height.toFloat(),
            megapixels = (width.toLong() * height.toLong()) / 1_000_000f
        )
    }
}
