package dev.petko.md.project.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [HobbySession::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(HobbySessionConverters::class)
internal abstract class HobbyLogDatabase : RoomDatabase() {
    abstract fun hobbySessionDao(): HobbySessionDao

    companion object {
        @Volatile
        private var instance: HobbyLogDatabase? = null

        fun getInstance(context: Context): HobbyLogDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HobbyLogDatabase::class.java,
                    "hobby-log.db"
                ).build().also { instance = it }
            }
    }
}
