package com.mapup.tracker.network.api

import com.mapup.tracker.network.model.TollGuruRequest
import com.mapup.tracker.network.model.TollGuruResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface TollGuruApi {

    @POST("toll/v2/complete-polyline")
    suspend fun getToll(
        @Header("x-api-key") apiKey: String,
        @Body request: TollGuruRequest
    ): TollGuruResponse
}
