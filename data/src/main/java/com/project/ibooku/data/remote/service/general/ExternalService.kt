package com.project.ibooku.data.remote.service.general

import com.project.ibooku.data.remote.request.user.ReqPedestrianRoute
import com.project.ibooku.data.remote.response.ResKeywordSearchResult
import com.project.ibooku.data.remote.response.ResPedestrianRoute
import com.project.ibooku.data.remote.response.ResPopularBooks
import com.skydoves.sandwich.ApiResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/** 인증키가 필요한 외부 API를 백엔드를 거쳐 호출한다. 응답은 외부 API의 JSON 구조와 같다. */
interface ExternalService {
    /** 국립중앙도서관 자료 검색 */
    @GET("/external/keywords")
    suspend fun fetchKeywords(@Query("keyword") keyword: String): ApiResponse<ResKeywordSearchResult?>

    /** 도서관 정보나루 인기 대출 도서 (날짜 형식: yyyy-MM-dd) */
    @GET("/external/popular-books")
    suspend fun fetchPopularBooks(
        @Query("startDt") startDate: String,
        @Query("endDt") endDate: String
    ): ApiResponse<ResPopularBooks?>

    /** TMAP 보행자 경로 */
    @POST("/external/pedestrian-route")
    suspend fun fetchPedestrianRoute(@Body req: ReqPedestrianRoute): ApiResponse<ResPedestrianRoute>
}
