package com.sample.tasks.feature.tasks.presentation.component

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

fun LocalDate.formattedDate(): String = format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

fun Instant.formattedDateTime(): String =
    atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT))
