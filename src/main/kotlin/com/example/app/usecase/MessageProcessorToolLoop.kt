package com.example.app.usecase

import com.example.app.port.`in`.MessageProcessor
import com.example.app.port.out.AIAgent
import com.example.app.port.out.AgentEvent
import jakarta.inject.Named
import jakarta.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
@Named("messageProcessorToolLoop")
class MessageProcessorToolLoop(
    private val aiAgent: AIAgent
) : MessageProcessor {
    override fun processMessage(message: String): List<String> {
        return aiAgent.getWeatherInfo(message)
    }

    fun processMessageStream(message: String): Flow<AgentEvent> {
        return aiAgent.getWeatherInfoStream(message)
    }
}