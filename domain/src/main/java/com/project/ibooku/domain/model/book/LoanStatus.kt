package com.project.ibooku.domain.model.book

/** 도서관의 도서 대출 가능 여부 */
enum class LoanStatus {
    AVAILABLE,
    NOT_AVAILABLE,

    /** 도서관 정보를 가져오지 못해 확인할 수 없음 */
    UNKNOWN;

    companion object {
        /** [value]가 없거나 모르는 값이면 이전 응답 형식인 [bookExist]로 판단한다. */
        fun of(value: String?, bookExist: Boolean): LoanStatus =
            entries.find { it.name == value } ?: if (bookExist) AVAILABLE else NOT_AVAILABLE
    }
}
