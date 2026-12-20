package com.roommaster.ai

import android.content.ContentResolver
import android.graphics.BitmapFactory
import android.net.Uri

data class RoomPhotoAnalysis(
    val width: Int,
    val height: Int,
    val aspectRatio: Float,
    val megapixels: Float
)

object RoomPhotoAnalyzer {
    fun analyze(resolver: ContentResolver, uri: Uri): RoomPhotoAnalysis {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: throw IllegalStateException("Cannot open photo")
        val width = options.outWidth
        val height = options.outHeight
        if (width <= 0 || height <= 0) throw IllegalArgumentException("Unsupported image")
        return RoomPhotoAnalysis(
            width = width,
            height = height,
            aspectRatio = width.toFloat() / height.toFloat(),
            megapixels = (width.toLong() * height.toLong()) / 1_000_000f
        )
    }
}
