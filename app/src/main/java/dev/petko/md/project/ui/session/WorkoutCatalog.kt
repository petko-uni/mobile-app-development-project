package dev.petko.md.project.ui.session

import dev.petko.md.project.R

internal data class WorkoutOption(val key: String, val labelRes: Int)

internal object WorkoutCatalog {
    const val UNSPECIFIED = "UNSPECIFIED"
    const val OTHER_LOCATION = "OTHER"

    val bodyParts = listOf(
        WorkoutOption("CHEST", R.string.body_chest),
        WorkoutOption("BACK", R.string.body_back),
        WorkoutOption("SHOULDERS", R.string.body_shoulders),
        WorkoutOption("ARMS", R.string.body_arms),
        WorkoutOption("CORE", R.string.body_core),
        WorkoutOption("LEGS", R.string.body_legs),
        WorkoutOption("FULL_BODY", R.string.body_full_body)
    )

    private val exercisesByBodyPart = mapOf(
        "CHEST" to listOf(
            WorkoutOption("BENCH_PRESS", R.string.exercise_bench_press),
            WorkoutOption("PUSH_UP", R.string.exercise_push_up),
            WorkoutOption("CHEST_FLY", R.string.exercise_chest_fly),
            WorkoutOption("INCLINE_PRESS", R.string.exercise_incline_press)
        ),
        "BACK" to listOf(
            WorkoutOption("LAT_PULLDOWN", R.string.exercise_lat_pulldown),
            WorkoutOption("SEATED_ROW", R.string.exercise_seated_row),
            WorkoutOption("DEADLIFT", R.string.exercise_deadlift),
            WorkoutOption("PULL_UP", R.string.exercise_pull_up)
        ),
        "SHOULDERS" to listOf(
            WorkoutOption("SHOULDER_PRESS", R.string.exercise_shoulder_press),
            WorkoutOption("LATERAL_RAISE", R.string.exercise_lateral_raise),
            WorkoutOption("FRONT_RAISE", R.string.exercise_front_raise),
            WorkoutOption("REAR_DELT_FLY", R.string.exercise_rear_delt_fly)
        ),
        "ARMS" to listOf(
            WorkoutOption("BICEP_CURL", R.string.exercise_bicep_curl),
            WorkoutOption("TRICEP_PUSHDOWN", R.string.exercise_tricep_pushdown),
            WorkoutOption("HAMMER_CURL", R.string.exercise_hammer_curl),
            WorkoutOption("DIPS", R.string.exercise_dips)
        ),
        "CORE" to listOf(
            WorkoutOption("PLANK", R.string.exercise_plank),
            WorkoutOption("CRUNCH", R.string.exercise_crunch),
            WorkoutOption("RUSSIAN_TWIST", R.string.exercise_russian_twist),
            WorkoutOption("LEG_RAISE", R.string.exercise_leg_raise)
        ),
        "LEGS" to listOf(
            WorkoutOption("SQUAT", R.string.exercise_squat),
            WorkoutOption("LUNGE", R.string.exercise_lunge),
            WorkoutOption("LEG_PRESS", R.string.exercise_leg_press),
            WorkoutOption("ROMANIAN_DEADLIFT", R.string.exercise_romanian_deadlift),
            WorkoutOption("CALF_RAISE", R.string.exercise_calf_raise)
        ),
        "FULL_BODY" to listOf(
            WorkoutOption("BURPEE", R.string.exercise_burpee),
            WorkoutOption("KETTLEBELL_SWING", R.string.exercise_kettlebell_swing),
            WorkoutOption("CLEAN_AND_PRESS", R.string.exercise_clean_and_press),
            WorkoutOption("MOUNTAIN_CLIMBER", R.string.exercise_mountain_climber)
        )
    )

    val locations = listOf(
        WorkoutOption("GYM", R.string.location_gym),
        WorkoutOption("HOME", R.string.location_home),
        WorkoutOption("OUTDOORS", R.string.location_outdoors),
        WorkoutOption(OTHER_LOCATION, R.string.location_other)
    )

    val exercises = exercisesByBodyPart.values.flatten()

    fun exercisesFor(bodyPart: String): List<WorkoutOption> =
        exercisesByBodyPart[bodyPart].orEmpty()

    fun labelResource(key: String): Int? =
        (bodyParts + locations + exercises)
            .firstOrNull { it.key == key }
            ?.labelRes
}
