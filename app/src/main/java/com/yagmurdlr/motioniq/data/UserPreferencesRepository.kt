package com.yagmurdlr.motioniq.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

data class UserProfile(
    val name: String,
    val weightKg: Float,
    val weeklyGoal: Int
)
class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val NAME = stringPreferencesKey("name")
        val WEIGHT = floatPreferencesKey("weight_kg")
        val WEEKLY_GOAL = intPreferencesKey("weekly_goal")
    }

    val profile: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        UserProfile(
            name = prefs[Keys.NAME] ?: "",
            weightKg = prefs[Keys.WEIGHT] ?: 70f,
            weeklyGoal = prefs[Keys.WEEKLY_GOAL] ?: 5
        )
    }

    suspend fun saveProfile(profile: UserProfile) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NAME] = profile.name
            prefs[Keys.WEIGHT] = profile.weightKg
            prefs[Keys.WEEKLY_GOAL] = profile.weeklyGoal
        }
    }
}
