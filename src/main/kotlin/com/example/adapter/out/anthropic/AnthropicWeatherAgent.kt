package com.example.adapter.out.anthropic

import com.anthropic.client.AnthropicClient
import com.anthropic.models.beta.messages.BetaMessageParam
import com.anthropic.models.beta.messages.BetaStopReason
import com.anthropic.models.beta.messages.MessageCreateParams
import com.anthropic.models.messages.Model
import com.example.adapter.out.anthropic.tools.TempUnitConverter
import com.example.adapter.out.anthropic.tools.WeatherGetter
import com.example.app.port.out.AIAgent
import com.example.app.port.out.AgentEvent
import com.example.app.port.out.ClientRequestEvent
import com.example.app.port.out.FinalAnswerEvent
import com.example.app.port.out.ToolResultEvent
import com.example.app.port.out.ToolUseEvent
import jakarta.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.runBlocking
import kotlin.jvm.optionals.getOrNull

@Singleton
class AnthropicWeatherAgent(
    private val client: AnthropicClient
) : AIAgent {

    override fun getWeatherInfo(request: String): List<String> = runBlocking {
        val finalEvent = getWeatherInfoStream(request).last() as FinalAnswerEvent
        finalEvent.text
    }

    override fun getWeatherInfoStream(request: String): Flow<AgentEvent> = flow {
        val history = ArrayList<BetaMessageParam>()

        var turn = 0

        history.add(
            BetaMessageParam.builder()
                .role(BetaMessageParam.Role.USER)
                .content(request).build()
        )
        emit(ClientRequestEvent(turn = turn++, input = request))

        val toolRunnerParams = MessageCreateParams.builder()
            .model(Model.CLAUDE_HAIKU_4_5)
            .maxTokens(100L)
            .messages(history)
            .addTool(WeatherGetter::class.java)
            .addTool(TempUnitConverter::class.java)
            .build()

        val runner = client.beta().messages().toolRunner(toolRunnerParams)

        for (message in runner) {
            runner.lastToolResponse().getOrNull()
                ?.content()?.betaContentBlockParams()?.getOrNull().orEmpty()
                .forEach {
                    emit(
                        ToolResultEvent(
                            name = "toolResult",
                            output = it.toolResult().getOrNull()?.content()?.getOrNull()?.string()?.getOrNull()
                                ?: "unknown",
                            turn = turn++
                        )
                    )
                }

            when (message.stopReason().getOrNull()) {
                BetaStopReason.TOOL_USE ->
                    emit(
                        ToolUseEvent(
                            name = "toolResult",
                            input = message.content().mapNotNull { it.text().getOrNull()?.text() },
                            turn = turn++
                        )
                    )

                BetaStopReason.END_TURN -> emit(
                    FinalAnswerEvent(
                        turn = turn,
                        text = message.content().mapNotNull { it.text().getOrNull()?.text() }),
                )
            }

        }
    }

}
