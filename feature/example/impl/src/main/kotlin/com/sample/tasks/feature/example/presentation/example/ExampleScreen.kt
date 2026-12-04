package com.sample.tasks.feature.example.presentation.example

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.sample.tasks.core.presentation.theme.Spacing
import com.sample.tasks.feature.example.R
import com.sample.tasks.feature.example.domain.model.ExampleItem

@Composable
fun ExampleScreen(state: ExampleState, onIntent: (ExampleIntent) -> Unit) {
    Scaffold(
        topBar = { AppTopBar(title = stringResource(R.string.example_title_list)) },
        snackbarHost = { SnackbarHost(LocalSnackbarHostState.current) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { onIntent(ExampleIntent.AddClicked) }) {
                Text(text = stringResource(R.string.example_button_add))
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            when (val content = state.content) {
                ExampleContent.Loading -> AppLoadingIndicator()

                ExampleContent.Empty -> AppEmptyState(
                    text = stringResource(R.string.example_message_empty),
                    actionText = stringResource(R.string.example_button_add),
                    onActionClick = { onIntent(ExampleIntent.AddClicked) },
                )

                is ExampleContent.Error -> AppErrorState(
                    text = content.message.asString(),
                    onRetryClick = { onIntent(ExampleIntent.RetryClicked) },
                )

                is ExampleContent.Items -> LazyColumn(
                    modifier = Modifier
                        .widthIn(max = ContentWidth.max)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(bottom = Spacing.fabClearance),
                ) {
                    items(items = content.items, key = { it.id }) { item ->
                        ListItem(modifier = Modifier.clickable { onIntent(ExampleIntent.ItemClicked(item.id)) }) {
                            Text(text = stringResource(R.string.example_label_item, item.number))
                        }
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun ExampleScreenPreview() {
    AppTheme {
        ExampleScreen(
            state = ExampleState(
                content = ExampleContent.Items(
                    listOf(ExampleItem(id = "1", number = 1), ExampleItem(id = "2", number = 2)),
                ),
            ),
            onIntent = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun ExampleScreenEmptyPreview() {
    AppTheme {
        ExampleScreen(state = ExampleState(content = ExampleContent.Empty), onIntent = {})
    }
}
