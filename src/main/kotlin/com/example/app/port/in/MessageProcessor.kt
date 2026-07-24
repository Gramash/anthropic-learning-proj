package com.example.app.port.`in`

interface MessageProcessor {
    fun processMessage(message: String): List<String>
}