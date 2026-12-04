package com.sample.tasks.feature.tasks.data

import com.sample.tasks.feature.tasks.domain.model.Task

data class RemoteTask(val task: Task, val version: Int)
