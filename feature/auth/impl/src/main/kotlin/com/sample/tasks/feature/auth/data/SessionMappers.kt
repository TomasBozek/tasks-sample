package com.sample.tasks.feature.auth.data

import com.sample.tasks.feature.auth.api.Session
import com.sample.tasks.feature.auth.data.model.StoredSession
import com.sample.tasks.feature.auth.data.remote.SignInResponseDto

fun SignInResponseDto.toStoredSession(): StoredSession = StoredSession(email = email, token = token)

fun StoredSession.toDomain(): Session = Session(email = email)
