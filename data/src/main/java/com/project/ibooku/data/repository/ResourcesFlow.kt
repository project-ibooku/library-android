package com.project.ibooku.data.repository

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.JsonPrimitive
import com.project.ibooku.core.util.ApiError
import com.project.ibooku.core.util.Resources
import com.skydoves.sandwich.ApiResponse
import com.skydoves.sandwich.retrofit.errorBody
import com.skydoves.sandwich.retrofit.statusCode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.catch
import timber.log.Timber

/** 응답에 필수 값이 빠져 변환에 실패해도 앱이 종료되지 않도록 오류 상태로 바꿔 전달한다. */
internal fun <T> Flow<Resources<T>>.emitErrorOnFailure(): Flow<Resources<T>> = catch { cause ->
    Timber.tag("server-response").e(cause)
    emit(Resources.Error("${cause.message}"))
    emit(Resources.Loading(false))
}

/** 서버의 오류 응답을 상태 코드, 오류 코드와 함께 전달한다. */
internal suspend fun <T> FlowCollector<Resources<T>>.emitApiError(error: ApiResponse.Failure.Error) {
    val body = runCatching { error.errorBody?.string() }.getOrNull()
    val apiError = parseApiError(error.statusCode.code, body)
    Timber.tag("server-response").e("HTTP ${apiError.httpStatus} ${apiError.code}")
    emit(Resources.Error(message = "HTTP ${apiError.httpStatus}", apiError = apiError))
    emit(Resources.Loading(false))
}

/** 오류 본문 `{code, message, errors?: [{field, message}]}`를 읽는다. 형식이 다르면 상태 코드만 남긴다. */
internal fun parseApiError(httpStatus: Int, body: String?): ApiError {
    val json = runCatching { JsonParser.parseString(body.orEmpty()) as? JsonObject }.getOrNull()
        ?: return ApiError(httpStatus)
    val errors = json.get("errors") as? JsonArray
    return ApiError(
        httpStatus = httpStatus,
        code = json.stringOrNull("code"),
        fields = errors?.mapNotNull { (it as? JsonObject)?.stringOrNull("field") }.orEmpty(),
    )
}

private fun JsonObject.stringOrNull(name: String): String? =
    (get(name) as? JsonPrimitive)?.takeIf { it.isString }?.asString
