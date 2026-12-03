package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.MovieFilter
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ai.AnalysisStage
import com.example.ui.AnalysisUiState
import com.example.ui.PhotoUploadUiState
import com.example.ui.VideoUploadUiState
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.SampleAiNoticeBanner
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.BrushedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.DeepOnyx
import com.example.ui.theme.ErrorContainerDark
import com.example.ui.theme.GoldContainerDark
import com.example.ui.theme.WarmGoldBorder

@Composable
fun AnalysisScreen(
    videoState: VideoUploadUiState,
    photoState: PhotoUploadUiState,
    analysisState: AnalysisUiState,
    onRunAnalysis: () -> Unit,
    onNavigateToUpload: () -> Unit,
    onNavigateToPrompts: () -> Unit
) {
    val strings = LocalAppStrings.current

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
                    text = strings.analysisScreenTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChampagneGold,
                    fontWeight = FontWeight.Bold
                )
            }

            if (videoState !is VideoUploadUiState.Ready) {
                item {
                    LuxuryCard(highlighted = true) {
                        Text(
                            text = strings.noVideoSelectedTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.noVideoSelectedBody,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        GoldPrimaryButton(
                            text = strings.goToUpload,
                            icon = Icons.Filled.UploadFile,
                            onClick = onNavigateToUpload,
                            modifier = Modifier.testTag("analysis_go_upload_button")
                        )
                    }
                }
            } else {
                val video = videoState.video

                item {
                    LuxuryCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${video.displayName} • ${video.durationSeconds}s",
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold,
                                modifier = Modifier.weight(1f)
                            )
                            if (photoState is PhotoUploadUiState.Ready) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = GoldContainerDark,
                                    border = BorderStroke(1.dp, WarmGoldBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Face,
                                            contentDescription = null,
                                            tint = ChampagneGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = strings.faceRefIncludedBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ChampagneGold
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(video.frames, key = { it.timestampMs }) { frame ->
                                Image(
                                    bitmap = frame.bitmap.asImageBitmap(),
                                    contentDescription = frame.label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(width = 96.dp, height = 64.dp)
                                        .clip(MaterialTheme.shapes.small)
                                )
                            }
                        }
                    }
                }

                when (analysisState) {
                    is AnalysisUiState.Idle -> {
                        item {
                            SampleAiNoticeBanner()
                        }
                        item {
                            GoldPrimaryButton(
                                text = strings.startAiAnalysis,
                                icon = Icons.Filled.AutoAwesome,
                                onClick = onRunAnalysis,
                                modifier = Modifier.testTag("start_ai_analysis_button")
                            )
                        }
                    }

                    is AnalysisUiState.Running -> {
                        item {
                            LuxuryCard(highlighted = true) {
                                val stepLabel = when (analysisState.stage) {
                                    AnalysisStage.VALIDATING_MEDIA -> strings.analyzingStepValidating
                                    AnalysisStage.PREPARING_FRAMES -> strings.analyzingStepUploading
                                    AnalysisStage.ANALYZING_VISUALS -> strings.analyzingStepAiVision
                                    AnalysisStage.COMPOSING_PROMPTS -> strings.analyzingStepBuildingPrompts
                                }
                                Text(
                                    text = stepLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChampagneGold
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                LinearProgressIndicator(
                                    progress = { analysisState.progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = BrushedGold,
                                    trackColor = DeepOnyx
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "${(analysisState.progress * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    is AnalysisUiState.Error -> {
                        item {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = ErrorContainerDark,
                                border = BorderStroke(1.dp, CrimsonError)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.ErrorOutline,
                                            contentDescription = null,
                                            tint = CrimsonError
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = strings.analysisErrorTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = CrimsonError
                                        )
                                    }
                                    Text(
                                        text = analysisState.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    GoldPrimaryButton(
                                        text = strings.retryAnalysis,
                                        icon = Icons.Filled.Refresh,
                                        onClick = onRunAnalysis,
                                        modifier = Modifier.testTag("retry_analysis_button")
                                    )
                                }
                            }
                        }
                    }

                    is AnalysisUiState.Success -> {
                        val analysis = analysisState.result
                        item {
                            SampleAiNoticeBanner()
                        }
                        item {
                            AnalysisDetailCard(
                                title = strings.sectionCharacters,
                                body = analysis.charactersAndClothing,
                                icon = Icons.Filled.Person
                            )
                        }
                        item {
                            AnalysisDetailCard(
                                title = strings.sectionScene,
                                body = analysis.sceneAndBackground,
                                icon = Icons.Filled.Landscape
                            )
                        }
                        item {
                            AnalysisDetailCard(
                                title = strings.sectionCamera,
                                body = analysis.cameraAnglesAndMovement,
                                icon = Icons.Filled.CameraAlt
                            )
                        }
                        item {
                            AnalysisDetailCard(
                                title = strings.sectionLighting,
                                body = analysis.lightingAndAtmosphere,
                                icon = Icons.Filled.WbSunny
                            )
                        }
                        item {
                            AnalysisDetailCard(
                                title = strings.sectionActions,
                                body = analysis.actionsAndExpressions,
                                icon = Icons.Filled.DirectionsRun
                            )
                        }
                        item {
                            AnalysisDetailCard(
                                title = strings.sectionStyleDuration,
                                body = analysis.durationAndVisualStyle,
                                icon = Icons.Filled.MovieFilter
                            )
                        }
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                GoldPrimaryButton(
                                    text = strings.openGeneratedPrompts,
                                    icon = Icons.Filled.AutoAwesome,
                                    onClick = onNavigateToPrompts,
                                    modifier = Modifier.testTag("open_generated_prompts_button")
                                )
                                GoldOutlinedButton(
                                    text = strings.reRunAnalysis,
                                    icon = Icons.Filled.Refresh,
                                    onClick = onRunAnalysis,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("rerun_analysis_button")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalysisDetailCard(
    title: String,
    body: String,
    icon: ImageVector
) {
    LuxuryCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = BrushedGold,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = ChampagneGold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
