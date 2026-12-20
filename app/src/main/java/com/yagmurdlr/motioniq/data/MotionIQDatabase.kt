package com.yagmurdlr.motioniq.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [SessionEntity::class], version = 2, exportSchema = false)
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
                ).addMigrations(MIGRATION_1_2).build().also { instance = it }
            }
        }
    }
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE sessions ADD COLUMN isManual INTEGER NOT NULL DEFAULT 0")
    }
}
