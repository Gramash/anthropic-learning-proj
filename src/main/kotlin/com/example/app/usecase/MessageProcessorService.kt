package com.example.app.usecase

import com.example.adapter.out.anthropic.ClaudeAnswerGenerator
import com.example.app.port.`in`.MessageProcessor
import jakarta.inject.Singleton

@Singleton
class MessageProcessorService(
    private val answerGenerator: ClaudeAnswerGenerator
) : MessageProcessor {
    override fun processMessage(message: String): List<String> {
        return answerGenerator.generateAnswer(message)
    }
}