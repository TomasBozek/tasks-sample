package com.sample.tasks.feature.tasks.presentation.tasklist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.sample.tasks.core.presentation.component.AppButton
import com.sample.tasks.core.presentation.theme.AppTheme
import com.sample.tasks.core.presentation.theme.Spacing
import com.sample.tasks.feature.tasks.R
import com.sample.tasks.feature.tasks.domain.model.Category
import com.sample.tasks.feature.tasks.domain.model.CategoryColor
import com.sample.tasks.feature.tasks.domain.model.Priority
import com.sample.tasks.feature.tasks.domain.model.StatusFilter
import com.sample.tasks.feature.tasks.domain.model.TaskFilter
import com.sample.tasks.feature.tasks.presentation.component.CategoryDot
import com.sample.tasks.feature.tasks.presentation.component.labelRes
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskFilterSheet(filter: TaskFilter, categories: List<Category>, onIntent: (TaskListIntent) -> Unit) {
    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = { onIntent(TaskListIntent.FilterSheetDismissed) },
        sheetState = sheetState,
    ) {
        TaskFilterContent(
            filter = filter,
            categories = categories,
            onIntent = onIntent,
            onDone = {
                scope.launch { sheetState.hide() }.invokeOnCompletion {
                    if (!sheetState.isVisible) onIntent(TaskListIntent.FilterSheetDismissed)
                }
            },
        )
    }
}

@Composable
private fun TaskFilterContent(
    filter: TaskFilter,
    categories: List<Category>,
    onIntent: (TaskListIntent) -> Unit,
    onDone: () -> Unit,
) {
    Column(
        modifier = Modifier.padding(horizontal = Spacing.large).padding(bottom = Spacing.large),
        verticalArrangement = Arrangement.spacedBy(Spacing.medium),
    ) {
        Section(title = stringResource(R.string.tasks_label_status)) {
            StatusFilter.entries.forEach { status ->
                FilterChip(
                    selected = filter.status == status,
                    onClick = { onIntent(TaskListIntent.StatusFilterSelected(status)) },
                    label = { Text(text = stringResource(status.labelRes())) },
                )
            }
        }
        Section(title = stringResource(R.string.tasks_label_priority)) {
            Priority.entries.forEach { priority ->
                FilterChip(
                    selected = priority in filter.priorities,
                    onClick = { onIntent(TaskListIntent.PriorityFilterToggled(priority)) },
                    label = { Text(text = stringResource(priority.labelRes())) },
                )
            }
        }
        if (categories.isNotEmpty()) {
            Section(title = stringResource(R.string.tasks_label_category)) {
                categories.forEach { category ->
                    FilterChip(
                        selected = category.id in filter.categoryIds,
                        onClick = { onIntent(TaskListIntent.CategoryFilterToggled(category.id)) },
                        label = { Text(text = category.name) },
                        leadingIcon = { CategoryDot(color = category.color) },
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.small, Alignment.End),
        ) {
            TextButton(onClick = { onIntent(TaskListIntent.ClearFilterClicked) }) {
                Text(text = stringResource(R.string.tasks_button_clear_filter))
            }
            AppButton(text = stringResource(R.string.tasks_button_done), onClick = onDone)
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
        Text(text = title, style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) { content() }
    }
}

@PreviewLightDark
@Composable
private fun TaskFilterContentPreview() {
    AppTheme {
        Surface {
            TaskFilterContent(
                filter = TaskFilter(status = StatusFilter.OPEN, priorities = setOf(Priority.HIGH)),
                categories = listOf(
                    Category(id = "work", name = "Work", color = CategoryColor.BLUE),
                    Category(id = "home", name = "Home", color = CategoryColor.GREEN),
                ),
                onIntent = {},
                onDone = {},
            )
        }
    }
}
