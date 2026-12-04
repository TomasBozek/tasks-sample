package com.sample.tasks.fakebackend

import com.sample.tasks.fakebackend.model.FakeBackendState
import com.sample.tasks.fakebackend.model.ServerCategory
import com.sample.tasks.fakebackend.model.ServerConfig
import com.sample.tasks.fakebackend.model.ServerTask
import com.sample.tasks.fakebackend.model.ServerUser
import java.time.Instant
import java.time.LocalDate

internal object FakeBackendSeed {

    const val DEMO_EMAIL = "demo@tasks.example"
    const val DEMO_PASSWORD = "tasks1234"

    val config = ServerConfig(maxTitleLength = 120, supportUrl = "https://tasks.example/support")

    fun createState(today: LocalDate, now: Instant): FakeBackendState {
        fun task(
            id: String,
            title: String,
            categoryId: String?,
            priority: String,
            dueInDays: Long?,
            isCompleted: Boolean = false,
        ) = ServerTask(
            id = id,
            title = title,
            note = "",
            categoryId = categoryId,
            priority = priority,
            dueDate = dueInDays?.let { today.plusDays(it).toString() },
            isCompleted = isCompleted,
            updatedAt = now.toString(),
            version = 1,
        )

        return FakeBackendState(
            users = listOf(ServerUser(email = DEMO_EMAIL, password = DEMO_PASSWORD)),
            categories = listOf(
                ServerCategory(id = "work", name = "Work", color = "blue"),
                ServerCategory(id = "home", name = "Home", color = "green"),
                ServerCategory(id = "shopping", name = "Shopping", color = "orange"),
                ServerCategory(id = "personal", name = "Personal", color = "purple"),
            ),
            tasks = listOf(
                task(
                    id = "8b7f4c1e-0001-4000-8000-000000000001",
                    title = "Prepare the quarterly report",
                    categoryId = "work",
                    priority = "HIGH",
                    dueInDays = 2,
                ),
                task(
                    id = "8b7f4c1e-0002-4000-8000-000000000002",
                    title = "Book a dentist appointment",
                    categoryId = "personal",
                    priority = "NORMAL",
                    dueInDays = 7,
                ),
                task(
                    id = "8b7f4c1e-0003-4000-8000-000000000003",
                    title = "Buy groceries",
                    categoryId = "shopping",
                    priority = "NORMAL",
                    dueInDays = 0,
                ),
                task(
                    id = "8b7f4c1e-0004-4000-8000-000000000004",
                    title = "Fix the kitchen tap",
                    categoryId = "home",
                    priority = "LOW",
                    dueInDays = null,
                ),
                task(
                    id = "8b7f4c1e-0005-4000-8000-000000000005",
                    title = "Send the invoice",
                    categoryId = "work",
                    priority = "HIGH",
                    dueInDays = -1,
                    isCompleted = true,
                ),
            ),
        )
    }
}
