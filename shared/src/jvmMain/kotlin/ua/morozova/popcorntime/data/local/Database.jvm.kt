package ua.morozova.popcorntime.data.local

import androidx.room3.Room
import androidx.room3.RoomDatabase
import java.io.File

fun getDatabaseBuilder(): RoomDatabase.Builder<PopcornDatabase> {
    val dir = File(System.getProperty("user.home"), ".popcorntime").apply { mkdirs() }
    val dbFile = File(dir, "popcorntime.db")
    return Room.databaseBuilder<PopcornDatabase>(name = dbFile.absolutePath)
}