package com.adnan.memoracloud.presentation.settings

import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.StringArrayResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adnan.memoracloud.domain.model.AppLanguage
import com.adnan.memoracloud.resources.settings_delete_after_upload
import com.adnan.memoracloud.resources.settings_delete_after_upload_summary
import com.adnan.memoracloud.resources.Res
import com.adnan.memoracloud.resources.language_english
import com.adnan.memoracloud.resources.language_indonesian
import com.adnan.memoracloud.resources.language_labels
import com.adnan.memoracloud.resources.language_chinese
import com.adnan.memoracloud.resources.language_spanish
import com.adnan.memoracloud.resources.language_portuguese_br
import com.adnan.memoracloud.resources.language_russian
import com.adnan.memoracloud.resources.language_system
import com.adnan.memoracloud.resources.settings_language
import com.adnan.memoracloud.resources.backup_folder_remove_message
import com.adnan.memoracloud.resources.backup_folder_subtitle
import com.adnan.memoracloud.resources.backup_interval_labels
import com.adnan.memoracloud.resources.backup_interval_with_sweep
import com.adnan.memoracloud.resources.backup_size_limit_labels
import com.adnan.memoracloud.resources.common_back
import com.adnan.memoracloud.resources.common_cancel
import com.adnan.memoracloud.resources.common_clear
import com.adnan.memoracloud.resources.common_free_space
import com.adnan.memoracloud.resources.common_storage_channels
import com.adnan.memoracloud.resources.lock_timeout_labels
import com.adnan.memoracloud.resources.rebuild_indexed_files
import com.adnan.memoracloud.resources.settings_add_another_folder
import com.adnan.memoracloud.resources.settings_app_lock
import com.adnan.memoracloud.resources.settings_archived_shortcut
import com.adnan.memoracloud.resources.settings_auto_clear_trash
import com.adnan.memoracloud.resources.settings_auto_lock
import com.adnan.memoracloud.resources.settings_automatic_backup
import com.adnan.memoracloud.resources.settings_back_new_media_instantly
import com.adnan.memoracloud.resources.settings_background_playback
import com.adnan.memoracloud.resources.settings_backup_all_folders
import com.adnan.memoracloud.resources.settings_backup_folders_title
import com.adnan.memoracloud.resources.settings_backup_types_none
import com.adnan.memoracloud.resources.settings_backup_types_title
import com.adnan.memoracloud.resources.settings_delete_after_upload_confirm
import com.adnan.memoracloud.resources.settings_delete_after_upload_confirm_title
import com.adnan.memoracloud.resources.backup_cleanup_confirm_body
import com.adnan.memoracloud.resources.backup_cleanup_confirm_title
import com.adnan.memoracloud.resources.backup_cleanup_delete
import com.adnan.memoracloud.resources.backup_cleanup_found
import com.adnan.memoracloud.resources.backup_cleanup_none
import com.adnan.memoracloud.resources.backup_cleanup_sidecars
import com.adnan.memoracloud.resources.backup_cleanup_sidecars_summary
import com.adnan.memoracloud.resources.backup_cleanup_working
import com.adnan.memoracloud.resources.settings_device_favorites
import com.adnan.memoracloud.resources.settings_device_favorites_summary
import com.adnan.memoracloud.resources.common_category_archives
import com.adnan.memoracloud.resources.common_category_audio
import com.adnan.memoracloud.resources.common_category_documents
import com.adnan.memoracloud.resources.common_delete_forever
import com.adnan.memoracloud.resources.common_category_other
import com.adnan.memoracloud.resources.common_category_photos
import com.adnan.memoracloud.resources.common_category_videos
import com.adnan.memoracloud.resources.settings_find_duplicates
import com.adnan.memoracloud.resources.settings_find_duplicates_summary
import com.adnan.memoracloud.resources.settings_scanning_duplicates
import com.adnan.memoracloud.resources.settings_duplicates_found_title
import com.adnan.memoracloud.resources.settings_duplicates_found_message
import com.adnan.memoracloud.resources.settings_backup_interval
import com.adnan.memoracloud.resources.settings_backup_results
import com.adnan.memoracloud.resources.settings_block_screenshots
import com.adnan.memoracloud.resources.settings_cache_current_size
import com.adnan.memoracloud.resources.settings_cache_limit
import com.adnan.memoracloud.resources.settings_cached_previews_thumbnails_temporary
import com.adnan.memoracloud.resources.settings_change_passphrase
import com.adnan.memoracloud.resources.settings_choose_folder_device
import com.adnan.memoracloud.resources.settings_detected_folders_counts
import com.adnan.memoracloud.resources.settings_detected_folders_title
import com.adnan.memoracloud.resources.settings_no_folders_found
import com.adnan.memoracloud.resources.settings_rescan_folders
import com.adnan.memoracloud.resources.settings_rescan_folders_subtitle
import com.adnan.memoracloud.resources.settings_scanning_folders
import com.adnan.memoracloud.resources.settings_clear_cache_action
import com.adnan.memoracloud.resources.settings_clear_cache_title
import com.adnan.memoracloud.resources.settings_clear_thumbnails_action
import com.adnan.memoracloud.resources.settings_clear_thumbnails_title
import com.adnan.memoracloud.resources.settings_compact_layout
import com.adnan.memoracloud.resources.settings_confirm_removing_lock
import com.adnan.memoracloud.resources.settings_debug_logging
import com.adnan.memoracloud.resources.settings_dynamic_color
import com.adnan.memoracloud.resources.settings_encrypt_thumbnails
import com.adnan.memoracloud.resources.settings_encrypt_uploads
import com.adnan.memoracloud.resources.settings_encryption_stays_off
import com.adnan.memoracloud.resources.settings_exclusions
import com.adnan.memoracloud.resources.settings_failures
import com.adnan.memoracloud.resources.settings_files_folders_skipped_backup
import com.adnan.memoracloud.resources.settings_files_sealed_leaving_device
import com.adnan.memoracloud.resources.settings_files_stay_telegram_channel
import com.adnan.memoracloud.resources.settings_folder_unreadable
import com.adnan.memoracloud.resources.settings_free_up_space_title
import com.adnan.memoracloud.resources.settings_gallery_previews_regenerated_browse
import com.adnan.memoracloud.resources.settings_gallery_grid_columns
import com.adnan.memoracloud.resources.settings_gallery_grid_view
import com.adnan.memoracloud.resources.settings_grid_columns
import com.adnan.memoracloud.resources.settings_grid_view
import com.adnan.memoracloud.resources.settings_hidden_shortcut
import com.adnan.memoracloud.resources.settings_hides_app_screenshots_screen
import com.adnan.memoracloud.resources.settings_key_backup_stored
import com.adnan.memoracloud.resources.settings_link_previews
import com.adnan.memoracloud.resources.settings_link_previews_subtitle
import com.adnan.memoracloud.resources.settings_local_copies_files_already
import com.adnan.memoracloud.resources.settings_log
import com.adnan.memoracloud.resources.settings_log_telegram
import com.adnan.memoracloud.resources.settings_no_folders_selected
import com.adnan.memoracloud.resources.settings_no_recovery_passphrase
import com.adnan.memoracloud.resources.settings_only_charging
import com.adnan.memoracloud.resources.settings_parallel_transfers
import com.adnan.memoracloud.resources.settings_play_videos_load_instead
import com.adnan.memoracloud.resources.settings_protects_cached_previews_device
import com.adnan.memoracloud.resources.settings_proxy
import com.adnan.memoracloud.resources.settings_proxy_subtitle
import com.adnan.memoracloud.resources.settings_reading_channel
import com.adnan.memoracloud.resources.settings_rebuild_index_telegram
import com.adnan.memoracloud.resources.settings_recent_files
import com.adnan.memoracloud.resources.settings_recent_files_subtitle
import com.adnan.memoracloud.resources.settings_remove
import com.adnan.memoracloud.resources.settings_remove_backup_folder
import com.adnan.memoracloud.resources.settings_removes_session_stored_api
import com.adnan.memoracloud.resources.settings_require_fingerprint_screen_lock
import com.adnan.memoracloud.resources.settings_required_before_encrypt
import com.adnan.memoracloud.resources.settings_restore_encryption_key
import com.adnan.memoracloud.resources.settings_restore_from_telegram
import com.adnan.memoracloud.resources.settings_restore_from_telegram_summary
import com.adnan.memoracloud.resources.settings_restores_file_list
import com.adnan.memoracloud.domain.usecase.RestoreScope
import com.adnan.memoracloud.resources.settings_retry_attempts
import com.adnan.memoracloud.resources.settings_set
import com.adnan.memoracloud.resources.settings_set_passphrase
import com.adnan.memoracloud.resources.settings_share_debug_log
import com.adnan.memoracloud.resources.settings_share_debug_log_subtitle
import com.adnan.memoracloud.resources.settings_shown_channels_private_owned
import com.adnan.memoracloud.resources.settings_shows_archived_collection_home
import com.adnan.memoracloud.resources.settings_shows_hidden_collection_home
import com.adnan.memoracloud.resources.settings_skip_files_larger_than
import com.adnan.memoracloud.resources.settings_state_connected
import com.adnan.memoracloud.resources.settings_state_connecting
import com.adnan.memoracloud.resources.settings_state_syncing
import com.adnan.memoracloud.resources.settings_state_waiting_network
import com.adnan.memoracloud.resources.settings_stream_downloading
import com.adnan.memoracloud.resources.settings_switch_drives_create_another
import com.adnan.memoracloud.resources.settings_telegram_account
import com.adnan.memoracloud.resources.settings_theme
import com.adnan.memoracloud.resources.settings_tighter_list_rows_without
import com.adnan.memoracloud.resources.settings_transfers_wi_fi_only
import com.adnan.memoracloud.resources.settings_transfers_wi_fi_only_summary
import com.adnan.memoracloud.resources.settings_turn_off_app_lock
import com.adnan.memoracloud.resources.settings_unlock_files_encrypted_earlier
import com.adnan.memoracloud.resources.settings_uploads_photos_videos_soon
import com.adnan.memoracloud.resources.settings_uploads_stay_unencrypted_set
import com.adnan.memoracloud.resources.settings_use_wallpaper_colors_available
import com.adnan.memoracloud.resources.settings_wi_fi_only
import com.adnan.memoracloud.resources.settings_wi_fi_only_summary
import com.adnan.memoracloud.resources.theme_dark
import com.adnan.memoracloud.resources.theme_labels
import com.adnan.memoracloud.resources.theme_light
import com.adnan.memoracloud.resources.theme_system
import com.adnan.memoracloud.resources.trash_clear_labels
import com.adnan.memoracloud.core.telegram.TelegramConnectionState
import com.adnan.memoracloud.domain.model.AppTheme
import com.adnan.memoracloud.domain.model.FileCategory
import com.adnan.memoracloud.domain.model.LayoutDensity
import com.adnan.memoracloud.domain.model.ViewMode
import com.adnan.memoracloud.presentation.platform.LocalDownloadLocationConfigurable
import com.adnan.memoracloud.resources.settings_download_location
import com.adnan.memoracloud.resources.settings_download_location_default
import com.adnan.memoracloud.resources.settings_download_location_reset
import com.adnan.memoracloud.resources.settings_free_up_none
import com.adnan.memoracloud.resources.settings_free_up_subtitle
import com.adnan.memoracloud.presentation.platform.LocalDeleteConsentLauncher
import com.adnan.memoracloud.presentation.platform.DeviceFolder
import com.adnan.memoracloud.presentation.platform.LocalDeviceFolderScanner
import com.adnan.memoracloud.presentation.platform.LocalDeviceOwnerGate
import com.adnan.memoracloud.presentation.platform.LocalFileSharer
import com.adnan.memoracloud.presentation.platform.LocalFolderPicker
import com.adnan.memoracloud.presentation.platform.LocalPlatformCapabilities
import com.adnan.memoracloud.presentation.platform.PickResult
import com.adnan.memoracloud.presentation.common.UiText
import com.adnan.memoracloud.presentation.common.CollectSnackbarMessages
import com.adnan.memoracloud.presentation.common.Formatters
import com.adnan.memoracloud.presentation.components.ChoiceDialog
import com.adnan.memoracloud.presentation.components.MultiSwitchDialog
import com.adnan.memoracloud.presentation.components.SwitchOption
import com.adnan.memoracloud.presentation.components.ConfirmDialog
import com.adnan.memoracloud.presentation.components.LoadingState
import com.adnan.memoracloud.presentation.components.liftedTopAppBarColors
import com.adnan.memoracloud.presentation.components.rememberToolbarLift

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsSectionScreen(
    section: SettingsSectionType,
    onOpenChannels: () -> Unit,
    onBack: () -> Unit,
    onOpenExclusions: () -> Unit,
    onOpenProxy: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var confirmLogout by remember { mutableStateOf(false) }
    var confirmClearCache by remember { mutableStateOf(false) }

    val deleteConsentLauncher = LocalDeleteConsentLauncher.current

    CollectSnackbarMessages(viewModel.messages, snackbarHostState)
    val fileSharer = LocalFileSharer.current
    val logChooserTitle = stringResource(Res.string.settings_share_debug_log)
    LaunchedEffect(Unit) {
        viewModel.shareRequests.collect { request ->
            fileSharer.share(request.paths, request.mimeType, logChooserTitle)
        }
    }
    LaunchedEffect(Unit) {
        viewModel.deleteConsentRequests.collect { request ->
            deleteConsentLauncher.launch(request) { granted ->
                if (granted) viewModel.freeUpSpace()
            }
        }
    }

    val scrollState = rememberScrollState()
    val lifted by rememberToolbarLift(scrollState)

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = liftedTopAppBarColors(lifted),
                title = { Text(stringResource(section.titleRes)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.common_back)
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (state.loading) {
            LoadingState(modifier = Modifier.padding(padding))
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
                .verticalScroll(scrollState)
        ) {
            Spacer(Modifier.height(8.dp))
            when (section) {
                SettingsSectionType.ACCOUNT -> AccountSection(
                    onPickChannel = onOpenChannels,
                    state = state,
                    viewModel = viewModel,
                    onLogout = { confirmLogout = true }
                )

                SettingsSectionType.BACKUP -> BackupSection(
                    state = state,
                    viewModel = viewModel,
                    onOpenExclusions = onOpenExclusions
                )

                SettingsSectionType.STORAGE -> StorageSection(
                    state = state,
                    viewModel = viewModel,
                    onClearCache = { confirmClearCache = true }
                )

                SettingsSectionType.PERMISSIONS ->
                    PermissionsSection(viewModel.permissionChecker)

                SettingsSectionType.SECURITY -> SecuritySection(state, viewModel)
                SettingsSectionType.APPEARANCE -> AppearanceSection(state, viewModel)
                SettingsSectionType.PLAYBACK -> PlaybackSection(state, viewModel)
                SettingsSectionType.NOTIFICATIONS -> NotificationsSection(state, viewModel)
                SettingsSectionType.ADVANCED -> AdvancedSection(
                    state = state,
                    viewModel = viewModel,
                    onOpenProxy = onOpenProxy
                )
                SettingsSectionType.ABOUT -> AboutSection(state, viewModel)
            }
            Spacer(Modifier.height(24.dp + padding.calculateBottomPadding()))
        }
    }

    if (confirmLogout) {
        ConfirmDialog(
            title = stringResource(Res.string.settings_log_telegram),
            message = stringResource(Res.string.settings_files_stay_telegram_channel),
            confirmLabel = stringResource(Res.string.settings_log),
            destructive = true,
            onConfirm = {
                confirmLogout = false
                viewModel.logout(onLoggedOut)
            },
            onDismiss = { confirmLogout = false }
        )
    }
    if (confirmClearCache) {
        ConfirmDialog(
            title = stringResource(Res.string.settings_clear_cache_title),
            message = stringResource(Res.string.settings_cached_previews_thumbnails_temporary),
            confirmLabel = stringResource(Res.string.settings_clear_cache_action),
            onConfirm = {
                confirmClearCache = false
                viewModel.clearCache()
            },
            onDismiss = { confirmClearCache = false }
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AccountSection(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onPickChannel: () -> Unit,
    onLogout: () -> Unit
) {
    val indexedSoFar by viewModel.indexedSoFar.collectAsStateWithLifecycle()
    var showRestoreDialog by remember { mutableStateOf(false) }

    if (showRestoreDialog) {
        val plan by viewModel.restorePlan.collectAsStateWithLifecycle()
        RestoreDialog(
            plan = plan,
            onScopeChange = viewModel::loadRestorePlan,
            onConfirm = { scope, onlyMissing ->
                showRestoreDialog = false
                viewModel.startRestore(scope, onlyMissing)
            },
            onDismiss = { showRestoreDialog = false }
        )
    }

    SettingsGroup {
        add {
            SettingsClickRow(
                title = state.user?.let {
                    listOf(it.firstName, it.lastName).filter(String::isNotBlank)
                        .joinToString(" ")
                } ?: stringResource(Res.string.settings_telegram_account),
                subtitle = buildString {
                    state.user?.phoneNumber?.let { append("+$it · ") }
                    append(
                        when (state.connection) {
                            TelegramConnectionState.READY -> stringResource(Res.string.settings_state_connected)
                            TelegramConnectionState.UPDATING -> stringResource(Res.string.settings_state_syncing)
                            TelegramConnectionState.CONNECTING -> stringResource(Res.string.settings_state_connecting)
                            TelegramConnectionState.WAITING_FOR_NETWORK ->
                                stringResource(Res.string.settings_state_waiting_network)
                        }
                    )
                    if (state.user?.isPremium == true) append(" · Premium (4 GB uploads)")
                },
                onClick = { }
            )
        }
        add {
            SettingsClickRow(
                title = stringResource(Res.string.settings_rebuild_index_telegram),
                subtitle = when {
                    state.syncing && indexedSoFar > 0 -> pluralStringResource(
                        Res.plurals.rebuild_indexed_files,
                        indexedSoFar,
                        indexedSoFar
                    )
                    state.syncing -> stringResource(Res.string.settings_reading_channel)
                    else -> stringResource(Res.string.settings_restores_file_list)
                },
                onClick = { if (!state.syncing) viewModel.resync() },
                trailing = if (state.syncing) {
                    { LoadingIndicator(modifier = Modifier.size(24.dp)) }
                } else null
            )
        }
        add {
            SettingsClickRow(
                title = stringResource(Res.string.settings_restore_from_telegram),
                subtitle = stringResource(Res.string.settings_restore_from_telegram_summary),
                onClick = {
                    showRestoreDialog = true
                    viewModel.loadRestorePlan(RestoreScope.EVERYTHING)
                }
            )
        }
        add {
            SettingsClickRow(
                title = stringResource(Res.string.common_storage_channels),
                subtitle = stringResource(Res.string.settings_switch_drives_create_another),
                onClick = onPickChannel
            )
        }
        add {
            SettingsClickRow(
                title = stringResource(Res.string.settings_log),
                subtitle = stringResource(Res.string.settings_removes_session_stored_api),
                titleColor = MaterialTheme.colorScheme.error,
                onClick = onLogout
            )
        }
    }
}

@Composable
private fun BackupSection(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onOpenExclusions: () -> Unit
) {
    val prefs = state.preferences
    var folderToRemove by remember { mutableStateOf<String?>(null) }
    val folderUnreadableMessage = UiText.Resource(Res.string.settings_folder_unreadable)
    val folderPicker = LocalFolderPicker.current
    val onPickBackupFolder = {
        folderPicker.pick { result ->
            when (result) {
                is PickResult.Canceled -> Unit
                is PickResult.Unreadable -> viewModel.notify(folderUnreadableMessage)
                is PickResult.Picked -> viewModel.addBackupFolder(result.path)
            }
        }
    }
    var showIntervalDialog by remember { mutableStateOf(false) }
    var showSizeLimitDialog by remember { mutableStateOf(false) }
    var showTypeDialog by remember { mutableStateOf(false) }
    val sidecarCount by viewModel.sidecarCount.collectAsStateWithLifecycle()
    val sidecarWorking by viewModel.sidecarWorking.collectAsStateWithLifecycle()
    var confirmSidecarDelete by remember { mutableStateOf(false) }

    val categoryLabels = listOf(
        FileCategory.IMAGE to Res.string.common_category_photos,
        FileCategory.VIDEO to Res.string.common_category_videos,
        FileCategory.AUDIO to Res.string.common_category_audio,
        FileCategory.DOCUMENT to Res.string.common_category_documents,
        FileCategory.ARCHIVE to Res.string.common_category_archives,
        FileCategory.OTHER to Res.string.common_category_other
    )
    val enabledTypesSummary = if (prefs.backupCategories.isEmpty()) {
        stringResource(Res.string.settings_backup_types_none)
    } else {
        // joinToString's transform is not inline, so the strings are resolved by map first.
        categoryLabels
            .filter { (category, _) -> category in prefs.backupCategories }
            .map { (_, label) -> stringResource(label) }
            .joinToString(" · ")
    }

    if (showTypeDialog) {
        MultiSwitchDialog(
            title = stringResource(Res.string.settings_backup_types_title),
            options = categoryLabels.map { (category, label) ->
                SwitchOption(
                    key = category.name,
                    label = stringResource(label),
                    checked = category in prefs.backupCategories
                )
            },
            onToggle = { key, checked ->
                val category = FileCategory.entries.firstOrNull { it.name == key }
                if (category != null) {
                    val next = if (checked) {
                        prefs.backupCategories + category
                    } else {
                        prefs.backupCategories - category
                    }
                    viewModel.update { it.copy(backupCategories = next) }
                }
            },
            onDismiss = { showTypeDialog = false }
        )
    }

    if (showIntervalDialog) {
        ChoiceDialog(
            title = stringResource(Res.string.settings_backup_interval),
            options = intervalOptions.map { it to intervalLabel(it) },
            selected = prefs.backupIntervalHours,
            onSelect = { hours ->
                showIntervalDialog = false
                viewModel.update { it.copy(backupIntervalHours = hours) }
            },
            onDismiss = { showIntervalDialog = false }
        )
    }
    if (showSizeLimitDialog) {
        ChoiceDialog(
            title = stringResource(Res.string.settings_skip_files_larger_than),
            options = sizeLimitOptions.map { it to sizeLimitLabel(it) },
            selected = prefs.backupMaxFileSizeMb,
            onSelect = { limit ->
                showSizeLimitDialog = false
                viewModel.update { it.copy(backupMaxFileSizeMb = limit) }
            },
            onDismiss = { showSizeLimitDialog = false }
        )
    }

    folderToRemove?.let { folder ->
        ConfirmDialog(
            title = stringResource(Res.string.settings_remove_backup_folder),
            message = stringResource(Res.string.backup_folder_remove_message, folder),
            confirmLabel = stringResource(Res.string.settings_remove),
            destructive = true,
            onConfirm = {
                folderToRemove = null
                viewModel.removeBackupFolder(folder)
            },
            onDismiss = { folderToRemove = null }
        )
    }

    SettingsGroup {
        add {
            SettingsClickRow(
                title = stringResource(Res.string.backup_cleanup_sidecars),
                subtitle = when {
                    sidecarWorking -> stringResource(Res.string.backup_cleanup_working)
                    sidecarCount == null ->
                        stringResource(Res.string.backup_cleanup_sidecars_summary)
                    (sidecarCount ?: 0) == 0 -> stringResource(Res.string.backup_cleanup_none)
                    else -> stringResource(Res.string.backup_cleanup_found, sidecarCount ?: 0)
                },
                onClick = {
                    if ((sidecarCount ?: 0) > 0) confirmSidecarDelete = true
                    else viewModel.scanSidecars()
                }
            )
        }
    }

    if (confirmSidecarDelete) {
        ConfirmDialog(
            title = stringResource(Res.string.backup_cleanup_confirm_title),
            message = stringResource(Res.string.backup_cleanup_confirm_body, sidecarCount ?: 0),
            confirmLabel = stringResource(Res.string.backup_cleanup_delete),
            destructive = true,
            onConfirm = {
                confirmSidecarDelete = false
                viewModel.deleteSidecars()
            },
            onDismiss = { confirmSidecarDelete = false }
        )
    }

    SettingsGroup {
        add {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_automatic_backup),
                checked = prefs.autoBackupEnabled,
                onChange = { value ->
                    viewModel.update { it.copy(autoBackupEnabled = value) }
                }
            )
        }
        add(visible = prefs.autoBackupEnabled) {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_back_new_media_instantly),
                subtitle = stringResource(Res.string.settings_uploads_photos_videos_soon),
                checked = prefs.instantBackupEnabled,
                onChange = { value ->
                    viewModel.update { it.copy(instantBackupEnabled = value) }
                }
            )
        }
        add {
            SettingsClickRow(
                title = stringResource(Res.string.settings_backup_interval),
                subtitle = if (prefs.instantBackupEnabled && prefs.autoBackupEnabled) {
                    stringResource(
                        Res.string.backup_interval_with_sweep,
                        intervalLabel(prefs.backupIntervalHours)
                    )
                } else {
                    intervalLabel(prefs.backupIntervalHours)
                },
                onClick = { showIntervalDialog = true }
            )
        }
        add {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_wi_fi_only),
                subtitle = stringResource(Res.string.settings_wi_fi_only_summary),
                checked = prefs.backupWifiOnly,
                onChange = { value -> viewModel.update { it.copy(backupWifiOnly = value) } }
            )
        }
        add {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_only_charging),
                checked = prefs.backupChargingOnly,
                onChange = { value ->
                    viewModel.update { it.copy(backupChargingOnly = value) }
                }
            )
        }
        add {
            SettingsClickRow(
                title = stringResource(Res.string.settings_backup_types_title),
                subtitle = enabledTypesSummary,
                onClick = { showTypeDialog = true }
            )
        }
        add {
            SettingsClickRow(
                title = stringResource(Res.string.settings_skip_files_larger_than),
                subtitle = sizeLimitLabel(prefs.backupMaxFileSizeMb),
                onClick = { showSizeLimitDialog = true }
            )
        }
        add {
            SettingsClickRow(
                title = stringResource(Res.string.settings_exclusions),
                subtitle = stringResource(Res.string.settings_files_folders_skipped_backup),
                onClick = onOpenExclusions
            )
        }
    }
    Spacer(Modifier.height(16.dp))
    SettingsSectionTitle(stringResource(Res.string.settings_backup_folders_title))

    val backupFolders by viewModel.backupFolders.collectAsStateWithLifecycle()

    if (prefs.autoBackupEnabled && backupFolders.isEmpty()) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Text(
                text = stringResource(Res.string.settings_no_folders_selected),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(16.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
    }


    // What the device actually has, rescanned whenever this screen is opened or "Search again" is
    // tapped, so a folder created after install shows up without reinstalling or rebooting.
    val scanner = LocalDeviceFolderScanner.current
    var detected by remember(scanner) { mutableStateOf<List<DeviceFolder>?>(null) }
    var scanning by remember(scanner) { mutableStateOf(false) }
    var scanRound by remember(scanner) { mutableIntStateOf(0) }
    LaunchedEffect(scanner, scanRound) {
        val active = scanner ?: return@LaunchedEffect
        scanning = true
        detected = active.scan()
        scanning = false
    }
    val detectedFolders = detected.orEmpty()
    val detectedPaths = detectedFolders.map { it.path }.toSet()

    val uploadedByFolder by viewModel.uploadedByFolder.collectAsStateWithLifecycle()
    LaunchedEffect(detectedPaths) {
        viewModel.refreshUploadedCounts(detectedPaths.toList())
    }

    // Whatever the phone actually has, listed as it was found: no fixed DCIM/Pictures list on top.
    val otherDetected = detectedFolders
    val customFolders2 = backupFolders.filterNot { it in detectedPaths }
    val allOn = detectedPaths.isNotEmpty() && detectedPaths.all { it in backupFolders }

    SettingsGroup {
        add {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_backup_all_folders),
                subtitle = when {
                    scanning -> stringResource(Res.string.settings_scanning_folders)
                    detectedFolders.isEmpty() -> stringResource(Res.string.settings_no_folders_found)
                    else -> "${otherDetected.size} · ${otherDetected.sumOf { it.mediaCount }}"
                },
                checked = allOn,
                onChange = { on -> viewModel.setBackupFolders(on, detectedPaths) }
            )
        }
        otherDetected.forEach { folder ->
            add {
                SettingsSwitchRow(
                    title = folder.name,
                    subtitle = buildString {
                        append(
                            stringResource(
                                Res.string.settings_detected_folders_counts,
                                folder.photoCount,
                                folder.videoCount,
                                folder.path
                            )
                        )
                        val uploaded = uploadedByFolder[folder.path]
                        if (uploaded != null) {
                            val missing = (folder.mediaCount - uploaded).coerceAtLeast(0)
                            append("\n$uploaded uploaded")
                            append(if (missing == 0) " · nothing missing" else " · $missing missing")
                        }
                    },
                    checked = folder.path in backupFolders,
                    onChange = { checked ->
                        if (checked) {
                            viewModel.addBackupFolder(folder.path)
                        } else {
                            viewModel.removeBackupFolder(folder.path)
                        }
                    }
                )
            }
        }
        customFolders2.forEach { folder ->
            add {
                SettingsClickRow(
                    title = folder.substringAfterLast('/'),
                    subtitle = stringResource(Res.string.backup_folder_subtitle, folder),
                    onClick = { folderToRemove = folder }
                )
            }
        }
        add {
            SettingsClickRow(
                title = stringResource(Res.string.settings_add_another_folder),
                subtitle = stringResource(Res.string.settings_choose_folder_device),
                onClick = { onPickBackupFolder() }
            )
        }
        add {
            SettingsClickRow(
                title = stringResource(Res.string.settings_rescan_folders),
                subtitle = when {
                    scanning -> stringResource(Res.string.settings_scanning_folders)
                    detectedFolders.isEmpty() -> stringResource(Res.string.settings_no_folders_found)
                    else -> stringResource(Res.string.settings_rescan_folders_subtitle)
                },
                onClick = { scanRound++ }
            )
        }
    }
}

