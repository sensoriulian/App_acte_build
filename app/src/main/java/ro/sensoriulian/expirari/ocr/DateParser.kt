package ro.sensoriulian.expirari.ocr

import java.time.LocalDate
import java.time.YearMonth

/**
 * Extrage date calendaristice din textul recunoscut (OCR).
 * Formate: DD.MM.YYYY, DD/MM/YYYY, DD-MM-YYYY, DD.MM.YY, YYYY-MM-DD,
 * MM/YY (carduri → ultima zi a lunii), "12 IAN 2030" / "12 JAN/IAN 30".
 */
object DateParser {
    private val months = mapOf(
        "JAN" to 1, "IAN" to 1, "FEB" to 2, "MAR" to 3, "APR" to 4,
        "MAY" to 5, "MAI" to 5, "JUN" to 6, "IUN" to 6, "JUL" to 7, "IUL" to 7,
        "AUG" to 8, "SEP" to 9, "OCT" to 10, "NOV" to 11, "DEC" to 12
    )

    private val dmy4 = Regex("""(?<!\d)(\d{1,2})\s?[./\-]\s?(\d{1,2})\s?[./\-]\s?(\d{4})(?!\d)""")
    private val ymd = Regex("""(?<!\d)(\d{4})[./\-](\d{1,2})[./\-](\d{1,2})(?!\d)""")
    private val dmy2 = Regex("""(?<!\d)(?<!\d[./])(\d{1,2})([./\-])(\d{1,2})\2(\d{2})(?!\d)(?![./]\d)""")
    private val monthYear = Regex("""(?<!\d)(?<!\d[./\-])(0[1-9]|1[0-2])\s?/\s?(\d{2})(?!\d)(?![./\-]\d)""")
    private val dayMonName = Regex(
        """(?<!\d)(\d{1,2})\s*([A-Za-z]{3})[A-Za-z]*(?:\s*/\s*[A-Za-z]{3}[A-Za-z]*)?\s*(\d{4}|\d{2})(?!\d)"""
    )

    fun findDates(rawText: String): List<LocalDate> {
        val text = rawText.replace(',', '.')
        val found = linkedSetOf<LocalDate>()

        dmy4.findAll(text).forEach { m ->
            date(m.groupValues[3].toInt(), m.groupValues[2].toInt(), m.groupValues[1].toInt())?.let(found::add)
        }
        ymd.findAll(text).forEach { m ->
            date(m.groupValues[1].toInt(), m.groupValues[2].toInt(), m.groupValues[3].toInt())?.let(found::add)
        }
        dmy2.findAll(text).forEach { m ->
            date(2000 + m.groupValues[4].toInt(), m.groupValues[3].toInt(), m.groupValues[1].toInt())?.let(found::add)
        }
        monthYear.findAll(text).forEach { m ->
            runCatching {
                YearMonth.of(2000 + m.groupValues[2].toInt(), m.groupValues[1].toInt()).atEndOfMonth()
            }.getOrNull()?.let(found::add)
        }
        dayMonName.findAll(text).forEach { m ->
            val month = months[m.groupValues[2].uppercase()] ?: return@forEach
            val y = m.groupValues[3].toInt().let { if (it < 100) 2000 + it else it }
            date(y, month, m.groupValues[1].toInt())?.let(found::add)
        }
        return found.sorted()
    }

    /** Dacă sunt mai multe date (emitere + expirare), o alege pe cea mai îndepărtată în viitor. */
    fun pickBest(dates: List<LocalDate>): LocalDate? = dates.maxOrNull()

    private fun date(y: Int, m: Int, d: Int): LocalDate? {
        if (y !in 1950..2100) return null
        return runCatching { LocalDate.of(y, m, d) }.getOrNull()
    }
}
