package com.example.adapter.out.anthropic

import com.anthropic.client.AnthropicClient
import com.anthropic.models.beta.messages.BetaMessageParam.Role
import com.anthropic.models.messages.Message
import com.anthropic.models.messages.MessageCreateParams
import com.anthropic.models.messages.MessageParam
import com.anthropic.models.messages.Model
import com.example.app.port.out.AnswerGenerator
import jakarta.inject.Singleton
import kotlin.jvm.optionals.getOrNull

@Singleton
class ClaudeAnswerGenerator(
    private val client: AnthropicClient
) : AnswerGenerator {

    override fun generateAnswer(message: String): List<String> {

        val messageParam = MessageParam.builder()
            .content(message)
            .role(MessageParam.Role.USER)
            .build()

        val messageConfig = MessageCreateParams.builder()
            .system(SYSTEM)
            .maxTokens(MAX_TOKENS)
            .model(Model.CLAUDE_HAIKU_4_5)
            .addMessage(messageParam)
            .build()

        return client.messages()
            .create(messageConfig)
            .toResp()
    }

    internal fun Message.toResp(): List<String> =
        this.content()
            .mapNotNull { it.text().getOrNull() }
            .map { it.text() }


    companion object {
        const val MAX_TOKENS = 1024L
        const val SYSTEM = "You only reply with one and only one response: 'I am Groot 3'"
    }

}