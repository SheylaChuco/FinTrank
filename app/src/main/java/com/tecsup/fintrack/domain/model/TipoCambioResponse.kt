package com.tecsup.fintrack.domain.model

import com.google.gson.annotations.SerializedName

data class TipoCambioResponse(
    @SerializedName("result")
    val result: String,

    @SerializedName("base_code")
    val baseCode: String,

    @SerializedName("rates")
    val rates: Map<String, Double>
)