@Composable
private fun StorageSection(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onClearCache: () -> Unit
) {
    val prefs = state.preferences
    val reclaimable by viewModel.reclaimableBytes.collectAsStateWithLifecycle()
    val duplicateScan by viewModel.duplicateScan.collectAsStateWithLifecycle()
    val scanningDuplicates by viewModel.scanningDuplicates.collectAsStateWithLifecycle()
    var showTrashDialog by remember { mutableStateOf(false) }
    var confirmFreeUpSpace by remember { mutableStateOf(false) }
    var confirmClearThumbnails by remember { mutableStateOf(false) }
    var confirmDeleteAfterUpload by remember { mutableStateOf(false) }

    duplicateScan?.let { scan ->
        ConfirmDialog(
            title = stringResource(Res.string.settings_duplicates_found_title, scan.count),
            message = stringResource(Res.string.settings_duplicates_found_message),
            confirmLabel = stringResource(Res.string.common_delete_forever),
            destructive = true,
            onConfirm = viewModel::removeDuplicates,
            onDismiss = viewModel::dismissDuplicateScan
        )
    }

    if (confirmDeleteAfterUpload) {
        ConfirmDialog(
            title = stringResource(Res.string.settings_delete_after_upload_confirm_title),
            message = stringResource(Res.string.settings_delete_after_upload_confirm),
            confirmLabel = stringResource(Res.string.settings_delete_after_upload),
            destructive = true,
            onConfirm = {
                confirmDeleteAfterUpload = false
                viewModel.update { it.copy(deleteAfterUpload = true) }
            },
            onDismiss = { confirmDeleteAfterUpload = false }
        )
    }

    if (confirmClearThumbnails) {
        ConfirmDialog(
            title = stringResource(Res.string.settings_clear_thumbnails_title),
            message = stringResource(Res.string.settings_gallery_previews_regenerated_browse),
            confirmLabel = stringResource(Res.string.common_clear),
            onConfirm = {
                confirmClearThumbnails = false
                viewModel.clearThumbnails()
            },
            onDismiss = { confirmClearThumbnails = false }
        )
    }

    if (confirmFreeUpSpace) {
        ConfirmDialog(
            title = stringResource(
                Res.string.settings_free_up_space_title,
                Formatters.bytes(reclaimable)
            ),
            message = stringResource(Res.string.settings_local_copies_files_already),
            confirmLabel = stringResource(Res.string.common_free_space),
            destructive = true,
            onConfirm = {
                confirmFreeUpSpace = false
                viewModel.freeUpSpace()
            },
            onDismiss = { confirmFreeUpSpace = false }
        )
    }

    if (showTrashDialog) {
        ChoiceDialog(
            title = stringResource(Res.string.settings_auto_clear_trash),
            options = trashDayOptions.map { it to trashDaysLabel(it) },
            selected = prefs.trashAutoClearDays,
            onSelect = { days ->
                showTrashDialog = false
                viewModel.update { it.copy(trashAutoClearDays = days) }
            },
            onDismiss = { showTrashDialog = false }
        )
    }

    val downloadLocationConfigurable = LocalDownloadLocationConfigurable.current
    val downloadFolderPicker = LocalFolderPicker.current

    // Two numbers, side by side, so a mismatch is visible instead of guessed at: what the phone
    // holds, and what the app has counted in its own library.
    val deviceMedia by viewModel.deviceMedia.collectAsStateWithLifecycle()
    val librarySlices by viewModel.storageSlices.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refreshDeviceMedia() }
    val devicePhotos = deviceMedia?.photos
    val deviceVideos = deviceMedia?.videos
    val libraryPhotos = librarySlices.firstOrNull { it.category == FileCategory.IMAGE }?.fileCount ?: 0
    val libraryVideos = librarySlices.firstOrNull { it.category == FileCategory.VIDEO }?.fileCount ?: 0
    val libraryTotal = librarySlices.sumOf { it.fileCount }

    SettingsGroup {
        add {
            SettingsClickRow(
                title = "This phone and this app",
                subtitle = buildString {
                    append("On this phone: ")
                    append(
                        if (devicePhotos == null) "counting…"
                        else "$devicePhotos photos, ${deviceVideos ?: 0} videos"
                    )
                    append("\nIn the app (everything ever uploaded): $libraryPhotos photos, $libraryVideos videos")
                    val deviceMediaFiles = (devicePhotos ?: 0) + (deviceVideos ?: 0)
                    val appMediaFiles = libraryPhotos + libraryVideos
                    if (devicePhotos != null) {
                        append(
                            if (appMediaFiles >= deviceMediaFiles) {
                                "\nThe app holds ${appMediaFiles - deviceMediaFiles} more than this phone"
                            } else {
                                "\nThis phone holds ${deviceMediaFiles - appMediaFiles} the app does not have"
                            }
                        )
                    }
                    append("\n$libraryTotal files of every kind in the app")
                    append("\nTap to count the phone again")
                },
                onClick = viewModel::refreshDeviceMedia
            )
        }
    }

    SettingsGroup {
        add {
            SettingsClickRow(
                title = "In the cloud, by kind",
                subtitle = buildString {
                    val counts = librarySlices.associate { it.category to it.fileCount }
                    fun line(name: String, category: FileCategory): String? {
                        val value = counts[category] ?: return null
                        val bytes = librarySlices.first { it.category == category }.totalBytes
                        return "$name ${value} · ${Formatters.bytes(bytes)}"
                    }
                    listOf(
                        line("Photos", FileCategory.IMAGE),
                        line("Videos", FileCategory.VIDEO),
                        line("Audio", FileCategory.AUDIO),
                        line("Documents", FileCategory.DOCUMENT),
                        line("Other", FileCategory.OTHER)
                    ).filterNotNull().forEach { append(it).append('\n') }
                    append("All files: $libraryTotal")
                },
                onClick = viewModel::refreshDeviceMedia
            )
        }
    }

    SettingsGroup {
        add {
            SettingsClickRow(
                title = stringResource(Res.string.settings_device_favorites),
                subtitle = stringResource(Res.string.settings_device_favorites_summary),
                onClick = { viewModel.importDeviceFavorites() }
            )
        }
    }

    SettingsGroup {
        add {
            SettingsClickRow(
                title = stringResource(Res.string.settings_find_duplicates),
                subtitle = if (scanningDuplicates) {
                    stringResource(Res.string.settings_scanning_duplicates)
                } else {
                    stringResource(Res.string.settings_find_duplicates_summary)
                },
                onClick = { viewModel.scanDuplicates() }
            )
        }
    }

    SettingsGroup {
        add(visible = downloadLocationConfigurable) {
            SettingsClickRow(
                title = stringResource(Res.string.settings_download_location),
                subtitle = prefs.downloadDirectory
                    ?: stringResource(Res.string.settings_download_location_default),
                onClick = {
                    downloadFolderPicker.pick { result ->
                        if (result is PickResult.Picked) {
                            viewModel.update { it.copy(downloadDirectory = result.path) }
                        }
                    }
                }
            )
        }
        add(visible = downloadLocationConfigurable && prefs.downloadDirectory != null) {
            SettingsClickRow(
                title = stringResource(Res.string.settings_download_location_reset),
                subtitle = stringResource(Res.string.settings_download_location_default),
                onClick = { viewModel.update { it.copy(downloadDirectory = null) } }
            )
        }
        add {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_delete_after_upload),
                subtitle = stringResource(Res.string.settings_delete_after_upload_summary),
                checked = prefs.deleteAfterUpload,
                onChange = { value ->
                    // Turning it off is instant; turning it on needs an explicit confirmation,
                    // because it is the only setting that can ever remove a file from the phone.
                    if (value) confirmDeleteAfterUpload = true
                    else viewModel.update { it.copy(deleteAfterUpload = false) }
                }
            )
        }
        add {
            SettingsClickRow(
                title = stringResource(Res.string.common_free_space),
                subtitle = if (reclaimable > 0) {
                    stringResource(
                        Res.string.settings_free_up_subtitle,
                        Formatters.bytes(reclaimable)
                    )
                } else {
                    stringResource(Res.string.settings_free_up_none)
                },
                onClick = {
                    if (reclaimable > 0) {
                        confirmFreeUpSpace = true
                    } else {
                        viewModel.reportNothingToFree()
                    }
                }
            )
        }
        add {
            SettingsClickRow(
                title = stringResource(Res.string.settings_clear_cache_action),
                subtitle = stringResource(
                    Res.string.settings_cache_current_size,
                    Formatters.bytes(state.cacheStats.totalBytes)
                ),
                onClick = onClearCache
            )
        }
        add {
            SettingsClickRow(
                title = stringResource(Res.string.settings_clear_thumbnails_action),
                subtitle = Formatters.bytes(state.cacheStats.thumbnailBytes),
                onClick = { confirmClearThumbnails = true }
            )
        }
        add {
            SettingsSliderRow(
                title = stringResource(Res.string.settings_cache_limit),
                value = prefs.maxCacheSizeMb / 256,
                range = 1..16,
                onChange = { value ->
                    viewModel.update { it.copy(maxCacheSizeMb = value * 256) }
                },
                valueLabel = { Formatters.bytes(it * 256L * 1024 * 1024) }
            )
        }
        add {
            SettingsClickRow(
                title = stringResource(Res.string.settings_auto_clear_trash),
                subtitle = trashDaysLabel(prefs.trashAutoClearDays),
                onClick = { showTrashDialog = true }
            )
        }
    }
}

