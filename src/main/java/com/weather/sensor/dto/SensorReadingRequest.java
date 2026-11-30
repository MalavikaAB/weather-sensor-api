package com.weather.sensor.dto;

import java.time.LocalDateTime;

import com.weather.sensor.model.MetricType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SensorReadingRequest(
        @NotBlank String sensorId,
        @NotNull MetricType metricType,
        @NotNull Double value,
        @NotNull LocalDateTime timestamp) {
}
