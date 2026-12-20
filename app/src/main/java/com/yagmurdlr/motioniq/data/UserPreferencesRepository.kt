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
    val weeklyGoal: Int,
    val heightCm: Float? = null,
    val age: Int? = null,
    val sex: String? = null
)
class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val NAME = stringPreferencesKey("name")
        val WEIGHT = floatPreferencesKey("weight_kg")
        val WEEKLY_GOAL = intPreferencesKey("weekly_goal")
        val HEIGHT = floatPreferencesKey("height_cm")
        val AGE = intPreferencesKey("age")
        val SEX = stringPreferencesKey("sex")
    }

    val profile: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        UserProfile(
            name = prefs[Keys.NAME] ?: "",
            weightKg = prefs[Keys.WEIGHT] ?: 70f,
            weeklyGoal = prefs[Keys.WEEKLY_GOAL] ?: 5,
            heightCm = prefs[Keys.HEIGHT],
            age = prefs[Keys.AGE],
            sex = prefs[Keys.SEX]
        )
    }

    suspend fun saveProfile(profile: UserProfile) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NAME] = profile.name
            prefs[Keys.WEIGHT] = profile.weightKg
            prefs[Keys.WEEKLY_GOAL] = profile.weeklyGoal
            if (profile.heightCm != null) prefs[Keys.HEIGHT] = profile.heightCm else prefs.remove(Keys.HEIGHT)
            if (profile.age != null) prefs[Keys.AGE] = profile.age else prefs.remove(Keys.AGE)
            if (profile.sex != null) prefs[Keys.SEX] = profile.sex else prefs.remove(Keys.SEX)
        }
    }
}
