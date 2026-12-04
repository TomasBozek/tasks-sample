package com.sample.tasks.feature.tasks.presentation.taskdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.sample.tasks.core.presentation.component.AppDialog
import com.sample.tasks.core.presentation.component.AppEmptyState
import com.sample.tasks.core.presentation.component.AppLoadingIndicator
import com.sample.tasks.core.presentation.component.AppTopBar
import com.sample.tasks.core.presentation.snackbar.LocalSnackbarHostState
import com.sample.tasks.core.presentation.theme.AppTheme
import com.sample.tasks.core.presentation.theme.ContentWidth
import com.sample.tasks.core.presentation.theme.Spacing
import com.sample.tasks.feature.tasks.R
import com.sample.tasks.feature.tasks.domain.model.Category
import com.sample.tasks.feature.tasks.domain.model.CategoryColor
import com.sample.tasks.feature.tasks.domain.model.Priority
import com.sample.tasks.feature.tasks.domain.model.Task
import com.sample.tasks.feature.tasks.domain.model.TaskSyncStatus
import com.sample.tasks.feature.tasks.presentation.component.CategoryLabel
import com.sample.tasks.feature.tasks.presentation.component.formattedDate
import com.sample.tasks.feature.tasks.presentation.component.formattedDateTime
import com.sample.tasks.feature.tasks.presentation.component.labelRes
import java.time.Instant
import java.time.LocalDate
import com.sample.tasks.core.presentation.R as CoreR

@Composable
fun TaskDetailScreen(state: TaskDetailState, onIntent: (TaskDetailIntent) -> Unit) {
    val isLoaded = state.content is TaskDetailContent.Loaded
    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.tasks_title_detail),
                onBackClick = { onIntent(TaskDetailIntent.BackClicked) },
                actions = { if (isLoaded) DetailActions(showMenu = state.showMenu, onIntent = onIntent) },
            )
        },
        snackbarHost = { SnackbarHost(LocalSnackbarHostState.current) },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            when (val content = state.content) {
                TaskDetailContent.Loading -> AppLoadingIndicator()

                TaskDetailContent.NotFound -> AppEmptyState(
                    text = stringResource(R.string.tasks_message_task_not_found),
                    actionText = stringResource(CoreR.string.common_button_back),
                    onActionClick = { onIntent(TaskDetailIntent.BackClicked) },
                )

                is TaskDetailContent.Loaded -> TaskDetailBody(
                    task = content.task,
                    category = content.category,
                    onIntent = onIntent,
                )
            }
        }
    }

    if (state.showDeleteDialog) {
        AppDialog(
            title = stringResource(R.string.tasks_dialog_delete_title),
            text = stringResource(R.string.tasks_dialog_delete_text),
            confirmText = stringResource(R.string.tasks_button_delete),
            dismissText = stringResource(CoreR.string.common_button_cancel),
            onConfirm = { onIntent(TaskDetailIntent.DeleteConfirmed) },
            onDismiss = { onIntent(TaskDetailIntent.DeleteDismissed) },
        )
    }
}

@Composable
private fun DetailActions(showMenu: Boolean, onIntent: (TaskDetailIntent) -> Unit) {
    IconButton(onClick = { onIntent(TaskDetailIntent.EditClicked) }) {
        Icon(imageVector = Icons.Outlined.Edit, contentDescription = stringResource(R.string.tasks_button_edit))
    }
    Box {
        IconButton(onClick = { onIntent(TaskDetailIntent.MenuClicked) }) {
            Icon(imageVector = Icons.Outlined.MoreVert, contentDescription = stringResource(R.string.tasks_button_more))
        }
        DropdownMenu(expanded = showMenu, onDismissRequest = { onIntent(TaskDetailIntent.MenuDismissed) }) {
            DropdownMenuItem(
                text = { Text(text = stringResource(R.string.tasks_button_delete)) },
                leadingIcon = { Icon(imageVector = Icons.Outlined.Delete, contentDescription = null) },
                onClick = { onIntent(TaskDetailIntent.DeleteClicked) },
            )
        }
    }
}

@Composable
private fun TaskDetailBody(task: Task, category: Category?, onIntent: (TaskDetailIntent) -> Unit) {
    Column(
        modifier = Modifier
            .widthIn(max = ContentWidth.max)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.medium),
    ) {
        if (task.isChangedElsewhere) {
            ChangedElsewhereBanner(onDismiss = {
                onIntent(TaskDetailIntent.ChangedElsewhereDismissed)
            })
        }
        Text(text = task.title, style = MaterialTheme.typography.headlineSmall)
        Row(
            modifier = Modifier
                .toggleable(
                    value = task.isCompleted,
                    role = Role.Switch,
                    onValueChange = { onIntent(TaskDetailIntent.CompletedToggled(isCompleted = it)) },
                )
                .minimumInteractiveComponentSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = stringResource(R.string.tasks_label_completed), modifier = Modifier.weight(1f))
            Switch(checked = task.isCompleted, onCheckedChange = null)
        }
        if (task.note.isNotBlank()) Text(text = task.note, style = MaterialTheme.typography.bodyLarge)
        HorizontalDivider()
        InfoRow(label = stringResource(R.string.tasks_label_category)) {
            category?.let { CategoryLabel(category = it) }
                ?: Text(text = stringResource(R.string.tasks_value_no_category))
        }
        InfoRow(label = stringResource(R.string.tasks_label_priority)) {
            Text(text = stringResource(task.priority.labelRes()))
        }
        InfoRow(label = stringResource(R.string.tasks_label_due_date)) {
            Text(text = task.dueDate?.formattedDate() ?: stringResource(R.string.tasks_value_no_due_date))
        }
        InfoRow(label = stringResource(R.string.tasks_label_last_changed)) {
            Text(text = task.updatedAt.formattedDateTime())
        }
        InfoRow(label = stringResource(R.string.tasks_label_sync)) {
            Text(text = stringResource(task.syncStatus.labelRes()))
        }
    }
}

@Composable
private fun ChangedElsewhereBanner(onDismiss: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = MaterialTheme.shapes.medium) {
        Row(
            modifier = Modifier.padding(start = Spacing.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.tasks_message_changed_elsewhere),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
            )
            TextButton(onClick = onDismiss) { Text(text = stringResource(CoreR.string.common_button_ok)) }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: @Composable () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        value()
    }
}

@PreviewLightDark
@Composable
private fun TaskDetailScreenPreview() {
    AppTheme {
        TaskDetailScreen(
            state = TaskDetailState(
                content = TaskDetailContent.Loaded(
                    task = Task(
                        id = "1",
                        title = "Prepare the quarterly report",
                        note = "Numbers from finance are in the shared folder.",
                        categoryId = "work",
                        priority = Priority.HIGH,
                        dueDate = LocalDate.now(),
                        isCompleted = false,
                        updatedAt = Instant.now(),
                        syncStatus = TaskSyncStatus.SYNCED,
                        isChangedElsewhere = true,
                    ),
                    category = Category(id = "work", name = "Work", color = CategoryColor.BLUE),
                ),
            ),
            onIntent = {},
        )
    }
}
