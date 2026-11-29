package dev.petko.md.project.data

import androidx.room.Entity
import androidx.room.ColumnInfo
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "workout_sessions")
internal data class WorkoutSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val activity: String,
    val date: LocalDate,
    val durationMinutes: Int,
    val notes: String,
    @ColumnInfo(defaultValue = "'UNSPECIFIED'") val bodyPart: String = "UNSPECIFIED",
    @ColumnInfo(defaultValue = "'UNSPECIFIED'") val location: String = "UNSPECIFIED"
)
