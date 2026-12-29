package com.project.ibooku.presentation.ui.feature.library

import com.naver.maps.geometry.LatLng
import com.project.ibooku.domain.model.book.BookInfoModel
import com.project.ibooku.presentation.common.UserError
import com.project.ibooku.presentation.ui.item.LibraryItem

data class LibraryState(
    val bookIsbn: String? = null,
    val bookTitle: String = "",
    val bookAuthor: String = "",

    // 주변 도서관
    val currLocation: LatLng? = null,
    val nearLibraryList: List<LibraryItem> = listOf(),
    val selectedLibrary: LibraryItem? = null,

    // 경로
    val pedestrianPathList: List<LatLng> = listOf(),

    // 안내할 오류
    val error: UserError? = null,

    val isLoading: Boolean = false,
)
