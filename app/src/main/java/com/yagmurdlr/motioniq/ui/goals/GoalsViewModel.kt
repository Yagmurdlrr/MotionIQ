package com.yagmurdlr.motioniq.ui.goals

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.yagmurdlr.motioniq.data.MotionIQDatabase
import com.yagmurdlr.motioniq.data.SessionEntity
import com.yagmurdlr.motioniq.data.SessionRepository
import com.yagmurdlr.motioniq.data.UserPreferencesRepository
import com.yagmurdlr.motioniq.data.UserProfile
import com.yagmurdlr.motioniq.ui.home.startOfThisWeek
import kotlinx.coroutines.flow.Flow

// Hedefler ekranının yöneticisi: bu haftanın seansları + profil (hedef)
class GoalsViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionRepository = SessionRepository(
        MotionIQDatabase.getInstance(application).sessionDao()
    )

    val weeklySessions: Flow<List<SessionEntity>> =
        sessionRepository.sessionsSince(startOfThisWeek())

    val profile: Flow<UserProfile> = UserPreferencesRepository(application).profile
}
