package com.project.ibooku.data.repository

import com.google.gson.JsonParser
import com.project.ibooku.core.util.Resources
import com.project.ibooku.data.di.ServiceModule
import com.project.ibooku.domain.model.map.RouteCoordinateModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ExternalApiTest {
    private val server = MockWebServer()
    private val service by lazy { ServiceModule.createExternalService(server.url("/").toString()) }
    private val library by lazy { LibraryRepositoryImpl(service) }
    private val map by lazy { MapRepositoryImpl(service) }

    @Before
    fun setUp() = server.start()

    @After
    fun tearDown() = server.shutdown()

    private suspend fun route() = map.getPedestrianRoute(37.5, 127.0, 37.6, 127.1, "출발", "도착")

    private fun <T> Flow<Resources<T>>.results(): List<Resources<T>> = runBlocking { toList() }

    private fun <T> List<Resources<T>>.success(): T =
        filterIsInstance<Resources.Success<T>>().single().data!!

    @Test
    fun `연관 검색어를 백엔드에서 가져온다`() = runBlocking {
        server.enqueue(
            MockResponse().setBody(
                """{"kwd":"역사 & 문화","result":[{"titleInfo":"한국사","authorInfo":"a","pubInfo":"p",
                "isbn":"1","kdcName1s":"역사","imageUrl":""}],"total":1}"""
            )
        )

        val data = library.getKeywordSearchResult("역사 & 문화").results().success()

        assertEquals(listOf("한국사"), data.resultList.map { it.titleInfo })
        val request = server.takeRequest()
        assertEquals("GET", request.method)
        assertEquals("/external/keywords", request.requestUrl!!.encodedPath)
        assertEquals(setOf("keyword"), request.requestUrl!!.queryParameterNames)
        assertEquals("역사 & 문화", request.requestUrl!!.queryParameter("keyword"))
    }

    @Test
    fun `인기 도서를 백엔드에서 가져온다`() = runBlocking {
        server.enqueue(
            MockResponse().setBody(
                """{"response":{"resultNum":1,"docs":[{"doc":{"no":1,"ranking":"1","bookname":"책",
                "authors":"a","publisher":"p","publication_year":"2024","isbn13":"1","addition_symbol":"",
                "class_nm":"문학","loan_count":"3","bookImageURL":"","bookDtlUrl":""}}]}}"""
            )
        )

        val books = library.getPopularBooks("2026-01-01", "2026-01-31").results().success()

        assertEquals(listOf("책"), books.map { it.bookName })
        val url = server.takeRequest().requestUrl!!
        assertEquals("/external/popular-books", url.encodedPath)
        assertEquals("startDt=2026-01-01&endDt=2026-01-31", url.query)
    }

    @Test
    fun `도보 경로의 Point와 LineString을 좌표로 바꾼다`() = runBlocking {
        server.enqueue(
            MockResponse().setBody(
                """{"type":"FeatureCollection","features":[
                {"type":"Feature","geometry":{"type":"Point","coordinates":[127.0,37.5]},"properties":{"index":0}},
                {"type":"Feature","geometry":{"type":"LineString","coordinates":[[127.0,37.5],[127.1,37.6]]},
                "properties":{"index":1}}]}"""
            )
        )

        val path = route().results().success()

        assertEquals(
            listOf(37.5 to 127.0, 37.5 to 127.0, 37.6 to 127.1),
            path.map { it: RouteCoordinateModel -> it.lat to it.lng }
        )
        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/external/pedestrian-route", request.path)
        assertNull(request.getHeader("appKey"))
        assertEquals(
            JsonParser.parseString(
                """{"startX":127.0,"startY":37.5,"endX":127.1,"endY":37.6,"startName":"출발","endName":"도착"}"""
            ),
            JsonParser.parseString(request.body.readUtf8())
        )
    }

    @Test
    fun `오류 응답과 잘못된 본문은 예외 대신 오류 상태로 전달한다`() = runBlocking {
        val failures = listOf(400, 429, 502).map {
            MockResponse().setResponseCode(it).setBody("""{"message":"error"}""")
        } + MockResponse().setBody("""{"response":{"error":"invalid"},"features":null}""").setResponseCode(200)

        failures.forEach { failure ->
            val calls = buildList<suspend () -> Flow<Resources<*>>> {
                add { library.getPopularBooks("2026-01-01", "2026-01-31") }
                add { route() }
                // 검색 결과가 없는 정상 응답과 구분할 수 없으므로 상태 코드 오류만 확인한다.
                if (failure.status.contains("200").not()) add { library.getKeywordSearchResult("책") }
            }
            calls.forEach { call ->
                server.enqueue(failure)
                val results = call().toList()
                assertTrue("${failure.status}: $results", results.any { it is Resources.Error })
                assertFalse((results.last() as Resources.Loading).isLoading)
            }
        }
    }
}
