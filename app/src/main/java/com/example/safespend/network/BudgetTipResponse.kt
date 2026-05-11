package com.example.safespend.network

data class BudgetTipResponse(
    val slip: AdviceSlip?
)

data class AdviceSlip(
    val id: Int?,
    val advice: String?
)