package com.example.safespend.ui.auth

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.util.Patterns
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.safespend.R
import com.example.safespend.ui.dashboard.DashboardActivity
import com.example.safespend.utils.PreferenceHelper
import com.google.android.material.button.MaterialButton

class LoginActivity : AppCompatActivity() {

    private lateinit var tabEmail: TextView
    private lateinit var tabPhone: TextView
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: MaterialButton
    private lateinit var btnGoogle: MaterialButton
    private lateinit var fingerprintCard: LinearLayout

    private var isEmailMode = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (PreferenceHelper.isLoggedIn(this)) {
            openDashboard()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        applyInsets()
        initViews()
        setupTabs()
        setupLogin()
        setupClicks()
        selectEmailTab()
    }

    private fun applyInsets() {
        val root = findViewById<View>(android.R.id.content)

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
    }

    private fun initViews() {
        tabEmail = findViewById(R.id.tabEmail)
        tabPhone = findViewById(R.id.tabPhone)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        btnGoogle = findViewById(R.id.btnGoogle)
        fingerprintCard = findViewById(R.id.fingerprintCard)
    }

    private fun setupTabs() {
        tabEmail.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            selectEmailTab()
        }

        tabPhone.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            selectPhoneTab()
        }
    }

    private fun selectEmailTab() {
        isEmailMode = true

        etEmail.text.clear()
        etEmail.hint = "Enter your email"
        etEmail.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS

        tabEmail.setBackgroundResource(R.drawable.bg_tab_selected)
        tabPhone.setBackgroundResource(R.drawable.bg_tab_unselected)

        tabEmail.setTextColor(ContextCompat.getColor(this, R.color.btn_text))
        tabPhone.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
    }

    private fun selectPhoneTab() {
        isEmailMode = false

        etEmail.text.clear()
        etEmail.hint = "Enter your phone number"
        etEmail.inputType = InputType.TYPE_CLASS_PHONE

        tabPhone.setBackgroundResource(R.drawable.bg_tab_selected)
        tabEmail.setBackgroundResource(R.drawable.bg_tab_unselected)

        tabPhone.setTextColor(ContextCompat.getColor(this, R.color.btn_text))
        tabEmail.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
    }

    private fun setupLogin() {
        btnLogin.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)

            val input = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            etEmail.error = null
            etPassword.error = null

            if (isEmailMode && !isValidEmail(input)) {
                etEmail.error = "Use a valid email. Wallet detectives are watching."
                etEmail.requestFocus()
                return@setOnClickListener
            }

            if (!isEmailMode && !isValidPhone(input)) {
                etEmail.error = "Enter a valid 10-digit Indian phone number."
                etEmail.requestFocus()
                return@setOnClickListener
            }

            if (!isValidPassword(password)) {
                etPassword.error = "Min 8 chars with letters + numbers."
                etPassword.requestFocus()
                return@setOnClickListener
            }

            loginUser()
        }
    }

    private fun setupClicks() {
        btnGoogle.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            toast("Google login is reserved for the rich upgrade 😄")
        }

        fingerprintCard.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            showBiometricLogin()
        }
    }

    private fun showBiometricLogin() {
        val biometricManager = BiometricManager.from(this)

        val canAuth = biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
        )

        if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
            toast("Biometric not available on this device.")
            return
        }

        val executor = ContextCompat.getMainExecutor(this)

        val biometricPrompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    loginUser()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    toast(errString.toString())
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    toast("Fingerprint rejected. Even your phone is budgeting security.")
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock SafeSpend")
            .setSubtitle("Your money secrets need royal protection.")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                        BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()

        biometricPrompt.authenticate(promptInfo)
    }

    private fun isValidEmail(email: String): Boolean {
        if (email.isBlank()) return false
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) return false
        if (email.contains("..")) return false
        if (email.startsWith(".") || email.endsWith(".")) return false
        return true
    }

    private fun isValidPhone(phone: String): Boolean {
        val clean = phone.replace("\\D".toRegex(), "")
        if (clean.length != 10) return false
        if (!clean.all { it.isDigit() }) return false
        if (clean.first() !in listOf('6', '7', '8', '9')) return false
        return true
    }

    private fun isValidPassword(password: String): Boolean {
        if (password.length < 8) return false
        if (!password.any { it.isLetter() }) return false
        if (!password.any { it.isDigit() }) return false
        return true
    }

    private fun loginUser() {
        PreferenceHelper.setLoggedIn(this, true)
        toast("Welcome back. Your wallet survived another day.")
        openDashboard()
    }

    private fun openDashboard() {
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}