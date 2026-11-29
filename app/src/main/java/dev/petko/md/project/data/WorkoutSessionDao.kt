package dev.petko.md.project.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
internal interface WorkoutSessionDao {
    @Query("SELECT * FROM workout_sessions ORDER BY date DESC, id DESC")
    fun observeSessions(): Flow<List<WorkoutSession>>

    @Insert
    suspend fun insert(session: WorkoutSession): Long

    @Update
    suspend fun update(session: WorkoutSession)

    @Delete
    suspend fun delete(session: WorkoutSession)

    @Query("SELECT * FROM workout_sets ORDER BY workoutId, setNumber")
    fun observeSets(): Flow<List<WorkoutSet>>

    @Insert
    suspend fun insertSets(sets: List<WorkoutSet>)

    @Query("DELETE FROM workout_sets WHERE workoutId = :workoutId")
    suspend fun deleteSets(workoutId: Int)

    @Transaction
    suspend fun saveWithSets(session: WorkoutSession, sets: List<WorkoutSetDraft>) {
        val workoutId = if (session.id == 0) {
            insert(session).toInt()
        } else {
            update(session)
            session.id
        }

        deleteSets(workoutId)
        insertSets(
            sets.mapIndexed { index, set ->
                WorkoutSet(
                    workoutId = workoutId,
                    setNumber = index + 1,
                    reps = set.reps,
                    weightKg = set.weightKg,
                    isPowerSet = set.isPowerSet
                )
            }
        )
    }
}
