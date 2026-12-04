package com.sample.tasks.feature.tasks.data

import com.sample.tasks.feature.tasks.domain.Task

data class RemoteTask(val task: Task, val version: Int)
