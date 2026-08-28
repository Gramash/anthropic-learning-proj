package com.example.app.usecase

import com.example.app.port.`in`.MessageProcessor
import com.example.app.port.out.AnswerGenerator
import jakarta.inject.Named
import jakarta.inject.Singleton

@Singleton
@Named("messageProcessorService")
class MessageProcessorService(
    private val answerGenerator: AnswerGenerator
) : MessageProcessor {
    override fun processMessage(message: String): List<String> {
        return answerGenerator.generateAnswer(message)
    }
}