package com.yagmurdlr.motioniq.data

import kotlinx.coroutines.flow.Flow

class SessionRepository(private val sessionDao: SessionDao) {

    val allSessions: Flow<List<SessionEntity>> = sessionDao.getAll()

    suspend fun saveSession(session: SessionEntity) {
        sessionDao.insert(session)
    }

    suspend fun updateSession(session: SessionEntity) {
        sessionDao.update(session)
    }

    suspend fun deleteSession(session: SessionEntity) {
        sessionDao.delete(session)
    }


    fun sessionsSince(since: Long): Flow<List<SessionEntity>> {
        return sessionDao.getSince(since)
    }
}