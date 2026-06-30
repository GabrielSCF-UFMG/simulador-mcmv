package com.example.data

import kotlinx.coroutines.flow.Flow

class SimulationRepository(private val simulationDao: SimulationDao) {
    val allSimulations: Flow<List<SavedSimulation>> = simulationDao.getAllSimulations()

    suspend fun insert(simulation: SavedSimulation): Long {
        return simulationDao.insertSimulation(simulation)
    }

    suspend fun deleteById(id: Int) {
        simulationDao.deleteSimulationById(id)
    }

    suspend fun deleteAll() {
        simulationDao.deleteAllSimulations()
    }
}
