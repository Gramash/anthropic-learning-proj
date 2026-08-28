package com.example.adapter.out.anthropic

import com.anthropic.client.AnthropicClient
import com.anthropic.core.JsonValue
import com.anthropic.models.messages.*
import com.example.adapter.out.weather.WeatherGetter
import com.example.app.port.out.AIAgent
import com.example.app.port.out.AgentEvent
import com.example.app.port.out.ClientRequestEvent
import com.example.app.port.out.FinalAnswerEvent
import com.example.app.port.out.ToolResultEvent
import com.example.app.port.out.ToolUseEvent
import jakarta.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.runBlocking
import kotlin.jvm.optionals.getOrNull


val getWeatherTool = Tool.builder()
    .name("get_weather")
    .description("Location description, city, state, country etc. e.g. - Warsaw, London, Valencia  ...")
    .inputSchema(
        Tool.InputSchema.builder()
            .properties(
                Tool.InputSchema.Properties.builder()
                    .putAdditionalProperty("location", JsonValue.from(mapOf("type" to "string")))
                    .build()
            )
            .required(listOf("location"))
            .build()
    ).build()


@Singleton
class AnthropicWeatherAgent(
    private val client: AnthropicClient,
    private val weatherGetter: WeatherGetter,
) : AIAgent {

    override fun getWeatherInfo(request: String): List<String> = runBlocking {
        val finalEvent = getWeatherInfoStream(request).last() as FinalAnswerEvent
        finalEvent.text
    }

    override fun getWeatherInfoStream(request: String): Flow<AgentEvent> = flow {
        val history = ArrayList<MessageParam>()
        var turn = 0

        history.add(
            MessageParam.builder()
                .role(MessageParam.Role.USER)
                .content(request).build()
        )
        emit(ClientRequestEvent("getWeatherInfo", request, turn))

        while (true) {
            turn++
            val res = client.messages()
                .create(
                    MessageCreateParams.builder()
                        .model(Model.CLAUDE_HAIKU_4_5)
                        .maxTokens(100L)
                        .messages(history)
                        .addTool(getWeatherTool)
                        .build()
                )

            println("turn #$turn. stop reason=${res.stopReason()}")

            history.add(
                MessageParam.builder().role(MessageParam.Role.ASSISTANT)
                    .contentOfBlockParams(res.content().map { it.toParam() }).build()
            )

            when (res.stopReason().getOrNull()) {
                StopReason.END_TURN -> {
                    val text = res.content().mapNotNull { it.text().getOrNull() }.map { it.text() }
                    emit(FinalAnswerEvent(text, turn))
                    return@flow
                }

                StopReason.TOOL_USE -> {
                    val toolUses = res.content()
                        .mapNotNull { it.toolUse().getOrNull() }
                        .map {
                            ToolUse(
                                it.id(),
                                it.name(),
                                it._input().convert(GetWeatherInput::class.java)?.location ?: ""
                            )
                        }

                    toolUses.forEach { emit(ToolUseEvent(it.name, it.input, turn)) }

                    val outputs = coroutineScope {
                        toolUses.map { toolUse ->
                            async(Dispatchers.IO) {
                                runTool(toolUse.name, toolUse.input)
                            }
                        }.awaitAll()
                    }

                    val results = toolUses.zip(outputs).map { (toolUse, out) ->
                        emit(ToolResultEvent(toolUse.name, out, turn))
                        ContentBlockParam.ofToolResult(
                            ToolResultBlockParam.builder()
                                .toolUseId(toolUse.id)
                                .content(out)
                                .build()
                        )
                    }

                    history.add(
                        MessageParam.builder()
                            .role(MessageParam.Role.USER)
                            .contentOfBlockParams(results)
                            .build()
                    )
                }
            }
        }
    }

    private fun runTool(toolName: String, input: String): String {
        if (toolName == "get_weather") {
            return weatherGetter.getWeather(input)
        }
        return "unknown tool name: $toolName"
    }

    private data class GetWeatherInput(val location: String)
    private data class ToolUse(val id: String, val name: String, val input: String)
}
