package com.example.safespend.data.repository

import com.example.safespend.data.dao.ExpenseDao
import com.example.safespend.data.model.Expense

class ExpenseRepository(private val dao: ExpenseDao) {

    val allExpenses = dao.getAllExpenses()
    val recentExpenses = dao.getRecentExpenses()
    val totalSpent = dao.getTotalSpent()

    suspend fun insert(expense: Expense) {
        dao.insert(expense)
    }

    suspend fun delete(expense: Expense) {
        dao.delete(expense)
    }
}