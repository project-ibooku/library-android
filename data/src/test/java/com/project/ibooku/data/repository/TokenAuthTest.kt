package com.project.ibooku.data.repository

import com.google.gson.JsonParser
import com.project.ibooku.core.util.AuthSession
import com.project.ibooku.core.util.Resources
import com.project.ibooku.data.di.ServiceModule
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class TokenAuthTest {
    private val server = MockWebServer()
    private val baseUrl by lazy { server.url("/").toString() }
    private val user by lazy { UserRepositoryImpl(ServiceModule.createUserService(baseUrl)) }
    private val review by lazy { ReviewRepositoryImpl(ServiceModule.createReviewService(baseUrl)) }

    @Before
    fun setUp() = server.start()

    @After
    fun tearDown() {
        AuthSession.clear()
        server.shutdown()
    }

    private fun login(body: String) = runBlocking {
        server.enqueue(MockResponse().setBody(body))
        user.login("a@example.com", "pw").toList()
        server.takeRequest()
    }

    private suspend fun write() = review.writeReview("1", "내용", 5.0, null, null, false).toList()

    @Test
    fun `로그인하면 리뷰 요청에만 토큰을 붙이고 이메일은 보내지 않는다`() = runBlocking {
        val loginRequest = login("""{"email":"a@example.com","result":true,"accessToken":"abc","expiresIn":86400}""")
        assertNull(loginRequest.getHeader("Authorization"))

        server.enqueue(MockResponse().setBody("true"))
        write()
        val writeRequest = server.takeRequest()
        assertEquals("Bearer abc", writeRequest.getHeader("Authorization"))
        assertFalse(JsonParser.parseString(writeRequest.body.readUtf8()).asJsonObject.has("email"))

        server.enqueue(MockResponse().setBody("[]"))
        review.getBookReviewList("1", false, "new").toList()
        server.enqueue(MockResponse().setBody("[]"))
        review.getNearReviewList(37.5, 127.0).toList()
        repeat(2) {
            val request = server.takeRequest()
            assertEquals("Bearer abc", request.getHeader("Authorization"))
            assertNull(request.requestUrl!!.queryParameter("email"))
        }

        server.enqueue(MockResponse().setBody("true"))
        user.checkNicknameExist("n").toList()
        assertNull(server.takeRequest().getHeader("Authorization"))
    }

    @Test
    fun `리뷰 작성이 401이면 상태 코드를 전달하고 토큰을 지운다`() = runBlocking {
        AuthSession.start("expired", 100)
        server.enqueue(MockResponse().setResponseCode(401).setBody("""{"code":"UNAUTHORIZED","message":"m"}"""))

        val error = write().filterIsInstance<Resources.Error<Boolean>>().single()

        assertEquals(401, error.apiError?.httpStatus)
        assertNull(AuthSession.accessToken())
    }

    @Test
    fun `로그인에 실패하거나 토큰이 없는 응답이면 이전 계정의 토큰을 쓰지 않는다`() {
        AuthSession.start("previous", 100)
        login("""{"result":false}""")
        assertNull(AuthSession.accessToken())

        AuthSession.start("previous", 100)
        login("""{"email":"b@example.com","result":true}""")
        assertNull(AuthSession.accessToken())
    }
}
