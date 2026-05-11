package com.example.safespend.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.safespend.data.local.AppDatabase
import com.example.safespend.data.model.Expense
import com.example.safespend.data.repository.ExpenseRepository
import kotlinx.coroutines.launch

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ExpenseRepository

    val allExpenses: LiveData<List<Expense>>
    val recentExpenses: LiveData<List<Expense>>
    val totalSpent: LiveData<Double>

    init {
        val dao = AppDatabase.getDatabase(application).expenseDao()
        repository = ExpenseRepository(dao)

        allExpenses = repository.allExpenses
        recentExpenses = repository.recentExpenses
        totalSpent = repository.totalSpent
    }

    fun addExpense(expense: Expense) {
        viewModelScope.launch {
            repository.insert(expense)
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            repository.delete(expense)
        }
    }
}