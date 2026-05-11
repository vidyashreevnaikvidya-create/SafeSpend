package com.example.safespend.ui.game

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.AlertDialog
import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.safespend.databinding.ActivitySubscriptionHunterBinding
import kotlin.random.Random

class SubscriptionHunterActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySubscriptionHunterBinding

    private val subscriptions = listOf(
        HunterSub("Netflix Premium", "Entertainment", 649.0, "Monthly", true, "Too many screens. Too little budget."),
        HunterSub("Gym Membership", "Health", 1999.0, "Monthly", true, "The dumbbells miss you."),
        HunterSub("Prime", "Shopping + Video", 1499.0, "Yearly", false, "Yearly plan detected. Not too dangerous."),
        HunterSub("Mystery VPN Pro", "Security", 299.0, "Monthly", true, "Suspicious. Even your wallet raised an eyebrow."),
        HunterSub("Spotify", "Music", 119.0, "Monthly", false, "Music therapy is still cheaper than stress shopping."),
        HunterSub("Gaming Pass", "Gaming", 549.0, "Monthly", true, "Fun detected. Budget damage also detected.")
    )

    private val rewards = listOf(
        "₹500 cashback unlocked",
        "Fake loan trap avoided",
        "Budget Shield activated",
        "Impulse purchase blocked",
        "Saver streak +1",
        "Gold Saver badge unlocked",
        "Suspicious ad skipped"
    )

    private val indianComparisons = listOf(
        IndianComparison("masala dosas 🍛", 350.0),
        IndianComparison("filter coffees ☕", 80.0),
        IndianComparison("movie tickets 🎬", 250.0),
        IndianComparison("plates of biryani 🍗", 280.0),
        IndianComparison("auto rides 🛺", 120.0),
        IndianComparison("college canteen meals 🍱", 100.0)
    )

    private var index = 0
    private var savedMonthly = 0.0
    private var defeated = 0
    private var kept = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySubscriptionHunterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        showIntro()
        setupClicks()
    }

    private fun setupClicks() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnStart.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            startGame()
        }

        binding.btnRoulette.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            spinSubscriptionRoulette()
        }

        binding.btnCancelSub.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            chooseCancel()
        }

        binding.btnKeepSub.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            chooseKeep()
        }

        binding.btnSpin.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            spinReward()
        }

        binding.btnPlayAgain.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            resetGame()
        }
    }

    private fun showIntro() {
        binding.layoutIntro.visibility = View.VISIBLE
        binding.layoutGame.visibility = View.GONE
        binding.layoutResult.visibility = View.GONE
    }

    private fun startGame() {
        binding.layoutIntro.visibility = View.GONE
        binding.layoutGame.visibility = View.VISIBLE
        binding.layoutResult.visibility = View.GONE

        index = 0
        savedMonthly = 0.0
        defeated = 0
        kept = 0

        renderCard()
    }

    private fun renderCard() {
        val sub = subscriptions[index]

        binding.tvProgress.text = "${index + 1} / ${subscriptions.size}"
        binding.progressHunter.progress = (((index + 1).toDouble() / subscriptions.size) * 100).toInt()

        binding.tvSubName.text = sub.name
        binding.tvSubCategory.text = sub.category
        binding.tvSubAmount.text = if (sub.cycle == "Yearly") {
            "₹${sub.amount.toInt()} / year"
        } else {
            "₹${sub.amount.toInt()} / month"
        }

        binding.tvSubCycle.text = sub.cycle
        binding.tvSubRoast.text = sub.roast

        binding.cardSubscription.alpha = 0f
        binding.cardSubscription.translationY = 80f
        binding.cardSubscription.rotation = 0f

        binding.cardSubscription.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(350)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    private fun chooseCancel() {
        val sub = subscriptions[index]

        if (sub.wasteful) {
            savedMonthly += toMonthly(sub)
            defeated++
            showTinyReaction("Good catch. Wallet leak sealed.")
        } else {
            showTinyReaction("Careful. That one was actually useful.")
        }

        animateCardExit(-28f) {
            nextCard()
        }
    }

    private fun chooseKeep() {
        val sub = subscriptions[index]

        kept++

        if (sub.wasteful) {
            showTinyReaction("The subscription escaped. Your wallet is nervous.")
        } else {
            showTinyReaction("Smart keep. Not every subscription is evil.")
        }

        animateCardExit(28f) {
            nextCard()
        }
    }

    private fun animateCardExit(rotation: Float, endAction: () -> Unit) {
        binding.cardSubscription.animate()
            .alpha(0f)
            .translationY(80f)
            .rotation(rotation)
            .setDuration(260)
            .withEndAction {
                endAction()
            }
            .start()
    }

    private fun nextCard() {
        index++

        if (index >= subscriptions.size) {
            showResult()
        } else {
            renderCard()
        }
    }

    private fun showResult() {
        binding.layoutGame.visibility = View.GONE
        binding.layoutResult.visibility = View.VISIBLE

        val rank = when {
            savedMonthly >= 2500 -> "Subscription Slayer"
            savedMonthly >= 1500 -> "Budget Warrior"
            savedMonthly >= 700 -> "Financial Detective"
            savedMonthly > 0 -> "Careful Saver"
            else -> "Subscription Collector"
        }

        binding.tvSavedResult.text = "₹${savedMonthly.toInt()} / month"
        binding.tvDefeatedResult.text = "$defeated defeated · $kept kept"
        binding.tvRankResult.text = rank
        binding.tvReward.text = "Spin to unlock your reward"

        pop(binding.tvSavedResult)
        pop(binding.tvRankResult)
    }

    private fun spinSubscriptionRoulette() {
        val randomSub = subscriptions.random()
        val monthlyAmount = toMonthly(randomSub)
        val yearlyAmount = monthlyAmount * 12
        val comparison = indianComparisons.random()
        val comparisonCount = (yearlyAmount / comparison.price).toInt().coerceAtLeast(1)

        val roast = when {
            yearlyAmount >= 20000 -> "This is not a subscription. This is a financial villain boss fight 😭"
            yearlyAmount >= 10000 -> "This subscription is eating your money like a luxury buffet."
            yearlyAmount >= 5000 -> "This could have been a mini weekend plan."
            yearlyAmount >= 2000 -> "Small monthly amount. Big yearly damage."
            else -> "Not too scary, but still worth checking."
        }

        val usefulLine = if (randomSub.wasteful) {
            "SafeSpend thinks this may be a wallet leak."
        } else {
            "SafeSpend thinks this may still be useful."
        }

        val message = """
            ${randomSub.name}
            
            ₹${monthlyAmount.toInt()} / month
            ₹${yearlyAmount.toInt()} / year
            
            = $comparisonCount ${comparison.name}
            
            $roast
            
            $usefulLine
            
            Do you REALLY use this?
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("🎲 Subscription Roulette")
            .setMessage(message)
            .setPositiveButton("Cancel It 💀") { dialog, _ ->
                dialog.dismiss()
                Toast.makeText(this, "Good choice, Subscription Slayer 🔥", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("I Use It 😌") { dialog, _ ->
                dialog.dismiss()
                Toast.makeText(this, "Okay okay, we trust you 😌", Toast.LENGTH_SHORT).show()
            }
            .setNeutralButton("Spin Again 🎲") { dialog, _ ->
                dialog.dismiss()
                spinSubscriptionRoulette()
            }
            .show()
    }

    private fun spinReward() {
        binding.btnSpin.isEnabled = false

        val spins = Random.nextInt(4, 8)
        val finalRotation = (spins * 360) + Random.nextInt(0, 360)

        ObjectAnimator.ofFloat(binding.imgWheel, View.ROTATION, 0f, finalRotation.toFloat()).apply {
            duration = 1800
            interpolator = DecelerateInterpolator()
            start()
        }

        binding.imgWheel.postDelayed({
            val reward = rewards.random()
            binding.tvReward.text = reward
            binding.btnSpin.isEnabled = true
            pop(binding.tvReward)
            Toast.makeText(this, reward, Toast.LENGTH_SHORT).show()
        }, 1850)
    }

    private fun resetGame() {
        showIntro()
        binding.imgWheel.rotation = 0f
        binding.tvReward.text = "Spin to unlock your reward"
    }

    private fun toMonthly(sub: HunterSub): Double {
        return if (sub.cycle == "Yearly") {
            sub.amount / 12.0
        } else {
            sub.amount
        }
    }

    private fun showTinyReaction(message: String) {
        binding.tvReaction.text = message
        binding.tvReaction.alpha = 0f
        binding.tvReaction.translationY = 20f

        binding.tvReaction.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(220)
            .start()
    }

    private fun pop(view: View) {
        ValueAnimator.ofFloat(0.9f, 1.08f, 1f).apply {
            duration = 420
            addUpdateListener {
                val value = it.animatedValue as Float
                view.scaleX = value
                view.scaleY = value
            }
            start()
        }
    }

    data class HunterSub(
        val name: String,
        val category: String,
        val amount: Double,
        val cycle: String,
        val wasteful: Boolean,
        val roast: String
    )

    data class IndianComparison(
        val name: String,
        val price: Double
    )
}