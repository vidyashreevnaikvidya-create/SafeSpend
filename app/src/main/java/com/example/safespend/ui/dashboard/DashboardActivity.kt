package com.example.safespend.ui.dashboard

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.safespend.R
import com.example.safespend.databinding.ActivityDashboardBinding
import com.example.safespend.ui.ai.AiAssistantFragment
import com.example.safespend.ui.analytics.AnalyticsFragment
import com.example.safespend.ui.budgets.BudgetsFragment
import com.example.safespend.ui.profile.ProfileFragment

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private var currentTabId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBottomNavigation()

        if (savedInstanceState == null) {
            binding.bottomNavigation.selectedItemId = R.id.navHome
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            switchTab(item.itemId)
            true
        }
    }

    fun switchTab(tabId: Int) {
        if (currentTabId == tabId) return

        currentTabId = tabId

        val fragment: Fragment = when (tabId) {
            R.id.navHome -> DashboardHomeFragment()
            R.id.navAnalytics -> AnalyticsFragment()
            R.id.navAi -> AiAssistantFragment()
            R.id.navBudgets -> BudgetsFragment()
            R.id.navProfile -> ProfileFragment()
            else -> DashboardHomeFragment()
        }

        supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .replace(R.id.dashboardFragmentContainer, fragment)
            .commit()
    }
}