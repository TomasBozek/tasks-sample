package com.sample.tasks.feature.tasks.presentation.categorydetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.sample.tasks.core.presentation.component.AppEmptyState
import com.sample.tasks.core.presentation.component.AppLoadingIndicator
import com.sample.tasks.core.presentation.component.AppTopBar
import com.sample.tasks.core.presentation.snackbar.LocalSnackbarHostState
import com.sample.tasks.core.presentation.theme.AppTheme
import com.sample.tasks.core.presentation.theme.ContentWidth
import com.sample.tasks.core.presentation.theme.DotSize
import com.sample.tasks.core.presentation.theme.Spacing
import com.sample.tasks.feature.tasks.R
import com.sample.tasks.feature.tasks.domain.model.Category
import com.sample.tasks.feature.tasks.domain.model.CategoryColor
import com.sample.tasks.feature.tasks.presentation.component.CategoryDot
import com.sample.tasks.feature.tasks.presentation.component.TaskListItem
import com.sample.tasks.core.presentation.R as CoreR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDetailScreen(state: CategoryDetailState, onIntent: (CategoryDetailIntent) -> Unit) {
    val content = state.content
    Scaffold(
        topBar = {
            AppTopBar(
                title = (content as? CategoryDetailContent.Loaded)?.category?.name.orEmpty(),
                onBackClick = { onIntent(CategoryDetailIntent.BackClicked) },
            )
        },
        snackbarHost = { SnackbarHost(LocalSnackbarHostState.current) },
        floatingActionButton = {
            if (content is CategoryDetailContent.Loaded) {
                FloatingActionButton(onClick = { onIntent(CategoryDetailIntent.AddClicked) }) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = stringResource(R.string.tasks_button_add),
                    )
                }
            }
        },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { onIntent(CategoryDetailIntent.Refreshed) },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            when (content) {
                CategoryDetailContent.Loading -> AppLoadingIndicator()

                CategoryDetailContent.NotFound -> AppEmptyState(
                    text = stringResource(R.string.tasks_message_category_not_found),
                    actionText = stringResource(CoreR.string.common_button_back),
                    onActionClick = { onIntent(CategoryDetailIntent.BackClicked) },
                )

                is CategoryDetailContent.Loaded -> CategoryDetailBody(content = content, onIntent = onIntent)
            }
        }
    }
}

@Composable
private fun CategoryDetailBody(content: CategoryDetailContent.Loaded, onIntent: (CategoryDetailIntent) -> Unit) {
    Column(modifier = Modifier.widthIn(max = ContentWidth.max)) {
        Row(
            modifier = Modifier.padding(Spacing.medium),
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CategoryDot(color = content.category.color, size = DotSize.large)
            Column {
                Text(
                    text = pluralStringResource(R.plurals.tasks_label_open_count, content.openCount, content.openCount),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = pluralStringResource(
                        R.plurals.tasks_label_completed_count,
                        content.completedCount,
                        content.completedCount,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        // Not a case of content: the header with the counts stays above the empty list.
        if (content.items.isEmpty()) {
            AppEmptyState(
                text = stringResource(R.string.tasks_message_category_empty),
                actionText = stringResource(R.string.tasks_button_add),
                onActionClick = { onIntent(CategoryDetailIntent.AddClicked) },
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = Spacing.fabClearance),
            ) {
                items(items = content.items, key = { it.task.id }) { item ->
                    TaskListItem(
                        item = item,
                        onClick = { onIntent(CategoryDetailIntent.TaskClicked(item.task.id)) },
                        onCompletedChange = { isCompleted ->
                            onIntent(
                                CategoryDetailIntent.CompletedToggled(taskId = item.task.id, isCompleted = isCompleted),
                            )
                        },
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun CategoryDetailScreenPreview() {
    AppTheme {
        CategoryDetailScreen(
            state = CategoryDetailState(
                content = CategoryDetailContent.Loaded(
                    category = Category(id = "home", name = "Home", color = CategoryColor.GREEN),
                    openCount = 0,
                    completedCount = 0,
                    items = emptyList(),
                ),
            ),
            onIntent = {},
        )
    }
}
