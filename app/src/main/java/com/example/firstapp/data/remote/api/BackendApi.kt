package com.example.firstapp.data.remote.api

import SyncResponse
import com.example.firstapp.data.remote.dto.AuthRequest
import com.example.firstapp.data.remote.dto.AuthResponse
import com.example.firstapp.data.remote.dto.GoogleAuthRequest
import com.example.firstapp.data.remote.dto.SyncDataDto
import com.example.firstapp.data.remote.dto.WeeklySummaryDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface BackendApi {

    @POST("api/v1/auth/register")
    suspend fun register(@Body request: AuthRequest): Response<AuthResponse>

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: AuthRequest): Response<AuthResponse>

    @GET("api/v1/sync/pull")
    suspend fun pullData(@Query("lastSyncTimestamp") timestamp: Long): Response<SyncDataDto>

    @POST("api/v1/sync/push")
    suspend fun pushData(@Body syncData: SyncDataDto): Response<SyncResponse> 

    @POST("api/v1/auth/google")
    suspend fun googleAuth(@Body request: GoogleAuthRequest): Response<AuthResponse>

    @GET("api/stats/weekly")
    suspend fun getWeeklySummary(@Query("dateStr") dateStr: String?): Response<WeeklySummaryDto>
}