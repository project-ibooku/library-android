package com.project.ibooku.presentation.common

import android.content.Context
import com.project.ibooku.presentation.R
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Period
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatter.ISO_OFFSET_DATE_TIME
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle
import java.util.Locale
import java.util.TimeZone
import kotlin.time.DurationUnit
import kotlin.time.toDuration

object Datetime {
    val ymdBarFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.KOREAN)
    val ymdDotFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy.MM.dd", Locale.KOREAN)
    val ymdLinkedFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyyMMdd", Locale.KOREAN)

    // 2월 30일처럼 없는 날짜를 가까운 날짜로 바꾸지 않고 오류로 처리한다.
    private val birthFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("uuuuMMdd", Locale.KOREAN).withResolverStyle(ResolverStyle.STRICT)

    val ymdBarFormat = SimpleDateFormat("yyyy-MM-dd", Locale.KOREAN).apply {
        timeZone = TimeZone.getTimeZone("Asia/Seoul")
    }
    val ymdDotFormat = SimpleDateFormat("yyyy.MM.dd", Locale.KOREAN).apply {
        timeZone = TimeZone.getTimeZone("Asia/Seoul")
    }
    val ymdLinkedFormat = SimpleDateFormat("yyyyMMdd", Locale.KOREAN).apply{
        timeZone = TimeZone.getTimeZone("Asia/Seoul")
    }

    val serverTimeFormatter: DateTimeFormatter = ISO_OFFSET_DATE_TIME

    private const val MINUTES_UNIT_TO_SECONDS = 60
    private const val HOUR_UNIT_TO_SECONDS = MINUTES_UNIT_TO_SECONDS * 60
    private const val DAY_UNIT_TO_SECONDS = HOUR_UNIT_TO_SECONDS * 24

    /** 서버가 보낸 작성 시각을 읽는다. 값이 없거나 형식이 다르면 null이다. */
    fun parseServerTime(value: String?): ZonedDateTime? = try {
        value?.let { LocalDateTime.parse(it, serverTimeFormatter).atZone(ZoneId.of("Asia/Seoul")) }
    } catch (e: DateTimeParseException) {
        null
    }

    fun getReviewDateTime(context: Context, targetDateTime: ZonedDateTime): String {
        val targetMilliSeconds = targetDateTime.toEpochSecond()
        val currMilliSeconds = Instant.now().epochSecond

        val diffSeconds = currMilliSeconds - targetMilliSeconds
        return when {
            diffSeconds < 0 -> context.resources.getString(R.string.date_type_error)
            diffSeconds < MINUTES_UNIT_TO_SECONDS -> context.resources.getString(R.string.date_type_now)
            diffSeconds < HOUR_UNIT_TO_SECONDS -> context.resources.getString(R.string.date_type_minutes)
                .replace(
                    "#VALUE#",
                    diffSeconds.toDuration(DurationUnit.SECONDS).inWholeMinutes.toString()
                )

            diffSeconds < DAY_UNIT_TO_SECONDS -> context.resources.getString(R.string.date_type_hours).replace(
                "#VALUE#",
                diffSeconds.toDuration(DurationUnit.SECONDS).inWholeHours.toString()
            )
            else -> targetDateTime.format(ymdDotFormatter)
        }
    }

    fun parseFormat(targetStr: String, targetFormat: DateFormat, resultFormat: DateFormat): String{
        val date = targetFormat.parse(targetStr)
        return date?.let { resultFormat.format(it) } ?: ""
    }

    /** 실제로 있는 날짜이고 미래가 아닌 생년월일(yyyyMMdd)인지 확인한다. */
    fun isValidBirth(birth: String, today: LocalDate = LocalDate.now(ZoneId.of("Asia/Seoul"))): Boolean =
        try {
            !LocalDate.parse(birth, birthFormatter).isAfter(today)
        } catch (e: DateTimeParseException) {
            false
        }

    /** 생년월일(yyyyMMdd)로 만 나이를 구한다. 값이 없거나 형식이 다르면 0을 돌려준다. */
    fun calculateAge(birth: String): Int {
        val birthDate = try {
            LocalDate.parse(birth, ymdLinkedFormatter)
        } catch (e: DateTimeParseException) {
            return 0
        }
        val currentDate = LocalDate.now()
        return Period.between(birthDate, currentDate).years
    }
}