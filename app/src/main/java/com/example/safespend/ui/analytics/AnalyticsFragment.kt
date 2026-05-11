package com.example.safespend.ui.analytics

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.safespend.R
import com.example.safespend.data.model.Expense
import com.example.safespend.databinding.FragmentAnalyticsBinding
import com.example.safespend.ui.dashboard.DashboardActivity
import com.example.safespend.viewmodel.ExpenseViewModel
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

class AnalyticsFragment : Fragment(R.layout.fragment_analytics) {

    private var _binding: FragmentAnalyticsBinding? = null
    private val binding get() = _binding!!

    private val expenseViewModel: ExpenseViewModel by viewModels()
    private val moneyFormatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentAnalyticsBinding.bind(view)

        setupClicks()
        setupPieChart()
        setupBarChart()

        expenseViewModel.allExpenses.observe(viewLifecycleOwner) { expenses ->
            renderAnalytics(expenses.orEmpty())
        }
    }

    private fun setupClicks() {
        binding.btnAnalyticsBack.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            (requireActivity() as? DashboardActivity)?.switchTab(R.id.navHome)
        }
    }

    private fun renderAnalytics(expenses: List<Expense>) {
        val thisMonthExpenses = expenses.filter { isCurrentMonth(it.date) }
        val lastMonthExpenses = expenses.filter { isLastMonth(it.date) }

        val thisMonthTotal = thisMonthExpenses.sumOf { it.amount }
        val lastMonthTotal = lastMonthExpenses.sumOf { it.amount }
        val allTimeTotal = expenses.sumOf { it.amount }

        val topCategory = thisMonthExpenses
            .groupBy { it.category.trim().ifBlank { "Others" } }
            .mapValues { item -> item.value.sumOf { it.amount } }
            .maxByOrNull { it.value }

        val largestExpense = thisMonthExpenses.maxByOrNull { it.amount }

        binding.tvAnalyticsMonth.text =
            SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(System.currentTimeMillis())

        binding.tvAnalyticsTotal.text = formatMoney(thisMonthTotal)
        binding.tvTransactionCount.text = thisMonthExpenses.size.toString()
        binding.tvDailyAverage.text = formatMoney(thisMonthTotal / currentDayOfMonth())
        binding.tvAllTimeSpent.text = formatMoney(allTimeTotal)

        binding.tvTopCategory.text =
            topCategory?.let {
                "${categoryEmoji(it.key)} ${it.key} · ${formatMoney(it.value)}"
            } ?: "No category yet"

        binding.tvLargestExpense.text =
            largestExpense?.let {
                "${it.title.ifBlank { "Untitled expense" }} · ${formatMoney(it.amount)}"
            } ?: "No large expense yet"

        binding.tvLastMonthCompare.text =
            buildMonthComparison(thisMonthTotal, lastMonthTotal)

        renderInsight(
            thisMonthTotal = thisMonthTotal,
            lastMonthTotal = lastMonthTotal,
            topCategory = topCategory?.key,
            count = thisMonthExpenses.size
        )

        renderPieChart(thisMonthExpenses)
        renderBarChart(thisMonthExpenses)

        val hasData = thisMonthExpenses.isNotEmpty()

        binding.tvEmptyAnalytics.visibility = if (hasData) View.GONE else View.VISIBLE
        binding.pieCategoryChart.visibility = if (hasData) View.VISIBLE else View.GONE
        binding.barWeeklyChart.visibility = if (hasData) View.VISIBLE else View.GONE
    }

    private fun buildMonthComparison(thisMonthTotal: Double, lastMonthTotal: Double): String {
        val difference = thisMonthTotal - lastMonthTotal

        return when {
            thisMonthTotal == 0.0 && lastMonthTotal == 0.0 ->
                "No spending yet"

            lastMonthTotal == 0.0 ->
                "First month of tracked spending"

            difference > 0 ->
                "${formatMoney(abs(difference))} more than last month"

            difference < 0 ->
                "${formatMoney(abs(difference))} less than last month"

            else ->
                "Same as last month"
        }
    }

    private fun renderInsight(
        thisMonthTotal: Double,
        lastMonthTotal: Double,
        topCategory: String?,
        count: Int
    ) {
        when {
            count == 0 -> {
                binding.tvInsightTitle.text = "Clean slate"
                binding.tvInsightBody.text =
                    "No expenses this month yet. Add a few transactions and SafeSpend will reveal your real spending patterns."
            }

            lastMonthTotal > 0 && thisMonthTotal > lastMonthTotal -> {
                binding.tvInsightTitle.text = "Spending is rising"
                binding.tvInsightBody.text =
                    "You have spent ${formatMoney(thisMonthTotal - lastMonthTotal)} more than last month. ${topCategory ?: "Your top category"} needs attention."
            }

            lastMonthTotal > 0 && thisMonthTotal < lastMonthTotal -> {
                binding.tvInsightTitle.text = "Better than last month"
                binding.tvInsightBody.text =
                    "You are ${formatMoney(lastMonthTotal - thisMonthTotal)} below last month. Keep this pace and avoid impulse spending."
            }

            thisMonthTotal > 0 && topCategory != null -> {
                binding.tvInsightTitle.text = "Main money leak"
                binding.tvInsightBody.text =
                    "Most of your money is going toward $topCategory. Review it before the month ends."
            }

            else -> {
                binding.tvInsightTitle.text = "Spending detected"
                binding.tvInsightBody.text =
                    "SafeSpend is collecting patterns. Add more transactions for better insights."
            }
        }
    }

    private fun setupPieChart() {
        binding.pieCategoryChart.description.isEnabled = false
        binding.pieCategoryChart.setUsePercentValues(false)
        binding.pieCategoryChart.setDrawEntryLabels(false)
        binding.pieCategoryChart.setHoleColor(Color.TRANSPARENT)
        binding.pieCategoryChart.holeRadius = 58f
        binding.pieCategoryChart.transparentCircleRadius = 63f
        binding.pieCategoryChart.setCenterTextColor(Color.parseColor("#2B2118"))
        binding.pieCategoryChart.setCenterTextSize(13f)
        binding.pieCategoryChart.setCenterTextTypeface(Typeface.DEFAULT_BOLD)
        binding.pieCategoryChart.isRotationEnabled = true
        binding.pieCategoryChart.setNoDataText("Add expenses to unlock category analytics")
        binding.pieCategoryChart.setNoDataTextColor(Color.parseColor("#8B7355"))

        binding.pieCategoryChart.legend.isEnabled = true
        binding.pieCategoryChart.legend.orientation = Legend.LegendOrientation.VERTICAL
        binding.pieCategoryChart.legend.verticalAlignment = Legend.LegendVerticalAlignment.CENTER
        binding.pieCategoryChart.legend.horizontalAlignment = Legend.LegendHorizontalAlignment.RIGHT
        binding.pieCategoryChart.legend.textSize = 11f
        binding.pieCategoryChart.legend.textColor = Color.parseColor("#7A5C3C")
    }

    private fun setupBarChart() {
        binding.barWeeklyChart.description.isEnabled = false
        binding.barWeeklyChart.legend.isEnabled = false
        binding.barWeeklyChart.axisRight.isEnabled = false
        binding.barWeeklyChart.axisLeft.axisMinimum = 0f
        binding.barWeeklyChart.axisLeft.textColor = Color.parseColor("#9B7A5C")
        binding.barWeeklyChart.axisLeft.gridColor = Color.parseColor("#22A9876B")

        binding.barWeeklyChart.xAxis.position = XAxis.XAxisPosition.BOTTOM
        binding.barWeeklyChart.xAxis.textColor = Color.parseColor("#9B7A5C")
        binding.barWeeklyChart.xAxis.gridColor = Color.TRANSPARENT
        binding.barWeeklyChart.xAxis.setDrawGridLines(false)
        binding.barWeeklyChart.xAxis.granularity = 1f
        binding.barWeeklyChart.xAxis.labelCount = 7

        binding.barWeeklyChart.setNoDataText("Add expenses to unlock weekly analytics")
        binding.barWeeklyChart.setNoDataTextColor(Color.parseColor("#8B7355"))
        binding.barWeeklyChart.setDrawGridBackground(false)
        binding.barWeeklyChart.setScaleEnabled(false)
        binding.barWeeklyChart.setPinchZoom(false)
    }

    private fun renderPieChart(expenses: List<Expense>) {
        val categoryTotals = expenses
            .groupBy { it.category.trim().ifBlank { "Others" } }
            .mapValues { item -> item.value.sumOf { it.amount } }
            .toList()
            .sortedByDescending { it.second }

        val entries = categoryTotals.map {
            PieEntry(it.second.toFloat(), "${categoryEmoji(it.first)} ${it.first}")
        }

        if (entries.isEmpty()) {
            binding.pieCategoryChart.clear()
            return
        }

        val dataSet = PieDataSet(entries, "")
        dataSet.colors = listOf(
            Color.parseColor("#8B1E2D"),
            Color.parseColor("#C8922A"),
            Color.parseColor("#D8A44A"),
            Color.parseColor("#B83246"),
            Color.parseColor("#7A5C3C"),
            Color.parseColor("#F3D29A")
        )
        dataSet.sliceSpace = 3f
        dataSet.valueTextColor = Color.WHITE
        dataSet.valueTextSize = 11f
        dataSet.valueTypeface = Typeface.DEFAULT_BOLD

        binding.pieCategoryChart.data = PieData(dataSet)
        binding.pieCategoryChart.centerText = "Categories"
        binding.pieCategoryChart.animateY(900, Easing.EaseInOutQuad)
        binding.pieCategoryChart.invalidate()
    }

    private fun renderBarChart(expenses: List<Expense>) {
        val sevenDays = lastSevenDays()

        val entries = sevenDays.mapIndexed { index, day ->
            val total = expenses
                .filter { isSameDay(it.date, day) }
                .sumOf { it.amount }

            BarEntry(index.toFloat(), total.toFloat())
        }

        if (entries.all { it.y == 0f }) {
            binding.barWeeklyChart.clear()
            return
        }

        val dataSet = BarDataSet(entries, "")
        dataSet.color = Color.parseColor("#8B1E2D")
        dataSet.valueTextColor = Color.parseColor("#7A5C3C")
        dataSet.valueTextSize = 10f
        dataSet.valueTypeface = Typeface.DEFAULT_BOLD

        val barData = BarData(dataSet)
        barData.barWidth = 0.48f

        binding.barWeeklyChart.data = barData
        binding.barWeeklyChart.animateY(800)
        binding.barWeeklyChart.invalidate()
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

    private fun isSameDay(time: Long, dayStart: Long): Boolean {
        val first = Calendar.getInstance()
        val second = Calendar.getInstance()

        first.timeInMillis = time
        second.timeInMillis = dayStart

        return first.get(Calendar.YEAR) == second.get(Calendar.YEAR) &&
                first.get(Calendar.DAY_OF_YEAR) == second.get(Calendar.DAY_OF_YEAR)
    }

    private fun lastSevenDays(): List<Long> {
        val result = mutableListOf<Long>()
        val calendar = Calendar.getInstance()

        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        for (i in 6 downTo 0) {
            val day = calendar.clone() as Calendar
            day.add(Calendar.DAY_OF_YEAR, -i)
            result.add(day.timeInMillis)
        }

        return result
    }

    private fun currentDayOfMonth(): Int {
        return Calendar.getInstance().get(Calendar.DAY_OF_MONTH).coerceAtLeast(1)
    }

    private fun formatMoney(amount: Double): String {
        return moneyFormatter.format(amount).replace(".00", "")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}