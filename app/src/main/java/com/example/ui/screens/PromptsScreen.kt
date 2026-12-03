package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.PromptEditorState
import com.example.ui.PromptTab
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.MediaPermissionDialog
import com.example.ui.components.SampleAiNoticeBanner
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.BrushedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.DeepOnyx
import com.example.ui.theme.GoldContainerDark
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.WarmGoldBorder

private enum class PendingMediaAction {
    SAVE_HISTORY,
    SHARE_PROMPT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromptsScreen(
    editorState: PromptEditorState,
    onSelectTab: (PromptTab) -> Unit,
    onTitleChanged: (String) -> Unit,
    onPromptTextChanged: (String) -> Unit,
    onResetPrompt: () -> Unit,
    onCopyPrompt: (String) -> Unit,
    onConfirmSavePrompt: () -> Unit,
    onConfirmSharePrompt: (String) -> Unit,
    onNavigateToUpload: () -> Unit
) {
    val strings = LocalAppStrings.current
    var pendingAction by remember { mutableStateOf<PendingMediaAction?>(null) }

    val activePromptText = when (editorState.activeTab) {
        PromptTab.FULL_PROMPT -> editorState.editedFullPrompt
        PromptTab.GOOGLE_FLOW -> editorState.editedGoogleFlowPrompt
    }

    pendingAction?.let { action ->
        MediaPermissionDialog(
            title = strings.permissionDialogTitle,
            message = if (action == PendingMediaAction.SAVE_HISTORY) {
                strings.permissionSaveMessage
            } else {
                strings.permissionShareMessage
            },
            allowText = strings.permissionAllow,
            denyText = strings.permissionDeny,
            onAllow = {
                pendingAction = null
                if (action == PendingMediaAction.SAVE_HISTORY) {
                    onConfirmSavePrompt()
                } else {
                    onConfirmSharePrompt(activePromptText)
                }
            },
            onDismiss = { pendingAction = null }
        )
    }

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
                    text = strings.promptScreenTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChampagneGold,
                    fontWeight = FontWeight.Bold
                )
            }

            if (!editorState.hasGeneratedPrompt) {
                item {
                    LuxuryCard(highlighted = true) {
                        Text(
                            text = strings.noPromptsGeneratedYet,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        GoldPrimaryButton(
                            text = strings.goToUpload,
                            icon = Icons.Filled.UploadFile,
                            onClick = onNavigateToUpload,
                            modifier = Modifier.testTag("prompts_go_upload_button")
                        )
                    }
                }
            } else {
                item {
                    SampleAiNoticeBanner()
                }

                if (editorState.hasFaceReference) {
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = GoldContainerDark.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, WarmGoldBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Face,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = strings.faceRefIncludedBadge,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ChampagneGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = strings.faceRefDisclaimer,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    PrimaryTabRow(
                        selectedTabIndex = editorState.activeTab.ordinal,
                        containerColor = CharcoalSurface,
                        contentColor = ChampagneGold,
                        indicator = {
                            TabRowDefaults.PrimaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(editorState.activeTab.ordinal),
                                color = BrushedGold
                            )
                        },
                        modifier = Modifier.clip(MaterialTheme.shapes.medium)
                    ) {
                        Tab(
                            selected = editorState.activeTab == PromptTab.FULL_PROMPT,
                            onClick = { onSelectTab(PromptTab.FULL_PROMPT) },
                            text = { Text(strings.tabFullPrompt, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.testTag("prompt_tab_full")
                        )
                        Tab(
                            selected = editorState.activeTab == PromptTab.GOOGLE_FLOW,
                            onClick = { onSelectTab(PromptTab.GOOGLE_FLOW) },
                            text = { Text(strings.tabGoogleFlow, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.testTag("prompt_tab_flow")
                        )
                    }
                }

                item {
                    LuxuryCard(highlighted = true) {
                        OutlinedTextField(
                            value = editorState.title,
                            onValueChange = onTitleChanged,
                            label = { Text(strings.promptTitleLabel) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrushedGold,
                                unfocusedBorderColor = SubtleBorder,
                                focusedLabelColor = ChampagneGold,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedContainerColor = DeepOnyx,
                                unfocusedContainerColor = DeepOnyx
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("prompt_title_input")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Generated AI prompts are always in English, so keep LTR for prompt editing even in Urdu mode
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            OutlinedTextField(
                                value = activePromptText,
                                onValueChange = onPromptTextChanged,
                                placeholder = { Text(strings.editPromptHint) },
                                minLines = 8,
                                maxLines = 16,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BrushedGold,
                                    unfocusedBorderColor = SubtleBorder,
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    focusedContainerColor = DeepOnyx,
                                    unfocusedContainerColor = DeepOnyx
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("prompt_editor_input")
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = DeepOnyx
                            ) {
                                Text(
                                    text = "${activePromptText.length} ${strings.charactersCountSuffix}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            GoldOutlinedButton(
                                text = strings.resetPrompt,
                                icon = Icons.Filled.RestartAlt,
                                onClick = onResetPrompt,
                                modifier = Modifier.testTag("reset_prompt_button")
                            )
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        GoldPrimaryButton(
                            text = strings.copyPrompt,
                            icon = Icons.Filled.ContentCopy,
                            onClick = { onCopyPrompt(activePromptText) },
                            modifier = Modifier.testTag("copy_prompt_button")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GoldOutlinedButton(
                                text = strings.savePrompt,
                                icon = Icons.Filled.BookmarkAdd,
                                onClick = { pendingAction = PendingMediaAction.SAVE_HISTORY },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("save_prompt_button")
                            )
                            GoldOutlinedButton(
                                text = strings.sharePrompt,
                                icon = Icons.Filled.Share,
                                onClick = { pendingAction = PendingMediaAction.SHARE_PROMPT },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("share_prompt_button")
                            )
                        }
                    }
                }
            }
        }
    }
}
