package com.example.safespend.ui.insights

import android.graphics.Color
import android.os.Bundle
import android.view.HapticFeedbackConstants
import androidx.appcompat.app.AppCompatActivity
import com.example.safespend.R
import com.example.safespend.databinding.ActivityInsightsBinding
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry

class InsightsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInsightsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityInsightsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClicks()
        setupPieChart()
        setupStaticInsights()
    }

    private fun setupClicks() {
        binding.btnBack.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            finish()
        }
    }

    private fun setupStaticInsights() {
        binding.tvHealthScore.text = "82/100"
        binding.tvHealthMessage.text = "Your wallet is alive, alert, and only mildly dramatic."
        binding.tvTopCategory.text = "Food 🍕"
        binding.tvDangerLevel.text = "Low"
        binding.tvRoastInsight.text =
            "Food is leading your expenses. Your stomach appears to have premium membership."
    }

    private fun setupPieChart() {
        val entries = listOf(
            PieEntry(38f, "Food"),
            PieEntry(24f, "Bills"),
            PieEntry(18f, "Travel"),
            PieEntry(12f, "Shopping"),
            PieEntry(8f, "Other")
        )

        val dataSet = PieDataSet(entries, "").apply {
            colors = listOf(
                Color.rgb(184, 50, 70),
                Color.rgb(216, 164, 74),
                Color.rgb(139, 30, 45),
                Color.rgb(248, 199, 143),
                Color.rgb(170, 132, 80)
            )
            valueTextColor = Color.WHITE
            valueTextSize = 13f
            sliceSpace = 3f
        }

        binding.pieChart.apply {
            data = PieData(dataSet)
            description.isEnabled = false
            legend.isEnabled = true
            setUsePercentValues(true)
            setEntryLabelColor(Color.rgb(44, 30, 15))
            setEntryLabelTextSize(12f)
            holeRadius = 54f
            transparentCircleRadius = 58f
            centerText = "Spend\nMix"
            setCenterTextSize(16f)
            setCenterTextColor(Color.rgb(44, 30, 15))
            animateY(900)
            invalidate()
        }
    }
}