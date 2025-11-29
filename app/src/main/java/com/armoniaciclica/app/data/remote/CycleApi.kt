package com.armoniaciclica.app.data.remote

import com.armoniaciclica.app.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface CycleApi {
    
    @GET("cycles")
    suspend fun getCycleStarts(): List<CycleStartDto>
    
    @POST("cycles")
    suspend fun addCycle(@Body request: PeriodStartRequest): Response<Unit>
    
    @GET("cycles/next-period")
    suspend fun nextPeriod(): Response<CyclePredictionResponse>
    
    @GET("cycles/ovulation")
    suspend fun ovulationDay(): Response<CyclePredictionResponse>
    
    @GET("cycles/fertile-window")
    suspend fun fertileWindow(): Response<FertileWindowResponse>
    
    @GET("cycles/day-of-cycle")
    suspend fun dayOfCycle(@Query("date") date: String): Response<DayOfCycleResponse>
    
    @GET("prefs")
    suspend fun getPrefs(): Response<UserPrefsResponse>
    
    @PUT("prefs")
    suspend fun updatePrefs(@Body request: UpdatePrefsRequest): UserPrefsResponse
    
    @POST("ovulation-observed")
    suspend fun setOvulation(@Body request: OvulationObservationRequest): Response<Unit>
}
