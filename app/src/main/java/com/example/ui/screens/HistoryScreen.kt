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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PromptHistoryEntity
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.MediaPermissionDialog
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.BrushedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.DeepOnyx
import com.example.ui.theme.GoldContainerDark
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.WarmGoldBorder
import java.text.DateFormat
import java.util.Date

@Composable
fun HistoryScreen(
    historyItems: List<PromptHistoryEntity>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onLoadPrompt: (PromptHistoryEntity) -> Unit,
    onCopyPrompt: (String) -> Unit,
    onConfirmSharePrompt: (String) -> Unit,
    onDeletePrompt: (Long) -> Unit
) {
    val strings = LocalAppStrings.current
    var itemToDelete by remember { mutableStateOf<PromptHistoryEntity?>(null) }
    var itemToShare by remember { mutableStateOf<PromptHistoryEntity?>(null) }

    val filteredItems = remember(historyItems, searchQuery) {
        if (searchQuery.isBlank()) {
            historyItems
        } else {
            val q = searchQuery.trim().lowercase()
            historyItems.filter {
                it.title.lowercase().contains(q) ||
                    it.fullPrompt.lowercase().contains(q) ||
                    it.googleFlowPrompt.lowercase().contains(q)
            }
        }
    }

    itemToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            containerColor = CharcoalSurface,
            titleContentColor = ChampagneGold,
            textContentColor = MaterialTheme.colorScheme.onSurface,
            title = { Text(strings.deleteConfirmTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.deleteConfirmBody) },
            confirmButton = {
                Button(
                    onClick = {
                        val id = target.id
                        itemToDelete = null
                        onDeletePrompt(id)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonError,
                        contentColor = ObsidianBlack
                    ),
                    modifier = Modifier.testTag("confirm_delete_button")
                ) {
                    Text(strings.confirmDelete, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) {
                    Text(strings.cancel, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    itemToShare?.let { target ->
        MediaPermissionDialog(
            title = strings.permissionDialogTitle,
            message = strings.permissionShareMessage,
            allowText = strings.permissionAllow,
            denyText = strings.permissionDeny,
            onAllow = {
                val text = target.fullPrompt
                itemToShare = null
                onConfirmSharePrompt(text)
            },
            onDismiss = { itemToShare = null }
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = strings.historyScreenTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChampagneGold,
                    fontWeight = FontWeight.Bold
                )
            }

            if (historyItems.isNotEmpty()) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text(strings.searchHistoryPlaceholder) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = BrushedGold
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrushedGold,
                            unfocusedBorderColor = SubtleBorder,
                            focusedContainerColor = CharcoalSurface,
                            unfocusedContainerColor = CharcoalSurface,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("history_search_input")
                    )
                }
            }

            if (filteredItems.isEmpty()) {
                item {
                    LuxuryCard(highlighted = true) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_prompts),
                            contentDescription = strings.emptyHistoryTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(MaterialTheme.shapes.medium)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = strings.emptyHistoryTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.emptyHistoryBody,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(filteredItems, key = { it.id }) { item ->
                    val formattedDate = remember(item.createdAtMillis) {
                        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                            .format(Date(item.createdAtMillis))
                    }
                    LuxuryCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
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
                                Text(
                                    text = "$formattedDate • ${item.videoDurationSeconds}s • ${item.videoResolution}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (item.hasFaceReference) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = GoldContainerDark,
                                    border = BorderStroke(1.dp, WarmGoldBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Face,
                                            contentDescription = strings.faceRefIncludedBadge,
                                            tint = ChampagneGold,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "ID",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ChampagneGold
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = DeepOnyx
                        ) {
                            Text(
                                text = item.fullPrompt,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(12.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GoldOutlinedButton(
                                text = strings.loadInEditor,
                                icon = Icons.Filled.Edit,
                                onClick = { onLoadPrompt(item) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("history_edit_${item.id}")
                            )
                            IconButton(
                                onClick = { onCopyPrompt(item.fullPrompt) },
                                modifier = Modifier.testTag("history_copy_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = strings.copyPrompt,
                                    tint = ChampagneGold
                                )
                            }
                            IconButton(
                                onClick = { itemToShare = item },
                                modifier = Modifier.testTag("history_share_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = strings.sharePrompt,
                                    tint = ChampagneGold
                                )
                            }
                            IconButton(
                                onClick = { itemToDelete = item },
                                modifier = Modifier.testTag("history_delete_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = strings.deletePrompt,
                                    tint = CrimsonError
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
