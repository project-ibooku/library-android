package com.project.ibooku.presentation

import com.project.ibooku.presentation.common.Datetime
import com.project.ibooku.presentation.common.Regex
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SignUpInputTest {
    private val today = LocalDate.of(2024, 3, 1)

    @Test
    fun `실제 있는 날짜이고 미래가 아닌 생년월일만 허용한다`() {
        listOf("19990101", "20240229", "20240301").forEach { assertTrue(it, Datetime.isValidBirth(it, today)) }
        listOf("20240302", "20230229", "20240230", "19991301", "1999-01-01", "")
            .forEach { assertFalse(it, Datetime.isValidBirth(it, today)) }
    }

    @Test
    fun `닉네임은 20자까지 허용한다`() {
        listOf("가", "ab", "가".repeat(20)).forEach { assertTrue(it, Regex.checkNicknameRegex(it)) }
        listOf("", "a", "12", "가".repeat(21), "가 나").forEach { assertFalse(it, Regex.checkNicknameRegex(it)) }
    }
}
