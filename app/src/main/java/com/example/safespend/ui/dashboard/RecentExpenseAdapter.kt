package com.example.safespend.ui.dashboard

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.safespend.data.model.Expense
import com.example.safespend.databinding.ItemExpenseBinding
import java.text.SimpleDateFormat
import java.util.*

class RecentExpenseAdapter : RecyclerView.Adapter<RecentExpenseAdapter.ViewHolder>() {

    private var list: List<Expense> = emptyList()

    fun submitList(data: List<Expense>) {
        list = data
        notifyDataSetChanged()
    }

    inner class ViewHolder(val binding: ItemExpenseBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemExpenseBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.binding.tvExpenseTitle.text = item.title

        val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
        val dateText = sdf.format(Date(item.date))
        holder.binding.tvExpenseDate.text = "${item.category} · $dateText"

        val amountText = "₹${"%,.0f".format(item.amount)}"
        holder.binding.tvExpenseAmount.text = amountText

        val color = if (item.amount >= 0) {
            Color.parseColor("#2E7D50")
        } else {
            Color.parseColor("#D32F2F")
        }

        holder.binding.tvExpenseAmount.setTextColor(color)
    }
}