package ro.sensoriulian.expirari.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ro.sensoriulian.expirari.R
import ro.sensoriulian.expirari.util.Dates
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

/** Export .ics (iCalendar): un eveniment pe zi întreagă la data expirării, cu memento-uri. */
object CalendarExport {
    private val dayFmt = DateTimeFormatter.ofPattern("yyyyMMdd")
    private val stampFmt = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'")

    private fun esc(s: String) = s.replace("\\", "\\\\").replace(";", "\\;").replace(",", "\\,").replace("\n", "\\n")

    fun build(context: Context, docs: List<DocumentEntity>): String {
        val stamp = ZonedDateTime.now(ZoneOffset.UTC).format(stampFmt)
        val sb = StringBuilder()
        sb.append("BEGIN:VCALENDAR\r\nVERSION:2.0\r\nPRODID:-//sensoriulian//Expirari//RO\r\nCALSCALE:GREGORIAN\r\nMETHOD:PUBLISH\r\n")
        docs.forEach { d ->
            val date = Dates.toLocalDate(d.expiryDateMillis)
            val extra = listOf(d.subtitle, d.owner).filter { it.isNotBlank() }.joinToString(" • ")
            val summary = context.getString(R.string.ics_summary, d.title) + if (extra.isNotBlank()) " ($extra)" else ""
            val desc = context.getString(R.string.ics_description, Dates.format(d.expiryDateMillis)) +
                if (d.notes.isNotBlank()) "\n" + d.notes else ""
            sb.append("BEGIN:VEVENT\r\n")
            sb.append("UID:expirari-${d.id}-${d.expiryDateMillis}@sensoriulian\r\n")
            sb.append("DTSTAMP:$stamp\r\n")
            sb.append("DTSTART;VALUE=DATE:${date.format(dayFmt)}\r\n")
            sb.append("DTEND;VALUE=DATE:${date.plusDays(1).format(dayFmt)}\r\n")
            sb.append("SUMMARY:${esc(summary)}\r\n")
            sb.append("DESCRIPTION:${esc(desc)}\r\n")
            sb.append("TRANSP:TRANSPARENT\r\n")
            listOf(d.leadWeeksBefore * 7, 3).distinct().forEach { days ->
                sb.append("BEGIN:VALARM\r\nACTION:DISPLAY\r\nDESCRIPTION:${esc(summary)}\r\nTRIGGER:-P${days}D\r\nEND:VALARM\r\n")
            }
            sb.append("END:VEVENT\r\n")
        }
        sb.append("END:VCALENDAR\r\n")
        return sb.toString()
    }

    suspend fun export(context: Context, uri: Uri): Int = withContext(Dispatchers.IO) {
        val docs = AppDatabase.get(context).documentDao().getActive()
        val out = context.contentResolver.openOutputStream(uri, "wt") ?: throw IllegalStateException("Cannot open file")
        out.use { it.write(build(context, docs).toByteArray(Charsets.UTF_8)) }
        docs.size
    }
}
