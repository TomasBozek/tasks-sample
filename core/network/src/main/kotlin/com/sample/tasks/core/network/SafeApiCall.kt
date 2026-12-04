package com.sample.tasks.core.network

import com.sample.tasks.core.domain.error.BadRequestException
import com.sample.tasks.core.domain.error.ConflictException
import com.sample.tasks.core.domain.error.DomainException
import com.sample.tasks.core.domain.error.InternalErrorException
import com.sample.tasks.core.domain.error.NoConnectionException
import com.sample.tasks.core.domain.error.NotFoundException
import com.sample.tasks.core.domain.error.ServerErrorException
import com.sample.tasks.core.domain.error.UnauthorizedException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import timber.log.Timber
import java.io.IOException
import java.time.format.DateTimeParseException

suspend fun <T> safeApiCall(call: suspend () -> T): T = try {
    call()
} catch (exception: HttpException) {
    throw exception.toDomainException()
} catch (exception: IOException) {
    throw NoConnectionException(cause = exception)
} catch (exception: SerializationException) {
    throw unexpected(exception)
} catch (exception: DateTimeParseException) {
    // From a mapper inside the call, when a date in the response is not ISO 8601.
    throw unexpected(exception)
}

private fun HttpException.toDomainException(): DomainException = when (code()) {
    400, 422 -> BadRequestException(cause = this)
    401 -> UnauthorizedException(cause = this)
    404 -> NotFoundException(cause = this)
    409 -> ConflictException(cause = this)
    408, 429, in 500..599 -> ServerErrorException(cause = this)
    else -> unexpected(this)
}

private fun unexpected(exception: Exception): InternalErrorException {
    Timber.e(exception)
    return InternalErrorException(cause = exception)
}
