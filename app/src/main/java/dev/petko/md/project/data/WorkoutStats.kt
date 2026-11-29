package dev.petko.md.project.data

internal data class WorkoutStats(
    val setCount: Int,
    val repCount: Int,
    val powerSetCount: Int,
    val totalVolumeKg: Double,
    val averageRepsPerSet: Double
)

internal fun calculateWorkoutStats(sets: List<WorkoutSet>): WorkoutStats {
    val setCount = sets.size
    val repCount = sets.sumOf(WorkoutSet::reps)
    return WorkoutStats(
        setCount = setCount,
        repCount = repCount,
        powerSetCount = sets.count(WorkoutSet::isPowerSet),
        totalVolumeKg = sets.sumOf { it.reps * it.weightKg },
        averageRepsPerSet = if (setCount == 0) 0.0 else repCount.toDouble() / setCount
    )
}
