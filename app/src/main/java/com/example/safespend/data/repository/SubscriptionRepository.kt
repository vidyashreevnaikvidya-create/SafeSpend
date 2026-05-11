package com.example.safespend.data.repository

import androidx.lifecycle.LiveData
import com.example.safespend.data.dao.SubscriptionDao
import com.example.safespend.data.model.Subscription

class SubscriptionRepository(
    private val subscriptionDao: SubscriptionDao
) {

    val allSubscriptions: LiveData<List<Subscription>> =
        subscriptionDao.getAll()

    val totalMonthlyCost: LiveData<Double> =
        subscriptionDao.getTotalMonthlyCost()

    val totalYearlyCost: LiveData<Double> =
        subscriptionDao.getTotalYearlyCost()

    val monthlyEquivalentCost: LiveData<Double> =
        subscriptionDao.getMonthlyEquivalentCost()

    val count: LiveData<Int> =
        subscriptionDao.getCount()

    suspend fun insert(subscription: Subscription) {
        subscriptionDao.insert(subscription)
    }

    suspend fun delete(subscription: Subscription) {
        subscriptionDao.delete(subscription)
    }

    suspend fun update(subscription: Subscription) {
        subscriptionDao.update(subscription)
    }
}