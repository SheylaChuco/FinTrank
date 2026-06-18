package com.tecsup.fintrack.data.repository

import com.tecsup.fintrack.data.remote.RetrofitInstance

class TipoCambioRepository {

    suspend fun obtenerTasaCambioUSD(): Result<Double> {
        return try {
            val response = RetrofitInstance.api.obtenerTipoCambio("PEN")
            val tasa = response.rates["USD"]

            if (response.result == "success" && tasa != null) {
                Result.success(tasa)
            } else {
                Result.failure(Exception("No se pudo obtener la tasa de cambio"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}