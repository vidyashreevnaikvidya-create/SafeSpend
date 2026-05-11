package com.example.safespend.network

import retrofit2.Response
import retrofit2.http.GET

interface ApiService {

    @GET("advice")
    suspend fun getBudgetTip(): Response<BudgetTipResponse>
}