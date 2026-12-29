package com.project.ibooku.core.util

sealed class Resources<T> (val data: T? = null, val message: String? = null) {
    class Success<T>(data: T?) : Resources<T>(data)
    class Error<T>(
        message: String,
        data: T? = null,
        /** 서버가 응답한 오류의 HTTP 상태 코드. 연결 실패처럼 응답이 없으면 null이다. */
        val httpStatus: Int? = null,
    ) : Resources<T>(data, message)
    class Loading<T>(val isLoading: Boolean = true) : Resources<T>(null,)
}