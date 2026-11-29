package dev.petko.md.project.ui.session

import org.junit.Assert.assertEquals
import org.junit.Test

class WorkoutCatalogTest {
    @Test
    fun shouldersOfferShoulderSpecificExercises() {
        assertEquals(
            listOf("SHOULDER_PRESS", "LATERAL_RAISE", "FRONT_RAISE", "REAR_DELT_FLY"),
            WorkoutCatalog.exercisesFor("SHOULDERS").map(WorkoutOption::key)
        )
    }

    @Test
    fun bodyPartChangeProvidesItsOwnExerciseChoices() {
        assertEquals(
            listOf("SQUAT", "LUNGE", "LEG_PRESS", "ROMANIAN_DEADLIFT", "CALF_RAISE"),
            WorkoutCatalog.exercisesFor("LEGS").map(WorkoutOption::key)
        )
    }
}
