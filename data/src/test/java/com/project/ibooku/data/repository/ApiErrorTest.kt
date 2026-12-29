package com.project.ibooku.data.repository

import com.project.ibooku.core.util.ApiError
import com.project.ibooku.core.util.Resources
import com.project.ibooku.data.di.ServiceModule
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ApiErrorTest {
    @Test
    fun `오류 코드와 잘못된 항목을 읽는다`() {
        val body = """{"code":"INVALID_INPUT","message":"m","errors":[{"field":"birth","message":"m"},{"message":"m"},null]}"""

        assertEquals(ApiError(400, "INVALID_INPUT", listOf("birth")), parseApiError(400, body))
    }

    @Test
    fun `본문이 없거나 형식이 달라도 상태 코드는 남긴다`() {
        listOf(null, "", "<html>", "[]", "null", "\"x\"", "{", """{"code":null}""", """{"code":{},"errors":{}}""")
            .forEach { assertEquals("$it", ApiError(502), parseApiError(502, it)) }
    }

    @Test
    fun `가입 실패는 오류 코드와 로딩 종료를 전달한다`() = runBlocking {
        val server = MockWebServer().apply {
            enqueue(MockResponse().setResponseCode(409).setBody("""{"code":"EMAIL_EXISTS","message":"m"}"""))
            start()
        }

        val results = UserRepositoryImpl(ServiceModule.createUserService(server.url("/").toString()))
            .signUp("a@example.com", "pw", "F", "19990101", "n").toList()
        server.shutdown()

        val error = results.filterIsInstance<Resources.Error<Boolean>>().single()
        assertEquals(ApiError(409, "EMAIL_EXISTS"), error.apiError)
        assertFalse((results.last() as Resources.Loading).isLoading)
    }
}
