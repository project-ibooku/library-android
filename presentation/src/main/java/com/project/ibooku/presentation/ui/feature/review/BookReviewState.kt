package com.project.ibooku.presentation.ui.feature.review

import com.naver.maps.geometry.LatLng
import com.project.ibooku.domain.model.external.KeywordSearchResultItem
import com.project.ibooku.domain.model.external.KeywordSearchResultModel
import com.project.ibooku.presentation.common.UserError
import com.project.ibooku.presentation.items.ReviewItem

data class BookReviewState(
    // 검색
    val searchKeyword: String = "",
    val recentKeywordList: List<String> = listOf(),
    val relatedKeywordList: List<String> = listOf(),
    val searchResult: KeywordSearchResultModel = KeywordSearchResultModel(
        searchedKeyword = "",
        resultList = listOf()
    ),
    val isSearched: Boolean = false,

    // 리뷰 작성
    val isbn: String? = null,
    val rating: Double = 5.0,
    val review: String = "",
    val isSpoiler: Boolean? = null,
    val lat: Double? = null,
    val lng: Double? = null,

    // 주변 리뷰 보기
    val nearReviewList: List<ReviewItem> = listOf(),
    val currLocation: LatLng? = null,
    val selectedReview: ReviewItem? = null,

    // 안내할 오류
    val error: UserError? = null,

    // 로딩
    val isLoading: Boolean = false,
    val isSearchLoading: Boolean = false,

    // 리뷰 업로드 성공여부
    val isReviewUploadSuccess: Boolean? = null,
    // 리뷰를 올리려면 다시 로그인해야 하는지 여부
    val isLoginRequired: Boolean = false
)