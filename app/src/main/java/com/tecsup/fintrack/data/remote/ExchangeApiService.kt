package com.tecsup.fintrack.data.remote

import com.tecsup.fintrack.domain.model.TipoCambioResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface ExchangeApiService {
    @GET("v6/latest/{moneda}")
    suspend fun obtenerTipoCambio(@Path("moneda") moneda: String): TipoCambioResponse
}