package com.sample.tasks.feature.tasks.presentation.categorylist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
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
import com.sample.tasks.core.presentation.component.AppErrorState
import com.sample.tasks.core.presentation.component.AppLoadingIndicator
import com.sample.tasks.core.presentation.component.AppTopBar
import com.sample.tasks.core.presentation.snackbar.LocalSnackbarHostState
import com.sample.tasks.core.presentation.text.asString
import com.sample.tasks.core.presentation.theme.AppTheme
import com.sample.tasks.core.presentation.theme.ContentWidth
import com.sample.tasks.core.presentation.theme.DotSize
import com.sample.tasks.feature.tasks.R
import com.sample.tasks.feature.tasks.domain.model.Category
import com.sample.tasks.feature.tasks.domain.model.CategoryColor
import com.sample.tasks.feature.tasks.presentation.component.CategoryDot

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryListScreen(state: CategoryListState, onIntent: (CategoryListIntent) -> Unit) {
    Scaffold(
        topBar = { AppTopBar(title = stringResource(R.string.tasks_title_categories)) },
        snackbarHost = { SnackbarHost(LocalSnackbarHostState.current) },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { onIntent(CategoryListIntent.Refreshed) },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            when (val content = state.content) {
                CategoryListContent.Loading -> AppLoadingIndicator()

                CategoryListContent.Empty -> AppEmptyState(text = stringResource(R.string.tasks_message_no_categories))

                is CategoryListContent.Error -> AppErrorState(
                    text = content.message.asString(),
                    onRetryClick = { onIntent(CategoryListIntent.RetryClicked) },
                )

                is CategoryListContent.Categories -> LazyColumn(
                    modifier = Modifier
                        .widthIn(max = ContentWidth.max)
                        .fillMaxSize(),
                ) {
                    items(items = content.items, key = { it.category.id }) { summary ->
                        ListItem(
                            modifier = Modifier.clickable {
                                onIntent(CategoryListIntent.CategoryClicked(summary.category.id))
                            },
                            leadingContent = { CategoryDot(color = summary.category.color, size = DotSize.medium) },
                            supportingContent = {
                                Text(
                                    text = pluralStringResource(
                                        R.plurals.tasks_label_open_count,
                                        summary.openCount,
                                        summary.openCount,
                                    ),
                                )
                            },
                        ) {
                            Text(text = summary.category.name)
                        }
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun CategoryListScreenPreview() {
    AppTheme {
        CategoryListScreen(
            state = CategoryListState(
                content = CategoryListContent.Categories(
                    items = listOf(
                        CategorySummary(
                            category = Category(id = "work", name = "Work", color = CategoryColor.BLUE),
                            openCount = 3,
                        ),
                        CategorySummary(
                            category = Category(id = "home", name = "Home", color = CategoryColor.GREEN),
                            openCount = 1,
                        ),
                    ),
                ),
            ),
            onIntent = {},
        )
    }
}
