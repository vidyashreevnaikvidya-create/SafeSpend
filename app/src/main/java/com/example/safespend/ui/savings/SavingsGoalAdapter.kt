package com.example.safespend.ui.savings

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.safespend.data.model.SavingsGoal
import com.example.safespend.databinding.ItemSavingsGoalBinding
import java.text.NumberFormat
import java.util.Locale

class SavingsGoalAdapter :
    ListAdapter<SavingsGoal, SavingsGoalAdapter.SavingsGoalViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SavingsGoalViewHolder {
        val binding = ItemSavingsGoalBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SavingsGoalViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SavingsGoalViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class SavingsGoalViewHolder(
        private val binding: ItemSavingsGoalBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val moneyFormatter =
            NumberFormat.getCurrencyInstance(Locale("en", "IN"))

        fun bind(goal: SavingsGoal) {
            val percent = if (goal.targetAmount <= 0.0) {
                0
            } else {
                ((goal.savedAmount / goal.targetAmount) * 100)
                    .toInt()
                    .coerceIn(0, 100)
            }

            binding.tvGoalTitle.text = "${goal.emoji} ${goal.title}"
            binding.tvGoalPercent.text = "$percent%"
            binding.tvGoalAmount.text =
                "${formatMoney(goal.savedAmount)} / ${formatMoney(goal.targetAmount)}"
            binding.progressGoal.progress = percent

            binding.tvGoalStatus.text =
                when {
                    percent >= 100 -> "Goal completed 🎉"
                    percent >= 70 -> "Almost there"
                    percent >= 30 -> "Savings growing"
                    percent > 0 -> "Started saving"
                    else -> "Not started"
                }

            binding.tvGoalHint.text =
                when {
                    percent >= 100 -> "Ready to celebrate"
                    percent >= 70 -> "Final stretch"
                    percent >= 30 -> "Building momentum"
                    percent > 0 -> "Small progress matters"
                    else -> "Start today"
                }
        }

        private fun formatMoney(amount: Double): String {
            return moneyFormatter.format(amount).replace(".00", "")
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<SavingsGoal>() {

        override fun areItemsTheSame(
            oldItem: SavingsGoal,
            newItem: SavingsGoal
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: SavingsGoal,
            newItem: SavingsGoal
        ): Boolean {
            return oldItem == newItem
        }
    }
}