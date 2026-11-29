package dev.petko.md.project.data

import androidx.room.TypeConverter
import java.time.LocalDate

internal class WorkoutSessionConverters {
    @TypeConverter
    fun fromLocalDate(date: LocalDate): String = date.toString()

    @TypeConverter
    fun toLocalDate(date: String): LocalDate = LocalDate.parse(date)
}
