package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SimulationDao {
    @Query("SELECT * FROM saved_simulations ORDER BY timestamp DESC")
    fun getAllSimulations(): Flow<List<SavedSimulation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSimulation(simulation: SavedSimulation): Long

    @Query("DELETE FROM saved_simulations WHERE id = :id")
    suspend fun deleteSimulationById(id: Int)

    @Query("DELETE FROM saved_simulations")
    suspend fun deleteAllSimulations()
}
