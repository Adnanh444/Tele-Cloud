package com.adnan.memoracloud.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.adnan.memoracloud.domain.model.DeleteScope
import com.adnan.memoracloud.resources.Res
import com.adnan.memoracloud.resources.common_cancel
import com.adnan.memoracloud.resources.common_move_trash
import com.adnan.memoracloud.resources.files_delete_scope_both
import com.adnan.memoracloud.resources.files_delete_scope_both_summary
import com.adnan.memoracloud.resources.files_delete_scope_title
import org.jetbrains.compose.resources.stringResource

/**
 * One question, one answer. Google Photos asks the same way: the item goes to the Bin, and it can be
 * taken back out. Here the cloud copy sits in Trash for 60 days and the phone copy goes to the phone's
 * own Trash, so either one can be recovered from where it lives.
 */
@Composable
fun DeleteScopeDialog(
    count: Int,
    onSelect: (DeleteScope) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.files_delete_scope_title, count)) },
        text = { Text(stringResource(Res.string.files_delete_scope_both_summary)) },
        confirmButton = {
            TextButton(onClick = { onSelect(DeleteScope.BOTH) }) {
                Text(stringResource(Res.string.common_move_trash))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.common_cancel))
            }
        }
    )
}

@Composable
private fun DeleteScopeRow(
    title: String,
    summary: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = summary,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
