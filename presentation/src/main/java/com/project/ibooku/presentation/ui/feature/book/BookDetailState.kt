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


enum class ReviewOrder(val textId: Int){
    RECENT(R.string.book_detail_order_recent),
    PAST(R.string.book_detail_order_past),
    HIGH_RATING(R.string.book_detail_order_high_rating),
    LOW_RATING(R.string.book_detail_order_low_rating)
}