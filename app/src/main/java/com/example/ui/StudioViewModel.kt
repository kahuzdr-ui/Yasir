package com.example.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiPromptPackage
import com.example.data.ai.AiRepository
import com.example.data.ai.AnalysisStage
import com.example.data.ai.VideoAnalysisResult
import com.example.data.local.PromptHistoryEntity
import com.example.data.local.PromptHistoryRepository
import com.example.data.local.UserPreferencesRepository
import com.example.data.media.ExtractedVideoData
import com.example.data.media.FaceReferencePhoto
import com.example.data.media.MediaProcessor
import com.example.data.media.MediaValidationError
import com.example.data.media.MediaValidationException
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface VideoUploadUiState {
    data object Empty : VideoUploadUiState
    data class Processing(val progress: Float) : VideoUploadUiState
    data class Ready(val video: ExtractedVideoData) : VideoUploadUiState
    data class Error(val errorType: MediaValidationError) : VideoUploadUiState
}

sealed interface PhotoUploadUiState {
    data object Empty : PhotoUploadUiState
    data class Processing(val progress: Float) : PhotoUploadUiState
    data class Ready(val photo: FaceReferencePhoto) : PhotoUploadUiState
    data class Error(val errorType: MediaValidationError) : PhotoUploadUiState
}

sealed interface AnalysisUiState {
    data object Idle : AnalysisUiState
    data class Running(val stage: AnalysisStage, val progress: Float) : AnalysisUiState
    data class Success(val result: VideoAnalysisResult) : AnalysisUiState
    data class Error(val message: String) : AnalysisUiState
}

enum class PromptTab {
    FULL_PROMPT,
    GOOGLE_FLOW
}

enum class UploadTab {
    VIDEO,
    PHOTO
}

data class PromptEditorState(
    val title: String = "",
    val editedFullPrompt: String = "",
    val editedGoogleFlowPrompt: String = "",
    val originalFullPrompt: String = "",
    val originalGoogleFlowPrompt: String = "",
    val faceReferenceNote: String = "",
    val hasFaceReference: Boolean = false,
    val isSamplePreview: Boolean = true,
    val activeTab: PromptTab = PromptTab.FULL_PROMPT,
    val videoDurationSeconds: Int = 0,
    val videoResolution: String = "",
    val videoSizeMb: Float = 0f,
    val analysisSummary: String = "",
    val hasGeneratedPrompt: Boolean = false
)

