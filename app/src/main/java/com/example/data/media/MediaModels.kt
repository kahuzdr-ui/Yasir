package com.example.data.media

import android.graphics.Bitmap
import android.net.Uri

object MediaLimits {
    const val MAX_VIDEO_SIZE_BYTES = 100L * 1024L * 1024L // 100 MB
    const val MAX_VIDEO_DURATION_MS = 120_000L // 120 seconds (2 min)
    const val MAX_PHOTO_SIZE_BYTES = 15L * 1024L * 1024L // 15 MB
    const val TARGET_FRAME_MAX_DIM = 720
    const val TARGET_PHOTO_MAX_DIM = 1024
}

data class VideoFrame(
    val timestampMs: Long,
    val label: String,
    val bitmap: Bitmap
)

data class ExtractedVideoData(
    val uri: Uri,
    val displayName: String,
    val sizeBytes: Long,
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val frames: List<VideoFrame>
) {
    val sizeMb: Float get() = sizeBytes / (1024f * 1024f)
    val durationSeconds: Int get() = ((durationMs + 500L) / 1000L).toInt().coerceAtLeast(1)
    val resolutionLabel: String get() = if (width > 0 && height > 0) "${width}×${height}" else "HD"
    val aspectRatioLabel: String
        get() = when {
            width <= 0 || height <= 0 -> "16:9 widescreen"
            height > width -> "9:16 vertical portrait"
            width == height -> "1:1 square"
            else -> "16:9 cinematic landscape"
        }
}

data class FaceReferencePhoto(
    val uri: Uri,
    val displayName: String,
    val sizeBytes: Long,
    val width: Int,
    val height: Int,
    val bitmap: Bitmap,
    val exifMetadataStripped: Boolean = true
) {
    val sizeMb: Float get() = sizeBytes / (1024f * 1024f)
}

enum class MediaValidationError {
    VIDEO_TOO_LARGE,
    VIDEO_TOO_LONG,
    VIDEO_UNREADABLE,
    NO_FRAMES_EXTRACTED,
    PHOTO_TOO_LARGE,
    PHOTO_UNREADABLE
}

class MediaValidationException(val errorType: MediaValidationError) : Exception(errorType.name)
