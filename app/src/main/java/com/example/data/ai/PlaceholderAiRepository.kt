package com.example.data.ai

import android.graphics.Bitmap
import android.graphics.Color
import com.example.data.media.ExtractedVideoData
import com.example.data.media.FaceReferencePhoto
import kotlinx.coroutines.delay

/**
 * Sample / Placeholder AI Repository used when Firebase AI Logic is not enabled.
 * Reads genuine local metadata and frame luminance/color temperature from the user's
 * extracted frames to build clearly labeled sample preview responses.
 */
class PlaceholderAiRepository : AiRepository {
    override val isLiveAiConnected: Boolean = false

    override suspend fun analyzeAndGeneratePrompts(
        video: ExtractedVideoData,
        faceReference: FaceReferencePhoto?,
        onStageProgress: (AnalysisStage, Float) -> Unit
    ): Result<AiPromptPackage> {
        if (video.frames.isEmpty()) {
            return Result.failure(IllegalStateException("No video frames available for analysis."))
        }

        onStageProgress(AnalysisStage.VALIDATING_MEDIA, 0.2f)
        delay(350)

        onStageProgress(AnalysisStage.PREPARING_FRAMES, 0.45f)
        val visualStats = inspectFrameVisuals(video.frames.map { it.bitmap })
        delay(400)

        onStageProgress(AnalysisStage.ANALYZING_VISUALS, 0.75f)
        val durationSec = video.durationSeconds
        val resolution = video.resolutionLabel
        val aspect = video.aspectRatioLabel
        val frameCount = video.frames.size

        val lightingTone = when {
            visualStats.averageLuminance < 75f -> "Low-key moody contrast with deep shadows and selective rim highlights"
            visualStats.averageLuminance > 170f -> "High-key bright natural daylight with soft highlight roll-off"
            else -> "Balanced cinematic contrast with rich mid-tones and natural dynamic range"
        }

        val colorMood = when {
            visualStats.warmthBias > 12f -> "warm golden-amber color grading"
            visualStats.warmthBias < -12f -> "cool slate-blue atmospheric tint"
            else -> "neutral filmic color palette"
        }

        val faceCharText = if (faceReference != null) {
            "[Sample AI Preview] Reference subject loaded (${faceReference.width}×${faceReference.height} portrait) alongside $frameCount extracted frames. Instructs model to align wardrobe continuity and preserve the person's recognizable facial appearance."
        } else {
            "[Sample AI Preview] Primary subject detected across $frameCount sampled keyframes (${video.displayName}). Styled wardrobe and silhouette remain consistent from opening to closing frame."
        }

        val analysis = VideoAnalysisResult(
            charactersAndClothing = faceCharText,
            sceneAndBackground = "[Sample AI Preview] $aspect environment captured at $resolution. Foreground subject separated from layered background depth across ${durationSec}s sequence.",
            cameraAnglesAndMovement = "[Sample AI Preview] Smooth eye-level tracking shot with subtle push-in transitions across $frameCount temporal checkpoints (0s to ${durationSec}s).",
            lightingAndAtmosphere = "[Sample AI Preview] $lightingTone paired with $colorMood (measured average frame luminance: ${visualStats.averageLuminance.toInt()}/255).",
            actionsAndExpressions = "[Sample AI Preview] Continuous natural motion and poised facial expressions tracked from opening frame (${video.frames.first().label}) through closing frame (${video.frames.last().label}).",
            durationAndVisualStyle = "[Sample AI Preview] ${durationSec}s clip • $resolution ($aspect) • ${String.format("%.1f", video.sizeMb)} MB • Crisp cinematic motion blur and stabilized framing.",
            isSamplePreview = true
        )

        delay(400)
        onStageProgress(AnalysisStage.COMPOSING_PROMPTS, 1.0f)

        val faceRefInstruction = if (faceReference != null) {
            "Identity Reference: Use the attached personal reference photo (${faceReference.displayName}) as a visual identity guide to preserve the person's recognizable facial structure, hairstyle, and overall likeness across shots (identity reference only; exact preservation is not guaranteed)."
        } else {
            ""
        }

        val fullPrompt = buildString {
            appendLine("[SAMPLE PREVIEW — Connect Firebase AI Logic for live Gemini video & photo analysis]")
            appendLine()
            appendLine("Cinematic ${durationSec}-second $aspect video rendered in sharp $resolution quality. ")
            appendLine("Scene & Atmosphere: $lightingTone with $colorMood, rich depth of field, and finely textured background layers.")
            appendLine("Camera & Motion: Fluid gimbal tracking shot beginning at a medium framing and gliding smoothly into an expressive close-medium angle with natural 24fps filmic motion blur.")
            appendLine("Subject & Action: Expressive subject performing natural, unhurried movement with authentic posture and continuous wardrobe details throughout the ${durationSec}-second sequence.")
            if (faceRefInstruction.isNotBlank()) {
                appendLine()
                appendLine(faceRefInstruction)
            }
        }.trim()

        val googleFlowPrompt = buildString {
            appendLine("[SAMPLE GOOGLE FLOW PREVIEW — Connect Firebase AI Logic for live Gemini generation]")
            appendLine()
            appendLine("SCENE: $aspect cinematic composition at $resolution, featuring $lightingTone and $colorMood.")
            appendLine("CAMERA MOVEMENT: Controlled dolly-in and subtle parallax tracking over ${durationSec} seconds, keeping the focal subject centered and tack-sharp.")
            appendLine("CHARACTER CONSISTENCY: Maintain consistent clothing, hair silhouette, skin tone, and lighting response across all ${frameCount} beat transitions.")
            if (faceReference != null) {
                appendLine("FACE REFERENCE: Reference the uploaded portrait as an identity anchor to preserve the subject's recognizable appearance throughout the Flow clip (note: preserves recognizable likeness as a reference guide without guaranteeing identical facial replication).")
            }
            appendLine("VISUAL DETAILS: Fine film grain, realistic specular highlights, natural shadow falloff, stabilized frame edges, no warping or temporal flicker.")
        }.trim()

        val titleBase = video.displayName.substringBeforeLast('.').take(28).ifBlank { "Studio Clip" }
        val suggestedTitle = "$titleBase (${durationSec}s)"

        return Result.success(
            AiPromptPackage(
                suggestedTitle = suggestedTitle,
                analysis = analysis,
                fullPrompt = fullPrompt,
                googleFlowPrompt = googleFlowPrompt,
                faceReferenceNote = faceRefInstruction,
                isSamplePreview = true
            )
        )
    }

    private data class VisualStats(val averageLuminance: Float, val warmthBias: Float)

    private fun inspectFrameVisuals(bitmaps: List<Bitmap>): VisualStats {
        var totalLum = 0.0
        var totalWarmth = 0.0
        var sampleCount = 0

        for (bmp in bitmaps) {
            val stepX = (bmp.width / 12).coerceAtLeast(1)
            val stepY = (bmp.height / 12).coerceAtLeast(1)
            var y = 0
            while (y < bmp.height) {
                var x = 0
                while (x < bmp.width) {
                    val pixel = bmp.getPixel(x, y)
                    val r = Color.red(pixel)
                    val g = Color.green(pixel)
                    val b = Color.blue(pixel)
                    totalLum += (0.299 * r + 0.587 * g + 0.114 * b)
                    totalWarmth += (r - b)
                    sampleCount++
                    x += stepX
                }
                y += stepY
            }
        }
        return if (sampleCount == 0) {
            VisualStats(128f, 0f)
        } else {
            VisualStats(
                averageLuminance = (totalLum / sampleCount).toFloat(),
                warmthBias = (totalWarmth / sampleCount).toFloat()
            )
        }
    }
}
