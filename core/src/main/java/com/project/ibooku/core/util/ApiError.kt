package com.project.ibooku.core.util

/** 서버가 응답한 오류. 본문을 읽을 수 없으면 [code]는 null이고 [fields]는 비어 있다. */
data class ApiError(
    val httpStatus: Int,
    val code: String? = null,
    /** 입력 오류일 때 잘못된 항목의 이름 */
    val fields: List<String> = emptyList(),
) {
    companion object {
        const val INVALID_INPUT = "INVALID_INPUT"
        const val INVALID_CREDENTIALS = "INVALID_CREDENTIALS"
        const val EMAIL_EXISTS = "EMAIL_EXISTS"
        const val NICKNAME_EXISTS = "NICKNAME_EXISTS"
        const val EMAIL_NOT_VERIFIED = "EMAIL_NOT_VERIFIED"
        const val TOO_MANY_REQUESTS = "TOO_MANY_REQUESTS"
        const val EXTERNAL_API_ERROR = "EXTERNAL_API_ERROR"
        const val BOOK_NOT_FOUND = "BOOK_NOT_FOUND"
    }
}
