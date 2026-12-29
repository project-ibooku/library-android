package com.project.ibooku.data.repository

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.project.ibooku.core.util.Resources
import com.project.ibooku.data.remote.request.review.ReqReviewWrite
import com.project.ibooku.data.remote.response.ResNearReview
import com.project.ibooku.data.remote.response.ResReviewEntity
import com.project.ibooku.data.remote.service.general.ReviewService
import com.skydoves.sandwich.ApiResponse
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class RepositoryFailureTest {
    private val gson = Gson()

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
