package dev.petko.md.project.data

import org.junit.Assert.assertEquals
import org.junit.Test

class WorkoutStatsTest {
    @Test
    fun aggregatesSetsRepsPowerSetsAndTrainingVolume() {
        val stats = calculateWorkoutStats(
            listOf(
                WorkoutSet(workoutId = 1, setNumber = 1, reps = 10, weightKg = 20.0, isPowerSet = false),
                WorkoutSet(workoutId = 1, setNumber = 2, reps = 8, weightKg = 25.0, isPowerSet = true),
                WorkoutSet(workoutId = 1, setNumber = 3, reps = 12, weightKg = 0.0, isPowerSet = false)
            )
        )

        assertEquals(3, stats.setCount)
        assertEquals(30, stats.repCount)
        assertEquals(1, stats.powerSetCount)
        assertEquals(400.0, stats.totalVolumeKg, 0.001)
        assertEquals(10.0, stats.averageRepsPerSet, 0.001)
    }

    @Test
    fun emptySetListProducesZeroStats() {
        assertEquals(WorkoutStats(0, 0, 0, 0.0, 0.0), calculateWorkoutStats(emptyList()))
    }
}
