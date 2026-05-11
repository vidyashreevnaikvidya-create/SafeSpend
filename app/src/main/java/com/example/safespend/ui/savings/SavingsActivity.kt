package com.example.safespend.ui.savings

import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.safespend.data.model.SavingsGoal
import com.example.safespend.databinding.ActivitySavingsBinding
import com.example.safespend.viewmodel.SavingsViewModel
import java.text.NumberFormat
import java.util.Locale

class SavingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySavingsBinding
    private val viewModel: SavingsViewModel by viewModels()
    private lateinit var adapter: SavingsGoalAdapter

    private val moneyFormatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        binding = ActivitySavingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupClicks()
        observeData()
    }

    private fun setupRecyclerView() {
        adapter = SavingsGoalAdapter()
        binding.rvSavingsGoals.layoutManager = LinearLayoutManager(this)
        binding.rvSavingsGoals.adapter = adapter
    }

    private fun setupClicks() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnAddGoal.setOnClickListener {
            showAddGoalDialog()
        }
    }

    private fun observeData() {
        viewModel.allGoals.observe(this) { goals ->
            adapter.submitList(goals)
            binding.tvGoalCount.text = "${goals.size} goals"
        }

        viewModel.totalSaved.observe(this) { saved ->
            binding.tvTotalSaved.text = formatMoney(saved ?: 0.0)
        }

        viewModel.totalTarget.observe(this) { target ->
            binding.tvTotalTarget.text = "Target: ${formatMoney(target ?: 0.0)}"
        }
    }

    private fun showAddGoalDialog() {
        val titleInput = EditText(this)
        titleInput.hint = "Goal name e.g. Emergency Fund"

        val targetInput = EditText(this)
        targetInput.hint = "Target amount"
        targetInput.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL

        val savedInput = EditText(this)
        savedInput.hint = "Already saved amount"
        savedInput.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL

        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(48, 20, 48, 0)
        container.addView(titleInput)
        container.addView(targetInput)
        container.addView(savedInput)

        AlertDialog.Builder(this)
            .setTitle("Create Savings Goal")
            .setMessage("Track something meaningful, not just random saving.")
            .setView(container)
            .setPositiveButton("Save") { _, _ ->
                val title = titleInput.text.toString().trim()
                val target = targetInput.text.toString().trim().toDoubleOrNull()
                val saved = savedInput.text.toString().trim().toDoubleOrNull() ?: 0.0

                if (title.isBlank() || target == null || target <= 0) {
                    Toast.makeText(this, "Enter valid goal details", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                viewModel.addGoal(
                    SavingsGoal(
                        title = title,
                        targetAmount = target,
                        savedAmount = saved,
                        emoji = getEmojiForGoal(title)
                    )
                )
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun getEmojiForGoal(title: String): String {
        return when {
            title.contains("emergency", true) -> "🛡️"
            title.contains("laptop", true) -> "💻"
            title.contains("phone", true) -> "📱"
            title.contains("travel", true) -> "✈️"
            title.contains("bike", true) -> "🏍️"
            title.contains("car", true) -> "🚗"
            title.contains("gold", true) -> "🪙"
            else -> "🎯"
        }
    }

    private fun formatMoney(amount: Double): String {
        return moneyFormatter.format(amount).replace(".00", "")
    }
}