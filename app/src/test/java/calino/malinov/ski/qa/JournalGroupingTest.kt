package calino.malinov.ski.qa

import calino.malinov.ski.data.model.JournalEntry
import calino.malinov.ski.ui.surfaces.journalTagGroups
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class JournalGroupingTest {
    @Test fun includesUndatedAndUntaggedOncePerDistinctTag() {
        val first = JournalEntry("one", LocalDate.of(2026, 5, 1), "A", "", listOf("Trip", "trip ", "Sea"))
        val second = JournalEntry("two", null, "B", "", listOf(" trip"))
        val third = JournalEntry("three", null, "C", "")
        val groups = journalTagGroups(listOf(first, second, third))
        assertEquals(listOf("Sea", "Trip", ""), groups.keys.toList())
        assertEquals(listOf(first, second), groups["Trip"])
        assertEquals(listOf(third), groups[""])
    }
}
