package mfa.ai.trend_hairstyles.ui.utils

import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

object FormatDataTime {
    fun dateToString(dateTime: ZonedDateTime) = dateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))!!
}