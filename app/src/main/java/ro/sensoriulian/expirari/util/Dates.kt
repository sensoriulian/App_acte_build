package ro.sensoriulian.expirari.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

object Dates {
    private val fmt: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
    private val fmtTime: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")

    val zone: ZoneId get() = ZoneId.systemDefault()

    fun today(): LocalDate = LocalDate.now(zone)

    fun toLocalDate(millis: Long): LocalDate = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()

    fun toMillis(date: LocalDate): Long = date.atStartOfDay(zone).toInstant().toEpochMilli()

    fun daysUntil(expiryMillis: Long): Long = ChronoUnit.DAYS.between(today(), toLocalDate(expiryMillis))

    /** DatePicker din Material3 lucrează cu milisecunde UTC la miezul nopții. */
    fun pickerToLocalDate(utcMillis: Long): LocalDate =
        Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate()

    fun localDateToPicker(date: LocalDate): Long =
        date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    fun format(millis: Long): String = toLocalDate(millis).format(fmt)
    fun format(date: LocalDate): String = date.format(fmt)
    fun formatDateTime(millis: Long): String = Instant.ofEpochMilli(millis).atZone(zone).format(fmtTime)

    fun formatTime(hour: Int, minute: Int): String = "%02d:%02d".format(hour, minute)
}
