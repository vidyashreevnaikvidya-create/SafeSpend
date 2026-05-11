package com.example.safespend.ui.profile

import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.safespend.R
import com.example.safespend.databinding.FragmentProfileBinding
import com.example.safespend.ui.auth.LoginActivity
import com.example.safespend.ui.expense.ExpenseListActivity
import com.example.safespend.ui.savings.SavingsActivity
import com.example.safespend.ui.settings.SettingsActivity
import com.example.safespend.ui.subscription.SubscriptionActivity
import com.example.safespend.utils.PreferenceHelper
import com.example.safespend.viewmodel.ExpenseViewModel
import java.text.NumberFormat
import java.util.Locale

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val expenseViewModel: ExpenseViewModel by viewModels()
    private val moneyFormatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentProfileBinding.bind(view)

        setupProfile()
        setupStats()
        setupClicks()
    }

    private fun setupProfile() {
        binding.tvUserName.text = "SafeSpend User"
        binding.tvUserEmail.text = "Portfolio fintech account"
        binding.tvAppVersion.text = "App version ${getAppVersionName()}"
        binding.tvMonthlyBudget.text = formatMoney(PreferenceHelper.getMonthlyBudget(requireContext()))
    }

    private fun setupStats() {
        expenseViewModel.allExpenses.observe(viewLifecycleOwner) { expenses ->
            binding.tvExpenseCount.text = expenses.size.toString()
        }

        expenseViewModel.totalSpent.observe(viewLifecycleOwner) { spent ->
            binding.tvTotalSpent.text = formatMoney(spent ?: 0.0)
        }
    }

    private fun setupClicks() {
        binding.cardFindAtm.setOnClickListener {
            haptic(it)
            openNearbyAtms()
        }

        binding.cardSettings.setOnClickListener {
            haptic(it)
            openActivity(SettingsActivity::class.java)
        }

        binding.cardExpenses.setOnClickListener {
            haptic(it)
            openActivity(ExpenseListActivity::class.java)
        }

        binding.cardSavings.setOnClickListener {
            haptic(it)
            openActivity(SavingsActivity::class.java)
        }

        binding.cardSubscriptions.setOnClickListener {
            haptic(it)
            openActivity(SubscriptionActivity::class.java)
        }

        binding.cardCopyUserId.setOnClickListener {
            haptic(it)
            copyUserId()
        }

        binding.cardShareApp.setOnClickListener {
            haptic(it)
            shareApp()
        }

        binding.btnLogout.setOnClickListener {
            haptic(it)
            showLogoutDialog()
        }
    }

    private fun openNearbyAtms() {
        try {
            val mapUri = Uri.parse("geo:0,0?q=nearby+ATM")
            val mapIntent = Intent(Intent.ACTION_VIEW, mapUri)

            startActivity(Intent.createChooser(mapIntent, "Find nearby ATMs"))
        } catch (e: ActivityNotFoundException) {
            openAtmSearchInBrowser()
        } catch (e: Exception) {
            openAtmSearchInBrowser()
        }
    }

    private fun openAtmSearchInBrowser() {
        try {
            val browserUri = Uri.parse("https://www.google.com/maps/search/nearby+ATM")
            val browserIntent = Intent(Intent.ACTION_VIEW, browserUri)
            startActivity(browserIntent)
        } catch (e: Exception) {
            toast("No map app or browser found")
        }
    }

    private fun copyUserId() {
        val userId = "SAFESPEND-DEMO-USER"

        val clipboard =
            requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

        clipboard.setPrimaryClip(
            ClipData.newPlainText("SafeSpend User ID", userId)
        )

        toast("User ID copied")
    }

    private fun shareApp() {
        val message = "I am building SafeSpend, a Kotlin XML fintech portfolio app with Room, MVVM, Charts, WebView, Retrofit, ATM finder and Bottom Navigation."

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }

        startActivity(Intent.createChooser(intent, "Share SafeSpend"))
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Logout?")
            .setMessage("You will return to the login screen.")
            .setPositiveButton("Logout") { _, _ ->
                PreferenceHelper.logout(requireContext())

                val intent = Intent(requireContext(), LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun getAppVersionName(): String {
        return try {
            requireContext()
                .packageManager
                .getPackageInfo(requireContext().packageName, 0)
                .versionName ?: "1.0"
        } catch (e: Exception) {
            "1.0"
        }
    }

    private fun openActivity(activityClass: Class<*>) {
        startActivity(Intent(requireContext(), activityClass))
    }

    private fun haptic(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
    }

    private fun formatMoney(amount: Double): String {
        return moneyFormatter.format(amount).replace(".00", "")
    }

    private fun toast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}