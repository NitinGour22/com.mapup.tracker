package com.mapup.tracker.network.api

import com.mapup.tracker.network.model.TollTallyRequest
import com.mapup.tracker.network.model.TollTallyResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface TollTallyApi {

    @POST("toll/v1/route/polyline")
    suspend fun getTollCost(
        @Header("x-api-key") apiKey: String,
        @Body request: TollTallyRequest
    ): TollTallyResponse
}

