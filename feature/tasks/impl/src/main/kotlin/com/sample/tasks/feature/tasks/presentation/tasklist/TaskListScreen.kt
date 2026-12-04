package com.sample.tasks.feature.tasks.presentation.tasklist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.sample.tasks.core.presentation.component.AppEmptyState
import com.sample.tasks.core.presentation.component.AppErrorState
import com.sample.tasks.core.presentation.component.AppLoadingIndicator
import com.sample.tasks.core.presentation.component.AppTextField
import com.sample.tasks.core.presentation.component.AppTopBar
import com.sample.tasks.core.presentation.snackbar.LocalSnackbarHostState
import com.sample.tasks.core.presentation.text.asString
import com.sample.tasks.core.presentation.theme.AppTheme
import com.sample.tasks.core.presentation.theme.ContentWidth
import com.sample.tasks.core.presentation.theme.Spacing
import com.sample.tasks.feature.tasks.R
import com.sample.tasks.feature.tasks.domain.model.Priority
import com.sample.tasks.feature.tasks.domain.model.Task
import com.sample.tasks.feature.tasks.domain.model.TaskSort
import com.sample.tasks.feature.tasks.presentation.component.TaskItem
import com.sample.tasks.feature.tasks.presentation.component.TaskListItem
import com.sample.tasks.feature.tasks.presentation.component.labelRes
import java.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(state: TaskListState, onIntent: (TaskListIntent) -> Unit) {
    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.tasks_title_list),
                actions = {
                    SortButton(state = state, onIntent = onIntent)
                    FilterButton(activeCount = state.filter.activeCount, onClick = {
                        onIntent(TaskListIntent.FilterClicked)
                    })
                },
            )
        },
        snackbarHost = { SnackbarHost(LocalSnackbarHostState.current) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onIntent(TaskListIntent.AddClicked) },
                modifier = Modifier.testTag(TaskListTestTags.ADD_BUTTON),
            ) {
                Icon(imageVector = Icons.Outlined.Add, contentDescription = stringResource(R.string.tasks_button_add))
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(modifier = Modifier.widthIn(max = ContentWidth.max)) {
                if (state.isOffline) OfflineBanner()
                AppTextField(
                    state = state.searchField,
                    label = stringResource(R.string.tasks_label_search),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.medium, vertical = Spacing.small),
                    leadingIcon = { Icon(imageVector = Icons.Outlined.Search, contentDescription = null) },
                )
                PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = { onIntent(TaskListIntent.Refreshed) },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    TaskListBody(content = state.content, onIntent = onIntent)
                }
            }
        }
    }

    if (state.showFilterSheet) {
        TaskFilterSheet(filter = state.filter, categories = state.categories, onIntent = onIntent)
    }
}

@Composable
private fun TaskListBody(content: TaskListContent, onIntent: (TaskListIntent) -> Unit) {
    when (content) {
        TaskListContent.Loading -> AppLoadingIndicator()

        TaskListContent.Empty -> AppEmptyState(
            text = stringResource(R.string.tasks_message_empty),
            actionText = stringResource(R.string.tasks_button_add),
            onActionClick = { onIntent(TaskListIntent.AddClicked) },
        )

        TaskListContent.NoResults -> AppEmptyState(
            text = stringResource(R.string.tasks_message_no_results),
            actionText = stringResource(R.string.tasks_button_clear_filter),
            onActionClick = { onIntent(TaskListIntent.ClearFilterClicked) },
        )

        is TaskListContent.Error -> AppErrorState(
            text = content.message.asString(),
            onRetryClick = { onIntent(TaskListIntent.RetryClicked) },
        )

        is TaskListContent.Tasks -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = Spacing.fabClearance),
        ) {
            items(items = content.items, key = { it.task.id }) { item ->
                TaskListItem(
                    item = item,
                    onClick = { onIntent(TaskListIntent.TaskClicked(item.task.id)) },
                    onCompletedChange = { isCompleted ->
                        onIntent(TaskListIntent.CompletedToggled(taskId = item.task.id, isCompleted = isCompleted))
                    },
                    modifier = Modifier.testTag(TaskListTestTags.TASK_ITEM),
                )
            }
        }
    }
}

@Composable
private fun SortButton(state: TaskListState, onIntent: (TaskListIntent) -> Unit) {
    Box {
        IconButton(onClick = { onIntent(TaskListIntent.SortClicked) }) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.Sort,
                contentDescription = stringResource(R.string.tasks_button_sort),
            )
        }
        DropdownMenu(expanded = state.showSortMenu, onDismissRequest = { onIntent(TaskListIntent.SortMenuDismissed) }) {
            TaskSort.entries.forEach { sort ->
                DropdownMenuItem(
                    text = { Text(text = stringResource(sort.labelRes())) },
                    onClick = { onIntent(TaskListIntent.SortSelected(sort)) },
                    modifier = Modifier.semantics {
                        role = Role.RadioButton
                        selected = state.sort == sort
                    },
                    leadingIcon = { RadioButton(selected = state.sort == sort, onClick = null) },
                )
            }
        }
    }
}

@Composable
private fun FilterButton(activeCount: Int, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        BadgedBox(badge = { if (activeCount > 0) Badge { Text(text = activeCount.toString()) } }) {
            Icon(
                imageVector = Icons.Outlined.FilterList,
                contentDescription = stringResource(R.string.tasks_button_filter),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun TaskListScreenPreview() {
    AppTheme {
        TaskListScreen(
            state = TaskListState(
                content = TaskListContent.Tasks(
                    listOf(
                        TaskItem(
                            task = Task(
                                id = "1",
                                title = "Buy groceries",
                                note = "",
                                categoryId = null,
                                priority = Priority.NORMAL,
                                dueDate = null,
                                isCompleted = false,
                                updatedAt = Instant.now(),
                            ),
                            category = null,
                            isOverdue = false,
                        ),
                    ),
                ),
            ),
            onIntent = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun TaskListScreenEmptyPreview() {
    AppTheme {
        TaskListScreen(state = TaskListState(content = TaskListContent.Empty, isOffline = true), onIntent = {})
    }
}
