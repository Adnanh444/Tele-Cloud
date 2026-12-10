package com.adnan.memoracloud.presentation.transfers

import androidx.compose.foundation.focusable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adnan.memoracloud.domain.model.TransferStage
import com.adnan.memoracloud.domain.model.TransferState
import com.adnan.memoracloud.domain.model.TransferTask
import com.adnan.memoracloud.domain.model.TransferType
import com.adnan.memoracloud.presentation.common.Formatters
import com.adnan.memoracloud.presentation.common.add
import com.adnan.memoracloud.presentation.components.CollectionShortcuts
import com.adnan.memoracloud.presentation.components.ConfirmDialog
import com.adnan.memoracloud.presentation.components.EmptyState
import com.adnan.memoracloud.presentation.components.keyboardCollection
import com.adnan.memoracloud.presentation.components.keyboardCollectionItem
import com.adnan.memoracloud.presentation.components.liftedTopAppBarColors
import com.adnan.memoracloud.presentation.components.rememberKeyboardCollection
import com.adnan.memoracloud.presentation.components.rememberToolbarLift
import com.adnan.memoracloud.resources.Res
import com.adnan.memoracloud.resources.common_actions
import com.adnan.memoracloud.resources.common_back
import com.adnan.memoracloud.resources.common_cancel
import com.adnan.memoracloud.resources.common_clear
import com.adnan.memoracloud.resources.common_dismiss
import com.adnan.memoracloud.resources.common_pause
import com.adnan.memoracloud.resources.common_resume
import com.adnan.memoracloud.resources.common_retry
import com.adnan.memoracloud.resources.transfer_stage_joining
import com.adnan.memoracloud.resources.transfer_stage_sealing
import com.adnan.memoracloud.resources.transfer_stage_verifying
import com.adnan.memoracloud.resources.transfer_type_backup
import com.adnan.memoracloud.resources.transfer_type_download
import com.adnan.memoracloud.resources.transfer_type_restore
import com.adnan.memoracloud.resources.transfer_type_upload
import com.adnan.memoracloud.resources.transfers
import com.adnan.memoracloud.resources.transfers_cancel
import com.adnan.memoracloud.resources.transfers_cancel_transfers
import com.adnan.memoracloud.resources.transfers_clear_failed
import com.adnan.memoracloud.resources.transfers_failed_entries_removed
import com.adnan.memoracloud.resources.transfers_clear_finished
import com.adnan.memoracloud.resources.transfers_clear_finished_transfers
import com.adnan.memoracloud.resources.transfers_completed_canceled_entries_removed
import com.adnan.memoracloud.resources.transfers_failed
import com.adnan.memoracloud.resources.transfers_failed_downloads
import com.adnan.memoracloud.resources.transfers_failed_transfers
import com.adnan.memoracloud.resources.transfers_failed_uploads
import com.adnan.memoracloud.resources.transfers_more_queued
import com.adnan.memoracloud.resources.transfers_no_transfers
import com.adnan.memoracloud.resources.transfers_pause_after_current
import com.adnan.memoracloud.resources.transfers_pause_now
import com.adnan.memoracloud.resources.transfers_queued_running_paused_failed
import com.adnan.memoracloud.resources.transfers_resume
import com.adnan.memoracloud.resources.transfers_wait_paused
import com.adnan.memoracloud.resources.transfers_wait_offline
import com.adnan.memoracloud.resources.transfers_wait_wifi
import com.adnan.memoracloud.resources.transfers_wait_charger
import com.adnan.memoracloud.resources.transfers_section_active
import com.adnan.memoracloud.resources.transfers_section_downloading
import com.adnan.memoracloud.resources.transfers_section_uploading
import com.adnan.memoracloud.resources.transfers_section_finished
import com.adnan.memoracloud.resources.transfers_section_paused
import com.adnan.memoracloud.resources.transfers_uploads_downloads_appear_here
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransfersScreen(
    onBack: () -> Unit,
    viewModel: TransfersViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var confirmClearFinished by remember { mutableStateOf(false) }
    var confirmClearFailed by remember { mutableStateOf(false) }
    var confirmCancelAll by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }

    if (confirmClearFinished) {
        ConfirmDialog(
            title = stringResource(Res.string.transfers_clear_finished_transfers),
            message = stringResource(Res.string.transfers_completed_canceled_entries_removed),
            confirmLabel = stringResource(Res.string.common_clear),
            onConfirm = {
                confirmClearFinished = false
                viewModel.clearFinished()
            },
            onDismiss = { confirmClearFinished = false }
        )
    }

    if (confirmClearFailed) {
        ConfirmDialog(
            title = stringResource(Res.string.transfers_clear_failed),
            message = stringResource(Res.string.transfers_failed_entries_removed),
            confirmLabel = stringResource(Res.string.common_clear),
            onConfirm = {
                confirmClearFailed = false
                viewModel.clearFailed()
            },
            onDismiss = { confirmClearFailed = false }
        )
    }

    if (confirmCancelAll) {
        ConfirmDialog(
            title = stringResource(Res.string.transfers_cancel_transfers),
            message = stringResource(Res.string.transfers_queued_running_paused_failed),
            confirmLabel = stringResource(Res.string.transfers_cancel),
            destructive = true,
            onConfirm = {
                confirmCancelAll = false
                viewModel.cancelAll()
            },
            onDismiss = { confirmCancelAll = false }
        )
    }

    val listState = rememberLazyListState()
    val lifted by rememberToolbarLift(listState)

    Scaffold(
        topBar = {
            TopAppBar(
                colors = liftedTopAppBarColors(lifted),
                title = { Text(stringResource(Res.string.transfers)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.common_back)
                        )
                    }
                },
                actions = {
                    if (state.active.isNotEmpty()) {
                        // Tapping Pause finishes the file in flight, so no upload is cut in half.
                        IconButton(onClick = viewModel::pauseAfterCurrent) {
                            Icon(
                                Icons.Filled.Pause,
                                contentDescription = stringResource(
                                    Res.string.transfers_pause_after_current
                                )
                            )
                        }
                    } else if (state.paused.isNotEmpty()) {
                        IconButton(onClick = viewModel::resumeAll) {
                            Icon(
                                Icons.Filled.PlayArrow,
                                contentDescription = stringResource(Res.string.transfers_resume)
                            )
                        }
                    }
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            Icons.Filled.MoreVert,
                            contentDescription = stringResource(Res.string.common_actions)
                        )
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(Res.string.transfers_pause_now)) },
                            enabled = state.active.isNotEmpty(),
                            onClick = {
                                showMenu = false
                                viewModel.pauseNow()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(Res.string.transfers_cancel)) },
                            enabled = state.active.isNotEmpty() ||
                                    state.paused.isNotEmpty() ||
                                    state.failed.isNotEmpty(),
                            onClick = {
                                showMenu = false
                                confirmCancelAll = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(Res.string.transfers_clear_finished)) },
                            enabled = state.completed.isNotEmpty(),
                            onClick = {
                                showMenu = false
                                confirmClearFinished = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(Res.string.transfers_clear_failed)) },
                            enabled = state.failed.isNotEmpty(),
                            onClick = {
                                showMenu = false
                                confirmClearFailed = true
                            }
                        )
                    }
                }
            )
        }
    ) { padding ->
        val isEmpty = state.active.isEmpty() && state.paused.isEmpty() &&
                state.failed.isEmpty() && state.completed.isEmpty()
        if (isEmpty && !state.loading) {
            EmptyState(
                icon = Icons.Outlined.SwapVert,
                title = stringResource(Res.string.transfers_no_transfers),
                description = stringResource(Res.string.transfers_uploads_downloads_appear_here),
                modifier = Modifier.padding(padding)
            )
            return@Scaffold
        }
        val activeTitle = stringResource(Res.string.transfers_section_active)
        val incoming = state.active.filter { it.type.isIncoming }
        val outgoing = state.active.filterNot { it.type.isIncoming }
        val downloadingTitle = stringResource(Res.string.transfers_section_downloading)
        val uploadingTitle = stringResource(Res.string.transfers_section_uploading)
        val pausedTitle = stringResource(Res.string.transfers_section_paused)
        val finishedTitle = stringResource(Res.string.transfers_section_finished)
        val failedTitle = failedSectionTitle(state.failed)
        val waitText = when (state.wait) {
            QueueWait.PAUSED -> stringResource(Res.string.transfers_wait_paused)
            QueueWait.OFFLINE -> stringResource(Res.string.transfers_wait_offline)
            QueueWait.WIFI -> stringResource(Res.string.transfers_wait_wifi)
            QueueWait.CHARGER -> stringResource(Res.string.transfers_wait_charger)
            null -> null
        }
        val rows = buildList {
            listOf(
                incoming to incoming.size,
                outgoing to outgoing.size,
                state.paused to state.pausedTotal,
                state.failed to state.failedTotal,
                state.completed to state.completedTotal
            ).forEach { (transfers, total) ->
                if (transfers.isEmpty()) return@forEach
                add(null)
                addAll(transfers)
                if (total > transfers.size) add(null)
            }
        }
        val keyboard = rememberKeyboardCollection(listState) { rows.getOrNull(it) != null }
        val shortcuts = CollectionShortcuts(
            onDelete = { index ->
                rows.getOrNull(index)
                    ?.takeIf { it !in state.completed }
                    ?.let { viewModel.cancel(it.id) }
            },
            onBack = onBack
        )
        val itemModifier: (TransferTask) -> Modifier = { transfer ->
            Modifier.keyboardCollectionItem(keyboard, rows.indexOf(transfer))
        }
        val actionsFocusable: (TransferTask) -> Boolean = { transfer ->
            keyboard.current == rows.indexOf(transfer)
        }
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .keyboardCollection(keyboard, rows.count { it != null }, shortcuts),
            contentPadding = padding.add(horizontal = 16.dp, top = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (waitText != null) {
                item(key = "queue-wait") { WaitNotice(waitText) }
            }
            section("incoming", downloadingTitle, incoming, incoming.size) { transfer ->
                TransferRow(
                    transfer = transfer,
                    primaryIcon = Icons.Filled.Pause,
                    primaryLabel = stringResource(Res.string.common_pause),
                    onPrimary = { viewModel.pause(transfer.id) },
                    onCancel = { viewModel.cancel(transfer.id) },
                    actionsFocusable = actionsFocusable(transfer),
                    modifier = itemModifier(transfer)
                )
            }
            section("outgoing", uploadingTitle, outgoing, outgoing.size) { transfer ->
                TransferRow(
                    transfer = transfer,
                    primaryIcon = Icons.Filled.Pause,
                    primaryLabel = stringResource(Res.string.common_pause),
                    onPrimary = { viewModel.pause(transfer.id) },
                    onCancel = { viewModel.cancel(transfer.id) },
                    actionsFocusable = actionsFocusable(transfer),
                    modifier = itemModifier(transfer)
                )
            }
            section("paused", pausedTitle, state.paused, state.pausedTotal) { transfer ->
                TransferRow(
                    transfer = transfer,
                    primaryIcon = Icons.Filled.PlayArrow,
                    primaryLabel = stringResource(Res.string.common_resume),
                    onPrimary = { viewModel.resume(transfer.id) },
                    onCancel = { viewModel.cancel(transfer.id) },
                    actionsFocusable = actionsFocusable(transfer),
                    modifier = itemModifier(transfer)
                )
            }
            section("failed", failedTitle, state.failed, state.failedTotal) { transfer ->
                TransferRow(
                    transfer = transfer,
                    primaryIcon = Icons.Filled.Refresh,
                    primaryLabel = stringResource(Res.string.common_retry),
                    onPrimary = { viewModel.retry(transfer.id) },
                    onCancel = { viewModel.cancel(transfer.id) },
                    actionsFocusable = actionsFocusable(transfer),
                    modifier = itemModifier(transfer)
                )
            }
            section("finished", finishedTitle, state.completed, state.completedTotal) { transfer ->
                TransferRow(transfer = transfer, modifier = itemModifier(transfer))
            }
        }
    }
}

