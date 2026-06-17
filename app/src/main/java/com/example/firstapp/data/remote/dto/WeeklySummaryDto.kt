package com.example.firstapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class WeeklySummaryDto(
    @SerializedName("wellness_summary") val wellnessSummary: String?,
    @SerializedName("activity_insight") val activityInsight: String?,
    @SerializedName("recovery_mind_insight") val recoveryMindInsight: String?,
    @SerializedName("nutrition_insight") val nutritionInsight: String?,
    @SerializedName("discipline_insight") val disciplineInsight: String?,
    @SerializedName("vitals_insight") val vitalsInsight: String?
)