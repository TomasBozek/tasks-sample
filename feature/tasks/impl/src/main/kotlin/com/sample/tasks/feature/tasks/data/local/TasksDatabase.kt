package com.sample.tasks.feature.tasks.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [TaskEntity::class, CategoryEntity::class], version = 1)
@TypeConverters(InstantTypeConverter::class, LocalDateTypeConverter::class)
abstract class TasksDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
}
