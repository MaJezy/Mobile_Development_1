package com.example.retrofitforecaster

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    @SerializedName("list") val list: List<ForecastItem>
)

data class ForecastItem(
    @SerializedName("dt_txt") val dtTxt: String,
    @SerializedName("main") val main: MainInfo
)

data class MainInfo(
    @SerializedName("temp") val temp: Double
)