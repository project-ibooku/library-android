package com.project.ibooku.core.util

/** 로그인할 때 받은 토큰. 기기에 저장하지 않고 앱이 실행되는 동안 메모리에만 둔다. */
object AuthSession {
    private class Token(val value: String, val expiresAt: Long)

    @Volatile
    private var token: Token? = null

    /** 유효한 토큰. 로그인하지 않았거나 만료됐으면 null이다. */
    fun accessToken(now: Long = System.currentTimeMillis()): String? =
        token?.takeIf { now < it.expiresAt }?.value

    fun start(accessToken: String?, expiresInSeconds: Long?, now: Long = System.currentTimeMillis()) {
        token = if (accessToken.isNullOrBlank() || expiresInSeconds == null) {
            null
        } else {
            Token(accessToken, now + expiresInSeconds * 1000)
        }
    }

    fun clear() {
        token = null
    }
}
