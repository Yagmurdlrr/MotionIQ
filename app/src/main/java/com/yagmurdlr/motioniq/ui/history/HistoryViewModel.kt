package com.yagmurdlr.motioniq.ui.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yagmurdlr.motioniq.data.MotionIQDatabase
import com.yagmurdlr.motioniq.data.SessionEntity
import com.yagmurdlr.motioniq.data.SessionRepository
import com.yagmurdlr.motioniq.data.UserPreferencesRepository
import com.yagmurdlr.motioniq.ui.summary.estimateKcal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SessionRepository(
        MotionIQDatabase.getInstance(application).sessionDao()
    )

    private val preferences = UserPreferencesRepository(application)

    val sessions: Flow<List<SessionEntity>> = repository.allSessions

    fun delete(session: SessionEntity) {
        viewModelScope.launch {
            repository.deleteSession(session)
        }
    }

    fun update(original: SessionEntity, exerciseId: String, reps: Int, minutes: Int) {
        val seconds = if (minutes == roundedMinutes(original.durationSeconds)) original.durationSeconds else minutes * 60
        val unchanged = exerciseId == original.exerciseId && reps == original.reps && seconds == original.durationSeconds
        if (unchanged) return
        viewModelScope.launch {
            val profile = preferences.profile.first()
            repository.updateSession(
                original.copy(
                    exerciseId = exerciseId,
                    reps = reps,
                    durationSeconds = seconds,
                    kcal = estimateKcal(seconds, profile, exerciseId),
                    isManual = true
                )
            )
        }
    }
}

fun roundedMinutes(seconds: Int): Int = maxOf(1, (seconds + 30) / 60)
