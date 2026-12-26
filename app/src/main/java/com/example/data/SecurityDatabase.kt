package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [SecurityEvent::class], version = 1, exportSchema = false)
@TypeConverters(SecurityConverters::class)
abstract class SecurityDatabase : RoomDatabase() {
  abstract fun securityEventDao(): SecurityEventDao

  companion object {
    @Volatile private var instance: SecurityDatabase? = null

    fun getInstance(context: Context): SecurityDatabase =
      instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                SecurityDatabase::class.java,
                "anti_theft_security.db",
              )
              .fallbackToDestructiveMigration(dropAllTables = true)
              .build()
              .also { instance = it }
        }
  }
}