@Composable
private fun SecuritySection(state: SettingsUiState, viewModel: SettingsViewModel) {
    val encryptionOffMessage = UiText.Resource(Res.string.settings_encryption_stays_off)
    val prefs = state.preferences
    val deviceOwnerGate = LocalDeviceOwnerGate.current
    val keyBackupWorking by viewModel.keyBackupWorking.collectAsStateWithLifecycle()
    val lockPromptTitle = stringResource(Res.string.settings_turn_off_app_lock)
    val lockPromptSubtitle = stringResource(Res.string.settings_confirm_removing_lock)
    var showLockTimeoutDialog by remember { mutableStateOf(false) }
    var showKeyBackupDialog by remember { mutableStateOf(false) }
    var showKeyRestoreDialog by remember { mutableStateOf(false) }
    val keyHint by viewModel.keyHint.collectAsStateWithLifecycle()
    var enablingEncryption by remember { mutableStateOf(false) }

    if (showKeyBackupDialog) {
        KeyBackupDialog(
            working = keyBackupWorking,
            onConfirm = { passphrase, hint ->
                showKeyBackupDialog = false
                viewModel.backUpEncryptionKey(passphrase, hint, enablingEncryption)
                enablingEncryption = false
            },
            onDismiss = {
                showKeyBackupDialog = false
                if (enablingEncryption) {
                    enablingEncryption = false
                    viewModel.notify(encryptionOffMessage)
                }
            }
        )
    }
    if (showKeyRestoreDialog) {
        KeyRestoreDialog(
            working = keyBackupWorking,
            hint = keyHint,
            onShowHint = viewModel::loadKeyHint,
            onConfirm = { passphrase ->
                showKeyRestoreDialog = false
                viewModel.restoreEncryptionKey(passphrase)
            },
            onDismiss = { showKeyRestoreDialog = false }
        )
    }

    if (prefs.encryptFiles && !prefs.keyBackupCreated) {
        KeyBackupWarning(
            onSetPassphrase = {
                enablingEncryption = false
                showKeyBackupDialog = true
            }
        )
        Spacer(Modifier.height(12.dp))
    }

    if (showLockTimeoutDialog) {
        ChoiceDialog(
            title = stringResource(Res.string.settings_auto_lock),
            options = lockTimeoutOptions.map { it to lockTimeoutLabel(it) },
            selected = prefs.autoLockTimeoutMinutes,
            onSelect = { minutes ->
                showLockTimeoutDialog = false
                viewModel.update { it.copy(autoLockTimeoutMinutes = minutes) }
            },
            onDismiss = { showLockTimeoutDialog = false }
        )
    }

    val capabilities = LocalPlatformCapabilities.current
    SettingsGroup {
        add(visible = capabilities.supportsAppLock) {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_app_lock),
                subtitle = stringResource(Res.string.settings_require_fingerprint_screen_lock),
                checked = prefs.appLockEnabled,
                onChange = { value ->
                    if (value) {
                        viewModel.update { it.copy(appLockEnabled = true) }
                    } else {
                        deviceOwnerGate.require(
                            title = lockPromptTitle,
                            subtitle = lockPromptSubtitle,
                            onDenied = { error ->
                                error?.let { viewModel.notify(UiText.Plain(it)) }
                            }
                        ) {
                            viewModel.update { it.copy(appLockEnabled = false) }
                        }
                    }
                }
            )
        }
        add(visible = capabilities.supportsAppLock && prefs.appLockEnabled) {
            SettingsClickRow(
                title = stringResource(Res.string.settings_auto_lock),
                subtitle = lockTimeoutLabel(prefs.autoLockTimeoutMinutes),
                onClick = { showLockTimeoutDialog = true }
            )
        }
        add(visible = capabilities.supportsScreenCaptureBlocking) {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_block_screenshots),
                subtitle = stringResource(Res.string.settings_hides_app_screenshots_screen),
                checked = prefs.blockScreenCapture,
                onChange = { value ->
                    viewModel.update { it.copy(blockScreenCapture = value) }
                }
            )
        }
        add {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_encrypt_uploads),
                subtitle = stringResource(Res.string.settings_files_sealed_leaving_device),
                checked = prefs.encryptFiles,
                onChange = { value ->
                    if (value) {
                        if (prefs.keyBackupCreated) {
                            viewModel.enableEncryption()
                        } else {
                            enablingEncryption = true
                            showKeyBackupDialog = true
                        }
                    } else {
                        viewModel.disableEncryption()
                    }
                }
            )
        }
        add(visible = prefs.encryptFiles) {
            SettingsClickRow(
                title = if (prefs.keyBackupCreated) {
                    stringResource(Res.string.settings_change_passphrase)
                } else {
                    stringResource(Res.string.settings_set_passphrase)
                },
                subtitle = if (prefs.keyBackupCreated) {
                    stringResource(Res.string.settings_key_backup_stored)
                } else {
                    stringResource(Res.string.settings_required_before_encrypt)
                },
                onClick = {
                    enablingEncryption = false
                    showKeyBackupDialog = true
                }
            )
        }
        add {
            SettingsClickRow(
                title = stringResource(Res.string.settings_restore_encryption_key),
                subtitle = stringResource(Res.string.settings_unlock_files_encrypted_earlier),
                onClick = { showKeyRestoreDialog = true }
            )
        }
        add {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_encrypt_thumbnails),
                subtitle = stringResource(Res.string.settings_protects_cached_previews_device),
                checked = prefs.encryptThumbnails,
                onChange = { value ->
                    viewModel.update { it.copy(encryptThumbnails = value) }
                }
            )
        }
    }
}