@Composable
private fun WaitNotice(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(14.dp)
        )
    }
}

private fun LazyListScope.section(
    sectionKey: String,
    title: String,
    transfers: List<TransferTask>,
    total: Int,
    content: @Composable (TransferTask) -> Unit
) {
    if (transfers.isEmpty()) return
    item(key = "header-$sectionKey") {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier
                .padding(top = 8.dp, bottom = 2.dp)
                .semantics { heading() }
        )
    }
    items(transfers, key = { "$sectionKey-${it.id}" }) { transfer ->
        content(transfer)
    }
    val hidden = total - transfers.size
    if (hidden > 0) {
        item(key = "more-$sectionKey") {
            Text(
                text = pluralStringResource(Res.plurals.transfers_more_queued, hidden, hidden),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 4.dp)
            )
        }
    }
}

@Composable
private fun failedSectionTitle(failed: List<TransferTask>): String {
    val uploads = failed.count {
        it.type == TransferType.UPLOAD || it.type == TransferType.BACKUP
    }
    return when {
        failed.isEmpty() -> stringResource(Res.string.transfers_failed)
        uploads == failed.size -> stringResource(Res.string.transfers_failed_uploads)
        uploads == 0 -> stringResource(Res.string.transfers_failed_downloads)
        else -> stringResource(Res.string.transfers_failed_transfers)
    }
}

