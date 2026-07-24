package com.example.app.port.out

interface AnswerGenerator {
    fun generateAnswer(message: String): List<String>
}