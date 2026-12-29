package com.project.ibooku.presentation

import com.project.ibooku.presentation.common.Datetime
import com.project.ibooku.presentation.items.ReviewItem
import com.project.ibooku.presentation.ui.feature.book.ReviewOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReviewOrderTest {
    private fun review(id: Int, createdAt: String?, rating: Double) = ReviewItem(
        isbn = "1", reviewId = id, nickname = "", datetime = Datetime.parseServerTime(createdAt), age = 0,
        rating = rating, bookTitle = "", bookAuthors = "", review = "", lat = null, lng = null, isSpoiler = false
    )

    @Test
    fun `작성 시각이 없는 리뷰는 뒤에 둔다`() {
        val reviews = listOf(
            review(1, null, 5.0),
            review(2, "2024-01-01T00:00:00+09:00", 5.0),
            review(3, "2024-02-01T00:00:00+09:00", 1.0),
        )
        fun ids(order: ReviewOrder) = reviews.sortedWith(order.comparator).map { it.reviewId }

        assertEquals(listOf(3, 2, 1), ids(ReviewOrder.RECENT))
        assertEquals(listOf(2, 3, 1), ids(ReviewOrder.PAST))
        assertEquals(listOf(2, 1, 3), ids(ReviewOrder.HIGH_RATING))
        assertEquals(listOf(3, 2, 1), ids(ReviewOrder.LOW_RATING))
    }

    @Test
    fun `잘못된 작성 시각은 없는 것으로 본다`() {
        assertNull(Datetime.parseServerTime("yesterday"))
        assertNull(Datetime.parseServerTime(null))
    }
}
