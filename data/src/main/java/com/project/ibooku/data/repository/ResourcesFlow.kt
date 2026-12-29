package com.project.ibooku.data.repository

import com.project.ibooku.core.util.Resources
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import timber.log.Timber

/** 응답에 필수 값이 빠져 변환에 실패해도 앱이 종료되지 않도록 오류 상태로 바꿔 전달한다. */
internal fun <T> Flow<Resources<T>>.emitErrorOnFailure(): Flow<Resources<T>> = catch { cause ->
    Timber.tag("server-response").e(cause)
    emit(Resources.Error("${cause.message}"))
    emit(Resources.Loading(false))
}
