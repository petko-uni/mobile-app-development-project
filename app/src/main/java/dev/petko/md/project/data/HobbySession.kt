package dev.petko.md.project.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "hobby_sessions")
internal data class HobbySession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val activity: String,
    val date: LocalDate,
    val durationMinutes: Int,
    val notes: String
)
