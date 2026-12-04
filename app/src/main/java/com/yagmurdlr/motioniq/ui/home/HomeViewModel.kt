package com.yagmurdlr.motioniq.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.yagmurdlr.motioniq.data.MotionIQDatabase
import com.yagmurdlr.motioniq.data.SessionEntity
import com.yagmurdlr.motioniq.data.SessionRepository
import com.yagmurdlr.motioniq.data.UserPreferencesRepository
import com.yagmurdlr.motioniq.data.UserProfile
import kotlinx.coroutines.flow.Flow
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SessionRepository(
        MotionIQDatabase.getInstance(application).sessionDao()
    )

    val weeklySessions: Flow<List<SessionEntity>> =
        repository.sessionsSince(startOfThisWeek())

    val profile: Flow<UserProfile> = UserPreferencesRepository(application).profile
}

fun startOfThisWeek(): Long {
    return LocalDate.now()
        .with(DayOfWeek.MONDAY)
        .atStartOfDay(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()
}
