package com.project.ibooku.presentation

import com.project.ibooku.presentation.common.Datetime
import com.project.ibooku.presentation.common.Regex
import org.junit.Assert.assertEquals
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
    fun `입력할 수 있는 특수문자와 허용하는 특수문자가 같다`() {
        val others = (' '..'~').filterNot { it.isLetterOrDigit() }
        val typed = others.filter { Regex.checkPasswordProgressRegex("$it") }
        val allowed = others.filter { Regex.checkPasswordRegex("Passw0rd$it") }

        assertEquals("!@#$%^&*?.+=-".toSet(), typed.toSet())
        assertEquals(typed, allowed)
    }

    @Test
    fun `비밀번호는 영문, 숫자, 특수문자를 포함한 8~16자다`() {
        listOf("Passw0r!", "Passw0rd!Passw0r").forEach { assertTrue(it, Regex.checkPasswordRegex(it)) }
        listOf("Pass0r!", "Passw0rd!Passw0rd", "Passw0rd", "Password!", "1234567!", "Passw0rd! ")
            .forEach { assertFalse(it, Regex.checkPasswordRegex(it)) }
    }

    @Test
    fun `닉네임은 20자까지 허용한다`() {
        listOf("가", "ab", "가".repeat(20)).forEach { assertTrue(it, Regex.checkNicknameRegex(it)) }
        listOf("", "a", "12", "가".repeat(21), "가 나").forEach { assertFalse(it, Regex.checkNicknameRegex(it)) }
    }
}
