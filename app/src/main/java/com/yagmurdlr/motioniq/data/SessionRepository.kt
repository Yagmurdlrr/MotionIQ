package com.yagmurdlr.motioniq.data

import kotlinx.coroutines.flow.Flow

class SessionRepository(private val sessionDao: SessionDao) {

    val allSessions: Flow<List<SessionEntity>> = sessionDao.getAll()

    suspend fun saveSession(session: SessionEntity) {
        sessionDao.insert(session)
    }
}