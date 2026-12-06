package com.adnan.memoracloud.presentation.people

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Portrait
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adnan.memoracloud.domain.model.DriveFile
import com.adnan.memoracloud.domain.model.Person
import com.adnan.memoracloud.presentation.components.DeleteScopeDialog
import com.adnan.memoracloud.presentation.components.EmptyState
import com.adnan.memoracloud.presentation.components.FileThumbnail
import com.adnan.memoracloud.presentation.components.liftedTopAppBarColors
import com.adnan.memoracloud.resources.Res
import com.adnan.memoracloud.resources.common_back
import com.adnan.memoracloud.resources.common_move_trash
import com.adnan.memoracloud.resources.people_best_face
import com.adnan.memoracloud.resources.people_no_faces_yet
import com.adnan.memoracloud.resources.people_scan_now
import com.adnan.memoracloud.resources.people_scan_faces
import com.adnan.memoracloud.resources.people_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeopleScreen(
    onBack: () -> Unit,
    onOpenFile: (DriveFile) -> Unit,
    viewModel: PeopleViewModel = koinViewModel()
) {
    val people by viewModel.people.collectAsStateWithLifecycle()
    val scanState by viewModel.scanState.collectAsStateWithLifecycle()
    val selectedId by viewModel.selectedId.collectAsStateWithLifecycle()
    val photos by viewModel.photos.collectAsStateWithLifecycle()
    val askDelete by viewModel.askDelete.collectAsStateWithLifecycle()
    val selected = people.firstOrNull { it.id == selectedId }

    if (askDelete) {
        DeleteScopeDialog(
            count = photos.size,
            onSelect = viewModel::deletePhotos,
            onDismiss = viewModel::dismissDelete
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = liftedTopAppBarColors(false),
                title = {
                    Text(
                        text = selected?.name ?: stringResource(Res.string.people_title),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (selected != null) viewModel.closePerson() else onBack()
                        }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.common_back)
                        )
                    }
                },
                actions = {
                    if (selected != null) {
                        IconButton(onClick = viewModel::useBestCover) {
                            Icon(
                                Icons.Filled.Portrait,
                                contentDescription = stringResource(Res.string.people_best_face)
                            )
                        }
                        IconButton(onClick = viewModel::requestDelete) {
                            Icon(
                                Icons.Filled.DeleteOutline,
                                contentDescription = stringResource(Res.string.common_move_trash)
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (scanState.running) {
                LinearProgressIndicator(
                    progress = { scanState.progress },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            when {
                selected != null -> PhotoGrid(photos, onOpenFile)
                people.isEmpty() -> EmptyState(
                    icon = Icons.Filled.Person,
                    title = stringResource(Res.string.people_no_faces_yet),
                    description = stringResource(Res.string.people_scan_faces),
                    actionLabel = stringResource(Res.string.people_scan_now),
                    onAction = { viewModel.startScan() }
                )

                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    items(people, key = { person -> person.id }) { person ->
                        PersonCell(person = person, onClick = { viewModel.openPerson(person.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonCell(person: Person, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            val cover = person.cover
            if (cover != null) {
                FileThumbnail(
                    file = cover,
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                )
            } else {
                Icon(
                    Icons.Filled.Person,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Text(
            text = "${person.photoCount}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@Composable
private fun PhotoGrid(files: List<DriveFile>, onOpenFile: (DriveFile) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(files, key = { file -> file.id }) { file ->
            FileThumbnail(
                file = file,
                modifier = Modifier
                    .aspectRatio(1f)
                    .clip(MaterialTheme.shapes.small)
                    .clickable { onOpenFile(file) }
            )
        }
    }
}
