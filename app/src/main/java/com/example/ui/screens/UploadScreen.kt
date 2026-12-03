package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.media.MediaValidationError
import com.example.ui.PhotoUploadUiState
import com.example.ui.UploadTab
import com.example.ui.VideoUploadUiState
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.BrushedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.DeepOnyx
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ErrorContainerDark
import com.example.ui.theme.GoldContainerDark
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.WarmGoldBorder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadScreen(
    selectedTab: UploadTab,
    videoState: VideoUploadUiState,
    photoState: PhotoUploadUiState,
    onSelectTab: (UploadTab) -> Unit,
    onVideoPicked: (Uri) -> Unit,
    onPhotoPicked: (Uri) -> Unit,
    onClearVideo: () -> Unit,
    onClearPhoto: () -> Unit,
    onPurgeAllMedia: () -> Unit,
    onProceedToAnalysis: () -> Unit
) {
    val strings = LocalAppStrings.current

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let(onVideoPicked) }
    )

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let(onPhotoPicked) }
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = strings.uploadScreenTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChampagneGold,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                PrimaryTabRow(
                    selectedTabIndex = selectedTab.ordinal,
                    containerColor = CharcoalSurface,
                    contentColor = ChampagneGold,
                    indicator = {
                        TabRowDefaults.PrimaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(selectedTab.ordinal),
                            color = BrushedGold
                        )
                    },
                    modifier = Modifier.clip(MaterialTheme.shapes.medium)
                ) {
                    Tab(
                        selected = selectedTab == UploadTab.VIDEO,
                        onClick = { onSelectTab(UploadTab.VIDEO) },
                        text = { Text(strings.uploadVideoTab, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag("upload_tab_video")
                    )
                    Tab(
                        selected = selectedTab == UploadTab.PHOTO,
                        onClick = { onSelectTab(UploadTab.PHOTO) },
                        text = { Text(strings.uploadPhotoTab, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag("upload_tab_photo")
                    )
                }
            }

            if (selectedTab == UploadTab.VIDEO) {
                item {
                    LuxuryCard(highlighted = true) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.VideoLibrary,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.uploadVideoTab,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChampagneGold
                                )
                                Text(
                                    text = strings.videoLimitsNote,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        when (videoState) {
                            is VideoUploadUiState.Empty -> {
                                GoldPrimaryButton(
                                    text = strings.selectVideoFromGallery,
                                    icon = Icons.Filled.VideoLibrary,
                                    onClick = {
                                        videoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                        )
                                    },
                                    modifier = Modifier.testTag("pick_video_button")
                                )
                            }

                            is VideoUploadUiState.Processing -> {
                                Text(
                                    text = strings.extractingFramesProgress,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ChampagneGold
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { videoState.progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = BrushedGold,
                                    trackColor = DeepOnyx
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${(videoState.progress * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            is VideoUploadUiState.Error -> {
                                MediaErrorBanner(
                                    message = resolveMediaError(videoState.errorType, strings)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                GoldPrimaryButton(
                                    text = strings.selectVideoFromGallery,
                                    icon = Icons.Filled.VideoLibrary,
                                    onClick = {
                                        videoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                        )
                                    },
                                    modifier = Modifier.testTag("retry_pick_video_button")
                                )
                            }

                            is VideoUploadUiState.Ready -> {
                                val video = videoState.video
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldSuccess,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "${strings.videoReadyBadge}: ${video.displayName}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = EmeraldSuccess,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MetricChip(
                                        label = strings.labelDuration,
                                        value = "${video.durationSeconds}s",
                                        modifier = Modifier.weight(1f)
                                    )
                                    MetricChip(
                                        label = strings.labelResolution,
                                        value = video.resolutionLabel,
                                        modifier = Modifier.weight(1f)
                                    )
                                    MetricChip(
                                        label = strings.labelFileSize,
                                        value = String.format("%.1f MB", video.sizeMb),
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "${strings.extractedFramesTitle} (${video.frames.size})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ChampagneGold
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(video.frames, key = { it.timestampMs }) { frame ->
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Image(
                                                bitmap = frame.bitmap.asImageBitmap(),
                                                contentDescription = frame.label,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(width = 112.dp, height = 76.dp)
                                                    .clip(MaterialTheme.shapes.small)
                                            )
                                            Text(
                                                text = frame.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    GoldOutlinedButton(
                                        text = strings.replaceVideo,
                                        onClick = {
                                            videoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("replace_video_button")
                                    )
                                    GoldOutlinedButton(
                                        text = strings.removeVideo,
                                        onClick = onClearVideo,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("remove_video_button")
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    LuxuryCard(highlighted = true) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.AddPhotoAlternate,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.uploadPhotoTab,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChampagneGold
                                )
                                Text(
                                    text = strings.photoLimitsNote,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        when (photoState) {
                            is PhotoUploadUiState.Empty -> {
                                GoldPrimaryButton(
                                    text = strings.selectPhotoFromGallery,
                                    icon = Icons.Filled.AddPhotoAlternate,
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier.testTag("pick_photo_button")
                                )
                            }

                            is PhotoUploadUiState.Processing -> {
                                Text(
                                    text = strings.processingPhotoProgress,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ChampagneGold
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { photoState.progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = BrushedGold,
                                    trackColor = DeepOnyx
                                )
                            }

                            is PhotoUploadUiState.Error -> {
                                MediaErrorBanner(
                                    message = resolveMediaError(photoState.errorType, strings)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                GoldPrimaryButton(
                                    text = strings.selectPhotoFromGallery,
                                    icon = Icons.Filled.AddPhotoAlternate,
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier.testTag("retry_pick_photo_button")
                                )
                            }

                            is PhotoUploadUiState.Ready -> {
                                val photo = photoState.photo
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Image(
                                        bitmap = photo.bitmap.asImageBitmap(),
                                        contentDescription = photo.displayName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(92.dp)
                                            .clip(MaterialTheme.shapes.medium)
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = EmeraldSuccess,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = strings.photoReadyBadge,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = EmeraldSuccess
                                            )
                                        }
                                        Text(
                                            text = photo.displayName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${photo.width}×${photo.height} • ${String.format("%.1f MB", photo.sizeMb)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    GoldOutlinedButton(
                                        text = strings.replacePhoto,
                                        onClick = {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("replace_photo_button")
                                    )
                                    GoldOutlinedButton(
                                        text = strings.removePhoto,
                                        onClick = onClearPhoto,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("remove_photo_button")
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    LuxuryCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Shield,
                                contentDescription = null,
                                tint = BrushedGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.faceReferenceGuideTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.faceReferenceGuideBody,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (videoState is VideoUploadUiState.Ready) {
                item {
                    GoldPrimaryButton(
                        text = strings.continueToAnalysis,
                        icon = Icons.Filled.AutoAwesome,
                        onClick = onProceedToAnalysis,
                        modifier = Modifier.testTag("proceed_to_analysis_button")
                    )
                }
            }

            if (videoState is VideoUploadUiState.Ready || photoState is PhotoUploadUiState.Ready) {
                item {
                    GoldOutlinedButton(
                        text = strings.purgePersonalMedia,
                        icon = Icons.Filled.DeleteSweep,
                        onClick = onPurgeAllMedia,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("purge_media_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = DeepOnyx,
        border = BorderStroke(1.dp, WarmGoldBorder.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = ChampagneGold,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MediaErrorBanner(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = ErrorContainerDark,
        border = BorderStroke(1.dp, CrimsonError.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.ErrorOutline,
                contentDescription = null,
                tint = CrimsonError,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = CrimsonError
            )
        }
    }
}

private fun resolveMediaError(error: MediaValidationError, strings: AppStrings): String = when (error) {
    MediaValidationError.VIDEO_TOO_LARGE -> strings.errorVideoTooLarge
    MediaValidationError.VIDEO_TOO_LONG -> strings.errorVideoTooLong
    MediaValidationError.VIDEO_UNREADABLE -> strings.errorVideoUnreadable
    MediaValidationError.NO_FRAMES_EXTRACTED -> strings.errorNoFramesExtracted
    MediaValidationError.PHOTO_TOO_LARGE -> strings.errorPhotoTooLarge
    MediaValidationError.PHOTO_UNREADABLE -> strings.errorPhotoUnreadable
}
