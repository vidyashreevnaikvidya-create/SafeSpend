package com.example.safespend.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.safespend.data.model.SavingsGoal

@Dao
interface SavingsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(goal: SavingsGoal)

    @Update
    suspend fun update(goal: SavingsGoal)

    @Delete
    suspend fun delete(goal: SavingsGoal)

    @Query("SELECT * FROM savings_goals ORDER BY createdAt DESC")
    fun getAllGoals(): LiveData<List<SavingsGoal>>

    @Query("SELECT COALESCE(SUM(savedAmount), 0) FROM savings_goals")
    fun getTotalSaved(): LiveData<Double>

    @Query("SELECT COALESCE(SUM(targetAmount), 0) FROM savings_goals")
    fun getTotalTarget(): LiveData<Double>
}