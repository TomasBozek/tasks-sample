package com.sample.tasks.feature.devtools.api

enum class SimulatedLatency(val millis: Long) {
    NONE(millis = 0),
    SHORT(millis = 500),
    LONG(millis = 2_000),
}
