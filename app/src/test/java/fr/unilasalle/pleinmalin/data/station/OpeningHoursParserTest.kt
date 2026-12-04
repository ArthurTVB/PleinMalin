package fr.unilasalle.pleinmalin.data.station

import fr.unilasalle.pleinmalin.data.station.mapper.parseOpeningHours
import fr.unilasalle.pleinmalin.data.station.model.OpenStatus
import java.time.DayOfWeek
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OpeningHoursParserTest {

    // Lundi 7 décembre 2026
    private fun monday(hour: Int, minute: Int = 0) = LocalDateTime.of(2026, 12, 7, hour, minute)

    private fun day(id: Int, closed: Boolean = false, slots: String = ""): String {
        val horaire = if (slots.isEmpty()) "" else ", \"horaire\": $slots"
        return """{"@id": "$id", "@nom": "Jour", "@ferme": "${if (closed) "1" else ""}"$horaire}"""
    }

    private fun hours(vararg days: String) = """{"@automate-24-24": "", "jour": [${days.joinToString()}]}"""

    @Test
    fun singleSlot() {
        val hours = parseOpeningHours(hours(day(1, slots = """{"@ouverture": "07.00", "@fermeture": "21.00"}""")), false)
        assertEquals(OpenStatus.OPEN, hours.statusAt(monday(12)))
        assertEquals(OpenStatus.CLOSED, hours.statusAt(monday(22)))
    }

    @Test
    fun severalSlotsWithLunchBreak() {
        val slots = """[{"@ouverture": "08.00", "@fermeture": "12.00"}, {"@ouverture": "14.00", "@fermeture": "19.00"}]"""
        val hours = parseOpeningHours(hours(day(1, slots = slots)), false)
        assertEquals(OpenStatus.OPEN, hours.statusAt(monday(9)))
        assertEquals(OpenStatus.CLOSED, hours.statusAt(monday(13)))
        assertEquals(OpenStatus.OPEN, hours.statusAt(monday(15, 30)))
    }

    @Test
    fun slotPassingMidnight() {
        val hours = parseOpeningHours(hours(day(1, slots = """{"@ouverture": "18.00", "@fermeture": "02.00"}""")), false)
        assertEquals(OpenStatus.OPEN, hours.statusAt(monday(23)))
        assertEquals(OpenStatus.OPEN, hours.statusAt(monday(1)))
        assertEquals(OpenStatus.CLOSED, hours.statusAt(monday(10)))
    }

    @Test
    fun closedDayAndMissingInformation() {
        val hours = parseOpeningHours(hours(day(1, closed = true), day(2)), false)
        assertEquals(OpenStatus.CLOSED, hours.statusAt(monday(12)))
        assertEquals(OpenStatus.UNKNOWN, hours.statusAt(monday(12).plusDays(1)))     // mardi sans créneau
        assertEquals(OpenStatus.UNKNOWN, hours.statusAt(monday(12).plusDays(2)))     // mercredi absent
    }

    @Test
    fun automateMeansAlwaysOpen() {
        val hours = parseOpeningHours(hours(day(1, closed = true)), automate24h = true)
        assertEquals(OpenStatus.OPEN, hours.statusAt(monday(3)))
    }

    @Test
    fun invalidJsonGivesUnknownHours() {
        val hours = parseOpeningHours("{pas du json", false)
        assertTrue(hours.days.isEmpty())
        assertEquals(OpenStatus.UNKNOWN, hours.statusAt(monday(12)))
        assertTrue(parseOpeningHours(null, false).days.isEmpty())
    }

    @Test
    fun dayNumbersMapToDaysOfWeek() {
        val hours = parseOpeningHours(hours(day(7, closed = true)), false)
        assertTrue(hours.days.getValue(DayOfWeek.SUNDAY).closed)
    }
}