@Composable
private fun transferRate(transfer: TransferTask): String {
    val stage = transfer.stage
    if (stage != null) {
        return stringResource(
            when (stage) {
                TransferStage.SEALING -> Res.string.transfer_stage_sealing
                TransferStage.JOINING -> Res.string.transfer_stage_joining
                TransferStage.VERIFYING -> Res.string.transfer_stage_verifying
            }
        )
    }
    if (transfer.state != TransferState.RUNNING || transfer.speedBytesPerSecond <= 0) return ""
    val speed = Formatters.speed(transfer.speedBytesPerSecond)
    val eta = transfer.etaSeconds?.let { Formatters.eta(it) } ?: return speed
    return "$speed · $eta"
}

@Composable
private fun TransferRow(
    transfer: TransferTask,
    primaryIcon: ImageVector? = null,
    primaryLabel: String? = null,
    onPrimary: (() -> Unit)? = null,
    onCancel: (() -> Unit)? = null,
    actionsFocusable: Boolean = true,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val actions = Modifier.focusProperties { canFocus = actionsFocusable }
    Card(
        shape = MaterialTheme.shapes.large,
        modifier = modifier
            .semantics(mergeDescendants = true) {}
            .clip(MaterialTheme.shapes.large)
            .indication(interactionSource, ripple())
            .focusable(interactionSource = interactionSource)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TransferThumbnail(transfer = transfer)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = transfer.displayName,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append(
                                when (transfer.type) {
                                    TransferType.UPLOAD -> stringResource(Res.string.transfer_type_upload)
                                    TransferType.DOWNLOAD -> stringResource(Res.string.transfer_type_download)
                                    TransferType.BACKUP -> stringResource(Res.string.transfer_type_backup)
                                    TransferType.RESTORE -> stringResource(Res.string.transfer_type_restore)
                                }
                            )
                            append(" · ")
                            append(Formatters.bytes(transfer.sizeBytes))
                            transfer.errorMessage?.let {
                                append(" · ")
                                append(it)
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (transfer.state == TransferState.FAILED) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (primaryIcon != null && onPrimary != null) {
                    IconButton(onClick = onPrimary, modifier = actions) {
                        Icon(primaryIcon, contentDescription = primaryLabel)
                    }
                }
                if (onCancel != null) {
                    IconButton(onClick = onCancel, modifier = actions) {
                        Icon(
                            imageVector = Icons.Filled.Cancel,
                            contentDescription = if (transfer.state.isTerminal) {
                                stringResource(Res.string.common_dismiss)
                            } else {
                                stringResource(Res.string.common_cancel)
                            }
                        )
                    }
                }
            }
            if (transfer.state == TransferState.RUNNING ||
                transfer.state == TransferState.PAUSED
            ) {
                Spacer(Modifier.height(10.dp))
                LinearWavyProgressIndicator(
                    progress = { transfer.progress },
                    amplitude = { if (transfer.state == TransferState.RUNNING) 1f else 0f },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = Formatters.percent(transfer.progress),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = transferRate(transfer),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
