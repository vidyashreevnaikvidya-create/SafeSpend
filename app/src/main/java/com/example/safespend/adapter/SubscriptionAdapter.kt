package com.example.safespend.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.safespend.data.model.Subscription
import com.example.safespend.databinding.ItemSubscriptionBinding

class SubscriptionAdapter : RecyclerView.Adapter<SubscriptionAdapter.SubscriptionViewHolder>() {

    private var subscriptions: List<Subscription> = emptyList()

    fun submitList(newList: List<Subscription>) {
        val diffResult = DiffUtil.calculateDiff(SubscriptionDiffCallback(subscriptions, newList))
        subscriptions = newList
        diffResult.dispatchUpdatesTo(this)
    }

    fun getItem(position: Int): Subscription {
        return subscriptions[position]
    }

    inner class SubscriptionViewHolder(
        val binding: ItemSubscriptionBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SubscriptionViewHolder {
        val binding = ItemSubscriptionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SubscriptionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SubscriptionViewHolder, position: Int) {
        val subscription = subscriptions[position]

        holder.binding.tvSubscriptionName.text = subscription.name
        holder.binding.tvSubscriptionCycle.text = "Billed ${subscription.billingCycle.lowercase()}"
        holder.binding.tvSubscriptionAmount.text = "₹${"%,.0f".format(subscription.amount)}"

        holder.binding.tvNextBilling.text =
            if (subscription.billingCycle.equals("Monthly", true)) {
                "Monthly gremlin"
            } else {
                "Yearly boss fight"
            }
    }

    override fun getItemCount(): Int = subscriptions.size

    private class SubscriptionDiffCallback(
        private val oldList: List<Subscription>,
        private val newList: List<Subscription>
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