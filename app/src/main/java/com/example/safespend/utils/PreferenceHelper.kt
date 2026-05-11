package com.example.safespend.utils

import android.content.Context

object PreferenceHelper {

    private const val PREF_NAME = "safespend_prefs"

    private const val KEY_FIRST_LAUNCH = "is_first_launch"
    private const val KEY_DARK_MODE = "is_dark_mode"
    private const val KEY_BUDGET = "monthly_budget"
    private const val KEY_LOGGED_IN = "is_logged_in"

    fun isFirstLaunch(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_FIRST_LAUNCH, true)
    }

    fun setFirstLaunchDone(context: Context) {
        prefs(context).edit()
            .putBoolean(KEY_FIRST_LAUNCH, false)
            .apply()
    }

    fun isDarkMode(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_DARK_MODE, false)
    }

    fun setDarkMode(context: Context, enabled: Boolean) {
        prefs(context).edit()
            .putBoolean(KEY_DARK_MODE, enabled)
            .apply()
    }

    fun getMonthlyBudget(context: Context): Double {
        return prefs(context).getFloat(KEY_BUDGET, 20000f).toDouble()
    }

    fun setMonthlyBudget(context: Context, amount: Double) {
        prefs(context).edit()
            .putFloat(KEY_BUDGET, amount.toFloat())
            .apply()
    }

    fun isLoggedIn(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_LOGGED_IN, false)
    }

    fun setLoggedIn(context: Context, value: Boolean) {
        prefs(context).edit()
            .putBoolean(KEY_LOGGED_IN, value)
            .apply()
    }

    fun logout(context: Context) {
        prefs(context).edit()
            .putBoolean(KEY_LOGGED_IN, false)
            .apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
}