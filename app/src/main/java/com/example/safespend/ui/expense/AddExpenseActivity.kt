package com.example.safespend.ui.expense

import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.safespend.R
import com.example.safespend.data.local.AppDatabase
import com.example.safespend.data.model.Expense
import kotlinx.coroutines.launch

class AddExpenseActivity : AppCompatActivity() {

    private lateinit var etTitle: EditText
    private lateinit var etAmount: EditText
    private lateinit var spCategory: Spinner
    private lateinit var btnSave: Button
    private lateinit var tvTitle: TextView
    private lateinit var btnBack: View

    private var expenseId = 0
    private var expenseDate = 0L
    private var isEditMode = false

    private val categories = listOf(
        "Food 🍔",
        "Transport 🚗",
        "Shopping 🛍️",
        "Bills 💡",
        "Other 📦"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_expense)

        initViews()
        setupSpinner()
        readEditData()
        setupClicks()
    }

    private fun initViews() {
        etTitle = findViewById(R.id.etTitle)
        etAmount = findViewById(R.id.etAmount)
        spCategory = findViewById(R.id.spCategory)
        btnSave = findViewById(R.id.btnSave)
        tvTitle = findViewById(R.id.tvTitle)
        btnBack = findViewById(R.id.btnBack)
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            categories
        )

        spCategory.adapter = adapter
    }

    private fun readEditData() {
        expenseId = intent.getIntExtra("expense_id", 0)
        val title = intent.getStringExtra("expense_title")
        val amount = intent.getDoubleExtra("expense_amount", 0.0)
        val category = intent.getStringExtra("expense_category")
        expenseDate = intent.getLongExtra("expense_date", 0L)

        isEditMode = expenseId != 0

        if (isEditMode) {
            tvTitle.text = "Edit Expense"
            btnSave.text = "Update the evidence"

            etTitle.setText(title.orEmpty())
            etAmount.setText(amount.toString())

            val index = categories.indexOf(category)
            if (index >= 0) {
                spCategory.setSelection(index)
            }
        } else {
            tvTitle.text = "Add Expense"
            btnSave.text = "Save the evidence"
        }
    }

    private fun setupClicks() {
        btnBack.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            finish()
        }

        btnSave.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            saveExpense()
        }
    }

    private fun saveExpense() {
        val title = etTitle.text.toString().trim()
        val amountText = etAmount.text.toString().trim()
        val category = spCategory.selectedItem.toString()

        if (title.isEmpty()) {
            etTitle.error = "Name the culprit"
            etTitle.requestFocus()
            return
        }

        if (amountText.isEmpty()) {
            etAmount.error = "Enter the damage amount"
            etAmount.requestFocus()
            return
        }

        val amount = amountText.toDoubleOrNull()

        if (amount == null || amount <= 0.0) {
            etAmount.error = "Enter a valid amount"
            etAmount.requestFocus()
            return
        }

        val expense = Expense(
            id = if (isEditMode) expenseId else 0,
            title = title,
            amount = amount,
            category = category,
            date = if (isEditMode && expenseDate != 0L) expenseDate else System.currentTimeMillis()
        )

        lifecycleScope.launch {
            val dao = AppDatabase.getDatabase(this@AddExpenseActivity).expenseDao()

            if (isEditMode) {
                dao.update(expense)
                toast("Expense updated. The evidence has been edited.")
            } else {
                dao.insert(expense)
                toast("Expense saved. Wallet drama recorded.")
            }

            finish()
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}