@Composable
private fun KeyBackupWarning(onSetPassphrase: () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.settings_no_recovery_passphrase),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Text(
                    text = stringResource(Res.string.settings_uploads_stay_unencrypted_set),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            Spacer(Modifier.width(12.dp))
            TextButton(onClick = onSetPassphrase) {
                Text(
                    text = stringResource(Res.string.settings_set),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@Composable
private fun AppearanceSection(state: SettingsUiState, viewModel: SettingsViewModel) {
    val prefs = state.preferences
    val capabilities = LocalPlatformCapabilities.current
    var showThemeDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    if (showThemeDialog) {
        ChoiceDialog(
            title = stringResource(Res.string.settings_theme),
            options = AppTheme.entries.zip(stringArrayResource(Res.array.theme_labels)),
            selected = prefs.theme,
            onSelect = { choice ->
                showThemeDialog = false
                viewModel.update { it.copy(theme = choice) }
            },
            onDismiss = { showThemeDialog = false }
        )
    }

    if (showLanguageDialog) {
        ChoiceDialog(
            title = stringResource(Res.string.settings_language),
            options = AppLanguage.entries.zip(stringArrayResource(Res.array.language_labels)),
            selected = prefs.language,
            onSelect = { choice ->
                showLanguageDialog = false
                viewModel.update { it.copy(language = choice) }
            },
            onDismiss = { showLanguageDialog = false }
        )
    }

    SettingsGroup {
        add {
            SettingsClickRow(
                title = stringResource(Res.string.settings_theme),
                subtitle = when (prefs.theme) {
                    AppTheme.LIGHT -> stringResource(Res.string.theme_light)
                    AppTheme.DARK -> stringResource(Res.string.theme_dark)
                    AppTheme.SYSTEM -> stringResource(Res.string.theme_system)
                },
                onClick = { showThemeDialog = true }
            )
        }
        add {
            SettingsClickRow(
                title = stringResource(Res.string.settings_language),
                subtitle = when (prefs.language) {
                    AppLanguage.SYSTEM -> stringResource(Res.string.language_system)
                    AppLanguage.ENGLISH -> stringResource(Res.string.language_english)
                    AppLanguage.RUSSIAN -> stringResource(Res.string.language_russian)
                    AppLanguage.PORTUGUESE_BR -> stringResource(Res.string.language_portuguese_br)
                    AppLanguage.CHINESE_SIMPLIFIED -> stringResource(Res.string.language_chinese)
                    AppLanguage.SPANISH -> stringResource(Res.string.language_spanish)
                    AppLanguage.INDONESIAN -> stringResource(Res.string.language_indonesian)
                },
                onClick = { showLanguageDialog = true }
            )
        }
        add(visible = capabilities.supportsDynamicColor) {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_dynamic_color),
                subtitle = stringResource(Res.string.settings_use_wallpaper_colors_available),
                checked = prefs.dynamicColor,
                onChange = { value -> viewModel.update { it.copy(dynamicColor = value) } }
            )
        }
        add {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_grid_view),
                checked = prefs.viewMode == ViewMode.GRID,
                onChange = { value ->
                    viewModel.update {
                        it.copy(viewMode = if (value) ViewMode.GRID else ViewMode.LIST)
                    }
                }
            )
        }
        add(visible = prefs.viewMode == ViewMode.GRID) {
            SettingsSliderRow(
                title = stringResource(Res.string.settings_grid_columns),
                value = prefs.gridSize,
                range = 2..6,
                onChange = { value -> viewModel.update { it.copy(gridSize = value) } }
            )
        }
        add {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_gallery_grid_view),
                checked = prefs.galleryViewMode == ViewMode.GRID,
                onChange = { value ->
                    viewModel.update {
                        it.copy(galleryViewMode = if (value) ViewMode.GRID else ViewMode.LIST)
                    }
                }
            )
        }
        add(visible = prefs.galleryViewMode == ViewMode.GRID) {
            SettingsSliderRow(
                title = stringResource(Res.string.settings_gallery_grid_columns),
                value = prefs.galleryGridSize,
                range = 2..6,
                onChange = { value -> viewModel.update { it.copy(galleryGridSize = value) } }
            )
        }
        add(visible = prefs.viewMode == ViewMode.LIST || prefs.galleryViewMode == ViewMode.LIST) {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_compact_layout),
                subtitle = stringResource(Res.string.settings_tighter_list_rows_without),
                checked = prefs.layoutDensity == LayoutDensity.COMPACT,
                onChange = { value ->
                    viewModel.update {
                        it.copy(
                            layoutDensity = if (value) LayoutDensity.COMPACT
                            else LayoutDensity.COMFORTABLE
                        )
                    }
                }
            )
        }
        add {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_link_previews),
                subtitle = stringResource(Res.string.settings_link_previews_subtitle),
                checked = prefs.linkPreviews,
                onChange = { value -> viewModel.update { it.copy(linkPreviews = value) } }
            )
        }
        add {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_recent_files),
                subtitle = stringResource(Res.string.settings_recent_files_subtitle),
                checked = prefs.showRecentFiles,
                onChange = { value -> viewModel.update { it.copy(showRecentFiles = value) } }
            )
        }
        add {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_hidden_shortcut),
                subtitle = stringResource(Res.string.settings_shows_hidden_collection_home),
                checked = prefs.showHiddenFiles,
                onChange = { value -> viewModel.update { it.copy(showHiddenFiles = value) } }
            )
        }
        add {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_archived_shortcut),
                subtitle = stringResource(Res.string.settings_shows_archived_collection_home),
                checked = prefs.showArchivedFiles,
                onChange = { value ->
                    viewModel.update { it.copy(showArchivedFiles = value) }
                }
            )
        }
    }
}

