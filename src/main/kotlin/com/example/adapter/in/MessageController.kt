package com.example.adapter.`in`

import com.example.app.port.`in`.MessageProcessor
import com.example.app.port.out.AgentEvent
import com.example.app.port.out.ClientRequestEvent
import com.example.app.usecase.MessageProcessorToolLoop
import io.github.oshai.kotlinlogging.KotlinLogging
import io.micronaut.http.MediaType
import io.micronaut.http.annotation.Controller
import io.micronaut.http.annotation.Get
import jakarta.inject.Inject
import jakarta.inject.Named
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

@Controller(value = "/api")
class MessageController(
    @Inject @Named("messageProcessorService") private val messageProcessorService: MessageProcessor,
    @Inject private val messageProcessorToolLoop: MessageProcessorToolLoop
) {
    private val log = KotlinLogging.logger {}

    @Get(value = "/probe", produces = [MediaType.TEXT_EVENT_STREAM])
    fun probe(): Flow<Int> = flow {
        for (i in 1..3) {
            delay(1000)
            emit(i)
        }
    }

    @Get(value = "/probeEvent", produces = [MediaType.TEXT_EVENT_STREAM])
    fun probeEvent(): Flow<AgentEvent> = flow {
        emit(ClientRequestEvent("test", "myInputValue", 0))
    }

    @Get(value = "/message")
    fun processMessage(message: String): List<String> {
        return messageProcessorService.processMessage(message)
    }

    @Get(value = "/messageLoop")
    fun processMessageWithTools(message: String): List<String> {
        return messageProcessorToolLoop.processMessage(message)
    }

    @Get(value = "/messageLoopStream", produces = [MediaType.TEXT_EVENT_STREAM])
    fun processMessageWithToolsStream(message: String): Flow<AgentEvent> {
        return messageProcessorToolLoop.processMessageStream(message)
    }

}