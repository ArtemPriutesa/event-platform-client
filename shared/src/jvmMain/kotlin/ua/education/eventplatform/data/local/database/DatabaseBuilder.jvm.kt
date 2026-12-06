package ua.education.eventplatform.data.local.database

import androidx.room.Room
import androidx.room.RoomDatabase
import java.io.File

fun getDatabaseBuilder(): RoomDatabase.Builder<EventPlatformDatabase> {
    val dbDir = File(System.getProperty("user.home"), ".eventplatform")
    dbDir.mkdirs()
    val dbFile = File(dbDir, "event_platform.db")
    return Room.databaseBuilder<EventPlatformDatabase>(
        name = dbFile.absolutePath
    )
}
