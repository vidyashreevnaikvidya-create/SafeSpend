package com.example.safespend.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.safespend.data.local.AppDatabase
import com.example.safespend.data.model.Subscription
import com.example.safespend.data.repository.SubscriptionRepository
import kotlinx.coroutines.launch

class SubscriptionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SubscriptionRepository

    val allSubscriptions: LiveData<List<Subscription>>
    val totalMonthlyCost: LiveData<Double>
    val totalYearlyCost: LiveData<Double>
    val count: LiveData<Int>

    init {
        val dao = AppDatabase.getDatabase(application).subscriptionDao()
        repository = SubscriptionRepository(dao)

        allSubscriptions = repository.allSubscriptions
        totalMonthlyCost = repository.totalMonthlyCost
        totalYearlyCost = repository.totalYearlyCost
        count = repository.count
    }

    fun insert(subscription: Subscription) = viewModelScope.launch {
        repository.insert(subscription)
    }

    fun delete(subscription: Subscription) = viewModelScope.launch {
        repository.delete(subscription)
    }

    fun update(subscription: Subscription) = viewModelScope.launch {
        repository.update(subscription)
    }
}