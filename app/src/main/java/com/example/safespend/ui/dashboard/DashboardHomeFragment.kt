package com.example.safespend.ui.dashboard

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.safespend.R
import com.example.safespend.adapter.ExpenseAdapter
import com.example.safespend.data.model.Expense
import com.example.safespend.databinding.FragmentDashboardHomeBinding
import com.example.safespend.ui.expense.AddExpenseActivity
import com.example.safespend.ui.expense.ExpenseListActivity
import com.example.safespend.ui.game.SubscriptionHunterActivity
import com.example.safespend.ui.savings.SavingsActivity
import com.example.safespend.ui.settings.SettingsActivity
import com.example.safespend.ui.subscription.SubscriptionActivity
import com.example.safespend.ui.webview.PaymentWebViewActivity
import com.example.safespend.viewmodel.DashboardViewModel
import java.util.Calendar
import kotlin.math.roundToInt

class DashboardHomeFragment : Fragment() {

    private var _binding: FragmentDashboardHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DashboardViewModel by viewModels()

    private lateinit var expenseAdapter: ExpenseAdapter
    private var isPulseRunning = false
    private var latestAlerts: List<String> = emptyList()

    private val roasts = listOf(
        "You spent more on food delivery than your mobile recharge. The app is concerned.",
        "Your wallet saw another impulse purchase and quietly updated its LinkedIn.",
        "Subscriptions are doing cardio in the background. They keep running.",
        "Today’s spending mood: financially questionable, emotionally valid.",
        "Your budget is not angry. It is just disappointed."
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupGreeting()
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
        setupMicroAnimations()
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshBudget()
    }

    private fun setupGreeting() {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        binding.tvGreeting.text = when {
            hour < 12 -> "morning money check"
            hour < 17 -> "afternoon wallet audit"
            else -> "still alive, financially"
        }

        binding.tvUserName.text = "Money Ninja"
        binding.tvDaysLeft.text = "${getDaysLeftInMonth()} days"
    }

    private fun setupRecyclerView() {
        expenseAdapter = ExpenseAdapter()

        binding.rvRecentExpenses.apply {
            adapter = expenseAdapter
            layoutManager = LinearLayoutManager(requireContext())
            isNestedScrollingEnabled = false
            setHasFixedSize(false)
        }
    }

    private fun observeViewModel() {
        viewModel.totalSpent.observe(viewLifecycleOwner) { amount ->
            val safeAmount = amount ?: 0.0

            binding.tvTotalSpent.text = formatMoney(safeAmount)
            binding.tvAiInsight.text = getHeroInsight(safeAmount)
            binding.tvAiInsightSecondary.text = getRoastByAmount(safeAmount)
        }

        viewModel.todaySpent.observe(viewLifecycleOwner) { amount ->
            binding.tvTodaySpend.text = formatMoney(amount ?: 0.0)
        }

        viewModel.monthDeltaText.observe(viewLifecycleOwner) { delta ->
            binding.tvMonthDelta.text = delta.orEmpty().ifBlank { "No data yet" }
        }

        viewModel.budgetPercent.observe(viewLifecycleOwner) { percent ->
            val safePercent = (percent ?: 0).coerceIn(0, 100)

            binding.progressBudget.progress = safePercent
            binding.tvBudgetPercent.text = "$safePercent% of budget used"

            updateDangerMode(safePercent)
        }

        viewModel.subscriptionSummary.observe(viewLifecycleOwner) { summary ->
            binding.tvSubAlertDetail.text =
                summary.orEmpty().trim().ifBlank {
                    "No gremlins found yet"
                }
        }

        viewModel.savingsSummary.observe(viewLifecycleOwner) { summary ->
            val safeSummary = summary.orEmpty().trim()

            binding.tvGoalProgress.text =
                safeSummary.ifBlank {
                    "Create your first savings goal"
                }

            binding.tvMonthlySaved.text =
                if (safeSummary.isBlank()) {
                    "₹0"
                } else {
                    safeSummary.substringBefore(" saved").trim()
                }
        }

        viewModel.savingsPercent.observe(viewLifecycleOwner) { percent ->
            val safePercent = (percent ?: 0).coerceIn(0, 100)

            binding.progressGoal.progress = safePercent

            binding.tvGoalName.text =
                when {
                    safePercent >= 100 -> "Goal completed 🎉"
                    safePercent >= 70 -> "Almost there"
                    safePercent >= 30 -> "Savings growing"
                    safePercent > 0 -> "Savings started"
                    else -> "Create your first goal"
                }
        }

        viewModel.weeklyMoodTitle.observe(viewLifecycleOwner) { title ->
            binding.tvWeeklyMoodText.text = title.orEmpty().ifBlank { "Weekly vibe check" }
        }

        viewModel.weeklyMoodMessage.observe(viewLifecycleOwner) { message ->
            binding.tvWeeklyMoodSubtext.text =
                message.orEmpty().ifBlank {
                    "Add expenses to unlock your weekly spending mood."
                }
        }

        viewModel.notificationMessages.observe(viewLifecycleOwner) { messages ->
            latestAlerts = messages.orEmpty()
        }

        viewModel.notificationCount.observe(viewLifecycleOwner) { count ->
            val safeCount = (count ?: 0).coerceAtLeast(0)
            binding.tvNotifBadge.text = safeCount.toString()
            binding.tvNotifBadge.visibility = if (safeCount > 0) View.VISIBLE else View.GONE
        }

        viewModel.categoryRows.observe(viewLifecycleOwner) { rows ->
            val safeRows = rows.orEmpty()
            bindCategoryRows(safeRows)
        }

        viewModel.recentExpenses.observe(viewLifecycleOwner) { expenses ->
            val safeList = expenses.orEmpty()

            expenseAdapter.submitList(safeList.take(4))
            binding.tvHighestCategory.text = getTopCategoryLabel(safeList)
        }
    }

