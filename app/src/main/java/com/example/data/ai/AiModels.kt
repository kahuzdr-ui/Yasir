package com.example.data.ai

enum class AnalysisStage {
    VALIDATING_MEDIA,
    PREPARING_FRAMES,
    ANALYZING_VISUALS,
    COMPOSING_PROMPTS
}

data class VideoAnalysisResult(
    val charactersAndClothing: String,
    val sceneAndBackground: String,
    val cameraAnglesAndMovement: String,
    val lightingAndAtmosphere: String,
    val actionsAndExpressions: String,
    val durationAndVisualStyle: String,
    val isSamplePreview: Boolean
) {
    fun toCompactSummary(): String = buildString {
        appendLine("Characters & Clothing: $charactersAndClothing")
        appendLine("Scene & Background: $sceneAndBackground")
        appendLine("Camera & Movement: $cameraAnglesAndMovement")
        appendLine("Lighting & Atmosphere: $lightingAndAtmosphere")
        appendLine("Actions & Expressions: $actionsAndExpressions")
        append("Duration & Style: $durationAndVisualStyle")
    }
}

data class AiPromptPackage(
    val suggestedTitle: String,
    val analysis: VideoAnalysisResult,
    val fullPrompt: String,
    val googleFlowPrompt: String,
    val faceReferenceNote: String,
    val isSamplePreview: Boolean
)
