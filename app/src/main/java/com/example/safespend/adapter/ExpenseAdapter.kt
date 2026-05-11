package com.example.safespend.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.safespend.R
import com.example.safespend.data.model.Expense
import com.example.safespend.databinding.ItemExpenseBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ExpenseAdapter : RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder>() {

    private var expenses: List<Expense> = emptyList()

    var onItemClick: ((Expense) -> Unit)? = null

    fun submitList(newList: List<Expense>) {
        val diffCallback = ExpenseDiffCallback(expenses, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)

        expenses = newList
        diffResult.dispatchUpdatesTo(this)
    }

    fun getItem(position: Int): Expense {
        return expenses[position]
    }

    inner class ExpenseViewHolder(
        val binding: ItemExpenseBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val binding = ItemExpenseBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ExpenseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        val expense = expenses[position]

        val formattedDate = SimpleDateFormat(
            "dd MMM yyyy",
            Locale.getDefault()
        ).format(Date(expense.date))

        holder.binding.tvExpenseTitle.text = expense.title
        holder.binding.tvExpenseDate.text = "${expense.category} · $formattedDate"
        holder.binding.tvExpenseAmount.text = "-₹${"%,.0f".format(expense.amount)}"
        holder.binding.tvExpenseAmount.setTextColor(Color.parseColor("#B83246"))

        holder.binding.ivCategoryIcon.setImageResource(
            when {
                expense.category.contains("Food", true) -> R.drawable.ic_wallet
                expense.category.contains("Transport", true) -> R.drawable.ic_wallet
                expense.category.contains("Shopping", true) -> R.drawable.ic_wallet
                expense.category.contains("Bills", true) -> R.drawable.ic_wallet
                else -> R.drawable.ic_wallet
            }
        )

        holder.binding.root.setOnClickListener {
            it.animate()
                .scaleX(0.97f)
                .scaleY(0.97f)
                .setDuration(80)
                .withEndAction {
                    it.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(80)
                        .withEndAction {
                            onItemClick?.invoke(expense)
                        }
                        .start()
                }
                .start()
        }
    }

    override fun getItemCount(): Int {
        return expenses.size
    }

    private class ExpenseDiffCallback(
        private val oldList: List<Expense>,
        private val newList: List<Expense>
    ) : DiffUtil.Callback() {

        override fun getOldListSize(): Int = oldList.size

        override fun getNewListSize(): Int = newList.size

        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldList[oldItemPosition].id == newList[newItemPosition].id
        }

        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldList[oldItemPosition] == newList[newItemPosition]
        }
    }
}