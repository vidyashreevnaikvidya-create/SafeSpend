package com.example.safespend.ui.budgets

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.safespend.R
import com.example.safespend.databinding.FragmentBudgetsBinding
import com.example.safespend.utils.PreferenceHelper
import com.example.safespend.viewmodel.ExpenseViewModel
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

class BudgetsFragment : Fragment(R.layout.fragment_budgets) {

    private var _binding: FragmentBudgetsBinding? = null
    private val binding get() = _binding!!

    private val expenseViewModel: ExpenseViewModel by viewModels()
    private val moneyFormatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    private var monthlyBudget = 0.0
    private var totalSpent = 0.0

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentBudgetsBinding.bind(view)

        monthlyBudget = PreferenceHelper.getMonthlyBudget(requireContext())

        setupClicks()
        observeExpenses()
        renderBudget()
    }

    private fun setupClicks() {
        binding.btnEditBudget.setOnClickListener {
            showEditBudgetDialog()
        }
    }

    private fun observeExpenses() {
        expenseViewModel.totalSpent.observe(viewLifecycleOwner) { spent ->
            totalSpent = spent ?: 0.0
            renderBudget()
        }
    }

    private fun renderBudget() {
        val remaining = monthlyBudget - totalSpent
        val usedPercent = if (monthlyBudget <= 0.0) {
            0
        } else {
            ((totalSpent / monthlyBudget) * 100).roundToInt().coerceIn(0, 100)
        }

        binding.tvBudgetAmount.text = formatMoney(monthlyBudget)
        binding.tvSpentAmount.text = formatMoney(totalSpent)
        binding.tvRemainingAmount.text = formatMoney(remaining.coerceAtLeast(0.0))
        binding.progressBudget.progress = usedPercent
        binding.tvBudgetPercent.text = "$usedPercent% used"

        when {
            monthlyBudget <= 0.0 -> {
                binding.tvBudgetStatus.text = "Set your monthly budget"
                binding.tvBudgetMessage.text = "Add a realistic monthly budget to start tracking your spending health."
            }

            totalSpent > monthlyBudget -> {
                binding.tvBudgetStatus.text = "Budget exceeded"
                binding.tvBudgetMessage.text = "You crossed your monthly limit. Reduce flexible spending for the rest of the month."
            }

            usedPercent >= 80 -> {
                binding.tvBudgetStatus.text = "Close to limit"
                binding.tvBudgetMessage.text = "You have used most of your budget. Spend carefully from now."
            }

            usedPercent >= 50 -> {
                binding.tvBudgetStatus.text = "On track"
                binding.tvBudgetMessage.text = "You are using your budget steadily. Keep monitoring your top categories."
            }

            else -> {
                binding.tvBudgetStatus.text = "Healthy budget"
                binding.tvBudgetMessage.text = "Great start. You still have enough room left this month."
            }
        }
    }

    private fun showEditBudgetDialog() {
        val input = EditText(requireContext())
        input.hint = "Enter monthly budget"
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        input.setText(monthlyBudget.toInt().toString())
        input.setSelection(input.text.length)

        val container = LinearLayout(requireContext())
        container.setPadding(48, 20, 48, 0)
        container.addView(input)

        AlertDialog.Builder(requireContext())
            .setTitle("Update Monthly Budget")
            .setMessage("This budget will be used to calculate spending progress.")
            .setView(container)
            .setPositiveButton("Save") { _, _ ->
                val amount = input.text.toString().trim().toDoubleOrNull()

                if (amount != null && amount > 0) {
                    monthlyBudget = amount
                    PreferenceHelper.setMonthlyBudget(requireContext(), amount)
                    renderBudget()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun formatMoney(amount: Double): String {
        return moneyFormatter.format(amount).replace(".00", "")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}