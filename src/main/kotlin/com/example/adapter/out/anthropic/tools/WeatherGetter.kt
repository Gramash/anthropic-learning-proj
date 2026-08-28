package com.example.adapter.out.anthropic.tools

import com.fasterxml.jackson.annotation.JsonClassDescription
import com.fasterxml.jackson.annotation.JsonPropertyDescription
import jakarta.inject.Singleton
import java.util.function.Supplier

@Singleton
@JsonClassDescription("Get weather for a specific location")
class WeatherGetter : Supplier<String> {

    @JsonPropertyDescription("The city, country, town etc.")
    lateinit var location: String

    private var weatherData = mapOf(
        "Warsaw" to "The weather in Warsaw is rainy, grey, and sad. 14°C. Suck it, you silly duffer.",
        "Valencia" to "The weather in Valencia is sunny, happy, and relaxed. Go drown your sorrows in a Warsaw depresso. 31°C."
    )

    override fun get(): String {
        return weatherData[location] ?: "No data for $location"
    }

}

enum class TempUnit { C, F }

@Singleton
@JsonClassDescription("Convert the temperature to a specific Unit. E.g. C to F and vice versa.")
class TempUnitConverter : Supplier<Double> {

    @JsonPropertyDescription("input temperature")
    var input: Double = 0.0

    @JsonPropertyDescription("temperature unit")
    lateinit var unit: TempUnit

    override fun get(): Double = when (unit) {
        TempUnit.C -> input * 1.8 + 32
        TempUnit.F -> (input - 32) / 1.8
    }

}