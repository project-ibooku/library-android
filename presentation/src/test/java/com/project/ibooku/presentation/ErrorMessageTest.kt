package com.project.ibooku.presentation

import com.project.ibooku.core.util.ApiError
import com.project.ibooku.presentation.common.messageId
import org.junit.Assert.assertEquals
import org.junit.Test

class ErrorMessageTest {
    @Test
    fun `오류 코드마다 다른 안내를 고른다`() {
        val expected = mapOf(
            "INVALID_INPUT" to R.string.error_invalid_input,
            "INVALID_CREDENTIALS" to R.string.login_fail_desc,
            "EMAIL_EXISTS" to R.string.error_email_exists,
            "NICKNAME_EXISTS" to R.string.signup_nickname_duplication_check_exist_title,
            "EMAIL_NOT_VERIFIED" to R.string.error_email_not_verified,
            "TOO_MANY_REQUESTS" to R.string.error_too_many_requests,
            "EXTERNAL_API_ERROR" to R.string.error_external_api,
            "BOOK_NOT_FOUND" to R.string.error_book_not_found,
        )
        expected.forEach { (code, message) -> assertEquals(code, message, ApiError(400, code).messageId()) }
    }

    @Test
    fun `모르는 코드나 연결 실패도 안내한다`() {
        assertEquals(R.string.error_too_many_requests, ApiError(429, "NEW_CODE").messageId())
        assertEquals(R.string.error_external_api, ApiError(502).messageId())
        assertEquals(R.string.error_msg_1, ApiError(500, "INTERNAL_ERROR").messageId())
        assertEquals(R.string.error_msg_1, (null as ApiError?).messageId())
    }

    @Test
    fun `잘못된 항목이 하나면 그 항목을 안내한다`() {
        fun message(vararg fields: String) = ApiError(400, "INVALID_INPUT", fields.toList()).messageId()

        assertEquals(R.string.error_invalid_birth, message("birth"))
        assertEquals(R.string.error_invalid_input, message("birth", "nickname"))
        assertEquals(R.string.error_invalid_input, message("unknown"))
    }
}
