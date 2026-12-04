package com.sample.tasks.feature.tasks.presentation.taskedit

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.sample.tasks.core.presentation.component.AppDialog
import com.sample.tasks.core.presentation.component.AppEmptyState
import com.sample.tasks.core.presentation.component.AppLoadingIndicator
import com.sample.tasks.core.presentation.component.AppRadioListItem
import com.sample.tasks.core.presentation.component.AppTextField
import com.sample.tasks.core.presentation.component.AppTopBar
import com.sample.tasks.core.presentation.snackbar.LocalSnackbarHostState
import com.sample.tasks.core.presentation.text.asString
import com.sample.tasks.core.presentation.theme.AppTheme
import com.sample.tasks.core.presentation.theme.ContentWidth
import com.sample.tasks.core.presentation.theme.Spacing
import com.sample.tasks.feature.tasks.R
import com.sample.tasks.feature.tasks.domain.model.Priority
import com.sample.tasks.feature.tasks.presentation.component.CategoryLabel
import com.sample.tasks.feature.tasks.presentation.component.formattedDate
import com.sample.tasks.feature.tasks.presentation.component.labelRes
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import com.sample.tasks.core.presentation.R as CoreR

@Composable
fun TaskEditScreen(state: TaskEditState, onIntent: (TaskEditIntent) -> Unit) {
    BackHandler(enabled = state.hasChanges) { onIntent(TaskEditIntent.BackClicked) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(if (state.isNew) R.string.tasks_title_new else R.string.tasks_title_edit),
                onBackClick = { onIntent(TaskEditIntent.BackClicked) },
                actions = {
                    if (state.content == TaskEditContent.Form) {
                        TextButton(onClick = { onIntent(TaskEditIntent.SaveClicked) }, enabled = !state.isSaving) {
                            Text(text = stringResource(R.string.tasks_button_save))
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(LocalSnackbarHostState.current) },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            when (state.content) {
                TaskEditContent.Loading -> AppLoadingIndicator()

                TaskEditContent.NotFound -> AppEmptyState(
                    text = stringResource(R.string.tasks_message_task_not_found),
                    actionText = stringResource(CoreR.string.common_button_back),
                    onActionClick = { onIntent(TaskEditIntent.BackClicked) },
                )

                TaskEditContent.Form -> TaskEditForm(state = state, onIntent = onIntent)
            }
        }
    }

    TaskEditDialogs(state = state, onIntent = onIntent)
}

@Composable
private fun TaskEditForm(state: TaskEditState, onIntent: (TaskEditIntent) -> Unit) {
    Column(
        modifier = Modifier
            .widthIn(max = ContentWidth.max)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.medium),
    ) {
        TitleField(state = state)
        AppTextField(
            state = state.noteField,
            label = stringResource(R.string.tasks_label_note),
            modifier = Modifier.fillMaxWidth(),
            lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3),
        )
        FieldRow(
            label = stringResource(R.string.tasks_label_category),
            onClick = { onIntent(TaskEditIntent.CategoryClicked) },
        ) {
            state.category?.let { CategoryLabel(category = it) }
                ?: Text(text = stringResource(R.string.tasks_value_no_category))
        }
        Text(text = stringResource(R.string.tasks_label_priority), style = MaterialTheme.typography.titleSmall)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            Priority.entries.forEachIndexed { index, priority ->
                SegmentedButton(
                    selected = state.priority == priority,
                    onClick = { onIntent(TaskEditIntent.PrioritySelected(priority)) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = Priority.entries.size),
                ) {
                    Text(text = stringResource(priority.labelRes()))
                }
            }
        }
        FieldRow(
            label = stringResource(R.string.tasks_label_due_date),
            onClick = { onIntent(TaskEditIntent.DueDateClicked) },
        ) {
            Text(text = state.dueDate?.formattedDate() ?: stringResource(R.string.tasks_value_no_due_date))
        }
        if (state.dueDate != null) {
            TextButton(onClick = { onIntent(TaskEditIntent.DueDateSelected(null)) }) {
                Text(text = stringResource(R.string.tasks_button_clear_due_date))
            }
        }
    }
}

@Composable
private fun TitleField(state: TaskEditState) {
    val error = state.titleError?.asString()
    AppTextField(
        state = state.titleField,
        label = stringResource(R.string.tasks_label_title),
        modifier = Modifier.fillMaxWidth(),
        error = error,
        supportingText = {
            Row {
                Text(text = error.orEmpty(), modifier = Modifier.weight(1f))
                Text(
                    text = stringResource(
                        R.string.tasks_label_title_length,
                        state.titleField.text.length,
                        state.maxTitleLength,
                    ),
                )
            }
        },
    )
}

@Composable
private fun FieldRow(label: String, onClick: () -> Unit, value: @Composable () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        trailingContent = value,
    ) {
        Text(text = label)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskEditDialogs(state: TaskEditState, onIntent: (TaskEditIntent) -> Unit) {
    if (state.showCategoryDialog) {
        AppDialog(
            title = stringResource(R.string.tasks_label_category),
            dismissText = stringResource(CoreR.string.common_button_cancel),
            onDismiss = { onIntent(TaskEditIntent.CategoryDialogDismissed) },
            content = {
                Column {
                    AppRadioListItem(
                        text = stringResource(R.string.tasks_value_no_category),
                        isSelected = state.categoryId == null,
                        onClick = { onIntent(TaskEditIntent.CategorySelected(null)) },
                    )
                    state.categories.forEach { category ->
                        AppRadioListItem(
                            isSelected = state.categoryId == category.id,
                            onClick = { onIntent(TaskEditIntent.CategorySelected(category.id)) },
                        ) {
                            CategoryLabel(category = category)
                        }
                    }
                }
            },
        )
    }

    if (state.showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = state.dueDate?.toEpochMillis())
        DatePickerDialog(
            onDismissRequest = { onIntent(TaskEditIntent.DatePickerDismissed) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val date = datePickerState.selectedDateMillis?.toLocalDate()
                        onIntent(
                            if (date != null) {
                                TaskEditIntent.DueDateSelected(date)
                            } else {
                                TaskEditIntent.DatePickerDismissed
                            },
                        )
                    },
                ) { Text(text = stringResource(CoreR.string.common_button_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { onIntent(TaskEditIntent.DatePickerDismissed) }) {
                    Text(text = stringResource(CoreR.string.common_button_cancel))
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (state.showDiscardDialog) {
        AppDialog(
            title = stringResource(R.string.tasks_dialog_discard_title),
            confirmText = stringResource(R.string.tasks_button_discard),
            dismissText = stringResource(R.string.tasks_button_keep_editing),
            onConfirm = { onIntent(TaskEditIntent.DiscardConfirmed) },
            onDismiss = { onIntent(TaskEditIntent.DiscardDismissed) },
        )
    }
}

// The date picker works in UTC milliseconds.
private fun LocalDate.toEpochMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.toLocalDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

@PreviewLightDark
@Composable
private fun TaskEditScreenPreview() {
    AppTheme {
        TaskEditScreen(
            state = TaskEditState(
                content = TaskEditContent.Form,
                titleField = TextFieldState("Buy groceries"),
                dueDate = LocalDate.now(),
            ),
            onIntent = {},
        )
    }
}
