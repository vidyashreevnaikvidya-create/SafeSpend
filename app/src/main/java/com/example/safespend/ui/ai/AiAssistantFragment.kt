package com.example.safespend.ui.ai

import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.safespend.R
import com.example.safespend.network.RetrofitClient
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import java.io.IOException

class AiAssistantFragment : Fragment(R.layout.fragment_ai_assistant) {

    private lateinit var tvAiTip: TextView
    private lateinit var progressAi: ProgressBar
    private lateinit var btnGetTip: MaterialButton

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvAiTip = view.findViewById(R.id.tvAiTip)
        progressAi = view.findViewById(R.id.progressAi)
        btnGetTip = view.findViewById(R.id.btnGetTip)

        btnGetTip.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            fetchMoneyTip()
        }
    }

    private fun fetchMoneyTip() {
        setLoading(true)

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getBudgetTip()

                if (response.isSuccessful) {
                    val advice = response.body()?.slip?.advice.orEmpty()

                    if (advice.isNotBlank()) {
                        tvAiTip.text = buildFinanceTip(advice)
                    } else {
                        tvAiTip.text = getFallbackTip()
                    }
                } else {
                    tvAiTip.text = "Server refused to give wisdom. Budget anyway."
                }

            } catch (e: IOException) {
                tvAiTip.text = "No internet. Your wallet is offline, but your spending is probably not."
            } catch (e: Exception) {
                tvAiTip.text = "Something broke. Even AI needs coffee sometimes."
            } finally {
                setLoading(false)
            }
        }
    }

    private fun setLoading(isLoading: Boolean) {
        progressAi.visibility = if (isLoading) View.VISIBLE else View.GONE
        btnGetTip.isEnabled = !isLoading
        btnGetTip.text = if (isLoading) "Thinking..." else "Ask AI Money Coach"
    }

    private fun buildFinanceTip(advice: String): String {
        return "AI Money Coach says:\n\n$advice\n\nSafeSpend translation: before spending, ask yourself — is this a need, a want, or a midnight snack pretending to be self-care?"
    }

    private fun getFallbackTip(): String {
        return "Track small expenses daily. Big budget disasters usually enter quietly as tiny ₹99 decisions."
    }
}