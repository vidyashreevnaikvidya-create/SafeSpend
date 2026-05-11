package com.example.safespend.data.repository

import androidx.lifecycle.LiveData
import com.example.safespend.data.dao.SavingsDao
import com.example.safespend.data.model.SavingsGoal

class SavingsRepository(private val dao: SavingsDao) {

    val allGoals: LiveData<List<SavingsGoal>> = dao.getAllGoals()
    val totalSaved: LiveData<Double> = dao.getTotalSaved()
    val totalTarget: LiveData<Double> = dao.getTotalTarget()

    suspend fun insert(goal: SavingsGoal) {
        dao.insert(goal)
    }

    suspend fun update(goal: SavingsGoal) {
        dao.update(goal)
    }

    suspend fun delete(goal: SavingsGoal) {
        dao.delete(goal)
    }
}