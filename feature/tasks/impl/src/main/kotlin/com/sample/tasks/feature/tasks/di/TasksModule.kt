package com.sample.tasks.feature.tasks.di

import androidx.room.Room
import androidx.work.WorkManager
import com.sample.tasks.core.presentation.navigation.EntryProviderInstaller
import com.sample.tasks.feature.auth.api.SignOutCleanup
import com.sample.tasks.feature.tasks.api.TaskSyncStarter
import com.sample.tasks.feature.tasks.data.TaskLocalDataSource
import com.sample.tasks.feature.tasks.data.TaskRemoteDataSource
import com.sample.tasks.feature.tasks.data.TaskRepositoryImpl
import com.sample.tasks.feature.tasks.data.TasksSignOutCleanup
import com.sample.tasks.feature.tasks.data.local.RoomTaskLocalDataSource
import com.sample.tasks.feature.tasks.data.local.TasksDatabase
import com.sample.tasks.feature.tasks.data.remote.CategoryApi
import com.sample.tasks.feature.tasks.data.remote.RetrofitTaskRemoteDataSource
import com.sample.tasks.feature.tasks.data.remote.TaskApi
import com.sample.tasks.feature.tasks.data.sync.SyncTasksWorker
import com.sample.tasks.feature.tasks.data.sync.WorkManagerTaskSyncScheduler
import com.sample.tasks.feature.tasks.domain.TaskRepository
import com.sample.tasks.feature.tasks.domain.TaskSyncScheduler
import com.sample.tasks.feature.tasks.domain.usecase.FilterTasksUseCase
import com.sample.tasks.feature.tasks.domain.usecase.SaveTaskUseCase
import com.sample.tasks.feature.tasks.domain.usecase.SetTaskCompletedUseCase
import com.sample.tasks.feature.tasks.domain.usecase.ValidateTaskTitleUseCase
import com.sample.tasks.feature.tasks.presentation.categorydetail.CategoryDetailViewModel
import com.sample.tasks.feature.tasks.presentation.categorydetail.categoryDetailEntry
import com.sample.tasks.feature.tasks.presentation.categorylist.CategoryListViewModel
import com.sample.tasks.feature.tasks.presentation.categorylist.categoryListEntry
import com.sample.tasks.feature.tasks.presentation.taskdetail.TaskDetailViewModel
import com.sample.tasks.feature.tasks.presentation.taskdetail.taskDetailEntry
import com.sample.tasks.feature.tasks.presentation.taskedit.TaskEditViewModel
import com.sample.tasks.feature.tasks.presentation.taskedit.taskEditEntry
import com.sample.tasks.feature.tasks.presentation.tasklist.TaskListViewModel
import com.sample.tasks.feature.tasks.presentation.tasklist.taskListEntry
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.binds
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.create

val tasksModule = module {
    single { Room.databaseBuilder(androidContext(), TasksDatabase::class.java, "tasks.db").build() }
    single { get<TasksDatabase>().taskDao() }
    single { get<Retrofit>().create<TaskApi>() }
    single { get<Retrofit>().create<CategoryApi>() }
    single { WorkManager.getInstance(androidContext()) }

    factoryOf(::RoomTaskLocalDataSource) bind TaskLocalDataSource::class
    factoryOf(::RetrofitTaskRemoteDataSource) bind TaskRemoteDataSource::class
    singleOf(::TaskRepositoryImpl) bind TaskRepository::class
    factoryOf(::WorkManagerTaskSyncScheduler) binds arrayOf(TaskSyncScheduler::class, TaskSyncStarter::class)
    workerOf(::SyncTasksWorker)
    factory<SignOutCleanup>(named("tasks")) { TasksSignOutCleanup(taskRepository = get(), taskSyncScheduler = get()) }

    factoryOf(::FilterTasksUseCase)
    factoryOf(::SaveTaskUseCase)
    factoryOf(::SetTaskCompletedUseCase)
    factoryOf(::ValidateTaskTitleUseCase)

    viewModelOf(::TaskListViewModel)
    viewModel { (taskId: String) ->
        TaskDetailViewModel(taskId = taskId, taskRepository = get(), setTaskCompletedUseCase = get())
    }
    viewModel { (taskId: String?, categoryId: String?) ->
        TaskEditViewModel(
            taskId = taskId,
            categoryId = categoryId,
            savedStateHandle = get(),
            taskRepository = get(),
            remoteConfigRepository = get(),
            saveTaskUseCase = get(),
            validateTaskTitleUseCase = get(),
            clock = get(),
        )
    }
    viewModelOf(::CategoryListViewModel)
    viewModel { (categoryId: String) ->
        CategoryDetailViewModel(
            categoryId = categoryId,
            taskRepository = get(),
            filterTasksUseCase = get(),
            setTaskCompletedUseCase = get(),
            clock = get(),
            dispatcherProvider = get(),
        )
    }

    factory<EntryProviderInstaller>(named("tasks")) {
        EntryProviderInstaller { navigator ->
            taskListEntry(navigator)
            taskDetailEntry(navigator)
            taskEditEntry(navigator)
            categoryListEntry(navigator)
            categoryDetailEntry(navigator)
        }
    }
}
