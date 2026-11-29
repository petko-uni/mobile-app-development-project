package dev.petko.md.project.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "workout_sets",
    primaryKeys = ["workoutId", "setNumber"],
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSession::class,
            parentColumns = ["id"],
            childColumns = ["workoutId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("workoutId")]
)
internal data class WorkoutSet(
    val workoutId: Int,
    val setNumber: Int,
    val reps: Int,
    val weightKg: Double,
    val isPowerSet: Boolean
)

internal data class WorkoutSetDraft(
    val reps: Int,
    val weightKg: Double,
    val isPowerSet: Boolean
)
