package com.weather.sensor.dto;

import java.time.Instant;
import java.util.Map;

import com.weather.sensor.model.MetricType;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

public record SensorReadingRequest(
        @Schema(example = "sensor1")
        @NotBlank @Size(max = 255) String sensorId,

        @Schema(example = "2026-11-15T10:00:00Z")
        @NotNull @PastOrPresent Instant timestamp,

        @Schema(example = "{\"TEMPERATURE\": 22.5, \"HUMIDITY\": 60.0}")
        @NotEmpty Map<MetricType, @NotNull Double> metrics) {
}
