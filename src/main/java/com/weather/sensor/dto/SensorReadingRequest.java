package com.weather.sensor.dto;

import java.time.LocalDateTime;

import com.weather.sensor.model.MetricType;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SensorReadingRequest(
        @Schema(example = "sensor1")
        @NotBlank String sensorId,

        @NotNull MetricType metricType,

        @Schema(example = "22.5")
        @NotNull Double value,

        @Schema(example = "2026-11-15T10:00:00")
        @NotNull LocalDateTime timestamp) {
}
