package com.project.ibooku.presentation

import com.project.ibooku.presentation.common.Datetime
import com.project.ibooku.presentation.util.Util.toWebUrl
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class PresentationUtilTest {
    @Test
    fun `생년월일이 비었거나 잘못되면 나이를 0으로 본다`() {
        assertEquals(0, Datetime.calculateAge(""))
        assertEquals(0, Datetime.calculateAge("1999-01-01"))
    }

    @Test
    fun `생일이 지나야 한 살을 더한다`() {
        val today = LocalDate.now()
        val format = Datetime.ymdLinkedFormatter
        assertEquals(20, Datetime.calculateAge(today.minusYears(20).format(format)))
        assertEquals(19, Datetime.calculateAge(today.minusYears(20).plusDays(1).format(format)))
    }

    @Test
    fun `도서관 홈페이지 주소에 빠진 스킴을 보완한다`() {
        assertEquals("http://lib.example.com", toWebUrl(" lib.example.com "))
        assertEquals("https://lib.example.com", toWebUrl("https://lib.example.com"))
        assertEquals("HTTP://lib.example.com", toWebUrl("HTTP://lib.example.com"))
    }
}