    private fun bindCategoryRows(rows: List<DashboardViewModel.CategorySpendRow>) {
        val first = rows.getOrNull(0)
        val second = rows.getOrNull(1)
        val third = rows.getOrNull(2)

        binding.tvCat1Emoji.text = first?.emoji ?: "💸"
        binding.tvCat1Name.text = first?.title ?: "No expenses yet"
        binding.tvCat1Amount.text = first?.amount?.let { formatMoney(it) } ?: "₹0"
        binding.progressCat1.progress = first?.progress ?: 0

        binding.tvCat2Emoji.text = second?.emoji ?: "💸"
        binding.tvCat2Name.text = second?.title ?: "Add more data"
        binding.tvCat2Amount.text = second?.amount?.let { formatMoney(it) } ?: "₹0"
        binding.progressCat2.progress = second?.progress ?: 0

        binding.tvCat3Emoji.text = third?.emoji ?: "💸"
        binding.tvCat3Name.text = third?.title ?: "More categories soon"
        binding.tvCat3Amount.text = third?.amount?.let { formatMoney(it) } ?: "₹0"
        binding.progressCat3.progress = third?.progress ?: 0
    }

    private fun setupClickListeners() {
        binding.btnAddExpenseBig.setOnClickListener {
            clickHaptic(it)
            openActivity(AddExpenseActivity::class.java)
        }

        binding.btnViewExpenses.setOnClickListener {
            clickHaptic(it)
            openActivity(ExpenseListActivity::class.java)
        }

        binding.tvSeeAll.setOnClickListener {
            clickHaptic(it)
            openActivity(ExpenseListActivity::class.java)
        }

        binding.btnAnalytics.setOnClickListener {
            clickHaptic(it)
            openBottomTab(R.id.navAnalytics)
        }

        binding.tvSeeAllCategories.setOnClickListener {
            clickHaptic(it)
            openBottomTab(R.id.navAnalytics)
        }

        binding.btnPayment.setOnClickListener {
            clickHaptic(it)
            openActivity(PaymentWebViewActivity::class.java)
        }

        binding.btnSubscriptions.setOnClickListener {
            clickHaptic(it)
            openActivity(SubscriptionActivity::class.java)
        }

        binding.cardSubAlert.setOnClickListener {
            clickHaptic(it)
            openActivity(SubscriptionActivity::class.java)
        }

        binding.cardSavingsGoal.setOnClickListener {
            clickHaptic(it)
            openActivity(SavingsActivity::class.java)
        }

        binding.ivSettings.setOnClickListener {
            clickHaptic(it)
            openActivity(SettingsActivity::class.java)
        }

        binding.btnNotifications.setOnClickListener {
            clickHaptic(it)
            showNotifications()
        }

        binding.tvRefreshRoast.setOnClickListener {
            clickHaptic(it)
            binding.tvAiInsightSecondary.text = roasts.random()
        }

        binding.tvCustomizeActions.setOnClickListener {
            clickHaptic(it)
            Toast.makeText(
                requireContext(),
                "Quick actions are already tuned for demo mode ✨",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnSplitBill.setOnClickListener {
            clickHaptic(it)
            openActivity(SubscriptionHunterActivity::class.java)
        }
    }

    private fun showNotifications() {
        val alerts =
            if (latestAlerts.isEmpty()) {
                arrayOf("No urgent alerts. Your wallet is breathing.")
            } else {
                latestAlerts.toTypedArray()
            }

        AlertDialog.Builder(requireContext())
            .setTitle("Smart money alerts")
            .setItems(alerts, null)
            .setPositiveButton("Got it", null)
            .show()
    }

    private fun updateDangerMode(percent: Int) {
        binding.tvDangerMode.text = when {
            percent >= 90 -> "✦ DANGER"
            percent >= 70 -> "✦ CAREFUL"
            else -> "✦ SAFE"
        }
    }

    private fun getHeroInsight(amount: Double): String {
        return when {
            amount <= 0.0 -> "No expenses yet. Either you are disciplined or the app just met you."
            amount < 5000.0 -> "You survived this month. Gold star for effort."
            amount < 15000.0 -> "Snacks and subscriptions are forming a tiny rebellion."
            else -> "Danger mode is warming up. Your wallet is filing a complaint."
        }
    }

    private fun getRoastByAmount(amount: Double): String {
        return when {
            amount <= 0.0 -> "No spending data yet. The app cannot roast a ghost."
            amount < 5000.0 -> "Your money pattern looks calm today. Suspicious, but calm."
            amount < 15000.0 -> "You spent enough to make your wallet request emotional support."
            else -> "You are not spending. You are speed-running bankruptcy with aesthetics."
        }
    }

    private fun getTopCategoryLabel(expenses: List<Expense>): String {
        if (expenses.isEmpty()) {
            return "No category yet"
        }

        val topCategory = expenses
            .groupBy { it.category.trim() }
            .maxByOrNull { entry ->
                entry.value.sumOf { it.amount }
            }
            ?.key
            .orEmpty()

        return when {
            topCategory.contains("Food", true) -> "🍕 Food"
            topCategory.contains("Transport", true) -> "🚌 Transport"
            topCategory.contains("Shopping", true) -> "🛍️ Shopping"
            topCategory.contains("Bill", true) -> "💡 Bills"
            topCategory.contains("Health", true) -> "💊 Health"
            topCategory.contains("Education", true) -> "📚 Education"
            topCategory.contains("Entertainment", true) -> "🎬 Entertainment"
            topCategory.isNotBlank() -> topCategory
            else -> "No category yet"
        }
    }

    private fun getDaysLeftInMonth(): Int {
        val calendar = Calendar.getInstance()
        val today = calendar.get(Calendar.DAY_OF_MONTH)
        val maxDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

        return (maxDay - today).coerceAtLeast(0)
    }

    private fun setupMicroAnimations() {
        animateCard(binding.cardMainBalance, 0)
        animateCard(binding.cardStatToday, 90)
        animateCard(binding.cardStatSavings, 140)

        isPulseRunning = true
        startPulseAnimation()
    }

    private fun animateCard(view: View, delay: Long) {
        view.alpha = 0f
        view.translationY = 42f

        view.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(delay)
            .setDuration(460)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    private fun startPulseAnimation() {
        val currentBinding = _binding ?: return

        if (!isPulseRunning) return

        currentBinding.viewPulseDot.animate()
            .alpha(0.35f)
            .scaleX(0.85f)
            .scaleY(0.85f)
            .setDuration(650)
            .withEndAction {
                val nextBinding = _binding ?: return@withEndAction

                if (!isPulseRunning) return@withEndAction

                nextBinding.viewPulseDot.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(650)
                    .withEndAction {
                        if (_binding != null && isPulseRunning) {
                            startPulseAnimation()
                        }
                    }
                    .start()
            }
            .start()
    }

    private fun clickHaptic(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
    }

    private fun openBottomTab(tabId: Int) {
        val dashboardActivity = activity as? DashboardActivity
        dashboardActivity?.switchTab(tabId)
    }

    private fun openActivity(activityClass: Class<*>) {
        startActivity(Intent(requireContext(), activityClass))
    }

    private fun formatMoney(amount: Double): String {
        return "₹${"%,d".format(amount.roundToInt())}"
    }

    override fun onDestroyView() {
        isPulseRunning = false

        _binding?.viewPulseDot?.animate()?.cancel()
        _binding?.cardMainBalance?.animate()?.cancel()
        _binding?.cardStatToday?.animate()?.cancel()
        _binding?.cardStatSavings?.animate()?.cancel()

        super.onDestroyView()
        _binding = null
    }
}