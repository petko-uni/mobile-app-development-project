package dev.petko.md.project.composables.history

import dev.petko.md.project.data.HobbySession
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

internal fun filterSessions(
    sessions: List<HobbySession>,
    query: String,
    onlyThisWeek: Boolean,
    today: LocalDate
): List<HobbySession> {
    val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val normalizedQuery = query.trim()

    return sessions
        .asSequence()
        .filter { !onlyThisWeek || (it.date >= weekStart && it.date <= today) }
        .filter {
            normalizedQuery.isEmpty() ||
                it.activity.contains(normalizedQuery, ignoreCase = true) ||
                it.notes.contains(normalizedQuery, ignoreCase = true)
        }
        .sortedWith(compareByDescending<HobbySession> { it.date }.thenByDescending { it.id })
        .toList()
}
