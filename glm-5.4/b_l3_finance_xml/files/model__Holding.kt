package com.example.assetdashboard.model

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes

data class Holding(
    val name: String,
    val riskLabel: String,
    @DrawableRes val riskTagBg: Int,
    @ColorRes val riskTagColor: Int,
    val amount: Double,
    val dailyProfit: Double,
    val dailyProfitRate: Double
)
