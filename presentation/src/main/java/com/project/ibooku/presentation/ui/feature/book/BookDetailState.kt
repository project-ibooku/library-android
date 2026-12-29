package com.project.ibooku.presentation.ui.feature.book

import com.project.ibooku.domain.model.book.BookInfoModel
import com.project.ibooku.presentation.R
import com.project.ibooku.presentation.common.UserError
import com.project.ibooku.presentation.items.ReviewItem

data class BookDetailState(
    // 선택된 책
    val selectedBook: BookInfoModel? = null,
    val selectedBookReviewList: List<ReviewItem> = listOf(),
    val reviewOrder: ReviewOrder = ReviewOrder.RECENT,
    val isNoContentExcluded: Boolean = false,
    val isSpoilerExcluded: Boolean = false,

    // 안내할 오류
    val error: UserError? = null,

    // 로딩
    val isLoading: Boolean = false,
)


/** 작성 시각이 없는 리뷰는 항상 뒤에 둔다. */
private val RECENT_FIRST: Comparator<ReviewItem> = compareBy(nullsLast(reverseOrder())) { it.datetime }

enum class ReviewOrder(val textId: Int, val comparator: Comparator<ReviewItem>) {
    RECENT(R.string.book_detail_order_recent, RECENT_FIRST),
    PAST(R.string.book_detail_order_past, compareBy(nullsLast()) { it.datetime }),
    HIGH_RATING(
        R.string.book_detail_order_high_rating,
        compareByDescending<ReviewItem> { it.rating }.then(RECENT_FIRST)
    ),
    LOW_RATING(
        R.string.book_detail_order_low_rating,
        compareBy<ReviewItem> { it.rating }.then(RECENT_FIRST)
    )
}