package com.example.app.port.out

interface WeatherSource {
    fun getWeather(location: String): String
}