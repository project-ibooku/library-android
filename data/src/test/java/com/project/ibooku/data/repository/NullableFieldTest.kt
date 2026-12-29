package com.project.ibooku.data.repository

import com.project.ibooku.core.util.Resources
import com.project.ibooku.data.di.ServiceModule
import com.project.ibooku.domain.model.book.LoanStatus
import com.project.ibooku.domain.model.review.ReviewListModel
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NullableFieldTest {
    @Test
    fun `리뷰의 작성 시각, 도서 정보, 위치가 null이어도 목록을 전달한다`() = runBlocking {
        val body = """[{"id":1,"email":"te***@example.com","nickname":"n","isbn":"1","spoiler":false,"point":4.0,
            "createdAt":null,"bookName":null,"bookAuthor":null,"lat":null,"lon":null,"writer":false}]"""
        val server = MockWebServer().apply {
            repeat(2) { enqueue(MockResponse().setBody(body)) }
            start()
        }
        val repository = ReviewRepositoryImpl(ServiceModule.createReviewService(server.url("/").toString()))

        val results = repository.getBookReviewList("1", false, "new").toList() +
            repository.getNearReviewList(37.5, 127.0).toList()
        server.shutdown()

        val reviews = results.filterIsInstance<Resources.Success<*>>().map { (it.data as List<*>).single() }
        assertEquals(2, reviews.size)
        reviews.forEach {
            it as ReviewListModel
            assertNull(it.createdAt)
            assertEquals("", it.bookName)
            assertEquals("", it.bookAuthor)
            assertNull(it.lat)
        }
    }

    @Test
    fun `대출 상태가 없거나 모르는 값이면 bookExist로 판단한다`() {
        assertEquals(LoanStatus.UNKNOWN, LoanStatus.of("UNKNOWN", bookExist = false))
        assertEquals(LoanStatus.NOT_AVAILABLE, LoanStatus.of("NOT_AVAILABLE", bookExist = true))
        assertEquals(LoanStatus.AVAILABLE, LoanStatus.of(null, bookExist = true))
        assertEquals(LoanStatus.NOT_AVAILABLE, LoanStatus.of("NEW_VALUE", bookExist = false))
    }
}
