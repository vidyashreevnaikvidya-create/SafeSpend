package com.example.safespend.ui.subscription

import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.safespend.data.model.Subscription
import com.example.safespend.databinding.ActivityAddSubscriptionBinding
import com.example.safespend.viewmodel.SubscriptionViewModel

class AddSubscriptionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddSubscriptionBinding
    private lateinit var viewModel: SubscriptionViewModel

    private val billingCycles = listOf(
        "Monthly",
        "Yearly"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAddSubscriptionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[SubscriptionViewModel::class.java]

        setupDropdown()
        setupClicks()
    }

    private fun setupDropdown() {

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            billingCycles
        )

        binding.etBillingCycle.setAdapter(adapter)
        binding.etBillingCycle.threshold = 0

        binding.etBillingCycle.setOnClickListener {
            binding.etBillingCycle.showDropDown()
        }

        binding.etBillingCycle.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.etBillingCycle.showDropDown()
            }
        }
    }

    private fun setupClicks() {

        binding.btnBack.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            finish()
        }

        binding.btnSaveSubscription.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            saveSubscription()
        }
    }

    private fun saveSubscription() {

        val name = binding.etSubscriptionName.text.toString().trim()
        val amountText = binding.etAmount.text.toString().trim()
        val billingCycle = binding.etBillingCycle.text.toString().trim()

        binding.etSubscriptionName.error = null
        binding.etAmount.error = null
        binding.etBillingCycle.error = null

        if (name.isEmpty()) {
            binding.etSubscriptionName.error = "Who is stealing your money?"
            binding.etSubscriptionName.requestFocus()
            return
        }

        if (name.length < 2) {
            binding.etSubscriptionName.error = "That name feels suspiciously short"
            binding.etSubscriptionName.requestFocus()
            return
        }

        if (amountText.isEmpty()) {
            binding.etAmount.error = "Enter amount"
            binding.etAmount.requestFocus()
            return
        }

        val amount = amountText.toDoubleOrNull()

        if (amount == null || amount <= 0) {
            binding.etAmount.error = "Enter valid amount"
            binding.etAmount.requestFocus()
            return
        }

        if (billingCycle !in billingCycles) {
            binding.etBillingCycle.error = "Choose Monthly or Yearly"
            binding.etBillingCycle.requestFocus()
            return
        }

        val subscription = Subscription(
            name = name,
            amount = amount,
            billingCycle = billingCycle
        )

        viewModel.insert(subscription)

        Toast.makeText(
            this,
            "Subscription added successfully 🎉",
            Toast.LENGTH_SHORT
        ).show()

        finish()
    }
}