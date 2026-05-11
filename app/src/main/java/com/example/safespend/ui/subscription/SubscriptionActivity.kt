package com.example.safespend.ui.subscription

import android.content.Intent
import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.safespend.adapter.SubscriptionAdapter
import com.example.safespend.data.model.Subscription
import com.example.safespend.databinding.ActivitySubscriptionBinding
import com.example.safespend.viewmodel.SubscriptionViewModel
import com.google.android.material.snackbar.Snackbar

class SubscriptionActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySubscriptionBinding
    private lateinit var subscriptionAdapter: SubscriptionAdapter
    private lateinit var subscriptionViewModel: SubscriptionViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySubscriptionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupViewModel()
        setupClickListeners()
        setupSwipeToDelete()
    }

    private fun setupRecyclerView() {
        subscriptionAdapter = SubscriptionAdapter()

        binding.rvSubscriptions.apply {
            layoutManager = LinearLayoutManager(this@SubscriptionActivity)
            adapter = subscriptionAdapter
            setHasFixedSize(false)
        }
    }

    private fun setupViewModel() {
        subscriptionViewModel = ViewModelProvider(this)[SubscriptionViewModel::class.java]

        subscriptionViewModel.allSubscriptions.observe(this) { subscriptions ->
            val safeList = subscriptions ?: emptyList()
            subscriptionAdapter.submitList(safeList)

            binding.layoutEmptySubscriptions.visibility =
                if (safeList.isEmpty()) View.VISIBLE else View.GONE

            binding.rvSubscriptions.visibility =
                if (safeList.isEmpty()) View.GONE else View.VISIBLE
        }

        subscriptionViewModel.totalMonthlyCost.observe(this) { totalMonthlyCost ->
            val safeAmount = totalMonthlyCost ?: 0.0
            binding.tvTotalSubscriptionAmount.text = "₹${"%,.0f".format(safeAmount)}"
        }

        subscriptionViewModel.count.observe(this) { count ->
            val safeCount = count ?: 0
            binding.tvSubscriptionCount.text =
                "$safeCount active subscription${if (safeCount == 1) "" else "s"}"
        }
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            finish()
        }

        binding.fabAddSubscription.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            startActivity(Intent(this, AddSubscriptionActivity::class.java))
        }
    }

    private fun setupSwipeToDelete() {
        val itemTouchHelper = ItemTouchHelper(
            object : ItemTouchHelper.SimpleCallback(
                0,
                ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
            ) {
                override fun onMove(
                    recyclerView: RecyclerView,
                    viewHolder: RecyclerView.ViewHolder,
                    target: RecyclerView.ViewHolder
                ): Boolean = false

                override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                    val position = viewHolder.bindingAdapterPosition

                    if (position == RecyclerView.NO_POSITION) return

                    val subscription = subscriptionAdapter.getItem(position)
                    confirmDelete(subscription)
                }
            }
        )

        itemTouchHelper.attachToRecyclerView(binding.rvSubscriptions)
    }

    private fun confirmDelete(subscription: Subscription) {
        AlertDialog.Builder(this)
            .setTitle("Cancel subscription record?")
            .setMessage("${subscription.name} will be removed from SafeSpend. The real app won't cancel it, sadly. Gremlins are powerful.")
            .setPositiveButton("Delete") { _, _ ->
                subscriptionViewModel.delete(subscription)

                Snackbar.make(binding.root, "Subscription deleted", Snackbar.LENGTH_LONG)
                    .setAction("Undo") {
                        subscriptionViewModel.insert(subscription)
                    }
                    .show()
            }
            .setNegativeButton("Keep") { _, _ ->
                subscriptionAdapter.notifyDataSetChanged()
            }
            .setOnCancelListener {
                subscriptionAdapter.notifyDataSetChanged()
            }
            .show()
    }
}