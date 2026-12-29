package com.project.ibooku.presentation.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.project.ibooku.presentation.R

object Util {
    /** 다른 앱을 연다. 처리할 앱이 없으면 앱을 종료하지 않고 오류를 알린다. */
    fun Context.openExternal(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.error_title_1, Toast.LENGTH_SHORT).show()
        }
    }

    /** 도서관 정보에 http(s)://가 빠진 주소가 있어 브라우저로 열 수 있게 보완한다. */
    fun toWebUrl(address: String): String {
        val trimmed = address.trim()
        val hasScheme = trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        return if (hasScheme) trimmed else "http://$trimmed"
    }
}
