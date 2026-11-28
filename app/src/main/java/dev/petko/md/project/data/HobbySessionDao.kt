package dev.petko.md.project.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
internal interface HobbySessionDao {
    @Query("SELECT * FROM hobby_sessions ORDER BY date DESC, id DESC")
    fun observeSessions(): Flow<List<HobbySession>>

    @Insert
    suspend fun insert(session: HobbySession): Long

    @Update
    suspend fun update(session: HobbySession)

    @Delete
    suspend fun delete(session: HobbySession)
}
