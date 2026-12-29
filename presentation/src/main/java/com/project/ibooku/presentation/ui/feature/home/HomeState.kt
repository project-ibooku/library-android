package com.project.ibooku.presentation.ui.feature.home

import com.project.ibooku.domain.model.external.PopularBooksModel

data class HomeState(
    val popularBooks: List<PopularBooksModel> = emptyList(),
    val isLoading: Boolean = false,
)