@Composable
private fun PlaybackSection(state: SettingsUiState, viewModel: SettingsViewModel) {
    val prefs = state.preferences
    SettingsGroup {
        add {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_stream_downloading),
                subtitle = stringResource(Res.string.settings_play_videos_load_instead),
                checked = prefs.streamBeforeDownload,
                onChange = { value ->
                    viewModel.update { it.copy(streamBeforeDownload = value) }
                }
            )
        }
        add {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_background_playback),
                checked = prefs.backgroundPlayback,
                onChange = { value ->
                    viewModel.update { it.copy(backgroundPlayback = value) }
                }
            )
        }
    }
}

@Composable
private fun NotificationsSection(state: SettingsUiState, viewModel: SettingsViewModel) {
    val prefs = state.preferences
    SettingsGroup {
        add {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_backup_results),
                checked = prefs.backupNotifications,
                onChange = { value ->
                    viewModel.update { it.copy(backupNotifications = value) }
                }
            )
        }
        add {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_failures),
                checked = prefs.failureNotifications,
                onChange = { value ->
                    viewModel.update { it.copy(failureNotifications = value) }
                }
            )
        }
    }
}

@Composable
private fun AdvancedSection(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onOpenProxy: () -> Unit
) {
    val prefs = state.preferences
    SettingsGroup {
        add {
            SettingsClickRow(
                title = stringResource(Res.string.settings_proxy),
                subtitle = stringResource(Res.string.settings_proxy_subtitle),
                onClick = onOpenProxy
            )
        }
        add {
            SettingsSliderRow(
                title = stringResource(Res.string.settings_parallel_transfers),
                value = prefs.transferConcurrency,
                range = 1..6,
                onChange = { value ->
                    viewModel.update { it.copy(transferConcurrency = value) }
                }
            )
        }
        add {
            SettingsSliderRow(
                title = stringResource(Res.string.settings_retry_attempts),
                value = prefs.transferRetryCount,
                range = 0..10,
                onChange = { value ->
                    viewModel.update { it.copy(transferRetryCount = value) }
                }
            )
        }
        add {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_transfers_wi_fi_only),
                subtitle = stringResource(Res.string.settings_transfers_wi_fi_only_summary),
                checked = !prefs.allowMeteredTransfers,
                onChange = { value ->
                    viewModel.update { it.copy(allowMeteredTransfers = !value) }
                }
            )
        }
        add {
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_debug_logging),
                checked = prefs.debugLogging,
                onChange = { value -> viewModel.update { it.copy(debugLogging = value) } }
            )
        }
        if (prefs.debugLogging) {
            add {
                SettingsClickRow(
                    title = stringResource(Res.string.settings_share_debug_log),
                    subtitle = stringResource(Res.string.settings_share_debug_log_subtitle),
                    onClick = viewModel::shareDebugLog
                )
            }
        }
    }
}

