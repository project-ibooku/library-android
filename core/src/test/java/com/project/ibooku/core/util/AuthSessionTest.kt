package com.project.ibooku.core.util

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthSessionTest {
    @After
    fun tearDown() = AuthSession.clear()

    @Test
    fun `만료되기 전까지만 토큰을 돌려준다`() {
        AuthSession.start("token", expiresInSeconds = 10, now = 1_000)

        assertEquals("token", AuthSession.accessToken(now = 10_999))
        assertNull(AuthSession.accessToken(now = 11_000))
    }

    @Test
    fun `토큰이 없는 응답이나 삭제 뒤에는 토큰이 없다`() {
        AuthSession.start("token", 10)
        AuthSession.start(null, null)
        assertNull(AuthSession.accessToken())

        AuthSession.start("token", 10)
        AuthSession.clear()
        assertNull(AuthSession.accessToken())
    }
}