class StudioViewModel(
    private val mediaProcessor: MediaProcessor,
    private val aiRepository: AiRepository,
    private val historyRepository: PromptHistoryRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val language: StateFlow<AppLanguage> = preferencesRepository.languageFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppLanguage.ENGLISH
        )

    val promptHistory: StateFlow<List<PromptHistoryEntity>> = historyRepository.observeHistory()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _selectedUploadTab = MutableStateFlow(UploadTab.VIDEO)
    val selectedUploadTab: StateFlow<UploadTab> = _selectedUploadTab.asStateFlow()

    private val _videoState = MutableStateFlow<VideoUploadUiState>(VideoUploadUiState.Empty)
    val videoState: StateFlow<VideoUploadUiState> = _videoState.asStateFlow()

    private val _photoState = MutableStateFlow<PhotoUploadUiState>(PhotoUploadUiState.Empty)
    val photoState: StateFlow<PhotoUploadUiState> = _photoState.asStateFlow()

    private val _analysisState = MutableStateFlow<AnalysisUiState>(AnalysisUiState.Idle)
    val analysisState: StateFlow<AnalysisUiState> = _analysisState.asStateFlow()

    private val _promptEditor = MutableStateFlow(PromptEditorState())
    val promptEditor: StateFlow<PromptEditorState> = _promptEditor.asStateFlow()

    private val _historySearchQuery = MutableStateFlow("")
    val historySearchQuery: StateFlow<String> = _historySearchQuery.asStateFlow()

    val isLiveAiConnected: Boolean get() = aiRepository.isLiveAiConnected

    fun toggleLanguage(target: AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.setLanguage(target)
        }
    }

    fun selectUploadTab(tab: UploadTab) {
        _selectedUploadTab.value = tab
    }

    fun onVideoSelected(uri: Uri) {
        viewModelScope.launch {
            _videoState.value = VideoUploadUiState.Processing(0.05f)
            _analysisState.value = AnalysisUiState.Idle
            val result = mediaProcessor.processVideo(uri) { progress ->
                _videoState.value = VideoUploadUiState.Processing(progress)
            }
            result.fold(
                onSuccess = { extracted ->
                    _videoState.value = VideoUploadUiState.Ready(extracted)
                },
                onFailure = { throwable ->
                    if (throwable is CancellationException) throw throwable
                    val err = (throwable as? MediaValidationException)?.errorType
                        ?: MediaValidationError.VIDEO_UNREADABLE
                    _videoState.value = VideoUploadUiState.Error(err)
                }
            )
        }
    }

    fun onPhotoSelected(uri: Uri) {
        viewModelScope.launch {
            _photoState.value = PhotoUploadUiState.Processing(0.1f)
            val result = mediaProcessor.processPhoto(uri) { progress ->
                _photoState.value = PhotoUploadUiState.Processing(progress)
            }
            result.fold(
                onSuccess = { photo ->
                    _photoState.value = PhotoUploadUiState.Ready(photo)
                },
                onFailure = { throwable ->
                    if (throwable is CancellationException) throw throwable
                    val err = (throwable as? MediaValidationException)?.errorType
                        ?: MediaValidationError.PHOTO_UNREADABLE
                    _photoState.value = PhotoUploadUiState.Error(err)
                }
            )
        }
    }

    fun clearVideo() {
        _videoState.value = VideoUploadUiState.Empty
        _analysisState.value = AnalysisUiState.Idle
    }

    fun clearPhoto() {
        _photoState.value = PhotoUploadUiState.Empty
    }

    fun purgeAllLoadedMedia() {
        _videoState.value = VideoUploadUiState.Empty
        _photoState.value = PhotoUploadUiState.Empty
        _analysisState.value = AnalysisUiState.Idle
    }

    fun runAiAnalysis() {
        val currentVideo = (_videoState.value as? VideoUploadUiState.Ready)?.video ?: return
        val currentPhoto = (_photoState.value as? PhotoUploadUiState.Ready)?.photo

        viewModelScope.launch {
            _analysisState.value = AnalysisUiState.Running(AnalysisStage.VALIDATING_MEDIA, 0.1f)
            val result = aiRepository.analyzeAndGeneratePrompts(
                video = currentVideo,
                faceReference = currentPhoto,
                onStageProgress = { stage, progress ->
                    _analysisState.value = AnalysisUiState.Running(stage, progress)
                }
            )
            result.fold(
                onSuccess = { pkg: AiPromptPackage ->
                    _analysisState.value = AnalysisUiState.Success(pkg.analysis)
                    _promptEditor.value = PromptEditorState(
                        title = pkg.suggestedTitle,
                        editedFullPrompt = pkg.fullPrompt,
                        editedGoogleFlowPrompt = pkg.googleFlowPrompt,
                        originalFullPrompt = pkg.fullPrompt,
                        originalGoogleFlowPrompt = pkg.googleFlowPrompt,
                        faceReferenceNote = pkg.faceReferenceNote,
                        hasFaceReference = currentPhoto != null,
                        isSamplePreview = pkg.isSamplePreview,
                        activeTab = PromptTab.FULL_PROMPT,
                        videoDurationSeconds = currentVideo.durationSeconds,
                        videoResolution = currentVideo.resolutionLabel,
                        videoSizeMb = currentVideo.sizeMb,
                        analysisSummary = pkg.analysis.toCompactSummary(),
                        hasGeneratedPrompt = true
                    )
                },
                onFailure = { throwable ->
                    if (throwable is CancellationException) throw throwable
                    _analysisState.value = AnalysisUiState.Error(
                        throwable.localizedMessage ?: "Video analysis failed."
                    )
                }
            )
        }
    }

    fun selectPromptTab(tab: PromptTab) {
        _promptEditor.update { it.copy(activeTab = tab) }
    }

    fun updatePromptTitle(title: String) {
        _promptEditor.update { it.copy(title = title) }
    }

    fun updateActivePromptText(text: String) {
        _promptEditor.update { state ->
            when (state.activeTab) {
                PromptTab.FULL_PROMPT -> state.copy(editedFullPrompt = text)
                PromptTab.GOOGLE_FLOW -> state.copy(editedGoogleFlowPrompt = text)
            }
        }
    }

    fun resetActivePromptText() {
        _promptEditor.update { state ->
            when (state.activeTab) {
                PromptTab.FULL_PROMPT -> state.copy(editedFullPrompt = state.originalFullPrompt)
                PromptTab.GOOGLE_FLOW -> state.copy(editedGoogleFlowPrompt = state.originalGoogleFlowPrompt)
            }
        }
    }

    fun saveCurrentPromptToHistory(onSaved: () -> Unit) {
        val state = _promptEditor.value
        if (!state.hasGeneratedPrompt) return
        viewModelScope.launch {
            historyRepository.savePrompt(
                PromptHistoryEntity(
                    title = state.title.trim().ifBlank { "Yasir Editor Prompt" },
                    fullPrompt = state.editedFullPrompt.trim(),
                    googleFlowPrompt = state.editedGoogleFlowPrompt.trim(),
                    analysisSummary = state.analysisSummary,
                    videoDurationSeconds = state.videoDurationSeconds,
                    videoResolution = state.videoResolution,
                    videoSizeMb = state.videoSizeMb,
                    hasFaceReference = state.hasFaceReference,
                    faceReferenceNote = state.faceReferenceNote,
                    isSamplePreview = state.isSamplePreview
                )
            )
            onSaved()
        }
    }

    fun loadHistoryItemIntoEditor(item: PromptHistoryEntity) {
        _promptEditor.value = PromptEditorState(
            title = item.title,
            editedFullPrompt = item.fullPrompt,
            editedGoogleFlowPrompt = item.googleFlowPrompt,
            originalFullPrompt = item.fullPrompt,
            originalGoogleFlowPrompt = item.googleFlowPrompt,
            faceReferenceNote = item.faceReferenceNote,
            hasFaceReference = item.hasFaceReference,
            isSamplePreview = item.isSamplePreview,
            activeTab = PromptTab.FULL_PROMPT,
            videoDurationSeconds = item.videoDurationSeconds,
            videoResolution = item.videoResolution,
            videoSizeMb = item.videoSizeMb,
            analysisSummary = item.analysisSummary,
            hasGeneratedPrompt = true
        )
    }

    fun deleteHistoryItem(id: Long, onDeleted: () -> Unit) {
        viewModelScope.launch {
            historyRepository.deletePrompt(id)
            onDeleted()
        }
    }

    fun updateHistorySearchQuery(query: String) {
        _historySearchQuery.value = query
    }

    class Factory(
        private val mediaProcessor: MediaProcessor,
        private val aiRepository: AiRepository,
        private val historyRepository: PromptHistoryRepository,
        private val preferencesRepository: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StudioViewModel(
                mediaProcessor = mediaProcessor,
                aiRepository = aiRepository,
                historyRepository = historyRepository,
                preferencesRepository = preferencesRepository
            ) as T
        }
    }
}
