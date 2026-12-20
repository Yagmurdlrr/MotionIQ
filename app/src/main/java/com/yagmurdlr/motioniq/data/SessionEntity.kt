package com.yagmurdlr.motioniq.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,//boş bırak sen doldur demek
    val exerciseId: String,
    val reps: Int,
    val durationSeconds: Int,
    val kcal: Int,
    val timestamp: Long,
    @ColumnInfo(defaultValue = "0")
    val isManual: Boolean = false,
    val reliability: Int? = null
)