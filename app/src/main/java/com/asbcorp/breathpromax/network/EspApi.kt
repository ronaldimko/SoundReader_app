package com.asbcorp.breathpromax.network

import com.asbcorp.breathpromax.data.model.BreathPointDto
import retrofit2.http.GET

interface EspApi {
    @GET("/data")
    suspend fun getData(): BreathPointDto
}
