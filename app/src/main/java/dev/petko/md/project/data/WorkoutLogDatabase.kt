package dev.petko.md.project.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [WorkoutSession::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(WorkoutSessionConverters::class)
internal abstract class WorkoutLogDatabase : RoomDatabase() {
    abstract fun workoutSessionDao(): WorkoutSessionDao

    companion object {
        @Volatile
        private var instance: WorkoutLogDatabase? = null

        fun getInstance(context: Context): WorkoutLogDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    WorkoutLogDatabase::class.java,
                    "workout-log.db"
                ).build().also { instance = it }
            }
    }
}
