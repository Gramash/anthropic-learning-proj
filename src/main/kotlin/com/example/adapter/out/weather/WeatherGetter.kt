package com.example.adapter.out.weather

import com.example.app.port.out.WeatherSource
import jakarta.inject.Singleton

@Singleton
class WeatherGetter : WeatherSource {

    var weatherData = mapOf(
        "Warsaw" to "The weather in Warsaw is rainy, grey, and sad. 14°C. Suck it, you silly duffer.",
        "Valencia" to "The weather in Valencia is sunny, happy, and relaxed. Go drown your sorrows in a Warsaw depresso. 31°C."
    )

    override fun getWeather(location: String) = weatherData.getValue(location)
}