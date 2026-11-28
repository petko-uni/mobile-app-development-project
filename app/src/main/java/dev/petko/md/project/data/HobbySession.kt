package dev.petko.md.project.data

import java.time.LocalDate

internal data class HobbySession(
    val id: Int,
    val activity: String,
    val date: LocalDate,
    val durationMinutes: Int,
    val notes: String
)
