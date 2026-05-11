package com.example.safespend.ui.settings

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.safespend.databinding.ActivitySettingsBinding
import com.example.safespend.ui.auth.LoginActivity
import com.example.safespend.utils.PreferenceHelper

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupInitialValues()
        setupClicks()
    }

    private fun setupInitialValues() {

        binding.switchDarkMode.isChecked =
            PreferenceHelper.isDarkMode(this)

        val budget =
            PreferenceHelper.getMonthlyBudget(this)

        if (budget > 0) {
            binding.etBudget.setText(
                budget.toInt().toString()
            )
        }
    }

    private fun setupClicks() {

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->

            PreferenceHelper.setDarkMode(
                this,
                isChecked
            )

            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) {
                    AppCompatDelegate.MODE_NIGHT_YES
                } else {
                    AppCompatDelegate.MODE_NIGHT_NO
                }
            )
        }

        binding.btnSaveBudget.setOnClickListener {

            val budgetText =
                binding.etBudget.text.toString().trim()

            val budget =
                budgetText.toDoubleOrNull()

            if (budget == null || budget <= 0) {

                binding.etBudget.error =
                    "Enter valid amount"

                return@setOnClickListener
            }

            PreferenceHelper.setMonthlyBudget(
                this,
                budget
            )

            Toast.makeText(
                this,
                "Budget saved successfully 💰",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnExport.setOnClickListener {

            Toast.makeText(
                this,
                "PDF export coming soon 📄",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnLogout.setOnClickListener {

            PreferenceHelper.logout(this)

            startActivity(
                Intent(
                    this,
                    LoginActivity::class.java
                )
            )

            finishAffinity()
        }
    }
}