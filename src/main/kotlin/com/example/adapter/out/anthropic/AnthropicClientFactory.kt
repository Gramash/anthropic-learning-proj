package com.example.adapter.out.anthropic

import com.anthropic.client.AnthropicClient
import com.anthropic.client.okhttp.AnthropicOkHttpClient
import io.micronaut.context.annotation.Factory
import io.micronaut.context.annotation.Value
import jakarta.inject.Singleton

@Factory
internal class AnthropicClientFactory {
    @Singleton
    fun createAnthropicClient(
        @Value("\${anthropic.api-key}") apiKey: String,
    ): AnthropicClient = AnthropicOkHttpClient.builder()
        .apiKey(apiKey)
        .build()

}