package com.sample.tasks.feature.tasks.presentation.tasklist

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sample.tasks.core.presentation.theme.AppTheme
import com.sample.tasks.feature.tasks.presentation.component.TaskItem
import com.sample.tasks.feature.tasks.testTask
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val intents = mutableListOf<TaskListIntent>()

    @Test
    fun `tasks from state are shown and a click sends TaskClicked`() {
        val state = TaskListState(
            content = TaskListContent.Tasks(
                listOf(TaskItem(task = testTask(id = "1", title = "Buy milk"), category = null, isOverdue = false)),
            ),
        )
        composeRule.setContent {
            AppTheme { TaskListScreen(state = state, onIntent = { intents += it }) }
        }

        composeRule.onNodeWithText("Buy milk").assertIsDisplayed()
        composeRule.onNodeWithTag(TaskListTestTags.TASK_ITEM).performClick()

        assertEquals(listOf<TaskListIntent>(TaskListIntent.TaskClicked("1")), intents)
    }

    @Test
    fun `add button sends AddClicked`() {
        composeRule.setContent {
            AppTheme {
                TaskListScreen(state = TaskListState(content = TaskListContent.Empty), onIntent = { intents += it })
            }
        }

        composeRule.onNodeWithTag(TaskListTestTags.ADD_BUTTON).performClick()

        assertEquals(listOf<TaskListIntent>(TaskListIntent.AddClicked), intents)
    }
}
