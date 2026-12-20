package com.yagmurdlr.motioniq.ui.profile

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

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UserPreferencesRepository(application)

    private val sessionRepository = SessionRepository(
        MotionIQDatabase.getInstance(application).sessionDao()
    )
    val allSessions: Flow<List<SessionEntity>> = sessionRepository.allSessions

    val profile: Flow<UserProfile> = repository.profile

    fun saveProfile(profile: UserProfile, onSaved: () -> Unit) {
        viewModelScope.launch {
            repository.saveProfile(profile)
            onSaved()
        }
    }
}
