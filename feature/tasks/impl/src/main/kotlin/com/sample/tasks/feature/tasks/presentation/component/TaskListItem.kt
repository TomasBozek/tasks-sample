package com.sample.tasks.feature.tasks.presentation.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.sample.tasks.core.presentation.theme.AppTheme
import com.sample.tasks.core.presentation.theme.Spacing
import com.sample.tasks.feature.tasks.R
import com.sample.tasks.feature.tasks.domain.model.Category
import com.sample.tasks.feature.tasks.domain.model.CategoryColor
import com.sample.tasks.feature.tasks.domain.model.Priority
import com.sample.tasks.feature.tasks.domain.model.Task
import com.sample.tasks.feature.tasks.domain.model.TaskSyncStatus
import java.time.Instant
import java.time.LocalDate

@Composable
fun TaskListItem(
    item: TaskItem,
    onClick: () -> Unit,
    onCompletedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val task = item.task
    val checkboxLabel = stringResource(R.string.tasks_label_completed_task, task.title)
    ListItem(
        modifier = modifier.clickable(onClick = onClick),
        leadingContent = {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = onCompletedChange,
                modifier = Modifier.semantics { contentDescription = checkboxLabel },
            )
        },
        supportingContent = { TaskMetadataRow(item) },
        trailingContent = { SyncStatusIcon(task.syncStatus) },
    ) {
        Text(
            text = task.title,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
        )
    }
}

@Composable
private fun TaskMetadataRow(item: TaskItem) {
    val task = item.task
    Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        item.category?.let { CategoryLabel(category = it) }
        task.dueDate?.let { dueDate ->
            val colors = MaterialTheme.colorScheme
            Text(
                text = dueDate.formattedDate(),
                style = MaterialTheme.typography.labelMedium,
                color = if (item.isOverdue) colors.error else colors.onSurfaceVariant,
            )
        }
        if (task.priority == Priority.HIGH) {
            Text(
                text = stringResource(R.string.tasks_priority_high),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun SyncStatusIcon(syncStatus: TaskSyncStatus) {
    when (syncStatus) {
        TaskSyncStatus.SYNCED -> Unit

        TaskSyncStatus.PENDING -> Icon(
            imageVector = Icons.Outlined.Schedule,
            contentDescription = stringResource(R.string.tasks_sync_pending),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        TaskSyncStatus.FAILED -> Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = stringResource(R.string.tasks_sync_failed),
            tint = MaterialTheme.colorScheme.error,
        )
    }
}

@PreviewLightDark
@Composable
private fun TaskListItemPreview() {
    AppTheme {
        Surface {
            TaskListItem(
                item = TaskItem(
                    task = Task(
                        id = "1",
                        title = "Prepare the quarterly report",
                        note = "",
                        categoryId = "work",
                        priority = Priority.HIGH,
                        dueDate = LocalDate.now().plusDays(2),
                        isCompleted = false,
                        updatedAt = Instant.now(),
                        syncStatus = TaskSyncStatus.PENDING,
                    ),
                    category = Category(id = "work", name = "Work", color = CategoryColor.BLUE),
                    isOverdue = false,
                ),
                onClick = {},
                onCompletedChange = {},
            )
        }
    }
}
