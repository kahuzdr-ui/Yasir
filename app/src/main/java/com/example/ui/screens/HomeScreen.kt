package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PromptHistoryEntity
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.LuxuryCard
import com.example.ui.components.SampleAiNoticeBanner
import com.example.ui.components.YasirBrandLogoMark
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.BrushedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.DeepOnyx
import com.example.ui.theme.GoldContainerDark
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.WarmGoldBorder

@Composable
fun HomeScreen(
    currentLanguage: AppLanguage,
    recentPrompts: List<PromptHistoryEntity>,
    isWideScreen: Boolean,
    onSelectLanguage: (AppLanguage) -> Unit,
    onNavigateToUploadVideo: () -> Unit,
    onNavigateToUploadPhoto: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onOpenHistoryPrompt: (PromptHistoryEntity) -> Unit
) {
    val strings = LocalAppStrings.current
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                YasirBrandLogoMark(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(12.dp))
                LanguageToggleChip(
                    currentLanguage = currentLanguage,
                    onSelectLanguage = onSelectLanguage
                )
            }

            Surface(
                shape = MaterialTheme.shapes.large,
                color = DeepOnyx,
                border = BorderStroke(1.2.dp, WarmGoldBorder)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_yasir_hero_banner),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alpha = 0.42f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        ObsidianBlack.copy(alpha = 0.25f),
                                        DeepOnyx
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = strings.heroTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strings.heroDescription,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        if (isWideScreen) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                GoldPrimaryButton(
                                    text = strings.startStudioButton,
                                    icon = Icons.Filled.UploadFile,
                                    onClick = onNavigateToUploadVideo,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("home_start_upload_button")
                                )
                                GoldOutlinedButton(
                                    text = strings.viewHistoryButton,
                                    icon = Icons.Filled.History,
                                    onClick = onNavigateToHistory,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("home_history_button")
                                )
                            }
                        } else {
                            GoldPrimaryButton(
                                text = strings.startStudioButton,
                                icon = Icons.Filled.UploadFile,
                                onClick = onNavigateToUploadVideo,
                                modifier = Modifier.testTag("home_start_upload_button")
                            )
                            GoldOutlinedButton(
                                text = strings.viewHistoryButton,
                                icon = Icons.Filled.History,
                                onClick = onNavigateToHistory,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_history_button")
                            )
                        }
                    }
                }
            }

            SampleAiNoticeBanner()

            if (isWideScreen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StudioFeatureCard(
                        title = strings.quickUploadVideoTitle,
                        description = strings.quickUploadVideoDesc,
                        icon = Icons.Filled.MovieCreation,
                        onClick = onNavigateToUploadVideo,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_feature_video_card")
                    )
                    StudioFeatureCard(
                        title = strings.quickFaceRefTitle,
                        description = strings.quickFaceRefDesc,
                        icon = Icons.Filled.FaceRetouchingNatural,
                        onClick = onNavigateToUploadPhoto,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_feature_photo_card")
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StudioFeatureCard(
                        title = strings.quickUploadVideoTitle,
                        description = strings.quickUploadVideoDesc,
                        icon = Icons.Filled.MovieCreation,
                        onClick = onNavigateToUploadVideo,
                        modifier = Modifier.testTag("home_feature_video_card")
                    )
                    StudioFeatureCard(
                        title = strings.quickFaceRefTitle,
                        description = strings.quickFaceRefDesc,
                        icon = Icons.Filled.FaceRetouchingNatural,
                        onClick = onNavigateToUploadPhoto,
                        modifier = Modifier.testTag("home_feature_photo_card")
                    )
                }
            }

            LuxuryCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.quickFlowTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampagneGold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.quickFlowDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LuxuryCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = BrushedGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.privacyCardTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.privacyCardDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = strings.recentPromptsTitle,
                style = MaterialTheme.typography.titleMedium,
                color = ChampagneGold,
                fontWeight = FontWeight.Bold
            )

            if (recentPrompts.isEmpty()) {
                LuxuryCard {
                    Text(
                        text = strings.noRecentPrompts,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                recentPrompts.take(3).forEach { item ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable { onOpenHistoryPrompt(item) }
                            .testTag("recent_prompt_${item.id}"),
                        color = CharcoalSurface,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, WarmGoldBorder.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChampagneGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.fullPrompt,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = strings.loadInEditor,
                                tint = BrushedGold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioFeatureCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = CharcoalSurface,
        border = BorderStroke(1.dp, WarmGoldBorder.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(GoldContainerDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ChampagneGold,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = BrushedGold
            )
        }
    }
}
