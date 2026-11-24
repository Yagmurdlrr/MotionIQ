package com.yagmurdlr.motioniq.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SessionEntity::class], version = 1, exportSchema = false)
abstract class MotionIQDatabase : RoomDatabase() {

    abstract fun sessionDao(): SessionDao
    companion object {
        @Volatile
        private var instance: MotionIQDatabase? = null

        fun getInstance(context: Context): MotionIQDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    MotionIQDatabase::class.java,
                    "motioniq.db"
                ).build().also { instance = it }
            }
        }
    }
}