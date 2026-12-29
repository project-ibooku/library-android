package com.project.ibooku.data.remote

import com.project.ibooku.data.BuildConfig

object Domain {
    /** 정보나루 도메인 */
    const val INFORMATION_NARU = "https://data4library.kr/api/"
    /** 국립중앙도서관 도메인 */
    const val CENTRAL = "https://www.nl.go.kr/"
    /** 일반 메인 서버 */
    const val GENERAL = BuildConfig.IBOOKU_BASE_URL
    /** T-MAP */
    const val T_MAP = "https://apis.openapi.sk.com/"
}

object UrlLink {
    const val CENTRAL_HOMEPAGE_URL = "https://www.nl.go.kr/"
}