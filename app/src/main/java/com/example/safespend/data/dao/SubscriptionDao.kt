package com.example.safespend.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.safespend.data.model.Subscription

@Dao
interface SubscriptionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(subscription: Subscription)

    @Delete
    suspend fun delete(subscription: Subscription)

    @Update
    suspend fun update(subscription: Subscription)

    @Query("SELECT * FROM subscriptions ORDER BY name ASC")
    fun getAll(): LiveData<List<Subscription>>

    @Query("SELECT COUNT(*) FROM subscriptions")
    fun getCount(): LiveData<Int>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM subscriptions WHERE billingCycle = 'Monthly'")
    fun getTotalMonthlyCost(): LiveData<Double>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM subscriptions WHERE billingCycle = 'Yearly'")
    fun getTotalYearlyCost(): LiveData<Double>

    @Query("""
        SELECT COALESCE(
            SUM(
                CASE 
                    WHEN billingCycle = 'Monthly' THEN amount
                    WHEN billingCycle = 'Yearly' THEN amount / 12.0
                    ELSE 0
                END
            ), 
            0
        ) 
        FROM subscriptions
    """)
    fun getMonthlyEquivalentCost(): LiveData<Double>
}