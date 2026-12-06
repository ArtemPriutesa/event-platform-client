package ua.education.eventplatform.data.local.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

fun getDatabaseBuilder(ctx: Context): RoomDatabase.Builder<EventPlatformDatabase> {
    val appContext = ctx.applicationContext
    val dbFile = appContext.getDatabasePath("event_platform.db")
    return Room.databaseBuilder<EventPlatformDatabase>(
        context = appContext,
        name = dbFile.absolutePath
    )
}
