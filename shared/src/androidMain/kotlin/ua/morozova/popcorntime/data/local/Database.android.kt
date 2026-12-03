package ua.morozova.popcorntime.data.local

import android.content.Context
import androidx.room3.Room
import androidx.room3.RoomDatabase

fun getDatabaseBuilder(context: Context): RoomDatabase.Builder<PopcornDatabase> {
    val appContext = context.applicationContext
    val dbFile = appContext.getDatabasePath("popcorntime.db")
    return Room.databaseBuilder<PopcornDatabase>(
        context = appContext,
        name = dbFile.absolutePath
    )
}