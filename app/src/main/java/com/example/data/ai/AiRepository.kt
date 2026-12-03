package com.example.data.ai

import com.example.data.media.ExtractedVideoData
import com.example.data.media.FaceReferencePhoto

interface AiRepository {
    val isLiveAiConnected: Boolean

    suspend fun analyzeAndGeneratePrompts(
        video: ExtractedVideoData,
        faceReference: FaceReferencePhoto?,
        onStageProgress: (AnalysisStage, Float) -> Unit
    ): Result<AiPromptPackage>
}
