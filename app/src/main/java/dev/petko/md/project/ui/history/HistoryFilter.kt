package dev.petko.md.project.ui.history

import dev.petko.md.project.data.WorkoutSession
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

internal fun filterSessions(
    sessions: List<WorkoutSession>,
    query: String,
    onlyThisWeek: Boolean,
    today: LocalDate,
    activityLabels: Map<String, String> = emptyMap()
): List<WorkoutSession> {
    val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val normalizedQuery = query.trim()

    return sessions
        .asSequence()
        .filter { !onlyThisWeek || (it.date >= weekStart && it.date <= today) }
        .filter {
            normalizedQuery.isEmpty() ||
                it.activity.contains(normalizedQuery, ignoreCase = true) ||
            activityLabels[it.activity].orEmpty().contains(normalizedQuery, ignoreCase = true) ||
                it.notes.contains(normalizedQuery, ignoreCase = true)
        }
        .sortedWith(compareByDescending<WorkoutSession> { it.date }.thenByDescending { it.id })
        .toList()
}
