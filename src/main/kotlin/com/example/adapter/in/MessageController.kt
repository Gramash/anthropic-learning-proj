package com.example.adapter.`in`

import com.example.app.port.`in`.MessageProcessor
import io.github.oshai.kotlinlogging.KotlinLogging
import io.micronaut.http.annotation.Controller
import io.micronaut.http.annotation.Get
import jakarta.inject.Inject

@Controller(value = "/api")
class MessageController(
    @Inject private val messageProcessor: MessageProcessor
) {
    private val log = KotlinLogging.logger {}

    @Get(value = "/message")
    fun processMessage(message: String): List<String> {
        return messageProcessor.processMessage(message)
    }

}