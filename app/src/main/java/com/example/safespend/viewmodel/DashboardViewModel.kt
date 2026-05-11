package com.example.safespend.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import com.example.safespend.data.local.AppDatabase
import com.example.safespend.data.model.Expense
import com.example.safespend.data.repository.ExpenseRepository
import com.example.safespend.data.repository.SavingsRepository
import com.example.safespend.data.repository.SubscriptionRepository
import com.example.safespend.utils.PreferenceHelper
import java.util.Calendar
import kotlin.math.abs

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val expenseRepository: ExpenseRepository
    private val subscriptionRepository: SubscriptionRepository
    private val savingsRepository: SavingsRepository

    val totalSpent = MediatorLiveData<Double>()
    val recentExpenses: LiveData<List<Expense>>

    val budgetPercent = MutableLiveData<Int>()
    val budgetAmount = MutableLiveData<Double>()
    val remainingBudget = MutableLiveData<Double>()

    val subscriptionSummary = MediatorLiveData<String>()
    val savingsSummary = MediatorLiveData<String>()
    val savingsPercent = MutableLiveData<Int>()

    val todaySpent = MutableLiveData<Double>()
    val monthDeltaText = MutableLiveData<String>()
    val topCategoryLabel = MutableLiveData<String>()
    val weeklyMoodTitle = MutableLiveData<String>()
    val weeklyMoodMessage = MutableLiveData<String>()
    val notificationCount = MutableLiveData<Int>()
    val notificationMessages = MutableLiveData<List<String>>()
    val categoryRows = MutableLiveData<List<CategorySpendRow>>()

    private var allExpensesCache: List<Expense> = emptyList()

    private var expenseTotal = 0.0
    private var subscriptionMonthlyEquivalent = 0.0

    private var subscriptionCount = 0
    private var monthlySubscriptionCost = 0.0
    private var yearlySubscriptionCost = 0.0

    private var totalSaved = 0.0
    private var totalSavingsTarget = 0.0

    private var monthlyBudget = PreferenceHelper.getMonthlyBudget(application)

    init {
        val database = AppDatabase.getDatabase(application)

        expenseRepository = ExpenseRepository(database.expenseDao())
        subscriptionRepository = SubscriptionRepository(database.subscriptionDao())
        savingsRepository = SavingsRepository(database.savingsDao())

        recentExpenses = expenseRepository.recentExpenses
        budgetAmount.value = monthlyBudget

        totalSpent.addSource(expenseRepository.totalSpent) { amount ->
            expenseTotal = amount ?: 0.0
            updateTotalSpent()
        }

        totalSpent.addSource(subscriptionRepository.monthlyEquivalentCost) { amount ->
            subscriptionMonthlyEquivalent = amount ?: 0.0
            updateTotalSpent()
        }

        totalSpent.addSource(expenseRepository.allExpenses) { expenses ->
            allExpensesCache = expenses.orEmpty()
            updateDashboardAnalytics()
        }

        subscriptionSummary.addSource(subscriptionRepository.count) { count ->
            subscriptionCount = count ?: 0
            updateSubscriptionSummary()
            updateNotifications()
        }

        subscriptionSummary.addSource(subscriptionRepository.totalMonthlyCost) { amount ->
            monthlySubscriptionCost = amount ?: 0.0
            updateSubscriptionSummary()
            updateNotifications()
        }

        subscriptionSummary.addSource(subscriptionRepository.totalYearlyCost) { amount ->
            yearlySubscriptionCost = amount ?: 0.0
            updateSubscriptionSummary()
            updateNotifications()
        }

        savingsSummary.addSource(savingsRepository.totalSaved) { saved ->
            totalSaved = saved ?: 0.0
            updateSavingsSummary()
            updateNotifications()
        }

        savingsSummary.addSource(savingsRepository.totalTarget) { target ->
            totalSavingsTarget = target ?: 0.0
            updateSavingsSummary()
            updateNotifications()
        }
    }

    fun refreshBudget() {
        monthlyBudget = PreferenceHelper.getMonthlyBudget(getApplication())
        budgetAmount.value = monthlyBudget
        updateTotalSpent()
        updateDashboardAnalytics()
        updateNotifications()
    }

    private fun updateTotalSpent() {
        val total = expenseTotal + subscriptionMonthlyEquivalent
        val remaining = monthlyBudget - total

        totalSpent.value = total
        remainingBudget.value = remaining.coerceAtLeast(0.0)

        val percent = if (monthlyBudget <= 0.0) {
            0
        } else {
            ((total / monthlyBudget) * 100).toInt().coerceIn(0, 100)
        }

        budgetPercent.value = percent
        updateNotifications()
    }

    private fun updateSubscriptionSummary() {
        val monthlyBurn = monthlySubscriptionCost + (yearlySubscriptionCost / 12.0)

        subscriptionSummary.value =
            if (subscriptionCount == 0) {
                "Track your subscriptions"
            } else {
                "$subscriptionCount active · ₹${"%,.0f".format(monthlyBurn)}/mo"
            }
    }

    private fun updateSavingsSummary() {
        val percent = if (totalSavingsTarget <= 0.0) {
            0
        } else {
            ((totalSaved / totalSavingsTarget) * 100).toInt().coerceIn(0, 100)
        }

        savingsPercent.value = percent

        savingsSummary.value =
            if (totalSavingsTarget <= 0.0) {
                "Create your first savings goal"
            } else {
                "₹${"%,.0f".format(totalSaved)} saved · $percent% complete"
            }
    }

    private fun updateDashboardAnalytics() {
        val todayTotal = allExpensesCache
            .filter { isToday(it.date) }
            .sumOf { it.amount }

        todaySpent.value = todayTotal

        val thisMonthTotal = allExpensesCache
            .filter { isCurrentMonth(it.date) }
            .sumOf { it.amount }

        val lastMonthTotal = allExpensesCache
            .filter { isLastMonth(it.date) }
            .sumOf { it.amount }

        monthDeltaText.value = when {
            thisMonthTotal == 0.0 && lastMonthTotal == 0.0 -> "No data yet"
            lastMonthTotal == 0.0 -> "New month data"
            thisMonthTotal > lastMonthTotal -> "↑ ₹${"%,.0f".format(abs(thisMonthTotal - lastMonthTotal))} more"
            thisMonthTotal < lastMonthTotal -> "↓ ₹${"%,.0f".format(abs(thisMonthTotal - lastMonthTotal))} less"
            else -> "Same as last month"
        }

        val categoryTotals = allExpensesCache
            .filter { isCurrentMonth(it.date) }
            .groupBy { it.category.trim().ifBlank { "Others" } }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
            .toList()
            .sortedByDescending { it.second }

        topCategoryLabel.value =
            categoryTotals.firstOrNull()?.let { "${categoryEmoji(it.first)} ${it.first}" }
                ?: "No category yet"

        val highest = categoryTotals.firstOrNull()?.second ?: 0.0

        categoryRows.value = categoryTotals.take(3).map { item ->
            val progress = if (highest <= 0.0) 0 else ((item.second / highest) * 100).toInt()
            CategorySpendRow(
                emoji = categoryEmoji(item.first),
                title = item.first,
                amount = item.second,
                progress = progress.coerceIn(0, 100)
            )
        }

        val weekTotal = allExpensesCache
            .filter { isCurrentWeek(it.date) }
            .sumOf { it.amount }

        val budgetUsed = budgetPercent.value ?: 0

        when {
            weekTotal <= 0.0 -> {
                weeklyMoodTitle.value = "Quiet wallet week"
                weeklyMoodMessage.value = "No weekly chaos detected. Either you are disciplined or expenses are waiting to attack."
            }

            budgetUsed >= 90 -> {
                weeklyMoodTitle.value = "Financial thriller"
                weeklyMoodMessage.value = "This week is giving budget emergency energy. Pause optional spending before your wallet starts a protest."
            }

            budgetUsed >= 70 -> {
                weeklyMoodTitle.value = "Reckless but charming"
                weeklyMoodMessage.value = "You are still in control, but this week’s spending is getting confident."
            }

            budgetUsed >= 40 -> {
                weeklyMoodTitle.value = "Medium chaos"
                weeklyMoodMessage.value = "A normal spending week. Not perfect, not scary, just financially dramatic."
            }

            else -> {
                weeklyMoodTitle.value = "Calm and classy"
                weeklyMoodMessage.value = "Your weekly spend looks controlled. Suspicious, but we accept it."
            }
        }

        updateNotifications()
    }

    private fun updateNotifications() {
        val alerts = mutableListOf<String>()

        val percent = budgetPercent.value ?: 0
        val monthlyBurn = monthlySubscriptionCost + (yearlySubscriptionCost / 12.0)
        val savingsProgress = savingsPercent.value ?: 0
        val today = todaySpent.value ?: 0.0

        if (percent >= 90) {
            alerts.add("Budget danger: $percent% used this month.")
        } else if (percent >= 70) {
            alerts.add("Careful: $percent% of your budget is already used.")
        }

        if (monthlyBurn > 0) {
            alerts.add("Subscriptions are costing ₹${"%,.0f".format(monthlyBurn)}/mo.")
        }

        if (today > 0) {
            alerts.add("Today’s spend is ₹${"%,.0f".format(today)}.")
        }

        if (totalSavingsTarget > 0 && savingsProgress < 50) {
            alerts.add("Savings goal is $savingsProgress% complete. Keep going.")
        }

        if (alerts.isEmpty()) {
            alerts.add("No urgent alerts. Your wallet is breathing.")
        }

        notificationMessages.value = alerts
        notificationCount.value = alerts.size
    }

    private fun categoryEmoji(category: String): String {
        return when {
            category.contains("Food", true) -> "🍕"
            category.contains("Transport", true) -> "🚌"
            category.contains("Shopping", true) -> "🛍️"
            category.contains("Bill", true) -> "💡"
            category.contains("Health", true) -> "💊"
            category.contains("Education", true) -> "📚"
            category.contains("Entertainment", true) -> "🎬"
            else -> "💸"
        }
    }

    private fun isToday(time: Long): Boolean {
        val now = Calendar.getInstance()
        val date = Calendar.getInstance()
        date.timeInMillis = time

        return now.get(Calendar.YEAR) == date.get(Calendar.YEAR) &&
                now.get(Calendar.DAY_OF_YEAR) == date.get(Calendar.DAY_OF_YEAR)
    }

    private fun isCurrentMonth(time: Long): Boolean {
        val now = Calendar.getInstance()
        val date = Calendar.getInstance()
        date.timeInMillis = time

        return now.get(Calendar.YEAR) == date.get(Calendar.YEAR) &&
                now.get(Calendar.MONTH) == date.get(Calendar.MONTH)
    }

    private fun isLastMonth(time: Long): Boolean {
        val now = Calendar.getInstance()
        val date = Calendar.getInstance()
        date.timeInMillis = time

        now.add(Calendar.MONTH, -1)

        return now.get(Calendar.YEAR) == date.get(Calendar.YEAR) &&
                now.get(Calendar.MONTH) == date.get(Calendar.MONTH)
    }

    private fun isCurrentWeek(time: Long): Boolean {
        val now = Calendar.getInstance()
        val date = Calendar.getInstance()
        date.timeInMillis = time

        return now.get(Calendar.YEAR) == date.get(Calendar.YEAR) &&
                now.get(Calendar.WEEK_OF_YEAR) == date.get(Calendar.WEEK_OF_YEAR)
    }

    data class CategorySpendRow(
        val emoji: String,
        val title: String,
        val amount: Double,
        val progress: Int
    )
}