package com.example.app.port.out

import io.micronaut.serde.annotation.Serdeable

@Serdeable
sealed interface AgentEvent {
    val type: String
    val turn: Int
}

@Serdeable
data class ClientRequestEvent(
    val name: String, val input: String, override val turn: Int, override val type: String = "client_request"
) : AgentEvent

@Serdeable
data class ToolUseEvent(
    val name: String, val input: String, override val turn: Int, override val type: String = "tool_use"
) : AgentEvent

@Serdeable
data class ToolResultEvent(
    val name: String, val output: String, override val turn: Int, override val type: String = "tool_result"
) : AgentEvent

@Serdeable
data class FinalAnswerEvent(
    val text: List<String>, override val turn: Int, override val type: String = "final_answer"
) : AgentEvent
