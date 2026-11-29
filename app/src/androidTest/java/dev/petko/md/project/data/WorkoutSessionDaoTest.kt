package dev.petko.md.project.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WorkoutSessionDaoTest {
    private lateinit var database: WorkoutLogDatabase
    private lateinit var dao: WorkoutSessionDao

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, WorkoutLogDatabase::class.java).build()
        dao = database.workoutSessionDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun insertSelectUpdateDeleteSession() = runBlocking {
        val newSession = WorkoutSession(
            activity = "SHOULDER_PRESS",
            date = LocalDate.of(2026, 11, 28),
            durationMinutes = 45,
            notes = "Practiced form",
            bodyPart = "SHOULDERS",
            location = "GYM"
        )

        val id = dao.insert(newSession)
        var storedSession = dao.observeSessions().first().single()
        assertEquals(id.toInt(), storedSession.id)
        assertEquals(newSession.copy(id = id.toInt()), storedSession)

        storedSession = storedSession.copy(activity = "LATERAL_RAISE")
        dao.update(storedSession)
        assertEquals("LATERAL_RAISE", dao.observeSessions().first().single().activity)

        dao.delete(storedSession)
        assertEquals(emptyList<WorkoutSession>(), dao.observeSessions().first())
    }

    @Test
    fun saveWithSetsReplacesExistingSetsAndDeleteCascades() = runBlocking {
        val session = WorkoutSession(
            activity = "SHOULDER_PRESS",
            date = LocalDate.of(2026, 11, 28),
            durationMinutes = 45,
            notes = "",
            bodyPart = "SHOULDERS",
            location = "GYM"
        )
        dao.saveWithSets(
            session,
            listOf(
                WorkoutSetDraft(reps = 10, weightKg = 20.0, isPowerSet = false),
                WorkoutSetDraft(reps = 8, weightKg = 25.0, isPowerSet = true)
            )
        )

        val storedSession = dao.observeSessions().first().single()
        assertEquals(
            listOf(
                WorkoutSet(storedSession.id, 1, 10, 20.0, false),
                WorkoutSet(storedSession.id, 2, 8, 25.0, true)
            ),
            dao.observeSets().first()
        )

        dao.saveWithSets(
            storedSession.copy(notes = "Updated"),
            listOf(WorkoutSetDraft(reps = 12, weightKg = 22.5, isPowerSet = true))
        )
        assertEquals(
            listOf(WorkoutSet(storedSession.id, 1, 12, 22.5, true)),
            dao.observeSets().first()
        )

        dao.delete(storedSession)
        assertEquals(emptyList<WorkoutSet>(), dao.observeSets().first())
    }

    @Test
    fun migrationPreservesWorkoutAndAddsUnspecifiedDetails() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "legacy-workout-test.db"
        context.deleteDatabase(databaseName)
        context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null).use { legacy ->
            legacy.execSQL(
                "CREATE TABLE workout_sessions (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "activity TEXT NOT NULL, " +
                    "date TEXT NOT NULL, " +
                    "durationMinutes INTEGER NOT NULL, " +
                    "notes TEXT NOT NULL)"
            )
            legacy.execSQL(
                "INSERT INTO workout_sessions (id, activity, date, durationMinutes, notes) " +
                    "VALUES (1, 'SHOULDER_PRESS', '2026-11-28', 45, 'Old workout')"
            )
            legacy.version = 1
        }

        val migratedDatabase = Room.databaseBuilder(
            context,
            WorkoutLogDatabase::class.java,
            databaseName
        ).addMigrations(WorkoutLogDatabase.MIGRATION_1_2).build()

        try {
            val stored = migratedDatabase.workoutSessionDao().observeSessions().first().single()
            assertEquals("SHOULDER_PRESS", stored.activity)
            assertEquals("UNSPECIFIED", stored.bodyPart)
            assertEquals("UNSPECIFIED", stored.location)
        } finally {
            migratedDatabase.close()
            context.deleteDatabase(databaseName)
        }
    }

    @Test
    fun migrationAcceptsWorkoutTableWithExistingDetailsColumns() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "existing-details-workout-test.db"
        context.deleteDatabase(databaseName)
        context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null).use { legacy ->
            legacy.execSQL(
                "CREATE TABLE workout_sessions (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "activity TEXT NOT NULL, " +
                    "date TEXT NOT NULL, " +
                    "durationMinutes INTEGER NOT NULL, " +
                    "notes TEXT NOT NULL, " +
                    "bodyPart TEXT NOT NULL DEFAULT 'UNSPECIFIED', " +
                    "location TEXT NOT NULL DEFAULT 'UNSPECIFIED')"
            )
            legacy.execSQL(
                "INSERT INTO workout_sessions " +
                    "(id, activity, date, durationMinutes, notes, bodyPart, location) " +
                    "VALUES (1, 'SHOULDER_PRESS', '2026-11-28', 45, 'Existing details', 'SHOULDERS', 'GYM')"
            )
            legacy.version = 1
        }

        val migratedDatabase = Room.databaseBuilder(
            context,
            WorkoutLogDatabase::class.java,
            databaseName
        ).addMigrations(WorkoutLogDatabase.MIGRATION_1_2).build()

        try {
            val stored = migratedDatabase.workoutSessionDao().observeSessions().first().single()
            assertEquals("SHOULDER_PRESS", stored.activity)
            assertEquals("SHOULDERS", stored.bodyPart)
            assertEquals("GYM", stored.location)
        } finally {
            migratedDatabase.close()
            context.deleteDatabase(databaseName)
        }
    }
}
