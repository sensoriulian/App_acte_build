package ro.sensoriulian.expirari.ocr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DateParserTest {
    @Test
    fun dotsFullYear() {
        assertEquals(listOf(LocalDate.of(2030, 3, 12)), DateParser.findDates("Valabil până la 12.03.2030"))
    }

    @Test
    fun slashesAndDashes() {
        val r = DateParser.findDates("emis 01/02/2020 expira 01-02-2030")
        assertEquals(listOf(LocalDate.of(2020, 2, 1), LocalDate.of(2030, 2, 1)), r)
        assertEquals(LocalDate.of(2030, 2, 1), DateParser.pickBest(r))
    }

    @Test
    fun romanianIdRange() {
        val r = DateParser.findDates("Valabilitate 12.03.20-12.03.30")
        assertTrue(r.contains(LocalDate.of(2020, 3, 12)))
        assertTrue(r.contains(LocalDate.of(2030, 3, 12)))
        assertEquals(LocalDate.of(2030, 3, 12), DateParser.pickBest(r))
    }

    @Test
    fun cardMonthYear() {
        assertEquals(listOf(LocalDate.of(2029, 8, 31)), DateParser.findDates("VALID THRU 08/29"))
    }

    @Test
    fun cardDoesNotBreakFullDates() {
        assertEquals(listOf(LocalDate.of(2030, 5, 12)), DateParser.findDates("12/05/2030"))
    }

    @Test
    fun monthNames() {
        val r = DateParser.findDates("Date of expiry 15 IAN/JAN 2031")
        assertEquals(listOf(LocalDate.of(2031, 1, 15)), r)
    }

    @Test
    fun isoFormat() {
        assertEquals(listOf(LocalDate.of(2027, 11, 5)), DateParser.findDates("2027-11-05"))
    }

    @Test
    fun invalidIgnored() {
        assertTrue(DateParser.findDates("tel 0721.123.456 cod 99/99").isEmpty())
    }
}
