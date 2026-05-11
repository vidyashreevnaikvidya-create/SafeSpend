package com.example.safespend.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.safespend.data.model.Expense

@Dao
interface ExpenseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: Expense)

    @Update
    suspend fun update(expense: Expense)

    @Delete
    suspend fun delete(expense: Expense)

    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun getAllExpenses(): LiveData<List<Expense>>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM expenses")
    fun getTotalSpent(): LiveData<Double>

    @Query("SELECT * FROM expenses ORDER BY date DESC LIMIT 5")
    fun getRecentExpenses(): LiveData<List<Expense>>
}