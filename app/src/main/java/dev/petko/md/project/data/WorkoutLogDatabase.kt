package dev.petko.md.project.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [WorkoutSession::class, WorkoutSet::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(WorkoutSessionConverters::class)
internal abstract class WorkoutLogDatabase : RoomDatabase() {
    abstract fun workoutSessionDao(): WorkoutSessionDao

    companion object {
        internal val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                if (!db.hasColumn("workout_sessions", "bodyPart")) {
                    db.execSQL(
                        "ALTER TABLE workout_sessions ADD COLUMN bodyPart TEXT NOT NULL DEFAULT 'UNSPECIFIED'"
                    )
                }
                if (!db.hasColumn("workout_sessions", "location")) {
                    db.execSQL(
                        "ALTER TABLE workout_sessions ADD COLUMN location TEXT NOT NULL DEFAULT 'UNSPECIFIED'"
                    )
                }
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS workout_sets (" +
                        "workoutId INTEGER NOT NULL, " +
                        "setNumber INTEGER NOT NULL, " +
                        "reps INTEGER NOT NULL, " +
                        "weightKg REAL NOT NULL, " +
                        "isPowerSet INTEGER NOT NULL, " +
                        "PRIMARY KEY(workoutId, setNumber), " +
                        "FOREIGN KEY(workoutId) REFERENCES workout_sessions(id) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_workout_sets_workoutId " +
                        "ON workout_sets(workoutId)"
                )
            }
        }

        private fun SupportSQLiteDatabase.hasColumn(tableName: String, columnName: String): Boolean =
            query("PRAGMA table_info(`$tableName`)").use { cursor ->
                val nameIndex = cursor.getColumnIndexOrThrow("name")
                var found = false
                while (cursor.moveToNext()) {
                        if (cursor.getString(nameIndex) == columnName) {
                            found = true
                            break
                        }
                }
                found
            }

        @Volatile
        private var instance: WorkoutLogDatabase? = null

        fun getInstance(context: Context): WorkoutLogDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    WorkoutLogDatabase::class.java,
                    "workout-log.db"
                ).addMigrations(MIGRATION_1_2).build().also { instance = it }
            }
    }
}
