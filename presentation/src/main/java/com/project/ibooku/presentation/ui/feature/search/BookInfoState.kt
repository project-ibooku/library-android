package com.project.ibooku.presentation.ui.feature.search

import com.project.ibooku.domain.model.external.KeywordSearchResultModel
import com.project.ibooku.presentation.common.UserError

data class BookInfoState(
    // 검색
    val searchKeyword: String = "",
    val recentKeywordList: List<String> = listOf(),
    val relatedKeywordList: List<String> = listOf(),
    val searchResult: KeywordSearchResultModel = KeywordSearchResultModel(
        searchedKeyword = "",
        resultList = listOf()
    ),
    val isSearched: Boolean = false,

    // 안내할 오류
    val error: UserError? = null,

    // 로딩
    val isLoading: Boolean = false,
    val isSearchLoading: Boolean = false,
)