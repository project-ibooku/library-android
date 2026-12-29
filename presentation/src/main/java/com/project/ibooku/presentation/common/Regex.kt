package com.project.ibooku.presentation.common

import android.util.Patterns
import java.util.regex.Pattern

object Regex {
    const val AUTH_CODE_MAX_LENGTH = 6
    const val PW_MIN_LENGTH = 8
    const val PW_MAX_LENGTH = 16
    const val NICKNAME_MIN_LENGTH = 1
    const val NICKNAME_MAX_LENGTH = 20

    private const val EMAIL_PROGRESS_REGEX = "^[a-zA-Z0-9._%+-/=?^{}~!#$&'*|@-]*$"
    // 비밀번호에 쓸 수 있는 특수문자. 입력 제한과 조건 확인에 같은 목록을 쓴다.
    private const val PW_SPECIAL = """!@#$%^&*?.+=\-"""
    private const val PW_PROGRESS_REGEX = "^[A-Za-z0-9$PW_SPECIAL]*$"
    private const val PW_REGEX =  "^(?=.*[A-Za-z])(?=.*[0-9])(?=.*[$PW_SPECIAL])[A-Za-z0-9$PW_SPECIAL]{${PW_MIN_LENGTH},${PW_MAX_LENGTH}}$"
    private const val NICKNAME_REGEX = "^(?=.*[가-힣]|(?=.*[A-Za-z]{2,}))[A-Za-z0-9가-힣]{${NICKNAME_MIN_LENGTH},${NICKNAME_MAX_LENGTH}}$"
    private const val NICKNAME_PROGRESS_REGEX = "^[가-힣A-Za-z0-9]*$"

    fun checkEmailRegex(email: String): Boolean =
        if(email.isBlank()) false else Patterns.EMAIL_ADDRESS.matcher(email).matches()

    fun checkEmailProgressRegex(email: String): Boolean =
        Pattern.matches(EMAIL_PROGRESS_REGEX, email)

    fun checkPasswordRegex(password: String): Boolean =
        if(password.isBlank()) false else Pattern.matches(PW_REGEX, password)

    fun checkPasswordProgressRegex(password: String): Boolean =
        Pattern.matches(PW_PROGRESS_REGEX, password)

    fun checkNicknameRegex(nickname: String):Boolean =
        if(nickname.isBlank()) false else Pattern.matches(NICKNAME_REGEX, nickname)

    fun checkNicknameProgressRegex(nickname: String):Boolean =
         Pattern.matches(NICKNAME_PROGRESS_REGEX, nickname)
}