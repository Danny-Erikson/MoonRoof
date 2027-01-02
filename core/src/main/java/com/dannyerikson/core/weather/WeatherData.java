package com.dannyerikson.core.weather;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

public record WeatherData(

        // Metadata
        Instant timeFetched,
        double latitude,
        double longitude,
        ZoneId timeZone,

        // Current conditions
        boolean isDay,
        double currentTemp,
        double currentFeelsLike,
        int weatherCode,

        // Hourly forecast
        List<LocalDateTime> forecastTimes,
        List<Double> tempForecast,
        List<Integer> precipitationProbability,

        // Astronomy
        LocalDateTime sunrise,
        LocalDateTime sunset,
        double moonPhase

) {
    public WeatherData {
        forecastTimes = List.copyOf(forecastTimes);
        tempForecast = List.copyOf(tempForecast);
        precipitationProbability = List.copyOf(precipitationProbability);
    }
}
