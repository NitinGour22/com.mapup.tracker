package com.mapup.tracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackingDao {

    @Insert
    suspend fun insertSession(session: SessionEntity): Long

    @Insert
    suspend fun insertLocation(point: LocationPointEntity)

    @Query("SELECT * FROM sessions ORDER BY startTime DESC")
    fun getSessions(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM location_points WHERE sessionId = :sessionId")
    suspend fun getLocations(sessionId: Long): List<LocationPointEntity>

    @Query("UPDATE sessions SET endTime = :endTime WHERE id = :sessionId")
    suspend fun endSession(sessionId: Long, endTime: Long)

    // ✅ ADD THIS (YOUR ERROR FIX)
    @Query("SELECT * FROM sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getSessionById(sessionId: Long): SessionEntity?

    @Query("SELECT * FROM location_points WHERE sessionId = :sessionId ORDER BY time ASC")
    suspend fun getLocationsOnce(sessionId: Long): List<LocationPointEntity>

    @Query("UPDATE sessions SET distance = :distance WHERE id = :sessionId")
    suspend fun updateSessionDistance(sessionId: Long, distance: Double)

    @Query("""
        SELECT * FROM location_points
        WHERE sessionId = :sessionId
        ORDER BY time ASC
    """)
    suspend fun getLocationsOrdered(sessionId: Long): List<LocationPointEntity>
}

