package com.project.ibooku.data.repository

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.project.ibooku.core.util.Resources
import com.project.ibooku.data.remote.request.review.ReqReviewWrite
import com.project.ibooku.data.remote.response.ResKeywordSearchResult
import com.project.ibooku.data.remote.response.ResNearReview
import com.project.ibooku.data.remote.response.ResPopularBooks
import com.project.ibooku.data.remote.response.ResReviewEntity
import com.project.ibooku.data.remote.service.external.CentralService
import com.project.ibooku.data.remote.service.external.NaruService
import com.project.ibooku.data.remote.service.general.ReviewService
import com.skydoves.sandwich.ApiResponse
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RepositoryFailureTest {
    private val gson = Gson()

    @Test
    fun `정보나루가 오류 본문을 주면 예외 대신 오류 상태를 전달한다`() = runBlocking {
        val body = """{"response":{"error":"invalid authKey"}}"""
        val repository = LibraryRepositoryImpl(
            naruService = object : NaruService {
                override suspend fun getPopularKeywords(startDate: String, endDate: String, pageSize: Int) =
                    ApiResponse.of<ResPopularBooks?> { gson.fromJson(body, ResPopularBooks::class.java) }
            },
            centralService = object : CentralService {
                override suspend fun getKeywordSearchResult(
                    keyword: String, srchTarget: String, pageSize: Int, systemType: String
                ): ApiResponse<ResKeywordSearchResult?> = throw NotImplementedError()
            }
        )

        val results = repository.getPopularBooks("2026-01-01", "2026-01-31").toList()

        assertTrue(results.any { it is Resources.Error })
        assertFalse((results.last() as Resources.Loading).isLoading)
    }

    @Test
    fun `주변 리뷰 목록에 null이 섞여 있으면 나머지만 전달한다`() = runBlocking {
        val body = """
            [null, {"id":1,"email":"a@example.com","nickname":"n","bookName":"b","bookAuthor":"c",
            "isbn":"1","content":null,"spoiler":false,"lat":37.5,"lon":127.0,"point":4.5,
            "createdAt":"2024-08-29T13:00:01+09:00","writer":true}]
        """.trimIndent()
        val type = object : TypeToken<List<ResNearReview?>>() {}.type
        val repository = ReviewRepositoryImpl(object : ReviewService {
            override suspend fun fetchNearReview(email: String, lat: Double, lng: Double) =
                ApiResponse.of { gson.fromJson<List<ResNearReview?>>(body, type) }

            override suspend fun postWriteReview(req: ReqReviewWrite): ApiResponse<Boolean> =
                throw NotImplementedError()

            override suspend fun fetchReviewList(
                isbn: String, email: String, isSpoilerNone: Boolean, sortType: String
            ): ApiResponse<List<ResReviewEntity>> = throw NotImplementedError()
        })

        val results = repository.getNearReviewList("a@example.com", 37.5, 127.0).toList()

        val reviews = results.filterIsInstance<Resources.Success<*>>().single().data as List<*>
        assertEquals(1, reviews.size)
    }
}
