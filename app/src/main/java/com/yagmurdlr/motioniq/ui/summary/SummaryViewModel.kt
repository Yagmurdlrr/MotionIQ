package com.yagmurdlr.motioniq.ui.summary

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yagmurdlr.motioniq.data.MotionIQDatabase
import com.yagmurdlr.motioniq.data.SessionEntity
import com.yagmurdlr.motioniq.data.SessionRepository
import kotlinx.coroutines.launch


class SummaryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SessionRepository(
        MotionIQDatabase.getInstance(application).sessionDao()
    )

    fun saveSession(
        exerciseId: String,
        reps: Int,
        durationSeconds: Int,
        kcal: Int,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            repository.saveSession(
                SessionEntity(
                    exerciseId = exerciseId,
                    reps = reps,
                    durationSeconds = durationSeconds,
                    kcal = kcal,
                    timestamp = System.currentTimeMillis()
                )
            )
            onSaved()
        }
    }
}