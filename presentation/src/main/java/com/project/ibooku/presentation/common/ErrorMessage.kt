package com.project.ibooku.presentation.common

import androidx.annotation.StringRes
import com.project.ibooku.core.util.ApiError
import com.project.ibooku.core.util.Resources
import com.project.ibooku.presentation.R

/** 화면에 보여 줄 오류. 화면에서 [code]에 따라 다음 동작을 정한다. */
data class UserError(val code: String?, @StringRes val messageId: Int)

fun Resources.Error<*>.toUserError() = UserError(apiError?.code, apiError.messageId())

/** 모르는 코드이거나 코드가 없으면 HTTP 상태 코드로, 그것도 없으면 일반 오류로 안내한다. */
@StringRes
internal fun ApiError?.messageId(): Int = when (this?.code) {
    ApiError.INVALID_INPUT -> invalidInputMessageId(fields)
    ApiError.INVALID_CREDENTIALS -> R.string.login_fail_desc
    ApiError.EMAIL_EXISTS -> R.string.error_email_exists
    ApiError.NICKNAME_EXISTS -> R.string.signup_nickname_duplication_check_exist_title
    ApiError.EMAIL_NOT_VERIFIED -> R.string.error_email_not_verified
    ApiError.TOO_MANY_REQUESTS -> R.string.error_too_many_requests
    ApiError.EXTERNAL_API_ERROR -> R.string.error_external_api
    ApiError.BOOK_NOT_FOUND -> R.string.error_book_not_found
    else -> when (this?.httpStatus) {
        400 -> R.string.error_invalid_input
        429 -> R.string.error_too_many_requests
        502 -> R.string.error_external_api
        else -> R.string.error_msg_1
    }
}

@StringRes
private fun invalidInputMessageId(fields: List<String>): Int = when (fields.distinct().singleOrNull()) {
    "email" -> R.string.error_invalid_email
    "password" -> R.string.error_invalid_password
    "nickname" -> R.string.error_invalid_nickname
    "birth" -> R.string.error_invalid_birth
    else -> R.string.error_invalid_input
}
