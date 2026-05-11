package com.example.safespend.ui.webview

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.example.safespend.R
import com.example.safespend.databinding.ActivityPaymentWebViewBinding

class PaymentWebViewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPaymentWebViewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityPaymentWebViewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClicks()
        setupWebView()
        setupBackPress()
    }

    private fun setupClicks() {

        binding.btnBack.setOnClickListener {

            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)

            finish()
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {

        binding.paymentWebView.settings.javaScriptEnabled = true
        binding.paymentWebView.settings.domStorageEnabled = true
        binding.paymentWebView.settings.loadWithOverviewMode = true
        binding.paymentWebView.settings.useWideViewPort = true

        binding.paymentWebView.webViewClient = WebViewClient()
        binding.paymentWebView.webChromeClient = WebChromeClient()

        binding.paymentWebView.addJavascriptInterface(
            PaymentBridge(),
            "SafeSpendAndroid"
        )

        binding.paymentWebView.loadUrl(
            "file:///android_asset/fake_payment.html"
        )
    }

    private fun setupBackPress() {

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {

                override fun handleOnBackPressed() {

                    if (binding.paymentWebView.canGoBack()) {
                        binding.paymentWebView.goBack()
                    } else {
                        finish()
                    }
                }
            }
        )
    }

    inner class PaymentBridge {

        @JavascriptInterface
        fun sendPaymentStatus(status: String, amount: String) {

            runOnUiThread {

                binding.tvStatus.text = getString(
                    R.string.payment_status_format,
                    status,
                    amount
                )

                Toast.makeText(
                    this@PaymentWebViewActivity,
                    getString(R.string.payment_toast_format, status),
                    Toast.LENGTH_SHORT
                ).show()

                if (status.equals("SUCCESS", true)) {

                    binding.paymentWebView.evaluateJavascript(
                        "showAndroidReply('Android received success. Wallet survived 😌')",
                        null
                    )

                } else {

                    binding.paymentWebView.evaluateJavascript(
                        "showAndroidReply('Android received failure. Budget protected 😎')",
                        null
                    )
                }
            }
        }

        @JavascriptInterface
        fun requestUserName(): String {

            return "Money Ninja"
        }
    }
}