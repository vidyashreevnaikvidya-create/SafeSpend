package com.example.safespend.ui.expense

import android.content.Intent
import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.safespend.R
import com.example.safespend.adapter.ExpenseAdapter
import com.example.safespend.data.model.Expense
import com.example.safespend.databinding.ActivityExpenseListBinding
import com.example.safespend.viewmodel.ExpenseViewModel
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.snackbar.Snackbar

class ExpenseListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityExpenseListBinding
    private val viewModel: ExpenseViewModel by viewModels()
    private lateinit var expenseAdapter: ExpenseAdapter

    private var allExpenses: List<Expense> = emptyList()
    private var searchQuery: String = ""
    private var selectedCategory: String = "All"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityExpenseListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyWindowInsets()
        setupRecyclerView()
        setupSwipeDelete()
        observeExpenses()
        setupSearch()
        setupClicks()
    }

    private fun applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            view.setPadding(
                systemBars.left + 20,
                systemBars.top + 20,
                systemBars.right + 20,
                systemBars.bottom + 20
            )

            insets
        }
    }

    private fun setupRecyclerView() {
        expenseAdapter = ExpenseAdapter()

        expenseAdapter.onItemClick = { expense ->
            openEditExpense(expense)
        }

        binding.rvExpenses.apply {
            adapter = expenseAdapter
            layoutManager = LinearLayoutManager(this@ExpenseListActivity)
            setHasFixedSize(false)
        }
    }

    private fun setupSwipeDelete() {
        val swipeCallback = object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition

                if (position == RecyclerView.NO_POSITION) return

                val visibleList = getCurrentFilteredList()
                val expense = visibleList.getOrNull(position)

                if (expense == null) {
                    expenseAdapter.submitList(visibleList)
                    return
                }

                confirmDelete(expense)
            }
        }

        ItemTouchHelper(swipeCallback).attachToRecyclerView(binding.rvExpenses)
    }

    private fun observeExpenses() {
        viewModel.allExpenses.observe(this) { expenses ->
            allExpenses = expenses ?: emptyList()
            applyFilters()
        }
    }

    private fun setupSearch() {
        binding.searchExpenses.setOnQueryTextListener(object : SearchView.OnQueryTextListener {

            override fun onQueryTextSubmit(query: String?): Boolean {
                searchQuery = query.orEmpty()
                applyFilters()
                binding.searchExpenses.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                searchQuery = newText.orEmpty()
                applyFilters()
                return true
            }
        })
    }

    private fun setupClicks() {
        binding.ivBack.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            finish()
        }

        binding.btnFilter.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            showFilterBottomSheet()
        }
    }

    private fun applyFilters() {
        val result = getCurrentFilteredList()

        expenseAdapter.submitList(result)

        binding.tvEmpty.visibility = if (result.isEmpty()) View.VISIBLE else View.GONE
        binding.tvTotalCount.text = "${result.size} records"
    }

    private fun getCurrentFilteredList(): List<Expense> {
        var result = allExpenses

        if (searchQuery.isNotBlank()) {
            result = result.filter {
                it.title.contains(searchQuery, true) ||
                        it.category.contains(searchQuery, true) ||
                        it.amount.toString().contains(searchQuery, true)
            }
        }

        if (selectedCategory != "All") {
            result = result.filter {
                it.category.contains(selectedCategory, true)
            }
        }

        return result
    }

    private fun showFilterBottomSheet() {
        val dialog = BottomSheetDialog(this)

        val view = layoutInflater.inflate(R.layout.bottom_sheet_expense_filter, null)
        val spinner = view.findViewById<Spinner>(R.id.spFilterCategory)

        val categories = listOf(
            "All",
            "Food",
            "Transport",
            "Shopping",
            "Bills",
            "Other"
        )

        spinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            categories
        )

        val currentIndex = categories.indexOf(selectedCategory)

        if (currentIndex >= 0) {
            spinner.setSelection(currentIndex)
        }

        view.findViewById<View>(R.id.btnApplyFilter).setOnClickListener {
            selectedCategory = spinner.selectedItem.toString()
            applyFilters()
            dialog.dismiss()
        }

        view.findViewById<View>(R.id.btnClearFilter).setOnClickListener {
            selectedCategory = "All"
            searchQuery = ""
            binding.searchExpenses.setQuery("", false)
            applyFilters()
            dialog.dismiss()
        }

        dialog.setContentView(view)
        dialog.show()
    }

    private fun openEditExpense(expense: Expense) {
        val intent = Intent(this, AddExpenseActivity::class.java).apply {
            putExtra("expense_id", expense.id)
            putExtra("expense_title", expense.title)
            putExtra("expense_amount", expense.amount)
            putExtra("expense_category", expense.category)
            putExtra("expense_date", expense.date)
        }

        startActivity(intent)
    }

    private fun confirmDelete(expense: Expense) {
        AlertDialog.Builder(this)
            .setTitle("Delete expense?")
            .setMessage("This record will disappear. Your wallet may pretend it never happened.")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteExpense(expense)

                Snackbar.make(binding.root, "Deleted", Snackbar.LENGTH_LONG)
                    .setAction("Undo") {
                        viewModel.addExpense(expense)
                    }
                    .show()
            }
            .setNegativeButton("Cancel") { _, _ ->
                applyFilters()
            }
            .setOnCancelListener {
                applyFilters()
            }
            .show()
    }
}