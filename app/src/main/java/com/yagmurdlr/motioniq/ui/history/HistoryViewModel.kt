package com.yagmurdlr.motioniq.ui.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.yagmurdlr.motioniq.data.MotionIQDatabase
import com.yagmurdlr.motioniq.data.SessionEntity
import com.yagmurdlr.motioniq.data.SessionRepository
import kotlinx.coroutines.flow.Flow

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SessionRepository(
        MotionIQDatabase.getInstance(application).sessionDao()
    )

    // Canlı listeyi ekrana açar
    val sessions: Flow<List<SessionEntity>> = repository.allSessions
}