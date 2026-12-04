package com.sample.tasks.feature.tasks.presentation.taskedit

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.core.presentation.error.toUiText
import com.sample.tasks.core.presentation.mvi.MviViewModel
import com.sample.tasks.core.presentation.text.UiText
import com.sample.tasks.feature.settings.api.RemoteConfigRepository
import com.sample.tasks.feature.tasks.R
import com.sample.tasks.feature.tasks.domain.TaskRepository
import com.sample.tasks.feature.tasks.domain.model.Priority
import com.sample.tasks.feature.tasks.domain.model.Task
import com.sample.tasks.feature.tasks.domain.model.TitleError
import com.sample.tasks.feature.tasks.domain.usecase.SaveTaskUseCase
import com.sample.tasks.feature.tasks.domain.usecase.ValidateTaskTitleUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.util.UUID

@OptIn(SavedStateHandleSaveableApi::class)
class TaskEditViewModel(
    private val taskId: String?,
    private val categoryId: String?,
    private val savedStateHandle: SavedStateHandle,
    private val taskRepository: TaskRepository,
    remoteConfigRepository: RemoteConfigRepository,
    private val saveTaskUseCase: SaveTaskUseCase,
    private val validateTaskTitleUseCase: ValidateTaskTitleUseCase,
    private val clock: Clock,
) : MviViewModel<TaskEditState, TaskEditIntent, TaskEditEffect>(
    TaskEditState(
        isNew = taskId == null,
        titleField = savedStateHandle.saveable(KEY_TITLE, saver = TextFieldState.Saver) { TextFieldState() },
        noteField = savedStateHandle.saveable(KEY_NOTE, saver = TextFieldState.Saver) { TextFieldState() },
        categoryId = savedStateHandle[KEY_CATEGORY_ID],
        priority = savedStateHandle.get<String>(KEY_PRIORITY)?.let(Priority::valueOf) ?: Priority.NORMAL,
        dueDate = savedStateHandle.get<Long>(KEY_DUE_DATE)?.let(LocalDate::ofEpochDay),
    ),
) {

    private val titleField = localState.value.titleField
    private val noteField = localState.value.noteField

    // Kept stable so a retried save of a new task does not insert a second copy.
    private val newTaskId: String = savedStateHandle.get<String>(KEY_NEW_TASK_ID)
        ?: UUID.randomUUID().toString().also { savedStateHandle[KEY_NEW_TASK_ID] = it }

    init {
        // A one-time read that fills the form, not a collection.
        viewModelScope.launch { load() }
    }

    override val state: StateFlow<TaskEditState> = combine(
        localState,
        taskRepository.observeCategories(),
        remoteConfigRepository.observeConfig(),
        snapshotFlow { titleField.text.toString() },
    ) { local, categories, config, title ->
        local.copy(
            categories = categories,
            maxTitleLength = config.maxTitleLength,
            // Shown after the first Save. From then on it follows the text, so it goes away once the title is fixed.
            titleError = if (local.showTitleError) {
                validateTaskTitleUseCase(title, config.maxTitleLength)?.toUiText(config.maxTitleLength)
            } else {
                null
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), localState.value)

    override fun onIntent(intent: TaskEditIntent) {
        when (intent) {
            TaskEditIntent.CategoryClicked -> updateState { copy(showCategoryDialog = true) }

            is TaskEditIntent.CategorySelected -> {
                setCategoryId(intent.categoryId)
                updateState { copy(showCategoryDialog = false) }
            }

            TaskEditIntent.CategoryDialogDismissed -> updateState { copy(showCategoryDialog = false) }

            is TaskEditIntent.PrioritySelected -> setPriority(intent.priority)

            TaskEditIntent.DueDateClicked -> updateState { copy(showDatePicker = true) }

            is TaskEditIntent.DueDateSelected -> {
                setDueDate(intent.dueDate)
                updateState { copy(showDatePicker = false) }
            }

            TaskEditIntent.DatePickerDismissed -> updateState { copy(showDatePicker = false) }

            TaskEditIntent.SaveClicked -> save()

            TaskEditIntent.BackClicked -> if (localState.value.hasChanges) {
                updateState { copy(showDiscardDialog = true) }
            } else {
                sendEffect(TaskEditEffect.NavigateUp)
            }

            TaskEditIntent.DiscardConfirmed -> {
                updateState { copy(showDiscardDialog = false) }
                sendEffect(TaskEditEffect.NavigateUp)
            }

            TaskEditIntent.DiscardDismissed -> updateState { copy(showDiscardDialog = false) }
        }
    }

    private suspend fun load() {
        val task = taskId?.let { taskRepository.getTask(it) }
        if (taskId != null && task == null) {
            updateState { copy(content = TaskEditContent.NotFound) }
            return
        }
        val original = task?.toDraft() ?: TaskDraft(
            title = "",
            note = "",
            categoryId = categoryId,
            priority = Priority.NORMAL,
            dueDate = null,
        )

        if (savedStateHandle.get<Boolean>(KEY_IS_LOADED) != true) {
            fillForm(original)
            savedStateHandle[KEY_IS_LOADED] = true
        }

        updateState { copy(content = TaskEditContent.Form, original = original) }
    }

    private fun fillForm(draft: TaskDraft) {
        titleField.setTextAndPlaceCursorAtEnd(draft.title)
        noteField.setTextAndPlaceCursorAtEnd(draft.note)
        setCategoryId(draft.categoryId)
        setPriority(draft.priority)
        setDueDate(draft.dueDate)
    }

    // Category, priority and due date are saved with every change, so they survive process death like the text.
    private fun setCategoryId(categoryId: String?) {
        savedStateHandle[KEY_CATEGORY_ID] = categoryId
        updateState { copy(categoryId = categoryId) }
    }

    private fun setPriority(priority: Priority) {
        savedStateHandle[KEY_PRIORITY] = priority.name
        updateState { copy(priority = priority) }
    }

    private fun setDueDate(dueDate: LocalDate?) {
        savedStateHandle[KEY_DUE_DATE] = dueDate?.toEpochDay()
        updateState { copy(dueDate = dueDate) }
    }

    private fun save() {
        if (localState.value.isSaving || localState.value.isSaved) return
        val current = state.value
        val draft = current.draft
        updateState { copy(showTitleError = true) }
        if (validateTaskTitleUseCase(draft.title, current.maxTitleLength) != null) return

        updateState { copy(isSaving = true) }
        viewModelScope.launch {
            // Read again, so fields the form does not edit keep any change made since the screen opened.
            val latest = if (taskId == null) newTask() else taskRepository.getTask(taskId)
            if (latest == null) {
                updateState { copy(isSaving = false, content = TaskEditContent.NotFound) }
                return@launch
            }
            // A sync replaced the task while the form was open. As with a conflict found by the server, the newer
            // version is shown and the user is told, so another device's change is not overwritten unseen.
            if (taskId != null && latest.toDraft() != current.original) {
                showNewerVersion(latest.toDraft())
                return@launch
            }
            val task = latest.copy(
                title = draft.title,
                note = draft.note,
                categoryId = draft.categoryId,
                priority = draft.priority,
                dueDate = draft.dueDate,
            )
            when (val result = saveTaskUseCase(task, isNew = taskId == null)) {
                is DataResult.Success -> updateState { copy(isSaving = false, isSaved = true) }

                is DataResult.Error -> {
                    updateState { copy(isSaving = false) }
                    sendEffect(TaskEditEffect.ShowMessage(result.exception.toUiText()))
                }
            }
        }
    }

    private fun showNewerVersion(draft: TaskDraft) {
        fillForm(draft)
        updateState { copy(original = draft, isSaving = false) }
        sendEffect(TaskEditEffect.ShowMessage(UiText.Resource(R.string.tasks_message_changed_elsewhere)))
    }

    private fun Task.toDraft(): TaskDraft =
        TaskDraft(title = title, note = note, categoryId = categoryId, priority = priority, dueDate = dueDate)

    private fun newTask(): Task = Task(
        id = newTaskId,
        title = "",
        note = "",
        categoryId = null,
        priority = Priority.NORMAL,
        dueDate = null,
        isCompleted = false,
        updatedAt = clock.instant(),
    )

    private fun TitleError.toUiText(maxLength: Int): UiText = when (this) {
        TitleError.EMPTY -> UiText.Resource(R.string.tasks_error_title_empty)
        TitleError.TOO_LONG -> UiText.Plural(R.plurals.tasks_error_title_too_long, maxLength)
    }

    private companion object {
        const val KEY_TITLE = "title"
        const val KEY_NOTE = "note"
        const val KEY_CATEGORY_ID = "category_id"
        const val KEY_PRIORITY = "priority"
        const val KEY_DUE_DATE = "due_date"
        const val KEY_IS_LOADED = "is_loaded"
        const val KEY_NEW_TASK_ID = "new_task_id"
    }
}
