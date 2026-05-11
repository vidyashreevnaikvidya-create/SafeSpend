package com.example.safespend.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.safespend.data.local.AppDatabase
import com.example.safespend.data.model.SavingsGoal
import com.example.safespend.data.repository.SavingsRepository
import kotlinx.coroutines.launch

class SavingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SavingsRepository

    val allGoals: LiveData<List<SavingsGoal>>
    val totalSaved: LiveData<Double>
    val totalTarget: LiveData<Double>

    init {
        val dao = AppDatabase.getDatabase(application).savingsDao()
        repository = SavingsRepository(dao)

        allGoals = repository.allGoals
        totalSaved = repository.totalSaved
        totalTarget = repository.totalTarget
    }

    fun addGoal(goal: SavingsGoal) {
        viewModelScope.launch {
            repository.insert(goal)
        }
    }

    fun updateGoal(goal: SavingsGoal) {
        viewModelScope.launch {
            repository.update(goal)
        }
    }

    fun deleteGoal(goal: SavingsGoal) {
        viewModelScope.launch {
            repository.delete(goal)
        }
    }
}