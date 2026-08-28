package com.example.app.port.out

import kotlinx.coroutines.flow.Flow

interface AIAgent {
    fun getWeatherInfo(request: String): List<String>
    fun getWeatherInfoStream(request: String): Flow<AgentEvent>
}
