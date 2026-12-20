package com.yagmurdlr.motioniq.ui.summary

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yagmurdlr.motioniq.data.MotionIQDatabase
import com.yagmurdlr.motioniq.data.SessionEntity
import com.yagmurdlr.motioniq.data.SessionRepository
import com.yagmurdlr.motioniq.data.UserPreferencesRepository
import com.yagmurdlr.motioniq.data.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch


class SummaryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SessionRepository(
        MotionIQDatabase.getInstance(application).sessionDao()
    )

    val profile: Flow<UserProfile> = UserPreferencesRepository(application).profile

    fun saveSession(
        exerciseId: String,
        reps: Int,
        durationSeconds: Int,
        kcal: Int,
        reliability: Int,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            repository.saveSession(
                SessionEntity(
                    exerciseId = exerciseId,
                    reps = reps,
                    durationSeconds = durationSeconds,
                    kcal = kcal,
                    timestamp = System.currentTimeMillis(),
                    reliability = reliability
                )
            )
            onSaved()
        }
    }
}