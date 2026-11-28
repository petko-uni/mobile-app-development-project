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
class HobbySessionDaoTest {
    private lateinit var database: HobbyLogDatabase
    private lateinit var dao: HobbySessionDao

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, HobbyLogDatabase::class.java).build()
        dao = database.hobbySessionDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun insertSelectUpdateDeleteSession() = runBlocking {
        val newSession = HobbySession(
            activity = "Sketching",
            date = LocalDate.of(2026, 11, 28),
            durationMinutes = 45,
            notes = "Practiced shading"
        )

        val id = dao.insert(newSession)
        var storedSession = dao.observeSessions().first().single()
        assertEquals(id.toInt(), storedSession.id)
        assertEquals(newSession.activity, storedSession.activity)

        storedSession = storedSession.copy(activity = "Watercolor")
        dao.update(storedSession)
        assertEquals("Watercolor", dao.observeSessions().first().single().activity)

        dao.delete(storedSession)
        assertEquals(emptyList<HobbySession>(), dao.observeSessions().first())
    }
}