private val intervalOptions = listOf(1, 2, 4, 6, 12, 24, 48)

@Composable
private fun intervalLabel(hours: Int): String =
    labelFor(Res.array.backup_interval_labels, intervalOptions, hours) { "$it h" }

private val sizeLimitOptions = listOf(0, 100, 500, 1000, 2000, 4000)

@Composable
private fun sizeLimitLabel(mb: Int): String =
    labelFor(Res.array.backup_size_limit_labels, sizeLimitOptions, mb) { "$it MB" }

private val lockTimeoutOptions = listOf(0, 1, 5, 10, 15, 30)

@Composable
private fun lockTimeoutLabel(minutes: Int): String =
    labelFor(Res.array.lock_timeout_labels, lockTimeoutOptions, minutes) { "$it min" }

private val trashDayOptions = listOf(0, 1, 7, 30, 60, 90, 365)

@Composable
private fun trashDaysLabel(days: Int): String =
    labelFor(Res.array.trash_clear_labels, trashDayOptions, days) { "$it d" }

/**
 * Labels live in arrays.xml so translations can reword them; a value outside the set shows as a
 * number.
 */
@Composable
private fun labelFor(
    arrayId: StringArrayResource,
    values: List<Int>,
    value: Int,
    fallback: (Int) -> String
): String {
    val labels = stringArrayResource(arrayId)
    val index = values.indexOf(value)
    return labels.getOrNull(index) ?: fallback(value)
}

@Composable
private fun ChannelCriteria() {
    Text(
        text = stringResource(Res.string.settings_shown_channels_private_owned),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
