package dev.petko.md.project.composables.history

import dev.petko.md.project.data.HobbySession
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class HistoryFilterTest {
    private val today = LocalDate.of(2026, 11, 28)
    private val sessions = listOf(
        HobbySession(1, "Sketching", LocalDate.of(2026, 11, 23), 30, "Watercolor study"),
        HobbySession(2, "Guitar", LocalDate.of(2026, 11, 22), 45, "Practiced chords"),
        HobbySession(3, "Running", LocalDate.of(2026, 11, 29), 20, "Park route")
    )

    @Test
    fun searchMatchesActivityOrNotesIgnoringCase() {
        assertEquals(
            listOf(sessions[0]),
            filterSessions(sessions, "  waterCOLOR ", onlyThisWeek = false, today)
        )
        assertEquals(
            listOf(sessions[1]),
            filterSessions(sessions, "GUITAR", onlyThisWeek = false, today)
        )
    }

    @Test
    fun thisWeekIncludesMondayThroughTodayAndExcludesOtherDates() {
        assertEquals(
            listOf(sessions[0]),
            filterSessions(sessions, "", onlyThisWeek = true, today)
        )
    }
}
