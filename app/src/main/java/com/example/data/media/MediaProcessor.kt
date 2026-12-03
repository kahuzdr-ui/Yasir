package com.example.data.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.InputStream
import kotlin.math.max
import kotlin.math.roundToInt

class MediaProcessor(private val context: Context) {

    suspend fun processVideo(
        uri: Uri,
        onProgress: (Float) -> Unit
    ): Result<ExtractedVideoData> = withContext(Dispatchers.IO) {
        try {
            onProgress(0.08f)
            val (displayName, sizeBytes) = queryFileMeta(uri, defaultName = "selected_video.mp4")

            if (sizeBytes > MediaLimits.MAX_VIDEO_SIZE_BYTES) {
                return@withContext Result.failure(MediaValidationException(MediaValidationError.VIDEO_TOO_LARGE))
            }

            onProgress(0.18f)
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)

                val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: 0L
                if (durationMs <= 0L) {
                    return@withContext Result.failure(MediaValidationException(MediaValidationError.VIDEO_UNREADABLE))
                }
                if (durationMs > MediaLimits.MAX_VIDEO_DURATION_MS) {
                    return@withContext Result.failure(MediaValidationException(MediaValidationError.VIDEO_TOO_LONG))
                }

                val rawWidth = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
                    ?.toIntOrNull() ?: 0
                val rawHeight = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                    ?.toIntOrNull() ?: 0
                val rotation = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)
                    ?.toIntOrNull() ?: 0

                val (width, height) = if (rotation == 90 || rotation == 270) {
                    rawHeight to rawWidth
                } else {
                    rawWidth to rawHeight
                }

                val fractions = listOf(0.05f, 0.25f, 0.50f, 0.75f, 0.92f)
                val frames = mutableListOf<VideoFrame>()

                fractions.forEachIndexed { index, fraction ->
                    coroutineContext.ensureActive()
                    val timeMs = (durationMs * fraction).toLong().coerceIn(0L, durationMs)
                    val timeUs = timeMs * 1000L
                    val rawFrame = extractScaledFrame(retriever, timeUs)
                    if (rawFrame != null) {
                        val resized = downscaleBitmap(rawFrame, MediaLimits.TARGET_FRAME_MAX_DIM)
                        if (resized !== rawFrame) {
                            rawFrame.recycle()
                        }
                        val secLabel = String.format("%.1fs", timeMs / 1000f)
                        frames.add(
                            VideoFrame(
                                timestampMs = timeMs,
                                label = secLabel,
                                bitmap = resized
                            )
                        )
                    }
                    val progress = 0.22f + ((index + 1).toFloat() / fractions.size) * 0.78f
                    onProgress(progress.coerceIn(0f, 1f))
                }

                if (frames.isEmpty()) {
                    return@withContext Result.failure(
                        MediaValidationException(MediaValidationError.NO_FRAMES_EXTRACTED)
                    )
                }

                Result.success(
                    ExtractedVideoData(
                        uri = uri,
                        displayName = displayName,
                        sizeBytes = sizeBytes,
                        durationMs = durationMs,
                        width = width,
                        height = height,
                        frames = frames
                    )
                )
            } finally {
                runCatching { retriever.release() }
            }
        } catch (e: MediaValidationException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(MediaValidationException(MediaValidationError.VIDEO_UNREADABLE))
        }
    }

    suspend fun processPhoto(
        uri: Uri,
        onProgress: (Float) -> Unit
    ): Result<FaceReferencePhoto> = withContext(Dispatchers.IO) {
        try {
            onProgress(0.15f)
            val (displayName, sizeBytes) = queryFileMeta(uri, defaultName = "face_reference.jpg")

            if (sizeBytes > MediaLimits.MAX_PHOTO_SIZE_BYTES) {
                return@withContext Result.failure(MediaValidationException(MediaValidationError.PHOTO_TOO_LARGE))
            }

            onProgress(0.4f)
            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            } ?: return@withContext Result.failure(MediaValidationException(MediaValidationError.PHOTO_UNREADABLE))

            if (boundsOptions.outWidth <= 0 || boundsOptions.outHeight <= 0) {
                return@withContext Result.failure(MediaValidationException(MediaValidationError.PHOTO_UNREADABLE))
            }

            val sampleSize = calculateInSampleSize(
                boundsOptions.outWidth,
                boundsOptions.outHeight,
                MediaLimits.TARGET_PHOTO_MAX_DIM
            )

            onProgress(0.7f)
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decodedBitmap = context.contentResolver.openInputStream(uri)?.use { stream: InputStream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: return@withContext Result.failure(MediaValidationException(MediaValidationError.PHOTO_UNREADABLE))

            val finalBitmap = downscaleBitmap(decodedBitmap, MediaLimits.TARGET_PHOTO_MAX_DIM)
            if (finalBitmap !== decodedBitmap) {
                decodedBitmap.recycle()
            }

            onProgress(1.0f)
            // Only clean pixel Bitmap is kept in memory; EXIF GPS/device metadata is never retained.
            Result.success(
                FaceReferencePhoto(
                    uri = uri,
                    displayName = displayName,
                    sizeBytes = sizeBytes,
                    width = finalBitmap.width,
                    height = finalBitmap.height,
                    bitmap = finalBitmap,
                    exifMetadataStripped = true
                )
            )
        } catch (e: MediaValidationException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(MediaValidationException(MediaValidationError.PHOTO_UNREADABLE))
        }
    }

    private fun extractScaledFrame(retriever: MediaMetadataRetriever, timeUs: Long): Bitmap? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            runCatching {
                val frame = retriever.getScaledFrameAtTime(
                    timeUs,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                    MediaLimits.TARGET_FRAME_MAX_DIM,
                    MediaLimits.TARGET_FRAME_MAX_DIM
                )
                if (frame != null) return frame
            }
        }
        return retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            ?: retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST)
    }

    private fun queryFileMeta(uri: Uri, defaultName: String): Pair<String, Long> {
        var name = defaultName
        var size = 0L
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIndex >= 0) {
                    name = cursor.getString(nameIndex) ?: defaultName
                }
                if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                    size = cursor.getLong(sizeIndex)
                }
            }
        }
        if (size <= 0L) {
            runCatching {
                context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                    if (afd.length > 0L) size = afd.length
                }
            }
        }
        return name to size
    }

    private fun downscaleBitmap(bitmap: Bitmap, maxDim: Int): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxDim || largest <= 0) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val targetW = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
        val targetH = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    private fun calculateInSampleSize(width: Int, height: Int, reqMax: Int): Int {
        var inSampleSize = 1
        val largest = max(width, height)
        while ((largest / inSampleSize) > reqMax * 2) {
            inSampleSize *= 2
        }
        return inSampleSize
    }
}
